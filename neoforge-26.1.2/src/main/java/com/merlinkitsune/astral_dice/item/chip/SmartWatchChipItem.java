package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.starengine.api.combat.HostileTargets;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.RandomCardHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import top.theillusivec4.curios.api.CuriosApi;
import com.merlinkitsune.starengine.combat.PartyRelations;

/**
 * 智能手表筹码:物品栏中卡牌数量不足 {@link #CARD_THRESHOLD} 张时,
 * **每击杀 1 个敌对目标**获得一张随机卡牌
 * (战斗牌 + 效果牌;专属牌经 {@link RandomCardHandler} 强制排除)。
 *
 * <p>无冷却、无计数器:只要当前卡牌数仍低于阈值,每次敌对目标击杀都会补充一张;
 * 达到阈值后不再发放(继续击杀也不会囤积)。
 */
@EventBusSubscriber(modid = AstralDiceMod.MODID)
public class SmartWatchChipItem extends BaseChipItem {
    /** 物品栏卡牌数量低于该值时补充 */
    public static final int CARD_THRESHOLD = 6;

    public SmartWatchChipItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity player) {
        if (!CurioSlotUtil.hasDiceEquipped(player)) return false;
        if (player == null) return false;
        var curios = CuriosApi.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(s -> s.is(ModItems.SMART_WATCH_CHIP.get())).isPresent();
    }

    /** 玩家击杀敌对目标后:卡牌不足阈值时补充一张随机卡牌 */
    public static void onHostileKilled(Player killer) {
        if (killer == null || killer.level().isClientSide()) return;
        if (!isEquipped(killer)) return;
        if (countCards(killer) >= CARD_THRESHOLD) return;
        RandomCardHandler.giveCardTo(killer, RandomCardHandler.CardCategory.ALL);
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.isCanceled()) return;
        if (event.getEntity().level().isClientSide()) return;
        // 先取击杀者再判定敌对:视者 = 击杀者(全局敌对玩家规则)
        if (!(event.getSource().getEntity() instanceof Player killer)) return;
        if (!PartyRelations.isHostileTo(killer, event.getEntity())) return;
        if (!com.merlinkitsune.astral_dice.combat.DeathTriggerGuard.claim(event.getEntity(), "smart_watch")) return;
        onHostileKilled(killer);
    }

    // 统计物品栏(主背包)中本模组卡牌总数
    private static int countCards(Player player) {
        int count = 0;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (!stack.isEmpty() && ModItems.isCardItem(stack)) {
                count += stack.getCount();
            }
        }
        return count;
    }
}
