package com.merlinkitsune.astral_dice.client.guide;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.client.KeyBindingSetup;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import vazkii.patchouli.client.book.BookEntry;

@EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public final class RenGuideClient {
    @SubscribeEvent
    public static void onOpening(ScreenEvent.Opening event) {
        if (ModList.get().isLoaded("patchouli")) Reader.replace(event);
    }

    // Keep Patchouli types out of the subscriber's signatures when the mod is absent.
    private static final class Reader extends RenGuide<Identifier> {
        static void replace(ScreenEvent.Opening event) {
            var original = event.getNewScreen();
            var screen = RenGuide.open(original, Reader::new);
            if (screen != original) event.setNewScreen(screen);
        }

        Reader(BookEntry entry) {
            super(entry, Identifier::parse, KeyBindingSetup.OPEN_CARD_INVENTORY_KEY,
                    KeyBindingSetup.ACTIVATE_SIGN_KEY);
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor gfx, int x, int y, float tick) {
            var window = minecraft.getWindow();
            int w = window.getGuiScaledWidth(), h = window.getGuiScaledHeight();
            View v = view(w, h);
            gfx.fill(0, 0, w, h, 0x880B0710);
            gfx.blit(RenderPipelines.GUI_TEXTURED, leftTexture(), v.x(), v.y(), 0f, 0f, v.half(), v.height(), v.half(), v.height());
            gfx.blit(RenderPipelines.GUI_TEXTURED, rightTexture(), v.x() + v.half(), v.y(), 0f, 0f, v.half(), v.height(), v.half(), v.height());
            drawCaptions(v, (text, left, top, scale, color) -> {
                gfx.pose().pushMatrix();
                gfx.pose().translate(left, top);
                gfx.pose().scale(scale, scale);
                gfx.text(font, text, 0, 0, color, false);
                gfx.pose().popMatrix();
            });
            Link link = hover(v, x, y);
            if (link != null) gfx.setTooltipForNextFrame(font, label(link), x, y);
        }

        @Override
        public boolean mouseClickedScaled(MouseButtonEvent event, boolean doubleClick) {
            return click(event.x(), event.y(), event.button());
        }

        @Override
        public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
            return scroll(vertical);
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            var inventory = minecraft.options.keyInventory;
            if (key(event.key(), inventory.isActiveAndMatches(InputConstants.getKey(event)))) return true;
            // Patchouli also checks the bare key, even if its configured modifier is missing.
            return !inventory.matches(event) && super.keyPressed(event);
        }
    }
}
