package com.merlinkitsune.astral_dice.client.guide;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import vazkii.patchouli.client.book.BookEntry;

@EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public final class MimiGuideClient {
    @SubscribeEvent
    public static void onOpening(ScreenEvent.Opening event) {
        if (ModList.get().isLoaded("patchouli")) Reader.replace(event);
    }

    private static final class Reader extends MimiGuide {
        private static final Identifier PAGE = Identifier.parse("astral_dice:dynamic/mimi_design");

        static void replace(ScreenEvent.Opening event) {
            var original = event.getNewScreen();
            var screen = MimiGuide.open(original, Reader::new);
            if (screen != original) event.setNewScreen(screen);
        }

        Reader(BookEntry entry) throws Exception {
            super(entry, file -> Minecraft.getInstance().getResourceManager().open(Identifier.parse(
                    file.equals("unifont.zip") ? "minecraft:font/unifont.zip" : "astral_dice:mimi/" + file)),
                    id -> BuiltInRegistries.ITEM.getOptional(Identifier.parse("astral_dice:" + id)));
        }

        @Override protected DynamicTexture allocate(int width, int height) {
            var texture = new DynamicTexture("Mimi design notes", width, height, false);
            minecraft.getTextureManager().register(PAGE, texture);
            return texture;
        }

        @Override protected void transfer(DynamicTexture texture, int[] pixels) {
            var image = texture.getPixels();
            int i = 0;
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    image.setPixel(x, y, pixels[i++]);
                }
            }
        }

        @Override protected void release() {
            minecraft.getTextureManager().release(PAGE);
        }

        @Override public void extractRenderState(GuiGraphicsExtractor gfx, int x, int y, float tick) {
            var window = minecraft.getWindow();
            int w = window.getGuiScaledWidth(), h = window.getGuiScaledHeight();
            var v = view(w, h);
            prepare();
            gfx.fill(0, 0, w, h, 0x880b0710);
            gfx.pose().pushMatrix();
            gfx.pose().translate(v.x(), v.y());
            gfx.pose().scale(v.w() / MimiPages.WIDTH, v.h() / MimiPages.HEIGHT);
            gfx.blit(RenderPipelines.GUI_TEXTURED, PAGE, 0, 0, 0f, 0f, MimiPages.WIDTH, MimiPages.HEIGHT, MimiPages.WIDTH, MimiPages.HEIGHT);
            gfx.pose().popMatrix();
            var tip = hover(v, x, y);
            if (tip != null) gfx.setTooltipForNextFrame(font, tip, x, y);
        }

        @Override public boolean mouseClickedScaled(MouseButtonEvent event, boolean doubleClick) {
            return click(event.x(), event.y(), event.button());
        }

        @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
            return scroll(vertical);
        }

        @Override public boolean keyPressed(KeyEvent event) {
            return key(event.key(), event.modifiers(),
                    minecraft.options.keyInventory.isActiveAndMatches(InputConstants.getKey(event)));
        }

        @Override public boolean charTyped(CharacterEvent event) {
            return type(event.codepoint());
        }
    }
}
