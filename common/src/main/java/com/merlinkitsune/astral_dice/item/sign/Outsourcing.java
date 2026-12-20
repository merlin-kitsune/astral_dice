package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.astral_dice.effect.AiEffect;
import com.merlinkitsune.astral_dice.item.FriendlyHealing;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.TransferRewards;
import com.merlinkitsune.astral_dice.party.TokenWallet;
import com.merlinkitsune.starengine.economy.StarEngineEconomy;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;

import java.util.*;
import static com.merlinkitsune.astral_dice.item.sign.AiSignRuntime.*;

/** A single order can have different issuer/recipient, but shares only two payouts. */
public final class Outsourcing {
    public static final int DURATION = 2400, BONUS_TICKS = 1200, ADVANCE = 3, PERFORMANCE = 3;
    public static final int HITS = 3, WALK_CM = 10_000, PAYOUTS = 2, DIE = 6;
    public static final int MEAL_SELF = 1, MEAL_GIFT = 3, MEAL_INTERVAL = 1200, DISCOUNT = 2;
    public static final int DISCOUNT_TICKS = 1200, EARLY_BONUS = 2, FIRST_REWARD = 1, FINAL_REWARD = 2;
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

    private static final class Order {
        final ServerPlayer issuer, recipient;
        final long deadline;
        final int bonus;
        final Progress progress = new Progress();
        boolean paidByCard;
        int hitsAfterCard;
        ServerPlayer permit, dragon;
        int lastWalk;
        Order(ServerPlayer issuer, ServerPlayer recipient, int bonus) {
            this.issuer = issuer;
            this.recipient = recipient;
            this.bonus = bonus;
            deadline = TokenWallet.now(issuer) + DURATION;
            lastWalk = walked(recipient);
        }
        boolean valid() {
            return TokenWallet.now(issuer) < deadline && live(issuer)
                    && (issuer != recipient || active(issuer, ModItems.DEEPSEEK_SIGN.get()))
                    && live(recipient) && together(issuer, recipient) && AiEffect.ORDER.has(recipient);
        }
    }

    private record Offer(ServerPlayer payer, long expires, long generation, long buyerGeneration) {}
    private final Map<UUID, Order> issued = new HashMap<>(), accepted = new HashMap<>();
    private final Map<ServerPlayer, Long> bonuses = new HashMap<>();
    private final Map<ServerPlayer, Offer> offers = new HashMap<>();
    private record Meal(net.minecraft.world.item.Item food, int hunger) {}
    private final Map<ServerPlayer, Meal> eating = new HashMap<>();

    public static int advance(ItemStack stack) { return SignSkillUpgrade.DEEPSEEK_ADVANCE.value(stack, ADVANCE); }
    public static int bonus(ItemStack stack) { return SignSkillUpgrade.DEEPSEEK_BONUS.value(stack, PERFORMANCE); }
    private static int walked(ServerPlayer p) { return p.getStats().getValue(Stats.CUSTOM.get(Stats.WALK_ONE_CM)); }

    static boolean busy(ServerPlayer p) { return get(p).orders.accepted.containsKey(p.getUUID()); }
    static boolean issued(ServerPlayer p) {
        Order o = get(p).orders.issued.get(p.getUUID());
        return o != null && o.valid();
    }

    /** 只有派单预付和带薪干饭赠币算转账。外包的两次掷骰结算不触发转账奖励。 */
    private static void giftCoins(ServerPlayer giver, ServerPlayer recipient, int amount) {
        if (amount <= 0) return;
        coins(recipient, amount);
        TransferRewards.onTransfer(giver, recipient, amount);
    }

    static boolean start(ServerPlayer issuer, ServerPlayer recipient, ItemStack stack) {
        Outsourcing s = get(issuer).orders;
        if (!live(recipient) || busy(recipient) || s.issued.containsKey(issuer.getUUID())
                || !AiEffect.ORDER.grant(recipient, DURATION, 1, issuer)) return false;
        Order order = new Order(issuer, recipient, bonus(stack));
        s.issued.put(issuer.getUUID(), order);
        s.accepted.put(recipient.getUUID(), order);
        giftCoins(issuer, recipient, advance(stack));
        if (TokenWallet.pay(issuer, true, 0)) {
            s.giveBonus(issuer, EARLY_BONUS);
            if (issuer != recipient) s.giveBonus(recipient, EARLY_BONUS);
        }
        order.permit = Permissions.link(issuer, recipient);
        return true;
    }

    static boolean formal(ServerPlayer p) {
        return TokenWallet.clock(p, BONUS_UNTIL) > TokenWallet.now(p) && TokenWallet.clock(p, BONUS_POWER) >= PERFORMANCE;
    }

    private static void apply(ServerPlayer p, int amount) {
        DiceCombatModifiers.setAttackPowerBonus(p, "deepseek_performance", amount);
        DiceCombatModifiers.setDefenseArmorBonus(p, "deepseek_performance", amount);
    }

    static void restoreBonus(ServerPlayer p) {
        long end = TokenWallet.clock(p, BONUS_UNTIL);
        if (end <= TokenWallet.now(p)) {
            apply(p, 0);
            return;
        }
        get(p).orders.bonuses.put(p, end);
        apply(p, (int) TokenWallet.clock(p, BONUS_POWER));
    }

    private void giveBonus(ServerPlayer p, int amount) {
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
        SignActiveLockMachine.finishTimedSign(o.issuer, DeepseekSignItem.SIGN_ID);
    }

    private void settle(Order o) {
        if (!o.valid()) { finish(o); return; }
        if (o.progress.paid >= PAYOUTS) return;
        boolean complete = ++o.progress.paid == PAYOUTS;
        int roll = o.issuer.getRandom().nextInt(DIE) + 1;
        int complement = DIE + 1 - roll;
        coins(o.recipient, roll);
        FriendlyHealing.healWithoutBadge(o.issuer, o.recipient, complement);
        if (o.issuer != o.recipient) coins(o.issuer, complement);
        TokenWallet.credit(o.issuer, complete ? FINAL_REWARD : FIRST_REWARD);
        GeminiSkill.relay(o.recipient);
        if (complete) {
            giveBonus(o.issuer, o.bonus);
            if (o.issuer != o.recipient) giveBonus(o.recipient, o.bonus);
            finish(o);
        }
    }

    static void usedCard(ServerPlayer p) {
        Outsourcing s = get(p).orders;
        Order o = s.accepted.get(p.getUUID());
        if (o != null) {
            o.paidByCard = o.progress.paid == 0 && o.issuer == p;
            s.settle(o);
        }
    }

    static void combatHit(ServerPlayer p) {
        Outsourcing s = get(p).orders;
        Order o = s.accepted.get(p.getUUID());
        if (o == null || !o.valid()) return;
        if (o.paidByCard) o.hitsAfterCard++;
        if (o.progress.hit()) {
            s.settle(o);
            if (o.paidByCard && o.hitsAfterCard == HITS && o.progress.paid == PAYOUTS) Adv.award(p, "h07");
        }
    }

    static void dragonRelay(ServerPlayer dragon, ServerPlayer recipient) {
        Order o = get(recipient).orders.accepted.get(recipient.getUUID());
        if (o != null && o.valid() && o.permit != null && o.issuer != recipient
                && active(recipient, ModItems.GEMINI_SIGN.get()) && Adv.teammates(dragon, recipient))
            o.dragon = dragon;
    }

    static void relayUsed(ServerPlayer recipient) {
        Order o = get(recipient).orders.accepted.get(recipient.getUUID());
        if (o == null || o.dragon == null || !o.valid()) return;
        if (java.util.Set.copyOf(java.util.List.of(o.issuer, o.permit, o.dragon, recipient)).size() != 4
                || !Adv.teammates(recipient, o.issuer) || !Adv.teammates(recipient, o.permit)
                || !Adv.teammates(recipient, o.dragon) || !live(o.dragon) || !live(o.permit)) return;
        for (var who : java.util.List.of(o.issuer, o.permit, o.dragon, recipient)) Adv.award(who, "h11");
    }

    void cancelIssued(ServerPlayer p) {
        Order o = issued.get(p.getUUID());
        if (o != null && (o.recipient == p || !live(p))) finish(o);
        eating.remove(p);
        Offer self = offers.get(p);
        if (self != null && self.payer == p) offers.remove(p);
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
        if (together(p, recipient) && TokenWallet.balance(p).passive()) {
            get(p).orders.offers.put(recipient, new Offer(p, now + DISCOUNT_TICKS,
                    TokenWallet.generation(p), TokenWallet.generation(recipient)));
        }
    }

    private static boolean valid(ServerPlayer buyer, Offer offer) {
        // 给队友的购买资格保留到原到期时间。实际购买仍要通过原付款人的 Token 校验。
        return offer != null && TokenWallet.now(buyer) < offer.expires && live(offer.payer)
                && (offer.payer != buyer || active(offer.payer, ModItems.DEEPSEEK_SIGN.get()))
                && TokenWallet.generation(offer.payer) == offer.generation
                && TokenWallet.generation(buyer) == offer.buyerGeneration && together(buyer, offer.payer);
    }

    public static int price(ServerPlayer buyer, int original) {
        if (original <= 1) return original;
        Offer offer = get(buyer).orders.offers.get(buyer);
        return valid(buyer, offer) && TokenWallet.canPay(offer.payer, false, 0)
                ? Math.max(1, original - DISCOUNT) : original;
    }

    public static boolean redeem(ServerPlayer buyer) {
        Outsourcing s = get(buyer).orders;
        Offer offer = s.offers.get(buyer);
        return valid(buyer, offer) && TokenWallet.pay(offer.payer, false, 0) && s.offers.remove(buyer, offer);
    }

    void tick(long now) {
        if (!issued.isEmpty()) {
            for (Order o : List.copyOf(issued.values())) {
                if (!o.valid()) { finish(o); continue; }
                int current = walked(o.recipient);
                int delta = current - o.lastWalk;
                o.lastWalk = current;
                if (delta > 0 && JasmineSignItem.isEquipped(o.recipient) && o.progress.walk(delta)) settle(o);
            }
        }
        bonuses.entrySet().removeIf(e -> {
            if (now < e.getValue()) return false;
            apply(e.getKey(), 0);
            return true;
        });
        offers.entrySet().removeIf(e -> !valid(e.getKey(), e.getValue()));
    }
}
