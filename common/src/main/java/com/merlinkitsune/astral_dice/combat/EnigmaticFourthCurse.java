package com.merlinkitsune.astral_dice.combat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.function.DoubleSupplier;

/** Reads the installed Enigmatic mod's fourth-curse rate without a hard dependency. */
public final class EnigmaticFourthCurse {
    private EnigmaticFourthCurse() {
    }

    public static double forgePenalty() {
        return ForgeConfig.PENALTY.getAsDouble();
    }

    public static double neoForgePenalty() {
        return NeoForgeConfig.PENALTY.getAsDouble();
    }

    private static final class ForgeConfig {
        private static final DoubleSupplier PENALTY = resolve(
                "com.aizistral.enigmaticlegacy.items.CursedRing", "getValue", "asPercentage", 0.5);
    }

    private static final class NeoForgeConfig {
        private static final DoubleSupplier PENALTY = resolve(
                "auviotre.enigmatic.legacy.contents.item.rings.CursedRing", "getAsInt", null, 0.4);
    }

    private static DoubleSupplier resolve(String owner, String valueGetter, String percentageGetter, double fallback) {
        try {
            var field = Class.forName(owner).getField("monsterDamageDebuff");
            var lookup = MethodHandles.publicLookup();
            var value = field.getType().getMethod(valueGetter);
            var getter = MethodHandles.filterReturnValue(lookup.unreflectGetter(field), lookup.unreflect(value));
            if (percentageGetter != null) {
                getter = MethodHandles.filterReturnValue(
                        getter, lookup.unreflect(value.getReturnType().getMethod(percentageGetter)));
            }
            MethodHandle percentage = getter.asType(MethodType.methodType(int.class));
            return () -> readPenalty(percentage, fallback);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ex) {
            return () -> fallback;
        }
    }

    private static double readPenalty(MethodHandle percentage, double fallback) {
        try {
            int configured = (int) percentage.invokeExact();
            return Math.max(0, Math.min(100, configured)) / 100.0;
        } catch (Error ex) {
            throw ex;
        } catch (Throwable ex) {
            return fallback;
        }
    }
}
