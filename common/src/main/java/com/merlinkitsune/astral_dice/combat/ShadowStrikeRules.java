package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.dice.DiceLoadoutAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.item.ItemStack;

/**
 * 暗影突袭（R5）共享规则：
 * <ul>
 *   <li>攻击敌对 {@link Mob} 时，清除当前仇恨并在 3 秒（60 tick）内阻止其索敌（每个生物仅触发一次，持久化标记）。</li>
 *   <li>攻击 {@link Player} 时，不触发其反击效果与反击伤害（由调用方配合 {@code DamageRuleRegistry.Hit#suppressCounter} 执行）。</li>
 * </ul>
 */
public final class ShadowStrikeRules {
    public static final String CARD_TYPE = "shadow_strike";
    public static final int AGGRO_SUPPRESS_TICKS = 60;

    private static final String USED_KEY = "astral_dice:shadow_strike_used";
    private static final String SUPPRESS_UNTIL_KEY = "astral_dice:shadow_strike_suppress_until";

    private ShadowStrikeRules() {}

    /** 检查骰子上是否存在已生效且有剩余次数的暗影突袭牌。 */
    public static boolean hasActiveCard(ItemStack die) {
        if (die == null || die.isEmpty()) return false;
        var loadout = DiceLoadoutAccess.enhancement(die);
        if (loadout == null) return false;
        for (var stone : loadout.appliedStones()) {
            if (!stone.deferred() && stone.uses() > 0 && CARD_TYPE.equals(stone.type())) {
                return true;
            }
        }
        return false;
    }

    /** 命中非玩家目标时：对尚未触发过的 Mob 清除仇恨并写入 3 秒索敌压制窗口。 */
    public static boolean onMobHit(LivingEntity attacker, LivingEntity target) {
        if (!(target instanceof Mob mob) || mob.level().isClientSide() || !mob.isAlive()) return false;
        CompoundTag data = mob.getPersistentData();
        if (ModAttachments.actorDeadline(mob, USED_KEY) != 0L) return false;

        data.putLong(USED_KEY, 1L);
        data.putLong(SUPPRESS_UNTIL_KEY, mob.level().getGameTime() + AGGRO_SUPPRESS_TICKS);

        mob.setTarget(null);
        mob.setLastHurtByMob(null);
        try {
            mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        } catch (Throwable ignored) {
            // 部分第三方生物可能不具备标准 Brain 记忆槽，安全跳过。
        }
        return true;
    }

    /** 在生物尝试切换/重新获取索敌目标时检查是否仍处于暗影突袭的 3 秒压制期内。 */
    public static boolean isTargetingSuppressed(LivingEntity mob, LivingEntity newTarget) {
        if (mob == null || newTarget == null || mob.level().isClientSide()) return false;
        long until = ModAttachments.actorDeadline(mob, SUPPRESS_UNTIL_KEY);
        if (until <= 0L) return false;
        if (mob.level().getGameTime() < until) {
            return true;
        }
        mob.getPersistentData().remove(SUPPRESS_UNTIL_KEY);
        return false;
    }
}
