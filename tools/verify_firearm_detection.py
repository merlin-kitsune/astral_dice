#!/usr/bin/env python3
"""Check Astral Dice damage IDs, melee eligibility and the pinned Minecraft mod samples.

    python tools/verify_firearm_detection.py          # offline, requires temp/t04/mods
    python tools/verify_firearm_detection.py --fetch  # fetch missing files, then verify
    python tools/verify_firearm_detection.py --jars <sample-directory>
    python tools/verify_firearm_detection.py --no-jars  # source-only diagnostic

Samples are read as ZIP archives. They are never loaded into a game or committed.
"""
import argparse
import hashlib
import io
import json
import os
from pathlib import Path
import re
import shutil
import sys
import tempfile
from urllib.parse import unquote
from urllib.request import Request, urlopen
from zipfile import BadZipFile, ZipFile

ROOT = Path(__file__).resolve().parents[1]
EVIDENCE = ROOT / "tools/firearm-detection-evidence.json"
DEFAULT_JARS = ROOT / "temp/t04/mods"
LINES = ("forge-1.20.1", "neoforge-1.21.1", "neoforge-26.1.2")
JAVA = Path("src/main/java/com/merlinkitsune/astral_dice")
COMMON = ROOT / "common" / JAVA
TINKER_WEAPONS = {
    "sword", "dagger", "hand_axe", "mattock", "cleaver", "sledge_hammer", "broad_axe",
    "javelin", "battlesign", "swasher", "minotaur_axe",
}
# Required inheritance chain, from the Minecraft base outward. Keep it independent of the manifest.
CONTROL_CLASSES = {
    "supplementaries:slingshot": ("net.mehvahdjukaar.supplementaries.common.items.SlingshotItem",),
    "anvilcraft:spectral_slingshot": (
        "dev.dubhe.anvilcraft.item.SpectralSlingshotItem",
        "dev.dubhe.anvilcraft.item.weapon.SpectralWeaponLauncherItem",
    ),
    None: (),  # Quark pickarang
}


def source(path):
    text = path.read_text(encoding="utf-8")
    return re.sub(r"//[^\n]*|/\*.*?\*/", "", text, flags=re.S)


def compact(text):
    return re.sub(r"\s+", "", text)


def method(java, signature):
    """Select the exact overload and ignore formatting of its body."""
    match = re.search(signature + r"\s*\{", java)
    if not match:
        raise ValueError("找不到方法 " + signature)
    depth = 1
    for index in range(match.end(), len(java)):
        if java[index] == "{":
            depth += 1
        elif java[index] == "}":
            depth -= 1
            if depth == 0:
                return compact(java[match.end():index])
    raise ValueError("方法体未闭合 " + signature)


def literals(java, name):
    block = re.search(r"\b" + name + r"\s*=\s*(?:Set|List)\.of\((.*?)\);", java, re.S)
    if not block:
        raise ValueError("找不到常量 " + name)
    return re.findall(r'"([^"]+)"', block[1])


def compare(errors, title, actual, expected):
    if sorted(actual) != sorted(expected):
        errors.append("%s: 实际 %s，预期 %s" % (title, sorted(actual), sorted(expected)))


def check_categories(ev, errors):
    expected = {}
    controls = [m["itemId"] for m in ev["slingshots"]]
    if len(controls) != len(CONTROL_CLASSES) or set(controls) != CONTROL_CLASSES.keys():
        errors.append("需分别提供 Supplementaries、AnvilCraft、Quark 各 1 份对照")
    if any("damageTypes" in m for m in ev["slingshots"]):
        errors.append("对照样本不能作为伤害样本处理")
    artifacts = [m["artifact"] for m in ev["mods"] + ev["slingshots"]]
    if len(artifacts) != len(set(artifacts)):
        errors.append("证据表中存在重复文件")
    if "tacz-neoforge-1.21.1-1.2.0.jar" not in artifacts or not any(
            name.startswith("tacz-1.20.1-") for name in artifacts):
        errors.append("TaCZ 缺少 Forge 1.20.1 或官方 NeoForge 1.21.1（1.2.0）样本")
    for mod in ev["mods"]:
        if not mod["damageTypes"]:
            errors.append(mod["artifact"] + " 未声明任何伤害类型")
        for entry in mod["damageTypes"]:
            key = entry["key"]
            category = entry.get("category", "GUN")
            if category not in ("GUN", "EXPLOSION") or expected.setdefault(key, category) != category:
                errors.append("证据表伤害分类冲突 " + key)
            if not entry.get("messageId"):
                errors.append("证据表缺少 messageId " + key)

    defaults = source(COMMON / "damage/DefaultDamageCategories.java")
    actual = {}
    for category, args in re.findall(r"register\(\s*sources,\s*Category\.(\w+),(.+?)\);", defaults, re.S):
        for key in re.findall(r'"([^"]+)"', args):
            if key in actual:
                errors.append("重复注册伤害源 " + key)
            actual[key] = category
    for key, category in expected.items():
        if actual.get(key) != category:
            errors.append("%s: 实际 %s，预期 %s" % (key, actual.get(key), category))
    for key, category in actual.items():
        if category == "GUN" and key not in expected:
            errors.append("未登记证据的枪弹伤害源 " + key)

    rules = source(COMMON / "damage/DamageRuleRegistry.java")
    classify = method(rules, r"static\s+Category\s+classifySource\([^)]*\)")
    lookup = classify.find("DefaultDamageCategories.find(id)")
    exact = classify.find(compact("if (builtin != null && builtin != Category.RANGED) return builtin;"))
    fallback = classify.find(compact("if (SpellDamageRegistry.matchesFirearmFallback(source)) return Category.GUN;"))
    if not 0 <= lookup < exact < fallback:
        errors.append("内置伤害分类须先于枪弹兜底判定")
    hit = method(rules, r"static\s+Hit\s+resolveHit\([^)]*\)")
    if "hasWeapon.test(attacker)" not in hit:
        errors.append("resolveHit 缺少进攻方武器检查")
    print("伤害源 %d，枪弹 %d，爆炸 %d" % (
        len(expected), list(expected.values()).count("GUN"), list(expected.values()).count("EXPLOSION")))


def check_melee(ev, errors):
    java = source(COMMON / "combat/DiceCombatWeapons.java")
    compare(errors, "命名空间", literals(java, "FIREARM_ITEM_NAMESPACES"), ev["namespaceWideExclusion"])
    compare(errors, "物品 ID", literals(java, "FIREARM_ITEM_IDS"), ev["itemIdExclusion"])
    tags = ROOT / "common/src/main/resources/data/astral_dice/tags"
    melee_types = json.loads((tags / "damage_type/melee.json").read_text(encoding="utf-8"))["values"]
    for damage_id in ("minecraft:spear", "minecraft:mace_smash", "mounts_of_mayhem:spear_damage"):
        if {"id": damage_id, "required": False} not in melee_types:
            errors.append("长矛或重锤缺少可选的近战伤害类型 " + damage_id)
    if any((entry if isinstance(entry, str) else entry["id"]) in
           {"tconstruct:thrown_tool", "tconstruct:melee_thrown_tool"} for entry in melee_types):
        errors.append("匠魂投掷物不能加入近战伤害标签")
    required = {"#minecraft:swords", "#minecraft:axes", "minecraft:trident"}
    spears = {"minecraft:" + material + "_spear" for material in
              ("wooden", "stone", "copper", "iron", "golden", "diamond", "netherite")}
    expected = {
        "dice_combat_weapons": required | spears | {
            "minecraft:mace", "#minecraft:spears", "#c:tools/melee_weapon", "#c:tools/axe",
            "#forge:tools/axes", "#c:tools/axes",
        },
        "dice_combat_swords_and_axes": {"#minecraft:swords", "#minecraft:axes",
                                         "#forge:tools/paxels", "#c:tools/paxel", "#cucumber:paxels"},
        "dice_combat_other_weapons": {"#farmersdelight:tools/knives", "#kaleidoscope_cookery:kitchen_knife",
                                       "tconstruct:javelin", "tconstruct:sledge_hammer",
                                       "mekanism:meka_tool", "mekanism:atomic_disassembler"},
        "dice_combat_extra_weapons": {"tconstruct:" + tool for tool in TINKER_WEAPONS} | {
            "enigmaticlegacy:eldritch_pan", "enigmaticdelicacy:voracious_pan",
            "mace_port:mace", "mace_backport:mace", "mekanism:meka_tool", "mekanism:atomic_disassembler",
            "#forge:tools/paxels", "#c:tools/paxel", "#cucumber:paxels",
            "#farmersdelight:tools/knives", "#kaleidoscope_cookery:kitchen_knife",
        },
        "dice_combat_tools": {"#minecraft:pickaxes", "#minecraft:shovels", "#minecraft:hoes"},
    }
    forbidden = {"kaleidoscope_cookery:pot", "#tconstruct:modifiable/melee/weapon",
                 "#tconstruct:modifiable/harvest/primary", "#c:tools/mining_tool",
                 "#minecraft:pickaxes", "#minecraft:shovels", "#minecraft:hoes"}
    for name, wanted in expected.items():
        forge, neo = [json.loads((tags / folder / (name + ".json")).read_text(encoding="utf-8"))
                      for folder in ("items", "item")]
        if forge != neo:
            errors.append(name + " 两种标签目录内容不一致")
        values = neo["values"]
        ids = {v if isinstance(v, str) else v["id"] for v in values}
        if wanted - ids:
            errors.append(name + " 缺少 " + str(sorted(wanted - ids)))
        if name != "dice_combat_tools" and ids & forbidden:
            errors.append(name + " 混入炒锅或宽泛工具标签 " + str(sorted(ids & forbidden)))
        for value in values:
            if isinstance(value, str) and (value in required or
                                           (name == "dice_combat_tools" and value.startswith(("minecraft:", "#minecraft:")))):
                continue
            if not isinstance(value, dict) or value.get("required") is not False:
                errors.append(name + " 可选武器或标签不能阻止低版本加载 " + str(value))
        if any(i.startswith(("astral_dice:", "#astral_dice:")) for i in ids):
            errors.append(name + " 不能把本模组的卡牌、立牌等物品加入武器名单")

    melee = method(java, r"static\s+boolean\s+isMeleeWeapon\([^)]*\)")
    gates = (
        "if (stack == null || stack.isEmpty()) return false;",
        "AstralDiceMod.MODID.equals(id.getNamespace()) || isFirearm(id.getNamespace(), id.toString())",
        "if (stack.is(ModTags.Items.DICE_COMBAT_EXTRA_WEAPONS)) return true;",
        "if (stack.is(Items.SHIELD) || item instanceof ProjectileWeaponItem",
        "if (item instanceof AxeItem) return true;",
        "if (!isDiggerItem && stack.is(ModTags.Items.DICE_COMBAT_WEAPONS) && !stack.is(ModTags.Items.DICE_COMBAT_TOOLS)) return true;",
        "if (stack.is(ItemTags.AXES) && stack.is(ItemTags.PICKAXES) && stack.is(ItemTags.SHOVELS)) return true;",
        "return hasMeleeToolAction.test(stack);",
    )
    positions = [melee.find(compact(test)) for test in gates]
    if min(positions) < 0 or positions != sorted(positions):
        errors.append("应先排除本模组物品与枪械，再依次检查补充名单、物品类型、武器标签与组合工具动作")
    exclusions = (
        "stack.is(Items.SHIELD)", "item instanceof ProjectileWeaponItem", "item instanceof BlockItem",
        "item instanceof ShearsItem", "item instanceof FishingRodItem",
        "item instanceof FlintAndSteelItem", "item instanceof BrushItem",
        "item instanceof BucketItem", "item instanceof SpyglassItem",
    )
    for test in exclusions:
        if compact(test) not in melee[positions[3]:positions[4]]:
            errors.append("通用近战标签缺少排除条件 " + test)
    item_check = method(java, r"static\s+boolean\s+isFirearm\([^)]*\)")
    if compact("return FIREARM_ITEM_NAMESPACES.contains(namespace) || FIREARM_ITEM_IDS.contains(id);") not in item_check:
        errors.append("枪械物品判定未使用命名空间和物品 ID 两张表")


def check_line(line, ev, errors):
    combat = ROOT / line / JAVA / "combat"
    dice = source(combat / "DiceCombatEvents.java")
    spell = source(combat / "SpellDamageRegistry.java")
    compare(errors, line + " 弹丸包名前缀", literals(spell, "FIREARM_PROJECTILE_PACKAGES"),
            ev["projectilePackagePrefixes"])
    fallback = method(spell, r"static\s+boolean\s+matchesFirearmFallback\([^)]*\)")
    if "FIREARM_PROJECTILE_PACKAGES" not in fallback or "cls.startsWith(pkg)" not in fallback:
        errors.append(line + " 未使用弹丸包名前缀")
    tool = method(dice, r"private\s+static\s+boolean\s+isMeleeWeapon\(ItemStack held\)")
    actions = "ToolActions" if line == "forge-1.20.1" else "ItemAbilities"
    pair = ("AXE_STRIP", "SHOVEL_FLATTEN") if line == "neoforge-26.1.2" else ("AXE_DIG", "PICKAXE_DIG")
    combo = " && ".join(f"stack.canPerformAction({actions}.{a})" for a in pair)
    expected = f"return tool && (stack.canPerformAction({actions}.SWORD_SWEEP) || ({combo}));"
    if "stack.is(ModTags.Items.DICE_COMBAT_TOOLS)" not in tool or compact(expected) not in tool:
        errors.append(line + " 未命中武器标签时，工具须能横扫或同时支持两种动作 " + str(pair))
    digger = "false" if line == "neoforge-26.1.2" else "held != null && held.getItem() instanceof DiggerItem"
    calls = (
        "return DiceCombatWeapons.isFirearmItem(stack);",
        "return isMeleeWeaponAttack((LivingEntity) player);",
        "return holder != null && isMeleeWeapon(holder.getMainHandItem());",
        "return DiceCombatWeapons.isMeleeWeapon(held, " + digger + ", stack ->",
        "attacker -> isMeleeWeapon(attacker.getMainHandItem()), DiceCombatEvents::findEquippedDie",
    )
    item_tags = source(combat.parent / "item/ModTags.java")
    for tag in ("dice_combat_weapons", "dice_combat_extra_weapons", "dice_combat_tools",
                "dice_combat_swords_and_axes", "dice_combat_other_weapons"):
        if tag.upper() not in item_tags or '"' + tag + '"' not in item_tags:
            errors.append(line + " 未绑定武器判定标签 " + tag)
    # 手持活体书页挥击应走普通近战，正常出牌仍由书页飞行命中结算。
    page = source(combat.parent / "item/card/LivingPageItem.java")
    flight = source(combat.parent / "event/LivingPageFlightScheduler.java")
    if ("LivingPageFlightScheduler.launch(" not in page or "ModDamageTypes.cardSpell(" not in flight
            or "LivingPageImpact.resolve(" not in flight):
        errors.append(line + " 活体书页出牌未走效果牌伤害路径")
    body = compact(dice)
    for call in calls:
        if compact(call) not in body:
            errors.append(line + " 缺少 " + call)
    shared = (ROOT / "common/src/main/java/com/merlinkitsune/astral_dice/combat/Counterattack.java").read_text(encoding="utf-8")
    if "doubleattack=attackPower(player,ctx,stats);" not in compact(shared):
        errors.append(line + " 反击未调用攻击力计算")
    counter = method(shared, r"static\s+double\s+attackPower\([^)]*\)")
    base = method(dice, r"static\s+double\s+counterBase\(LivingEntity actor\)")
    if ("DiceCombatEvents.counterBase(player)" not in counter
            or "DiceCombatModifiers.playerBaseAttackDamage(player)" not in base
            or "DiceCombatModifiers.diceAttackAttribute(actor," not in base
            or compact("return DiceCombatEvents.finishDiceAttack(ctx, stats, attack, multiplier);") not in counter
            or "highestHeldMeleeBaseDamage(" in counter + base):
        errors.append(line + " 反击应使用当前攻击属性与共享牌点结算")


def sha512(path):
    digest = hashlib.sha512()
    with path.open("rb") as stream:
        for data in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(data)
    return digest.hexdigest()


def sample_path(directory, sample, fetch):
    name = sample["artifact"]
    url = sample["url"]
    if (not re.fullmatch(r"[\w.+-]+\.jar", name)
            or not re.fullmatch(r"https://cdn\.modrinth\.com/data/\w+/versions/\w+/[\w.%+-]+", url)
            or unquote(url.split("/")[-1]) != name):
        raise ValueError("无效的样本名称或来源")
    path = directory / name
    if not path.exists():
        if not fetch:
            raise ValueError("缺少样本，请使用 --fetch 或指定完整的 --jars 目录")
        directory.mkdir(parents=True, exist_ok=True)
        request = Request(url, headers={"User-Agent": "AstralDice/local-compat-check"})
        with tempfile.TemporaryDirectory(dir=directory) as temp:
            partial = Path(temp) / name
            with urlopen(request, timeout=90) as src, partial.open("xb") as dst:
                shutil.copyfileobj(src, dst)
            if sha512(partial) != sample["sha512"]:
                raise ValueError("下载内容的 SHA-512 不符")
            # Publish only a verified file. A concurrent download must not be overwritten.
            os.link(partial, path)
    if sha512(path) != sample["sha512"]:
        raise ValueError("SHA-512 不符，保留原文件")
    return path


def collect(archive, classes, messages):
    """Keep nested mods with their parent, including Confluence's terra_guns."""
    for name in archive.namelist():
        if name.endswith(".class"):
            classes.add(name[:-6].replace("/", "."))
        elif name.endswith(".jar"):
            with ZipFile(io.BytesIO(archive.read(name))) as nested:
                collect(nested, classes, messages)
        elif match := re.fullmatch(r"data/([^/]+)/damage_type/(.+)\.json", name):
            key = match[1] + ":" + match[2]
            value = json.loads(archive.read(name)).get("message_id")
            if messages.setdefault(key, value) != value:
                raise ValueError("同一个包中出现冲突的伤害类型 " + key)


def check_mod(archive, mod, prefixes, seen):
    classes, messages = set(), {}
    collect(archive, classes, messages)
    for entry in mod["damageTypes"]:
        key = entry["key"]
        if messages.get(key) != entry["messageId"]:
            raise ValueError("%s message_id 为 %r，应为 %r" % (key, messages.get(key), entry["messageId"]))
    for field in ("projectileClasses", "relatedProjectileClasses"):
        for description in mod.get(field, []):
            name = description.split()[0]
            if name not in classes:
                raise ValueError("缺少类 " + name)
            if field == "projectileClasses":
                matched = {prefix for prefix in prefixes if name.startswith(prefix)}
                if not matched:
                    raise ValueError("弹丸类不在已登记的包中 " + name)
                seen.update(matched)


def superclass(data, name):
    """Read this_class and super_class without loading or executing the sample (JVMS 4.1, 4.4)."""
    stream = io.BytesIO(data)

    def number(size):
        raw = stream.read(size)
        if len(raw) != size:
            raise ValueError("类文件不完整 " + name)
        return int.from_bytes(raw, "big")

    if number(4) != 0xCAFEBABE:
        raise ValueError("类文件头错误 " + name)
    stream.seek(4, 1)  # minor_version, major_version
    count = number(2)
    utf8, classes = {}, {}
    # Other constant pool entries have fixed lengths. Long and double occupy two slots.
    sizes = {3: 4, 4: 4, 5: 8, 6: 8, 8: 2, 9: 4, 10: 4, 11: 4, 12: 4,
             15: 3, 16: 2, 17: 4, 18: 4, 19: 2, 20: 2}
    index = 1
    while index < count:
        tag = number(1)
        if tag == 1:
            utf8[index] = stream.read(number(2))
        elif tag == 7:
            classes[index] = number(2)
        elif tag in sizes:
            stream.seek(sizes[tag], 1)
        else:
            raise ValueError("未知常量池标签 %s (%s)" % (tag, name))
        index += 2 if tag in (5, 6) else 1
    number(2)  # access_flags
    if utf8[classes[number(2)]] != name.replace(".", "/").encode("utf-8"):
        raise ValueError("内部类名与路径不符 " + name)
    return utf8[classes[number(2)]].decode("utf-8").replace("/", ".")


def check_control(archive, sample):
    item = sample["itemId"]
    if item is None:
        lang = json.loads(archive.read("assets/quark/lang/en_us.json"))
        if "item.quark.pickarang" not in lang or any("slingshot" in key for key in lang):
            raise ValueError("Quark 对照物品与证据不符")
        return
    namespace, key = item.split(":")
    lang = json.loads(archive.read("assets/" + namespace + "/lang/en_us.json"))
    if "item." + namespace + "." + key not in lang:
        raise ValueError(item + " 缺少物品名")
    names = set(archive.namelist())
    ancestor = "net.minecraft.world.item.ProjectileWeaponItem"
    for child in CONTROL_CLASSES[item]:
        name = child
        chain = set()
        while name != ancestor:
            path = name.replace(".", "/") + ".class"
            if name in chain or path not in names:
                raise ValueError(item + " 的继承链未到达 " + ancestor + "，停在 " + name)
            chain.add(name)
            name = superclass(archive.read(path), name)
        ancestor = child


def check_samples(ev, directory, fetch, errors):
    seen = set()
    for sample in ev["mods"] + ev["slingshots"]:
        try:
            path = sample_path(directory, sample, fetch)
            with ZipFile(path) as archive:
                if "damageTypes" in sample:
                    check_mod(archive, sample, ev["projectilePackagePrefixes"], seen)
                else:
                    check_control(archive, sample)
            print("  OK " + path.name)
        except (OSError, ValueError, KeyError, BadZipFile) as exc:
            errors.append("%s: %s" % (sample["artifact"], exc))
    compare(errors, "实物弹丸包名前缀", seen, ev["projectilePackagePrefixes"])


def main():
    parser = argparse.ArgumentParser(description="检查三线伤害分类、近战判定及第三方模组样本")
    group = parser.add_mutually_exclusive_group()
    group.add_argument("--fetch", action="store_true", help="从 Modrinth 补齐默认目录缺失的样本并校验 SHA-512")
    group.add_argument("--jars", type=Path, default=DEFAULT_JARS, help="离线检查指定目录中的原版文件")
    group.add_argument("--no-jars", action="store_true", help="仅诊断源码，跳过实物回查")
    args = parser.parse_args()
    errors = []
    try:
        ev = json.loads(EVIDENCE.read_text(encoding="utf-8"))
        check_categories(ev, errors)
        check_melee(ev, errors)
        for line in LINES:
            check_line(line, ev, errors)
        if not args.no_jars:
            check_samples(ev, args.jars, args.fetch, errors)
    except (OSError, ValueError, KeyError) as exc:
        errors.append(str(exc))
    if errors:
        print("FAIL (%d)" % len(errors))
        for error in errors:
            print("  - " + error)
        return 1
    if args.no_jars:
        print("SOURCE ONLY — 已显式跳过第三方样本，未完成全量验证")
    else:
        print("PASS — 三线源码、%d 份伤害样本、%d 份对照样本" % (len(ev["mods"]), len(ev["slingshots"])))
    return 0


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    sys.exit(main())
