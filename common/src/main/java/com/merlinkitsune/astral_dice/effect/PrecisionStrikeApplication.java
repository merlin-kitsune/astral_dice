package com.merlinkitsune.astral_dice.effect;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/** Passes a checked Precision Strike instance through the normal addEffect lifecycle. */
public final class PrecisionStrikeApplication {
    private static final ThreadLocal<Approval> APPROVAL = new ThreadLocal<>();

    private PrecisionStrikeApplication() {
    }

    public static void applyApproved(LivingEntity target, MobEffectInstance effect) {
        Approval previous = APPROVAL.get();
        APPROVAL.set(new Approval(target, effect));
        try {
            target.addEffect(effect);
        } finally {
            if (previous == null) {
                APPROVAL.remove();
            } else {
                APPROVAL.set(previous);
            }
        }
    }

    public static boolean consumeApproval(LivingEntity target, MobEffectInstance effect) {
        Approval approval = APPROVAL.get();
        if (approval == null || approval.target != target || approval.effect != effect) return false;
        APPROVAL.remove();
        return true;
    }

    private record Approval(LivingEntity target, MobEffectInstance effect) {
    }
}
