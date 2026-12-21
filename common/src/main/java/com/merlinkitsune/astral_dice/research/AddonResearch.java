package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.starengine.api.astral.ResearchAccess.Request;
import com.merlinkitsune.starengine.api.astral.ResearchAccess.Result;
import com.merlinkitsune.starengine.api.astral.research.ResearchProjects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Definitions are shared. Personal data, rewards and event notifications only exist on the owning server. */
public final class AddonResearch implements ResearchProjects {
    public static final AddonResearch INSTANCE = new AddonResearch();
    private final Map<String, Project> definitions = new TreeMap<>();
    private volatile List<Project> catalog = List.of();
    private volatile Map<Item, List<Project>> crafting = Map.of();
    private final List<Consumer<Change>> observers = new CopyOnWriteArrayList<>();
    private final List<Consumer<Receipt>> receipts = new CopyOnWriteArrayList<>();
    private final Set<ServerPlayer> busy = Collections.newSetFromMap(new IdentityHashMap<>());
    private boolean frozen;
    private final Deque<Runnable> events = new ArrayDeque<>();
    private boolean delivering;

    /** Callbacks can credit a different task. Publish only after releasing the writer, in commit order. */
    private void finish(ServerPlayer player) {
        busy.remove(player);
        if (delivering || !busy.isEmpty()) return;
        delivering = true;
        try {
            while (!events.isEmpty()) events.removeFirst().run();
        } finally {
            delivering = false;
        }
    }

    AddonResearch() {}

    public synchronized void register(Project project) {
        if (frozen) throw new IllegalStateException("Research is frozen");
        for (Task task : project.tasks()) for (var cost : task.costs()) {
            String key = cost.item().getDescriptionId();
            if (key == null || key.isBlank() || key.length() > MAX_KEY || cost.item().getDefaultInstance().isEmpty())
                throw new IllegalArgumentException("Invalid research ingredient in " + project.id());
        }
        if (definitions.putIfAbsent(project.id(), project) != null)
            throw new IllegalArgumentException("Duplicate research project: " + project.id());
        catalog = List.copyOf(definitions.values());
    }

    public synchronized boolean isFrozen() { return frozen; }

    public synchronized void freeze() {
        if (frozen) return;
        Map<Item, List<Project>> index = new IdentityHashMap<>();
        for (Project project : catalog) {
            project.tasks().stream().flatMap(task -> task.crafted().stream()).distinct()
                    .forEach(item -> index.computeIfAbsent(item, ignored -> new ArrayList<>()).add(project));
        }
        crafting = Map.copyOf(index);
        frozen = true;
    }

    @Override public List<Project> projects() { return catalog; }

    @Override public synchronized Optional<Project> project(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(definitions.get(id));
    }

    @Override public Optional<State> state(ServerPlayer player, String id) {
        if (!ResearchService.online(player)) return Optional.empty();
        return project(id).map(project -> ResearchJournal.of(player).addons().state(project));
    }

    @Override public boolean permitted(LivingEntity holder, String permission) {
        if (!ActorAuthority.live(holder) || permission == null) return false;
        var player = holder instanceof ServerPlayer self ? self : ActorAuthority.owner(holder);
        if (player == null) return false;
        var data = ResearchJournal.of(player).addons();
        for (var project : catalog) if (data.permitted(project, permission)) return true;
        return false;
    }

    @Override public int advance(ServerPlayer player, String id, String taskId, int amount) {
        if (!ResearchService.online(player) || amount <= 0) return 0;
        var project = project(id).orElse(null);
        if (project == null || !busy.add(player)) return 0;
        try {
            var data = ResearchJournal.of(player).addons();
            for (Task task : project.tasks()) {
                if (!task.id().equals(taskId) || task.crafted().isPresent()) continue;
                var before = data.state(project);
                int credited = data.advance(project, task, amount);
                if (credited > 0) notifyChange(player, before, data.state(project));
                return credited;
            }
            return 0;
        } finally {
            finish(player);
        }
    }

    void crafted(ServerPlayer player, ItemStack stack) {
        if (crafting.isEmpty() || stack.isEmpty()) return;
        var projects = crafting.get(stack.getItem());
        if (projects == null || !ResearchService.online(player) || !busy.add(player)) return;
        try {
            var data = ResearchJournal.of(player).addons();
            for (var project : projects) {
                var before = data.state(project);
                if (!before.accepted() || before.claimed()) continue;
                boolean changed = false;
                for (int i = 0; i < project.tasks().size(); i++) {
                    var task = project.tasks().get(i);
                    // This craft cannot count towards a dependent objective it has just opened.
                    if (before.tasks().get(i).available() && task.crafted().orElse(null) == stack.getItem())
                        changed |= data.advance(project, task, stack.getCount()) > 0;
                }
                if (changed) notifyChange(player, before, data.state(project));
            }
        } finally {
            finish(player);
        }
    }

    /** An opaque, single-use confirmation, bound to this project's live journal entry. */
    record Confirmation(Project project, CompoundTag entry) {}

    Result perform(ServerPlayer player, ItemStack terminal, Request request, Confirmation previous,
                   Consumer<Confirmation> pending) {
        var project = project(request.topic()).orElse(null);
        if (project == null || !validIndex(project, request)) return Result.INVALID;
        if (!busy.add(player)) return Result.UNAVAILABLE;
        try {
            var data = ResearchJournal.of(player).addons();
            var before = data.state(project);
            if (before.claimed()) return Result.ALREADY_DONE;
            Result result = switch (request.action()) {
                case ACCEPT -> data.accept(project);
                case SUBMIT -> {
                    var task = project.tasks().get(request.index());
                    yield data.submit(project, task, () -> new ResearchInventory(player.getInventory(), terminal).pay(task.costs()));
                }
                case REQUEST -> {
                    if (!before.accepted()) yield Result.NOT_ACCEPTED;
                    if (!before.ready()) yield Result.INCOMPLETE;
                    pending.accept(new Confirmation(project, data.entry(project)));
                    yield Result.OK;
                }
                case CONFIRM -> data.claim(project, previous != null && previous.project() == project ? previous.entry() : null,
                        () -> new ResearchInventory(player.getInventory(), terminal).deliver(project.rewards()));
                default -> Result.INVALID;
            };
            if (result.success()) {
                var after = data.state(project);
                notifyChange(player, before, after);
                if (after.claimed()) {
                    var receipt = new Receipt(player, project.id(),
                            project.rewards().stream().map(Reward::id).toList(),
                            project.rewards().stream().flatMap(r -> r.permissions().stream()).toList());
                    events.addLast(() -> notifyListeners(receipts, receipt));
                }
            }
            return result;
        } finally {
            finish(player);
        }
    }

    static boolean validIndex(Project project, Request request) {
        return switch (request.action()) {
            case ACCEPT, REQUEST, CONFIRM -> request.index() == -1;
            case SUBMIT -> request.index() >= 0 && request.index() < project.tasks().size();
            default -> false;
        };
    }

    private void notifyChange(ServerPlayer player, State before, State after) {
        if (!before.equals(after) && !observers.isEmpty()) {
            var change = new Change(player, before, after);
            events.addLast(() -> notifyListeners(observers, change));
        }
    }

    private static <T> void notifyListeners(List<Consumer<T>> listeners, T event) {
        for (var listener : listeners) {
            try {
                listener.accept(event);
            } catch (RuntimeException error) {
                LoggerFactory.getLogger(AddonResearch.class).error("Research notification failed", error);
            }
        }
    }

    private static <T> Runnable subscribe(List<Consumer<T>> listeners, Consumer<T> listener) {
        Objects.requireNonNull(listener);
        Consumer<T> handle = listener::accept;
        listeners.add(handle);
        return () -> listeners.remove(handle);
    }

    @Override public Runnable observe(Consumer<Change> listener) { return subscribe(observers, listener); }
    @Override public Runnable onClaim(Consumer<Receipt> listener) { return subscribe(receipts, listener); }
}
