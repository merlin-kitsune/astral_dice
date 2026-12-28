package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.audio.SoundPlayback;
import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.effect.AiEffect;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.ActorCardRound;
import com.merlinkitsune.astral_dice.item.card.EffectCardPeriod;
import com.merlinkitsune.astral_dice.party.AiSignals;
import com.merlinkitsune.astral_dice.party.TokenLedger.Dragon;
import com.merlinkitsune.astral_dice.party.TokenWallet;
import com.merlinkitsune.astral_dice.party.TokenLedger;
import com.merlinkitsune.starengine.api.astral.EntityActions.DragonCost;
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
    private final Set<LivingEntity> learning = new HashSet<>();
    private final Map<LivingEntity, Play> casting = new HashMap<>();

    /** For card previews and the attribute screen only. Actual hits carry a pre-play snapshot. */
    public static int shownBonus(Player player) {
        return shownBonus((LivingEntity) player);
    }

    public static int shownBonus(LivingEntity entity) {
        return entity == null ? 0 : AiEffect.SCALES.level(entity) * AiRules.SCALE_DAMAGE;
    }

    public static int max(ItemStack stack) { return SignSkillUpgrade.GPT_MAX_SCALES.value(stack, LIMIT); }
    public static int radius(ItemStack stack) { return SignSkillUpgrade.GPT_BREATH_RADIUS.value(stack, RADIUS); }

    private static final class Breath {
        final LivingEntity actor;
        final ServerLevel world;
        final long impact;
        final int radius, direct, splash;
        LivingEntity primary;
        Vec3 at;
        final boolean full;
        boolean exhaled;

        Breath(LivingEntity p, LivingEntity target, int radius, int spent, boolean paid, boolean full) {
            this.full = full;
            actor = p;
            world = (ServerLevel) p.level();
            impact = TokenWallet.now(p) + DELAY;
            primary = target;
            at = target.position();
            this.radius = radius;
            direct = AiRules.breath(spent, true, paid);
            splash = AiRules.breath(spent, false, paid);
        }

        boolean tick(long now) {
            if (!active(actor, ModItems.GPT_SIGN.get())) return true;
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
                    t -> AiTargetSignItem.hostileAt(actor, t));
            boolean struck = false;
            int others = 0;
            for (LivingEntity victim : victims) {
                if (!victim.isAlive()) continue;
                float before = victim.getHealth() + victim.getAbsorptionAmount();
                ModDamageTypes.dragonStrike(world, actor, victim, victim == primary ? direct : splash);
                if (victim.getHealth() + victim.getAbsorptionAmount() < before) {
                    if (victim == primary) struck = true;
                    else others++;
                }
            }
            if (full && struck && others >= 2 && actor instanceof ServerPlayer sp) Adv.award(sp, "h04");
            return true;
        }
    }

    private record Scales(int current, int limit, int spent, int retained, List<LivingEntity> allies) {
        boolean full() { return spent >= limit; }
    }

    private static Scales scales(LivingEntity p, ItemStack sign) {
        int current = TokenWallet.dragon(p).scales();
        int limit = max(sign);
        int spent = Math.min(limit, current);
        var allies = activeAiAllies(p);
        int retain = AiRules.retain(spent, !allies.isEmpty(), Outsourcing.formal(p) || Permissions.permitted(p));
        return new Scales(current, limit, spent, retain, allies);
    }

    static Optional<DragonCost> quote(LivingEntity p, ItemStack sign) {
        var s = scales(p, sign);
        return TokenWallet.companionBalance(p).map(wallet -> new DragonCost(s.current, s.limit, s.spent, s.retained,
                wallet.availableOwn(), wallet.frozenOwn(), wallet.budget(), TokenLedger.ACTIVE_COST,
                s.full() && TokenWallet.canPayActor(p, true, 0)));
    }

    static void cast(LivingEntity p, LivingEntity target, ItemStack sign) {
        var s = scales(p, sign);
        apply(p, target, sign, s, s.full() && TokenWallet.payActor(p, true, 0));
    }

    static boolean confirm(LivingEntity p, LivingEntity target, ItemStack sign, DragonCost cost) {
        var s = scales(p, sign);
        if (cost.enhanced() && !TokenWallet.payActor(p, true, 0)) return false;
        apply(p, target, sign, s, cost.enhanced());
        return true;
    }

    private static void apply(LivingEntity p, LivingEntity target, ItemStack sign, Scales s, boolean paid) {
        var state = TokenWallet.dragon(p);
        int spent = s.spent, retain = s.retained;
        boolean full = s.full();
        var allies = s.allies;
        save(p, new Dragon(retain, "", state.pending(), state.paidRound()));
        if (full) {
            if (p instanceof ServerPlayer sp) EffectCardPeriod.grantCycleBonusPlays(sp, EXTRA_PLAYS);
            else ActorCardRound.grantCycleBonus(p, EXTRA_PLAYS);
        }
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

    /** A successful play updates the actor. Its damage sources retain the pre-play snapshot. */
    public static final class Play {
        private final LivingEntity actor;
        private final String card;
        private final Dragon before;
        private final AiRules.Learning gain;
        private final boolean regular, earns;
        private boolean firstDamage, committed;

        private Play(LivingEntity user, String card, boolean regular, boolean damaging) {
            actor = user;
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
            return !firstDamage && gain.canAddDamage() && active(actor, ModItems.GPT_SIGN.get())
                    && TokenWallet.canPayActor(actor, false, promised());
        }

        public int bonus() {
            return before.scales() * AiRules.SCALE_DAMAGE + (canBoost() ? AiRules.FILL_BONUS : 0);
        }

        public void onDamage() {
            if (firstDamage) return;
            if (canBoost()) TokenWallet.payActor(actor, false, promised());
            firstDamage = true;
        }

        private void complete() {
            if (!active(actor, ModItems.GPT_SIGN.get())) return;
            int after = gain.after();
            if (gain.canAddScale() && TokenWallet.payActor(actor, false, promised())) after++;
            String pending = before.pending();
            if (regular && !before.paidRound()) pending = earns ? "" : card;
            committed = true;
            save(actor, new Dragon(after, card, pending, before.paidRound() || earns));
            if (earns) TokenWallet.creditActor(actor, REWARD);
        }
    }

    public static Play capture(Entity caster) {
        return caster instanceof LivingEntity living && living.level() instanceof ServerLevel
                ? get(living).dragons.casting.get(living) : null;
    }

    public static Play begin(LivingEntity p, String card, boolean regular, boolean damaging) {
        if (!active(p, ModItems.GPT_SIGN.get())) return null;
        var play = new Play(p, card, regular, damaging);
        get(p).dragons.casting.put(p, play);
        return play;
    }

    public static void end(LivingEntity p, Play play, boolean success) {
        if (play == null) return;
        get(p).dragons.casting.remove(p, play);
        if (success) play.complete();
    }

    public static void newRound(Player player) {
        if (player instanceof ServerPlayer p) newRound((LivingEntity) p);
    }

    public static void newRound(LivingEntity entity) {
        if (entity == null || !(entity.level() instanceof ServerLevel)) return;
        Dragon d = TokenWallet.dragon(entity);
        if (d.paidRound()) TokenWallet.setDragon(entity, new Dragon(d.scales(), d.previous(), d.pending(), false));
    }

    private static void save(LivingEntity p, Dragon d) {
        TokenWallet.setDragon(p, d);
        get(p).dragons.learning.add(p);
        AiEffect.SCALES.setLevel(p, d.scales());
    }

    static void restore(LivingEntity p) {
        Dragon d = TokenWallet.dragon(p);
        if (active(p, ModItems.GPT_SIGN.get()) && !d.equals(Dragon.EMPTY)) save(p, d);
        else AiEffect.SCALES.clear(p);
    }

    void unequip(LivingEntity p) {
        disconnected(p);
        AiEffect.SCALES.clear(p);
        Dragon d = TokenWallet.dragon(p);
        // Removing the sign cannot reset a paid round or manufacture a new name pair.
        if (d.scales() > 0 || !d.previous().isEmpty())
            TokenWallet.setDragon(p, new Dragon(0, "", d.pending(), d.paidRound()));
    }

    void disconnected(LivingEntity p) {
        learning.remove(p);
        casting.remove(p);
        pending.removeIf(b -> b.actor == p);
    }

    static boolean shouldDisconnectOnlyOnTick(boolean live) {
        return !live;
    }

    void tick(long now) {
        if (!pending.isEmpty()) for (Breath b : List.copyOf(pending)) if (b.tick(now)) pending.remove(b);
        if (!learning.isEmpty()) for (LivingEntity p : List.copyOf(learning)) {
            if (shouldDisconnectOnlyOnTick(live(p))) disconnected(p);
            else if (!active(p, ModItems.GPT_SIGN.get())) unequip(p);
            else if (now % 20 == 0) AiEffect.SCALES.setLevel(p, TokenWallet.dragon(p).scales());
        }
    }
}
