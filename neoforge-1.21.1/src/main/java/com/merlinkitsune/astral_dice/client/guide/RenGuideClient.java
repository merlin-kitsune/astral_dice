package com.merlinkitsune.astral_dice.client.guide;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.client.KeyBindingSetup;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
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
    private static final class Reader extends RenGuide<ResourceLocation> {
        static void replace(ScreenEvent.Opening event) {
            var original = event.getNewScreen();
            var screen = RenGuide.open(original, Reader::new);
            if (screen != original) event.setNewScreen(screen);
        }

        Reader(BookEntry entry) {
            super(entry, ResourceLocation::parse, KeyBindingSetup.OPEN_CARD_INVENTORY_KEY,
                    KeyBindingSetup.ACTIVATE_SIGN_KEY);
        }

        @Override
        public void render(GuiGraphics gfx, int x, int y, float tick) {
            var window = minecraft.getWindow();
            int w = window.getGuiScaledWidth(), h = window.getGuiScaledHeight();
            View v = view(w, h);
            gfx.fill(0, 0, w, h, 0x880B0710);
            gfx.blit(leftTexture(), v.x(), v.y(), 0f, 0f, v.half(), v.height(), v.half(), v.height());
            gfx.blit(rightTexture(), v.x() + v.half(), v.y(), 0f, 0f, v.half(), v.height(), v.half(), v.height());
            drawCaptions(v, (text, left, top, scale, color) -> {
                gfx.pose().pushPose();
                gfx.pose().translate(left, top, 0);
                gfx.pose().scale(scale, scale, 1);
                gfx.drawString(font, text, 0, 0, color, false);
                gfx.pose().popPose();
            });
            Link link = hover(v, x, y);
            if (link != null) gfx.renderTooltip(font, label(link), x, y);
        }

        @Override
        public boolean mouseClickedScaled(double x, double y, int button) {
            return click(x, y, button);
        }

        @Override
        public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
            return scroll(vertical);
        }

        @Override
        public boolean keyPressed(int code, int scan, int modifiers) {
            var inventory = minecraft.options.keyInventory;
            if (key(code, inventory.isActiveAndMatches(InputConstants.getKey(code, scan)))) return true;
            // Patchouli also checks the bare key, even if its configured modifier is missing.
            return !inventory.matches(code, scan) && super.keyPressed(code, scan, modifiers);
        }
    }
}
