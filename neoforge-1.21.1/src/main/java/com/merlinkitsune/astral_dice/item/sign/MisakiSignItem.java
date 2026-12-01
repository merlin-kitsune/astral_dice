package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.starengine.component.GameplayConstants;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.concurrent.ThreadLocalRandom;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;

public class MisakiSignItem extends BaseSignItem implements SignStackCounters {
    public MisakiSignItem(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResultHolder<ItemStack> handleUse(Level level, Player player, ItemStack stack) {
        if (!level.isClientSide) {
            // 主动技能:获得"爆发"效果 2:00(visible=true 使效果图标在 HUD 正常显示)
            PlayerEffectProtection.apply(player, new MobEffectInstance(ModEffects.MISAKI_BURST, 2400, 0, false, true, true));

            // 若被动层数已达 3 层:减少 2 层,并向物品栏增加一张"名刀嘎呜切"
            int stacks = stack.getOrDefault(ModDataComponents.MISAKI_SIGN_STACKS.get(), 0);
            if (stacks >= 3) {
                stack.set(ModDataComponents.MISAKI_SIGN_STACKS.get(), stacks - 2);
                ItemStack meito = new ItemStack(ModItems.ATTACK_CARD_MEITO.get());
                VitaminPillChipItem.giveCard(player, meito);
            }
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        // 清除剑气层数
        stack.set(ModDataComponents.MISAKI_SIGN_STACKS.get(), 0);
    }

    // 第二批「三态化」:主动施加 "爆发" 2:00 ⇒ 进入锁定(生效中)态;锁定结束才起主动技能冷却
    @Override
    protected boolean startActiveLockOnUse(Player player, long now) {
        net.minecraft.world.effect.MobEffectInstance instance = player.getEffect(ModEffects.MISAKI_BURST);
        if (instance == null) return false;
        beginActiveLock(player, "astral_dice:misaki_sign", now + instance.getDuration());
        return true;
    }

    // 门控效果实例仍在:效果被外力提前移除时锁定提前结束(硬上界不延长)
    @Override
    protected boolean isGateEffectActive(Player player) {
        return player.hasEffect(ModEffects.MISAKI_BURST);
    }

    // 装备护法立牌时,"名刀嘎呜切"费用降低为 3 点
    public static int getMeitoCost(Player player) {
        return hasMisakiEquipped(player) ? 3 : AppliedStone.cost(player, "meito");
    }

    // 名刀费用考虑护法立牌后的实际费用
    /**
     * G6(2026-11-08)：非玩家宿主的费用口径。护法立牌的折扣只对玩家生效，注册生物按基础费用结算
     * （`CardRegistry.cost(type, null)` 在 2026-11-08 空指针修复后已对空玩家安全）。
     */
    public static int effectiveCost(net.minecraft.world.entity.LivingEntity holder, String type) {
        return effectiveCost(holder instanceof Player p ? p : null, type);
    }

    public static int effectiveCost(Player player, String type) {
        if ("meito".equals(type)) {
            return getMeitoCost(player);
        }
        return AppliedStone.cost(player, type);
    }

    public static boolean hasMisakiEquipped(Player player) {
        if (player == null) return false;   // 无玩家上下文 ⇒ 不享受立牌折扣(防 Curios 侧 NPE)
        var curios = CuriosApi.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(s -> s.is(ModItems.MISAKI_SIGN.get())).isPresent();
    }
    // 2026-11-09（A）：类玩家宿主的主动 —— 爆发 2400t；层数 ≥3 时扣层并补一张「名刀嘎呜切」。
    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        if (owner.level().isClientSide()) {
            return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("misaki", owner, "client_side");
        }
        owner.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                com.merlinkitsune.astral_dice.effect.ModEffects.MISAKI_BURST, 2400, 0, false, true, true));
        com.merlinkitsune.astral_dice.item.CurioSlotUtil.mutateFirstCurioMatching(owner,
                s -> s.is(com.merlinkitsune.astral_dice.item.ModItems.MISAKI_SIGN.get()), live -> {
                    int stacks = live.getOrDefault(
                            com.merlinkitsune.astral_dice.component.ModDataComponents.MISAKI_SIGN_STACKS.get(), 0);
                    if (stacks >= 3) {
                        live.set(com.merlinkitsune.astral_dice.component.ModDataComponents.MISAKI_SIGN_STACKS.get(), stacks - 2);
                        com.merlinkitsune.astral_dice.target.PlayerLikeTargets.giveItem(owner,
                                new net.minecraft.world.item.ItemStack(
                                        com.merlinkitsune.astral_dice.item.ModItems.ATTACK_CARD_MEITO.get()));
                    }
                });
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.ok("misaki", owner, 2400);
    }
}
