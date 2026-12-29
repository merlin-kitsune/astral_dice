package com.merlinkitsune.astral_dice.party;

import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.starengine.api.astral.CompanionResources.Enhancement;
import com.merlinkitsune.starengine.api.astral.CompanionResources.Tokens;
import java.util.function.BooleanSupplier;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.resource.ResourceConversion;
import com.merlinkitsune.starengine.api.party.PartyApi.Change;
import com.merlinkitsune.starengine.api.party.PartyApi.Team;
import com.merlinkitsune.starengine.party.PartyBook;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.*;
import static com.merlinkitsune.astral_dice.party.TokenLedger.Group;

/** Server-only wallet facade. No global player cache and no implicit link to the owner's maid. */
public final class TokenWallet {
    private final PartyBook book;
    private final TokenLedger ledger;
    private final Map<UUID, TokenProtocol.View> sent = new HashMap<>();
    private final Map<UUID, Long> requests = new HashMap<>();
    private boolean changed = true;

    TokenWallet(PartySave save, Runnable persist) {
        book = save.book();
        ledger = save.ledger();
        ledger.attach(() -> { persist.run(); changed = true; });
    }

    private static TokenWallet of(LivingEntity entity) {
        MinecraftServer server = ((ServerLevel) entity.level()).getServer();
        if (!server.isSameThread()) throw new IllegalStateException("Token transactions require the server thread");
        return PartyStorage.get(server).manager.tokens;
    }

    public static boolean isAiSign(ItemStack stack) {
        return !stack.isEmpty() && switch (BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()) {
            case "astral_dice:deepseek_sign", "astral_dice:claude_sign",
                 "astral_dice:gpt_sign", "astral_dice:gemini_sign" -> true;
            default -> false;
        };
    }

    private static Group group(Team team) { return new Group(team.id(), team.members()); }
    private Group group(UUID user) {
        Team team = book.of(user);
        return team == null ? Group.solo(user) : group(team);
    }

    void changed(Change change) {
        switch (change.command().action()) {
            case CREATE, ACCEPT -> ledger.join(group(change.after()), change.actor());
            case LEAVE, KICK, DISBAND -> {
                if (change.after() == null) {
                    Group closing = group(change.before());
                    int remainder = ledger.disband(closing);
                    if (remainder > 0) org.slf4j.LoggerFactory.getLogger(TokenWallet.class).info(
                            "Token settlement for disbanded party {} ({} members): {} unallocated after equal shares and caps",
                            closing.id(), closing.members().size(), remainder);
                } else ledger.leave(group(change.after()), change.before().members().stream()
                        .filter(member -> !change.after().members().contains(member)).findFirst().orElseThrow());
            }
            default -> { }
        }
    }

    private boolean refresh(ServerPlayer player) {
        UUID user = player.getUUID();
        boolean visible = isAiSign(BaseSignItem.equippedSignStack(player));
        if (visible != ledger.wearing(user)) ledger.equip(group(user), user, visible);
        return visible;
    }

    public static TokenLedger.Dragon dragon(ServerPlayer player) {
        return dragon((LivingEntity) player);
    }
    public static TokenLedger.Dragon dragon(LivingEntity entity) {
        return of(entity).ledger.dragon(entity.getUUID());
    }
    public static void setDragon(ServerPlayer player, TokenLedger.Dragon state) {
        setDragon((LivingEntity) player, state);
    }
    public static void setDragon(LivingEntity entity, TokenLedger.Dragon state) {
        of(entity).ledger.setDragon(entity.getUUID(), state);
    }
    public static long now(ServerPlayer player) { return now((LivingEntity) player); }
    public static long now(LivingEntity entity) { return entity.level().getGameTime(); }
    public static long generation(ServerPlayer player) { return of(player).ledger.generation(player.getUUID()); }
    public static long generation(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) return generation(player);
        ServerPlayer owner = ActorAuthority.owner(entity);
        return owner == null ? -1L : of(owner).ledger.generation(owner.getUUID());
    }
    public static long clock(ServerPlayer player, String key) { return clock((LivingEntity) player, key); }
    public static long clock(LivingEntity entity, String key) { return of(entity).ledger.clock(entity.getUUID(), key); }
    public static void setClock(ServerPlayer player, String key, long end) {
        setClock((LivingEntity) player, key, end);
    }
    public static void setClock(LivingEntity entity, String key, long end) {
        of(entity).ledger.setClock(entity.getUUID(), key, end);
    }

    public static TokenLedger.Balance balance(ServerPlayer player) {
        TokenWallet w = of(player);
        w.refresh(player);
        return w.ledger.balance(w.group(player.getUUID()), player.getUUID());
    }

    public static void starlight(LivingEntity entity, int reward) {
        if (reward <= 0) return;
        if (entity instanceof ServerPlayer player) credit(player, reward);
        else creditCompanion(entity, reward);
    }

    public static void equipment(LivingEntity entity, int flag, int actual) {
        if (entity instanceof ServerPlayer player && of(player).ledger.markEquipment(player.getUUID(), flag))
            starlight(player, actual);
    }

    public static int credit(ServerPlayer player, int amount) {
        TokenWallet w = of(player);
        if (!w.refresh(player) || !CurioSlotUtil.hasDiceEquipped(player)) return 0;
        int credited = w.ledger.credit(w.group(player.getUUID()), player.getUUID(), amount);
        if (credited > 0) Adv.step(player, "n22", "earned");
        return credited;
    }

    /** Re-check all online contributions immediately. Offline members keep normal party semantics. */
    private Group refreshTeam(ServerPlayer owner) {
        var team = group(owner.getUUID());
        var players = ((ServerLevel) owner.level()).getServer().getPlayerList();
        for (UUID id : team.members()) {
            var member = players.getPlayer(id);
            if (member != null) refresh(member);
        }
        return team;
    }

    private static boolean qualifies(LivingEntity actor) {
        return ActorAuthority.registered(actor) && CurioSlotUtil.hasDiceEquipped(actor)
                && PlayerLikeTargets.supports(actor, PlayerLikeTargets.Capability.SIGNS)
                && isAiSign(BaseSignItem.equippedSignStack(actor));
    }

    /** Registers a qualified AI-sign companion so it contributes +30 Token capacity to its owner. */
    public static void equipCompanion(LivingEntity actor) {
        if (actor == null || actor instanceof Player || !(actor.level() instanceof ServerLevel level)) return;
        MinecraftServer server = level.getServer();
        if (!server.isSameThread() || !qualifies(actor)) return;
        UUID ownerId = com.merlinkitsune.starengine.api.party.PartyApi.companionOwner(actor).orElse(null);
        if (ownerId == null) return;
        TokenWallet wallet = PartyStorage.get(server).manager.tokens;
        UUID companionId = actor.getUUID();
        UUID previousOwner = wallet.ledger.companionOwnerOf(companionId);
        if (previousOwner != null && !previousOwner.equals(ownerId)) {
            wallet.ledger.unequipCompanion(wallet.group(previousOwner), previousOwner, companionId);
        }
        wallet.ledger.equipCompanion(wallet.group(ownerId), ownerId, companionId);
    }

    /** Removes a companion's +30 Token capacity contribution and discards overflow directly without freezing. */
    public static void unequipCompanion(LivingEntity actor) {
        if (actor == null || actor instanceof Player || !(actor.level() instanceof ServerLevel level)) return;
        unequipCompanionById(level.getServer(), actor.getUUID());
    }

    public static void unequipCompanionById(MinecraftServer server, UUID companionId) {
        if (server == null || companionId == null || !server.isSameThread()) return;
        TokenWallet wallet = PartyStorage.get(server).manager.tokens;
        UUID trackedOwner = wallet.ledger.companionOwnerOf(companionId);
        if (trackedOwner != null) {
            wallet.ledger.unequipCompanion(wallet.group(trackedOwner), trackedOwner, companionId);
        }
    }

    public static void companionBudget(ServerPlayer owner, int remaining) {
        if (!ActorAuthority.live(owner)) throw new IllegalStateException("Expected an online owner");
        of(owner).ledger.companionBudget(owner.getUUID(), remaining);
    }

    public static int companionBudget(ServerPlayer owner) {
        // A connected spectator can inspect the persisted limit, but cannot authorize a payment.
        if (owner == null || !(owner.level() instanceof ServerLevel level) || !level.getServer().isSameThread()
                || level.getServer().getPlayerList().getPlayer(owner.getUUID()) != owner) return 0;
        return of(owner).ledger.companionBudget(owner.getUUID());
    }

    public static Optional<Tokens> companionBalance(LivingEntity actor) {
        var owner = ActorAuthority.owner(actor);
        if (owner == null) return Optional.empty();
        if (qualifies(actor)) equipCompanion(actor);
        var wallet = of(owner);
        var group = wallet.refreshTeam(owner);
        var b = wallet.ledger.balance(group, owner.getUUID());
        return Optional.of(new Tokens(owner.getUUID(), b.own(), b.ownFrozen(), b.capacity(),
                b.available(), qualifies(actor) && wallet.ledger.canCredit(group, b)));
    }

    public static int creditCompanion(LivingEntity actor, int amount) {
        if (amount < 1 || !qualifies(actor)) return 0;
        var owner = ActorAuthority.owner(actor);
        if (owner == null) return 0;
        equipCompanion(actor);
        var wallet = of(owner);
        UUID id = owner.getUUID();
        return wallet.ledger.companionCredit(wallet.refreshTeam(owner), id, amount);
    }

    public static boolean canEnhanceCompanion(LivingEntity actor, Enhancement kind) {
        return canEnhanceCompanion(actor, kind, 0);
    }

    public static boolean canEnhanceCompanion(LivingEntity actor, Enhancement kind, int guaranteed) {
        var owner = ActorAuthority.owner(actor);
        if (kind == null || owner == null || !qualifies(actor)) return false;
        equipCompanion(actor);
        var wallet = of(owner);
        UUID id = owner.getUUID();
        return wallet.ledger.canEnhanceCompanion(wallet.refreshTeam(owner), id,
                kind == Enhancement.ACTIVE, now(owner), guaranteed);
    }

    public static boolean enhanceCompanion(LivingEntity actor, Enhancement kind, BooleanSupplier effect) {
        return enhanceCompanion(actor, kind, 0, effect);
    }

    public static boolean enhanceCompanion(LivingEntity actor, Enhancement kind, int guaranteed, BooleanSupplier effect) {
        var owner = ActorAuthority.owner(actor);
        if (kind == null || effect == null || owner == null || !qualifies(actor)) return false;
        equipCompanion(actor);
        var wallet = of(owner);
        UUID id = owner.getUUID();
        return wallet.ledger.enhanceCompanion(wallet.refreshTeam(owner), id,
                kind == Enhancement.ACTIVE, now(owner), guaranteed, effect, () -> wallet.group(id));
    }

    public static int creditActor(LivingEntity actor, int amount) {
        if (actor instanceof ServerPlayer player) return credit(player, amount);
        return creditCompanion(actor, amount);
    }

    public static boolean canPayActor(LivingEntity actor, boolean active, int guaranteed) {
        if (actor instanceof ServerPlayer player) return canPay(player, active, guaranteed);
        return canEnhanceCompanion(actor, active ? Enhancement.ACTIVE : Enhancement.PASSIVE, guaranteed);
    }

    public static boolean payActor(LivingEntity actor, boolean active, int guaranteed) {
        if (actor instanceof ServerPlayer player) return pay(player, active, guaranteed);
        return enhanceCompanion(actor, active ? Enhancement.ACTIVE : Enhancement.PASSIVE, guaranteed, () -> true);
    }

    public static boolean canPay(ServerPlayer player, boolean active, int guaranteed) {
        TokenWallet w = of(player);
        return w.refresh(player) && CurioSlotUtil.hasDiceEquipped(player)
                && w.ledger.canPay(w.group(player.getUUID()), player.getUUID(), active, now(player), guaranteed);
    }

    public static TokenLedger.Reservation reserveActive(ServerPlayer player) {
        TokenWallet w = of(player);
        if (!w.refresh(player) || !CurioSlotUtil.hasDiceEquipped(player)) return null;
        UUID id = player.getUUID();
        return w.ledger.reserveActive(w.group(id), id, now(player));
    }

    public static boolean pay(ServerPlayer player, boolean active, int guaranteed) {
        TokenWallet w = of(player);
        boolean paid = w.refresh(player) && CurioSlotUtil.hasDiceEquipped(player)
                && w.ledger.pay(w.group(player.getUUID()), player.getUUID(), active, now(player), guaranteed);
        if (paid) enhanced(player);
        return paid;
    }

    public static void enhanced(ServerPlayer player) {
        if (Adv.has(player, "n22", "earned")) Adv.award(player, "n22");
    }

    static void handle(ServerPlayer player, TokenProtocol.Request request) {
        TokenWallet w = of(player);
        UUID id = player.getUUID();
        long now = now(player);
        if (((ServerLevel) player.level()).getServer().getPlayerList().getPlayer(id) != player
                || !player.isAlive() || player.isSpectator() || w.requests.getOrDefault(id, -1L) == now) return;
        w.requests.put(id, now);
        w.refresh(player);
        if (!w.ledger.visible(id) || request.generation() != w.ledger.generation(id)) return;
        Group party = w.group(id);
        TokenLedger.Balance b = w.ledger.balance(party, id);
        switch (request.action()) {
            case ACTIVE_ON, ACTIVE_OFF -> w.ledger.configure(id, request.action() == TokenProtocol.Action.ACTIVE_ON, b.passive());
            case PASSIVE_ON, PASSIVE_OFF -> w.ledger.configure(id, b.active(), request.action() == TokenProtocol.Action.PASSIVE_ON);
            case EXCHANGE -> {
                int coins = w.ledger.exchange(party, id, now, TokenLedger.EXCHANGE_LIMIT);
                if (coins > 0) {
                    ResourceConversion.giveItem(player, new ItemStack(ModItems.STAR_COIN.get(), coins));
                    player.sendSystemMessage(Component.translatable("token.astral_dice.redeemed", coins));
                } else player.sendSystemMessage(Component.translatable(
                        now < b.exchangeUntil() ? "token.astral_dice.wait" : "token.astral_dice.insufficient"));
            }
        }
    }

    void reset(UUID viewer) {
        sent.remove(viewer);
        requests.remove(viewer);
        changed = true;
    }

    void tick(MinecraftServer server) {
        var players = server.getPlayerList().getPlayers();
        // Process every equipment delta before publishing the shared balance.
        for (ServerPlayer player : players) refresh(player);
        if (!changed) return;
        changed = false;
        for (ServerPlayer player : players) {
            UUID user = player.getUUID();
            boolean visible = ledger.visible(user);
            if ((!visible && !sent.containsKey(user)) || !PartyWire.tokensAvailable(player)) continue;
            var next = new TokenProtocol.View(user, ledger.generation(user), visible, ledger.balance(group(user), user));
            var previous = visible ? sent.put(user, next) : sent.remove(user);
            if (!next.equals(previous)) PartyWire.sendToken(player, next);
        }
    }
}
