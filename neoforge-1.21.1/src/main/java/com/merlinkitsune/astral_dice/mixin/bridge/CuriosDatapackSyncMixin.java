package com.merlinkitsune.astral_dice.mixin.bridge;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.common.event.CuriosEventHandler;

/** Curios 9.x 在登录和全服重载时都先读回物品，再发送完整槽位。 */
@Mixin(value = CuriosEventHandler.class, remap = false)
public abstract class CuriosDatapackSyncMixin {
    // 9.5.1 与 9.6.1 的 lambda 编号不同。仅匹配同步时的 readTag，保留克隆等其他读取路径。
    @Inject(method = "name=/^lambda\\$onDatapackSync\\$[0-9]+$/", require = 0,
            at = @At(value = "INVOKE", shift = At.Shift.AFTER,
                    target = "Ltop/theillusivec4/curios/api/type/capability/ICuriosItemHandler;readTag(Lnet/minecraft/nbt/Tag;)V"))
    private static void astralDice$prepareCuriosSnapshot(ServerPlayer player, ICuriosItemHandler inventory,
                                                         CallbackInfo ci) {
        // readTag 只标记待反序列化。重新获取能力时，Curios 才会按新定义重建共享槽位表。
        // 让原处理器接下来的 getCurios() 读取新表。直接 reset() 可能重复初始化并清空已恢复的物品。
        CuriosApi.getCuriosInventory(player);
    }
}
