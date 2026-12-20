package com.merlinkitsune.astral_dice.item.sign;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;

import java.util.concurrent.ThreadLocalRandom;

public class PadmanSignItem extends BaseSignItem implements SignStackCounters {

    private static final String ACTIVE_SPEED_KEY = "padman_active_speed";

    public PadmanSignItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        if (!(slotContext.entity() instanceof Player player)) return;
        long gameTime = player.level().getGameTime();
        long lastRefresh = stack.getOrDefault(ModDataComponents.PADMAN_LAST_REFRESH.get(), 0L);
        // 被动:每 60 秒刷新基础攻防数值(首次佩戴时立即刷新)
        if (lastRefresh == 0L || gameTime - lastRefresh >= AstralGameplayConstants.PADMAN_REFRESH_SECONDS * 20L) {
            refreshBonus(stack);
            setActiveSpeed(player, stack, false);
            stack.set(ModDataComponents.PADMAN_LAST_REFRESH.get(), gameTime);
        }
        // 防御力折算为真实护甲(1 防御力 = 1÷护甲系数 护甲值;负防御受护甲属性下限 0 约束)
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                player, "padman_def_armor", getDefenseBonus(stack));
    }

    @Override
    protected InteractionResultHolder<ItemStack> handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        // 主动:重置被动计数器,本次攻击/防御点数取最大值(4/4)
        stack.set(ModDataComponents.PADMAN_ATK_BONUS.get(), 4);
        stack.set(ModDataComponents.PADMAN_DEF_BONUS.get(), 4);
        stack.set(ModDataComponents.PADMAN_LAST_REFRESH.get(), player.level().getGameTime());
        setActiveSpeed(player, stack, SignSkillUpgrade.PADMAN_SPEED_PERCENT.value(stack, 0) > 0);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        setActiveSpeed(player, stack, false);
        // 清除攻防点数与被动刷新计时(重戴后立即刷新),并移除护甲折算修饰器
        stack.set(ModDataComponents.PADMAN_ATK_BONUS.get(), 0);
        stack.set(ModDataComponents.PADMAN_DEF_BONUS.get(), 0);
        stack.set(ModDataComponents.PADMAN_LAST_REFRESH.get(), 0L);
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(player, "padman_def_armor", 0);
    }

    private static void setActiveSpeed(Player player, ItemStack stack, boolean active) {
        stack.set(ModDataComponents.PADMAN_ACTIVE_SPEED.get(), active);
        refreshUpgradeSpeed(player, stack);
    }

    static void refreshUpgradeSpeed(Player player, ItemStack sign) {
        int percent = sign.getOrDefault(ModDataComponents.PADMAN_ACTIVE_SPEED.get(), false) ? SignSkillUpgrade.PADMAN_SPEED_PERCENT.value(sign, 0) : 0;
        SignAttributeUtil.apply(player, Attributes.MOVEMENT_SPEED, ACTIVE_SPEED_KEY, percent / 100.0D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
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

    public static int getDefenseBonus(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.PADMAN_DEF_BONUS.get(), 0);
    
}
    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("padman", owner, "needs_player_target");
    }
}
