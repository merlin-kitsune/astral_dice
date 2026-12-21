package com.merlinkitsune.astral_dice.party;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import java.util.UUID;
import java.util.function.Consumer;

/** Server-to-client only. An allowance can go to a player without a Token wallet. */
public final class AiSignals {
    private AiSignals() {}
    public record Allowance(UUID player, int plays, long until) {
        public void write(FriendlyByteBuf buf) {
            buf.writeUUID(player);
            buf.writeVarInt(plays);
            buf.writeVarLong(until);
        }
        public static Allowance read(FriendlyByteBuf buf) {
            return new Allowance(buf.readUUID(), buf.readVarInt(), buf.readVarLong());
        }
    }
    public record Breath(int target, Vec3 center, Vec3 eye, int radius, long start) {
        public void write(FriendlyByteBuf buf) {
            buf.writeVarInt(target);
            buf.writeDouble(center.x).writeDouble(center.y).writeDouble(center.z);
            buf.writeDouble(eye.x).writeDouble(eye.y).writeDouble(eye.z);
            buf.writeVarInt(radius);
            buf.writeVarLong(start);
        }
        public static Breath read(FriendlyByteBuf buf) {
            return new Breath(buf.readVarInt(), new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()),
                    new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), buf.readVarInt(), buf.readVarLong());
        }
    }

    private static volatile Allowance local;
    private static Consumer<Breath> renderer = ignored -> {};
    public static void setRenderer(Consumer<Breath> listener) { renderer = listener; }
    public static void reset() { local = null; }
    public static void receive(Allowance allowance) { local = allowance; }
    public static void receive(Breath cast) { renderer.accept(cast); }
    public static int extra(Player player) {
        Allowance value = local;
        return value != null && value.player.equals(player.getUUID()) && value.until > player.level().getGameTime()
                ? value.plays : 0;
    }
    public static void sync(ServerPlayer p, int plays, long until) {
        PartyWire.sendAllowance(p, new Allowance(p.getUUID(), plays, until));
    }
    public static void show(ServerPlayer p, LivingEntity anchor, int radius) {
        show((LivingEntity) p, anchor, radius);
    }
    public static void show(LivingEntity caster, LivingEntity anchor, int radius) {
        Breath packet = new Breath(anchor.getId(), anchor.position(), caster.getEyePosition(), radius, caster.level().getGameTime());
        for (Player viewer : caster.level().players()) {
            if (viewer instanceof ServerPlayer client && viewer.distanceToSqr(anchor) <= 96 * 96)
                PartyWire.sendBreath(client, packet);
        }
    }
}
