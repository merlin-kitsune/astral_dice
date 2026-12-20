package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ProtectionFeedback;
import com.merlinkitsune.astral_dice.item.ChargeManager;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import top.theillusivec4.curios.api.CuriosApi;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 安全气囊筹码:
 * <ul>
 *   <li><b>保命</b>:受到致命伤害时,消耗 6 点充能使本次伤害无效(冷却 1:00);
 *       触发判定与结算由 {@code ChipDamageHandler} 在最终伤害阶段执行,本类负责条件判定、扣除充能、开启冷却和恢复生命值;</li>
 *   <li><b>受击充能</b>(2026-10-15 用户裁决追加能力):**受到伤害时充能 +1**(冷却 15 秒)。
 *       与保命冷却**完全独立**(两个附件键各记各的),故保命不可用时受击照样攒充能。</li>
 * </ul>
 */
@EventBusSubscriber(modid = AstralDiceMod.MODID)
public class AirbagChipItem extends BaseChipItem {
    /** 每次触发消耗的充能层数 */
    public static final int CHARGE_COST = 6;
    /** 触发冷却(1:00) */
    public static final int COOLDOWN_TICKS = 20 * 60;
    /** 受击充能:每次受到伤害获得的充能层数 */
    public static final int HIT_CHARGE_GAIN = 1;
    /** 受击充能冷却(15 秒;与保命冷却 {@link #COOLDOWN_TICKS} 各自独立,互不干扰) */
    public static final int HIT_CHARGE_COOLDOWN_TICKS = 20 * 15;

    public AirbagChipItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity player) {
        if (!CurioSlotUtil.hasDiceEquipped(player)) return false;
        if (player == null) return false;
        var curios = CuriosApi.getCuriosInventory(player);
        return curios.isPresent()
                && curios.get().findFirstCurio(s -> s.is(ModItems.AIRBAG_CHIP.get())).isPresent();
    }

    /** 是否处于触发冷却中 */
    public static boolean isOnCooldown(Player player) {
        if (player == null) return false;
        return player.level().getGameTime() < ModAttachments.getAirbagCooldownEnd(player);
    }

    /** 抵消致命伤时消耗充能、开启冷却，并将生命值补至 20 或生命上限。 */
    public static boolean tryNegateFatal(Player player) {
        if (player == null || player.level().isClientSide()) return false;
        if (!isEquipped(player)) return false;
        if (isOnCooldown(player)) return false;
        if (ChargeManager.getStacks(player) < CHARGE_COST) return false;

        ChargeManager.consume(player, CHARGE_COST);
        ModAttachments.setAirbagCooldownEnd(player, player.level().getGameTime() + COOLDOWN_TICKS);
        float recoveryHealth = Math.min(20.0F, player.getMaxHealth());
        if (player.getHealth() < recoveryHealth) {
            player.setHealth(recoveryHealth);
        }
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
            ActionBars.notice(sp, "hud.astral_dice.airbag_trigger", CHARGE_COST);
        }
        ProtectionFeedback.play(player, ParticleTypes.POOF);
        return true;
    }

    /**
     * 受击充能(2026-10-15 用户裁决追加能力):**受到伤害时充能 +1**,冷却 15 秒。
     *
     * <p>挂点 = {@code LivingDamageEvent.Pre}(伤害已确认、尚未扣血;任意伤害来源都算,含环境伤害与
     * 自伤 —— 文案即「受到伤害时」,刻意不做敌对/来源收紧),与保命无效化的 {@code ChipDamageHandler}
     * (同事件 @LOWEST)**互不干扰**:本方法只读事件、不改写伤害,冷却也记在独立附件
     * {@code airbag_hit_charge_cooldown_end} 上。
     * <p>⚠️ 若这一击随后被气囊自己无效化(消耗 6 充能),本次 +1 照常发放 —— 两条能力各自结算,
     * 净变化为 -5 充能 + 两个冷却各自起算。
     */
    @SubscribeEvent
    public static void onIncomingDamage(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        if (event.getNewDamage() <= 0.0F) return;
        if (!isEquipped(player)) return;
        long now = player.level().getGameTime();
        if (now < ModAttachments.getAirbagHitChargeCooldownEnd(player)) return;
        ModAttachments.setAirbagHitChargeCooldownEnd(player, now + HIT_CHARGE_COOLDOWN_TICKS);
        ChargeManager.addStacks(player, HIT_CHARGE_GAIN);
    }
}
