package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.party.TokenWallet;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import net.minecraft.world.entity.player.Player;
import com.merlinkitsune.starengine.item.CuriosCompat;
import com.merlinkitsune.astral_dice.item.chip.BankCardChipItem;
import com.merlinkitsune.astral_dice.item.chip.BankCardUnlimitedChipItem;
import com.merlinkitsune.astral_dice.item.chip.StarCoinHammerChipItem;

/**
 * "星光"管理器(玩家级共享资源,与具体饰品解耦)。
 * 数据存储于玩家 attachment(PLAYER_STARLIGHT),本类统一提供获取/增加/设置与上限逻辑。
 *
 * <p>星光为固定点数(不随时间衰减,无计数器),只有增加与减少:
 * <ul>
 *   <li>装备星光类筹码/立牌时一次性发放,卸下时按账本扣回(见 {@link #grantStarlightOnEquip});</li>
 *   <li>兑换星币成功后,按当前佩戴的星光类饰品一次性补充(见 {@link #replenishOnExchange})。</li>
 * </ul>
 * 获取来源:经商立牌被动/赐福加成、手电筒筹码攻击加成、八面骰累计、看板娘立牌兑换等。
 */
public final class StarLightManager {
    private StarLightManager() {
    }

    /** 当前星光点数 */
    public static int get(net.minecraft.world.entity.LivingEntity player) {
        return ModAttachments.getStarlight(player);
    }

    /** 星光点数上限。 */
    public static int getCap() {
        return AstralGameplayConstants.STARLIGHT_CAP;
    }

    /** 「装备时获得 N 层星光」类筹码/立牌的发放闸门位(见 {@link #claimEquipGrant});每位一枚。 */
    public static final int GRANT_BIT_ATM = 1;
    public static final int GRANT_BIT_STAR_COIN_HAMMER = 1 << 1;
    public static final int GRANT_BIT_BANK_CARD_UNLIMITED = 1 << 2;
    public static final int GRANT_BIT_FEN_SIGN = 1 << 3;
    /** 银行卡-余额少(装备发放 4)/ 余额多(装备发放 7):这两个位只用于「卸除即扣除」记账(FEN_SIGN 位非星光发放)。 */
    public static final int GRANT_BIT_BANK_CARD_LOW = 1 << 4;
    public static final int GRANT_BIT_BANK_CARD_HIGH = 1 << 5;

    /**
     * 申领「本次装备会话」的一次性星光发放:未申领过则置位并返回 true,已申领过返回 false。
     * <p>⚠️ **为什么必须要有闸门**:Curios 只持久化 {@code stacks}、**不持久化 {@code previousStacks}**
     * ⇒ 登录 / 重生 / 切维度后首 tick 的 {@code prevStack} 恒为空栈,而槽里有物品 ⇒
     * {@code !ItemStack.matches(stack, prevStack)} 成立,Curios 把这次"差异"当作一次装备变化并
     * **重放 {@code onEquip}**。所以"空槽守卫"({@code prevStack.isEmpty()})根本挡不住重放
     * (重放时它恰好就是空栈);只有玩家级、持久化的闸门能把"真的新装上"与"登录重放"区分开。
     * <p>装备时申领、卸下时由 {@link #releaseEquipGrant} 释放 ⇒ 再次装备可以再发。
     */
    public static boolean claimEquipGrant(Player player, int bit) {
        return claimEquipGrant((net.minecraft.world.entity.LivingEntity) player, bit);
    }

    public static boolean claimEquipGrant(net.minecraft.world.entity.LivingEntity player, int bit) {
        int flags = ModAttachments.getStarlightEquipGrantFlags(player);
        if ((flags & bit) != 0) return false;
        ModAttachments.setStarlightEquipGrantFlags(player, flags | bit);
        return true;
    }

    /** 卸下筹码/立牌时释放闸门位(与 {@link #claimEquipGrant} 配对)。 */
    public static void releaseEquipGrant(Player player, int bit) {
        releaseEquipGrant((net.minecraft.world.entity.LivingEntity) player, bit);
    }

    public static void releaseEquipGrant(net.minecraft.world.entity.LivingEntity player, int bit) {
        int flags = ModAttachments.getStarlightEquipGrantFlags(player);
        if ((flags & bit) != 0) {
            ModAttachments.setStarlightEquipGrantFlags(player, flags & ~bit);
        }
    }

    /** 账本每位占 4 bit(名义值最大 7,4 bit 足够)。 */
    private static final int GRANT_AMOUNT_BITS = 4;

    private static int grantAmountShift(int bit) {
        return Integer.numberOfTrailingZeros(bit) * GRANT_AMOUNT_BITS;
    }

    /** 读出某位「本次装备**实际**获得的星光量」(0 = 无待扣回的额度)。 */
    public static int grantedStarlight(Player player, int bit) {
        return (ModAttachments.getStarlightEquipGrantAmounts(player) >>> grantAmountShift(bit)) & 0xF;
    }

    private static void setGrantedStarlight(Player player, int bit, int amount) {
        int shift = grantAmountShift(bit);
        int clamped = Math.max(0, Math.min(0xF, amount));
        int packed = ModAttachments.getStarlightEquipGrantAmounts(player);
        packed = (packed & ~(0xF << shift)) | (clamped << shift);
        ModAttachments.setStarlightEquipGrantAmounts(player, packed);
    }

    /** 上限降低时优先扣减装备账本，避免卸下筹码时再次扣除。 */
    public static void trimEquipGrantsForCap(Player player, int overflow) {
        int packed = ModAttachments.getStarlightEquipGrantAmounts(player);
        int updated = packed;
        for (int shift = 0; shift < Integer.SIZE && overflow > 0; shift += GRANT_AMOUNT_BITS) {
            int grant = (packed >>> shift) & 0xF;
            int truncated = Math.min(grant, overflow);
            updated = (updated & ~(0xF << shift)) | ((grant - truncated) << shift);
            overflow -= truncated;
        }
        if (updated != packed) ModAttachments.setStarlightEquipGrantAmounts(player, updated);
    }

    /**
     * 「装备时获得 N 层星光」类筹码的**统一发放入口**:申领装备会话闸门 → 增加 → 把**实际**抬升量记账。
     * <p>已申领过(重复 {@code onEquip} / 登录重放)时**既不发放、也不覆盖账本** ⇒ 与卸除时的扣回严格一一对应。
     * @return 本次实际获得的星光量(上限已满时为 0)
     */
    public static int grantStarlightOnEquip(Player player, int bit, int nominal) {
        if (!claimEquipGrant(player, bit)) {
            TokenWallet.equipment(player, bit, 0); // 登录重放及旧存档不补发
            return 0;
        }
        int before = get(player);
        adjust(player, nominal);
        int granted = get(player) - before;
        setGrantedStarlight(player, bit, granted);
        TokenWallet.equipment(player, bit, granted);
        return granted;
    }

    /**
     * 卸除时的**严格扣除**(「卸除即扣除」全筹码底线):按账本把本次装备实际获得的星光扣回,并释放闸门。
     * <p>⚠️ **必须按账本扣、不能按名义值扣**:星光已到上限时装备一点没涨,照名义值扣就是扣玩家自己攒的星光。
     * <p>⚠️ **直接写附件、不走 {@link #set}**:扣回发生在 Curios 的卸下回调里,此刻槽位状态未必已更新,
     * 直接写附件可以保证扣回量与本类其它写入路径不互相干扰。
     */
    public static void revokeStarlightOnUnequip(Player player, int bit) {
        int current = get(player);
        int granted = grantedStarlight(player, bit);
        setGrantedStarlight(player, bit, 0);
        releaseEquipGrant(player, bit);
        if (granted <= 0) return;
        ModAttachments.setStarlight(player, Math.max(0, current - granted));
    }

    public static void set(net.minecraft.world.entity.LivingEntity player, int value) {
        // 星光只受 0..上限 约束
        ModAttachments.setStarlight(player, Math.max(0, Math.min(value, getCap())));
    }

    // 增加星光(自动限制在上限内),返回增加后的值
    public static int add(net.minecraft.world.entity.LivingEntity player, int amount) {
        int before = get(player);
        int next = adjust(player, amount);
        TokenWallet.starlight(player, player instanceof Player ? amount : next - before);
        return next;
    }

    private static int adjust(net.minecraft.world.entity.LivingEntity player, int amount) {
        int next = (int) Math.min((long) get(player) + amount, getCap());
        set(player, next);
        return next;
    }

    // 消耗星光(不可为负),返回实际消耗的量
    public static int spend(Player player, int amount) {
        return spend((net.minecraft.world.entity.LivingEntity) player, amount);
    }

    public static int spend(net.minecraft.world.entity.LivingEntity player, int amount) {
        int current = get(player);
        int spent = Math.min(current, amount);
        set(player, current - spent);
        return spent;
    }

    /**
     * 兑换星币成功后的**补充**:按当前佩戴的星光类饰品把星光一次性加回。
     * <p>补充只在兑换真正扣到星光时调用(见 {@code ResourceConversion#starlightToStarCoins}),
     * 仅回补星光，不触发 Token 收入：不申领发放闸门、不写装备账本、不触发卸下扣回。
     * @return 补充后的星光值(与 {@link #add} 口径一致)
     */
    public static int replenishOnExchange(Player player) {
        return replenishOnExchange((net.minecraft.world.entity.LivingEntity) player);
    }

    private static boolean refillAllowed(net.minecraft.world.entity.LivingEntity actor, net.minecraft.world.item.ItemStack stack) {
        return actor instanceof Player || !com.merlinkitsune.astral_dice.shop.ChipResearch.locked(actor, stack);
    }

    public static int replenishOnExchange(net.minecraft.world.entity.LivingEntity player) {
        return adjust(player, exchangeRefill(player));
    }

    /** Perform accessory and addon queries before the first debit of a pooled exchange. */
    public static int exchangeRefill(net.minecraft.world.entity.LivingEntity player) {
        if (!(player instanceof Player) && (!CurioSlotUtil.hasDiceEquipped(player)
                || !com.merlinkitsune.astral_dice.target.PlayerLikeTargets.supports(player,
                    com.merlinkitsune.astral_dice.target.PlayerLikeTargets.Capability.CHIPS))) return 0;
        int total = 0;
        var curios = CuriosCompat.getCuriosInventory(player);
        if (curios.isPresent()) {
            var inventory = curios.get();
            if (inventory.findFirstCurio(s -> s.is(ModItems.BANK_CARD_LOW.get()) && refillAllowed(player, s)).isPresent()) {
                total += BankCardChipItem.STARLIGHT_LOW;
            }
            if (inventory.findFirstCurio(s -> s.is(ModItems.BANK_CARD_HIGH.get()) && refillAllowed(player, s)).isPresent()) {
                total += BankCardChipItem.STARLIGHT_HIGH;
            }
            if (inventory.findFirstCurio(s -> s.is(ModItems.BANK_CARD_UNLIMITED.get()) && refillAllowed(player, s)).isPresent()) {
                total += BankCardUnlimitedChipItem.STARLIGHT_ON_EQUIP;
            }
            if (inventory.findFirstCurio(s -> s.is(ModItems.STAR_COIN_HAMMER.get()) && refillAllowed(player, s)).isPresent()) {
                total += StarCoinHammerChipItem.STARLIGHT_ON_EQUIP;
            }
        }
        return total;
    }
}
