#!/usr/bin/env python3
"""核对三线创造栏的角色顺序、筹码分组、品质和完整性。运行时可传 --quiet。"""
import argparse
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA = Path("src/main/java/com/merlinkitsune/astral_dice")
LINES = ("forge-1.20.1", "neoforge-1.21.1", "neoforge-26.1.2")
# Astral Party Wiki / Characters / Visual List，金鲤补在常规角色末尾。
SIGNS = """
mimi parunan fanny alana komachi padman papara ren z3000 pandaman lulu fen
haiqing misaki nardis jasmine luka nancy_lu megas zhao al rin teru moses
mamushi inkshadow bonnie lingling sykes souri
kangel ame jill dorothy hanna sherry hiro ema
deepseek claude gpt gemini
""".split()
SCHOOLS = ("starlight", "healing", "mark", "charge")
TIERS = {"rare": 1, "epic": 2, "legendary": 3}
ACCEPT = re.compile(r"output\.accept\(ModItems\.(\w+)\.get\(\)\)")


def code(path):
    return re.sub(r"//[^\n]*|/\*.*?\*/", "", path.read_text(encoding="utf-8"), flags=re.S)


def check(line, shared):
    project = ROOT / line
    tags = project / "src/main/resources/data/astral_dice/tags" / ("items" if line.startswith("forge-") else "item")

    def tag(name):
        entries = json.loads((tags / (name + ".json")).read_text(encoding="utf-8"))["values"]
        return {entry.removeprefix("astral_dice:") for entry in entries}

    registry = code(project / JAVA / "item/ModItems.java")
    items = {field: (item, body) for field, item, body in re.findall(
        r'\b(\w+)\s*=\s*registerItem\(\s*"(\w+)"([^;]+);', registry)}
    tab = code(project / JAVA / "init/ModCreativeTabs.java")
    for method in ("addSigns", "addChips"):
        hook = "CreativeItemOrder." + method + "(output::accept);"
        if tab.count(hook) != 1:
            raise ValueError("缺少或重复调用 " + method)
        body = shared.split("void " + method + "(", 1)[1].split("}", 1)[0]
        tab = tab.replace(hook, body)
    fields = ACCEPT.findall(tab)
    if "REPULSION" in fields or fields.count("EFFECT_CARD_REPULSION") != 1:
        raise ValueError("强化拒止只应显示效果牌")
    visible = [items[f][0] for f in fields if f in items]
    if any(visible.count(material) != 1 for material in ("blank_sign", "blank_chip")):
        raise ValueError("空白立牌和空白筹码应各显示一次")
    signs = tag("signs") - {"blank_sign"}
    chips = tag("chips") - {"blank_chip"}
    roster = [item for item in visible if item in signs]
    if roster != [name + "_sign" for name in SIGNS] or signs != set(roster):
        raise ValueError(f"角色名单或顺序不符 {roster}")
    ordered = [item for item in visible if item in chips]
    if not ordered or set(ordered) != chips or len(ordered) != len(chips):
        raise ValueError(f"筹码缺失或重复 {sorted(chips - set(ordered))}")
    if visible[visible.index(roster[0]):visible.index(ordered[-1]) + 1] != roster + ordered:
        raise ValueError("角色与筹码必须连续展示，立牌在前")
    groups = [tag("school_" + key) for key in SCHOOLS]
    exclusive = tag("exclusive_chips")
    groups.extend([chips - set.union(*groups) - exclusive, exclusive])
    if set.union(*groups) != chips or sum(map(len, groups)) != len(chips):
        raise ValueError("筹码标签存在交叉或非筹码条目")
    tiers = {key: TIERS[m.group(1)] for key, body in items.values() if key in chips
             if (m := re.search(r"AstralRarities\.(\w+)\(\)", body))}
    group = {item: i for i, members in enumerate(groups) for item in members}
    expected = sorted(ordered, key=lambda key: (group[key], tiers[key]))
    if ordered != expected:
        raise ValueError(f"筹码没有按组及品质升序排列，预期 {expected}")
    return roster, ordered


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--quiet", action="store_true")
    args = parser.parse_args()
    shared = code(ROOT / "common" / JAVA / "init/CreativeItemOrder.java")
    baseline = None
    for line in LINES:
        try:
            current = check(line, shared)
            if baseline is not None and current != baseline:
                raise ValueError("同档顺序与其他版本不同")
        except (KeyError, IndexError, OSError, ValueError) as exc:
            raise SystemExit(f"GATE: FAIL {line} {exc}") from exc
        baseline = current
        if not args.quiet:
            print(f"{line}: {len(current[0])} signs, {len(current[1])} chips")
    print("GATE: PASS (3 loaders)")


if __name__ == "__main__":
    main()
