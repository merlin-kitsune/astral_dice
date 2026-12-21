package com.merlinkitsune.astral_dice.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.properties.ChestType;

/** Both the first gift and the terminal must use the same physical double chest. */
final class ChestPartners {
    private ChestPartners() {}

    static BlockPos other(Level level, BlockPos pos) {
        var state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ChestBlock)) return null;
        var type = state.getValue(ChestBlock.TYPE);
        if (type == ChestType.SINGLE) return null;
        BlockPos next = pos.relative(ChestBlock.getConnectedDirection(state));
        if (!level.hasChunkAt(next)) return null;
        var partner = level.getBlockState(next);
        if (!partner.is(state.getBlock())) return null;
        return paired(type, state.getValue(ChestBlock.FACING), partner.getValue(ChestBlock.TYPE),
                partner.getValue(ChestBlock.FACING)) ? next : null;
    }

    static boolean paired(ChestType first, Direction facing, ChestType second, Direction otherFacing) {
        return first != ChestType.SINGLE && second == first.getOpposite() && facing == otherFacing;
    }

    static boolean blocked(Level level, BlockPos pos, BlockPos other) {
        return ChestBlock.isChestBlockedAt(level, pos)
                || other != null && ChestBlock.isChestBlockedAt(level, other);
    }
}
