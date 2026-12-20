package com.merlinkitsune.astral_dice.entity;

import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.item.HealingManager;
import com.merlinkitsune.astral_dice.item.MaidHealing;
import com.merlinkitsune.astral_dice.item.sign.LuluPotential;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** 由服务端按游戏时间判定融化和接触拾取。 */
public abstract class AbstractLittleSlime extends Entity {
    protected static final String EXPIRES_AT = "ExpiresAt";
    protected UUID owner;
    protected boolean paired;

    public final void markPair() {
        paired = true;
    }
    protected long expiresAt;

    protected AbstractLittleSlime(EntityType<?> type, Level level) {
        super(type, level);
    }

    public final void place(UUID owner, Vec3 pos) {
        this.owner = owner;
        expiresAt = level().getGameTime() + LuluPotential.LIFETIME_TICKS;
        setPos(pos.x, pos.y, pos.z);
    }

    @Override
    public void tick() {
        super.tick();
        if (isRemoved() || !(level() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        // 旧存档没有生成时刻，首次加载仍有效的旧实体时补一次完整寿命。
        if (expiresAt == 0 && LuluPotential.claimLegacy(level, owner, getUUID())) {
            expiresAt = now + LuluPotential.LIFETIME_TICKS;
        }
        if (now >= expiresAt) {
            discard();
            if (now == expiresAt && expiresAt > 0) {
                level.sendParticles(ParticleTypes.ITEM_SLIME, getX(), getY() + 0.1, getZ(), 6, 0.24, 0.04, 0.24, 0.01);
            }
            return;
        }

        // 静止时分批用实体碰撞复查脚下的实际高度，半砖被挖掉后也能继续下落。
        if (!onGround() || (tickCount + getId()) % 4 == 0) {
            double dy = Math.max(-1.0D, getDeltaMovement().y - 0.04D);
            move(MoverType.SELF, new Vec3(0, dy, 0));
            setDeltaMovement(0, onGround() ? 0 : dy * 0.98D, 0);
        }
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox(),
                AbstractLittleSlime::canPickUp)) {
            // 先销毁再发放，避免治疗回调重入时重复领取。
            var placer = Adv.online(target, owner);
            boolean feast = placer != null && target != placer && level.getEntities(
                    net.minecraft.world.level.entity.EntityTypeTest.forClass(AbstractLittleSlime.class),
                    slime -> !slime.isRemoved() && owner.equals(slime.owner) && slime.expiresAt > now).size() >= 4;
            discard();
            if (target instanceof Player player) HealingManager.add(player, LuluPotential.HEALING_POINTS);
            else MaidHealing.add(target, LuluPotential.HEALING_POINTS);
            target.heal(LuluPotential.RECOVERY);
            if (feast) Adv.award(placer, "h69");
            if (paired && placer == target) Adv.award(placer, "h68");
            level.sendParticles(ParticleTypes.HEART, getX(), getY() + 0.4, getZ(), 3, 0.2, 0.1, 0.2, 0.0);
            return;
        }
    }

    private static boolean canPickUp(LivingEntity target) {
        return target.isAlive() && !target.isSpectator()
                && (target instanceof Player || MaidHealing.isMaid(target));
    }
}
