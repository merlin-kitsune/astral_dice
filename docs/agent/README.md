# docs/agent —— 多宿主规则库说明（2026-12-19 更新）

本目录集中维护 Astral Dice 各宿主的规则文件、精简后的领域规范正本与自动化校验脚本。

## 一、文件结构

| 文件 | 作用 | 是否自动进入上下文 |
|---|---|---|
| `AGENTS.md`（仓库根） | 宿主分派表 + 11 条共同安全红线 + 按需索引 + 工具约定 | ✅ 自动 |
| `docs/agent/AGENTS-codex.md` | Codex 宿主专属规则正本 | 按宿主 |
| `GEMINI.md`（仓库根） | Gemini 宿主专属规则正本（已合并 `AGENTS.md` 与原 `AGENTS-gemini.md`） | 按宿主 |
| `docs/agent/AGENTS-kimi.md` | Kimi Code 宿主专属规则正本 | 按宿主 |
| `docs/agent/AGENTS-dsh.md` | DSH Windows 原生宿主规则正本（含与 `AGENTS-full.md` L2–L71 同步的红线块） | 按宿主 |
| `docs/agent/AGENTS-dsh-linux.md` | DSH Linux 原生宿主规则正本 | 按宿主 |
| `docs/agent/AGENTS-full.md` | **现行领域规范正本**（2026-12-19 结构化精简，移除过时错误与历史批次堆叠） | ❌ 按需读取 |
| `docs/agent/AGENTS-TOC.md` | 由 `tools/gen_agents_toc.py` 自动生成的标题→行号总表 | ❌ 查表 |
| `docs/agent/verify-split.py` | 规则库只读自检（红线同步 / 宿主表 / 共同红线 / 引用有效性 / 体量） | ❌ 校验 |
| `docs/agent/PROJECT-REFERENCE.md` | 各宿主共用的工程拓扑、各线基线与常用命令参考 | ❌ 按需 |
| `docs/agent/AGENT-SPLIT.md` | 宿主分工说明与跨宿主冲突记录流程 | ❌ 按需 |

## 二、按需查阅方式

```bash
python -B tools/gen_agents_toc.py --check         # 校验 TOC 是否与 AGENTS-full.md 同步
sed -n '<a>,<b>p' docs/agent/AGENTS-full.md       # 按 TOC 行号只读目标章节
```

## 三、维护约定

1. 公共红线或宿主分派改动：更新根 `AGENTS.md`，如影响 `AGENTS-full.md` L2–L71 则同步更新 `AGENTS-dsh.md` 对应红线块（必要时更新 `verify-split.py` 的切片行号）。
2. 修改 `docs/agent/AGENTS-full.md` 后同步红线并更新索引。已完成批次通过 Git 查询。
3. 每次改动 `AGENTS-full.md` 后运行：
   ```bash
   python -B tools/gen_agents_toc.py --write
   python -B docs/agent/verify-split.py --strict
   ```
4. 根 `AGENTS.md` 硬上限为 `< 32K` 字符；所有 `docs/**/*.md` 均使用 UTF-8 无 BOM + **LF** 行尾。
