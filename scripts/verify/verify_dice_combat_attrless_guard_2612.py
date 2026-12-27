#!/usr/bin/env python3
"""NeoForge 26.1.2 的无攻击属性生物近战回归检查。

检查属性空值处理、护甲前的代理伤害、减免顺序、玩家攻击读点及旧源码负例。
可传 --root 选择仓库根目录。
"""

from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[2]

SRC_PKG = Path("src") / "main" / "java" / "com" / "merlinkitsune" / "astral_dice"
COMBAT_REL = SRC_PKG / "combat" / "DiceCombatEvents.java"

# 两线之间唯一合法的差异面:目录、C2 代理值的取法、属性项原本叫什么。
LINES: dict[str, dict[str, str]] = {
    "neo-26.1.2": {
        "dir": "neoforge-26.1.2",
        "proxy": "preArmorDamage captured at the ARMOR stage",
        "proxy_re": r"double\s+attackPoints\s*=\s*preArmorDamage\s*;",
    },
}

# ── 正则锚点(全部按语义写,不按行号) ──────────────────────────────────────────
RE_CRASH = re.compile(r"\bmob\s*\.\s*getAttributeValue\s*\(\s*Attributes\s*\.\s*ATTACK_DAMAGE\s*\)")
RE_ATTR_INIT = re.compile(
    r"\bAttributeInstance\s+(\w+)\s*=\s*\w+\s*\.\s*getAttribute\s*\(\s*Attributes\s*\.\s*ATTACK_DAMAGE\s*\)"
)
RE_ATTRLESS = re.compile(r"\bboolean\s+attrless\s*=\s*(\w+)\s*==\s*null\s*;")
RE_MAGIC = re.compile(r"magicAbsorbFactor\s*\(")
RE_GATE_BLOCK = re.compile(r"if\s*\(\s*!?\s*attrless\s*\)\s*\{[^{}]*magicAbsorbFactor", re.S)
RE_GATE_TERN = re.compile(r"attrless\s*\?[^;]{0,400}magicAbsorbFactor", re.S)
RE_PLAYER_READ = re.compile(
    r"\b(?:player\s*\.\s*getAttribute(?:Value)?\s*\(\s*Attributes\s*\.\s*ATTACK_DAMAGE\s*\)"
    r"|DiceCombatModifiers\s*\.\s*playerAttackDamage\s*\(\s*player\s*\))"
)

# ─────────────────── 08 负向对照夹具(修复前的真实代码,内嵌) ───────────────────
# 来源: 提交 `d91fa390`(`fix(event-choice): 二选一界面退出强制触发首个事件 …`)——
# 修复前的 NeoForge 26.1.2 样本。
# 只截取「够触发判据」的最小区段(逐字节照抄,未改一个字符):
#   neo    `neoforge-26.1.2/src/main/java/com/merlinkitsune/astral_dice/combat/DiceCombatEvents.java`
#          L1033-L1084 `resolveMobMeleeAttack`(含 `magicAbsorbFactor` 减免段、对 `enchantedMobAttack`
#          的调用)+ L1117-L1124 `enchantedMobAttack`(**无守卫的** ATTACK_DAMAGE 读点)
#          + L610 玩家侧 `player.getAttributeValue(ATTACK_DAMAGE)` 单行(06 判据的反面基准)。
# 判据文本匹配前照旧先过 `strip_comments`,注释里的旧写法既骗不过也坑不了断言。
OLD_NEO_SNIPPET = """
    private static void resolveMobMeleeAttack(Mob mob, Player target, LivingDamageEvent.Pre event,
                                              DamageSource source, double victimFactor) {
        if (mob.level().isClientSide() || target.level().isClientSide()) return;
        // 仅近战:直接伤害实体必须就是生物本身(弓箭/三叉戟/药水等投掷物的 directEntity 不是 Mob,
        // 已在入口分流处被排除;此处再排除「生物发射但 directEntity 仍指向本身」的少数特殊攻击)。
        if (source.getDirectEntity() != mob) return;

        // 对骰成立条件:玩家装备骰子。未装备 ⇒ 双方均不掷,退化为按基础攻防值直接结算。
        boolean opposed = hasDice(target);
        int mobRoll = 0;
        int playerRoll = 0;
        int defenseCardSum = 0;
        if (opposed) {
            mobRoll = rollDice(6);
            playerRoll = rollCombatDie(target);
            var targetCurios = CuriosApi.getCuriosInventory(target);
            if (targetCurios.isPresent()) {
                var diceResult = targetCurios.get().findFirstCurio(DiceCurioItem::isDiceItem);
                if (diceResult.isPresent()) {
                    ItemStack dice = diceResult.get().stack();
                    WeaponEnhancement enh = dice.getOrDefault(ModDataComponents.WEAPON_ENHANCEMENT.get(), null);
                    if (enh != null) {
                        defenseCardSum = sumEquippedDefenseCardPoints(target, dice, enh);
                    }
                }
            }
        }

        // 生物武器附魔:按原版 Mob#doHurtTarget —— dmg = modifyDamage(level, weaponItem, target, damageSource, dmg)
        // (**替换式**:返回的已是「属性值 + 附魔」的合成值,而非增量)。
        double mobAttack = com.merlinkitsune.starengine.combat.TargetBattleStats.baseAttack(mob)
                + enchantedMobAttack(mob, target, source)
                + mobRoll;
        double playerDefense = com.merlinkitsune.starengine.combat.CombatFormula.playerDefense(
                target.getArmorValue(), target.getAttributeValue(Attributes.ARMOR_TOUGHNESS))
                + playerRoll + defenseCardSum;

        float finalDmg = com.merlinkitsune.starengine.combat.DiceBattleResolver
                .resolve(mobAttack, playerDefense);
        // 受击方(玩家)「抗性提升 + 保护附魔」乘算因子 —— 与「玩家→生物」路径**对称**应用
        // (2026-09-26 裁决①:两条路径必须用同一口径,不得一边丢弃、一边泄漏)。
        finalDmg *= com.merlinkitsune.starengine.combat.VanillaMitigation.magicAbsorbFactor(
                resistanceAmplifierOf(target), protectionPointsOf(target, source));
        finalDmg *= (float) victimFactor;
        event.setNewDamage(finalDmg);
        // 跳数字:与玩家攻击同一出口(登记组别,由 DamageNumberAggregator 在管线终值上取值)
        DamageNumberAggregator.tag(target, source, DamageNumberAggregator.Group.ATTACK);
        // 防御牌耐久:每次受到骰战攻击,防御方装备的所有防御牌各扣 1 点(仅在对骰成立时)
        if (opposed) {
            consumeAllDefenseCardDurability(target);
        }
    }

    private static double enchantedMobAttack(Mob mob, Entity target, DamageSource source) {
        float base = (float) mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (!(mob.level() instanceof net.minecraft.server.level.ServerLevel level)) {
            return base;
        }
        return net.minecraft.world.item.enchantment.EnchantmentHelper.modifyDamage(
                level, mob.getWeaponItem(), target, source, base);
    }

        double rawAttackDamage = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
"""

OLD_SNIPPETS: dict[str, str] = {
    "neo-26.1.2": OLD_NEO_SNIPPET,
}


# ────────────────────────── source helpers ──────────────────────────
def strip_comments(text: str) -> str:
    """把 `//` 与 `/* */` 注释清空,保留字符偏移与换行;字符串字面量原样保留。"""
    out: list[str] = []
    i = 0
    n = len(text)
    in_line = in_block = in_str = False
    while i < n:
        c = text[i]
        nxt = text[i + 1] if i + 1 < n else ""
        if in_line:
            out.append("\n" if c == "\n" else " ")
            if c == "\n":
                in_line = False
            i += 1
            continue
        if in_block:
            if c == "*" and nxt == "/":
                out.append("  ")
                i += 2
                in_block = False
                continue
            out.append("\n" if c == "\n" else " ")
            i += 1
            continue
        if in_str:
            out.append(c)
            if c == "\\" and nxt:
                out.append(nxt)
                i += 2
                continue
            if c == '"':
                in_str = False
            i += 1
            continue
        if c == "/" and nxt == "/":
            in_line = True
            out.append(" ")
            i += 1
            continue
        if c == "/" and nxt == "*":
            in_block = True
            out.append(" ")
            i += 1
            continue
        if c == '"':
            in_str = True
        out.append(c)
        i += 1
    return "".join(out)


class Doc:
    """一个 java 源文件:原文 + 去注释代码 + 行号查找。"""

    def __init__(self, text: str, name: str, raw: bytes | None = None) -> None:
        self.name = name
        self.text = text
        self.raw = raw if raw is not None else text.encode("utf-8")
        self.code = strip_comments(text)
        self.lines = self.code.splitlines()
        self.raw_lines = self.text.splitlines()

    @classmethod
    def from_path(cls, path: Path, line_root: Path) -> "Doc":
        raw = path.read_bytes()
        return cls(raw.decode("utf-8"), path.relative_to(line_root).as_posix(), raw)

    def find_re(self, pattern: re.Pattern[str]) -> list[int]:
        return [i for i, line in enumerate(self.lines, start=1) if pattern.search(line)]

    def find_all_re(self, pattern: re.Pattern[str]) -> list[int]:
        """跨行匹配;返回命中起始行(按 `\\n` 前缀计数)。"""
        text = "\n".join(self.lines)
        return [text[: m.start()].count("\n") + 1 for m in pattern.finditer(text)]

    def first(self, needle: str) -> int | None:
        for i, line in enumerate(self.lines, start=1):
            if needle in line:
                return i
        return None

    def body(self, needle: str) -> tuple[int, int, str] | None:
        """`needle` 所在方法的花括号配平体,返回 (起行, 止行, 体文本)。"""
        start = self.first(needle)
        if start is None:
            return None
        depth = 0
        opened = False
        body: list[str] = []
        for idx in range(start, len(self.lines) + 1):
            line = self.lines[idx - 1]
            for ch in line:
                if ch == "{":
                    depth += 1
                    if not opened:
                        opened = True
                        continue
                elif ch == "}":
                    depth -= 1
                    if opened and depth == 0:
                        return (start, idx, "\n".join(body))
            if opened:
                body.append(line)
        return None

    def body_of_text_region(self, start: int, end: int) -> str:
        return "\n".join(self.lines[start - 1 : end])


def loc(doc: Doc, n: int | None) -> str:
    return f"{doc.name}:L{n}" if n is not None else f"{doc.name}:MISSING"


def locs(doc: Doc, ns: list[int]) -> str:
    return "[" + ", ".join(f"L{n}" for n in ns) + "]" if ns else "[none]"


# ────────────────────────── assertions (纯函数判据) ──────────────────────────
def evaluate_doc(
    tag: str, cfg: dict[str, str], doc: Doc
) -> tuple[list[tuple[str, bool, str]], list[tuple[str, str]]]:
    """跑 01-06 判据;入参只是一份源码 `Doc`(不读盘、不碰版本库)。

    返回值 `results` 中每条以 `f"{tag}-"` 为前缀,`ok=True` 即该条判据在**这份文本**上成立;
    01-06 全绿 ⇔ 「这段文本属于已修复形态」。08 负向对照把修复前的夹具喂进来,要求它不绿。
    """
    results: list[tuple[str, bool, str]] = []
    warnings: list[tuple[str, str]] = []

    def check(name: str, ok: bool, detail: str) -> None:
        results.append((f"{tag}-{name}", ok, detail))

    mob_body = doc.body("private static void resolveMobMeleeAttack(")
    mob_start, mob_end = (mob_body[0], mob_body[1]) if mob_body else (None, None)
    mob_text = mob_body[2] if mob_body else ""

    # ── 01 崩溃读点已消失 ─────────────────────────────────────────
    crash = doc.find_re(RE_CRASH)
    check(
        "01 no unguarded mob.getAttributeValue(ATTACK_DAMAGE)",
        bool(mob_body) and not crash,
        f"hits {locs(doc, crash)} (expected [none]); resolveMobMeleeAttack @ {loc(doc, mob_start)}-L{mob_end}"
        if mob_body
        else "resolveMobMeleeAttack( MISSING",
    )

    # ── 02 C1 存在: 实例 + attrless ───────────────────────────────
    inits = [
        (m.group(1), n)
        for n in doc.find_re(RE_ATTR_INIT)
        for m in [RE_ATTR_INIT.search(doc.lines[n - 1])]
        if m
    ]
    attrless_hits = [
        (m.group(1), n)
        for n in doc.find_re(RE_ATTRLESS)
        for m in [RE_ATTRLESS.search(doc.lines[n - 1])]
        if m
    ]
    attrvar = next((v for v, _ in attrless_hits), None)
    init_var = next((v for v, _ in inits), None)
    ok2 = (
        bool(mob_body)
        and attrvar is not None
        and init_var is not None
        and attrvar == init_var
        and any(mob_start is not None and mob_start <= n <= mob_end for _, n in inits)
        and any(mob_start is not None and mob_start <= n <= mob_end for _, n in attrless_hits)
    )
    check(
        "02 C1: AttributeInstance null-check (attrless flag)",
        ok2,
        f"AttributeInstance {init_var or '?'} = mob.getAttribute(...) @ {locs(doc, [n for _, n in inits])}; "
        f"attrless = {attrvar or '?'} == null @ {locs(doc, [n for _, n in attrless_hits])}",
    )

    # ── 03 C2 attrless 分支 + 代理值 ──────────────────────────────
    proxy_hits = [n for n in doc.find_all_re(re.compile(cfg["proxy_re"], re.S))]
    proxy_in_mob = [n for n in proxy_hits if mob_start is not None and mob_start <= n <= mob_end]
    ok3 = bool(proxy_in_mob)
    detail3 = f"proxy '{cfg['proxy']}' @ {locs(doc, proxy_hits)} (inside resolveMobMeleeAttack: {locs(doc, proxy_in_mob)})"
    ok3 = ok3 and "event.addReductionModifier(DamageContainer.Reduction.ARMOR" in doc.text
    ok3 = ok3 and "state.capturePreArmorDamage(hit.getNewDamage())" in doc.text
    ok3 = ok3 and "float preArmorDamage = hit.preArmorDamage();" in doc.text
    check("03 C2: attrless branch exists, proxy = this hit's vanilla damage", ok3, detail3)

    # ── 04 magicAbsorbFactor 未在 attrless 下被跳过 ───────────────
    magic_hits = [n for n in doc.find_all_re(RE_MAGIC) if mob_start is not None and mob_start <= n <= mob_end]
    gate_block = RE_GATE_BLOCK.search(mob_text)
    gate_tern = RE_GATE_TERN.search(mob_text)
    ok4 = len(magic_hits) >= 1 and gate_block is None and gate_tern is None
    detail4 = f"magicAbsorbFactor( @ {locs(doc, magic_hits)}; gated-by-attrless: block={bool(gate_block)} tern={bool(gate_tern)}"
    check("04 magicAbsorbFactor NOT skipped on the attrless path", ok4, detail4)

    # ── 04b 判据说明留在代码里 ───────────────────────────────────
    anchor = magic_hits[0] if magic_hits else None
    window = ""
    if anchor is not None:
        window = "\n".join(doc.raw_lines[max(0, anchor - 10) : anchor])
    markers = ("preArmorDamage", "抗性与保护附魔在这里计入一次")
    ok4b = all(marker in window for marker in markers)
    check(
        "04b in-code criterion note above magicAbsorbFactor",
        ok4b,
        f"criterion note {'found' if ok4b else 'missing'} within 10 lines above {loc(doc, anchor)}",
    )

    # ── 05 属性值只在有属性的近战路径读取 ───────────────────────
    block = re.search(r"if\s*\(\s*opposed\s*&&\s*!\s*attrless\s*\)\s*\{([^{}]*)\}", mob_text)
    read = f"DiceCombatModifiers.diceAttackAttribute(mob, {init_var}, hit.weapon())"
    ok5 = block is not None and block.group(1).count(read) == mob_text.count(read) == 1
    detail5 = f"{read} is limited to the opposed branch with a non-null attribute"
    check("05 C1 guard precedes the attack attribute value read", ok5, detail5)

    # ── 06 玩家侧读点未被误伤 ───────────────────────────────────
    player_hits = doc.find_re(RE_PLAYER_READ)
    check(
        "06 player-side attack attribute read intact",
        bool(player_hits),
        f"player attack attribute read @ {locs(doc, player_hits)}",
    )

    return results, warnings


def evaluate(tag: str, cfg: dict[str, str], root: Path) -> tuple[list[tuple[str, bool, str]], list[tuple[str, str]]]:
    """正向断言: 读工作树文件,过 01-06 判据(纯函数),再补 09 行尾检查。"""
    pkg = root / cfg["dir"]
    line_root = pkg / SRC_PKG
    path = pkg / COMBAT_REL
    doc = Doc.from_path(path, line_root)

    results, warnings = evaluate_doc(tag, cfg, doc)

    # ── 09 行尾(硬断言): 本仓以 LF 为准,工作树不得出现任何 CR ──────────────
    crlf = doc.raw.count(b"\r\n")
    cr = doc.raw.count(b"\r")
    bare_cr = cr - crlf
    results.append(
        (
            f"{tag}-09 line endings: LF only (crlf=0, bare_cr=0)",
            cr == 0,
            f"LF-only baseline: crlf={crlf}, bare_cr={bare_cr}, cr_bytes={cr} "
            f"(expected cr_bytes=0; index and worktree are both LF in this repo)",
        )
    )

    # 软检查通道保留(当前没有软检查): 09 已从 WARN 升为硬断言。
    return results, warnings


def negative_control(results: list[tuple[str, bool, str]]) -> None:
    """08: 同一组判据(01-07)跑在**内嵌的修复前夹具**上,必须判红,且必须红在 01。

    不再读取任何版本库历史 ⇒ 在浅克隆 / 无 `.git` 历史的 CI 检出上结论一致。
    """
    for tag, cfg in LINES.items():
        fixture = OLD_SNIPPETS[tag]
        odoc = Doc(fixture, f"fixture@d91fa390:{cfg['dir']}")
        sub_results, _ = evaluate_doc(tag, cfg, odoc)
        prefix = f"{tag}-"
        failing = [name[len(prefix) :] if name.startswith(prefix) else name for name, ok, _ in sub_results if not ok]
        green = all(ok for _, ok, _ in sub_results)
        crash_detector_red = any(
            name.startswith(f"{tag}-01 ") and not ok for name, ok, _ in sub_results
        )
        ok = (not green) and crash_detector_red
        detail = (
            f"fixture=d91fa390:{cfg['dir']} ({len(odoc.lines)} lines); "
            f"verdict on fixture={'GREEN (gate cannot be contrasted)' if green else 'RED (expected)'}; "
            f"failing sub-assertions={failing or '[none]'}; "
            f"01 crash-read detector red={crash_detector_red}"
        )
        if green:
            detail += " -> fixture is the FIXED form: criterion 01 failed to detect the un-fixed form (false green)"
        elif not crash_detector_red:
            detail += " -> fixture is red for other reasons, criterion 01 unproven"
        results.append((f"{tag}-08 negative control (embedded pre-fix fixture must FAIL)", ok, detail))


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        description="Attrless melee damage guard for NeoForge 26.1.2"
    )
    parser.add_argument(
        "--root",
        default=str(REPO_ROOT),
        help="Root containing neoforge-26.1.2/",
    )
    args = parser.parse_args(argv)

    root = Path(args.root).resolve()
    print(f"[root] {root}")
    for tag, cfg in LINES.items():
        print(f"[target:{tag}] {root / cfg['dir'] / COMBAT_REL}")

    missing = [str(root / cfg["dir"] / COMBAT_REL) for cfg in LINES.values() if not (root / cfg["dir"] / COMBAT_REL).is_file()]
    if missing:
        print()
        print("[FAIL] 00 target files present  [missing: " + ", ".join(missing) + "]")
        print()
        print("RESULT: FAIL")
        return 1

    print()
    results: list[tuple[str, bool, str]] = []
    warnings: list[tuple[str, str]] = []
    for tag, cfg in LINES.items():
        line_results, line_warnings = evaluate(tag, cfg, root)
        results.extend(line_results)
        warnings.extend(line_warnings)
    negative_control(results)

    print()
    for name, ok, detail in results:
        print(f"[{'OK' if ok else 'FAIL'}] {name}  [{detail}]")
    for name, detail in warnings:
        print(f"[WARN] {name}  [{detail}]")
    all_ok = all(ok for _, ok, _ in results)
    print()
    print("RESULT: " + ("PASS" if all_ok else "FAIL"))
    return 0 if all_ok else 1


if __name__ == "__main__":
    sys.exit(main())
