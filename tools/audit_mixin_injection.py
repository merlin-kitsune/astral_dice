#!/usr/bin/env python3
"""离线审计 Mixin。0 通过，1 发现错误，2 缺少可信字节码或暂不支持该选择器。"""
from functools import lru_cache
import argparse
import hashlib
import io
import json
from pathlib import Path
import re
import subprocess
import sys
import zipfile

from java_scan import LINES, arguments, calls, strip, utf8

ROOT = Path(__file__).resolve().parents[1]
ANNOTATION = re.compile(r"@(Inject|Redirect|Modify(?:Variable|Arg|Args|Constant|ReturnValue|ExpressionValue)|WrapOperation)\s*\(")
AT = re.compile(r"@At\s*\(")
# 已知必须同时命中的语义位置。改变注解或删除某一分支均不能让检查消失。
ARMOR = "bridge.ArmorCurseMixin"
SPELL = "bridge.LivingDamageHitMixin"
VIBRATIONS = ("sculk.SculkSensorVibrationUserMixin", "sculk.SculkShriekerVibrationUserMixin")

# 仅供 javap 审计，不进入编译或运行时依赖。Forge 的实际模组在外层包内。
MAID_HEALTH = "bridge.MaidSpellBombHealthMixin"
GUARD = "com/github/yimeng261/maidspell/utils/FriendlyDamageHealthGuard"
VICTIM = "Lnet/minecraft/world/entity/LivingEntity;"
DAMAGE = "Lnet/minecraft/world/damagesource/DamageSource;"
GUARD_METHODS = (f"onDamageAttempt({VICTIM}{DAMAGE})V", f"shouldBlockDeath({VICTIM}{DAMAGE})Z")
FRIENDLY = ("Lcom/github/yimeng261/maidspell/compat/MaidSpellAllyResolver;isFriendlyDamage("
            + VICTIM + "Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)Z")
MAID_SPELL = {
    LINES[0]: ("NPDEeuCc", "fda0acfeb2068be5422c5f81558c23265860e6000efff3d877e85a34f17089de"),  # 1.9.4.2
    LINES[1]: ("jdEbkWt1", "42db458669e115a9ab8e011fa1e5772dc991fbcb5f85fd53716fab5fe5273978"),  # 1.9.3-alpha.1
}


class Unknown(Exception):
    """不能依据现有证据给出通过结论。"""


def maid_spell_jar(base, fetch=False):
    version, expected = MAID_SPELL[base.name]
    folder = base.parent / "build/mixin-audit"
    file = folder / f"QHB4kBBS-{version}.jar"
    cached = file.is_file()
    if not cached:
        if not fetch:
            raise Unknown(f"缺少 {file}，首次可用 --fetch-maid-spell 准备审计构件")
        url = f"https://api.modrinth.com/maven/maven/modrinth/QHB4kBBS/{version}/{file.name}"
        try:
            data = subprocess.check_output(["curl", "-fsSL", "--proto", "=https", "--retry", "3",
                                            "--max-time", "90", url])
        except (OSError, subprocess.CalledProcessError) as exc:
            raise Unknown(f"无法取得 {file.name}") from exc
    else:
        data = file.read_bytes()
    if hashlib.sha256(data).hexdigest() != expected:
        raise ValueError(f"{file.name} SHA-256 不符")
    if not cached:
        folder.mkdir(parents=True, exist_ok=True)
        file.write_bytes(data)
    if base.name == LINES[0]:
        with zipfile.ZipFile(io.BytesIO(data)) as outer:
            inner = outer.read("META-INF/maidspell/maidspell-mod.jar")
        file = folder / f"maidspell-mod-{version}.jar"
        if not file.is_file() or file.read_bytes() != inner:
            file.write_bytes(inner)
    return file


class MethodCode(list):
    """记录可计数的调用，同时保留判断单一路径转调所需的指令。"""

    def __init__(self):
        super().__init__()
        self.opcodes = []
        self.first_istore = None
        self.booleans = []

    def forwards_to(self, member):
        return (len(self.opcodes) >= 2
                and all(re.fullmatch(r"[ailfd]load(?:_[0-3])?|aconst_null", op) for op in self.opcodes[:-2])
                and self.opcodes[-2] == "invokestatic"
                and re.fullmatch(r"[ailfd]?return", self.opcodes[-1])
                and [target for _, target in self if target != "HEAD"] == [member])


def artifact(base):
    config = (base / "gradle.properties").read_text("utf-8-sig")
    props = dict(re.findall(r"^(\w+)\s*=\s*(\S+)", config, re.M))
    if base.name == LINES[0]:
        name = "forge-" + props["forge_version"]
    else:
        name = ("neoforge-" if base.name == LINES[1] else "minecraft-patched-") + props["neo_version"]
    # ModDevGradle always provides compiled classes. CI can omit the sources bundle.
    return base / "build/moddev/artifacts" / (name + ".jar")


@lru_cache(maxsize=24)
def bytecode(jar, owner):
    """Read JVM descriptors and instruction offsets, including calls owned by the current class."""
    if not jar.is_file():
        raise Unknown(f"缺少 {jar}")
    try:
        proc = subprocess.run(["javap", "-J-Duser.language=en", "-p", "-s", "-c", "-l", "-classpath",
                               str(jar), owner.replace("/", ".")], capture_output=True,
                              encoding="utf-8", errors="replace", timeout=45)
    except (OSError, subprocess.TimeoutExpired) as exc:
        raise Unknown(str(exc)) from exc
    if proc.returncode:
        raise Unknown(f"javap {owner} {proc.stderr[:180]}")
    methods = {}
    method = name = None
    for line in proc.stdout.splitlines():
        if re.match(r"^  \S", line):
            m = re.search(r"([\w$]+)\(", line)
            name = m[1] if m else None
            method = None
        elif name and line.strip().startswith("descriptor:"):
            method = name + line.split()[-1]
            methods[method] = MethodCode()
        elif method:
            if line.strip() == "Code:":
                methods[method].append((0, "HEAD"))
            opcode = re.match(r"^\s*\d+:\s+(\w+)", line)
            if opcode:
                code = methods[method]
                code.opcodes.append(opcode[1])
                store = re.match(r"^\s*(\d+):\s+istore(?:_|\s+)(\d+)\s*$", line)
                if store and code.first_istore is None:
                    code.first_istore = (int(store[1]), int(store[2]))
            local = re.match(r"^\s*(\d+)\s+\d+\s+(\d+)\s+(\w+)\s+Z\s*$", line)
            if local:
                methods[method].booleans.append((int(local[1]), int(local[2]), local[3]))
            m = re.search(r"^\s*(\d+):\s+invoke\w+\s+#\d+.*// (?:Interface)?Method (\S+):(\S+)", line)
            if m:
                cls, _, member = m[2].rpartition(".")
                methods[method].append((int(m[1]), f"L{cls or owner};{member}{m[3]}"))
    if not methods:
        raise Unknown(f"无法解析 {jar.name} {owner}")
    return methods


def attrs(body):
    return {key.strip(): value.strip() for arg in arguments(body)
            for key, _, value in [arg.partition("=")] if value}


def literals(expr):
    expr = re.sub(r'"\s*\+\s*"', "", expr)
    return re.findall(r'"([^"]+)"', expr)


def method_names(expr):
    """Never turn a partly resolved array into a single selector."""
    text = expr.strip()
    if not text.startswith("{"):
        # A single reference (e.g. optional YSM) cannot hide a second selector.
        return [] if strip(text, True).replace("+", "").strip() else literals(text)
    result = []
    for item in arguments(text[1:-1]):
        names = literals(item)
        if len(names) != 1 or strip(item, True).replace("+", "").strip():
            raise Unknown(f"无法完整解析 method 数组中的 {item}")
        result.extend(names)
    if not result:
        raise Unknown("空 method 数组")
    return result


def owners(src):
    declaration = next(calls(src, re.compile(r"@Mixin\s*\(")), None)
    if not declaration:
        raise Unknown("缺少可解析的 @Mixin")
    target = declaration[1]
    imports = {i.split(".")[-1]: i for i in re.findall(r"\bimport\s+([\w.]+);", src)}
    types = re.findall(r"([\w.]+)\.class", target)
    classes = [imports.get(name, name) for name in types] or literals(target)
    if not classes or any("." not in name for name in classes):
        raise Unknown(f"无法解析目标 {target}")
    return [cls.replace(".", "/") for cls in classes]


def invocations(at):
    points = []
    shifts = set()
    for _, body, _ in calls(at, AT):
        params = attrs(body)
        shifts.add(params.get("shift", "At.Shift.NONE"))
        if len(shifts) > 1:
            # 统一平移不改变位置间的相等关系。混合偏移需 ASM 标签和帧节点才能准确去重。
            raise Unknown("混合 @At 偏移，javap 无法可靠判定指令是否重合")
        if re.fullmatch(r'\s*(?:value\s*=\s*)?"HEAD"\s*', body):
            points.append(("HEAD", -1))
            continue
        targets = literals(params.get("target", ""))
        if (params.get("value", body.split(",")[0].strip()) != '"INVOKE"' or len(targets) != 1
                or not re.fullmatch(r"L[\w/$]+;[\w$]+\(.*\).+", targets[0])
                or set(params) - {"value", "target", "ordinal", "remap", "shift"}):
            raise Unknown(f"暂不计数 @At({body.strip()[:95]})")
        if params.get("shift", "At.Shift.NONE") not in ("At.Shift.NONE", "At.Shift.AFTER", "At.Shift.BEFORE"):
            raise Unknown("无法验证偏移量")
        points.append((targets[0], int(params.get("ordinal", -1))))
    if not points:
        raise Unknown("缺少可计数的 @At")
    return points


def matches(methods, selectors, points):
    """Multiple At selectors can name the same instruction. Count that instruction only once."""
    offsets = set()
    covered = set()
    for selector in selectors:
        choices = [key for key in methods if key == selector or key.partition("(")[0] == selector]
        if not choices:
            raise ValueError(f"无法定位目标方法 {selector}")
        if len(choices) != 1:
            raise Unknown(f"重载方法需要明确描述符 {selector}")
        method = choices[0]
        for target, ordinal in points:
            found = [pc for pc, member in methods[method] if member == target]
            if ordinal >= 0:
                found = found[ordinal:ordinal + 1]
            if found:
                covered.add((selector, target, ordinal))
                offsets.update((method, pc) for pc in found)
    return offsets, covered


def validate(jar, classes, selectors, points, minimum, maximum, expected, rule=None):
    if not selectors:
        raise Unknown("无法解析 method")
    seen = set()
    forwarded = set()
    totals = []
    for cls in classes:
        methods = bytecode(jar, cls)
        sites, coverage = matches(methods, selectors, points)
        # Mixin 对每个目标类分别计数。同一个类的各 method、@At 汇总，不能跨类拼凑。
        count = len(sites)
        if count < minimum or (maximum >= 0 and count > max(1, minimum, maximum)):
            raise ValueError(f"{cls} 命中 {count}，require={minimum} allow={maximum}")
        if rule in RENDER_TARGETS and count != 1:
            raise ValueError(f"Forge 物品栏 Redirect 必须且只能命中 1 处，实际 {count}")
        if expected > count:
            print(f"WARN {cls} 命中 {count}，调试模式 expect={expected}")
        totals.append(f"{cls.split('/')[-1]}={count}")
        seen.update(coverage)
        # 一个注入器只允许命中一次时，旧签名可能只负责转调实际命中的同名重载。
        # 转调不计入注入次数，也不能替代另一个独立方法或 @At 的命中。
        if (len(classes) == 1 and minimum == maximum == 1
                and len(selectors) == 2 and all("(" in s for s in selectors)):
            for source, dest in (selectors, selectors[::-1]):
                if source.partition("(")[0] != dest.partition("(")[0] or source == dest:
                    continue
                if any(s == dest for s, _, _ in coverage) and methods[source].forwards_to(f"L{cls};{dest}"):
                    forwarded.add(source)
    # 多类桥允许不同 owner 的备选调用，整体仍须覆盖每个必需分支。
    if minimum:
        for selector in selectors:
            if selector not in forwarded and not any(s == selector for s, _, _ in seen):
                raise ValueError(f"未覆盖方法 {selector}")
        for point in points:
            if not any((target, ordinal) == point for _, target, ordinal in seen):
                raise ValueError(f"未覆盖注入点 {point}")
    return ", ".join(totals)


EFFECTS = "client.EffectRenderingInventoryScreenMixin"
RENDER_TARGETS = {
    "Lnet/minecraft/world/effect/MobEffectUtil;formatDuration(Lnet/minecraft/world/effect/MobEffectInstance;F)Lnet/minecraft/network/chat/Component;":
        "astralDice$captureTooltipEffect",
    "Ljava/util/List;of(Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;":
        "astralDice$appendEffectDescription",
}
LIVING = "net/minecraft/world/entity/LivingEntity"


def required(line):
    rules = {ARMOR}
    if line in MAID_SPELL:
        rules.add(MAID_HEALTH)
    if line == LINES[0]:
        rules.update(VIBRATIONS)
        rules.update(RENDER_TARGETS)
    if line == LINES[2]:
        rules.add(SPELL)
    return rules


def critical(line, name, kind, handler, methods, at, minimum):
    """项目约束单独验证，不能靠删掉一个选择器或调低 require 避过审计。"""
    if name == ARMOR:
        param = "world/entity/ai/attributes/Attribute" if line == LINES[0] else "core/Holder"
        target = f"L{LIVING};getAttributeValue(Lnet/minecraft/{param};)D"
        if (kind != "Redirect" or minimum != 2 or set(methods) != {"getArmorValue", "getDamageAfterArmorAbsorb"}
                or invocations(at) != [(target, -1)]):
            raise ValueError("护甲与韧性两个读取点必须同时保留")
        return ARMOR
    if name == SPELL and line == LINES[2] and "astralDice$completeSpellHit" in handler:
        if (kind != "Inject" or methods != ["hurtServer"] or minimum != 2 or
                {member.partition(";")[2].partition("(")[0] for member, _ in invocations(at)} != {"die", "onLivingDamagePost"}):
            raise ValueError("法术结算缺少死亡或存活路径")
        return SPELL
    if line == LINES[0] and name == EFFECTS and kind == "Redirect" and methods == ["renderEffects"]:
        points = invocations(at)
        if len(points) != 1 or points[0][0] not in RENDER_TARGETS or minimum != 1:
            raise ValueError("renderEffects 的两处 Redirect 应分别 require=1")
        return points[0][0]
    if line == LINES[0] and name in VIBRATIONS and "canReceiveVibration" in methods:
        if (kind != "Inject" or minimum != 1 or not re.search(r"\bGameEvent\s+\w+\s*,", handler)
                or re.search(r"Holder\s*<\s*GameEvent", handler)):
            raise ValueError("Forge 1.20.1 的 canReceiveVibration 需要 GameEvent 参数")
        return name
    return None


def unresolved_rule(name, kind, minimum, handler, body):
    """Only the declaration whose evidence is incomplete can be pending."""
    expected_kind = "Redirect" if name in (ARMOR, EFFECTS) else "Inject"
    expected_minimum = 2 if name in (ARMOR, SPELL) else 1
    if kind != expected_kind or minimum != expected_minimum:
        return None
    handler = re.sub(r"\s+", "", handler)
    if name == EFFECTS:
        named = [target for target in RENDER_TARGETS if target in literals(body)]
        if len(named) == 1:
            return named[0]
        for target, callback in RENDER_TARGETS.items():
            if callback + "(" in handler:
                return target
    if name == SPELL and "astralDice$completeSpellHit(" in handler:
        return SPELL
    if name == ARMOR and "astralDice$readArmorWithCurseCorrection(" in handler:
        return ARMOR
    if name in VIBRATIONS and ("canReceiveVibration" in body or "astral$abyssSignSilence(" in handler):
        return name
    return None


def guard_points(line, kind, params, methods, handler, src):
    """这两个可选入口在已固定的万法皆通版本上必须各命中一次。"""
    mixin = next(calls(src, re.compile(r"@Mixin\s*\(")), None)
    if (not mixin or attrs(mixin[1]) != {"targets": f'"{GUARD.replace("/", ".")}"', "remap": "false"}
            or not re.search(r"@Pseudo\b", strip(src, True)) or params.get("remap") != "false"
            or params.get("require") != "0" or sorted(methods) != sorted(GUARD_METHODS)
            or not re.fullmatch(r"\s*private\s+static\s+boolean\s+\w+\$\w+\(\s*boolean\s+\w+,\s*"
                                r"LivingEntity\s+\w+,\s*DamageSource\s+\w+\s*\)\s*", handler)):
        raise ValueError("万法皆通伤害保护必须同时覆盖受击和死亡，保留可选布尔回调")
    at = params.get("at", "")
    points = list(calls(at, AT))
    if len(points) != 1 or at.strip() != at[points[0][0].start():points[0][2]+1]:
        raise ValueError("需要单一 @At")
    point = attrs(points[0][1])
    if line == LINES[0]:
        if (kind != "ModifyVariable" or params.get("ordinal") != "0"
                or set(params) != {"method", "at", "ordinal", "remap", "require"}
                or point != {"value": '"STORE"', "ordinal": "0"}):
            raise ValueError("Forge 只能改写第一个布尔变量的首次 STORE")
    elif (kind != "ModifyExpressionValue" or set(params) != {"method", "at", "remap", "require"}
          or point != {"value": '"INVOKE"', "target": f'"{FRIENDLY}"', "remap": "false"}):
        raise ValueError("NeoForge 必须匹配原始友伤判定调用")


def verify_guard(jar, line):
    methods = bytecode(jar, GUARD)
    for key in GUARD_METHODS:
        code = methods.get(key)
        hits = [pc for pc, member in code or () if member == FRIENDLY]
        if len(hits) != 1:
            raise ValueError(f"{key} 友伤判定命中 {len(hits)} 次")
        if line == LINES[0]:
            # 两个固定描述符均无布尔形参。invokestatic 占 3 字节，紧随其后的
            # istore_2 / istore_3 占 1 字节。逐个核实局部变量表，不能误改第二个布尔量。
            pc = hits[0] + 3
            if not code.first_istore or code.first_istore[0] != pc:
                raise ValueError(f"{key} 首次 ISTORE 不对应友伤判定")
            slot = code.first_istore[1]
            if not code.booleans:
                raise Unknown(f"{key} 缺少布尔局部变量表")
            if slot not in (2, 3) or min(code.booleans) != (pc + 1, slot, "friendly"):
                raise ValueError(f"{key} 首个布尔变量不是 friendly")
    return f"{jar.name} onDamageAttempt=1 shouldBlockDeath=1"


def audit(base, verbose=False, fetch=False):
    resources = base / "src/main/resources"
    primary = resources / "astral_dice.mixins.json"
    registered = {}
    for file in [primary, *sorted(resources.glob("astral_dice.*.mixins.json"))]:
        config = json.loads(file.read_text("utf-8-sig"))
        default = config.get("injectors", {}).get("defaultRequire", 0)
        if file == primary and (config.get("required") is not True or default != 1):
            raise ValueError("主配置应为 required=true, defaultRequire=1")
        for side in ("mixins", "client", "server"):
            for short in config.get(side, []):
                full = config["package"] + "." + short
                name = full.removeprefix("com.merlinkitsune.astral_dice.mixin.")
                if name in registered:
                    raise ValueError(f"重复注册 {name}")
                registered[name] = (Path(*full.split(".")).with_suffix(".java"), default)
    jar = artifact(base)
    missing = required(base.name)
    errors, unknown = [], []
    unresolved = set()
    total = checked = optional = 0
    for name, (rel, default) in sorted(registered.items()):
        path = base / "src/main/java" / rel
        if not path.is_file():
            path = base.parent / "common/src/main/java" / rel
        src = strip(path.read_text("utf-8-sig"))
        for match, body, end in calls(src, ANNOTATION):
            total += 1
            loc = f"{base.name}/{name}:{src.count(chr(10), 0, match.start())+1}"
            handler = src[end+1:src.find("{", end+1)]
            rule = None
            try:
                params = attrs(body)
                at = params.get("at", "")
                minimum = int(params.get("require", -1))
                if minimum < 0:
                    minimum = default
                methods = method_names(params.get("method", ""))
                if minimum and not methods:
                    raise Unknown("无法解析强制注入的 method")
                maximum = int(params.get("allow", -1))
                expected = int(params.get("expect", -1))
                if name == MAID_HEALTH:
                    if name not in missing:
                        raise ValueError(f"重复或不适用的注入 {name}")
                    missing.remove(name)
                    guard_points(base.name, match[1], params, methods, handler, src)
                    evidence = verify_guard(maid_spell_jar(base, fetch), base.name)
                    optional += 1
                    checked += 1
                    print(f"OK {loc} require=0 {evidence}")
                    if verbose:
                        print(" ", methods, at)
                    continue
                rule = critical(base.name, name, match[1], handler, methods, at, minimum)
                multiple = len(methods) > 1 or len(list(calls(at, AT))) > 1
                if not minimum:
                    optional += 1
                    if verbose:
                        print(f"OPTIONAL {loc} {methods}")
                if rule is not None and rule not in missing:
                    raise ValueError(f"重复的必检注入 {rule}")
                missing.discard(rule)
                if not (minimum > 1 or maximum >= 0 or expected >= 0 or multiple or rule in RENDER_TARGETS):
                    continue
                if "slice" in params or "target" in params or "constraints" in params:
                    raise Unknown("复杂选择器需要单独核验")
                points = invocations(at)
                classes = owners(src)
                if rule in (ARMOR, SPELL) and classes != [LIVING]:
                    raise ValueError("应在 LivingEntity 上注入")
                evidence = validate(jar, classes, methods, points, minimum, maximum, expected, rule)
                checked += 1
                print(f"OK {loc} require={minimum} {evidence}")
                if verbose:
                    print(" ", jar.name, methods, points)
            except Unknown as exc:
                # 注解存在但无法完整解析，不把同一项再报一次“缺少必检项”。
                if rule is None:
                    unresolved.add(unresolved_rule(name, match[1], minimum, handler, body))
                unknown.append(f"{loc} {exc}")
            except ValueError as exc:
                errors.append(f"{loc} {exc}")
    for rule in sorted(missing - unresolved):
        errors.append(f"{base.name} 缺少必检项 {rule}")
    print(f"{base.name} 注册 {len(registered)}，注入声明 {total}，可选 {optional}，敏感计数核验 {checked}")
    return errors, unknown


def main():
    utf8()
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=ROOT)
    parser.add_argument("--hint-sources", action="store_true", help="显示构件、方法和调用描述符")
    parser.add_argument("--fetch-maid-spell", action="store_true", help="从 Modrinth Maven 补齐审计用万法皆通构件")
    args = parser.parse_args()
    failures, incomplete = [], []
    for line in LINES:
        try:
            errors, unknown = audit(args.root / line, args.hint_sources, args.fetch_maid_spell)
            failures.extend(errors)
            incomplete.extend(unknown)
        except (OSError, KeyError, ValueError) as exc:
            failures.append(f"{line} {exc}")
    for msg in failures:
        print("FAIL", msg)
    for msg in incomplete:
        print("UNVERIFIED", msg)
    return 1 if failures else 2 if incomplete else 0


if __name__ == "__main__":
    sys.exit(main())
