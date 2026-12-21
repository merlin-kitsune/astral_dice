package com.merlinkitsune.astral_dice.apiimpl;

import com.merlinkitsune.starengine.api.astral.EntityActions.Target;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class ActorTargetTest {
    private static void testLegacyPlacement() {
        var aim = Target.at(new BlockPos(1, 64, 3), Direction.NORTH);
        var floor = Target.at(new BlockPos(1, 63, 1), Direction.UP);
        var below = Target.at(new BlockPos(1, 62, 1), Direction.UP);
        for (int i = 0; i < 8; i++) {
            int mask = i;
            var candidates = java.util.List.of(aim, floor, below);
            var checked = new java.util.ArrayList<Target>();
            var chosen = EntityActionService.legacyPlacement(aim, floor, below, target -> {
                checked.add(target);
                return (mask & (1 << candidates.indexOf(target))) != 0;
            });
            int first = Integer.numberOfTrailingZeros(mask);
            if (chosen != (mask == 0 ? Target.NONE : candidates.get(first))
                    || !checked.equals(candidates.subList(0, Math.min(3, first + 1))))
                throw new AssertionError("legacy placement " + mask);
        }
        var same = Target.at(floor.block(), floor.face());
        int[] calls = {0};
        if (EntityActionService.legacyPlacement(Target.NONE, floor, same, t -> ++calls[0] > 1) != Target.NONE
                || calls[0] != 1 || EntityActionService.legacyPlacement(aim, floor, same, floor::equals) != floor)
            throw new AssertionError("missing hit or duplicate floor");
    }

    public static void run() {
        testLegacyPlacement();
        int checks = 0;
        for (int edge = 0; edge < 16; edge++) {
            for (int top = edge + 1; top <= 16; top++) {
                double min = edge / 16D, max = top / 16D;
                double low = ActorTargets.facePoint(min, max, -1);
                double center = ActorTargets.facePoint(min, max, 0);
                double high = ActorTargets.facePoint(min, max, 1);
                if (!(min < low && low < center && center < high && high < max))
                    throw new AssertionError("outside outline shape");
                checks++;
            }
        }
        for (int i = 1; i <= 8; i++) {
            if (ActorTargets.facePoint(0, 1 + i / 16D, 1) >= 1 || ActorTargets.facePoint(-i / 16D, 1, -1) <= 0)
                throw new AssertionError("sampling outside the clicked voxel");
            checks += 2;
        }
        System.out.println("PASS actor targets: " + checks + " partial and full block intervals, 8 placement masks, miss and duplicate");
    }
}
