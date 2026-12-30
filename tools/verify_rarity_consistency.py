#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""核对《米米的设计稿》品质、StarEngine 队伍接口以及两本手册的共享资源。

返回 0 表示一致，1 表示内容错误，2 表示依赖或证据不足。语言键另由 audit_patchouli_keys.py 核对。
"""
from __future__ import annotations

from pathlib import Path

import argparse
import json
import os
import re
import sys
import zipfile
# --- stdout/stderr 编码自愈（统一口径：python 侧强制 UTF-8；勿删）---
# 背景：Windows 默认代码页 936 下 python 子进程的 sys.stdout.encoding 为 gbk，
# 本脚本打印的 ⇒/⚠/✅/↔ 等符号 GBK 不可表示 ⇒ 直接 UnicodeEncodeError
# 退出码 1（“门会红但红的原因是崩溃”）。此块使脚本不依赖调用者环境与宿主编码。
# ⚠ 块内引用 sys ⇒ 必须位于**所有 import 之后**；也**不得**加 except-pass（会静默失效）。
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
LINES = ["neoforge-1.21.1", "forge-1.20.1", "neoforge-26.1.2"]
ASSETS = Path(ROOT) / "common/src/main/resources/assets/astral_dice"
BOOKS = ASSETS / "patchouli_books"
LANGS = ("zh_cn", "zh_tw", "en_us", "ja_jp")
MIMI_PAGE_COUNT = 908  # docs/features/mimi-design.md 与 MimiBookTest 的 454 个正文跨页，不含附属。
# 与 AstralRarities 的注册方法相对应，按正文首词检查，不匹配技能描述内提到的其他物品。
TIERS = {
    "rare": ("稀有", "稀有", "Rare", "レア"),
    "epic": ("史诗", "史詩", "Epic", "エピック"),
    "legendary": ("传奇", "傳奇", "Legendary", "レジェンダリー"),
    "bizarre": ("奇特", "奇特", "Exotic", "エキゾチック"),
    "pinnacle": ("巅峰", "巔峰", "Apex", "頂点"),
}
RE_ITEM = re.compile(r'registerItem\("(\w+)",([^;]+);')
RE_RARITY = re.compile(r'\.rarity\((?:[\w.]+\.)?AstralRarities\.([a-z]+)\(\)')


def read(path):
    return Path(path).read_text(encoding="utf-8-sig")


def chapters(lang):
    name = "content.json" if lang == "zh_cn" else f"content_{lang}.json"
    return json.loads(read(ASSETS / "mimi" / name))["chapters"]


def check_c1(line, verbose):
    path = Path(ROOT) / line / "src/main/java/com/merlinkitsune/astral_dice/item/ModItems.java"
    if not path.is_file():
        return [f"C1 找不到 {path}"], False
    items = {}
    for item, body in RE_ITEM.findall(read(path)):
        if item.startswith("blank_"):
            continue
        if item.endswith(("_sign", "_chip", "_card")) or "_card_" in item:
            rarity = RE_RARITY.search(body)
            items[item] = rarity.group(1) if rarity else None
    if not all(any(test(item) for item in items) for test in (
        lambda item: item.endswith("_sign"),
        lambda item: item.endswith("_chip"),
        lambda item: "_card_" in item or item.endswith("_card"),
    )):
        return [f"C1 {line} 未读到完整的立牌、筹码与卡牌注册"], False
    fails = []
    for index, lang in enumerate(LANGS):
        seen = set()
        for chapter in chapters(lang):
            if str(chapter["code"]) not in {"02", "03", "04"}:
                continue
            for row in chapter["rows"]:
                key = row["id"]
                if not key:
                    continue
                if key in seen:
                    fails.append(f"C1 {lang} 重复条目 {key}")
                seen.add(key)
                words = row["l"].split()
                label = words[0] if words else ""
                if lang == "ja_jp" and label == "レジェンド":
                    label = "レジェンダリー"
                tier = items.get(key)
                if tier not in TIERS or label != TIERS[tier][index]:
                    fails.append(f"C1 {line}/{lang} {key} 注册={tier} 书中={label}")
        for key in sorted(items.keys() - seen):
            fails.append(f"C1 {line}/{lang} 缺少条目 {key}")
    print(f"   {line}: {len(items)} 项注册，{len(LANGS)} 种语言")
    return fails, True


def check_c2(verbose):
    """库侧反射契约：只核对**消费方当前 pin 的库版本**（历史版本天然缺新目标，不该误报）。"""
    m2 = os.path.expanduser("~/.m2/repository/com/merlinkitsune/starengine")
    if not os.path.isdir(m2):
        return ["C2 找不到本地 maven 库目录（无法判定；先 publishToMavenLocal）"], False
    pins = {}
    for line in ("neoforge-1.21.1", "forge-1.20.1", "neoforge-26.1.2"):
        p = os.path.join(ROOT, line, "gradle.properties")
        if os.path.isfile(p):
            m = re.search(r'^starengine_version\s*=\s*(\S+)', read(p), re.M)
            if m:
                pins[line] = m.group(1)
    if not pins:
        return ["C2 读不到各线 starengine_version（无法判定）"], False

    jars = []
    for line, ver in sorted(pins.items()):
        art = "starengine-" + line
        p = os.path.join(m2, art, ver, f"{art}-{ver}.jar")
        if not os.path.isfile(p):
            return [f"C2 本地 maven 缺 {art}-{ver}.jar（先 publishToMavenLocal）"], False
        jars.append((line, ver, p))

    prefix = "com/merlinkitsune/starengine/"
    required = {
        prefix + "party/PartyInvitations$Ftb.class": (b"getTeamForPlayerID", b"getMembers"),
        prefix + "party/PartyInvitations$Opac.class": (b"getPartyByMember", b"getMemberInfoStream", b"getUUID"),
    }
    forbidden = (b"arePlayersInSameTeam", b"getKnownPlayer", b"getClientManager", b"isAlly",
                 b"EVENT_APPLY_MC_TEAM", b"EVENT_APPLY_FTB_TEAM", b"EVENT_APPLY_OPAC")
    external = (b"dev.ftb.mods.ftbteams", b"dev/ftb/mods/ftbteams", b"xaero.pac.", b"xaero/pac/")
    fails = []
    for line, ver, jar in jars:
        with zipfile.ZipFile(jar) as z:
            names = {name for name in z.namelist() if name.startswith(prefix) and name.endswith(".class")}
            for missing in sorted(required.keys() - names):
                fails.append(f"C2 {line}/{ver}: 库 jar 缺 {missing}")
            for name in sorted(names):
                body = z.read(name)
                if name not in required and any(t in body for t in external):
                    fails.append(f"C2 {line}/{ver}: {name} 在邀请模块外直接引用外部队伍")
                for t in required.get(name, ()):
                    if t not in body:
                        fails.append(f"C2 {line}/{ver}: {name} 缺邀请接口 {t.decode()}")
                for t in forbidden:
                    if t in body:
                        fails.append(f"C2 {line}/{ver}: {name} 残留旧队伍判定 {t.decode()}")
        if verbose:
            print(f"    checked {line}/{ver} 邀请接口与队伍隔离")
    return fails, True


def check_c3(line_dirs, verbose):
    fails = []
    for line in line_dirs:
        for book in ("mimi_design", "astral_guide"):
            path = Path(ROOT) / line / "src/main/resources/data/astral_dice/patchouli_books" / book / "book.json"
            if not path.is_file():
                fails.append(f"C3 {line} 缺少 {book} 定义")
    landing = json.loads(read(BOOKS / "mimi_design/en_us/entries/design.json"))
    if not any(page.get("mimi_design") == 1 for page in landing["pages"]):
        fails.append("C3 缺少米米的设计稿入口")
    reference = None
    for lang in LANGS:
        rows = []
        for chapter in chapters(lang):
            pages = [row["page"] for row in chapter["rows"]]
            if not pages or (pages[0], pages[-1] + 1) != (chapter["first"], chapter["last"]):
                fails.append(f"C3 {lang} 章节范围不一致 {chapter['code']}")
            rows.extend((row["page"], row["id"]) for row in chapter["rows"])
        if [p for p, _ in rows] != list(range(1, MIMI_PAGE_COUNT, 2)):
            fails.append(f"C3 {lang} 米米的设计稿应从第 1 页连续排至第 {MIMI_PAGE_COUNT} 页")
        if reference is None:
            reference = rows
        elif rows != reference:
            fails.append(f"C3 {lang} 米米的设计稿条目与分页不同步")
    for lang in (*LANGS, "zh_hk"):
        pages = json.loads(read(BOOKS / "astral_guide" / lang / "entries/rules.json"))["pages"]
        if len(pages) != 26:
            fails.append(f"C3 {lang} 恋的规则书应有 24 页正文与 2 页目录")
        for i, page in enumerate(pages, 1):
            images = page.get("images", [])
            wide = page.get("ren_wide", {})
            if not isinstance(images, list) or not images or not isinstance(wide, dict):
                fails.append(f"C3 {lang} 恋的规则书第 {i} 页插图定义异常")
                continue
            for img in [*images, *wide.values()]:
                if not isinstance(img, str) or not (ASSETS / img.removeprefix("astral_dice:")).is_file():
                    fails.append(f"C3 {lang} 恋的规则书第 {i} 页缺图 {img}")
    print(f"   米米的设计稿 {len(reference) * 2} 页，恋的规则书 4 种语言及 zh_hk 入口")
    return fails, True


def main():
    ap = argparse.ArgumentParser(description="内容一致性守门（档位词 / 库反射契约 / 手册页数）")
    ap.add_argument("-v", "--verbose", action="store_true")
    args = ap.parse_args()

    all_fails, undecidable = [], []
    print("== C1 手册档位词 ↔ 代码稀有度（三线）==")
    for line in LINES:
        f, ok = check_c1(line, args.verbose)
        (all_fails if ok else undecidable).extend(f)
    print("== C2 库侧反射契约（本地 maven 库 jar）==")
    f, ok = check_c2(args.verbose)
    (all_fails if ok else undecidable).extend(f)
    print("== C3 共享书籍入口、页码与插图 ==")
    f, ok = check_c3(LINES, args.verbose)
    (all_fails if ok else undecidable).extend(f)

    for m in undecidable:
        print("[UNDECIDABLE]", m)
    for m in all_fails:
        print("[FAIL]", m)
    if all_fails:
        print(f"\nGATE: FAIL（{len(all_fails)} 项）")
        return 1
    if undecidable:
        print(f"\nGATE: UNDECIDABLE（{len(undecidable)} 项）")
        return 2
    print("\nGATE: PASS（C1/C2/C3 全部通过）")
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except (OSError, ValueError, KeyError, TypeError) as exc:
        print(f"[FAIL] 无法读取书籍或注册数据 {exc}", file=sys.stderr)
        sys.exit(1)
