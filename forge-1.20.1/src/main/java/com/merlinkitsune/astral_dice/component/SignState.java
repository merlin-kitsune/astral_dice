package com.merlinkitsune.astral_dice.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** 玩家立牌的主动冷却与生效期。缺失字段使用初始值。 */
public record SignState(
        long sign_active_cooldown_end,
        long sign_active_max_cooldown,
        String sign_active_lock_sign,
        long sign_active_lock_end,
        long sign_active_reduction_pool,
        long sign_active_lock_grace_end,
        boolean sign_active_lock_played,
        long sign_active_lock_last_seen) {

    public static final SignState EMPTY =
            new SignState(0L, 0L, "", 0L, 0L, 0L, false, 0L);

    public static final Codec<SignState> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.LONG.optionalFieldOf("sign_active_cooldown_end", 0L)
                    .forGetter(SignState::sign_active_cooldown_end),
            Codec.LONG.optionalFieldOf("sign_active_max_cooldown", 0L)
                    .forGetter(SignState::sign_active_max_cooldown),
            Codec.STRING.optionalFieldOf("sign_active_lock_sign", "")
                    .forGetter(SignState::sign_active_lock_sign),
            Codec.LONG.optionalFieldOf("sign_active_lock_end", 0L)
                    .forGetter(SignState::sign_active_lock_end),
            Codec.LONG.optionalFieldOf("sign_active_reduction_pool", 0L)
                    .forGetter(SignState::sign_active_reduction_pool),
            Codec.LONG.optionalFieldOf("sign_active_lock_grace_end", 0L)
                    .forGetter(SignState::sign_active_lock_grace_end),
            Codec.BOOL.optionalFieldOf("sign_active_lock_played", false)
                    .forGetter(SignState::sign_active_lock_played),
            Codec.LONG.optionalFieldOf("sign_active_lock_last_seen", 0L)
                    .forGetter(SignState::sign_active_lock_last_seen)
    ).apply(inst, SignState::new));

    public SignState withSignActiveCooldownEnd(long value) {
        return new SignState(value, sign_active_max_cooldown, sign_active_lock_sign, sign_active_lock_end,
                sign_active_reduction_pool, sign_active_lock_grace_end, sign_active_lock_played,
                sign_active_lock_last_seen);
    }

    public SignState withSignActiveMaxCooldown(long value) {
        return new SignState(sign_active_cooldown_end, value, sign_active_lock_sign, sign_active_lock_end,
                sign_active_reduction_pool, sign_active_lock_grace_end, sign_active_lock_played,
                sign_active_lock_last_seen);
    }

    public SignState withSignActiveLockSign(String value) {
        return new SignState(sign_active_cooldown_end, sign_active_max_cooldown, value == null ? "" : value,
                sign_active_lock_end, sign_active_reduction_pool, sign_active_lock_grace_end,
                sign_active_lock_played, sign_active_lock_last_seen);
    }

    public SignState withSignActiveLockEnd(long value) {
        return new SignState(sign_active_cooldown_end, sign_active_max_cooldown, sign_active_lock_sign, value,
                sign_active_reduction_pool, sign_active_lock_grace_end, sign_active_lock_played,
                sign_active_lock_last_seen);
    }

    public SignState withSignActiveReductionPool(long value) {
        return new SignState(sign_active_cooldown_end, sign_active_max_cooldown, sign_active_lock_sign,
                sign_active_lock_end, value, sign_active_lock_grace_end, sign_active_lock_played,
                sign_active_lock_last_seen);
    }

    public SignState withSignActiveLockGraceEnd(long value) {
        return new SignState(sign_active_cooldown_end, sign_active_max_cooldown, sign_active_lock_sign,
                sign_active_lock_end, sign_active_reduction_pool, value, sign_active_lock_played,
                sign_active_lock_last_seen);
    }

    public SignState withSignActiveLockPlayed(boolean value) {
        return new SignState(sign_active_cooldown_end, sign_active_max_cooldown, sign_active_lock_sign,
                sign_active_lock_end, sign_active_reduction_pool, sign_active_lock_grace_end, value,
                sign_active_lock_last_seen);
    }

    public SignState withSignActiveLockLastSeen(long value) {
        return new SignState(sign_active_cooldown_end, sign_active_max_cooldown, sign_active_lock_sign,
                sign_active_lock_end, sign_active_reduction_pool, sign_active_lock_grace_end,
                sign_active_lock_played, value);
    }
}
