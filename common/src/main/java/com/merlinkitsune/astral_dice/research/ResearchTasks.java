package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.config.ModCommonConfig;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.research.ResearchJournal.Project;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;
import java.util.function.ToIntFunction;

import static com.merlinkitsune.astral_dice.research.ResearchTopic.ADVANCED;

public final class ResearchTasks {
    private ResearchTasks() {}

    public static void join(ServerPlayer player) {
        ResearchCombat.interrupt(player, true);
        ResearchJournal journal = ResearchJournal.of(player);
        if (journal.firstJoin() && ModCommonConfig.GIVE_PARTY_TERMINAL_ON_FIRST_JOIN.get()) {
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.PARTY_TERMINAL.get()));
        }
        checkLicenses(player);
        Project healing = active(player, ResearchTopic.HEALING);
        if (healing != null) ResearchFarm.reconcileLegacy(healing);
        Project starlight = active(player, ResearchTopic.STARLIGHT);
        if (starlight != null) ResearchTrade.reconcileLegacy(starlight);
        Project advanced = active(player, ADVANCED);
        if (advanced != null && !advanced.done(2) && advanced.progress(2) >= ADVANCED.goal(2)) {
            advanced.set("progress2", 0);
        }
    }

    static Project active(ServerPlayer player, ResearchTopic topic) {
        ResearchJournal journal = ResearchJournal.of(player);
        if (!PackResearch.terminalAllowed(topic) || !journal.accepted(topic) || journal.archived(topic) || topic.permission.unlocked(player)) return null;
        return journal.project(topic);
    }

    public static void checkLicenses(ServerPlayer player) {
        Project p = active(player, ADVANCED);
        if (p == null || p.done(1)) return;
        int count = 0;
        for (ResearchTopic t : ResearchTopic.ALL) {
            if (t != ADVANCED && t.permission.unlocked(player)) count++;
        }
        p.progress(1, count);
        if (count >= ADVANCED.goal(1)) p.finish(1);
    }

    public static void crafted(ServerPlayer player, ItemStack result) {
        if (result.isEmpty()) return;
        AddonResearch.INSTANCE.crafted(player, result);
    }

    public static int satisfiedCosts(Inventory inventory, ResearchTopic topic) {
        int satisfied = 0;
        for (var cost : topic.costs) {
            if (inventoryCount(inventory, cost) >= cost.count()) satisfied++;
        }
        return satisfied;
    }

    public static int inventoryCount(Inventory inventory, ResearchTopic.Cost cost) {
        int count = 0;
        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (cost.matches(stack)) count += stack.getCount();
        }
        return count;
    }

    static boolean pay(Project project, ToIntFunction<ResearchTopic.Cost> available, Consumer<ResearchTopic.Cost> take) {
        if (project == null || project.done(0)) return false;
        for (var cost : project.topic().costs) {
            if (available.applyAsInt(cost) < cost.count()) return false;
        }
        project.topic().costs.forEach(take);
        return project.finish(0);
    }

    /** All five bills contain distinct items. Check every stack before removing anything. */
    public static boolean submit(ServerPlayer player, ResearchTopic topic) {
        Project project = active(player, topic);
        Inventory inventory = player.getInventory();
        boolean paid = pay(project, cost -> inventoryCount(inventory, cost), cost -> {
            int needed = cost.count();
            for (int slot = 0; slot < 36 && needed > 0; slot++) {
                if (cost.matches(inventory.getItem(slot))) {
                    needed -= inventory.removeItem(slot, needed).getCount();
                }
            }
        });
        if (paid) inventory.setChanged();
        return paid;
    }
}
