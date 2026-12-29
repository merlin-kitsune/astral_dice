package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.item.sign.SignPotentialUpgrade;
import com.merlinkitsune.astral_dice.item.DiceStarUpgrade;
import com.merlinkitsune.astral_dice.item.sign.SignLevelUpgrade;
import com.merlinkitsune.astral_dice.platform.AstralDicePlatforms;
import com.merlinkitsune.starengine.api.astral.anvil.AnvilUpgradeHandler;
import com.merlinkitsune.starengine.api.astral.anvil.AnvilUpgradePreview;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;

/** Owns the server's preview, material reservation and settlement for one open Astral Anvil. */
public final class AstralAnvilUpgrade {
    public static final int SIGN = 1;
    public static final int DICE = 2;
    public static final int STORE_MANUAL_RESULT = 4;
    // The menu button packet uses a signed byte on Minecraft 1.20.1.
    private static final int FIRST_CONFIRM_BUTTON = 5;
    private static final int LAST_CONFIRM_BUTTON = 127;

    public static final int INPUT = 0;
    public static final int FIRST_MATERIAL = 1;
    public static final int SECOND_MATERIAL = 2;

    private final Player player;
    private final Container inputs;
    private final Container result;
    private final ToIntFunction<ItemStack> denomination;
    private final BiPredicate<ItemStack, ItemStack> canStack;
    private final Function<String, ItemStack> equipped;
    private final Runnable syncOffhand;
    // Container data packets encode each value as a signed short.
    private final DataSlot costLow = DataSlot.standalone();
    private final DataSlot costHigh = DataSlot.standalone();
    private final DataSlot selection = DataSlot.standalone();
    private final DataSlot hint = DataSlot.standalone();
    private final DataSlot confirmation = DataSlot.standalone();

    private ItemStack boundSource = ItemStack.EMPTY;
    private ItemStack reservedFromOffhand = ItemStack.EMPTY;
    private AstralAnvilMaterials.SignReservation signReservation;
    private int materialCost;
    private int firstUnits;
    private int secondUnits;
    private boolean awakening;
    private AnvilUpgradeHandler matchedAddonHandler;
    private String addonHintKey;

    public AstralAnvilUpgrade(Player player, Container inputs, Container result, ToIntFunction<ItemStack> denomination,
                              BiPredicate<ItemStack, ItemStack> canStack, Function<String, ItemStack> equipped,
                              Runnable syncOffhand) {
        this.player = player;
        this.inputs = inputs;
        this.result = result;
        this.denomination = denomination;
        this.canStack = canStack;
        this.equipped = equipped;
        this.syncOffhand = syncOffhand;
    }

    public static boolean acceptsInput(ItemStack stack) {
        return SignLevelUpgrade.isSign(stack)
                || DiceStarUpgrade.isDice(stack)
                || AddonAnvilRegistry.findMatch(stack).isPresent();
    }

    public List<DataSlot> dataSlots() {
        return List.of(this.costLow, this.costHigh, this.selection, this.hint, this.confirmation);
    }

    public int selection() {
        return this.selection.get();
    }

    public int confirmationButton() {
        return this.confirmation.get();
    }

    public static boolean isConfirmationButton(int button) {
        return button >= FIRST_CONFIRM_BUTTON && button <= LAST_CONFIRM_BUTTON;
    }

    private void renewConfirmation() {
        int button = this.confirmationButton();
        this.confirmation.set(button < FIRST_CONFIRM_BUTTON || button == LAST_CONFIRM_BUTTON ? FIRST_CONFIRM_BUTTON : button + 1);
    }

    public boolean isBound() {
        return this.selection() != 0;
    }

    public Component hint() {
        int id = this.hint.get();
        if (id < 0 || id >= Hint.BY_ID.length) {
            return null;
        }
        Hint current = Hint.BY_ID[id];
        if (current == Hint.ADDON_CUSTOM) {
            if (this.addonHintKey != null) {
                return Component.translatable(this.addonHintKey);
            }
            if (this.player.level().isClientSide()) {
                return this.clientAddonHint();
            }
            return null;
        }
        return current.text;
    }

    private Component clientAddonHint() {
        ItemStack input = this.inputs.getItem(INPUT);
        if (input.isEmpty() || SignLevelUpgrade.isSign(input) || DiceStarUpgrade.isDice(input)) {
            return null;
        }
        Optional<AnvilUpgradeHandler> matched = AddonAnvilRegistry.findMatch(input);
        if (matched.isEmpty()) {
            return null;
        }
        ItemStack first = this.inputs.getItem(FIRST_MATERIAL);
        ItemStack second = this.inputs.getItem(SECOND_MATERIAL);
        return matched.get().preview(this.player, input.copy(), first.copy(), second.copy())
                .map(AnvilUpgradePreview::hintKey)
                .filter(key -> key != null && !key.isBlank())
                .map(Component::translatable)
                .orElse(null);
    }

    public int cost() {
        return (this.costHigh.get() << 16) | (this.costLow.get() & 0xFFFF);
    }

    public int materialCost() {
        return this.materialCost;
    }

    public boolean canAfford() {
        return !this.result.getItem(0).isEmpty()
                && (this.player.getAbilities().instabuild || this.player.experienceLevel >= this.cost());
    }

    public boolean refreshResult() {
        if (this.player.level().isClientSide()) {
            return false;
        }
        ItemStack input = this.inputs.getItem(INPUT);
        ItemStack first = this.signReservation == null ? this.inputs.getItem(FIRST_MATERIAL) : this.signReservation.coins();
        ItemStack second = this.signReservation == null ? this.inputs.getItem(SECOND_MATERIAL) : this.signReservation.catalyst();
        ItemStack preview = ItemStack.EMPTY;
        int price = 0;
        int useFirst = 0;
        int useSecond = 0;
        int xp = 0;
        boolean awakens = false;
        AnvilUpgradeHandler addonHandler = null;
        String customHint = null;
        Hint notice = Hint.NONE;
        if (input.isEmpty()) {
            if (this.isBound()) {
                notice = this.selection() == SIGN ? Hint.NO_SIGN : Hint.NO_DICE;
            }
        } else if (SignLevelUpgrade.isSign(input)) {
            int level = SignLevelUpgrade.level(input);
            SignLevelUpgrade.Cost cost = SignLevelUpgrade.nextCost(level);
            if (SignPotentialUpgrade.canAwaken(input)) {
                SignLevelUpgrade.Cost potentialCost = SignPotentialUpgrade.COST;
                boolean coinsFirst = potentialCost.matches(first, second);
                if (coinsFirst || potentialCost.matches(second, first)) {
                    preview = input.copy();
                    SignPotentialUpgrade.awaken(preview);
                    price = potentialCost.starCoins();
                    useFirst = coinsFirst ? potentialCost.starCoins() : potentialCost.catalystCount();
                    useSecond = coinsFirst ? potentialCost.catalystCount() : potentialCost.starCoins();
                    xp = potentialCost.experienceLevels();
                    awakens = true;
                } else {
                    notice = Hint.POTENTIAL_MATERIAL_MISSING;
                }
            } else if (level == SignLevelUpgrade.MAX_LEVEL) {
                notice = SignPotentialUpgrade.isAwakened(input) ? Hint.SIGN_AWAKENED : Hint.SIGN_MAXED;
            } else if (cost != null) {
                boolean coinsFirst = cost.matches(first, second);
                if (coinsFirst || cost.matches(second, first)) {
                    preview = SignLevelUpgrade.resultFor(input, level);
                    price = cost.starCoins();
                    useFirst = coinsFirst ? cost.starCoins() : cost.catalystCount();
                    useSecond = coinsFirst ? cost.catalystCount() : cost.starCoins();
                    xp = cost.experienceLevels();
                } else {
                    notice = Hint.MATERIALS_MISSING;
                }
            }
        } else if (DiceStarUpgrade.isDice(input)) {
            int firstValue = this.denominationOf(first);
            int secondValue = this.denominationOf(second);
            int required = DiceStarUpgrade.starCoinCost(input);
            if (required <= 0) {
                notice = this.isBound() ? Hint.DICE_MAXED : Hint.NONE;
            } else if ((first.isEmpty() || firstValue > 0) && (second.isEmpty() || secondValue > 0)
                    && (long) firstValue * first.getCount() + (long) secondValue * second.getCount() >= required) {
                preview = DiceStarUpgrade.resultFor(input);
                if (!preview.isEmpty()) {
                    price = required;
                    useFirst = unitsIn(first, required, firstValue);
                    useSecond = unitsIn(second, required - (long) useFirst * firstValue, secondValue);
                    xp = DiceStarUpgrade.xpCost();
                }
            } else {
                notice = this.isBound() ? Hint.MATERIALS_MISSING : Hint.NONE;
            }
        } else if (!this.isBound()) {
            Optional<AnvilUpgradeHandler> matched = AddonAnvilRegistry.findMatch(input);
            if (matched.isPresent()) {
                AnvilUpgradeHandler handler = matched.get();
                Optional<AnvilUpgradePreview> opt = handler.preview(
                        this.player, input.copy(), first.copy(), second.copy());
                if (opt.isPresent()) {
                    AnvilUpgradePreview addonPreview = opt.get();
                    preview = addonPreview.output();
                    xp = addonPreview.xpCost();
                    price = addonPreview.starCoinCost();
                    useFirst = addonPreview.firstMaterialCount();
                    useSecond = addonPreview.secondMaterialCount();
                    if (useFirst > first.getCount() || useSecond > second.getCount()) {
                        preview = ItemStack.EMPTY;
                        xp = 0;
                        price = 0;
                        useFirst = 0;
                        useSecond = 0;
                        notice = Hint.MATERIALS_MISSING;
                    } else {
                        if (!preview.isEmpty()) {
                            addonHandler = handler;
                        }
                        if (addonPreview.hintKey() != null) {
                            Hint builtIn = Hint.byKey(addonPreview.hintKey());
                            if (builtIn != null) {
                                notice = builtIn;
                            } else {
                                notice = Hint.ADDON_CUSTOM;
                                customHint = addonPreview.hintKey();
                            }
                        }
                    }
                }
            }
        }
        boolean resultChanged = !ItemStack.matches(this.result.getItem(0), preview);
        boolean quoteChanged = resultChanged || this.materialCost != price || this.cost() != xp
                || this.firstUnits != useFirst || this.secondUnits != useSecond || this.awakening != awakens
                || this.matchedAddonHandler != addonHandler
                || !Objects.equals(this.addonHintKey, customHint);
        if (this.isBound() && quoteChanged) {
            this.renewConfirmation();
        }
        this.materialCost = price;
        this.firstUnits = useFirst;
        this.secondUnits = useSecond;
        this.awakening = awakens;
        this.matchedAddonHandler = addonHandler;
        this.addonHintKey = customHint;
        this.costLow.set((short) xp);
        this.costHigh.set(xp >>> 16);
        this.hint.set(notice.ordinal());
        if (resultChanged) {
            this.result.setItem(0, preview);
        }
        return quoteChanged;
    }

    private int denominationOf(ItemStack stack) {
        return stack.isEmpty() ? 0 : this.denomination.applyAsInt(stack);
    }

    private static int unitsIn(ItemStack stack, long remaining, int denomination) {
        return denomination <= 0 ? 0 : Math.min(stack.getCount(), AstralAnvilMaterials.unitsFor(remaining, denomination));
    }

    public void toggle(int requestedSelection) {
        if (this.isBound()) {
            int previousSelection = this.selection();
            this.cancelBinding();
            if (previousSelection == requestedSelection) {
                return;
            }
        } else if (!this.inputs.isEmpty()) {
            this.hint.set(Hint.MANUAL_INPUTS.ordinal());
            return;
        }

        this.selection.set(requestedSelection);
        ItemStack equippedStack = this.equipped.apply(requestedSelection == SIGN ? "stand" : "dice");
        boolean sign = requestedSelection == SIGN;
        boolean valid = sign ? SignLevelUpgrade.isSign(equippedStack) : DiceStarUpgrade.isDice(equippedStack);
        this.boundSource = valid ? equippedStack : ItemStack.EMPTY;

        if (!this.boundSource.isEmpty()) {
            this.reserveMaterials(sign);
        }

        this.inputs.setItem(INPUT, this.boundSource.copy());
        this.refreshResult();
    }

    private void reserveMaterials(boolean sign) {
        Inventory inventory = this.player.getInventory();
        ItemStack previous = inventory.getItem(Inventory.SLOT_OFFHAND).copy();
        List<ItemStack> materials;
        if (sign) {
            SignLevelUpgrade.Cost cost = SignLevelUpgrade.nextCost(SignLevelUpgrade.level(this.boundSource));
            if (cost != null) {
                this.signReservation = AstralAnvilMaterials.reserveSign(inventory, cost);
            } else if (SignPotentialUpgrade.canAwaken(this.boundSource)) {
                this.signReservation = AstralAnvilMaterials.reservePotential(inventory);
            } else {
                return;
            }
            materials = List.of(this.signReservation.coins().copy(), this.signReservation.catalyst().copy());
        } else {
            int required = DiceStarUpgrade.starCoinCost(this.boundSource);
            materials = required <= 0 ? List.of()
                    : AstralAnvilMaterials.reserve(inventory, this.inputs, required, this.denomination, this.canStack);
        }
        int withdrawn = previous.getCount() - inventory.getItem(Inventory.SLOT_OFFHAND).getCount();
        if (withdrawn > 0) {
            this.reservedFromOffhand = previous.copyWithCount(withdrawn);
            this.syncOffhand.run();
        }
        for (int i = 0; i < materials.size(); i++) {
            this.inputs.setItem(FIRST_MATERIAL + i, materials.get(i));
        }
    }

    public boolean confirmBoundUpgrade(int button, BiConsumer<ItemStack, ItemStack> upgradeDiceInPlace) {
        if (!this.isBound() || this.boundSource.isEmpty() || this.confirmationButton() != button) {
            return false;
        }
        boolean sign = this.selection() == SIGN;
        ItemStack equippedStack = this.equipped.apply(sign ? "stand" : "dice");
        ItemStack input = this.inputs.getItem(INPUT);
        // Temporary sign counters can change while the anvil is open.
        boolean unchanged = sign
                ? SignLevelUpgrade.level(equippedStack) == SignLevelUpgrade.level(input)
                        && SignPotentialUpgrade.isAwakened(equippedStack) == SignPotentialUpgrade.isAwakened(input)
                        && SignLevelUpgrade.shopRefreshesForUpgrade(equippedStack)
                                == SignLevelUpgrade.shopRefreshesForUpgrade(input)
                : ItemStack.matches(equippedStack, input);
        if (equippedStack != this.boundSource || !unchanged) {
            this.cancelBinding();
            this.hint.set(Hint.EQUIPMENT_CHANGED.ordinal());
            return false;
        }

        this.refreshResult();
        ItemStack preview = this.result.getItem(0);
        if (this.confirmationButton() != button || preview.isEmpty() || !this.canAfford()) {
            return false;
        }
        if (this.awakening) {
            SignPotentialUpgrade.awaken(equippedStack);
        } else if (sign) {
            SignLevelUpgrade.applyLevel(equippedStack, preview);
        } else {
            upgradeDiceInPlace.accept(equippedStack, preview);
        }
        this.pay();
        if (sign && this.player instanceof net.minecraft.server.level.ServerPlayer sp) Adv.equipment(sp);
        this.cancelBinding();
        return true;
    }

    public boolean mayTakeManualResult() {
        // Slot pickup and quick-move both recheck the current quote before transferring anything.
        return !this.isBound() && !this.refreshResult() && this.canAfford();
    }

    public void takeManualResult() {
        this.pay();
    }

    private void pay() {
        int xp = this.cost();
        int first = this.firstUnits;
        int second = this.secondUnits;
        boolean awakens = this.awakening;
        AnvilUpgradeHandler addonHandler = this.matchedAddonHandler;
        ItemStack firstSnapshot = addonHandler == null ? ItemStack.EMPTY : this.inputs.getItem(FIRST_MATERIAL).copy();
        ItemStack secondSnapshot = addonHandler == null ? ItemStack.EMPTY : this.inputs.getItem(SECOND_MATERIAL).copy();
        ItemStack outputSnapshot = addonHandler == null ? ItemStack.EMPTY : this.result.getItem(0).copy();
        ItemStack input = this.inputs.removeItemNoUpdate(INPUT);
        if (addonHandler != null) {
            if (first > 0) {
                this.inputs.removeItem(FIRST_MATERIAL, first);
            }
            if (second > 0) {
                this.inputs.removeItem(SECOND_MATERIAL, second);
            }
            if (xp > 0 && !this.player.getAbilities().instabuild) {
                this.player.giveExperienceLevels(-xp);
            }
            addonHandler.commit(this.player, input.copy(), firstSnapshot, secondSnapshot, outputSnapshot);
            this.refreshResult();
            return;
        }
        ItemStack refund = xp > 0 && !awakens ? this.signUpgradeRefund(input) : ItemStack.EMPTY;
        if (this.signReservation != null) {
            // A successful bound sign recipe reserved exactly the required units of each item.
            this.signReservation.originals().clearContent();
        } else {
            if (first > 0) {
                this.inputs.removeItem(FIRST_MATERIAL, first);
            }
            if (second > 0) {
                this.inputs.removeItem(SECOND_MATERIAL, second);
            }
        }
        if (xp > 0 && !this.player.getAbilities().instabuild) {
            this.player.giveExperienceLevels(-xp);
        }
        if (awakens) {
            SignPotentialUpgrade.recordActivation(this.player, input);
            Adv.potential(this.player, true);
        } else if (xp > 0) {
            Adv.award(this.player, input.getItem() instanceof com.merlinkitsune.astral_dice.item.sign.BaseSignItem ? "n14" : "n12");
        }
        this.refreshResult();
        int shopRefreshes = xp > 0 && !awakens ? SignLevelUpgrade.shopRefreshesForUpgrade(input) : 0;
        if (shopRefreshes > 0) {
            AstralDicePlatforms.get().grantSignUpgradeShopRefreshes(this.player, shopRefreshes);
        }
        if (!refund.isEmpty()) {
            Inventory inventory = this.player.getInventory();
            int offhandCount = inventory.getItem(Inventory.SLOT_OFFHAND).getCount();
            AstralDicePlatforms.get().giveItemToPlayer(this.player, refund);
            if (inventory.getItem(Inventory.SLOT_OFFHAND).getCount() != offhandCount) {
                this.syncOffhand.run();
            }
        }
    }

    private ItemStack signUpgradeRefund(ItemStack input) {
        int count = SignLevelUpgrade.coinRefundForUpgrade(input);
        if (count == 0) return ItemStack.EMPTY;

        ItemStack coins = this.inputs.getItem(FIRST_MATERIAL);
        if (!SignLevelUpgrade.matchesMaterial(coins, SignLevelUpgrade.STAR_COIN)) {
            coins = this.inputs.getItem(SECOND_MATERIAL);
        }
        return SignLevelUpgrade.matchesMaterial(coins, SignLevelUpgrade.STAR_COIN)
                ? new ItemStack(coins.getItem(), count) : ItemStack.EMPTY;
    }

    private void cancelBinding() {
        this.releaseBinding(this::returnMaterials);
        this.returnMaterials(this.inputs);
        this.selection.set(0);
        this.refreshResult();
    }

    private void returnMaterials(Container materials) {
        for (int slot = 0; slot < materials.getContainerSize(); slot++) {
            ItemStack reserved = materials.removeItemNoUpdate(slot);
            if (!reserved.isEmpty()) {
                this.player.getInventory().placeItemBackInInventory(reserved);
            }
        }
    }

    /** Return the real sign ingredients and leave ordinary inputs for ItemCombinerMenu. */
    public void releaseBinding(Consumer<Container> refundSignMaterials) {
        if (this.isBound() && !this.player.level().isClientSide()) {
            this.inputs.removeItemNoUpdate(INPUT);
            Container originals = this.signReservation == null ? this.inputs : this.signReservation.originals();
            this.restoreOffhand(originals);
            if (this.signReservation != null) {
                this.signReservation = null;
                this.inputs.removeItemNoUpdate(FIRST_MATERIAL);
                this.inputs.removeItemNoUpdate(SECOND_MATERIAL);
                refundSignMaterials.accept(originals);
            }
            this.boundSource = ItemStack.EMPTY;
            this.reservedFromOffhand = ItemStack.EMPTY;
        }
    }

    private void restoreOffhand(Container materials) {
        if (this.reservedFromOffhand.isEmpty() || !this.player.isAlive()
                || this.player instanceof ServerPlayer server && server.hasDisconnected()) {
            return;
        }

        Inventory inventory = this.player.getInventory();
        ItemStack offhand = inventory.getItem(Inventory.SLOT_OFFHAND);
        if (!offhand.isEmpty() && !this.canStack.test(offhand, this.reservedFromOffhand)) {
            return;
        }
        int free = this.reservedFromOffhand.getMaxStackSize() - offhand.getCount();
        int remaining = Math.min(free, this.reservedFromOffhand.getCount());
        int restored = 0;
        for (int slot = 0; slot < materials.getContainerSize() && remaining > 0; slot++) {
            ItemStack material = materials.getItem(slot);
            if (!material.isEmpty() && this.canStack.test(material, this.reservedFromOffhand)) {
                int count = Math.min(remaining, material.getCount());
                restored += materials.removeItem(slot, count).getCount();
                remaining -= count;
            }
        }
        if (restored > 0) {
            inventory.setItem(Inventory.SLOT_OFFHAND, this.reservedFromOffhand.copyWithCount(offhand.getCount() + restored));
            inventory.setChanged();
            this.syncOffhand.run();
        }
    }

    private enum Hint {
        NONE(null),
        NO_SIGN("no_sign"),
        NO_DICE("no_dice"),
        SIGN_AWAKENED("sign_awakened"),
        DICE_MAXED("max_star"),
        MATERIALS_MISSING("materials_missing"),
        MANUAL_INPUTS("manual_inputs"),
        EQUIPMENT_CHANGED("equipment_changed"),
        POTENTIAL_MATERIAL_MISSING("potential_material_missing"),
        SIGN_MAXED("sign_max_level"),
        ADDON_CUSTOM(null);

        private static final Hint[] BY_ID = values();
        private final String fullKey;
        private final Component text;

        Hint(String key) {
            this.fullKey = key == null ? null : "gui.astral_dice.astral_anvil." + key;
            this.text = this.fullKey == null ? null : Component.translatable(this.fullKey);
        }

        static Hint byKey(String key) {
            if (key == null) {
                return null;
            }
            for (Hint hint : BY_ID) {
                if (key.equals(hint.fullKey)) {
                    return hint;
                }
            }
            return null;
        }
    }
}
