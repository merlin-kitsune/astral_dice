package com.merlinkitsune.astral_dice.client.guide;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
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
        private static final ResourceLocation PAGE = ResourceLocation.parse("astral_dice:dynamic/mimi_design");

        static void replace(ScreenEvent.Opening event) {
            var original = event.getNewScreen();
            var screen = MimiGuide.open(original, Reader::new);
            if (screen != original) event.setNewScreen(screen);
        }

        Reader(BookEntry entry) throws Exception {
            super(entry, file -> Minecraft.getInstance().getResourceManager().open(ResourceLocation.parse(
                    file.equals("unifont.zip") ? "minecraft:font/unifont.zip" : "astral_dice:mimi/" + file)),
                    id -> BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("astral_dice:" + id)));
        }

        @Override protected DynamicTexture allocate(int width, int height) {
            var texture = new DynamicTexture(width, height, false);
            minecraft.getTextureManager().register(PAGE, texture);
            return texture;
        }

        @Override protected void transfer(DynamicTexture texture, int[] pixels) {
            var image = texture.getPixels();
            int i = 0;
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int c = pixels[i++];
                    image.setPixelRGBA(x, y, (c & 0xff00ff00) | ((c & 255) << 16) | ((c >>> 16) & 255));
                }
            }
        }

        @Override protected void release() {
            minecraft.getTextureManager().release(PAGE);
        }

        @Override public void render(GuiGraphics gfx, int x, int y, float tick) {
            var window = minecraft.getWindow();
            int w = window.getGuiScaledWidth(), h = window.getGuiScaledHeight();
            var v = view(w, h);
            prepare();
            gfx.fill(0, 0, w, h, 0x880b0710);
            gfx.pose().pushPose();
            gfx.pose().translate(v.x(), v.y(), 0);
            gfx.pose().scale(v.w() / MimiPages.WIDTH, v.h() / MimiPages.HEIGHT, 1);
            gfx.blit(PAGE, 0, 0, 0f, 0f, MimiPages.WIDTH, MimiPages.HEIGHT, MimiPages.WIDTH, MimiPages.HEIGHT);
            gfx.pose().popPose();
            var tip = hover(v, x, y);
            if (tip != null) gfx.renderTooltip(font, tip, x, y);
        }

        @Override public boolean mouseClickedScaled(double x, double y, int button) {
            return click(x, y, button);
        }

        @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
            return scroll(vertical);
        }

        @Override public boolean keyPressed(int code, int scan, int modifiers) {
            return key(code, modifiers,
                    minecraft.options.keyInventory.isActiveAndMatches(InputConstants.getKey(code, scan)));
        }

        @Override public boolean charTyped(char c, int modifiers) {
            return type(c);
        }
    }
}
