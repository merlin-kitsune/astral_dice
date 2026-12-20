package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.sign.HiroSignItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Brain.class)
abstract class HiroBrainTargetMixin {
    @Shadow public abstract <U> void setMemory(MemoryModuleType<U> type, U value);
    @Shadow public abstract <U> void eraseMemory(MemoryModuleType<U> type);

    @Unique private Mob astralDice$markedMob;
    @Unique private boolean astralDice$settingHiroMemory;

    @Inject(method = "tick", at = @At("HEAD"))
    private void astralDice$applyHiroMarkBeforeAi(ServerLevel level, LivingEntity entity, CallbackInfo ci) {
        astralDice$markedMob = entity instanceof Mob mob && mob.hasEffect(ModEffects.HIRO_INCORRECT)
                && HiroSignItem.hasMark(mob) ? mob : null;
        if (astralDice$markedMob != null) HiroSignItem.enforceMarkedTarget(astralDice$markedMob);
    }

    @Inject(method = "setMemoryInternal(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;Ljava/lang/Object;)V",
            at = @At("HEAD"), cancellable = true)
    private void astralDice$lockAttackMemory(MemoryModuleType<?> type, Object value, CallbackInfo ci) {
        astralDice$keepMarkedTarget(type, ci);
    }

    @Inject(method = "setMemoryInternal(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;Ljava/lang/Object;J)V",
            at = @At("HEAD"), cancellable = true)
    private void astralDice$lockExpiringAttackMemory(MemoryModuleType<?> type, Object value,
                                                   long timeToLive, CallbackInfo ci) {
        astralDice$keepMarkedTarget(type, ci);
    }

    @Inject(method = "eraseMemory", at = @At("HEAD"), cancellable = true)
    private void astralDice$keepAttackMemory(MemoryModuleType<?> type, CallbackInfo ci) {
        astralDice$keepMarkedTarget(type, ci);
    }

    /** Brain-based behaviors can change their attack memories without going through Mob#setTarget. */
    @Unique
    private void astralDice$keepMarkedTarget(MemoryModuleType<?> type, CallbackInfo ci) {
        if (astralDice$settingHiroMemory || astralDice$markedMob == null || !astralDice$markedMob.isAlive()
                || (type != MemoryModuleType.ATTACK_TARGET && type != MemoryModuleType.ANGRY_AT)) return;
        ServerPlayer target = HiroSignItem.markedTarget(astralDice$markedMob);
        astralDice$settingHiroMemory = true;
        try {
            if (target == null) eraseMemory(type);
            else if (type == MemoryModuleType.ATTACK_TARGET) setMemory(MemoryModuleType.ATTACK_TARGET, target);
            else setMemory(MemoryModuleType.ANGRY_AT, target.getUUID());
        } finally {
            astralDice$settingHiroMemory = false;
        }
        ci.cancel();
    }
}
