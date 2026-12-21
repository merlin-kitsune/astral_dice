package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.function.Supplier;

/** Uses the platform's native effect handle, never resolves deferred registrations at class load. */
public enum AiEffect {
    ORDER(() -> ModEffects.DEEPSEEK_ORDER),
    PERMIT(() -> ModEffects.CLAUDE_PERMIT),
    RESTRICT(() -> ModEffects.CLAUDE_RESTRICTION),
    SCALES(() -> ModEffects.GPT_SCALES),
    TWINS(() -> ModEffects.GEMINI_TWINS),
    OLD_FISHING(() -> ModEffects.DEEPSEEK_FISHING);

    private final Supplier<Holder<MobEffect>> type;
    AiEffect(Supplier<Holder<MobEffect>> type) { this.type = type; }

    public boolean has(LivingEntity entity) { return entity.hasEffect(type.get()); }
    public void clear(LivingEntity entity) {
        if (has(entity)) PlayerEffectProtection.removeNow(entity, type.get());
    }
    public boolean grant(LivingEntity target, int ticks, int level, Player source) {
        return grant(target, ticks, level, (LivingEntity) source);
    }
    public boolean grant(LivingEntity target, int ticks, int level, LivingEntity source) {
        var effect = new MobEffectInstance(type.get(), ticks, level - 1, false, false, true);
        if (this != RESTRICT || (target.getType() != EntityType.WITHER && target.getType() != EntityType.ENDER_DRAGON)) {
            return target.addEffect(effect, source);
        }
        // Both bosses override addEffect to return false. Keep the native applicability check and expiry.
        var current = target.getEffect(effect.getEffect());
        if (current != null && (current.isInfiniteDuration() || current.getDuration() >= ticks)) return false;
        target.forceAddEffect(effect, source);
        return target.getEffect(effect.getEffect()) == effect;
    }

    public int level(LivingEntity entity) {
        MobEffectInstance effect = entity.getEffect(type.get());
        return effect == null ? 0 : effect.getAmplifier() + 1;
    }
    public void setLevel(Player player, int layers) {
        setLevel((LivingEntity) player, layers);
    }
    public void setLevel(LivingEntity entity, int layers) {
        if (level(entity) == layers) return;
        clear(entity);
        if (layers > 0) grant(entity, -1, layers, entity);
    }

    public static boolean cleanse(Player target) {
        return cleanse((LivingEntity) target);
    }

    public static boolean cleanse(LivingEntity target) {
        boolean changed = false;
        for (MobEffectInstance instance : List.copyOf(target.getActiveEffects())) {
            var effect = instance.getEffect();
            if (effect.equals(RESTRICT.type.get()) || effect.value().getCategory() != MobEffectCategory.HARMFUL) continue;
            var key = BuiltInRegistries.MOB_EFFECT.getKey(effect.value());
            if (key == null || ("astral_dice".equals(key.getNamespace())
                    && !PlayerEffectProtection.isDeclaredClearable(key.toString()))) continue;
            PlayerEffectProtection.removeNow(target, effect);
            changed |= !target.hasEffect(effect);
        }
        return changed;
    }
}
