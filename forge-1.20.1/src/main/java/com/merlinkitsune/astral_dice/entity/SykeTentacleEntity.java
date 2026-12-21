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
import com.merlinkitsune.starengine.geckolib.core.animatable.instance.AnimatableInstanceCache;
import com.merlinkitsune.starengine.geckolib.core.animation.AnimatableManager;
import com.merlinkitsune.starengine.geckolib.core.animation.AnimationController;
import com.merlinkitsune.starengine.geckolib.core.object.PlayState;
import com.merlinkitsune.starengine.geckolib.core.animation.RawAnimation;
import com.merlinkitsune.starengine.geckolib.util.GeckoLibUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 「魔渊触须」（原 Syke 触手，2026-11-06 由立牌「魔渊幼体」的主动技能生成）。
 *
 * <p>行为（用户裁决 m12998）：
 * <ul>
 *   <li>存活 10 分钟；到期播「缩入地下」动画后消失，并移除自身的占格方块；</li>
 *   <li>每 6 秒对进入「魔渊区域」（以触须为中心的 2.5 格半径）内的敌对生物发动一次抽打：4 点技能伤害 +
 *       缓慢 II (0:30)，并附带玩家近战同款击退；命中时机 = 动画 12 tick 之后（真的抽到身上才结算）；</li>
 *   <li>吸引 4 格内敌对生物仇恨；被攻击（虽然免疫）时：普通敌对生物保持对触手的仇恨，精英/Boss 被施加印记后把仇恨转回印记绑定者；</li>
 *   <li>完全免疫伤害 / 治疗 / 状态效果，不会被推动、击退或传送；</li>
 *   <li>场上有多个触须时按「出生先后」依次播放攻击动画（共享 {@link #STRIKE_BUSY_UNTIL} 时间片）；</li>
 *   <li>不显示名牌、不显示血量（{@link #shouldShowName()} 恒 false）。</li>
 * </ul>
 *
 * <p>动画资源沿用 {@code geckolib/…/sykestentacle.*}，新增 {@code animation.tentaclehide} 作消失动画
 * （对 {@code root} 骨做 Y 位移关键帧，整体沉入地下）。
 */
public class SykeTentacleEntity extends LivingEntity implements GeoEntity {

    private static final String CONTROLLER_IDLE = "idle";
    private static final String CONTROLLER_ACTION = "action";
    private static final String CONTROLLER_HIDE = "hide";

    private static final String ANIM_IDLE = "animation.tentacleidle";
    private static final String ANIM_ATTACK = "animation.tentacleattack";
    private static final String ANIM_HIDE = "animation.tentaclehide";

    private static final String TAG_ANCHOR_X = "AbyssAnchorX";
    private static final String TAG_ANCHOR_Y = "AbyssAnchorY";
    private static final String TAG_ANCHOR_Z = "AbyssAnchorZ";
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
    private static final Map<ResourceKey<Level>, Long> STRIKE_BUSY_UNTIL = new HashMap<>();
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

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, CONTROLLER_IDLE, 5,
                state -> state.setAndContinue(RawAnimation.begin().thenLoop(ANIM_IDLE))));
        controllers.add(new AnimationController<>(this, CONTROLLER_ACTION, state -> PlayState.STOP)
                .triggerableAnim("attack", RawAnimation.begin().thenPlay(ANIM_ATTACK)));
        controllers.add(new AnimationController<>(this, CONTROLLER_HIDE, state -> PlayState.STOP)
                .triggerableAnim("hide", RawAnimation.begin().thenPlay(ANIM_HIDE)));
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
        astralClearFire();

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

    /** 灭火（父类 clearFire 是 public，改名避免降低可见性）。 */
    private void astralClearFire() {
        if (getRemainingFireTicks() > 0) setRemainingFireTicks(0);
    }

    private void startHide(long now) {
        hideStartTick = now;
        triggerAnim(CONTROLLER_HIDE, "hide");
        level().playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.SCULK_CATALYST_BLOOM,
                net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 0.6F);
    }

    /** 吸引范围内敌对生物的仇恨（已有更高优先级目标时不抢）。 */
    private void aggroNearbyEnemies() {
        for (LivingEntity mob : RadiusTargets.find(level(), LivingEntity.class,
                Vec3.atBottomCenterOf(anchor), aggroRadius, this::isEnemyTarget)) {
            if (mob instanceof net.minecraft.world.entity.Mob attacker) {
                LivingEntity current = attacker.getTarget();
                if (current == null || !current.isAlive() || current == this) {
                    attacker.setTarget(this);
                }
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
        boolean hasTarget = !zoneTargets().isEmpty();
        if (!hasTarget) {
            nextAttackTick = now + 20L;
            return;
        }
        Long busyUntil = STRIKE_BUSY_UNTIL.get(level().dimension());
        if (busyUntil != null && now < busyUntil) {
            nextAttackTick = now + 2L;
            return;
        }
        STRIKE_BUSY_UNTIL.put(level().dimension(), now + STRIKE_SLOT_TICKS);
        triggerAnim(CONTROLLER_ACTION, "attack");
        strikeTick = now + ATTACK_HIT_DELAY_TICKS;
        nextAttackTick = now + attackInterval;
    }

    /** 真正的抽打：命中区域内全部敌对目标 —— 4 点技能伤害 + 每层印记 +1 + 缓慢 II + 玩家近战同款击退。 */
    private void performStrike() {
        int increased = 0;
        List<LivingEntity> victims = zoneTargets();
        for (LivingEntity victim : victims) {
            int before = AbyssMarkManager.getStacks(victim);
            float damage = STRIKE_DAMAGE + AbyssMarkManager.bonusDamage(victim);
            boolean hit = victim.hurt(ModDamageTypes.skillDamage(level(), this), damage);
            if (hit && victim.isAlive() && ownerId != null) {
                AbyssMarkManager.apply(victim, ownerId);
                if (newMarks.contains(victim.getUUID()) && AbyssMarkManager.getStacks(victim) > before
                        && ownerId.equals(AbyssMarkManager.getOwner(victim)) && ++increased == 3)
                    Adv.award(Adv.online(this, ownerId), "h55");
            }
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SLOW_TICKS, 1, false, true));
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
    private void redirectEliteAggro(LivingEntity attacker) {
        if (ownerId == null || !(attacker instanceof Mob mob) || !EliteTargets.isEliteOrBoss(mob)) {
            return;
        }
        if (!(level() instanceof ServerLevel serverLevel)) {
            return;
        }
        UUID markOwner = AbyssMarkManager.getOwner(attacker);
        if (markOwner == null) {
            return;
        }
        LivingEntity owner = resolveOwner(serverLevel, markOwner);
        if (owner == null || !SykesSignItem.wearsSign(owner) || !owner.isAlive()
                || !owner.level().dimension().equals(serverLevel.dimension())) {
            return;
        }
        mob.setTarget(owner);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide()) {
            Entity attacker = source.getEntity();
            if (attacker instanceof LivingEntity living && living != this && living instanceof Enemy) {
                redirectEliteAggro(living);
            }
        }
        return false;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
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
    public void remove(RemovalReason reason) {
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
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt(TAG_ANCHOR_X, anchor.getX());
        tag.putInt(TAG_ANCHOR_Y, anchor.getY());
        tag.putInt(TAG_ANCHOR_Z, anchor.getZ());
        tag.putLong(TAG_BIRTH, birthTick);
        tag.putInt(TAG_ATTACK_INTERVAL, attackInterval);
        tag.putInt(TAG_AGGRO_RADIUS, aggroRadius);
        if (ownerId != null) {
            tag.putUUID(TAG_OWNER, ownerId);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(TAG_ANCHOR_X)) {
            anchor = new BlockPos(tag.getInt(TAG_ANCHOR_X), tag.getInt(TAG_ANCHOR_Y), tag.getInt(TAG_ANCHOR_Z));
        }
        birthTick = tag.getLong(TAG_BIRTH);
        attackInterval = tag.contains(TAG_ATTACK_INTERVAL) ? Math.max(1, tag.getInt(TAG_ATTACK_INTERVAL)) : ATTACK_INTERVAL_TICKS;
        aggroRadius = tag.contains(TAG_AGGRO_RADIUS) ? Math.max(1, tag.getInt(TAG_AGGRO_RADIUS)) : (int) AGGRO_RADIUS;
        if (tag.hasUUID(TAG_OWNER)) {
            ownerId = tag.getUUID(TAG_OWNER);
        }
    }

    /** 供探针 / 立牌判定使用的召唤者 UUID。 */
    public UUID getOwnerId() {
        return ownerId;
    }

    @Override
    public Iterable<ItemStack> getArmorSlots() {
        return List.of();
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        // 没有装备栏
    }

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    /** 预留：让子类/探针能读到「现在是不是消失阶段」。 */
    public boolean isVanishing() {
        return hideStartTick >= 0L;
    }
}
