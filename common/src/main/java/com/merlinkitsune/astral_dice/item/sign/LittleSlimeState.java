package com.merlinkitsune.astral_dice.item.sign;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** 持久化未凑满的治愈层数。旧版的实体名单只在迁移时读取，新放置的小史莱姆自行计时。 */
final class LittleSlimeState {
    private record Entry(UUID owner, int remainder, List<UUID> legacySlimes) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                UUIDUtil.CODEC.fieldOf("owner").forGetter(Entry::owner),
                Codec.intRange(0, LuluPotential.COST - 1).fieldOf("remainder").forGetter(Entry::remainder),
                UUIDUtil.CODEC.listOf().optionalFieldOf("slimes", List.of()).forGetter(Entry::legacySlimes)
        ).apply(i, Entry::new));
    }

    static final Codec<LittleSlimeState> CODEC = Entry.CODEC.listOf()
            .xmap(LittleSlimeState::new, state -> List.copyOf(state.entries.values()));
    private final Map<UUID, Entry> entries = new HashMap<>();

    LittleSlimeState() {}

    private LittleSlimeState(List<Entry> saved) {
        for (Entry entry : saved) put(entry.owner(), entry.remainder(), entry.legacySlimes());
    }

    private void put(UUID owner, int remainder, List<UUID> ids) {
        if (remainder == 0 && ids.isEmpty()) entries.remove(owner);
        else entries.put(owner, new Entry(owner, remainder, List.copyOf(ids)));
    }

    int consume(UUID owner, int spent) {
        if (spent <= 0) return 0;
        Entry entry = entries.get(owner);
        long used = (long) spent + (entry == null ? 0 : entry.remainder());
        put(owner, (int) (used % LuluPotential.COST), entry == null ? List.of() : entry.legacySlimes());
        // 上限只针对本次结算。仅保留不足一组的零头，超出的整组不排队。
        return (int) Math.min(LuluPotential.MAX_PER_SETTLEMENT, used / LuluPotential.COST);
    }

    boolean resetProgress(UUID owner) {
        Entry entry = entries.get(owner);
        if (entry == null || entry.remainder() == 0) return false;
        put(owner, 0, entry.legacySlimes());
        return true;
    }

    /** 只迁移当时仍有效的旧实体，避免区块重载时复活早已被替换的那只。 */
    boolean claimLegacy(UUID owner, UUID id) {
        Entry entry = entries.get(owner);
        if (entry == null || entry.legacySlimes().isEmpty()) return false;
        var ids = new ArrayList<>(entry.legacySlimes());
        if (!ids.remove(id)) return false;
        put(owner, entry.remainder(), ids);
        return true;
    }
}
