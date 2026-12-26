package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.item.FriendlyHealing;

import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import com.merlinkitsune.astral_dice.effect.AiEffect;
import com.merlinkitsune.astral_dice.effect.ClaudeBanEffect;
import com.merlinkitsune.astral_dice.event.DiceKillLootHandler;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.network.ChatNotices;
import com.merlinkitsune.astral_dice.party.TokenWallet;
import com.merlinkitsune.astral_dice.party.AiSignals;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.starengine.api.astral.CompanionResources.Enhancement;
import com.merlinkitsune.starengine.api.party.PartyApi;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import java.util.*;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;
import static com.merlinkitsune.astral_dice.item.sign.AiSignRuntime.*;

/** One cast shares its auxiliary reward and optional purchase across all recipients. */
public final class Permissions {
    public static final int LIFETIME = 600, ATTACK = 2, HEAL = 2, REDUCTION_PERCENT = 30;
    public static final int ACTIVE_REWARD = 2, ACTIVE_INTERVAL = 1200, PASSIVE_REWARD = 1, APPEAL_INTERVAL = 600;
    public static final int BOOST_PLAYS = 1;
    private static final String PERMIT_KEY = "claude_permit";

    private static final class Cast {
        final LivingEntity source;
        final UUID ownerId;
        final boolean direct;
        final long generation, ends;
        final int level, plays;
        boolean rewarded, paid;
        Cast(LivingEntity p, boolean direct) {
            this.source = p;
            this.ownerId = p instanceof ServerPlayer ? null : PartyApi.companionOwner(p).orElse(null);
            this.direct = direct;
            generation = TokenWallet.generation(p);
            ends = TokenWallet.now(p) + LIFETIME;
            var stack = BaseSignItem.equippedSignStack(p);
            level = SignLevelUpgrade.level(stack);
            plays = SignSkillUpgrade.CLAUDE_PERMIT_PLAYS.value(stack, 0);
        }

        void reward() {
            if (!direct || rewarded) return;
            rewarded = true;
            long now = TokenWallet.now(source);
            if (TokenWallet.clock(source, "permit.reward") > now) return;
            TokenWallet.setClock(source, "permit.reward", now + ACTIVE_INTERVAL);
            TokenWallet.creditActor(source, ACTIVE_REWARD);
        }

        private boolean sameAuthority() {
            if (source instanceof ServerPlayer) return generation == TokenWallet.generation(source);
            return ownerId != null && generation >= 0
                    && ownerId.equals(PartyApi.companionOwner(source).orElse(null))
                    && generation == TokenWallet.generation(source);
        }

        boolean extra() {
            return direct && TokenWallet.now(source) < ends && (paid ||
                    sameAuthority() && TokenWallet.canPayActor(source, true, 0));
        }

        boolean outranks(Cast other) {
            if (direct != other.direct) return direct;
            if (source == other.source) return true;
            if (level != other.level) return level > other.level;
            return source.getUUID().compareTo(other.source.getUUID()) < 0;
        }
    }

    private final Map<ServerPlayer, AiSignals.Allowance> synced = new HashMap<>();
    private final Map<LivingEntity, List<Cast>> granted = new HashMap<>();

    boolean hasGrant(LivingEntity target) {
        return granted.containsKey(target);
    }

    static void cast(LivingEntity p, LivingEntity anchor, ItemStack stack) {
        Cast cast = new Cast(p, true);
        int lifetime = ClaudeSignItem.banTicks(stack);
        double maxRadius = Math.max(ClaudeSignItem.BAN_RADIUS, ClaudeSignItem.ALLY_PERMIT_RADIUS);
        double banRadiusSq = (double) ClaudeSignItem.BAN_RADIUS * ClaudeSignItem.BAN_RADIUS;
        var targets = new LinkedHashSet<LivingEntity>();
        targets.add(anchor);
        targets.addAll(RadiusTargets.find(p.level(), LivingEntity.class, anchor.position(),
                maxRadius, e -> e.isAlive() && !e.isSpectator()));
        // 远处施放也给自己同一份许可。净化仍只影响范围内的友方，不重复授予或结算。
        if (!targets.contains(p)) get(p).permits.grant(p, cast);
        for (LivingEntity target : targets) {
            if (target == p || ((target instanceof ServerPlayer || PlayerLikeTargets.isPlayerLike(target)) && together(p, target))) {
                if (AiEffect.cleanse(target)) cast.reward();
                get(p).permits.grant(target, cast);
                if (AiEffect.PERMIT.has(target)) {
                    ChatNotices.sendToOther(p, target, "msg.astral_dice.claude_permit_received", p.getDisplayName());
                }
            } else if (AiTargetSignItem.hostile(p, target)
                    && (target == anchor || target.distanceToSqr(anchor) <= banRadiusSq)) {
                boolean restricted = target instanceof Player || DiceKillLootHandler.isBoss(target);
                if (restricted ? AiEffect.RESTRICT.grant(target, lifetime, 1, p)
                        : ClaudeBanEffect.applyBan(target, lifetime, p)) {
                    SignControls.applied(p, target, restricted ? SignControls.Kind.RESTRICT : SignControls.Kind.BAN);
                    cast.reward();
                }
            }
        }
    }

    public static float restrict(LivingEntity target, LivingEntity attacker, float damage) {
        return damage > 0 && attacker != target && attacker != null && AiEffect.RESTRICT.has(attacker)
                && (target instanceof Player || ClaudeSignItem.isPlayerLike(target))
                ? damage * (100 - REDUCTION_PERCENT) / 100f : damage;
    }

    static LivingEntity link(LivingEntity issuer, LivingEntity recipient) {
        LivingEntity source = bestTeammate(issuer);
        if (source != null) get(issuer).permits.grant(recipient, new Cast(source, false));
        return source != null && AiEffect.PERMIT.has(recipient) ? source : null;
    }

    private void grant(LivingEntity target, Cast next) {
        Cast previous = current(target);
        // Keep the expiry of each source independent. A linked refresh cannot extend paid plays.
        AiEffect.PERMIT.grant(target, LIFETIME, 1, next.source);
        if (!AiEffect.PERMIT.has(target)) return;
        var list = granted.computeIfAbsent(target, ignored -> new ArrayList<>());
        list.removeIf(c -> c.source == next.source && c.direct == next.direct);
        list.add(next);
        DiceCombatModifiers.setAttackPowerBonus(target, PERMIT_KEY, ATTACK);
        sync(target);
        if (previous == null && together(target, next.source)) GeminiSkill.relay(target);
    }

    private static boolean valid(Cast grant, long now) {
        return now < grant.ends && live(grant.source);
    }

    private static Cast current(LivingEntity target) {
        if (target == null || target.level().isClientSide()) return null;
        List<Cast> list = get(target).permits.granted.get(target);
        if (list == null || !live(target) || !AiEffect.PERMIT.has(target)) return null;
        long now = TokenWallet.now(target);
        Cast selected = null;
        for (Cast c : list) {
            if ((selected == null || c.outranks(selected)) && valid(c, now)) selected = c;
        }
        return selected;
    }

    public static boolean permitted(ServerPlayer p) { return permitted((LivingEntity) p); }
    public static boolean permitted(LivingEntity p) { return current(p) != null; }

    public static void usedAttack(ServerPlayer p) { usedAttack((LivingEntity) p); }
    public static void usedAttack(LivingEntity p) {
        Cast c = current(p);
        if (c != null && TokenWallet.now(p) < c.ends) c.reward();
    }

    public static void heal(Player caster, LivingEntity target, float normal) {
        healWithCredit(caster, target, normal);
    }

    public static ServerPlayer healWithCredit(Player caster, LivingEntity target, float normal) {
        Cast cast = caster instanceof ServerPlayer user ? current(user) : null;
        float restored = FriendlyHealing.heal(caster, target, normal + (cast != null ? HEAL : 0));
        if (cast != null && restored > normal && TokenWallet.now(cast.source) < cast.ends) {
            cast.reward();
            return cast.source instanceof ServerPlayer sp ? sp : null;
        }
        return null;
    }

    public static boolean tryHeal(LivingEntity caster, LivingEntity target, float normal) {
        Cast cast = caster != null && !caster.level().isClientSide() ? current(caster) : null;
        float before = target.getHealth();
        boolean ok = FriendlyHealing.tryHeal(caster, target, normal + (cast != null ? HEAL : 0));
        float restored = target.getHealth() - before;
        if (cast != null && restored > normal && TokenWallet.now(cast.source) < cast.ends) {
            cast.reward();
        }
        return ok;
    }

    public static int plays(ServerPlayer p) { return plays((LivingEntity) p); }
    public static int plays(LivingEntity p) {
        Cast c = current(p);
        return c == null ? 0 : c.plays + (c.extra() ? BOOST_PLAYS : 0);
    }

    /** Count other allowances first, then the level-five play, then the paid one. */
    public static boolean tryPlay(LivingEntity p, int played, int ordinary, BooleanSupplier apply) {
        if (played >= 9) return false;
        if (played < ordinary) return apply.getAsBoolean();
        Cast c = current(p);
        if (c == null) return false;
        boolean extra = played >= ordinary + c.plays;
        if (extra && (played >= ordinary + c.plays + BOOST_PLAYS || !c.extra())) return false;
        boolean purchase = extra && !c.paid;
        if (purchase && !(c.source instanceof ServerPlayer)) {
            boolean ok = TokenWallet.enhanceCompanion(c.source, Enhancement.ACTIVE, apply);
            if (!ok) return false;
            c.paid = true;
            c.reward();
            return true;
        }
        try (var hold = purchase ? TokenWallet.reserveActive((ServerPlayer) c.source) : null) {
            if (purchase && hold == null) return false;
            if (!apply.getAsBoolean()) return false;
            if (purchase) {
                hold.commit();
                TokenWallet.enhanced((ServerPlayer) c.source);
                c.paid = true;
            }
            c.reward();
            return true;
        }
    }

    void unequip(LivingEntity source) {
        List<Cast> own = granted.get(source);
        if (own == null || !own.removeIf(c -> c.source == source)) return;
        if (own.isEmpty()) {
            granted.remove(source);
            clear(source);
        } else sync(source);
    }

    private void removeSource(LivingEntity source) {
        granted.entrySet().removeIf(e -> {
            if (!e.getValue().removeIf(c -> c.source == source)) return false;
            if (e.getValue().isEmpty()) return clear(e.getKey());
            sync(e.getKey());
            return false;
        });
    }
    void cancelPlayer(ServerPlayer p) {
        removeSource(p);
        if (granted.remove(p) != null) clear(p);
    }
    private void sync(LivingEntity entity) {
        if (!(entity instanceof ServerPlayer p)) return;
        Cast grant = current(p);
        if (grant == null) return;
        var allowance = new AiSignals.Allowance(p.getUUID(), grant.plays + (grant.extra() ? BOOST_PLAYS : 0), grant.ends);
        if (!allowance.equals(synced.put(p, allowance))) AiSignals.sync(p, allowance.plays(), allowance.until());
    }
    private boolean clear(LivingEntity entity) {
        if (entity instanceof ServerPlayer p && synced.remove(p) != null) AiSignals.sync(p, 0, 0);
        DiceCombatModifiers.setAttackPowerBonus(entity, PERMIT_KEY, 0);
        AiEffect.PERMIT.clear(entity);
        return true;
    }
    void tick(long now) {
        granted.entrySet().removeIf(e -> {
            var p = e.getKey();
            if (!live(p) || !AiEffect.PERMIT.has(p)) return clear(p);
            e.getValue().removeIf(c -> !valid(c, now));
            if (e.getValue().isEmpty()) return clear(p);
            sync(p);
            return false;
        });
    }

    private static LivingEntity bestTeammate(LivingEntity beneficiary) {
        List<LivingEntity> candidates = new ArrayList<>();
        for (ServerPlayer p : online(beneficiary)) {
            if (together(p, beneficiary) && active(p, ModItems.CLAUDE_SIGN.get())) candidates.add(p);
        }
        for (LivingEntity c : trackedCompanions(beneficiary)) {
            if (together(c, beneficiary) && active(c, ModItems.CLAUDE_SIGN.get())) candidates.add(c);
        }
        return candidates.stream()
                .min(Comparator.comparingInt((LivingEntity p) -> SignLevelUpgrade.level(BaseSignItem.equippedSignStack(p)))
                        .reversed().thenComparing(LivingEntity::getUUID)).orElse(null);
    }

    /** Check the raw face before applying a floor. Forced rolls bypass this method entirely. */
    public static int appeal(Player roller, int raw, IntSupplier reroll, IntUnaryOperator normal,
                             com.merlinkitsune.astral_dice.damage.DamageRuleRegistry.Hit attack) {
        return appeal((LivingEntity) roller, raw, reroll, normal, attack);
    }

    public static int appeal(LivingEntity p, int raw, IntSupplier reroll, IntUnaryOperator normal,
                             com.merlinkitsune.astral_dice.damage.DamageRuleRegistry.Hit attack) {
        if (raw != 1 || p == null || p.level().isClientSide() || !live(p)) return normal.applyAsInt(raw);
        long now = TokenWallet.now(p);
        if (TokenWallet.clock(p, "appeal.used") > now) return normal.applyAsInt(raw);
        LivingEntity source = bestTeammate(p);
        if (source == null) return normal.applyAsInt(raw);
        TokenWallet.setClock(p, "appeal.used", now + APPEAL_INTERVAL);
        int roll = normal.applyAsInt(AiRules.bright(reroll.getAsInt()));
        int earned = TokenWallet.clock(source, "appeal.reward") > now ? 0 : PASSIVE_REWARD;
        if (roll == 4 && TokenWallet.payActor(source, false, earned)) {
            if (attack != null) attack.markAttackOrigin(roll);
            roll = 6;
        }
        if (earned > 0) {
            TokenWallet.setClock(source, "appeal.reward", now + APPEAL_INTERVAL);
            TokenWallet.creditActor(source, earned);
        }
        return roll;
    }
}
