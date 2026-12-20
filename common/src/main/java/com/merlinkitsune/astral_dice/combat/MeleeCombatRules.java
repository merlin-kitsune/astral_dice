package com.merlinkitsune.astral_dice.combat;

final class MeleeCombatRules {
    static final int UNEQUIPPED_ROLL = 1;

    private MeleeCombatRules() {
    }

    static boolean dodges(int attackRoll, int defenseRoll, double chance,
                          java.util.function.DoubleSupplier randomPercent) {
        return attackRoll == 0 || (chance > 0.0 && (attackRoll < defenseRoll || defenseRoll == 6)
                && (chance >= 100.0 || randomPercent.getAsDouble() < chance));
    }

    static double damage(double attack, double defense) {
        return Math.max(0.0, attack - defense);
    }

    /** Compatibility bonus on the base attack segment, excluding the vanilla critical already applied. */
    static double apothicCriticalBonus(double criticalAttack, double rolledMultiplier) {
        return Math.max(0.0, criticalAttack) * (rolledMultiplier - 1.0);
    }

    static double attackWithCards(double attack, double cards, boolean fullPower) {
        double total = attack + cards;
        return fullPower ? Math.ceil(total * 1.5) : total;
    }

    /** 骰战与反击的减伤前伤害。 */
    static double diceBattleDamage(double attack, double defense) {
        return Math.max(1.0, attack - defense);
    }
}
