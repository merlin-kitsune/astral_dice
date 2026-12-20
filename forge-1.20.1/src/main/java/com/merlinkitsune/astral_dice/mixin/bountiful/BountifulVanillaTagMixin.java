package com.merlinkitsune.astral_dice.mixin.bountiful;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Pseudo
@Mixin(targets = "io.ejekta.bountiful.util.ExtMiscKt", priority = 0, remap = false)
abstract class BountifulVanillaTagMixin {
    @Inject(method = "getTagItems", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private static void astralDice$keepVanillaTagItems(RegistryAccess access, TagKey<Item> key,
                                                      CallbackInfoReturnable<List<Item>> cir) {
        if ("minecraft".equals(key.location().getNamespace())) {
            cir.setReturnValue(cir.getReturnValue().stream()
                    .filter(item -> "minecraft".equals(BuiltInRegistries.ITEM.getKey(item).getNamespace()))
                    .toList());
        }
    }
}
