package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.item.FriendlyHealing;

import com.merlinkitsune.astral_dice.advancement.Attempt;

import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import com.merlinkitsune.astral_dice.combat.TeamTargets;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.RandomCardHandler;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import top.theillusivec4.curios.api.SlotContext;

import java.util.List;
import java.util.Optional;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.astral_dice.network.ChatNotices;

/** 肉弹战车。主动发牌并嘲讽，食物牌反击层数在服务端成功出牌时统一发放。 */
@EventBusSubscriber(modid = AstralDiceMod.MODID)
public class PandamanSignItem extends BaseSignItem {
    /** 被动队友范围 */
    public static final double FRIENDLY_RANGE = 8.0;
    /** 主动嘲讽范围 */
    public static final double TAUNT_RANGE = 16.0;
    /** 嘲讽时长(tick) */
    public static final int TAUNT_DURATION_TICKS = 1200;
    /** 最大生命值硬上限(点) */
    public static final double MAX_HEALTH_CAP = 100.0;
    /** 每次汉堡增加的最大生命值(点) */
    public static final int MAX_HEALTH_PER_HAMBURGER = 2;
    /** 友方直接治疗量(点) */
    public static final float FRIENDLY_HEAL = 1.0f;
    /** 最大生命加成修饰器 key */
    private static final String MAX_HEALTH_MODIFIER_KEY = "pandaman_max_health";

    public PandamanSignItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide()) return;
        refreshMaxHealthBonus(holder);
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        ModAttachments.setPandamanMaxHealthBonus(player, 0);
        refreshMaxHealthBonus(player);
    }

    @Override
    public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        ModAttachments.setPandamanMaxHealthBonus(holder, 0);
        refreshMaxHealthBonus(holder);
        SignControls.release(holder, "pandaman_sign");
    }

    @Override
    protected InteractionResult handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        activateSkill(player, stack);
        return InteractionResult.SUCCESS;
    }

    private static void activateSkill(LivingEntity holder, ItemStack stack) {
        // 1. 获得随机治疗类效果牌(公共发牌类 HEALING 池,不再私有随机)
        RandomCardHandler.giveCardTo(holder, RandomCardHandler.CardCategory.HEALING);

        // 2. 嘲讽 16 格内所有敌对目标(含 Boss)
        if (holder instanceof Player player) {
            Attempt.begin(player, "taunt").forTicks(TAUNT_DURATION_TICKS);
        }
        List<LivingEntity> nearby = RadiusTargets.find(holder.level(), LivingEntity.class, holder.position(),
                SignSkillUpgrade.PANDAMAN_TAUNT_RANGE.value(stack, (int) TAUNT_RANGE),
                // 嘲讽只影响生物。有主随从须按施法者所在队伍判断敌我。
                e -> TeamTargets.canTauntMob(holder, e));
        for (LivingEntity target : nearby) {
            if (!PlayerEffectProtection.apply(target, new MobEffectInstance(ModEffects.PANDAMAN_TAUNT,
                    TAUNT_DURATION_TICKS, 0, false, true))) continue;
            SignControls.applied(holder, target, SignControls.Kind.TAUNT);
            ModAttachments.setPandamanTauntSource(target, Optional.of(holder.getUUID()));
            if (target instanceof Mob mob) {
                mob.setTarget(holder);
            }
        }
    }

    // 主动技能 ActionBar 反馈
    @SubscribeEvent
    public static void onSignActiveTriggered(com.merlinkitsune.starengine.event.SignActiveTriggeredEvent event) {
        if (event.getSignStack().is(ModItems.PANDAMAN_SIGN.get())) {
            ChatNotices.send(event.getPlayer(), "msg.astral_dice.pandaman_active_used");
            event.setHandled();
        }
    }

    // 嘲讽自然结束时清除来源
    @SubscribeEvent
    public static void onPandamanTauntExpired(MobEffectEvent.Expired event) {
        if (event.getEntity().level().isClientSide()) return;
        MobEffectInstance effect = event.getEffectInstance();
        if (effect == null || effect.getEffect() == null) return;
        if (effect.getEffect().value() != ModEffects.PANDAMAN_TAUNT.get()) return;
        ModAttachments.setPandamanTauntSource(event.getEntity(), Optional.empty());
    }

    public static boolean isEquipped(Player player) {
        return isEquipped((LivingEntity) player);
    }

    public static boolean isEquipped(LivingEntity holder) {
        return SignEquipCheck.isEquipped(holder, ModItems.PANDAMAN_SIGN.get());
    }

    // 使用汉堡/巧克力蛋糕后触发被动
    public static void onHealingFoodUsed(Player player, boolean isHamburger) {
        onHealingFoodUsed((LivingEntity) player, isHamburger);
    }

    public static void onHealingFoodUsed(LivingEntity holder, boolean isHamburger) {
        if (holder == null || holder.level().isClientSide()) return;
        if (!isEquipped(holder)) return;

        // 使用汉堡:获得 2 点最大生命值上限(不超过 100,卸下清除)
        if (isHamburger) {
            addMaxHealthBonus(holder);
        }

        List<LivingEntity> nearby = RadiusTargets.find(holder.level(), LivingEntity.class, holder.position(), FRIENDLY_RANGE,
                e -> e.isAlive()
                        && com.merlinkitsune.astral_dice.target.PlayerLikeTargets.isPlayerLike(e)
                        && TeamTargets.isFriendly(holder, e));
        for (LivingEntity friendly : nearby) {
            FriendlyHealing.heal(holder, friendly, FRIENDLY_HEAL);
        }
    }

    // 吃汉堡累计最大生命加成
    private static void addMaxHealthBonus(LivingEntity holder) {
        int currentBonus = ModAttachments.getPandamanMaxHealthBonus(holder);
        if (holder.getMaxHealth() >= MAX_HEALTH_CAP) return;
        int currentMax = (int) Math.floor(holder.getMaxHealth());
        int room = (int) Math.floor(MAX_HEALTH_CAP) - currentMax;
        if (room <= 0) return;
        int gain = Math.min(MAX_HEALTH_PER_HAMBURGER, room);
        ModAttachments.setPandamanMaxHealthBonus(holder, currentBonus + gain);
        refreshMaxHealthBonus(holder);
    }

    // 刷新 MAX_HEALTH 瞬态修饰器:数值为当前累计加成,0 时移除
    public static void refreshMaxHealthBonus(Player player) {
        refreshMaxHealthBonus((LivingEntity) player);
    }

    public static void refreshMaxHealthBonus(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        AttributeInstance attr = holder.getAttribute(Attributes.MAX_HEALTH);
        if (attr == null) return;
        float oldMax = holder.getMaxHealth();
        int bonus = isEquipped(holder) ? ModAttachments.getPandamanMaxHealthBonus(holder) : 0;
        Identifier id = Identifier.fromNamespaceAndPath(
                AstralDiceMod.MODID, MAX_HEALTH_MODIFIER_KEY);
        AttributeModifier existing = attr.getModifier(id);
        if (bonus <= 0) {
            if (existing != null) attr.removeModifier(id);
        } else if (existing == null || existing.amount() != bonus) {
            attr.removeModifier(id);
            attr.addTransientModifier(new AttributeModifier(id, bonus,
                    AttributeModifier.Operation.ADD_VALUE));
        }
        if (holder.isAlive() && holder.getMaxHealth() < oldMax && holder.getHealth() > holder.getMaxHealth()) {
            holder.setHealth(holder.getMaxHealth());
        }
    }

    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        if (owner == null || owner.level().isClientSide()) return false;
        ItemStack stack = SignEquipCheck.findActiveSign(owner, this);
        if (stack.isEmpty()) return false;
        activateSkill(owner, stack);
        return SignEntitySkills.ok("pandaman", owner, 0);
    }
}
