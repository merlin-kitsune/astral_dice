package com.merlinkitsune.astral_dice.item.sign;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class PadmanSignItem extends BaseSignItem implements SignStackCounters {

    private static final String ACTIVE_SPEED_KEY = "padman_active_speed";
    private static final String SESSION_GEN_KEY = "astral_dice:padman_session_gen";

    public PadmanSignItem(Properties properties) {
        super(properties);
    }

    public static boolean ensureSession(LivingEntity holder, ItemStack stack) {
        if (holder == null || holder.level().isClientSide() || stack == null || stack.isEmpty()) return false;
        long gen = ModAttachments.actorDeadline(holder, SESSION_GEN_KEY);
        String ownerToken = stack.getOrDefault(ModDataComponents.PADMAN_OWNER.get(), "");
        var result = Tier1SignLogic.reconcilePadmanSession(holder.getUUID(), gen, ownerToken);
        if (!result.resetRequired()) return false;
        holder.getPersistentData().putLong(SESSION_GEN_KEY, result.nextGen());
        resetStackData(stack);
        stack.set(ModDataComponents.PADMAN_OWNER.get(), result.nextSession());
        SignAttributeUtil.remove(holder, Attributes.MOVEMENT_SPEED, ACTIVE_SPEED_KEY);
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(holder, "padman_def_armor", 0);
        return true;
    }

    public static void invalidateWearerSession(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        long nextGen = Tier1SignLogic.invalidatePadmanSession(ModAttachments.actorDeadline(holder, SESSION_GEN_KEY));
        holder.getPersistentData().putLong(SESSION_GEN_KEY, nextGen);
    }

    public static void onWearerDeath(LivingEntity dying, ItemStack stack) {
        resetStackData(stack);
        invalidateWearerSession(dying);
    }

    public static void copySessionOnClone(Player oldPlayer, Player newPlayer, boolean wasDeath) {
        if (oldPlayer == null || newPlayer == null || newPlayer.level().isClientSide()) return;
        long gen = ModAttachments.actorDeadline(oldPlayer, SESSION_GEN_KEY);
        long copied = Tier1SignLogic.copyPadmanSessionOnClone(gen, wasDeath);
        if (copied > 0L) {
            newPlayer.getPersistentData().putLong(SESSION_GEN_KEY, copied);
        }
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        super.onEquip(slotContext, prevStack, stack);
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide()
                || slotContext.cosmetic() || !"stand".equals(slotContext.identifier())) return;
        ensureSession(holder, stack);
    }

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide()) return;
        ensureSession(holder, stack);
        long gameTime = holder.level().getGameTime();
        long lastRefresh = stack.getOrDefault(ModDataComponents.PADMAN_LAST_REFRESH.get(), 0L);
        // 被动:每 60 秒刷新基础攻防数值(首次佩戴时立即刷新)
        if (lastRefresh == 0L || gameTime - lastRefresh >= AstralGameplayConstants.PADMAN_REFRESH_SECONDS * 20L) {
            refreshBonus(stack);
            setActiveSpeed(holder, stack, false);
            stack.set(ModDataComponents.PADMAN_LAST_REFRESH.get(), gameTime);
        } else {
            refreshUpgradeSpeed(holder, stack);
        }
        // 防御力折算为真实护甲(1 防御力 = 1÷护甲系数 护甲值;负防御受护甲属性下限 0 约束)
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                holder, "padman_def_armor", getDefenseBonus(stack));
    }

    @Override
    protected InteractionResultHolder<ItemStack> handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        activate(player, stack);
        return InteractionResultHolder.success(stack);
    }

    private void activate(LivingEntity holder, ItemStack stack) {
        // 主动:重置被动计数器,本次攻击/防御点数取最大值(4/4)
        ensureSession(holder, stack);
        SignCounterTransfer.trackEquipped(holder, stack);
        stack.set(ModDataComponents.PADMAN_ATK_BONUS.get(), 4);
        stack.set(ModDataComponents.PADMAN_DEF_BONUS.get(), 4);
        stack.set(ModDataComponents.PADMAN_LAST_REFRESH.get(), holder.level().getGameTime());
        setActiveSpeed(holder, stack, SignSkillUpgrade.PADMAN_SPEED_PERCENT.value(stack, 0) > 0);
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(holder, "padman_def_armor", 4);
        schedulePostCastReconcile(holder);
    }

    private void schedulePostCastReconcile(LivingEntity holder) {
        if (!(holder.level() instanceof net.minecraft.server.level.ServerLevel serverLevel)) return;
        UUID id = holder.getUUID();
        com.merlinkitsune.astral_dice.event.EventCardService.schedule(serverLevel, 1, level -> {
            if (!(level.getEntity(id) instanceof LivingEntity current) || !current.isAlive()) return;
            var action = Tier1SignLogic.reconcileSignAbsence(
                    SignEquipCheck.isEquipped(current, this),
                    SignEquipCheck.hasSign(current, this));
            if (action == Tier1SignLogic.UnequipAction.SUSPEND_ONLY) {
                if (current instanceof Player p) {
                    SignAttributeUtil.remove(p, Attributes.MOVEMENT_SPEED, ACTIVE_SPEED_KEY);
                    com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(p, "padman_def_armor", 0);
                } else {
                    SignDiceState.suspendEntitySkills(current);
                }
            } else if (action == Tier1SignLogic.UnequipAction.CLEAR_SIGN_DATA) {
                clearData(current, ItemStack.EMPTY);
            }
        });
    }

    @Override
    public void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        clearData(player, stack);
    }

    @Override
    public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        clearData(holder, stack);
    }

    public static void resetStackData(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return;
        stack.set(ModDataComponents.PADMAN_OWNER.get(), "");
        stack.set(ModDataComponents.PADMAN_ACTIVE_SPEED.get(), false);
        stack.set(ModDataComponents.PADMAN_ATK_BONUS.get(), 0);
        stack.set(ModDataComponents.PADMAN_DEF_BONUS.get(), 0);
        stack.set(ModDataComponents.PADMAN_LAST_REFRESH.get(), 0L);
        stack.set(ModDataComponents.PADMAN_FORCE_SIX.get(), false);
    }

    private static void clearData(LivingEntity holder, ItemStack stack) {
        // 清除攻防点数与被动刷新计时(重戴后立即刷新),并移除移速与护甲折算修饰器
        resetStackData(stack);
        if (holder != null) {
            invalidateWearerSession(holder);
            SignAttributeUtil.remove(holder, Attributes.MOVEMENT_SPEED, ACTIVE_SPEED_KEY);
            com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(holder, "padman_def_armor", 0);
        }
    }

    private static void setActiveSpeed(LivingEntity holder, ItemStack stack, boolean active) {
        stack.set(ModDataComponents.PADMAN_ACTIVE_SPEED.get(), active);
        refreshUpgradeSpeed(holder, stack);
    }

    static void refreshUpgradeSpeed(LivingEntity holder, ItemStack sign) {
        boolean isPadman = sign != null && sign.getItem() instanceof PadmanSignItem
                && SignEquipCheck.isEquipped(holder, sign.getItem());
        if (isPadman) {
            ensureSession(holder, sign);
        }
        int percent = isPadman && sign.getOrDefault(ModDataComponents.PADMAN_ACTIVE_SPEED.get(), false)
                ? SignSkillUpgrade.PADMAN_SPEED_PERCENT.value(sign, 0) : 0;
        SignAttributeUtil.apply(holder, Attributes.MOVEMENT_SPEED, ACTIVE_SPEED_KEY, percent / 100.0D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        if (!isPadman) {
            com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(holder, "padman_def_armor", 0);
        }
    }

    private static void refreshBonus(ItemStack stack) {
        // 攻防点数变动范围统一为 -2 至 4(不随星级变化)
        int min = -2;
        int max = 4;
        int atk = min + ThreadLocalRandom.current().nextInt(max - min + 1);
        int def = min + ThreadLocalRandom.current().nextInt(max - min + 1);
        stack.set(ModDataComponents.PADMAN_ATK_BONUS.get(), atk);
        stack.set(ModDataComponents.PADMAN_DEF_BONUS.get(), def);
    }

    public static int getAttackBonus(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.PADMAN_ATK_BONUS.get(), 0);
    }

    public static int getAttackBonus(LivingEntity holder, ItemStack stack) {
        ensureSession(holder, stack);
        return getAttackBonus(stack);
    }

    public static int getDefenseBonus(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.PADMAN_DEF_BONUS.get(), 0);
    }

    @Override
    protected boolean activateForEntity(LivingEntity owner) {
        if (owner == null || owner.level().isClientSide()) return false;
        ItemStack stack = SignEquipCheck.findActiveSign(owner, this);
        if (stack.isEmpty()) return false;
        activate(owner, stack);
        return SignEntitySkills.ok("padman", owner, 0);
    }
}
