package com.merlinkitsune.astral_dice.combat;

/** Applies one group of attribute modifiers in Minecraft's attribute operation order. */
final class AttributeAdjustment {
    double added;
    double multipliedBase;
    double multipliedTotal = 1.0;

    double value(double base) {
        return (base + added) * (1.0 + multipliedBase) * multipliedTotal;
    }
}
