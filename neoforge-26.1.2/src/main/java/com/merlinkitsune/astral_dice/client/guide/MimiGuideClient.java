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

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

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
            super(entry, new GuideSourceReader(), id -> {
                String full = id.indexOf(':') >= 0 ? id : "astral_dice:" + id;
                Identifier rl = Identifier.tryParse(full);
                return rl == null ? Optional.empty() : BuiltInRegistries.ITEM.getOptional(rl);
            });
        }

        private static final class GuideSourceReader implements MimiBook.Source {
            @Override
            public InputStream open(String name) throws IOException {
                if (name.equals("unifont.zip")) return openExact("minecraft:font/unifont.zip");
                if (name.indexOf(':') >= 0) return openExact(name);
                return openExact("astral_dice:mimi/" + name);
            }

            @Override
            public InputStream open(String namespace, String path) throws IOException {
                if (path == null || path.isBlank()) throw new IOException("Empty guide resource path");
                if (path.equals("unifont.zip") && (namespace == null || namespace.isBlank()
                        || namespace.equals("astral_dice") || namespace.equals("minecraft"))) {
                    return openExact("minecraft:font/unifont.zip");
                }
                if (namespace == null || namespace.isBlank() || namespace.equals("astral_dice")) {
                    if (path.indexOf(':') >= 0) return openExact(path);
                    boolean direct = path.startsWith("mimi/") || path.startsWith("textures/") || path.startsWith("font/");
                    return openExact("astral_dice:" + (direct ? path : "mimi/" + path));
                }
                if (path.indexOf(':') >= 0) return openExact(path);
                return openExact(namespace + ":" + path);
            }

            private static InputStream openExact(String id) throws IOException {
                Identifier rl = Identifier.tryParse(id);
                if (rl == null) throw new IOException("Invalid guide resource id: " + id);
                return Minecraft.getInstance().getResourceManager().open(rl);
            }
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
