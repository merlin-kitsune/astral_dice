package com.merlinkitsune.astral_dice.target;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.UUID;

/**
 * 列表目标选择器的候选快照。女仆沿用主人名，客户端按当前语言组装称谓。
 */
public record ListTargetEntry(UUID id, String name, int health, int maxHealth, boolean teammate, boolean maid, String detail) {
    public static final int LIMIT = 1024;

    public ListTargetEntry(UUID id, String name, int health, int maxHealth, boolean teammate) {
        this(id, name, health, maxHealth, teammate, false, "");
    }

    // Keep the pre.6 name/boolean wire layout. Old clients see a distinct recipient and
    // the actual team color. Spaces and brackets cannot occur in a vanilla account name.
    private static final String MAID_PREFIX = "[Maid] ";

    public String wireName() {
        return maid ? MAID_PREFIX + name + " · " + detail : name;
    }

    public static ListTargetEntry decode(UUID id, String name, int health, int maxHealth, boolean teammate) {
        if (!name.startsWith(MAID_PREFIX)) return new ListTargetEntry(id, name, health, maxHealth, teammate);
        String owner = name.substring(MAID_PREFIX.length());
        int split = owner.indexOf(" · ");
        return new ListTargetEntry(id, split < 0 ? owner : owner.substring(0, split), health, maxHealth, teammate,
                true, split < 0 ? "" : owner.substring(split + 3));
    }

    public static ListTargetEntry of(ServerPlayer target, boolean teammate) {
        return snapshot(target, target, teammate);
    }

    static ListTargetEntry maid(LivingEntity maid, ServerPlayer owner, boolean teammate) {
        return snapshot(maid, owner, teammate);
    }

    private static ListTargetEntry snapshot(LivingEntity target, ServerPlayer owner, boolean teammate) {
        int health = target.getHealth() > 0.0F ? Math.max(1, (int) Math.ceil(target.getHealth())) : 0;
        int maxHealth = Math.max(1, (int) Math.ceil(target.getMaxHealth()));
        String detail = target == owner ? "" : target.getName().getString().replaceAll("(?i)\\u00a7[0-9a-fk-orx]?|\\p{Cc}", "").trim();
        if (detail.codePointCount(0, detail.length()) > 32) detail = detail.substring(0, detail.offsetByCodePoints(0, 32));
        return new ListTargetEntry(target.getUUID(), owner.getName().getString(), health, maxHealth, teammate,
                target != owner, detail);
    }
}
