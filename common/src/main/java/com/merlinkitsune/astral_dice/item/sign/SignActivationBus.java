package com.merlinkitsune.astral_dice.item.sign;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Shared publication bus for committed active sign activations across players and companions.
 */
public final class SignActivationBus {
    private static final Logger LOGGER = LoggerFactory.getLogger(SignActivationBus.class);
    private static final CopyOnWriteArrayList<BiConsumer<LivingEntity, ItemStack>> LISTENERS =
            new CopyOnWriteArrayList<>();

    private SignActivationBus() {
    }

    public static Runnable register(BiConsumer<LivingEntity, ItemStack> listener) {
        Objects.requireNonNull(listener, "listener");
        BiConsumer<LivingEntity, ItemStack> handle = listener::accept;
        LISTENERS.add(handle);
        return () -> LISTENERS.remove(handle);
    }

    public static void fire(LivingEntity actor, ItemStack signStack) {
        if (actor == null || actor.level().isClientSide() || LISTENERS.isEmpty()) {
            return;
        }
        ItemStack copy = signStack == null || signStack.isEmpty() ? ItemStack.EMPTY : signStack.copy();
        for (BiConsumer<LivingEntity, ItemStack> listener : LISTENERS) {
            try {
                listener.accept(actor, copy);
            } catch (RuntimeException failure) {
                LOGGER.error("Sign activation listener failed for {}", actor.getName().getString(), failure);
            }
        }
    }
}
