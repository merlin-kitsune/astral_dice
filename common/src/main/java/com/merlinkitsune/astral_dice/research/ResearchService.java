package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.shop.ChipResearch;
import com.merlinkitsune.starengine.api.astral.ResearchAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** All writes still go through the terminal, original gameplay hooks or PackAccess. */
public final class ResearchService implements ResearchAccess {
    public static final ResearchService INSTANCE = new ResearchService();
    private ResearchService() {}

    static boolean online(ServerPlayer player) {
        return player != null && player.level() instanceof ServerLevel level && level.getServer().isSameThread()
                && level.getServer().getPlayerList().getPlayer(player.getUUID()) == player
                && player.isAlive() && !player.isSpectator() && !player.isRemoved();
    }

    private static void require(ServerPlayer player) {
        if (!online(player)) throw new IllegalStateException("Expected a live player on the server thread");
    }

    static ResearchTopic find(String id) {
        for (var t : ResearchTopic.ALL) if (t.id().equals(id)) return t;
        return null;
    }

    static List<Task> tasks(ResearchTopic t) {
        List<String> keys = switch (t) {
            case STARLIGHT -> List.of("craft", "trade", "treasure");
            case HEALING -> List.of("craft", "harvest", "breed");
            case MARK -> List.of("craft", "hunt", "pursuit");
            case CHARGE -> List.of("craft", "absorb", "surge");
            case ADVANCED -> List.of("craft", "licences", "rounds", "siege");
        };
        var tasks = new ArrayList<Task>();
        for (int i = 0; i < t.jobs(); i++) {
            int prerequisite = -1;
            tasks.add(new Task(keys.get(i), "terminal.astral_dice." + t.id() + ".task." + i + ".name",
                    t.goal(i), prerequisite, requirements(t, i)));
        }
        return List.copyOf(tasks);
    }

    /** Secondary conditions that are not expressed by the task's main counter. */
    static Map<String, Integer> requirements(ResearchTopic t, int index) {
        if (index == 0) return Map.of();
        return switch (t) {
            case STARLIGHT -> index == 1 ? Map.of("trades", ResearchTrade.TRADES_PER_VENDOR)
                    : Map.of("chests", ResearchTrade.CHEST_GOAL, "ores", ResearchTrade.ORE_GOAL);
            case HEALING -> index == 1 ? Map.of("plots", ResearchFarm.CROP_GOAL)
                    : Map.of("births", ResearchFarm.BIRTHS_PER_SPECIES);
            case MARK -> index == 1 ? Map.of("types", 3, "elites", 3)
                    : Map.of("dimensionElites", ResearchChallenges.PURSUIT_DIM_ELITES,
                            "minDimensions", ResearchChallenges.PURSUIT_MIN_DIMS,
                            "totalElites", ResearchChallenges.PURSUIT_TOTAL_ELITES);
            case CHARGE -> index == 1 ? Map.of() : Map.of("surge", 1);
            case ADVANCED -> switch (index) {
                case 2 -> Map.of("actions", ResearchChallenges.SIGN | ResearchChallenges.CARD | ResearchChallenges.KILL,
                        "schools", 2);
                case 3 -> Map.of("total", 6, "elite", 1);
                default -> Map.of();
            };
        };
    }

    private static Topic describe(ResearchTopic t) {
        return new Topic(t.id(), t.flash.get(), "terminal.astral_dice." + t.id() + ".name", tasks(t),
                t.costs.stream().map(c -> new Ingredient(c.item().get(), c.count())).toList());
    }

    @Override public com.merlinkitsune.starengine.api.astral.research.ResearchProjects projects() {
        return AddonResearch.INSTANCE;
    }

    @Override public List<Topic> topics() {
        return ResearchTopic.ALL.stream().map(ResearchService::describe).toList();
    }
    @Override public Optional<Topic> topic(String id) {
        return Optional.ofNullable(find(id)).map(ResearchService::describe);
    }

    static List<Integer> order(int packed) {
        var order = new ArrayList<Integer>();
        for (; packed != 0; packed >>>= 4) order.add((packed & 15) - 1);
        return List.copyOf(order);
    }

    private static Map<String, Integer> details(ServerPlayer player, ResearchTopic t, ResearchJournal.Project p, boolean clocks) {
        var view = new TerminalState();
        if (p != null) view.details(player, p);
        var details = new LinkedHashMap<String, Integer>();
        List<String> keys = switch (t) {
            case STARLIGHT -> List.of("trades", "chests", "pendingChests", "gold", "diamond", "redstone");
            case HEALING -> List.of("crop1", "crop2", "crop3", "crop4", "species");
            case MARK -> List.of("types", "elites", "dimensionElites", "totalElites", "qualifiedDimensions");
            case CHARGE -> List.of("surge");
            case ADVANCED -> List.of("actions", "total", "elite", "actionSpent", "siegeSpent");
        };
        for (int i = 0; i < keys.size(); i++) {
            if (clocks || !keys.get(i).equals("secondsLeft")) details.put(keys.get(i), view.detail(i));
        }
        return details;
    }

    @Override public State state(ServerPlayer player, String id) {
        require(player);
        var t = find(id);
        if (t == null) throw new IllegalArgumentException("Unknown research topic: " + id);
        var journal = ResearchJournal.of(player);
        var p = journal.project(t);
        var inventory = t.costs.stream().map(c -> ResearchTasks.inventoryCount(player.getInventory(), c)).toList();
        return new State(PackResearch.progress(player, id), PackResearch.terminalAllowed(t), journal.seen(t),
                p == null ? 0 : p.readMask(), order(p == null ? 0 : p.order()),
                t == ResearchTopic.ADVANCED && journal.pending() ? journal.recording() : -1,
                (journal.deferred() & t.bit()) != 0, details(player, t, p, true), inventory);
    }

    @Override public Eligibility eligibility(LivingEntity holder, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return new Eligibility("", Permission.EMPTY);
        var required = ChipResearch.required(stack.getItem());
        if (required == null) return new Eligibility("", Permission.UNRESTRICTED);
        if (!ActorAuthority.live(holder)) return new Eligibility(required.id(), Permission.OWNER_UNAVAILABLE);
        var mask = ChipResearch.loadoutPermissions(holder);
        if (mask.isEmpty()) return new Eligibility(required.id(), Permission.OWNER_UNAVAILABLE);
        return new Eligibility(required.id(), ChipResearch.locked(mask.getAsInt(), stack.getItem())
                ? Permission.LOCKED : Permission.ALLOWED);
    }

    @Override public Optional<Session> open(ServerPlayer player, InteractionHand hand) {
        if (!online(player) || player.containerMenu != player.inventoryMenu) return Optional.empty();
        return TerminalSession.open(player, hand);
    }

    @Override public void crafted(ServerPlayer player, ItemStack result) {
        require(player);
        ResearchTasks.crafted(player, Objects.requireNonNull(result));
    }
    @Override public void signUsed(ServerPlayer player, ItemStack sign) {
        require(player);
        if (sign != null && !sign.isEmpty() && sign.getItem() instanceof com.merlinkitsune.astral_dice.item.sign.BaseSignItem
                && com.merlinkitsune.astral_dice.item.sign.BaseSignItem.isActiveSkillSource(player, sign))
            ResearchCombat.signUsed(player, sign);
    }
    @Override public void effectCardUsed(ServerPlayer player) {
        require(player);
        ResearchCombat.effectUsed(player);
    }
    @Override public void killed(ServerPlayer player, LivingEntity victim, DamageSource damage) {
        require(player);
        if (victim != null && victim.level() == player.level() && !victim.isAlive()
                && damage != null && (damage.getEntity() == player || victim.getKillCredit() == player))
            ResearchCombat.killed(player, victim, damage);
    }
    @Override public void absorbed(ServerPlayer player, Mob target) {
        require(player);
        if (target != null && target.level() == player.level()) ResearchCombat.absorbed(player.getUUID(), target);
    }
    @Override public void traded(ServerPlayer player, LivingEntity merchant, MerchantOffer offer) {
        require(player);
        if (merchant != null && merchant.level() == player.level() && offer != null)
            ResearchTrade.traded(player, merchant, offer);
    }

    @Override public void block(ServerPlayer player, BlockAction action, BlockPos pos, BlockState state) {
        require(player);
        var level = (ServerLevel) player.level();
        if (pos == null || state == null || action == null || !level.isInWorldBounds(pos) || !level.hasChunkAt(pos)) return;
        switch (action) {
            case PLANTED -> ResearchFarm.plant(level, player, pos, state);
            case HARVESTED -> ResearchFarm.harvest(level, player, pos, state);
            case ORE_PLACED -> ResearchTrade.orePlaced(level, pos, state);
            case ORE_MINED -> ResearchTrade.oreBroken(level, player, pos, state);
        }
    }

    @Override public void newborn(ServerPlayer player, Mob first, Mob second, AgeableMob child) {
        require(player);
        if (first != null && second != null && child != null && first != second && first != child && second != child
                && first.level() == player.level() && second.level() == player.level() && child.level() == player.level())
            ResearchFarm.newborn(player, first, second, child);
    }

    @Override public void openedLoot(ServerPlayer player, Container container, boolean generated) {
        require(player);
        if (container == null || container == player.getInventory() || player.containerMenu == player.inventoryMenu) return;
        var key = ResearchTrade.addonKey((ServerLevel) player.level(), container);
        if (key == null) return;
        for (var slot : player.containerMenu.slots) {
            Container inventory = slot.container;
            // A double chest has no persistent key of its own. The addon reports the actual
            // loot-bearing half. Both halves must be clear before it counts.
            if (inventory == container || inventory instanceof net.minecraft.world.CompoundContainer pair
                    && pair.contains(container)) {
                ResearchTrade.trackAddonMenu(player, container, inventory, key, generated);
                return;
            }
        }
        if (ResearchTrade.hasExternalSlots(player.containerMenu, player)) {
            ResearchTrade.trackAddonMenu(player, container, container, key, generated);
        }
    }

    private static final class Watch {
        final Consumer<Change> listener;
        final Map<ServerPlayer, Map<ResearchTopic, Journal>> last = new WeakHashMap<>();
        Watch(Consumer<Change> listener) { this.listener = Objects.requireNonNull(listener); }
    }
    private final List<Watch> watches = new CopyOnWriteArrayList<>();
    private record Delivery(Watch watch, Change change) {}

    @Override public Runnable observe(Consumer<Change> listener) {
        var watch = new Watch(listener);
        watches.add(watch);
        return () -> watches.remove(watch);
    }

    /** Coalesce naturally earned and scripted updates. No polling cost when no addon is listening. */
    public void flush(MinecraftServer server) {
        TerminalSession.invalidateStale();
        if (watches.isEmpty()) return;
        var subscribers = List.copyOf(watches);
        var changes = new ArrayList<Delivery>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!online(player)) continue;
            var journal = ResearchJournal.of(player);
            for (var t : ResearchTopic.ALL) {
                var project = journal.project(t);
                var current = new Journal(PackResearch.progress(player, t.id()), journal.seen(t),
                        project == null ? 0 : project.readMask(),
                        t == ResearchTopic.ADVANCED && journal.pending() ? journal.recording() : -1,
                        (journal.deferred() & t.bit()) != 0, details(player, t, project, false));
                for (Watch watch : subscribers) {
                    var cache = watch.last.computeIfAbsent(player, key -> new EnumMap<>(ResearchTopic.class));
                    var old = cache.put(t, current);
                    if (!current.equals(old)) changes.add(new Delivery(watch, new Change(player, t.id(), old, current)));
                }
            }
        }
        for (var delivery : changes) {
            if (!watches.contains(delivery.watch)) continue;
            try {
                delivery.watch.listener.accept(delivery.change);
            } catch (RuntimeException failure) {
                LoggerFactory.getLogger(ResearchService.class).error("Research observer failed", failure);
            }
        }
    }
}
