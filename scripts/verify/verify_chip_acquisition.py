#!/usr/bin/env python3
"""Verify chip acquisition and the retired crafting paths on all three active loaders."""

import argparse
from decimal import Decimal
import json
from pathlib import Path
import re
import sys


LOADERS = {"forge-1.20.1": "items", "neoforge-1.21.1": "item", "neoforge-26.1.2": "item"}
NS = "astral_dice:"
BLANK_CHIP = NS + "blank_chip"
GOLDEN_PLATE = NS + "golden_star_plate"
REMOVED_CONDITION = NS + "chip_recipes_enabled"
# At half of Java Float.MIN_VALUE, round-to-nearest still produces zero.
HALF_MIN_FLOAT = Decimal.from_float(2.0 ** -150)


def load(path):
    return json.loads(path.read_text(encoding="utf-8"), parse_float=Decimal)


def item_tag(path):
    return {entry if isinstance(entry, str) else entry["id"] for entry in load(path)["values"]}


def recipe_result(recipe):
    result = recipe.get("result")
    return result.get("id", result.get("item")) if isinstance(result, dict) else result


def loot_contains(tree, item):
    if isinstance(tree, list):
        return any(loot_contains(entry, item) for entry in tree)
    if isinstance(tree, dict):
        entry_matches = tree.get("name") == item or (
            tree.get("type") == "minecraft:loot_table" and tree.get("value") == item
        )
        return entry_matches or any(loot_contains(value, item) for value in tree.values())
    return False


def injects_into(injections, chest, table):
    return any(rule.get("target_kind") == "chest"
               and chest in rule.get("targets", ())
               and rule.get("table") == table
               and not rule.get("require_player_kill", False)
               for rule in injections["rules"])


def has_positive_weight(entry):
    weight = entry.get("weight", 1)
    return type(weight) in (int, Decimal) and 1 <= weight <= 2_147_483_647 and weight == int(weight)


def has_guaranteed_roll(table, entry_type, name):
    if table.get("functions"):
        return False
    for pool in table["pools"]:
        entries = pool.get("entries", ())
        if pool.get("rolls") != 1 or pool.get("conditions") or pool.get("functions") or len(entries) != 1:
            continue
        entry = entries[0]
        if (entry.get("type") == entry_type and entry.get("name") == name
                and has_positive_weight(entry) and not entry.get("conditions") and not entry.get("functions")):
            return True
    return False


def has_positive_chance(conditions):
    for condition in conditions:
        chance = condition.get("chance")
        if (condition.get("condition") != "minecraft:random_chance"
                or type(chance) not in (int, Decimal) or not HALF_MIN_FLOAT < chance <= 1):
            return False
    return True


def has_positive_chest_reward(table, item):
    """Check one-roll item pools with the numeric random chance used by the bundled rewards."""
    if table.get("type") != "minecraft:chest" or table.get("functions"):
        return False
    for pool in table["pools"]:
        rolls = pool.get("rolls")
        if type(rolls) not in (int, Decimal) or rolls != 1 or pool.get("functions"):
            continue
        if not has_positive_chance(pool.get("conditions", ())):
            continue
        for entry in pool.get("entries", ()):
            if (entry.get("type") == "minecraft:item" and entry.get("name") == item
                    and has_positive_weight(entry) and not entry.get("functions")
                    and has_positive_chance(entry.get("conditions", ()))):
                return True
    return False


def display_code(path):
    """Exclude Java comments and string literals from the creative tab scan."""
    return re.sub(r'"(?:\\.|[^"\\])*"|//[^\n]*|/\*.*?\*/', " ", path.read_text(encoding="utf-8"), flags=re.S)


def collect_errors(project, tag_dir, common):
    main = project / "src/main"
    data = main / "resources/data"
    java = main / "java/com/merlinkitsune/astral_dice"
    chips = item_tag(data / f"astral_dice/tags/{tag_dir}/chips.json")
    if not chips or BLANK_CHIP not in chips:
        raise ValueError(f"{project.name}: missing chip tag or blank chip")
    equipped = chips - {BLANK_CHIP}
    slot = item_tag(data / f"curios/tags/{tag_dir}/chip.json")
    catalog = (java / "shop/ChipShopCatalog.java").read_text(encoding="utf-8")
    sellable = {NS + item for item in re.findall(r'\be\("([^"]+)"', catalog)}
    source = (java / "item/ModItems.java").read_text(encoding="utf-8")
    registered = {constant: NS + name for constant, name in
                  re.findall(r'\b(\w+)\s*=\s*registerItem\(\s*"([a-z0-9_]+)"', source)}
    tab = display_code(java / "init/ModCreativeTabs.java")
    if "CreativeItemOrder.addChips(output::accept);" in tab:
        order = common.parent / "java/com/merlinkitsune/astral_dice/init/CreativeItemOrder.java"
        tab += display_code(order).partition("void addChips(")[2].partition("}")[0]
    visible = {registered.get(constant) for constant in
               re.findall(r'output\.accept\(ModItems\.([A-Z0-9_]+)\.get\(\)\)', tab)}

    errors = []
    for description, diff in (
        ("Unregistered chips", chips - set(registered.values())),
        ("Chips missing from the creative tab", chips - visible),
        ("Chip slot differs from the equipped chip tag", equipped ^ slot),
        ("Shop catalog differs from the equipped chip tag", equipped ^ sellable),
    ):
        if diff:
            errors.append(f"{description}: {', '.join(sorted(diff))}")

    retired = chips | {GOLDEN_PLATE}
    for resources in (data, project / "src/generated/resources/data", common / "data"):
        for directory in ("recipes", "recipe"):
            for path in resources.glob(f"*/{directory}/**/*.json"):
                if recipe_result(load(path)) in retired or REMOVED_CONDITION in path.read_text(encoding="utf-8"):
                    errors.append(f"Retired crafting recipe: {path.relative_to(project.parent)}")

    datagen = (java / "datagen/ModRecipeProvider.java").read_text(encoding="utf-8")
    built = re.findall(r'\.(?:shaped|shapeless)\((?:items,\s*)?RecipeCategory\.\w+,\s*ModItems\.(\w+)\.get\(\)', datagen)
    for constant in sorted(set(built)):
        if registered.get(constant) in retired:
            errors.append(f"Datagen still creates a crafting recipe for {registered[constant]}")

    config = (java / "config/ModCommonConfig.java").read_text(encoding="utf-8")
    if re.search(r'define\(\s*"enable_chip_recipes"', config):
        errors.append("The chip crafting option is still defined")

    loot_dir = data / "astral_dice" / ("loot_tables" if tag_dir == "items" else "loot_table")
    if not has_positive_chest_reward(load(loot_dir / "chests/golden_star_plate.json"), GOLDEN_PLATE):
        errors.append("The ominous vault reward must have a positive chance for a golden star plate")
    injections = load(common / "data/astral_dice/astral_dice/loot/injection.json")
    buried = load(loot_dir / "chests/buried_treasure.json")
    if (not injects_into(injections, "minecraft:chests/buried_treasure", NS + "chests/buried_treasure")
            or not has_guaranteed_roll(buried, "minecraft:item", BLANK_CHIP)):
        errors.append("Buried treasure must grant the guaranteed Blank Chip through its injection")

    bonuses = load(data / "astral_dice/astral_dice/loot/golden_star_plate.json")["rules"]
    city = "minecraft:chests/end_city_treasure"
    end_city_rules = [rule for rule in bonuses if rule["target_kind"] == "chest_bonus"
                      and city in rule["targets"] and not rule.get("third_party_only")]
    fallback = [rule for rule in bonuses if rule["target_kind"] == "chest_bonus"
                and rule.get("third_party_only") and rule["targets"] == ["*:*"]]
    if len(end_city_rules) != 1 or len(fallback) != 1:
        errors.append("End City and third-party chests must each have one golden star plate rule")
    gold_table = NS + "chests/golden_star_plate"
    for rule in bonuses:
        table_id = rule["table"]
        if table_id == gold_table:
            errors.append("Structure chests must use a reward table independent of ominous vaults")
        if not has_positive_chest_reward(load(loot_dir / (table_id.removeprefix(NS) + ".json")), GOLDEN_PLATE):
            errors.append(f"No positive chance for a golden star plate in {table_id}")

    end_city = load(loot_dir / "chests/end_city.json")
    if loot_contains(end_city, gold_table) or loot_contains(end_city, GOLDEN_PLATE):
        errors.append("The End City table grants golden star plates twice")
    vault = "minecraft:chests/trial_chambers/reward_ominous"
    if not injects_into(injections, vault, gold_table) or any(vault in rule["targets"] for rule in bonuses):
        errors.append("Ominous vaults must use the existing golden star plate pool only")
    return chips, errors


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("root", nargs="?", type=Path, default=Path(__file__).resolve().parents[2])
    root = parser.parse_args().root.resolve()
    expected = None
    errors = []
    try:
        for line, tag_dir in LOADERS.items():
            chips, findings = collect_errors(root / line, tag_dir, root / "common/src/main/resources")
            if expected is not None and expected != chips:
                findings.append(f"Chip tag differs between loaders: {sorted(expected ^ chips)}")
            expected = chips
            errors.extend(f"{line}: {finding}" for finding in findings)
            print(f"{line}: {len(chips) - 1} equippable chips, {len(findings)} findings")
    except (OSError, ValueError, TypeError, KeyError) as exc:
        print(f"RESULT: ERROR ({exc})", file=sys.stderr)
        return 2
    for error in errors:
        print(error, file=sys.stderr)
    print("RESULT: FAIL" if errors else "RESULT: PASS")
    return int(bool(errors))


if __name__ == "__main__":
    sys.exit(main())
