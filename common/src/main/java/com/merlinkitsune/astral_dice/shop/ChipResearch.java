package com.merlinkitsune.astral_dice.shop;

import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.research.PackResearch;

import net.minecraft.core.Holder;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.ModTags;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import com.merlinkitsune.astral_dice.shop.ChipShopCatalog.School;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.OptionalInt;
import java.util.UUID;

/** Stable save bits. Resolve the current tags at use time, including after a data pack reload. */
public enum ChipResearch {
    ADVANCED("advanced", 16, ModTags.Items.EXCLUSIVE_CHIPS, School.GENERIC),
    STARLIGHT("starlight", 1, ModTags.Items.SCHOOL_STARLIGHT, School.STARLIGHT),
    HEALING("healing", 2, ModTags.Items.SCHOOL_HEALING, School.HEALING),
    MARK("mark", 4, ModTags.Items.SCHOOL_MARK, School.MARK),
    CHARGE("charge", 8, ModTags.Items.SCHOOL_CHARGE, School.CHARGE);

    private static final ChipResearch[] TOPICS = values();
    private final String id;
    private final int bit;
    private final TagKey<Item> tag;
    private final School school;

    ChipResearch(String id, int bit, TagKey<Item> tag, School school) {
        this.id = id;
        this.bit = bit;
        this.tag = tag;
        this.school = school;
    }

    public String id() {
        return id;
    }

    /** One permission per chip. Exclusive chips take precedence over an overlapping school tag. */
    public static ChipResearch required(Item item) {
        ChipResearch tagged = required(item.builtInRegistryHolder());
        if (tagged != null) return tagged;
        return AddonChipRegistry.isAdvanced(item) ? ADVANCED : null;
    }

    static ChipResearch required(Holder<Item> reference) {
        for (ChipResearch topic : TOPICS) {
            if (reference.is(topic.tag)) return topic;
        }
        return null;
    }

    static School schoolOf(Item item) {
        ChipResearch topic = required(item);
        return topic == null ? School.GENERIC : topic.school;
    }

    /** Null means the item is inaccessible. Unrestricted and unlocked advanced items are GENERIC. */
    public static School permittedSchool(int permissions, Holder<Item> item) {
        ChipResearch topic = required(item);
        if (topic == null) return School.GENERIC;
        return topic.unlocked(permissions) ? topic.school : null;
    }

    public static int permissions(LivingEntity holder) {
        return loadoutPermissions(holder).orElse(0);
    }

    /** An unavailable owner denies new equipment, but is not a revocation of the existing loadout. */
    public static OptionalInt loadoutPermissions(LivingEntity holder) {
        if (holder instanceof Player player) return OptionalInt.of(PackResearch.effective(player));
        UUID owner = PartyRelations.companionOwner(holder);
        if (owner == null) return OptionalInt.empty();
        Player player = holder.level() instanceof ServerLevel level
                ? level.getServer().getPlayerList().getPlayer(owner)
                : holder.level().getPlayerByUUID(owner);
        return player == null || !player.isAlive() || player.isRemoved() || player.isSpectator()
                ? OptionalInt.empty() : OptionalInt.of(PackResearch.effective(player));
    }

    public boolean unlocked(LivingEntity holder) {
        return unlocked(permissions(holder));
    }

    boolean unlocked(int permissions) {
        return (permissions & bit) != 0;
    }

    int change(int permissions, boolean grant) {
        return grant ? permissions | bit : permissions & ~bit;
    }

    public static boolean locked(LivingEntity holder, ItemStack stack) {
        if (stack.isEmpty()) return false;
        ChipResearch topic = required(stack.getItem());
        return topic != null && !topic.unlocked(holder);
    }

    public static boolean locked(int permissions, Item item) {
        return permittedSchool(permissions, item.builtInRegistryHolder()) == null;
    }

    /** Server-thread entry point for a completed research project. Repeated grants are harmless. */
    public boolean grant(ServerPlayer player) {
        return update(player, this, true);
    }

    public boolean revoke(ServerPlayer player) {
        return update(player, this, false);
    }

    public static boolean setAll(ServerPlayer player, boolean grant) {
        return update(player, null, grant);
    }

    private static boolean update(ServerPlayer player, ChipResearch selected, boolean grant) {
        int old = permissions(player);
        int before = ModAttachments.chipResearch(player);
        int after = before;
        for (ChipResearch topic : TOPICS) {
            if (selected == null || topic == selected) after = topic.change(after, grant);
        }
        boolean cleared = com.merlinkitsune.astral_dice.research.ResearchJournal.of(player)
                .clearDeferred(selected == null ? 31 : selected.bit);
        if (after == before) return cleared;
        ModAttachments.setChipResearch(player, after);
        int gained = permissions(player) & ~old;
        refresh(player);
        for (ChipResearch t : TOPICS) if (t.unlocked(gained)) PackResearch.unlocked(player, t);
        return true;
    }

    public static void refresh(ServerPlayer player) {
        PackResearch.sync(player);
        Adv.inventory(player);
        com.merlinkitsune.astral_dice.research.ResearchTasks.checkLicenses(player);
        DiceCurioItem.refreshChipSlotCount(player);
        if (player.containerMenu instanceof ChipShopMenu menu) menu.refreshResearch();
    }
}
