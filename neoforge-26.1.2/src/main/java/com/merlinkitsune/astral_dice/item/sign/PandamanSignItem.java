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
        if (!(slotContext.entity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        refreshMaxHealthBonus(player);
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        ModAttachments.setPandamanMaxHealthBonus(player, 0);
        refreshMaxHealthBonus(player);
    }

    @Override
    protected InteractionResult handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        // 1. 获得随机治疗类效果牌(公共发牌类 HEALING 池,不再私有随机)
        RandomCardHandler.giveCardTo(player, RandomCardHandler.CardCategory.HEALING);

        // 2. 嘲讽 16 格内所有敌对目标(含 Boss)
        Attempt.begin(player, "taunt").forTicks(TAUNT_DURATION_TICKS);
        List<LivingEntity> nearby = RadiusTargets.find(player.level(), LivingEntity.class, player.position(),
                SignSkillUpgrade.PANDAMAN_TAUNT_RANGE.value(stack, (int) TAUNT_RANGE),
                // 嘲讽只影响生物。有主随从须按施法者所在队伍判断敌我。
                e -> TeamTargets.canTauntMob(player, e));
        for (LivingEntity target : nearby) {
            if (!PlayerEffectProtection.apply(target, new MobEffectInstance(ModEffects.PANDAMAN_TAUNT,
                    TAUNT_DURATION_TICKS, 0, false, true))) continue;
            SignControls.applied(player, target, SignControls.Kind.TAUNT);
            ModAttachments.setPandamanTauntSource(target, Optional.of(player.getUUID()));
            if (target instanceof Mob mob) {
                mob.setTarget(player);
            }
        }
        return InteractionResult.SUCCESS;
    }

    // 主动技能 ActionBar 反馈
    @SubscribeEvent
    public static void onSignActiveTriggered(com.merlinkitsune.starengine.event.SignActiveTriggeredEvent event) {
        if (event.getSignStack().is(ModItems.PANDAMAN_SIGN.get())) {
            sendSignActionBar(event.getPlayer(), "msg.astral_dice.pandaman_active_used");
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
        return SignEquipCheck.isEquipped(player, ModItems.PANDAMAN_SIGN.get());
    }

    // 使用汉堡/巧克力蛋糕后触发被动
    public static void onHealingFoodUsed(Player player, boolean isHamburger) {
        if (player == null || player.level().isClientSide()) return;
        if (!isEquipped(player)) return;

        // 使用汉堡:获得 2 点最大生命值上限(不超过 100,卸下清除)
        if (isHamburger) {
            addMaxHealthBonus(player);
        }

        List<Player> nearby = RadiusTargets.find(player.level(), Player.class, player.position(), FRIENDLY_RANGE,
                p -> p.isAlive() && isFriendly(player, p));
        for (Player friendly : nearby) {
            FriendlyHealing.heal(player, friendly, FRIENDLY_HEAL);
        }
    }

    /** 服务器只对本人和同队玩家结算友方效果。 */
    private static boolean isFriendly(Player self, Player other) {
        return !other.isSpectator() && PartyRelations.isSameTeam(self, other);
    }

    // 吃汉堡累计最大生命加成
    private static void addMaxHealthBonus(Player player) {
        int currentBonus = ModAttachments.getPandamanMaxHealthBonus(player);
        if (player.getMaxHealth() >= MAX_HEALTH_CAP) return;
        int currentMax = (int) Math.floor(player.getMaxHealth());
        int room = (int) Math.floor(MAX_HEALTH_CAP) - currentMax;
        if (room <= 0) return;
        int gain = Math.min(MAX_HEALTH_PER_HAMBURGER, room);
        ModAttachments.setPandamanMaxHealthBonus(player, currentBonus + gain);
        refreshMaxHealthBonus(player);
    }

    // 刷新 MAX_HEALTH 瞬态修饰器:数值为当前累计加成,0 时移除
    public static void refreshMaxHealthBonus(Player player) {
        if (player == null || player.level().isClientSide()) return;
        AttributeInstance attr = player.getAttribute(Attributes.MAX_HEALTH);
        if (attr == null) return;
        int bonus = isEquipped(player) ? ModAttachments.getPandamanMaxHealthBonus(player) : 0;
        Identifier id = Identifier.fromNamespaceAndPath(
                AstralDiceMod.MODID, MAX_HEALTH_MODIFIER_KEY);
        AttributeModifier existing = attr.getModifier(id);
        if (bonus <= 0) {
            if (existing != null) attr.removeModifier(id);
            return;
        }
        if (existing == null || existing.amount() != bonus) {
            attr.removeModifier(id);
            attr.addTransientModifier(new AttributeModifier(id, bonus,
                    AttributeModifier.Operation.ADD_VALUE));
        }
    }

    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("pandaman", owner, "needs_player_card_channel");
    }
}
