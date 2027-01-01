package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.MarkManager;
import net.minecraft.world.entity.LivingEntity;

/** 两枚瞄具按佩戴者分别计时，换目标不重置。只在主动骰战结算中调用。 */
final class ScopeMarks {
    private static final String NORMAL = "astral_dice:scope_mark_until";
    private static final String EAGLE = "astral_dice:eagle_scope_mark_until";

    private ScopeMarks() {}

    static int onHit(LivingEntity attacker, LivingEntity target, boolean normal, boolean eagle) {
        long now = attacker.level().getGameTime();
        if (normal) applyIfReady(attacker, target, NORMAL, now, 200);
        if (eagle) applyIfReady(attacker, target, EAGLE, now, 100);
        // 两次施加都完成后取实际层数，冷却只限制施加。
        return eagle ? MarkManager.getLevel(target) : 0;
    }

    private static void applyIfReady(LivingEntity attacker, LivingEntity target, String key, long now, int ticks) {
        if (now < ModAttachments.actorDeadline(attacker, key)) return;
        attacker.getPersistentData().putLong(key, now + ticks);
        MarkManager.apply(target);
    }
}
