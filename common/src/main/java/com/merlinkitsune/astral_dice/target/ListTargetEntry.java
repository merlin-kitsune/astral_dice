package com.merlinkitsune.astral_dice.target;

import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

/**
 * 列表目标选择器的单条候选玩家快照（仅包含界面展示所需字段）。
 */
public record ListTargetEntry(UUID id, String name, int health, int maxHealth, boolean teammate) {

    public static ListTargetEntry of(ServerPlayer target, boolean teammate) {
        int health = target.getHealth() > 0.0F ? Math.max(1, (int) Math.ceil(target.getHealth())) : 0;
        int maxHealth = Math.max(1, (int) Math.ceil(target.getMaxHealth()));
        return new ListTargetEntry(target.getUUID(), target.getName().getString(), health, maxHealth, teammate);
    }
}
