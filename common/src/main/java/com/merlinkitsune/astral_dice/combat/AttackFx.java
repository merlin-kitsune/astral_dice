package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.network.AttackFxPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Each cast owns its own id, even when several players hit the same target in the same tick. */
public enum AttackFx {
    LASER(DamageCardFxScheduler.DELAY_TICKS, DamageCardFxScheduler.BEAM_TICKS),
    CANNON(DamageCardFxScheduler.DELAY_TICKS, DamageCardFxScheduler.BEAM_TICKS),
    BRICK(40, 12),
    BLAST(DamageCardFxScheduler.DELAY_TICKS, 14),
    BOMB(OrbitalBombardmentManager.FALL_TICKS, 13),
    SWORD(SwordInStoneRainManager.CHARGE_TICKS + SwordInStoneRainManager.FALL_TICKS, 12),
    SAKURA(0, 26),
    PAGE(0, 13),
    PURPLE_STAR(ShootingStarManager.FALL_TICKS, 10),
    GOLDEN_STAR(ShootingStarManager.FALL_TICKS, 10);

    private static int nextId;
    private final int preparation;
    private final int aftermath;

    AttackFx(int preparation, int aftermath) {
        this.preparation = preparation;
        this.aftermath = aftermath;
    }

    /** Called on the server thread. The impact packet replaces the preview, never the other way around. */
    public Cue begin(LivingEntity caster, LivingEntity target, Vec3 origin) {
        return begin(caster, target, origin, preparation);
    }

    public static Cue launchPage(LivingEntity caster, LivingEntity target, Vec3 origin, int flightTicks) {
        return PAGE.begin(caster, target, origin, flightTicks);
    }

    private Cue begin(LivingEntity caster, LivingEntity target, Vec3 origin, int previewTicks) {
        float yaw = (float) Math.atan2(caster.getX() - target.getX(), caster.getZ() - target.getZ());
        Cue cue = new Cue(this, ++nextId, target.getId(), origin, target.getBbHeight(), yaw, false, previewTicks);
        if (previewTicks > 0 && caster.level() == target.level()) AttackFxPayload.send(target, cue);
        return cue;
    }

    public record Cue(AttackFx kind, int id, int targetId, Vec3 origin, float height, float yaw, boolean hit, int duration) {
        public Cue(AttackFx kind, int id, int targetId, Vec3 origin, float height, float yaw, boolean hit) {
            this(kind, id, targetId, origin, height, yaw, hit, hit ? kind.aftermath : kind.preparation);
        }

        public void impact(LivingEntity target, Vec3 contact) {
            AttackFxPayload.send(target, new Cue(kind, id, targetId, contact, target.getBbHeight(), yaw, true));
        }

        public void write(FriendlyByteBuf buf) {
            buf.writeEnum(kind);
            buf.writeVarInt(id);
            buf.writeVarInt(targetId);
            buf.writeDouble(origin.x);
            buf.writeDouble(origin.y);
            buf.writeDouble(origin.z);
            buf.writeFloat(height);
            buf.writeFloat(yaw);
            buf.writeBoolean(hit);
            if (kind == PAGE && !hit) buf.writeVarInt(duration);
        }

        public static Cue read(FriendlyByteBuf buf) {
            AttackFx kind = buf.readEnum(AttackFx.class);
            int id = buf.readVarInt(), targetId = buf.readVarInt();
            Vec3 origin = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
            float height = buf.readFloat(), yaw = buf.readFloat();
            boolean hit = buf.readBoolean();
            if (kind == PAGE && !hit) return new Cue(kind, id, targetId, origin, height, yaw, false, buf.readVarInt());
            return new Cue(kind, id, targetId, origin, height, yaw, hit);
        }
    }
}
