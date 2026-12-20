package com.merlinkitsune.astral_dice.mixin.client;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** 供半透明渲染取贴图，并在 YSM 骑手回退时沿用原渲染器的阴影参数。 */
@Mixin(EntityRenderer.class)
public interface EntityRendererInvoker<T extends Entity> {
    @Invoker("getTextureLocation")
    ResourceLocation astral$texture(T entity);

    @Accessor("shadowStrength")
    float astral$shadowStrength();

    @Invoker("getShadowRadius")
    float astral$shadowRadius(Entity entity);
}
