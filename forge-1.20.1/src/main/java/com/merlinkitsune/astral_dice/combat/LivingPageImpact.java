package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.advancement.Attempt;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.MarkManager;
import com.merlinkitsune.astral_dice.item.card.EffectCardPeriod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public final class LivingPageImpact {
    public static final int BASE_DAMAGE = 2;

    private static final ThreadLocal<DamageSource> PAGE_SOURCE = new ThreadLocal<>();

    private LivingPageImpact() {
    }

    public static boolean isPageSource(DamageSource source) {
        return source != null && PAGE_SOURCE.get() == source;
    }

    public static void resolve(ServerLevel level, ServerPlayer caster, LivingEntity target, DamageSource pageSource) {
        resolve(level, caster, target, pageSource, null);
    }

    public static void resolve(ServerLevel level, ServerPlayer caster, LivingEntity target, DamageSource pageSource, Attempt page) {
        if (level == null || caster == null || target == null || !target.isAlive()) return;

        int markBefore = MarkManager.getLevel(target);
        int dealt = Math.max(1, SpellDamageRegistry.livingPageImpactDamage(caster));
        DamageSource previous = PAGE_SOURCE.get();
        PAGE_SOURCE.set(pageSource);
        DiceCombatEvents.beginAoe();
        boolean accepted;
        try {
            DamageNumberAggregator.tag(target, pageSource, DamageNumberAggregator.Group.SPELL);
            accepted = ForgeMeleeSettlement.hurtWithConfirmation(target, pageSource, (float) dealt);
        } finally {
            DiceCombatEvents.endAoe();
            if (previous == null) {
                PAGE_SOURCE.remove();
            } else {
                PAGE_SOURCE.set(previous);
            }
        }

        if (!accepted) return;
        if (page != null && page == Attempt.find(caster, "page")) Adv.award(caster, "h37");
        MarkManager.apply(target);
        ModAttachments.setRinPages(caster, ModAttachments.getRinPages(caster) + 1);
        if (markBefore >= 3) {
            if (EffectCardPeriod.grantLivingPageCycleBonus(caster)) Attempt.current(caster, "page").count++;
        }
    }
}
