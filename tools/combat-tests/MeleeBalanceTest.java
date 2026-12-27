package com.merlinkitsune.astral_dice.combat;

import static com.merlinkitsune.astral_dice.combat.MeleeCombatRules.WeaponPenalty.*;

/** Compile with MeleeCombatRules and AttributeAdjustment. No Minecraft runtime required. */
public final class MeleeBalanceTest {
    private static int checks;

    private static void check(double expected, double actual) {
        if (Math.abs(expected - actual) > 1E-8 || !Double.isFinite(actual)) {
            throw new AssertionError(expected + " != " + actual);
        }
        checks++;
    }

    public static void main(String[] args) {
        check(1, SWORD_OR_AXE.apply(6, 0)); // diamond sword
        check(3, SWORD_OR_AXE.apply(8, 0)); // diamond axe
        check(5, OTHER.apply(8, 0)); // trident
        check(4, LOW_TIER.apply(12, 4)); // equipment and other bonuses survive
        check(4, SWORD_OR_AXE.apply(6, 4));
        check(2, OTHER.apply(2, 4)); // keep penalties
        check(12, NONE.apply(12, 4));
        check(0, LOW_TIER.remainingBonus(12, 5));
        check(4, OTHER.remainingBonus(5, 2));
        check(5, OTHER.remainingBonus(5, 3));
        check(-2, SWORD_OR_AXE.remainingBonus(-2, 3));
        check(1, MeleeCombatRules.playerMeleeDamage(0, 8, LOW_TIER));
        check(0, MeleeCombatRules.playerMeleeDamage(0, 8, NONE));
        check(2, MeleeCombatRules.playerMeleeDamage(10, 8, OTHER));
        check(1, MeleeCombatRules.diceBattleDamage(0, 8));
        var table = new AttributeAdjustment();
        table.added = 2;
        table.multipliedBase = .5;
        table.multipliedTotal = 2;
        double unarmed = table.value(1);
        table.added += 3;
        check(9, LOW_TIER.apply(table.value(1), unarmed));
        check(13, SWORD_OR_AXE.apply(table.value(1), unarmed));
        // 合并攻防差。低攻高防时，旧的独立加伤会错误地保留下限之外的全部增伤。
        for (int chipBonus : new int[]{0, 1, 6, 15, 22, 30, 60, 120}) {
            for (int defense = 0; defense <= 32; defense++) {
                check(Math.max(1, 8 + chipBonus - defense), MeleeCombatRules.diceBattleDamage(8, defense, chipBonus));
                check(Math.max(1, 21 + chipBonus - defense), MeleeCombatRules.diceBattleDamage(
                        MeleeCombatRules.attackWithCards(8, 6, true), defense, chipBonus));
            }
        }
        // 原生普通近战先扣武器点数，保留附魔，随后才由原版处理无敌帧差值与伤害缩放。
        float enchanted = MeleeCombatRules.mobWeaponDamage(11, 8, 3);
        check(6, enchanted);
        check(5, enchanted - 1);
        check(9, enchanted * 1.5);
        check(3, enchanted * 0.5);
        check(5, MeleeCombatRules.mobWeaponDamage(8, 8, 5));
        check(1, MeleeCombatRules.mobWeaponDamage(7, 7, 1));
        check(0, MeleeCombatRules.mobWeaponDamage(2, 8, 3));
        check(7, MeleeCombatRules.mobWeaponDamage(4, 4, 7));
        check(3, MeleeCombatRules.mobWeaponDamage(4, 4, 3)); // Weakness + Berserk
        check(2, MeleeCombatRules.mobWeaponDamage(6, 6, 2)); // Weakness + Rally
        check(5, MeleeCombatRules.mobWeaponDamage(9, 6, 2)); // plus Sharpness
        for (boolean elite : new boolean[]{false, true}) {
            long interval = (elite ? 5L : 10L) * 24_000L;
            int cap = elite ? 20 : 8;
            int minimum = elite ? 4 : 1;
            int variants = elite ? 5 : 4;
            var seen = new java.util.HashSet<Integer>();
            for (int seed = -64; seed <= 64; seed++) {
                // 保留低 32 位，不能将负数符号扩展到高 32 位并在 UUID 散列时抵消。
                var id = new java.util.UUID(0L, Integer.toUnsignedLong(seed));
                int first = MeleeCombatRules.monsterDefense(id, elite, 0);
                if (first < minimum || first >= minimum + variants) throw new AssertionError(first);
                seen.add(first);
                check(first, MeleeCombatRules.monsterDefense(id, elite, -1));
                check(first, MeleeCombatRules.monsterDefense(java.util.UUID.fromString(id.toString()), elite, interval - 1));
                check(first + 1, MeleeCombatRules.monsterDefense(id, elite, interval));
                check(cap - 1, MeleeCombatRules.monsterDefense(id, elite, (cap - first) * interval - 1));
                check(cap, MeleeCombatRules.monsterDefense(id, elite, (cap - first) * interval));
                check(cap, MeleeCombatRules.monsterDefense(id, elite, Long.MAX_VALUE));
            }
            check(variants, seen.size());
            var extreme = new java.util.UUID(0L, 0x80000000L);
            check(Integer.MIN_VALUE, extreme.hashCode());
            check(elite ? 6 : 1, MeleeCombatRules.monsterDefense(extreme, elite, 0));
        }
        System.out.println(checks + " melee checks passed");
    }
}
