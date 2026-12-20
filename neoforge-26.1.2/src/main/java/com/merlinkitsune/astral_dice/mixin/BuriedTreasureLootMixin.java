package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.event.LootInjectionHandler;
import com.merlinkitsune.astral_dice.loot.BuriedTreasureLoot;
import com.merlinkitsune.astral_dice.loot.MysteryFlashLoot;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.List;

@Mixin(LootTable.class)
public abstract class BuriedTreasureLootMixin {
    @Inject(method = "fill", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/loot/LootTable;shuffleAndSplitItems(Lit/unimi/dsi/fastutil/objects/ObjectArrayList;ILnet/minecraft/util/RandomSource;)V",
            shift = At.Shift.BEFORE), locals = LocalCapture.CAPTURE_FAILHARD)
    private void astralDice$rollFlash(Container container, LootParams params, long seed, CallbackInfo ci,
                                       LootContext context, ObjectArrayList<ItemStack> loot,
                                       RandomSource random, List<Integer> availableSlots) {
        if (!availableSlots.isEmpty()) {
            LootInjectionHandler.rollTerminalFlash(container, (LootTable) (Object) this, context, loot);
        }
    }

    // 原版在打乱物品后按顺序填槽，剩余物品会在容器放满时截断。
    @Inject(method = "fill", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/loot/LootTable;shuffleAndSplitItems(Lit/unimi/dsi/fastutil/objects/ObjectArrayList;ILnet/minecraft/util/RandomSource;)V",
            shift = At.Shift.AFTER), locals = LocalCapture.CAPTURE_FAILHARD)
    private void astralDice$keepBuriedTreasureChip(Container container, LootParams params, long seed, CallbackInfo ci,
                                                  LootContext context, ObjectArrayList<ItemStack> loot,
                                                  RandomSource random, List<Integer> availableSlots) {
        MysteryFlashLoot.keepFlash(loot, availableSlots.size());
        LootTable buriedTreasure = params.getLevel().getServer().reloadableRegistries().getLootTable(BuiltInLootTables.BURIED_TREASURE);
        if (buriedTreasure == (Object) this && buriedTreasure != LootTable.EMPTY) {
            BuriedTreasureLoot.keepBlankChip(loot, availableSlots.size());
        }
    }

    @Inject(method = "fill", at = @At("TAIL"), locals = LocalCapture.CAPTURE_FAILHARD)
    private void astralDice$trackQuestChest(Container container, LootParams params, long seed, CallbackInfo ci,
                                            LootContext context, ObjectArrayList<ItemStack> loot,
                                            RandomSource random, List<Integer> availableSlots) {
        LootInjectionHandler.afterFillChest(container, (LootTable) (Object) this, context);
    }
}
