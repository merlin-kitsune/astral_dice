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
import net.minecraftforge.common.Tags;

final class ResearchPlatform {
    private ResearchPlatform() {}

    static boolean same(net.minecraft.world.item.ItemStack a, net.minecraft.world.item.ItemStack b) {
        return net.minecraft.world.item.ItemStack.isSameItemSameTags(a, b);
    }

    static MobEffectInstance blessing(ServerPlayer player) {
        return player.getEffect(ModEffects.DICE_BLESSING.get());
    }

    static MobEffectInstance surge(ServerPlayer player) {
        return player.getEffect(ModEffects.LINGLING_SURGE.get());
    }

    static String dimension(ServerLevel level) {
        return level.dimension().location().toString();
    }

    static String site(ServerLevel level, StructureStart start) {
        var key = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(start.getStructure());
        return dimension(level) + "/" + key + "/" + start.getChunkPos().toLong();
    }

    static int oreType(BlockState state) {
        if (state.is(Tags.Blocks.ORES_GOLD)) return ResearchTrade.ORE_GOLD;
        if (state.is(Tags.Blocks.ORES_DIAMOND)) return ResearchTrade.ORE_DIAMOND;
        if (state.is(Tags.Blocks.ORES_REDSTONE)) return ResearchTrade.ORE_REDSTONE;
        return -1;
    }

    static boolean hasSilkTouch(ServerPlayer player) {
        return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, player.getMainHandItem()) > 0;
    }

    static boolean canHarvest(ServerPlayer player, BlockState state) {
        return player.hasCorrectToolForDrops(state);
    }
}
