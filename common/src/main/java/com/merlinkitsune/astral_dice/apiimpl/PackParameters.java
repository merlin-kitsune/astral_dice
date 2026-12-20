package com.merlinkitsune.astral_dice.apiimpl;

import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.event.AstralEventIds;
import com.merlinkitsune.astral_dice.event.AstralEventRegistry;
import com.merlinkitsune.astral_dice.item.card.DonutCardItem;
import com.merlinkitsune.astral_dice.item.chip.AtmChipItem;
import com.merlinkitsune.astral_dice.item.chip.ExtraBatteryChipItem;
import com.merlinkitsune.astral_dice.item.dice.DiceTierRegistry;
import com.merlinkitsune.starengine.api.content.sign.SignDescriptor;
import com.merlinkitsune.starengine.api.content.sign.Signs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

/** Validated overrides. The original registries and existing stacks remain untouched. */
public final class PackParameters {
    private record Snapshot(Map<String, Integer> values, String encoded) {}
    private static final Snapshot EMPTY = new Snapshot(Map.of(), "");
    private static volatile Snapshot server = EMPTY;
    private static volatile Snapshot client = EMPTY;
    private PackParameters() {}

    static void clear() { server = EMPTY; }

    private record Range(int base, int min, int max) {}

    private static Range range(String group, String id, String field) {
        if (id == null || !id.matches("[a-z0-9_.:/-]+")) throw new IllegalArgumentException("Invalid id");
        switch (group) {
            case "sign" -> {
                var sign = Signs.get(id);
                if (sign != null && id.equals("moses_sign") && field.equals("attackPerStack"))
                    return new Range(com.merlinkitsune.astral_dice.effect.WeaknessRevealEffect.ATTACK_PER_STACK, 0, 100);
                if (sign != null && field.equals("cooldownTicks")) return new Range(sign.activeCooldownTicks(), 0, 12096000);
            }
            case "chip" -> {
                if (id.equals("atm_chip")) {
                    if (field.equals("coins")) return new Range(AtmChipItem.TRANSFER_COINS, 0, 64);
                    if (field.equals("starlight")) return new Range(AtmChipItem.TRANSFER_STARLIGHT, 0, 30);
                }
                if (id.equals("extra_battery_chip") && field.equals("reductionPercent"))
                    return new Range(ExtraBatteryChipItem.COOLDOWN_REDUCTION_PERCENT, 0, 100);
            }
            case "card" -> {
                if (id.equals("effect_card_donut")) {
                    if (field.equals("heal")) return new Range((int) DonutCardItem.HEAL_AMOUNT, 0, 10000);
                    if (field.equals("lowHeal")) return new Range((int) DonutCardItem.LOW_HEALTH_HEAL_AMOUNT, 0, 10000);
                }
                var card = CardRegistry.get(id);
                if (card != null && field.equals("cost")) return new Range(card.cost(), 0, 100);
                if (card != null && field.equals("uses") && !CardRegistry.DODGE_COUNTER_TYPE.equals(id))
                    return new Range(CardRegistry.baseUses(id), 1, 10000);
            }
            case "dice" -> {
                var tier = DiceTierRegistry.get(id);
                if (tier != null && field.matches("chipSlots[0-3]"))
                    return new Range(tier.chipSlots().applyAsInt(field.charAt(9) - '0'), 0, 16);
            }
            case "event" -> {
                if (!id.contains(":") && AstralEventRegistry.get(AstralEventIds.id(id))
                        .filter(e -> e.inPublicPool() && !e.secretOnly() && AstralEventRegistry.isGlobalEvent(e.id())).isPresent()) {
                    if (field.equals("enabled")) return new Range(1, 0, 1);
                    if (field.equals("weight")) return new Range(1, 1, 10000);
                }
            }
        }
        throw new IllegalArgumentException("Unsupported pack parameter " + group + "/" + id + "/" + field);
    }

    static void set(String group, String id, String field, int value) {
        Range range = range(group, id, field);
        if (value < range.min || value > range.max) throw new IllegalArgumentException("Expected " + range.min + ".." + range.max);
        var values = new HashMap<>(server.values);
        values.put(group + "/" + id + "/" + field, value);
        StringJoiner joined = new StringJoiner(";");
        values.forEach((key, v) -> joined.add(key + "=" + v));
        if (joined.length() > 30000) throw new IllegalArgumentException("Too many pack overrides");
        server = new Snapshot(Map.copyOf(values), joined.toString());
    }

    public static int get(String group, String id, String field) {
        return value(group, id, field, range(group, id, field).base);
    }

    public static int value(String group, String id, String field, int base) {
        var data = server.values;
        return data.isEmpty() ? base : data.getOrDefault(group + "/" + id + "/" + field, base);
    }

    public static int value(Player viewer, String group, String id, String field, int base) {
        if (viewer == null || !viewer.level().isClientSide()) return value(group, id, field, base);
        String encoded = ModAttachments.packValues(viewer);
        if (encoded.isEmpty()) return base;
        Snapshot copy = client;
        if (!encoded.equals(copy.encoded)) {
            Map<String, Integer> parsed = new HashMap<>();
            for (String pair : encoded.split(";")) {
                int separator = pair.indexOf('=');
                if (separator > 0) parsed.put(pair.substring(0, separator), Integer.parseInt(pair.substring(separator + 1)));
            }
            client = copy = new Snapshot(Map.copyOf(parsed), encoded);
        }
        return copy.values.getOrDefault(group + "/" + id + "/" + field, base);
    }

    /** 服务端快照的不可变编码。参数不变时，已打开的菜单可以复用原有槽位。 */
    public static String encodedValues() {
        return server.encoded;
    }

    public static void sync(ServerPlayer player) {
        String data = encodedValues();
        if (!data.equals(ModAttachments.packValues(player))) ModAttachments.setPackValues(player, data);
    }

    static SignDescriptor sign(SignDescriptor sign) {
        if (sign == null || server.values.isEmpty()) return sign;
        int ticks = value("sign", sign.id(), "cooldownTicks", sign.activeCooldownTicks());
        return ticks == sign.activeCooldownTicks() ? sign : new SignDescriptor(sign.id(), sign.school(), ticks);
    }

    private record SlotView(java.util.function.IntUnaryOperator base, Map<Integer, Integer> overrides)
            implements java.util.function.IntUnaryOperator {
        @Override public int applyAsInt(int star) {
            return overrides.getOrDefault(Math.max(star, 0), base.applyAsInt(star));
        }
    }

    static java.util.function.IntUnaryOperator slots(com.merlinkitsune.astral_dice.item.dice.DiceTier tier) {
        var values = server.values;
        if (values.isEmpty()) return tier.chipSlots();
        Map<Integer, Integer> slots = new HashMap<>();
        for (int i = 0; i <= 3; i++) {
            Integer count = values.get("dice/" + tier.id() + "/chipSlots" + i);
            if (count != null) slots.put(i, count);
        }
        return slots.isEmpty() ? tier.chipSlots() : new SlotView(tier.chipSlots(), Map.copyOf(slots));
    }
}
