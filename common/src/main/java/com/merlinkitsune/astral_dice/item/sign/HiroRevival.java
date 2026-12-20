package com.merlinkitsune.astral_dice.item.sign;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/** Captures equipment-dependent death effects before the Curios slots are restored. */
public record HiroRevival(ResourceKey<Level> dimension, Vec3 position, boolean returnToDeath,
                         boolean stealth, boolean warpEngine) {
    public static final Codec<HiroRevival> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(HiroRevival::dimension),
            Vec3.CODEC.fieldOf("position").forGetter(HiroRevival::position),
            Codec.BOOL.fieldOf("return_to_death").forGetter(HiroRevival::returnToDeath),
            Codec.BOOL.fieldOf("stealth").forGetter(HiroRevival::stealth),
            Codec.BOOL.fieldOf("warp_engine").forGetter(HiroRevival::warpEngine)
    ).apply(instance, HiroRevival::new));

    public static final Codec<Optional<HiroRevival>> OPTIONAL_CODEC = CODEC.optionalFieldOf("death").codec();
}
