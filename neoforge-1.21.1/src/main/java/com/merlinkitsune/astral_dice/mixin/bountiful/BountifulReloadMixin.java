package com.merlinkitsune.astral_dice.mixin.bountiful;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.compat.bountiful.BountifulReload;
import com.merlinkitsune.astral_dice.item.AstralRarities;
import com.merlinkitsune.astral_dice.item.card.ExclusiveCardUtil;
import com.merlinkitsune.astral_dice.item.chip.BaseChipItem;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import com.merlinkitsune.astral_dice.item.dice.DiceTierRegistry;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.starengine.api.content.chip.Chips;
import com.merlinkitsune.starengine.api.content.sign.Signs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

@Pseudo
@Mixin(targets = "io.ejekta.bountiful.config.BountifulIO", priority = 0, remap = false)
abstract class BountifulReloadMixin {
    @Inject(method = "doContentReload(Lnet/minecraft/server/packs/resources/ResourceManager;)V",
            at = @At("RETURN"), remap = false, require = 0)
    private void astralDice$finishBountifulReload(CallbackInfo ci) {
        ModList mods = ModList.get();
        String astral = AstralDiceMod.MODID;
        var nativeMod = mods.getModFileById("bountiful");
        var astralMod = mods.getModFileById(astral);
        if (nativeMod == null || astralMod == null) {
            return;
        }
        Map<String, Path> addons = new TreeMap<>();
        for (var mod : mods.getMods()) {
            if (mod.getDependencies().stream().anyMatch(dep -> dep.getModId().equals(astral) && dep.getType() == IModInfo.DependencyType.REQUIRED)) {
                addons.put(mod.getModId(), mod.getOwningFile().getFile().findResource("data", "bountiful"));
            }
        }
        BountifulReload.finish(getClass().getClassLoader(), true,
                nativeMod.getFile().findResource("data", "bountiful"),
                astralMod.getFile().findResource("data", "bountiful"), addons,
                BountifulReloadMixin::astralDice$eligibleAddonItem);
    }

    @Unique
    private static boolean astralDice$eligibleAddonItem(String id) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        if (key == null) {
            return false;
        }
        var item = BuiltInRegistries.ITEM.getOptional(key).orElse(null);
        if (item == null || item instanceof BaseChipItem || item instanceof BaseSignItem
                || Chips.get(id) != null || Signs.get(id) != null) {
            return false;
        }
        ItemStack stack = item.getDefaultInstance();
        if (stack.getRarity() == AstralRarities.pinnacle() || stack.getRarity() == AstralRarities.bizarre()) {
            return false;
        }
        var tier = DiceTierRegistry.get(stack);
        if (tier != null) {
            return tier.cardSlots() <= 8;
        }
        return !(item instanceof DiceCurioItem) && !ExclusiveCardUtil.isExclusive(stack);
    }
}
