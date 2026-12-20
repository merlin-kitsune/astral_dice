package com.merlinkitsune.astral_dice.item.sign;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** 目标效果的施放归属。结束时间保留到施法者结算冷却，支持离线期间结束。 */
final class SignActiveTargetState {
    private static final Codec<SignActiveTargetState> CURRENT = RecordCodecBuilder.create(b -> b.group(
            Cast.CODEC.listOf().fieldOf("active").forGetter(s -> List.copyOf(s.casts.values())),
            SignControls.Entry.CODEC.listOf().fieldOf("controls").forGetter(s -> s.controls.saved())
    ).apply(b, SignActiveTargetState::new));
    static final Codec<SignActiveTargetState> CODEC = Codec.either(CURRENT, Cast.CODEC.listOf())
            .xmap(value -> value.map(s -> s, legacy -> new SignActiveTargetState(legacy, List.of())), Either::left);

    final SignControls controls;
    private final Map<UUID, Cast> casts = new HashMap<>();
    private final Map<TargetEffect, UUID> currentCasters = new HashMap<>();

    SignActiveTargetState() {
        this(List.of(), List.of());
    }

    private SignActiveTargetState(Collection<Cast> stored, List<SignControls.Entry> entries) {
        controls = new SignControls(entries);
        for (Cast cast : stored) {
            casts.put(cast.caster(), cast);
            if (cast.active()) currentCasters.put(cast.targetEffect(), cast.caster());
        }
    }

    Cast get(UUID caster) {
        return casts.get(caster);
    }

    void begin(UUID caster, UUID target, String signId, long now) {
        end(target, signId, now);
        remove(caster);
        Cast cast = new Cast(caster, target, signId, -1L);
        casts.put(caster, cast);
        currentCasters.put(cast.targetEffect(), caster);
    }

    boolean end(UUID target, String signId, long now) {
        UUID caster = currentCasters.remove(new TargetEffect(target, signId));
        if (caster == null) return false;
        casts.put(caster, new Cast(caster, target, signId, now));
        return true;
    }

    UUID activeCaster(UUID target, String signId) {
        return currentCasters.get(new TargetEffect(target, signId));
    }

    boolean hasActiveCast(UUID target, String signId) {
        return currentCasters.containsKey(new TargetEffect(target, signId));
    }

    Cast remove(UUID caster) {
        Cast cast = casts.remove(caster);
        if (cast != null) currentCasters.remove(cast.targetEffect(), caster);
        return cast;
    }

    void reserveFoxFire(Cast cast, int remaining) {
        casts.put(cast.caster(), new Cast(cast.caster(), cast.target(), cast.signId(), cast.endedAt(), remaining));
    }

    record Cast(UUID caster, UUID target, String signId, long endedAt, int reserve) {
        Cast(UUID caster, UUID target, String signId, long endedAt) {
            this(caster, target, signId, endedAt, -1);
        }

        private static final Codec<Cast> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("caster").forGetter(Cast::caster),
                UUIDUtil.CODEC.fieldOf("target").forGetter(Cast::target),
                Codec.STRING.fieldOf("sign").forGetter(Cast::signId),
                Codec.LONG.optionalFieldOf("ended_at", -1L).forGetter(Cast::endedAt),
                Codec.INT.optionalFieldOf("fox_fire", -1).forGetter(Cast::reserve)
        ).apply(instance, Cast::new));

        boolean active() {
            return endedAt < 0;
        }

        private TargetEffect targetEffect() {
            return new TargetEffect(target, signId);
        }
    }

    private record TargetEffect(UUID target, String signId) {
    }
}
