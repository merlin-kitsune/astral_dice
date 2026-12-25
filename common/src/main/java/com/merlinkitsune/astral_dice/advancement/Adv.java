package com.merlinkitsune.astral_dice.advancement;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.chip.BaseChipItem;
import com.merlinkitsune.astral_dice.item.chip.RecurrenceChipItem;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.item.sign.SignLevelUpgrade;
import com.merlinkitsune.astral_dice.platform.AstralDicePlatforms;
import com.merlinkitsune.astral_dice.research.ResearchJournal;
import com.merlinkitsune.astral_dice.research.ResearchTopic;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import com.merlinkitsune.astral_dice.shop.ChipSchoolRules;
import com.merlinkitsune.astral_dice.shop.ChipShopCatalog.School;
import com.merlinkitsune.astral_dice.shop.ChipShopState;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import java.util.EnumSet;
import java.util.UUID;

/** Only confirmed server outcomes enter vanilla player advancements. */
public final class Adv {
    private Adv() {}

    private static final String STATE = "astral_dice:advancement_state";

    static CompoundTag state(Player player) {
        var data = player.getPersistentData();
        if (data.get(STATE) instanceof CompoundTag stored) return stored;
        var stored = new CompoundTag();
        data.put(STATE, stored);
        return stored;
    }

    public static void copy(Player from, Player to) {
        if (from.getPersistentData().get(STATE) instanceof CompoundTag stored)
            to.getPersistentData().put(STATE, stored.copy());
    }

    public static void award(Entity actor, String id) {
        step(actor, id, "done");
    }

    public static boolean step(Entity actor, String id, String criterion) {
        return actor instanceof ServerPlayer player && !player.isSpectator()
                && AdvBridge.grant(player, id, criterion);
    }

    public static boolean has(Entity actor, String id, String criterion) {
        if (!(actor instanceof ServerPlayer player)) return false;
        var progress = AdvBridge.progress(player, id);
        var step = progress == null ? null : progress.getCriterion(criterion);
        return step != null && step.isDone();
    }

    public static ServerPlayer online(Entity actor, UUID id) {
        return id != null && actor != null && actor.level() instanceof ServerLevel level
                ? level.getServer().getPlayerList().getPlayer(id) : null;
    }

    public static boolean teammates(Entity a, Entity b) {
        return a != b && a instanceof ServerPlayer && b instanceof ServerPlayer
                && !a.isSpectator() && !b.isSpectator() && PartyRelations.isSameTeam(a, b);
    }

    public static void pair(Entity actor, Entity partner, String id) {
        if (teammates(actor, partner)) {
            award(actor, id);
            award(partner, id);
        }
    }

    public static void potential(Entity player, boolean activated) {
        if (!(player instanceof ServerPlayer sp)) return;
        if (activated && has(sp, "n21", "core")) award(sp, "n21");
        if (AstralDicePlatforms.get().unlockedSignPotentials(sp).stream().distinct().limit(2).count() == 2)
            award(sp, "n27");
    }

    public static void research(ServerPlayer player) {
        if (player == null || player.isSpectator()) return;
        var journal = ResearchJournal.of(player);
        for (var topic : ResearchTopic.ALL) {
            if (journal.archived(topic) || topic.permission.unlocked(player)) {
                award(player, "n28");
                step(player, "n29", topic.id());
            }
        }
    }

    public static void login(ServerPlayer player) {
        inventory(player);
        equipment(player);
        potential(player, false);
        research(player);
        if (ChipShopState.get(player).recurrence().redeemed()) index(player, "n17", "recurrence_chip");
    }

    public static void inventory(ServerPlayer player) {
        var bag = player.getInventory();
        for (int i = 0; i < bag.getContainerSize(); i++) collect(player, bag.getItem(i));
    }

    public static void equipment(ServerPlayer player) {
        if (!CurioSlotUtil.hasDiceEquipped(player)) return;
        award(player, "n01");
        CurioSlotUtil.forEachCurioStack(player, "dice", stack -> collect(player, stack));
        var sign = BaseSignItem.equippedSignStack(player);
        collect(player, sign);
        if (sign.getItem() instanceof BaseSignItem && SignLevelUpgrade.level(sign) >= 6) award(player, "n15");
        var schools = EnumSet.noneOf(School.class);
        CurioSlotUtil.forEachCurioStack(player, "chip", stack -> {
            if (stack.getItem() instanceof BaseChipItem && permitted(player, stack)) {
                collect(player, stack);
                award(player, "n09");
                ChipSchoolRules.tryInclude(schools, ChipSchoolRules.schoolOf(stack));
            }
        });
        if (schools.size() >= 2) award(player, "n10");
    }

    private static boolean permitted(ServerPlayer player, ItemStack item) {
        return !ChipResearch.locked(player, item) && (!(item.getItem() instanceof RecurrenceChipItem)
                || RecurrenceChipItem.isAuthorized(player, item, ChipShopState.get(player).recurrence()));
    }

    public static void collect(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty() || player.isSpectator()) return;
        var item = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!"astral_dice".equals(item.getNamespace())) return;
        String path = item.getPath();
        if (path.startsWith("blank_")) return;
        if (path.endsWith("_chip") && permitted(player, stack)) index(player, "n17", path);
        else if (path.endsWith("dice")) index(player, "n18", path);
        else if (path.endsWith("_sign")) index(player, "n19", path);
    }

    // The invisible index is an ID set. Visible stages carry an independent fraction in the normal UI.
    private static void index(ServerPlayer player, String group, String path) {
        String index = group + "_index";
        if (!step(player, index, path)) return;
        var ids = AdvBridge.progress(player, index);
        if (ids == null) return;
        int size = 0;
        for (String ignored : ids.getCompletedCriteria()) size++;
        for (int i = 1; i <= 4; i++) {
            String id = group + "_" + i;
            var stage = AdvBridge.progress(player, id);
            if (stage == null || stage.isDone()) continue;
            for (int j = 1; j <= size; j++) {
                String key = Integer.toString(j);
                if (stage.getCriterion(key) == null) break;
                if (!stage.getCriterion(key).isDone()) step(player, id, key);
            }
        }
    }
}
