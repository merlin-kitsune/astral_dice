package com.merlinkitsune.astral_dice.item.sign;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.List;

/** 玩家自己的换装记录。生效中的技能可能晚于换装结束，单独保存换装时的最低截止刻。 */
public record SignReequipState(List<String> pending, long until, int ticks) {
    public static final SignReequipState EMPTY = new SignReequipState(List.of(), 0, 0);
    public static final Codec<SignReequipState> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Codec.STRING.listOf().fieldOf("pending").forGetter(SignReequipState::pending),
            Codec.LONG.fieldOf("until").forGetter(SignReequipState::until),
            Codec.INT.fieldOf("ticks").forGetter(SignReequipState::ticks)
    ).apply(builder, SignReequipState::new));

    public SignReequipState {
        pending = List.copyOf(pending);
    }

    SignReequipState remove(String id) {
        if (pending.contains(id)) return this;
        var next = new ArrayList<>(pending);
        next.add(id);
        return new SignReequipState(next, until, ticks);
    }

    SignReequipState equip(String id, long now, int duration) {
        if (!pending.contains(id)) return this;
        var next = new ArrayList<>(pending);
        next.remove(id);
        return until > now + duration ? new SignReequipState(next, until, ticks)
                : new SignReequipState(next, now + duration, duration);
    }

    SignReequipState clearDeadline() {
        return pending.isEmpty() ? EMPTY : new SignReequipState(pending, 0, 0);
    }
}
