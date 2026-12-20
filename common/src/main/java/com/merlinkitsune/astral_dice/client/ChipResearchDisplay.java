package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.shop.ChipResearch;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class ChipResearchDisplay {
    private ChipResearchDisplay() {}

    public static boolean hidden(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Minecraft client = Minecraft.getInstance();
        // The integrated server shares these item classes, but never the local viewer's permissions.
        return client != null && client.isSameThread() && client.player != null
                && ChipResearch.locked(client.player, stack);
    }

    public static Component name() {
        return Component.literal("XXXXXXXX").withStyle(ChatFormatting.OBFUSCATED);
    }

    public static List<Component> tooltip() {
        // Fixed dummy text also hides custom names, translation keys and advanced tooltips.
        List<Component> lines = new ArrayList<>();
        lines.add(name());
        lines.add(Component.literal("XXXXXXXXXXXX").withStyle(ChatFormatting.GRAY, ChatFormatting.OBFUSCATED));
        return lines;
    }
}
