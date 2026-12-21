package com.merlinkitsune.astral_dice.apiimpl;

public final class ActorTargetTest {
    public static void run() {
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
        System.out.println("PASS actor targets: " + checks + " partial and full block intervals");
    }
}
