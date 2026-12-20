package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Attempt;

import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.effect.AiEffect;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.party.TokenWallet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import java.util.HashMap;
import java.util.Map;
import static com.merlinkitsune.astral_dice.item.sign.AiSignRuntime.*;

public final class GeminiSkill {
    public static final int DURATION = 600, RELAY_CAP = 3, EXTRA_RELAYS = 2;
    public static final int MATCH_REWARD = 2, REWARD_INTERVAL = 600;

    private static final class Stars {
        int matches;
        boolean lastNatural;
        int shadow, origin, relays, special;
        boolean first;
        long until;
        void end() {
            special = 0;
            until = 0;
            first = false;
        }
    }
    private final Map<ServerPlayer, Stars> players = new HashMap<>();

    private static Stars stars(ServerPlayer p) {
        return get(p).twins.players.computeIfAbsent(p, ignored -> new Stars());
    }

    static boolean start(ServerPlayer p) {
        if (!active(p, ModItems.GEMINI_SIGN.get()) || !AiEffect.TWINS.grant(p, DURATION, 1, p)) return false;
        Stars s = stars(p);
        s.matches = 0;
        s.lastNatural = false;
        s.first = true;
        s.until = TokenWallet.now(p) + DURATION;
        s.special = TokenWallet.pay(p, true, 0) ? EXTRA_RELAYS : 0;
        return true;
    }

    static void relay(ServerPlayer p) {
        if (!active(p, ModItems.GEMINI_SIGN.get())) return;
        Stars s = stars(p);
        s.relays = Math.min(RELAY_CAP, s.relays + 1);
    }

    /** Compute before the final All-Out Attack multiplier. A proposed hit never consumes a relay. */
    public static int prepare(Player player, DamageRuleRegistry.Hit hit, int roll) {
        if (!(player instanceof ServerPlayer p) || !hit.isDiceBattle() || hit.isCounter() || roll <= 0
                || !active(p, ModItems.GEMINI_SIGN.get())) return 0;
        Stars s = stars(p);
        long now = TokenWallet.now(p);
        boolean twins = now < s.until && AiEffect.TWINS.has(p);
        boolean bright = twins && SignSkillUpgrade.GEMINI_BRIGHT_SHADOW.value(BaseSignItem.equippedSignStack(p), 0) != 0;
        int origin = hit.attackOrigin(roll);
        AiRules.Pairing pair = AiRules.pair(roll, origin, s.shadow, s.origin, twins, s.first, bright,
                s.relays > 0 || (twins && s.special > 0));
        int income = pair.natural() && TokenWallet.clock(p, "pair") <= now ? MATCH_REWARD : 0;
        boolean boost = pair.natural() && TokenWallet.canPay(p, false, income);
        hit.afterPairHit(() -> {
            if (get(p).twins.players.get(p) != s || !active(p, ModItems.GEMINI_SIGN.get())) return;
            if (pair.relay()) {
                if (twins && s.special > 0) s.special--;
                else if (s.relays > 0) {
                    s.relays--;
                    Outsourcing.relayUsed(p);
                }
            }
            boolean clean = !hit.goals().soup && hit.attackOrigin(-1) < 0 && !hit.goals().floor;
            if (twins && !s.first && pair.natural() && clean && s.lastNatural && ++s.matches >= 2)
                Adv.award(p, "h57");
            s.lastNatural = clean;
            hit.goals().mappedHit(p, roll, pair.natural());
            s.shadow = roll;
            s.origin = origin;
            s.first = false;
            if (boost) TokenWallet.pay(p, false, income);
            if (income > 0 && TokenWallet.clock(p, "pair") <= now) {
                TokenWallet.setClock(p, "pair", now + REWARD_INTERVAL);
                TokenWallet.credit(p, income);
            }
        });
        return pair.attack(boost);
    }

    public static void interruptSoup(net.minecraft.world.entity.LivingEntity entity) {
        Attempt.take(entity, "soup");
    }
    void clear(ServerPlayer p) {
        if (players.remove(p) == null) return;
        interruptSoup(p);
        AiEffect.TWINS.clear(p);
        SignActiveLockMachine.finishTimedSign(p, GeminiSignItem.SIGN_ID);
    }

    void tick(long now) {
        players.entrySet().removeIf(entry -> {
            ServerPlayer p = entry.getKey();
            Stars s = entry.getValue();
            boolean remove = !active(p, ModItems.GEMINI_SIGN.get());
            if (s.until != 0 && (remove || now >= s.until || !AiEffect.TWINS.has(p))) {
                s.end();
                AiEffect.TWINS.clear(p);
                SignActiveLockMachine.finishTimedSign(p, GeminiSignItem.SIGN_ID);
            }
            return remove;
        });
    }
}
