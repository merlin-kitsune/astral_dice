package com.merlinkitsune.astral_dice.compat.jei;

import com.merlinkitsune.astral_dice.screen.AddonAnvilRegistry;
import com.merlinkitsune.starengine.api.astral.anvil.AnvilJeiEntry;
import com.merlinkitsune.starengine.api.astral.anvil.AnvilUpgradeHandler;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;

/**
 * 星愿铁砧界面的 JEI 配方跳转桥。
 *
 * <p>本类刻意不引用任何 JEI 类型：未安装 JEI 时 {@code AstralAnvilScreen} 仍可安全加载，
 * {@link #showRecipes(ItemStack)} 直接返回 {@code false}。JEI 插件只在
 * {@code onRuntimeAvailable} 中注入 opener，运行时卸载时清空。
 */
public final class AstralAnvilJeiBridge {

    private static volatile Consumer<ItemStack> recipeOpener;

    private AstralAnvilJeiBridge() {
    }

    public static void setRecipeOpener(Consumer<ItemStack> opener) {
        recipeOpener = opener;
    }

    public static boolean isAvailable() {
        return recipeOpener != null;
    }

    /**
     * 让 JEI 打开指定物品的配方页；空栈表示列出全部配方。返回是否真的调用了 JEI。
     */
    public static boolean showRecipes(ItemStack stack) {
        Consumer<ItemStack> opener = recipeOpener;
        if (opener == null || stack == null) {
            return false;
        }
        opener.accept(stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        return true;
    }

    /** Returns all JEI display entries contributed by registered addon anvil upgrade handlers. */
    public static List<AnvilJeiEntry> addonEntries() {
        List<AnvilJeiEntry> entries = new ArrayList<>();
        for (AnvilUpgradeHandler handler : AddonAnvilRegistry.all().values()) {
            List<AnvilJeiEntry> contributed = handler.jeiEntries();
            if (contributed != null && !contributed.isEmpty()) {
                for (AnvilJeiEntry entry : contributed) {
                    if (entry != null) {
                        entries.add(entry);
                    }
                }
            }
        }
        return List.copyOf(entries);
    }

    /** Returns addon JEI display entries whose input item matches the given stack (or all if empty). */
    public static List<AnvilJeiEntry> addonEntriesFor(ItemStack input) {
        List<AnvilJeiEntry> all = addonEntries();
        if (input == null || input.isEmpty()) {
            return all;
        }
        List<AnvilJeiEntry> matched = new ArrayList<>();
        for (AnvilJeiEntry entry : all) {
            if (!entry.input().isEmpty() && entry.input().is(input.getItem())) {
                matched.add(entry);
            }
        }
        return List.copyOf(matched);
    }
}
