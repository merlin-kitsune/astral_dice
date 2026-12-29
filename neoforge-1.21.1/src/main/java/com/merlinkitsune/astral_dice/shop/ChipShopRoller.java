package com.merlinkitsune.astral_dice.shop;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.starengine.api.astral.AstralDiceApi;
import com.merlinkitsune.starengine.api.astral.shop.ChipShopRollSettings;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.RecurrenceChipItem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * 筹码候选抽取器（判据正本 = {@code docs/chip-shop-logic-plan.md} §2）。
 *
 * <p><b>算法</b>：先过滤未解锁、已持有和流派超限的筹码，再逐格（slot 0 → 1 → 2）独立掷品质档、
 * 在「本档仍有候选」的档位上按比例重分配概率，最后按 {@code 同流派权重 × 类别权重} 加权抽一枚；
 * 抽中的筹码**立即从池中移除**（三格天然去重）；池空即 {@code break}
 * （缺口只会出现在尾部：先缺第 3 格、再缺第 2 格）。
 *
 * <p><b>已拥有（R5/Q11）</b> = {@code chip} 饰品槽 ∪ 玩家物品栏 36 格（<b>不含副手</b>）。
 *
 * <p><b>本类不做任何落盘 / 不碰附件</b>：调用方（{@link ChipShopOpener#ensureOffers}、
 * {@link ChipShopMenu#handleRefresh}、购买成功分支）负责把结果写回 {@link ChipShopState} ——
 * 这也是守门 G19「重抽入口只有三处」的落地方式。
 *
 * <p><b>随机源</b> = {@link Player#getRandom()}（服务端玩家实例），不用静态 {@code Random}
 * ⇒ 同一玩家不同会话不共享流，且天然只在服务端调用（客户端不掷骰）。
 */
public final class ChipShopRoller {

    /** 筹码饰品栏 id（与 {@code BaseChipItem} 的 {@code canEquip} 口径一致） */
    private static final String CHIP_SLOT_ID = "chip";
    /** 玩家物品栏参与「已拥有」判定的格数：0..8 快捷栏 + 9..35 主物品栏 */
    private static final int INVENTORY_SLOTS = 36;

    private ChipShopRoller() {
    }

    /**
     * 掷一批候选（最多 {@link ChipShopCatalog#OFFER_COUNT} 枚，可能不足 —— 池不够时尾部留空）。
     *
     * @param player    服务端玩家（提供星阶、已拥有集合、已装备流派与随机源）
     * @param lastPick  上次购买筹码的类别；{@code null} ⇒ 无类别偏置（R10）
     */
    public static List<ChipShopCatalog.Entry> roll(net.minecraft.world.entity.LivingEntity player, @Nullable ChipShopCatalog.Category lastPick) {
        return roll(player, player.getRandom(), lastPick);
    }

    /** 可注入随机源的版本（测试 / 复算用；生产走 {@link #roll(Player, ChipShopCatalog.Category)}） */
    public static List<ChipShopCatalog.Entry> roll(net.minecraft.world.entity.LivingEntity player, RandomSource random,
                                                   @Nullable ChipShopCatalog.Category lastPick) {
        return fill(player, random, lastPick, List.of()).stream().flatMap(Optional::stream).toList();
    }

    static void repairLockedOffers(LivingEntity holder, ChipShopState state) {
        var retained = ChipSchoolRules.retainedOffers(state.offers(), ChipResearch.permissions(holder));
        if (retained.stream().allMatch(Optional::isPresent)) return;
        var page = fill(holder, holder.getRandom(), state.lastCategory().orElse(null), retained);
        List<String> ids = page.stream().map(offer -> offer.map(ChipShopCatalog.Entry::id).orElse("")).toList();
        if (!ids.equals(state.offers())) ChipShopState.store(holder, state.withOfferIds(ids, state.rolledDiceKey()));
    }

    private static List<Optional<ChipShopCatalog.Entry>> fill(LivingEntity holder, RandomSource random,
                                                              @Nullable ChipShopCatalog.Category lastPick,
                                                              List<Optional<ChipShopCatalog.Entry>> retained) {
        var equipped = equippedSchoolCounts(holder);
        ChipShopRollSettings settings = AstralDiceApi.chipShopRollSettings();
        var weights = settings.qualityByStar().get(starLevel(holder));
        return ChipSchoolRules.fillPage(availablePool(holder), retained, (pool, slot) -> {
            int tier = pickTier(pool, weights, random);
            return tier <= 0 ? null : pickWeighted(pool, tier, slot, lastPick, equipped, settings, random);
        });
    }

    /** 按注册顺序保留已解锁、未持有且不超出流派限制的筹码。 */
    public static List<ChipShopCatalog.Entry> availablePool(net.minecraft.world.entity.LivingEntity player) {
        Set<ChipShopCatalog.School> worn = CurioSlotUtil.equippedChipSchools(player);
        int permissions = ChipResearch.permissions(player);
        Set<Item> owned = unavailableChipItems(player);
        List<ChipShopCatalog.Entry> all = ChipShopCatalog.entries();
        List<ChipShopCatalog.Entry> pool = new ArrayList<>(all.size());
        for (ChipShopCatalog.Entry entry : all) {
            if (entry.item() == Items.AIR || AddonChipRegistry.isAdvancedLocked(permissions, entry.item())) {
                continue;
            }
            if (!owned.contains(entry.item())) {
                var candidate = ChipSchoolRules.permitted(entry, permissions);
                if (candidate != null && ChipSchoolRules.allows(worn, candidate.school())) pool.add(candidate);
            }
        }
        return pool;
    }

    /** 当前没有可购买的筹码时不开店。 */
    public static boolean ownsEverything(net.minecraft.world.entity.LivingEntity player) {
        return availablePool(player).isEmpty();
    }

    /**
     * 当前骰子签名 = {@code <物品 id>|<星阶>}（**仅诊断留痕**，不参与 {@link ChipShopState#needsReroll} 判定）。
     *
     * <p>用物品 id 而不只是星阶：同为 2★ 的「绿宝石骰子 → 黑曜石骰子」也能在日志 / 取证里区分。
     * 换骰子 / 换装备**不再触发免费重抽**（原「换骰或升星都必须重抽」的口径已作废）；
     * 真实铁砧升星改为在**取走成品**时授予 1 次刷新。未装备骰子时返回 {@code "none"}。
     */
    public static String diceKey(net.minecraft.world.entity.LivingEntity player) {
        if (player == null) return "none";
        var curios = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(player);
        if (curios.isEmpty()) return "none";
        var dice = curios.get().findFirstCurio(
                com.merlinkitsune.astral_dice.item.dice.DiceCurioItem::isDiceItem);
        if (dice.isEmpty()) return "none";
        net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(
                dice.get().stack().getItem());
        return (id == null ? "unknown" : id.toString()) + "|" + starLevel(player);
    }

    /** 骰子星阶（复用卡牌商店口径：下界之星骰恒 3，否则 clamp 0..3） */
    public static int starLevel(net.minecraft.world.entity.LivingEntity player) {
        return Math.max(0, Math.min(3, CardShopShelf.currentStarLevel(player)));
    }

    /**
     * 掷品质档：只在「池中仍有该档候选」的档位上归一化概率 —— 某档无候选时把它那份概率
     * **按比例重分配**给其它档（R4），避免出现空格。返回 0 表示无档可选（池已空）。
     */
    private static int pickTier(List<ChipShopCatalog.Entry> pool,
                                ChipShopRollSettings.QualityWeights qualityWeights, RandomSource random) {
        // 容量按「品质档数」定容（下标 = tier-1）；不可借用 OFFER_COUNT（那是货位数，语义不同，曾被复核指为维度错配）
        int[] available = new int[ChipShopCatalog.TIER_LEGENDARY + 1];
        double total = 0.0;
        for (int tier = ChipShopCatalog.TIER_RARE; tier <= ChipShopCatalog.TIER_LEGENDARY; tier++) {
            available[tier - 1] = countTier(pool, tier);
            if (available[tier - 1] > 0) {
                total += qualityWeights.weight(tier);
            }
        }
        if (total <= 0.0) {
            return 0;
        }
        // Scale subnormal totals before the draw to retain the relative weights.
        double scale = total < Double.MIN_NORMAL ? total : 1.0;
        double roll = random.nextDouble() * (total / scale);
        for (int tier = ChipShopCatalog.TIER_RARE; tier <= ChipShopCatalog.TIER_LEGENDARY; tier++) {
            if (available[tier - 1] <= 0 || qualityWeights.weight(tier) == 0) {
                continue;
            }
            roll -= qualityWeights.weight(tier) / scale;
            if (roll < 0.0) {
                return tier;
            }
        }
        // 浮点残差兜底：只回退到仍可抽取的品质档。
        for (int tier = ChipShopCatalog.TIER_LEGENDARY; tier >= ChipShopCatalog.TIER_RARE; tier--) {
            if (available[tier - 1] > 0 && qualityWeights.weight(tier) > 0) {
                return tier;
            }
        }
        return 0;
    }

    private static int countTier(List<ChipShopCatalog.Entry> pool, int tier) {
        int count = 0;
        for (ChipShopCatalog.Entry entry : pool) {
            if (entry.tier() == tier) {
                count++;
            }
        }
        return count;
    }

    /** 在指定品质档内按 {@code 同流派权重 × 类别权重} 加权抽一枚；该档无候选时返回 null */
    private static ChipShopCatalog.Entry pickWeighted(List<ChipShopCatalog.Entry> pool, int tier, int slot,
                                                      @Nullable ChipShopCatalog.Category lastPick,
                                                      Map<ChipShopCatalog.School, Integer> equippedSchools,
                                                      ChipShopRollSettings settings, RandomSource random) {
        double total = 0.0;
        for (ChipShopCatalog.Entry entry : pool) {
            if (entry.tier() != tier) {
                continue;
            }
            total += weightOf(entry, slot, lastPick, equippedSchools, settings);
        }
        if (total <= 0.0) {
            return null;
        }
        // Scale subnormal totals before the draw to retain the relative weights.
        double scale = total < Double.MIN_NORMAL ? total : 1.0;
        double roll = random.nextDouble() * (total / scale);
        ChipShopCatalog.Entry fallback = null;
        for (ChipShopCatalog.Entry entry : pool) {
            if (entry.tier() != tier) {
                continue;
            }
            fallback = entry;
            roll -= weightOf(entry, slot, lastPick, equippedSchools, settings) / scale;
            if (roll < 0.0) {
                return entry;
            }
        }
        return fallback;
    }

    private static double weightOf(ChipShopCatalog.Entry entry, int slot,
                                   @Nullable ChipShopCatalog.Category lastPick,
                                   Map<ChipShopCatalog.School, Integer> equippedSchools,
                                   ChipShopRollSettings settings) {
        int sameSchool = equippedSchools.getOrDefault(entry.school(), 0);
        return settings.schoolWeight(sameSchool)
                * settings.categoryWeight(slot, entry.category() == lastPick);
    }

    /** 该筹码是否已被玩家拥有（R5/Q11 口径：chip 饰品槽 ∪ 物品栏 36 格，不含副手） */
    public static boolean isOwned(net.minecraft.world.entity.LivingEntity player, ChipShopCatalog.Entry entry) {
        return ownedChipItems(player).contains(entry.item());
    }

    /** 「已拥有」物品集合 = chip 饰品槽 ∪ 物品栏 36 格（不含副手） */
    public static Set<Item> ownedChipItems(net.minecraft.world.entity.LivingEntity player) {
        RecurrenceProgress progress = ChipShopState.get(player).recurrence();
        Set<Item> owned = new HashSet<>();
        if (!(player instanceof Player p)) {
            // 非玩家：只有 chip 饰品槽（CurioSlotUtil 的遍历入口只接受 Player）
            top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(player)
                    .flatMap(inv -> inv.getStacksHandler(CHIP_SLOT_ID))
                    .ifPresent(h -> {
                        for (int i = 0; i < h.getSlots(); i++) {
                            ItemStack s = h.getStacks().getStackInSlot(i);
                            addOwnedChip(owned, player, s, progress);
                        }
                    });
            return owned;
        }
        CurioSlotUtil.forEachCurioStack(p, CHIP_SLOT_ID, stack -> addOwnedChip(owned, player, stack, progress));
        if (RecurrenceChipItem.isAuthorized(p, p.getOffhandItem(), progress)
                || RecurrenceChipItem.isAuthorized(p, p.containerMenu.getCarried(), progress)) {
            owned.add(ModItems.RECURRENCE_CHIP.get());
        }
        Inventory inventory = p.getInventory();
        for (int i = 0; i < INVENTORY_SLOTS; i++) {
            ItemStack stack = inventory.getItem(i);
            addOwnedChip(owned, player, stack, progress);
        }
        return owned;
    }

    static Set<Item> unavailableChipItems(LivingEntity holder) {
        Set<Item> owned = ownedChipItems(holder);
        RecurrenceProgress progress = ChipShopState.get(holder).recurrence();
        if (!(holder instanceof Player player) || progress.redeemed() || hasLiveShopDrop(player, progress)) {
            owned.add(ModItems.RECURRENCE_CHIP.get());
        }
        return owned;
    }

    private static boolean hasLiveShopDrop(Player player, RecurrenceProgress progress) {
        if (progress.shopDrop().isEmpty() || !(player.level() instanceof ServerLevel currentLevel)) return false;
        var entityId = progress.shopDrop().get();
        for (ServerLevel level : currentLevel.getServer().getAllLevels()) {
            if (level.getEntity(entityId) instanceof ItemEntity drop && !drop.isRemoved()
                    && RecurrenceChipItem.isAuthorized(player, drop.getItem(), progress)) {
                return true;
            }
        }
        return false;
    }

    private static void addOwnedChip(Set<Item> owned, net.minecraft.world.entity.LivingEntity holder, ItemStack stack, RecurrenceProgress progress) {
        if (stack.isEmpty()) return;
        if (!(stack.getItem() instanceof RecurrenceChipItem)
                || (holder instanceof Player player && RecurrenceChipItem.isAuthorized(player, stack, progress))) {
            owned.add(stack.getItem());
        }
    }

    /** 已装备筹码的**流派计数**（只算 chip 饰品槽；用于同流派权重） */
    private static Map<ChipShopCatalog.School, Integer> equippedSchoolCounts(net.minecraft.world.entity.LivingEntity player) {
        Map<ChipShopCatalog.School, Integer> counts = new EnumMap<>(ChipShopCatalog.School.class);
        if (!(player instanceof Player p)) return counts;
        CurioSlotUtil.forEachCurioStack(p, CHIP_SLOT_ID, stack ->
                ChipShopCatalog.schoolOf(stack).ifPresent(school -> counts.merge(school, 1, Integer::sum)));
        return counts;
    }
}
