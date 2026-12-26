package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.astral_dice.effect.AiEffect;
import com.merlinkitsune.astral_dice.item.FriendlyHealing;
import com.merlinkitsune.astral_dice.item.MaidHealing;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.TransferRewards;
import com.merlinkitsune.astral_dice.network.ChatNotices;
import com.merlinkitsune.astral_dice.party.TokenWallet;
import com.merlinkitsune.starengine.api.party.PartyApi;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.starengine.economy.StarEngineEconomy;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.*;
import static com.merlinkitsune.astral_dice.item.sign.AiSignRuntime.*;

/** A single order can have different issuer/recipient, but shares only two payouts. */
public final class Outsourcing {
    public static final int DURATION = 2400, BONUS_TICKS = 1200, ADVANCE = 3, PERFORMANCE = 3;
    public static final int HITS = 3, WALK_CM = 10_000, PAYOUTS = 2, DIE = 6;
    public static final int MEAL_SELF = 1, MEAL_GIFT = 3, MEAL_INTERVAL = 1200, DISCOUNT = 2;
    public static final int DISCOUNT_TICKS = 1200, EARLY_BONUS = 2, FIRST_REWARD = 1, FINAL_REWARD = 2;
    static final double MAX_WALK_STEP_BLOCKS = 2.5;
    private static final String BONUS_UNTIL = "performance.until", BONUS_POWER = "performance.power";

    static final class Progress {
        int hits, cm, paid;
        boolean hit() {
            if (++hits < HITS) return false;
            hits -= HITS;
            return true;
        }
        boolean walk(int delta) {
            cm += Math.max(0, delta);
            if (cm < WALK_CM) return false;
            cm -= WALK_CM;
            return true;
        }
    }

    // A party can stay the same while a companion's wallet changes hands.
    record OrderOwners(UUID issuer, UUID recipient) {
        boolean matches(UUID currentIssuer, UUID currentRecipient) {
            return Objects.equals(issuer, currentIssuer) && Objects.equals(recipient, currentRecipient);
        }

        static boolean available(LivingEntity actor, UUID expected) {
            if (actor instanceof ServerPlayer) return true;
            if (expected == null) return !MaidHealing.isMaid(actor);
            var owner = ActorAuthority.owner(actor);
            return owner != null && expected.equals(owner.getUUID());
        }
    }

    static boolean canUseOrderWallet(LivingEntity actor) {
        return OrderOwners.available(actor, PartyRelations.companionOwner(actor));
    }

    private static final class Order {
        final LivingEntity issuer, recipient;
        final long deadline;
        final int bonus;
        final boolean teamScoped;
        final OrderOwners owners;
        final Progress progress = new Progress();
        boolean paidByCard;
        int hitsAfterCard;
        LivingEntity permit, dragon;
        int lastWalk;
        Vec3 lastPos;
        ResourceKey<Level> lastDim;
        double cmCarry;
        Order(LivingEntity issuer, LivingEntity recipient, int bonus) {
            this.issuer = issuer;
            this.recipient = recipient;
            this.bonus = bonus;
            this.teamScoped = PartyRelations.hasTeam(issuer);
            this.owners = new OrderOwners(PartyRelations.companionOwner(issuer), PartyRelations.companionOwner(recipient));
            deadline = TokenWallet.now(issuer) + DURATION;
            if (recipient instanceof ServerPlayer sp) {
                lastWalk = walked(sp);
            } else {
                lastPos = recipient.position();
                lastDim = recipient.level().dimension();
            }
        }
        private boolean walletAvailable() {
            return owners.matches(PartyRelations.companionOwner(issuer), PartyRelations.companionOwner(recipient))
                    && OrderOwners.available(issuer, owners.issuer())
                    && OrderOwners.available(recipient, owners.recipient());
        }

        boolean valid() {
            return TokenWallet.now(issuer) < deadline && live(issuer)
                    && (issuer != recipient || active(issuer, ModItems.DEEPSEEK_SIGN.get()))
                    && live(recipient) && walletAvailable() && (!teamScoped || together(issuer, recipient)) && AiEffect.ORDER.has(recipient);
        }
    }

    private record Offer(LivingEntity payer, UUID payerOwnerId, long expires, long generation, long buyerGeneration) {}
    private final Map<UUID, Order> issued = new HashMap<>(), accepted = new HashMap<>();
    private final Map<LivingEntity, Long> bonuses = new HashMap<>();
    private final Map<ServerPlayer, Offer> offers = new HashMap<>();
    private record Meal(net.minecraft.world.item.Item food, int hunger) {}
    private final Map<ServerPlayer, Meal> eating = new HashMap<>();

    public static int advance(ItemStack stack) { return SignSkillUpgrade.DEEPSEEK_ADVANCE.value(stack, ADVANCE); }
    public static int bonus(ItemStack stack) { return SignSkillUpgrade.DEEPSEEK_BONUS.value(stack, PERFORMANCE); }
    private static int walked(ServerPlayer p) { return p.getStats().getValue(Stats.CUSTOM.get(Stats.WALK_ONE_CM)); }

    static int walkStepCm(double dx, double dz, boolean passenger, boolean sameDim, double[] carry) {
        if (passenger || !sameDim) return 0;
        double dist = Math.hypot(dx, dz);
        if (!Double.isFinite(dist) || dist <= 0.0 || dist > MAX_WALK_STEP_BLOCKS) return 0;
        double total = carry[0] + dist * 100.0;
        int cm = (int) total;
        carry[0] = total - cm;
        return cm;
    }

    static boolean sameWalletIds(UUID a, UUID b) {
        return a != null && a.equals(b);
    }

    private static boolean sameWallet(LivingEntity a, LivingEntity b) {
        if (a == null || b == null) return false;
        if (a == b) return true;
        UUID pa = a instanceof Player ? a.getUUID() : PartyRelations.principalId(a);
        UUID pb = b instanceof Player ? b.getUUID() : PartyRelations.principalId(b);
        return sameWalletIds(pa, pb);
    }

    boolean isAccepted(LivingEntity actor) {
        return actor != null && accepted.containsKey(actor.getUUID());
    }

    static boolean busy(LivingEntity p) { return p != null && !p.level().isClientSide() && get(p).orders.accepted.containsKey(p.getUUID()); }
    static boolean issued(LivingEntity p) {
        if (p == null || p.level().isClientSide()) return false;
        Order o = get(p).orders.issued.get(p.getUUID());
        return o != null && o.valid();
    }

    static int remainingOrderTicks(LivingEntity issuer) {
        if (issuer == null || issuer.level().isClientSide()) return 0;
        Order o = get(issuer).orders.issued.get(issuer.getUUID());
        if (o == null || !o.valid()) return 0;
        return (int) Math.max(1L, Math.min(Integer.MAX_VALUE, o.deadline - TokenWallet.now(issuer)));
    }

    /** 只有派单预付和带薪干饭赠币算转账。外包的两次掷骰结算不触发转账奖励。 */
    private static void giftCoins(ServerPlayer giver, ServerPlayer recipient, int amount) {
        if (amount <= 0) return;
        coins(recipient, amount);
        TransferRewards.onTransfer(giver, recipient, amount);
    }

    private static void giftCoinsActor(LivingEntity giver, LivingEntity recipient, int amount) {
        if (amount <= 0) return;
        if (giver instanceof ServerPlayer p && recipient instanceof ServerPlayer q) {
            giftCoins(p, q, amount);
            return;
        }
        coins(recipient, amount);
    }

    static boolean start(ServerPlayer issuer, ServerPlayer recipient, ItemStack stack) {
        Outsourcing s = get(issuer).orders;
        Order existing = s.issued.get(issuer.getUUID());
        if (existing != null) {
            if (existing.valid()) return false;
            s.finish(existing);
        }
        if (!live(recipient) || busy(recipient) || !AiEffect.ORDER.grant(recipient, DURATION, 1, issuer)) return false;
        Order order = new Order(issuer, recipient, bonus(stack));
        s.issued.put(issuer.getUUID(), order);
        s.accepted.put(recipient.getUUID(), order);
        int advanceCoins = advance(stack);
        giftCoins(issuer, recipient, advanceCoins);
        ChatNotices.sendToOther(issuer, recipient, "msg.astral_dice.deepseek_order_received",
                issuer.getDisplayName(), advanceCoins);
        if (TokenWallet.pay(issuer, true, 0)) {
            s.giveBonus(issuer, EARLY_BONUS);
            if (issuer != recipient) s.giveBonus(recipient, EARLY_BONUS);
        }
        order.permit = Permissions.link(issuer, recipient);
        return true;
    }

    static boolean startOrder(LivingEntity issuer, LivingEntity recipient, ItemStack stack) {
        if (issuer instanceof ServerPlayer sp && recipient instanceof ServerPlayer sr) {
            return start(sp, sr, stack);
        }
        Outsourcing s = get(issuer).orders;
        Order existing = s.issued.get(issuer.getUUID());
        if (existing != null) {
            if (existing.valid()) return false;
            s.finish(existing);
        }
        if (!live(issuer) || !live(recipient) || busy(recipient)) return false;
        // Snapshot before granting the effect: effect listeners may transfer a companion.
        Order order = new Order(issuer, recipient, bonus(stack));
        if (!order.walletAvailable() || !AiEffect.ORDER.grant(recipient, DURATION, 1, issuer)) return false;
        if (!order.walletAvailable()) {
            AiEffect.ORDER.clear(recipient);
            return false;
        }
        var owner = ActorAuthority.owner(recipient);
        s.issued.put(issuer.getUUID(), order);
        s.accepted.put(recipient.getUUID(), order);
        int advanceCoins = advance(stack);
        // The maid receives the order. The advance goes to its real wallet holder,
        // using the same transfer hooks (including the self-wallet exclusion) as a player.
        if (issuer instanceof ServerPlayer sender && owner != null) giftCoins(sender, owner, advanceCoins);
        else giftCoinsActor(issuer, recipient, advanceCoins);
        ChatNotices.sendToOther(issuer, recipient, "msg.astral_dice.deepseek_order_received",
                issuer.getDisplayName(), advanceCoins);
        if (!order.walletAvailable()) {
            s.finish(order);
            return true; // The advance was already paid.
        }
        if (TokenWallet.payActor(issuer, true, 0)) {
            s.giveBonus(issuer, EARLY_BONUS);
            if (issuer != recipient) s.giveBonus(recipient, EARLY_BONUS);
        }
        order.permit = Permissions.link(issuer, recipient);
        return true;
    }

    static boolean formal(LivingEntity p) {
        return TokenWallet.clock(p, BONUS_UNTIL) > TokenWallet.now(p) && TokenWallet.clock(p, BONUS_POWER) >= PERFORMANCE;
    }

    private static void apply(LivingEntity p, int amount) {
        DiceCombatModifiers.setAttackPowerBonus(p, "deepseek_performance", amount);
        DiceCombatModifiers.setDefenseArmorBonus(p, "deepseek_performance", amount);
    }

    static void restoreBonus(LivingEntity p) {
        long end = TokenWallet.clock(p, BONUS_UNTIL);
        if (end <= TokenWallet.now(p)) {
            apply(p, 0);
            return;
        }
        get(p).orders.bonuses.put(p, end);
        apply(p, (int) TokenWallet.clock(p, BONUS_POWER));
    }

    private void giveBonus(LivingEntity p, int amount) {
        if (amount == EARLY_BONUS && formal(p)) return;
        long end = TokenWallet.now(p) + BONUS_TICKS;
        bonuses.put(p, end);
        TokenWallet.setClock(p, BONUS_UNTIL, end);
        TokenWallet.setClock(p, BONUS_POWER, amount);
        apply(p, amount);
    }

    private void finish(Order o) {
        if (!issued.remove(o.issuer.getUUID(), o)) return;
        accepted.remove(o.recipient.getUUID(), o);
        AiEffect.ORDER.clear(o.recipient);
        if (o.issuer instanceof ServerPlayer sp) SignActiveLockMachine.finishTimedSign(sp, DeepseekSignItem.SIGN_ID);
    }

    private void settle(Order o) {
        if (!o.valid()) { finish(o); return; }
        if (o.progress.paid >= PAYOUTS) return;
        boolean complete = ++o.progress.paid == PAYOUTS;
        int roll = o.issuer.getRandom().nextInt(DIE) + 1;
        int complement = DIE + 1 - roll;
        coins(o.recipient, roll);
        FriendlyHealing.healWithoutBadge(o.issuer, o.recipient, complement);
        ChatNotices.sendToOther(o.issuer, o.recipient, "msg.astral_dice.deepseek_order_settled",
                o.issuer.getDisplayName(), roll);
        // Payment and healing callbacks may have changed ownership since valid().
        if (!o.walletAvailable()) { finish(o); return; }
        if (o.issuer != o.recipient && !sameWallet(o.issuer, o.recipient)) coins(o.issuer, complement);
        if (!o.walletAvailable()) { finish(o); return; }
        if (o.issuer instanceof ServerPlayer sp) TokenWallet.credit(sp, complete ? FINAL_REWARD : FIRST_REWARD);
        else TokenWallet.creditCompanion(o.issuer, complete ? FINAL_REWARD : FIRST_REWARD);
        GeminiSkill.relay(o.recipient);
        if (complete) {
            giveBonus(o.issuer, o.bonus);
            if (o.issuer != o.recipient) giveBonus(o.recipient, o.bonus);
            finish(o);
        }
    }

    public static void usedCard(LivingEntity p) {
        if (p == null || p.level().isClientSide()) return;
        Outsourcing s = get(p).orders;
        Order o = s.accepted.get(p.getUUID());
        if (o != null) {
            o.paidByCard = o.progress.paid == 0 && o.issuer == p;
            s.settle(o);
        }
    }

    static void combatHit(LivingEntity p) {
        Outsourcing s = get(p).orders;
        Order o = s.accepted.get(p.getUUID());
        if (o == null || !o.valid()) return;
        if (o.paidByCard) o.hitsAfterCard++;
        if (o.progress.hit()) {
            s.settle(o);
            if (p instanceof ServerPlayer sp && o.paidByCard && o.hitsAfterCard == HITS && o.progress.paid == PAYOUTS)
                Adv.award(sp, "h07");
        }
    }

    static void dragonRelay(LivingEntity dragon, LivingEntity recipient) {
        Order o = get(recipient).orders.accepted.get(recipient.getUUID());
        if (o != null && o.valid() && o.permit != null && o.issuer != recipient
                && active(recipient, ModItems.GEMINI_SIGN.get())
                && dragon instanceof ServerPlayer sp && recipient instanceof ServerPlayer sr
                && Adv.teammates(sp, sr))
            o.dragon = dragon;
    }

    static void relayUsed(LivingEntity recipient) {
        Order o = get(recipient).orders.accepted.get(recipient.getUUID());
        if (o == null || o.dragon == null || !o.valid()) return;
        if (!(o.issuer instanceof ServerPlayer p1) || !(o.permit instanceof ServerPlayer p2)
                || !(o.dragon instanceof ServerPlayer p3) || !(recipient instanceof ServerPlayer p4)) return;
        if (java.util.Set.copyOf(java.util.List.of(p1, p2, p3, p4)).size() != 4
                || !Adv.teammates(p4, p1) || !Adv.teammates(p4, p2)
                || !Adv.teammates(p4, p3) || !live(p3) || !live(p2)) return;
        for (var who : java.util.List.of(p1, p2, p3, p4)) Adv.award(who, "h11");
    }

    void cancelIssued(LivingEntity p) {
        Order o = issued.get(p.getUUID());
        if (o != null && (o.recipient == p || !live(p))) finish(o);
        if (p instanceof ServerPlayer sp) eating.remove(sp);
        offers.entrySet().removeIf(e -> e.getValue().payer == p && sameWallet(p, e.getKey()));
    }

    void cancelPlayer(ServerPlayer p) {
        Order issuedOrder = issued.get(p.getUUID());
        if (issuedOrder != null) finish(issuedOrder);
        cancelIssued(p);
        Order o = accepted.get(p.getUUID());
        if (o != null) finish(o);
        offers.remove(p);
        offers.values().removeIf(offer -> offer.payer == p);
        bonuses.remove(p);
        if (!p.isAlive()) {
            TokenWallet.setClock(p, BONUS_UNTIL, 0);
            apply(p, 0);
        }
    }

    public static void startEating(ServerPlayer p, ItemStack food) {
        if (active(p, ModItems.DEEPSEEK_SIGN.get()))
            get(p).orders.eating.put(p, new Meal(food.getItem(), p.getFoodData().getFoodLevel()));
    }

    public static void cancelEating(ServerPlayer p) {
        get(p).orders.eating.remove(p);
    }

    public static void finishEating(ServerPlayer p, ItemStack consumed) {
        Meal before = get(p).orders.eating.remove(p);
        if (before != null && consumed.is(before.food) && p.getFoodData().getFoodLevel() > before.hunger) meal(p);
    }

    static void meal(ServerPlayer p) {
        if (!active(p, ModItems.DEEPSEEK_SIGN.get())) return;
        long now = TokenWallet.now(p);
        if (now < TokenWallet.clock(p, "meal")) return;
        TokenWallet.setClock(p, "meal", now + MEAL_INTERVAL);
        coins(p, MEAL_SELF);
        var recipient = online(p).stream().filter(q -> supports(p, q))
                .min(Comparator.comparingLong((ServerPlayer q) -> StarEngineEconomy.getBalance(q))
                        .thenComparing(q -> q == p).thenComparing(ServerPlayer::getUUID)).orElse(p);
        giftCoins(p, recipient, MEAL_GIFT);
        ChatNotices.sendToOther(p, recipient, "msg.astral_dice.deepseek_meal_received",
                p.getDisplayName(), MEAL_GIFT);
        if (together(p, recipient) && TokenWallet.balance(p).passive()) {
            get(p).orders.offers.put(recipient, new Offer(p, null, now + DISCOUNT_TICKS,
                    TokenWallet.generation(p), TokenWallet.generation(recipient)));
        }
    }

    static boolean canRecordCompanionOffer(int companionBudget) {
        return companionBudget >= com.merlinkitsune.astral_dice.party.TokenLedger.PASSIVE_COST;
    }

    public static void mealActor(LivingEntity actor) {
        if (actor == null || actor.level().isClientSide()) return;
        if (actor instanceof ServerPlayer p) {
            meal(p);
            return;
        }
        if (!active(actor, ModItems.DEEPSEEK_SIGN.get())) return;
        long now = TokenWallet.now(actor);
        if (now < TokenWallet.clock(actor, "meal")) return;
        TokenWallet.setClock(actor, "meal", now + MEAL_INTERVAL);
        coins(actor, MEAL_SELF);
        ServerPlayer recipient = online(actor).stream().filter(q -> supports(actor, q))
                .min(Comparator.comparingLong((ServerPlayer q) -> StarEngineEconomy.getBalance(q))
                        .thenComparing(ServerPlayer::getUUID)).orElse(null);
        if (recipient != null) {
            giftCoinsActor(actor, recipient, MEAL_GIFT);
            ChatNotices.sendToOther(actor, recipient, "msg.astral_dice.deepseek_meal_received",
                    actor.getDisplayName(), MEAL_GIFT);
            ServerPlayer owner = ActorAuthority.owner(actor);
            if (together(actor, recipient) && owner != null
                    && canRecordCompanionOffer(TokenWallet.companionBudget(owner))) {
                long gen = TokenWallet.generation(actor);
                if (gen >= 0) {
                    get(actor).orders.offers.put(recipient, new Offer(actor, owner.getUUID(), now + DISCOUNT_TICKS,
                            gen, TokenWallet.generation(recipient)));
                }
            }
        } else {
            coins(actor, MEAL_GIFT);
        }
    }

    static boolean offerNeedsActiveDeepseek(UUID payerWallet, UUID buyerWallet) {
        return sameWalletIds(payerWallet, buyerWallet);
    }

    private static boolean valid(ServerPlayer buyer, Offer offer) {
        // 给队友的购买资格保留到原到期时间。实际购买仍要通过原付款人的 Token 校验。
        if (offer == null || TokenWallet.now(buyer) >= offer.expires || !live(offer.payer)
                || (sameWallet(offer.payer, buyer) && !active(offer.payer, ModItems.DEEPSEEK_SIGN.get()))
                || TokenWallet.generation(buyer) != offer.buyerGeneration || !together(buyer, offer.payer)) {
            return false;
        }
        if (offer.payer instanceof ServerPlayer) {
            return TokenWallet.generation(offer.payer) == offer.generation;
        }
        return offer.payerOwnerId != null && offer.generation >= 0
                && offer.payerOwnerId.equals(PartyApi.companionOwner(offer.payer).orElse(null))
                && TokenWallet.generation(offer.payer) == offer.generation;
    }

    public static int price(ServerPlayer buyer, int original) {
        if (original <= 1) return original;
        Offer offer = get(buyer).orders.offers.get(buyer);
        return valid(buyer, offer) && TokenWallet.canPayActor(offer.payer, false, 0)
                ? Math.max(1, original - DISCOUNT) : original;
    }

    public static boolean redeem(ServerPlayer buyer) {
        Outsourcing s = get(buyer).orders;
        Offer offer = s.offers.get(buyer);
        return valid(buyer, offer) && TokenWallet.payActor(offer.payer, false, 0) && s.offers.remove(buyer, offer);
    }

    void tick(long now) {
        if (!issued.isEmpty()) {
            for (Order o : List.copyOf(issued.values())) {
                if (!o.valid()) { finish(o); continue; }
                int delta;
                if (o.recipient instanceof ServerPlayer sp) {
                    int current = walked(sp);
                    delta = current - o.lastWalk;
                    o.lastWalk = current;
                } else {
                    Vec3 pos = o.recipient.position();
                    ResourceKey<Level> dim = o.recipient.level().dimension();
                    boolean sameDim = dim.equals(o.lastDim);
                    double[] carry = {o.cmCarry};
                    delta = o.lastPos == null ? 0
                            : walkStepCm(pos.x - o.lastPos.x, pos.z - o.lastPos.z, o.recipient.isPassenger(), sameDim, carry);
                    o.cmCarry = sameDim ? carry[0] : 0.0;
                    o.lastPos = pos;
                    o.lastDim = dim;
                }
                if (delta > 0 && JasmineSignItem.isEquipped(o.recipient) && o.progress.walk(delta)) settle(o);
            }
        }
        bonuses.entrySet().removeIf(e -> {
            LivingEntity holder = e.getKey();
            if (!holder.isAlive()) {
                TokenWallet.setClock(holder, BONUS_UNTIL, 0);
                apply(holder, 0);
                return true;
            }
            if (!live(holder)) return true;
            if (now < e.getValue()) return false;
            apply(holder, 0);
            return true;
        });
        offers.entrySet().removeIf(e -> !valid(e.getKey(), e.getValue()));
    }
}
