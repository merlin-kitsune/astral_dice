package com.merlinkitsune.astral_dice.combat;

final class MeleeCombatRules {
    static final int UNEQUIPPED_ROLL = 1;

    private MeleeCombatRules() {
    }

    enum WeaponPenalty {
        NONE(0), SWORD_OR_AXE(5), OTHER(3), LOW_TIER(Double.POSITIVE_INFINITY);

        private final double points;

        WeaponPenalty(double points) {
            this.points = points;
        }

        // 只扣主手实际增加的点数。零加成、负加成和其他来源的属性不承担差额。
        double apply(double current, double withoutMainHand) {
            double contribution = Math.max(0.0, current - withoutMainHand);
            return current - Math.min(points, contribution);
        }

        // NeoForge 的物品命中增量与主手属性共用一次扣点额度。
        double remainingBonus(double bonus, double deducted) {
            return bonus - Math.min(Math.max(0.0, points - deducted), Math.max(0.0, bonus));
        }
    }

    /** 用实体 UUID 确定个体初值。读取面板、重载区块或重启不会重掷，睡觉与 /time 不会加速。 */
    static int monsterDefense(java.util.UUID id, boolean elite, long gameTime) {
        int initial = elite ? 4 + Math.floorMod(id.hashCode(), 5) : 1 + Math.floorMod(id.hashCode(), 4);
        long interval = (elite ? 5L : 10L) * 24_000L;
        long growth = Math.max(0L, gameTime) / interval;
        return (int) Math.min(elite ? 20L : 8L, initial + growth);
    }

    static boolean dodges(int attackRoll, int defenseRoll, double chance,
                          java.util.function.DoubleSupplier randomPercent) {
        return attackRoll == 0 || (chance > 0.0 && (attackRoll < defenseRoll || defenseRoll == 6)
                && (chance >= 100.0 || randomPercent.getAsDouble() < chance));
    }

    /** 低阶武器清零后仍能进行普通近战。保底早于抗性、保护、吸收和免疫。 */
    static double playerMeleeDamage(double attack, double defense, WeaponPenalty weapon) {
        double damage = damage(attack, defense);
        return weapon == WeaponPenalty.NONE ? damage : Math.max(1.0, damage);
    }

    /** Replace the attribute part before hurt, so cooldown, difficulty and callbacks see one adjusted hit. */
    static float mobWeaponDamage(float raw, double original, double adjusted) {
        return (float) Math.max(0.0, raw - Math.max(0.0, original - adjusted));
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

    /** 筹码增伤在暴击和全力攻击之后加入，同一次命中只结算一次攻防差。 */
    static double diceBattleDamage(double attack, double defense, int chipBonus) {
        return diceBattleDamage(attack + Math.max(0, chipBonus), defense);
    }

    /** 骰战与反击的减伤前伤害。 */
    static double diceBattleDamage(double attack, double defense) {
        return Math.max(1.0, attack - defense);
    }
}
