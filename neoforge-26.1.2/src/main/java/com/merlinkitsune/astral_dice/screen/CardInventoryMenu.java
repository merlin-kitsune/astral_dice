package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.combat.CombatPowerSnapshot;
import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import com.merlinkitsune.astral_dice.item.dice.DiceLoadoutAccess;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.ExclusiveCardUtil;
import com.merlinkitsune.astral_dice.item.card.TemporaryCardPermissiveSlot;
import com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.List;

public class CardInventoryMenu extends AbstractContainerMenu {
    private static final int HIDDEN_X = -10000;
    private static final int HIDDEN_Y = -10000;
    private static final int CARD_SLOT_X_START = 26;
    private static final int CARD_SLOT_SPACING = 18;
    private static final int CARD_SLOT_ATTACK_Y = 3;
    private static final int CARD_SLOT_DEFENSE_Y = 21;
    public static final int SELECTOR_VISIBLE_ROWS = 3;
    private static final int SELECTOR_LEFT_X = 8;
    private static final int SELECTOR_RIGHT_X = 90;
    private static final int SELECTOR_ROW_Y = 56;
    private static final int SELECTOR_ROW_SPACING = 18;
    public static final int SELECTOR_COLUMNS = 3;

    final Player player;
    final Inventory playerInventory;
    final SimpleContainer cardContainer;
    private final List<Slot> inventorySlots = new ArrayList<>();
    private final int cardSlots;
    private final int attackSlots;
    private final int defenseSlots;
    private final ItemStack equippedDice;
    private int maxAttackCost = AstralGameplayConstants.MAX_CARD_COST;
    private int maxDefenseCost = AstralGameplayConstants.MAX_CARD_COST;
    private int starLevel = 0;
    private int selectorScrollOffset = 0;
    private int displayAttackMin;
    private int displayAttackMax;
    private int displayDefenseMin;
    private int displayDefenseMax;
    private boolean displayStatsReady;
    // 显示数值刷新节流:完整修饰器链(含 Curios 查询/属性读取)在卡牌变化时刷新，未换牌时每秒刷新一次
    // ⚠️ 2026-10-21 修复：原先用 Long.MIN_VALUE 当哨兵，`now - Long.MIN_VALUE` 会 long 溢出成负数
    // ⇒ 节流条件恒假，攻防数字只在构造时算过一次，之后永不刷新（换卡/换骰/换立牌全不跟手）。
    private long lastStatsRefreshTick = -1000L;
    private boolean displayStatsDirty;

    public CardInventoryMenu(int containerId, Inventory playerInventory) {
        super(ModMenuTypes.CARD_INVENTORY.get(), containerId);
        this.player = playerInventory.player;
        this.playerInventory = playerInventory;
        this.equippedDice = findEquippedDice();
        initMaxCostFromDice();
        int totalCardSlots = equippedDice.isEmpty()
                ? AstralGameplayConstants.CARD_SLOTS_TOTAL
                : DiceCurioItem.getCardSlots(equippedDice);
        this.cardSlots = totalCardSlots;
        this.attackSlots = totalCardSlots / 2;
        this.defenseSlots = totalCardSlots / 2;
        this.cardContainer = new SimpleContainer(cardSlots) {
            @Override
            public void setChanged() {
                super.setChanged();
                displayStatsDirty = true;
            }
        };

        for (int i = 0; i < attackSlots; i++) {
            addSlot(new AttackCardSlot(i, CARD_SLOT_X_START + i * CARD_SLOT_SPACING, CARD_SLOT_ATTACK_Y));
        }
        for (int i = 0; i < defenseSlots; i++) {
            addSlot(new DefenseCardSlot(attackSlots + i, CARD_SLOT_X_START + i * CARD_SLOT_SPACING, CARD_SLOT_DEFENSE_Y));
        }

        for (int i = 0; i < playerInventory.getNonEquipmentItems().size(); i++) {
            Slot slot = new Slot(playerInventory, i, HIDDEN_X, HIDDEN_Y);
            addSlot(slot);
        }

        addDataSlot(new DataSlot() {
            @Override
            public int get() { return maxAttackCost; }
            @Override
            public void set(int value) { maxAttackCost = value; }
        });
        addDataSlot(new DataSlot() {
            @Override
            public int get() { return starLevel; }
            @Override
            public void set(int value) { starLevel = value; }
        });
        addDataSlot(new DataSlot() {
            @Override
            public int get() { return maxDefenseCost; }
            @Override
            public void set(int value) { maxDefenseCost = value; }
        });
        addDataSlot(new DataSlot() {
            @Override
            public int get() { return displayAttackMin; }
            @Override
            public void set(int value) { displayAttackMin = value; }
        });
        addDataSlot(new DataSlot() {
            @Override
            public int get() { return displayAttackMax; }
            @Override
            public void set(int value) { displayAttackMax = value; }
        });
        addDataSlot(new DataSlot() {
            @Override
            public int get() { return displayDefenseMin; }
            @Override
            public void set(int value) { displayDefenseMin = value; }
        });
        addDataSlot(new DataSlot() {
            @Override
            public int get() { return displayDefenseMax; }
            @Override
            public void set(int value) {
                displayDefenseMax = value;
                displayStatsReady = true;
            }
        });


        if (!player.level().isClientSide()) {
            loadFromDice();
            refreshDisplayStats();
        }
    }

    // === 卡牌选择器:返回物品栏战斗牌对应的隐藏 Slot(按物品栏顺序) ===
    public List<Slot> getAttackSelectorSlots() {
        return getSelectorSlots(false);
    }

    public List<Slot> getDefenseSelectorSlots() {
        return getSelectorSlots(true);
    }

    public boolean hasDisplayStats() {
        return displayStatsReady;
    }

    public int getDisplayAttackMin() {
        return displayAttackMin;
    }

    public int getDisplayAttackMax() {
        return displayAttackMax;
    }

    public int getDisplayDefenseMin() {
        return displayDefenseMin;
    }

    public int getDisplayDefenseMax() {
        return displayDefenseMax;
    }

    public Slot getFirstEmptyInventorySlot() {
        for (int i = cardSlots; i < this.slots.size(); i++) {
            Slot slot = this.slots.get(i);
            if (!slot.hasItem()) return slot;
        }
        return null;
    }

    @Override
    public void broadcastChanges() {
        if (!player.level().isClientSide()) {
            // 完整攻击/防御修饰器链每 tick 重算代价高(Curios 查询/属性读取/卡牌范围);
            // 有换牌时本次广播直接刷新，平时按 20 tick 更新其它攻防修饰器
            long now = player.level().getGameTime();
            if (displayStatsDirty || now - lastStatsRefreshTick >= 20) {
                refreshDisplayStats();
                displayStatsDirty = false;
                lastStatsRefreshTick = now;
            }
        }
        super.broadcastChanges();
    }

    private void refreshDisplayStats() {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        WeaponEnhancement enh = buildEnhancementFromContainer();
        DiceCombatModifiers.PowerRange atk = DiceCombatModifiers.getDisplayAttackRange(player, equippedDice, enh);
        DiceCombatModifiers.PowerRange def = DiceCombatModifiers.getDisplayDefenseRange(player, enh);
        this.displayAttackMin = atk.min();
        this.displayAttackMax = atk.max();
        this.displayDefenseMin = def.min();
        this.displayDefenseMax = def.max();
        CombatPowerSnapshot.publish(serverPlayer, atk.min(), def.min());
    }

    // 根据当前卡牌栏实时构建临时强化数据,确保放入/移除卡牌后数值立即刷新
    private WeaponEnhancement buildEnhancementFromContainer() {
        List<AppliedStone> stones = new ArrayList<>();
        int totalAttackCost = 0;
        int totalDefenseCost = 0;
        for (int i = 0; i < cardSlots; i++) {
            ItemStack stack = cardContainer.getItem(i);
            if (!stack.isEmpty()) {
                String type = itemToStoneType(stack);
                if (type != null) {
                    int cost = stoneCost(type);
                    int uses = stack.getOrDefault(ModDataComponents.CARD_USES.get(), AppliedStone.defaultUses(type));
                    stones.add(new AppliedStone(type, uses));
                    if (isDefenseType(type)) {
                        totalDefenseCost += cost;
                    } else {
                        totalAttackCost += cost;
                    }
                }
            }
        }
        int actualStar = DiceLoadoutAccess.enhancement(equippedDice).starLevel();
        return new WeaponEnhancement(totalAttackCost, maxAttackCost, totalDefenseCost, maxDefenseCost, actualStar, stones);
    }


    public int getSelectorScrollOffset() {
        return selectorScrollOffset;
    }

    public int getMaxSelectorScrollOffset() {
        // 3 列网格:按行滚动(每行 SELECTOR_COLUMNS 张)
        int slots = Math.max(getAttackSelectorSlots().size(), getDefenseSelectorSlots().size());
        int rows = (slots + SELECTOR_COLUMNS - 1) / SELECTOR_COLUMNS;
        return Math.max(0, rows - SELECTOR_VISIBLE_ROWS);
    }

    public void scrollSelector(int amount) {
        this.selectorScrollOffset = Math.max(0, Math.min(getMaxSelectorScrollOffset(), selectorScrollOffset + amount));
    }

    private List<Slot> getSelectorSlots(boolean defense) {
        List<Slot> result = new ArrayList<>();
        for (int i = 0; i < playerInventory.getNonEquipmentItems().size(); i++) {
            ItemStack stack = playerInventory.getNonEquipmentItems().get(i);
            String type = CardRegistry.itemToType(stack);
            if (type == null) continue;
            if (CardRegistry.isDefense(type) == defense) {
                result.add(this.slots.get(cardSlots + i));
            }
        }
        return result;
    }
    private void initMaxCostFromDice() {
        if (equippedDice.isEmpty()) return;
        // 卡牌配置星级:下界之星骰子(T4)恒为最高档 3★(卡牌槽 12/费用上限各 6)
        this.starLevel = DiceCurioItem.configStarLevel(equippedDice);
        this.maxAttackCost = AstralGameplayConstants.cardCostForStar(starLevel);
        this.maxDefenseCost = AstralGameplayConstants.cardCostForStar(starLevel);
    }
    private ItemStack findEquippedDice() {
        var curios = CuriosApi.getCuriosInventory(player);
        if (curios.isEmpty()) return ItemStack.EMPTY;
        var result = curios.get().findFirstCurio(DiceCurioItem::isDiceItem);
        return result.isPresent() ? result.get().stack() : ItemStack.EMPTY;
    }

    private void loadFromDice() {
        if (player.level().isClientSide()) return;
        if (equippedDice.isEmpty()) return;
        WeaponEnhancement enh = equippedDice.getOrDefault(ModDataComponents.WEAPON_ENHANCEMENT.get(), WeaponEnhancement.EMPTY);
        this.starLevel = DiceCurioItem.configStarLevel(equippedDice);
        this.maxAttackCost = AstralGameplayConstants.cardCostForStar(starLevel);
        this.maxDefenseCost = AstralGameplayConstants.cardCostForStar(starLevel);
        List<AppliedStone> stones = enh.appliedStones();
        int attIdx = 0;
        int defIdx = attackSlots;
        for (AppliedStone stone : stones) {
            if (isDefenseType(stone.type())) {
                if (defIdx < cardSlots) {
                    ItemStack itemStack = stoneToItem(stone);
                    itemStack.set(ModDataComponents.CARD_USES.get(), stone.uses());
                    // 临时牌(绿洲女王 nardis):装配状态下的临时性只存在 AppliedStone 里(装配会销毁
                    // 物品栈),这里把它**还原**到重建出来的栈上 ⇒ 卡牌栏 UI 里也一眼可辨(isFoil 会亮)。
                    if (stone.temporary()) {
                        // owner 跟着 AppliedStone 走,不用「当前玩家」—— 否则骰子转手后可洗白
                        TemporaryCardUtil.mark(player, itemStack, stone.ownerId());
                    }
                    cardContainer.setItem(defIdx, itemStack);
                    defIdx++;
                }
            } else {
                if (attIdx < attackSlots) {
                    ItemStack itemStack = stoneToItem(stone);
                    itemStack.set(ModDataComponents.CARD_USES.get(), stone.uses());
                    if (stone.temporary()) {
                        // owner 跟着 AppliedStone 走,不用「当前玩家」—— 否则骰子转手后可洗白
                        TemporaryCardUtil.mark(player, itemStack, stone.ownerId());
                    }
                    cardContainer.setItem(attIdx, itemStack);
                    attIdx++;
                }
            }
        }
    }

    private void saveToDice() {
        if (player.level().isClientSide()) return;
        if (equippedDice.isEmpty()) return;
        ItemStack dice = equippedDice;

        List<AppliedStone> stones = new ArrayList<>();
        int totalAttackCost = 0;
        int totalDefenseCost = 0;
        for (int i = 0; i < cardSlots; i++) {
            ItemStack stack = cardContainer.getItem(i);
            if (!stack.isEmpty()) {
                String type = itemToStoneType(stack);
                if (type != null) {
                    int cost = stoneCost(type);
                    int uses = stack.getOrDefault(ModDataComponents.CARD_USES.get(), AppliedStone.defaultUses(type));
                    // 临时性从物品栈**读回**写进记录(装配后物品栈会被销毁,记录是唯一载体;
                    // 反向还原见 loadFromDice)。
                    stones.add(new AppliedStone(type, uses, TemporaryCardUtil.isTemporary(stack),
                            TemporaryCardUtil.ownerKeyOf(stack)));
                    if (isDefenseType(type)) {
                        totalDefenseCost += cost;
                    } else {
                        totalAttackCost += cost;
                    }
                }
            }
        }
        // 星级持久化为实际星级(下界之星骰子 GUI 显示 3★ 档配置,但不得把实际星级改写为 3)
        int actualStar = dice.getOrDefault(ModDataComponents.WEAPON_ENHANCEMENT.get(), WeaponEnhancement.EMPTY).starLevel();
        dice.set(ModDataComponents.WEAPON_ENHANCEMENT.get(),
                new WeaponEnhancement(totalAttackCost, maxAttackCost, totalDefenseCost, maxDefenseCost, actualStar, stones));

        // 教主立牌「狐光」装备计层(**守卫 ②:历史同时装备水位去重**)。
        // 只传"本次实际装备的攻击牌 类型→张数";是否计层由 TeruSignItem 按该玩家的历史水位判定
        // ⇒ 同一批牌「插入 → 卸除 → 再插入」一层都刷不到(详见 TeruSignItem#onAttackCardsEquipped)。
        // 注意必须落在 stones 计算之后:装备会**销毁卡牌物品栈**,卸除时由 loadFromDice 重建全新栈,
        // 任何物品级标记都不可能在"插入→卸除→再插入"之间存活。
        java.util.Map<String, Integer> equippedAttackCards = new java.util.LinkedHashMap<>();
        for (AppliedStone stone : stones) {
            if (stone == null || stone.type() == null || isDefenseType(stone.type())) continue;
            equippedAttackCards.merge(stone.type(), 1, Integer::sum);
        }
        com.merlinkitsune.astral_dice.item.sign.TeruSignItem.onAttackCardsEquipped(player, equippedAttackCards);
    }

    /**
     * 清空卡牌栏里所有带临时标记的牌,返回移除张数(幂等;判据 =
     * {@link TemporaryCardUtil#isTemporary})。
     *
     * <p>为什么需要这个方法:牌一旦放进卡牌栏就**离开了物品栏**,而本菜单的
     * {@code cardContainer} 在这段时间里才是「骰子卡牌栏」的真值 —— 菜单关闭时
     * {@link #saveToDice()} 会把它写回骰子。所以死亡清牌({@code event/PlayerLifecycleHandler})
     * 与效果到期清牌({@code TemporaryCardUtil#tick})若不覆盖这里,这些牌会借「关闭菜单时写回骰子」
     * 跨过清理。{@code TemporaryCardUtil#purgeAll} 已接入本方法(扫「当前打开的容器」那一段)。
     */
    public int purgeTemporaryCards() {
        int removed = 0;
        for (int i = 0; i < cardSlots; i++) {
            ItemStack stack = cardContainer.getItem(i);
            if (!TemporaryCardUtil.isTemporary(stack)) continue;
            removed += stack.getCount();
            cardContainer.setItem(i, ItemStack.EMPTY);
        }
        return removed;
    }

    /**
     * 清空卡牌栏里**非本人持有**的临时牌,返回移除张数(幂等;判据 =
     * {@link TemporaryCardUtil#isIllegalHold(ItemStack, Player)})。
     *
     * <p>与 {@link #purgeTemporaryCards()} 的分工:那个清**所有**临时牌(死亡 / 效果结束),
     * 这个只清「别人的牌」,获得者本人的牌毫发无损(2026-10-27 用户裁决)。
     */
    public int purgeIllegalCards() {
        int removed = 0;
        for (int i = 0; i < cardSlots; i++) {
            ItemStack stack = cardContainer.getItem(i);
            if (!TemporaryCardUtil.isIllegalHold(stack, player)) continue;
            removed += stack.getCount();
            cardContainer.setItem(i, ItemStack.EMPTY);
        }
        return removed;
    }
    public ItemStack getCardItem(int slotIndex) {
        return cardContainer.getItem(slotIndex);
    }
    public int getMaxAttackCost() {
        return maxAttackCost;
    }

    public int getStarLevel() {
        return starLevel;
    }

    public int getMaxDefenseCost() {
        return maxDefenseCost;
    }

    public int getCardSlots() {
        return cardSlots;
    }

    public int getAttackSlots() {
        return attackSlots;
    }

    public int getDefenseSlots() {
        return defenseSlots;
    }

    public int getUsedAttackCost() {
        int used = 0;
        for (int i = 0; i < attackSlots; i++) {
            ItemStack stack = cardContainer.getItem(i);
            if (!stack.isEmpty()) {
                String type = itemToStoneType(stack);
                if (type != null && !isDefenseType(type)) used += stoneCost(type);
            }
        }
        return used;
    }

    public int getUsedDefenseCost() {
        int used = 0;
        for (int i = attackSlots; i < cardSlots; i++) {
            ItemStack stack = cardContainer.getItem(i);
            if (!stack.isEmpty()) {
                String type = itemToStoneType(stack);
                if (type != null && isDefenseType(type)) used += stoneCost(type);
            }
        }
        return used;
    }

    // 卡牌费用(考虑护法立牌后的折扣):统一由 CardRegistry 提供
    private int stoneCost(String type) {
        return CardRegistry.cost(type, player);
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void removed(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            saveToDice();
            CombatPowerSnapshot.refresh(serverPlayer);
        }
        cardContainer.clearContent();
        super.removed(player);
    }

    // 骰神赐福期间卡牌栏锁定，客户端与服务端使用同一条件。
    @Override
    public void clicked(int slotId, int button, ContainerInput clickType, Player player) {
        if (player.hasEffect(ModEffects.DICE_BLESSING)) {
            return;
        }
        // 原版 PICKUP 在拒收同组件的栈时可能反向取走槽里的牌。手持牌点击占用槽时保留旧牌。
        if (clickType == ContainerInput.PICKUP && slotId >= 0 && slotId < cardSlots
                && !getCarried().isEmpty() && this.slots.get(slotId).hasItem()) {
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.index >= cardSlots && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (player.hasEffect(ModEffects.DICE_BLESSING)) {
            return ItemStack.EMPTY;
        }
        // 持牌时 Shift 点击装备槽不能触发卸牌。
        if (index < cardSlots && !getCarried().isEmpty()) return ItemStack.EMPTY;

        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        ItemStack slotStack = slot.getItem();
        ItemStack original = slotStack.copy();
        boolean moved = index < cardSlots
                ? this.moveItemStackTo(slotStack, cardSlots, this.slots.size(), true)
                : moveIntoEmptyCardSlot(slotStack);
        if (!moved) return ItemStack.EMPTY;

        if (slotStack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    private boolean moveIntoEmptyCardSlot(ItemStack stack) {
        String type = itemToStoneType(stack);
        if (type == null) return false;

        boolean defense = isDefenseType(type);
        int start = defense ? attackSlots : 0;
        int end = defense ? cardSlots : attackSlots;
        for (int i = start; i < end; i++) {
            Slot slot = this.slots.get(i);
            if (slot.mayPlace(stack)) {
                slot.setByPlayer(stack.split(1));
                return true;
            }
        }
        return false;
    }

    class AttackCardSlot extends Slot implements TemporaryCardPermissiveSlot {
        AttackCardSlot(int index, int x, int y) {
            super(cardContainer, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            if (hasItem()) return false;
            String type = itemToStoneType(stack);
            if (type == null || isDefenseType(type)) return false;
            // 专属牌守门(撕咬/龙之咆哮等):非获得者不得装备(无主时放行并首次绑定,与效果牌同语义)
            if (ExclusiveCardUtil.isExclusive(stack) && !ExclusiveCardUtil.canUse(player, stack)) return false;
            // 临时牌(绿洲女王 nardis):只能由获得者装备(装备即「使用」,2026-10-27 用户裁决)
            if (TemporaryCardUtil.isIllegalHold(stack, player)) return false;
            return getUsedAttackCost() + stoneCost(type) <= maxAttackCost;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    class DefenseCardSlot extends Slot implements TemporaryCardPermissiveSlot {
        DefenseCardSlot(int index, int x, int y) {
            super(cardContainer, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            if (hasItem()) return false;
            String type = itemToStoneType(stack);
            if (type == null || !isDefenseType(type)) return false;
            // 专属牌守门(同攻击牌槽;当前专属战斗牌均为攻击牌,防御槽此行为纵深防御)
            if (ExclusiveCardUtil.isExclusive(stack) && !ExclusiveCardUtil.canUse(player, stack)) return false;
            // 临时牌(绿洲女王 nardis):只能由获得者装备(装备即「使用」,2026-10-27 用户裁决)
            if (TemporaryCardUtil.isIllegalHold(stack, player)) return false;
            return getUsedDefenseCost() + stoneCost(type) <= maxDefenseCost;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    static boolean isDefenseType(String type) {
        return CardRegistry.isDefense(type);
    }

    static String itemToStoneType(ItemStack stack) {
        return CardRegistry.itemToType(stack);
    }

    static ItemStack stoneToItem(AppliedStone stone) {
        return CardRegistry.typeToItem(stone.type());
    }
}
