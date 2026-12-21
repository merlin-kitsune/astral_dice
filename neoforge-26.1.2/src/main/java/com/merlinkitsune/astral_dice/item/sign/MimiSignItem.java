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
    public void onEquip(top.theillusivec4.curios.api.SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        super.onEquip(slotContext, prevStack, stack);
        net.minecraft.world.entity.LivingEntity holder = slotContext.entity();
        if (holder != null && !holder.level().isClientSide() && !(holder instanceof Player)
                && "stand".equals(slotContext.identifier()) && !slotContext.cosmetic()) {
            DiceCurioItem.refreshChipSlotCountForEntity(holder);
        }
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        ModAttachments.setMimiReturnedCardCount(player, 0);
        DiceCurioItem.onMimiUnequipped(player, stack);
    }

    @Override
    public void clearEntitySignData(net.minecraft.world.entity.LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        if (holder == null) return;
        ModAttachments.setMimiReturnedCardCount(holder, 0);
        DiceCurioItem.onMimiUnequipped(holder, stack);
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
        return isEquipped((net.minecraft.world.entity.LivingEntity) player);
    }

    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity holder) {
        return SignEquipCheck.isEquipped(holder, ModItems.MIMI_SIGN.get());
    }

    // 被动:每获得一张战斗牌时调用(合成或主动返还;与维生素药丸相同触发机制,不包含拾取/奖励/复制)
    public static void onBattleCardGained(Player player) {
        onBattleCardGained((net.minecraft.world.entity.LivingEntity) player);
    }

    public static void onBattleCardGained(net.minecraft.world.entity.LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        if (!isEquipped(holder)) return;
        giveStarCoin(holder, 1);
    }

    /** 返还战斗牌达到阈值时发放一张兑换券，超出阈值的进度保留。 */
    public static void onBattleCardsReturned(Player player, int returned) {
        onBattleCardsReturned((net.minecraft.world.entity.LivingEntity) player, returned);
    }

    public static void onBattleCardsReturned(net.minecraft.world.entity.LivingEntity holder, int returned) {
        if (holder == null || holder.level().isClientSide()) return;
        if (returned <= 0) return;
        if (!isEquipped(holder)) return;
        int counter = ModAttachments.getMimiReturnedCardCount(holder) + returned;
        int threshold = SignSkillUpgrade.MIMI_RETURN_COUNT.value(holder, RETURNED_CARD_THRESHOLD);
        if (counter < threshold) {
            ModAttachments.setMimiReturnedCardCount(holder, counter);
            return;
        }
        if (holder instanceof Player player) {
            ModAttachments.setMimiReturnedCardCount(player, counter - threshold);
            ChipShopService.grantVouchers(player, 1);
            Adv.step(player, "h33", "voucher");
            return;
        }
        net.minecraft.server.level.ServerPlayer owner = com.merlinkitsune.astral_dice.apiimpl.ActorAuthority.owner(holder);
        if (owner == null) {
            ModAttachments.setMimiReturnedCardCount(holder, counter);
            return;
        }
        ModAttachments.setMimiReturnedCardCount(holder, counter - threshold);
        ChipShopService.grantVouchers(owner, 1);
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

    private static int recycleAllCards(net.minecraft.world.entity.LivingEntity holder) {
        if (holder instanceof Player player) return recycleAllCards(player);
        int count = 0;
        ItemStack main = holder.getMainHandItem();
        if (!main.isEmpty() && (ModItems.isCardItem(main) || CardRegistry.itemToType(main) != null)) {
            count += main.getCount();
            holder.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
        ItemStack off = holder.getOffhandItem();
        if (!off.isEmpty() && (ModItems.isCardItem(off) || CardRegistry.itemToType(off) != null)) {
            count += off.getCount();
            holder.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, ItemStack.EMPTY);
        }
        var handler = com.merlinkitsune.astral_dice.target.PlayerLikeTargets.find(holder);
        if (handler == null) return count;
        int bagCount = 0;
        java.util.Set<ItemStack> seen = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        seen.add(main);
        seen.add(off);
        seen.add(holder.getMainHandItem());
        seen.add(holder.getOffhandItem());
        for (ItemStack stack : handler.inventory(holder)) {
            if (stack == null || stack.isEmpty() || !seen.add(stack)) continue;
            if (ModItems.isCardItem(stack) || CardRegistry.itemToType(stack) != null) {
                int n = stack.getCount();
                stack.shrink(n);
                bagCount += n;
            }
        }
        if (bagCount > 0) com.merlinkitsune.astral_dice.apiimpl.ActorAuthority.changed(handler, holder);
        return count + bagCount;
    }

    private static void giveStarCoin(Player player) {
        giveStarCoin(player, 1);
    }

    private static void giveStarCoin(net.minecraft.world.entity.LivingEntity holder, int amount) {
        if (holder == null || amount <= 0) return;
        if (holder instanceof Player player) {
            ResourceConversion.giveStarCoins(player, amount);
            return;
        }
        net.minecraft.server.level.ServerPlayer owner = com.merlinkitsune.astral_dice.apiimpl.ActorAuthority.owner(holder);
        if (owner != null) {
            ResourceConversion.giveStarCoins(owner, amount);
        }
    }

    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        if (owner == null || owner.level().isClientSide() || !isEquipped(owner)) return false;
        int recycled = recycleAllCards(owner);
        int battleGained = 0;
        List<ItemStack> pool = new java.util.ArrayList<>(RandomCardHandler.getCardPool(RandomCardHandler.CardCategory.EFFECT));
        pool.addAll(CardRegistry.registeredItems());
        for (int i = 0; !pool.isEmpty() && i < recycled + 1; i++) {
            ItemStack returned = pool.get(ThreadLocalRandom.current().nextInt(pool.size())).copy();
            if (ExclusiveCardUtil.isExclusive(returned) && ExclusiveCardUtil.ownerOf(returned).isEmpty()) {
                ExclusiveCardUtil.setActorOwner(returned, owner);
            }
            if (CardRegistry.itemToType(returned) != null) battleGained++;
            if (!com.merlinkitsune.astral_dice.target.PlayerLikeTargets.giveCardFrom(owner, owner, returned)
                    && !returned.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(
                        owner.level(), owner.getX(), owner.getY(), owner.getZ(), returned);
            }
        }
        if (battleGained > 0 && isEquipped(owner)) {
            giveStarCoin(owner, battleGained);
        }
        onBattleCardsReturned(owner, battleGained);
        return true;
    }
}
