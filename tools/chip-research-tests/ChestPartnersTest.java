package com.merlinkitsune.astral_dice.event;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.ChestType;

public final class ChestPartnersTest {
    private ChestPartnersTest() {}

    public static void run() {
        Direction[] horizontal = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        int cases = 0;
        int matches = 0;
        for (var first : ChestType.values()) for (var second : ChestType.values()) {
            for (var facing : horizontal) for (var other : horizontal) {
                boolean opposite = first == ChestType.LEFT && second == ChestType.RIGHT
                        || first == ChestType.RIGHT && second == ChestType.LEFT;
                boolean actual = ChestPartners.paired(first, facing, second, other);
                if (actual != (opposite && facing == other))
                    throw new AssertionError(first + "/" + facing + " vs " + second + "/" + other);
                if (actual) matches++;
                cases++;
            }
        }
        if (cases != 144 || matches != 8) throw new AssertionError("incomplete chest matrix");
        System.out.println("PASS chest halves: 144 combinations, 8 matching orientations");
    }
}
