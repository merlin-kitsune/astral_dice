package com.merlinkitsune.astral_dice.item.sign;

import top.theillusivec4.curios.api.SlotContext;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ActorLockTest {
    public static void run() {
        long cooldown = 3600L;
        for (long now : new long[]{0, 1000, 1_000_000}) {
            // Gear can disappear before unloading. Once the effect ends the stored deadline
            // must count down even while there is no handler, and must not restart on re-equip.
            long locked = -cooldown - 1;
            long ended = ActorSigns.afterEffect(locked, 0, now);
            if (ActorSigns.afterEffect(locked, 1, now) != locked || ended != now + cooldown
                    || ActorSigns.afterEffect(ended, 0, now + 500) != ended
                    || ActorSigns.duration(ended, 0, now + cooldown + 1) != 0
                    || ActorSigns.afterEffect(-1, 0, now) != now || ActorSigns.afterEffect(0, 0, now) != 0)
                throw new AssertionError("effect lock stalled or restarted");
            long pending = ActorSigns.reduced(-cooldown - 1, cooldown / 2, now);
            if (ActorSigns.duration(pending, 20, now) != 1820
                    || ActorSigns.reduced(pending, cooldown, now) != -1
                    || ActorSigns.duration(-1, 20, now) != 20
                    || ActorSigns.reduced(now + cooldown, cooldown / 2, now) != now + 1800
                    || ActorSigns.reduced(now + 20, cooldown, now) != now
                    || ActorSigns.reduced(0, cooldown, now) != 0)
                throw new AssertionError("reduction skipped, overlapped the effect or invented a cooldown");
            if (ActorSigns.duration(-cooldown - 1, 20, now) != 3620
                    || ActorSigns.duration(-cooldown - 1, 0, now) != cooldown
                    || ActorSigns.duration(now + cooldown, 0, now + 1) != cooldown - 1
                    || ActorSigns.duration(now + cooldown, 0, now + cooldown) != 0)
                throw new AssertionError("active effect and cooldown must be separate intervals");
        }
        verifyBatch1aContracts();
        verifyBatch1bContracts();
        verifyBatch1cContracts();
        verifyBatch2a1Contracts();
        verifyBatch2a2Contracts();
        verifyBatch2bContracts();
        verifyBatch3Contracts();
        verifyTier1Behavior();
        verifyBatch1bBehavior();
        verifyBatch1cBehavior();
        verifyBatch2a2Behavior();
        verifyBatch2bBehavior();
        verifyBatch3Behavior();
        System.out.println("PASS entity sign effect locks, full ABI descriptors, Tier 1, Batch 1B, 1C, 2A-1, 2A-2, 2B & Batch 3 lifecycle tests");
    }

    private static boolean isNeoForgeRuntime() {
        try {
            Class.forName("net.neoforged.neoforge.common.NeoForge", false, ActorLockTest.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        }
    }

    private static void verifyBatch1aContracts() {
        try {
            Class<?> living = net.minecraft.world.entity.LivingEntity.class;
            Class<?> player = net.minecraft.world.entity.player.Player.class;
            Class<?> stack = net.minecraft.world.item.ItemStack.class;
            Class<?> damageSource = net.minecraft.world.damagesource.DamageSource.class;
            Class<?> attrOp = net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.class;

            for (Class<?> sign : new Class<?>[]{
                    AlanaSignItem.class, JasmineSignItem.class, MisakiSignItem.class,
                    PaparaSignItem.class, HannaSignItem.class, AmeSignItem.class}) {
                Method m = sign.getDeclaredMethod("actorLockTicks", living);
                if (m.getReturnType() != int.class) {
                    throw new AssertionError(sign.getSimpleName() + ".actorLockTicks return type mismatch");
                }
            }
            for (Class<?> sign : new Class<?>[]{
                    AlanaSignItem.class, JasmineSignItem.class, MisakiSignItem.class,
                    PadmanSignItem.class, PaparaSignItem.class, HannaSignItem.class, AmeSignItem.class}) {
                Method m = sign.getDeclaredMethod("clearEntitySignData", living, stack);
                if (!Modifier.isPublic(m.getModifiers()) || m.getReturnType() != void.class) {
                    throw new AssertionError(sign.getSimpleName() + ".clearEntitySignData must be public void");
                }
            }
            for (Class<?> sign : new Class<?>[]{
                    PadmanSignItem.class, PaparaSignItem.class, HannaSignItem.class, AmeSignItem.class}) {
                Method m = sign.getDeclaredMethod("activateForEntity", living);
                if (m.getReturnType() != boolean.class) {
                    throw new AssertionError(sign.getSimpleName() + ".activateForEntity return type mismatch");
                }
            }

            assertStaticMethod(PadmanSignItem.class, "resetStackData", void.class, stack);
            assertStaticMethod(PadmanSignItem.class, "ensureSession", boolean.class, living, stack);
            assertStaticMethod(PadmanSignItem.class, "invalidateWearerSession", void.class, living);
            assertStaticMethod(PadmanSignItem.class, "onWearerDeath", void.class, living, stack);
            assertStaticMethod(PadmanSignItem.class, "copySessionOnClone", void.class, player, player, boolean.class);
            assertStaticMethod(PadmanSignItem.class, "getAttackBonus", int.class, stack);
            assertStaticMethod(PadmanSignItem.class, "getAttackBonus", int.class, living, stack);
            assertStaticMethod(AmeSignItem.class, "copyEquipInitOnClone", void.class, player, player, boolean.class);
            assertStaticMethod(PaparaSignItem.class, "hasBite", boolean.class, player);
            assertStaticMethod(PaparaSignItem.class, "hasBite", boolean.class, living);
            assertStaticMethod(PaparaSignItem.class, "isBiteActiveForChips", boolean.class, living);

            assertStaticMethod(SignCounterTransfer.class, "onCuriosSlotRemoved", void.class,
                    top.theillusivec4.curios.api.SlotContext.class, stack);
            assertStaticMethod(SignCounterTransfer.class, "onCuriosSlotInserted", void.class,
                    top.theillusivec4.curios.api.SlotContext.class, stack);
            assertStaticMethod(SignCounterTransfer.class, "resolveEquippedSign",
                    SignCounterTransfer.EquippedSign.class, player, stack);
            assertStaticMethod(SignCounterTransfer.class, "quickMove", stack,
                    net.minecraft.world.inventory.AbstractContainerMenu.class, player, int.class);
            assertStaticMethod(SignCounterTransfer.class, "afterSplit", void.class, stack, stack);
            // Subclass onUnequip must never bypass BaseSignItem.onUnequip's non-cosmetic "stand" guard.
            for (Class<?> sign : new Class<?>[]{
                    AlanaSignItem.class, AlSignItem.class, DorothySignItem.class, InkShadowSignItem.class,
                    AmeSignItem.class, HannaSignItem.class, PaparaSignItem.class, PadmanSignItem.class,
                    JasmineSignItem.class, MisakiSignItem.class}) {
                try {
                    sign.getDeclaredMethod("onUnequip",
                            top.theillusivec4.curios.api.SlotContext.class, stack, stack);
                    throw new AssertionError(sign.getSimpleName() + " must not override onUnequip (use clearSignData)");
                } catch (NoSuchMethodException expected) {
                    // Expected: inherits BaseSignItem.onUnequip guard.
                }
            }
            for (Class<?> sign : new Class<?>[]{
                    AlanaSignItem.class, AlSignItem.class, DorothySignItem.class, InkShadowSignItem.class}) {
                Method clear = sign.getDeclaredMethod("clearSignData", player, stack);
                if (clear.getReturnType() != void.class) {
                    throw new AssertionError(sign.getSimpleName() + ".clearSignData return type mismatch");
                }
            }
            for (Class<?> sign : new Class<?>[]{
                    PadmanSignItem.class, AmeSignItem.class, PaparaSignItem.class, HannaSignItem.class,
                    MisakiSignItem.class, JasmineSignItem.class,
                    AlanaSignItem.class, AlSignItem.class, DorothySignItem.class, InkShadowSignItem.class}) {
                if (!SignCounterTransfer.isDirectCleanupSign(sign)) {
                    throw new AssertionError(sign.getSimpleName() + " must be covered by direct removal/quick-move cleanup");
                }
            }
            assertStaticMethod(SignDiceState.class, "suspendStandSlot", void.class, player);
            assertStaticMethod(SignEquipCheck.class, "hasSign", boolean.class, player, net.minecraft.world.item.Item.class);
            assertStaticMethod(SignEquipCheck.class, "hasSign", boolean.class, living, net.minecraft.world.item.Item.class);
            assertStaticMethod(SignEquipCheck.class, "isEquipped", boolean.class, player, net.minecraft.world.item.Item.class);
            assertStaticMethod(SignEquipCheck.class, "isEquipped", boolean.class, living, net.minecraft.world.item.Item.class);
            assertStaticMethod(SignEquipCheck.class, "findActiveSign", stack, living, net.minecraft.world.item.Item.class);
            assertStaticMethod(SignEquipCheck.class, "findActiveSign", stack, living, java.util.function.Predicate.class);
            assertStaticMethod(SignEquipCheck.class, "hasStandStack", boolean.class, living, stack);
            assertStaticMethod(SignEquipCheck.class, "collectActiveSigns", java.util.List.class, living);
            Class.forName("com.merlinkitsune.astral_dice.mixin.container.DynamicStackHandlerAccessor",
                    false, ActorLockTest.class.getClassLoader());
            Class.forName("com.merlinkitsune.astral_dice.mixin.container.CuriosStandExtractMixin",
                    false, ActorLockTest.class.getClassLoader());
            Class.forName("com.merlinkitsune.astral_dice.mixin.container.CuriosStandSetMixin",
                    false, ActorLockTest.class.getClassLoader());

            assertInstanceMethod(SignStackCounters.class, "clearSignData", void.class, player, stack);
            assertInstanceMethod(SignStackCounters.class, "clearEntitySignData", void.class, living, stack);
            assertInstanceMethod(SignSkillUpgrade.class, "value", int.class, living, int.class);
            assertInstanceMethod(SignSkillUpgrade.class, "value", int.class, player, int.class);
            assertInstanceMethod(com.merlinkitsune.astral_dice.platform.AstralDicePlatform.class, "findActiveSign",
                    stack, living, java.util.function.Predicate.class);

            assertStaticMethod(SignHookDispatcher.class, "fireDiceRollResult", void.class, living, int.class);
            assertStaticMethod(SignHookDispatcher.class, "fireDiceRollResult", void.class, player, int.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.combat.DiceCombatEvents.class, "isHostileAttack",
                    boolean.class, living, damageSource);
            assertStaticMethod(com.merlinkitsune.astral_dice.combat.DiceCombatEvents.class, "isHostileAttack",
                    boolean.class, player, damageSource);
            assertStaticMethod(com.merlinkitsune.astral_dice.target.SelectorRangeModifiers.class, "apply",
                    double.class, living, String.class, double.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.target.SelectorRangeModifiers.class, "apply",
                    double.class, player, String.class, double.class);

            // Adrenaline & Whetstone chip exact ABI descriptors (both Player and LivingEntity overloads)
            Class<?> adrenaline = com.merlinkitsune.astral_dice.item.chip.AdrenalineChipItem.class;
            assertStaticMethod(adrenaline, "isLowHp", boolean.class, player);
            assertStaticMethod(adrenaline, "isLowHp", boolean.class, living);
            assertStaticMethod(adrenaline, "hasLowEquipped", boolean.class, player);
            assertStaticMethod(adrenaline, "hasLowEquipped", boolean.class, living);
            assertStaticMethod(adrenaline, "hasHighEquipped", boolean.class, player);
            assertStaticMethod(adrenaline, "hasHighEquipped", boolean.class, living);
            assertStaticMethod(adrenaline, "dodgeBonus", int.class, player);
            assertStaticMethod(adrenaline, "dodgeBonus", int.class, living);
            assertStaticMethod(adrenaline, "reconcileArmor", void.class, living);

            Class<?> whetstone = com.merlinkitsune.astral_dice.item.chip.WhetstoneChipItem.class;
            assertStaticMethod(whetstone, "isLowHealth", boolean.class, player);
            assertStaticMethod(whetstone, "isLowHealth", boolean.class, living);
            assertStaticMethod(whetstone, "getAttackBonus", int.class, player);
            assertStaticMethod(whetstone, "getAttackBonus", int.class, living);
            assertStaticMethod(whetstone, "modifyIncomingDamage", float.class, player, float.class);
            assertStaticMethod(whetstone, "modifyIncomingDamage", float.class, player, float.class, boolean.class);
            assertStaticMethod(whetstone, "modifyIncomingDamage", float.class, living, float.class, boolean.class);

            // Independent loader detection (never inferred from SignAttributeUtil itself!)
            boolean neoForge = isNeoForgeRuntime();
            Class<?> attrType = neoForge
                    ? Class.forName("net.minecraft.core.Holder")
                    : net.minecraft.world.entity.ai.attributes.Attribute.class;
            assertStaticMethod(SignAttributeUtil.class, "apply", void.class, living, attrType, String.class, double.class, attrOp);
            assertStaticMethod(SignAttributeUtil.class, "applyPersistent", void.class, living, attrType, String.class, double.class, attrOp);
            assertStaticMethod(SignAttributeUtil.class, "remove", void.class, living, attrType, String.class);
            if (neoForge) {
                assertStaticMethod(SignAttributeUtil.class, "apply", void.class, player, attrType, String.class, double.class, attrOp);
                assertStaticMethod(SignAttributeUtil.class, "applyPersistent", void.class, player, attrType, String.class, double.class, attrOp);
                assertStaticMethod(SignAttributeUtil.class, "remove", void.class, player, attrType, String.class);
            }
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Batch 1A entity sign contract missing", e);
        }
        if (!SignControls.supersedes(0, 100, 1, 50) || SignControls.supersedes(1, 100, 0, 200)
                || !SignControls.supersedes(0, 100, 0, -1) || SignControls.supersedes(0, -1, 0, 200)) {
            throw new AssertionError("SignControls supersede ordering broken");
        }
    }

    private static void verifyBatch1bContracts() {
        try {
            Class<?> living = net.minecraft.world.entity.LivingEntity.class;
            Class<?> player = net.minecraft.world.entity.player.Player.class;
            Class<?> entity = net.minecraft.world.entity.Entity.class;
            Class<?> stack = net.minecraft.world.item.ItemStack.class;
            Class<?> serverLevel = net.minecraft.server.level.ServerLevel.class;
            Class<?> vec3 = net.minecraft.world.phys.Vec3.class;

            for (Class<?> sign : new Class<?>[]{
                    KomachiSignItem.class, FenSignItem.class, NancyLuSignItem.class}) {
                Method m = sign.getDeclaredMethod("actorLockTicks", living);
                if (m.getReturnType() != int.class) {
                    throw new AssertionError(sign.getSimpleName() + ".actorLockTicks return type mismatch");
                }
            }
            for (Class<?> sign : new Class<?>[]{
                    KomachiSignItem.class, FenSignItem.class, NancyLuSignItem.class,
                    PandamanSignItem.class, SherrySignItem.class}) {
                Method m = sign.getDeclaredMethod("clearEntitySignData", living, stack);
                if (!Modifier.isPublic(m.getModifiers()) || m.getReturnType() != void.class) {
                    throw new AssertionError(sign.getSimpleName() + ".clearEntitySignData must be public void");
                }
                if (!SignCounterTransfer.isDirectCleanupSign(sign)) {
                    throw new AssertionError(sign.getSimpleName() + " must be in SignCounterTransfer.isDirectCleanupSign");
                }
            }
            for (Class<?> sign : new Class<?>[]{
                    KomachiSignItem.class, HaiqingSignItem.class, FenSignItem.class,
                    NancyLuSignItem.class, PandamanSignItem.class, SherrySignItem.class}) {
                try {
                    sign.getDeclaredMethod("onUnequip",
                            top.theillusivec4.curios.api.SlotContext.class, stack, stack);
                    throw new AssertionError(sign.getSimpleName() + " must not override onUnequip (use clearSignData)");
                } catch (NoSuchMethodException expected) {
                    // Expected: inherits BaseSignItem.onUnequip guard.
                }
            }
            for (Class<?> sign : new Class<?>[]{
                    KomachiSignItem.class, FenSignItem.class, PandamanSignItem.class, SherrySignItem.class}) {
                Method m = sign.getDeclaredMethod("activateForEntity", living);
                if (m.getReturnType() != boolean.class) {
                    throw new AssertionError(sign.getSimpleName() + ".activateForEntity return type mismatch");
                }
            }

            // Komachi
            assertStaticMethod(KomachiSignItem.class, "isEquipped", boolean.class, player);
            assertStaticMethod(KomachiSignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(KomachiSignItem.class, "onEffectCardUsed", void.class, player, String.class);
            assertStaticMethod(KomachiSignItem.class, "onEffectCardUsed", void.class, living, String.class);
            assertStaticMethod(KomachiSignItem.class, "canActivateForEntity", boolean.class, living);
            assertStaticMethod(KomachiSignItem.class, "isActorGraceExpired", boolean.class, living);
            assertStaticMethod(KomachiSignItem.class, "onActorCardCommitted", void.class, living);
            assertStaticMethod(ActorSigns.class, "unlockKomachiIfExpired", void.class, living);

            // Haiqing
            assertStaticMethod(HaiqingSignItem.class, "giveCoins", void.class, living, int.class);
            assertStaticMethod(HaiqingSignItem.class, "canApplyWeakMark", boolean.class, living);
            assertStaticMethod(HaiqingSignItem.class, "applyWeakMark", boolean.class, living, living);
            assertStaticMethod(HaiqingSignItem.class, "grantWeakMarkKillReward", void.class, player, player);
            assertStaticMethod(HaiqingSignItem.class, "grantWeakMarkKillReward", void.class, living, living);

            // Fen
            assertStaticMethod(FenSignItem.class, "isEquipped", boolean.class, player);
            assertStaticMethod(FenSignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(FenSignItem.class, "onHealingCardUsed", void.class, player);
            assertStaticMethod(FenSignItem.class, "onHealingCardUsed", void.class, living);
            assertStaticMethod(FenSignItem.class, "fillRecharge", void.class, player);
            assertStaticMethod(FenSignItem.class, "fillRecharge", void.class, living);
            assertStaticMethod(FenSignItem.class, "addRecharge", void.class, player, int.class);
            assertStaticMethod(FenSignItem.class, "addRecharge", void.class, living, int.class);
            assertStaticMethod(FenSignItem.class, "onBlessingTriggered", boolean.class, player);
            assertStaticMethod(FenSignItem.class, "onBlessingTriggered", boolean.class, living);
            assertStaticMethod(FenSignItem.class, "consumeSplashCost", void.class, player);
            assertStaticMethod(FenSignItem.class, "consumeSplashCost", void.class, living);
            assertStaticMethod(FenSignItem.class, "tick", void.class, player);
            assertStaticMethod(FenSignItem.class, "tick", void.class, living);

            // NancyLu
            assertStaticMethod(NancyLuSignItem.class, "isEquipped", boolean.class, player);
            assertStaticMethod(NancyLuSignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(NancyLuSignItem.class, "isHidden", boolean.class, player);
            assertStaticMethod(NancyLuSignItem.class, "isHidden", boolean.class, living);
            assertStaticMethod(NancyLuSignItem.class, "getAttackBonus", int.class, player);
            assertStaticMethod(NancyLuSignItem.class, "getAttackBonus", int.class, living);
            assertStaticMethod(NancyLuSignItem.class, "getDefenseBonus", int.class, player);
            assertStaticMethod(NancyLuSignItem.class, "getDefenseBonus", int.class, living);
            assertStaticMethod(NancyLuSignItem.class, "getActiveAttackBonus", int.class, player);
            assertStaticMethod(NancyLuSignItem.class, "getActiveAttackBonus", int.class, living);
            assertStaticMethod(NancyLuSignItem.class, "onAttackWhileHidden", void.class, player);
            assertStaticMethod(NancyLuSignItem.class, "onAttackWhileHidden", void.class, living);
            assertStaticMethod(NancyLuSignItem.class, "onDiceBlessingEnded", void.class, player);
            assertStaticMethod(NancyLuSignItem.class, "onDiceBlessingEnded", void.class, living);
            assertStaticMethod(NancyLuSignItem.class, "canActivateForEntity", boolean.class, living);
            assertStaticMethod(NancyLuSignItem.class, "activateAt", boolean.class, living, living);

            // Pandaman
            assertStaticMethod(PandamanSignItem.class, "isEquipped", boolean.class, player);
            assertStaticMethod(PandamanSignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(PandamanSignItem.class, "onHealingFoodUsed", void.class, player, boolean.class);
            assertStaticMethod(PandamanSignItem.class, "onHealingFoodUsed", void.class, living, boolean.class);
            assertStaticMethod(PandamanSignItem.class, "refreshMaxHealthBonus", void.class, player);
            assertStaticMethod(PandamanSignItem.class, "refreshMaxHealthBonus", void.class, living);

            // Sherry
            assertStaticMethod(SherrySignItem.class, "isEquipped", boolean.class, player);
            assertStaticMethod(SherrySignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(SherrySignItem.class, "maxReasoning", int.class, player);
            assertStaticMethod(SherrySignItem.class, "maxReasoning", int.class, living);
            assertStaticMethod(SherrySignItem.class, "getLayers", int.class, player);
            assertStaticMethod(SherrySignItem.class, "getLayers", int.class, living);
            assertStaticMethod(SherrySignItem.class, "setLayers", void.class, player, int.class);
            assertStaticMethod(SherrySignItem.class, "setLayers", void.class, living, int.class);
            assertStaticMethod(SherrySignItem.class, "addLayers", void.class, player, int.class);
            assertStaticMethod(SherrySignItem.class, "addLayers", void.class, living, int.class);
            assertStaticMethod(SherrySignItem.class, "previewThrow", int.class, living);
            assertStaticMethod(SherrySignItem.class, "castThrow", int.class, player);
            assertStaticMethod(SherrySignItem.class, "castThrow", int.class, living);
            assertStaticMethod(SherrySignItem.class, "onAttackedHighHealthHostile", void.class, player, living);
            assertStaticMethod(SherrySignItem.class, "onAttackedHighHealthHostile", void.class, living, living);
            assertStaticMethod(SherrySignItem.class, "clearReasonedTargets", void.class, player);
            assertStaticMethod(SherrySignItem.class, "clearReasonedTargets", void.class, living);
            assertStaticMethod(SherrySignItem.class, "guardianReductionFor", float.class, player);
            assertStaticMethod(SherrySignItem.class, "guardianReductionFor", float.class, living);
            assertStaticMethod(SherrySignItem.class, "trackCompanion", void.class, living);
            assertStaticMethod(SherrySignItem.class, "untrackCompanion", void.class, living);

            // Shared plumbing ABI
            assertStaticMethod(SignHookDispatcher.class, "fireBlessingTriggered", boolean.class, player);
            assertStaticMethod(SignHookDispatcher.class, "fireBlessingTriggered", boolean.class, living);
            assertStaticMethod(SignHookDispatcher.class, "fireSplashCost", void.class, player);
            assertStaticMethod(SignHookDispatcher.class, "fireSplashCost", void.class, living);
            assertStaticMethod(SignHookDispatcher.class, "fireDiceBlessingEnded", void.class, player);
            assertStaticMethod(SignHookDispatcher.class, "fireDiceBlessingEnded", void.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.FriendlyHealing.class, "heal",
                    float.class, player, living, float.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.FriendlyHealing.class, "heal",
                    float.class, living, living, float.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.event.SkillTeleport.class, "moveActor",
                    boolean.class, living, serverLevel, vec3);
            assertStaticMethod(com.merlinkitsune.astral_dice.event.SkillTeleport.class, "moveActor",
                    boolean.class, living, serverLevel, vec3, boolean.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.combat.TeamTargets.class, "isFriendly",
                    boolean.class, living, entity);
            assertStaticMethod(com.merlinkitsune.astral_dice.combat.TeamTargets.class, "isHostileTo",
                    boolean.class, living, entity);
            assertStaticMethod(com.merlinkitsune.astral_dice.combat.TeamTargets.class, "canTauntMob",
                    boolean.class, living, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.combat.TeamTargets.class, "collectTeamPlayers",
                    java.util.List.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.StarLightManager.class, "claimEquipGrant",
                    boolean.class, living, int.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.StarLightManager.class, "releaseEquipGrant",
                    void.class, living, int.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.ExclusiveCardUtil.class, "setActorOwner",
                    void.class, stack, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.BaseEffectCardItem.class, "createCopyFor",
                    stack, String.class, living);
            assertInstanceMethod(com.merlinkitsune.astral_dice.item.card.BaseEffectCardItem.class,
                    "isHealingEffectCard", boolean.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.RandomCardHandler.class, "giveCardTo",
                    void.class, living, com.merlinkitsune.astral_dice.item.card.RandomCardHandler.CardCategory.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.RandomCardHandler.class, "giveCardTo",
                    void.class, living, living, com.merlinkitsune.astral_dice.item.card.RandomCardHandler.CardCategory.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.combat.SherryThrowManager.class, "schedule",
                    void.class, living, vec3, living, int.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.combat.SherryThrowManager.class, "schedule",
                    void.class, living, vec3, living, int.class, com.merlinkitsune.astral_dice.advancement.TrialGoals.Throw.class);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Batch 1B entity sign contract missing", e);
        }
    }

    private static void verifyBatch1bBehavior() {
        // 1. Komachi non-player lock state machine (grace countdown, mid-round cast, card-played round binding, expiry).
        if (Tier1SignLogic.computeKomachiActorLockTicks(false, false, 1200, 0L, 100L) != 0) {
            throw new AssertionError("Inactive Komachi lock reported positive ticks");
        }
        if (Tier1SignLogic.computeKomachiActorLockTicks(true, false, 1200, 0L, 100L) != 1200
                || Tier1SignLogic.computeKomachiActorLockTicks(true, false, 1, 0L, 50000L) != 1
                || Tier1SignLogic.computeKomachiActorLockTicks(true, false, 0, 0L, 50000L) != 0) {
            throw new AssertionError("Komachi unplayed grace countdown broken");
        }
        // Mid-round cast: bounded by min(grace, deadline - now); expires cleanly when round ends without another play.
        if (Tier1SignLogic.computeKomachiActorLockTicks(true, false, 1200, 500L, 200L) != 300
                || Tier1SignLogic.computeKomachiActorLockTicks(true, false, 100, 500L, 200L) != 100
                || Tier1SignLogic.computeKomachiActorLockTicks(true, false, 900, 500L, 500L) != 0) {
            throw new AssertionError("Komachi mid-round unplayed lock transition broken");
        }
        // Played card binds lock strictly to round deadline and unlocks at exact deadline tick.
        if (Tier1SignLogic.computeKomachiActorLockTicks(true, true, 0, 1500L, 400L) != 1100
                || Tier1SignLogic.computeKomachiActorLockTicks(true, true, 0, 1500L, 1500L) != 0
                || Tier1SignLogic.computeKomachiActorLockTicks(true, true, 0, 1500L, 1501L) != 0) {
            throw new AssertionError("Komachi played-round lock tracking broken");
        }
        // Negative / edge graceTicks and long-overflow clamping.
        if (Tier1SignLogic.computeKomachiActorLockTicks(true, false, -5, 0L, 100L) != 0
                || Tier1SignLogic.computeKomachiActorLockTicks(true, true, 0, Long.MAX_VALUE, 0L) != Integer.MAX_VALUE) {
            throw new AssertionError("Komachi boundary lock computation broken");
        }
        // 2. ActorSigns follow-loop stall/revival restart predicate (prevents duplicate loops AND revives stalled locks).
        if (!ActorSigns.shouldRestartFollow(0L, 100L)
                || !ActorSigns.shouldRestartFollow(-1L, 100L)
                || !ActorSigns.shouldRestartFollow(200L, 100L)
                || ActorSigns.shouldRestartFollow(100L, 100L)
                || ActorSigns.shouldRestartFollow(100L, 101L)
                || ActorSigns.shouldRestartFollow(100L, 102L)
                || !ActorSigns.shouldRestartFollow(100L, 103L)) {
            throw new AssertionError("ActorSigns.shouldRestartFollow stall detection broken");
        }
    }

    private static void verifyBatch1cContracts() {
        try {
            Class<?> living = net.minecraft.world.entity.LivingEntity.class;
            Class<?> player = net.minecraft.world.entity.player.Player.class;
            Class<?> entity = net.minecraft.world.entity.Entity.class;
            Class<?> mob = net.minecraft.world.entity.Mob.class;
            Class<?> stack = net.minecraft.world.item.ItemStack.class;
            Class<?> level = net.minecraft.world.level.Level.class;
            Class<?> blockPos = net.minecraft.core.BlockPos.class;

            Method linglingLock = LinglingSignItem.class.getDeclaredMethod("actorLockTicks", living);
            if (linglingLock.getReturnType() != int.class) {
                throw new AssertionError("LinglingSignItem.actorLockTicks return type mismatch");
            }
            Method linglingActivate = LinglingSignItem.class.getDeclaredMethod("activateForEntity", living);
            if (linglingActivate.getReturnType() != boolean.class) {
                throw new AssertionError("LinglingSignItem.activateForEntity return type mismatch");
            }
            for (Class<?> sign : new Class<?>[]{
                    HiroSignItem.class, LinglingSignItem.class, Z3000SignItem.class,
                    DorothySignItem.class, SykesSignItem.class}) {
                Method clear = sign.getDeclaredMethod("clearEntitySignData", living, stack);
                if (!Modifier.isPublic(clear.getModifiers()) || clear.getReturnType() != void.class) {
                    throw new AssertionError(sign.getSimpleName() + ".clearEntitySignData must be public void");
                }
                if (!SignCounterTransfer.isDirectCleanupSign(sign)) {
                    throw new AssertionError(sign.getSimpleName() + " must be in SignCounterTransfer.isDirectCleanupSign");
                }
                try {
                    sign.getDeclaredMethod("onUnequip",
                            top.theillusivec4.curios.api.SlotContext.class, stack, stack);
                    throw new AssertionError(sign.getSimpleName() + " must not override onUnequip (use clearSignData)");
                } catch (NoSuchMethodException expected) {
                    // Expected: inherits BaseSignItem.onUnequip guard.
                }
            }

            // Hiro
            assertStaticMethod(HiroSignItem.class, "isEquipped", boolean.class, player);
            assertStaticMethod(HiroSignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(HiroSignItem.class, "startOver", int.class, player);
            assertStaticMethod(HiroSignItem.class, "startOver", int.class, living);
            assertStaticMethod(HiroSignItem.class, "revivalBonus", int.class, player);
            assertStaticMethod(HiroSignItem.class, "revivalBonus", int.class, living);
            assertStaticMethod(HiroSignItem.class, "canTarget", boolean.class, living, living);
            assertStaticMethod(HiroSignItem.class, "castJudgment", boolean.class, living, living);
            assertStaticMethod(HiroSignItem.class, "markedTarget", living, mob);
            assertStaticMethod(HiroSignItem.class, "markedDamageBonus", float.class, living, living);
            assertStaticMethod(HiroSignItem.class, "isStealthed", boolean.class, player);
            assertStaticMethod(HiroSignItem.class, "isStealthed", boolean.class, living);
            assertStaticMethod(HiroSignItem.class, "breakStealth", void.class, entity);

            // Lingling
            assertStaticMethod(LinglingSignItem.class, "canActivateForEntity", boolean.class, living);
            assertStaticMethod(LinglingSignManager.class, "isEquipped", boolean.class, player);
            assertStaticMethod(LinglingSignManager.class, "isEquipped", boolean.class, living);
            assertStaticMethod(LinglingSignManager.class, "hasSign", boolean.class, player);
            assertStaticMethod(LinglingSignManager.class, "hasSign", boolean.class, living);
            assertStaticMethod(LinglingSignManager.class, "hasSurge", boolean.class, player);
            assertStaticMethod(LinglingSignManager.class, "hasSurge", boolean.class, living);
            assertStaticMethod(LinglingSignManager.class, "effectiveCharge", int.class, player);
            assertStaticMethod(LinglingSignManager.class, "effectiveCharge", int.class, living);
            Class<?> linglingPlayerCountRet = isNeoForgeRuntime() ? int.class : void.class;
            assertStaticMethod(LinglingSignManager.class, "giveRepulsion", linglingPlayerCountRet, player, int.class);
            assertStaticMethod(LinglingSignManager.class, "giveRepulsion", int.class, living, int.class);
            assertStaticMethod(LinglingSignManager.class, "grantFirstEquip", boolean.class, player);
            assertStaticMethod(LinglingSignManager.class, "grantFirstEquip", boolean.class, living);
            assertStaticMethod(LinglingSignManager.class, "convertBarricadesInInventory", linglingPlayerCountRet, player);
            assertStaticMethod(LinglingSignManager.class, "convertBarricadesInInventory", int.class, living);
            assertStaticMethod(LinglingSignManager.class, "isTrackedByAny", boolean.class, living);
            assertStaticMethod(LinglingSignManager.class, "tickPassive", void.class, player);
            assertStaticMethod(LinglingSignManager.class, "tickPassive", void.class, living);
            assertStaticMethod(LinglingSignManager.class, "clearAll", void.class, player);
            assertStaticMethod(LinglingSignManager.class, "clearAll", void.class, living);
            assertStaticMethod(LinglingSignManager.class, "reconcileInventory", void.class, player);
            assertStaticMethod(LinglingSignManager.class, "reconcileInventory", void.class, living);
            assertStaticMethod(LinglingSignManager.class, "onSignLost", void.class, player);
            assertStaticMethod(LinglingSignManager.class, "onSignLost", void.class, living);

            // Z3000 & GrapplingHookEntity
            assertStaticMethod(Z3000SignItem.class, "isEquipped", boolean.class, player);
            assertStaticMethod(Z3000SignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(Z3000SignItem.class, "draggedTag", String.class, player);
            assertStaticMethod(Z3000SignItem.class, "draggedTag", String.class, living);
            assertStaticMethod(Z3000SignItem.class, "canPull", boolean.class, living, living);
            assertStaticMethod(Z3000SignItem.class, "castPull", boolean.class, living, living);
            assertStaticMethod(Z3000SignItem.class, "refreshAttackBonus", void.class, player);
            assertStaticMethod(Z3000SignItem.class, "refreshAttackBonus", void.class, living);
            com.merlinkitsune.astral_dice.entity.GrapplingHookEntity.class.getConstructor(level, player, living);
            com.merlinkitsune.astral_dice.entity.GrapplingHookEntity.class.getConstructor(level, player, living, float.class);
            com.merlinkitsune.astral_dice.entity.GrapplingHookEntity.class.getConstructor(level, living, living);
            com.merlinkitsune.astral_dice.entity.GrapplingHookEntity.class.getConstructor(level, living, living, float.class);

            // Dorothy
            assertStaticMethod(DorothySignItem.class, "isEquippedForWarmth", boolean.class, player);
            assertStaticMethod(DorothySignItem.class, "isEquippedForWarmth", boolean.class, living);
            assertStaticMethod(DorothySignItem.class, "warmthStacks", int.class, player);
            assertStaticMethod(DorothySignItem.class, "warmthStacks", int.class, living);
            assertStaticMethod(DorothySignItem.class, "refreshWarmthModifier", void.class, player);
            assertStaticMethod(DorothySignItem.class, "refreshWarmthModifier", void.class, living);
            assertStaticMethod(DorothySignItem.class, "refreshAttackBonus", void.class, player);
            assertStaticMethod(DorothySignItem.class, "refreshAttackBonus", void.class, living);
            assertStaticMethod(DorothySignItem.class, "activateAt", boolean.class, living, living);

            // Sykes & AbyssMarkManager
            assertStaticMethod(SykesSignItem.class, "wearsSign", boolean.class, player);
            assertStaticMethod(SykesSignItem.class, "wearsSign", boolean.class, living);
            assertStaticMethod(SykesSignItem.class, "canPlaceTentacle", boolean.class, living, blockPos);
            assertInstanceMethod(SykesSignItem.class, "placeTentacle", boolean.class, living, blockPos, stack);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.AbyssMarkManager.class, "apply",
                    int.class, living, UUID.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.AbyssMarkManager.class, "clearOwnerBonus",
                    void.class, player);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.AbyssMarkManager.class, "clearOwnerBonus",
                    void.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.AbyssMarkManager.class, "countMarkedFor",
                    int.class, player);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.AbyssMarkManager.class, "countMarkedFor",
                    int.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.AbyssMarkManager.class, "refreshAttackBonus",
                    void.class, player);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.AbyssMarkManager.class, "refreshAttackBonus",
                    void.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.AbyssMarkManager.class, "clearAttackBonus",
                    void.class, player);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.AbyssMarkManager.class, "clearAttackBonus",
                    void.class, living);

            // Shared Batch 1C helper ABI
            assertStaticMethod(ActorSigns.class, "reduceRemainingPercent",
                    boolean.class, living, BaseSignItem.class, int.class);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Batch 1C entity sign contract missing", e);
        }
    }

    private static void verifyBatch1cBehavior() {
        long now = 10_000L;
        if (ActorSigns.reducedPercent(now + 1000L, 50, now) != now + 500L
                || ActorSigns.reducedPercent(now + 1000L, 25, now) != now + 750L
                || ActorSigns.reducedPercent(now + 1000L, 100, now) != now
                || ActorSigns.reducedPercent(now + 1000L, 0, now) != now + 1000L
                || ActorSigns.reducedPercent(now, 50, now) != now
                || ActorSigns.reducedPercent(now - 50L, 50, now) != now - 50L
                || ActorSigns.reducedPercent(-500L, 50, now) != -500L) {
            throw new AssertionError("ActorSigns.reducedPercent computation broken");
        }
    }

    private static void verifyBatch2a1Contracts() {
        try {
            Class<?> living = net.minecraft.world.entity.LivingEntity.class;
            Class<?> player = net.minecraft.world.entity.player.Player.class;
            Class<?> serverPlayer = net.minecraft.server.level.ServerPlayer.class;
            Class<?> stack = net.minecraft.world.item.ItemStack.class;

            for (Class<?> sign : new Class<?>[]{BonnieSignItem.class, MimiSignItem.class, MegasSignItem.class}) {
                Method clear = sign.getDeclaredMethod("clearEntitySignData", living, stack);
                if (!Modifier.isPublic(clear.getModifiers()) || clear.getReturnType() != void.class) {
                    throw new AssertionError(sign.getSimpleName() + ".clearEntitySignData must be public void");
                }
                if (!SignCounterTransfer.isDirectCleanupSign(sign)) {
                    throw new AssertionError(sign.getSimpleName() + " must be in SignCounterTransfer.isDirectCleanupSign");
                }
            }
            for (Class<?> sign : new Class<?>[]{
                    BonnieSignItem.class, MimiSignItem.class, RenSignItem.class, MegasSignItem.class}) {
                try {
                    sign.getDeclaredMethod("onUnequip",
                            top.theillusivec4.curios.api.SlotContext.class, stack, stack);
                    throw new AssertionError(sign.getSimpleName() + " must not override onUnequip");
                } catch (NoSuchMethodException expected) {
                    // Expected: inherits BaseSignItem.onUnequip guard.
                }
            }

            // Bonnie & Concealment
            assertStaticMethod(BonnieSignItem.class, "canTarget", boolean.class, living);
            assertStaticMethod(BonnieSignItem.class, "castUndercover", boolean.class, living, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.ConcealmentEffect.class, "apply",
                    void.class, player, int.class, int.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.ConcealmentEffect.class, "apply",
                    void.class, living, int.class, int.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.ConcealmentEffect.class, "blocksMobTargeting",
                    boolean.class, player);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.ConcealmentEffect.class, "blocksMobTargeting",
                    boolean.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.ConcealmentEffect.class, "breakOnAttack",
                    void.class, player);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.ConcealmentEffect.class, "breakOnAttack",
                    void.class, living);

            // Mimi & DiceCurioItem
            assertStaticMethod(MimiSignItem.class, "isEquipped", boolean.class, player);
            assertStaticMethod(MimiSignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(MimiSignItem.class, "onBattleCardGained", void.class, player);
            assertStaticMethod(MimiSignItem.class, "onBattleCardGained", void.class, living);
            assertStaticMethod(MimiSignItem.class, "onBattleCardsReturned", void.class, player, int.class);
            assertStaticMethod(MimiSignItem.class, "onBattleCardsReturned", void.class, living, int.class);
            Method mimiActivate = MimiSignItem.class.getDeclaredMethod("activateForEntity", living);
            if (mimiActivate.getReturnType() != boolean.class) {
                throw new AssertionError("MimiSignItem.activateForEntity return type mismatch");
            }
            assertStaticMethod(com.merlinkitsune.astral_dice.item.dice.DiceCurioItem.class, "onMimiUnequipped",
                    void.class, player);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.dice.DiceCurioItem.class, "onMimiUnequipped",
                    void.class, living);

            // Ren, RenShieldManager & RenShieldHealth
            assertStaticMethod(RenSignItem.class, "isEquipped", boolean.class, player);
            assertStaticMethod(RenSignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(RenSignItem.class, "activateAt", boolean.class, living, living);
            assertStaticMethod(RenSignItem.class, "onPassiveTriggered", void.class, player);
            assertStaticMethod(RenSignItem.class, "onPassiveTriggered", void.class, living);
            Class<?> shieldMgr = com.merlinkitsune.astral_dice.item.RenShieldManager.class;
            assertStaticMethod(shieldMgr, "isShielded", boolean.class, player);
            assertStaticMethod(shieldMgr, "isShielded", boolean.class, living);
            assertStaticMethod(shieldMgr, "remainingShieldAbsorption", float.class, player);
            assertStaticMethod(shieldMgr, "remainingShieldAbsorption", float.class, living);
            assertStaticMethod(shieldMgr, "grantShield", void.class, player, player, boolean.class);
            assertStaticMethod(shieldMgr, "grantShield", void.class, living, living, boolean.class);
            assertStaticMethod(shieldMgr, "voidShield", void.class, player, String.class);
            assertStaticMethod(shieldMgr, "voidShield", void.class, living, String.class);
            assertStaticMethod(shieldMgr, "trackEntity", void.class, living);
            assertStaticMethod(shieldMgr, "tickPassive", void.class, living);
            Class<?> shieldHp = com.merlinkitsune.astral_dice.item.RenShieldHealth.class;
            assertStaticMethod(shieldHp, "remaining", float.class, player);
            assertStaticMethod(shieldHp, "remaining", float.class, living);
            assertStaticMethod(shieldHp, "ordinary", float.class, player);
            assertStaticMethod(shieldHp, "ordinary", float.class, living);
            assertStaticMethod(shieldHp, "protectExternalWrite", float.class, player, float.class);
            assertStaticMethod(shieldHp, "protectExternalWrite", float.class, living, float.class);
            assertStaticMethod(shieldHp, "onAbsorbed", void.class, player, float.class);
            assertStaticMethod(shieldHp, "onAbsorbed", void.class, living, float.class);
            assertStaticMethod(shieldHp, "release", void.class, player);
            assertStaticMethod(shieldHp, "release", void.class, living);

            // Megas & OrbitalBombardmentManager
            assertStaticMethod(MegasSignItem.class, "isEquipped", boolean.class, player);
            assertStaticMethod(MegasSignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(MegasSignItem.class, "countHandCards", int.class, player);
            assertStaticMethod(MegasSignItem.class, "countHandCards", int.class, living);
            assertStaticMethod(MegasSignItem.class, "performOrbitalBombardment", boolean.class, serverPlayer, living);
            assertStaticMethod(MegasSignItem.class, "performOrbitalBombardment", boolean.class, living, living);
            Class<?> orbital = com.merlinkitsune.astral_dice.combat.OrbitalBombardmentManager.class;
            assertStaticMethod(orbital, "schedule", void.class, serverPlayer, living, int.class, float.class, boolean.class);
            assertStaticMethod(orbital, "schedule", void.class, living, living, int.class, float.class, boolean.class);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Batch 2A-1 entity sign contract missing", e);
        }
    }

    private static void verifyBatch2a2Contracts() {
        try {
            Class<?> living = net.minecraft.world.entity.LivingEntity.class;
            Class<?> player = net.minecraft.world.entity.player.Player.class;
            Class<?> stack = net.minecraft.world.item.ItemStack.class;
            Class<?> damageSource = net.minecraft.world.damagesource.DamageSource.class;

            for (Class<?> sign : new Class<?>[]{ZhaoSignItem.class, TeruSignItem.class}) {
                Method m = sign.getDeclaredMethod("actorLockTicks", living);
                if (m.getReturnType() != int.class) {
                    throw new AssertionError(sign.getSimpleName() + ".actorLockTicks return type mismatch");
                }
            }
            for (Class<?> sign : new Class<?>[]{
                    ZhaoSignItem.class, TeruSignItem.class, MamushiSignItem.class, KangelSignItem.class}) {
                Method clear = sign.getDeclaredMethod("clearEntitySignData", living, stack);
                if (!Modifier.isPublic(clear.getModifiers()) || clear.getReturnType() != void.class) {
                    throw new AssertionError(sign.getSimpleName() + ".clearEntitySignData must be public void");
                }
                if (!SignCounterTransfer.isDirectCleanupSign(sign)) {
                    throw new AssertionError(sign.getSimpleName() + " must be in SignCounterTransfer.isDirectCleanupSign");
                }
                try {
                    sign.getDeclaredMethod("onUnequip",
                            top.theillusivec4.curios.api.SlotContext.class, stack, stack);
                    throw new AssertionError(sign.getSimpleName() + " must not override onUnequip");
                } catch (NoSuchMethodException expected) {
                    // Expected: inherits BaseSignItem.onUnequip guard.
                }
            }
            for (Class<?> sign : new Class<?>[]{MamushiSignItem.class, KangelSignItem.class}) {
                Method m = sign.getDeclaredMethod("activateForEntity", living);
                if (m.getReturnType() != boolean.class) {
                    throw new AssertionError(sign.getSimpleName() + ".activateForEntity return type mismatch");
                }
            }

            // Zhao & Fu/Huo cards
            assertStaticMethod(ZhaoSignItem.class, "isEquipped", boolean.class, player);
            assertStaticMethod(ZhaoSignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(ZhaoSignItem.class, "tryClaimDiceJudgment", boolean.class, player);
            assertStaticMethod(ZhaoSignItem.class, "tryClaimDiceJudgment", boolean.class, living);
            assertStaticMethod(ZhaoSignItem.class, "applyBlessing", boolean.class, living, living);
            assertStaticMethod(ZhaoSignItem.class, "onDiceRollResult", String.class, player, int.class);
            assertStaticMethod(ZhaoSignItem.class, "onDiceRollResult", String.class, living, int.class);
            assertStaticMethod(ZhaoSignItem.class, "onAllyActiveSkill", int.class, player);
            assertStaticMethod(ZhaoSignItem.class, "onAllyActiveSkill", int.class, living);
            assertStaticMethod(ZhaoSignItem.class, "trackCompanion", void.class, living);
            assertStaticMethod(ZhaoSignItem.class, "untrackCompanion", void.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.FuCardItem.class, "give",
                    void.class, living, living, int.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.FuCardItem.class, "give",
                    void.class, living, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.HuoCardItem.class, "count",
                    int.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.HuoCardItem.class, "removeAll",
                    int.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.HuoCardItem.class, "convertAllToFu",
                    int.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.HuoCardItem.class, "give",
                    void.class, living, living, int.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.HuoCardItem.class, "refreshCurseState",
                    void.class, living);

            // Teru & Huguang
            assertStaticMethod(TeruSignItem.class, "isEquipped", boolean.class, player);
            assertStaticMethod(TeruSignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(TeruSignItem.class, "getLayers", int.class, player);
            assertStaticMethod(TeruSignItem.class, "getLayers", int.class, living);
            assertStaticMethod(TeruSignItem.class, "setLayers", void.class, player, int.class);
            assertStaticMethod(TeruSignItem.class, "setLayers", void.class, living, int.class);
            assertStaticMethod(TeruSignItem.class, "addLayers", void.class, player, int.class);
            assertStaticMethod(TeruSignItem.class, "addLayers", void.class, living, int.class);
            assertStaticMethod(TeruSignItem.class, "canCastDescent", boolean.class, living, living);
            assertStaticMethod(TeruSignItem.class, "castDescent", boolean.class, living, living);
            Method descentCaster = TeruSignItem.class.getDeclaredMethod("descentCasterOf", living);
            if (!Modifier.isStatic(descentCaster.getModifiers()) || descentCaster.getReturnType() != living) {
                throw new AssertionError("TeruSignItem.descentCasterOf must return LivingEntity");
            }
            assertStaticMethod(TeruSignItem.class, "onAttackCardGained", void.class, player, stack);
            assertStaticMethod(TeruSignItem.class, "onAttackCardGained", void.class, living, stack);
            assertStaticMethod(TeruSignItem.class, "onAttackCardCount", void.class, player, int.class);
            assertStaticMethod(TeruSignItem.class, "onAttackCardCount", void.class, living, int.class);
            assertStaticMethod(TeruSignItem.class, "onAttackCardsEquipped", void.class, player, java.util.Map.class);
            assertStaticMethod(TeruSignItem.class, "onAttackCardsEquipped", void.class, living, java.util.Map.class);
            assertStaticMethod(TeruSignItem.class, "trackEntityCaster", void.class, living);
            assertStaticMethod(TeruSignItem.class, "untrackEntityCaster", void.class, living);

            // Mamushi
            assertStaticMethod(MamushiSignItem.class, "isEquipped", boolean.class, player);
            assertStaticMethod(MamushiSignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(MamushiSignItem.class, "getAwakening", int.class, player);
            assertStaticMethod(MamushiSignItem.class, "getAwakening", int.class, living);
            assertStaticMethod(MamushiSignItem.class, "setAwakening", void.class, player, int.class);
            assertStaticMethod(MamushiSignItem.class, "setAwakening", void.class, living, int.class);
            assertStaticMethod(MamushiSignItem.class, "isDragonForm", boolean.class, player);
            assertStaticMethod(MamushiSignItem.class, "isDragonForm", boolean.class, living);
            assertStaticMethod(MamushiSignItem.class, "getBiteBonusActive", boolean.class, player);
            assertStaticMethod(MamushiSignItem.class, "getBiteBonusActive", boolean.class, living);
            assertStaticMethod(MamushiSignItem.class, "setBiteBonusActive", void.class, player, boolean.class);
            assertStaticMethod(MamushiSignItem.class, "setBiteBonusActive", void.class, living, boolean.class);
            assertStaticMethod(MamushiSignItem.class, "onCardGivenToOther", void.class, player, player);
            assertStaticMethod(MamushiSignItem.class, "onCardGivenToOther", void.class, player, living);
            assertStaticMethod(MamushiSignItem.class, "onCardGivenToOther", void.class, living, living);

            // Kangel & Ame linkage
            assertStaticMethod(KangelSignItem.class, "isEquipped", boolean.class, player);
            assertStaticMethod(KangelSignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(KangelSignItem.class, "wearsSignFor", boolean.class, player);
            assertStaticMethod(KangelSignItem.class, "wearsSignFor", boolean.class, living);
            assertStaticMethod(KangelSignItem.class, "getFanCount", int.class, player);
            assertStaticMethod(KangelSignItem.class, "getFanCount", int.class, living);
            assertStaticMethod(KangelSignItem.class, "setFanCount", void.class, player, int.class);
            assertStaticMethod(KangelSignItem.class, "setFanCount", void.class, living, int.class);
            assertStaticMethod(KangelSignItem.class, "addFans", void.class, player, int.class);
            assertStaticMethod(KangelSignItem.class, "addFans", void.class, living, int.class);
            assertStaticMethod(KangelSignItem.class, "clearFanTargets", void.class, player);
            assertStaticMethod(KangelSignItem.class, "clearFanTargets", void.class, living);
            assertStaticMethod(KangelSignItem.class, "hasTeamKangelWearer", boolean.class, player);
            assertStaticMethod(KangelSignItem.class, "hasTeamKangelWearer", boolean.class, living);
            assertStaticMethod(KangelSignItem.class, "applyFanTo", void.class, player, living, boolean.class);
            assertStaticMethod(KangelSignItem.class, "applyFanTo", void.class, living, living, boolean.class);
            assertStaticMethod(KangelSignItem.class, "fanDamageReduction", int.class, player, damageSource);
            assertStaticMethod(KangelSignItem.class, "fanDamageReduction", int.class, living, damageSource);
            assertStaticMethod(KangelSignItem.class, "fanMitigationActive", boolean.class, player, damageSource);
            assertStaticMethod(KangelSignItem.class, "fanMitigationActive", boolean.class, living, damageSource);
            assertStaticMethod(KangelSignItem.class, "wearsFanPassive", boolean.class, player);
            assertStaticMethod(KangelSignItem.class, "wearsFanPassive", boolean.class, living);
            assertStaticMethod(KangelSignItem.class, "trackCompanion", void.class, living);
            assertStaticMethod(KangelSignItem.class, "untrackCompanion", void.class, living);
            assertStaticMethod(AmeSignItem.class, "collectAmeWearersLiving", java.util.List.class, living);
            assertStaticMethod(AmeSignItem.class, "trackCompanion", void.class, living);
            assertStaticMethod(AmeSignItem.class, "untrackCompanion", void.class, living);
            Method excludeAme = KangelSignItem.class.getDeclaredMethod("refreshTeamDefenseExcludingAme", living);
            if (!Modifier.isStatic(excludeAme.getModifiers()) || excludeAme.getReturnType() != void.class) {
                throw new AssertionError("KangelSignItem.refreshTeamDefenseExcludingAme signature mismatch");
            }
            Method otherCast = SignActiveTargetLocks.class.getDeclaredMethod("hasOtherActiveCast", living, String.class);
            if (!Modifier.isStatic(otherCast.getModifiers()) || otherCast.getReturnType() != boolean.class) {
                throw new AssertionError("SignActiveTargetLocks.hasOtherActiveCast signature mismatch");
            }

            // Hooks & effects
            assertStaticMethod(SignHookDispatcher.class, "fireDiceBlessingTriggered", void.class, player);
            assertStaticMethod(SignHookDispatcher.class, "fireDiceBlessingTriggered", void.class, living);
            assertStaticMethod(SignHookDispatcher.class, "fireDiceJudgmentRoll", void.class, player, int.class);
            assertStaticMethod(SignHookDispatcher.class, "fireDiceJudgmentRoll", void.class, living, int.class);
            assertStaticMethod(SignHookDispatcher.class, "fireDragonRoar", void.class, player, living);
            assertStaticMethod(SignHookDispatcher.class, "fireDragonRoar", void.class, living, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.HuguangEffect.class, "mirror",
                    void.class, living, int.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.HuguangEffect.class, "clear",
                    void.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.MamushiDragonEffect.class, "apply",
                    void.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.MamushiDragonEffect.class, "refresh",
                    void.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.MamushiDragonEffect.class, "remove",
                    void.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.KangelFanIndicatorEffect.class, "mirrorCount",
                    void.class, living, int.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.KangelFanIndicatorEffect.class, "clear",
                    void.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.MisfortuneEffect.class, "mirror",
                    void.class, living, int.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.MisfortuneEffect.class, "clear",
                    void.class, living);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Batch 2A-2 entity sign contract missing", e);
        }
    }

    private static void verifyBatch2a2Behavior() {
        UUID owner = UUID.randomUUID();
        UUID allyB = UUID.randomUUID();
        UUID allyC = UUID.randomUUID();

        // Companion sharing owner's StarCoin wallet: owner receives caster coins once and is excluded from ally +3 payout.
        var party = Tier1SignLogic.selectUniqueAllyWallets(owner, java.util.List.of(owner, allyB, allyC));
        if (!party.equals(java.util.List.of(allyB, allyC))) {
            throw new AssertionError("Shared-wallet owner was not excluded from ally payout: " + party);
        }
        // Solo companion + owner: no duplicate ally payout to owner.
        var solo = Tier1SignLogic.selectUniqueAllyWallets(owner, java.util.List.of(owner));
        if (!solo.isEmpty()) {
            throw new AssertionError("Solo companion+owner triggered duplicate ally payout: " + solo);
        }
        // Duplicate ally entries collapse to one payout per wallet principal.
        var dedup = Tier1SignLogic.selectUniqueAllyWallets(owner, java.util.List.of(allyB, allyB, owner, allyC, allyB));
        if (!dedup.equals(java.util.List.of(allyB, allyC))) {
            throw new AssertionError("Duplicate ally wallets were not deduplicated: " + dedup);
        }
        // Null-safe handling when caster wallet is absent or list has null entries.
        var nullable = new java.util.ArrayList<UUID>();
        nullable.add(allyB);
        nullable.add(null);
        nullable.add(allyC);
        nullable.add(allyB);
        var noCaster = Tier1SignLogic.selectUniqueAllyWallets(null, nullable);
        if (!noCaster.equals(java.util.List.of(allyB, allyC))) {
            throw new AssertionError("Null caster/entry wallet dedup failed: " + noCaster);
        }
    }

    private static void verifyBatch2bContracts() {
        try {
            Class<?> living = net.minecraft.world.entity.LivingEntity.class;
            Class<?> entity = net.minecraft.world.entity.Entity.class;
            Class<?> player = net.minecraft.world.entity.player.Player.class;
            Class<?> stack = net.minecraft.world.item.ItemStack.class;
            Class<?> hit = com.merlinkitsune.astral_dice.damage.DamageRuleRegistry.Hit.class;
            Class<?> dragonState = com.merlinkitsune.astral_dice.party.TokenLedger.Dragon.class;

            for (Class<?> sign : new Class<?>[]{GeminiSignItem.class, DeepseekSignItem.class}) {
                Method m = sign.getDeclaredMethod("actorLockTicks", living);
                if (m.getReturnType() != int.class) {
                    throw new AssertionError(sign.getSimpleName() + ".actorLockTicks return type mismatch");
                }
            }
            for (Class<?> sign : new Class<?>[]{
                    GptSignItem.class, GeminiSignItem.class, ClaudeSignItem.class, DeepseekSignItem.class}) {
                Method clear = sign.getDeclaredMethod("clearEntitySignData", living, stack);
                if (!Modifier.isPublic(clear.getModifiers()) || clear.getReturnType() != void.class) {
                    throw new AssertionError(sign.getSimpleName() + ".clearEntitySignData must be public void");
                }
                if (!SignCounterTransfer.isDirectCleanupSign(sign)) {
                    throw new AssertionError(sign.getSimpleName() + " must be in SignCounterTransfer.isDirectCleanupSign");
                }
                try {
                    sign.getDeclaredMethod("onUnequip",
                            top.theillusivec4.curios.api.SlotContext.class, stack, stack);
                    throw new AssertionError(sign.getSimpleName() + " must not override onUnequip");
                } catch (NoSuchMethodException expected) {
                    // Expected: inherits BaseSignItem.onUnequip guard.
                }
            }
            Method geminiActivate = GeminiSignItem.class.getDeclaredMethod("activateForEntity", living);
            if (geminiActivate.getReturnType() != boolean.class) {
                throw new AssertionError("GeminiSignItem.activateForEntity return type mismatch");
            }

            // TokenWallet, AiSignals, FriendlyHealing
            Class<?> wallet = com.merlinkitsune.astral_dice.party.TokenWallet.class;
            assertStaticMethod(wallet, "dragon", dragonState, living);
            assertStaticMethod(wallet, "setDragon", void.class, living, dragonState);
            assertStaticMethod(wallet, "now", long.class, living);
            assertStaticMethod(wallet, "generation", long.class, living);
            assertStaticMethod(wallet, "clock", long.class, living, String.class);
            assertStaticMethod(wallet, "setClock", void.class, living, String.class, long.class);
            assertStaticMethod(wallet, "creditActor", int.class, living, int.class);
            assertStaticMethod(wallet, "canPayActor", boolean.class, living, boolean.class, int.class);
            assertStaticMethod(wallet, "payActor", boolean.class, living, boolean.class, int.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.party.AiSignals.class, "show",
                    void.class, living, living, int.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.FriendlyHealing.class, "healWithoutBadge",
                    float.class, living, living, float.class);

            // AiEffect & ClaudeBanEffect
            assertInstanceMethod(com.merlinkitsune.astral_dice.effect.AiEffect.class, "grant",
                    boolean.class, living, int.class, int.class, living);
            assertInstanceMethod(com.merlinkitsune.astral_dice.effect.AiEffect.class, "setLevel",
                    void.class, living, int.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.AiEffect.class, "cleanse",
                    boolean.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.effect.ClaudeBanEffect.class, "applyBan",
                    boolean.class, living, int.class, living);

            // AiSignRuntime & AiTargetSignItem
            assertStaticMethod(AiSignRuntime.class, "get", AiSignRuntime.class, living);
            assertStaticMethod(AiSignRuntime.class, "trackCompanion", void.class, living);
            assertStaticMethod(AiSignRuntime.class, "untrackCompanion", void.class, living);
            assertStaticMethod(AiSignRuntime.class, "resumeCompanion", void.class, living);
            assertStaticMethod(AiSignRuntime.class, "meleeHit", void.class, living, living, boolean.class);
            assertStaticMethod(AiSignRuntime.class, "unequip", void.class, living);
            assertStaticMethod(AiSignRuntime.class, "unequipDeepseek", void.class, living);
            assertStaticMethod(AiSignRuntime.class, "unequipClaude", void.class, living);
            assertStaticMethod(AiSignRuntime.class, "unequipGpt", void.class, living);
            assertStaticMethod(AiSignRuntime.class, "unequipGemini", void.class, living);
            assertStaticMethod(AiTargetSignItem.class, "hostile", boolean.class, living, living);

            // DragonSkill, GeminiSkill, Permissions, Outsourcing
            assertStaticMethod(DragonSkill.class, "shownBonus", int.class, player);
            assertStaticMethod(DragonSkill.class, "shownBonus", int.class, living);
            assertStaticMethod(DragonSkill.class, "capture", DragonSkill.Play.class, entity);
            assertStaticMethod(DragonSkill.class, "begin", DragonSkill.Play.class,
                    living, String.class, boolean.class, boolean.class);
            assertStaticMethod(DragonSkill.class, "end", void.class, living, DragonSkill.Play.class, boolean.class);
            assertStaticMethod(DragonSkill.class, "newRound", void.class, player);
            assertStaticMethod(DragonSkill.class, "newRound", void.class, living);
            assertStaticMethod(GeminiSkill.class, "prepare", int.class, player, hit, int.class);
            assertStaticMethod(GeminiSkill.class, "prepare", int.class, living, hit, int.class);
            assertStaticMethod(Permissions.class, "permitted", boolean.class, living);
            assertStaticMethod(Permissions.class, "usedAttack", void.class, living);
            assertStaticMethod(Permissions.class, "tryHeal", boolean.class, living, living, float.class);
            assertStaticMethod(Permissions.class, "plays", int.class, living);
            assertStaticMethod(Permissions.class, "tryPlay", boolean.class,
                    living, int.class, int.class, java.util.function.BooleanSupplier.class);
            assertStaticMethod(Permissions.class, "appeal", int.class,
                    living, int.class, java.util.function.IntSupplier.class, java.util.function.IntUnaryOperator.class, hit);
            assertStaticMethod(Outsourcing.class, "usedCard", void.class, living);
            assertStaticMethod(Outsourcing.class, "mealActor", void.class, living);

            // Card round & Jasmine companion hooks
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.ActorCardRound.class, "grantCycleBonus",
                    boolean.class, living, int.class);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.ActorCardRound.class, "resetExpiredRound",
                    void.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.BaseEffectCardItem.class, "isQuiverRefund",
                    boolean.class, stack);
            assertStaticMethod(JasmineSignItem.class, "isEquipped", boolean.class, player);
            assertStaticMethod(JasmineSignItem.class, "isEquipped", boolean.class, living);
            // Non-player DragonSkill.Play damage path in DamageEffectCardHandler
            if (!isNeoForgeRuntime()) {
                Method np = com.merlinkitsune.astral_dice.event.DamageEffectCardHandler.class.getDeclaredMethod(
                        "nonPlayerDragonPlay", living, net.minecraft.world.damagesource.DamageSource.class);
                if (!Modifier.isStatic(np.getModifiers()) || np.getReturnType() != DragonSkill.Play.class) {
                    throw new AssertionError("Forge DamageEffectCardHandler.nonPlayerDragonPlay missing");
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Batch 2B AI sign contract missing", e);
        }
    }

    private static void verifyBatch2bBehavior() {
        // 1. DeepSeek shared-wallet guard prevents solo owner+companion double payout.
        UUID ownerA = UUID.randomUUID();
        UUID ownerB = UUID.randomUUID();
        if (!Outsourcing.sameWalletIds(ownerA, ownerA)
                || Outsourcing.sameWalletIds(ownerA, ownerB)
                || Outsourcing.sameWalletIds(null, ownerA)
                || Outsourcing.sameWalletIds(ownerA, null)
                || Outsourcing.sameWalletIds(null, null)) {
            throw new AssertionError("Outsourcing.sameWalletIds logic broken");
        }

        // A teammate taking ownership still changes the destination of coins and Tokens.
        var order = new Outsourcing.OrderOwners(ownerA, ownerB);
        if (!order.matches(ownerA, ownerB) || order.matches(ownerB, ownerB)
                || order.matches(ownerA, ownerA) || order.matches(null, ownerB)
                || order.matches(ownerA, null) || order.matches(ownerB, ownerA)
                || !new Outsourcing.OrderOwners(ownerA, ownerA).matches(ownerA, ownerA)
                || !new Outsourcing.OrderOwners(null, null).matches(null, null)
                || new Outsourcing.OrderOwners(null, ownerB).matches(ownerA, ownerB))
            throw new AssertionError("Outsourcing must retain both original companion owners");

        // 2. Non-player walking distance: normal step, fractional carry, teleport cap (>2.5b), passenger, dim change.
        double[] carry = {0.0};
        if (Outsourcing.walkStepCm(0.3, 0.4, false, true, carry) != 50) {
            throw new AssertionError("Normal horizontal step should yield 50 cm");
        }
        carry[0] = 0.0;
        int c1 = Outsourcing.walkStepCm(0.004, 0.0, false, true, carry);
        int c2 = Outsourcing.walkStepCm(0.004, 0.0, false, true, carry);
        int c3 = Outsourcing.walkStepCm(0.004, 0.0, false, true, carry);
        if (c1 != 0 || c2 != 0 || c3 != 1 || Math.abs(carry[0] - 0.2) > 1e-6) {
            throw new AssertionError("Fractional cm carry accumulation broken: " + c1 + "," + c2 + "," + c3 + "," + carry[0]);
        }
        double savedCarry = carry[0];
        if (Outsourcing.walkStepCm(2.6, 0.0, false, true, carry) != 0 || carry[0] != savedCarry) {
            throw new AssertionError("Teleport spike (>2.5 blocks/tick) must be rejected without mutating carry");
        }
        carry[0] = 0.0;
        if (Outsourcing.walkStepCm(2.5, 0.0, false, true, carry) != 250) {
            throw new AssertionError("Exact 2.5 block boundary step should be accepted");
        }
        if (Outsourcing.walkStepCm(1.0, 0.0, true, true, carry) != 0
                || Outsourcing.walkStepCm(1.0, 0.0, false, false, carry) != 0
                || Outsourcing.walkStepCm(Double.NaN, 0.0, false, true, carry) != 0) {
            throw new AssertionError("Passenger / cross-dim / NaN walk steps must return 0");
        }

        // 3. TokenLedger companion state isolation: companion clocks/dragon never expand team capacity or leak reads.
        var ledger = new com.merlinkitsune.astral_dice.party.TokenLedger();
        UUID maid = UUID.randomUUID();
        var solo = com.merlinkitsune.astral_dice.party.TokenLedger.Group.solo(ownerA);
        if (ledger.clock(maid, "meal") != 0L) {
            throw new AssertionError("Unset companion clock must be 0");
        }
        ledger.setDragon(maid, new com.merlinkitsune.astral_dice.party.TokenLedger.Dragon(3, "berserk", "berserk", false));
        ledger.setClock(maid, "pair", 1600L);
        if (ledger.dragon(maid).scales() != 3 || ledger.clock(maid, "pair") != 1600L) {
            throw new AssertionError("Companion dragon/clock storage broken");
        }
        // Owner not wearing AI sign -> solo capacity stays 0 despite companion having dragon/clock state!
        var noSignBal = ledger.balance(solo, ownerA);
        if (noSignBal.capacity() != 0 || noSignBal.available() != 0) {
            throw new AssertionError("Companion state expanded owner Token capacity: " + noSignBal);
        }
        // Owner wears AI sign -> capacity is strictly 30 (never 60 for owner + companion).
        ledger.equip(solo, ownerA, true);
        var withSignBal = ledger.balance(solo, ownerA);
        if (withSignBal.capacity() != com.merlinkitsune.astral_dice.party.TokenLedger.CAPACITY) {
            throw new AssertionError("Owner capacity must remain 30 with companion state present: " + withSignBal);
        }
        // Clearing companion clock returns 0 cleanly.
        ledger.setClock(maid, "pair", 0L);
        if (ledger.clock(maid, "pair") != 0L) {
            throw new AssertionError("Clearing companion clock failed");
        }

        // 4. Regression guards for Batch 2B review fixes:
        //    - Unloaded/dimension-transferring GPT companion disconnects without wiping scales.
        //    - Same-wallet DeepSeek shop offer requires active DeepSeek (teammate offers persist).
        //    - DeepSeek teammate orders exempt from per-tick reconcileSignAbsence churn in ActorSigns.unlock.
        if (!DragonSkill.shouldDisconnectOnlyOnTick(false) || DragonSkill.shouldDisconnectOnlyOnTick(true)) {
            throw new AssertionError("DragonSkill.shouldDisconnectOnlyOnTick invariant broken");
        }
        if (!Outsourcing.offerNeedsActiveDeepseek(ownerA, ownerA)
                || Outsourcing.offerNeedsActiveDeepseek(ownerA, ownerB)) {
            throw new AssertionError("Outsourcing.offerNeedsActiveDeepseek invariant broken");
        }
        if (Outsourcing.canRecordCompanionOffer(false) || !Outsourcing.canRecordCompanionOffer(true)) {
            throw new AssertionError("Outsourcing.canRecordCompanionOffer must follow owner passive toggle");
        }
        if (ActorSigns.shouldReconcileAbsenceInUnlock(DeepseekSignItem.class, false)
                || ActorSigns.shouldReconcileAbsenceInUnlock(KomachiSignItem.class, false)
                || ActorSigns.shouldReconcileAbsenceInUnlock(GeminiSignItem.class, true)
                || !ActorSigns.shouldReconcileAbsenceInUnlock(GeminiSignItem.class, false)) {
            throw new AssertionError("ActorSigns.shouldReconcileAbsenceInUnlock invariant broken");
        }
    }

    private static void assertStaticMethod(Class<?> owner, String name, Class<?> returnType, Class<?>... params)
            throws NoSuchMethodException {
        Method m = owner.getMethod(name, params);
        if (!Modifier.isPublic(m.getModifiers()) || !Modifier.isStatic(m.getModifiers())
                || m.getReturnType() != returnType) {
            throw new AssertionError("Static ABI mismatch for " + owner.getSimpleName() + "#" + name);
        }
    }

    private static void assertInstanceMethod(Class<?> owner, String name, Class<?> returnType, Class<?>... params)
            throws NoSuchMethodException {
        Method m = owner.getMethod(name, params);
        if (!Modifier.isPublic(m.getModifiers()) || Modifier.isStatic(m.getModifiers())
                || m.getReturnType() != returnType) {
            throw new AssertionError("Instance ABI mismatch for " + owner.getSimpleName() + "#" + name);
        }
    }

    private static final class PadmanStackFixture {
        String owner = "";
        int atk;
        int def;
        long lastRefresh;
        boolean activeSpeed;
        boolean forceSix;

        PadmanStackFixture copy() {
            PadmanStackFixture c = new PadmanStackFixture();
            c.owner = owner;
            c.atk = atk;
            c.def = def;
            c.lastRefresh = lastRefresh;
            c.activeSpeed = activeSpeed;
            c.forceSix = forceSix;
            return c;
        }

        void reset() {
            owner = "";
            atk = 0;
            def = 0;
            lastRefresh = 0L;
            activeSpeed = false;
            forceSix = false;
        }
    }

    private static final class PadmanWearerFixture {
        final UUID id;
        long gen;
        int armorBonus;
        boolean speedBonus;

        PadmanWearerFixture() {
            this(UUID.randomUUID(), 0L);
        }

        PadmanWearerFixture(UUID id, long gen) {
            this.id = id;
            this.gen = gen;
        }

        boolean ensureSession(PadmanStackFixture stack) {
            var res = Tier1SignLogic.reconcilePadmanSession(id, gen, stack.owner);
            if (!res.resetRequired()) return false;
            gen = res.nextGen();
            stack.reset();
            stack.owner = res.nextSession();
            armorBonus = 0;
            speedBonus = false;
            return true;
        }

        void activate(PadmanStackFixture stack, long now) {
            ensureSession(stack);
            stack.atk = 4;
            stack.def = 4;
            stack.lastRefresh = now;
            stack.activeSpeed = true;
            armorBonus = 4;
            speedBonus = true;
        }

        /** Mirrors PadmanSignItem.refreshUpgradeSpeed: validates session before reading activeSpeed. */
        void refreshUpgradeSpeed(PadmanStackFixture stack) {
            if (stack != null) {
                ensureSession(stack);
            }
            speedBonus = stack != null && stack.activeSpeed;
        }

        /** Simulates CuriosStandExtractMixin / CuriosStandSetMixin firing directly on handler mutation (NO onUnequip!). */
        void onDirectHandlerRemoval(PadmanStackFixture removed) {
            removed.reset();
            gen = Tier1SignLogic.invalidatePadmanSession(gen);
            armorBonus = 0;
            speedBonus = false;
        }

        PadmanWearerFixture clonePlayer(boolean wasDeath) {
            long copiedGen = Tier1SignLogic.copyPadmanSessionOnClone(gen, wasDeath);
            return new PadmanWearerFixture(id, copiedGen);
        }
    }

    private static void verifyTier1Behavior() {
        // 1. Rejected Ame effect: no healing, no snapshot mutation, returns false.
        AtomicReference<Double> healed = new AtomicReference<>(0.0);
        AtomicInteger snapshot = new AtomicInteger(-1);
        boolean rejected = Tier1SignLogic.tryActivateAme(
                6, 2.0F,
                () -> false,
                snapshot::set,
                amount -> healed.set(healed.get() + amount));
        if (rejected || healed.get() != 0.0 || snapshot.get() != -1) {
            throw new AssertionError("Rejected Ame activation mutated heal or snapshot");
        }
        StringBuilder order = new StringBuilder();
        boolean accepted = Tier1SignLogic.tryActivateAme(
                5, 2.0F,
                () -> { order.append("E"); return true; },
                s -> { order.append("S").append(s); snapshot.set(s); },
                h -> { order.append("H").append((int) h); healed.set(h); });
        if (!accepted || !"ES5H10".equals(order.toString()) || snapshot.get() != 5 || healed.get() != 10.0) {
            throw new AssertionError("Accepted Ame activation order/values wrong: " + order);
        }

        // 2. Ame first-equip immediate cast & damage-before-init ordering vs continuous wear at 0 love.
        boolean ameInitialized = false;
        int ameLove = 0;
        // 2a. Passive damage before onEquip/cast initializes 2 first, then adds +1 -> 3 love (heals 6 HP).
        if (Tier1SignLogic.shouldApplyAmeFirstEquipInit(ameInitialized, ameLove)) {
            ameInitialized = true;
            ameLove = 2;
        }
        ameLove += 1;
        if (!ameInitialized || ameLove != 3) {
            throw new AssertionError("Ame damage-before-init lost initial 2 love layers");
        }
        AtomicReference<Double> immediateHeal = new AtomicReference<>(0.0);
        Tier1SignLogic.tryActivateAme(ameLove, 2.0F, () -> true, s -> {}, immediateHeal::set);
        if (immediateHeal.get() != 6.0) {
            throw new AssertionError("Ame damage-before-init immediate cast did not heal 6 HP");
        }
        // 2b. Fresh first-equip immediate cast without prior damage initializes 2 -> heals 4 HP.
        boolean freshInit = false;
        int freshLove = 0;
        if (!Tier1SignLogic.shouldApplyAmeFirstEquipInit(freshInit, freshLove)) {
            throw new AssertionError("Ame first-equip immediate cast failed to initialize love");
        }
        freshInit = true;
        freshLove = 2;
        AtomicReference<Double> firstCastHeal = new AtomicReference<>(0.0);
        Tier1SignLogic.tryActivateAme(freshLove, 2.0F, () -> true, s -> {}, firstCastHeal::set);
        if (firstCastHeal.get() != 4.0) {
            throw new AssertionError("Ame first-equip immediate cast did not heal 4 HP");
        }
        // 2c. After natural overdose expiry drops love to 0 during continuous wear, neither cast nor refresh re-inits love.
        ameLove = 0;
        if (Tier1SignLogic.shouldApplyAmeFirstEquipInit(ameInitialized, ameLove)
                || !Tier1SignLogic.isSameItemRefresh(true) || Tier1SignLogic.isSameItemRefresh(false)
                || Tier1SignLogic.shouldInitializeAmeOnEquip(true, 0)) {
            throw new AssertionError("Ame continuous-wear zero-love guard broken");
        }

        // 3. Padman roll 1 -> guaranteed 6 -> normal roll sequence.
        boolean forceSix = false;
        var first = Tier1SignLogic.resolvePadmanRoll(true, forceSix, false, () -> 1);
        if (first.roll() != 1 || first.forced() || first.clearForceSix() || !first.armForceSix()) {
            throw new AssertionError("Padman roll 1 did not arm force-six");
        }
        forceSix = true;
        var second = Tier1SignLogic.resolvePadmanRoll(true, forceSix, false, () -> 2);
        if (second.roll() != 6 || !second.forced() || !second.clearForceSix() || second.armForceSix()) {
            throw new AssertionError("Padman armed force-six did not yield 6 and clear");
        }
        forceSix = false;
        var third = Tier1SignLogic.resolvePadmanRoll(true, forceSix, false, () -> 4);
        if (third.roll() != 4 || third.forced() || third.clearForceSix() || third.armForceSix()) {
            throw new AssertionError("Padman roll after forced-six did not return to normal");
        }
        var noPadman = Tier1SignLogic.resolvePadmanRoll(false, false, false, () -> 1);
        if (noPadman.armForceSix()) {
            throw new AssertionError("Non-Padman roll 1 armed force-six");
        }

        // 4. Padman lifecycle: immediate cast, non-death clone, death clone collision prevention, no-onUnequip handler removal.
        PadmanWearerFixture playerA = new PadmanWearerFixture();
        PadmanWearerFixture maidB = new PadmanWearerFixture();
        PadmanStackFixture stackA = new PadmanStackFixture();

        // 4a. Equip + immediate activation BEFORE delayed Curios onEquip: delayed onEquip must NOT erase activation.
        playerA.activate(stackA, 500L);
        stackA.forceSix = true;
        if (playerA.ensureSession(stackA) || stackA.atk != 4 || stackA.def != 4 || !stackA.activeSpeed || !stackA.forceSix) {
            throw new AssertionError("Delayed Curios onEquip erased freshly activated Padman state");
        }

        // 4b. Non-death player clone (End portal -> NEW Player entity instance with copied gen): state MUST be preserved.
        PadmanWearerFixture clonedEndPortal = playerA.clonePlayer(false);
        PadmanStackFixture carriedStack = stackA.copy();
        if (clonedEndPortal.ensureSession(carriedStack) || carriedStack.atk != 4 || carriedStack.def != 4
                || !carriedStack.activeSpeed || !carriedStack.forceSix) {
            throw new AssertionError("Non-death player clone unexpectedly wiped Padman state");
        }

        // 4c. Same-tick programmatic handler removal + re-insertion of pre-copied stack WITH ZERO onUnequip callback!
        // Incoming-damage refreshUpgradeSpeed before the next Curios tick must validate session first and NOT reapply stale speed.
        PadmanStackFixture preCopiedSnapshot = carriedStack.copy();
        clonedEndPortal.onDirectHandlerRemoval(carriedStack);
        if (clonedEndPortal.armorBonus != 0 || clonedEndPortal.speedBonus) {
            throw new AssertionError("Direct handler removal left active armor/speed modifiers");
        }
        clonedEndPortal.refreshUpgradeSpeed(preCopiedSnapshot);
        if (clonedEndPortal.speedBonus || preCopiedSnapshot.atk != 0
                || preCopiedSnapshot.def != 0 || preCopiedSnapshot.activeSpeed || preCopiedSnapshot.forceSix) {
            throw new AssertionError("Same-tick programmatic remove + incoming refreshUpgradeSpeed restored stale Padman state");
        }

        // 4d. Death clone collision test: extract stack at gen=1, die/respawn (distinct new player instance), equip dummy, swap old stack back.
        PadmanWearerFixture playerBeforeDeath = new PadmanWearerFixture();
        PadmanStackFixture preDeathActive = new PadmanStackFixture();
        playerBeforeDeath.activate(preDeathActive, 800L);
        PadmanStackFixture savedStaleCopy = preDeathActive.copy(); // carries "<uuid>:1" and +4/+4
        PadmanWearerFixture respawnedPlayer = playerBeforeDeath.clonePlayer(true); // gen must advance past 1!
        PadmanStackFixture dummyPadman = new PadmanStackFixture();
        respawnedPlayer.ensureSession(dummyPadman);
        if (!respawnedPlayer.ensureSession(savedStaleCopy) || savedStaleCopy.atk != 0 || savedStaleCopy.activeSpeed) {
            throw new AssertionError("Death respawn allowed generation collision with pre-death Padman stack");
        }

        // 4e. Copied transfer to another entity (maidB) resets all bonuses.
        PadmanStackFixture transferredCopy = stackA.copy();
        if (!maidB.ensureSession(transferredCopy) || transferredCopy.atk != 0 || transferredCopy.def != 0
                || transferredCopy.lastRefresh != 0L || transferredCopy.activeSpeed || transferredCopy.forceSix) {
            throw new AssertionError("Copied Padman transfer to another wearer retained stale bonuses");
        }

        // 5. Dice-removal / inactive-slot suspension vs physical sign-removal cleanup distinction & re-equip state transitions.
        if (Tier1SignLogic.reconcileSignAbsence(true, true) != Tier1SignLogic.UnequipAction.KEEP
                || Tier1SignLogic.reconcileSignAbsence(false, true) != Tier1SignLogic.UnequipAction.SUSPEND_ONLY
                || Tier1SignLogic.reconcileSignAbsence(false, false) != Tier1SignLogic.UnequipAction.CLEAR_SIGN_DATA) {
            throw new AssertionError("Dice-removal / inactive-slot suspension vs sign-removal cleanup classification broken");
        }
        // Direct handler remove + same-tick re-insert for Ame and Hanna must arm the mandatory 180s (3600t) re-equip cooldown.
        for (String id : new String[]{"ame_sign", "hanna_sign"}) {
            if (!SignReequipCooldown.required(id)) {
                throw new AssertionError(id + " must require re-equip cooldown");
            }
            var initial = SignReequipState.EMPTY;
            // First equip / login without prior removal is a no-op.
            if (initial.equip(id, 100L, 3600) != initial) {
                throw new AssertionError("Re-equip cooldown armed without prior removal for " + id);
            }
            var removed = initial.remove(id);
            var reinserted = removed.equip(id, 100L, 3600);
            if (reinserted.until() != 3700L || reinserted.ticks() != 3600 || !reinserted.pending().isEmpty()) {
                throw new AssertionError("Same-tick direct remove + re-insert failed to start 3600t cooldown for " + id);
            }
            // Deduplicated repeat equip in same tick is idempotent.
            if (reinserted.equip(id, 100L, 3600) != reinserted) {
                throw new AssertionError("Duplicate equip mutated re-equip state for " + id);
            }
        }
        // Stateless version-independent Curios reconstruction caller classification (covers Curios 5.14.1, 9.5.1, 9.6.1, 15.0.1).
        if (SignCounterTransfer.isInternalCuriosReconstructionCall()) {
            throw new AssertionError("Direct test caller falsely classified as Curios internal reconstruction");
        }
        String[][] positiveFrames = {
                // Curios 5.14.1 (Forge 1.20.1)
                {"top.theillusivec4.curios.common.event.CuriosEventHandler", "lambda$onDatapackSync$5"},
                {"top.theillusivec4.curios.common.capability.CurioInventoryCapability$CurioInventoryWrapper", "loadStacks"},
                {"top.theillusivec4.curios.common.capability.CurioInventoryCapability$CurioInventoryWrapper", "lambda$readTag$12"},
                // Curios 9.5.1 (NeoForge 1.21.1)
                {"top.theillusivec4.curios.common.event.CuriosEventHandler", "lambda$onDatapackSync$2"},
                {"top.theillusivec4.curios.common.event.CuriosEventHandler", "lambda$onDatapackSync$4"},
                {"top.theillusivec4.curios.common.event.CuriosEventHandler", "lambda$entityConstructing$6"},
                {"top.theillusivec4.curios.common.capability.CurioInventory", "lambda$init$0"},
                {"top.theillusivec4.curios.common.capability.CurioInventoryCapability", "loadStacks"},
                // Curios 9.6.1 (NeoForge 1.21.1)
                {"top.theillusivec4.curios.common.event.CuriosEventHandler", "lambda$onDatapackSync$6"},
                {"top.theillusivec4.curios.common.event.CuriosEventHandler", "lambda$entityConstructing$8"},
                // Curios 15.0.1 (NeoForge 26.1.2)
                {"top.theillusivec4.curios.common.capability.CurioInventory", "loadInventoryConfiguration"},
        };
        for (String[] pair : positiveFrames) {
            if (!SignCounterTransfer.isCuriosReconstructionFrame(pair[0], pair[1])
                    || !SignCounterTransfer.isNonMutatingHandlerCaller(pair[0], pair[1])) {
                throw new AssertionError("Missed Curios reconstruction frame: " + pair[0] + "#" + pair[1]);
            }
        }
        // Forge 1.20.1 SlotItemHandler#getMaxStackSize(ItemStack) (Mojmap & SRG m_5866_) temporary capacity probe.
        String[][] positiveProbeFrames = {
                {"net.minecraftforge.items.SlotItemHandler", "getMaxStackSize"},
                {"net.minecraftforge.items.SlotItemHandler", "m_5866_"},
                {"net.neoforged.neoforge.items.SlotItemHandler", "getMaxStackSize"},
                {"net.neoforged.neoforge.items.SlotItemHandler", "m_5866_"},
        };
        for (String[] pair : positiveProbeFrames) {
            if (!SignCounterTransfer.isSlotCapacityProbeFrame(pair[0], pair[1])
                    || !SignCounterTransfer.isNonMutatingHandlerCaller(pair[0], pair[1])) {
                throw new AssertionError("Missed SlotItemHandler capacity probe frame: " + pair[0] + "#" + pair[1]);
            }
        }
        String[][] negativeFrames = {
                {"top.theillusivec4.curios.common.capability.CurioInventoryCapability", "setEquippedCurio"},
                {"top.theillusivec4.curios.common.capability.CurioInventoryCapability$CurioInventoryWrapper", "setEquippedCurio"},
                {"top.theillusivec4.curios.common.event.CuriosEventHandler", "lambda$curioRightClick$16"},
                {"top.theillusivec4.curios.common.event.CuriosEventHandler", "lambda$curioRightClick$22"},
                {"top.theillusivec4.curios.common.CuriosCommonEvents", "lambda$curioRightClick$1"},
                {"top.theillusivec4.curios.common.event.CuriosEventHandler", "handleDrops"},
                {"top.theillusivec4.curios.common.inventory.CurioStacksHandler", "loseStacks"},
                {"top.theillusivec4.curios.server.command.CuriosCommand", "clear"},
                {"top.theillusivec4.curios.api.common.inventory.CuriosResourceHandler", "onContentsChanged"},
                {"net.minecraftforge.items.SlotItemHandler", "set"},
                {"net.minecraftforge.items.SlotItemHandler", "m_5852_"},
                {"net.minecraftforge.items.SlotItemHandler", "initialize"},
                {"net.minecraftforge.items.SlotItemHandler", "remove"},
                {"net.minecraftforge.items.SlotItemHandler", "m_6201_"},
                {"net.neoforged.neoforge.items.SlotItemHandler", "set"},
                {"net.neoforged.neoforge.items.SlotItemHandler", "initialize"},
                {"com.example.ThirdPartyMod", "getMaxStackSize"},
                {"com.example.ThirdPartyMod", "m_5866_"},
                {"com.example.ThirdPartyMod", "onCurioCanEquip"},
        };
        for (String[] pair : negativeFrames) {
            if (SignCounterTransfer.isCuriosReconstructionFrame(pair[0], pair[1])
                    || SignCounterTransfer.isSlotCapacityProbeFrame(pair[0], pair[1])
                    || SignCounterTransfer.isNonMutatingHandlerCaller(pair[0], pair[1])) {
                throw new AssertionError("Genuine mutation frame falsely classified as non-mutating: " + pair[0] + "#" + pair[1]);
            }
        }
        if (!SignCounterTransfer.isInternalHookFrame("net.minecraftforge.items.ItemStackHandler")
                || !SignCounterTransfer.isInternalHookFrame("net.neoforged.neoforge.items.ItemStackHandler")
                || !SignCounterTransfer.isInternalHookFrame("top.theillusivec4.curios.common.inventory.DynamicStackHandler")
                || SignCounterTransfer.isInternalHookFrame("com.example.ThirdPartyMod")) {
            throw new AssertionError("Internal hook frame filter misconfigured");
        }

        // 5b. Production no-split quick-move reconciliation: reaches actual transferred destination/carried stack(s),
        // avoids re-arming cooldown when directRemoved already ran, and falls back to snapshot only if no slot holds it.
        Object empty = new Object();
        Object unrelated = new Object();
        Object sourceSign = new Object();
        Object detachedSnapshot = new Object();
        Object copiedTransferred = new Object();
        Object carriedTransferred = new Object();
        Object[] beforeSlots = new Object[]{sourceSign, empty, unrelated};
        Object[] afterCopyMove = new Object[]{empty, copiedTransferred, unrelated};
        var withCooldown = new java.util.ArrayList<Object>();
        var dataOnly = new java.util.ArrayList<Object>();
        java.util.function.Predicate<Object> isSign =
                s -> s == sourceSign || s == copiedTransferred || s == carriedTransferred;

        // Case 1: no-split copy + source emptied without directRemoved -> clears actual transferred stack with cooldown.
        SignCounterTransfer.reconcileNoSplitTransfer(
                beforeSlots, afterCopyMove, 0, empty, empty, detachedSnapshot,
                false, false, isSign, withCooldown::add, dataOnly::add);
        if (withCooldown.size() != 1 || withCooldown.get(0) != copiedTransferred || !dataOnly.isEmpty()) {
            throw new AssertionError("No-split quick-move failed to clear actual transferred destination stack");
        }
        // Case 2: no-split copy + directRemoved already fired -> clears actual transferred stack data-only (no duplicate cooldown).
        withCooldown.clear();
        dataOnly.clear();
        SignCounterTransfer.reconcileNoSplitTransfer(
                beforeSlots, afterCopyMove, 0, empty, empty, detachedSnapshot,
                false, true, isSign, withCooldown::add, dataOnly::add);
        if (!withCooldown.isEmpty() || dataOnly.size() != 1 || dataOnly.get(0) != copiedTransferred) {
            throw new AssertionError("No-split quick-move after directRemoved failed to clear destination data-only");
        }
        // Case 3: standard split already handled -> no-op.
        withCooldown.clear();
        dataOnly.clear();
        SignCounterTransfer.reconcileNoSplitTransfer(
                beforeSlots, afterCopyMove, 0, empty, empty, detachedSnapshot,
                true, false, isSign, withCooldown::add, dataOnly::add);
        if (!withCooldown.isEmpty() || !dataOnly.isEmpty()) {
            throw new AssertionError("Split-handled quick-move unexpectedly re-ran no-split reconciliation");
        }
        // Case 4: no-split moved into carried stack -> clears actual carried stack.
        withCooldown.clear();
        dataOnly.clear();
        Object[] afterCarriedMove = new Object[]{empty, empty, unrelated};
        SignCounterTransfer.reconcileNoSplitTransfer(
                beforeSlots, afterCarriedMove, 0, empty, carriedTransferred, detachedSnapshot,
                false, false, isSign, withCooldown::add, dataOnly::add);
        if (withCooldown.size() != 1 || withCooldown.get(0) != carriedTransferred || !dataOnly.isEmpty()) {
            throw new AssertionError("No-split quick-move failed to clear carried transferred stack");
        }
        // Case 5: no-split moved outside menu.slots -> falls back to snapshot only when !directRemoved.
        withCooldown.clear();
        dataOnly.clear();
        Object[] afterExternalMove = new Object[]{empty, empty, unrelated};
        SignCounterTransfer.reconcileNoSplitTransfer(
                beforeSlots, afterExternalMove, 0, empty, empty, detachedSnapshot,
                false, false, isSign, withCooldown::add, dataOnly::add);
        if (withCooldown.size() != 1 || withCooldown.get(0) != detachedSnapshot || !dataOnly.isEmpty()) {
            throw new AssertionError("External no-split quick-move failed snapshot fallback");
        }
        withCooldown.clear();
        SignCounterTransfer.reconcileNoSplitTransfer(
                beforeSlots, afterExternalMove, 0, empty, empty, detachedSnapshot,
                false, true, isSign, withCooldown::add, dataOnly::add);
        if (!withCooldown.isEmpty() || !dataOnly.isEmpty()) {
            throw new AssertionError("External no-split quick-move re-ran fallback after directRemoved");
        }
        // Curios loses old stack slots 4 and 5 while only four render entries remain.
        boolean[] renders = {true, false, true, false};
        java.util.function.Function<Integer, SlotContext> context =
                slot -> new SlotContext("stand", null, slot, false, renders[slot]);
        if (SignCounterTransfer.standContext(context, 5) != null
                || SignCounterTransfer.standContext(context, 4) != null
                || SignCounterTransfer.standContext(context, -1) != null
                || SignCounterTransfer.standContext(null, 0) != null
                || SignCounterTransfer.standContext(context, 3).index() != 3)
            throw new AssertionError("Curios shrink must not remap or lose surviving slots");
        try {
            SignCounterTransfer.standContext(slot -> { throw new IllegalStateException(); }, 0);
            throw new AssertionError("Unexpected builder failure was swallowed");
        } catch (IllegalStateException expected) {
            // Only a missing slot index is tolerated.
        }

        // Null-safe direct invocation check for onCuriosSlotInserted / onCuriosSlotRemoved.
        SignCounterTransfer.onCuriosSlotInserted(null, null);
        SignCounterTransfer.onCuriosSlotRemoved(null, null);

        // 6. Hanna float dice + Capability.SIGNS + companion live stand ownership gate.
        if (Tier1SignLogic.canUseHannaFloat(true, false, true, true, true)
                || Tier1SignLogic.canUseHannaFloat(true, false, false, true, true)
                || Tier1SignLogic.canUseHannaFloat(true, true, false, false, true)
                || Tier1SignLogic.canUseHannaFloat(true, true, false, true, false)
                || Tier1SignLogic.canUseHannaFloat(false, true, true, true, true)
                || !Tier1SignLogic.canUseHannaFloat(true, true, true, false, false)
                || !Tier1SignLogic.canUseHannaFloat(true, true, false, true, true)) {
            throw new AssertionError("Hanna float dice/capability/ownership gate broken");
        }

        // 7. Papara death protection: unmatched record never pays out and is purged at tick end.
        var tracker = new Tier1SignLogic.BiteTracker<Object, Object>();
        Object victim = new Object();
        Object srcA = new Object();
        Object srcB = new Object();
        tracker.record(victim, srcA, 12.0F, 100L);
        if (tracker.consume(victim, srcB, 100L) != null) {
            throw new AssertionError("Papara bite tracker matched wrong damage source");
        }
        tracker.record(victim, srcA, 12.0F, 100L);
        tracker.purgeTickEnd();
        if (tracker.size() != 0 || tracker.consume(victim, srcA, 100L) != null) {
            throw new AssertionError("Papara bite tracker retained stale record across tick end");
        }
        tracker.record(victim, srcA, 14.0F, 101L);
        var matched = tracker.consume(victim, srcA, 101L);
        if (matched == null || matched.damage() != 14.0F || tracker.size() != 0) {
            throw new AssertionError("Papara bite tracker failed valid same-tick match");
        }
    }

    private static void verifyBatch3Contracts() {
        try {
            Class<?> living = net.minecraft.world.entity.LivingEntity.class;
            Class<?> player = net.minecraft.world.entity.player.Player.class;
            Class<?> stack = net.minecraft.world.item.ItemStack.class;
            Class<?> serverLevel = net.minecraft.server.level.ServerLevel.class;
            Class<?> blockPos = net.minecraft.core.BlockPos.class;
            Class<?> list = java.util.List.class;

            for (Class<?> sign : new Class<?>[]{
                    NardisSignItem.class, JillSignItem.class, AlSignItem.class,
                    EmaSignItem.class, InkShadowSignItem.class, LukaSignItem.class}) {
                Method clear = sign.getDeclaredMethod("clearEntitySignData", living, stack);
                if (!Modifier.isPublic(clear.getModifiers()) || clear.getReturnType() != void.class) {
                    throw new AssertionError(sign.getSimpleName() + ".clearEntitySignData must be public void");
                }
                if (!SignCounterTransfer.isDirectCleanupSign(sign)) {
                    throw new AssertionError(sign.getSimpleName() + " must be in SignCounterTransfer.isDirectCleanupSign");
                }
            }
            for (Class<?> sign : new Class<?>[]{JillSignItem.class, InkShadowSignItem.class, LukaSignItem.class}) {
                Method m = sign.getDeclaredMethod("actorLockTicks", living);
                if (m.getReturnType() != int.class) {
                    throw new AssertionError(sign.getSimpleName() + ".actorLockTicks return type mismatch");
                }
            }

            // Nardis + TemporaryCardUtil
            assertStaticMethod(NardisSignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(NardisSignItem.class, "activateForEntity", boolean.class, living, stack);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil.class, "hasPrivilege", boolean.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil.class, "isUsableByActor", boolean.class, living, stack);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil.class, "tickEntity", void.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil.class, "onEntityDiceEquipped", void.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.target.PlayerLikeTargets.class, "freeSlots", int.class, living);

            // Jill + Al + Ema
            assertStaticMethod(JillSignItem.class, "canApplyMixForEntity", boolean.class, living, living, list);
            assertStaticMethod(JillSignItem.class, "applyMixForEntity", boolean.class, living, living, list);
            assertStaticMethod(JillSignItem.class, "isSwiftnessEnabled", boolean.class, living);
            assertStaticMethod(AlSignItem.class, "canApplyGiftForEntity", boolean.class, living, living, list);
            assertStaticMethod(AlSignItem.class, "applyGiftForEntity", boolean.class, living, living, list);
            assertStaticMethod(AlSignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(EmaSignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(EmaSignItem.class, "canTarget", boolean.class, living, living);
            assertStaticMethod(EmaSignItem.class, "giveGiftForEntity", boolean.class, living, living, stack);
            assertStaticMethod(com.merlinkitsune.astral_dice.shop.ShopCardChoiceMenu.class, "canOfferChoices", boolean.class, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.shop.ShopCardChoiceMenu.class, "rollChoices", list, living);
            assertStaticMethod(com.merlinkitsune.astral_dice.shop.CardShopShelf.class, "currentStarLevel", int.class, living);

            // InkShadow
            assertStaticMethod(InkShadowSignItem.class, "isEquipped", boolean.class, player);
            assertStaticMethod(InkShadowSignItem.class, "isEquipped", boolean.class, living);
            assertStaticMethod(InkShadowSignManager.class, "pendingRemainingTicks", int.class, living);
            assertStaticMethod(InkShadowSignManager.class, "canPlaceEndPortal", boolean.class, living);
            assertStaticMethod(InkShadowSignManager.class, "placeStartForEntity", boolean.class, serverLevel, living, blockPos);
            assertStaticMethod(InkShadowSignManager.class, "placeEndForEntity", boolean.class, serverLevel, living, blockPos);
            assertStaticMethod(InkShadowSignManager.class, "tickEntity", void.class, living);
            assertStaticMethod(InkShadowSignManager.class, "hasPending", boolean.class, living);
            assertStaticMethod(InkShadowSignManager.class, "voidPortal", void.class, living);

            // Luka + AbstractMotorcycle
            assertStaticMethod(LukaRide.class, "canStartOnLand", boolean.class, living);
            assertStaticMethod(LukaRide.class, "canPlaceBike", boolean.class, living);
            assertStaticMethod(LukaRide.class, "start", boolean.class, living, stack);
            assertStaticMethod(LukaRide.class, "isRiding", boolean.class, living);
            assertStaticMethod(LukaRide.class, "remainingTicks", int.class, living);
            assertStaticMethod(LukaRide.class, "cancel", void.class, living);
            assertStaticMethod(LukaRide.class, "takeHostileCount", int.class, living);
            assertStaticMethod(LukaRide.class, "dismiss", void.class, living);
            assertInstanceMethod(com.merlinkitsune.astral_dice.entity.AbstractMotorcycle.class,
                    "setAiSteering", void.class, float.class, float.class, long.class);
            assertInstanceMethod(com.merlinkitsune.astral_dice.entity.AbstractMotorcycle.class,
                    "getControllingPassenger", living);

            // EntityActionService Batch 3 API methods
            Class<?> eas = com.merlinkitsune.astral_dice.apiimpl.EntityActionService.class;
            Class<?> target = com.merlinkitsune.starengine.api.astral.EntityActions.Target.class;
            Class<?> result = com.merlinkitsune.starengine.api.astral.EntityActions.Result.class;
            assertInstanceMethod(eas, "cardRequirement", java.util.Optional.class, stack);
            assertInstanceMethod(eas, "previewSignWithCards", result, living, stack, target, list);
            assertInstanceMethod(eas, "activateSignWithCards", result, living, stack, target, list);
            assertInstanceMethod(eas, "requiresSignChoice", boolean.class, stack);
            assertInstanceMethod(eas, "previewSignChoice", result, living, stack, target);
            assertInstanceMethod(eas, "offerSignChoice", java.util.Optional.class, living, stack, target);
            assertInstanceMethod(eas, "chooseSignOption", result, living, long.class, int.class);
            assertInstanceMethod(eas, "cancelSignChoice", boolean.class, living, long.class);
            assertInstanceMethod(eas, "hasPendingSign", boolean.class, living);
            assertInstanceMethod(eas, "cancelPendingSign", boolean.class, living);
            assertInstanceMethod(eas, "isRidingSignMount", boolean.class, living);
            assertInstanceMethod(eas, "steerSignMount", boolean.class, living, float.class, float.class);
            assertInstanceMethod(eas, "dismountSignMount", boolean.class, living);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Batch 3 entity sign contract missing", e);
        }
    }

    private static void verifyBatch3Behavior() {
        // 1. SignChoiceSessions.Store anti-reroll, target mismatch rejection, expiry, token consumption & cancel.
        var store = new SignChoiceSessions.Store<String>();
        UUID actor = UUID.randomUUID();
        UUID targetA = UUID.randomUUID();
        UUID targetB = UUID.randomUUID();
        AtomicInteger rolls = new AtomicInteger();
        var first = store.offer(actor, "astral_dice:ema_sign", targetA, 100L, 3, () -> {
            rolls.incrementAndGet();
            return java.util.List.of("card_a", "card_b", "card_c");
        }).orElseThrow(() -> new AssertionError("Initial choice offer failed"));
        if (rolls.get() != 1 || first.expiresAt() != 100L + SignChoiceSessions.TIMEOUT_TICKS) {
            throw new AssertionError("Initial choice offer metadata wrong");
        }
        // Same sign & same target before expiry returns identical offer without re-rolling.
        var replay = store.offer(actor, "astral_dice:ema_sign", targetA, 250L, 3, () -> {
            rolls.incrementAndGet();
            return java.util.List.of("card_x", "card_y", "card_z");
        }).orElseThrow(() -> new AssertionError("Anti-reroll replay failed"));
        if (rolls.get() != 1 || replay.token() != first.token() || !replay.options().equals(first.options())) {
            throw new AssertionError("Anti-reroll re-rolled or mutated existing choice offer");
        }
        // Switching target while unexpired is rejected (and preview detects conflicting session).
        if (!store.hasConflictingOffer(actor, "astral_dice:ema_sign", targetB, 250L)
                || store.hasConflictingOffer(actor, "astral_dice:ema_sign", targetA, 250L)
                || store.hasConflictingOffer(actor, "astral_dice:ema_sign", targetB, first.expiresAt())) {
            throw new AssertionError("Choice session conflicting-offer predicate broken");
        }
        if (store.offer(actor, "astral_dice:ema_sign", targetB, 250L, 3, () -> {
            rolls.incrementAndGet();
            return java.util.List.of("card_x", "card_y", "card_z");
        }).isPresent() || rolls.get() != 1) {
            throw new AssertionError("Unexpired session allowed switching target/rerolling");
        }
        // Wrong token rejected; valid token peekable before expiry, rejected at/after expiry.
        if (store.peekValid(actor, first.token() + 99, 250L).isPresent()
                || store.peekValid(actor, first.token(), 250L).isEmpty()
                || store.peekValid(actor, first.token(), first.expiresAt()).isPresent()) {
            throw new AssertionError("Choice session peek/expiry check broken");
        }
        // Fresh roll succeeds after expiry and can be removed by token once only.
        var second = store.offer(actor, "astral_dice:ema_sign", targetB, first.expiresAt() + 1L, 3, () -> {
            rolls.incrementAndGet();
            return java.util.List.of("card_1", "card_2", "card_3");
        }).orElseThrow(() -> new AssertionError("Post-expiry offer failed"));
        if (rolls.get() != 2 || second.token() == first.token()
                || store.removeIfToken(actor, first.token()).isPresent()
                || store.removeIfToken(actor, second.token()).isEmpty()
                || store.removeIfToken(actor, second.token()).isPresent()) {
            throw new AssertionError("Choice session token consumption broken");
        }
        // Cancel validates token and expiry.
        var third = store.offer(actor, "astral_dice:ema_sign", targetA, 2000L, 3,
                () -> java.util.List.of("c1", "c2", "c3")).orElseThrow();
        if (store.cancel(actor, third.token() + 1, 2010L)
                || !store.cancel(actor, third.token(), 2010L)
                || store.cancel(actor, third.token(), 2010L)) {
            throw new AssertionError("Choice session cancel semantics broken");
        }
        // clearAll wipes active sessions across server stop / world switch.
        var fourth = store.offer(actor, "astral_dice:ema_sign", targetA, 2100L, 3,
                () -> java.util.List.of("d1", "d2", "d3")).orElseThrow();
        store.clearAll();
        if (store.peekValid(actor, fourth.token(), 2110L).isPresent()
                || store.hasConflictingOffer(actor, "astral_dice:ema_sign", targetB, 2110L)) {
            throw new AssertionError("Choice session clearAll failed to clear active sessions");
        }

        // 2. Ema extra effect-card play bonus grants +1 at most once per round (never stacks per card).
        if (com.merlinkitsune.astral_dice.item.card.ActorCardRound.nextEmaCycleBonus(0, false) != 0
                || com.merlinkitsune.astral_dice.item.card.ActorCardRound.nextEmaCycleBonus(0, true) != 1
                || com.merlinkitsune.astral_dice.item.card.ActorCardRound.nextEmaCycleBonus(1, true) != 1
                || com.merlinkitsune.astral_dice.item.card.ActorCardRound.nextEmaCycleBonus(1, false) != 1) {
            throw new AssertionError("ActorCardRound.nextEmaCycleBonus stacked beyond once-per-round cap");
        }

        // 2. Luka cooldown reduction from stored lock value and hostile hits.
        long baseCd = 3600L;
        long stored = -(baseCd + 1L);
        if (ActorSigns.lukaCooldownAfterHits(stored, 0) != 3600L
                || ActorSigns.lukaCooldownAfterHits(stored, 3) != LukaSkill.cooldownTicks(3600L, 3)
                || ActorSigns.lukaCooldownAfterHits(stored, 10) != 0L
                || ActorSigns.lukaCooldownAfterHits(stored, 15) != 0L
                || ActorSigns.lukaCooldownAfterHits(100L, 2) != 0L) {
            throw new AssertionError("ActorSigns.lukaCooldownAfterHits broken");
        }

        // 3. EntityActionService.fitsCardCounts identity-duplicate stack count verification.
        Object stackTwo = new Object();
        Object stackOne = new Object();
        java.util.function.ToIntFunction<Object> counts = s -> s == stackTwo ? 2 : s == stackOne ? 1 : 0;
        if (!com.merlinkitsune.astral_dice.apiimpl.EntityActionService.fitsCardCounts(
                        3, 3, java.util.List.of(stackTwo, stackTwo, stackOne), counts)
                || com.merlinkitsune.astral_dice.apiimpl.EntityActionService.fitsCardCounts(
                        3, 3, java.util.List.of(stackTwo, stackTwo, stackTwo), counts)
                || com.merlinkitsune.astral_dice.apiimpl.EntityActionService.fitsCardCounts(
                        3, 3, java.util.List.of(stackOne, stackOne, stackTwo), counts)
                || com.merlinkitsune.astral_dice.apiimpl.EntityActionService.fitsCardCounts(
                        1, 3, java.util.List.of(), counts)
                || !com.merlinkitsune.astral_dice.apiimpl.EntityActionService.fitsCardCounts(
                        1, 3, java.util.List.of(stackOne), counts)
                || com.merlinkitsune.astral_dice.apiimpl.EntityActionService.fitsCardCounts(
                        1, 3, java.util.List.of(stackTwo, stackTwo, stackOne, stackOne), counts)) {
            throw new AssertionError("EntityActionService.fitsCardCounts identity-duplicate validation broken");
        }
    }
}
