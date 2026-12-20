package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/** The card frames, card faces and confirmation button shared by both card selectors. */
final class CardChoiceRenderer {
    static final int GUI_WIDTH = 176;

    /** 标题白字顶边（无标题带，直接画在面板顶部）。 */
    static final int TITLE_Y = 8;

    static final int CARD_Y = 24;
    static final int FRAME_W = 44;
    static final int FRAME_H = 61;
    /** 三卡 x 步进（与卡牌商店货架同值）。 */
    private static final int FRAME_PITCH = 46;
    private static final int FACE_SIZE = 38;
    private static final int FACE_X_OFF = 3;
    private static final int FACE_Y_OFF = 3;

    /** 名称框内区：x∈[3,40]（38px）、y∈[43,58]（16px）；文本超宽左右滚动，不缩放不截断。 */
    private static final int NAME_BOX_X0 = 3;
    private static final int NAME_BOX_W = 38;
    private static final int NAME_BOX_Y0 = 43;
    private static final int NAME_BOX_H = 16;
    private static final int NAME_CENTER_X_OFF = 22;
    private static final int NAME_Y_OFF = 47;
    private static final int NAME_HOLD_TICKS = 20;
    private static final int NAME_STEP_TICKS = 2;

    /** 确认按钮 51x22（fanny_skill_confirm.png / _highlight.png），居中于 176 宽面板。 */
    static final int CONFIRM_X = (GUI_WIDTH - 51) / 2;
    static final int CONFIRM_Y = 90;
    static final int CONFIRM_W = 51;
    static final int CONFIRM_H = 22;

    private static final int COLOR_WHITE = 0xFFFFFFFF;
    private static final int COLOR_GRAY = 0xFFB0B0B0;

    private static final Identifier FRAME = texture("shop_card.png");
    private static final Identifier FRAME_SELECTED = texture("shop_card_select.png");
    private static final Identifier CONFIRM = texture("fanny_skill_confirm.png");
    private static final Identifier CONFIRM_HOVERED = texture("fanny_skill_confirm_highlight.png");

    private final Map<Identifier, Boolean> faceCache = new HashMap<>();
    private int nameMarqueeTick;

    static int cardX(int index, int count) {
        int total = FRAME_W + FRAME_PITCH * (count - 1);
        return (GUI_WIDTH - total) / 2 + FRAME_PITCH * index;
    }

    void draw(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x, int y, boolean selected) {
        blit(graphics, selected ? FRAME_SELECTED : FRAME, x, y, FRAME_W, FRAME_H);
        if (!stack.isEmpty()) {
            drawCardFace(graphics, font, stack, x + FACE_X_OFF, y + FACE_Y_OFF);
            drawCardName(graphics, font, stack, x, y);
        }
    }

    static void drawConfirm(GuiGraphicsExtractor graphics, int x, int y, boolean hovered) {
        blit(graphics, hovered ? CONFIRM_HOVERED : CONFIRM, x, y, CONFIRM_W, CONFIRM_H);
    }

    private static void blit(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int w, int h) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, w, h, w, h);
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/gui/shop/" + name);
    }

    void clearCache() {
        this.faceCache.clear();
    }

    void tick() {
        this.nameMarqueeTick++;
    }

    /** 卡面：astral_dice:textures/gui/shop/card/(物品注册名).png，64x64 整体等比缩放到 38x38。 */
    private void drawCardFace(GuiGraphicsExtractor guiGraphics, Font font, ItemStack stack, int x, int y) {
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        Identifier face = Identifier.fromNamespaceAndPath(id.getNamespace(),
                "textures/gui/shop/card/" + id.getPath() + ".png");
        if (!faceExists(face)) {
            guiGraphics.fill(x, y, x + FACE_SIZE, y + FACE_SIZE, 0x66000000);
            guiGraphics.centeredText(font, "?", x + FACE_SIZE / 2, y + FACE_SIZE / 2 - 4, COLOR_GRAY);
            return;
        }
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(x, y);
        float scale = FACE_SIZE / 64.0F;
        guiGraphics.pose().scale(scale, scale);
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, face, 0, 0, 0.0F, 0.0F, 64, 64, 64, 64);
        guiGraphics.pose().popMatrix();
    }

    private boolean faceExists(Identifier face) {
        return faceCache.computeIfAbsent(face, key ->
                Minecraft.getInstance().getResourceManager().getResource(key).isPresent());
    }

    /** 卡名（白字、无阴影）：≤38px 居中，>38px 左对齐 + 共享相位左右滚动，scissor 裁到名称框内区。 */
    private void drawCardName(GuiGraphicsExtractor guiGraphics, Font font, ItemStack stack, int frameX, int frameY) {
        String name = cardDisplayName(stack);
        int textWidth = font.width(name);
        int overflow = textWidth - NAME_BOX_W;
        guiGraphics.enableScissor(frameX + NAME_BOX_X0, frameY + NAME_BOX_Y0,
                frameX + NAME_BOX_X0 + NAME_BOX_W, frameY + NAME_BOX_Y0 + NAME_BOX_H);
        int drawX = overflow > 0
                ? frameX + NAME_BOX_X0 - marqueeOffset(overflow)
                : frameX + NAME_CENTER_X_OFF - textWidth / 2;
        guiGraphics.text(font, name, drawX, frameY + NAME_Y_OFF, COLOR_WHITE, false);
        guiGraphics.disableScissor();
    }

    private String cardDisplayName(ItemStack stack) {
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String shortKey = "item." + id.getNamespace() + "." + id.getPath() + ".short";
        Language language = Language.getInstance();
        if (language.has(shortKey)) {
            String shortName = language.getOrDefault(shortKey);
            if (!shortName.isEmpty()) {
                return shortName;
            }
        }
        return stack.getHoverName().getString();
    }

    private int marqueeOffset(int overflow) {
        if (overflow <= 0) {
            return 0;
        }
        int travel = overflow * NAME_STEP_TICKS;
        int cycle = 2 * (NAME_HOLD_TICKS + travel);
        int t = this.nameMarqueeTick % cycle;
        if (t < NAME_HOLD_TICKS) {
            return 0;
        }
        t -= NAME_HOLD_TICKS;
        if (t < travel) {
            return t / NAME_STEP_TICKS;
        }
        t -= travel;
        if (t < NAME_HOLD_TICKS) {
            return overflow;
        }
        t -= NAME_HOLD_TICKS;
        return overflow - t / NAME_STEP_TICKS;
    }
}
