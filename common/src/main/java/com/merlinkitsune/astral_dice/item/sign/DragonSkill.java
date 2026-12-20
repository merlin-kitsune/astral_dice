package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.audio.SoundPlayback;
import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.effect.AiEffect;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.EffectCardPeriod;
import com.merlinkitsune.astral_dice.party.AiSignals;
import com.merlinkitsune.astral_dice.party.TokenLedger.Dragon;
import com.merlinkitsune.astral_dice.party.TokenWallet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.*;
import static com.merlinkitsune.astral_dice.item.sign.AiSignRuntime.*;

public final class DragonSkill {
    public static final int LIMIT = 3, RADIUS = 4, DELAY = 20, EXTRA_PLAYS = 1, REWARD = 2;
    public static final int EXHALE_LEAD_TICKS = 3;
    private final List<Breath> pending = new ArrayList<>();
    private final Set<ServerPlayer> learning = new HashSet<>();
    private final Map<ServerPlayer, Play> casting = new HashMap<>();

    /** For card previews and the attribute screen only. Actual hits carry a pre-play snapshot. */
    public static int shownBonus(Player player) {
        return player == null ? 0 : AiEffect.SCALES.level(player) * AiRules.SCALE_DAMAGE;
    }

    public static int max(ItemStack stack) { return SignSkillUpgrade.GPT_MAX_SCALES.value(stack, LIMIT); }
    public static int radius(ItemStack stack) { return SignSkillUpgrade.GPT_BREATH_RADIUS.value(stack, RADIUS); }

    private static final class Breath {
        final ServerPlayer player;
        final ServerLevel world;
        final long impact;
        final int radius, direct, splash;
        LivingEntity primary;
        Vec3 at;
        final boolean full;
        boolean exhaled;

        Breath(ServerPlayer p, LivingEntity target, int radius, int spent, boolean paid, boolean full) {
            this.full = full;
            player = p;
            world = (ServerLevel) p.level();
            impact = TokenWallet.now(p) + DELAY;
            primary = target;
            at = target.position();
            this.radius = radius;
            direct = AiRules.breath(spent, true, paid);
            splash = AiRules.breath(spent, false, paid);
        }

        boolean tick(long now) {
            if (!active(player, ModItems.GPT_SIGN.get())) return true;
            if (primary != null) {
                if (primary.isAlive() && !primary.isRemoved() && primary.level() == world)
                    at = primary.position();
                else primary = null; // Never adopt a different primary, even if it stands in the same block.
            }
            if (!exhaled && now >= impact - EXHALE_LEAD_TICKS) {
                exhaled = true;
                // The launch sound peaks about 150 ms later. Keep it audible at the 24-block cast limit.
                SoundPlayback.playAt(world, at.x, at.y + 1.0, at.z, SoundEvents.ENDER_DRAGON_SHOOT, 1.8F, 0.93F);
            }
            if (now < impact) return false;
            var victims = RadiusTargets.find(world, LivingEntity.class, at, radius,
                    t -> AiTargetSignItem.hostileAt(player, t));
            boolean struck = false;
            int others = 0;
            for (LivingEntity victim : victims) {
                if (!victim.isAlive()) continue;
                float before = victim.getHealth() + victim.getAbsorptionAmount();
                ModDamageTypes.dragonStrike(world, player, victim, victim == primary ? direct : splash);
                if (victim.getHealth() + victim.getAbsorptionAmount() < before) {
                    if (victim == primary) struck = true;
                    else others++;
                }
            }
            if (full && struck && others >= 2) Adv.award(player, "h04");
            return true;
        }
    }

    static void cast(ServerPlayer p, LivingEntity target, ItemStack sign) {
        var state = TokenWallet.dragon(p);
        int limit = max(sign);
        int spent = Math.min(limit, state.scales());
        boolean full = spent >= limit;
        boolean paid = full && TokenWallet.pay(p, true, 0);
        var allies = online(p).stream().filter(other -> p != other && live(other)
                && together(p, other) && TokenWallet.isAiSign(BaseSignItem.equippedSignStack(other))
                && CurioSlotUtil.hasDiceEquipped(other)).toList();
        int retain = AiRules.retain(spent, !allies.isEmpty(), Outsourcing.formal(p) || Permissions.permitted(p));
        save(p, new Dragon(retain, "", state.pending(), state.paidRound()));
        if (full) EffectCardPeriod.grantCycleBonusPlays(p, EXTRA_PLAYS);
        get(p).dragons.pending.add(new Breath(p, target, radius(sign), spent, paid, full));
        AiSignals.show(p, target, radius(sign));
        SoundPlayback.playAt(p.level(), p.getX(), p.getY(), p.getZ(), SoundEvents.ENDER_DRAGON_GROWL, 0.35F, 1.35F);
        if (spent > 0) {
            Outsourcing.usedCard(p);
            for (var ally : allies) {
                GeminiSkill.relay(ally);
                Outsourcing.dragonRelay(p, ally);
            }
        }
    }

    /** A successful play updates the player. Its damage sources retain the pre-play snapshot. */
    public static final class Play {
        private final ServerPlayer player;
        private final String card;
        private final Dragon before;
        private final AiRules.Learning gain;
        private final boolean regular, earns;
        private boolean firstDamage, committed;

        private Play(ServerPlayer user, String card, boolean regular, boolean damaging) {
            player = user;
            this.card = card;
            this.regular = regular;
            before = TokenWallet.dragon(user);
            int cap = max(BaseSignItem.equippedSignStack(user));
            boolean different = !before.previous().isEmpty() && !card.equals(before.previous());
            gain = AiRules.learn(Math.min(cap, before.scales()), cap, different, damaging);
            earns = regular && !before.paidRound() && !before.pending().isEmpty() && !card.equals(before.pending());
        }

        private int promised() { return !committed && earns ? REWARD : 0; }

        private boolean canBoost() {
            return !firstDamage && gain.canAddDamage() && active(player, ModItems.GPT_SIGN.get())
                    && TokenWallet.canPay(player, false, promised());
        }

        public int bonus() {
            return before.scales() * AiRules.SCALE_DAMAGE + (canBoost() ? AiRules.FILL_BONUS : 0);
        }

        public void onDamage() {
            if (firstDamage) return;
            if (canBoost()) TokenWallet.pay(player, false, promised());
            firstDamage = true;
        }

        private void complete() {
            if (!active(player, ModItems.GPT_SIGN.get())) return;
            int after = gain.after();
            if (gain.canAddScale() && TokenWallet.pay(player, false, promised())) after++;
            String pending = before.pending();
            if (regular && !before.paidRound()) pending = earns ? "" : card;
            committed = true;
            save(player, new Dragon(after, card, pending, before.paidRound() || earns));
            if (earns) TokenWallet.credit(player, REWARD);
        }
    }

    public static Play capture(Entity caster) {
        return caster instanceof ServerPlayer p ? get(p).dragons.casting.get(p) : null;
    }

    static Play begin(ServerPlayer p, String card, boolean regular, boolean damaging) {
        if (!active(p, ModItems.GPT_SIGN.get())) return null;
        var play = new Play(p, card, regular, damaging);
        get(p).dragons.casting.put(p, play);
        return play;
    }

    static void end(ServerPlayer p, Play play, boolean success) {
        if (play == null) return;
        get(p).dragons.casting.remove(p, play);
        if (success) play.complete();
    }

    public static void newRound(Player player) {
        if (!(player instanceof ServerPlayer p)) return;
        Dragon d = TokenWallet.dragon(p);
        if (d.paidRound()) TokenWallet.setDragon(p, new Dragon(d.scales(), d.previous(), d.pending(), false));
    }

    private static void save(ServerPlayer p, Dragon d) {
        TokenWallet.setDragon(p, d);
        get(p).dragons.learning.add(p);
        AiEffect.SCALES.setLevel(p, d.scales());
    }

    static void restore(ServerPlayer p) {
        Dragon d = TokenWallet.dragon(p);
        if (active(p, ModItems.GPT_SIGN.get()) && !d.equals(Dragon.EMPTY)) save(p, d);
        else AiEffect.SCALES.clear(p);
    }

    void unequip(ServerPlayer p) {
        disconnected(p);
        AiEffect.SCALES.clear(p);
        Dragon d = TokenWallet.dragon(p);
        // Removing the sign cannot reset a paid round or manufacture a new name pair.
        if (d.scales() > 0 || !d.previous().isEmpty())
            TokenWallet.setDragon(p, new Dragon(0, "", d.pending(), d.paidRound()));
    }

    void disconnected(ServerPlayer p) {
        learning.remove(p);
        casting.remove(p);
        pending.removeIf(b -> b.player == p);
    }

    void tick(long now) {
        if (!pending.isEmpty()) for (Breath b : List.copyOf(pending)) if (b.tick(now)) pending.remove(b);
        if (!learning.isEmpty()) for (ServerPlayer p : List.copyOf(learning)) {
            if (!active(p, ModItems.GPT_SIGN.get())) unequip(p);
            else if (now % 20 == 0) AiEffect.SCALES.setLevel(p, TokenWallet.dragon(p).scales());
        }
    }
}
