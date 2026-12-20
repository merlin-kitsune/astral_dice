package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.compat.jei.AstralAnvilJeiBridge;
import com.merlinkitsune.astral_dice.item.DiceStarUpgrade;
import com.merlinkitsune.astral_dice.item.sign.SignLevelUpgrade;
import com.merlinkitsune.astral_dice.item.sign.SignPotentialUpgrade;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import static com.merlinkitsune.astral_dice.screen.AstralAnvilControls.*;

public class AstralAnvilScreen extends AbstractContainerScreen<AstralAnvilMenu> {
    private static final ResourceLocation BACKGROUND = texture("astral_anvil");
    private static final ResourceLocation SWITCH_IDLE = texture("astral_anvil_switch_1");
    private static final ResourceLocation SWITCH_SIGN = texture("astral_anvil_switch_2");
    private static final ResourceLocation SWITCH_DICE = texture("astral_anvil_switch_3");
    private static final ResourceLocation ERROR_TEXTURE = new ResourceLocation("minecraft", "textures/gui/container/anvil.png");

    private static final Component TITLE = Component.translatable("container.astral_dice.astral_anvil");
    private static final Component RECIPE_TOOLTIP = Component.translatable("gui.astral_dice.astral_anvil.show_recipes");
    private static final Component SIGN_TOOLTIP = Component.translatable("gui.astral_dice.astral_anvil.bind_sign");
    private static final Component DICE_TOOLTIP = Component.translatable("gui.astral_dice.astral_anvil.bind_dice");

    private final AstralAnvilControls controls = new AstralAnvilControls();
    private boolean handledPress;

    public AstralAnvilScreen(AstralAnvilMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    private static ResourceLocation texture(String file) {
        return new ResourceLocation(AstralDiceMod.MODID, "textures/gui/shop/" + file + ".png");
    }

    private ResourceLocation switchTexture() {
        return switch (this.menu.bindingSelection()) {
            case AstralAnvilUpgrade.SIGN -> SWITCH_SIGN;
            case AstralAnvilUpgrade.DICE -> SWITCH_DICE;
            default -> SWITCH_IDLE;
        };
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(BACKGROUND, this.leftPos, this.topPos, 0.0F, 0.0F,
                this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
        graphics.blit(this.switchTexture(), this.leftPos + SWITCH_X, this.topPos + SWITCH_Y, 0.0F, 0.0F,
                SWITCH_WIDTH, SWITCH_HEIGHT, SWITCH_WIDTH, SWITCH_HEIGHT);
        if (this.hasInvalidInput()) {
            graphics.blit(ERROR_TEXTURE, this.leftPos + 103, this.topPos + 36, 176, 0, 28, 21);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawCenteredString(this.font, TITLE, this.imageWidth / 2, TITLE_Y, 0xFFFFD700);
        Component line = this.hintLine();
        if (line == null) {
            return;
        }
        int width = this.font.width(line);
        float scale = Math.min(1.0F, (HINT_RIGHT - HINT_LEFT) / (float) width);
        int x = HINT_RIGHT - Math.round(width * scale);
        graphics.fill(x - 2, HINT_Y - 2, HINT_RIGHT + 1, HINT_Y + 10, 0x4F000000);
        graphics.pose().pushPose();
        graphics.pose().translate(HINT_RIGHT, HINT_Y, 0);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.drawString(this.font, line, -width, 0, this.hintColor(), false);
        graphics.pose().popPose();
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
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double x = mouseX - this.leftPos;
        double y = mouseY - this.topPos;
        if (button == 0) {
            int selected = buttonAt(x, y);
            if (selected != 0) {
                this.controls.reset();
                return this.sendButton(selected);
            }
            if (isOverResult(x, y) && !hasShiftDown()) {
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
                return super.mouseClicked(mouseX, mouseY, button);
            }
            if (isOverRecipeArrow(x, y) && this.showRecipe()) {
                this.controls.reset();
                return true;
            }
        }
        this.controls.reset();
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && this.handledPress) {
            this.handledPress = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private boolean sendButton(int id) {
        if (this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
        this.handledPress = true;
        return true;
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        Component tooltip = this.tooltipAt(mouseX - this.leftPos, mouseY - this.topPos);
        if (tooltip != null) {
            graphics.renderTooltip(this.font, tooltip, mouseX, mouseY);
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
        ItemStack input = this.menu.getSlot(AstralAnvilMenu.INPUT_SLOT).getItem();
        return AstralAnvilJeiBridge.showRecipes(
                DiceStarUpgrade.isDice(input) || SignLevelUpgrade.isSign(input) ? input : ItemStack.EMPTY);
    }

    private boolean hasInvalidInput() {
        return !this.menu.getSlot(AstralAnvilMenu.RESULT_SLOT).hasItem()
                && (this.menu.getSlot(AstralAnvilMenu.INPUT_SLOT).hasItem()
                || this.menu.getSlot(AstralAnvilMenu.MATERIAL_SLOT_FIRST).hasItem()
                || this.menu.getSlot(AstralAnvilMenu.MATERIAL_SLOT_SECOND).hasItem());
    }
}
