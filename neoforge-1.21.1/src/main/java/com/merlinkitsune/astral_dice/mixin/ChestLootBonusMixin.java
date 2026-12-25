package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.event.LootInjectionHandler;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LootTable.class)
abstract class ChestLootBonusMixin {
    @ModifyArg(method = "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;",
            at = @At(value = "INVOKE", remap = false,
                    target = "Lnet/neoforged/neoforge/common/CommonHooks;modifyLoot(Lnet/minecraft/resources/ResourceLocation;"
                            + "Lit/unimi/dsi/fastutil/objects/ObjectArrayList;Lnet/minecraft/world/level/storage/loot/LootContext;)"
                            + "Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"), index = 1)
    private ObjectArrayList<ItemStack> astralDice$appendChestBonus(ResourceLocation id, ObjectArrayList<ItemStack> items, LootContext context) {
        LootInjectionHandler.appendChestBonus((LootTable) (Object) this, id, context, items::add);
        LootInjectionHandler.afterChestLootRoll((LootTable) (Object) this, id, context, items);
        return items;
    }
}
