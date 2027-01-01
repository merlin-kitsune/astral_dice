"""Compile the real scope modifiers and cooldowns against a tiny combat fixture (JDK 17+)."""
from pathlib import Path
import re
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]
SRC = Path("src/main/java/com/merlinkitsune/astral_dice")
LINES = ("forge-1.20.1", "neoforge-1.21.1", "neoforge-26.1.2")

FIXTURE = """
import java.util.*;
import java.util.function.*;

class LivingEntity {
    boolean normal, eagle, blessed, client, immune;
    long tick;
    int marks;
    final Map<String, Long> deadlines = new HashMap<>();
    LivingEntity level() { return this; }
    long getGameTime() { return tick; }
    boolean isClientSide() { return client; }
    boolean hasEffect(Object effect) { return blessed; }
    LivingEntity getPersistentData() { return this; }
    void putLong(String key, long value) { deadlines.put(key, value); }
}
class ModAttachments {
    static long actorDeadline(LivingEntity actor, String key) {
        return actor.deadlines.getOrDefault(key, 0L);
    }
}
class MarkManager {
    static void apply(LivingEntity target) {
        if (!target.immune) target.marks = Math.min(20, target.marks + 1);
    }
    static int getLevel(LivingEntity target) { return target.marks; }
}
class ModItems {
    static Supplier<String> SCOPE_CHIP = () -> "normal", EAGLE_SCOPE_CHIP = () -> "eagle";
}
class ModEffects { static Supplier<String> DICE_BLESSING = () -> "blessing"; }
class EagleScopeChipItem { @DAMAGE@ }
@SCOPE@
class Trial {
    LivingEntity attacker, target;
    boolean directDiceHit, counterattack, displaySnapshot;
    int eagleScopeMarkLevel;
    static boolean hasCurio(LivingEntity actor, String chip) {
        return chip.equals("normal") ? actor.normal : actor.eagle;
    }
    static final List<BiFunction<Trial, Integer, Integer>> BUILTIN_ATTACK_MODIFIERS = new ArrayList<>();
    static ToIntFunction<Trial> extra;
    static void registerExtraDamageModifier(ToIntFunction<Trial> fn) { extra = fn; }
    static {
        @MODIFIERS@
    }

    enum Mode { DICE, OTHER, COUNTER, PREVIEW, COMPANION_SNAPSHOT }
    static boolean snapshotActive;
    static boolean isSnapshotActive() { return snapshotActive; }

    static void check(LivingEntity actor, LivingEntity victim, long tick, Mode mode,
                      int attackBonus, int expectedMarks, int damage) {
        Trial hit = new Trial();
        actor.tick = tick;
        hit.attacker = actor;
        hit.target = victim;
        hit.counterattack = mode == Mode.COUNTER;
        hit.directDiceHit = mode == Mode.DICE || hit.counterattack;
        snapshotActive = mode == Mode.COMPANION_SNAPSHOT;
        hit.displaySnapshot = mode == Mode.PREVIEW || snapshotActive;
        int attack = 11;
        for (var fn : BUILTIN_ATTACK_MODIFIERS) attack = fn.apply(hit, attack);
        int actual = extra.applyAsInt(hit);
        if (attack != 11 + attackBonus || victim.marks != expectedMarks || actual != damage)
            throw new AssertionError(mode + " tick " + tick + " ATK " + attack
                    + " marks " + victim.marks + " extra " + actual);
    }

    public static void main(String[] args) {
        LivingEntity a = new LivingEntity(), b = new LivingEntity();
        LivingEntity x = new LivingEntity(), y = new LivingEntity();
        a.normal = a.eagle = true;
        x.marks = 3;
        check(a, x, 0, Mode.DICE, 2, 3, 0);  // no blessing
        a.blessed = true;
        check(a, x, 0, Mode.OTHER, 0, 3, 0);
        check(a, x, 0, Mode.COUNTER, 0, 3, 0);
        check(a, x, 0, Mode.COMPANION_SNAPSHOT, 0, 3, 0);
        check(a, x, 0, Mode.PREVIEW, 2, 3, 0);
        a.client = true;
        check(a, x, 0, Mode.DICE, 2, 3, 0);
        a.client = false;
        if (!a.deadlines.isEmpty()) throw new AssertionError("premature cooldown");
        check(a, x, 0, Mode.DICE, 2, 5, 10);
        check(a, x, 0, Mode.DICE, 2, 5, 10);
        check(a, y, 99, Mode.DICE, 2, 0, 0);
        check(a, y, 100, Mode.DICE, 2, 1, 2);
        check(a, x, 199, Mode.DICE, 2, 5, 10);
        check(a, x, 200, Mode.DICE, 2, 7, 14);
        b.eagle = b.blessed = true;
        check(b, x, 200, Mode.DICE, 0, 8, 16);
        b.eagle = false;
        b.normal = true;
        check(b, x, 201, Mode.DICE, 2, 9, 0);
        y.marks = 19;
        check(a, y, 400, Mode.DICE, 2, 20, 40);
        x.immune = true;
        check(a, x, 600, Mode.DICE, 2, 9, 18);
    }
}
"""


def verify(line, tmp):
    src = ROOT / line / SRC
    scope = (ROOT / "common" / SRC / "combat/ScopeMarks.java").read_text(encoding="utf-8")
    scope = scope[scope.index("final class ScopeMarks"):]
    modifiers = (src / "combat/DiceCombatModifiers.java").read_text(encoding="utf-8")
    pos = modifiers.index("ScopeMarks.onHit(")
    start = modifiers.rindex("BUILTIN_ATTACK_MODIFIERS.add(", 0, pos)
    end = modifiers.index("});", modifiers.index("registerExtraDamageModifier(", pos)) + 3
    chip = (src / "item/chip/EagleScopeChipItem.java").read_text(encoding="utf-8")
    damage = re.search(r"public static final int DAMAGE_PER_MARK\s*=.*?;", chip).group()
    java = FIXTURE.replace("@SCOPE@", scope).replace("@MODIFIERS@", modifiers[start:end])
    path = tmp / "Trial.java"
    path.write_text(java.replace("@DAMAGE@", damage), encoding="utf-8")
    subprocess.run(["javac", "-encoding", "UTF-8", "-d", tmp, path], check=True)
    subprocess.run(["java", "-cp", tmp, "Trial"], check=True)
    print(line, "scope balance OK")


if __name__ == "__main__":
    for platform in LINES:
        with tempfile.TemporaryDirectory() as directory:
            verify(platform, Path(directory))
