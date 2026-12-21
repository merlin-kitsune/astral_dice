package com.merlinkitsune.astral_dice.entity;

import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import net.minecraft.world.entity.player.Player;
import com.merlinkitsune.astral_dice.item.sign.SykesSignItem;
import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import com.merlinkitsune.astral_dice.block.ModBlocks;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.item.AbyssMarkManager;
import com.merlinkitsune.starengine.combat.EliteTargets;
import com.merlinkitsune.starengine.geckolib.animatable.GeoEntity;
import com.merlinkitsune.starengine.geckolib.animatable.instance.AnimatableInstanceCache;
import com.merlinkitsune.starengine.geckolib.animatable.manager.AnimatableManager;
import com.merlinkitsune.starengine.geckolib.animation.AnimationController;
import com.merlinkitsune.starengine.geckolib.animation.RawAnimation;
import com.merlinkitsune.starengine.geckolib.animation.object.PlayState;
import com.merlinkitsune.starengine.geckolib.util.GeckoLibUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 「魔渊触须」（{@code astral_dice:sykestentacle}）：魔渊幼体立牌（sykes）主动技能「魔域转化」放下的召唤物。
 *
 * <p><b>它是什么</b>：{@code extends LivingEntity} 但不带 Mob AI —— 位置、仇恨、攻击、寿命全部由本类自己驱动，
 * 行为规格（用户 2026-11-06 裁决，原 P0 两线已实机验证，本线逐条等价移植；2026-11-11 起本线归 P0）：
 * <ul>
 *   <li>魔渊区域以触须为中心，半径为 2.5 格。</li>
 *   <li>每 {@link #ATTACK_INTERVAL_TICKS} tick 抽打一次区域内的<b>全部</b>敌对目标：
 *       {@link #STRIKE_DAMAGE} 点技能伤害 + 每层「渊蚀印记」+1 + 缓慢 II（{@link #SLOW_TICKS}）+ 玩家近战同款击退；</li>
 *   <li>动画起手 {@link #ATTACK_HIT_DELAY_TICKS} tick 后才结算伤害（「抽到身上才算」）；
 *       多根在场时按 {@link #STRIKE_SLOT_TICKS} 时间片<b>依次</b>播放，不叠在一起；</li>
 *   <li>每 20 tick 吸引 {@link #AGGRO_RADIUS} 格内敌对生物的仇恨；普通敌对生物保持对触手的仇恨，
 *       精英/Boss 攻击触手时被施加印记，并把仇恨转给印记实际绑定者；</li>
 *   <li>存活 {@link #LIFETIME_TICKS}（10 分钟）后播「缩入地下」动画并移除，同时移除占格方块；</li>
 *   <li>不受任何伤害 / 治疗 / 状态效果、不被推动 / 击退 / 传送、不显示名字与血条。</li>
 * </ul>
 *
 * <p><b>26.1.2 与 1.21.1 的四处平台差异</b>（本线实装 jar / 源码 jar 取证）：
 * <ul>
 *   <li>存档读写从 {@code CompoundTag} 换成 {@code ValueOutput} / {@code ValueInput}
 *       （{@code input.getLong(name)} 返回 {@code Optional<Long>}；没有 UUID 读写方法 ⇒ 召唤者按字符串存）；</li>
 *   <li>{@code Entity#hurt} 已 final ⇒ 受伤钩子必须覆写 {@code hurtServer(ServerLevel, DamageSource, float)}；</li>
 *   <li>无敌判定签名变为 {@code isInvulnerableTo(ServerLevel, DamageSource)}；</li>
 *   <li>效果常量按 26.x 映射：{@code MobEffects.MOVEMENT_SLOWDOWN} → {@link MobEffects#SLOWNESS}。</li>
 * </ul>
 *
 * <p>动画资源：{@code assets/astral_dice/geckolib/animations/sykestentacle.animation.json}
 * （{@code animation.tentacleidle} / {@code animation.tentacleattack} / {@code animation.tentaclehide}）。
 */
public class SykeTentacleEntity extends LivingEntity implements GeoEntity {

    private static final String CONTROLLER_IDLE = "idle";
    private static final String CONTROLLER_ACTION = "action";
    private static final String CONTROLLER_HIDE = "hide";

    private static final String ANIM_IDLE = "animation.tentacleidle";
    private static final String ANIM_ATTACK = "animation.tentacleattack";
    private static final String ANIM_HIDE = "animation.tentaclehide";

    private static final String TRIGGER_ATTACK = "attack";
    private static final String TRIGGER_HIDE = "hide";

    private static final String TAG_ANCHOR = "AbyssAnchor";
    private static final String TAG_BIRTH = "AbyssBirthTick";
    private static final String TAG_OWNER = "AbyssOwner";

    /** 攻击间隔：6 秒。 */
    public static final int ATTACK_INTERVAL_TICKS = 120;
    private static final String TAG_ATTACK_INTERVAL = "AbyssAttackInterval";
    private static final String TAG_AGGRO_RADIUS = "AbyssAggroRadius";
    /** 动画起手到真正抽到的延迟（tick）：与 {@code animation.tentacleattack} 的挥击帧对齐。 */
    public static final int ATTACK_HIT_DELAY_TICKS = 12;
    /** 消失动画时长（tick）：播完才移除实体与占格方块。 */
    public static final int HIDE_TICKS = 24;
    /** 存活时长：10 分钟。 */
    public static final int LIFETIME_TICKS = 12000;
    /** Radius of the Abyss Zone in blocks. */
    public static final double ZONE_RADIUS = 2.5D;
    /** 吸引仇恨的半径（格）。 */
    public static final double AGGRO_RADIUS = 4.0D;
    /** 单次抽打的基础技能伤害（点）。 */
    public static final float STRIKE_DAMAGE = 4.0F;
    /** 缓慢 II 时长：0:30。 */
    public static final int SLOW_TICKS = 600;

    /** 依次播攻击动画：同一维度同一时刻只允许一根触须处于抽打时间片里。 */
    private static final Map<net.minecraft.resources.ResourceKey<Level>, Long> STRIKE_BUSY_UNTIL = new HashMap<>();
    private static final int STRIKE_SLOT_TICKS = 24;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private BlockPos anchor = BlockPos.ZERO;
    private long birthTick = 0L;
    private long nextAttackTick = 0L;
    private int attackInterval = ATTACK_INTERVAL_TICKS;
    private int aggroRadius = (int) AGGRO_RADIUS;
    private long strikeTick = -1L;
    private long hideStartTick = -1L;
    private UUID ownerId;

    /** 已因「进入区域」加过层、当前仍在区域内的目标（离开后移除，便于再次进入再加）。 */
    private final java.util.Set<java.util.UUID> newMarks = new java.util.HashSet<>();
    private final java.util.Set<java.util.UUID> zoneOccupants = new java.util.HashSet<>();

    public SykeTentacleEntity(EntityType<? extends SykeTentacleEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setInvulnerable(true);
    }

    /**
     * 26.1.2 的 {@code Mob.setTarget} 会通过 {@code canAttack} 校验目标；触手虽然伤害免疫，
     * 但仍要能被敌对生物选为目标，否则普通怪无法保持对触手的仇恨。
     */
    @Override
    public boolean canBeSeenAsEnemy() {
        return this.isAlive() && !this.isRemoved();
    }

    /** 由立牌主动技能调用：绑定锚点（占格坐标）与召唤者。 */
    public void bindTo(BlockPos anchorPos, UUID owner) {
        bindTo(anchorPos, owner, ATTACK_INTERVAL_TICKS);
    }

    public void bindTo(BlockPos anchorPos, UUID owner, int interval) {
        bindTo(anchorPos, owner, interval, (int) AGGRO_RADIUS);
    }

    public void bindTo(BlockPos anchorPos, UUID owner, int interval, int aggroRadius) {
        this.aggroRadius = Math.max(1, aggroRadius);
        this.attackInterval = interval;
        this.anchor = anchorPos.immutable();
        this.ownerId = owner;
        this.birthTick = level().getGameTime();
        this.nextAttackTick = this.birthTick + attackInterval;
        setPos(anchorPos.getX() + 0.5D, anchorPos.getY(), anchorPos.getZ() + 0.5D);
    }

    public BlockPos getAnchor() {
        return anchor;
    }

    /** 供探针 / 立牌判定使用的召唤者 UUID。 */
    public UUID getOwnerId() {
        return ownerId;
    }

    /** 让子类 / 探针能读到「现在是不是消失阶段」。 */
    public boolean isVanishing() {
        return hideStartTick >= 0L;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // idle：过渡 5 tick，基础状态固定续播循环动画。
        controllers.add(new AnimationController<SykeTentacleEntity>(CONTROLLER_IDLE, 5,
                state -> state.setAndContinue(RawAnimation.begin().thenLoop(ANIM_IDLE))));

        // action / hide：基础状态 STOP（不占基础层），只登记可触发动画。
        controllers.add(new AnimationController<SykeTentacleEntity>(CONTROLLER_ACTION,
                state -> PlayState.STOP)
                .triggerableAnim(TRIGGER_ATTACK, RawAnimation.begin().thenPlay(ANIM_ATTACK)));
        controllers.add(new AnimationController<SykeTentacleEntity>(CONTROLLER_HIDE,
                state -> PlayState.STOP)
                .triggerableAnim(TRIGGER_HIDE, RawAnimation.begin().thenPlay(ANIM_HIDE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;

        if (birthTick <= 0L) {
            birthTick = level().getGameTime();
            nextAttackTick = birthTick + attackInterval;
        }
        lockPosition();
        removeAllEffects();
        clearFire();

        long now = level().getGameTime();

        if (hideStartTick < 0L && (now - birthTick >= LIFETIME_TICKS || ownerLostDice())) {
            startHide(now);
        }
        if (hideStartTick >= 0L) {
            if (now - hideStartTick >= HIDE_TICKS) {
                removeCollisionBlock();
                discard();
            }
            return;
        }

        if (now % 20L == 0L) aggroNearbyEnemies();
        if (now % 10L == 0L) emitZoneParticles();
        if (now % 5L == 0L) applyZoneMarks();

        if (strikeTick >= 0L && now >= strikeTick) {
            performStrike();
            strikeTick = -1L;
        }
        if (now >= nextAttackTick) {
            tryStartAttack(now);
        }
    }

    private static LivingEntity resolveOwner(ServerLevel serverLevel, UUID id) {
        if (serverLevel == null || id == null) return null;
        Player player = serverLevel.getServer().getPlayerList().getPlayer(id);
        if (player != null) return player;
        if (serverLevel.getEntity(id) instanceof LivingEntity living) return living;
        for (ServerLevel world : serverLevel.getServer().getAllLevels()) {
            if (world != serverLevel && world.getEntity(id) instanceof LivingEntity living) return living;
        }
        return null;
    }

    private boolean ownerLostDice() {
        if (ownerId == null || !(level() instanceof ServerLevel serverLevel)) return false;
        LivingEntity owner = resolveOwner(serverLevel, ownerId);
        return owner != null && !CurioSlotUtil.hasDiceEquipped(owner);
    }

    /** 钉死位置 / 朝向：不受重力、爆炸、活塞、实体挤压与传送影响。 */
    private void lockPosition() {
        setDeltaMovement(0.0D, 0.0D, 0.0D);
        double px = anchor.getX() + 0.5D;
        double py = anchor.getY();
        double pz = anchor.getZ() + 0.5D;
        if (Math.abs(getX() - px) > 1.0E-4D || Math.abs(getY() - py) > 1.0E-4D || Math.abs(getZ() - pz) > 1.0E-4D) {
            setPos(px, py, pz);
        }
        setXRot(0.0F);
        fallDistance = 0.0F;
    }


    private void startHide(long now) {
        hideStartTick = now;
        triggerAnim(CONTROLLER_HIDE, TRIGGER_HIDE);
        level().playSound(null, blockPosition(), SoundEvents.SCULK_CATALYST_BLOOM,
                SoundSource.HOSTILE, 1.0F, 0.6F);
    }

    /** 吸引范围内敌对生物的仇恨（已有更高优先级目标时不抢）。 */
    private void aggroNearbyEnemies() {
        for (LivingEntity mob : RadiusTargets.find(level(), LivingEntity.class,
                Vec3.atBottomCenterOf(anchor), aggroRadius, this::isEnemyTarget)) {
            if (!(mob instanceof Mob attacker)) continue;
            LivingEntity current = attacker.getTarget();
            if (current == null || !current.isAlive() || current == this) {
                attacker.setTarget(this);
            }
        }
    }

    /** 「魔渊区域」的地面暗紫粒子（纯视觉，半径 2.5 格）。 */
    private void emitZoneParticles() {
        if (!(level() instanceof ServerLevel serverLevel)) return;
        for (int i = 0; i < 4; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = Math.sqrt(random.nextDouble()) * ZONE_RADIUS;
            double x = anchor.getX() + 0.5D + Math.cos(angle) * distance;
            double z = anchor.getZ() + 0.5D + Math.sin(angle) * distance;
            serverLevel.sendParticles(ParticleTypes.SCULK_SOUL, x, anchor.getY() + 0.15D, z,
                    1, 0.0D, 0.02D, 0.0D, 0.0D);
        }
    }

    private boolean isEnemyTarget(LivingEntity candidate) {
        return candidate != this && candidate.isAlive() && !candidate.isSpectator() && candidate instanceof Enemy;
    }

    /** 区域内有敌对目标 ⇒ 抢一个抽打时间片并起手（同步只播动画，12 tick 后才结算）。 */
    /** 区域入场：新进入的目标立刻 +1 层并绑定施印者；离开后清除记录，下次进入可再加。 */
    private void applyZoneMarks() {
        if (ownerId == null) return;
        java.util.Set<java.util.UUID> present = new java.util.HashSet<>();
        for (LivingEntity victim : zoneTargets()) {
            present.add(victim.getUUID());
            if (zoneOccupants.add(victim.getUUID())) {
                boolean fresh = AbyssMarkManager.getOwner(victim) == null && AbyssMarkManager.getStacks(victim) == 0;
                AbyssMarkManager.apply(victim, ownerId);
                if (fresh && ownerId.equals(AbyssMarkManager.getOwner(victim))) newMarks.add(victim.getUUID());
            }
        }
        newMarks.retainAll(present);
        zoneOccupants.retainAll(present);
    }

    /** 当前在「魔渊区域」内的全部敌对目标。 */
    private List<LivingEntity> zoneTargets() {
        return RadiusTargets.find(level(), LivingEntity.class, Vec3.atBottomCenterOf(anchor),
                ZONE_RADIUS, this::isEnemyTarget);
    }

    private void tryStartAttack(long now) {
        if (zoneTargets().isEmpty()) {
            nextAttackTick = now + 20L;
            return;
        }
        Long busyUntil = STRIKE_BUSY_UNTIL.get(level().dimension());
        if (busyUntil != null && now < busyUntil) {
            nextAttackTick = now + 2L;
            return;
        }
        STRIKE_BUSY_UNTIL.put(level().dimension(), now + STRIKE_SLOT_TICKS);
        triggerAnim(CONTROLLER_ACTION, TRIGGER_ATTACK);
        strikeTick = now + ATTACK_HIT_DELAY_TICKS;
        nextAttackTick = now + attackInterval;
    }

    /** 真正的抽打：命中区域内全部敌对目标 —— 4 点技能伤害 + 每层印记 +1 + 缓慢 II + 玩家近战同款击退。 */
    private void performStrike() {
        int increased = 0;
        for (LivingEntity victim : zoneTargets()) {
            int before = AbyssMarkManager.getStacks(victim);
            float damage = STRIKE_DAMAGE + AbyssMarkManager.bonusDamage(victim);
            boolean hit = victim.hurtServer((ServerLevel) level(), ModDamageTypes.skillDamage(level(), this), damage);
            if (hit && victim.isAlive() && ownerId != null) {
                AbyssMarkManager.apply(victim, ownerId);
                if (newMarks.contains(victim.getUUID()) && AbyssMarkManager.getStacks(victim) > before
                        && ownerId.equals(AbyssMarkManager.getOwner(victim)) && ++increased == 3)
                    Adv.award(Adv.online(this, ownerId), "h55");
            }
            victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOW_TICKS, 1, false, true));
            double dx = victim.getX() - getX();
            double dz = victim.getZ() - getZ();
            double len = Math.max(Math.sqrt(dx * dx + dz * dz), 1.0E-4D);
            victim.knockback(0.4D, dx / len, dz / len);
        }
    }

    /**
     * 已有印记的精英/Boss 攻击触手时，将仇恨转给印记的施印者。
     * 普通敌对生物不走这里，继续由 {@link #aggroNearbyEnemies()} 保持对触手的仇恨。
     */
    private void redirectEliteAggro(ServerLevel level, LivingEntity attacker) {
        if (ownerId == null || !(attacker instanceof Mob mob) || !EliteTargets.isEliteOrBoss(mob)) {
            return;
        }
        UUID markOwner = AbyssMarkManager.getOwner(attacker);
        if (markOwner == null) {
            return;
        }
        LivingEntity owner = resolveOwner(level, markOwner);
        if (owner == null || !SykesSignItem.wearsSign(owner) || !owner.isAlive()
                || !owner.level().dimension().equals(level.dimension())) {
            return;
        }
        mob.setTarget(owner);
    }

    /**
     * 受伤入口（26.1.2：{@code hurt} 已 final，钩子在此）。
     *
     * <p>触须本身不受任何伤害；精英/Boss 攻击触手时转火，普通敌对生物保持仇恨。
     */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (attacker instanceof LivingEntity living && living != this && living instanceof Enemy) {
            redirectEliteAggro(level, living);
        }
        return false;
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        return true;
    }

    @Override
    public void heal(float amount) {
        // 免疫治疗：治疗量一律忽略（血量恒定）
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(double x, double y, double z) {
        // 免疫推动
    }

    @Override
    public void knockback(double strength, double x, double z) {
        // 免疫击退
    }

    @Override
    public void teleportTo(double x, double y, double z) {
        // 免疫传送
    }

    @Override
    public boolean shouldShowName() {
        return false;
    }

    @Override
    public boolean isCustomNameVisible() {
        return false;
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (!level().isClientSide()) {
            removeCollisionBlock();
        }
        super.remove(reason);
    }

    private void removeCollisionBlock() {
        if (level().isClientSide()) return;
        if (level().getBlockState(anchor).is(ModBlocks.ABYSS_TENTACLE_COLLISION.get())) {
            level().removeBlock(anchor, false);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putLong(TAG_ANCHOR, anchor.asLong());
        output.putLong(TAG_BIRTH, birthTick);
        output.putInt(TAG_ATTACK_INTERVAL, attackInterval);
        output.putInt(TAG_AGGRO_RADIUS, aggroRadius);
        if (ownerId != null) {
            output.putString(TAG_OWNER, ownerId.toString());
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        Optional<Long> anchorRead = input.getLong(TAG_ANCHOR);
        anchorRead.ifPresent(value -> anchor = BlockPos.of(value));
        attackInterval = Math.max(1, input.getIntOr(TAG_ATTACK_INTERVAL, ATTACK_INTERVAL_TICKS));
        aggroRadius = Math.max(1, input.getIntOr(TAG_AGGRO_RADIUS, (int) AGGRO_RADIUS));
        Optional<Long> birthRead = input.getLong(TAG_BIRTH);
        birthRead.ifPresent(value -> birthTick = value);
        Optional<String> ownerRead = input.getString(TAG_OWNER);
        ownerRead.ifPresent(value -> {
            try {
                ownerId = UUID.fromString(value);
            } catch (IllegalArgumentException ignored) {
                ownerId = null;
            }
        });
    }

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }
}
