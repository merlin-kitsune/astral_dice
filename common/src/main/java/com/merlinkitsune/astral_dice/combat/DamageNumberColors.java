package com.merlinkitsune.astral_dice.combat;

/** The color field is a 32-bit int. Only its low 24 bits reach the renderer. */
public final class DamageNumberColors {
    public static final int ATTACK = 0xFF5555;
    public static final int SPELL = 0x7CFC00;
    public static final int SINGLE = 0x01000000;

    private DamageNumberColors() {}

    public static int forPacket(int rgb, float otherTotal) {
        // A group rounding to zero has no packet. Plain RGB preserves paired and legacy packets.
        return Math.round(otherTotal) > 0 ? rgb : rgb | SINGLE;
    }

    public static int opposite(int rgb) {
        return rgb == ATTACK ? SPELL : ATTACK;
    }
}
