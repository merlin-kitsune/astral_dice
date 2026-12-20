package com.merlinkitsune.astral_dice.mixin.client;

import com.merlinkitsune.astral_dice.client.MotorcycleRenderer;
import com.merlinkitsune.astral_dice.client.YsmMotorcycleFrame;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.nio.ByteBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Optional, exact YSM 2.6.5 public Java draw signature. No YSM types in our
 * descriptors, no native interception. Unknown builds retain YSM's own pose.
 */
@Pseudo
@Mixin(targets = MotorcycleRenderer.YSM_TARGET, remap = false)
public abstract class YsmMotorcycleMeshMixin implements YsmMotorcycleFrame.MeshHook {
    private static final String DRAW = MotorcycleRenderer.YSM_DRAW;

    @Inject(method = DRAW, at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void astral$hideSecondRider(CallbackInfo ci) {
        if (YsmMotorcycleFrame.current() == YsmMotorcycleFrame.HIDDEN) ci.cancel();
    }

    private static YsmMotorcycleFrame astral$bindRider(Object mesh) {
        YsmMotorcycleFrame frame = YsmMotorcycleFrame.current();
        if (frame == YsmMotorcycleFrame.HIDDEN) return null;
        if (frame != null) {
            frame.bind(mesh, "OO0OoO00ooOOo0o00O000OoO", "o0oo0000oooOo0ooOOOo0OOo",
                    "O0OoOoO0oo0O00O0ooo0o0OO", "OOOOoooo000OO0Ooo0o00ooO");
        }
        return frame;
    }

    @ModifyVariable(method = DRAW, at = @At("HEAD"), argsOnly = true, index = 1, require = 0, remap = false)
    private static PoseStack.Pose astral$bikeOrigin(PoseStack.Pose pose, VertexConsumer consumer,
                                                   PoseStack.Pose input, @Coerce Object mesh, ByteBuffer bones) {
        YsmMotorcycleFrame frame = astral$bindRider(mesh);
        return frame == null || bones == null ? pose : frame.transform(pose, bones.capacity() / Float.BYTES);
    }

    @ModifyVariable(method = DRAW, at = @At("HEAD"), argsOnly = true, index = 3, require = 0, remap = false)
    private static ByteBuffer astral$bikePose(ByteBuffer bones, VertexConsumer consumer,
                                           PoseStack.Pose input, @Coerce Object mesh) {
        YsmMotorcycleFrame frame = astral$bindRider(mesh);
        return frame == null || bones == null ? bones : frame.apply(bones);
    }
}
