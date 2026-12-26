package com.merlinkitsune.astral_dice.mixin.client;

import com.merlinkitsune.astral_dice.client.TargetSelectionHighlighter;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Observe the world projection after camera effects. HUD uses a different overload. */
@Mixin(GameRenderer.class)
public abstract class TargetProjectionMixin {
    @ModifyArg(method = "renderLevel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/ProjectionMatrixBuffer;getBuffer(Lorg/joml/Matrix4f;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"),
            index = 0, require = 0)
    private Matrix4f astralDice$captureWorldProjection(Matrix4f projection) {
        TargetSelectionHighlighter.captureWorldProjection(projection);
        return projection;
    }
}
