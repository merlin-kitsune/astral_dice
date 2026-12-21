package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Attempt;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.CuriosApi;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;

/**
 * 修女立牌（alana，史诗）。
 *
 * <p><b>被动「鼓起勇气」</b>：每次触发骰神赐福 +5 攻击（叠加）；累计受到至少 10 点生命伤害时移除全部加成；
 * 骰神赐福结束时始终移除。
 *
 * <p><b>主动「铁处女」</b>：{@code alana_iron_maiden} 基础 20 秒，LV5 起 30 秒，免疫一切伤害与负面效果；若处于赐福期间
 * 且被动已失效，则立即恢复被动加成。生效期间玩家半透明显示（客户端 mixin）。
 */
public class AlanaSignItem extends BaseSignItem implements SignHooks.BlessingTriggered {
    public static final int IRON_MAIDEN_TICKS = 20 * 20;
    public static final int BONUS_PER_TRIGGER = 5;
    public static final int PASSIVE_DAMAGE_THRESHOLD = 10;

    public AlanaSignItem(Properties properties) {
        super(properties);
    }

    /** 是否佩戴本立牌且带了骰子（被动统计的前提）。 */
    public static boolean isEquipped(Player player) {
        return SignEquipCheck.isEquipped(player, ModItems.ALANA_SIGN.get());
    }

    /** 骰神赐福触发一次 ⇒ 累加 5 点攻击（由 ``combat/DiceCombatEvents`` 在 triggeredBlessing 为真时调用）。 */
    public static void onBlessingTriggered(Player player) {
        if (player == null || player.level().isClientSide()) return;
        if (!isEquipped(player)) return;
        Attempt.take(player, "courage");
        int bonus = ModAttachments.getAlanaPassiveBonus(player) + BONUS_PER_TRIGGER;
        ModAttachments.setAlanaPassiveBonus(player, bonus);
        refreshBonus(player);
    }

    // === B1 注册式钩子分发入口（实例转发；静态方法保留兼容外部直调） ===

    @Override
    public void handleBlessingTriggered(Player player) {
        onBlessingTriggered(player);
    }

    public static void refreshBonus(Player player) {
        int bonus = isEquipped(player) ? ModAttachments.getAlanaPassiveBonus(player) : 0;
        SignAttributeUtil.apply(player, Attributes.ATTACK_DAMAGE, "alana_courage", bonus,
                AttributeModifier.Operation.ADD_VALUE);
    }

    /** 在本轮被动生效期间累计实际扣除的生命伤害。 */
    static void onHealthDamage(LivingEntity victim, float damage) {
        if (!(victim instanceof Player player) || ModAttachments.getAlanaPassiveBonus(player) <= 0
                || !isEquipped(player)) return;
        float damageTaken = ModAttachments.getAlanaPassiveDamageTaken(player) + damage;
        if (damageTaken >= PASSIVE_DAMAGE_THRESHOLD) {
            if (ModEffects.hasDiceBlessing(player)) Attempt.begin(player, "courage");
            clearBonus(player);
        } else {
            ModAttachments.setAlanaPassiveDamageTaken(player, damageTaken);
        }
    }

    /** 移除被动加成并重置累计伤害。 */
    public static void clearBonus(Player player) {
        if (player == null) return;
        ModAttachments.setAlanaPassiveBonus(player, 0);
        ModAttachments.setAlanaPassiveDamageTaken(player, 0.0F);
        SignAttributeUtil.remove(player, Attributes.ATTACK_DAMAGE, "alana_courage");
    }

    @Override
    protected boolean startActiveLockOnUse(Player player, long now) {
        return lockForEffect(player, now, player.getEffect(ModEffects.ALANA_IRON_MAIDEN));
    }

    @Override
    protected boolean isGateEffectActive(Player player) {
        return player.hasEffect(ModEffects.ALANA_IRON_MAIDEN);
    }

    @Override
    protected int actorLockTicks(LivingEntity actor) {
        var effect = actor.getEffect(ModEffects.ALANA_IRON_MAIDEN);
        return effect == null ? 0 : Math.max(0, effect.getDuration());
    }

    @Override
    protected net.minecraft.world.InteractionResultHolder<ItemStack> handleUse(Level level, Player player,
                                                                              ItemStack stack) {
        if (!level.isClientSide) {
            boolean blessingActive = player.hasEffect(ModEffects.DICE_BLESSING);
            PlayerEffectProtection.apply(player, new MobEffectInstance(ModEffects.ALANA_IRON_MAIDEN, SignSkillUpgrade.ALANA_ACTIVE_TICKS.value(stack, IRON_MAIDEN_TICKS), 0,
                    false, true, true));
            if (blessingActive && ModAttachments.getAlanaPassiveBonus(player) <= 0) {
                ModAttachments.setAlanaPassiveBonus(player, BONUS_PER_TRIGGER);
                var recovery = Attempt.find(player, "courage");
                if (recovery != null) recovery.ready = true;
                refreshBonus(player);
            }
            sendSignActionBar(player, "msg.astral_dice.alana_done");
        }
        return net.minecraft.world.InteractionResultHolder.success(stack);
    }

    /**
     * 非玩家 owner 的主动（2026-11-09，TLMDice 汇报的「activeForEntity 恒 false」）：
     * 只实现「铁处女」免疫这一段 —— 玩家侧还有 PassiveBonus 恢复与 PlayerEffectProtection，
     * 两者都建立在玩家附件 / 玩家保护层上，生物侧不适用（被动加成由玩家侧 blessing 钩子维护）。
     */
    @Override
    protected boolean activateForEntity(LivingEntity owner) {
        if (owner == null || owner.level().isClientSide()) {
            return false;
        }
        ItemStack sign = SignEquipCheck.findActiveSign(owner, this);
        if (sign.isEmpty()) return false;
        int duration = SignSkillUpgrade.ALANA_ACTIVE_TICKS.value(sign, IRON_MAIDEN_TICKS);
        if (!owner.addEffect(new MobEffectInstance(ModEffects.ALANA_IRON_MAIDEN, duration, 0,
                false, true, true))) return false;
        org.slf4j.LoggerFactory.getLogger(AlanaSignItem.class).info(
                "AP_SIGN_ACTIVE_ENTITY: sign=alana:owner={}:duration={}",
                owner.getName().getString(), duration);
        return true;
    }

    @Override
    public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        com.merlinkitsune.starengine.event.ModEffectRemoval.remove(holder, ModEffects.ALANA_IRON_MAIDEN);
        SignAttributeUtil.remove(holder, Attributes.ATTACK_DAMAGE, "alana_courage");
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        clearBonus(player);
    }
}
