package com.merlinkitsune.astral_dice.mixin.bridge;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.merlinkitsune.astral_dice.event.ChipSlotMigrationHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.common.CuriosCommonEvents;

@Mixin(value = CuriosCommonEvents.class, remap = false)
public abstract class CuriosChipMigrationMixin {
    // 两个调用点分别对应全服重载和单人登录。资源解析失败或能力被禁用时，Curios 不会进入这一步。
    @WrapOperation(method = "onDatapackSync", require = 0,
            at = @At(value = "INVOKE", target = "Ltop/theillusivec4/curios/api/type/capability/ICuriosItemHandler;loadDatapacks()V"))
    private void astralDice$migrateChips(ICuriosItemHandler inventory, Operation<Void> original) {
        ChipSlotMigrationHandler.migrate(inventory, () -> original.call(inventory));
    }
}
