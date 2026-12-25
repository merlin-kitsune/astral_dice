package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.compat.LootrCompat;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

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
        String id = key != null ? key.toString() : start.getStructure().getClass().getName();
        return dimension(level) + "/" + id + "/" + start.getChunkPos().toLong();
    }

    static int oreType(BlockState state) {
        if (state.is(Tags.Blocks.ORES_GOLD)) return ResearchTrade.ORE_GOLD;
        if (state.is(Tags.Blocks.ORES_DIAMOND)) return ResearchTrade.ORE_DIAMOND;
        if (state.is(Tags.Blocks.ORES_REDSTONE)) return ResearchTrade.ORE_REDSTONE;
        return -1;
    }

    static boolean isItemContainerBlock(ServerLevel level, BlockPos pos, BlockEntity be) {
        return be != null && !be.isRemoved()
                && (be instanceof Container || LootrCompat.isLootrContainer(be)
                || be.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent());
    }

    static boolean isItemContainerEntity(Entity entity) {
        return entity != null && !entity.isRemoved()
                && (entity instanceof Container || entity instanceof ContainerEntity
                || LootrCompat.isLootrContainer(entity)
                || entity.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent());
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
