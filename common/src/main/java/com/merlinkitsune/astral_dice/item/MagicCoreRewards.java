package com.merlinkitsune.astral_dice.item;



import com.merlinkitsune.astral_dice.advancement.Adv;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class MagicCoreRewards {
    public static final int WITHER_COUNT = 1;
    public static final int DRAGON_COUNT = 3;

    private MagicCoreRewards() {
    }

    public static int countFor(Entity boss) {
        if (boss.getType() == EntityType.WITHER) return WITHER_COUNT;
        if (boss.getType() == EntityType.ENDER_DRAGON) return DRAGON_COUNT;
        return 0;
    }

    public static boolean canReceive(ServerPlayer player) {
        return player != null && player.isAlive() && !player.hasDisconnected();
    }

    public static void give(ServerPlayer player, Item item, int count) {
        int max = new ItemStack(item).getMaxStackSize();
        while (count > 0) {
            int units = Math.min(max, count);
            player.getInventory().placeItemBackInInventory(new ItemStack(item, units));
            count -= units;
            Adv.step(player, "n21", "core");
        }
    }

    /** World-saved rewards for killers who are offline or still on the death screen. */
    public static final class Pending {
        private static final String RECEIPTS_KEY = "astral_dice:magic_core_receipts";
        private static final Codec<Map<String, Integer>> CLAIMS_CODEC =
                Codec.unboundedMap(Codec.STRING, Codec.intRange(1, DRAGON_COUNT));
        public static final Codec<Pending> CODEC = Codec.unboundedMap(Codec.STRING, CLAIMS_CODEC)
                .fieldOf("claims").codec().xmap(Pending::new, pending -> pending.claims);

        private final Map<String, Map<String, Integer>> claims = new HashMap<>();

        public Pending() {
        }

        private Pending(Map<String, Map<String, Integer>> claims) {
            claims.forEach((player, awards) -> this.claims.put(player, new HashMap<>(awards)));
        }

        public void add(UUID player, UUID boss, int count) {
            this.claims.computeIfAbsent(player.toString(), ignored -> new HashMap<>())
                    .putIfAbsent(boss.toString(), count);
        }

        /** Only the receipts loaded on login can acknowledge grants that are already saved to disk. */
        public boolean deliver(ServerPlayer player, Item item, Supplier<CompoundTag> playerReceipts, boolean login) {
            String playerId = player.getUUID().toString();
            var awards = this.claims.get(playerId);
            if (awards == null) return false;

            CompoundTag receipts = playerReceipts.get();
            boolean changed = login && awards.entrySet().removeIf(award -> isReceived(award, receipts));
            if (awards.isEmpty()) {
                this.claims.remove(playerId);
                return changed;
            }

            var inventory = player.getInventory();
            for (var award : awards.entrySet()) {
                for (int unit = 0; unit < award.getValue(); unit++) {
                    String key = receiptKey(award.getKey(), unit);
                    if (receipts.contains(key)) continue;

                    ItemStack core = new ItemStack(item);
                    // Keep full-inventory rewards pending so the item and receipt are saved together.
                    if (inventory.getSlotWithRemainingSpace(core) < 0 && inventory.getFreeSlot() < 0) return changed;
                    if (!inventory.add(core)) return changed;
                    receipts.putBoolean(key, true);
                    Adv.step(player, "n21", "core");
                }
            }
            return changed;
        }

        private static boolean isReceived(Map.Entry<String, Integer> award, CompoundTag receipts) {
            for (int unit = 0; unit < award.getValue(); unit++) {
                if (!receipts.contains(receiptKey(award.getKey(), unit))) return false;
            }
            return true;
        }

        private static String receiptKey(String boss, int unit) {
            return boss + "/" + unit;
        }

        public static CompoundTag receipts(CompoundTag playerData, String persistedTag) {
            return child(child(playerData, persistedTag), RECEIPTS_KEY);
        }

        private static CompoundTag child(CompoundTag parent, String key) {
            if (parent.get(key) instanceof CompoundTag child) return child;
            CompoundTag child = new CompoundTag();
            parent.put(key, child);
            return child;
        }
    }
}
