package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.RandomCardHandler;
import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.item.card.ExclusiveCardUtil;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import com.merlinkitsune.astral_dice.resource.ResourceConversion;
import com.merlinkitsune.astral_dice.shop.ChipShopService;
import com.merlinkitsune.starengine.economy.StarEngineEconomy;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

/**
 * 看板娘立牌(mimi)。
 *
 * <p>被动:
 * - 合成或返还卡牌时,每获得一张战斗牌,增加 1 星币;
 * - 装备时,筹码栏位 +1;
 * - 主动技能累计返还 50 张战斗牌时，获得 1 张筹码兑换券。每次施放最多获得 1 张，多余进度继续累计。
 *
 * <p>主动:将物品栏中所有卡牌回收(包括专属牌),并返还 N+1 张随机卡牌;
 * 返还的随机卡牌不会包含专属牌。
 */
@EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public class MimiSignItem extends BaseSignItem {

    public static final int RETURNED_CARD_THRESHOLD = 50;

    public MimiSignItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        ModAttachments.setMimiReturnedCardCount(player, 0);
        DiceCurioItem.onMimiUnequipped(player);
    }

    @Override
    protected InteractionResult handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        // 回收物品栏中所有卡牌(含专属牌),返还 N+1 张随机卡牌
        int recycled = recycleAllCards(player);
        int battleGained = 0;
        long walletBefore = StarEngineEconomy.getBalance(player);
        int coinsBefore = countCarriedStarCoins(player);
        // 商品补货按骰子栏注册表抽取战斗牌，效果牌沿用公共池。
        List<ItemStack> pool = new java.util.ArrayList<>(RandomCardHandler.getCardPool(RandomCardHandler.CardCategory.EFFECT));
        pool.addAll(CardRegistry.registeredItems());
        for (int i = 0; !pool.isEmpty() && i < recycled + 1; i++) {
            ItemStack returned = pool.get(ThreadLocalRandom.current().nextInt(pool.size())).copy();
            if (ExclusiveCardUtil.isExclusive(returned)) ExclusiveCardUtil.bindIfAbsent(returned, player);
            if (CardRegistry.itemToType(returned) != null) battleGained++;
            VitaminPillChipItem.giveCard(player, returned);
        }
        // 被动:返还的战斗牌每张 +1 星币
        if (battleGained > 0 && isEquipped(player)) {
            ResourceConversion.giveBattleCardReward(player, battleGained);
        }
        // 整批结算，每次施放最多发放 1 张兑换券。
        onBattleCardsReturned(player, battleGained);
        // 主动技能 ActionBar:新卡牌数(回收数+1)与被动触发的星币数
        long walletGained = StarEngineEconomy.getBalance(player) - walletBefore;
        int carriedGained = countCarriedStarCoins(player) - coinsBefore;
        sendSignActionBar(player, "msg.astral_dice.mimi_active", recycled + 1, walletGained + carriedGained);
        return InteractionResult.SUCCESS;
    }

    // 统计主物品栏和副手里的实物星币。
    private static int countCarriedStarCoins(Player player) {
        int count = 0;
        for (ItemStack s : player.getInventory().getNonEquipmentItems()) {
            if (s.is(ModItems.STAR_COIN.get())) {
                count += s.getCount();
            }
        }
        ItemStack offhand = player.getOffhandItem();
        if (offhand.is(ModItems.STAR_COIN.get())) {
            count += offhand.getCount();
        }
        return count;
    }


    // 主动技能 ActionBar 注册:自带提示已在 handleUse 内发送,仅阻止默认提示
    @SubscribeEvent
    public static void onSignActiveTriggered(com.merlinkitsune.starengine.event.SignActiveTriggeredEvent event) {
        if (event.getSignStack().is(ModItems.MIMI_SIGN.get())) {
            event.setHandled();
        }
    }

    public static boolean isEquipped(Player player) {
        // 总闸门(骰子装备和卸除调整):未佩戴骰子 ⇒ 本件功能一律不生效(数值保留)
        if (!CurioSlotUtil.hasDiceEquipped(player)) return false;
        if (player == null) return false;
        var curios = CuriosApi.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(s -> s.is(ModItems.MIMI_SIGN.get())).isPresent();
    }

    // 被动:每获得一张战斗牌时调用(合成或主动返还;与维生素药丸相同触发机制,不包含拾取/奖励/复制)
    public static void onBattleCardGained(Player player) {
        if (player == null || player.level().isClientSide()) return;
        if (!isEquipped(player)) return;
        giveStarCoin(player);
    }

    /** 返还战斗牌达到阈值时发放一张兑换券，超出阈值的进度保留。 */
    public static void onBattleCardsReturned(Player player, int returned) {
        if (player == null || player.level().isClientSide()) return;
        if (returned <= 0) return;
        if (!isEquipped(player)) return;
        int counter = ModAttachments.getMimiReturnedCardCount(player) + returned;
        int threshold = SignSkillUpgrade.MIMI_RETURN_COUNT.value(player, RETURNED_CARD_THRESHOLD);
        if (counter < threshold) {
            ModAttachments.setMimiReturnedCardCount(player, counter);
            return;
        }
        ModAttachments.setMimiReturnedCardCount(player, counter - threshold);
        ChipShopService.grantVouchers(player, 1);
        Adv.step(player, "h33", "voucher");
    }

    // 回收物品栏中所有卡牌(包括专属牌),返回回收数量
    private static int recycleAllCards(Player player) {
        int count = 0;
        for (int i = 0; i < player.getInventory().getNonEquipmentItems().size(); i++) {
            ItemStack stack = player.getInventory().getNonEquipmentItems().get(i);
            if (stack.isEmpty()) continue;
            if (ModItems.isCardItem(stack) || CardRegistry.itemToType(stack) != null) {
                count += stack.getCount();
                player.getInventory().setItem(i, ItemStack.EMPTY);
            }
        }
        return count;
    }

    private static void giveStarCoin(Player player) {
        ItemStack coin = new ItemStack(ModItems.STAR_COIN.get());
        ResourceConversion.giveItem(player, coin);
    }


    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("mimi", owner, "needs_player_inventory");
    }
}
