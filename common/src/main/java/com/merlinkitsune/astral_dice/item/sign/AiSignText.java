package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.world.item.ItemStack;
import java.util.function.Consumer;

/** Values always come from the hovered stack, including the anvil's preview. */
public final class AiSignText {
    private AiSignText() {}
    @FunctionalInterface public interface Lines { void add(String key, Object... args); }

    private static String signId(ItemStack stack) {
        if (stack.getItem() instanceof DeepseekSignItem) return "deepseek";
        if (stack.getItem() instanceof ClaudeSignItem) return "claude";
        if (stack.getItem() instanceof GptSignItem) return "gpt";
        if (stack.getItem() instanceof GeminiSignItem) return "gemini";
        return null;
    }

    public static boolean isAiSign(ItemStack stack) {
        return signId(stack) != null;
    }

    public static void append(ItemStack stack, Consumer<String> active, Consumer<String> passive,
                              Lines description, Lines notes, Runnable gap) {
        String id = signId(stack);
        if (id == null) return;
        String key = "tooltip.astral_dice.sign." + id;
        boolean upgraded = SignLevelUpgrade.level(stack) >= SignSkillUpgrade.LEVEL;
        active.accept(key + ".active");
        switch (id) {
            case "deepseek" -> description.add(key + "_active", DeepseekSignItem.RANGE,
                    Outsourcing.advance(stack), Outsourcing.bonus(stack));
            case "claude" -> description.add(key + "_active", ClaudeSignItem.TARGET_RANGE,
                    ClaudeSignItem.BAN_RADIUS, upgraded ? "0:45" : "0:30", ClaudeSignItem.ALLY_PERMIT_RADIUS);
            case "gpt" -> description.add(key + "_active", GptSignItem.RANGE, DragonSkill.radius(stack));
            case "gemini" -> {
                description.add(key + "_active");
                if (upgraded) description.add(key + "_bright");
            }
        }
        passive.accept(key + ".passive");
        if ("gpt".equals(id)) description.add(key + "_passive", DragonSkill.max(stack));
        else if ("claude".equals(id)) {
            // The line renderer flattens component styles. Preserve research obfuscation.
            var name = new ItemStack(ModItems.PSYCHEDELIC_SEAFOOD_SOUP_CHIP.get()).getHoverName();
            description.add(key + "_passive", name.getStyle().isObfuscated() ? "§k" + name.getString() + "§7" : name.getString());
        } else description.add(key + "_passive");
        gap.run();
        if ("claude".equals(id)) notes.add(key + (upgraded ? "_permit_lv5" : "_permit"));
        notes.add(key + "_synergy");
    }

    public static void appendTokens(ItemStack stack, Lines notes, Runnable gap) {
        String id = signId(stack);
        if (id == null) return;
        gap.run();
        notes.add("tooltip.astral_dice.sign." + id + "_tokens");
    }
}
