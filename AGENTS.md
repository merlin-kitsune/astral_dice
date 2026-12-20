# Agent Instructions

**本仓**为 Astral Dice 三线工作树。先核对当前路径和分支。开发仓为 D:/MCProject/astral_dice_multiloader-next（multi-dev-next），主仓为 D:/MCProject/astral_dice_multiloader（multi-main）。在 Windows 上使用 Git Bash，禁止把一个工作树的构建产物同步到另一个工作树。

**开发范围**包括 Forge 1.20.1、NeoForge 1.21.1 和 NeoForge 26.1.2。FFAPI 兼容属于 NeoForge 两线。

**本文件只是公共入口**：先按下面的分派认领自己的规则文件，再读共同红线，最后按需查索引。

**事实源原则**：分支 / HEAD / `mod_version` / 是否有未提交改动，一律以**实读命令**为准；文档里的数字只是当次快照，随时可能落后。核对今昔差异时请在 Git 中分别读取对应提交。

## 一、宿主分派

| 宿主 | 规则文件 | 口径 |
|---|---|---|
| **Kimi Code** | `docs/agent/AGENTS-kimi.md` | **只有 Kimi Code** 读取并遵守该文件；它是 Kimi 的规则正本 |
| **DSH** | Windows 原生：`docs/agent/AGENTS-dsh.md`；**Linux 原生：`docs/agent/AGENTS-dsh-linux.md`** | DSH **必须先读**自己的规则正本（Linux 宿主读 `AGENTS-dsh-linux.md`，Windows 宿主读 `AGENTS-dsh.md`）；原 `docs/agent/AGENTS-full.md`、`docs/agent/AGENT-SPLIT.md`、`docs/agent/delegation-runbook.md` 的调用关系继续有效 |
| **Codex** | `docs/agent/AGENTS-codex.md` | 按用户下达的任务开发和验证，代码写完后执行 Codex 自带的 Agent Review |
| **Gemini** | `docs/agent/AGENTS-gemini.md` | 第二开发者，负责 Codex 编码后的独立审查、测试验证与结论输出 |
| **其他宿主** | 先向用户确认 | **不得**把其他宿主的规则文件当成自己的规则 |

- `docs/agent/AGENTS-dsh.md` 为 DSH 在 Windows 上的规则正本。同步红线后运行 `python docs/agent/verify-split.py --strict`。
- `docs/agent/AGENTS-dsh-linux.md` = **DSH 在 Linux 原生宿主的规则正本**（2026-10-31 起）。Linux 与 Windows 冲突时各读自己的正本；共同红线与索引仍以本文件为准。
- 通用工程参考见 `docs/agent/PROJECT-REFERENCE.md`。

## 二、共同安全红线（所有宿主）

1. **默认不启动实机**：不自行开 dev 客户端、连拍、探针或用例；实机必须用户明确下达。
2. **默认不部署**：仅归集本地产物。投放整合包、上传 CurseForge 和改发布配置须由用户明确下达。
3. **默认不 push / 打 tag / 发布**：先构建并核验 StarEngine，再由 Astral Dice 检出固定的库提交，校验三线版本并发布到本机 Maven 后构建主模组。仅正式版主线推送可自动打标签。pre 和 rc 默认仅本地提交，不推送、不投放整合包、不发布 GitHub Release、不上传 CurseForge。得到明确指令后，选取与版本一致的标签手动运行工作流。release_apply 与 cf_apply 分别控制 GitHub Release 与 CurseForge，均默认关闭。cf_only 只选择平台。远程 git 写操作（push、推送 tag、Release、上传）及手动触发发布工作流仅在用户明确要求时执行，且一律走本地代理 `http://127.0.0.1:7897`（**Linux 真机例外**：clash-verge-rev 以 TUN 全局接管路由，直连即可，见 `docs/agent/AGENTS-dsh-linux.md`）。**本地 commit 默认允许**，按第 8 条「早提交、勤提交」执行（2026-11-22 用户裁决：撤销「不擅自提交」，只限制推送）。
4. **保护素材与他人改动**：`models/`、`images/`、`sound/` 属随时更新的素材目录；`git status` 里出现不属于自己的改动（含未跟踪文件）⇒ 立即停手并报告，裁决前不 `add` / `commit` / `stash` / `checkout`、不删文件。用户允许保留既有改动继续时，只编辑和暂存获准的路径。
5. **互斥锁**：写文件或启动 Gradle 前检查 `D:/MCProject/.agent-locks/`（Linux：`/mnt/d/MCProject/.agent-locks/`）；Kimi 用 `kimi.lock`、DSH 用 `dsh.lock`、Codex 用 `codex.lock`、Gemini 用 `gemini.lock`，各宿主检查其他宿主的活跃锁，结束只清理自己的锁。
6. **不代改他人职责**：模组源码 / 资源 / 版本号 / 依赖 / 发布配置的改动，按所属宿主的规则文件走。
7. **没有详细测试就没有发布版本**：未完成本地详细测试与实机冒烟取证的版本一律不得作为发布版本；生产版本的 push / tag / Release / CurseForge 上传必须是整条流程的最后一步（2026-11-02 用户裁决）。
8. **早提交、勤提交**：每完成一个可独立验证的改动单元（功能 / 修复 / 文档 / 规则 / 版本号），**立即本地提交**，不得把多轮改动堆在工作树里等批量提交；一个提交只做一个可描述、可回滚的变更，提交信息必须如实写明改动面与验证读数。提交后将当前开发范围内各线的 Astral Dice 和匹配的 StarEngine 生产 jar 归集到本分支工作树根 `build/libs`，版本和哈希已经核验的现有产物可用于仅文档或 CI 调整。默认仍**不 push**（见第 3 条）。（2026-11-07 用户裁决）
9. **单写者 + 实机互斥**：同一时刻**一个文件只能有一个写者**（主 Agent / 子代理 / teammate / 跨宿主不得并发写同一文件；并行时按互斥写作用域切分，重叠即停手重切）；测试台端口（`25585` AutoJS / `25565` 游戏）**同一时刻只允许一条线**，一旦发现**其他实机测试正在进行**，**必须搁置本轮实机测试并立即告知用户**，不等待、不排期、不重试、不抢端口。（2026-11-07 用户裁决）
10. **开发分支版本递增**：`multi-dev-next` 每次**功能新增或翻新**，三线 `gradle.properties` 的 `mod_version` 同步递增一个 `SNAPSHOT` 序号，保留平台后缀，并同步更新 `CHANGELOG.md` 与 `CHANGELOG_ZH.md`。**单纯 bug 修复、文档和协作规则调整沿用当前快照**（2026-12-19 统一采用 `docs/agent/AGENTS-codex.md` 口径）。StarEngine `next` 独立计数，库升版时同步当前开发范围内各线的依赖及 CI 固定引用。
11. **主线与开发线独立更新**：以所在分支的源码和版本为准。跨线移植、整树替换与发布分别按用户明确指定的范围执行。

## 三、按需文档索引

| 需要什么 | 去哪里 |
|---|---|
| 工程拓扑、各线基线、目录职责、常用命令 | `docs/agent/PROJECT-REFERENCE.md` |
| 开发仓接手与待核查项 | `docs/agent/PROJECT-REFERENCE.md`、`KNOWN-ISSUES.md` |
| Linux 测试台 | `docs/agent/AGENTS-dsh-linux.md`、`scripts/test/linux/README.md` |
| 现行领域规范正本与索引 | `docs/agent/AGENTS-full.md`（2026-12-19 结构化精简）；标题→行号总表 `docs/agent/AGENTS-TOC.md` |
| 2.0.0 更新素材 | `docs/2.0.0-draft.md`，正式发布前按最终版本复核 |
| 宿主分工与冲突记录流程 | `docs/agent/AGENT-SPLIT.md` |
| Codex Agent Review、本地产物和工具入口 | `docs/agent/AGENTS-codex.md` |
| Gemini 第二开发者与测试验证规则 | `docs/agent/AGENTS-gemini.md` |
| 立牌 / 物品的英文与日文命名（wiki 角色人名，禁机翻） | `docs/agent/AGENTS-full.md`〈立牌 / 物品英日命名规则〉（行号查 `docs/agent/AGENTS-TOC.md`）；权威表 `tools/sign_display_names.json`；门禁 `python -B tools/verify_sign_display_names.py` |
| DSH 委派 runbook | `docs/agent/delegation-runbook.md` |
| 规则库自身说明 | `docs/agent/README.md` |
| 测试台说明（Windows / Linux） | `scripts/test/win/README.md`、`scripts/test/linux/README.md` |
| 桌面控制 / 游戏内注入通道 | AutoJS（`autojs` 技能，`http://127.0.0.1:25585/mcp`，Windows 与 Linux 均随被测游戏启动）；Blockbench MCP（`http://127.0.0.1:3000/bb-mcp`）；桌面控制：Windows DSH 用 `mcp__wincu__windows_computer_use_*`，Codex 用 `computer-use:computer-use`，Linux 用 `computer-use-linux` / `screen-ocr` |

## 四、工具约定（图片 / 脚本）

- 图片处理一律用 ImageMagick 7：`C:/Program Files/ImageMagick-7.1.2-Q16-HDRI/magick.exe`（PATH 里有 `magick` 也可）；裁剪、拼图、缩放、格式转换都走它，不要改用 Python/PIL 或系统画图工具。
- **Shell 与 PowerShell 限制口径（2026-12-19 统一）**：默认通过 `PATH` 调用 Git Bash（`bash`）；复杂、多行、含双引号或 `$` 展开的命令先落盘成 `.sh` / `.py` 再执行。**严禁使用 Windows PowerShell 5.1（`powershell` / `powershell.exe`）**及在其顶层编写 cmdlet / 语法；仅当确有必要运行 PowerShell 脚本（如 `.ps1`）时，允许通过 `PATH` 调用 **`pwsh`（PowerShell 7+）**。MSYS 下引用 Windows 路径用 `/d/...`；需要原样传 `/PID` 这类参数时加 `MSYS_NO_PATHCONV=1`。
- 例：`magick in.png -crop 560x520+600+120 +repage out.png`；`magick montage a.png b.png -tile 2x2 -geometry +4+4 sheet.png`；`magick identify out.png`。

> 公共入口只放宿主分派、共同红线、索引与工具约定。宿主专用规则按分派读取，领域规格见 `docs/agent/AGENTS-full.md`。
