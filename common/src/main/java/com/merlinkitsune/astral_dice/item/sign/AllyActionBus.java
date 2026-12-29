package com.merlinkitsune.astral_dice.item.sign;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Shared publication bus for committed active skills or effect cards targeting or benefiting an ally.
 */
public final class AllyActionBus {
    private static final Logger LOGGER = LoggerFactory.getLogger(AllyActionBus.class);
    private static final CopyOnWriteArrayList<BiConsumer<LivingEntity, LivingEntity>> LISTENERS =
            new CopyOnWriteArrayList<>();

    private AllyActionBus() {
    }

    public static Runnable register(BiConsumer<LivingEntity, LivingEntity> listener) {
        Objects.requireNonNull(listener, "listener");
        BiConsumer<LivingEntity, LivingEntity> handle = listener::accept;
        LISTENERS.add(handle);
        return () -> LISTENERS.remove(handle);
    }

    public static void fire(LivingEntity caster, LivingEntity beneficiary) {
        if (caster == null || beneficiary == null || caster == beneficiary
                || caster.level().isClientSide() || LISTENERS.isEmpty()) {
            return;
        }
        for (BiConsumer<LivingEntity, LivingEntity> listener : LISTENERS) {
            try {
                listener.accept(caster, beneficiary);
            } catch (RuntimeException failure) {
                LOGGER.error("Ally action listener failed for {} -> {}",
                        caster.getName().getString(), beneficiary.getName().getString(), failure);
            }
        }
    }
}
