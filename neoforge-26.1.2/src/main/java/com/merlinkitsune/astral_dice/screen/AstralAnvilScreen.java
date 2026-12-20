package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.compat.jei.AstralAnvilJeiBridge;
import com.merlinkitsune.astral_dice.item.DiceStarUpgrade;
import com.merlinkitsune.astral_dice.item.sign.SignLevelUpgrade;
import com.merlinkitsune.astral_dice.item.sign.SignPotentialUpgrade;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import static com.merlinkitsune.astral_dice.screen.AstralAnvilControls.*;

public class AstralAnvilScreen extends AbstractContainerScreen<AstralAnvilMenu> {
    private static final Identifier BACKGROUND = texture("astral_anvil");
    private static final Identifier SWITCH_IDLE = texture("astral_anvil_switch_1");
    private static final Identifier SWITCH_SIGN = texture("astral_anvil_switch_2");
    private static final Identifier SWITCH_DICE = texture("astral_anvil_switch_3");
    private static final Identifier ERROR_SPRITE = Identifier.withDefaultNamespace("container/anvil/error");

    private static final Component TITLE = Component.translatable("container.astral_dice.astral_anvil");
    private static final Component RECIPE_TOOLTIP = Component.translatable("gui.astral_dice.astral_anvil.show_recipes");
    private static final Component SIGN_TOOLTIP = Component.translatable("gui.astral_dice.astral_anvil.bind_sign");
    private static final Component DICE_TOOLTIP = Component.translatable("gui.astral_dice.astral_anvil.bind_dice");

    private final AstralAnvilControls controls = new AstralAnvilControls();
    private boolean handledPress;

    public AstralAnvilScreen(AstralAnvilMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166);
    }

    private static Identifier texture(String file) {
        return Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/gui/shop/" + file + ".png");
    }

    private Identifier switchTexture() {
        return switch (this.menu.bindingSelection()) {
            case AstralAnvilUpgrade.SIGN -> SWITCH_SIGN;
            case AstralAnvilUpgrade.DICE -> SWITCH_DICE;
            default -> SWITCH_IDLE;
        };
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        this.extractTransparentBackground(graphics);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, this.leftPos, this.topPos, 0.0F, 0.0F,
                this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
        graphics.blit(RenderPipelines.GUI_TEXTURED, this.switchTexture(), this.leftPos + SWITCH_X, this.topPos + SWITCH_Y, 0.0F, 0.0F,
                SWITCH_WIDTH, SWITCH_HEIGHT, SWITCH_WIDTH, SWITCH_HEIGHT);
        if (this.hasInvalidInput()) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ERROR_SPRITE, this.leftPos + 103, this.topPos + 36, 28, 21);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(this.font, TITLE, (this.imageWidth - this.font.width(TITLE)) / 2, TITLE_Y, 0xFFFFD700, false);
        Component line = this.hintLine();
        if (line == null) {
            return;
        }
        int width = this.font.width(line);
        float scale = Math.min(1.0F, (HINT_RIGHT - HINT_LEFT) / (float) width);
        int x = HINT_RIGHT - Math.round(width * scale);
        graphics.fill(x - 2, HINT_Y - 2, HINT_RIGHT + 1, HINT_Y + 10, 0x4F000000);
        graphics.pose().pushMatrix();
        graphics.pose().translate(HINT_RIGHT, HINT_Y);
        graphics.pose().scale(scale, scale);
        graphics.text(this.font, line, -width, 0, this.hintColor(), false);
        graphics.pose().popMatrix();
    }

    private Component hintLine() {
        Component hint = this.menu.getHint();
        if (hint != null) {
            return hint;
        }
        int cost = this.menu.getCost();
        if (cost <= 0) {
            return null;
        }
        return this.isTooExpensive()
                ? Component.translatable("container.repair.expensive")
                : Component.translatable("gui.astral_dice.astral_anvil.xp_levels", cost);
    }

    private int hintColor() {
        return this.menu.getHint() != null || this.isTooExpensive() || !this.menu.canAffordUpgrade()
                ? 0xFFFF6060 : 0xFF80FF20;
    }

    private boolean isTooExpensive() {
        return !this.menu.isBound() && this.menu.getCost() >= 40 && this.minecraft.player != null && !this.minecraft.player.getAbilities().instabuild;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double x = event.x() - this.leftPos;
        double y = event.y() - this.topPos;
        if (event.button() == 0) {
            int selected = buttonAt(x, y);
            if (selected != 0) {
                this.controls.reset();
                return this.sendButton(selected);
            }
            if (isOverResult(x, y) && !event.hasShiftDown()) {
                boolean bound = this.menu.isBound();
                int action = bound ? this.menu.bindingConfirmationButton() : AstralAnvilUpgrade.STORE_MANUAL_RESULT;
                if (this.controls.takeDoubleClick(action)) {
                    return this.sendButton(action);
                }
                if (this.menu.getSlot(AstralAnvilMenu.RESULT_SLOT).hasItem() && this.menu.canAffordUpgrade()
                        && (bound || this.menu.getCarried().isEmpty())) {
                    this.controls.armResult(action);
                }
                if (bound) {
                    this.handledPress = true;
                    return true;
                }
                return super.mouseClicked(event, doubleClick);
            }
            if (isOverRecipeArrow(x, y) && this.showRecipe()) {
                this.controls.reset();
                return true;
            }
        }
        this.controls.reset();
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0 && this.handledPress) {
            this.handledPress = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    private boolean sendButton(int id) {
        if (this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
        this.handledPress = true;
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        Component tooltip = this.tooltipAt(mouseX - this.leftPos, mouseY - this.topPos);
        if (tooltip != null) {
            graphics.setTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
        }
    }

    private Component tooltipAt(double x, double y) {
        int selected = buttonAt(x, y);
        if (selected != 0) {
            return selected == AstralAnvilUpgrade.SIGN ? SIGN_TOOLTIP : DICE_TOOLTIP;
        }
        if (isOverHint(x, y)) {
            return this.hintLine();
        }
        if (!isOverRecipeArrow(x, y)) {
            return null;
        }
        ItemStack input = this.menu.getSlot(AstralAnvilUpgrade.INPUT).getItem();
        if (SignPotentialUpgrade.canAwaken(input)) {
            return SignPotentialUpgrade.COST.description();
        }
        if (SignLevelUpgrade.isSign(input)) {
            SignLevelUpgrade.Cost cost = SignLevelUpgrade.nextCost(SignLevelUpgrade.level(input));
            if (cost != null) {
                return cost.description();
            }
        }
        return AstralAnvilJeiBridge.isAvailable() ? RECIPE_TOOLTIP : null;
    }

    private static boolean isOverRecipeArrow(double x, double y) {
        return x >= 108 && x < 131 && y >= 36 && y < 57;
    }

    private boolean showRecipe() {
        ItemStack input = this.menu.getSlot(AstralAnvilMenu.DICE_SLOT).getItem();
        return AstralAnvilJeiBridge.showRecipes(
                DiceStarUpgrade.isDice(input) || SignLevelUpgrade.isSign(input) ? input : ItemStack.EMPTY);
    }

    private boolean hasInvalidInput() {
        return !this.menu.getSlot(AstralAnvilMenu.RESULT_SLOT).hasItem()
                && (this.menu.getSlot(AstralAnvilMenu.DICE_SLOT).hasItem()
                || this.menu.getSlot(AstralAnvilMenu.MATERIAL_SLOT_1).hasItem()
                || this.menu.getSlot(AstralAnvilMenu.MATERIAL_SLOT_2).hasItem());
    }
}
