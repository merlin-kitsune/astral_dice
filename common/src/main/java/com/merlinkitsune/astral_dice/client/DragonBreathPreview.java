package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.item.sign.DragonSkill;
import com.merlinkitsune.astral_dice.party.AiSignals;
import java.util.ArrayList;
import java.util.List;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The local preview command shares its visuals with independently tracked server casts. */
final class DragonBreathPreview {
    static final int IMPACT = DragonSkill.DELAY;
    static final int DURATION = 44;
    private static final int RANGE = 24;
    private static DragonBreathPreview active;
    private static final List<DragonBreathPreview> casts = new ArrayList<>();

    private final ClientLevel level;
    private final long start;
    private final int radius;
    private final float yaw;
    private final float height;
    private LivingEntity target;
    private Vec3 previous;
    private Vec3 center;
    private DragonSealSurface surface;

    private DragonBreathPreview(ClientLevel level, LivingEntity target, Vec3 center, Vec3 eye, boolean lv5) {
        this(level, target, center, eye, lv5 ? 6 : 4, level.getGameTime());
    }

    private DragonBreathPreview(ClientLevel level, LivingEntity target, Vec3 center, Vec3 eye, int radius, long start) {
        this.level = level;
        this.start = start;
        this.target = target;
        this.center = this.previous = center;
        this.radius = radius;
        this.height = target == null ? 1.8F : target.getBbHeight();
        // Orient once at cast time. Walking around the effect must not rotate the head.
        this.yaw = (float) Math.atan2(eye.x - center.x, eye.z - center.z);
        this.surface = DragonSealSurface.sample(level, center, radius);
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        AiSignals.setRenderer(DragonBreathPreview::receive);
        dispatcher.register(LiteralArgumentBuilder.<CommandSourceStack>literal("astralbreath")
                .executes(ctx -> cast(ctx.getSource(), false))
                .then(LiteralArgumentBuilder.<CommandSourceStack>literal("lv5")
                        .executes(ctx -> cast(ctx.getSource(), true))));
    }

    private static int cast(CommandSourceStack source, boolean lv5) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (level == null || player == null) return 0;

        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getViewVector(1.0F).scale(RANGE));
        BlockHitResult ground = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
        Vec3 limit = ground.getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, limit, new AABB(eye, limit).inflate(1),
                entity -> entity instanceof LivingEntity && entity.isAlive() && entity.isPickable()
                        && !entity.isSpectator() && !entity.isInvisibleTo(player), eye.distanceToSqr(limit));
        if (hit != null && hit.getEntity() instanceof LivingEntity living) {
            active = new DragonBreathPreview(level, living, living.position(), eye, lv5);
        } else if (ground.getType() == HitResult.Type.BLOCK && ground.getDirection() == Direction.UP) {
            active = new DragonBreathPreview(level, null, limit, eye, lv5);
        } else {
            source.sendFailure(Component.translatable("command.astral_dice.astralbreath.aim", RANGE));
            return 0;
        }
        return Command.SINGLE_SUCCESS;
    }

    private static void receive(AiSignals.Breath msg) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || msg.radius() < 1 || msg.radius() > 6) return;
        LivingEntity entity = level.getEntity(msg.target()) instanceof LivingEntity e ? e : null;
        casts.add(new DragonBreathPreview(level, entity, msg.center(), msg.eye(), msg.radius(), msg.start()));
    }

    static void tick() {
        if (active == null && casts.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (active != null && active.finished(mc)) active = null;
        casts.removeIf(cast -> cast.finished(mc));
    }

    private boolean finished(Minecraft mc) {
        if (mc.level != level || mc.player == null) return true;
        long age = level.getGameTime() - start;
        if (age >= DURATION) return true;
        if (!mc.isPaused() && age >= 0) update(age);
        return false;
    }

    private void update(long age) {
        previous = center;
        if (target == null) return;
        if (age > IMPACT || target.level() != level || !target.isAlive() || target.isRemoved()
                || target.isInvisibleTo(Minecraft.getInstance().player)) {
            target = null;
            return;
        }
        center = target.position();
        if (!surface.covers(center)) surface = DragonSealSurface.sample(level, center, radius);
    }

    /** Immutable snapshot. Even deferred renderers never look up a live entity or world while drawing. */
    record Frame(Vec3 center, float age, int radius, float yaw, float height, DragonSealSurface surface) {}

    static List<Frame> frames(ClientLevel level, float partialTick) {
        if (active == null && casts.isEmpty()) return List.of();
        List<Frame> out = new ArrayList<>(casts.size() + 1);
        if (active != null) active.addFrame(level, partialTick, out);
        for (var cast : casts) cast.addFrame(level, partialTick, out);
        return List.copyOf(out);
    }

    private void addFrame(ClientLevel level, float partialTick, List<Frame> out) {
        DragonBreathPreview cast = this;
        if (level != cast.level) return;
        long elapsed = level.getGameTime() - cast.start;
        if (elapsed < 0 || elapsed >= DURATION) return;
        Vec3 at = elapsed < IMPACT ? cast.previous.lerp(cast.center, partialTick) : cast.center;
        out.add(new Frame(at, elapsed + partialTick, cast.radius, cast.yaw, cast.height, cast.surface));
    }
}
