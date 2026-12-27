package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.item.CompanionEquipment;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.astral_dice.item.MaidHealing;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import com.merlinkitsune.astral_dice.item.sign.Outsourcing;
import net.minecraft.server.level.ServerPlayer;
import com.merlinkitsune.astral_dice.effect.DorothyWarmthEffect;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.sign.AlanaSignItem;
import com.merlinkitsune.astral_dice.item.sign.DorothySignItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;

/**
 * 立牌通用事件。
 *
 * <ul>
 *   <li>铁处女：免疫一切伤害与负面效果。</li>
 *   <li>多萝西：每次有效治疗叠 1 层【温暖】；瞬间治疗 / 生命恢复按效果等级计算。</li>
 *   <li>修女：骰神赐福结束时移除被动加成。</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "astral_dice")
public final class NewSignEvents {
    @SubscribeEvent
    public static void onExternalEquipmentTick(net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent event) {
        CompanionEquipment.tick(event.getEntity());
    }

    @SubscribeEvent
    public static void onMaidLoaded(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof LivingEntity target
                && !(target instanceof Player)) {
            CurioSlotUtil.restoredChips(target);
            MaidHealing.resume(target);
            CompanionEvents.resume(target);
            com.merlinkitsune.astral_dice.item.sign.ActorSigns.resume(target);
            com.merlinkitsune.astral_dice.item.card.ActorCards.resume(target);
        }
    }

    public static boolean hasDamageImmunity(Player player) {
        return hasDamageImmunity((LivingEntity) player);
    }

    public static boolean hasDamageImmunity(LivingEntity player) {
        return player.hasEffect(ModEffects.ALANA_IRON_MAIDEN.get())
                && (player instanceof Player ? CurioSlotUtil.hasDiceEquipped(player)
                    : SignEquipCheck.isEquipped(player, ModItems.ALANA_SIGN.get()));
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingHurtEvent event) {
        LivingEntity player = event.getEntity();
        if (player.level().isClientSide()) return;
        if (hasDamageImmunity(player)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        // 路障 / 强化拒止不吃任何药水
        if (event.getEntity() instanceof com.merlinkitsune.astral_dice.entity.BarricadeEntity
                || event.getEntity() instanceof com.merlinkitsune.astral_dice.entity.RepulsionEntity) {
            event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
            return;
        }
        LivingEntity player = event.getEntity();
        if (player.level().isClientSide()) return;
        if (!hasDamageImmunity(player)) return;
        // 青之诅咒由玩家**自己装备**的筹码施加,不属于「外来负面效果」
        // ⇒ 铁处女的 HARMFUL 免疫不得拦它(否则 addEffect 返回 false、效果直接消失)。
        if (event.getEffectInstance().getEffect() == ModEffects.BLUE_CURSE.get()) return;
        if (event.getEffectInstance().getEffect().getCategory()
                == net.minecraft.world.effect.MobEffectCategory.HARMFUL) {
            event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingHeal(LivingHealEvent event) {
        LivingEntity player = event.getEntity();
        if (player == null || player.level().isClientSide()) return;
        if (!player.isAlive()) return;
        if (event.isCanceled()) return;
        // 过疗 / 空治疗不算有效治疗：满血或治疗量 <= 0 时 heal() 不会改变生命值
        if (event.getAmount() <= 0.0F) return;
        if (player.getHealth() >= player.getMaxHealth()) return;
        if (!DorothySignItem.isEquippedForWarmth(player)) return;

        // 有标注来源（瞬间治疗 / 生命恢复）取其效果等级，其余治疗（自然恢复 / 其他 heal 调用）每次 1 层
        DorothyWarmthHealContext.Source source = DorothyWarmthHealContext.current();
        grantWarmth(player, source == null ? 1 : source.level());
    }

    private static void grantWarmth(LivingEntity player, int stacks) {
        int current = DorothySignItem.warmthStacks(player);
        int next = Math.min(DorothyWarmthEffect.MAX_STACKS, current + Math.max(1, stacks));
        if (next <= current) return;
        player.addEffect(new MobEffectInstance(ModEffects.DOROTHY_WARMTH.get(), -1,
                next - 1, false, false, true));
        DorothySignItem.refreshWarmthModifier(player);
    }

    @SubscribeEvent
    public static void onEffectRemoved(MobEffectEvent.Remove event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        if (event.getEffectInstance() != null
                && event.getEffectInstance().getEffect().equals(ModEffects.DICE_BLESSING.get())) {
            AlanaSignItem.clearBonus(player);
        }
    }

    @SubscribeEvent
    public static void onEffectExpired(MobEffectEvent.Expired event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (event.getEffectInstance() != null
                && event.getEffectInstance().getEffect().equals(ModEffects.DICE_BLESSING.get())) {
            AlanaSignItem.clearBonus(player);
        }
    }

    @SubscribeEvent
    public static void onMealStart(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Outsourcing.cancelEating(player);
        var stack = event.getItem();
        if (stack.getItem().getFoodProperties(stack, player) != null) Outsourcing.startEating(player, stack);
    }

    @SubscribeEvent
    public static void onMealStop(LivingEntityUseItemEvent.Stop event) {
        if (event.getEntity() instanceof ServerPlayer player) Outsourcing.cancelEating(player);
    }

    @SubscribeEvent
    public static void onMealFinish(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer player) Outsourcing.finishEating(player, event.getItem());
    }
}
