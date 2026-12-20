# -*- coding: utf-8 -*-
"""检查 Bountiful 实例静态文件中的指定命名空间。

此工具只核对 JAR、数据包与 config 的排除配置。Astral Dice 在加载或重载后
还会重建候选池。这里列出的未覆盖原始条目不能证明玩家会在最终赏金板中看到它。
仓库内的联动规则用 verify_bountiful_pools.py 核对。实际货架须在游戏中验证。

参数 --instances 指定实例根目录，--target 默认 supplementaries。
退出码 0 表示静态排除完整，1 表示静态配置未覆盖或解析失败，2 表示无可核对样本。
"""
import argparse
import glob
import json
import os
import re
import sys
import zipfile

try:  # 与 旧实现 逐字节对比时避免 CRLF 翻译
    sys.stdout.reconfigure(encoding="utf-8", newline="\n")
    sys.stderr.reconfigure(encoding="utf-8", newline="\n")
except Exception:
    pass

DEFAULT_BASES = [r"D:\.minecraft\versions",
                 os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "run")]

JAR_POOL_RE = re.compile(r"^data/([^/]+)/bounty_pools/(.+?)\.json$")

errors = []


def err(msg):
    errors.append(msg)


def wildcard_regex(pattern):
    """复刻 Kotlin 侧 Regex(pattern.replace(Regex("[*]"), "([A-Za-z_/]+)"))"""
    return re.compile(pattern.replace("*", "([A-Za-z_/]+)"))


def is_excluded(path_no_ext, patterns):
    """path_no_ext 例：bounty_pools/supplementaries/_all_objs"""
    return any(wildcard_regex(p).fullmatch(path_no_ext) for p in patterns)


def find_bountiful_jars(root):
    out = []
    for pat in ("mods/*.jar", "*/mods/*.jar"):
        out += glob.glob(os.path.join(root, pat))
    return [p for p in out if "bountiful" in os.path.basename(p).lower()]


def load_excluded_patterns(root):
    cfg = os.path.join(root, "config", "bountiful", "bountiful.json")
    if not os.path.isfile(cfg):
        return None  # 无 bountiful 配置文件
    try:
        with open(cfg, "r", encoding="utf-8") as fh:
            data = json.load(fh)
    except Exception as exc:  # noqa: BLE001
        err("%s 解析失败: %s" % (cfg, exc))
        return []
    return data.get("general", {}).get("dataPathsToExclude") or []


def collect_sources(root):
    """返回 [(source_label, path_no_ext, raw_text)]，path_no_ext 已剥掉 .json 与 data/<ns>/ 前缀"""
    out = []
    for jar in sorted(find_bountiful_jars(root)):
        try:
            zf = zipfile.ZipFile(jar)
        except Exception as exc:  # noqa: BLE001
            err("jar 无法打开: %s (%s)" % (jar, exc))
            continue
        for name in zf.namelist():
            m = JAR_POOL_RE.match(name)
            if not m:
                continue
            try:
                raw = zf.read(name).decode("utf-8")
            except Exception:  # noqa: BLE001
                continue
            # path relative to data/<ns>/ -> "bounty_pools/<...>"，与 dataPathsToExclude 口径一致
            out.append(("jar:" + os.path.basename(jar),
                        "bounty_pools/" + m.group(2), raw))
    for f in sorted(glob.glob(os.path.join(root, "config", "bountiful",
                                           "bounty_pools", "*.json"))):
        out.append(("config:" + os.path.basename(f),
                    "bounty_pools/" + os.path.basename(f)[:-5], _read(f)))
    for pat in ("saves/*/datapacks/*/data/*/bounty_pools/**/*.json",
                "saves/*/datapacks/*/data/*/bounty_pools/*.json",
                "datapacks/*/data/*/bounty_pools/**/*.json",
                "datapacks/*/data/*/bounty_pools/*.json"):
        for f in glob.glob(os.path.join(root, pat), recursive=True):
            m = re.search(r"[/\\]data[/\\][^/\\]+[/\\](bounty_pools[/\\].+)\.json$", f)
            rel = m.group(1).replace("\\", "/") if m else os.path.relpath(f, root)
            out.append(("datapack:" + os.path.relpath(f, root), rel, _read(f)))
    return out


def _read(fp):
    try:
        with open(fp, "r", encoding="utf-8") as fh:
            return fh.read()
    except Exception:  # noqa: BLE001
        return ""


def audit(root, target):
    print("=" * 86)
    print("INSTANCE :", root)
    if not find_bountiful_jars(root):
        print("  (无 bountiful jar，跳过)")
        return 0, 0, 0
    global scanned_with_jar
    scanned_with_jar += 1

    patterns = load_excluded_patterns(root)
    if patterns is None:
        print("  ⚠ 未找到 config/bountiful/bountiful.json（首次运行游戏后才会生成）")
        patterns = []
    print("  jar          :", [os.path.basename(j) for j in find_bountiful_jars(root)])
    print("  exclude 列表 :", patterns)

    srcs = collect_sources(root)
    # config 覆盖层：池名 -> 被 null 的键集合
    cfg_null = {}
    for label, rel, raw in srcs:
        if not label.startswith("config:"):
            continue
        try:
            d = json.loads(raw)
        except Exception:  # noqa: BLE001
            continue
        pool = os.path.basename(rel)
        cfg_null.setdefault(pool, set()).update(
            k for k, v in (d.get("content") or {}).items() if v is None)

    total = leaked = covered = 0
    leak_rows = []
    for label, rel, raw in srcs:
        if target + ":" not in raw:
            continue
        try:
            d = json.loads(raw)
        except Exception:  # noqa: BLE001
            err("%s 的 %s JSON 解析失败" % (label, rel))
            continue
        pool = os.path.basename(rel)
        excl = is_excluded(rel, patterns)
        for key, val in sorted((d.get("content") or {}).items()):
            if val is None or target + ":" not in json.dumps(val):
                continue
            total += 1
            nulled = key in cfg_null.get(pool, set())
            ok = excl or nulled
            if ok:
                covered += 1
            else:
                leaked += 1
                leak_rows.append((rel, key, label))
        if not excl and pool not in cfg_null:
            err("池 %s 既未被 dataPathsToExclude 排除，也没有 config 覆盖文件（静态排除未覆盖）" % rel)

    for rel, key, label in leak_rows:
        print("  ✗ 泄漏: %s :: %s    (来源 %s)" % (rel, key, label))
    print("  目标命名空间('%s:')条目总数 : %d" % (target, total))
    print("  已被机制 A/B 覆盖          : %d" % covered)
    print("  仍会出现在赏金板           : %d" % leaked)
    print("  →", "CLEAR" if leaked == 0 else "**LEAK**")
    return total, covered, leaked


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--target", default="supplementaries",
                    help="要清除的模组命名空间（默认 supplementaries）")
    ap.add_argument("--instances", nargs="*", default=None,
                    help="实例根目录；默认扫描 D:\\.minecraft\\versions\\* 与仓库 run/")
    args = ap.parse_args()

    roots = []
    if args.instances:
        roots = args.instances
    else:
        for base in DEFAULT_BASES:
            base = os.path.normpath(base)
            if os.path.isdir(base):
                roots += [os.path.join(base, d) for d in sorted(os.listdir(base))
                          if os.path.isdir(os.path.join(base, d))]

    global scanned_with_jar
    scanned_with_jar = 0
    grand = [0, 0, 0]
    for r in roots:
        if not os.path.isdir(r):
            err("实例目录不存在: %s" % r)
            continue
        t, c, l = audit(r, args.target)
        grand = [grand[0] + t, grand[1] + c, grand[2] + l]

    print("=" * 86)
    print("汇总: 目标条目 %d | 已覆盖 %d | 泄漏 %d | 错误 %d"
          % (grand[0], grand[1], grand[2], len(errors)))
    for e in errors:
        print("  !", e)
    # ---- 反「假绿」：一个实例都没扫到 / 一个有 bountiful 的实例都没有 ⇒ 无法判定，非零退出 ----
    if not roots or scanned_with_jar == 0:
        print("RESULT: FAIL（无法判定）")
        print("  ❌ 未发现任何装有 bountiful 的实例（roots=%d，含 bountiful jar 的实例=%d）"
              % (len(roots), scanned_with_jar))
        print("     ⇒ 0 条目覆盖 ≠ 通过；不得判 ALL CLEAR。请用 --instances 指定真实实例根目录。")
        return 2
    print("RESULT (static configuration only):", "ALL CLEAR" if grand[2] == 0 and not errors else "PROBLEM")
    return 0 if grand[2] == 0 and not errors else 1


if __name__ == "__main__":
    sys.exit(main())
