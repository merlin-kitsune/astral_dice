package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.PartyTerminalItem;
import com.merlinkitsune.starengine.api.astral.ResearchAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

import static com.merlinkitsune.astral_dice.research.ResearchTopic.ADVANCED;
import static com.merlinkitsune.starengine.api.astral.ResearchAccess.Action;
import static com.merlinkitsune.starengine.api.astral.ResearchAccess.Request;
import static com.merlinkitsune.starengine.api.astral.ResearchAccess.Result;

/** Shared transaction boundary for the built-in screen and a server-side addon session. */
public final class TerminalSession implements ResearchAccess.Session {
    private static final Map<ServerPlayer, WeakReference<TerminalSession>> ACTIVE = new WeakHashMap<>();
    private final ServerPlayer player;
    private final InteractionHand hand;
    private final AbstractContainerMenu menu;
    private final ItemStack terminal;
    private record Confirmation(ResearchJournal.Project project, ItemStack flash) {}
    private Confirmation confirmation;
    private AddonResearch.Confirmation addonConfirmation;
    private boolean executing;
    private boolean closed;

    private TerminalSession(ServerPlayer player, InteractionHand hand) {
        this.player = player;
        this.hand = hand;
        this.menu = player.containerMenu;
        this.terminal = player.getItemInHand(hand);
    }

    public static Optional<ResearchAccess.Session> open(ServerPlayer player, InteractionHand hand) {
        if (hand == null || !ResearchService.online(player)) return Optional.empty();
        TerminalSession session = new TerminalSession(player, hand);
        if (!session.valid()) return Optional.empty();
        var ref = ACTIVE.get(player);
        var previous = ref == null ? null : ref.get();
        if (previous != null) {
            if (previous.executing) return Optional.empty();
            previous.close();
        }
        ACTIVE.put(player, new WeakReference<>(session));
        return Optional.of(session);
    }

    /** A player can return to the same inventory menu within one tick. Never revive its previous session. */
    public static void menuChanged(ServerPlayer player) {
        var ref = ACTIVE.remove(player);
        var session = ref == null ? null : ref.get();
        if (session != null) session.close();
    }

    static void invalidateStale() {
        ACTIVE.values().removeIf(ref -> {
            var session = ref.get();
            if (session == null) return true;
            if (session.valid()) return false;
            session.close();
            return true;
        });
    }

    @Override public void close() {
        closed = true;
        confirmation = null;
        addonConfirmation = null;
    }

    private boolean valid() {
        return !closed && ResearchService.online(player) && player.containerMenu == menu
                && player.getItemInHand(hand) == terminal && terminal.getCount() == 1
                && terminal.is(ModItems.PARTY_TERMINAL.get());
    }

    @Override public Optional<String> installed() {
        if (!valid()) {
            close();
            return Optional.empty();
        }
        return Optional.ofNullable(ResearchTopic.flashOf(PartyTerminalItem.flash(terminal))).map(ResearchTopic::id);
    }

    @Override public Result perform(Request request) {
        if (executing) return Result.UNAVAILABLE;
        var addon = addonConfirmation;
        addonConfirmation = null;
        Confirmation previous = confirmation;
        confirmation = null;
        if (!valid()) {
            close();
            return Result.STALE;
        }
        if (request == null) return Result.INVALID;
        ResearchTopic topic = ResearchService.find(request.topic());
        if (topic != null && !validIndex(request, topic)) return Result.INVALID;
        executing = true;
        try {
            if (topic == null) {
                if (!PartyTerminalItem.flash(terminal).isEmpty()) return Result.UNAVAILABLE;
                return AddonResearch.INSTANCE.perform(player, terminal, request, addon, next -> addonConfirmation = next);
            }
            return apply(request, topic, previous);
        } finally {
            executing = false;
        }
    }

    static boolean validIndex(Request request, ResearchTopic topic) {
        int index = request.index();
        return switch (request.action()) {
            case INSTALL -> index >= 0 && index < 36;
            case READ -> index >= 0 && index < topic.jobs();
            case RECORD -> topic == ADVANCED && index >= 0 && index < 3;
            case SKIP, RECEIVE -> topic == ADVANCED && index == -1;
            case LOCK_TARGET -> topic == ResearchTopic.MARK && index == -1;
            default -> index == -1;
        };
    }

    private Result apply(Request request, ResearchTopic topic, Confirmation previous) {
        Action action = request.action();
        int index = request.index();
        var inventory = player.getInventory();
        ItemStack old = PartyTerminalItem.flash(terminal);
        ResearchTopic installed = ResearchTopic.flashOf(old);
        if (!old.isEmpty() && (installed == null || old.getCount() != 1)) return Result.INVALID;
        if (action == Action.EJECT) {
            if (installed != topic) return Result.STALE;
            int slot = inventory.getFreeSlot();
            if (slot < 0) return Result.INVENTORY_FULL;
            PartyTerminalItem.store(terminal, ItemStack.EMPTY, 0);
            inventory.setItem(slot, old);
            inventory.setChanged();
            return Result.OK;
        }
        if (!PackResearch.terminalAllowed(topic)) return Result.PAUSED;
        if (action == Action.INSTALL) {
            ItemStack incoming = inventory.getItem(index);
            if (incoming.getCount() != 1 || ResearchTopic.flashOf(incoming) != topic) return Result.STALE;
            PartyTerminalItem.store(terminal, incoming, topic.ordinal() + 1);
            inventory.setItem(index, old);
            inventory.setChanged();
            return Result.OK;
        }

        ResearchJournal journal = ResearchJournal.of(player);
        // The advanced recording survives leaving the terminal. Its flash has already been consumed.
        if (action == Action.RECORD) return journal.advanceRecording(index) ? Result.OK : Result.STALE;
        if (action == Action.SKIP || action == Action.RECEIVE) {
            if (action == Action.RECEIVE && journal.recording() != 3) return Result.INCOMPLETE;
            boolean unlocked = topic.permission.unlocked(player);
            if (!journal.receiveRecording()) return Result.UNAVAILABLE;
            PackResearch.completed(player, topic, unlocked);
            return Result.OK;
        }
        if (installed != topic) return Result.STALE;
        if (topic.permission.unlocked(player) || journal.archived(topic) || topic == ADVANCED && journal.pending())
            return Result.ALREADY_DONE;
        if (action == Action.SEEN) {
            journal.markSeen(topic);
            return Result.OK;
        }
        if (action == Action.ACCEPT) {
            if (!journal.accept(topic)) return Result.ALREADY_DONE;
            journal.markSeen(topic);
            ResearchTasks.checkLicenses(player);
            return Result.OK;
        }
        ResearchJournal.Project project = journal.project(topic);
        if (project == null) return Result.NOT_ACCEPTED;
        if (action == Action.LOCK_TARGET) {
            if (project.done(2)) return Result.ALREADY_DONE;
            return ResearchCombat.tryLockTarget(player) ? Result.OK : Result.NO_TARGET;
        }
        if (action == Action.READ) {
            if (!project.done(index)) return Result.INCOMPLETE;
            project.read(index);
            return Result.OK;
        }
        if (action == Action.SUBMIT) {
            if (project.done(0)) return Result.ALREADY_DONE;
            if (project.progress(0) < topic.goal(0)) return Result.PREREQUISITE;
            return ResearchTasks.submit(player, topic) ? Result.OK : Result.MISSING_ITEMS;
        }
        if (!project.complete()) return Result.INCOMPLETE;
        if (action == Action.REQUEST) {
            confirmation = new Confirmation(project, old.copy());
            return Result.OK;
        }
        if (action != Action.CONFIRM || previous == null || previous.project().topic() != topic
                || previous.project().tag() != project.tag() || !ItemStack.matches(previous.flash(), old))
            return Result.CONFIRMATION_REQUIRED;
        if (!journal.confirm(topic)) return Result.STALE;
        PartyTerminalItem.store(terminal, ItemStack.EMPTY, 0);
        inventory.setChanged();
        if (topic != ADVANCED) PackResearch.completed(player, topic, false);
        return Result.OK;
    }
}
