package com.merlinkitsune.astral_dice.mixin.client;

import com.merlinkitsune.astral_dice.effect.ModEffects;
import net.minecraft.client.gui.Gui;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 抑制「层数递减类」效果(治愈 / 标记 / 精密技巧 / 赋能)在客户端的「即将到期」闪烁。
 *
 * <p><b>闪烁来源(原版)</b>:26.1.2 的 {@code net.minecraft.client.gui.Gui#extractEffects}
 * (1.21.1 同名逻辑叫 {@code renderEffects};26.1.2 反编译源码 {@code net/minecraft/client/gui/Gui.java}
 * 第 521 行起,层注册见同文件 :242 {@code layerManager.add(EFFECTS, this::extractEffects, guiVisible)})
 * 对 HUD 效果图标做即将到期脉冲:
 * <pre>
 * if (mobeffectinstance.endsWithin(200)) {          // 实例剩余时长 &lt;= 200 tick(10 秒)
 *     int k = mobeffectinstance.getDuration();
 *     int l = 10 - k / 20;
 *     f = Mth.clamp(k / 10.0F / 5.0F * 0.5F, 0.0F, 0.5F)
 *         + Mth.cos(k * (float) Math.PI / 5.0F) * Mth.clamp(l / 10.0F * 0.25F, 0.0F, 0.25F);
 * }
 * ...
 * guiGraphics.setColor(1.0F, 1.0F, 1.0F, f);        // 图标 alpha 按 cos 振荡 = 闪烁
 * guiGraphics.blit(..., textureatlassprite);
 * </pre>
 * 触发条件只有「非 ambient」+「{@code endsWithin(200)}」两条,<b>与层数无关</b>;
 * alpha 只作用于图标,背景不受影响。
 *
 * <p><b>物品栏效果面板本身不闪烁</b>:{@code EffectRenderingInventoryScreen#renderIcons}
 * (同版本第 112~127 行)只有一次 {@code guiGraphics.blit(...)},既无 {@code setColor} 也无
 * {@code endsWithin},面板侧不存在闪烁逻辑,故只需压制上面这一处 HUD 脉冲。
 *
 * 这些效果的时长用作减层计时器。例如精密技巧每 1200 刻减 1 层。
 * 仅取消 HUD 闪烁，保留效果实例的真实持续时间。
 */
@Mixin(Gui.class)
public abstract class GuiMixin {

    @Redirect(method = "extractEffects",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/effect/MobEffectInstance;endsWithin(I)Z"))
    private boolean astralDice$suppressExpiryFlash(MobEffectInstance instance, int duration) {
        MobEffect effect = instance.getEffect().value();
        if (effect == ModEffects.HEALING.get()
                || effect == ModEffects.MARKED.get()
                || effect == ModEffects.WEAKNESS_REVEAL.get()
                || effect == ModEffects.EMPOWER.get()) {
            return false;
        }
        return instance.endsWithin(duration);
    }
}
