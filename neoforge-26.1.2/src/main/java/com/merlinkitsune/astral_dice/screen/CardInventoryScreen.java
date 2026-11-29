package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 卡牌栏界面。
 *
 * <p><b>26.1.2 迁移说明</b>(GUI 全面改为「extract → render state」模型):
 * <ul>
 *   <li>{@code imageWidth/imageHeight} 变为 {@code protected final},只能经
 *       {@code super(menu, inv, title, width, height)} 传入;</li>
 *   <li>{@code renderBg(...)} → {@code extractBackground(GuiGraphicsExtractor, int, int, float)},
 *       {@code renderLabels(...)} → {@code extractLabels(GuiGraphicsExtractor, int, int)},
 *       {@code render(...)} → {@code extractRenderState(GuiGraphicsExtractor, int, int, float)}
 *       (tooltip 已由父类在 extractRenderState 内处理,不再手动调用 renderTooltip);</li>
 *   <li>{@code renderItem/renderItemDecorations} → {@code item/itemDecorations};</li>
 *   <li>{@code blit(Identifier, ...)} 需要 {@code RenderPipeline} 首参(原版 GUI 一律
 *       {@code RenderPipelines.GUI_TEXTURED});</li>
 *   <li>{@code mouseClicked(double,double,int)} → {@code mouseClicked(MouseButtonEvent, boolean)}
 *       —— 坐标与按键从事件对象取({@code MouseButtonEvent#x()/y()/button()}),Shift 状态走
 *       {@code event.hasShiftDown()}。</li>
 * </ul>
 */
public class CardInventoryScreen extends AbstractContainerScreen<CardInventoryMenu> {
    private static final int GUI_WIDTH = 168;
    private static final int GUI_HEIGHT = 124;

    // 不同星级骰子对应的卡牌选择界面背景
    private static final String[] GUI_TEXTURES_BY_STAR = {
            "textures/gui/card_inventory_0.png",
            "textures/gui/card_inventory_1.png",
            "textures/gui/card_inventory_2.png",
            "textures/gui/card_inventory_3.png"
    };

    // 费用点数槽(亮线上方的两个深色槽,左对齐绘制)
    private static final int COST_ATTACK_X = 8;
    private static final int COST_DEFENSE_X = 45;
    private static final int COST_Y = 43;
    private static final int COST_HEIGHT = 6;



    // 总攻击/防御力显示(右侧,与格子水平居中)
    private static final int TOTAL_ATTACK_X = 136;
    private static final int TOTAL_ATTACK_Y = 7;
    private static final int TOTAL_DEFENSE_X = 136;
    private static final int TOTAL_DEFENSE_Y = 25;
    private static final int ATTACK_TEXT_COLOR = 0xFFFF5555;
    private static final int DEFENSE_TEXT_COLOR = 0xFF55AAFF;

    // 卡牌选择器(下方棋盘格区域)
    private static final int SELECTOR_LEFT_X = 8;
    private static final int SELECTOR_RIGHT_X = 90;
    private static final int SELECTOR_ROW_Y = 56;
    private static final int SELECTOR_ROW_SPACING = 18;
    private static final int SELECTOR_VISIBLE_ROWS = CardInventoryMenu.SELECTOR_VISIBLE_ROWS;
    private static final int SELECTOR_COLUMNS = CardInventoryMenu.SELECTOR_COLUMNS;
    private static final int SELECTOR_COL_SPACING = 18;

    public CardInventoryScreen(CardInventoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, GUI_WIDTH, GUI_HEIGHT);
        this.titleLabelX = -10000;
        this.titleLabelY = -10000;
        this.inventoryLabelY = -10000;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        // 背景暗化（2026-11-06 用户裁决，各线统一）：本类整体覆写了 extractBackground 且不调 super，
        //   原版容器屏那条「只压透明暗化渐变」的路径不会发生 ⇒ 这里显式补一次；模糊按裁决不做。
        this.extractTransparentBackground(guiGraphics);
        int x = this.leftPos;
        int y = this.topPos;

        // 按当前骰子星级(0-3,超出取最近档)选择界面背景
        int star = Math.max(0, Math.min(3, this.menu.getStarLevel()));
        Identifier texture = Identifier.fromNamespaceAndPath(AstralDiceMod.MODID,
                GUI_TEXTURES_BY_STAR[star]);
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, GUI_WIDTH, GUI_HEIGHT, GUI_WIDTH, GUI_HEIGHT);

        // 费用点数:按当前骰子星级对应的最大点数显示
        int atkMax = Math.max(0, this.menu.getMaxAttackCost());
        int atkUsed = Math.max(0, Math.min(this.menu.getUsedAttackCost(), atkMax));
        blitCost(guiGraphics, x + COST_ATTACK_X, y + COST_Y, costTexture("attack", atkMax, atkUsed), costWidth(atkMax));

        int defMax = Math.max(0, this.menu.getMaxDefenseCost());
        int defUsed = Math.max(0, Math.min(this.menu.getUsedDefenseCost(), defMax));
        blitCost(guiGraphics, x + COST_DEFENSE_X, y + COST_Y, costTexture("defense", defMax, defUsed), costWidth(defMax));

        // 总攻击/防御力范围:右侧,红/蓝区分,与格子水平居中
        guiGraphics.text(this.font, this.menu.getDisplayAttackMin() + "-" + this.menu.getDisplayAttackMax(),
                x + TOTAL_ATTACK_X, y + TOTAL_ATTACK_Y, ATTACK_TEXT_COLOR, true);
        guiGraphics.text(this.font, this.menu.getDisplayDefenseMin() + "-" + this.menu.getDisplayDefenseMax(),
                x + TOTAL_DEFENSE_X, y + TOTAL_DEFENSE_Y, DEFENSE_TEXT_COLOR, true);

        // 卡牌选择器:攻击左列 / 防御右列,按物品栏顺序,不堆叠,支持滚动
        int offset = this.menu.getSelectorScrollOffset();
        renderSelectorGrid(guiGraphics, x, y, this.menu.getAttackSelectorSlots(), offset, SELECTOR_LEFT_X);
        renderSelectorGrid(guiGraphics, x, y, this.menu.getDefenseSelectorSlots(), offset, SELECTOR_RIGHT_X);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        // 新界面不绘制标题/物品栏文字,避免遮挡贴图
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        // 父类内部会依次走 extractBackground / extractSlots / extractLabels / extractTooltip
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        // 骰神赐福期间卡牌栏锁定:界面下方(选择区域以外)显示红色提醒文字
        if (this.minecraft.player != null && this.minecraft.player.hasEffect(ModEffects.DICE_BLESSING)) {
            Component msg = Component.translatable("gui.astral_dice.card_inventory.locked");
            int textWidth = this.font.width(msg);
            guiGraphics.text(this.font, msg,
                    this.leftPos + (GUI_WIDTH - textWidth) / 2, this.topPos + GUI_HEIGHT - 11, 0xFFFF5555, true);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        // 骰神赐福期间禁止插入/移除卡牌(与服务端锁定一致,客户端直接忽略点击)
        if (this.minecraft.player != null && this.minecraft.player.hasEffect(ModEffects.DICE_BLESSING)) {
            return true;
        }

        // 点击下方卡牌存放区域:若当前手持卡牌,则放回物品栏
        if (!this.menu.getCarried().isEmpty() && isInSelectorArea(mouseX, mouseY)) {
            Slot empty = this.menu.getFirstEmptyInventorySlot();
            if (empty != null) {
                this.slotClicked(empty, empty.index, 0, ContainerInput.PICKUP);
                return true;
            }
        }

        // 右键装备槽走原版点击；槽位以外的右键仍可取消选择。
        if (button == 1 && !this.menu.getCarried().isEmpty() && !isOverCardSlot(mouseX, mouseY)) {
            Slot empty = this.menu.getFirstEmptyInventorySlot();
            if (empty != null) {
                this.slotClicked(empty, empty.index, 0, ContainerInput.PICKUP);
                return true;
            }
        }

        if (button == 0 || button == 1) {
            Slot selectorSlot = getSelectorSlotAt(mouseX, mouseY);
            if (selectorSlot != null) {
                ContainerInput type = event.hasShiftDown() ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
                this.slotClicked(selectorSlot, selectorSlot.index, button, type);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (isInSelectorArea(mouseX, mouseY)) {
            this.menu.scrollSelector(verticalAmount > 0 ? -1 : 1);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    // 3 列网格:同一侧(攻击/防御)的卡牌按 3 列排布,按行滚动
    private void renderSelectorGrid(GuiGraphicsExtractor guiGraphics, int guiX, int guiY, List<Slot> slots, int offset, int colStartX) {
        for (int i = 0; i < slots.size(); i++) {
            int row = i / SELECTOR_COLUMNS - offset;
            if (row < 0 || row >= SELECTOR_VISIBLE_ROWS) continue;
            int col = i % SELECTOR_COLUMNS;
            int sx = guiX + colStartX + col * SELECTOR_COL_SPACING;
            int sy = guiY + SELECTOR_ROW_Y + row * SELECTOR_ROW_SPACING;
            ItemStack stack = slots.get(i).getItem();
            if (!stack.isEmpty()) {
                // 26.1.2:renderItem/renderItemDecorations → item/itemDecorations
                guiGraphics.item(stack, sx, sy);
                guiGraphics.itemDecorations(this.font, stack, sx, sy);
            }
        }
    }

    private boolean isOverCardSlot(double mouseX, double mouseY) {
        for (int i = 0; i < this.menu.getCardSlots(); i++) {
            Slot slot = this.menu.slots.get(i);
            if (isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY)) return true;
        }
        return false;
    }

    private boolean isInSelectorArea(double mouseX, double mouseY) {
        return mouseX >= this.leftPos && mouseX < this.leftPos + GUI_WIDTH
                && mouseY >= this.topPos + SELECTOR_ROW_Y
                && mouseY < this.topPos + SELECTOR_ROW_Y + SELECTOR_VISIBLE_ROWS * SELECTOR_ROW_SPACING;
    }

    private Slot getSelectorSlotAt(double mouseX, double mouseY) {
        if (!isInSelectorArea(mouseX, mouseY)) return null;
        int localX = (int) (mouseX - this.leftPos);
        int localY = (int) (mouseY - this.topPos);
        boolean defense = localX >= SELECTOR_RIGHT_X;
        int colX = defense ? SELECTOR_RIGHT_X : SELECTOR_LEFT_X;
        if (localX < colX || localX >= colX + SELECTOR_COLUMNS * SELECTOR_COL_SPACING) return null;
        int col = (localX - colX) / SELECTOR_COL_SPACING;
        if (col >= SELECTOR_COLUMNS) return null;
        int row = (localY - SELECTOR_ROW_Y) / SELECTOR_ROW_SPACING;
        if (row < 0) return null;
        int index = (row + this.menu.getSelectorScrollOffset()) * SELECTOR_COLUMNS + col;
        List<Slot> slots = defense ? this.menu.getDefenseSelectorSlots() : this.menu.getAttackSelectorSlots();
        if (index >= 0 && index < slots.size()) {
            return slots.get(index);
        }
        return null;
    }

    private void blitCost(GuiGraphicsExtractor guiGraphics, int x, int y, Identifier texture, int width) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, width, COST_HEIGHT, width, COST_HEIGHT);
    }

    private int costWidth(int maxCost) {
        return switch (maxCost) {
            case 3 -> 16;
            case 4 -> 21;
            case 5 -> 26;
            default -> 31;
        };
    }

    private Identifier costTexture(String side, int maxCost, int used) {
        return Identifier.fromNamespaceAndPath(AstralDiceMod.MODID,
                "textures/gui/cost/cost_" + side + "_" + maxCost + "_" + used + ".png");
    }
}
