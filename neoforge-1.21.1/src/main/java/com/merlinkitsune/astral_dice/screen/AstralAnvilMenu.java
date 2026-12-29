package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.block.ModBlocks;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.data.AstralDiceDataStore;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.DiceStarUpgrade;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import com.merlinkitsune.astral_dice.item.sign.SignLevelUpgrade;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.shop.ChipShopState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Astral Anvil with manual inputs and a recipe preview for the equipped item. */
public class AstralAnvilMenu extends ItemCombinerMenu {
    public static final int INPUT_SLOT = AstralAnvilUpgrade.INPUT;
    public static final int MATERIAL_SLOT_1 = AstralAnvilUpgrade.FIRST_MATERIAL;
    public static final int MATERIAL_SLOT_2 = AstralAnvilUpgrade.SECOND_MATERIAL;
    public static final int RESULT_SLOT = 3;

    private static final int INVENTORY_SLOT_START = RESULT_SLOT + 1;
    private static final int INVENTORY_SLOT_END = INVENTORY_SLOT_START + 27;
    private static final int USE_ROW_START = INVENTORY_SLOT_END;
    private static final int USE_ROW_END = USE_ROW_START + 9;
    private final AstralAnvilUpgrade upgrade;

    public AstralAnvilMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public AstralAnvilMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenuTypes.ASTRAL_ANVIL.get(), containerId, inventory, access);
        this.upgrade = new AstralAnvilUpgrade(this.player, this.inputSlots, this.resultSlots,
                AstralAnvilMenu::denominationOf, ItemStack::isSameItemSameComponents, this::equipped, this::syncOffhand);
        this.upgrade.dataSlots().forEach(this::addDataSlot);
    }

    @Override
    protected ItemCombinerMenuSlotDefinition createInputSlotDefinitions() {
        return ItemCombinerMenuSlotDefinition.create()
                .withSlot(INPUT_SLOT, 26, 38, AstralAnvilUpgrade::acceptsInput)
                .withSlot(MATERIAL_SLOT_1, 71, 38, AstralAnvilMenu::isMaterial)
                .withSlot(MATERIAL_SLOT_2, 89, 38, AstralAnvilMenu::isMaterial)
                .withResultSlot(RESULT_SLOT, AstralAnvilControls.RESULT_X, AstralAnvilControls.RESULT_Y)
                .build();
    }

    public int getCost() {
        return this.upgrade.cost();
    }

    public int bindingSelection() {
        return this.upgrade.selection();
    }

    public int bindingConfirmationButton() {
        return this.upgrade.confirmationButton();
    }

    public boolean isBound() {
        return this.upgrade.isBound();
    }

    public Component getHint() {
        return this.upgrade.hint();
    }

    public boolean canAffordUpgrade() {
        return this.upgrade.canAfford();
    }

    @Override
    public void createResult() {
        this.upgrade.refreshResult();
    }

    @Override
    protected boolean mayPickup(Player player, boolean hasItem) {
        return this.upgrade.mayTakeManualResult();
    }

    @Override
    protected void onTake(Player player, ItemStack stack) {
        if (!player.level().isClientSide() && !this.isBound()) {
            boolean diceUpgrade = DiceStarUpgrade.isDice(this.inputSlots.getItem(AstralAnvilUpgrade.INPUT));
            this.upgrade.takeManualResult();
            this.finishUpgrade(player, diceUpgrade);
            this.broadcastChanges();
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (player != this.player || player.level().isClientSide()) {
            return false;
        }
        if (id == AstralAnvilUpgrade.SIGN || id == AstralAnvilUpgrade.DICE) {
            this.resetQuickCraft();
            this.upgrade.toggle(id);
        } else if (AstralAnvilUpgrade.isConfirmationButton(id)) {
            boolean diceUpgrade = this.bindingSelection() == AstralAnvilUpgrade.DICE;
            if (this.upgrade.confirmBoundUpgrade(id, (equipped, result) -> equipped.set(ModDataComponents.WEAPON_ENHANCEMENT.get(),
                    result.get(ModDataComponents.WEAPON_ENHANCEMENT.get())))) {
                if (diceUpgrade) {
                    DiceCurioItem.refreshChipSlotCount(player);
                } else {
                    BaseSignItem.refreshUpgradeAttributes(player);
                }
                this.finishUpgrade(player, diceUpgrade);
            }
        } else if (id == AstralAnvilUpgrade.STORE_MANUAL_RESULT && !this.isBound()) {
            ItemStack carried = this.getCarried();
            if (carried.isEmpty()) {
                this.quickMoveStack(player, RESULT_SLOT);
            } else if (AstralAnvilUpgrade.acceptsInput(carried)
                    && this.moveItemStackTo(carried, RESULT_SLOT + 1, this.slots.size(), false) && carried.isEmpty()) {
                this.setCarried(ItemStack.EMPTY);
            }
        } else {
            return super.clickMenuButton(player, id);
        }
        this.broadcastChanges();
        return true;
    }

    private ItemStack equipped(String slotId) {
        ItemStack[] found = {ItemStack.EMPTY};
        CurioSlotUtil.forEachCurioStack(this.player, slotId, stack -> {
            if (found[0].isEmpty()) {
                found[0] = stack;
            }
        });
        return found[0];
    }

    private void syncOffhand() {
        if (this.player instanceof ServerPlayer server) {
            server.connection.send(new ClientboundContainerSetSlotPacket(-2, 0, Inventory.SLOT_OFFHAND,
                    server.getInventory().getItem(Inventory.SLOT_OFFHAND).copy()));
        }
    }

    private void finishUpgrade(Player player, boolean diceUpgrade) {
        if (diceUpgrade && player instanceof ServerPlayer serverPlayer) {
            ChipShopState.store(serverPlayer, ChipShopState.get(serverPlayer).withDiceStarUpgradeRefreshes(serverPlayer));
        }
        this.access.execute((level, pos) -> level.levelEvent(1030, pos, 0));
    }

    @Override
    public void removed(Player player) {
        this.upgrade.releaseBinding(materials -> this.clearContainer(player, materials));
        super.removed(player);
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (!this.isBoundSlot(slotId)) {
            super.clicked(slotId, button, clickType, player);
        }
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return !this.isBoundSlot(slot.index) && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public boolean canDragTo(Slot slot) {
        return !this.isBoundSlot(slot.index) && super.canDragTo(slot);
    }

    private boolean isBoundSlot(int slotId) {
        return this.isBound() && slotId >= INPUT_SLOT && slotId <= RESULT_SLOT;
    }

    @Override
    protected boolean isValidBlock(BlockState state) {
        return state.is(ModBlocks.ASTRAL_ANVIL.get());
    }

    private static boolean isMaterial(ItemStack stack) {
        return SignLevelUpgrade.isMaterial(stack)
                || (!stack.isEmpty() && denominationOf(stack) > 0)
                || (!stack.isEmpty() && AddonAnvilRegistry.hasHandlers());
    }

    private boolean canQuickMoveMaterial(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (SignLevelUpgrade.isMaterial(stack) || denominationOf(stack) > 0) {
            return true;
        }
        if (!AddonAnvilRegistry.hasHandlers()) {
            return false;
        }
        return AddonAnvilRegistry.isDeclaredMaterial(stack)
                || AddonAnvilRegistry.findMatch(this.inputSlots.getItem(INPUT_SLOT)).isPresent();
    }

    private static int denominationOf(ItemStack stack) {
        String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        int configured = AstralDiceDataStore.anvil().denomination(itemId);
        if (configured > 0) {
            return configured;
        }
        ResourceLocation tag = ResourceLocation.tryParse(AstralDiceDataStore.anvil().materialTag());
        return tag != null && stack.is(TagKey.create(Registries.ITEM, tag)) ? 1 : 0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (this.isBoundSlot(index) || index == RESULT_SLOT && !this.mayPickup(player, true)) {
            return ItemStack.EMPTY;
        }
        ItemStack moved = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return moved;
        }
        ItemStack stack = slot.getItem();
        moved = stack.copy();
        if (index == RESULT_SLOT) {
            if (!this.moveItemStackTo(stack, INVENTORY_SLOT_START, USE_ROW_END, true)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(stack, moved);
        } else if (index < RESULT_SLOT) {
            if (!this.moveItemStackTo(stack, INVENTORY_SLOT_START, USE_ROW_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.isBound() && AstralAnvilUpgrade.acceptsInput(stack)) {
            if (!this.moveItemStackTo(stack, INPUT_SLOT, INPUT_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.isBound() && this.canQuickMoveMaterial(stack)) {
            if (!this.moveItemStackTo(stack, MATERIAL_SLOT_1, MATERIAL_SLOT_2 + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index < USE_ROW_START) {
            if (!this.moveItemStackTo(stack, USE_ROW_START, USE_ROW_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, INVENTORY_SLOT_START, USE_ROW_START, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == moved.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return moved;
    }
}
