#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""四张立牌（多萝西 / 调酒师 / 大肥鱼 / 骇客）P0 静态守门。

## 覆盖范围
四组均覆盖 Forge 1.20.1、NeoForge 1.21.1 和 NeoForge 26.1.2。

## 四组判据（`--only <组>` 可单独运行）
- `dorothy`：
  * `NewSignEvents` 存在 `LivingHealEvent` + `EventPriority.LOWEST` 监听；
  * 监听体内有服务端 / 存活 / 已取消 / 有效治疗量 / 未满血 / 佩戴过滤；
  * 监听体内读 `DorothyWarmthHealContext.current()`，并把该返回值的 `.level()` 用进加层，且调用 `grantWarmth`；
  * `grantWarmth` 仍以 `MAX_STACKS` + `Math.min` 封顶 5 层；
  * 不再存在 `MobEffectEvent.Added` 监听调用 `grantWarmth`（旧加层路径）；
  * 治疗来源上下文 `DorothyWarmthHealContext` 有 ThreadLocal 栈与 push/current/pop；
  * 瞬时治疗 / 生命恢复两个 Mixin 均存在、HEAD push + RETURN pop、`amplifier + 1`：
    两条 NeoForge 线用精确 `targets="net.minecraft.world.effect.HealOrHarmMobEffect"` /
    `…RegenerationMobEffect`（类包私有）；1.20.1 用 `MobEffect` 目标，并在
    `applyInstantenousEffect` / `applyEffectTick` 内以 `(Object)this == MobEffects.HEAL` /
    `MobEffects.REGENERATION` 单例身份守卫包住 push/pop（不得用 InstantenousMobEffect 目标）；
    两个 Mixin 类都登记在 `astral_dice.mixins.json` 的 `mixins` 数组（defaultRequire=1）；
  * 四语 tooltip 写“瞬间治疗 / 生命恢复（Instant Health / Regeneration）”口径与
    5 层上限；旧“获得治疗效果”语义与旧组合“恢复生命值时获得 1 层「温暖」（按效果等级计算…）”
    不得复活（不禁止准确的“恢复生命值时获得 1 层”），en/ja 旧文案 Gaining a healing effect /
    回復効果を得ると 消失。
  * 【交际花】状态效果（DOR-4，2026-10-25 用户裁决）：队友那 1 点攻击力改由
    `DorothySocialiteEffect` 自带的 ATTACK_DAMAGE 修饰符承载，`DURATION_TICKS = 1200`
    （固定 1:00、与主动窗口解耦）；`ModEffects` 注册 `dorothy_socialite`；两处 `applySocialite(other)`；
    `tryTriggerDorothyPartner` 只保留 (player, uuid) 两参（10 秒节流已删）；旧
    `DOROTHY_THROTTLE_TICKS` / `dorothy_partner_attack` / `applyTempAttack` /
    `clearPartnerBuffs` / `DOROTHY_PARTNERS` / `dorothyPartnerUuids` 不得复活；图标必须存在。
- `jill`：
  * `resolve` 用 `HEAL_AMOUNT = 2.0F` **逐张各结算 1 次**：
    `for (int i = 0; i < effect; i++) FriendlyHealing.heal(caster, target, HEAL_AMOUNT);`
    （2026-10-26 用户裁决：每张 2 点、3 张 = 3 次治疗 = 6 点；治疗事件按次数各触发 ⇒ 多萝西「温暖」
    按张数叠层。**不得**合并成一次 `FriendlyHealing.heal(caster, target, HEAL_AMOUNT * effect)`），且不再施加 REGENERATION；
  * `boolean allEffect = effect == 3` 只驱动 `JILL_MIXED` 与 buff 计时两处守卫；
  * `JILL_MIXED` 受 `!allEffect` 守卫；被动迅捷受 `if (allSame)` 守卫、星币在 `else` 分支；
    目标、结束刻与攻防修饰符只在本次调制成功时写；
  * 非全效果牌路径（攻/防修饰符、随机 3 张牌、冷却）保留；
  * 四语 tooltip 保留效果牌治疗 2 点，同类型双方获得迅捷，混搭各得 3 星币，攻击、防御、效果各一张时施放者额外获得 2 星币。
    （**不得**再出现「全效果牌不给迅捷 / 不给星币」——2026-10-26 用户裁决：该例外从未被要求，属擅自添加，已撤回），
    旧“生命恢复（等级 = 效果牌数量）”文案消失。
- `deepseek`：
  * 三线配方使用紫晶骰子。主动仅从服务外包入口发单，预付、击伤、步行和手动出牌共用订单。
  * 核对带薪干饭、优惠实际结账、冷却与联动。禁止旧主动消费和旧摸鱼免伤重新接入。
- `nancy`：
  * `PASSIVE_RANGE = 6.0`、`ACTIVE_ATTACK_BONUS = 6`、`ACTIVE_DURATION_TICKS = 2400`；
  * `onAttackWhileHidden` 保留锁定 + 隐身检查与破隐，直接写固定 +6 / 2400 tick；
  * 删除 `findAndConsumeRandomBattleCard`、费用倍率/保底与 `CardRegistry` 消耗；
  * 赐福结束先收回被动攻防，再检查完全隐身与周围敌人。符合条件时重新发牌和加成。
  * 被动范围按立牌等级校验，LV0～4 为 6 格，LV5～6 为 4 格。核对战斗、四语 tooltip 与升级说明。
  * 四语主动说明写选择敌对目标。攻击任意目标都会破隐，获得 +6 攻击力 (2:00)。
  * 检查末影珍珠免疫入口，以及 AGENTS-full.md 的当前骇客规格行。

## 退出码
0 = 全选组 PASS；1 = 至少一条判据 FAIL；2 = 文件/用法错误（无法判定）。
文件/读取失败（unresolved）优先于普通 FAIL：即使同时有 FAIL 也以 2 退出。
argparse 对非法 `--only` 值直接以 2 退出并打印 usage。

## 本守门证明不了什么
静态检查覆盖代码结构和本地化文本。游戏内治疗计数、扣款、移动计时和破隐奖励仍须实机或单测验证。
"""

import argparse
import json
import os
import re
import sys


# --- stdout/stderr 编码自愈（与 tools/verify_misaki_balance.py 同口径）---
def _astral_heal_stdio() -> None:  # pragma: no cover - 环境适配
    for _stream_name in ("stdout", "stderr"):
        _stream = getattr(sys, _stream_name, None)
        _reconf = getattr(_stream, "reconfigure", None)
        if _reconf is None:
            continue
        try:
            _reconf(encoding="utf-8", errors="replace")
        except Exception as _exc:  # noqa: BLE001 - 明确告警，绝不静默
            sys.stderr.write(
                "[astral-gate] WARN: %s.reconfigure(utf-8) failed: %r\n"
                % (_stream_name, _exc)
            )


_astral_heal_stdio()

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

LINES = ("neoforge-1.21.1", "forge-1.20.1", "neoforge-26.1.2")
GROUPS = ("dorothy", "jill", "deepseek", "nancy")
LANGS = ("zh_cn", "zh_tw", "en_us", "ja_jp")

JAVA_REL = os.path.join(
    "src", "main", "java", "com", "merlinkitsune", "astral_dice")
RES_REL = os.path.join("src", "main", "resources")
LANG_REL = os.path.join(RES_REL, "assets", "astral_dice", "lang")
MIXIN_CONFIG_REL = os.path.join(RES_REL, "astral_dice.mixins.json")

EVENT_REL = os.path.join(JAVA_REL, "event")
SIGN_REL = os.path.join(JAVA_REL, "item", "sign")
MIXIN_REL = os.path.join(JAVA_REL, "mixin")
COMPONENT_REL = os.path.join(JAVA_REL, "component")

DOROTHY_EVENTS = os.path.join(EVENT_REL, "NewSignEvents.java")
DOROTHY_CONTEXT = os.path.join(EVENT_REL, "DorothyWarmthHealContext.java")
JILL_ITEM = os.path.join(SIGN_REL, "JillSignItem.java")
DEEPSEEK_ITEM = os.path.join(SIGN_REL, "DeepseekSignItem.java")
NANCY_ITEM = os.path.join(SIGN_REL, "NancyLuSignItem.java")
ATTACHMENTS = os.path.join(COMPONENT_REL, "ModAttachments.java")
TICK_EVENTS = os.path.join(EVENT_REL, "PlayerTickEvents.java")


# ---------------------------------------------------------------------------
# 基础读写 / Java 结构抽取
# ---------------------------------------------------------------------------
def read_bytes(path):
    with open(path, "rb") as fh:
        return fh.read()


def read_text(path):
    return read_bytes(path).decode("utf-8", "replace")


def strip_comments(src, *, compact=False):
    """去掉 Java 注释。比较调用时可一并忽略空白，但始终原样保留字符串和字符字面量。"""
    out = []
    i = 0
    n = len(src)
    while i < n:
        c = src[i]
        if compact and c.isspace():
            i += 1
            continue
        if c == '"' or c == "'":
            q = c
            out.append(c)
            i += 1
            while i < n:
                if src[i] == "\\":
                    out.append(src[i:i + 2])
                    i += 2
                    continue
                out.append(src[i])
                if src[i] == q:
                    i += 1
                    break
                i += 1
            continue
        if c == "/" and i + 1 < n and src[i + 1] == "/":
            j = src.find("\n", i)
            if j < 0:
                break
            i = j
            continue
        if c == "/" and i + 1 < n and src[i + 1] == "*":
            j = src.find("*/", i)
            if j < 0:
                break
            i = j + 2
            continue
        out.append(c)
        i += 1
    return "".join(out)


def matching_close(src, open_idx):
    """open_idx 指向 `{`，返回配对的闭括号下标；失败返回 None。"""
    depth = 0
    j = open_idx
    n = len(src)
    while j < n:
        c = src[j]
        if c == '"' or c == "'":
            q = c
            j += 1
            while j < n:
                if src[j] == "\\":
                    j += 2
                    continue
                if src[j] == q:
                    break
                j += 1
        elif c == "/" and j + 1 < n and src[j + 1] == "/":
            j = src.find("\n", j)
            if j < 0:
                return None
            continue
        elif c == "/" and j + 1 < n and src[j + 1] == "*":
            j = src.find("*/", j)
            if j < 0:
                return None
            j += 1
        elif c == "{":
            depth += 1
        elif c == "}":
            depth -= 1
            if depth == 0:
                return j
        j += 1
    return None


# Java 方法声明，含 common 中的包级静态方法。
METHOD_RX = re.compile(
    r"(?m)(?:\b(?:public|private|protected)\s+(?:static\s+)?|^[ \t]*static\s+)(?:final\s+)?"
    r"[A-Za-z_][\w.$<>\[\], ?]*?\s+"
    r"([A-Za-z_$][\w$]*)\s*\(([^()]*)\)\s*(?:throws\s+[^{]+)?\{")


def iter_methods(src):
    """产出 {name, params, body, prefix, start}；prefix 为声明前的注解窗口。"""
    for m in METHOD_RX.finditer(src):
        open_idx = m.end() - 1
        close_idx = matching_close(src, open_idx)
        if close_idx is None:
            continue
        cut = max(
            src.rfind(";", 0, m.start()),
            src.rfind("}", 0, m.start()),
            src.rfind("{", 0, m.start()),
        )
        yield {
            "name": m.group(1),
            "params": m.group(2),
            "body": src[open_idx:close_idx + 1],
            "prefix": src[cut + 1:m.start()],
            "start": m.start(),
        }


def find_method(src, name, param_kw=None):
    for meth in iter_methods(src):
        if meth["name"] != name:
            continue
        if param_kw is not None and param_kw not in meth["params"]:
            continue
        return meth
    return None


def guarded_scope(src, cond_rx):
    """返回条件语句支配的代码片：有 `{}` 取配对块，无括号取到下一个 `;`。"""
    m = cond_rx.search(src)
    if not m:
        return None
    i = m.end()
    n = len(src)
    while i < n and src[i] in " \t\r\n":
        i += 1
    if i < n and src[i] == "{":
        j = matching_close(src, i)
        return src[i:j + 1] if j is not None else None
    j = src.find(";", i)
    if j < 0:
        return src[i:i + 400]
    return src[i:j + 1]


def find_if_block_containing(src, token_rx):
    """找到包含 token 的条件语句所支配的 `{...}` 块。

    支持 `if (token)` 与 `if (a || token)` 两种写法：从 token 向前找最近的
    `if`，再取条件后的第一个 `{`；条件内出现 `;` 说明不是同一条 if，跳过。
    """
    for m in token_rx.finditer(src):
        pos = m.start()
        if_pos = src.rfind("if", 0, pos)
        if if_pos < 0:
            continue
        brace = src.find("{", pos)
        if brace < 0:
            continue
        if ";" in src[pos:brace]:
            continue
        end = matching_close(src, brace)
        if end is None:
            continue
        return src[brace:end + 1], if_pos
    return None, None


def key_statement(src, pattern):
    """返回附件键注册那条语句（从匹配处到下一个 `;`），找不到返回 None。

    用来判「仅内存 / 不 sync」这类链式调用语义：只看这一条注册语句，
    不会把同文件其它键的 `.serialize(...)` / `.inMemory()` 误当成本键的属性。
    """
    m = re.search(pattern, src)
    if not m:
        return None
    end = src.find(";", m.end())
    if end < 0:
        return None
    return src[m.start():end + 1]


def count_rx(text, pattern, flags=0):
    return len(re.findall(pattern, text, flags))


# ---------------------------------------------------------------------------
# 结果收集
# ---------------------------------------------------------------------------
class Results(object):
    def __init__(self, verbose=False):
        self.verbose = verbose
        self.fails = []
        self.unresolved = []
        self.checks = 0

    def run(self, ok, msg=""):
        self.checks += 1
        if ok is None:
            self.unresolved.append(msg)
            print("  ?? " + msg)
        elif ok:
            if self.verbose and msg:
                print("    ok " + msg)
        else:
            self.fails.append(msg)
            print("  FAIL " + msg)


def require(res, text, pattern, code, line, label, flags=re.S):
    if re.search(pattern, text, flags):
        res.run(True, "%s [%s] %s" % (code, line, label))
        return True
    res.run(False, "%s [%s] 缺少%s" % (code, line, label))
    return False


def forbid(res, text, pattern, code, line, label, flags=re.S):
    if re.search(pattern, text, flags):
        res.run(False, "%s [%s] %s" % (code, line, label))
        return False
    res.run(True, "%s [%s] 无%s" % (code, line, label))
    return True


# ---------------------------------------------------------------------------
# Mixin 发现 / 注册检查
# ---------------------------------------------------------------------------
MIXIN_DECL_RX = re.compile(r"@Mixin\s*\(([^)]*)\)", re.S)
MIXIN_CLASS_LITERAL_RX = re.compile(r"\b([A-Za-z_][\w.]*)\.class")
MIXIN_TARGETS_STRING_RX = re.compile(r'\btargets\s*=\s*"([^"]+)"')
CLASS_DECL_RX = re.compile(
    r"\b(?:public\s+)?(?:abstract\s+)?class\s+([A-Za-z_]\w*)")


def parse_mixin_target(src):
    """解析 @Mixin 参数：targets 字符串优先，其次类字面量。"""
    m = MIXIN_DECL_RX.search(src)
    if not m:
        return None
    args = m.group(1)
    targets = MIXIN_TARGETS_STRING_RX.search(args)
    if targets:
        value = targets.group(1)
        return {"kind": "targets", "value": value,
                "display": 'targets="%s"' % value}
    cls = MIXIN_CLASS_LITERAL_RX.search(args)
    if cls:
        value = cls.group(1)
        return {"kind": "class", "value": value,
                "display": "%s.class" % value}
    return None


def find_mixin(line, accept_target, content_rx=None):
    """按 target 接受函数 + 可选内容前置过滤发现 Mixin（递归子目录）。"""
    mixin_dir = os.path.join(ROOT, line, MIXIN_REL)
    if not os.path.isdir(mixin_dir):
        return None
    for dirpath, dirnames, filenames in os.walk(mixin_dir):
        dirnames.sort()
        for fname in sorted(filenames):
            if not fname.endswith(".java"):
                continue
            path = os.path.join(dirpath, fname)
            src = strip_comments(read_text(path))
            parsed = parse_mixin_target(src)
            if parsed is None or not accept_target(parsed):
                continue
            if content_rx is not None and not re.search(content_rx, src, re.S):
                continue
            cm = CLASS_DECL_RX.search(src)
            return {
                "file": os.path.relpath(path, os.path.join(ROOT, line)),
                "path": path,
                "src": src,
                "target": parsed["display"],
                "target_kind": parsed["kind"],
                "target_value": parsed["value"],
                "class": cm.group(1) if cm else os.path.splitext(fname)[0],
            }
    return None


def load_mixin_config(line, res):
    rel = MIXIN_CONFIG_REL
    path = os.path.join(ROOT, line, rel)
    if not os.path.isfile(path):
        res.run(None, "MIXIN [%s] 文件不存在 %s" % (line, rel))
        return None
    try:
        return json.loads(read_bytes(path).decode("utf-8-sig"))
    except Exception as exc:  # noqa: BLE001 - 解析失败按无法判定处理
        res.run(None, "MIXIN [%s] %s 解析失败: %r" % (line, rel, exc))
        return None


def registered_mixin(config, class_name):
    if not config:
        return False
    entries = config.get("mixins") or []
    for entry in entries:
        if not isinstance(entry, str):
            continue
        if entry == class_name or entry.split(".")[-1] == class_name:
            return True
    return False


def _guard_before(body, action_idx, token):
    """action_idx 之前是否有 MobEffects.<token> 的单例身份守卫。"""
    prefix = body[:action_idx]
    token_rx = re.escape(token)
    negative = re.compile(
        r"if\s*\(\s*(?:\(\s*Object\s*\)\s*)?this\s*!=\s*MobEffects\s*\.\s*"
        r"%s\b\s*\)\s*\{?\s*return\s*;" % token_rx)
    if negative.search(prefix):
        return True
    positive = re.compile(
        r"if\s*\(\s*(?:\(\s*Object\s*\)\s*)?this\s*==\s*MobEffects\s*\.\s*"
        r"%s\b\s*\)" % token_rx)
    for m in positive.finditer(prefix):
        brace = body.find("{", m.end())
        if brace < 0:
            continue
        end = matching_close(body, brace)
        if end is not None and brace < action_idx < end:
            return True
    return False


def check_injection_mixin(res, line, code, mixin, target_label,
                          inject_methods, push_count, kind_token,
                          guard_token=None):
    res.run(True, "%s [%s] 找到 %s（%s → @Mixin(%s)）"
            % (code, line, mixin["class"], mixin["file"], mixin["target"]))
    body = mixin["src"]
    require(res, body, r"DorothyWarmthHealContext\s*\.\s*push\s*\(",
            code, line, "%s 的 DorothyWarmthHealContext.push(...) 调用" % target_label)
    require(res, body, r"DorothyWarmthHealContext\s*\.\s*pop\s*\(",
            code, line, "%s 的 DorothyWarmthHealContext.pop() 调用" % target_label)
    require(res, body, r"(?:getAmplifier\s*\(\s*\)|amplifier)\s*\+\s*1",
            code, line, "%s 的 amplifier + 1 来源等级" % target_label)
    require(res, body, r"@At\s*\(\s*[\"']HEAD[\"']\s*\)",
            code, line, "%s 的 HEAD 注入点" % target_label)
    require(res, body, r"@At\s*\(\s*[\"']RETURN[\"']\s*\)",
            code, line, "%s 的 RETURN 注入点" % target_label)
    require(res, body, r"\b" + re.escape(kind_token) + r"\b",
            code, line, "%s 的 Kind.%s 来源标记" % (target_label, kind_token))
    for method_name in inject_methods:
        require(res, body, r"\b" + re.escape(method_name) + r"\b",
                code, line, "%s 注入 %s" % (target_label, method_name))
    pushes = count_rx(body, r"DorothyWarmthHealContext\s*\.\s*push\s*\(")
    pops = count_rx(body, r"DorothyWarmthHealContext\s*\.\s*pop\s*\(")
    if pushes >= push_count and pops >= push_count:
        res.run(True, "%s [%s] %s push/pop 成对覆盖 %d 个注入点"
                % (code, line, target_label, push_count))
    else:
        res.run(False, "%s [%s] %s push=%d / pop=%d，应各 ≥ %d（每个注入点都要 push/pop）"
                % (code, line, target_label, pushes, pops, push_count))

    if guard_token is not None:
        guarded_methods = [
            m for m in iter_methods(body)
            if "DorothyWarmthHealContext.push" in m["body"]
            or "DorothyWarmthHealContext.pop" in m["body"]
        ]
        if not guarded_methods:
            res.run(False, "%s [%s] %s 找不到 push/pop 所在方法，无法验证 %s 身份守卫"
                    % (code, line, target_label, guard_token))
        else:
            bad = []
            for meth in guarded_methods:
                for action in ("push", "pop"):
                    idx = meth["body"].find("DorothyWarmthHealContext." + action)
                    if idx >= 0 and not _guard_before(meth["body"], idx, guard_token):
                        bad.append((meth["name"], action))
            if bad:
                for name, action in bad:
                    res.run(False, "%s [%s] %s 方法 %s 的 %s 前缺少 "
                                   "`(Object)this ... MobEffects.%s` 单例身份守卫"
                            % (code, line, target_label, name, action, guard_token))
            else:
                res.run(True, "%s [%s] %s 所有 push/pop 前都有 MobEffects.%s 身份守卫"
                        % (code, line, target_label, guard_token))


# ---------------------------------------------------------------------------
# dorothy
# ---------------------------------------------------------------------------
def check_dorothy(line, res):
    print("[%s] dorothy" % line)
    path = os.path.join(ROOT, line, DOROTHY_EVENTS)
    if not os.path.isfile(path):
        res.run(None, "DOR-1 [%s] 文件不存在 %s" % (line, DOROTHY_EVENTS))
        return
    src = strip_comments(read_text(path))

    # 先判旧行为：Added → grantWarmth 必须消失，LivingHealEvent 必须存在。
    added = [m for m in iter_methods(src) if "MobEffectEvent.Added" in m["params"]]
    if not added:
        res.run(True, "DOR-1 [%s] 无 MobEffectEvent.Added 加层监听" % line)
    for meth in added:
        forbid(res, meth["body"], r"grantWarmth\s*\(",
               "DOR-1", line,
               "MobEffectEvent.Added 监听仍调用 grantWarmth（旧按效果施加加层）")
        forbid(res, meth["body"], r"addEffect\s*\([^;]*DOROTHY_WARMTH",
               "DOR-1", line,
               "MobEffectEvent.Added 监听仍直接 addEffect(DOROTHY_WARMTH)")

    heal = None
    for candidate in iter_methods(src):
        if "LivingHealEvent" not in candidate["params"]:
            continue
        if "SubscribeEvent" in candidate["prefix"]:
            heal = candidate
            break
    if heal is None:
        res.run(False, "DOR-1 [%s] 缺少 LivingHealEvent 监听（新加层入口）" % line)
    else:
        require(res, heal["prefix"],
                r"@SubscribeEvent\s*\(\s*priority\s*=\s*(?:[\w.]+\.)?EventPriority\s*\.\s*LOWEST\b[^)]*\)",
                "DOR-1", line, "LivingHealEvent 监听的 LOWEST 优先级")
        body = heal["body"]
        require(res, body, r"isClientSide", "DOR-1", line,
                "LivingHealEvent 的服务端过滤（isClientSide）")
        require(res, body, r"\b(?:isAlive|isDeadOrDying)\s*\(",
                "DOR-1", line, "LivingHealEvent 的死亡玩家过滤")
        require(res, body, r"isEquippedForWarmth\s*\(",
                "DOR-1", line, "LivingHealEvent 的佩戴判定（isEquippedForWarmth）")
        require(res, body, r"isCanceled\s*\(\s*\)",
                "DOR-1", line, "LivingHealEvent 的已取消治疗过滤（isCanceled）")
        require(res, body, r"getAmount\s*\(\s*\)\s*(?:<=|<|>|>=)\s*0",
                "DOR-1", line, "LivingHealEvent 的有效治疗量过滤（getAmount）")
        require(res, body,
                r"(?:getHealth\s*\(\s*\)[\s\S]{0,160}getMaxHealth\s*\(\s*\)"
                r"|getMaxHealth\s*\(\s*\)[\s\S]{0,160}getHealth\s*\(\s*\))",
                "DOR-1", line, "LivingHealEvent 的满血过疗过滤（getHealth/getMaxHealth）")
        require(res, body, r"DorothyWarmthHealContext\s*\.\s*current\s*\(",
                "DOR-1", line, "LivingHealEvent 的治疗来源读取（current()）")
        source_match = re.search(
            r"(?:DorothyWarmthHealContext\s*\.\s*)?Source\s+([A-Za-z_]\w*)\s*="
            r"\s*DorothyWarmthHealContext\s*\.\s*current\s*\(\s*\)", body)
        if source_match is None:
            source_match = re.search(
                r"\b([A-Za-z_]\w*)\s*=\s*DorothyWarmthHealContext\s*\.\s*current\s*\(\s*\)",
                body)
        if source_match is None:
            require(res, body,
                    r"DorothyWarmthHealContext\s*\.\s*current\s*\(\s*\)\s*\.\s*level\s*\(\s*\)",
                    "DOR-1", line,
                    "LivingHealEvent 直接读取 current() 返回值的 level()")
        else:
            source_var = source_match.group(1)
            require(res, body,
                    r"\b%s\s*\.\s*level\s*\(\s*\)" % re.escape(source_var),
                    "DOR-1", line,
                    "LivingHealEvent 读取 current() 返回值 %s 的 level()" % source_var)
        require(res, body, r"grantWarmth\s*\(",
                "DOR-1", line, "LivingHealEvent 调 grantWarmth 加层")

    grant = find_method(src, "grantWarmth")
    if grant is None:
        res.run(False, "DOR-1 [%s] grantWarmth 被删除（温暖加层与 5 层封顶入口丢失）" % line)
    else:
        require(res, grant["body"], r"DorothyWarmthEffect\s*\.\s*MAX_STACKS",
                "DOR-1", line, "grantWarmth 仍使用 DorothyWarmthEffect.MAX_STACKS")
        require(res, grant["body"], r"Math\s*\.\s*min\s*\(",
                "DOR-1", line, "grantWarmth 仍用 Math.min 封顶")

    context_path = os.path.join(ROOT, line, DOROTHY_CONTEXT)
    if not os.path.isfile(context_path):
        res.run(False, "DOR-2 [%s] 未创建治疗来源上下文 %s"
                % (line, DOROTHY_CONTEXT))
    else:
        ctx = strip_comments(read_text(context_path))
        require(res, ctx, r"\bThreadLocal\b", "DOR-2", line,
                "DorothyWarmthHealContext 的 ThreadLocal 栈")
        require(res, ctx, r"\bpush\s*\(", "DOR-2", line,
                "DorothyWarmthHealContext.push(...)")
        require(res, ctx, r"\bcurrent\s*\(", "DOR-2", line,
                "DorothyWarmthHealContext.current()")
        require(res, ctx, r"\bpop\s*\(", "DOR-2", line,
                "DorothyWarmthHealContext.pop()")
        require(res, ctx, r"\bINSTANT\b", "DOR-2", line,
                "DorothyWarmthHealContext.Kind.INSTANT")
        require(res, ctx, r"\bREGENERATION\b", "DOR-2", line,
                "DorothyWarmthHealContext.Kind.REGENERATION")
        require(res, ctx, r"\bSource\b", "DOR-2", line,
                "DorothyWarmthHealContext.Source(kind, level)")
        require(res, ctx, r"\.\s*remove\s*\(\s*\)", "DOR-2", line,
                "pop 后清理空 ThreadLocal 栈（remove()）")

    if line == "forge-1.20.1":
        def forge_mob_effect(parsed):
            return ((parsed["kind"] == "class"
                     and parsed["value"].split(".")[-1] == "MobEffect")
                    or (parsed["kind"] == "targets"
                        and parsed["value"] == "net.minecraft.world.effect.MobEffect"))

        instant = find_mixin(line, forge_mob_effect,
                             content_rx=r"MobEffects\s*\.\s*HEAL\b")
        regen = find_mixin(line, forge_mob_effect,
                           content_rx=r"MobEffects\s*\.\s*REGENERATION\b")
        instant_methods = ("applyInstantenousEffect",)
        instant_push = 1
        instant_guard = "HEAL"
        regen_methods = ("applyEffectTick",)
        regen_push = 1
        regen_guard = "REGENERATION"
        instant_missing = ("缺少瞬时治疗效果 Mixin（Forge 目标必须是 MobEffect"
                           "（class 或精确 targets 字符串），HEAL 分支带单例身份守卫；"
                           "不得用 InstantenousMobEffect）")
        regen_missing = ("缺少生命恢复 Mixin（Forge 目标必须是 MobEffect"
                         "（class 或精确 targets 字符串），REGENERATION 分支带单例身份守卫）")
    else:
        def neo_instant(parsed):
            return ((parsed["kind"] == "class"
                     and parsed["value"].split(".")[-1] == "HealOrHarmMobEffect")
                    or (parsed["kind"] == "targets"
                        and parsed["value"]
                        == "net.minecraft.world.effect.HealOrHarmMobEffect"))

        def neo_regen(parsed):
            return ((parsed["kind"] == "class"
                     and parsed["value"].split(".")[-1] == "RegenerationMobEffect")
                    or (parsed["kind"] == "targets"
                        and parsed["value"]
                        == "net.minecraft.world.effect.RegenerationMobEffect"))

        instant = find_mixin(line, neo_instant)
        regen = find_mixin(line, neo_regen)
        instant_methods = ("applyInstantenousEffect", "applyEffectTick")
        instant_push = 2
        instant_guard = None
        regen_methods = ("applyEffectTick",)
        regen_push = 1
        regen_guard = None
        instant_missing = ("缺少瞬时治疗效果 Mixin（Neo 目标必须是包私有 "
                           "HealOrHarmMobEffect 的精确 targets 字符串或类字面量；"
                           "InstantenousMobEffect 不是 NeoForge 的正确目标）")
        regen_missing = ("缺少 RegenerationMobEffect Mixin（Neo 目标必须是包私有 "
                         "RegenerationMobEffect 的精确 targets 字符串或类字面量）")

    if instant is None:
        res.run(False, "DOR-3 [%s] %s" % (line, instant_missing))
    else:
        check_injection_mixin(
            res, line, "DOR-3", instant, "瞬时治疗效果 Mixin",
            instant_methods, instant_push, "INSTANT",
            guard_token=instant_guard)

    if regen is None:
        res.run(False, "DOR-3 [%s] %s" % (line, regen_missing))
    else:
        check_injection_mixin(
            res, line, "DOR-3", regen, "生命恢复 Mixin",
            regen_methods, regen_push, "REGENERATION",
            guard_token=regen_guard)

    config = load_mixin_config(line, res)
    if config is not None:
        for mixin in (instant, regen):
            if mixin is None:
                continue
            if registered_mixin(config, mixin["class"]):
                res.run(True, "DOR-3 [%s] Mixin %s 已登记到 astral_dice.mixins.json"
                        % (line, mixin["class"]))
            else:
                res.run(False, "DOR-3 [%s] Mixin %s（%s）未登记到 astral_dice.mixins.json 的 mixins 数组"
                        % (line, mixin["class"], mixin["file"]))
        injectors = config.get("injectors") or {}
        if injectors.get("defaultRequire") == 1:
            res.run(True, "DOR-3 [%s] mixin defaultRequire=1 保持不变" % line)
        else:
            res.run(False, "DOR-3 [%s] mixin defaultRequire=%r（应为 1）"
                    % (line, injectors.get("defaultRequire")))

    # ------------------------------------------------------------------
    # DOR-4：【交际花】状态效果（2026-10-25 用户裁决）
    # 队友那 1 点攻击力改由效果自带的属性修饰符承载：固定 1:00、与主动窗口解耦；
    # 同时删掉 10 秒节流（每人每窗口一次已足够防刷）。
    # ------------------------------------------------------------------
    socialite_item = os.path.join(ROOT, line, "src/main/java/com/merlinkitsune/astral_dice/item/sign/DorothySignItem.java")
    socialite_effect = os.path.join(ROOT, line, "src/main/java/com/merlinkitsune/astral_dice/effect/DorothySocialiteEffect.java")
    socialite_mods = os.path.join(ROOT, line, "src/main/java/com/merlinkitsune/astral_dice/effect/ModEffects.java")
    socialite_attach = os.path.join(ROOT, line, "src/main/java/com/merlinkitsune/astral_dice/component/ModAttachments.java")
    socialite_icon = os.path.join(ROOT, line, "src/main/resources/assets/astral_dice/textures/mob_effect/dorothy_socialite.png")

    if not os.path.isfile(socialite_effect):
        res.run(False, "DOR-4 [%s] 缺少 DorothySocialiteEffect.java（【交际花】效果类）" % line)
    else:
        eff = strip_comments(read_text(socialite_effect))
        require(res, eff, r"DURATION_TICKS\s*=\s*1200\s*;", "DOR-4", line,
                "【交际花】固定 1:00（DURATION_TICKS = 1200，与主动窗口解耦）")
        require(res, eff, r"Attributes\s*\.\s*ATTACK_DAMAGE", "DOR-4", line,
                "【交际花】走 ATTACK_DAMAGE 属性修饰符")
        require(res, eff, r"addAttributeModifier\s*\(", "DOR-4", line,
                "【交际花】用 addAttributeModifier 挂修饰符")
        require(res, eff, r"ATTACK_BONUS\s*=\s*1(?:\.0)?D?\s*;", "DOR-4", line,
                "【交际花】攻击力 +1")
        if line.startswith("neoforge-"):
            require(res, eff, r'"dorothy_socialite_attack"', "DOR-4", line,
                    "Neo 修饰符 key = astral_dice:dorothy_socialite_attack")
            require(res, eff, r"Operation\s*\.\s*ADD_VALUE", "DOR-4", line,
                    "Neo Operation.ADD_VALUE")
        else:
            require(res, eff, r'"d4b20452-7270-5185-ab1e-46ce1b3325ab"', "DOR-4", line,
                    "Forge 修饰符 UUID = astral_dice:dorothy_socialite_attack 的 UUIDv5")
            require(res, eff, r"Operation\s*\.\s*ADDITION", "DOR-4", line,
                    "Forge Operation.ADDITION")
            require(res, eff, r"getAttributeModifierValue\s*\(", "DOR-4", line,
                    "Forge 覆写 getAttributeModifierValue")

    if not os.path.isfile(socialite_mods):
        res.run(False, "DOR-4 [%s] 文件不存在 effect/ModEffects.java" % line)
    else:
        mods_src = strip_comments(read_text(socialite_mods))
        require(res, mods_src, r'EFFECTS\s*\.\s*register\s*\(\s*"dorothy_socialite"',
                "DOR-4", line, "ModEffects 注册 dorothy_socialite")
        require(res, mods_src, r"DOROTHY_SOCIALITE", "DOR-4", line,
                "ModEffects 暴露 DOROTHY_SOCIALITE 常量")

    if not os.path.isfile(socialite_item):
        res.run(False, "DOR-4 [%s] 文件不存在 item/sign/DorothySignItem.java" % line)
    else:
        item_src = strip_comments(read_text(socialite_item))
        calls = len(re.findall(r"applySocialite\s*\(\s*other\s*\)", item_src))
        res.run(True if calls >= 2 else False,
                "DOR-4 [%s] applySocialite(other) 调用点 %d 处（tick 循环 + 落地即刻，应 ≥ 2）"
                % (line, calls))
        require(res, item_src, r"new\s+MobEffectInstance\s*\(\s*ModEffects\s*\.\s*DOROTHY_SOCIALITE",
                "DOR-4", line, "队友加成通过 MobEffectInstance(DOROTHY_SOCIALITE) 施加")
        require(res, item_src, r"tryTriggerDorothyPartner\s*\(\s*player\s*,\s*other\s*\.\s*getUUID\s*\(\s*\)\s*\)",
                "DOR-4", line, "按 (player, uuid) 两参调用 tryTriggerDorothyPartner")
        forbid(res, item_src, r"DOROTHY_THROTTLE_TICKS", "DOR-4", line,
               "仍存在 10 秒节流常量 DOROTHY_THROTTLE_TICKS（应删除）")
        forbid(res, item_src, r'tryTriggerDorothyPartner\s*\([^)]*,\s*now\s*,', "DOR-4", line,
               "仍按 4 参（含 now/throttle）调用 tryTriggerDorothyPartner")
        forbid(res, item_src, r"applyTempAttack\s*\(", "DOR-4", line,
               "仍调用 applyTempAttack（瞬态修饰符路径应删除）")
        forbid(res, item_src, r'"dorothy_partner_attack"', "DOR-4", line,
               "仍使用瞬态修饰符 key dorothy_partner_attack")
        forbid(res, item_src, r"clearPartnerBuffs\s*\(", "DOR-4", line,
               "仍调用 clearPartnerBuffs（窗口结束不再回收队友加成）")

    if not os.path.isfile(socialite_attach):
        res.run(False, "DOR-4 [%s] 文件不存在 component/ModAttachments.java" % line)
    else:
        attach_src = strip_comments(read_text(socialite_attach))
        require(res, attach_src, r"tryTriggerDorothyPartner\s*\([^)]*Player\s+player\s*,\s*UUID\s+other\s*\)",
                "DOR-4", line, "ModAttachments.tryTriggerDorothyPartner 只保留 (player, other)")
        forbid(res, attach_src, r"DOROTHY_PARTNERS\b", "DOR-4", line,
               "仍存在 DOROTHY_PARTNERS（uuid=tick 节流表，应删除）")
        forbid(res, attach_src, r"dorothyPartnerUuids\s*\(", "DOR-4", line,
               "仍存在 dorothyPartnerUuids（窗口结束扫除队友加成，应删除）")

    if os.path.isfile(socialite_icon):
        res.run(True, "DOR-4 [%s] 图标 textures/mob_effect/dorothy_socialite.png 存在" % line)
    else:
        res.run(False, "DOR-4 [%s] 缺少图标 textures/mob_effect/dorothy_socialite.png" % line)



# ---------------------------------------------------------------------------
# jill
# ---------------------------------------------------------------------------
def check_jill(line, res):
    print("[%s] jill" % line)
    path = os.path.join(ROOT, line, JILL_ITEM)
    if not os.path.isfile(path):
        res.run(None, "JIL-1 [%s] 文件不存在 %s" % (line, JILL_ITEM))
        return
    src = strip_comments(read_text(path))
    resolve = find_method(src, "resolve", "List<ItemStack>")
    if resolve is None:
        res.run(None, "JIL-1 [%s] 无法定位 resolve(ServerPlayer, List<ItemStack>) 方法" % line)
        return

    # 先判旧行为：REGENERATION 必须在文件里消失，heal 必须出现。
    forbid(res, src, r"MobEffects\s*\.\s*REGENERATION",
           "JIL-1", line, "仍施加 MobEffects.REGENERATION（旧按效果牌数量给再生）")
    require(res, resolve["body"],
            r"for\s*\([^)]*\)\s*\{[^}]{0,120}FriendlyHealing\s*\.\s*heal\s*\(\s*caster\s*,\s*target\s*,\s*HEAL_AMOUNT\s*\)",
            "JIL-1", line, "逐张各结算 1 次：for 循环体里的 FriendlyHealing.heal(caster, target, HEAL_AMOUNT)")
    forbid(res, resolve["body"],
           r"FriendlyHealing\s*\.\s*heal\s*\(\s*caster\s*,\s*target\s*,\s*HEAL_AMOUNT\s*\*\s*effect\s*\)",
           "JIL-1", line, "仍合并为一次 heal(HEAL_AMOUNT * effect)（2026-10-26 裁决：必须逐张各结算 1 次）")
    require(res, resolve["body"],
            r"effect\s*>\s*0[\s\S]{0,200}FriendlyHealing\s*\.\s*heal\s*\(\s*caster\s*,\s*target\s*,",
            "JIL-1", line, "仅效果牌计数 > 0 时执行治疗")
    require(res, src,
            r"HEAL_AMOUNT\s*=\s*2(?:\.0)?[Ff]\s*;",
            "JIL-1", line, "常量 HEAL_AMOUNT = 2.0F")
    require(res, resolve["body"],
            r"boolean\s+allEffect\s*=\s*effect\s*==\s*3\s*;",
            "JIL-1", line, "boolean allEffect = effect == 3")

    require(res, resolve["body"],
            r"boolean\s+mixed\s*=\s*!\s*allEffect\s*&&\s*PlayerEffectProtection\s*\.\s*apply"
            r"\s*\(\s*target\s*,\s*new\s+MobEffectInstance\s*\(\s*ModEffects\s*\.\s*JILL_MIXED\b",
            "JIL-2", line, "非全效果牌才施加调制，并记录本次是否成功施加")

    speed_scope = guarded_scope(resolve["body"], re.compile(r"if\s*\(\s*allSame\s*\)"))
    if speed_scope is None:
        res.run(False, "JIL-2 [%s] 迅捷未受 allSame 守卫（2026-10-26 裁决：全效果牌照常获得迅捷）" % line)
    else:
        for recipient in ("caster", "target"):
            require(res, speed_scope, r"giveSwiftness\(caster,\s*" + recipient + r",\s*speedTicks\)",
                    "JIL-2", line, "三张同类型时对 " + recipient + " 施加迅捷")
        require(res, src, r"new MobEffectInstance\(ModEffects\.JILL_SWIFTNESS(?:\.get\(\))?, ticks, 0,",
                "JIL-2", line, "使用立牌迅捷 I")

    # 玩家和随从两条入口都只在混搭分支发币。给随从的奖励由其主人领取。
    require(res, src, r"COIN_PER_PROC\s*=\s*3;", "JIL-2", line, "基础奖励 3 星币")
    require(res, src, r"THREE_TYPE_BONUS\s*=\s*2;", "JIL-2", line, "额外奖励 2 星币")
    pay = (find_method(src, "depositCoinsForActor") or {}).get("body", "")
    require(res, pay, r"if\s*\(recipient instanceof ServerPlayer player\)\s*\{\s*"
            r"StarEngineEconomy\.deposit\(player, amount\);\s*return;\s*\}\s*"
            r"ServerPlayer owner = ActorAuthority\.owner\(recipient\);\s*if\s*\(owner != null\)\s*\{\s*"
            r"ResourceConversion\.giveStarCoins\(owner, amount\);",
            "JIL-2", line, "玩家本人或随从主人收取对应数额")
    payment = r"\b(?:StarEngineEconomy\.deposit|depositCoinsForActor|ResourceConversion\.giveStarCoins)\s*\("
    res.run(count_rx(pay, payment) == 2, "JIL-2 [%s] 代领与直发各一处" % line)
    for method, caster_pay in (("resolve", r"StarEngineEconomy\.deposit"),
                               ("applyMixForEntity", "depositCoinsForActor")):
        body = (find_method(src, method, "List<ItemStack>") or {}).get("body", "")
        speed = guarded_scope(body, re.compile(r"if\s*\(\s*allSame\s*\)"))
        after_speed = body.partition(speed)[2].lstrip() if speed else ""
        coin_scope = guarded_scope(after_speed, re.compile(r"^else\s*(?=\{)")) or ""
        require(res, coin_scope, r"allDifferent\s*=\s*attack == 1 && defense == 1 && effect == 1;",
                "JIL-2", line, method + " 混搭分支中攻击、防御、效果各一张")
        require(res, coin_scope, caster_pay + r"\(caster, COIN_PER_PROC \+ \(allDifferent \? THREE_TYPE_BONUS : 0\)\);",
                "JIL-2", line, method + " 仅调酒师领取三种牌型奖励")
        require(res, coin_scope, r"depositCoinsForActor\(target, COIN_PER_PROC\);",
                "JIL-2", line, method + " 目标只领基础奖励")
        res.run(count_rx(body, payment) == 2, "JIL-2 [%s] %s 混搭仅发两笔" % (line, method))
    forbid(res, resolve["body"], r"allSame\s*&&\s*!\s*allEffect",
           "JIL-2", line, "迅捷分支不得再带 !allEffect 守卫（2026-10-26 撤回）")
    forbid(res, resolve["body"], r"!\s*allSame\s*\)",
           "JIL-2", line, "不得再以 !allSame 作星币守卫（2026-10-26 撤回）")

    mixed_bonuses = guarded_scope(resolve["body"], re.compile(r"if\s*\(\s*mixed\s*\)"))
    if mixed_bonuses is None:
        res.run(False, "JIL-2 [%s] 调制加成没有检查本次效果是否成功施加" % line)
    else:
        require(res, mixed_bonuses, r"setJillBuffTarget\s*\(",
                "JIL-2", line, "调制成功时记录受惠目标")
        require(res, mixed_bonuses, r"setJillBuffEnd\s*\(",
                "JIL-2", line, "调制成功时记录攻防加成的结束刻")
        require(res, mixed_bonuses, r"\bTARGET_ATTACK_KEY\b",
                "JIL-3", line, "调制成功时才写攻击力修饰符")
        require(res, mixed_bonuses, r"\bTARGET_ARMOR_KEY\b",
                "JIL-3", line, "调制成功时才写防御力修饰符")

    require(res, resolve["body"], r"boolean\s+allSame\s*=",
            "JIL-2", line, "保留 allSame 判定")
    require(res, resolve["body"], r"grantRandomCards\s*\(\s*caster\s*,\s*3\s*\)",
            "JIL-3", line, "保留随机 3 张牌")
    require(res, src, r"ModEffects\s*\.\s*JILL_MIXED",
            "JIL-3", line, "保留 JILL_MIXED 效果注册/应用（非全效果牌）")
    require(res, resolve["body"],
            r"startTargetActiveCooldown\s*\(\s*caster\s*,\s*target\s*,\s*"
            r"SignActiveTargetLocks\s*\.\s*JILL\s*,\s*mixed\s*\)",
            "JIL-3", line, "施法者冷却以本次调制成功与否决定何时起算")


# ---------------------------------------------------------------------------
# deepseek
# ---------------------------------------------------------------------------
def check_deepseek_recipe(line, res):
    base = os.path.join(ROOT, line, "src", "generated", "resources", "data", "astral_dice")
    suffix = "s" if line == "forge-1.20.1" else ""
    recipe = json.loads(read_text(os.path.join(base, "recipe" + suffix, "deepseek_sign.json")))
    advancement = json.loads(read_text(os.path.join(
        base, "advancement" + suffix, "recipes", "misc", "deepseek_sign.json")))
    key = {k: v if isinstance(v, str) else v.get("item") for k, v in recipe.get("key", {}).items()}
    expected = {"R": "minecraft:tropical_fish", "P": "astral_dice:golden_star_plate",
                "B": "minecraft:lapis_block", "S": "astral_dice:blank_sign", "D": "astral_dice:amethyst_dice"}
    sign = "astral_dice:deepseek_sign"
    output = recipe.get("result", {})
    res.run(recipe.get("type") == "minecraft:crafting_shaped"
            and recipe.get("pattern") == ["RPR", "BSB", "PDP"] and key == expected
            and output.get("id", output.get("item")) == sign and output.get("count", 1) == 1,
            "DEE-7 [%s] 大肥鱼立牌合成配方" % line)
    res.run(advancement.get("rewards", {}).get("recipes") == [sign]
            and "has_blank_sign" in advancement.get("criteria", {}),
            "DEE-7 [%s] 获得空白立牌后解锁配方" % line)


def check_outsourcing(res):
    stand = strip_comments(read_text(os.path.join(ROOT, "common", DEEPSEEK_ITEM)))
    service = strip_comments(read_text(os.path.join(ROOT, "common", SIGN_REL, "Outsourcing.java")))
    text = strip_comments(read_text(os.path.join(ROOT, "common", SIGN_REL, "AiSignText.java")))
    require(res, stand, r"usesListTargetSelector\(\)\s*\{\s*return true;\s*\}",
            "DEE-1", "common", "大肥鱼使用名单选取目标")
    require(res, text, r'case "deepseek" -> description\.add\(key \+ "_active", DeepseekSignItem\.RANGE,\s*'
            r'Outsourcing\.advance\(stack\), Outsourcing\.bonus\(stack\)\);',
            "DEE-L3", "common", "第 2、3 个参数分别显示预付和绩效奖励")
    for token in ("RANGE = 16", "Outsourcing.start(", "Outsourcing.issued(", "beginActiveLock("):
        require(res, stand, re.escape(token), "DEE-1", "common", token)
    for token in ("DURATION = 2400", "ADVANCE = 3", "PERFORMANCE = 3", "HITS = 3", "WALK_CM = 10_000",
                  "PAYOUTS = 2", "MEAL_INTERVAL = 1200", "DEEPSEEK_ADVANCE.value", "DEEPSEEK_BONUS.value",
                  "live(recipient)", "together(issuer, recipient)", "Permissions.link(", "GeminiSkill.relay(",
                  "o.progress.walk(", "o.progress.hit()", "finishTimedSign(",
                  "TokenWallet.pay(", "TokenWallet.credit(", "supports(p, q)", "StarEngineEconomy.getBalance("):
        require(res, service, re.escape(token), "DEE-2", "common", token)
    start = (find_method(service, "start", "ServerPlayer issuer") or {}).get("body", "")
    require(res, start, r"int advanceCoins = advance\(stack\);\s*giftCoins\(issuer, recipient, advanceCoins\);",
            "DEE-4", "common", "按本件立牌的升级值预付")
    res.run(count_rx(start, r"\bgiftCoins\s*\(") == 1, "DEE-4 [common] 预付只发一次")
    for name, call in (("meal", "giftCoins(p, recipient, MEAL_GIFT)"),
                       ("settle", "FriendlyHealing.healWithoutBadge(o.issuer, o.recipient, complement)")):
        body = (find_method(service, name) or {}).get("body", "")
        require(res, body, re.escape(call), "DEE-4", "common", name + " " + call)
        if name == "settle":
            forbid(res, body, r"giftCoins\(|TransferRewards\.|AtmChipItem\.|FriendshipBadgeChipItem\.|FriendlyHealing\.heal\(",
                   "DEE-4", "common", "外包掷骰结算不触发转账奖励")
    gift = (find_method(service, "giftCoins") or {}).get("body", "")
    require(res, gift, r"coins\(recipient, amount\);\s*TransferRewards\.onTransfer\(giver, recipient, amount\);",
            "DEE-4", "common", "立牌赠币成功后通知转账筹码")
    forbid(res, stand + service, r"DeepseekFeast|randomReward|IDLE_TICKS|DEEPSEEK_FISHING|StarEngineEconomy\.withdraw",
           "DEE-3", "common", "已移除的大肥鱼技能不可再生效")


def check_deepseek(line, res):
    print("[%s] deepseek" % line)
    check_deepseek_recipe(line, res)
    for relative, tokens in (
            ("event/NewSignEvents.java", ("Outsourcing.startEating(", "Outsourcing.finishEating(")),
            ("shop/CardShopMenu.java", ("Outsourcing.price(", "Outsourcing.redeem(")),
            ("item/card/BaseEffectCardItem.java", ("AiCardActions.play(",)),
            ("event/ModTooltipHandler.java", ("AiSignText.append(",))):
        src = strip_comments(read_text(os.path.join(ROOT, line, JAVA_REL, relative)))
        for token in tokens:
            require(res, src, re.escape(token), "DEE-4", line, token)
        forbid(res, src, r"DeepseekFeast|DeepseekSignItem\.is(Idle|Fishing)|DEEPSEEK_IDLE_TICKS",
               "DEE-5", line, "仍依赖旧版主动或被动")


# ---------------------------------------------------------------------------
# nancy
# ---------------------------------------------------------------------------
NANCY_PASSIVE_KEY = "tooltip.astral_dice.sign.nancy_lu_passive"
# 升级说明沿用旧语言键，解锁等级由 SignSkillUpgrade.LEVEL 决定。
NANCY_UPGRADE_KEY = "tooltip.astral_dice.sign_level_three.nancy_lu_sign"
NANCY_RANGES = (6, 6, 6, 6, 6, 4, 4)  # LV0 至 LV6 的预期值
RANGE_UNITS = {"zh_cn": "格", "zh_tw": "格", "en_us": r"blocks?\b", "ja_jp": "ブロック"}


def check_nancy_levels(lang_data, res):
    """从三线源码取基础值，从共用升级表取门槛和强化值，再对照每级的四语提示。"""
    common = os.path.join(ROOT, "common", SIGN_REL)
    upgrades = strip_comments(read_text(os.path.join(common, "SignSkillUpgrade.java")))
    levels = strip_comments(read_text(os.path.join(common, "SignLevelUpgrade.java")))
    threshold = re.search(r"\bint\s+LEVEL\s*=\s*(\d+)\s*;", upgrades)
    reward = re.search(r'(?m)^\s*NANCY_PASSIVE_RANGE\s*\(\s*"nancy_lu_sign"\s*,\s*(\d+)\s*\)', upgrades)
    if not threshold or not reward:
        res.run(False, "NAN-LV [common] 找不到技能解锁等级或骇客专属的 NANCY_PASSIVE_RANGE")
        return
    unlock, improved = int(threshold[1]), int(reward[1])
    require(res, levels, r"\bMAX_LEVEL\s*=\s*%d\s*;" % (len(NANCY_RANGES) - 1),
            "NAN-LV", "common", "等级表覆盖至立牌满级")
    level = find_method(levels, "level", "ItemStack")
    level_body = level["body"] if level else ""
    invalid = guarded_scope(level_body, re.compile(r"\bif\s*\(\s*!\s*isSign\(stack\)\s*\)"))
    res.run(strip_comments(invalid or "", compact=True) in ("return-1;", "{return-1;}"),
            "NAN-LV [common] 仅对非立牌提前返回无效等级")
    require(res, level_body,
            r"\breturn\s+(?:platform\s*==\s*null\s*\?\s*-1\s*:\s*)?platform\.signLevel\(stack\)\s*;",
            "NAN-LV", "common", "按立牌物品实际存储的等级计算")
    table = strip_comments(upgrades, compact=True)
    res.run("this.signPath=signPath;" in table and "this.improvedValue=improvedValue;" in table,
            "NAN-LV [common] 使用升级表登记的立牌路径和强化数值")
    res.run("rewards.putIfAbsent(upgrade.signPath,upgrade);" in table and "REWARDS=Map.copyOf(rewards);" in table,
            "NAN-LV [common] 按立牌路径登记技能升级")
    lookup = find_method(upgrades, "forStack", "ItemStack")
    lookup_body = strip_comments(lookup["body"], compact=True) if lookup else ""
    invalid = guarded_scope(lookup_body, re.compile(r"^\{if\(!SignLevelUpgrade\.isSign\(stack\)\)"))
    res.run(invalid in ("returnnull;", "{returnnull;}"),
            "NAN-LV [common] 非立牌不提供技能升级")
    res.run("id=BuiltInRegistries.ITEM.getKey(stack.getItem());" in lookup_body
            and 'returnid!=null&&"astral_dice".equals(id.getNamespace())?REWARDS.get(id.getPath()):null;' in lookup_body,
            "NAN-LV [common] 按当前立牌的注册路径查找技能升级")
    matches = find_method(upgrades, "matches", "ItemStack")
    require(res, matches["body"] if matches else "",
            r"reward\s*=\s*forStack\(stack\)\s*;\s*return\s+reward\s*!=\s*null\s*&&\s*"
            r"reward\.signPath\.equals\(signPath\)\s*;",
            "NAN-LV", "common", "按所查看或佩戴的立牌类型匹配升级")
    require(res, upgrades, r'String\s+key\s*=\s*"tooltip\.astral_dice\.sign_level_three\."\s*\+\s*signPath\s*;',
            "NAN-LV", "common", "技能升级说明使用立牌对应的语言键")
    require(res, levels, r"skillUpgrade\s*=\s*SignSkillUpgrade\.forStack\(stack\)\s*;",
            "NAN-LV", "common", "升级页读取当前立牌对应的技能")
    tooltip = (find_method(levels, "appendTooltip", "ItemStack") or {}).get("body", "")
    require(res, tooltip, r"for\s*\(int rewardLevel\s*=\s*1;\s*rewardLevel\s*<=\s*MAX_LEVEL;\s*rewardLevel\+\+\)\s*\{\s*"
            r"Component description\s*=\s*rewardText\(stack,\s*rewardLevel\);",
            "NAN-LV", "common", "升级页逐级读取本件立牌的奖励说明")
    reward = (find_method(levels, "rewardText", "int targetLevel") or {}).get("body", "")
    require(res, reward, r"if\s*\(targetLevel\s*==\s*SignSkillUpgrade\.LEVEL\)\s*\{\s*"
            r"SignSkillUpgrade skillUpgrade\s*=\s*SignSkillUpgrade\.forStack\(stack\);\s*"
            r"if\s*\(skillUpgrade\s*!=\s*null\)\s*description\s*=\s*skillUpgrade\.description\(\);",
            "NAN-LV", "common", "升级页在技能解锁等级展示奖励")
    for param, stack, match in (("ItemStack", "stack", "&&matches(stack)"), ("Player", "sign", "")):
        method = find_method(upgrades, "value", param)
        body = strip_comments(method["body"], compact=True) if method else ""
        expr = "returnSignLevelUpgrade.level(%s)>=LEVEL%s?improvedValue:baseValue;" % (stack, match)
        res.run(expr in body, "NAN-LV [common] value(%s) 按 LV%d 切换技能数值" % (param, unlock))
        if param == "Player":
            res.run("sign=platform.findActiveSign(player,matchingSign);" in body,
                    "NAN-LV [common] 战斗读取当前生效的对应立牌")

    for line, languages in lang_data.items():
        loader = "NeoForge" if line.startswith("neoforge-") else "Forge"
        platform = os.path.join(ROOT, line, JAVA_REL, "platform", loader + "AstralDicePlatform.java")
        getter = find_method(strip_comments(read_text(platform)), "signLevel", "ItemStack")
        read_level = (r"stack\.getOrDefault\(\s*ModDataComponents\.SIGN_LEVEL\.get\(\)" if loader == "NeoForge"
                      else r"ModDataComponents\.SIGN_LEVEL\.getOrDefault\(\s*stack")
        require(res, getter["body"] if getter else "", r"return\s+" + read_level + r"\s*,\s*0\s*\)\s*;",
                "NAN-LV", line, "读取 SIGN_LEVEL，未升级时默认为 LV0")
        src = strip_comments(read_text(os.path.join(ROOT, line, NANCY_ITEM)))
        base = re.search(r"\bdouble\s+PASSIVE_RANGE\s*=\s*(\d+)(?:\.0+)?[dDfF]?\s*;", src)
        if not base:
            res.run(False, "NAN-LV [%s] 找不到骇客基础范围 PASSIVE_RANGE" % line)
            continue
        actual = tuple(improved if lv >= unlock else int(base[1]) for lv in range(len(NANCY_RANGES)))
        res.run(actual == NANCY_RANGES, "NAN-LV [%s] LV0～6 范围 %s，预期 %s" % (line, actual, NANCY_RANGES))
        for lang, data in languages.items():
            check_nancy_range_text(line, lang, data, actual, unlock, improved, res)


def check_nancy_range_text(line, lang, data, ranges, unlock, improved, res):
    units = RANGE_UNITS[lang]
    label = "[%s] [%s]" % (line, lang)
    upgrade = data.get(NANCY_UPGRADE_KEY)
    distances = re.compile(r"(?<![\d.+−-])(\d+)\s*" + units, re.I)
    res.run(isinstance(upgrade, str) and distances.findall(re.sub(r"§.", "", upgrade)) == [str(improved)],
            "NAN-LV %s %s 应写明 LV%d 范围 %d 格" % (label, NANCY_UPGRADE_KEY, unlock, improved))

    text = data.get(NANCY_PASSIVE_KEY)
    if not isinstance(text, str):
        return  # 缺键或无效文本由通用四语检查报告。
    slot = re.compile(r"%(?:1\$)?[sd]")
    # 与游戏一致，先处理格式参数再去掉颜色码。双百分号是字面量。
    parts = text.split("%%")
    if sum(part.count("%") for part in parts) != 1 or not any(slot.search(part) for part in parts):
        res.run(False, "NAN-L3 %s %s 应有且仅有 1 个范围占位符" % (label, NANCY_PASSIVE_KEY))
        return
    for lv, radius in enumerate(ranges):
        rendered = "%".join(slot.sub(str(radius), part) for part in parts)
        rendered = re.sub(r"§.", "", rendered)
        res.run(distances.findall(rendered) == [str(NANCY_RANGES[lv])],
                "NAN-L3 %s %s LV%d 应显示 %d 格" % (label, NANCY_PASSIVE_KEY, lv, NANCY_RANGES[lv]))


def check_nancy(line, res):
    print("[%s] nancy" % line)
    path = os.path.join(ROOT, line, NANCY_ITEM)
    if not os.path.isfile(path):
        res.run(None, "NAN-1 [%s] 文件不存在 %s" % (line, NANCY_ITEM))
        return
    src = strip_comments(read_text(path))

    forbid(res, src, r"\bfindAndConsumeRandomBattleCard\s*\(",
           "NAN-1", line, "仍保留旧主动消耗战斗牌")
    forbid(res, src, r"\bACTIVE_(?:BONUS_MULTIPLIER|MIN_BONUS)\b|\bCardRegistry\s*\.",
           "NAN-1", line, "仍保留旧主动的费用倍率、保底或耗牌计算")
    require(res, src, r"ACTIVE_ATTACK_BONUS\s*=\s*6\s*;",
            "NAN-1", line, "常量 ACTIVE_ATTACK_BONUS = 6")
    require(res, src, r"ACTIVE_DURATION_TICKS\s*=\s*2400\s*;",
            "NAN-1", line, "保留 ACTIVE_DURATION_TICKS = 2400")
    require(res, src, r"PASSIVE_BONUS\s*=\s*3\s*;",
            "NAN-2", line, "保留被动 PASSIVE_BONUS = 3")

    attack = find_method(src, "onAttackWhileHidden", "Player")
    if attack is None:
        res.run(None, "NAN-1 [%s] 无法定位 onAttackWhileHidden(Player) 方法" % line)
    else:
        body = attack["body"]
        require(res, body, r"if\s*\(\s*!isHiddenLockActive\(player\)\s*\)\s*return\s*;",
                "NAN-1", line, "破隐前检查完全隐身锁定")
        require(res, body, r"clearActiveInvisibility\(player\)\s*;",
                "NAN-1", line, "攻击破隐调用")
        require(res, body,
                r"setNancyLuActiveBonus\s*\(\s*player\s*,\s*ACTIVE_ATTACK_BONUS\s*\)",
                "NAN-1", line, "破隐后固定写入 +ACTIVE_ATTACK_BONUS")
        require(res, body,
                r"setNancyLuActiveBonusUntil\s*\(\s*player\s*,\s*now\s*\+\s*ACTIVE_DURATION_TICKS\s*\)",
                "NAN-1", line, "破隐后加成持续 ACTIVE_DURATION_TICKS")
        require(res, body,
                r"NANCY_LU_HACK[\s\S]{0,160}ACTIVE_DURATION_TICKS",
                "NAN-1", line, "NANCY_LU_HACK 效果时长 2400 tick")

    require(res, src, r"static\s+void\s+clearActiveInvisibility\([^)]*\)\s*\{[^}]*"
                      r"setNancyLuHiddenUntil\(player,\s*0\)\s*;[^}]*"
                      r"removeNow\(player,\s*ModEffects\.HIRO_STEALTH",
            "NAN-1", line, "攻击破隐清除截止刻和完全隐身效果")
    use = find_method(src, "apply", "ServerPlayer")
    if use is None:
        res.run(None, "NAN-1 [%s] 无法定位目标选择的 apply(ServerPlayer, ...)" % line)
    else:
        require(res, use["body"], r"\bHIRO_STEALTH\b",
                "NAN-1", line, "选定目标后施加完全隐身")
        forbid(res, use["body"], r"\b(?:setNancyLuActiveBonus|NANCY_LU_HACK)\b",
               "NAN-1", line, "选定目标时提前给予破隐加成")

    blessing = find_method(src, "onDiceBlessingEnded", "Player")
    if blessing is None:
        res.run(None, "NAN-2 [%s] 无法定位 onDiceBlessingEnded(Player) 方法" % line)
    else:
        body = strip_comments(blessing["body"], compact=True)
        enemies = ("!nearbyEnemies(player,SignSkillUpgrade.NANCY_PASSIVE_RANGE"
                   ".value(player,(int)PASSIVE_RANGE)).isEmpty()")
        blocked = guarded_scope(body, re.compile(re.escape("if(!isHidden(player)&&%s)" % enemies)))
        challenge = guarded_scope(body, re.compile(re.escape("if(isHidden(player)&&%s)" % enemies)))
        res.run(blocked in ("return;", "{return;}"),
                "NAN-2 [%s] 非隐身时按装备等级检查范围，有敌人则中止被动" % line)
        start = 'Attempt.begin(player,"firewall");'
        res.run(challenge in (start, "{" + start + "}"),
                "NAN-2 [%s] 隐身时在装备等级对应范围内有敌人才开始挑战" % line)
        starts = re.findall(r"\bAttempt\s*\.\s*begin\s*\(", src)
        res.run(len(starts) == 1, "NAN-2 [%s] 无其他绕过范围判定的防火墙挑战入口" % line)
        require(res, body,
                r"giveCardTo\s*\(\s*player\s*,\s*RandomCardHandler\s*\.\s*CardCategory\s*\.\s*BATTLE\s*\)",
                "NAN-2", line, "保留被动随机战斗牌发放（CardCategory.BATTLE）")
        require(res, body, r"setPassiveBonus\(player,\s*false\)\s*;\s*"
                           r"if\s*\(\s*!isHidden\(player\)\s*&&",
                "NAN-2", line, "先清除被动加成再检查隐身和敌对生物")
        require(res, body, r"\.isEmpty\(\)\s*\)\s*(?:return\s*;|\{\s*return\s*;\s*\})\s*"
                           r"setPassiveBonus\(player,\s*true\)\s*;\s*RandomCardHandler\.giveCardTo",
                "NAN-2", line, "仅在符合条件时恢复攻防并发牌")

    nearby = find_method(src, "nearbyEnemies", "Player")
    require(res, nearby["body"] if nearby else "",
            r"return\s+RadiusTargets\.find\(\s*player\.level\(\),\s*Mob\.class,\s*player\.position\(\),\s*range\s*,"
            r"\s*mob\s*->\s*mob\.isAlive\(\)\s*&&\s*PartyRelations\.isHostileTo\(\s*player\s*,\s*mob\s*\)\s*\)\s*;",
            "NAN-2", line, "按传入的范围搜索存活且敌对的生物")
    tooltip_path = os.path.join(ROOT, line, EVENT_REL, "ModTooltipHandler.java")
    tooltip = strip_comments(read_text(tooltip_path), compact=True)
    section = guarded_scope(tooltip, re.compile(re.escape("if(stack.is(ModItems.NANCY_LU_SIGN.get()))")))
    binding = ('addSignLines(tooltip,"%s",SignSkillUpgrade.NANCY_PASSIVE_RANGE'
               '.value(stack,(int)NancyLuSignItem.PASSIVE_RANGE));' % NANCY_PASSIVE_KEY)
    res.run(binding in (section or ""),
            "NAN-2 [%s] 被动提示按所查看的立牌等级传入范围" % line)

    passive = find_method(src, "setPassiveBonus", "Player")
    if passive is None:
        res.run(None, "NAN-2 [%s] 无法定位 setPassiveBonus(Player, ...)" % line)
    else:
        require(res, passive["body"], r"setNancyLuPassiveType\(player,\s*enabled\s*\?\s*PASSIVE_BOTH\s*:\s*PASSIVE_NONE\)",
                "NAN-2", line, "清除和恢复被动攻击力")
        require(res, passive["body"],
                r"setDefenseArmorBonus\(\s*player,\s*PASSIVE_DEFENSE_KEY,"
                r"\s*enabled\s*\?\s*PASSIVE_BONUS\s*:\s*0\)",
                "NAN-2", line, "清除和恢复被动护甲修饰器")

    require(res, src, r"onNancyLuEnderPearlImpact", "NAN-2", line,
            "保留末影珍珠落地免疫窗口")
    require(res, src, r"onNancyLuEnderPearlDamage", "NAN-2", line,
            "保留末影珍珠摔落伤害免疫")
    require(res, src, r"onNancyLuAttackWhileHidden", "NAN-1", line,
            "保留近战破隐触发入口")
    require(res, src, r"onNancyLuAnyAttackWhileHidden", "NAN-1", line,
            "保留远程/投掷物破隐触发入口")


AGENTS_FULL_REL = os.path.join("docs", "agent", "AGENTS-full.md")
NANCY_SPEC_ROW_PREFIX = "| 骇客 nancy_lu |"


def check_nancy_spec_doc(res):
    """NAN-D1：AGENTS-full.md 当前骇客规格行须与固定破隐奖励实现一致。

    只取以 `| 骇客 nancy_lu |` 开头的表格行（当前规格），历史条目一律不判。
    """
    print("[docs] nancy spec row")
    path = os.path.join(ROOT, AGENTS_FULL_REL)
    if not os.path.isfile(path):
        res.run(None, "NAN-D1 [docs] 文件不存在 %s" % AGENTS_FULL_REL)
        return
    row = None
    for text in read_text(path).splitlines():
        if text.startswith(NANCY_SPEC_ROW_PREFIX):
            row = text
            break
    if row is None:
        res.run(None, "NAN-D1 [docs] 未找到以 %r 开头的当前骇客规格行"
                % NANCY_SPEC_ROW_PREFIX)
        return
    require(res, row, r"\+6", "NAN-D1", "docs",
            "当前骇客规格行写固定 +6 攻击力")
    require(res, row, r"2:00", "NAN-D1", "docs",
            "当前骇客规格行写持续 2:00")
    require(res, row, r"敌对目标", "NAN-D1", "docs",
            "当前骇客规格行写选择敌对目标传送")
    require(res, row, r"先清除[^\n]*周围\s*%d\s*格" % NANCY_RANGES[0], "NAN-D1", "docs",
            "当前骇客规格行写先清除旧攻防和基础判定范围")
    require(res, row, r"网络防火墙", "NAN-D1", "docs",
            "当前规格行保留网络防火墙被动")
    require(res, row, r"末影珍珠", "NAN-D1", "docs",
            "当前规格行保留末影珍珠免疫")
    forbid(res, row, r"×\s*2", "NAN-D1", "docs",
           "当前规格行仍写旧费用 ×2")
    forbid(res, row, r"最低\s*\+2|保底\s*\+2", "NAN-D1", "docs",
           "当前规格行仍写旧最低/保底 +2")
    forbid(res, row, r"消耗主物品栏中一张随机战斗牌", "NAN-D1", "docs",
           "当前规格行仍写旧战斗牌消耗")
    forbid(res, row, r"周围\s*3\s*格", "NAN-D1", "docs",
           "当前规格行仍写旧被动 3 格")
    forbid(res, row, r"或玩家", "NAN-D1", "docs",
           "当前规格行仍写旧「或玩家」")


# ---------------------------------------------------------------------------
# 四语 tooltip 和 actionbar 文案
# ---------------------------------------------------------------------------
def _spec(zh, en, ja, zh_tw=None):
    return {"zh_cn": zh, "zh_tw": zh if zh_tw is None else zh_tw, "en_us": en, "ja_jp": ja}


def _key_specs(key, label, per_lang):
    return (key, label, per_lang)


def dorothy_lang_specs():
    zh_req = [
        ("瞬间治疗口径", r"瞬间治疗"),
        ("生命恢复等级口径", r"生命恢复"),
        ("5 层封顶", r"(?:最多|上限|最大)\s*5\s*层|5\s*层(?:上限|封顶)"),
    ]
    zh_forbid = [
        ("旧语义「获得治疗效果」", r"获得治疗效果"),
        ("旧组合「恢复生命值时获得 1 层「温暖」（按效果等级计算…）」",
         r"恢复生命值时获得\s*1\s*层「温暖」\s*[（(]\s*按效果等级计算"),
    ]
    zh_tw_req = [
        ("瞬間治療口徑", r"瞬間治療"),
        ("生命恢復等級口徑", r"生命恢復"),
        ("5 層封頂", r"(?:最多|上限|最大)\s*5\s*層|5\s*層(?:上限|封頂)"),
    ]
    zh_tw_forbid = [
        ("舊語意「獲得治療效果」", r"獲得治療效果"),
        ("舊組合「恢復生命值時獲得 1 層「溫暖」（按效果等級計算…）」",
         r"恢復生命值時獲得\s*1\s*層「溫暖」\s*[（(]\s*按效果等級計算"),
    ]
    en_req = [
        ("Instant Health semantics", r"instant\s+health"),
        ("Regeneration semantics", r"regeneration"),
        ("max 5 stacks", r"(?:max(?:imum)?|up to|cap(?:ped)? at)\s*5|5\s*(?:stacks|layers)"),
    ]
    en_forbid = [("old copy 'Gaining a healing effect'", r"gaining\s+a\s+healing\s+effect")]
    ja_req = [
        ("即時回復口径", r"即時回復|インスタント(?:・)?ヘルス"),
        ("再生口径", r"再生"),
        ("最大 5 層", r"最大\s*5|5\s*層"),
    ]
    ja_forbid = [("旧文案「回復効果を得ると」", r"回復効果を得ると")]
    per_lang = _spec((zh_req, zh_forbid), (en_req, en_forbid), (ja_req, ja_forbid), (zh_tw_req, zh_tw_forbid))
    return [
        _key_specs("tooltip.astral_dice.sign.dorothy_passive", "DOR-L1", per_lang),
    ]


def jill_lang_specs():
    tip_zh_req = [
        ("效果牌行", r"效果牌[：:]"),
        ("2 点生命", r"恢复[^。\n]{0,12}2[^。\n]{0,6}点生命"),
    ]
    tip_zh_forbid = [
        ("臃肿「每张使目标立即恢复」（2026-10-26 精简，不得复活）", r"每张使目标"),
        ("臃肿「按张数叠加」", r"按张数叠加"),
        ("臃肿「各自结算为一次治疗 / 逐张结算」", r"各自结算|逐张[^。\n]{0,12}结算"),
        ("臃肿「全效果牌」括号说明", r"全效果牌|三张均为效果牌"),
        ("内部状态「计时器 / 图标」", r"计时器|图标"),
        ("内部联动「温暖」叠层说明", r"温暖"),
        ("算术结论「共 N 点」", r"共\s*§?e?\s*6\s*§?7?\s*点"),
    ]
    tip_en_req = [
        ("effect card line", r"effect\s+card[：:]"),
        ("2 HP", r"2[^A-Za-z0-9]{0,4}HP"),
    ]
    tip_en_forbid = [
        ("bloated 'each card instantly heals' (2026-10-26",
         r"each\s+(?:effect\s+)?card\s+instantly|instantly\s+heals"),
        ("bloated 'stacks per card'", r"stacks?\s+per\s+card"),
        ("bloated 'its own heal'", r"its\s+own\s+(?:separate\s+)?heal"),
        ("bloated 'all-effect'", r"all[- ]effect"),
        ("internal state 'timer / icon'", r"timer|icon"),
        ("internal 'Warmth' stacking note", r"warmth"),
        ("arithmetic '6 HP total'", r"6\s*HP\s+total"),
    ]
    tip_ja_req = [
        ("効果カード行", r"効果カード[：:]"),
        ("体力を 2 回復", r"(?:HP|体力)[^。\n]{0,8}2[^。\n]{0,4}回復"),
        ("回復の語", r"回復"),
    ]
    tip_ja_forbid = [
        ("冗長「1枚につき対象のHPを」（2026-10-26 簡素化）", r"1\u679a\u306b\u3064\u304d\u5bfe\u8c61\u306eHP"),
        ("冗長「枚数分加算」", r"枚数分加算"),
        ("冗長「各枚が独立した1回の回復」", r"各枚が独立"),
        ("冗長「全効果カード」", r"全効果カード|すべて効果カード"),
        ("内部状態「タイマー / アイコン」", r"タイマー|アイコン"),
        ("内部連動「温暖」の重複説明", r"温暖"),
        ("算術結論「計 N」", r"計\s*\u00a7?e?\s*6"),
    ]

    pas_zh_req = [
        ("同类型迅捷", r"迅捷"),
        ("仅自身三类额外奖励", r"攻击牌、防御牌、效果牌各 1 张时，你额外获得 2 星币"),
        ("混搭奖励", r"各获得 3 星币"),
    ]
    pas_zh_forbid = [
        ("全效果牌不给迅捷（2026-10-26 裁决撤回，不得复活）",
         r"(?:全效果牌|三张效果牌|3\s*张效果牌)[^。\n]{0,60}(?:不|无)[^。\n]{0,24}迅捷"),
        ("全效果牌不给星币（2026-10-26 裁决撤回，不得复活）",
         r"(?:全效果牌|三张效果牌|3\s*张效果牌)[^。\n]{0,60}(?:不|无)[^。\n]{0,24}星币"),
        ("被动「全效果牌除外」标注（2026-10-26 撤回）",
         r"(?:同类型|同種類)[（(]\s*(?:全效果牌|全効果カード)|全效果牌[^。\n]{0,20}除外"),
    ]
    pas_en_req = [
        ("Speed", r"speed \("),
        ("mixed cards", r"each gain 3 star coins"),
        ("three types", r"1 Attack, 1 Defense and 1 Effect Card.*2 extra Star Coins for yourself"),
        ("star coins kept", r"star\s+coins?"),
    ]
    pas_en_forbid = [
        ("no Speed for all-effect (reverted 2026-10-26)",
         r"all[- ]effect[^.\n]{0,100}(?:no|not|without)[^.\n]{0,30}speed"
         r"|(?:three effect cards)[^.\n]{0,100}(?:no|not|without)[^.\n]{0,30}speed"),
        ("no coins for all-effect (reverted 2026-10-26)",
         r"all[- ]effect[^.\n]{0,100}(?:no|not|without)[^.\n]{0,30}coins?"
         r"|(?:three effect cards)[^.\n]{0,100}(?:no|not|without)[^.\n]{0,30}coins?"),
        ("'except all-effect' qualifier (reverted 2026-10-26)",
         r"except\s+all[- ]effect|all[- ]effect\s+exception"),
    ]
    pas_ja_req = [
        ("移動速度上昇", r"移動速度上昇"),
        ("三種類の追加報酬", r"攻撃、防御、効果カードが各 1 枚.*自分はさらにスターコインを 2 枚"),
        ("混合報酬", r"スターコインを 3 枚ずつ"),
    ]
    pas_ja_forbid = [
        ("全効果カードで移動速度上昇なし（撤回）",
         r"(?:全効果カード|効果カード3枚)[^。\n]{0,80}(?:移動速度上昇[^。\n]{0,12}(?:なし|無し)|(?:なし|無し)[^。\n]{0,12}移動速度上昇)"),
        ("全効果カードはスターコインなし（撤回）",
         r"(?:全効果カード|効果カード3枚)[^。\n]{0,80}スターコイン[^。\n]{0,12}(?:なし|無し)"),
        ("「全効果カードは同種類の例外」注記（撤回）",
         r"全効果カード[^。\n]{0,20}例外"),
    ]

    tip_zh_tw_req = [
        ("效果牌行", r"效果牌[：:]"),
        ("2 點生命", r"恢復[^。\n]{0,12}2[^。\n]{0,6}點生命"),
    ]
    tip_zh_tw_forbid = [
        ("臃腫「每張使目標立即恢復」", r"每張使目標"),
        ("臃腫「按張數疊加」", r"按張數疊加"),
        ("臃腫「各自結算為一次治療 / 逐張結算」", r"各自結算|逐張[^。\n]{0,12}結算"),
        ("臃腫「全效果牌」括號說明", r"全效果牌|三張均為效果牌"),
        ("內部狀態「計時器 / 圖示」", r"計時器|圖示|圖標"),
        ("內部聯動「溫暖」疊層說明", r"溫暖"),
        ("算術結論「共 N 點」", r"共\s*§?e?\s*6\s*§?7?\s*點"),
    ]
    pas_zh_tw_req = [
        ("同類型迅捷", r"迅捷"),
        ("僅自身三類額外獎勵", r"攻擊牌、防禦牌、效果牌各 1 張時，你額外獲得 2 星幣"),
        ("混搭獎勵", r"各獲得 3 星幣"),
    ]
    pas_zh_tw_forbid = [
        ("全效果牌不給迅捷",
         r"(?:全效果牌|三張效果牌|3\s*張效果牌)[^。\n]{0,60}(?:不|無)[^。\n]{0,24}迅捷"),
        ("全效果牌不給星幣",
         r"(?:全效果牌|三張效果牌|3\s*張效果牌)[^。\n]{0,60}(?:不|無)[^。\n]{0,24}星幣"),
        ("被動「全效果牌除外」標註",
         r"(?:同類型|同種類)[（(]\s*(?:全效果牌|全效果カード)|全效果牌[^。\n]{0,20}除外"),
    ]

    specs = []
    specs.append(_key_specs(
        "tooltip.astral_dice.sign.jill_active", "JIL-L1",
        _spec((tip_zh_req, tip_zh_forbid), (tip_en_req, tip_en_forbid),
              (tip_ja_req, tip_ja_forbid), (tip_zh_tw_req, tip_zh_tw_forbid))))
    specs.append(_key_specs(
        "tooltip.astral_dice.sign.jill_passive", "JIL-L3",
        _spec((pas_zh_req, pas_zh_forbid), (pas_en_req, pas_en_forbid),
              (pas_ja_req, pas_ja_forbid), (pas_zh_tw_req, pas_zh_tw_forbid))))
    return specs


def deepseek_lang_specs():
    def expected(*tokens):
        return ([(t, re.escape(t)) for t in tokens], [])

    def common(*tokens):
        return _spec(expected(*tokens), expected(*tokens), expected(*tokens), expected(*tokens))

    k = "tooltip.astral_dice.sign.deepseek"
    def active(selector):
        # Argument 1 is the old cursor range. List selection has no distance in the tooltip.
        required, _ = expected(selector, "%2$s", "%3$s", "2:00", "1:00", "7 − ")
        required.append(("只显示预付和绩效奖励，按第 2、3 个参数各一次", r"(?-i:\A[^%]*%2\$s[^%]*%3\$s[^%]*\Z)"))
        distance = r"\d+\s*[-–]?\s*(?:" + "|".join(RANGE_UNITS.values()) + ")"
        return required, [("旧准星射程", distance)]

    return [
        _key_specs(k + ".active", "DEE-L1", _spec(expected("服务外包"), expected("Outsourcing"), expected("業務委託"), expected("服務外包"))),
        _key_specs(k + ".passive", "DEE-L2", _spec(expected("带薪干饭"), expected("Paid Lunch"), expected("有給ランチ"), expected("帶薪幹飯"))),
        _key_specs(k + "_active", "DEE-L3", _spec(active("从列表中选择自身或"), active("from the list"),
                                                   active("リストから自身か"), active("從列表中選擇自身或"))),
        _key_specs(k + "_passive", "DEE-L4", common("32", "1:00", "3")),
        _key_specs(k + "_synergy", "DEE-L5", common("100")),
        _key_specs(k + "_tokens", "DEE-L6", common("+1", "+2", "1:00")),
        _key_specs("tooltip.astral_dice.sign_level_three.deepseek_sign", "DEE-L7", common("6", "+6")),
    ]


def nancy_lang_specs():
    act_zh_req = [
        ("固定 +6", r"\+6"),
        ("持续 2:00", r"2:00"),
        ("攻击敌对目标", r"敌对目标"),
    ]
    act_zh_forbid = [
        ("旧文案「×2」", r"×\s*2|[xX]2"),
        ("旧文案「最低 +2 / 保底」", r"最低\s*\+2|保底"),
        ("旧文案「消耗战斗牌」", r"消耗[^。\n]{0,24}战斗牌|战斗牌[^。\n]{0,24}消耗"),
        ("旧文案「或玩家」", r"或玩家"),
    ]
    act_en_req = [
        ("fixed +6", r"\+6"),
        ("2:00 duration", r"2:00"),
        ("hostile target", r"hostile"),
    ]
    act_en_forbid = [
        ("old x2", r"×\s*2|\bx2\b"),
        ("old 'minimum +2 / guaranteed +2'", r"minimum\s+of?\s*\+2|guaranteed\s+\+2|minimum\s+\+2"),
        ("old battle-card consumption",
         r"consum(?:e|es|ing)[^.\n]{0,30}battle\s+card|battle\s+card[^.\n]{0,30}consum"),
        ("old 'or player'", r"or\s+player"),
    ]
    act_ja_req = [
        ("固定 +6", r"\+6"),
        ("2:00 持続", r"2:00"),
        ("敵対ターゲット", r"敵対"),
    ]
    act_ja_forbid = [
        ("旧文案「×2」", r"×\s*2"),
        ("旧文案「最低 +2」", r"最低\s*\+2|最低限\s*\+2"),
        ("旧文案「戦闘カード消費」",
         r"戦闘カード[^。\n]{0,24}消費|消費[^。\n]{0,24}戦闘カード"),
        ("旧文案「またはプレイヤー」", r"またはプレイヤー"),
    ]

    pas_zh_req = [("被动 +3", r"\+3"), ("完全隐身条件", r"完全隐身")]
    pas_en_req = [("passive +3", r"\+3"),
                  ("Full Invisibility condition", r"full(?:y invisible| invisibility)")]
    pas_ja_req = [("パッシブ +3", r"\+3"),
                  ("完全ステルス条件", r"完全ステルス")]

    msg_zh_req = [("攻击任意目标", r"攻击任意目标"), ("保留秒数占位符", r"%d")]
    msg_en_req = [("attacking any target", r"attacking any target"), ("seconds placeholder", r"%d")]
    msg_ja_req = [("どの対象を攻撃しても", r"どの対象を攻撃しても"), ("秒数プレースホルダ", r"%d")]
    msg_forbid = [("actionbar 含 §", r"§", True)]

    act_zh_tw_req = [
        ("固定 +6", r"\+6"),
        ("持續 2:00", r"2:00"),
        ("攻擊敵對目標", r"敵對目標"),
    ]
    act_zh_tw_forbid = [
        ("舊文案「×2」", r"×\s*2|[xX]2"),
        ("舊文案「最低 +2 / 保底」", r"最低\s*\+2|保底"),
        ("舊文案「消耗戰鬥牌」", r"消耗[^。\n]{0,24}戰鬥牌|戰鬥牌[^。\n]{0,24}消耗"),
        ("舊文案「或玩家」", r"或玩家"),
    ]
    pas_zh_tw_req = [("被動 +3", r"\+3"), ("完全隱身條件", r"完全隱身")]
    msg_zh_tw_req = [("攻擊任意目標", r"攻擊任意目標"), ("保留秒數占位符", r"%d")]

    return [
        _key_specs("tooltip.astral_dice.sign.nancy_lu_active", "NAN-L1",
                   _spec((act_zh_req, act_zh_forbid), (act_en_req, act_en_forbid),
                         (act_ja_req, act_ja_forbid), (act_zh_tw_req, act_zh_tw_forbid))),
        _key_specs(NANCY_PASSIVE_KEY, "NAN-L3",
                   _spec((pas_zh_req, []), (pas_en_req, []), (pas_ja_req, []), (pas_zh_tw_req, []))),
        _key_specs("msg.astral_dice.nancy_lu_active", "NAN-L5",
                   _spec((msg_zh_req, msg_forbid), (msg_en_req, msg_forbid),
                         (msg_ja_req, msg_forbid), (msg_zh_tw_req, msg_forbid))),
    ]


LANG_SPECS = {
    "dorothy": dorothy_lang_specs,
    "jill": jill_lang_specs,
    "deepseek": deepseek_lang_specs,
    "nancy": nancy_lang_specs,
}


def load_lang(line, res):
    out = {}
    for lang in LANGS:
        rel = os.path.join(LANG_REL, lang + ".json")
        path = os.path.join(ROOT, line, rel)
        if not os.path.isfile(path):
            res.run(None, "LANG [%s] 文件不存在 %s" % (line, rel))
            continue
        try:
            data = json.loads(read_bytes(path).decode("utf-8-sig"))
            if not isinstance(data, dict):
                raise ValueError("语言文件根节点应为对象")
            out[lang] = data
        except Exception as exc:  # noqa: BLE001 - 解析失败按无法判定处理
            res.run(None, "LANG [%s] %s 解析失败: %r" % (line, rel, exc))
    return out


def check_lang_specs(line, lang_data, specs, res):
    for key, label, per_lang in specs:
        for lang in LANGS:
            data = lang_data.get(lang)
            if data is None:
                continue
            if key not in data:
                res.run(False, "%s [%s] [%s] 缺少键 %s" % (label, line, lang, key))
                continue
            raw = data[key]
            if not isinstance(raw, str):
                res.run(False, "%s [%s] [%s] %s 应为文本" % (label, line, lang, key))
                continue
            plain = re.sub(r"§.", "", raw)
            ok = True
            for req_label, pattern in per_lang[lang][0]:
                if re.search(pattern, plain, re.I):
                    res.run(True, "%s [%s] [%s] %s: %s"
                            % (label, line, lang, key, req_label))
                else:
                    res.run(False, "%s [%s] [%s] %s: 缺少%s"
                            % (label, line, lang, key, req_label))
                    ok = False
            for entry in per_lang[lang][1]:
                forb_label, pattern = entry[0], entry[1]
                use_raw = bool(entry[2]) if len(entry) > 2 else False
                target = raw if use_raw else plain
                if re.search(pattern, target, re.I):
                    res.run(False, "%s [%s] [%s] %s: %s"
                            % (label, line, lang, key, forb_label))
                    ok = False
                else:
                    res.run(True, "%s [%s] [%s] %s: 无%s"
                            % (label, line, lang, key, forb_label))


GROUP_CHECKS = {
    "dorothy": check_dorothy,
    "jill": check_jill,
    "deepseek": check_deepseek,
    "nancy": check_nancy,
}

# 与代码组配对、每组只跑一次的文档判据。
GROUP_DOC_CHECKS = {
    "nancy": check_nancy_spec_doc,
}


def main(argv=None):
    parser = argparse.ArgumentParser(
        description="Astral Dice sign balance checks")
    parser.add_argument("--only", choices=GROUPS,
                        help="run only one group (default: all four)")
    parser.add_argument("-v", "--verbose", action="store_true",
                        help="print passing checks too")
    args = parser.parse_args(argv)

    selected = [args.only] if args.only else list(GROUPS)
    res = Results(verbose=args.verbose)

    print("== 四立牌 P0 静态守门 ==")
    print("selected: %s" % ", ".join(selected))

    lang_data = {line: load_lang(line, res) for line in LINES}

    for group in selected:
        print("\n-- group: %s --" % group)
        if group == "deepseek":
            check_outsourcing(res)
        if group == "nancy":
            try:
                check_nancy_levels(lang_data, res)
            except OSError as exc:
                res.run(None, "NAN-LV 等级检查文件读取失败 %s" % exc)
        for line in LINES:
            try:
                GROUP_CHECKS[group](line, res)
                check_lang_specs(line, lang_data[line], LANG_SPECS[group](), res)
            except OSError as exc:
                res.run(None, "GROUP %s [%s] 文件读取失败: %r"
                               % (group, line, exc))
        doc_check = GROUP_DOC_CHECKS.get(group)
        if doc_check is not None:
            doc_check(res)

    print()
    if res.unresolved:
        print("GATE: UNKNOWN  (%d 项无法判定 / 共 %d 项；另有 %d 项 FAIL)"
              % (len(res.unresolved), res.checks, len(res.fails)))
        for item in res.unresolved:
            print("  - " + item)
        return 2
    if res.fails:
        print("GATE: FAIL  (%d 项不满足 / 共 %d 项)"
              % (len(res.fails), res.checks))
        return 1
    print("GATE: PASS  (%d 项全部满足)" % res.checks)
    return 0


if __name__ == "__main__":
    sys.exit(main())
