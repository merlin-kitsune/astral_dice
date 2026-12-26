package com.merlinkitsune.astral_dice.apiimpl;

import com.merlinkitsune.astral_dice.item.sign.ClaudeSignItem;
import com.merlinkitsune.astral_dice.target.TargetPromptCategories;
import com.merlinkitsune.starengine.api.astral.EntityActions.Target;
import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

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

    private static void testPromptCategories() {
        if (!"ally_or_enemy".equals(TargetPromptCategories.categoryFor(ClaudeSignItem.ACTION_ID, TargetType.LIVING))
                || !"player_or_registered".equals(TargetPromptCategories.categoryFor(null, TargetType.PLAYER_OR_REGISTERED))
                || !"enemy_or_rival".equals(TargetPromptCategories.categoryFor(null, TargetType.ENEMY_OR_RIVAL))
                || !"creature".equals(TargetPromptCategories.categoryFor(null, TargetType.CREATURE))
                || !"hostile_or_neutral".equals(TargetPromptCategories.categoryFor(null, TargetType.ENEMY))
                || !"creature_or_rival".equals(TargetPromptCategories.categoryFor(null, TargetType.CREATURE_OR_RIVAL)))
            throw new AssertionError("Compound target prompts lost an allowed group");
        for (TargetType type : TargetType.values()) {
            if (TargetPromptCategories.ANY.equals(TargetPromptCategories.categoryFor(null, type))
                    != (type == TargetType.LIVING)) throw new AssertionError(type);
        }
        for (boolean held : new boolean[]{true, false}) {
            Component cancel = held ? null : Component.literal("cancel");
            String prefix = "msg.astral_dice.target_select.prompt." + (held ? "hold." : "");
            var generic = TargetPromptCategories.rejected("test:custom", TargetType.LIVING, cancel);
            var mixed = TargetPromptCategories.rejected(ClaudeSignItem.ACTION_ID, TargetType.LIVING, cancel);
            if (!(generic.getContents() instanceof TranslatableContents invalid)
                    || !invalid.getKey().equals(prefix + "invalid") || invalid.getArgs().length != (held ? 0 : 1)
                    || !(mixed.getContents() instanceof TranslatableContents rejection)
                    || !rejection.getKey().equals(prefix + "rejected") || rejection.getArgs().length != (held ? 1 : 2)
                    || !(rejection.getArgs()[0] instanceof Component label)
                    || !(label.getContents() instanceof TranslatableContents category)
                    || !category.getKey().equals("msg.astral_dice.target_select.category.ally_or_enemy"))
                throw new AssertionError("Wrong rejected target prompt");
        }
        String action = "test:maid_target";
        TargetPromptCategories.registerActionCategory(action, TargetPromptCategories.MAID);
        if (!TargetPromptCategories.MAID.equals(TargetPromptCategories.categoryFor(action, TargetType.PLAYER_OR_REGISTERED)))
            throw new AssertionError("Explicit addon category ignored");
    }

    public static void run() {
        testPromptCategories();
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
