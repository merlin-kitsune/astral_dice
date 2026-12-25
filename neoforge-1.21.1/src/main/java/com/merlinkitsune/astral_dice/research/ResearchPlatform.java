package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.effect.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.common.Tags;

final class ResearchPlatform {
    private ResearchPlatform() {}

    static boolean same(net.minecraft.world.item.ItemStack a, net.minecraft.world.item.ItemStack b) {
        return net.minecraft.world.item.ItemStack.isSameItemSameComponents(a, b);
    }

    static MobEffectInstance blessing(ServerPlayer player) {
        return player.getEffect(ModEffects.DICE_BLESSING);
    }

    static MobEffectInstance surge(ServerPlayer player) {
        return player.getEffect(ModEffects.LINGLING_SURGE);
    }

    static String dimension(ServerLevel level) {
        return level.dimension().location().toString();
    }

    static String site(ServerLevel level, StructureStart start) {
        var key = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(start.getStructure());
        String id = key != null ? key.toString() : start.getStructure().getClass().getName();
        return dimension(level) + "/" + id + "/" + start.getChunkPos().toLong();
    }

    static int oreType(BlockState state) {
        if (state.is(Tags.Blocks.ORES_GOLD)) return ResearchTrade.ORE_GOLD;
        if (state.is(Tags.Blocks.ORES_DIAMOND)) return ResearchTrade.ORE_DIAMOND;
        if (state.is(Tags.Blocks.ORES_REDSTONE)) return ResearchTrade.ORE_REDSTONE;
        return -1;
    }

    static boolean hasSilkTouch(ServerPlayer player) {
        var silkTouch = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .get(Enchantments.SILK_TOUCH).orElse(null);
        return silkTouch != null && EnchantmentHelper.getItemEnchantmentLevel(silkTouch, player.getMainHandItem()) > 0;
    }

    static boolean canHarvest(ServerPlayer player, BlockState state) {
        return player.hasCorrectToolForDrops(state);
    }

    private static volatile boolean registriesUnavailable;

    static String blockNameKey(String id) {
        if (id == null || id.isEmpty()) return "";
        if (!registriesUnavailable) {
            try {
                var rl = net.minecraft.resources.ResourceLocation.tryParse(id);
                if (rl != null && net.minecraft.core.registries.BuiltInRegistries.BLOCK.containsKey(rl)) {
                    return net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(rl).getDescriptionId();
                }
            } catch (IllegalArgumentException | LinkageError ignored) {
                registriesUnavailable = true;
            }
        }
        return "block." + id.replace(':', '.');
    }

    static String entityNameKey(String id) {
        if (id == null || id.isEmpty()) return "";
        if (!registriesUnavailable) {
            try {
                var rl = net.minecraft.resources.ResourceLocation.tryParse(id);
                if (rl != null && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(rl)) {
                    return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(rl).getDescriptionId();
                }
            } catch (IllegalArgumentException | LinkageError ignored) {
                registriesUnavailable = true;
            }
        }
        return "entity." + id.replace(':', '.');
    }
}
