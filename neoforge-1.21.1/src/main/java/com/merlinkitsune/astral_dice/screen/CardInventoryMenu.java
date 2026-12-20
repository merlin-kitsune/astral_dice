package com.merlinkitsune.astral_dice.screen;

import net.minecraft.network.FriendlyByteBuf;
import java.util.Arrays;
import com.merlinkitsune.astral_dice.item.card.DiceCardLoadout;
import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.combat.CombatPowerSnapshot;
import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.astral_dice.apiimpl.PackParameters;
import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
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
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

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
    private final EquippedCard[] equippedCards;
    private WeaponEnhancement syncedEnhancement;
    private String syncedPackValues;

    private record EquippedCard(ItemStack stack, AppliedStone card) {}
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

    public CardInventoryMenu(int containerId, Inventory playerInventory, FriendlyByteBuf data) {
        this(containerId, playerInventory, ItemStack.EMPTY, data.readVarInt(), data.readVarInt());
    }

    CardInventoryMenu(int containerId, Inventory playerInventory, ItemStack equippedDice, int cardSlots, int configuredStarLevel) {
        super(ModMenuTypes.CARD_INVENTORY.get(), containerId);
        this.player = playerInventory.player;
        this.playerInventory = playerInventory;
        this.equippedDice = equippedDice;
        setConfiguredStarLevel(configuredStarLevel);
        this.cardSlots = cardSlots;
        this.attackSlots = cardSlots / 2;
        this.defenseSlots = cardSlots / 2;
        this.cardContainer = new SimpleContainer(cardSlots);
        this.equippedCards = new EquippedCard[cardSlots];

        for (int i = 0; i < attackSlots; i++) {
            addSlot(new AttackCardSlot(i, CARD_SLOT_X_START + i * CARD_SLOT_SPACING, CARD_SLOT_ATTACK_Y));
        }
        for (int i = 0; i < defenseSlots; i++) {
            addSlot(new DefenseCardSlot(attackSlots + i, CARD_SLOT_X_START + i * CARD_SLOT_SPACING, CARD_SLOT_DEFENSE_Y));
        }

        for (int i = 0; i < playerInventory.items.size(); i++) {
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
            syncFromDice();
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
            syncFromDice();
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
        WeaponEnhancement enh = syncedEnhancement;
        DiceCombatModifiers.PowerRange atk = DiceCombatModifiers.getDisplayAttackRange(player, equippedDice, enh);
        DiceCombatModifiers.PowerRange def = DiceCombatModifiers.getDisplayDefenseRange(player, enh);
        this.displayAttackMin = atk.min();
        this.displayAttackMax = atk.max();
        this.displayDefenseMin = def.min();
        this.displayDefenseMax = def.max();
        CombatPowerSnapshot.publish(serverPlayer, atk.min(), def.min());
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
        for (int i = 0; i < playerInventory.items.size(); i++) {
            ItemStack stack = playerInventory.items.get(i);
            String type = CardRegistry.itemToType(stack);
            if (type == null) continue;
            if (CardRegistry.isDefense(type) == defense) {
                result.add(this.slots.get(cardSlots + i));
            }
        }
        return result;
    }
    private void setConfiguredStarLevel(int starLevel) {
        this.starLevel = starLevel;
        this.maxAttackCost = AstralGameplayConstants.cardCostForStar(starLevel);
        this.maxDefenseCost = AstralGameplayConstants.cardCostForStar(starLevel);
    }

    // 骰子上的记录为准。结算扣耐久、事件抹牌或 API 改牌后更新菜单槽位。
    private boolean syncFromDice() {
        WeaponEnhancement enhancement = DiceLoadoutAccess.enhancement(equippedDice);
        // 重载可能改变未使用卡牌的默认次数，即便骰子上的记录没有变化也需重建槽位。
        String packValues = PackParameters.encodedValues();
        if (enhancement.equals(syncedEnhancement) && packValues.equals(syncedPackValues)) return false;
        syncedEnhancement = enhancement;
        syncedPackValues = packValues;
        setConfiguredStarLevel(DiceCurioItem.configStarLevel(equippedDice));
        cardContainer.clearContent();
        Arrays.fill(equippedCards, null);
        int attackIndex = 0;
        int defenseIndex = attackSlots;
        for (AppliedStone stone : enhancement.appliedStones()) {
            boolean defense = isDefenseType(stone.type());
            if (defense ? defenseIndex >= cardSlots : attackIndex >= attackSlots) continue;
            ItemStack stack = stoneToItem(stone);
            if (stack.isEmpty()) continue;
            if (!CardRegistry.DODGE_COUNTER_TYPE.equals(stone.type())) {
                DiceLoadoutAccess.restoreCardUses(stack, stone);
            }
            if (stone.temporary()) {
                TemporaryCardUtil.mark(player, stack, stone.ownerId());
            }
            int slot = defense ? defenseIndex++ : attackIndex++;
            cardContainer.setItem(slot, stack);
            equippedCards[slot] = new EquippedCard(stack, stone);
        }
        displayStatsDirty = true;
        return true;
    }

    private boolean cardsChanged() {
        for (int i = 0; i < cardSlots; i++) {
            EquippedCard equipped = equippedCards[i];
            ItemStack current = cardContainer.getItem(i);
            if (equipped == null ? !current.isEmpty() : current.isEmpty() || current != equipped.stack()) {
                return true;
            }
        }
        return false;
    }

    // 原版可能在一次点击内写多个槽位，待物品移动结束后统一提交。
    private void saveToDice() {
        if (!cardsChanged()) return;
        List<AppliedStone> cards = new ArrayList<>();
        int attackCost = 0;
        int defenseCost = 0;
        for (int i = 0; i < cardSlots; i++) {
            ItemStack stack = cardContainer.getItem(i);
            String type = itemToStoneType(stack);
            if (type == null) {
                equippedCards[i] = null;
                continue;
            }
            EquippedCard equipped = equippedCards[i];
            if (equipped == null || equipped.stack() != stack) {
                equipped = new EquippedCard(stack, DiceCardLoadout.createEquippedCard(player, stack, type));
                equippedCards[i] = equipped;
            }
            cards.add(equipped.card());
            if (isDefenseType(type)) {
                defenseCost += stoneCost(type);
            } else {
                attackCost += stoneCost(type);
            }
        }
        // 配置星级决定费用上限，存档保留骰子的实际星级。
        syncedEnhancement = new WeaponEnhancement(attackCost, maxAttackCost, defenseCost, maxDefenseCost,
                syncedEnhancement.starLevel(), List.copyOf(cards));
        DiceLoadoutAccess.setEnhancement(equippedDice, syncedEnhancement);
        displayStatsDirty = true;
        DiceCardLoadout.notifyAttackCardsEquipped(player, cards);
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
        return player.level().isClientSide() || (!equippedDice.isEmpty() && equippedDice == TemporaryCardUtil.findEquippedDice(player));
    }

    @Override
    public void removed(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            CombatPowerSnapshot.refresh(serverPlayer);
        }
        cardContainer.clearContent();
        super.removed(player);
    }

    /** 校验客户端点击时看到的槽位版本。结算可能已耗尽或移除了其中的牌。 */
    public boolean acceptClick(int stateId) {
        if (!syncFromDice() && stateId == getStateId()) return true;
        refreshDisplayStats();
        broadcastFullState();
        return false;
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        boolean server = !player.level().isClientSide();
        if (server && !stillValid(player)) return;
        if (server && syncFromDice()) {
            // 直接调用 clicked 时同样需要与骰子的当前记录对齐。
            broadcastFullState();
            return;
        }
        // 原版 PICKUP 在拒收同组件的栈时可能反向取走槽里的牌。手持牌点击占用槽时保留旧牌。
        if (clickType == ClickType.PICKUP && slotId >= 0 && slotId < cardSlots
                && !getCarried().isEmpty() && this.slots.get(slotId).hasItem()) {
            return;
        }
        super.clicked(slotId, button, clickType, player);
        if (server) saveToDice();
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.index >= cardSlots && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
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

    // 卡牌栏两个槽类实现 TemporaryCardPermissiveSlot:临时牌**允许**放进卡牌栏(那就是"装备"),
    // 是需求允许的两条去路之一。两个 mixin 的容器拦截据此放行;不用容器类型猜(它们是 SimpleContainer)。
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
