package com.merlinkitsune.astral_dice.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/** One world draw, never a global "YSM player" flag. A vanilla fallback and the YSM
 * mesh are mutually exclusive even if players change models on the same vehicle. */
public final class YsmMotorcycleFrame {
    /** Suppress YSM geometry only. Leave Minecraft's shadow, fire and debug draws intact. */
    public static final YsmMotorcycleFrame HIDDEN = new YsmMotorcycleFrame();
    private static final ThreadLocal<Scope> ACTIVE = new ThreadLocal<>();

    /** Marker added by the optional mesh mixin. A changed signature can still leave
     * this marker in place, so verify both before relying on mesh-only suppression. */
    public interface MeshHook {}

    static boolean hasMeshHook(String owner, String draw) {
        try {
            Class<?> type = Class.forName(owner, false, YsmMotorcycleFrame.class.getClassLoader());
            if (MeshHook.class.isAssignableFrom(type)) {
                for (var method : type.getDeclaredMethods()) {
                    if (draw.equals(method.getName() + org.objectweb.asm.Type.getMethodDescriptor(method))) return true;
                }
            }
        } catch (ClassNotFoundException | LinkageError | SecurityException ignored) {
            // Other YSM versions may not expose this loader's mesh entry point.
        }
        return false;
    }
    private record Scope(Object owner, YsmMotorcycleFrame frame, Scope parent) {}

    private final int player;
    private final Runnable vanilla;
    private final PoseStack.Pose pose;
    private final YsmRiderRig.Clip clip = new YsmRiderRig.Clip();
    private Object lastMesh;
    private YsmRiderRig rig;
    private boolean drawn;

    private YsmMotorcycleFrame() {
        player = -1;
        vanilla = null;
        pose = null;
    }

    YsmMotorcycleFrame(int player, Runnable vanilla, PoseStack origin, float yaw,
                       MotorcyclePose.Slope slope, MotorcyclePose animation, float phase) {
        this.player = player;
        this.vanilla = vanilla;
        PoseStack target = origin(origin, 0, 0, 0);
        target.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        slope.apply(target);
        this.pose = target.last();
        animation.sample(phase, clip);
    }

    public static PoseStack origin(PoseStack stack, double x, double y, double z) {
        PoseStack own = new PoseStack();
        own.last().pose().set(stack.last().pose());
        own.last().normal().set(stack.last().normal());
        own.translate(x, y, z);
        return own;
    }

    public static void enter(Object owner, YsmMotorcycleFrame frame) {
        Scope parent = ACTIVE.get();
        if (frame != null || parent != null) ACTIVE.set(new Scope(owner, frame, parent));
    }

    public static void leave(Object owner) {
        Scope scope = ACTIVE.get();
        if (scope != null && scope.owner == owner) {
            if (scope.parent == null) ACTIVE.remove();
            else ACTIVE.set(scope.parent);
        }
    }

    public static YsmMotorcycleFrame current() {
        Scope scope = ACTIVE.get();
        return scope == null ? null : scope.frame;
    }

    static void drawVanilla(int player) {
        YsmMotorcycleFrame frame = current();
        if (frame != null && frame != HIDDEN && frame.player == player && !frame.drawn) {
            frame.drawn = true;
            frame.vanilla.run();
        }
    }

    // Called only at YSM's Java mesh submission boundary, on the rendering thread.
    public void bind(Object mesh, String names, String x, String y, String z) {
        if (mesh != lastMesh) {
            lastMesh = mesh;
            rig = mesh == null ? null : YsmRiderRig.lookup(mesh, names, x, y, z);
        }
    }

    public PoseStack.Pose transform(PoseStack.Pose original, int floats) {
        return rig != null && rig.floats() == floats ? pose : original;
    }

    public float[] apply(float[] source) {
        if (rig == null || source.length != rig.floats()) return source;
        float[] copy = source.clone();
        rig.apply(FloatBuffer.wrap(copy), clip);
        return copy;
    }

    // YSM 26 submits a native-order copy to deferred geometry. Never mutate its buffer:
    // other passes, previews and the next frame can all still refer to it.
    public ByteBuffer apply(ByteBuffer source) {
        if (rig == null || source.capacity() != rig.floats() * Float.BYTES) return source;
        ByteBuffer copy = ByteBuffer.allocateDirect(source.capacity()).order(ByteOrder.nativeOrder());
        copy.put(0, source, 0, source.capacity());
        rig.apply(copy.asFloatBuffer(), clip);
        return copy;
    }
}
