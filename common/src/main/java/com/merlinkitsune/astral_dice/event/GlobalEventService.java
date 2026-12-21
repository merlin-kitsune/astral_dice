package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.sign.ActorSigns;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.item.sign.CardGivenHooks;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.starengine.api.astral.GlobalEventAccess;
import com.merlinkitsune.starengine.api.astral.event.AstralEvent;
import com.merlinkitsune.starengine.api.astral.event.AstralEventTrigger;
import com.merlinkitsune.starengine.api.party.PartyApi;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Optional;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Function;

/** Only public global events. Neither an actor nor its owner is impersonated as the other. */
public final class GlobalEventService implements GlobalEventAccess {
    public static final GlobalEventService INSTANCE = new GlobalEventService();
    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalEventService.class);
    private static final String QUESTION = "astral_dice:actor_question_until";
    private final List<Provider> providers = new CopyOnWriteArrayList<>();
    private final List<Consumer<Dispatch>> listeners = new CopyOnWriteArrayList<>();
    private final Map<MinecraftServer, Map<UUID, Choice>> sessions = new WeakHashMap<>();
    private final AtomicLong sequence = new AtomicLong();
    private final Set<UUID> executing = new HashSet<>();

    private GlobalEventService() {}

    @FunctionalInterface
    private interface Provider extends Function<MinecraftServer, Collection<? extends LivingEntity>> {}
    record Anchor(UUID owner, ResourceKey<Level> dimension) {}
    private record Choice(Anchor anchor, Offer offer, List<AstralEvent> events) {}

    private Map<UUID, Choice> book(MinecraftServer server) {
        return sessions.computeIfAbsent(server, ignored -> new HashMap<>());
    }

    public static void cancel(LivingEntity actor) {
        if (actor.level() instanceof ServerLevel level) {
            var offers = INSTANCE.sessions.get(level.getServer());
            if (offers != null) offers.remove(actor.getUUID());
        }
    }

    static void animationBegan(net.minecraft.server.level.ServerPlayer player) {
        var pending = INSTANCE.sessions.get(((ServerLevel) player.level()).getServer());
        if (pending != null) pending.values().removeIf(choice -> player.getUUID().equals(choice.anchor().owner()));
    }

    @Override public Runnable audience(Function<MinecraftServer, ? extends Collection<? extends LivingEntity>> provider) {
        Objects.requireNonNull(provider);
        Provider entry = provider::apply;
        providers.add(entry);
        return () -> providers.remove(entry);
    }

    @Override public Runnable observe(Consumer<Dispatch> listener) {
        Objects.requireNonNull(listener);
        Consumer<Dispatch> entry = listener::accept;
        listeners.add(entry);
        return () -> listeners.remove(entry);
    }

    @Override public long remainingTicks(MinecraftServer server) {
        return Math.max(0L, GlobalEventGate.gateUntilGameTime() - server.overworld().getGameTime());
    }

    private static boolean eligible(LivingEntity actor, MinecraftServer server) {
        // A body remains an event recipient even if the same event killed the owner first.
        // Starting an action and accessing an owner's account have their own live-owner checks.
        return ActorAuthority.companion(actor) && ((ServerLevel) actor.level()).getServer() == server;
    }

    /** Keep identities and owners, not entity instances or loaded chunks, across the animation. */
    static Map<UUID, Anchor> capture(ServerLevel level, LivingEntity source) {
        var result = new LinkedHashMap<UUID, Anchor>();
        if (source != null && !(source instanceof Player))
            PartyApi.companionOwner(source).ifPresent(owner -> result.put(source.getUUID(), new Anchor(owner, source.level().dimension())));
        for (Provider provider : INSTANCE.providers) {
            try {
                for (LivingEntity entity : provider.apply(level.getServer())) {
                    if (eligible(entity, level.getServer())) PartyApi.companionOwner(entity)
                            .ifPresent(owner -> result.putIfAbsent(entity.getUUID(), new Anchor(owner, entity.level().dimension())));
                }
            } catch (RuntimeException failure) {
                LOGGER.error("Global event audience provider failed", failure);
            }
        }
        return result;
    }

    /** For delayed follow-up damage, never keep an entity alive or transfer its attribution to a new owner. */
    record Origin(UUID id, Anchor anchor, java.lang.ref.WeakReference<Player> originalPlayer) {
        // Persistent delivery effects save the source account. In-memory player callbacks,
        // in particular delayed damage, additionally belong to the body that was selected.
        Origin(UUID id, Anchor anchor) { this(id, anchor, null); }

        static Origin capture(LivingEntity entity) {
            if (entity == null) return new Origin(null, null);
            if (entity instanceof Player player)
                return new Origin(player.getUUID(), null, new java.lang.ref.WeakReference<>(player));
            var owner = PartyApi.companionOwner(entity);
            return owner.map(uuid -> new Origin(entity.getUUID(), new Anchor(uuid, entity.level().dimension())))
                    .orElseGet(() -> new Origin(null, null));
        }

        LivingEntity find(ServerLevel level) {
            if (id == null) return null;
            if (anchor != null) return resolve(level.getServer(), id, anchor);
            var player = GlobalEventAudience.findLive(level, id);
            return originalPlayer == null || originalPlayer.get() == player ? player : null;
        }
    }

    static LivingEntity resolve(MinecraftServer server, UUID id, Anchor anchor) {
        if (anchor == null || id == null) return null;
        ServerLevel level = server.getLevel(anchor.dimension());
        var entity = level == null ? null : level.getEntity(id);
        // Global recipients can cross dimensions during the animation. Only inspect loaded entities.
        if (entity == null) for (ServerLevel other : server.getAllLevels()) {
            if (other != level && (entity = other.getEntity(id)) != null) break;
        }
        if (!(entity instanceof LivingEntity actor) || !eligible(actor, server)) return null;
        return PartyApi.companionOwner(actor).filter(anchor.owner()::equals).isPresent() ? actor : null;
    }

    static List<LivingEntity> resolve(ServerLevel level, Map<UUID, Anchor> captured) {
        List<LivingEntity> result = new ArrayList<>();
        captured.forEach((id, owner) -> {
            var actor = resolve(level.getServer(), id, owner);
            if (actor != null) result.add(actor);
        });
        return result;
    }

    private static boolean ready(LivingEntity actor) {
        if (!ActorAuthority.registered(actor)) return false;
        var owner = ActorAuthority.owner(actor);
        return owner != null && !EventAnimationLock.isAnimating(owner);
    }

    private static List<AstralEvent> pool(AstralEventTrigger source) {
        return AstralEventRegistry.publicPool().stream().filter(e -> !e.secretOnly() && e.allows(source)
                && AstralEventRegistry.isGlobalEvent(e.id())).toList();
    }

    @Override public boolean canDraw(LivingEntity actor, ItemStack stack) {
        return ready(actor) && !executing.contains(actor.getUUID()) && ticket(actor, stack)
                && !pool(AstralEventTrigger.ITEM_USE).isEmpty();
    }

    private boolean ticket(LivingEntity actor, ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(ModItems.EVENT_TICKET.get())
                && PlayerLikeTargets.ownsStack(actor, stack)
                && ModAttachments.actorDeadline(actor, QUESTION) <= actor.level().getGameTime()
                && remainingTicks(((ServerLevel) actor.level()).getServer()) == 0;
    }

    @Override public boolean draw(LivingEntity actor, ItemStack stack) {
        if (!ready(actor) || !executing.add(actor.getUUID())) return false;
        try {
            if (!ticket(actor, stack)) return false;
            var captured = capture((ServerLevel) actor.level(), actor);
            var events = pool(AstralEventTrigger.ITEM_USE);
            if (events.isEmpty() || !ready(actor) || !ticket(actor, stack)) return false;
            var handler = PlayerLikeTargets.find(actor);
            var event = AstralEventRegistry.pick(events, actor.getRandom());
            if (!launch(actor, event, AstralEventTrigger.ITEM_USE, captured)) return false;
            actor.getPersistentData().putLong(QUESTION, actor.level().getGameTime() + EventCardService.QUESTION_COOLDOWN_TICKS);
            stack.shrink(1);
            ActorAuthority.changed(handler, actor);
            return true;
        } finally {
            executing.remove(actor.getUUID());
        }
    }

    private static BaseSignItem fanny(LivingEntity actor) {
        if (!ready(actor) || !PlayerLikeTargets.supports(actor, PlayerLikeTargets.Capability.SIGNS)) return null;
        var stack = SignEquipCheck.findActiveSign(actor, ModItems.FANNY_SIGN.get());
        return stack.getItem() instanceof BaseSignItem sign ? sign : null;
    }

    private static boolean same(LivingEntity actor, Choice choice) {
        return PartyApi.companionOwner(actor).filter(choice.anchor().owner()::equals).isPresent();
    }

    @Override public boolean canOffer(LivingEntity actor) {
        var sign = fanny(actor);
        if (sign == null || executing.contains(actor.getUUID())) return false;
        var server = ((ServerLevel) actor.level()).getServer();
        var session = book(server).get(actor.getUUID());
        // The end-of-tick fallback owns an expired session, even if cooldown is already zero.
        if (session != null) return available(session.offer(), server.overworld().getGameTime()) && same(actor, session);
        return ActorSigns.remaining(actor, sign) == 0 && !pool(AstralEventTrigger.ACTIVE_SKILL).isEmpty();
    }

    @Override public Optional<Offer> offer(LivingEntity actor) {
        if (!canOffer(actor)) return Optional.empty();
        var id = actor.getUUID();
        var level = (ServerLevel) actor.level();
        var sessions = book(level.getServer());
        var previous = sessions.get(id);
        if (previous != null) return Optional.of(previous.offer());
        var sign = fanny(actor);
        if (sign == null) return Optional.empty();
        var pool = pool(AstralEventTrigger.ACTIVE_SKILL);
        if (pool.isEmpty()) return Optional.empty();
        var events = new ArrayList<AstralEvent>();
        for (int i = 0; i < EventChoiceManager.OPTION_COUNT; i++)
            events.add(AstralEventRegistry.pick(pool, actor.getRandom()));
        long expires = level.getServer().overworld().getGameTime() + EventChoiceManager.CHOICE_TIMEOUT_TICKS;
        var options = events.stream().map(e -> new Option(e.id().toString(), e.nameKey(),
                e.polarity(), e.defaultDurationTicks())).toList();
        var offer = new Offer(sequence.incrementAndGet(), expires, options);
        var anchor = new Anchor(PartyApi.companionOwner(actor).orElseThrow(), level.dimension());
        var choice = new Choice(anchor, offer, List.copyOf(events));
        sessions.put(id, choice);
        // Like the player's event chooser, revealing the pair activates the skill. Unloading cannot reroll it.
        ActorSigns.startCooldown(actor, sign);
        EventCardService.schedule(level.getServer().overworld(), EventChoiceManager.CHOICE_TIMEOUT_TICKS,
                world -> expire(world.getServer(), id, choice));
        return Optional.of(offer);
    }

    private void expire(MinecraftServer server, UUID id, Choice choice) {
        if (!book(server).remove(id, choice)) return;
        var actor = resolve(server, id, choice.anchor());
        if (actor == null || fanny(actor) == null) return;
        var allowed = pool(AstralEventTrigger.ACTIVE_SKILL);
        for (var event : choice.events()) {
            if (allowed.contains(event)) {
                triggerSkill(actor, event);
                return;
            }
        }
    }

    static boolean available(Offer offer, long now) {
        return now < offer.expiresAt();
    }

    static boolean selectable(Offer offer, long token, int index, long now) {
        return offer.token() == token && available(offer, now) && index >= 0 && index < offer.options().size();
    }

    @Override public boolean choose(LivingEntity actor, long token, int index) {
        if (fanny(actor) == null || executing.contains(actor.getUUID())) return false;
        var server = ((ServerLevel) actor.level()).getServer();
        var sessions = book(server);
        var choice = sessions.get(actor.getUUID());
        if (choice == null || !same(actor, choice)
                || !selectable(choice.offer(), token, index, server.overworld().getGameTime())) return false;
        var event = choice.events().get(index);
        if (!pool(AstralEventTrigger.ACTIVE_SKILL).contains(event) || !triggerSkill(actor, event)) return false;
        // triggerSkill guards re-entry. Starting the animation can already have cleared this session.
        sessions.remove(actor.getUUID(), choice);
        return true;
    }

    private boolean triggerSkill(LivingEntity actor, AstralEvent event) {
        if (!executing.add(actor.getUUID())) return false;
        try {
            var captured = capture((ServerLevel) actor.level(), actor);
            return fanny(actor) != null && launch(actor, event, AstralEventTrigger.ACTIVE_SKILL, captured);
        } finally {
            executing.remove(actor.getUUID());
        }
    }

    private static boolean launch(LivingEntity actor, AstralEvent event, AstralEventTrigger source,
                                  Map<UUID, Anchor> captured) {
        var level = (ServerLevel) actor.level();
        var sourceId = actor.getUUID();
        if (resolve(level.getServer(), sourceId, captured.get(sourceId)) != actor
                || !event.allows(source) || !AstralEventRegistry.enabled(event)) return false;
        var players = GlobalEventAudience.collect(level, null);
        if (players.isEmpty() || source == AstralEventTrigger.ITEM_USE
                && !GlobalEventGate.acquireAt(level.getGameTime(), event.defaultDurationTicks())) return false;
        var rewards = new AstralEventSystem();
        EventCardService.showThenRun(level, players, event, 0, world -> {
            var targets = GlobalEventAudience.resolve(world, players, true);
            var companions = resolve(world, captured);
            var trigger = resolve(world.getServer(), sourceId, captured.get(sourceId));
            // The event was already revealed. Losing the source forfeits only source-specific effects.
            if (source == AstralEventTrigger.ACTIVE_SKILL && trigger != null
                    && SignEquipCheck.findActiveSign(trigger, ModItems.FANNY_SIGN.get()).isEmpty()) trigger = null;
            if (targets.isEmpty() && companions.isEmpty()) return;
            deliver(rewards, trigger, event, source, targets, companions);
            EventCardService.playTriggerSounds(livePlayers(targets), event);
        });
        return true;
    }

    // A respawn before the animation ends is resolved by UUID. Once effects begin,
    // never transfer the old body's effects or observer callbacks to its replacement.
    static List<Player> livePlayers(List<Player> players) {
        return players.stream().filter(ActorAuthority::live).toList();
    }

    static void deliver(AstralEventSystem rewards, LivingEntity trigger, AstralEvent event, AstralEventTrigger source,
                        List<Player> targets, List<LivingEntity> companions) {
        // A dimension transfer may replace a non-player entity. Resolve only the original recipients.
        Map<UUID, UUID> owners = new LinkedHashMap<>();
        for (var companion : companions)
            PartyApi.companionOwner(companion).ifPresent(owner -> owners.put(companion.getUUID(), owner));
        var applied = new ArrayList<LivingEntity>();
        CardGivenHooks.withEventAudience(true, targets, () -> {
            for (Player player : targets) {
                if (!ActorAuthority.live(player)) continue;
                if (event.timed()) EventTimerStore.start(player, event.id(), event.defaultDurationTicks());
                event.effect().applyFrom((ServerLevel) player.level(), current(trigger, owners), player, event, source, 0);
            }
            // Each effect may synchronously change the next recipient's owner, dimension or eligibility.
            for (var previous : companions) {
                var actor = current(previous, owners);
                if (actor == null) continue;
                try {
                    CompanionEvents.apply(current(trigger, owners), actor, event);
                    applied.add(actor);
                } catch (RuntimeException failure) {
                    LOGGER.error("Companion event {} failed for {}", event.id(), actor.getUUID(), failure);
                }
            }
            EventEffects.afterGlobal(current(trigger, owners), event,
                    livePlayers(targets), recipients(applied, owners));
        });
        rewards.applyGlobalBonus(current(trigger, owners), targets, recipients(applied, owners));
        settled(rewards, current(trigger, owners), event, source, livePlayers(targets), recipients(applied, owners));
    }

    private static List<LivingEntity> recipients(List<LivingEntity> applied, Map<UUID, UUID> owners) {
        var result = new ArrayList<LivingEntity>();
        for (var previous : applied) {
            var actor = current(previous, owners);
            if (actor != null) result.add(actor);
        }
        return result;
    }

    private static LivingEntity current(LivingEntity previous, Map<UUID, UUID> owners) {
        if (previous == null) return null;
        if (previous instanceof Player) return ActorAuthority.live(previous) ? previous : null;
        UUID owner = owners.get(previous.getUUID());
        return owner == null ? null : afterEffect(previous, owner);
    }

    private static LivingEntity afterEffect(LivingEntity previous, UUID owner) {
        var server = ((ServerLevel) previous.level()).getServer();
        if (eligible(previous, server))
            return PartyApi.companionOwner(previous).filter(owner::equals).isPresent() ? previous : null;
        if (previous.getRemovalReason() != net.minecraft.world.entity.Entity.RemovalReason.CHANGED_DIMENSION) return null;
        for (ServerLevel level : server.getAllLevels()) {
            if (level == previous.level()) continue;
            if (level.getEntity(previous.getUUID()) instanceof LivingEntity actor && eligible(actor, server)
                    && actor.getType() == previous.getType()
                    && PartyApi.companionOwner(actor).filter(owner::equals).isPresent()) return actor;
        }
        return null;
    }

    static void settled(AstralEventSystem rewards, LivingEntity triggerer, AstralEvent event, AstralEventTrigger source,
                        List<Player> players, List<LivingEntity> companions) {
        if (INSTANCE.listeners.isEmpty()) return;
        List<LivingEntity> targets = new ArrayList<>(players);
        targets.addAll(companions);
        var dispatch = new Dispatch(rewards.instanceId(), event.id().toString(), source, triggerer, targets);
        for (var listener : INSTANCE.listeners) {
            try {
                listener.accept(dispatch);
            } catch (RuntimeException failure) {
                LOGGER.error("Global event observer failed", failure);
            }
        }
    }
}
