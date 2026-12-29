package com.merlinkitsune.astral_dice.compat.jei;

import com.merlinkitsune.astral_dice.init.CreativeItemOrder;
import com.merlinkitsune.astral_dice.research.ResearchTopic;
import com.merlinkitsune.astral_dice.shop.AddonChipRegistry;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import com.merlinkitsune.astral_dice.shop.ChipShopCatalog;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class ChipShopJeiRecipes {
    private ChipShopJeiRecipes() {}

    /** 只排列 JEI 的可售副本。数据包新增的筹码按池内相对顺序排在末尾。 */
    public static List<Item> sellableChips() {
        List<Item> chips = new ArrayList<>();
        for (ChipShopCatalog.Entry entry : ChipShopCatalog.entries()) {
            Item item = entry.item();
            if (item != null && item != Items.AIR) {
                chips.add(item);
            }
        }
        Map<Item, Integer> positions = new IdentityHashMap<>();
        CreativeItemOrder.addChips(item -> positions.put(item, positions.size()));
        chips.sort(Comparator.comparingInt(item -> positions.getOrDefault(item, Integer.MAX_VALUE)));
        return chips;
    }

    /** 返回筹码对应的研究课题（通用筹码返回 null）。 */
    public static ResearchTopic topicFor(Item chip) {
        if (chip == null || chip == Items.AIR) {
            return null;
        }
        ChipResearch required = ChipResearch.required(chip);
        if (required == null && AddonChipRegistry.isAdvanced(chip)) {
            required = ChipResearch.ADVANCED;
        }
        if (required == null) {
            return null;
        }
        for (ResearchTopic topic : ResearchTopic.ALL) {
            if (topic.permission == required) {
                return topic;
            }
        }
        return null;
    }

    /** 拼接该课题的各子任务简称（如「合成提交 · 双向交易 · 收集勘探」）。 */
    public static Component taskKinds(ResearchTopic topic) {
        MutableComponent result = Component.empty();
        for (int i = 0; i < topic.jobs(); i++) {
            if (i > 0) {
                result.append(" · ");
            }
            result.append(Component.translatable("terminal.astral_dice." + topic.id() + ".task." + i + ".kind"));
        }
        return result;
    }
}
