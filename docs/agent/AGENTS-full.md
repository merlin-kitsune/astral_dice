# Agent Instructions

> **子项目优先级与默认规则(必须遵守,2026-11-11 用户裁决重新划级)**:⛔ **原「四线同号」「P0 两线 / P1 三线」等旧口径已全部作废** —— 现行**两级优先模型**见下方「## 版本优先级与跨线移植纪律」:**P0 最高 = `forge-1.20.1` + `neoforge-1.21.1` + `neoforge-26.1.2`**（新功能、修复、平衡、文案一律**先落这三条线**,三线保持功能对等,无法对等的项按平台差异逐条登记,见 `docs/compat-1.20.1-forge.md`）;**P1 = `fabric-1.20.1` + `fabric-1.21.1`**（⛔ **只有 P0 新功能落盘无误且经过详尽测试后,由用户裁决才可向 P1 落盘,代理不得擅自决定**;各线规则边界见下方各自小节）;每次改动完成后由代理**自动本地提交**并**自动部署到整合包**(随 `gradlew build` 触发,**各线各自推往自己的测试实例**:`狐の航空学 Voxy Edition` / `1.20.1-Forge 模组测试` / `26.1.2-NeoForge 模组测试` / `1.20.1-Fabric 模组测试`),但**默认不执行 `git push`**。⛔ **发布投放红线（必须遵守,2026-10-25 用户裁决,优先级高于本条其余表述）**：**除非用户在当次任务里明确点名要求，否则默认只上传/发布 P0 三线（`neoforge-1.21.1` + `forge-1.20.1` + `neoforge-26.1.2`）的产物** —— 涵盖 CurseForge / Modrinth / GitHub Release 与 tag / 任何对外分发渠道；**P1 两线（`fabric-1.20.1` + `fabric-1.21.1`）的编译产物一律视为不可用** ⇒ 禁止上传、禁止建 Release/tag、禁止作为 P0 Release 的附件、禁止对外交付；需要 P1 发布时必须由用户逐次点名下达。 **2026-11-02 用户裁决（取代本条后半）**：各线 jar 允许放入同一个 GitHub Release（按版本号打 tag、全部正式版）；CF 侧 `fabric` 两线仍受 `--allow-p1` 显式放行闸门约束（保留为防误传互锁），上传时必须显式加该参数。**② tag 与 Release 命名红线（同批裁决,强制）**：GitHub Release 的 tag **只按 mod 版本**创建（例 `1.5.0`、`1.5.0-rc.1`、`1.5.0-pre.6`）—— **禁止**按游戏平台建 tag（`fabric-1.5.0-rc.1`、`neoforge-…` 一律禁止）、禁止 `v` 前缀、禁止 `+加载器` 后缀；**同一版本的多平台 jar 必须放进同一个 Release**（现为 P0 三线 `neoforge-1.21.1` + `forge-1.20.1` + `neoforge-26.1.2`，各自 jar 作同一 Release 的附件）；带 `-rc` / `-pre` / `-alpha` / `-beta` 的版本一律标 prerelease、不占 latest。**③ 发布时序红线（2026-11-02 用户裁决，强制）**：**未经详细测试（含实机冒烟）的版本一律不得作为发布版本**；**生产版本的发布动作必须是整条流程的最后一步** —— 固定顺序为「构建 → 本地详细测试 / 实机冒烟取证 → 审核项全过 → 才允许 push / tag / Release / CurseForge 上传」。在测试结论齐全之前执行的任何对外发布动作都算违规，发现即回滚或下架并记录。

## 发布流程硬规则（2026-11-02 用户裁决，强制）

- **没有详细测试就没有发布版本**：构建成功不等于可发布。任何版本在对外分发前必须完成本地详细测试与**实机冒烟**取证（进世界、mod 清单与版本号、版本门行、关键功能日志/截图），证据缺失即视为未测试。
- **发布动作必须是最后一步**：固定顺序 = 构建 → 本地详细测试 → 实机冒烟取证 → 审核项全过 → 才允许 push / tag / GitHub Release / CurseForge 上传。禁止「先上传再补测」「边测边发」。
- **覆盖全部渠道**：GitHub Release、CurseForge、任何对外分发点一视同仁；构建产物本地生成不算发布。
- **违规处置**：若发现已在测试结论齐全之前发布 ⇒ 立即下架/归档该件并登记在案，不得用「后续补测通过」掩盖已发生的越序发布。
- **发布前须取得用户许可（2026-11-02 补充）**：测试与实机取证完成后，先向用户汇报证据，**由用户明确点头后**才执行 push / tag / Release / CurseForge；用户未许可前不得对外发布，用户已撤回的发布件不得自行重新上传。
- **CF 站点显示名与 changelog 口径（2026-11-02）**：上传件的显示名一律 `Astral Dice <版本> (<加载器> <MC>)`（加载器写 `NeoForge`/`Forge`/`Fabric`）；小版本更新（补丁 / hotfix / 预发布）不在 CF 写 changelog，只有主线版本 `X.Y.0` 才附带。

项目基线:
- 主线子项目 `neoforge-1.21.1`:MC 1.21.1 / NeoForge 21.1.265 / Java 21 / ModDevGradle(`net.neoforged.moddev` 2.0.141)
- 移植子项目 `forge-1.20.1`:MC 1.20.1 / Forge 1.20.1-47.1.47 / Java 17 / ModDevGradle LegacyForge(`net.neoforged.moddev.legacyforge` 2.0.144)
- P0 线 `neoforge-26.1.2`:MC 26.1.2 / NeoForge 26.1.2.126 / Java 25 / ModDevGradle 2.0.147;由 1.21.1 源码整体迁移,差异见 `docs/compat-26.1.2-neoforge.md`。**2026-09-17 起已并入主线目录**(原独立 worktree `D:\MCProject\astral_dice_multiloader-26.1.2` / 分支 `multi-26.1.2-neoforge` 已合并进 `multi-1.20.1-1.21.1`,现行工作目录即主线根目录,五子项目同树)。
- P1 线 `fabric-1.20.1`:MC 1.20.1 / Fabric Loader 0.19.5 + Fabric API 0.92.12 / Java 17 / Fabric Loom(`fabric-loom`);由 `forge-1.20.1` 的 1.3.2-hotfix 源码整体移植(**加载器层整体替换**:Curios→Trinkets(+Accessories 软依赖) · Capability→Fabric API 附件 · Forge EventBus→自建 `LoaderBus`+Puzzles Lib/FAPI 回调/mixin · GLM→`LootTableEvents.MODIFY`),裁剪项与平台差异见 `porting/fabric-1.20.1/VERSION_PINS.md`、`KNOWN-ISSUES.md` §9。**2026-10-01 已并入主线目录**(原独立 worktree `D:\MCProject\astral_dice_multiloader_fabric` / 分支 `1.20.1-fabric` 已合并进 `multi-main` 并**已删除本地 worktree 与分支**（⚠️ **远端分支 `origin/1.20.1-fabric` 的删除需 push，尚未执行**，待用户放行；删除本地分支前已取证其 tip `a89487ac` 是 `multi-main` 的祖先、独有提交 0 个），各线同一工作树)。⚠️ **本线 dev 环境有一个必须先做的前置**：Loom 重映射第三方 mod 时会剥离产物的 `fabric.mod.json` 的 `jars` 声明 ⇒ 自带内嵌库的 mod（Puzzles Lib / Accessories / Patchouli / Cloth Config / KubeJS）在 dev 里**全部起不来**（`HARD_DEP_NO_CANDIDATE` / `NoClassDefFoundError`）。跑任何 fabric dev 运行前先执行 `python tools/loom_embedded_jars.py --apply`（把内嵌库按 id 去重投放到 `run/<side>/mods/`，靠 Loom 的 `fabric.remapClasspathFile` 运行时重映射生效）；**换 `-PtestTrinkets` / `-PtestAccessories` 后必须重跑**。详见 `KNOWN-ISSUES.md` §9 **KI-F23**。
- Base package/group: com.merlinkitsune.astral_dice;各子项目产物名均为 `astral_dice-<版本>.jar`,版本号自带加载器后缀(1.21.1 带 `+neoforge_1.21.1`,1.20.1 带 `+forge_1.20.1`,26.1.2 带 `+neoforge_26.1.2`,fabric 1.20.1 带 `+fabric_1.20.1`,下划线分隔)。

When extending this workspace:
- Prefer editing the existing Gradle configuration before creating new files.
- Keep Forge/NeoForge and Minecraft version properties synchronized in each subproject's gradle.properties and build.gradle.
- New external Java libraries should be added as Gradle Maven dependencies in the dependencies block and, if needed, a corresponding repository should be declared in the repositories block (in the affected subproject's build.gradle).
- 新增第三方**模组**依赖:只能经 **Curse Maven**(`curse.maven:`)或 **Modrinth Maven**(`maven.modrinth:`)获取,并纳入同一套闸门——完整口径见下方「## 模组依赖添加规则(统一口径,1.20.1 + 1.21.1)— 必须遵守」;本地 jar(`fileTree`/`files`)不得作为模组来源。
- Reuse the existing MDK-style structure instead of scaffolding a different mod layout.
- When new source/resources are added, keep the mod metadata generation task and resource declaration intact.

## 工作树与路径纪律（多 worktree 仓库）— 必须遵守

本仓存在**同级的多个 git worktree**，它们的磁盘路径与「会话工作目录」经常不一致，踩过一次真实事故（改动被写到另一个工作树），故固化两条硬规则：

1. **分支归属纪律（禁止镜像/回填）**：任务只属于哪个分支，就**只在那个工作树的磁盘路径**上处理，**禁止**把改动「镜像/回填/同步」到另一个工作树。
   - 当前两个常驻工作树：**主线** `D:\MCProject\astral_dice_multiloader`（分支 `multi-main`，含**各线**（P0 三线 + P1 两线），属**封包**状态）与 **2.0.0 开发线** `D:\MCProject\astral_dice_multiloader-next`（分支 `multi-dev-next`）。**fabric 的原独立工作树 `D:\MCProject\astral_dice_multiloader_fabric` 已于 2026-10-01 移除**（分支并入 `multi-main`，故本仓现只余上述两棵常驻树）。
   - dev 分支的任务（如目标选择器改造与其工具链改动）**只能**在 `-next` 工作树落地；主线的 `scripts/test/**` 等文件**必须保持封包版本**（改动若必须进主线，须由用户在主线工作树内单独裁决，不由 dev 任务顺带推送）。
   - 核验方式（收尾必做）：`git -C D:\MCProject\astral_dice_multiloader status --short --untracked-files=all` 除 `?? .agent-teams/**` 与 `models/` / `images/` / `sound/` 三处素材目录下的未跟踪 / 改动文件（2026-10-22 用户裁决：随时更新，见 `AGENTS-full.md` 第 50 条）外**必须无输出**；`git -C D:\MCProject\astral_dice_multiloader rev-parse --short HEAD` 必须仍是收尾前的封包提交。**所有 git 命令一律带 `-C <工作树绝对路径>`**，不要依赖 cwd。
2. **相对路径陷阱（必须用绝对路径）**：.NET / `System.IO` / 多数文件 API 的**相对路径按进程 cwd 解析**，而本会话的进程 cwd 往往是**主线工作树** —— 于是「写一个 `scripts/test/cases/xxx.json`」会静默落到**主线**（实测事故：一条 0 字节用例文件落在主线，事后删除复原）。
   - 规则：跨工作树的任务**写文件一律用绝对路径**（`D:\MCProject\astral_dice_multiloader-next\...`），或先 `Set-Location` 到目标工作树再操作；`git` 命令用 `-C` 显式指定工作树；脚本内的输出路径同理（相对路径只在「已知 cwd 就是目标工作树」时可用）。
   - 自查：改动后对**另一个**工作树跑一次 `git status --short`，确认没有意外文件。

## 二次验证规范（Independent Second-Pass Verification）— 必须遵守（2026-10-01 用户裁决）

> ⚠️ **2026-11-07 用户裁决（现行）：复核执行方 = 一次性独立 `subagent` + `review-agent` 技能（只读、缺陷优先、逐条附原始证据）；原 `dsh_code_review` 工具与 `@michengai/dsh-code-review` 插件**弃用**，不得再调用（2026-10-08～2026-11-06 的旧口径作废）** —— 本节的验收要求（独立证据、逐条对账、先取证后结论）继续有效；规则正本见〈子代理与测试环境硬规则〉第 4 条。

**任何非平凡改动，收尾前必须做一遍独立二次验证（2026-11-07 起复核执行方 = 一次性独立 `subagent` 携带 `review-agent` 技能，正本见〈子代理与测试环境硬规则〉第 4 条）。** 目的**不是**「再读一遍」，
而是用**独立证据**去证伪主会话的结论：主会话的自述（「我已核对」「守门全绿」「已落盘」「已全线对等」）
**不能作为验收依据** —— 它可能就是幻觉或遗漏，且**自证天然有偏**（复用自己的假设去检查自己的结论）。

### 触发面（命中任一即必须做）

- 任何**代码 / 资源改动**（新增、修复、重构、批量替换）提交前；
- 任何**发布动作**之后（打 tag、建 Release、上传 CurseForge、部署到整合包）；
- 任何**批量或跨线**改动（各线同改、跨工作树、批量改 lang / 手册 / 配方 / 资源）；
- 任何**结论型交付**（审计报告、「该缺陷不存在」、「两线已对等」、「已全部覆盖」）；
- 用户明确要求复核时。

### 怎么派（brief 必须自包含 —— 子代理看不到本会话）

> ⚠️ 2026-11-07 起：复核统一改用**一次性独立 `subagent` + `review-agent` 技能**（只读、缺陷优先）；brief 仍须一次性写全，本节的「brief 自包含 / 禁喂主会话结论 / 要原文证据」全部适用。**执行口径**：先 `skill({ name: "review-agent" })` 载入技能，再按该技能的分派格式写 brief（复核对象范围 + 背景 + 逐项判据 R1..Rn + 输出要求：判定 SUPPORTED / REFUTED / 部分成立 + 逐字证据 `文件:行号` + 未验证项 + 最小修法）；子代理自行取 git 状态与差异，报告直接回到本会话。⛔ `dsh_code_review` 与 `/review-status`、`/review-cancel` 一律停用（2026-11-07 弃用）。

- 🚫 **禁**把主会话的结论、改动清单、「我已经改好了」当**事实**喂给它 —— 那是诱导它附和，等于白做。
- ✅ **只给**：目标 / 涉及路径 / **期望的不变量** / **可独立执行的判据命令**（守门脚本、`grep -rn`、开包核验…）。
- ✅ **要求它**：① 先独立取证、后下结论；② 每条结论附**命令 + 原始输出片段**；③ **优先找反例**（差一处、漏一文件、范围跑错）；
  ④ 取不到证据就说 **「无法判定」**，禁止脑补；⑤ **空结论也要报告**（说明「查了什么」才没发现问题）。
- 只读任务与需跑命令 / 开 jar / 查远端的任务，**一律按 §B 的职业声明派 `subagent`**（DSH 无 `Explore` / `general-purpose` 类型；2026-10-22 起旧写法失效）。

### 验收标准（子代理输出必须满足；主会话逐条回应）

1. 结论逐条挂**原始证据**，不是转述；
2. 覆盖主会话**声称改过的每一处**（数量、路径、内容），并与主会话的自述**对账**（逐项核对差异）；
3. 明确列出 **不一致 / 无法判定 / 未覆盖** 三类项；
4. 主会话**必须逐条回应**：认同 ⇒ 立即修；不认同 ⇒ 给出**反证**。**不得静默忽略**；
5. 子代理的结论本身也**不是事实** ⇒ 它的证据必须能被主会话**复算**（命令可重跑、输出可比对）。

### 与既有守门的关系（两层都要，不得互相替代）

- **第一层 = 机器判据**：`scripts/verify/**`、`tools/audit_*.py`、`tools/check_lang_sync.py` 等守门脚本，可重复、可回归。
- **第二层 = 二次验证**：专治第一层覆盖不到的遗漏 —— **判据本身有漏**（实例：手册悬空键
  `guide.entry.special_effects.6` / `guide.entry.teru_sign.3` 长期**无任何门禁**，直到 2026-10-01 才补上
  `tools/audit_patchouli_keys.py`）、**守门跑错范围 / 跑错工作树**、**报告与实物不符**、**声称已改而实际未落盘**。
- ⇒ **守门全绿 ≠ 已验收**；只做二次验证而跳过守门同样不合格。

## 子代理与测试环境硬规则（2026-10-08 用户裁决）— 必须遵守

1. **一个 subagent 只派一个任务，任务完成即销毁**：禁止把同一 teammate 复用于第二个任务、禁止在其上累积长上下文；
   每条任务一律**新建**一个 subagent，交付验收后不再向它派活（用完即弃）。⇒ brief 必须一次写全（自包含）。
2. **测试与演示一律使用非亡灵生物**：游戏内实机测试、连拍演示、探针靶子**不得**用僵尸等亡灵生物（undead），
   一律改用**非亡灵**生物（如 minecraft:pillager、minecraft:cow）。原因：亡灵受治疗 / 伤害反转等特殊规则影响，
   会污染 FX / 伤害 / 音效类判据；历史脚本中以 zombie 为靶的写法一律视为待替换。
3. **测试流程结束后必须关闭测试用游戏实例**：收尾分两步 —— ① 执行 `bash scripts/test/win/mt.sh --version <线> --phase stop`（只打印 `MT_STOP: PENDING pid=…`，脚本不终止进程）；
   ② Agent 用 `ops_bash` 执行 `taskkill /F /PID <pid>` 终止这些 PID，再跑一次 `bash scripts/test/win/mt.sh --version <线> --phase stop` 复核：必须输出 `MT_STOP: OK — 未发现本 repo 的 Minecraft 客户端`（三端口无 LISTENING 且无匹配 `jps -lvm` 行）；2026-11-12 实测 `mt.sh` 不接受 `--verify`；报告贴该行原文 + `tasklist` / `jps -lvm` 的 `java` 数量（gradle 守护进程保留属正常）；禁止让客户端无人观察地驻留 ——
   它会持续占用 CPU / GPU、污染下一次冷启动前置状态，并让 enableShaders 之类的运行期状态被意外持久化。
   **收尾一律带 `--purge-saves`**（2026-10-08 用户裁决：每轮实机验证后清理旧存档）：标准收尾命令 = `bash scripts/test/win/mt.sh --version <线> --phase stop --purge-saves`，成功判据 = `MT_CLEANUP_SAVES: PURGED <n>` + `MT_CLEANUP_RESULT: OK`；`.mt_keep_alive` 存在时只提示、保留取证现场。收尾同时**删除本轮注入的临时探针**（`run/<子项目名>/kubejs/**` 的一次性测试脚本，以及源码侧 `scripts/test/resources/kubejs/**` 的临时探针），并在交付报告里贴 `git status --short -uall` 原文（2026-10-11 用户交接裁决）。

4. **二次验证（复核）一律用一次性独立 `subagent` + `review-agent` 技能（2026-11-07 用户裁决；`dsh_code_review` 弃用，不得再调用），不复用同一子代理**：每次复核 = **新 subagent、单任务、用完即弃**；
   派单前先 `skill({ name: "review-agent" })` 载入技能，再按其格式把「复核对象（提交或文件范围，写清绝对路径 / 提交号）+ 背景 + 逐项判据（R1..Rn）+ 输出要求（判定 SUPPORTED / REFUTED / 部分成立 + 逐字证据 文件:行号 + 未验证项 + 最小修法）」**一次性写全**进 brief（子代理看不到本会话，不得喂主会话结论）。⚠️ **区分两件事**：本条约束的是**复核（二次验证，执行方 = `review-agent` 子代理）**；**功能审查 / 功能验证**（静态取证、`:<线>:classes` 编译、`scripts/verify/**` 守门脚本、与需求逐字对账）按第 7 条**另派一个独立子代理**执行 —— 两者不得互相替代，同一个子代理不得既写码又复核。⛔ `dsh_code_review` / `@michengai/dsh-code-review` 已弃用。

5. **实机验证必须由用户在提示词中明确下达**（2026-10-08 用户裁决）：默认情况下 agent 只做**代码功能验证** —— 静态取证与逐字对账、`:<线>:classes` 编译、`review-agent` 子代理复核、`scripts/verify/**` 守门脚本、用例 JSON 与文档的一致性/行尾核对；**不得**自行启动 dev 客户端跑实机、连拍、探针或用例。用户明确要求实机时才执行，且收尾按第 3 条带 `--purge-saves`；未实机的欠账如实登记在交付报告里，等用户点名下指令再补。

6. **改动后旧实机证据一律作废，先停旧实例再测新构建（2026-10-11 用户交接裁决）**：任何代码 / 资源改动落地后，此前一切实机读数与截图立即失效，不得作为新构建的验收依据；测新构建前必须先 `bash scripts/test/win/mt.sh --version <线> --phase stop` 停掉旧实例（禁止在旧实例上叠加新构建 —— `run/<子项目名>/mods` 的 jar 会被旧进程持有且内容是旧代码）。
7. **开发操作流程（2026-10-12 用户裁决，取代 2026-10-11 版本；同日二次裁决修订②③⑤⑥⑧：所有代码编写一律通过向 Subagent 下达写代码命令完成，主 Agent 只负责规划 / 派活 / 验收 / 提交，不亲自编写任何代码；2026-11-07 修订④⑦⑨：复核执行方改为一次性独立 subagent + `review-agent` 技能，`dsh_code_review` 弃用）**：① 新功能先写**开发需求 / 设计计划**；② **P0 基准线 `neoforge-1.21.1` 的实现派子代理编写**（一次性、单任务、brief 自包含；主 Agent 不亲自写主线实现）；③ 子代理交付后由主 Agent 验收并按需自测（`:<线>:classes` 编译 / `scripts/verify/**` 守门脚本）；④ 完成后**派一次性独立 subagent 载 `review-agent` 技能复核**（brief 写全范围 + 判据，禁喂主会话结论）；⑤ 复核问题派新子代理修完后，**另派子代理做独立功能审查**（静态取证、编译、守门脚本、与需求逐字对账）；⑥ 主 Agent 逐条回应审查结论、缺陷**派新子代理修复**，**全部确认无误后**才派子代理做 `forge-1.20.1` 移植（按 `docs/compat-1.20.1-forge.md` 差异映射）；⑦ 移植线再走一次 `review-agent` 子代理复核 + **另派一个独立子代理**做功能审查；⑧ 子代理模型**固定且只能用** `deepseek-official/deepseek-flash`（= DeepSeek-V4.1-Flash；2026-10-22 用户裁决：不得改派更强 / 其它 provider 的 model），仍受第 1 条「一个子代理一个任务、用完即弃」约束；复核 / 审查发现的问题交**新**子代理改进，**连续 3 次仍改不到位 ⇒ 报用户拍板**。⑨ **复核分级（2026-10-13 用户裁决，2026-11-07 换执行方）**：a) **非代码改动**（文档 / 规则 / 版本号 / CHANGELOG / 配置注释等）只做 `review-agent` 子代理复核，免子代理功能复验；b) **小规模代码修正**（口径 / 字符串 / 数值 / 显示内容等简单修改）只做 `review-agent` 子代理复核，除非用户另行下达指令，不执行子代理功能复验；c) **新功能请求**：`review-agent` 复核后由主 Agent 按改动规模自判功能复验范围（全量 / 部分 / 不做），判断依据如实写进交付报告；d) **大型功能变更或新增**执行**全量**功能复核；e) **实机测试仍须用户明确许可**——无法仅靠功能复核确认的结果，必须向用户说明情况并请求其下达实机测试。**代码与二进制都无法确认是否符合需求时，必须询问用户是否实机测试**（用户明确下达才做，流程见第 5 条，收尾按第 3 条）；必须用户决策的问题或难以实现的功能**交用户拍板**，不得擅自取舍。
8. **派子代理一律屏蔽人格注入（2026-10-22 用户裁决）**：所有 `subagent` / `subagent_fork` / `spawn_teammate` 的 brief 里，除职业声明外**必须原文加一句**「**不要使用任何人设 / 角色扮演 / 语气修饰 / 昵称自称，按你的职业身份以中性技术口吻输出**」；**审查 / 取证 / 复核类任务必须用全新上下文的 `subagent`**（`subagent_fork` 会连同带人设的对话一起继承；复核按第 4 条用 `review-agent` 子代理，同样不得 `subagent_fork`）。子代理回报里出现人格化表达（自称、卖萌、情绪表演）即视为**交付不合规**，主 Agent 应要求重发中性版结论；理由：人设会稀释证据密度，与「只给证据、不给情绪结论」的复核口径直接冲突。本条第 ① 句同样适用于 `spawn_teammate` 的初始 prompt 与后续 `send_message` 改需求。
9. **单文件单写者 + 实机测试互斥（2026-11-07 用户裁决，强制）**：① **一个文件同一时刻只能有一个写者** —— 主 Agent、`subagent`、`spawn_teammate` 成员**不得并发修改同一文件**；并行时按**互斥写作用域**切分（teammate 的 `write_scopes` 必须互不重叠并在共享任务板登记），一旦发现作用域重叠 ⇒ **立即停手**，由 Lead 重新切分后再继续，禁止「谁先写完谁算」的覆盖式并发。② **实机测试同一时刻只允许一条线** —— 测试台端口 `25585`（AutoJS）/ `25565`（游戏）/ `25575`（fabric RCON）与 `run/<子项目名>` 进程互斥；若发现**已有其他实机测试在进行**（他人的游戏实例、正在跑的 launch / cases 阶段、端口被占、`run/<子项目名>` 有活跃进程），**必须搁置**本轮实机测试并**立即告知用户**（写清占用方与判据），**不得**等待、不得排期、不得轮询重试、不得杀别人的实例抢端口。
10. **实机存档一律超平坦（2026-11-02 用户裁决；2026-11-26 强制闸门）**：任何实机测试世界必须是超平坦（`level-type=flat` / `generator=minecraft:flat`）；client 侧 launch（含 `launch.sh`）在起进程前自动跑 `mt.sh --phase world --verify`，非超平坦一律 `MT_WORLD: BLOCKED` + 退出码 11，不得绕过；世界生成只走 `python scripts/test/mt_env.py world --version <线>`（内部写 `level-type=flat`、创造、allow-cheats、`keepInventory`）或 `mt.sh --version <线> --phase world`，生成完必须先停生成服务端（否则 25565 被占，launch 报同一线客户端已在运行）再 launch。

## 命令执行规范（Shell）— 必须遵守（2026-09-19 裁决；2026-11-04 用户裁决整体改写）

**本项目只允许通过 `ops_bash` 调用工具：一切命令在 `run_code` 里用 `tools.ops_bash(...)` 执行。旧的原生 shell 脚本口径已整体作废（原文已删除，勿再引用、勿新增）。**

- **背景（实测）**：本代理的命令通道是 `run_code` → `tools.ops_bash(...)`；Windows 宿主的 bash 由 **MSYS2 / git bash** 提供，原生 Linux 宿主用系统 bash。旧口径「一律使用平台原生 shell 执行脚本」是 2026-09-19 的临时裁决，现已废止。
- **规则**：
  1. 命令一律写成 **bash 形态**：`./gradlew :<线>:<task>`、`bash scripts/test/win/mt.sh …`、`python tools/xxx.py`、`git -C <工作树> …`；路径用 POSIX 形态（`/d/MCProject/...`），不要写 `D:` 反斜杠路径。
  2. 多行 / 含引号 / 含 `$` 的命令**先落盘成脚本再跑**：`bash temp/xxx.sh`、`python temp/xxx.py`（脚本放 `temp/`，见「工作树与路径纪律」）；`ops_bash` 会拒掉不可解析的内联串（`analysis.strict-unparseable`）。
  3. 本仓既有独立原生 shell 脚本 **一律作废**：不执行、不新增、不据此改写文档；退役登记见 `docs/features/` 下的历史登记文件，文档里残留的旧脚本引用只作历史溯源。
  4. 测试台唯一入口 = `bash scripts/test/win/mt.sh --version <线> --phase <env|build|world|launch|cases|report|stop>`（Linux：`bash scripts/test/linux/{env,launch,stop}.sh`）；守门脚本 = `python tools/*.py` / `bash scripts/verify/*.sh`。
  5. **双击启动件只作启动**：`gradlew.bat` / `run/Start-<线>.bat` 是用户手工双击的既有文件，不纳入命令执行口径；命令行启动一律 `./gradlew :<线>:runClient`（`.bat` 的空参守卫规则仍只针对这两个文件）。
  6. 命令失败先看**第一条因果错误**（`BUILD FAILED` 之前的 `Caused by:` / `error:` 行），不要拿最后一次运行的尾部输出当结论。
  7. **解释器只走 PATH，不写绝对路径**：命令里的 `bash` / `python` 一律写**裸名**，交给 `ops_bash` 自行解析 —— Windows 宿主解析到 PATH 上的 MSYS2 / git-bash，python 解析到 PATH 上的 **3.12.16**；原生 Linux 宿主解析到系统 bash / python3。⛔ **禁止**写 `C:/msys64/usr/bin/bash`、`C:/Python3xx/python.exe`、`~/.dsh/dsh-runtimes/**/python.exe` 这类绝对解释器路径：`ops_bash` 无法指定解释器，写成绝对路径只会让同一条命令在不同会话 / 不同机器上落到不同运行时（2026-11-07 用户裁决）。
  8. **python 只依赖标准库**：解释器固定为 PATH 上的 3.12.16 ⇒ 脚本**不得依赖只有别处解释器才装的第三方库**（例：`PIL` 不在系统 python 里）。需要能力时优先标准库实现；确需第三方库先 `python -c "import X"` 实探，缺失即改实现，**不得**为此改指别的解释器。
  9. **进程 / 窗口 / 桌面分流**：窗口 / 桌面用 `mcp__wincu__windows_computer_use_*`（`list_windows` / `snapshot` / `click` / `type_text` / `keypress` / `scroll` / `wait` …）；进程用 `ops_bash` 的 `tasklist` / `jps -lvm` / `taskkill`（当前没有进程 MCP）；游戏内读写走 AutoJS HTTP（`http://127.0.0.1:25585/mcp`），不是 `autojs` MCP。三者边界见〈⚙️ 环境与工具链口径〉第 10 条。
- **自查**：命令里出现旧的原生 shell 调用或旧脚本名 ⇒ 立即改成 bash / python 等价物；命令里出现强杀 / 猜测 PID 去处理游戏进程 ⇒ 改用 `ops_bash` 的 `taskkill /F /PID`（Agent 执行终止，脚本只交棒 PID）；游戏内读写仍走 AutoJS HTTP（`eval_js`）；`ops_bash` 返回 `exit 2` 多为测试台门禁拦下（缺 `--version` / 缺 `--phase` / `cases` 缺 `--case`），按脚本 usage 补参数重跑。

## Git 代理规范（Git Proxy）— 必须遵守

访问远程 Git 仓库（fetch/pull/push/clone 等任何网络操作）**必须经本地代理服务器**：

- 代理地址：`http://127.0.0.1:7897`（HTTP/HTTPS 均使用该地址）。
- 仓库级配置（已在仓库内执行）：
  ```bash
  git config http.proxy http://127.0.0.1:7897
  git config https.proxy http://127.0.0.1:7897
  ```
- 若远程操作因代理失败，先检查代理进程（如 Clash/`127.0.0.1:7897` 端口）是否在运行，再排查网络；不要绕过代理直连 GitHub。
- **默认不执行 `git push`**(见「编译产物上传规则」第 6 条);每次更新由代理自动完成本地提交,推送仅在用户明确要求时执行,且须经上述代理。

## StarEngine / AstralDiceApi 强制 API 规范（2026-11-15 用户裁决）— 必须遵守

本节统一「主模组 ↔ StarEngine ↔ 附属模组 / KubeJS」的内容注册与查询入口。**新代码、新附属、新脚本一律按本节；旧文档里的 `starengine_lib` 命名与直接写 StarEngine 注册表的写法视为历史，不得复制。**

### 1. 唯一公开入口
- 对外公开门面只有 `com.merlinkitsune.astral_dice.api.AstralDiceApi`（`common/src/main/java/com/merlinkitsune/astral_dice/api/AstralDiceApi.java`）。
- 附属模组、KubeJS、数据包脚本、新功能代码**只能**调用 `AstralDiceApi` 的静态方法；**禁止**直接调用 StarEngine 的 `Signs` / `Chips` / `DiceTiers` / `WalletRegistry` / `DamageHooks` 注册方法，也**禁止**直接调用主模组 `CombatStatHooks` 的 `register` / `install` / `clear`，或自行 `new SignDescriptor(...)` / `new ChipDescriptor(...)` 后塞进注册表。
- StarEngine 的 `SignDescriptor` / `ChipDescriptor` / `ChipSchool` / `ChipCategory` / `HookHandle` / `DamagePhase` / `EntityWallet` / `DamageHook`，以及主模组 `api.combat` 的 `DamageCategory` / `DamageCategoryResolver` / `CombatStat` / `CombatStatStage` / `CombatStatHook` / `CombatStatHandle` 等**类型**可以作为参数 / 返回类型使用；允许使用类型不等于允许绕过门面注册。
- 主模组内部实现层（`DiceTierRegistry`、`DamageBridge`）继续直接对接 StarEngine 是允许的；它们是 `AstralDiceApi` 的实现细节，**不是第二个公开入口**，不得在附属 / KubeJS / 新功能里直接调用。

### 2. 内容注册与查询矩阵

查询入口读 **StarEngine 快照**，不是主模组 `DiceTierRegistry`；快照返回后不受后续注册影响。

| 需求 | 方法 | 行为 / 约束 |
|---|---|---|
| 注册可玩骰子 | `registerDiceTier(String id, Supplier<Item> item, int cardSlots, IntUnaryOperator chipSlots)` | 同时写 `DiceTierRegistry` 与 StarEngine `DiceTiers`；返回 `DiceTier`；**只有这个重载**能让 `DiceCurioItem` 与星愿铁砧认得该骰子。 |
| 只注册库侧骰子描述符 | `registerDiceTier(String id, int cardSlots, IntUnaryOperator chipSlots)` | 只写 `DiceTiers`；供纯 StarEngine 消费方使用，**不会**生成可玩骰子，主模组不做物品匹配。 |
| 查询骰子 | `diceTier(String id)` / `diceTiers()` / `diceTierIds()` | 读 StarEngine `DiceTiers`；未注册返回 `null` / 空列表。只注册库侧描述符的 id 也会出现在这里，**不能**据此判断主模组有可玩物品。 |
| 注册立牌 | `registerSign(String id, String school, int activeCooldownTicks)` | 写 StarEngine `Signs`，返回 `SignDescriptor`；`school` 目前用字符串键（内置统一 `generic`）。 |
| 查询立牌 | `sign(String id)` / `signs()` / `signIds()` | 读 `Signs`；未注册返回 `null` / 空列表；`signs()` 与 `signIds()` 是快照。 |
| 注册筹码 | `registerChip(String id, ChipSchool school, ChipCategory category, int price, int weight)` | 写 StarEngine `Chips`，返回 `ChipDescriptor`；`price` / `weight` 是描述符元数据，不替代商店动态定价。 |
| 查询筹码 | `chip(String id)` / `chips()` / `chipIds()` | 读 `Chips`；未注册返回 `null` / 空列表；`chips()` 与 `chipIds()` 是快照。 |
| 查询冻结状态 | `isContentFrozen()` | `DiceTierRegistry` / `DiceTiers` / `Signs` / `Chips` 四者全部冻结才返回 `true`。 |
| 冻结内容 | `freezeContent()` | 冻结上述四个注册表；可重复调用；只由主模组在服务器启动后调用。 |
| 平台 | `platform()` | 返回当前加载器平台实现；不要用它绕过内容门面。 |

### 3. 钱包矩阵

钱包是**服务端权威状态**：Java 侧由钱包实现决定；KubeJS 只在 server scripts 暴露这些入口。

| 需求 | 方法 | 行为 / 约束 |
|---|---|---|
| 注册钱包 | `registerWallet(String id, Predicate<LivingEntity> matches, EntityWallet wallet)` | 写 StarEngine `WalletRegistry`；同 id 替换并保留原顺序；`matches` 判定实体是否使用该钱包。玩家始终解析到 `PlayerWallet`，无需注册。 |
| 查询可用 | `walletAvailable(LivingEntity entity)` | 无钱包或实体为 `null` 返回 `false`。 |
| 查询余额 | `walletBalance(LivingEntity entity)` / `walletHasBalance(LivingEntity entity, long amount)` | 无钱包时余额 `0`、可用性 `false`；`walletHasBalance` 在 `amount < 0` 时返回 `false`，`amount == 0` 合法。 |
| 存入 / 取出 | `walletDeposit(LivingEntity entity, long amount)` / `walletWithdraw(LivingEntity entity, long amount)` | 金额必须为正；`amount <= 0`、无钱包或钱包拒绝均返回 `false`。 |
| 转账 | `walletTransfer(LivingEntity from, LivingEntity to, long amount)` | `from == to`、金额非正、任一方无钱包返回 `false`；先取出再存入，存入失败时尽力退回；退回也失败只记录日志并返回 `false`（库侧没有原子转账原语）。 |

### 4. 伤害链与战斗属性矩阵

伤害链复用 StarEngine `DamageHooks`，属性链使用主模组 `CombatStatHooks`。分类器与属性支持**只在 NeoForge 1.21.1 + Forge 1.20.1 安装**；其余三线可以编译，但分类查询与两类钩子注册会抛 `IllegalStateException`，避免注册出永不触发的钩子。

| 需求 | 方法 | 行为 / 约束 |
|---|---|---|
| 安装伤害分类器 | `installDamageCategoryResolver(DamageCategoryResolver resolver)` | 只由主模组在两线 `onCommonSetup` 调用；附属 / KubeJS 不得调用。 |
| 查询分类支持 | `isDamageCategorySupported()` | 当前线是否已安装分类器。 |
| 查询伤害大类 | `damageCategory(DamageSource source)` | 返回 `DICE_MELEE` / `RANGED` / `MAGIC` / `GUN` / `SKILL` / `OTHER`；`null` 返回 `OTHER`；未安装分类器抛 `IllegalStateException`。 |
| 注册分类伤害钩子 | `registerDamageHook(DamageCategory category, DamagePhase phase, int priority, DamageHook hook)` | 包装 StarEngine `DamageHooks`；类别不匹配返回 `EventResult.PASS`，不打断同阶段其它钩子；未安装分类器时立即抛异常；返回 `HookHandle`。 |
| 注册全量伤害钩子 | `registerDamageHook(DamagePhase phase, int priority, DamageHook hook)` | 旧入口，不分类，所有伤害都会命中；返回 `HookHandle`。需要类别隔离时用上面的重载。 |
| 安装属性支持 | `installCombatStatSupport()` | 只由主模组在两线 `onCommonSetup` 调用；可重复调用。 |
| 查询属性支持 | `isCombatStatSupported()` | 当前线是否已接线。 |
| 注册属性钩子 | `registerCombatStatHook(CombatStat stat, CombatStatStage stage, int priority, CombatStatHook hook)` | 返回 `CombatStatHandle`；未接线抛 `IllegalStateException`；按属性 × 阶段分组，优先级从大到小链式执行。 |

- **伤害阶段**：`INCOMING`（护甲前，可取消 / 改原始值）、`AFTER_ARMOR`（护甲后）、`POST`（通知；改 `amount` 不影响已落地伤害）、`DEATH`（可取消死亡）。同一阶段内优先级越大越先执行，同优先级按注册顺序；首个非 `PASS` 结果短路：`DENY` / `INTERRUPT` 取消本次伤害，`ALLOW` 显式放行并结束本阶段链。
- **分类优先级**：`SKILL` -> `GUN` -> `MAGIC` -> `RANGED` -> `DICE_MELEE` -> `OTHER`。`GUN` 复用 `SpellDamageRegistry` 的枪械证据表，不受 `GameplayConstants.ALLOW_FIREARM_DAMAGE` 影响（该配置只影响法术白名单）；`RANGED` 只收 `AbstractArrow` / `ThrowableProjectile` 一类弹射物；`DICE_MELEE` 是直接实体近战的兜底。
- **属性阶段**：`BASE` 替换初始值；`ADDITIVE` 写 `value + n`；`MULTIPLICATIVE` 写 `value * m`；`FINAL` 做最终修正。阶段本身只决定执行顺序，**不强制运算**——钩子必须自己返回新数值。攻击侧 `BASE` 在基础攻击力之后、内置 `AttackPowerModifier` 之前；`ADDITIVE` / `MULTIPLICATIVE` 在内置循环之后；`FINAL` 在 `DiceBattleResolver.resolve` 之前。防御侧 `BASE` 在 `CombatFormula` 之后、加 `defenseBaseDice + defenseCardSum` 之前；其余三阶段在 padman bypass 之后、`resolve` 之前。
- **属性作用域**：ATTACK / DEFENSE 钩子只挂在**骰战（近战）**结算里。远程 / 魔法 / 枪弹 / 技能不经过 `DiceCombatEvents`，属性钩子不会影响它们；这些类型请用伤害链钩子（`INCOMING` / `AFTER_ARMOR`）。
- **显示路径**：`CombatStatContext.display == true` 时属性钩子不执行；HUD / tooltip 的预览数值不包含脚本加成。异常会被隔离并记录，不中断本次结算。

### 5. 生命周期与冻结
- **注册窗口**：模组构造 / 共通初始化（`onCommonSetup` / `FMLCommonSetupEvent.enqueueWork`）到服务器启动完成前。主模组内置内容在五线 `onCommonSetup` 里调用 `BuiltinContent.register()`；KubeJS server scripts 在服务器启动前执行，仍可注册。
- **冻结点**：NeoForge 1.21.1 在 `neoforge-1.21.1/src/main/java/com/merlinkitsune/astral_dice/AstralDiceMod.java:225`、Forge 1.20.1 在 `forge-1.20.1/src/main/java/com/merlinkitsune/astral_dice/AstralDiceMod.java:234` 的 `ServerStartedEvent` 回调里调用 `AstralDiceApi.freezeContent()`（Fabric 线为 `SERVER_STARTED`）。冻结后 `Signs` / `Chips` / `DiceTiers` / `DiceTierRegistry` 的写入抛 `IllegalStateException`（消息含 `is frozen`）。
- **禁止提前冻结**：附属模组、KubeJS 脚本、数据包脚本不得调用 `freezeContent()`；提前冻结会让主模组和后续脚本的注册全部失败。KubeJS 附属 0.0.1 已移除脚本可见的 `freezeContent`，只保留 `isContentFrozen` 查询。
- **`/reload` 不能新增内容**：内容注册表不是数据包重载目标；冻结后要新增内容只能改注册代码并重启服务器。查询不受冻结影响；伤害 / 属性钩子不是内容注册表，脚本重载时可以注销并重注册。

### 6. 骰子的双写语义
- 需要主模组真正认得的骰子，必须用带 `Supplier<Item>` 的 `registerDiceTier` 重载；不带 `Supplier` 的重载只给 StarEngine 消费者用，`DiceCurioItem`、筹码栏 / 卡牌栏、星愿铁砧升星都不认。
- `DiceTierRegistry` 是主模组实现层，不是附属 API；附属 / KubeJS / 新功能不得直接调用 `DiceTierRegistry.register(...)` 或 `DiceTierRegistry.freeze()`。
- **查询不等于可玩**：`diceTiers()` / `diceTierIds()` 读 StarEngine，会包含只注册库侧描述符的 id；判断主模组是否有可玩物品，要看 `DiceTierRegistry` 的物品匹配或各线 `ModItems`。

### 7. 内置内容连接
- 主模组内置 **36 个立牌、70 个筹码、13 个骰面阶级**。`BuiltinContent.register()` 在五线共通初始化里通过 `AstralDiceApi.registerSign` / `registerChip` 写入 StarEngine；`blank_sign` / `blank_chip` 是合成材料，不注册。
- 代码事实源：立牌清单是 `common/src/main/java/com/merlinkitsune/astral_dice/content/BuiltinContent.java` 的 `SIGNS`（36）；筹码清单是同类 `CHIPS`（70）。数据事实源：筹码的 `school` / `category` / `tier` 在 `common/src/main/resources/data/astral_dice/astral_dice/shop/offers.json` 的 `chips`（70；`cards` 是 23 张卡牌，不是筹码）。
- **描述符 ≠ 物品注册项**：StarEngine 描述符只提供内容元数据；物品仍在各线 `ModItems` 注册。新增 / 删除内置立牌或筹码时，必须同时同步 `ModItems`、`BuiltinContent`、`offers.json`（筹码）并跑五线构建。
- `BuiltinContent` 是主模组内部实现，不是附属 API；附属模组不要 import 或调用它。

### 8. 命名、依赖与 KubeJS 附属契约
- 当前库名 **StarEngine**；`starengine_lib` / `starengine_lib_next` / `starengine_lib_fabric` / `starengine_lib_version` / `com.merlinkitsune.starengine_lib` 都是历史名。新代码、新文档、新依赖只写 `StarEngine` / `com.merlinkitsune.starengine`；依赖坐标与版本属性以各线 `gradle.properties` 实读为准。
- 旧文档中的历史条目可以保留，但不得据此新建目录、包名、Gradle 属性或 import；发现新改动引入旧名即拒。
- **KubeJS 附属**：独立仓 `D:\MCProject\astral_dice_kubejs`，发布版 **0.0.1，不带任何后缀**；只支持 NeoForge 1.21.1 + Forge 1.20.1，产物 `astral_dice_kubejs-0.0.1.jar`；元数据要求主模组 `[26.4-SNAPSHOT.76,)`。共享 binding 在附属仓 `common/src/main/java/com/merlinkitsune/astraldice/kubejs`，通过反射调用 `AstralDiceApi`，**不编译依赖**主模组或 StarEngine。
- **KubeJS 脚本面**：只在 server scripts 暴露；注册入口有 `registerSign` / `registerChip` / `registerDiceTier` / `registerDamageHook(category, phase, [priority], fn)` / `registerCombatStatHook(stat, stage, [priority], fn)`；查询与钱包入口以附属仓 README 为准。物品 id 必须在注册表存在，未知 id 由脚本侧拒绝；枚举大小写不敏感。脚本重载时由 `beforeScriptsLoaded`（KubeJS 7）/ `onServerReload`（KubeJS 6）清空旧钩子，脚本重新注册。
- **版本联动**：主模组新增 / 修改 `AstralDiceApi` 公开方法时，按仓库版本纪律 bump 主模组版本，并同步附属仓 metadata 的主模组下界与 README / CHANGELOG；不得只改主模组而让附属仓声明过宽的旧区间。
- **KubeJS 附属现况（2026-11-22 实读更正，覆盖上一段旧数）**：附属仓当前 `mod_version=0.0.2`、产物 `astral_dice_kubejs-0.0.2.jar`（两线 2026-11-16 20:07 建成），元数据下界已改为主模组 `[1.6.0-pre.1,)`；1.6.0-pre.2 起 `AstralDiceApi` 已迁到 `com.merlinkitsune.starengine.api.astral`，附属仓 `AstralDiceBinding.java:44-48` 仍反射旧 `com.merlinkitsune.astral_dice.api`，未重定向前在 pre.2 运行时不可用。两仓解耦关系 = 反射 + 元数据 + 探针，无 submodule / composite build。

### 9. 验证门
- **代码审查**：在 `common/src/main/java` 与五线 `src/main/java` 检索 `Signs.register|Chips.register|DiceTiers.register|WalletRegistry.register|DamageHooks.register|CombatStatHooks.register|new SignDescriptor|new ChipDescriptor`；命中只允许在 `AstralDiceApi.java` / `DiceTierRegistry.java` / `CombatStatHooks.java` 等主模组实现层，附属 / KubeJS / 新功能命中即拒。
- **附属审查**：KubeJS 共享 binding 不得新增对 `com.merlinkitsune.astral_dice` 或 `com.merlinkitsune.starengine` 的编译期 import；这些类名只能出现在反射字符串里。新增 JS API 时同步附属仓 README / CHANGELOG。
- **命名审查**：代码 / Gradle / 新文档不得新增 `starengine_lib`；历史文档命中不删，但新改动不得复制。
- **构建门**：主模组五线 build 通过；改 KubeJS 附属时另跑附属仓两线 build（NeoForge 1.21.1 + Forge 1.20.1），并确认两枚产物都含 `logo.png` 与共享 binding 类。
- **实机门**：改主模组内容 / 伤害 / 属性 API 时，至少跑 NeoForge 1.21.1 探针，确认 `version=0.0.1;platform=kubejs;addonId=astral_dice_kubejs;available=true;signs=36;chips=70;diceTiers=13;frozen=true;categorySupported=true;statSupported=true`；改 KubeJS 附属或钩子脚本时，NeoForge 1.21.1 与 Forge 1.20.1 各跑一次，并检查钩子注册 / 注销、分类过滤、钱包读取。字段名是 `frozen`，不是 `frozenSign` / `frozenChip`。新增 / 删除内容时同步更新期望值并记录日志路径。
- 如果只改文档 / 规则且未改产品代码，不触发版本 bump 与实机回归。

## 第三方联动取源与反射纪律（Third-Party Integration Sourcing）— 必须遵守（2026-10-01 用户裁决）

**针对其它模组的联动 / 调用，禁止凭记忆猜 API。** 取源与实现一律以**实物**为准。用户裁决（2026-10-01）三条：
①「反射可用，但**签名必须来自实物**」；②「用户提供的 jar **只作取证、不进 `build.gradle`**」；
③「**先问用户要 jar / 源码**；用户给不了再自行核验」。

### 1. 取源顺序（第一步永远是问用户）

1. 🚩 **先向用户索取该模组的 jar 或源代码**（原话：「必须请求用户提供该模组 Jar 或模组源代码，根据其对应接口针对性开发」）。
   ⇒ **未拿到实物之前，不要开始写联动代码**，也不要先写「占位反射」再等实物。
2. 用户**无法提供 / 表示不必**时，才退回下方《第三方模组源码核验规则》（自行去官方 GitHub 按 tag / commit 取源码）。
3. 🚫 **不得**凭记忆、凭旧版本 jar、凭「别的模组长得很像」、凭 Gradle 缓存产物下结论。

### 2. 反射的定位（**可用**，但签名必须来自实物）

反射**仍是**第三方可选依赖的默认隔离手段（对方未安装时不得 `NoClassDefFoundError`、不得崩服）——
**「允许反射」不等于「允许猜」**：

- ✅ 允许：`Class.forName` 惰性解析 + **失败即永久关闭该后端** + 退回安全默认口径（既有纪律不变）。
- 🚫 **禁止**任何反射目标（类名 / 方法名 / 字段名 / **参数与返回类型** / **static 还是实例方法** / 内部类名 / 包路径）
  **来自记忆或推测** —— 必须逐条来自实物取证：jar → `javap -p -c`；源码 → 直接读并记下 `文件:行号`。
- 🚫 **禁止**「先写个 try/catch 全包住的猜测式反射，跑不通再说」—— 那是把不确定性藏进静默降级里，出问题时表现为「功能不生效」而非报错。
- 🚫 **禁止**把「反编译大概看懂了」当作源码级结论：`javap` 只用于确认**签名与常量**，**不用于推断逻辑**。
- ⚠️ **高频易错点（本仓真出过事故）**：**重载形态**（`getTeamForPlayer(Player)` vs `getTeamForPlayer(ServerPlayer)` / `getTeamForPlayerID(UUID)`）、
  **包路径**（`dev.darkhax.opac.*` vs 真实 `xaero.pac.*`）、**static vs 实例**（同一功能两版形态不同）、**内部类名**（`SoulCrystal$Events`）。
  这类错误**不报错**：库侧 FTB / OPAC 反射写错签名 ⇒ FTB 玩家被判「未加入任何队伍」 ⇒ 落进「无队伍 ⇒ 全服皆友方」的兜底，
  **友方效果（大碗炖肉 / 银行卡「用不完」/ 奢华大餐 / 挚友守护 / 挚友祝福）实际扩散到了全服**。

### 3. 用户提供的 jar：**只作取证，不进 `build.gradle`**

- 本地 jar 仅用于 `javap` / 反编译**取接口与签名**。
- **构建依赖仍必须**走 Curse Maven / Modrinth Maven 坐标 —— `## 模组依赖添加规则` **不因此放宽**（仍禁止 `fileTree`/`files` 作为**模组**来源）。
- 若对方**没有可用的 Maven 坐标**、却又需要编译期依赖 ⇒ **停下来问用户**，不要自行把本地 jar 塞进构建。

### 4. 落地后**必须**用实物复核（硬要求）

1. **逐条对账**：把实现里**每一个**反射目标与第 1 步取到的实物逐条比对（建议列成表：代码里的目标 | 实物证据 | 是否一致）。
2. **开产物核验**：`javap` / 开 jar 确认产物中的常量与类引用符合预期。
3. **留痕**：交付说明里写明每个反射目标的**取证来源**（哪个 jar / 哪个 commit 的源码 / 哪一行），供他人独立复算。
4. 该复核同时是《二次验证规范》的**必查项**（触发面：跨模组联动）。

## 第三方模组源码核验规则（必须遵守）

核验任何**第三方模组**（Curios / KubeJS / Sodium / Iris / ModernFix / Patchouli 等）的**行为**时，必须以**该模组自己的 GitHub 源码**为准。⚠️ **取源顺序**：先按上方《第三方联动取源与反射纪律》**向用户索取 jar / 源码**；用户无法提供时才走本流程（**自行**前往其官方 GitHub 页面查找）。两条路径共同的红线：**不得凭记忆、不得凭缓存产物、不得凭「反编译看懂了」下结论**（`javap` 只确认**签名与常量**，不推断逻辑）：

1. **取源**：先在该模组的 GitHub 仓库按版本定位 tag / commit（版本号取自本仓 `gradle.properties`、或目标 jar 内 `META-INF/mods.toml` / `neoforge.mods.toml` / `MANIFEST.MF`），再经上方 Git 代理克隆到**本模组仓库之外**，例如：
   `git -c http.proxy=http://127.0.0.1:7897 -c https.proxy=http://127.0.0.1:7897 clone https://github.com/TheIllusiveC4/Curios D:\MCProject\temp_curios\v9`
   克隆目录**不得**放进模组仓库（避免污染/误提交），也**不得** `git push`。
2. **不得替代**：Gradle 缓存里的编译产物（`javap` 反汇编）、**旧版本或其它 MC 版本的源码副本**都不能代替目标版本的源码。`javap` 只可用于确认方法签名/常量，**不得**据此推断逻辑。
3. **取不到就说取不到**：仓库不可达或没有对应 tag 时，取最近 tag 并**显式写出偏差**，把「未能验证」的部分标出来，不得用推测填空。
4. **结论形式**：每条结论附 `文件:行号 + 原文片段`，并写明**精确版本号**（如 `Curios 5.14.1+1.20.1` / `9.5.1+1.21.1`），使他人可独立复算。
5. **现有克隆（只读，可直接复用）**：`D:\MCProject\temp_curios\v5` = Curios **1.20.1 线**（`origin/1.20.x` @ `a91da6ba`，提交主题 `5.14.1`，`gradle.properties: version_mc=1.20.1`）；`D:\MCProject\temp_curios\v9` = Curios **1.21.1 线**（`origin/1.21.1` @ `6b122c8a`，提交主题 `9.5.1`，`gradle.properties: version=9.5.1+1.21.1`）；`D:\MCProject\astral_dice_multiloader\temp\curios_src` = Curios **26.1.2 分支**（另含本仓提交的上游补丁分支 `fix/26.1.2-loadinv-size`）。⚠️ 实测该仓库这些版本**没有打 tag**，克隆点落在**分支尖端**上 —— 引用时必须写成「分支 + commit + 提交主题/版本号」三者，不能只说 tag。Curios 仓库地址：<https://github.com/TheIllusiveC4/Curios>。
6. **现有克隆（只读，可直接复用）— 优化/渲染类**：Iris 仓库 <https://github.com/IrisShaders/Iris> ⇒ 克隆点 `D:\MCProject\temp_iris\26.1`（**目标版本 = 本仓 `run\26.1.2\mods` 内 `iris-neoforge-1.11.4+mc26.1.2.jar`**）；ImmediatelyFast 仓库 <https://github.com/RaphiMC/ImmediatelyFast> ⇒ 克隆点 `D:\MCProject\temp_immediatelyfast\26.1`（**已钉 tag `v1.15.3` / commit `c010c5d5`**，对应 `ImmediatelyFast-NeoForge-1.15.3+26.1.jar`）。引用时一律写「分支/tag + commit + 二进制版本」。这两处是为定位 **KNOWN-ISSUES §7 KI-D1**（26.1.2 + 光影的 `Missing sampler Sampler1` 崩溃）而取源，规则同第 1–4 条（克隆在仓库之外、经代理、按版本、结论带 `文件:行号 + 原文片段`）。⚠️ **主体已由 A/B 实测锁定为 Iris**（2026-09-19：IF 关 + 光影开仍崩且该组日志内 `ImmediatelyFast`/`BatchableBufferSource` 命中为 0；IF 关 + 光影关不崩）⇒ **IF 侧分析已降级为附录，不得作为崩溃成因引用**；克隆该仓库只用于「A 组栈里为何多一层批处理帧」这类旁证。

## 嵌套松散引用“消失”（Loose Ref Disappearance）— 结论已修订，见下

**现象**:`git` 刚写完 `.git/refs/heads/<含斜杠的分支名>/<引用>` 之后,该松散引用**连同其父目录**查不到;随后 `HEAD` 看起来无法解析,分支像“消失”。

> ⚠️ **2026-09-11 二次调查结论(以此为准)**:先前的“外部删除 / 内核过滤驱动 / 卡巴斯基”判断**不成立**,已作废。当天在卡巴斯基实时防护暂停、Defender 停用的条件下**无法复现任何删除**:在 `F:\`(仓库内/外)、`C:\`、`D:\`、`%TEMP%` 五处新建嵌套引用与普通嵌套目录,**全部 5/5 存活**(沙箱模式与被绕过模式均存活)。原“仅 `%TEMP%` 豁免”的现象,是 **WorkBuddy 自身沙箱的路径白名单**(见下)造成的,并非外部清理程序。

**已证实的两个“伪删除”来源(足以解释全部历史症状)**:

| 机制 | 实测 |
|---|---|
| **`git pack-refs`(由 `git gc --auto` 触发)会删除松散引用文件并顺带移除其空父目录**,引用改由 `.git/packed-refs` 承载 | 本机已复现:`pack-refs` 后 `refs/heads/nested/deep` 文件与 `nested/` 目录双双消失,但 `git rev-parse` 仍可解析 → **裸 `ls .git/refs/heads/<a>/` 报 “No such file or directory” 不代表引用丢失** |
| 父目录不存在时,`echo "$sha" > .git/refs/heads/<a>/<b>` 直接失败(`No such file or directory`) | 2026-09-10 23:09 会话日志原文即为此失败,**并非写入后被删** |

**其它证据**:
- 被“删”文件出现在回收站(`$RECYCLE.BIN`)、且删除语义为用户态——是本机 **WorkBuddy 沙箱自带 `modify_backup` 机制**(`reason=a/m/d` 快照,存于 `~/.workbuddy/workspace/sessions/<sid>/modify_backup/`,配置 `recyclebin_backup: true`)。卡巴斯基/Defender 均已排除。
- WorkBuddy 沙箱策略 `tsbx_rules.json`:`default_action=deny_write`,白名单含 `%LOCALAPPDATA%\Temp\**`、`**\$RECYCLE.BIN\**`、各语言缓存目录 —— 解释了“只有 `%TEMP%` 存活”。
- 与 git 版本、`core.fsync*`、reftable 均无关(先前“reftable 可规避”的结论不作数)。

**判定引用是否真的丢了的正确姿势(禁止再用 `ls`)**:用 `git rev-parse --verify HEAD`、`git show-ref`、`git branch`**三重确认**;只要 `git rev-parse` 能解析,引用就是好的(可能在 `packed-refs`)。

**保留的廉价保险(修复脚本本身随仓库入库;仅 `.git/hooks/*` 天然不入库)**:
- ``scripts/maintenance/repair-loose-refs`（旧脚本，已删除）` — 以**幸存的 reflog** 为准补回真正丢失的松散引用;仍可解析的引用会跳过;git 有意删分支时 reflog 一并删除,故不会误复活。⚠️ **作用范围仅限 `refs/heads/*`**(2026-09-11 修正):早先版本会扫描 `logs/refs` 全部条目,导致 `git fetch --prune` 清理掉的陈旧 `refs/remotes/*` 被从 reflog 复活(产生幻影分支、抵消 `--prune`)。远端跟踪引用一律交给 `git fetch` 管理,脚本不得触碰。
- `.git/hooks/{post-commit,post-checkout,post-merge,post-rewrite}` — 提交/切换后自动调用该脚本(已端到端验证)。

**处置流程**:
1. 提交/切换分支后复核用 `git rev-parse --verify HEAD`(不要只看松散文件是否存在)。
2. **确实**丢失时:**不要**重做提交、不要 `git reset`——先跑 `（历史命令）`scripts/maintenance/repair-loose-refs`（旧脚本，已删除）`。
3. 应急手工恢复:`mkdir -p .git/refs/heads/<a>`(目录必须先存在!)再从 `.git/logs/refs/heads/<a>/<b>` 末行取新值写入。
4. 可选:长期工作分支避免名称含 `/`(如 `multi-1.20.1-1.21.1`),减少“空目录被清理”造成的误判。

> ✅ **根治已实施(2026-09-11)**:工作分支已从 `multi-1.20.1/1.21.1` 改名为 **`multi-1.20.1-1.21.1`**(无斜杠),本地松散引用改为单段文件、不再有嵌套父目录,从源头消除“空父目录被清理 + 引用丢失”。4 个自愈钩子(`post-commit/post-checkout/post-merge/post-rewrite`)内的 `sh "$s"` 已改为绝对路径 **`"C:/Program Files/Git/bin/sh.exe" "$s"`**(此前 `sh` 在沙箱 PATH 里不可用导致钩子报 `sh: command not found`、自愈失效)。今后默认在此无斜杠分支上工作;远端旧分支 `origin/multi-1.20.1/1.21.1` 为 GitHub 默认分支,删除需先在网页把默认分支改到新名(本机无 token/gh 无法代劳)。

## Gradle 构建守护规则(Gradlew Watchdog)— 必须遵守

本项目 Gradle 存在已知 bug:**任务执行完成后守护进程不自行退出**(构建已结束但 gradlew 挂起)。代理执行构建时必须遵守:

1. `gradlew` 命令一律后台运行,并设置 **60 秒超时**。
2. 等待期内正常结束的,按退出码/输出判定结果。
3. **超过 60 秒未退出**:立即强制终止整个 Gradle 进程树(`强制终止整个进程树` 或 `./gradlew --stop`),随后**必须验证构建结果**:
   - 检查日志(输出/日志文件)中是否存在 `BUILD SUCCESS` / `BUILD FAILED` / `error:` 字样;
   - 检查产物是否生成/更新(如 `*/build/libs/*.jar`、`*/build/classes` 的时间戳);
   - 日志有 `BUILD SUCCESS` 或产物已按预期生成 → 视为通过;否则判为失败并排查报错。
4. 禁止因挂起而无限等待;也禁止在未完成「日志 + 产物」双重验证的情况下把超时直接判为失败或通过。
5. 推荐使用本地脚本 `构建入口（现役：`./gradlew :<线>:build`）` 执行(已内置超时强退与「日志 + 产物」双重验证):
   `（历史命令）构建入口（现役：`./gradlew :<线>:build`） --version 1.21.1 [--timeout 60] [--retries 3]`。
   该脚本同时是「自动化测试流程」阶段 B 的实现；单独构建时也可直接调用。
6. **构建一律 Windows 原生（2026-10-17 晚收敛；取代 2026-10-13 的 WSL 回退口径）**：`构建入口（现役：`./gradlew :<线>:build`）` 是**唯一**构建入口；WSL 期临时件 `scripts/test/mt_build.sh` 已删除，**不再支持**从 WSL/Linux 驱动本仓工具链（根因与数据见 `docs/handover-new-session-context.md` §0.2，仅作历史知识）。脚本内部调子进程一律走 `Invoke-MtChildProcess`（`Process.ExitCode` + 可选超时），不读 `$LASTEXITCODE`。
7. 常用构建入口(在仓库根目录执行;**各线共用同一套分发任务口径**(各线构建插件不同:ModDevGradle / LegacyForge / Fabric Loom),产物去向一致):
   - `./gradlew :neoforge-1.21.1:build` — 仅构建 1.21.1 NeoForge;
   - `./gradlew :forge-1.20.1:build` — 仅构建 1.20.1 Forge;
   - `./gradlew :neoforge-26.1.2:build` — 仅构建 26.1.2 NeoForge;
   - `./gradlew :fabric-1.20.1:build` — 仅构建 1.20.1 Fabric(P1 线,2026-10-01 起与其余各线同树);
   - `./gradlew build` — 四个子项目全部构建(部署任务随各子项目 build 触发)。
7. **数据生成(runData)前必须移开 run 目录中的旧产物 jar**:`run/neoforge-1.21.1/mods/astral_dice-*.jar`(forge 同理 `run/forge-1.20.1/mods/`,26.1.2 同理 `run/neoforge-26.1.2/mods/`)会与 `build/classes/java/main` 同时被加载,**遮蔽刚编译的 dev 类**,导致 `runData` 用旧代码生成资源却**不报任何错误**(表现为"改了 Provider 但生成结果没变")。执行 `:neoforge-1.21.1:runData` / `:forge-1.20.1:runData`(26.1.2 为**两段式**:`:neoforge-26.1.2:runClientData :neoforge-26.1.2:runServerData`,且 `run/neoforge-26.1.2/mods` 里的探针运行时 KubeJS/Rhino/BAT 也要一并移出,见下方 26.1.2 速记第 6 条)前先把该 jar 移出(如 `temp/shadow_jars/`),生成后再 `gradlew build` 重新推回。判定是否被遮蔽:比对 `build/classes/.../ModRecipeProvider.class` 中是否含新增字面量(如新筹码模式串),同时确认生成文件时间戳已更新(不要只看日志的 `written: N`)。
   - **⚠️ `runData` 的游戏 JVM 可能写盘完成后不退出(2026-09-23 实测,forge-1.20.1)**:日志出现 `[minecraft/HashCache]: … written: 370` 之后进程仍在(CPU 归零、日志停滞),把整个 Gradle 调用挂住 19 分钟。**判据 = `HashCache … written: N` 出现即产物已落盘**,此时可安全终止该 JVM(`由 Agent 用 windows MCP 结束该 JVM`),Gradle 会以该 task 失败继续、后续命令照常(多 task 一条命令时要写成「逐条执行、不看 `&&`」,否则前一条失败会掐掉后面的线)。排查手法:``jps -lvm`` 看命令行里带 `fml.modFolders=…\<line>\build\classes` 的那个就是数据生成 JVM。
   - **⚠️ datagen 会顺带重写大量既有生成物,且部分会产生真实字节差异(2026-09-23)**:本轮 `build` 前跑各线 datagen,status 出现 **1255** 条 ` M`,其中 1211 条为**纯 stat 噪声**(工作区 blob hash 与索引**完全相同**,`git diff --name-only` = 0;本机 git 无法把刷新后的 stat 写回索引,故 `git status` 一直显示它们,`git update-index --refresh/--really-refresh` 也清不掉 ⇒ **`git status` 不再是「是否干净」的可靠判据,以 `git diff --name-only` 为准**),另 26 条为**缺尾换行**的真实差异(HEAD 以 `}\n` 结尾、生成物无尾换行)⇒ 与本次改动无关的一律 `git restore -- <逐个路径>` 回退,**提交前用 `git diff --numstat` 逐条确认只含目标文件**。
   - **`run/<子项目名>/mods` 里的 jar 是 dev/未重混淆产物,与 `build/libs` 的发货 jar 不同字节但**是同一程序**(2026-09-15 实测取证;禁止改动产物来源)**:1.20.1 侧 `build/libs/astral_dice-*+forge_1.20.1.jar` 是 **reobf(SRG 名,如 `m_82127_`)** 产物,而 `run/forge-1.20.1/mods/` 里那份是 **dev/未 reobf(Mojmap 名,如 `literal`/`players`)** 产物(与 `forge-1.20.1/build/devlibs/` 那份**哈希完全相同**)。两者条目清单 1118:1118**零增删**、`META-INF/mods.toml` 与 `MANIFEST.MF` 逐字节相同;266 个 class 虽全部字节不同,但按方法切分并把分支目标/异常表偏移换算为指令序号后 **266/266 控制流+操作数完全等价**,差异仅为 173 处 `ldc`↔`ldc_w` 宽度与由此的偏移重编号。**这是有意设计**:`forge-1.20.1/build.gradle` 的 `pushToDevRun` 明确推 dev jar(SRG 版会让 `runClient` 报 `NoSuchFieldError(f_256929_)` **直接崩**)⇒ **禁止**把该任务的产物来源改成 reobfJar。**1.21.1 无 reobf 环节**,只有一个 `jar` 产物,故三处同哈希。**两个整合包目标与 CI 均正确命中 reobfJar**,发货产物不受影响。⚠️ **测试可信度**:`runClient` 实测**确定性加载 `run/<子项目名>/mods` 的 jar 并遮蔽 `build/classes`**(FML `UniqueModListBuilder` 只按版本号排序,版本相同则靠 locator 顺序,mods 目录先于 exploded dir)⇒ 游戏内测试跑的是 **dev jar 而非发货字节码**(因已证同程序,故 B1/B2 结论有效);**但「只 compileJava/classes 而未重新 jar 就跑 runClient」会跑旧代码且不报错** —— 与本规则第 7 条是同一类陷阱。取证全文见本地文档 `docs/batch3/forge-run-jar-investigation.md`。
   - **datagen 增量缓存 `src/generated/**/.cache/` 不得进产物(2026-09-18 实测,各线统一口径)**:`sourceSets.main.resources` 的 `exclude` 模式是**相对每个 srcDir 根**解析的,写成 `exclude("src/generated/**/.cache")`(仓库路径写法)**永远不命中** ⇒ 本地 forge 发货 jar 的根目录里带着 `.cache/`(3 条目 / 33.5 KB 未压缩 / +12.7 KB 压缩),而 CI 新鲜检出时该目录被 `.gitignore` 排除、产物干净 ⇒ **同一版本本地与 CI 的 jar 字节不一致**(2026-09-18 核查 CurseForge「1.20.1 产物与 26.1.2 内容一致」报告时发现并修复;1.21.1 侧同一错误写法此前只是恰好没有 `.cache` 目录才未暴露)。**必须**统一写成相对模式 **`exclude("**/.cache")`**(与 `neoforge-26.1.2` 既有写法一致)。**判据**:`jar tf <产物>.jar` 中不得出现任何 `.cache/` 条目(forge 的 `build/libs` 发货 jar 与 `build/devlibs` dev jar 都要查)。
8. **`fileHashes.lock` 拒绝访问(守护进程占锁)**:构建报 `Could not create service of type FileHasher ... .gradle/<ver>/fileHashes/fileHashes.lock (拒绝访问)` 并非编译错误,而是**上一个 Gradle 守护进程仍占锁**(日志首行常见 `1 busy and N stopped Daemons`;`./gradlew --stop` 可能停不掉 busy 守护进程)。处置:列出 java 进程,只终止 `gradlew` wrapper(`-Dorg.gradle.appname=gradlew`)与 Gradle daemon(`--add-opens=java.base/...`)两类,**绝不可误杀 Minecraft 客户端**(`net.minecraft.client.main.Main`)或用户其它 Java 程序,然后重跑构建。

9. **「构建很快、命令却不返回」≠ 构建慢（2026-09-17 实测取证；**禁止**据此提高超时）**：若日志已出现 BUILD SUCCESSFUL / MT_BUILD: OK (Ns) 而调用方仍在等，那是**进程收尾阻塞** —— `旧启动实现` 会让 `cmd → gradlew → Gradle 守护进程 / 游戏客户端` 与父 旧 shell **共用同一个控制台**，长驻子进程持有它 ⇒ 父 旧 shell 执行完脚本 `exit` 后阻塞在**控制台拆卸**（取证：脚本已打印 `MT_BUILD: OK (4s)`、父进程 CPU 仅 0.44s 却存活 20+ 分钟，子进程里挂着一个 `conhost.exe`）。已修：`旧进程包装模块（已删除）` 的 `Start-MtProcessToFile` 两个分支改用 **`-WindowStyle Hidden`**（新建隐藏控制台），日志落盘口径不变。**判据**：同一条管道调用 `mt_build` 修复后 **1.6s** 返回（修复前 90s 超时 / 20+ 分钟）。**调用方约定**：长驻阶段（build / launch）不要用 `| Select-Object` 之类管道捕获输出，改 `*> 文件`（见「全局测试规则」第 4 条）。

## 多版本子项目矩阵(Multi-Version Subproject Matrix)— 必须遵守

本仓库以**子项目承载版本**;迁移背景与目录结构见 `docs/multiloader-layout.md`,两子项目的完整 API 差异见 `docs/compat-1.20.1-forge.md`。

| 子项目 | 来源分支(原 astra_dice 仓库) | MC | 加载器 | Java | 当前版本 | 版本号格式 |
|---|---|---|---|---|---|---|
| `neoforge-1.21.1` | `1.21.1-main` | 1.21.1 | NeoForge | 21 | `1.3.7-hotfix+neoforge_1.21.1` | `x.y.z[-rcN|hotfix]+neoforge_1.21.1` |
| `forge-1.20.1` | `1.20.1-forge` | 1.20.1 | Forge | 17 | `1.3.7-hotfix+forge_1.20.1` | `x.y.z[-rcN|preN|hotfix]+forge_1.20.1` |
| `neoforge-26.1.2` | 本仓 `multi-26.1.2-neoforge` 分支新增（基线 = 主线 `1.2.1`/`fda8ca9` 的 `neoforge-1.21.1` 源码）；**2026-09-17 已合并进当时的主线 `multi-1.20.1-1.21.1`（该分支已于 2026-09-22 改名为 `multi-main`）**（与主线同目录同树，原独立 worktree 已移除）；**2026-09-22 完整移植后版本号与另两线同批升版**（26.1.2 取 `-beta.x` 后缀；现为 `1.3.7-beta.2`）** | 26.1.2 | NeoForge | 25 | `1.3.7-beta.2+neoforge_26.1.2` | `x.y.z[-rcN|-beta.N]+neoforge_26.1.2` |
| `fabric-1.20.1` | **本仓 `1.20.1-fabric` 分支新增**（2026-09-29 接入；基准 = `forge-1.20.1` 的 `1.3.2-hotfix` 源码，**加载器层整体替换**：Curios→Trinkets(+Accessories 软依赖) · Capability→Fabric API 附件 · Forge EventBus→自建 `LoaderBus`+Puzzles Lib/FAPI 回调/mixin · GLM→`LootTableEvents.MODIFY`）。**2026-10-01 已并入 `multi-main` 成为 P1 线**（同树同仓；原独立 worktree `D:\MCProject\astral_dice_multiloader_fabric` 与分支 `1.20.1-fabric` 均已移除）| 1.20.1 | Fabric | 17 | `1.3.7-alpha.2+fabric_1.20.1` | `x.y.z[-alpha.N|rcN|hotfix]+fabric_1.20.1` |

> ⚠️ **P1 线（`fabric-1.20.1`）的规则边界（2026-09-29 用户裁决；2026-10-01 并入 `multi-main` 后本条**全九项仍适用**，必须遵守）**：
> 2026-10-01 的状态变化只有「树与仓」：该线由**独立分支 + 独立 worktree** 变为**与其余各线同树同仓（同在 `multi-main`）**；
> 其**移植线定位与下述九项差异一律不变**。上表其余各线是**P0 线**，`fabric-1.20.1` 是**移植线**，两者在九件事上口径不同：
> ① **同步范围**：其余各线的「同批实施」约束**不自动扩到** fabric 线 —— 该线由用户在需要时单独下达移植批次
>    （本线基线 = `forge-1.20.1` 的 1.3.2-hotfix，后续按批次从 forge 线搬运）；
> ② **平台差异必须逐条登记**：裁剪项（无 Fabric 版的三方模组）见 `porting/fabric-1.20.1/VERSION_PINS.md`「裁剪」；
>    其中 **Bountiful 与 Iron's Spells 'n Spellbooks 已整线裁剪**（无 1.20.1 Fabric 版）
>    ⇒ 其数据文件、lang 键、手册条目、伤害类型 key、tooltip 分支**均不得出现在本线**；
> ③ **发布口径**：fabric 产物**绝不并入**生产线 Release —— 见「编译产物上传规则」表；
>    CI 为其单独出 tag 与 `--prerelease` Release：tag 形如 **`fabric-1.3.7-alpha.2`**
>    （只剥 `+加载器` 后缀、**保留 `-alpha.N`**；不以数字开头 ⇒ 不命中 workflow 顶部的 `tags: ['[0-9]*']` 过滤器）。
>    ⚠️ **2026-10-01 起该步骤的触发条件由 `refs/heads/1.20.1-fabric` 改挂 `refs/heads/multi-main`**
>    —— 原分支已并入并删除，旧条件会**永久不成立**（属「静默失效」类缺陷，动 CI 时必须同步核对）。
> ④ **前置面不同**：玩家侧必需前置 = Fabric Loader/API + **Trinkets 或 Accessories（二选一）** + Puzzles Lib + Forge Config API Port
>    —— 与其余各线的 Curios/Mixin Booster 那一套**完全不通用**，写安装说明时勿套用。
>    ⚠️ **饰品栏是「二选一」，不是「两个都要」**（2026-09-29 用户裁决）：Fabric 的 `depends` 是 **AND 语义、表达不了 OR**
>    ⇒ `trinkets` 与 `accessories` **都只进 `recommends`**（软提示，缺席只警告），权威判定在
>    `ModCompatibilityCheck#verifyAccessoryProviderOrThrow()` —— 它在 `onInitialize()` 的**第一条**语句执行，
>    只有**两个都不在**时才抛 `ModLoadingException`（附完整中文说明：怎么装、装哪个、有什么差别）。
>    ⇒ **任何触碰 `dev.emi.trinkets.api.*` / `io.wispforest.accessories.*` 的调用点都必须先过 `isModLoaded` 守卫**
>    （`TrinketBridge` / `AccessoriesCompat` 里都是硬引用，缺席时那个类**根本加载不了**；
>    守卫必须放在**调用点**，只放方法体内救不了漏判）。见 `KNOWN-ISSUES.md` **KI-F15**。
> ⑤ **配方里的「指定药水」走自建序列化器**：原版 `Ingredient` 不看 NBT、且**不可扩展**（`final class` +
>    `private` 构造器 + 包私有 `Value` 接口，javap 实证）⇒ 本线用 `astral_dice:nbt_shaped`（`crafting/` 包：
>    `AstralRecipeSerializers` / `NbtShapedRecipe` / `NbtShapedRecipeSerializer` / `StackConstraint`）承载 NBT 约束，
>    JSON 与网络层均委托原版 `ShapedRecipe.Serializer`。**语义基准 = 1.21.1 / 26.1.2 的
>    `DataComponentIngredient.of(true, …)`（strict，精确匹配）**，改动前先对齐它。详见 `KNOWN-ISSUES.md` **KI-F1**。
>    ⚠️ **本分支只改 fabric 端**（2026-09-29 用户裁决）：`forge-1.20.1` 的 `PartialNBTIngredient`（NBT **子集**）
>    与 `potionTag(...)` **保持原样**，那是一条已登记的既有差异，**不要**在 fabric 分支顺手统一它。
> ⑥ **`c:` 社区标签在 1.20.1 上无提供者，本线自建**：Forge 47.x 只提供 `forge:` 命名空间、**没有 `c:`**
>    （实测其 `Tags.Items` 连 `BRICKS` 常量都没有）⇒ 被本模组引用的 `c:` 标签必须自建，内容**对齐 NeoForge 定义**：
>    `c:bricks` 是**砖物品**（`minecraft:brick` / `minecraft:nether_brick` 两条子标签），**不是砖块方块**
>    （`minecraft:bricks`）—— 名字相近，**勿删、勿改写语义**。⚠️ 1.20.1 的标签目录是 `data/<ns>/tags/items/`（**复数**）。
>    见 **KI-F5**。
> ⑦ **收尾必做：核对两条订阅护栏**（本线总线是自建的，没有 `@EventBusSubscriber` 那种自动注册）：
>    ① 读日志里的 `[Astral Dice] 事件订阅审计…` 行（`platform/event/SubscriptionAudit`）—— 它扫描本包
>    `@SubscribeEvent` 与已登记集合做差集，抓「带注解却忘了 `register`」；加 `-Dastral_dice.strictBusAudit=true`
>    可把它升级为**致命错误**。② 调用 `LoaderBus#dispatchReport()` 核对**没有**关键事件的派发次数为 0
>    （判据：`ServerTickEvent` 必须为正数）。⚠️ 审计若报「未生效（没扫到任何类）」，**不得**当成通过。见 **KI-F6**。

> 版本号各 git 分支独立（AGENTS.md 自 2026-09-15 起**已纳入版本库**，各分支各自维护一份）：**发布线 `multi-main`**（2026-09-22 由 `multi-1.20.1-1.21.1` 改名；连带项已同批处理：各线 `build.gradle` 的 `packPushBranches → ['multi-main']`、`.github/workflows/build.yml` 的 5 处分支名与触发条件，以及 `.github/workflows/build.yml` 里 checkout 前置库的 `ref:` 钉值）**当前 = `1.3.7-hotfix`**（2026-10-01：承接 1.3.5 的补丁发布——FTB 队友判定后端修复；见下方「发布规范」对 `-hotfix` 打 tag 的说明）（2026-09-22 那次收编后统一升版为 `1.3.0` —— 1.21.1 / 1.20.1 = `1.3.0`，26.1.2 = `1.3.0-beta.1`，按发布规范 tag 解析为裸版本 `1.3.0`；此后逐版递增至 **1.3.5**；2026-10-01 起为 `1.3.5-hotfix`、2026-10-04 起为 **`1.3.7`**、2026-10-05 起为 **`1.3.7-hotfix`**，以矩阵表「当前版本」列与各线 `gradle.properties` 为准。⚠️ 本处曾长期停留在 `1.3.0`、与矩阵表自相矛盾，2026-10-01 二次验证时一并更正）；`multi-dev-next` 当前 = **`26.4-SNAPSHOT.4`**（2026-10-29 GeckoLib 硬前置 + 动画实体 `astral_dice:sykestentacle` 落地，P1 两线搁置；上一版 `26.4-SNAPSHOT.3` 为 2026-10-28 mob 侧骰战参与者与特殊骰能力注册接口落地；再上一版 `26.4-SNAPSHOT.2` 为同步发布线 `1.5.0-rc.5` 内容后递增；2026-10-26 起改用 `<年份>.<季度>-SNAPSHOT.<序号>` 新规则，取代 `2.0.0-SNAPSHOT.<N>`；工作树 `D:\MCProject\astral_dice_multiloader-next`。⚠️ **该线并未停止演进** —— 2026-09-22 曾整体并入发布线 `multi-main`（`7b726617`，收编 160 个提交），但此后 `multi-dev-next` **继续独立开发**（目标选择器改造、四张伤害效果牌重做、fabric 线并入等）；现行口径见下方「## 版本号递增约定（每提交一版）」与「## 版本优先级与跨线移植纪律」）；`neoforge-26.1.2` 子项目当前 = **`1.3.0-beta.1`**（2026-09-17 用户裁决 + **2026-09-19 修订：26.1.2 已纳入主线、各线同步（不再是低优先级线）**；**2026-09-22 用户裁决：各线同批升版，26.1.2 取 `1.3.0-beta.1`** —— 此前 `.13` 时代「与另两线版本号对齐、不再单独加 `-beta`」的口径随之作废；`multi-26.1.2-neoforge` 分支自此只作为合并前历史，不再单独开发）。上表「当前版本」以发布线工作分支 `multi-main` 为准。
> ⚠️ 历史上另有一条 dev 分支 **`wt/2.0.0-vnext`**（连带独立 worktree `C:/Users/xmace/.dsh/worktrees/astral_dice_multiloader-a03b2df2/2.0.0-vnext`）——2026-09-17 用户裁决「移除 wt/2.0.0-vnext 分支，仅保留当前分支」后**已删除**：worktree 与分支一并移除，`git branch -d` 成功即证明其 tip **`d7e4ac8f4f1c31484bf4366caa4e144aec45979f`** 的全部提交都已被 `multi-dev-next` 包含（`multi-dev-next..wt/2.0.0-vnext` 为空）⇒ **未丢失任何提交**；该分支从未推到远端（`origin` 只有 `multi-1.20.1-1.21.1` 与 `multi-dev-next`），故无需远端清理。`multi-26.1.2-neoforge` 作为合并前历史分支**保留**（未在本次裁决范围内）。

> **P0 线(26.1.2)的规则边界(2026-09-19 用户裁决修订，2026-11-11 重新划级)**：26.1.2 自 2026-11-11 起由 P1 调回 **P0** —— 与 `neoforge-1.21.1` + `forge-1.20.1` 同属 P0 三线，功能/修复/平衡/文案先落三线，按〈子代理与测试环境硬规则〉第 7 条的实施方式落地。⛔ 2026-10-04 的「P1 次要优先级」与 2026-10-12 的「P0 两线」口径均已作废；本段其余平台差异说明仍有效。各线按 `docs/compat-26.1.2-neoforge.md` / `docs/compat-1.20.1-forge.md` 的差异映射实现，平台差异必须逐条登记；各线落地后按 `scripts/test/TESTING-SPEC.md` §13.2 做一致性测试。三子项目的 `mod_version` / `mods.toml` 门槛仍各自独立。⚠️ **P1 两线（fabric）不参与 P0 三线的同批约束** —— 其边界见上一条 ①（由用户按批次单独下达移植任务）。各线各自按 `docs/compat-26.1.2-neoforge.md`(26.1.2 相对 1.21.1)、`docs/compat-1.20.1-forge.md`(1.20.1 相对 1.21.1)的差异映射实现,**平台差异必须逐条登记**;各线落地后按 `scripts/test/TESTING-SPEC.md` §13.2 做一致性测试。三子项目的 `mod_version`/`mods.toml` 门槛仍各自独立。⚠️ **P1 线 `fabric-1.20.1` 不参与本条的「各线同批实施」约束** —— 其边界见上一条 ①（由用户按批次单独下达移植任务）。
> ⑧ **本线自己的版本号一律带 `-alpha.x` 预发布后缀**（2026-09-29 用户裁决 —— 本线是**移植线**）：
>    ⚠️ **与 26.1.2 线用 `-beta.x` 是同一套安排**（2026-10-01 并入 `multi-main` 后的口径）：
>    两条线都是**独立的预发布号线** —— **永不占用发布线的裸版本号**、**不单独打裸版本 tag**；
>    差别只在后缀（`-alpha.x` ↔ `-beta.x`）与发布形态（fabric 走自己的 `fabric-*` pre-release，见 ③）。
>    **本线 `mod_version` 现为 `1.3.7-alpha.2+fabric_1.20.1`**（本线自己的号，仍带 alpha）。
>    🔄 **2026-10-03 口径变更（用户裁决「fabric 侧与主线版本号相同」）**：**所依赖的库版本不再带 alpha** ——
>    库仓 `fabric-1.20.1` 子项目的版本号已由 `1.0.6-alpha.6` **对齐为与三平台完全相同的 `1.0.11`**
>    ⇒ 库**四平台同号**；本线现为 **`starengine_lib_version = 1.0.12`**（`_version_range = >=1.0.12 <2.0`）。
>    ⚠️ 原「`mod_version` 与所依赖的库版本**同步带 alpha**」的描述**作废**（仅适用于 2026-10-03 之前的历史版本）。
>    ⚠️ 库 `fabric-1.20.1` 子项目历史上那三个**裸**号 `1.0.6` / `1.0.7` / `1.0.8` 仍属「本地临时构建、不作对外号」，
>    已从 mavenLocal 移入隔离目录、**不复用**；本次用的 `1.0.11` 与它们无关。
>    ⚠️ **2026-10-02 更新（历史）**：库侧与三平台同批改「诅咒之剑攻击力加成上限 16 → 32」⇒ 三平台 `1.0.6` → `1.0.7`、
>    本线 `1.0.6-alpha.1` → **`1.0.6-alpha.2`**（两条线当时按各自 scheme 独立递增）。
>    沿革：**2026-10-01 用户裁决**：库侧**大版本号与三平台同步为 `1.0.6`**、保留 `-alpha.N` 后缀 ⇒
>    当时现号为 **`1.0.6-alpha.1`**（2026-09-29 那次「基线退回 `1.0.5`」的口径随之作废）。
>    本线预发布号在库仓 CI 里**不会**打 tag（workflow 只认裸 `x.y.z`）⇒ 正合开发线口径。
>    ⚠️ 因此本线推进整合包的产物**不是「正式版」**（该整合包 `1.20.1-Fabric 模组测试` 亦为本线专属测试环境）。
> ⑨ **收尾必做：生产映射冒烟**（2026-09-29 新增能力；判据与事故记录见 `KNOWN-ISSUES.md` **KI-F13**）：
>    fabric 的 dev 与生产是**两套映射**（dev = Loom named/Mojang，生产 = intermediary）—— 本线此前的**全部**验证
>    （dev 冒烟、5 条用例、4 个静态闸门）都跑在 named 下 ⇒「按**字符串名**反射原版成员」「内嵌件重映射错」
>    这类缺陷**在 dev 全绿、在整合包里 100% 崩**，且**谁也测不出来**（KI-F13 就是这么潜伏到整合包才炸的）。
>    ⚠️ 曾实测：`Rarity.class.getDeclaredField("color")` 在 dev 命中（字段真叫 `color`），
>    在产线是 `class_1814` / `field_8908` ⇒ `NoSuchFieldException` → 入口点失败。**反射原版成员一律按类型/修饰符找，禁止按名字。**
>    ⇒ 凡改动**库、本线源码、依赖或构建配置**，除 dev 冒烟外**必须**再跑一次：
>    `（历史命令）scripts/test/fabric/旧生产启动脚本（已删除） -Instance <整合包目录> -McRoot <D:\.minecraft> -Java <java.exe>`
>    （在**真实整合包实例**启动一次客户端；判据：崩溃报告新增 / 入口点失败 / **注入失败（`InjectionError`）** = **FAIL**，
>    `Sound engine started` = **PASS**）。
>    ⚠️ **光到主菜单还不够 —— 必须加 `-PreloadClasses`**（2026-09-29 追加，事故 **KI-F14**）：
>    Mixin 的注入在**目标类被加载时**才应用，而这类目标类常常「要玩家交互才加载」
>    ⇒ 缺陷会表现为「能进主菜单、进世界/悬停 GUI 才崩」，纯启动期冒烟**看不见**。
>    故凡本线**改过 mixin**，生产冒烟必须带上**被本线 mixin 的、可能延迟加载的目标类**（写 **intermediary 名**）：
>    `旧生产启动脚本（已删除） … -PreloadClasses 'net.minecraft.class_8002'`（逗号分隔可多个；dev 侧对应
>    `:fabric-1.20.1:runClient "-PpreloadClasses=net.minecraft.class_8002"`）。
>    ⚠️ 同类红线：**不得用 `@ModifyConstant` 去改原版常量**（它与其它模组的同点注入**互斥**，
>    会让对方 `InjectionError` 崩游戏）—— 一律改用 MixinExtras 的 `@WrapOperation` 包裹**调用指令**
>    （不同字节码位置 ⇒ 可共存），与本项目 `LivingHurtBridgeMixin` 的既有选择一致。
> ⑩ **Fabric 附件（`AttachmentRegistry`）的键注册必须早于任何玩家数据反序列化**（2026-09-29 实测，见 **KI-F17**）：
>    Java 静态初始化是**惰性**的 —— `ModAttachments` 若在 mod 初始化路径上**无人触碰**，它的静态块会被推迟到
>    「第一次读写附件」（＝玩家登录处理器），而那时玩家 NBT **已经反序列化完** ⇒ Fabric 按 id 查不到就打
>    `Unknown attachment type … skipping` 并**静默丢弃全部键**（实测一次登录丢 **33** 个，含 `guide_book_given`
>    ⇒ 发放守卫永远读 `false` ⇒ **每次登录补发一本手册**；其余为治疗点数 / 立牌锁定冷却 / 白泽赐福 / 教主降神 /
>    怪力侦探层数等**可感知的战斗状态**）。
>    ⇒ 本线在 `AstralDiceMod#onInitialize()` 里显式调用 `ModAttachments#ensureRegistered()`（**空实现，只为触发静态块**，
>    并打 `AP_FAB_ATTACHMENTS: 附件键已注册 N 个`）—— **该调用不得删除**：删掉不报编译错、测试世界也看不出来，
>    只会让线上玩家每次重开游戏丢一次状态。
>    ⇒ 凡改动**附件键集合或任何持久化 schema**，收尾**必须** grep 日志确认 `Unknown attachment type` 命中为 **0**。
> ⑪ **Accessories 的槽位图标必须落在原版 blocks 图集目录**（2026-09-29 实测，见 **KI-F18**）：
>    Trinkets 按 `icon` **路径直连** `textures/<icon>.png`；**Accessories 走原版 `minecraft:blocks` 图集**
>    （`assets/minecraft/atlases/blocks.json` 声明 `{type:directory, source:gui/slot, prefix:gui/slot/}`）
>    ⇒ 图标**必须**放在 `assets/<ns>/textures/gui/slot/*.png`，且 `icon` 要写**图集 sprite 名** `astral_dice:gui/slot/…`
>    （同一个字符串对两条通道同时成立）。放错目录 = **文件明明存在却显示紫黑格**，且**不报错、日志无痕迹**。
>    ⇒ 收尾两道门：`tools/verify_fabric_assets.py` 第 8 项 + 客户端 `AccessoriesClientIconCheck`
>    —— ⚠️ **必须同时查「文件是否存在」与「是否被图集收录」**，只查前者查不出本缺陷（它正是「文件在、位置错」）。
> ⑫ **同步 dev/main 线的既有修复：按文件移植，不要整分支 merge**（2026-09-30 用户裁决「直接同步 `multi-dev-next` 的改动，避免重复造轮」）：
>    本线的目录**不在** dev 线的改动范围内（dev-next 的提交改的是各线 `neoforge-1.21.1` / `forge-1.20.1` / `neoforge-26.1.2`），
>    而 dev-next 通常领先本分支数十个提交（版本号 / 目标选择器 / 工具链等）⇒ **整分支 merge 带不来任何 fabric 代码改动，只会把开发线灌进移植线**。
>    正确做法：`git show <commit> -- forge-1.20.1/` 取蓝本（同为 MC 1.20.1、同 `RegistryObject` 风格、同 Mojmap 方法引用）
>    → `sed 's|forge-1.20.1/|fabric-1.20.1/|g'` 改写补丁路径 → `git apply --3way` → 冲突逐处手工合并
>    （典型冲突：`ModEffects.java` 的 import 区 —— forge 是 `net.minecraftforge.registries.*`，本线是
>    `com.merlinkitsune.astral_dice.platform.registry.*`；**保留本线平台注册表**，只采纳 patch 新增的原版 import）。
>    ⚠️ **移植后必须核对三件事**：① 本线**特有**内容没有被覆盖（例：`EffectRenderingInventoryScreenMixin` 的等级角标 `@Inject`
>    与移植进来的注释 `@Redirect` 必须**并存**）；② 上游 patch 里的 mixin **注入点与 `require` 必须按本线字节码复核** ——
>    `require` 是「注入点**最少**命中次数」（未写时取 `injectors.defaultRequire`），**写大了会在运行时抛 `InjectionError`**
>    （编译与 `build` 都不校验，只有类被加载时才炸）；③ 语言键集三语一致。见 `KNOWN-ISSUES.md` **KI-F19 / KI-F20**。
>    ⚠️ 同类教训重复出现：**上游 patch 的注释也会写错**（`731e3855` 把 `require = 2` 注释成「至少命中 1 次」）
>    ⇒ 移植时**以本线字节码为准**，不以注释为准。
> ⑬ **接第三方模组的反射后端必须按「发布产物」核验签名，且必须给出可断言的接入状态**（2026-10-01 实测，见 **KI-F22**）：
>    `PartyRelations` 用 `Class.forName` + `getMethod` 接 FTB Teams / OPAC（不能编译期依赖：各线装的第三方模组不同）。
>    反射的致命弱点是**签名对不上时既不编译报错、也不崩溃**，只在运行时静默失效 —— 而「失败方向安全」的设计
>    （退回原版计分板）**同时**掩盖了「从来没成功过」。实测踩到的两个具体陷阱：
>    ① **方法可能声明在嵌套接口上**（`FTBTeamsAPI` 外层类只有 `api()/rl()/_init()`，四个访问器在 `FTBTeamsAPI$API` 上；
>    `Class#getMethod` **不会**跨到嵌套接口）⇒ 解析必须落在**声明该方法的那个类型**上；
>    ② **record 的访问器没有 `get` 前缀**（`KnownClientPlayer#teamId()`，不是 `getTeamId()`）。
>    ⇒ 规则三条：
>    （a）**核验基准用发布 jar，不用记忆也不用注释** —— 下载真实产物 + `javap -p` 逐条比；
>    上游源码也要核（并可回溯最早版本，确认契约在**整个版本区间**是否成立）；
>    （b）**每条后端都要有起步诊断机器行**（**fabric-1.20.1 仍是本地实现 ⇒ `AP_FAB_PARTY:`**；**fabric-1.21.1 自 2026-11-08 起改用 starengine 库版 ⇒ `AP_PARTY:`**，与 neo/forge 三线一致
>    —— 字段同为 `sw_* back_ftb/back_opac why_ftb/why_opac`，由 `PartyRelations#reportBackends()` 在 common setup 打印）
>    ⇒「装了却没生效」一眼可见，
>    `why_*` 直接写明是哪个类/方法没找到；
>    （c）**静态闸门入库**（`tools/verify_party_api.py`：自动从源码抽取反射契约 ↔ 真实 jar 比对。
>    ⚠️ **2026-10-01 扩展为各线分线校验**：逐线解析各自源码，再按**显式登记的产物名模式**定位该线的 jar
>    （`LINE_JARS`）；产物缺失只**跳过对应后端**（SKIP 并计入摘要，`--strict` 可判红）。
>    **不做「找不到就按加载器通配」的模糊回退** —— 实测踩到过 26.1.2 线拿 **1.21.1 的**产物校验并全绿的**假绿**。
>    取证：`--pre-fix` 对修复前契约 `PASS=9/FAIL=5`，修复后 `forge-1.20.1` `PASS=17/FAIL=0`）
>    + **测试台用例**（`FAB-PARTY-BACKENDS`）——一静一动，缺一不可。
>    ⚠️ 失败日志要分档：`ClassNotFoundException`（= 没装，绝大多数玩家的正常状态）走 **debug**；
>    其余（= 装了但签名不符，开发者才需要看）走 **warn**，否则每次启动都刷一条无意义告警。
>    ⚠️ 语义也要一并核：FTB 的「同队」必须比 **party 团队 id**（`Team#getId()` 对玩家队伍等于该玩家自己的 UUID，
>    同一 party 的两名成员各不相同）；`hasTeam` 必须判 **party / server team**（FTB 给每个玩家都建个人队伍，
>    用「存在 Team 对象」会恒为真，把「未组队 ⇒ 友方作用于全服」的兜底堵死）。
>
> ⛔ **2026-10-04 本分支（`multi-dev-next`）口径注记**：本节 ⑧ 的「本线版本号一律带 `-alpha.x`」是
>    **发布线 `multi-main` 的 fabric 线**做法。本**开发线**自 fabric 并入起即为**各线同号** ——
>    `mod_version = 2.0.0-SNAPSHOT.<N>+fabric_1.20.1`（**不带** `-alpha.x`；各线永远同号），
>    库 pin 同为 `2.0.0-SNAPSHOT.<M>`（fabric 另有 `_version_range = >=2.0.0-SNAPSHOT.<M> <2.1`，
>    **Fabric 谓词语法**）。⇒ 本节 ⑧ 的版本号**事实与规则仅适用于 `multi-main`**；本分支以
>    「## 版本号递增约定（每提交一版）」与「## 版本优先级与跨线移植纪律」为准。
>    ✅ ⑨~⑬ 是 **fabric 平台通用纪律**（生产映射冒烟 / 附件注册时序 / Accessories 图标路径 /
>    按文件移植 / 反射后端核验），**本分支同样适用**，不因版本号线不同而豁免。
>
### 前置库 StarEngine（旧文档名 starengine_lib）的版本与兼容性契约（全局，2026-09-22 用户裁决）

> **现行命名（2026-11-15 起）**：本节历史正文里的 `starengine_lib` / `starengine_lib_next` / `starengine_lib_fabric` / `starengine_lib_version` 均为旧名。当前库仓路径为 `D:\MCProject\starengine`（发布线）/ `D:\MCProject\starengine_next`（开发线），包名为 `com.merlinkitsune.starengine`；依赖坐标与版本属性以各线 `gradle.properties` 实读为准。旧名只作历史溯源，新代码 / 新文档 / 新依赖不得再使用。

> 本契约**跨两个仓库生效**（库仓开发线工作树 `D:\MCProject\starengine_lib_next`（分支 `next`）↔ 本仓各线），是库的**公开兼容性承诺**。
> ⚠️ **库仓工作树布局（2026-10-02 用户裁决）**：`D:\MCProject\starengine_lib` 常驻 **`main`**（发布线）；
> `D:\MCProject\starengine_lib_next` = 分支 **`next`** 的独立工作树，**本仓各线的一切库改动 / 构建 / `publishToMavenLocal` 只在该工作树进行**（消费方侧默认路径已同步：见 ``scripts/devtools/start_self_test.py`` 的 `$LibRepoPath` 缺省值）。
> 原独立 worktree `D:\MCProject\starengine_lib_fabric`（分支 `fabric-1.20.1`）已于 2026-10-02 删除 —— 该平台的 `common` 与 9 个平台接线类**早已并入 `next`**，其分支上唯一未并入的实质改动（`component/GameplayConstants#CURSED_SWORD_BONUS_MAX` 16 → 32）已收编进 `next`。
> 库侧原文见其 `README_ZH.md` §6「版本与兼容」（英文版为 `README.md` §6 "Versions and compatibility"）、双 `CHANGELOG`、以及三处 `gradle.properties` 的 `1.0.0` 条目。
> ⚠️ **2026-10-01 起**:fabric 平台子项目已并入库的 `next` 分支(库侧 `settings.gradle` 现含 `neoforge-1.21.1` / `forge-1.20.1` / `neoforge-26.1.2` / `fabric-1.20.1` 四个平台子项目),库侧 artifactId = `starengine_lib-fabric-1.20.1`,与本仓各线同号。

1. **禁止破坏性更新（第一位数字不变时）**：凡**主版本号（第一位数字）不变**的库版本（当前 = `1.x`），
   **不得**删除或改名任何 public 类型 / 方法 / 字段 / 常量，**不得**改变其可见性、签名或既有语义；
   只允许**新增**（新类型、新成员、新可选入口）与不改变契约的行为修正。
2. **破坏性变更必须升第一位**（`1.x` → `2.x`），并在**同一次**发布里把各线的 `starengine_lib_version`
   一起升到新版本 ⇒ **破坏性变更不允许藏在次版本/补丁位里**。
3. ⛔ **版本区间已于 2026-09-25 移除（用户裁决：「移除本分支内 starengine_lib 版本限制规则，只按需求版本
   引入实际发布版本」）**：各线 `gradle.properties` **不再有 `starengine_lib_version_range`**，
   `mods.toml` / `neoforge.mods.toml` 也**不再声明 `versionRange`** ⇒ 前置库只按「**是否存在**」校验
   （FML 对省略 `versionRange` 的依赖取 `UNBOUNDED`，实测对任意版本均判满足），版本要求只由
   `starengine_lib_version` **一个量**表达（即实际发布版本）。
   - **动机**：区间是与引脚并列的第二个量，两者必须同步挪动；历史上已两次因此出真实故障（反向合并时
     git 静默采纳另一侧取值 ⇒「内嵌件版本 vs 声明区间」不一致，加载期直接失败）。
   - **代价（如实登记）**：加载期不再拦过旧的库 —— 整合包里若存在更旧的独立 `starengine_lib-*.jar`，
     FML 的 `JarJarSelector` 会优先采用它，后果从「干净的前置版本报错」变成运行期 `NoSuchMethodError`。
     该风险改由下方第 7 条的 `pushToGame` 告警、以及「不要往 mods 里放独立库 jar」的玩家口径承担。
   - 内嵌副本仍**自动**满足前置依赖：`metadata.json` 的区间由 ModDevGradle 从坐标派生为
     `[<starengine_lib_version>,)`（见第 7 条），无需手工维护。
4. **开发线现行版本 = `2.0.0-SNAPSHOT.12`**（2026-10-06）：本轮反向合并把发布线库 `1.0.11` / `1.0.12` 的两项修复移植进本线所用的库 `next`（见文末「上游发布线沿革」）。再往前一轮（2026-09-28）反向同步（主线 → 开发线，提交 `6c5fe9e1` 一侧）
   把库 `main` **`1.0.5`** 的「**会被激怒的可驯服动物计入敌对目标**」移植进开发线库。库的
   `combat/HostileTargets` 口径由「敌对生物 ∪ 中立生物(宠物除外)」扩展为
   「… ∪ 会被激怒的可驯服动物(宠物除外)」，新增私有谓词 `isAngerableTamedMount`
   （`getOwner() == null` 且非已驯服 `TamableAnimal`，且 `Mob#getTarget() != null || LivingEntity#getLastHurtByMob() != null`）
   —— 覆盖原版**羊驼 / 行商羊驼**（会被激怒、可驯服，却没实现 `NeutralMob` ⇒ 此前在目标选择器里不可选）。
   **纯新增判定分支、不改既有分支语义** ⇒ 按补丁位发布，消费方无需改代码。内容与库 `1.0.5` **逐字等价**
   （`HostileTargets.java` 由 `4bea9e7` 整体 checkout 而来，blob 与 `4bea9e7^` 相同 ⇒ 零冲突移植）。
   ⇒ 开发线各线 `starengine_lib_version=2.0.0-SNAPSHOT.3`；⚠️ **封包线 `main` 仍为 `1.x`（当前 `1.0.5`）**，
   两线 pin 各自独立，不得互抄。
   沿革：`2.0.0-SNAPSHOT.2`（2026-09-26）= `VanillaMitigation` + 系数校准 + 相对下限（⚠️ 破坏性：删
   `CombatFormula.ARMOR_DIVISOR`）；`2.0.0-SNAPSHOT.1`（2026-09-26）= 骰战数值重构
   （`TargetCategory` / `TargetBattleStats` / `CombatFormula` / `DiceBattleResolver`）；
   `1.0.4` = 「稀有度等级 API」；`1.0.3`（2026-09-24，两批）= 「额外敌对判定」注入 seam
   （`ExtraHostileProbe` / `installExtraHostileProbe`，供本模组把**试验假人** `dummmmmmy` 声明为敌对目标，纯新增）
   + ⚠️ 敌对目标口径重写（`isHostile` 由「敌对生物 ∪ 已被激怒的中立生物」改为「敌对生物 ∪ 中立生物(宠物除外)」，
   **语义变更**，经用户 2026-09-24 裁决作**玩法口径特例**按补丁位发布）；`1.0.0` = 首个正式版。
   ⚠️ `1.0.2` 已提交但**从未推送、从未发布**（内容并入 `1.0.3`）；`1.0.1` 亦从未发布（内容并入 `1.0.0`）。
   **上游发布线沿革（`main` 线，仅作对照；本线只取其修复，不取其区间规则）**：
   - `1.0.12`（2026-10-05，**纯修正**）＝ `client/ActionBarManager` 在**两条 NeoForge 线**改为复刻原版
     `Gui#renderOverlayMessage` 的**动态 yShift**（读 NeoForge patch 成 public 的 `Gui.leftHeight` / `Gui.rightHeight`：
     `yShift = max(lh, rh) + (68 - 59)`、`y = guiHeight - max(yShift, 68)`）⇒ 修「有黄心（吸收心）/ 护甲 / 坐骑血
     把状态条堆高时 actionbar 与物品名提示重叠」；`forge-1.20.1` / `fabric-1.20.1` **保持固定 `guiHeight - 68`**
     （原版 1.20.1 无该机制 ⇒ **平台差异**）。本线已按同一实现移植（`2.0.0-SNAPSHOT.12`）。
   - `1.0.11`（2026-10-03）＝ `target/TargetType` 末尾追加 `NON_HOSTILE` + `combat/HostileTargets#isHostileMob`
     （本线库早已到位，无需再移植）。
   - `1.0.9` / `1.0.10` ＝ `combat/CreatureTargets` + `TargetType.CREATURE(_OR_RIVAL)`（本线亦已到位）。
   - ⚠️ `main` 线仍声明 `starengine_lib_version_range=[1.0.12,2.0)` —— **本线不抄该区间**（见上方第 3 条）。
   沿革：`1.0.0` = 库的**首个正式版**（2026-09-22 由快照终态 `1.0.0-SNAPSHOT.16` 规范化而来，库内 Java 源码
   零改动，产物名由 `…-1.0.0-SNAPSHOT.16.jar` 变为 `…-1.0.0.jar`）。
5. ⛔ **快照系列（`1.0.0-SNAPSHOT.*`）已终止，不受本契约保护**：那时相邻快照之间二进制不兼容且 `modId` 相同，
   消费方必须把下界**精确到序号**（历史口径与实测矩阵见各线 `gradle.properties` 注释与库 README §4.2）；
   **自 `1.0.0` 起不再需要精确序号**，`[1.0.12,2.0)` 一条即可。
6. ⚠️ **升级库的固定动作（缺一即断）**：① 库侧 bump `lib_version`/`mod_version` 并
   `./gradlew build publishToMavenLocal`（四平台同号）；② 本仓各线 `gradle.properties` 的
   `starengine_lib_version` 更新到新版本（**唯一的版本量**；自 2026-09-25 起已无区间可同步）；③ `.github/workflows/build.yml` 的库 `ref:`
   钉值改为库的**新提交 SHA**（该提交须已推送到远端，否则 CI 检不出）；④ 各线**重新构建**，让产物内的
   内嵌副本（`META-INF/jarjar/`）跟上新版本 —— 整合包里**不再**放独立库 jar（见第 7 条）；⑤ 三个
   `run/<子项目名>/mods` 仍各持一份**与引脚同版本**的库 jar（dev 的手工启动路径要用，`Start-*.bat` 会以
   exit 10 拒绝版本不一致的环境；forge 线必须是库仓库 `build/devlibs` 的 dev 形态）。
7. **库随产物内嵌（JarJar，2026-09-24 起，各线同口径）**：各线各把
   `starengine_lib-<平台>-<版本>.jar` 打进 `astral_dice` 产物（`neoforge-1.21.1` / `forge-1.20.1` / `neoforge-26.1.2`
   各线用 ModDevGradle 的 `jarJar` 配置，生成 `META-INF/jarjar/metadata.json` + `META-INF/jarjar/<库 jar>`；
   `fabric-1.20.1` 线用 Fabric Loom 的 `include` 配置，内嵌到 `META-INF/jars/`），理由 = **CurseForge / Modrinth 不收录纯库型工程**，库无法作为独立前置分发。
   - DSL **只写坐标**（`jarJar("…:${starengine_lib_version}")`，**不写 `version { }` 块**）：ModDevGradle 按
     「严格版本 → 需求版本 → 首选版本」的顺序取值，落到**需求版本** ⇒ `metadata.json` 的区间自动成为
     `[<starengine_lib_version>,)`（实测：有下界、无上界、`hasRestrictions()=true`），**没有手工同步点**；
     选择器在「同一库出现多份内嵌件」时仍能正常解析（该区间只在多候选时才被读取）。
   - `mods.toml` 对 `starengine_lib` 的 **required 依赖保留**：内嵌 jar 就是满足它的那个 mod。
   - ⚠️ **1.20.1 线内嵌的必须是生产 SRG 件**：`modImplementation` 只用于 dev 重映射，内嵌走**独立坐标**；
     实测内嵌件与 mavenLocal 生产件 md5 一致（SRG 成员名 64 处），devlibs 形态为 0 处 ⇒ 写错会把 Mojmap
     副本打进生产包。NeoForge 两线编译与生产同为 Mojmap，无此风险。
   - ⚠️ **独立 jar 会被优先采用**：FML 的 `JarJarSelector` 按 **modId** 识别同源件（NeoForge 的
     `JarInJarDependencyLocator.identifyMod` 返回 modId 拼接；Forge 1.20.1 同源实现），顶层 mod 列表里
     若已有同名 mod，内嵌副本被丢弃且只打一条 WARN ⇒ 更旧的独立 jar 会盖掉内嵌版本。各线的
     `pushToGame` 会在发现整合包内仍有独立库 jar 时告警（只告警，不阻断）。
   - 各线的 `pushToDevRun`（1.20.1 线为 `pushToRootBuild`）每次构建打印一行「内嵌前置自检」
     （内嵌件名 + version + range），作为「jarJar 配置失效」的回归护栏。
8. ⚠️ **推送整合包的分支白名单**：⚠️ **库侧已无此机制** —— 库仓 `build.gradle` 的 `pushToPack` / `packModsDir` / `packPushBranches` / `forcePackPush` 已于 **2026-09-24 整体移除**（库改 JarJar 内嵌、不再自行推整合包；旧文曾写「库侧 `packPushBranches` = [main]」，与实物不符，2026-10-06 已更正）；**仅本仓各线** `packPushBranches` = [multi-main]
    （本仓各线**此前是黑名单，已改白名单** ⇒ 新分支默认不推，不会误删整合包里的正式 jar；库侧因已移除推送机制，不再有对应配置）。

### neoforge-26.1.2 关键差异速记(相对 neoforge-1.21.1)

完整清单见 `docs/compat-26.1.2-neoforge.md`;以下 5 条是**踩过坑、必须照做**的硬约束:

1. **物品注册必须走 `registerItem(name, props -> new XxxItem(props…))`(2026-09-16 实测)**:26.1.2 起 `Item` 构造器经 `Item.Properties#itemIdOrThrow` 推导默认描述 id,而 `DeferredRegister.Items#register(String, Supplier)` **不注入 id** ⇒ 旧写法(`ITEMS.register(name, () -> new X(new Item.Properties()…))`)会在注册阶段直接
   `NullPointerException: Item id not set` 让模组加载失败。属性链一律挂在传入的 `props` 上;也**不要**用 `XxxItem::new` 方法引用形式(构造器带额外参数时 `p -> …` 链会被逗号截断)。
2. **数据生成是两段式,且两条运行的 `--output` 必须不同(2026-09-16 实测)**:26.1.2 **没有** `data` 运行类型,只有 `runClientData`(`GatherDataEvent.Client` → `assets/` 物品模型)与 `runServerData`(`GatherDataEvent.Server` → `data/` 配方/进度)。原版 `HashCache#purgeStaleAndWrite()` 会**删除输出根下不属于本次运行 provider 的一切文件**,故共用输出目录时**后跑的那次会清空前一次的全部产物**(实测 246 个物品模型 / 217 个 data 文件被互删)。本仓库因此用**双输出根**:`src/generated/resources`(server)+ `src/generated/clientResources`(client),两者都作为 `sourceSets.main.resources.srcDir`。改动资源后必须
   `gradlew :neoforge-26.1.2:runClientData :neoforge-26.1.2:runServerData` **两个任务一起跑**,且**禁止**把两者指向同一 `--output`。
3. **`GatherDataEvent` 在 26.1.2 是抽象类**:监听器必须注册在 `GatherDataEvent.Client` / `GatherDataEvent.Server` 上;注册到抽象父类会让模组构造期直接失败(`Cannot register listeners for abstract class …`)。客户端 provider(继承原版 `net.minecraft.client.data.models.ModelProvider`)与服务端 provider **必须分属两个类**,客户端那个还要加 `@EventBusSubscriber(value = Dist.CLIENT, …)`(服务端数据生成运行的 classpath 不含客户端类)。
4. **`@EventBusSubscriber` 只剩 `value()`/`modid()`**(`bus = Bus.MOD` 已删除);`ExistingFileHelper`、NeoForge 的 `client.model.generators.ItemModelProvider`、Parchment 的 26.1.x 数据**均不存在**;原版 `ModelProvider` 对重复登记**抛异常**(1.21.1 侧 `ModItemModelProvider` 里 `STAR_COIN` 重复登记在旧 API 下被静默覆盖,26.1.2 已删重复行)。
5. **Mixin 目标字符串不受编译器保护**:每次换 26.1.2.x 小版本都要按 `docs/compat-26.1.2-neoforge.md` §3 逐条对目标版本源码复核(已发现 `PiglinAi#isWearingGold→isWearingSafeArmor`、`Gui#renderEffects→extractEffects`、`EffectRenderingInventoryScreen→EffectsInInventory`;`MerchantOffer` 复制构造仍在,无需改)。该线**已删除** NeoForge 伤害容器泄漏修复 mixin(26.1.2 上游已修),该线**无 Iron's Spells 'n Spellbooks 联动**(上游无 26.1.x 构建)。
6. **26.1.2 的游戏内验证必须走本仓库 `scripts/test` 工具链,且已按 26.1.2 适配(2026-09-17 实跑 PASS)**:旧桌面工具（原 `computer_control` MCP / `dsh-computer-use` 插件；均已退役，当前用 `mcp__wincu__windows_computer_use_*`）的合成点击**进不去 GLFW 窗口**(实测主菜单点不动),键鼠注入只能用 `mt_inject`。五条已固化的事实:
   - **就绪判据**:26.1.2 **没有** `Total time to load game and open world was`;`mt_launch` 改用 `logged in with entity id` **且** `Loaded <N> advancements`(都取英文原版行,禁用本地化文案如「加入了游戏」)。
   - **探针运行时装装**:26.1.2 整合包**没有** KubeJS,由 `mt_env（已删除） mods --version 26.1.2` 从 KubeJS maven 拉 `kubejs-neoforge`(版本取 `gradle.properties:kubejs_version`,注意 maven 版本**不带** `+neoforge` 后缀)+ `rhino` + `better-advanced-tooltips`(后者是**硬前置**,即使只跑服务端;缺它 runServer 在 RegisterEvent 阶段 `NoClassDefFoundError`),缓存于 `temp/probe_mods/26.1.2/`;**`tiny-java-server` 是纯 Java 库,禁止放进 `run/mods`**(FML 会弹「不是有效的模组文件」并停在警告屏)。**不**把 KubeJS 写进 build.gradle 依赖(否则 datagen 也会装载它)。
   - **探针 API 形态**(详见 `compat-26.1.2-neoforge.md` §7.2):权限用 `permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)`;`Level#dimension` 在 Rhino 下是**属性**;**禁止**用 Curios `findFirstCurio(...)`(KubeJS 8 的 `ItemWrapper` 会按 `findFirstCurio(Item)` 重载解析并抛 `KubeRuntimeException`,**连 `guard` 都捕不到** ⇒ 读数全无)。
   - **Brigadier 的 `executes` 处理器必须返回 `int`(2026-09-17 实测)**:26.1.2 的 `Commands#performPrefixedCommand` 返回 **void**(1.21.1 返回 int),移植后的探针用 `execP()` 返回 `"rc=ok"`/`"ERR:…"` 字符串 ⇒ 凡是把该字符串 `return` 给 Brigadier 的处理器(如 `dumpState` 末尾的 `return rc;`)都会抛
     `dev.latvian.mods.rhino.EvaluatorException: Cannot convert rc=ok to int`,**该异常同样逃出 `guard`/`try-catch`**,日志里只有 Brigadier 一行 `threw an exception`,表现为该子命令**后续读数整段缺失**(实测 `APDUMP|LOCKRAW|` 永不出现)。移植时凡「命令体末尾 return 读数变量」都要改成 `return 1;`,读数只用于消息文本。
   - **命令注入的端到端延迟实测 > 2 秒(2026-09-22 实测定量,必须遵守)**:`inject_command` 走的是真实的「按 T 开聊天 → 输入 → 回车」,且探针命令自身也要耗时 ⇒ **「施放之后立刻再注入一条读数」这种用例,两条命令的真实间隔远大于 `wait` 里写的毫秒数**(实测:怪力侦探的落地保险冻结 = 40 tick = 2 秒,而 `signcast` 后写 `wait 600ms` 的 noAi 读数**已经是解冻后**的状态 ⇒ 真实间隔 > 2.5 秒)。⚠️ **凡是「窗口短于约 3 秒」的瞬态行为(冻结 / 无敌帧 / 短冷却 / 闪烁 / 刚落地那一帧),一律不能靠注入式读数取证**,必须让**服务端自己**在 tick 里采样并落盘:KubeJS `ServerEvents.tick` + `console.info`(输出进 `latest.log`,可被 `type=log,source=latest` 断言),持续时间用**采样器自持的 tick 计数器**计算 —— ⚠️ KubeJS 下 `entity.getUUID()` 与 `entity.level.getGameTime()` **都取不到**(实测分别退化成占位符 `idx0` 与 `0` ⇒ `dur` 恒 0)。范本 = `scripts/test/resources/kubejs/26.1.2/server_scripts/astral_bugfix_probe.js` 末尾的 `AP_FREEZE` 采样器(`ssspawn` 时登记被跟踪实体,读数 `dur=50` = 飞行 10 + 冻结 40)。
   - **`runData` 前必须移出 `run/neoforge-26.1.2/mods` 里的探针运行时**(KubeJS/Rhino/BAT):它们会与 `build/classes` 同载并干扰两段式数据生成,与「移出旧产物 jar」是同一类陷阱。
   - **优化类模组（ImmediatelyFast + ModernFix，2026-09-17 用户要求「进一步验证优化类模组兼容性」）**：由 `mt_env（已删除） mods --version 26.1.2` 从 Modrinth Maven 装 `immediatelyfast:adbrNJLm`（**1.15.3+26.1-neoforge**，纯客户端）与 `modernfix:j7EoxpYe`（**5.27.22+mc26.1.2**，两侧皆可），缓存 `temp/probe_mods/26.1.2/`。⚠️ **侧别不同、处理必须分开**：ImmediatelyFast 是 `client_only` ⇒ 已加入 `Invoke-MtEnvWorld` 的「纯客户端模组移出」名单（子串 `immediatelyfast`），生成世界后自动恢复（实测无 `.disabled` 残留）；ModernFix 两侧皆可 ⇒ 生成世界时保留（服务端也拿到启动期优化）。`mt_launch` 回显 `IMMEDIATELYFAST_LOADED` / `MODERNFIX_LOADED`（判据同样取**已加载列表行**里的括号 modId `(immediatelyfast)`/`(modernfix)`，避免把存档里的 `… -> MISSING` 误判成已加载）；这两条**不**做硬失败（与 Sodium/Iris 一致），但缺装载会给 WARN，避免「兼容性验证」静默地什么都没验证。**实测（2026-09-17，两个模组均已装载）**：`MIGRATION-SMOKE` 27/27、`PORTED-PROBE-SMOKE` 41/41、`CRAFT-SMOKE` 21/21、`SHADER-VISION` 11/11 **全 PASS**，无新增崩溃报告 ⇒ 与本模组、Sodium 0.9.1、Iris 1.11.4、Complementary 光影**无冲突**。⚠️ 换版本时注意 `Install-MtSpecList` 的**按族旧版本清理**（前缀必须按调用传入：`sodium-`/`iris-`、`immediatelyfast-`/`modernfix-`、`superflatworldnoslimes-`/`collective-`）——用一张全局前缀表会让「装史莱姆压制」那趟把刚装好的 Sodium/Iris 删掉（实测踩坑）。
   - **【测试环境硬性要求】必须装「Superflat World No Slimes」**(2026-09-17 用户要求,原话「否则因为超平坦世界生成的史莱姆会严重干扰测试流程」):测试世界是超平坦的,玩家常驻 y≈-60 且难度 EASY ⇒ y<40 的史莱姆区块持续刷怪,实测**同一位置 128 格内 103 只史莱姆**(mobs 总数 115);装上该模组后同样条件 **slimes=0**(mobs 14,EASY)——即压制的是史莱姆而**不是**整体刷怪,故不能用「关掉刷怪」代替。由 `mt_env（已删除） mods --version 26.1.2` 从 Modrinth Maven 装 `superflat-world-no-slimes`(`Onb8latt`,26.1.2-3.6)**及其 required 前置** `collective`(`iXqgYZEw`,26.1.2-8.32),缓存 `temp/probe_mods/26.1.2/`,与渲染栈同一套「尺寸 + sha1」幂等校验;两者都是**服务端/运行期**模组 ⇒ `mt_env world` 的「纯客户端模组移出」名单**不得**包含它们(文件名不含 imblocker/sodium/iris/embeddium/oculus 子串,天然安全)。`mt_launch` 在进入世界后做**硬闸门**:日志里没有已加载列表行 `(superflatworldnoslimes)` 即 `MT_LAUNCH: ERROR` 并拒绝继续(确需「无该模组」的对照实验时设 `MT_ALLOW_NO_SLIMEGUARD=1`,会留 WARN)。⚠️ **判据必须匹配带括号的 modId**:存档 `level.dat` 记着上次带这些模组跑过,缺失时 NeoForge 会打印 `<modId> (version X -> MISSING)`,只搜名字会把「缺失」误判成「已加载」(实测踩坑,那次把对照实验误报成 `SLIMEGUARD_LOADED=true`)。取证命令:`/astralprobe slimecheck <tag>` → `AP_<tag>_SLIME:slimes=n:mobs=m:radius=128:difficulty=…:y=…`(与 mobs/难度一并报出,避免「peaceful 或整体不刷怪」造成的假阴性)。
   - **玩家 bot（Carpet: NeoForged，2026-09-27 用户要求）**：单人测试世界此前**没有第二名真实玩家**（teru 降神只能用 FakePlayer 或「自身脚手架」）⇒ 引入 Carpet 的 `/player <name> spawn` 造**真 ServerPlayer** bot（进玩家列表、可被选为目标、可被 `/kill` 真实击杀）。装配**两条线机制不同**：1.21.1 由 `mt_env` 从 Modrinth Maven 装进 `run/neoforge-1.21.1/mods`；**1.20.1 由 `forge-1.20.1/build.gradle` 的 `modImplementation` 提供**（生产 SRG jar + SRG refmap 必须经 MDG 重映射，手工放 run/mods 会让 mixin 静默失效）；**26.1.2 不装**（用户裁决：该线用 Mojang 自带 bot 管理指令，后续再学）。`mt_launch` 对两条发布线做 **CARPET_LOADED 硬闸门**（`MT_ALLOW_NO_CARPET=1` 可放行对照实验）。探针命令（`terubot/teruequipbot/terublessreal/terucastreal/terureadreal/teruendreal/teruhitreal`）、用例 `scripts/test/cases/BOT-2P-<版本>.json` 与 6 条实测踩坑见文末《Carpet: NeoForged（玩家 bot / 双人联动测试）》段。
   - **【测试环境硬性要求】必须禁用生物 AI**（2026-09-18 用户裁决，原话「测试流程未禁用生物AI,这是严重失误。立即重新测试」）：此前工具链只有「进入世界后清场一次（`/kill @e[type=!player,distance=..128]`）＋ 探针靶子自设 `setNoAi(true)`」，**自然刷新的生物仍带 AI** —— 会主动接近/攻击/推挤玩家、投掷弹射物、踩压力板、引爆苦力怕，污染「世界级差值」读数（`self` 施放者 HP、`bolt_delta` 全局雷击计数、实体计数）甚至把玩家打死，属**流程缺陷**而非被测行为。落地：`scripts/test/resources/kubejs/<版本>/server_scripts/astral_test_noai.js`（由 `mt_env（已删除） kubejs` 同步到 `run/<子项目名>/kubejs/server_scripts/`，**改动需冷启动才生效**）—— 每 2 tick 横扫每个玩家周围 128 格内的 Mob 强制 `setNoAi(true)`（按 UUID 去重、幂等），并在 `EntityEvents.spawned` 上即时生效（新刷生物第一次行动前就被停住）。`mt_launch` 进入世界后做**硬闸门**：30 秒内须读到 `AP_NOAI:` 行且 `mobs == noai`，否则 `MT_LAUNCH: ERROR` 拒绝继续（确需带 AI 的对照实验时设 `MT_ALLOW_MOB_AI=1`，会留 WARN）。⚠️ **本闸门只禁 AI、不禁刷怪**：史莱姆由上一条的模组负责，**禁止**用 `/gamerule doMobSpawning false` 代替 —— 那会让 `/astralprobe slimecheck` 的对照读数恒为 0，把「刷怪压制」硬闸门变成假证。
     ⚠️ **【2026-09-19 实测缺陷：该闸门当前空转，绿灯不等于「AI 已禁用」】** 判据 `mobs == noai` 在 `mobs = 0` 时**恒真**，而实测该脚本的实体枚举**恒返回 0**：同一会话、同一半径下 `/astralprobe slimecheck` 读到 `mobs=83`，且在玩家 **20 格外**留住一只被标记的僵尸时心跳仍报 `mobs=0`（排除「半径算小一半」解释）；脚本本身零报错，成因疑为 `AABB.ofSize(p.position(), R, R, R)` 的口径与「异常被 `catch` 吞掉后静默 `continue`」（查询失败与「真没 Mob」不可区分）⇒ 正面对照行 `AP_NOAI_FORCED:` **从不出现**。**故引用该闸门绿灯时必须同时给出独立证据**：可靠判据 = **行为学** —— 召唤一只 Mob 后用原版 `/data get entity @e[tag=…,limit=1] Pos` 间隔读两次，**AI 已禁用时坐标逐字不变**（2026-09-19 实测：`[20.5,-60,0.5]` 的僵尸 25 秒内两次读数完全相同）。修法建议（枚举改用探针已验证的 `p.level.getEntitiesOfClass(MobClass, p.getBoundingBox().inflate(R))`；`catch` 改为吐 `AP_NOAI:ERR:…`；闸门要求窗口内至少一次 `mobs > 0` 采样）见 `scripts/test/TESTING-SPEC.md` 附录 A 同日条目。
7. **26.1.2 的 `items/*.json` 物品模型定义是硬需求**:1.21.4+ 起物品必须有模型定义文件 `assets/<ns>/items/<id>.json`(datagen 生成的 123 个由 `ModItemModelProvider` 负责);**非 `ModItems` 物品**(如帕秋莉手册 `astral_guide`)必须**手工**补一份 —— 缺失时客户端只在日志里留一行 `Missing item model for location …`,游戏照常运行,属「不崩但玩家可见」的静默回归(2026-09-17 实跑发现并修复)。
8. **Curios 15 的饰品栏尺寸只能经「槽位修饰符 → `update()`」改写,禁止直接 `getStacks().grow/shrink`(2026-09-17 实测崩服,必须遵守)**:1.21.1 用的是 `ICurioStacksHandler#grow/shrink`(由 `CurioStacksHandler` **同时**调整 `stacks` 与 `cosmeticStacks`);Curios 15 已把这两个方法从接口移除(只留在 `IDynamicStackHandler` 上),移植时若图省事写成
   `handler.getStacks().grow(n)`,**只改 `stackHandler`**,而 Curios 自身 tick 循环(`CuriosCommonEvents`,行 599)以 `getSlots()`(= `stackHandler` 尺寸)为循环上界、却**无保护地**读 `getCosmeticStacks().getStackInSlot(i)` ⇒ 两者不等时玩家每 tick 抛 `Slot 0 not in valid range - [0,0)` 并**崩服**(实测:装备 2★ 骰子使筹码栏 0→2 后立即崩);同一失配在**每次登录**还会让 `CurioInventory.loadInventoryConfiguration`(行 161/162,同样是 `getSlots()` 上界 + 读 cosmetic)抛同错,表现为 `Couldn't place player in world`、玩家弹回主菜单(工具链看着像 `MT_preflight-op: ERROR` 卡住),且**该存档此后每次登录都崩**——修代码救不回来,只能删 `saves/<world>/players/data/<uuid>.dat(.dat_old)`(26.1.2 玩家数据在 `players/data/`,不是旧版 `playerdata/`;地形与 `level.dat` 不动)。
   正确写法(`DiceCurioItem#applySlotCount`):`removeModifier(id)` → **`addPermanentModifier`**(new `AttributeModifier(id, target, Operation.ADD_VALUE)`;它内部先 `addTransientModifier`(会 `flagUpdate()`)再登记到 `persistentModifiers`)→ `handler.update()`(`CuriosCommonEvents` 同级的 `CurioStacksHandler#update()` 会按 `baseSize + Σ ADD_VALUE` 重算并调用私有 `resize()`,`resize()` 同步 `stacks`/`cosmeticStacks`/`renderHandler`/`activeStates`);**归零时也要保留 0 值修饰符**(移除后无修饰符可 `flagUpdate`,尺寸会停在旧值)。`getSlots()` 的取值只由 `baseSize + 修饰符` 决定,故**直接改 NBT/直接 grow 都会被下一次 `update()` 抹掉或造成失配**。用 permanent 而非 transient 的理由:存档里带 `PermanentModifiers`(`CurioStacksHandler#deserialize` 逐条 `addPermanentModifier`),登录第一刻槽数即目标值,不必等 `curioTick` 20 tick 补回、也不让登录迁移看到新旧槽数不一致。
   ⚠️ **【已修复(2026-09-17,用户裁决采用 ①自管迁移 + ③上游补丁)】26.1.2 上筹码在重登后被移出栏位 = Curios 15 的登录迁移只搬「数据包原始尺寸」内的槽位,而本模组 chip 槽的原始尺寸是 0**(2026-09-17 取得源码级 + 实测双证据;源码 = Curios 26.1.2 分支 8f2f132(15.0.0),已 clone 到本地 temp/curios_src):
   - **机制**:`CurioInventory#loadInventoryConfiguration()`(每次进入世界由 `OnDatapackSyncEvent` 触发)先 `createDefaultInventory()` 造一批**新** `CurioStacksHandler`,再逐槽搬移旧内容;搬移循环的上界是 `curioStacksHandler.getSlots()`,而 `CurioStacksHandler#getSlots()` → `update()` 首行是 `if (this.dataLoaded)`,且 `setDataLoaded()` 只在**整个方法末尾**(行 206)才调用 ⇒ 循环期间 `getSlots()` 返回的是**构造函数里那个原始 `stackHandler` 尺寸**(= 数据包 base size),与刚 `copyModifiers()` 复制过来的修饰符**无关**。本模组 chip 槽数据包写死 `"size": 0`(`SlotType.Builder` 只在 size **缺省**时才默认 1,显式 0 就是 0),尺寸完全由骰子的 permanent 修饰符给出 ⇒ 循环上界 `min(0, 旧尺寸)` = **0**,**一次都不搬**;紧接的 `while (index < 旧尺寸)` 把槽内物品全部塞进 `invalidStacks`(行 160-164),再由 `CurioInventoryCapability#handleInvalidStacks()` → `ItemHandlerHelper.giveItemToPlayer()` **交还玩家背包**。
   - **实测证据**(插桩 + 探针,均只读):`AP_CURIOTRACE||SYNC_BEFORE|…|chipSlots=2|chipBase=0|chipMods=[astral_dice:chip_slots=2.0:ADD_VALUE]|chipStacks=[0:astral_dice:flashlight_chipx1,…]` → 迁移期间**只出现 `slot=dice` 的 `CAN_EQUIP`,没有任何 `slot=chip` 的校验调用**(⇒ 搬运循环根本没执行,不是校验器/标签挡下;同一批证据里 `stackIsStackValid=true`、`inChipTag=true`、`itemSlotTypes=[chip,curio]`)→ `SYNC_AFTER|chipSlots=4|chipMods=[astral_dice:chip_slots=2.0,curios:size_shift=2.0]|chipStacks=[0:empty,1:empty,2:empty,3:empty]`,同时 `invChips=[2:astral_dice:flashlight_chipx1]`、`offhand=empty`、`groundChips=[]` ⇒ **物品既没掉地上也没被销毁,而是进了玩家背包 2 号位**(与「不丢」的旧结论一致;但旧结论「槽位数仍正确」是**错的**)。
   - **同源副作用(尺寸瞬变)**:`defaultSize` 在 `copyModifiers()` **之前**读取(行 121)⇒ `旧尺寸(2) != 数据包尺寸(0)` 又补一个 `curios:size_shift=+2`(行 125-129),登录瞬间筹码栏变 **4** 格;随后 Curios 自己的每 tick 清理 `CuriosCommonEvents:613 clearCachedSlotModifiers()`(删 `curios:size_shift`,`CurioInventoryCapability:636`)把它抹掉,几 tick 后回到 2(插桩 4→2 完整可见)⇒ 玩家在登录瞬间会看到筹码栏多两格。
   - **本模组侧还有一条独立弹出路径(本轮新发现)**:插桩记录到迁移当拍 `NOTE|applySlotCount|target=0`(迁移期间骰子槽内容短暂为空 ⇒ `DiceTierRegistry.get()` 为 null ⇒ 目标 0)⇒ `setSlotCount` 走「防御式收缩」把 chip 栏**缩到 0**;若此刻槽内有筹码,`resize() → loseStacks()` 会把它一并交给背包。⇒ 26.1.2 上「筹码掉出」有**两条**成因,修复必须一起处理。
   - **候选修法(已裁决:采用 ① 自管迁移 + ③ 上游补丁(2026-09-17,已落地))**:①**自管迁移(stash & restore,推荐)**——在 `OnDatapackSyncEvent` 的 `HIGHEST` 把 chip 槽内容快照并清空(Curios 迁移因此看不到任何待搬出物品),在 `LOWEST`(Curios 之后)按骰子重算尺寸再把快照放回,并给 `curioTick` 加「迁移窗口内不得收缩」保护(保持 base 0 的现有设计,且覆盖槽位 1..N);②**数据包 base 改 1**——最小改动,但 Curios 只搬 base 尺寸内的槽位 ⇒ 槽位 1..N 的筹码仍会回背包,且老存档 BaseSize=0 会引入 size_shift 补偿差;③**上游修复**——`loadInventoryConfiguration` 的搬移上界应取「复制修饰符后的尺寸」(或先 `setDataLoaded()`),本模组侧再用 ① 兜底。
   - 复现/取证全文见 `docs/compat-26.1.2-neoforge.md` §7.6 与用例 `CHIP-RELOG-A/B-26.1.2`(两条用例现已全绿,见下方「验证」);定位期用的只读插桩(已在定位完成后删除)见 `debug/CurioSlotTrace`(`AP_CURIOTRACE|` 前缀,开发环境默认开、生产默认关、`-Dastral_dice.curioTrace=true` 可强开;只读、不抛异常、不改任何状态);探针新增只读命令 `/astralprobe invdump <tag>`(报主物品栏 + 副手 + 地面掉落物里的筹码)。⚠️ 探针 `equipslot` 是**直接写栏位、绕过校验**,测筹码必须用 `curios:chip` 标签内的物品(用 `blank_chip` 这类材料会造出假缺陷)。
    - **①已实现(产品侧兜底)**:`event/ChipSlotMigrationHandler` —— `OnDatapackSyncEvent` **HIGHEST**(先于 Curios 的 NORMAL 处理器)把 chip 槽(功能槽 + 装饰槽)内容快照为 `ItemStack#copy()` 并**清空**(Curios 的搬移因此既看不到待搬出物品、也不会塞进 `invalidStacks`);**LOWEST**(晚于 Curios)先 `DiceCurioItem.refreshChipSlotCount(player)` 按当前骰子重算尺寸、再按**原索引**放回;放不下或不再通过校验的交还玩家背包,**绝不静默丢弃**;快照取在清空之前、恢复按索引覆盖写、残留快照在下次 HIGHEST 先交还玩家 ⇒ 不复制也不丢失;整段 try/catch(Throwable) 只记日志,绝不让登录失败。配套:`setSlotCount` 的非强制分支不再在「目标瞬时读成 0」时收缩,而是把目标**抬到「最靠后的非空槽位 + 1」**(根除第二条弹出路径,无需额外的迁移窗口标记)。
    - **③已实现(上游)**:`temp/curios_src` 分支 `fix/26.1.2-loadinv-size`(提交 `9704c4c`)——在 `copyModifiers()` 之后、读取 `defaultSize` 之前调用 `setDataLoaded()`,并把 `defaultSize` 的读取移到 `copyModifiers()` 之后(后者同时修掉 `size_shift` 与已复制修饰符的重复计算);补丁 `temp/curios-fix-26.1.2-loadinv-size.patch`,缺陷报告 + 推送/PR 命令见 `docs/upstream/curios-26.1.2-loadinventoryconfiguration.md`(本机无 token/gh,**未推送**)。
    - **验证(不含插桩的最终口径)**:`CHIP-RELOG-A-26.1.2`(21/21 PASS:装 2★ 骰子 → 0 号位 `flashlight_chip`、**1 号位 `cutter_chip`** → `readstate RB1` 断言 `chipSlots=2:chipCosmetic=2:chipItems=[0:…,1:…]` → `saveall`)→ `mt（已删除） --phase stop --force`(保留存档)→ `mt（已删除） --phase launch` → `CHIP-RELOG-B-26.1.2`(**10/10 PASS**:尺寸 2/2、0/1 号位筹码都在、无异常行、无新增崩溃报告)⇒ 两个槽位跨重登完整留存。插桩 `debug/CurioSlotTrace` 已在定位完成后按用户要求**移除**,判据全部改由用例断言给出;`readstate` 增补 `chipItems=[索引:id,…]`,`equipslotat` 支持往指定索引写入。
     - **该两阶段用例必须走分阶段入口(2026-09-18 实测踩坑)**:`--phase env` → `--phase launch` → `--phase cases --case …-A` → `--phase stop` → `--phase launch` → `--phase cases --case …-B`;**不得**用 `mt（已删除） --case CHIP-RELOG-A-…`(全流程)跑 A —— 全流程退出清理会带 `--purge-saves` 把刚 `saveall` 的存档清掉,随后的 `--phase launch` 直接 `MT_launch: BLOCKED — 测试世界不存在`。
     - **本线不做「值未变就早退」的尺寸写入优化(2026-09-18 实测,勿回退)**:1.21.1/1.20.1 侧的 `applySlotCount` 在「修饰符值未变且 `getSlots()` 已等于目标」时直接返回;本线**必须无条件写**(`removeModifier` → `addPermanentModifier` → `update()`)。原因:实测经 `/curios reset` 重建后的 chip handler 会进入「修饰符已写入(`mods=[astral_dice:chip_slots=2]`)但 `getStacks().getSlots()`/`getSlots()` 停在 0」的失配态(`adds` 与 `mods` 一致、`base=0`),此时只有再写一次(→ `flagUpdate()` → `update()` → `resize()`)才能拉回一致;早退会把失配**永久冻结**在该会话里。
     - **上游限制:Curios 15 上 `/curios reset` 之后该会话的槽位尺寸不再增长(2026-09-18 实测)**:复位后 `getSlots()` 恒 0、`putInSlot` 报 `slot_overflow:chip:0`,即使重装骰子并写入目标修饰符也不恢复(属上游 Curios 缺陷,非本模组缺陷;疑与 `CurioInventory#init()` 的重建路径有关)。⇒ **本线禁止用 `/curios reset` 做用例基线**(1.21.1/1.20.1 可以,发布线用例 `CHIP-EQUIP-1.21.1/-1.20.1` 正是用它确定化);需要干净基线时用「清空 dice 栏 + `--purge-saves` 后的全新世界」。探针 `/astralprobe chipreset` 仅保留作取证。
     - **本线的「装备即生效」判据是时序而非修饰符归属(2026-09-18)**:本线测试脚手架 `applyChipSlotCount` 与产品 `applySlotCount` **共用同一个修饰符 id**(`astral_dice:chip_slots`),故 `mods=[…]` 在 `onEquip` 参数误用修复前后相同、不具区分度。判据改用探针 `/astralprobe chiptiming <item> <tag>`:等 `tickCount % 20 == 1`(该 tick 的 `curioTick` 维护刚过、下一次在 19 tick 之后)才写 dice 栏,再在 +2 tick 与 +22 tick 各读一次 ⇒ 修复后 `AP_*_T2` 已是 2 格,修复前该相位下必为 0 格(用例 `CHIP-EQUIP-26.1.2`)。
9. **数据包格式随 26.1 变了三处(2026-09-17 实测,配方因此曾静默全灭)**:
   - **配方 ingredient 必须写成字符串**。26.1 起 vanilla ingredient = `"minecraft:dirt"`(物品)/`"#c:ingots"`(标签);带 `neoforge:ingredient_type` 的对象才表示**自定义** ingredient(见 NeoForge 26.1 文档 Resources/Server/Recipes/Ingredients)。1.21.1 的 `{"item":"X"}` / `{"tag":"T"}` 在 26.1 **解析失败** ⇒ 整份配方文件被丢弃、**只在日志留一行 `Couldn't parse data file …`**(不崩、不影响启动,极易漏)。本仓 13 份手写配方(12 张骰子升级 + 手册)已改写;datagen 侧(`ShapedRecipeBuilder`/`ShapelessRecipeBuilder`)本就产出字符串形式,**无需改**。**判据**:`RecipeManager#getRecipes()` 里 `astral_dice:` 命名空间的配方数必须等于磁盘上 `data/astral_dice/recipe/*.json` 的文件数(2026-09-19 复核并更新:**26.1.2 = 122** = 生成 **109** + 手写 **13**;对照 **1.21.1 = 123** = 生成 109 + 手写 14,差的这 1 份是**已按平台差异删除**的 `suspicious_stew.json`——见下一条;forge-1.20.1 侧手写配方在 `data/astral_dice/recipes/`(**复数**目录名,1.20.1 布局),共 14 份)。**注意这条数会随内容变化**:2026-09-19 移植「游戏大师(ren)立牌」时新增 `ren_sign` 生成配方,26.1.2 的生成数由 108 → **109** ⇒ 旧文里的「121 = 生成 108 + 手写 13」已过期。凡改配方都请同步 `scripts/test/cases/CRAFT-SMOKE-26.1.2.json` 的 `AP_RC1_RC_MOD` 期望值,并在该用例 note 里写清算式(生成 N + 手写 M = 总数),避免变成魔法数字。
   - **`data/neoforge/loot_modifiers/global_loot_modifiers.json` 索引已废除**:26.1 的 `LootModifierManager` 是扫描目录的 `SimpleJsonResourceReloadListener`(FOLDER=`loot_modifiers`,类里**没有** `global_loot_modifiers`/`entries`/`replace` 字面量)⇒ 旧的索引文件会被**当成一个 GLM 去解析**并报 `No key type in MapLike[{"replace":false,"entries":[…]}]`。**必须删除该索引文件**,14 个 `data/astral_dice/loot_modifiers/*.json` 仍会被自动扫描加载。
   - **`minecraft:crafting_special_suspiciousstew` 序列化器已不存在**:26.1 把「特殊合成」全部数据化(vanilla 现以 `suspicious_stew_from_<花>` 的 shapeless 配方 + 结果组件 `minecraft:suspicious_stew_effects` 表达)⇒ 旧的 special 配方文件及其配方解锁 advancement 一并删除。
10. **26.1.2 新增「长矛」已纳入骰神赐福的近战武器判定(2026-09-17)**:26.1.2 新增 7 种长矛(木/石/铜/铁/金/钻石/下界合金),**没有独立物品类**,是 `Item.Properties#spear(...)` 参数化的普通 `Item`,故只能按 vanilla 物品标签 `net.minecraft.tags.ItemTags.SPEARS`(=`minecraft:spears`,7 项)判定;`DiceCombatEvents#isMeleeWeaponAttack` 现为「剑标签 + **长矛标签** + `AxeItem` + `MaceItem` + `TridentItem`」。用标签而非逐个 Item,可自动覆盖后续新增与其它模组的长矛。⚠️ 该判定只在 26.1.2 线存在(`ItemTags.SPEARS` 是 26.1.2 才有的常量),**不得**回移到 1.21.1/1.20.1 线。⛔ **本条描述的「白名单 = 剑/长矛标签 + `AxeItem`/`MaceItem`/`TridentItem` 类名」已三次作废**(2026-09-30 改黑名单 → 2026-10-03 一度改物品标签白名单 → 同日回退黑名单) —— 现行口径见下方「近战武器攻击判定…= **黑名单**」红线;此处仅保留「`ItemTags.SPEARS` 只在 26.1.2 存在」这一仍然成立的事实。
11. **26.1.2 已接入前置库 starengine_lib(2026-09-17)**:该线原为「完全未接入库」的独立移植线,现与另两线一致消费库 —— `gradle.properties` 新增 `starengine_lib_version=1.0.0-SNAPSHOT.5` / `starengine_lib_group` / `starengine_lib_version_range=[1.0.0-SNAPSHOT.5,2.0)`;`build.gradle` 首位 `mavenLocal()` + `implementation "${starengine_lib_group}:starengine_lib-neoforge-26.1.2:${starengine_lib_version}"` + `generateModMetadata` 增模板占位符;`neoforge.mods.toml` 增 `starengine_lib` required 段。**库已提供的 26 个同名类已删本地副本并改指库包**(18 个 `effect/*Effect`、`client/ClientDamageNumbers`|`ActionBarManager`、`component/GameplayConstants`、`event/AmethystDiceHandler`|`EventTargetCollector`|`ModEffectRemoval`|`SignActiveTriggeredEvent`、`item/BossEntityUtil`);配置缝改为 `GameplayConstants.applyConfig(ModCommonConfig.snapshot())`(库不读配置文件)。**该线原有的本地重复类 `effect/ReadyEffect` 已于 2026-09-19 删除**（⛔ 原文「唯一保留的本地副本是 `effect/ReadyEffect`…该线的旧「待命等待器」机制与 **33 个**效果注册**行为未变**」**已过期，就地更正**）—— 「立牌主动前置门控收口」移植把该线的立牌主动改成发布线同款形态（`BaseSignItem.handleUse` 由 `abstract` 改为「默认实现 + WARN」、删 `isSkillWaiting`/`tickSignReadyTimeout` 及其调用点），随该机制存在的本地 `ReadyEffect` 与 `ModEffects` 的 `haiqing_ready`/`bonnie_ready`/`moses_ready` 三处注册**一并删除**：效果注册 **33 → 32**、id 集合与两个发布线逐项一致；同时删掉仅该线多出的 3 个 `effect.astral_dice.*_ready` lang 键与 3 张 `mob_effect/*_ready.png`（lang **686 → 683**、`textures/mob_effect/` **35 → 32**）。该线现**无**任何「库已删而本地保留」的重复类；`KNOWN-ISSUES` **KI-M5②** 已随之标记**关闭**（其中「禁止删本地副本」一条失效，另三条库侧政策仍适用）。取证见 `scripts/test/TESTING-SPEC.md` 续 18。**库版本沿革（2026-09-19 补记）**：该线的 `starengine_lib_version` 已随批次提升过多次（上文的 `.5` 只是 2026-09-17 接入时的值）—— 充能封顶批次升到 `.11`，`allow_firearm_damage` 批次升到 **`.12`**。⛔ **该段「两条发布线为 `.12`、26.1.2 钉 `.11`」的描述已过期（2026-09-22 更正）**：各线现**同钉 `1.0.0`**（库的首个正式版，由快照终态 `.16` 规范化而来、库内 Java 源码零改动），26.1.2 亦已于 2026-09-17 接入库 ⇒ 各线的库接入状态完全一致。各线的 `starengine_lib_version` 与区间下限一贯**同批同步**；自 `1.0.0` 起库侧另立有**兼容性契约**（见上方「### 前置库 starengine_lib 的版本与兼容性契约」）。
12. **gamerule 族的存放位置与命名随 26.1 全变(2026-09-19 实测,踩过一次假失败)**:① **键名一律 snake_case** —— `naturalRegeneration` → `natural_health_regeneration`、`keepInventory` → `keep_inventory`;`doFireTick` **已被删除**,火势改由整数规则 `fire_spread_radius_around_player`(置 **0** 即等价于旧的 `doFireTick=false`;原版 datafix `GameRuleRegistryFix` 就是这么折算的)表达。⇒ 旧名在 26.1.2 上被 Brigadier **静默拒绝**,`CARD-SELECTOR-26.1.2` 的 4 条 HP 基线断言因此假失败(`naturalRegeneration false` 未生效、自然回血照常,`FoodData` 的分数回血让血量出现 `17.3` 这类小数;修用例、产品未动,复跑后与 1.21.1 读数逐条相同);探针里凡执行该族的命令都按此映射(1.20.1/1.21.1 用 `doFireTick false`,26.1.2 用 `fire_spread_radius_around_player 0`)。② **存储位置**改为 `saves/<world>/data/minecraft/game_rules.dat`(gzip NBT,键带 `minecraft:` 前缀、布尔值是 **TAG_Byte** 0/1 而非旧版 TAG_String),**不再放在 `level.dat` 里**(26.1.2 的 file fix `LevelDatToSavedDataFileFix` 只认 `level.dat` 的 `game_rules` 键,不认旧版 `GameRules`)。⇒ 该线的环境写入一律走该文件(`mt_env（已删除）` 的 `Get/Read/Test/Set-MtGameRule*File` 系列;只有 26.1.2 分支会写它,另两线的 `level.dat` 路径与文案逐字不变),且**必须从真实文件读回复核**(读回通过才回显 `MT_WORLD: keepInventory 落地于 …game_rules.dat`),禁止「写进去再读自己刚写的数据」式的自我复核。引用 gamerule 读数时**必须写明观测时刻**——`mt_env world` 重建世界会把规则恢复默认。⚠️ 相关未决项:`AGENTS` 要求的 `mobGriefing=false` 目前**没有代码执行方**(详见 `TESTING-SPEC.md` 续 21),当前靠 2026-09-18 的 noai 硬闸门与本模组用例自带的取证前清理覆盖。

7. **原版类的包结构调整(2026-09-30 实测)**:26.1.2 把部分怪物类**拆进了子包** —— `Zombie` / `ZombifiedPiglin` / `Husk` / `Drowned` / `ZombieVillager` 位于 `net.minecraft.world.entity.monster.**zombie**`(1.21.1 是 `monster.Zombie`);`Piglin` / `PiglinBrute` / `AbstractPiglin` 仍在 `monster.piglin`,`EnderMan` 仍在 `monster`。⚠️ **另有 `WitherSkeleton` 位于 `monster.**skeleton**`**(1.21.1 / 1.20.1 均为 `monster.WitherSkeleton`)—— 与 zombie 拆包同类,2026-09-30 引入「凋灵骷髅 5% 掉星盘」档位时实测踩到;`Ghast` / `Guardian` / `ElderGuardian` 各线均仍在 `monster`。照抄 1.21.1 的 import 会以「找不到符号」编译失败(实测 `event/LootInjectionHandler` 引入僵尸猪灵/猪灵判定,以及其后引入凋灵骷髅判定时两度踩到)。

## 版本优先级与跨线移植纪律（2026-11-11 用户裁决重新划级）— 必须遵守

> ⚠️ **本节是「哪条线先改、改完怎么传」的唯一权威口径**；与旧文冲突时以本节为准。
> ⛔ 旧口径（「P0 两线 / P1 三线」「三条生产线同批实施（含 26.1.2）」「四线同号」）**全部作废**，沿革见第五节。

### 一、两级优先模型

| 优先级 | 子项目 | 更新时序 | 一致性要求 |
|---|---|---|---|
| **P0 最高** | `forge-1.20.1` · `neoforge-1.21.1`（**基准线**） · `neoforge-26.1.2` | 任何功能 / 修复 / 平衡 / 文案改动**先落这三条线**，并**优先于 P1 落地**；三线同处一个提交批次 | 三者必须**功能一致**（逐项对等）；差异只能来自第二节「三类合理差异」，且**必须逐条登记** |
| **P1** | `fabric-1.20.1`（向下移植）· `fabric-1.21.1`（同版本跨加载器） | ⛔ **不得擅自向 P1 落盘**：只有 P0 三线落盘无误、且经过**详尽测试**之后，**由用户裁决**才可向 P1 落盘；P1 的验收与对外发布同样须用户逐次点名 | 各自对照**基准线 `neoforge-1.21.1`** 逐项对等；平台 / 版本差异逐条登记；⚠️ 缺联动模组的线按第三节口径排除 |

- **基准线 = `neoforge-1.21.1`**：一切功能面的差异判定以它为基准。`forge-1.20.1` 与 `neoforge-26.1.2` 是 P0 同侪（功能面与基准线一致，MC 版本差异另计）。
- **移植方向**：`neoforge-26.1.2` = **向上**（1.21.1 → 26.1.2，现为 P0）；`fabric-1.20.1` = **向下**（MC 1.20.1）；`fabric-1.21.1` = 同版本跨加载器（MC 1.21.1）。
- **fabric 的代码蓝本**：`fabric-1.20.1` 优先取 `forge-1.20.1`（同为 MC 1.20.1），凡 forge 已实现的功能照搬 forge 对应文件 + 固定平台替换；`fabric-1.21.1` 取 `neoforge-1.21.1`（同为 MC 1.21.1）。⚠️ **但「整文件照搬」只适用于平台中性文件** —— 平台敏感类（含已裁决差异或本线独有内容）**必须逐段局部改**。
- **P0 内部的落地时序（2026-10-12 用户裁决，2026-11-11 划级后扩为三线）**：`neoforge-1.21.1`（基准线）的实现**派子代理编写**（主 Agent 不亲自写代码），先经 `review-agent` 子代理复核、再由**另一个独立子代理做功能审查**，**确认无误后**才派子代理分别做 `forge-1.20.1` 与 `neoforge-26.1.2` 的移植；每条移植线再走 `review-agent` 子代理复核 + 另一个独立子代理功能审查；三线最终仍同处一个提交批次（功能对等），但**实施有先后顺序**，不允许「三线并行各写一遍」。

### 二、P0 内部允许的三类差异（其余一律要求对等）

| # | 类别 | 判据 | 示例 |
|---|---|---|---|
| ① | **游戏版本差异** | MC 版本存废的原版 API / 物品 / 效果 | `MaceItem` / `Items.MACE`（1.21 新增）；`MobEffects.{WIND_CHARGED,WEAVING,OOZING,INFESTED,RAID_OMEN,TRIAL_OMEN}`（1.21 新增）；`ItemTags.SPEARS`（26.1.2 才有） |
| ② | **平台差异** | 加载器（Forge ↔ NeoForge ↔ Fabric）机制 | 事件系统、注册 API、Capability ↔ 附件、datagen 事件、GUI 渲染入口、Curios ↔ Trinkets |
| ③ | **联动模组本身差异** | 某线装 / 未装某模组，或其注册名不同 | 1.20.1 神秘遗物注册名 = `enigmaticlegacy:` 而非 `enigmaticlegacyplus:`；26.1.2 无 Iron's Spells |

### 三、联动口径（P0 的 `neoforge-26.1.2` 与 P1 两线）

- **平台不存在该模组 ⇒ 该线该联动整体移除**（数据包、lang 键、手册条目、伤害类型 key、tooltip 分支一并删除）：
  - `neoforge-26.1.2`：**Iron's Spells 'n Spellbooks 与神秘遗物+（`enigmaticlegacyplus`）均已移除**（2026-10-04 二次清理，口径无例外）；
  - `fabric-1.20.1`：**Iron's Spells 'n Spellbooks 与神秘遗物均已移除**；
  - `fabric-1.21.1`：**Iron's Spells 'n Spellbooks 与神秘遗物+ 均未移植**（2026-11-05 现状）；饰品后端**只做 Trinkets**，`Accessories` 与 `Accessories Compatibility Layer` 已写入 `fabric.mod.json` 的 `breaks` 段。
- **平台存在的模组联动一律保留**：`patchouli` / `waystones` / `curios`（P0 三线）/ `bountiful` / `trinkets`（fabric 两线）/ **Modern UI**（**各线均已适配**：P0 与 fabric 走 `RenderTooltipEvent.Color` 方案；26.1.2 平台只提供 `RenderTooltipEvent.Texture`、无颜色事件 ⇒ 改为对接 Modern UI 自身的 `TooltipRenderer#sStrokeColor`，见 `client/ModernUITooltipCompat`）。

### 四、逐项对照清单（移植作业索引）

| 线 | 优先级 | 功能差异清单 | 平台独有待解决问题清单 |
|---|---|---|---|
| `neoforge-1.21.1` | P0（**基准**） | —（差异以此为基准） | `KNOWN-ISSUES.md` §2~§8 |
| `forge-1.20.1` | P0 | `docs/compat-1.20.1-forge.md` §1~§9 | 同文件 §9 + `KNOWN-ISSUES.md` `KI-9` |
| `neoforge-26.1.2` | P0 | `docs/compat-26.1.2-neoforge.md` + 本文「neoforge-26.1.2 关键差异速记」 | 同文件 §8「尚未完成 / 已知缺口」 |
| `fabric-1.21.1` | P1 | `docs/features/fabric-1211-live-test-plan.md`（移植与测试相位）+ `porting/fabric-1.20.1/FABRIC-DIFFS.md`（同族差异） | 同上文件的「未收口」小节 + `KNOWN-ISSUES.md` |
| `fabric-1.20.1` | P1 | **`porting/fabric-1.20.1/FABRIC-DIFFS.md`**（专项清单） | 同文件 §4 + `KNOWN-ISSUES.md` §9（KI-F*）+ §1.1（`KI-E3` 已于 2026-10-04 闭环） |

> ⚠️ `docs/` **自 2026-10-01 起已纳入版本库**（`.gitignore` 的 `docs/` 排除条目已移除，提交 `d73cf841`） ⇒ 清单的可版本化载体**同时在 `porting/` 下**（下两行的 `porting/` 总分表为权威）：
> **`porting/CROSS-VERSION-DIFFS.md`**（全量表：优先级 / 差异项 / 待解决问题）+ **`porting/fabric-1.20.1/FABRIC-DIFFS.md`**（Fabric 专项）。
> 移植作业的固定收尾动作见 `porting/CROSS-VERSION-DIFFS.md` §5。

### 五、沿革（勿删）

- **2026-09-19 裁决**：26.1.2 纳入主线，「同步修改」约束当时全部生产线（26.1.2 不是低优先级移植线）。**⛔ 已于 2026-10-04 作废**。
- **2026-09-29 裁决**：fabric 为移植线，不在「同批实施」约束内（其九项边界见「多版本子项目矩阵」节）。**仍有效**（fabric 两线现为 P1）。
- **2026-10-04 裁决（已被 2026-11-05 取代）**：划级为 **P0 = `neoforge-1.21.1` + `forge-1.20.1`**、**P1 = `neoforge-26.1.2` + `fabric-1.20.1`**（待 P0 完成后分别向上 / 向下移植）；P1 中缺联动模组的线按「平台存在性」排除不存在的联动，**无例外**。
- **2026-10-29 裁决（P1 批次搁置）**：P1 两线**暂设为搁置线** —— 批次只完成 P0 两线（`neoforge-1.21.1` + `forge-1.20.1`，构建与守门照旧）；P1 的代码与资源可以随批落盘，但**不构建、不验证、不发布**。**⚠️ 本条关于「P1 可随批落盘」的部分由 2026-11-05 裁决收紧为「须用户裁决」。**
- **2026-11-05 裁决（已被 2026-11-11 取代）**：**P0 = `forge-1.20.1` + `neoforge-1.21.1`**；**P1 = `fabric-1.20.1` + `fabric-1.21.1` + `neoforge-26.1.2`** —— 只有 P0 新功能落盘无误且经过**详尽测试**后，**由用户裁决**才可向 P1 落盘。
- **2026-11-11 裁决（现行，取代 2026-11-05 的划级）**：**P0 = `forge-1.20.1` + `neoforge-1.21.1` + `neoforge-26.1.2`**；**P1 = `fabric-1.20.1` + `fabric-1.21.1`**。理由：forge / neoforge 的实现方式更接近，fabric 平台差异较大。26.1.2 从 P1 调回 P0；fabric 两线仍为 P1。旧「P0 两线 / P1 三线」口径全部作废。

## 平衡性红线（2026-10-04 用户裁决）— 必须遵守

🚨 **不得存在任何影响平衡性的问题。凡影响玩法或平衡性的问题，一律定性为恶性 BUG（FATAL 级），
严禁出现在生产版本中；此类问题必须修复，不得以任何形式妥协或退让。**

- **适用范围**：任何**可被玩家重复利用**的资源 / 数值增益路径 —— 无限刷血、无限刷牌 / 刷物品、
  反复领取奖励、因**重登 / 切维度 / 重载 / 反复装卸**而重复触发的收益，以及任何使既有数值口径失真的实现。
- **定性升级**：该类问题**不得**按「设计取舍」「已知限制」「待用户裁决」处理，**不得**登记成
  「只登记、未改」后搁置；必须**当批修复**并给出可复跑的实机判据。
- **不得绕过**：禁止用 try/catch 吞异常、加冷却「缓解」、文档「如实披露」等方式替代正面修复；
  修复必须落在**触发条件的语义本身**。
  判例：`Q2 医疗箱` 直接把「登录 / 切维度 = 新装备会话」这条**错误语义删掉**（而不是给它加节流）。
- **连带义务**（四件套，缺一不可）：(a) `KNOWN-ISSUES.md` 条目结案；(b) `porting/` 差异清单状态更新；
  (c) 玩家侧 CHANGELOG（玩家可感知时）；(d) 若存在可自动化的核对手段，**一并加入守门脚本**。
- **历史判例**：`KI-G2` 医疗箱「重登 / 切维度反复白刷回血」→ 2026-10-04 封堵；
  `KI-F8` 手册档位词与代码稀有度不符 → 2026-10-04 对齐（并新增守门 `tools/verify_rarity_consistency.py`）；
  `Q2/Q3` 批次 → 新增守门 **`tools/verify_medkit_and_removal_invariants.py`**
  （M1 各线：登录 / 切维度处理器**不得**再引用 `triggerMedkitOnEquip` / `refreshMedkitEquipSession`、
  重生与 `onEquip` **必须**引用；M2 fabric：两侧各一条 `hasEffect` 早退判据。期望 `GATE: PASS (22 项)`）。
  2026-10-05 扩散伤害批次 → 新增守门 **`tools/verify_aoe_spread_invariants.py`**
  （A1 各线 `onLivingDamagePre` 的内部窗口早退在位 / A2 旧布尔 `aoeProcessing` 已彻底退役 /
  A3 六处扩散点（`DiceCombatEvents` 2、`LivingPageImpact` 1、`OrbitalBombardmentManager` 1、
  `SherryThrowManager` 1、`ShootingStarManager` 1、`SpellDamageRegistry` 2）的 `beginAoe()` 计数与配对 /
  A4 扩散伤害不得使用会重入法伤链或骰战的类型;
  A5 每处 `beginAoe();` 的下一行必须是 `try {`。⚠️ **A4 必须分「文件级 / 窗口块级 / 直接实参级」三层** ——
  只查「直接实参」会漏掉「经局部变量传递」与「跨行调用（`ModDamageTypes\n  .foo(`）」两种形态,那是**永真门**
  （本轮实测踩到,五条反证现已全部有效）。
  ⚠️ **注意运行时判据与静态判据的分工**：有些「已修」项在**当前调用路径上不可达**（如 Q3 的 `hasEffect` 判据 ——
  Puzzles 注入传的是 `getEffect(effect)`，无效果时为 `null` ⇒ 先命中既有的 null 放行判据），
  这类改动只能靠**静态守门**长期钉住、不能靠运行时读数证明 ⇒ 结案时**必须写明「哪一条读数有判别力、哪一条只是结构性成立」**。

## 模组依赖添加规则(统一口径,1.20.1 + 1.21.1)— 必须遵守

**来源只剩两个**:任何第三方**模组**依赖必须经 **Curse Maven**(`https://www.cursemaven.com` → `curse.maven:<slug>-<projectId>:<fileId>`)
或 **Modrinth Maven**(`https://api.modrinth.com/maven` → `maven.modrinth:<slug>:<versionId>`)获取,且这两个仓库必须在
**各线各自的 `build.gradle`** 里声明(发布线 `forge-1.20.1` / `neoforge-1.21.1` 与 `neoforge-26.1.2` 均已声明;Gradle 的项目级仓库是累加的,同一文件内不得重复声明)。
**禁止**用本地 jar(`fileTree`/`files`)、作者的官方 maven 或其它站点作为**模组**来源;**非模组库**(mixin / gson / guava / asm / sponge-mixin 等)不受此限。
**Gradle 侧同时强制(2026-09-17 用户要求)**:三个子项目的 `repositories` 均以 `exclusiveContent` 把 `curse.maven` / `maven.modrinth` 两个 group **独占**给这两个 Maven —— 其它任何仓库(含本地镜像 `.oss-basemod-repo`)都不得解析这两个 group,故模组坐标不可能从别处拿到;第三方模组 jar **一律不入库**(`base-mod-libs/`、`base-mod-compile-libs/` 等目录已写入 `.gitignore`)。

1. **坐标写全、版本钉死**:Curse 用 `<slug>-<projectId>:<fileId>`(fileId = CF 文件 id),Modrinth 用 `<slug>:<versionId>`(versionId 是 Modrinth 的版本 id,不是版本号字符串);**禁止** `latest.release`/`+` 之类浮动版本。
2. **同一模组跨线同源**:同一模组在 1.20.1 与 1.21.1 必须来自同一来源(现状:Curios / Patchouli / Iron's Spellbooks / mixinbooster / modernfix / **Jade → Modrinth Maven**;**JEI / Architectury API / KubeJS / Rhino / Collective / Superflat No Slimes / Embeddium / Oculus → Curse Maven**)。只有目标 MC 版本在某来源确实没有构建时才允许分叉,并在 build.gradle 注释里写明理由。
3. **dev 编译 vs 生产运行**:build.gradle 的声明只服务**开发/编译**(1.20.1 走 `modImplementation`/`modCompileOnly` 由 MDG 重映射;1.21.1 / 26.1.2 走 `implementation`/`compileOnly`,NeoForge 侧无 reobf);生产由整合包提供同一模组,**不得**把整合包 jar 复制进仓库或 `run/mods` 当依赖。
4. **硬前置必须进同一套闸门**(与下方「加载器版本门槛」「版本互通门槛」同一体系):若某模组是**运行期硬前置**(缺失会让本模组不报错却静默失效,如 1.20.1 的 `mixinbooster`),必须
   ① 在对应 `mods.toml`/`neoforge.mods.toml` 的依赖段声明 `mandatory=true` + **钉死 `versionRange`**(现状:1.20.1 `forge`/`minecraft`/`curios [5,6)`;1.21.1 `neoforge [21.1,21.2)`/`curios [9,)`;26.1.2 `neoforge [26.1.0.0,26.2)`/`curios [15,)`;⚠️ 1.20.1 的 `mixinbooster` 自 2026-09-29 起**不再是 `mandatory=true`**,走 ③),**并且** ② 纳入**独立的离线加载器门槛守门脚本** —— **现行唯一执行体 = `scripts/verify/verify_forge_loader_gate.py`**(2026-09-19 用户裁决「将 1.20.1 加载器版本门槛 / Mixin Booster 硬前置**单独置于独立脚本**」);它**不挂 `scripts/test` 用例链**:零 `Import-Module scripts/test/lib/*`、不读写 `run/**`、不读 `cases/*.json`。旧形态(`装载门禁脚本（已删除）` + `cases/LOADER-GATE-FORGE-1.20.1.json`,读数落 `run/forge-1.20.1/logs/loadergate.log`)已按用户指令**废弃并删除**,取证与恢复口径见 `scripts/test/TESTING-SPEC.md` 附录 A 续 28。
   ③ **(2026-09-29 新增)两个「运行期硬前置」提供同一能力且互斥时,必须改为 `mandatory=false` + 运行时门控**:先例 = 1.20.1 的 `mixinbooster` ↔ Sinytra Connector(`connectormod`)。Sinytra Connector 自带同一套 Mixin 运行时,**Booster 会在自己的 `MixinTransformationService` 里主动让位**(实机日志 `[mixin-booster/]: Disabling Mixin Booster in favor of Connector`)⇒ `mixinbooster` 这个 mod 条目**根本不会注册**;此时声明式 `mandatory=true` 会把「另一条同样合法的路」判成缺失,FML 在依赖排序阶段以 `Missing or unsupported mandatory dependencies: Mod ID 'mixinbooster' ... Actual version '[MISSING]'` 硬拒 —— **玩家即使正确安装了 Mixin Booster 也进不去游戏**(2026-09-29 BMC4/Better MC 玩家实测报告定位)。写法三件套:①`mandatory=false`(**保留** `versionRange="[0.1.3,)"`:Booster 在场但版本过低仍是静默失效,必须继续报错);②运行时门控类 —— **现行唯一实现 = `forge-1.20.1/src/main/java/com/merlinkitsune/astral_dice/init/MixinRuntimeGate.java`**,在 `FMLCommonSetupEvent` 同步判定「A 或 B 至少一个」,皆无则抛 `ModLoadingException` 逐条上屏;③守门脚本补「门控在位」断言(`verify_forge_loader_gate.py` 的 **S2b**:门控源文件存在 + 产物 jar 内该 class 常量池含 `mixinbooster` 与 `connectormod` **两个** modId + 主类 `AstralDiceMod.class` 含调用点 = 真被调用,不是空壳类)。
   ⚠️ **当前只有 1.20.1 有该独立门槛脚本**(`scripts/verify/verify_forge_loader_gate.py`):1.21.1 / 26.1.2 侧**新增硬前置前必须先补同形态独立脚本**(同一写法:门控声明三段一致 + 离线判定器复刻 FML 实际比对实现 + `AP_*` 读数 + 退出码 0/1/2),不得只改 toml 了事。
   ⚠️ 门槛必须在 **FML 依赖排序阶段**拒绝不合格环境,不得依赖「先加载再在代码里检查」——mixin 变换早于 mod 构造器。
   ⚠️ **(2026-09-29 例外,仅限上条 ③ 的互斥硬前置)** 「二选一」关系无法用声明式表达(Forge FML 的 `[[dependencies]]` 只有 mandatory/optional 两态、不支持 OR,`type="incompatible"` 又是 NeoForge 专有),只能退到运行时门控;此时口径变成:**拒绝点从「FML 依赖排序」后移到「本模组 COMMON_SETUP」,承诺不变** —— 玩家仍然进不去游戏、仍会看到原文提示,不会带着「Mixin 静默失效」的状态进入世界。残留差异(必须知情):在「两者皆无」的环境里,Mixin 变换确实**已经**发生且已静默失效(门控无法回退已完成的类变换),门控只是兜住「让这种环境进不去游戏」这一层。⛔ **不得把这条例外扩大到普通硬前置**(如 `curios`):它们没有互斥对象,继续留在 FML 依赖排序阶段拒绝。
5. **守门(唯一实现)**:`python tools/check_mod_sources.py` —— 同时挂在阶段 P(`scripts/test/mt_preflight.py` 的「模组来源」一项)与 `scripts/test/TESTING-SPEC.md` §9 静态守门。它检查:**R1** 两个发布线都声明了 Curse + Modrinth 两个仓库且同一文件内不得重复声明;**R1b(对各线全部生效)** 用了 `curse.maven:` / `maven.modrinth:` 坐标就必须声明对应仓库(2026-09-17 实测踩坑:26.1.2 缺 Curse Maven 仓库时用它取 JEI 直接 `BUILD FAILED`);**R2** 模组坐标只能是这两个来源、**实际命中**的本地 jar 兜底一律 FAIL、库按 `$LibraryGroups` 白名单放行;**R3** 未被引用的本地 jar 只回显。**官方 maven 的模组例外当前为空**(`$ModExceptions = @{}`;原 `mezz.jei` / `dev.architectury` 已于 2026-09-17 迁到 Curse Maven);将来若必须临时用官方 maven,须在 `$ModExceptions` 登记(每轮以 `[EXC]` 行回显,不允许静默),新增库同理登记到 `$LibraryGroups` 并写明理由。
6. **换源必须给等价性证据**:把模组从其它来源改到 Curse/Modrinth Maven 时,必须给出**可核验的等价性证据**并真跑一次依赖解析/编译:
   - 官方 maven **与 CF/Modrinth 提供同一个文件**时 → 直接比 `SHA1`(逐字节相同)。先例:JEI 三个版本(1.20.1 / 1.21.1 / 26.1.2)改 Curse Maven 后解析到的 jar sha1 与官方 maven 逐一相同(`7f64b7f8…` / `6e703a82…` / `2c3ee3d2…`);1.21.1 的 Iron's Spellbooks 由 `base-mod-compile-libs/irons_spellbooks.jar` 换成 `maven.modrinth:irons-spells-n-spellbooks:RtvqnbKi`(sha1 `09907e3b4bfdabd7f1f44bfd25aa6432183f39bb`、13874139 字节,同哈希)。
   - 双方提供的是**不同形态的产物**(如 CF 生产 jar ↔ 官方 maven dev jar)时 → 必须证明 **MDG 重映射后的产物等价**:Architectury API 由 `dev.architectury:architectury-forge:9.2.14` 改为 `curse.maven:architectury-api-419699:5137938` 后,两个来源经 MDG 重映射得到的 jar **482/482 条目逐条 CRC32 相同、382 个 class 名集合零差异**,且 `:forge-1.20.1:compileJava` 保持 `UP-TO-DATE`(编译期 ABI 指纹未变)。

**加载器版本门槛(必须遵守)**:
- **1.20.1(Forge)**:由 `forge-1.20.1/build.gradle` 从 `gradle.properties` 的 `forge_version`(形如 `1.20.1-47.1.47`)**自动派生两个区间**,分别写入两处:
  ① `loaderVersion` = **javafml 语言主系列区间** `[<major>,<major+1>)`(当前 `[47,48)`);② `modId="forge"` 强制依赖 = **精确区间** `[<forge_version>,<major+1>)`(当前 `[47.1.47,48)`)。
  ⚠️ **精确区间不得写进 `loaderVersion`(2026-09-14 实机验证)**:javafml 语言提供者的版本号**就是 Forge 主系列号**(47),与完整版本号不同构;写 `[47.1.47,48)` 会让 FML 以
  `Missing language javafml version [47.4.10,48) wanted by astral_dice-1.2.1+forge_1.20.1.jar, found 47` **直接拒绝加载本模组**(Forge 自身的 `mods.toml` 也只写 `loaderVersion="[24,]"`)。
  精确下限放在依赖上即达到同一门槛:低于 47.1.47 的环境在 FML 依赖排序阶段报 `Missing or unsupported mandatory dependencies:`。**禁止**再引入 `loader_version_range` 之类的独立属性或硬编码区间。
  曾因 `[47,)` 只卡到 47.0.0,导致 47.0.0~47.4.9 环境照常加载后才在 Mixin 变换阶段报错(2026-09-14 修复)。改动 `forge_version` 时两个区间自动跟随,无需手工同步。
  **同一门槛体系里的「Mixin 运行时」= 二选一**(2026-09-15 固化、**2026-09-29 改为二选一**,详见上方规则 4 的 ③):Forge 1.20.1 的 FML 没有 Mixin 集成,
  缺 Mixin 运行时本模组**不报错、全部 Mixin 静默失效**,故必须拦住。**两个合法供给方**:①独立前置 **Mixin Booster**(`mixinbooster`,`versionRange="[0.1.3,)"`,低于此版本仍是静默失效);②**Sinytra Connector**(`connectormod`,整合包常见,自带同一套 Sponge Mixin + Mojmap→SRG 重映射)。
  ⚠️ 二者**互斥**:Connector 在场时 Booster 主动让位、`mixinbooster` 条目不注册 ⇒ 声明式 `mandatory=true` 会误杀 Connector 整合包(2026-09-29 BMC4 实测)。
  ⇒ 现行写法 = `mandatory=false` + `init/MixinRuntimeGate`(COMMON_SETUP 判定二选一,皆无才拒绝)+ 守门脚本 S2b 断言门控在位;**实测三态**:仅 Booster → `MIXIN-GATE: provider=mixinbooster` + 18 个 mixin 全部 `Mixing … into …` + `Done`;Booster+Connector → `Disabling Mixin Booster in favor of Connector` + `MIXIN-GATE: provider=connectormod` + 同样 18 个 mixin 全部应用(Connector 的重映射器甚至在日志里把归属标为 `from mod astral_dice`)+ `Done`;两者皆无 → `MIXIN-GATE: provider= none` + `LoadingFailedException` 上屏拒绝。
  ⚠️ **模板里的注释也参与 Groovy 展开(2026-09-15 实测踩坑)**:`forge-1.20.1/src/main/templates/META-INF/mods.toml` 由 Groovy `SimpleTemplateEngine` 展开,**不得出现「美元符号 + 标识符」的裸写法**(只有「美元符号 + 花括号 + 键名」合法,即 `${key}` 形式),
  否则 `:forge-1.20.1:generateModMetadata` 以 `Missing property (xxx) for Groovy template expansion` 失败,并把 `build/generated/sources/modMetadata/META-INF/mods.toml` **截断为 0 字节**——随后 `runClient` 直接起不来(表现与"前置门槛"无关,极易误判)。改任何模板注释后**必须真跑一次 `:forge-1.20.1:build` 验证**。
- **1.21.1(NeoForge)**:`neoforge.mods.toml` 的 `neoforge` 依赖声明为 `[21.1,21.2)`(二号位 band);`loaderVersion` 仍用 `loader_version_range=[1,)`(FML 主版本)。
- 两侧门槛都必须在 **mods.toml 解析 / 依赖排序阶段**拒绝不合格环境(FML 会给出可读提示:语言提供者版本不符 = `fml.language.missingversion`;
  强制依赖不满足 = `Missing or unsupported mandatory dependencies:`),**不得**依赖"先加载、再在代码里检查"——mixin 变换早于 mod 构造器,那样只会得到 mixin 报错。

发布规范:GitHub **Release tag 使用无后缀的基础版本号**(如 `1.1.3`,禁止 `v` 前缀与 `+加载器` 后缀),tag 推送即触发 CI 自动构建并发布**三个 jar**(1.21.1 + 1.20.1 + 26.1.2,第三个是 26.1.2 的 `-beta` jar);⚠️ **P1 线 fabric 不进这条 Release** —— 它有**自己的** `fabric-<版本>` pre-release(见「P1 线规则边界」③),两者附件互不掺入;发布线分支 `multi-main`（2026-09-22 由 `multi-1.20.1-1.21.1` 改名）推送时 CI 会从 `mod_version` 剥离 `-rc/-pre` 与后缀自动打 tag。⚠️ **剥离规则是「先剥 `+后缀`,再剥第一个 `-` 之后的一切」**(`BASE=${VERSION%%+*}; BASE=${BASE%%-*}`)⇒ `-hotfix` 打出的 tag 是裸版本(如 `1.3.7-hotfix` → **`1.3.7`**),tag 已存在时 CI 走 `gh release edit` + `gh release upload --clobber` **刷新同一个 Release**,不新建 tag/Release。
⚠️ **2026-10-01 订正**(原注释失实):此前写「`1.2.1-hotfix` 已按上述规则打到 `1.2.1`」—— 查证发现 `Create Git tag` 步骤里有一条「`mod_version` 含 `-` 即静默跳过」的预发布守卫,它把 `-hotfix` 也一并挡掉了(既不建 tag、也不刷 Release,**且没有任何报错**)。守卫已改为**只跳过 `-alpha/-beta/-rc/-pre/-snapshot`**;`-hotfix` 自 2026-10-01 起才真正按本段口径执行。**26.1.2 永远只作为附件随发布线 Release 发布,不生成自己的 tag/Release**(其 `1.3.5-beta.2` 不是裸 `x.y.z`);CI 侧实现见 `.github/workflows/build.yml` 的 `Create/Update GitHub Release (three JARs, notes from release/<tag>/)`。
**Release 正文取自玩家侧发布说明**(2026-09-17 起,用户要求):`release/<tag>/PLAYER_CHANGELOG_ZH.md` + `release/<tag>/PLAYER_CHANGELOG.md`,中文在前、中间插 `---`、英文在后,经 `gh release ... --notes-file` 整文件传入(不再用内联单行 `--notes`);两份文件都不存在时只打 `::warning::` 并退回「附件清单」兜底,**不阻断发布**。⇒ 发布前必须确认该版本目录的两份文件已存在且与 `CHANGELOG_(ZH|EN).md` 同步(见「更新日志约定」)。
**CI / Actions 状态由用户自行观察(2026-09-17 用户裁决,必须遵守)**:本机无 GitHub token、不安装 `gh`,因此**代理不得监视、轮询或尝试查询** GitHub Actions / Release 状态(不跑 `gh run view|list`、不装 CLI、不改用 API 轮询)。推送后代理只在交付说明里列明**预期结果**与失败时的排查入口(远端 job 日志),由用户到 Actions 页面自行核对;禁止把「本机看不到 CI」写成未完成事项反复追问。

## 版本互通门槛（Version Gate）— 必须遵守

**规则**:客户端与服务端只有在 `mod_version` 的**二号位（major.minor）相同**时才允许互联。

| 组合 | 结果 |
|---|---|
| `1.2.x` 客户端 ↔ `1.2.y` 服务端 | **必须放行**（同二号位） |
| `1.1.x` 客户端 ↔ `1.2.0` 服务端 | **必须拒绝**（跨二号位） |

- **判据自动派生，禁止硬编码**：判据链 = `gradle.properties` 的 `mod_version` →（构建期 `build.gradle` 的 `generateModMetadata` 任务把模板 `src/main/templates/astral_dice_version.properties` 展开成资源 `astral_dice_version.properties`，随 jar 发布）→（运行期 `com.merlinkitsune.astral_dice.network.VersionGate`）→ 互通号 = 前两段数字（`1.2.1+neoforge_1.21.1` / `1.2.1+forge_1.20.1` → `1.2`；`1.1.3` → `1.1`）。**任何代码/配置里都不得出现硬编码的具体版本号（如 `"1.2"`）**；`VersionGate.majorMinor(String)` 是唯一解析入口，两个子项目各有一份（源码不共享）。
- **升级二号位（1.2 → 1.3）无需改任何代码**：只改两个子项目 `gradle.properties` 的 `mod_version`，互通号随之变为 `1.3`，旧二号位客户端（互通号 `1.2`）自动被拒；同二号位的补丁版（`1.3.0` ↔ `1.3.4`）自动互通。
- **实现机制（按各平台原生机制，两子项目均已接入）**：
  - `neoforge-1.21.1`：`network/ModPayloads` 把互通号交给 `RegisterPayloadHandlersEvent#registrar(String)`。NeoForge 在**配置阶段**做通道协商，逐通道用 `String.equals` 比较两端版本号字符串（`NetworkComponentNegotiator#validateComponent`），不等即协商失败：服务端先下发 `ModdedNetworkSetupFailedPayload`（含失配原因）再断开连接。
  - `forge-1.20.1`：① `network/ModNetwork` 把互通号作为 `SimpleChannel` 的通道协议版本号，`clientAcceptedVersions`/`serverAcceptedVersions` 均为 `VersionGate::accepts`——FML 在**登录握手**中经 `S2CModList`/`C2SModListReply` 交换各通道版本并各自校验（`validateServerChannels`/`validateClientChannels`），不匹配即断开；② `AstralDiceMod` 经 `ModLoadingContext#registerDisplayTest` 用同一判据注册 `IExtensionPoint.DisplayTest`，**取代 Forge 默认的 `MATCH_VERSION`**——默认值比较的是**完整版本号**（`1.2.0+forge_1.20.1`），比本规则更严，会把 `1.2.0` ↔ `1.2.1` 这类同二号位组合在多人服务器列表里误标为不兼容。该 DisplayTest 只影响服务器列表的「兼容」标记，不构成连接门槛（硬门槛是 SimpleChannel）。
- **拒绝时的用户可见表现（不是静默握手失败）**：
  - `1.21.1`：客户端进入 NeoForge 的「连接已丢失 / Connection Lost」**模组版本不匹配**屏幕，表格「通道名称」列出本模组的载荷 id、「原因」为「模组网络通道 "Astral Dice" 连接失败：…版本…」（同一失配原因的多条通道会合并为一行 + `[+N more]`）。⚠️ **已知 NeoForge 自身文案缺陷**：`NetworkComponentNegotiator` 传参为 `(服务端版本, 客户端版本)`，而语言文件把第一个占位符写成「客户端期望」——两个版本号本身正确，但角色标签是反的；这是上游措辞问题，不要为此放弃原生门槛。
  - `1.20.1`：客户端显示 Forge 的**模组不匹配**屏幕（`fml.modmismatchscreen.mismatchedmods` + 表格「模组名称 / 你拥有 / 服务端拥有」），列出模组名与**两端完整 `mod_version`**，并明确提示「安装与服务端相同版本的这些模组以加入此服务器」。
  - 两侧服务端日志都会留痕（NeoForge 协商失败原因 / Forge `Channels [...] rejected their client side version number`）。
- **不得破坏单机与开发环境**：单人游戏的「内嵌服务端」与客户端来自**同一构建**，互通号必然相同，照常可玩；`scripts/test` 的自动化流程依赖该能力。改动本规则后必须复跑**各线**构建与冒烟流程(版本互通门槛在四个子项目各有一份实现,fabric-1.20.1 与其余各线同规则)。
- **兜底顺序**：`VersionGate` 先读构建期资源，读不到才回退到加载器元数据（`ModList` → `IModInfo#getVersion()`）；两者都失败时互通号退化为固定值并打印 ERROR 日志（只为不崩游戏，正常构建绝不会走到）。改动本规则时**必须保留**「读不到就退化」的行为，不得改成抛异常启动失败。

## 版本号递增约定（每提交一版）— 必须遵守（2026-09-29 用户裁决）

**本工作树当前分支（`multi-dev-next`）每提交一次，各线 `mod_version` 的 SNAPSHOT 号 +1**；
前置库 `starengine_lib` 的 `next` 分支**同规则**（该侧约定见其仓库根 `AGENTS.md`），两侧**各自独立计数**。
**含只动工具链 / 文档 / CI 的提交（`scripts/**`、`AGENTS.md`、`CHANGELOG`、`build.yml` …）—— 一律 bump，不设例外。**

- **唯一真值字段**：各线 `gradle.properties` 的 `mod_version=<年份>.<季度>-SNAPSHOT.<N>+<平台>`（2026-10-26 用户裁决：dev 线版本号规则改为 `<年份>.<季度>-SNAPSHOT.<序号>`，取代旧的 `2.0.0-SNAPSHOT.<N>`；本次首版 = `26.4-SNAPSHOT.1`）
  ⇒ **只改 `<N>`**；平台后缀不动（1.21.1 为 `+neoforge_1.21.1`、1.20.1 为 `+forge_1.20.1`、26.1.2 为 `+neoforge_26.1.2`、fabric 1.20.1 为 `+fabric_1.20.1`）；**各线永远同号**（本约定自 `.14` 起生效）。
- **版本号格式（2026-10-26 用户裁决，现行）**：dev 线 `multi-dev-next` 与前置库 `starengine` 的 `next` 分支统一用 `<年份>.<季度>-SNAPSHOT.<序号>`，例 `26.4-SNAPSHOT.1` = 2026 年第 4 季度第 1 个快照；「每提交 +1」仍只动末位序号，换季度才动 `26.4` 这一段。**该规则下版本号首位 = 年份** ⇒ 库的「同主版本内禁止破坏性更新」契约读作「同一年内（`26.x`）」，破坏性更新进位到 `27.x`。同批必改：各线 `starengine_version` pin、fabric 的 `starengine_version_range`、两线 `mods.toml` 的 starengine `versionRange` 上界（原 `2.0.0` → `27.0.0`，不改则「下界 26.4 > 上界 2.0.0」必拒启动）、以及 `.github/workflows/build.yml` 的库 checkout `ref`。更早文档里的 `2.0.0-SNAPSHOT.<n>` 一律读作历史口径。
- **与收尾顺序的关系**：bump 必须在 `gradlew build` **之前** —— jar 名与 jar 内 `mods.toml` / `astral_dice_version.properties`
  的版本都取自 `mod_version`，否则 `build/libs` 与 `run/*/mods` 里留的是旧版本号的件（提交内版本 ≠ 已部署产物 ⇒ 违反「断言落在最终产物上」）。
  正确顺序 = **bump → 两份 CHANGELOG 段头同步 → 各线 build → 部署 → 提交**。
- **CHANGELOG 段头同批改**：两份 CHANGELOG 顶部 `## 未发布（<版本号>）` / `## Unreleased (<版本号>)` 必须等于 bump 后的 `mod_version`。
  本约定属**工程口径** ⇒ 按「两个 CHANGELOG 是玩家侧文档」一条**不写条目**，只改段头标题。
- **库 bump 的连带义务（同一批内完成）**：库 `next` 每次提交后，本仓库须同步
  ① 各线 `starengine_lib_version` pin、② `.github/workflows/build.yml` 的库 checkout `ref`（钉到**携带新版本的库 commit sha**）、
  ③ 各线重新 `gradlew build` 并部署（库走 JarJar 内嵌，**同版本号就地覆盖** ⇒ 漏接线会留旧内嵌件，症状是隐性 `NoSuchMethodError`）。
  ⚠️ 该 `ref` 指向的库提交若尚未 `push`，消费方 CI 会断在库的 Checkout。
- ⚠️ **已知代价（明知并接受）**：版本号自此等价于「提交序号」，纯工具链 / 文档提交也会让它上涨 ⇒
  **任何一次提交都会让已有 `build/libs/*.jar` 与 `run/*/mods/*.jar` 的版本号过期**，须重跑构建才能对齐。
  **不要把 bump 拆成单独的「版本号提交」** —— 一次提交 = 一个版本号。
- **不覆盖发布线**：`multi-main`（封包线）的版本号仍按发布规范（`1.3.x` 等），不受本条约束。

## 更新日志约定 — 必须遵守
- **按语言拆分为两个文件**:中文更新日志 = `CHANGELOG_ZH.md`,英文更新日志 = `CHANGELOG.md`。两文件均为**纯单一语言**,禁止再出现另一种语言(不得内联双语)。
- **严格一一对应**:同一版本号必须在两文件各出现一次,且**条目数量与顺序完全一致**(英文为中文的逐条对应译文);每次改动必须**同时更新两份**,禁止只改一侧。
- 每版本按需含 新内容/内容与平衡性调整/已修复BUG 子节(英文对应 New Content/Content & Balance/Bug Fixes);同一子节在两文件的相对位置必须一致。
- **两个 CHANGELOG 是「玩家侧」文档(2026-09-16 用户裁决,必须遵守)**:只收录**玩家可见**的内容 —— 新内容 / 内容与平衡性调整 / 已修复BUG(英 New Content / Content & Balance / Bug Fixes)。**工程 / 工具 / CI / 脚本 / 文档口径类条目一律不进 CHANGELOG**,改写入 `scripts/test/TESTING-SPEC.md` 的「**附录 A：工具链与发布工程变更记录（自 CHANGELOG 移出）**」;英文侧同步删除对应 `### Project` 小节(工程记录以中文归档,避免在英文玩家侧文档里出现开发者条目)。历史版本已有的 `### 工程`/`### Project` 小节**保持原样、不回改**。
- **非设计意图造成的问题一律归「已修复BUG / Bug Fixes」，不得记成「内容与平衡性调整 / Content & Balance」（2026-10-02 用户裁决 + 补充,必须遵守）**：**唯一分类判据 = 该现象是否「当初的设计意图」** —— 凡**非设计意图**的问题（设计上本不该发生，属实现遗漏 / 错误 / 副作用，例：「未佩戴骰子时立牌与筹码的加成仍然生效」「内部标记附魔泄露到 JEI 与创造栏」「荆棘 / 宠物 / 远程攻击误触发雷击」）**一律视为 BUG**，**即使修复方案由用户裁定、条目写法读起来像一条新规则**，也必须放进 `### BUG修复` / `### Bug Fixes`；只有**设计意图内的取舍**（旧行为本就是当初有意的设计，本次按新的平衡取向改数值 / 口径，例：诅咒之剑累计加成上限 16 → 32、青之诅咒盔甲韧性 -100% → -50%）才归平衡性调整。⚠️ **同一条目同时含「缺陷修复」与「设计裁定」时整条归 `BUG修复`（2026-10-02 用户裁决：不拆条，以保中英与玩家日志一一对应）**。⚠️ 同一改动同时落在 `release/<版本>/PLAYER_CHANGELOG_(ZH|EN).md` 的对应小节（`平衡性调整与质量更新` ↔ `BUG修复`），两处必须同批移动。
- **条目分类(2026-09-16 起)**:版本小节内按内容用四级标题 `#### <分类名>` 分组,固定 5 类、只出现有条目的类、顺序固定（⚠️ **2026-10-10 独立复核 I-5：「固定 5 类」已作废** —— 本仓历史累积了 13 个类别名，新条目请**沿用同小节已有类别名**，不新造、不强并） —— `伤害与结算` / `立牌与技能` / `物品、筹码与交易` / `状态、存档与同步` / `文案与手册`(英 `Damage & Resolution` / `Signs & Skills` / `Items, Chips & Trading` / `State, Persistence & Sync` / `Text & Handbook`)。**只调归属与顺序,不改条目文字**;两份日志每个分类的条目数与顺序必须**逐类一一对应**。
- **版本小节标题只写版本号**:`## 1.2.1`(不带 `未发布`/`Unreleased` 前缀)。开新版本时按上一条先建 `未发布(<版本号>)` 小节;**一旦用户裁决锁版本/发布,必须把该前缀清除为 `## <版本号>`,并同时清掉小节内的「约定」提示块(该约定上移到文件顶部说明区)**。
- **玩家侧发布说明（Release Notes）— 必须遵守**:每个发布版本另出一对文件
  `release/<版本>/PLAYER_CHANGELOG_ZH.md`（中）与 `release/<版本>/PLAYER_CHANGELOG.md`（英，**无 `.en` 后缀**），
  从该版本 CHANGELOG 的**玩家侧小节**提炼成可读文案。**格式基准 = 上一个版本的那两份文件**
  （emoji `##` 小节:`✨ 新增内容 / ⚖️ 平衡与体验调整 / 🐛 问题修复 / 📌 安装要求`;英文 `✨ New Content / ⚖️ Balance & Quality-of-Life / 🐛 Bug Fixes / 📌 Requirements`;内部用**话题式 `###` 分组**）。
  要求:① 条目一条不少（与 CHANGELOG 该版本玩家侧条目数一致）;② 数字、时长、层数、范围、概率、条件**逐字不改**;
  ③ 去掉实现细节（类名/方法名/附件键/文件路径/mixin/NBT/commit 编号）;④ **不含**工程与测试条目;
  ⑤ 中英两份逐条一一对应;⑥ 安装要求里 **1.20.1 的 Mixin 运行时要求必须在列**（2026-09-29 起口径为「**Mixin Booster ≥0.1.3 或 Sinytra Connector**」二选一，不再写成 Mixin Booster 硬前置 —— 见规则 4 的 ③）。现有先例:`release/1.2.0/`、`release/1.2.1/`(两版均含 26.1.2 第三附件与 Curios 15+ 说明)。**CI 直接以这一对文件作为 GitHub Release 正文**(整文件 `--notes-file`,中文在前 + `---` + 英文在后),故缺文件时 Release 只会退化为「附件清单」——发布前必须核对本目录。
  - **预发布不写「本版相对上一版的变化」章节（2026-10-26 用户裁决）**：alpha / beta / rc 之间没有稳定的玩家基线，该章节对预发布用户没有意义 ⇒ 预发布玩家日志**只写「自上一个正式版以来的全量说明」**，不另立 delta 小节。既有 `release/1.5.0-rc.2/` 三份（`PLAYER_CHANGELOG_ZH.md` / `PLAYER_CHANGELOG.md` / `PLAYER_CHANGELOG_MCMOD.html`）的该节已整节删除，MCMOD HTML 的 `[h2=一、…]`–`[h2=九、…]` 节号随之重排为「一～八」。
- **文档去第三方名(2026-09-22 用户裁决,必须遵守)**:玩家侧发布说明与两份 CHANGELOG 的**内容描述里不得出现其它模组名**(范围 = **本版本小节**;历史小节是已发布版本的记录,**不回溯改写**,但**新增/修改条目时必须遵守**) —— 含:① 操作类比(把本模组的交互写成「某模组的 XX 式」);② 同类模组点名对比;③ 第三方模组清单(军火 / 经济类只写类别);④ 以他方系统命名本模组内容(`XX 手册` / `XX 奖励池` / `XX 标签` / 配方查看器类的他方名)。中性词基准:`强力胶式 → 点选式`、`帕秋莉手册 → 手册`、`赏金板(奖励池) → 赏金奖励池`、`JEI → 配方查看器`、`饰品栏标签 → 饰品槽标签`。**唯一允许出现第三方模组名的位置 = 安装要求 / 前置 / 联动声明**(`📌 安装要求`、`### 安装要求`:StarEngine Lib / Curios API / Mixin Booster / 可选的 Patchouli、Bountiful 等),因为玩家必须照名安装 —— 该节禁止去名化。⚠️ 服务端与仓库内的技术文档(`AGENTS.md`、`TESTING-SPEC.md`、代码注释)不受此约束,该写 API 名就写(如 `ICurioItem`、`Curios handleDrops`)。
- **合并约定(1.2.0-rc1 起)**:对当前(未发布)版本已记录条目的后续改动,直接合并进原条目,仅保留改动后的最终版本;禁止追加“再次修改/后续调整”类条目。
- **自动更新约定**:每次增加/修改任何新内容(物品/配方/机制/平衡/修复/版本号等)都必须同步更新两个 CHANGELOG 文件的对应小节;若后续存在重复修改、回滚或删除(如恢复被删物品、配方回滚、数值改回旧值),对应条目也必须按**最新变化**合并改写或删除,禁止保留已失效的旧描述。
- 开新版本:先升 gradle.properties 的 `mod_version`,再在两个文件顶部各新建 `未发布(<版本号>)` / `Unreleased (<版本号>)` 小节,后续改动记录到该节。
- **同步自检**:改动后按版本号比对两文件的 `- ` 条目数,同版本条目数必须相等(不等即为漏改一侧)。

### 子项目修改默认规则 — 必须遵守
- **功能/修复默认同步修改 P0 三线（2026-11-11 用户裁决；原「各线同批」「P0 两线」口径作废）**:所有功能、修复、平衡性调整一律**同批落 `neoforge-1.21.1`(基准线)+ `forge-1.20.1` + `neoforge-26.1.2`**,三线保持功能对等;**P1 两线(`fabric-1.20.1` / `fabric-1.21.1`)待 P0 完成后按「## 版本优先级与跨线移植纪律」分别移植**。**实施方式**:以 `neoforge-1.21.1` 的实现为**语义基准**,按 `docs/compat-1.20.1-forge.md` / `docs/compat-26.1.2-neoforge.md` / `porting/fabric-1.20.1/FABRIC-DIFFS.md` 的差异映射在各线落地;平台差异逐条登记(不写「看起来一致」的实现)。
- **实施分工（2026-10-12 用户裁决，取代 2026-09-19「每次代码修改必须创建 subagent、各线并行实施」的口径；同日二次裁决修订①③：写代码一律派 Subagent，主 Agent 不亲自编写任何代码）**：① **基准线 `neoforge-1.21.1` 的实现派子代理编写**（单任务、用完即弃；主 Agent 只负责规划、派活、验收与提交）；② 主线完成后**派一次性独立子代理载 `review-agent` 技能复核** → 再由**另一个一次性独立子代理**做功能审查（静态取证 / `:<线>:classes` 编译 / `scripts/verify/**` 守门 / 与需求逐字对账）；③ 主 Agent 逐条回应并派新子代理修完、**确认无误后**才派子代理做 `forge-1.20.1` 与 `neoforge-26.1.2` 移植；④ 每条移植线再走一次 `review-agent` 子代理复核 + **另派一个独立子代理**做功能审查。子代理一律**单任务、用完即弃**（硬规则第 1 条），模型固定且只能用 `deepseek-official/deepseek-flash`（= DeepSeek-V4.1-Flash），不得换用其它 model / provider，路由失效即停下报用户；同一文件同一时间只能归**一个** subagent 所有（共享文件由主 agent 预先指派 owner，跨文件接口由主 agent 先固定）；P1 两线并行移植时同受此约束。流程正本见「## 子代理与测试环境硬规则」第 7 条。
- **每次改动完成后自动执行下述收尾(无需用户逐项指示)**:① 同步两个 CHANGELOG 文件 → ② 构建**本批涉及的全部线** → ③ **自动部署到整合包**(随 `gradlew build` 触发的 `pushToGame`;**各线的推送白名单都是 `['multi-main']`——本开发工作树 `multi-dev-next` 与 `wt/*` 一律跳过,需强推时加 `-PdeployToPack`;各线各推往自己的整合包 `狐の航空学 Voxy Edition` / `1.20.1-Forge 模组测试` / `26.1.2-NeoForge 模组测试` / `1.20.1-Fabric 模组测试` —— ⚠️ **目录名一律以本机 `ls D:/.minecraft/versions/` 实测为准,禁止按命名规则推测**(本类「目录已改名而配置未跟」的缺口已复发多次)**)→ ④ **自动本地提交**。全程**不执行 `git push`**。
- **单侧改动仅限用户明确要求**:只有当用户明确说“只改 1.21.1 / 先不移植”时,才允许只改一个版本;禁止擅自只改单侧或长期让 **P0 三线**功能不对等（P1 待移植期的阶段性不对等属设计内，按差异清单登记）。
- 平台差异按各子项目规范实现(1.21.1 / 26.1.2 用数据组件/附件,1.20.1 用 `component/*DataKey` 与 Capability;事件、Curios 注册、Mixin、数据包目录均不同),**不得为了“看起来一致”而破坏目标平台的正确写法**。
- 用户在任一线测试时报告的 BUG/需求,默认在 **P0 三线同批修复**(P1 两线随移植批次一并带上)。

### 模组内容更新规则 — 26.1.2 迁移清单与批次记录（1–22 条为历史存档）— ⛔ 「各线同批」口径已于 2026-10-04 作废,现行见「## 版本优先级与跨线移植纪律」

> ⛔ **作废注记（2026-10-04 用户裁决）**：本节原标题的「各线同批同步实施」口径**已作废**，现行 = **P0（1.21.1 + 1.20.1 + 26.1.2）同批、P1（fabric 两线）待移植**，见「## 版本优先级与跨线移植纪律」。下方**第 1–22 条**为 2026-09 各线同批时代的迁移历史存档（第 22 条已闭环）；**第 23 条起为 P0/P1 时代的批次记录，其中 P1 待移植项与条目 29（卡牌商店运行规则）仍是现行依据**；条目 30 已于 2026-10-11 作废（见该条注记）。

自 2026-09-19 用户裁决起，`neoforge-26.1.2` **纳入主线**：各线（`neoforge-1.21.1` + `forge-1.20.1` + `neoforge-26.1.2`）**同批同步实施**，原「发布线先落地、26.1.2 之后再迁移」的优先顺序**作废**（`neoforge-26.1.2` 不再是低优先级线）。各线同处一个工作目录（26.1.2 已并入主线）。

**26.1.2 迁移清单**（发布线每次落地新内容都在此追加一行；迁移完成后标注「已迁移 + 日期」。⚠️ 自 2026-09-19 起该线**纳入主线、各线同批**（⛔ **2026-10-12 起「各线同批」口径已作废** ⇒ 现行 **P1 次要优先级**，见「## 版本优先级与跨线移植纪律」），故本清单只记录「确有例外未落该线」的项；各项是否已落该线**以该项正文的「现状 / 复核」小节为准**；第 22 条记录 2026-09-25 的整批接线补齐，其余各批的迁移情况见该项自身的复核行）：
1. **`allow_firearm_damage` 公共配置项**：两发布线 `config/ModCommonConfig` 新增 `BooleanValue`、`CONFIG_VERSION` **2 → 3**、`snapshot()` 末尾追加第 7 实参 `ALLOW_FIREARM_DAMAGE.get()`。
2. **库侧承载**：`GameplayConstants.ALLOW_FIREARM_DAMAGE`（`public static boolean = false`）与 `GameplayConfigValues` 末尾第 7 分量 `allowFirearmDamage`（**库 `1.0.0-SNAPSHOT.12` 起**；库侧 `applyConfig` 已写入该字段）。
3. **消费点**：`combat/SpellDamageRegistry.isSpellDamage()` 改为 `if (!GameplayConstants.ALLOW_FIREARM_DAMAGE && isFirearmDamage(source)) return false;`。
4. **依赖坐标**：该批当时是「两条发布线提到 `1.0.0-SNAPSHOT.12`、26.1.2 当时仍钉 `.11`」。**现状（2026-09-27 起）：各线同钉 `1.0.5`（区间 `[1.0.5,2.0)`）** —— 该项已随 26.1.2 完整移植一并完成。
5. **文档/日志**：两份 CHANGELOG 的该条目是各线共用的一对文件（不需要为 26.1.2 另写），但**功能上 26.1.2 当时没有这个开关** —— 该线的 `ModCommonConfig` 里根本没有 `allow_firearm_damage` 键，配置文件里不会出现该项，玩家改不了。`AGENTS.md` 的法伤口径条目（见「效果牌」小节）在该线上当时不成立。⚠️ **2026-09-25 复核：已迁移** —— 该线 `config/ModCommonConfig` 已含 `ALLOW_FIREARM_DAMAGE`（3 处）、`combat/SpellDamageRegistry.isSpellDamage()` 亦已引用该常量，与两条发布线同形。
6. **风水师立牌(zhao)+ 符卡-福/符卡-祸(2026-09-26 本批;26.1.2 侧**未改动任何文件**,以下为待迁移项)**:① **物品三件套** —— `zhao_sign` / `fu_card` / `huo_card` 的 `item/ModItems` 注册(传奇 = `ASTRAL_DICE_LEGENDARY`)、`init/ModCreativeTabs` 创造栏、两段式 datagen 产物(1.21.1/1.20.1 是 `src/generated/resources` 单根 ⇒ 26.1.2 必须**另出** `src/generated/clientResources` 的 `items/*.json` 物品模型定义 + `models/item/*.json`,否则客户端只留一行 `Missing item model`);② **标签四处**:`data/astral_dice/tags/item/{signs,effect_cards,is_exclusive}.json` + `data/curios/tags/item/stand.json`(注意 1.20.1 侧是 `tags/items` 目录名,26.1.2 与 1.21.1 同为 `tags/item`);③ **贴图五张**:`textures/item/{zhao_sign,fu_card,huo_card}.png` 与 `textures/mob_effect/{zhao_blessing,misfortune}.png`,必须与发布线**逐字节相同**(取自仓库根 `images/`);④ **配方与进度**:`ModRecipeProvider` 的形状配方 + 生成物 `recipe/zhao_sign.json`、`advancement/recipes/misc/zhao_sign.json`,并同步 `scripts/test/cases/CRAFT-SMOKE-26.1.2.json` 的配方数判据(生成 109 → 110、总数 122 → 123;⚠️ 该用例已随 2026-09-26 用例清理删除 —— 见 `scripts/test/TESTING-SPEC.md` 附录 A 续 27,迁移时如需回归配方数须先用 `git checkout` 恢复该用例)。
7. **两个新效果**:`zhao_blessing`(白泽赐福,`effect/ZhaoBlessingEffect`,BENEFICIAL、常驻 `Integer.MAX_VALUE`、移除走前置库 `ModEffectRemoval`)/`misfortune`(厄运,`effect/MisfortuneEffect`,HARMFUL、层数镜像)—— 26.1.2 侧效果注册 **32 → 34**;`ModEffects` 两条注册照 1.21.1 同形抄写(该线包装类型与 1.21.1 相同)。
8. **7 个玩家附件键**(与 1.21.1 逐字同名同型):`zhao_blessing_active` / `zhao_blessing_skip_cycles` / `zhao_prev_blessing` / `zhao_overflow_bonus`(Int) / `zhao_overflow_remainder`(Float) / `huo_card_next_damage_tick`(Long) / `fu_card_cycle_bonus`(**唯一需 `.sync`**)。26.1.2 与 1.21.1 同用 `AttachmentType`,写法照 1.21.1 内联 `.sync` 即可。
9. **行为代码(10 个文件,按 1.21.1 为语义基准抄写 + 差异映射)**:`item/sign/ZhaoSignItem`(主动 `TargetSelectionAction` + `SelfTargetable`、下降沿状态机、溢出回收、福祸相倚、心意相连)、`item/card/FuCardItem` / `HuoCardItem`、`item/sign/FenSignItem`(`addRecharge` + 心意相连调用)、`event/PlayerTickEvents`(每 tick `tickBlessing` + 每 20 tick `HuoCardItem#tick`)、`event/PlayerLifecycleHandler`(死亡段 / 重登段)、`event/ModTooltipHandler`(三块 tooltip)、`combat/DiceCombatEvents`(骰点定稿后的挂点 + `tryClaimDiceJudgment` 守卫)、`combat/DiceCombatModifiers`(溢出攻击力加算项)、`item/card/EffectCardPeriod`(`grantFuCardBonusPlay` + `getMaxAllowed` 的 `extra` + `clearRoundBonuses` 归零)、`item/card/{RandomCardHandler,ExclusiveCardUtil}`(专属注册与拒绝)。
10. **数据与文案**:lang 新增键(**每条发布线各 32 键 × 2 语言** = 本批功能 31 键 + 1 条探针辅助文案 `command.astral_dice.astralparty.dump.summary`;31 键的分布 = `item.*` 3 / `effect.*` 4(含 2 条 `.description`) / `msg.*` 9(含 3 条 `target_select.skill.*` 技能名) / `tooltip.*` 8 / `astral_dice.guide.entry.*` 7)、帕秋莉手册 `entries/{signs/zhao_sign,cards_effect/{fu_card,huo_card}}.json`、以及**赏金池同口径**(`astral_rews.json` 两张既有专属牌出池、`zhao_sign`/`fu_card`/`huo_card` 不入池 —— 迁移后必须复跑 `scripts/verify/verify_bountiful_pools.py -Root <该线工作树>`)。
11. **测试资产**:探针 `zhao*` 段 **25 条命令**(`zhauprep/zhauread/zhaureg/zhaogive/zhaosethuo/zhaoclear/zhaocast/zhaogate/zhaobless/zhaosign/zhaodice/zhaodedup/zhaoheal/zhaoseq/zhaofu/zhaohuotick/zhaohuobox/zhaodrop/zhaocard/zhaoplay/zhaohand/zhaofx/zhaolife/zhaolink/zhaonuclear`;两条发布线的该段**逐字节相同**,迁移时照抄即可)+ 用例 26.1.2 twin(发布线本批为两条:**`ZHAO-SIGN` = 142 步/50 断言**、**`FUHUO-CARD` = 137 步/46 断言**;按 §13.2 做三侧读数 diff)。⚠️ 26.1.2 侧适配三件事(详见 `AGENTS.md` 的《风水师立牌（zhao）…双人测试流程》段踩坑 1–3):① 凡命令体末尾 `return` 读数变量的处理器都要改成 `return 1;`,否则 `Cannot convert rc=ok to int` 且异常逃出 `guard`;② 顶层 `var`/`function` 不得与既有声明重名(重复声明 ⇒ 整脚本加载失败、命令全无);③ 效果判定用 `findEffect(p, "<id>")` 字符串匹配,禁用 `hasEffect(ModEffects.X)`(该线注册表强转异常连 `guard` 都捕不到);④ 实例方法必须调在实例上(`stack.getItem().playFromSelector(...)`)。
12. **未对齐项一并带上**:t4 的 VER-01(两线英文卡名分歧:冻结值 = `Blessing / Misfortune Talisman`,1.20.1 现为 `Fortune / Misfortune Talisman Card`)、VER-02(1.20.1 手册缺半句)、VER-03(`countFu` 是否含副手)、VER-04(1.20.1 丢弃被拒无 actionbar 反馈)在迁移前若未在发布线统一,**迁移时必须按统一后的口径落线**;若仍不统一,则按平台差异逐条登记理由(见 `AGENTS.md` 实现契约第 12 条与附录 A 续 25)。
13. **绿洲女王立牌(nardis)+ 临时牌机制(2026-09-27 本批;26.1.2 侧**未改动任何文件**,以下为待迁移项)**:① **物品** `nardis_sign`(稀有 = `ASTRAL_DICE_RARE`)在 `item/ModItems` + `init/ModCreativeTabs`(RARE 段)+ `datagen/ModItemModelProvider` + `datagen/ModRecipeProvider`(**黄金骰子无星盘档**,shape 照 `padman_sign` 的 `WYW/TET/TDT`,立牌骰子固定中下)+ 生成物 `recipe/nardis_sign.json` 与 `advancement/recipes/misc/nardis_sign.json`(26.1.2 侧目录名为 `recipe/`+`advancement/` 且**另需** `src/generated/clientResources/assets/astral_dice/items/nardis_sign.json` 物品模型定义);② **效果** `nardis_privilege`(女王特权,`effect/NardisPrivilegeEffect`,BENEFICIAL、**有限时长 3600 tick**;注册后该线效果数 **36 → 37**;图标 `textures/mob_effect/nardis_privilege.png` 从立牌贴图**逐字节复制**);③ **新数据组件** `temporary_card`(Boolean;1.20.1 走 `ItemDataKey`、1.21.1 走 `DataComponentType`)+ **`component/AppliedStone` 增第 3 分量 `boolean temporary`**(CODEC 用 `optionalFieldOf("temporary", false)` 保老存档兼容;1.21.1 另有 STREAM_CODEC 追加列);④ **临时牌机制的行为代码**(两线各一套,语义必须一致):`item/card/TemporaryCardUtil`(标记读写/`grantRandom`/两类计数/`purgeAll`/tick 自检/唯一容器拦截判据 `isPlacementBlocked`,以及**物品面唯一判据** `glint(stack, vanillaGlint)` 与 `fitsInsideContainer(stack, vanillaAllows)`)、`item/card/TemporaryCardPermissiveSlot`(标记接口,卡牌栏槽实现)、**牌的两个根类各覆写一次同一对方法**(牌池含战斗牌与效果牌,而 `CardItem extends Item` 与 `BaseEffectCardItem abstract extends Item` **无共同父类** ⇒ 接口 default 会被类方法压住、无法只写一处):`CardItem`(`isFoil` 单层光效 + `onDroppedByPlayer` 拒绝丢弃 + 1.21.1 的 stack-aware `canFitInsideContainerItems(ItemStack)`)与 `BaseEffectCardItem`(`isFoil` + 1.21.1 的 `canFitInsideContainerItems(ItemStack)`;**2026-09-27 R1/R2 修复**:此前两者都缺 ⇒ 临时**效果牌**既无光效、又能经潜影盒 GUI 槽/收纳袋/组件容器进箱并永久留存,而 1.20.1 因五个 mixin 判据与物品类别无关故无此缺口;覆写体只允许委托上面两个方法,禁止在覆写里另写条件以免再次漂移)、`event/TemporaryCardEvents`(`ItemTossEvent` 取消 + 尽力退还)、`event/PlayerTickEvents`(在 `% 20` 早退**前**调 `TemporaryCardUtil.tick`)、`event/PlayerLifecycleHandler`(死亡段 `purgeAll` + 移除效果,**必须在掉落之前**)、`screen/CardInventoryMenu`(装配双向透传 `temporary`)、`combat/DiceCombatModifiers`(攻击修饰器 + 防御折算调用)、**`combat/DiceCombatEvents` 的耐久重建两处必须透传 `stone.temporary()`**(否则临时牌扣一次耐久就被"洗"成永久牌);⚠️ **2026-09-24 补(各线)**:上述「不可丢弃」原先只做在**服务端** ⇒ 客户端 Q 键会把牌"吃掉"(本地移除 + 服务端静默拒绝 + 无槽位校正包 ⇒ 表现为「牌消失、无掉落物」),容器界面内 Q(`THROW`)则先摘出槽位再「尽力退还」(满包即销毁)。现补 `mixin/client/LocalPlayerDropGuardMixin`(客户端 `LocalPlayer#drop(Z)Z` HEAD,判据同源)、`mixin/container/ContainerClickGuardMixin`(`AbstractContainerMenu#clicked` HEAD,含 `PICKUP`+`-999` 拖出)、`BaseEffectCardItem#onDroppedByPlayer`(与 `CardItem` 对称);`purgeAll` 增补「打开的卡牌栏容器 + 光标栈」两段。⚠️ **26.1.2 半移植缺口已一并补齐**:`CardInventoryMenu` 两个卡牌槽此前**未实现** `TemporaryCardPermissiveSlot`(⇒ 该线临时牌根本无法装备)+ 装配双向**未透传** `temporary` + 该线 `DiceCombatEvents` 耐久重建两处**未透传** `stone.temporary()`。⚠️ **2026-09-24 第二批(自毁机制 + tooltip,各线)**:第三方容器拦不住(判据见下条⑤之后的实测)→ 新增组件 `temporary_card_expires` + `TemporaryCardUtil#purgeOutOfPlace`(每 20 tick 清「非白名单槽位」与「附近 16 格地面掉落物」)+ `realignExpiry`(发放 / 再次释放 / 登录三处对齐);tooltip 增黄字提示行 `tooltip.astral_dice.temporary_card`(lang 811 → **812**)。⑤ **容器拦截 mixin**:两线都要 `Slot#mayPlace` + `AbstractContainerMenu#moveItemStackTo`;1.20.1 **额外**需要 `ShulkerBoxSlot#mayPlace`、`ShulkerBoxBlockEntity#canPlaceItemThroughFace`、`BundleItem#add`(该线没有 stack-aware `canFitInsideContainerItems`,禁覆写类型级版本),26.1.2 需按该线 API 重新确认(若已有 stack-aware 钩子则只需前两个);⑥ **玩家附件**:**不新增任何键**(HUD 计时器 = 原生效果实例;临时性 = 物品标记 + `AppliedStone.temporary`)⇒ 附件计数 78/80 与 1.20.1 的 `SYNCED_KEYS` **均不变**;⑦ **文案**:lang 9 键(`item.astral_dice.nardis_sign`、`effect.astral_dice.nardis_privilege`(+`.description`)、`msg.astral_dice.nardis_active`、`tooltip.astral_dice.sign.nardis_active` / `nardis_passive`、`astral_dice.guide.entry.nardis_sign.{1,2,3}`)+ 手册 `entries/signs/nardis_sign.json`;⑧ **测试资产**(2026-09-27 两线实机 **4/4 用例 PASS**):探针 `nardi*` 段(两发布线**逐字节相同**;其中骰子组件读写走**双形态容错助手** `nardiEnhOf`/`nardiSetEnh`,以兼容 1.20.1 的 `ItemDataKey` 形态;**写组件必须走 `dice.set(key.get(), jsObject)` 且值先转 KubeJS 可 JSON 化的 JS 对象** —— 详见 `TESTING-SPEC.md` 附录 A 本条)+ 命令面 `nardiarm`/`nardiarmclear`(被动装配栏)、`nardiguard <tag> <effect|attack>`(R1/R2 回归:光效 + 栈级/行为面容器的只读取证)、`nardiuseup`/`nardiinv`(把临时牌消耗到 0 / 精确控制主物品栏可用格数,供冻结-解冻与安全门用例)、`nardiequip <tag> <chip|teru>`(筹码/教主立牌脚手架)、`nardilockback <tag> [keep|noeffect]`(F1 回归专用:只把 `sign_active_lock_end` 写到**过去**(`max(1, now-200)`,其余锁定键与冷却一概不动)再显式驱动产品的 `tickSignActiveLock`,`keep`=效果与牌保持/`noeffect`=先经内部通道移除效果作对照 —— 单机无法自然复现「多人在线离线跨越 gameTime」;**冻结机械撤回后本命令无用例使用,保留为通用锁定硬上界脚手架**)、`nardicd <tag>`(只写 `sign_active_cooldown_end = 0`,用于「复位冷却后再释放」,避免用作用域过大的 `reset`)+ 用例 `NARDIS-SIGN-{1.21.1,1.20.1}.json`(各 **177 步/68 断言**,M1–M8;历史:首轮 126/49 → 冻结轮 155/60 → 本轮重写)与 `NARDIS-TEMP-GUARD-{1.21.1,1.20.1}.json`(各 19 步/9 断言);迁移后按 §13.2 做三侧读数 diff。
14. **客户端输入放行修复(手持效果牌时 ESC 菜单按键全部失效,2026-09-27 本批;26.1.2 侧**未改动文件**,但同一 BUG 在该线**仍然存在** ⇒ 迁移时**必须**补同一行守卫)**:根因 = 1.21.1 `client/TargetSelectionClient#onMouseButton(InputEvent.MouseButton.Pre)` 在会话激活时**无条件** `event.setCanceled(true)`,而原版 `MouseHandler#onPress` 把该 hook 放在 `if (screen == null) … else screen.mouseClicked(…)` **之前且不看 screen 是否为空**(实测 1.21.1 `MouseHandler.java:87` → `ClientHooks.java:667-669`;1.20.1 `MouseHandler.java:81` → `ForgeHooksClient.java:721-723`)⇒ 取消即 `return`,界面收不到点击;平时不暴露是因为 `onScreenOpening` 开界面时会取消会话,但**「手持即选择」(`holdToSelect`,效果牌走这条)被刻意豁免**、`ChatScreen` 也豁免 ⇒ 会话存活时暂停菜单点不动。修复 = `onMouseButton` **首行**加 `if (Minecraft.getInstance().screen != null) return;`(两线同位置各 +1 行;界面打开时鼠标/滚轮交回界面、不再执行会话动作、也不再弹 `effect_card_burst_full`;关界面后会话照旧继续)。同类隐患已逐条排查为「无需修」:`onMouseScroll` 只在 `screen == null` 分支派发、`startUseItem` 注入点被 `overlay == null && screen == null` 包住、渲染/KeyBinding 类不碰输入、全仓只有该文件订阅输入事件。26.1.2 的同构代码在该线 `client/TargetSelectionClient.java`(约 `:680`/`:719` 的 `event.setCanceled(true)`)。
15. **绿洲女王 nardis 语义变更(2026-09-27 用户裁决,晚于提交 `8e59e923` 的实现;迁移时**必须按新语义**,勿照旧实现)**:⚠️ **本条第 ①–⑦ 与紧随其后的「实现落点」「F1 修复」整段描述的是当日更早的「冻结(使用中)」方案 —— 该方案已于同日晚些时候被用户推翻;一切以本条末尾的【最终语义(2026-09-27 终版)】为准。** 原文保留仅为追溯:① **给牌构成**由「3 张随机(`CardCategory.ALL`)」改为 **2 张战斗牌 + 1 张效果牌**(战斗池 `CardCategory.BATTLE` 攻击+防御**混合随机 2 张**、效果池 `CardCategory.EFFECT` 随机 1 张;专属牌继续排除;仍走 `VitaminPillChipItem.giveCard` 漏斗;放不下就少发、绝不落地);② **新增冻结**:恢复立牌**统一锁定态** —— 临时牌被全部用光或 3:00 到期之前主动技能处于「使用中」**不可再释放**,反馈照搬其它立牌(提示「使用中」+ 剩余时间);③ **解冻先到者**:牌被全部用光 ⇒ 立刻解冻**并同时移除 `nardis_privilege` 效果**(HUD 计时器消失;防抖要求见下),3:00 到期 ⇒ 清空剩余临时牌后解冻;④ **冷却与冻结并行**:释放当刻即开始玩家级冷却(默认 180 秒,沿用既有减免机制),解冻时**不再追加**新冷却 ⇒ 解冻后冷却已过即可立即再释放;⑤「先清空旧临时牌再发新的」降级为**安全网**(正常玩法被冻结挡住,仅在效果被外力移除等异常情形生效),**不得删除**;⑥ **防抖硬约束**:`TemporaryCardUtil.tick` 的「无效果⇒清临时牌」与新增的「无临时牌⇒移除效果并解冻」互为逆操作,必须保证不会每 tick 反复增删效果、也不会在释放当刻发牌未完时被误判为 0 张而自我解冻。**实现落点(2026-09-27 两线同批落地)**:`TemporaryCardUtil` 增 `GRANT_BATTLE_COUNT=2`/`GRANT_EFFECT_COUNT=1` 与 `grantNardisPrivilege(Player)`(战斗牌**先发**、两类各自重算空槽)+通用漏斗 `grantRandom(Player, CardCategory, int)`(**2 参重载 `grantRandom(Player,int)`=`ALL` 必须保留** —— 探针 `nardigive` 直接调它,删了会打断测试资产);解冻(a) 写在 `TemporaryCardUtil.tick` 尾段(`fx==null && !hasCards ⇒ return` / `hasCards ⇒ return` / `fx.getDuration() >= DURATION_TICKS ⇒ return` 三重防抖后才 `ModEffectRemoval.remove` —— **直接 `player.removeEffect(...)` 不可用**,`astral_dice:*` 会被拦截);安全门写在 `NardisSignItem#handleUse` 客户端早退之后、`purgeAll` 之前(`countFreeSlots(player) < TemporaryCardUtil.MIN_FREE_SLOTS_TO_CAST` ⇒ `sendSignActionBar(player, "msg.astral_dice.nardis_inventory_full")` + `InteractionResultHolder.fail` ⇒ 不冷却/不施效果/不冻结/不发牌/不清旧牌;**阈值 `MIN_FREE_SLOTS_TO_CAST = 3`(2026-09-27 用户**二次**裁决,由当日更早放宽的 2 回调;当前值 = 3)** —— 沿革:原为 3 ⇒ 当日曾放宽为 2(唯一理由「卡牌 `stacksTo(64)` 可堆叠 ⇒ 同 id 临时牌并进一格,2 格也收得下 3 张」)⇒ 该放宽仅短暂生效、随后因卡牌堆叠一度取消而**回调为 3** ⇒ 卡牌堆叠**已恢复**(见下),理由重新成立,但用户裁决**维持 3**(语义更稳:任何随机结果都发满一整套);现语义 = 主物品栏空槽 `< 3` ⇒ **拒绝释放**(零消耗:不冷却、不施效果、不发牌、不清既有临时牌),门槛通过时空槽必然够发满一整套 2 战斗 + 1 效果 ⇒ `grantRandom` 的「少发、绝不落地」在正常情况下不可达(仅安全网);各线 × 三语 `msg.astral_dice.nardis_inventory_full` 同步为「需要 3 个空格 / 3 free slots needed / 3 スロット必要」;⚠️ 改动该常量**必须**联动这 9 份 lang 与探针 `nardiinv` 的 `fill` 缺省 reserve(= 阈值),并按新边界重写引用「空槽 2 ⇒ 允许」的用例断言;**`NARDIS-SIGN-*` / `NARDIS-TEMP-GUARD-*` 用例文件在 1.3.1 锁版交付清理(`bbbbc102`)时已移出仓库**,当前 `scripts/test/cases/` 下无 nardis 用例,门槛面由本批新增的 `NARDIS-GATE-<ver>.json` 承担)**发放顺序保持战斗牌优先、各张独立重算空槽**(放不满就少发、绝不落地);冻结三件套 = `NardisSignItem` 覆写 `startActiveLockOnUse`(读回 `instance.getDuration()` 写 `beginActiveLock(player, SIGN_ID, now + dur)`)/`isGateEffectActive`/`cooldownRunsDuringLock=true`。**`BaseSignItem` 唯一结构性改动** = 新增 `protected boolean cooldownRunsDuringLock(Player)`(**默认 `false` = 既有串行语义,其余立牌逐字不变**)并把 `endLockAndStartCooldown` 拆出 2 参私有重载(`cooldownAlreadyRunning` 为真时解锁**只从剩余冷却里抵扣一次减免池、不追加新冷却`,为假时原实现逐字保留);解锁时经 `lockSignItem(signId)` 反查注册表(与 `isSignActiveLocked` 同一路径,解析失败按 `false` 兜底=旧行为)。**新 lang 键**(两线 `zh_cn`/`en_us` 各 +1,键数 736 → **737**):`msg.astral_dice.nardis_inventory_full` = 「物品栏空间不足（需要 2 个空格），无法获得临时牌」/「Not enough inventory space (2 free slots needed) - cannot gain temporary cards」;提示走既有立牌反馈通道 `sendSignActionBar`(黄字 ActionBarPayload),**不是**裸 `displayClientMessage`。**已登记的三条推论(不修)**:① 卡牌物品 `stacksTo(64)` **可堆叠**(2026-09-27 曾短暂取消、同日已恢复):若门槛放宽为 2,恰好 2 格时两张战斗牌同 id(约 `1/9`)会并进一格、余下 1 格收下效果牌 ⇒ 3 张全放得下;随机到**不同**牌时则只有 `grantRandom` 的「少发、绝不落地」截断 ⇒ 恰好 2 格时常见结果是只发 2 张(无效果牌) —— 正是为避免这种不确定性,用户裁决**门槛维持 3**;② 解锁时若冷却已过完,冻结期累计的 `sign_active_reduction_pool` **作废**(纯减法口径的必然结果,结转需新附件);③ `cooldown_end` 是绝对 gameTime 而效果时长离线冻结 ⇒ 长时间离线后重登可能出现「冷却已过、冻结尚存」(并行语义的必然推论)。**文案同步(同批,仅 lang 4 文件)**:`effect.astral_dice.nardis_privilege.description`、`tooltip.astral_dice.sign.nardis_active`(第 1 行与第 4 行)、`astral_dice.guide.entry.nardis_sign.1/.3` 里「3 张随机(全部战斗与效果牌)」与「效果生效中再次释放先清空旧牌再发 3 张」的旧描述必须改成「2 战斗 + 1 效果」与「用光或结束后才能再次释放 + 使用中不可释放 + 空位不足(<3)则阻止释放」;patchouli 的 `entries/signs/nardis_sign.json` 只引用 lang 键、**无字面文案**,不用改。**F1 修复(2026-09-27,由 R2 独立只读验证发现)**:锁定硬上界 `sign_active_lock_end` 与 `sign_active_cooldown_end` 都是**绝对 gameTime**,而门控效果 `nardis_privilege` 的时长**只在服务器运行且玩家在线时流逝**(实体不 tick ⇒ 效果时长离线冻结;`EffectTimerGuard` 的绝对记录又在 `PlayerLoggedInEvent` 被 `clear`)⇒ **多人服务器**上「离线时长 > 剩余冻结时长」后重登时,上界与冷却双双已过、而效果与临时牌都还在 ⇒ 冻结提前结束、冷却被归零(`remaining = max(0, cdEnd-now) = 0`)、且该路径**不清剩余临时牌** = 一次免费刷新(单人存档因「停客户端=停服务器」不暴露)。修复 = `BaseSignItem` 新增**默认 `-1`** 的钩子 `protected int gateEffectRemainingTicks(Player)`,并在 `tickSignActiveLock` 的非忍者分支、`isSignActiveLocked` **之前**插入 `realignLockEndToGateEffect(...)`(`lockEnd<=0 || now<lockEnd` 早退 → 解析立牌 → `remaining<=0` 早退(**默认立牌在此短路,写操作永不执行** → 其它立牌含忍者逐字不变,仅解冻那一拍多一次查表)→ `!isGateEffectActive` 早退 → `setSignActiveLockEnd(now + remaining)`);nardis 覆写返回 `nardis_privilege` 的 `getDuration()`。对齐**单调向后、同 tick 幂等**(写完即 `now<lockEnd`,forge START/END 两遍调用第二遍早退;附件不 `.sync()` 故无网络包)。**两条语义后果(契约直接推论)**:① nardis 从此**「外部刷新效果不延长锁定」不再成立**(刷新后下一次对齐会把冻结延到与效果一致),其余立牌仍保留该性质;② 在线自然到期那一拍守卫会按 1 tick 重施加效果 ⇒ 解冻**推迟 1 tick(50ms)**,不抖动。⚠️ **26.1.2 有同一缺陷**(该线 `BaseSignItem.java:257` 同样的 `lockEnd` 早退)⇒ 迁移时必须一并补。**已登记不修(R2 报告 F2–F8,已逐条判定)**:F2 = 1.20.1 只靠 5 个 mixin,对**第三方**模组里覆写 `mayPlace` 且不调 super 的槽无效(平台固有限制、非本批引入,该线 mixin 注释已自认);F3 = `countFreeSlots` 只数主物品栏,而 `Inventory#add` 还能并入副手 ⇒ 门槛只会更保守(少发,不会落地);F4 = 鼠标光标上的临时牌不计入 9 张上限(**2026-09-24 起 `purgeAll` 已覆盖光标栈与「打开的卡牌栏容器」⇒ 死亡/到期不会再漏掉这两处的牌**);F5 = 冻结使 `isSignActiveLocked()` 为真,**翻转**若干冷却减免消费者的分支(`FateGuidanceCardItem`/`JasmineSignItem`/`LuluSignItem` 由「立即扣减运行中冷却」改为「入池」),默认常量下(nardis 冷却基准 ≤ 冻结时长,两者同 3600t)解锁时 `remaining ≡ 0`、池抵扣为空操作 ⇒ **代数等价、无可观察回归**;F7 = 第三方否决效果时可能「吃冷却 + 3 张牌被下一拍清掉」,原版玩家 `canBeAffected` 恒真故不可达;F8 = 防抖那一拍不可达(安全门保证发满)。**F6 裁决(用户 2026-09-27)**:**冻结期「电流核心」整段失效符合本意、不改** —— 它是既有锁定态框架对**所有**立牌的既有行为(`performSkill` 第 0 步锁定拒绝在冷却分支之前;`CurrentCoreChipItem` 另有第二道同判据纵深防御),与立牌种类无关,不为 nardis 开特例。另:jasmine/fen/misaki/nancylu/papara/parunan/fanny 等「效果时长型硬上界」立牌在多人服务器上有**同类**墙钟漂移(冻结提前结束),但影响面不同(无清牌问题、冷却本就串行),按最小改动**未扩展**;新钩子已就位,如需可逐个覆写。**【最终语义(2026-09-27 终版,以本段为准;上文 ①–⑦ 与 F1 段均已作废)】**:① **不进入冻结** —— 主动技能**删掉全部锁定态覆写**(`startActiveLockOnUse`/`isGateEffectActive`/`cooldownRunsDuringLock`/`gateEffectRemainingTicks` 四个一个不留)⇒ 回到普通立牌路径,**释放当刻即开始玩家级冷却(默认 180 秒,可减免)**,效果生效期间可再次释放,只受冷却限制;② **再次释放不清空旧临时牌**(释放路径里的 `purgeAll` 删除;`purgeAll` 现共**三处**合法调用:死亡清理 `PlayerLifecycleHandler`、**卸下立牌 `NardisSignItem#clearSignData`(2026-09-27 用户裁决「卸除即清理」)**、`TemporaryCardUtil.tick` 的「无效果⇒清牌」安全网),每次再发一整套 **2 战斗 + 1 效果**并**叠加**;③ **每次释放把 `nardis_privilege` 有效期重置为 3600 tick**;④ **牌被用光不再提前结束效果**(`tick` 的「无牌⇒移除效果」分支与其 `getDuration() >= DURATION_TICKS` 防抖一并删除);⑤ **临时牌上限 9 张**:`MAX_TEMPORARY_CARDS = 9`,`current = countTemporaryTotal(player)`(= 物品栏 0..35 含主手 + 副手,按数量 + 骰子 `weapon_enhancement.appliedStones` 中 `temporary()` 条数),`current >= 9` ⇒ 拒绝(新键 `msg.astral_dice.nardis_card_limit`,**零消耗**),否则发放**夹取到上限**(`budget = 9 − current`,战斗牌 `min(2,budget)`、效果牌 `min(min(1), budget−已发战斗牌)`)⇒ **总数永不超 9**;判据顺序 =**冷却 → 上限 → 物品栏空位(`MIN_FREE_SLOTS_TO_CAST = 3`)**;⑥ **产品侧为冻结加的整台机械已全部撤回**:`BaseSignItem` 用 `git checkout c8a5e220~1 -- <两线路径>` 还原,`git diff c8a5e220~1 -- <BaseSignItem>` **必须为空**(即与冻结机制引入前逐字一致,其它立牌零回归面)。**效果时长重置的确定性手段(关键,勿退回旧写法)**:效果已存在 ⇒ `player.forceAddEffect(全新 3600 实例, null)`(**无条件替换实例**,不经 vanilla `update` 合并 ⇒ 剩余必然 3600;与客户端处理 `ClientboundUpdateMobEffectPacket` 同一 API ⇒ HUD 同步)+ **显式 `EffectTimerGuard.record(player, refreshed)`**(因 `forceAddEffect` **不发** `MobEffectEvent.Added`,而记账钩子挂在该事件上);效果不存在 ⇒ 常规 `EffectTimerGuard.apply`。**为什么必须显式 record**:守卫记**绝对结束刻**并取 `max(prev.endTick, now+duration)`,其 `tick` 会把「实际剩余 > 预期 + `CLAMP_TOLERANCE`(=20)」**裁回**预期 ⇒ 只 `forceAddEffect` 不 `record` 会被下一拍裁回旧值(实测 3531,即旧版 `apply` 的失败形态)。全程**不移除**效果 ⇒ `tick` 的「无效果⇒清牌」无窗口;重登时 `EffectTimerGuard.clear` 已清账,效果带存档剩余时长回来。**已登记口径边界(本批不改)**:`current` **不含鼠标光标** `containerMenu.getCarried()`(把临时牌提在鼠标上时不计入 9 张、也不被 `purgeAll` 清理;与 R2 的 F4 同一处),亦不含末影箱/护甲槽/地面掉落物;`current` **含已装配到骰子的**。**26.1.2 状态(2026-09-27 实测更正)**:⚠️ 此处原记「该线仍是旧行为(且无 9 张上限)」——**已过时**。实测:该线 `TemporaryCardUtil` 已含 `GRANT_BATTLE_COUNT=2`/`GRANT_EFFECT_COUNT=1`/`MAX_TEMPORARY_CARDS=9`/`MIN_FREE_SLOTS_TO_CAST=3` 与 `grantNardisPrivilege`,且本批新增的 `NARDIS-GATE-26.1.2` 实机 **PASS**(空槽 2 ⇒ 拒绝且零消耗 `cd_unchanged=1:granted=0:n_fx_on=0`;空槽 3 ⇒ `granted=3:t_battle=2:t_effect=1:n_fx_on=1:cool=3600`)⇒ **本段最终语义各线已一致**;仍待办 = 迁移清单第 14 条(ESC 输入放行)。
16. **立牌锁定态「离线时钟漂移」修复(2026-09-27,两线;26.1.2 **未改动**,迁移时必须一并带走)**:① 新玩家附件 `sign_active_lock_last_seen`(long,**服务端专用、不 `.sync()`**;1.21.1 走 `AttachmentType.serialize(Codec.LONG)`、1.20.1 走 `AttachedDataKey`(**不得** `.inMemory()`,且**不进** `SYNCED_KEYS`))+ get/set 包装;② `BaseSignItem.beginActiveLock` 末尾落笔 `lastSeen = gameTime`、`endLockAndStartCooldown` 末尾清零;③ `tickSignActiveLock` **步骤 0**(客户端早退之后、`signId` 读取与任何 `return` 之前):`gap = now − lastSeen`,`gap > 1` 时把 `sign_active_lock_end` 与 `sign_active_lock_grace_end`(各自 `> 0` 时)各 `+= gap`;随后仅在取值变化时刷新 `lastSeen`(无锁定/无宽限 ⇒ 0)。**四条硬约束(改错就会出事故)**:ⓐ **`gap > 1` 才补偿** —— 写成 `gap > 0` 会每拍自我延长、锁定永不解;ⓑ **补偿必须早于 `isSignActiveLocked` 判定与任何早退**;ⓒ **绝不补偿 `sign_active_cooldown_end`**(冷却照旧离线也流逝,这是既有预期);ⓓ **必须确认该附件随玩家存档持久化**(1.21.1 `Entity.saveWithoutId` 的 `neoforge:attachments`;1.20.1 `AstralData.persistentStore`→`ForgeCaps`;与 `sign_active_lock_end` 同链,不持久化则整个方案失效)。⇒ 一次覆盖 `fen`/`jasmine`/`misaki`/`papara`/`parunan`/`fanny`/`nancy_lu` 的硬上界 **与忍者宽限**(忍者从此是「**在线** 1:00」而非「墙钟 1:00」)。④ **`nancy_lu` 同源残留 3 处**(必须一起迁移):`onCurioTick` 到期 sweep 取 `max(nancy_lu_hidden_until, sign_active_lock_end)`(**决定性** —— 不修则重登后 1 tick 内清掉隐身实例,而隐身正是该三态锁定的门控效果,补偿好的锁定会被一起打死)、`onAttackWhileHidden` 与 `isHidden` 改读 `isSignActiveLocked`、`isHiddenClient` 去掉绝对刻比较(改「键非零 + `hasEffect(INVISIBILITY)`」)。⑤ 调试 dump 加只读行 `sign_active_lock_last_seen`(`AstralPartyCommand` 的 `DUMP_GROUP_SIGN`,仅用于实测取证持久化)。⑥ **已登记不修**:`nancy_lu_active_bonus_until`(2400t;离线跨越后会在隐身仍在时提前清掉主动加成与 `NANCY_LU_HACK`,方向为玩家不利、无利用面;其截止刻与锁定上界**不同长** ⇒ 「取 max / 读已补偿锁定态」两法皆无效,通用修法需耦合或加新键,**不值当**)、`nancy_lu_ender_pearl_immune_until`(20t 战斗内短窗口)。⑦ **测试侧待办**:`LOCK-OFFLINE-{1.21.1,1.20.1}`(L1–L7)+ `resetActiveLock` 补第 6 个键 + 所有直接写 `sign_active_lock_end` 的脚手架补写 `lastSeen = now`;历史用例 `NANCY-LU-CLOAK` 的 `doNancyExpire` 若复活需把硬上界对齐到同一过去刻。⚠️ **本修复的游戏内验证按用户指示延后**(代码已两线落地并构建通过,实机读数待补)。
17. **蛟龙立牌(mamushi)资产与注册 + 三组「配方网格重合」修复(2026-09-27,两线;26.1.2 **未改动任何文件**,迁移时必须一并带走)**:① **物品** `mamushi_sign`(蛟龙立牌,传奇 = 物品层 `ASTRAL_DICE_LEGENDARY`;本仓「传奇」用的就是 `UNCOMMON`)、类 `item/sign/MamushiSignItem`(**只有 javadoc + 构造器**:未覆写 `handleUse`、无被动钩子 ⇒ 主动走 `BaseSignItem` 默认实现「WARN + `InteractionResultHolder.fail`」,**技能(主动/被动)与专属卡牌「撕咬」/「龙之咆哮」由同日第二批落地 —— 见下条 18**(本条只覆盖资产与注册,是第一前置;当时本类确实只有 javadoc + 构造器);注册面 = `item/ModItems`(NARDIS_SIGN 之后)、`init/ModCreativeTabs`(传奇段)、`datagen/ModItemModelProvider`、`datagen/ModRecipeProvider`、`data/astral_dice/tags/item/signs.json`(该线为 `tags/items/`)、`data/curios/tags/item/stand.json`(同上)、手册 `entries/signs/mamushi_sign.json`(**只有 `patchouli:crafting` 一页,无 spotlight/text 占位页**;`sortnum`=20)、lang 只加物品名 `item.astral_dice.mamushi_sign`(「蛟龙立牌」/「Mamushi Sign」,两线各 **739/739**)、贴图 `textures/item/mamushi_sign.png`(自 `images/蛟龙立牌.png` 逐字节复制,两线同 sha256 `35711E2F…`,32×32)。② **配方** = 「钻石骰子 + 黄金星盘」传奇档,但**不得与 `fen_sign` 同表** ⇒ `SPS/SES/GDG`(S=**海晶灯**〔2026-09-23 由海晶碎片改〕、P=金块、E=空白立牌、G=黄金星盘×2、D=钻石骰子);空白立牌置中、骰子固定中下。③ **同批修复三组配方网格重合**(2026-09-27 用户裁决「三组一起拆开」):`teru_sign` 改 `GCG/LEL/ZPZ`(**荧石**×2〔2026-09-23 由荧石粉改〕,原与 zhao 同为 `GCG/RER/ZPZ`)、`nardis_sign` 改 `CYC/TET/TDT`(仙人掌×2,原与 padman 同为 `WYW/TET/TDT`)、`mamushi_sign` 用 `SPS/SES/GDG`(原照抄 fen ⇒ 同格);`zhao_sign` / `padman_sign` / `fen_sign` **保持原样**。判据与后果见上文「新增立牌时的要求」第 6 条末段。④ **新增静态守门** `scripts/verify/verify_crafting_recipe_uniqueness.py`(已进 `TESTING-SPEC.md` §9;shaped 按「裁剪四周全空行/列后的 3×3 单元格矩阵」判重、shapeless 按材料多重集判重、并做 shaped↔shapeless 交叉判定;**必须在 `runData` 之后跑**);两线 `runData` 后期望读数 `shaped=91 shapeless=27 collisions=0`(2026-09-21 怪力侦探批 87 → 88、人偶师批 88 → 89、飞星批 89 → **91**;26.1.2 当时为 `shaped=83`,该线尚无 zhao/teru/nardis/mamushi/sherry/hanna;⚠️ **2026-09-23 复核:各线均已 `shaped=91 shapeless=27 collisions=0`** —— 26.1.2 已补齐这些立牌,上句的 83 已过时)。⑤ **技能与两张专属战斗牌已于同日落地**(本条只覆盖资产与注册,是其前置;完整语义/落点见下条 18)。⑥ **同批补漏(静态守门发现)**:上一批 nardis 漏登记的**赏金板奖励池**条目已补 —— `nardis_sign`(稀有 RARE)写入 `data/bountiful/bounty_pools/bountiful/astral_rews.json`(`rarity=RARE`、`unitWorth=1400`,与同为黄金骰子档的 `lulu_sign` 一致;条目追加在 `ren_sign` 之后 = `ModItems` 注册序;两线文件**逐字节相同**、MD5 `EA5F23A2…` 改后仍相同);**蛟龙 mamushi(传奇 UNCOMMON)按规则不进任何池**(`teru`/`zhao` 同为传奇亦不入池)。修复前 `verify_bountiful_pools.py` 两线各报 `缺失条目(1): ['nardis_sign']`,修复后 `RESULT: ALL OK`。
18. **蛟龙立牌技能 · 觉醒/真龙形态 · 连锁反应 · 撕咬/龙之咆哮(2026-09-27 同日第二批;26.1.2 侧**未改动任何文件**,迁移时必须一并带走)**:① **4 项用户裁决** —— 觉醒按**受益人数**计(同一发牌事件内按受益人去重、单次封顶 3 层;自己给自己发牌不计)/ 多张撕咬**每张各 +1 层**(加成恒 `min(觉醒,4)` 且**实时**)/ 真龙形态的「取消范围限制」= **同维度全体**(仍 32 人上限 + 距离升序)/ 撕咬加成**实时**非快照。② **2 个新效果** `mamushi_dragon`(真龙形态,常驻 `Integer.MAX_VALUE` + tick `refresh`,图标逐字节复制立牌贴图)、`dragon_roar_break`(破防,`ARMOR` 属性修饰器 **-8** = 减 4 点防御,1:00,图标逐字节复制「龙之咆哮」卡牌贴图)。③ **3 个新附件键** `mamushi_awakening`(int,**sync** + `copyOnDeath`)/`mamushi_bite_bonus_active`(bool)/`mamushi_forced_cooldown_until`(long) + `DeathPreservedBonuses` 第 3 槽位 + 1.20.1 `AstralData#onPlayerClone` 白名单(1.20.1 synced 29 → 30)。④ **发牌漏斗加 giver(唯一挂点)**:`VitaminPillChipItem.giveCard(Player giver, Player receiver, ItemStack card)` 重载,成功入包分支调 `MamushiSignItem.onCardGivenToOther`;`RandomCardHandler.giveCards`/`giveCardTo` 与 `YouHaveIHaveCardItem` 改传 giver;`GiveoutScope.maxTargets >= 0` 由 `Collections.shuffle` 随机抽样改为**距离升序取最近 N**,新增 `aroundWithTeam(range,maxTargets)` / `wholeDimensionWithTeam(maxTargets)` 工厂(**保留 API,当前零调用**)。⚠️ **主动技能的目标集合在 R1 复核后被改为「自管」——迁移时必须按修正后的语义实现,勿照 `GiveoutScope` 旧写法**:`MamushiSignItem.collectActiveTargets(Player wearer, boolean dragon)` = 严格**同维度** → 排除自己 → **有队伍只取同队**(`EventTargetCollector.hasAnyTeam` + `collectTeamPlayers`,库侧可能含其它维度队友 ⇒ 仍按维度过滤)/ **未组队不做队伍过滤**(自己取 `ServerLevel.players()`,**不得**使用库的「无队伍 ⇒ 全服在线」回退)→ 距离 ≤ 12(**真龙形态不限**)→ 距离升序(UUID 平局)→ **排序后**截断 32。原写法 `aroundWithTeam(12)` 的语义是「12 格内全部玩家 ∪ 队友不限距离」,会让**非队友**与**超距队友**也拿到牌,与用户原文「12 格内所有**友方队友**」不符。**同批另修**:无主(缺 `owner_uuid`)撕咬 → 龙之咆哮的归属,两线统一为**绑定转换者**(有主时原样保留)。⑤ **强制冷却**:`BaseSignItem` 新增 `forcedActiveCooldownTicks()`(绕过 `WeirdDiceHandler`,直接把 `max_cooldown` 与 `cooldown_end` 写成 1200)与 `forcedCooldownUntil()`(**硬闸门,早于电流核心判定**);`CurrentCoreChipItem` 对 mamushi 返回 `FINISH_NOT_ENOUGH` 并提示 `msg.astral_dice.mamushi_cooldown_locked`(该分支属纵深防御)。⑥ **两张专属战斗牌**:`attack_card_bite`(费用 2/耐久 1/定值 +3)、`attack_card_dragon_roar`(费用 3/耐久 5/定值 +3 + 命中施加缓慢 III 与破防),`CardRegistry` 必须**同时**补 `defaultUses` 与 `minRoll`/`maxRoll` 分支(漏 `defaultUses` 会静默回退成 10 次);⚠️ **专属守门是既有缺口** —— `CardItem` 原本**没有任何** owner 检查,本批在 `CardInventoryMenu` 攻击/防御两个 `mayPlace` 加 `isExclusive && !canUse ⇒ false`,并把两牌加入 `ExclusiveCardUtil.isExclusive` 硬编码列表、`is_exclusive.json` 标签与 `registerExclusiveCard`(**不进 `attackCards()` ⇒ 天然不在随机池**、无配方、不入赏金池)。⑦ **文案**:两份 CHANGELOG 各 +3 条(立牌 1 + 两张牌 2),中英 **372:372**;lang 两线 **760/760** 且跨线键集 diff = 0、本批键取值逐字一致;三份手册条目两线 SHA256 相同。⑧ **本轮验证**:两线 `runData` 生成两张卡模型(`written: 2`);两线 `mt_build` OK;`tooltip_color_audit` 仅剩既有 12 处 teru `50%`;`verify_crafting_recipe_uniqueness` 仍 0 重合;`check_lang_sync` 各线 OK。⑨ **未做(如实登记)**:游戏内行为验证(用户已延后)、探针与用例、26.1.2 迁移。
19. **怪力侦探立牌(sherry)资产 · 技能 · 投掷飞行(2026-09-21;两线已落地,26.1.2 侧**未改动任何文件**,迁移时必须一并带走)**:① **物品** `sherry_sign`(怪力侦探立牌,史诗 = 物品层 `ASTRAL_DICE_EPIC`;英文名 **`Sherry Sign`** 按角色名而非称号直译 —— 用户裁决)、类 `item/sign/SherrySignItem extends BaseSignItem`(覆写 `handleUse` / `activeCooldownBaseTicks` / `onCurioTick` / `clearSignData`,并在本类上挂一个带 `@EventBusSubscriber` 的 `@SubscribeEvent` 订阅器 —— 「侦探出击」计层);注册面 = `item/ModItems`(`MAMUSHI_SIGN` 之后)+ `init/ModCreativeTabs` + `datagen/ModItemModelProvider` + `datagen/ModRecipeProvider` + `data/astral_dice/tags/{item|items}/signs.json` + `data/curios/tags/{item|items}/stand.json` + 手册 `entries/signs/sherry_sign.json`(**spotlight + text×2 + crafting 四页**,`sortnum`=21)+ lang 11 键 + 贴图两张。② **配方** = 「钻石骰子 + 黄金星盘」史诗档 ⇒ `PBP/AEA/IDI`(P=黄金星盘×2、B=书、E=空白立牌、A=铁砧、I=铁块、D=钻石骰子);**⚠️ 2026-09-25 用户裁决:D 由钻石骰子改紫晶骰子(网格不变 ⇒ 与 moses/nancy_lu 的同档关系作废)**;空白立牌置中、骰子固定中下;六个填料的格位与同档 `moses`(`GPG/TCT/PZP`)/`nancy_lu`(`YFY/BLW/PZP`)及全部其它立牌**均不复用**,须保持 `verify_crafting_recipe_uniqueness.py` **0 重合**。③ **效果** `sherry_reasoning`(推理时间;层数真值在附件、效果只作 HUD 镜像(层数 = `amplifier + 1`)、BENEFICIAL、`Integer.MAX_VALUE`、图标 `textures/mob_effect/sherry_reasoning.png` **从立牌贴图逐字节复制**;注册后两发布线效果数 **39 → 40**)。④ **附件键 1 个** `sherry_reasoning_layers`(int,**不 `.sync()`**;1.21.1 `.copyOnDeath()`、1.20.1 进 `AstralData#onPlayerClone` 白名单 **+** `DeathPreservedBonuses` **第 4 槽位**(立牌掉落触发的 `onUnequip → clearSignData` 会抢先清零,两层缺一不可)—— 客户端 tooltip 的层数计数器读的是**已同步的效果实例**,不读本键 ⇒ 故本键不进 `SYNCED_KEYS`);玩家级附件计数 1.21.1 **81 → 82**、1.20.1 **83 → 84**,1.20.1 synced 键**不变**(30)。⑤ **三处挂点**:`combat/DiceCombatModifiers` 追加攻击修饰器(实时读层数,每层 +1)、`event/ChipDamageHandler` 在 LOWEST 阶段追加**纯减伤**(层数 + 挚友守护,**刻意不带磨刀石/安全气囊的「不可致死保护」**)、`combat/DiceCombatEvents` 赐福结束段调 `SherrySignItem#onDiceBlessingEnded`。⑥ **`BaseSignItem` 结构性改动**:新增 `protected int activeCooldownBaseTicks(Player)`(**缺省 = `WeirdDiceHandler.signCooldownTicks(player)`,其余立牌逐字不变**),并把冷却段的取值改为 `forced > 0 ? forced : activeCooldownBaseTicks(player)`;与 `forcedActiveCooldownTicks()` 的分工 = 「自定义基础值、仍走减免链」↔ 「强制值、不受任何减免」。⑦ **投掷执行器** `combat/SherryThrowManager`(新增):逐 tick 水平线性插值 + `ARC_HEIGHT × 4t(1−t)` 抛物线;**飞行期 `setNoAi(true)`、每 tick 归零 `fallDistance`**(避免原版坠落伤害)、落点那一 tick 恢复原 AI 并结算 `2 + bonus` 点伤害 + `MarkManager.apply`;作业表按 `ResourceKey<Level>` 取 `ServerLevel`、**服务端内存态不持久化**;平台差异 = 1.21.1 `ServerTickEvent.Post` ↔ 1.20.1 `TickEvent.ServerTickEvent` + `phase == END` 早退(照 `event/LivingPageFlightScheduler`)。⑧ **「挚友守护」按注册 id 字符串匹配 `astral_dice:hanna_sign`**(人偶师立牌尚未落地 ⇒ 不引用 `ModItems.HANNA_SIGN` 以免编译期依赖;hanna 落地后被动**自动生效**,迁移时保持该写法)。⑨ **赏金板**:sherry(史诗 EPIC ⇒ 非传奇)**必须进** `astral_rews.json`(`rarity=EPIC`、`unitWorth=3400`,与同档 `moses`/`nancy_lu` 一致;条目追加在 `nardis_sign` 之后 = `ModItems` 注册序;两线文件**逐字节相同**、sha256 `C3F19D72…`)。⑩ **文案**:lang 两线 **771/771**、跨线键集逐字一致;手册 `entries/signs/sherry_sign.json` 两线 sha256 相同;两份 CHANGELOG 各 +1 条(中英条目数与顺序一致)。⑪ **本轮验证**:两线 `runData` 各 `written: 3`(模型 1 + 配方 1 + 进度 1);两线 `mt_build` OK;`check_lang_sync` 两线 exit=0;`tooltip_color_audit` PASS(0);`verify_crafting_recipe_uniqueness` / `verify_bountiful_pools` 全绿。⑫ **未做(如实登记)**:游戏内行为验证(用户已延后)、探针与用例、26.1.2 迁移。
20. **人偶师立牌(hanna)资产 · 技能 · 路过判定(2026-09-21;两线已落地,26.1.2 侧**未改动任何文件**,迁移时必须一并带走)**:① **物品** `hanna_sign`(人偶师立牌,稀有 = `ASTRAL_DICE_RARE`;英文名 **`Hanna Sign`** 按角色名定 —— 与 `Sherry Sign`/`Mamushi Sign` 同风格,**同时把 sherry 侧两处英文引用由 `Puppeteer Sign` 改为 `Hanna Sign`**:`tooltip.astral_dice.sign.sherry_passive` 与 `astral_dice.guide.entry.sherry_sign.2`)、类 `item/sign/HannaSignItem extends BaseSignItem`(覆写 `handleUse`/`onCurioTick`/`clearSignData` + 两个 `@SubscribeEvent`:掉落免疫与近战闪避走 `LivingIncomingDamageEvent`[neo]/`LivingAttackEvent`[forge],末影珍珠拦截走 `PlayerInteractEvent.RightClickItem`;骰点钩子由 `DiceCombatEvents` 显式调用);注册面 = `ModItems`(`SHERRY_SIGN` 之后)+ `ModCreativeTabs` + 两个 datagen provider + `signs.json` + `curios stand.json` + 手册 `entries/signs/hanna_sign.json`(**spotlight + text×2 + crafting**,`sortnum`=22)+ lang 19 键 + 贴图 4 张(`textures/item/hanna_sign.png` ← `images/人偶师立牌.png`;`textures/mob_effect/hanna_doll_craft.png` ← `images/人偶制作.png`;`hanna_doll_complete.png` ← `images/人偶完成.png`;**`hanna_float.png` 复用立牌图**)。**本批同时解答了「待办交接」§3 第 5 条的待裁决项**:`人偶完成.png`/`人偶制作.png` = 「人偶制作」(层数镜像)与「人偶完成」(完成态)两个**效果的图标**。② **配方** = 「黄金骰子(无星盘)」稀有档 ⇒ `SQS/LEL/TDT`(S=线、Q=白色羊毛、L=皮革、E=空白立牌、T=木棍、D=黄金骰子);**⚠️ 2026-09-25 用户裁决:两个线位改黄金星盘、D 由黄金骰子改紫晶骰子 ⇒ `GQG/LEL/TDT`(原「黄金骰子(无星盘)」档作废)**;空白立牌置中、骰子固定中下;与同档 `lulu`(`SZS/ZCZ/SDS`)/`padman`(`WYW/TET/TDT`)/`nardis`(`CYC/TET/TDT`)及全部其它立牌**格位与材料多重集均不同**,两线 `verify_crafting_recipe_uniqueness` 期望 `shaped=91 collisions=0`(26.1.2 为 83)。③ **3 个新效果**:`hanna_doll_craft`(人偶制作;层数镜像,真值在附件、**0..6 永不为 7**,达 7 时由立牌归零并转挂完成态)、`hanna_doll_complete`(人偶完成;无限时长常驻状态,卸下立牌时移除)、`hanna_float`(魔女漂浮;**有限时长 1200 tick**,`MOVEMENT_SPEED` +20% —— ⚠️ **平台差异**:neo `ADD_MULTIPLIED_TOTAL` + ResourceLocation id ↔ forge `MULTIPLY_TOTAL` + **UUIDv5 字符串** id `aef19f28-557c-564f-bb6c-e72d5f6926d9`(=`uuid5(NAMESPACE_URL,"astral_dice:hanna_float_speed")`,生成口径同 `jasmine_sweep_speed`);注册后两发布线效果数 **40 → 43**)。④ **4 个新附件键**:`hanna_doll_craft_layers`(int)/`hanna_doll_complete`(boolean)/`hanna_fantasy_cooldown_end`(long)/`hanna_blessing_cooldown_end`(long) —— 均 **不 `.sync()`**;**均不跨死亡保留**(技能原文未声明 ⇒ 不占 `DeathPreservedBonuses` 槽位、不进 1.20.1 白名单);玩家级附件计数 1.21.1 **82 → 86**、1.20.1 **84 → 88**。⑤ **两处挂点**:`PlayerTickEvents` 的 `onPlayerTick(Post)` 在 **`% 20` 早退之前**调 `HannaSignItem.tickPassing`(路过判定,两条被动各有独立 1:00 冷却,冷却内只读两个 long 即早退)、`DiceCombatEvents` 骰点定稿处(zhao 之后)调 `HannaSignItem.onDiceRollResult`。⑥ **闪避的平台差异**:neo 走 `applyDodgeCancel(LivingIncomingDamageEvent)`,forge 走 `applyDodgeCancel(LivingAttackEvent)` 且**必须**补 `DiceCombatEvents#isImmuneToDamage` 一步复刻 1.21.1 的事件阶段(照 `onMosesBrokenDodge`);两线都先判 `isInCounterChain()` 防递归。⑦ **赏金板**:hanna(稀有 RARE ⇒ 非传奇)**必须进** `astral_rews.json`(`rarity=RARE`、`unitWorth=1400`,与同为黄金骰子档的 `lulu`/`nardis` 一致;条目追加在 `sherry_sign` 之后;两线逐字节相同)。⑧ **文案**:lang 两线 **790/790**;`+20%`/`-100%` 必须写成 **`+20%%`/`-100%%`**(ⓘ 实测坑:批量把 `%` 转 `%%` 时**会误伤已转义的 `+20%%`** ⇒ 变成 `+20%%%`,替换必须避免匹配已转义形式);手册条目两线 sha256 相同;两份 CHANGELOG 各 +1 条。⑨ **本轮验证**:两线 `runData` 各 `written: 3`;两线 `mt_build` OK;`check_lang_sync` 两线 exit=0;`tooltip_color_audit` PASS(0);`verify_crafting_recipe_uniqueness` `shaped=91 collisions=0`;`verify_bountiful_pools` `rews 94 ALL OK`;开 jar 核对 4 类 + 6 资源 + 配方 + 790 键 + 贴图 sha。⑩ **未做(如实登记)**:游戏内行为验证(用户已延后)、探针与用例、26.1.2 迁移。
21. **紫色飞星 / 金色飞星筹码 + 飞星粒子 FX(2026-09-21;各线均已落地)**:① **物品** `purple_shooting_star_chip`(紫色飞星,史诗 = `ASTRAL_DICE_EPIC`)/`golden_shooting_star_chip`(金色飞星,传奇 = 物品层 `ASTRAL_DICE_LEGENDARY`);两枚**共用同一物品类** `item/chip/ShootingStarChipItem`(只覆写 `curioTick` 转交执行器 —— 二者差异全在执行器,且触发必须共享冷却,**不能拆两份实现**);注册面 = `item/ModItems`(WHETSTONE_CHIP 之后)+`init/ModCreativeTabs`(**星光类**段 = STAR_COIN_HAMMER 之后)+`datagen/ModItemModelProvider`+`datagen/ModRecipeProvider`+`data/astral_dice/tags/{item|items}/chips.json`+`data/curios/tags/{item|items}/chip.json`+手册 `entries/chips_starlight/{purple,golden}_shooting_star_chip.json`(**spotlight+crafting 两页**,`sortnum`=7/8)+lang 7 键+贴图两张(`textures/item/{purple,golden}_shooting_star_chip.png` ← `images/紫色飞星.png`、`images/金色飞星.png`)。② **新执行器** `combat/ShootingStarManager`(两线各一套,**语义逐字等价**):触发检测挂在筹码 `curioTick`(每 tick;共享冷却 200 tick,**首次触发即写入** ⇒ 两枚同时装备时重复调用**幂等**)、粒子下落走服务端 tick 调度(1.21.1 `ServerTickEvent.Post` ↔ 1.20.1 `TickEvent.ServerTickEvent`+`phase == END`,照 `LivingPageFlightScheduler`)。判定:半径 **3 格**取最近合格目标、「敌对」= `HostileTargets.isHostile(viewer, target)` **再收窄掉「未被激怒的中立生物」**（用户 2026-09-24 裁决「飞星应当只对敌对目标生效」；判据 `ShootingStarManager#isStarTarget`，**有意收窄、非绕过入口** —— 详见「敌对目标」纪律段的第二处豁免)。③ **时序**:粒子起点 = 目标**头顶(碰撞箱上沿)**正上方「行程」处(行程 = 旧口径 × **3.6** = 历史 1.2 × 高度 3)、下落 **10 tick(0.5 秒)**、**落到那一 tick 才结算伤害**;两枚同时装备时紫色先落(t=0→10)、金色在**第一束命中后隔 10 tick** 开始(t=20→30)。⚠️ **2026-09-24 用户裁决调整为「高度提升 3 倍、下落速度加快到 6 倍、双飞星间隔加快到 2 倍」**(改前:行程 ×1.2、20 tick、间隔 20 tick;`FALL_DISTANCE_MULTIPLIER` = 3.6、`FALL_TICKS` = 10、`VOLLEY_GAP_TICKS` = 10)。**粒子**复用「活体书页」轨迹参数(间距 0.45 / 每步 2 粒 / `FLASH` 命中爆闪),但把**不可染色**的 `END_ROD` 换成**可染色且自发光**的自有粒子 `astral_dice:glowing_dust`(选项 `particle/GlowingDustOptions`、客户端 `client/GlowingDustParticle`:覆写光照为全亮 `15728880` + 渲染类型改半透明混合;紫 `0.70,0.42,1.00` / 金 `1.00,0.82,0.29`,scale 1.2)。⚠️ 该粒子的接线段 = `init/ModParticles`(各线同构)+`assets/astral_dice/particles/glowing_dust.json`(贴图取原版 `generic_0..generic_7`)+`client/ModClientEvents#registerParticleProviders`(各线)+主入口注册 —— 漏任一处 = 客户端没有 provider(退回原版未发光 dust 或紫黑方块)。④ **新工具类** `combat/EliteTargets`(**精英/Boss 判定唯一入口**,与 `HostileTargets` 正交 —— 前者判立场后者判强度档位):**血量 > 40 或 护甲 > 20**(用户裁决阈值),或 `BossEntityUtil.isBossEntity`(`c:bosses`/boss 血条),或**神化(Apotheosis)持久化 NBT** 的 `apoth.boss`(`Invader.BOSS_KEY`)/`apoth.miniboss`(`Elite.MINIBOSS_KEY`) —— **不硬依赖 Apotheosis**(未安装则键恒不存在 ⇒ 恒 false);两线均经 `Entity#getPersistentData()` 读取(1.20.1 落 `ForgeData`、1.21.1 落 `NeoForgeData`,**调用面一致**故无需分平台)。⑤ **附件 1 键** `shooting_star_cooldown_end`(long,**不 `.sync()`**、**不跨死亡保留** ⇒ 不进 1.20.1 白名单/`DeathPreservedBonuses`);玩家级附件计数 1.21.1 **86 → 87**、1.20.1 **88 → 89**。⑥ **「星光」复用既有** `item/StarLightManager`(+1 层),**不新建效果**(用户明确:计时器不创建效果,只在 tooltip 显示剩余秒数 —— 见 `ModTooltipHandler.addShootingStarCooldown`)。⑦ **配方**(非进阶 / 「星光」流派):紫色 = `XXX/DBD/PPP`(X=紫水晶碎片、D=星币尘、B=空白筹码、P=星盘)、金色 = `XXX/DBD/GGG`(X=荧石粉、G=黄金星盘);两线 `verify_crafting_recipe_uniqueness` 期望 `shaped=91 collisions=0`(飞星批 89 → **91**)。⑧ **赏金板**:紫色飞星(史诗 EPIC)**必须进** `astral_rews.json`(`rarity=EPIC`、`unitWorth=2800`;条目追加在 `whetstone_chip` 之后 = `ModItems` 注册序);金色飞星为**传奇 UNCOMMON ⇒ 不进任何池**(与星币锤/电磁炮同口径)。⑨ **文案**:lang 两线 **797/797**;两份 CHANGELOG 各 +1 条。⑩ **未做(如实登记)**:游戏内行为验证(用户已延后)、探针与用例、26.1.2 迁移。

22. **26.1.2 接线补齐（2026-09-25；用户指示「一点小收尾：sound 素材不入库（排除），26.1.2 缺失的机制补全」）—— 上方迁移清单第 6–21 条的**资产**此前已迁到该线，但**机制接线**整批缺失；本批一次性补齐并做了全量对等审计**：
  ① **本批补齐的接线**（**只改 `neoforge-26.1.2`，两条发布线零改动**）：`combat/CardRegistry` 补 bite/dragon_roar 的四处分支（`defaultUses`/`maxRoll`/`minRoll`/`register` —— **漏 `defaultUses` 会静默回退成 10 次耐久**）；`item/card/ExclusiveCardUtil#isExclusive` 与 `item/card/RandomCardHandler` 补符卡福/祸 + 撕咬/龙之咆哮共 4 张专属牌；`screen/CardInventoryMenu` 两个卡牌槽补专属守门（并补上该文件**缺的 `item.card.ExclusiveCardUtil` import**）；`combat/DiceCombatModifiers` 补 **6 条攻击修饰器**（zhao「白泽赐福」溢出治疗转攻击力 / teru 降神快照缓存 / teru 狐光「新目标追加」/ nardis「威压」/ mamushi 真龙形态+撕咬锁存 / sherry「推理时间」）；`combat/DiceCombatEvents` 补 **5 处**（撕咬赐福触发、zhao 骰点判定、hanna 骰点、龙之咆哮命中减益、mamushi+sherry 赐福结束）；`event/PlayerTickEvents` 补 **5 处 tick**（`zhao.tickBlessing` / `teru.tick` / `TemporaryCardUtil.tick` / `hanna.tickPassing` 四者**必须在 `% 20` 早退之前**，`HuoCardItem.tick` 在之后）；`event/ChipDamageHandler` 补 sherry「推理时间 + 挚友守护」纯减伤（LOWEST，**刻意不带「不可致死保护」**，那只是磨刀石/气囊口径）；`component/DeathPreservedBonuses` 补蛟龙觉醒**第 3 槽位**；`item/chip/CurrentCoreChipItem` 补蛟龙强制冷却硬闸门（纵深防御）；`resource/ResourceConversion#giveItem` 补**星币钱包吸收钩子**；`event/ModTooltipHandler` 补 **10 个物品**的 tooltip 段（6 立牌 + 撕咬/龙之咆哮 + 符卡福/祸，从 1.21.1 **按行范围逐字抽取**，不手抄）。
  ② **同批修掉的三处「静默缺口」**（都是「资产齐了、机制没接」的同一类，且都不会报错）：1) **`TemporaryCardUtil.tick` 在 26.1.2 从未被任何地方调用** ⇒ 临时牌的「无效果⇒清牌」安全网与「自毁巡查」（非白名单槽位 + 附近地面掉落物）整条不跑；2) `ResourceConversion` 缺钱包吸收 ⇒ 钱包开启时星币仍以**物品**形式进背包（该线 `economy/StarCoinCurrency` 本身与 1.21.1 逐字相同，只是没人调）；3) **7 个数据标签缺条目** —— `data/astral_dice/tags/item/{chips,combat_cards,effect_cards,is_exclusive,signs}.json` 与 `data/curios/tags/item/{chip,stand}.json`，分别漏了 2 枚飞星筹码 / 2 张专属战斗牌 / 符卡福祸 / 4 张专属牌 / 6 个立牌；其中 **`curios:stand` 缺失 = 那 6 个立牌根本无法装进饰品槽**，`curios:chip` 同源 = 飞星筹码装不上（标签是**手写**资源，不随 datagen 生成 ⇒ 加物品时必须手工补，这与「新增物品清单」里的标签项是同一处）。
  ③ **可复用的「接线对等」审计法（本批新增；比方法级 diff 灵敏，建议每次迁移后跑一遍）**：对两条线各做 —— ① 收集本模组**全部顶层类型名**（`^class|interface|enum|record`）；② 逐类型求「被哪些文件引用（`\b名字\b`）」的集合；③ 两线取**集合并差**，**阈值必须取 1**（取 2 会漏掉 `TemporaryCardUtil.tick` 这类**单点**缺口 —— 本批第一次跑就是被阈值 2 漏掉的）。再补三类纯资产面判据：**数据标签的内容集**（`data/**/tags/**/*.json` 的 `values`）、**`src/main/resources` 的文件集**、**`src/generated` 的文件集**（26.1.2 是 `resources + clientResources` **两根**）。⚠️ 三个易漏点：类型引用是**文本匹配** ⇒ 注释里的类名也会命中（命中 ≠ 真缺口，必须逐条人工确认，例如 `AstralDiceMod`/`DataGenerators`/`NeoForgeFixesLog` 的「缺失」全是 1.21.1 专有文件的正常差异）；`tags/items` ↔ `tags/item`（forge ↔ neo）目录名差异要先归一；同理 `recipes/` ↔ `recipe/`、`advancements/` ↔ `advancement/`。
  ④ **两处「不可迁移」的平台差异（本批登记；今后别机械照搬）**：1) 1.21.1 / 1.20.1 的 `data/astral_dice/recipe{s}/suspicious_stew.json`（`minecraft:crafting_special_suspiciousstew`）**不迁 26.1.2** —— 实测 26.1.2 的 `RecipeSerializer.class` 里**已无该字符串**（该原版特殊配方类型已被移除），照搬只会得到一条无效配方；2) `astral_dice.neoforge_fixes.mixins.json`（`fixes/DamageStackSanitizer` / `mixin/fixes/LivingEntityDamageContainerMixin` / `fixes/NeoForgeFixesLog`）是 **1.21.1 专有**的 NeoForge 缺陷绕行，26.1.2 不需要（该线另有 `event/ChipSlotMigrationHandler`）。
  ⑤ **判据**：各线 `gradlew build` SUCCESS + 六处部署落盘 + 开 jar 核到新符号（`CardRegistry` 含 bite/dragon_roar、`DiceCombatModifiers` 含 NardisSignItem/MamushiSignItem/ZhaoOverflow、`DiceCombatEvents` 含 MamushiSignItem/ZhaoSignItem、`PlayerTickEvents` 含 TemporaryCardUtil/HuoCardItem）+ jar 内 7 个标签条目数**回读**正确（`chips` 62 / `combat_cards` 12 / `effect_cards` 17 / `is_exclusive` 6 / `signs` 24 / curios`chip` 61 / curios`stand` 23）；九个守门脚本 EXIT=0（`check_lang_sync` 各线 **812 keys** 一致、`tooltip_color_audit` PASS、`verify_bountiful_pools` ALL OK）；tooltip 覆盖面对等（两线同为 **132** 个 `stack.is(ModItems.*)` 分支、差集为空）。⚠️ **未做（如实登记）**：26.1.2 的**游戏内行为验证与三侧读数 diff**（`TESTING-SPEC.md` §13.2）—— 本批只保证「接线对等 + 构建/守门通过」，实机读数待用户安排。
  ⑥ **同批工程项**：仓库根 `sound/` 已加入 `.gitignore`（用户裁决「sound 素材不入库（排除）」）—— 成品 ogg 早已入库各线的 `src/main/resources/assets/astral_dice/sounds/`，根目录那份只是转换前的 wav 源料。
23. **卡牌商店（2026-10-08；P0 两线同批落地，26.1.2 / fabric 待移植）**：① **新方块** `card_shop`（卡牌商店，**本模组首个方块**）= `block/CardShopBlock` + `block/ModBlocks` + 方块物品 `item/ModItems.CARD_SHOP`；配方 = 3×3 八格 `minecraft:planks` 标签围正中 `astral_dice:star_coin`（掉落表 + `mineable/axe` 标签）。② **新界面** `shop/CardShopMenu`（6 个隐藏货架槽 + 36 玩家槽 + **7 个 `DataSlot`**：货架显示码 bit0 已售 / bit1 降价 / `price<<8`，+ 转账剩余冷却秒）+ `screen/CardShopScreen`（288×187，主视图 + 二级转账面板）+ `shop/CardShopOpener.open(Player)`（方块交互与经商立牌主动**共用唯一入口**）。③ **货架口径**（`shop/CardShopCatalog`，纯数据）：基础 3 格 + 促销 2 格 + 团队 1 格（有经商立牌玩家时，只出战斗牌）= 最多 6；`BASE_PRICE=3` / `DISCOUNT_PRICE=1` / 降价概率 `10%`；卡面纹理 = `textures/gui/shop/card/<物品注册名>.png`（22 张，逐字对齐注册名）；「蓄力」牌门槛 = 骰子星级 ≥ 2。④ **三条玩家操作**：购买（服务端二次校验 `StarEngineEconomy.hasBalance/withdraw` + 本次开店 `sold[]` 限购 1 张/格）、**星光兑换（2:1、无冷却）**、**向其他在线玩家转账星币（5~20、60 秒冷却，附件 `shop_transfer_cooldown_end`）**；转账成功者若**其团队内有经商立牌佩戴者**，自己货架强制一张降价。⑤ **经商立牌主动整体改写**：`handleUse` = 打开商店，**删除**「套现 + 三选一随机增益 + 锁定（生效中）态」；佩戴时 120 秒玩家级冷却（同款链：充能封顶 → 诡异骰子 -50%）；被动（每 60 秒 +1 星光 / 赐福首次骰点 ×2）不变。⑥ **平台接线差异（移植必看）**：1.21.1 = `AttachmentType` + `CustomPacketPayload`/`StreamCodec` + `RegisterMenuScreensEvent` + `useWithoutItem` + `registerSimpleBlockItem`；1.20.1 = `AttachedDataKey` + `SimpleChannel.registerMessage`（**末尾追加 id**）+ `MenuScreens.register`（`FMLClientSetupEvent`）+ 六参 `use` + `BlockItem`，资源目录复数（`loot_tables`/`recipes`/`tags/blocks`）且配方 `result` 用 `"item"`。逐条见 `docs/compat-1.20.1-forge.md` §十。⑦ **工程面**：`verify_resource_integrity（已删除）` 补「方块物品」识别（`registerSimpleBlockItem` + `textures/block/` 备选），详见 `scripts/test/TESTING-SPEC.md` 附录 A 续 65。

   ⚠️ **文案键迁移注记（2026-10-08）**：P0 两线的商店兑换失败提示 = 新键 `msg.astral_dice.card_shop_no_starlight`；旧键 `msg.astral_dice.parunan_active_no_starlight` **只在 P0 两线被删除**（P1 的 26.1.2 / fabric 仍由各自 `ParunanSignItem` 使用、lang 值不动）⇒ 移植卡牌商店时同步迁移该键。

24. **经商立牌 / ATM 机筹码重写 + 会员推荐信筹码追加能力（2026-10-08；P0 两线同批，26.1.2 / fabric 待移植）**：① **经商立牌**：主动更名「**网络购物**」= 远程打开卡牌商店（冷却 120 秒不变；`event/ModTooltipHandler` 的主动标题字面量「套现」→「网络购物」，两线同步）；被动「传奇商人」**整条替换**为五条（见「立牌技能一览」表）——⚠️ 旧被动「每 60 秒 +1 星光」与「赐福首次骰点 ×2 星光」连同 `ParunanSignItem#gainStarlightOnBlessing`、`combat/DiceCombatEvents` 的赐福调用块**一并删除**（该文件不再 import `ParunanSignItem`）。② **ATM 机筹码重写**：移除「装备时 +1 星光」（`onEquip`/`onChipUnequip` 与 `StarLightManager.GRANT_BIT_ATM` 的用法一并移除，**常量本身保留**供 P1 两线继续使用）与「星光兑换 +40%」（`resource/ResourceConversion` 的 ATM 分支删除，该类不再 import `AtmChipItem`）；新能力 = **转账发起者**装备时**转账双方各 +1 星光 +2 星币**（`CardShopMenu#handleTransfer`，两笔发放早于 `StarCoinBalanceSync.notifyChanged`）。③ **会员推荐信筹码追加**：装备期间**自己商店内所有卡牌价格恒 -1**（`MemberRecommendationChipItem#shopPriceReduction`），与 10% 降价叠加可为 **0** ⇒ `CardShopMenu#tryBuy` 改为**允许 0 价**且 **0 价不经过经济接口**（原 `price <= 0 ⇒ return false` 已改）。④ **工程**：两线三语共 9 键改写 + 新键 `msg.astral_dice.card_shop_parunan_enter`（两线三语各 **867** 键）；`docs/compat-1.20.1-forge.md` **无新增平台差异**（本批两线逐字同构，沿用 §十 既有 CuriosCompat 等差异）；判据见 `scripts/test/TESTING-SPEC.md` 附录 A 续 66。

25. **卡牌商店 UI v4 定稿 + 拖拽购买（2026-10-08；P0 两线同批）**：① **设计定稿** = `temp/t80/UI-DESIGN.md`（420+ 行）—— 全部坐标由「样张 `images/shop/card_shop_inventory.png`(284×183) → 背景 `card_shop_inventory_bg.png`(288×187) 偏移 **(+2,+2)**」逐像素实测：6 卡框 `shop_card(.select/.soldout).png` 44×61 @ **(7+46i, 28)**、卡面 **38×38 @ 框内 (+3,+3)**、名称框内区 **40×17 @ x∈[2,41]/y∈[42,58]**、左/中按钮 32×32 @ (11,109)/(48,109)、沙漏 20×32 @ (86,109)、余额条 96×24 @ (11,145)（**从样张新切** `shop_wallet.png` + `shop_coin_icon.png`；与既有 `star_coin_wallet_bar.png` 93.6% 同源但**含金框 ⇒ 不复用**）、物品栏底图 166×80 @ (114,99)（内格 x=117+18j、快捷键行 y=160）。② **交互**：购买 = **拖拽成交** —— 客户端 `dragIndex`/幽灵 + C2S（1.21.1 `CardShopBuyPayload`；1.20.1 `ModNetwork.CardShopBuyMessage` = **末尾追加 id 14**）+ 服务端 `CardShopMenu#handleBuy(ServerPlayer,int,int)`（六步校验 → 扣款 → 直接写目标玩家槽 → `sold[]=true`）；`ShelfSlot.mayPickup=false` **恒成立** ⇒ 卡牌永不经原版光标携带，关界面/丢出界面都拿不到白卡；旧 `BUTTON_BUY_BASE`/`tryBuy` 已删除（无双购买路径）。③ **状态与文本口径**：中按钮 **5 态**（`starlight_exchange_push_2` = **佩戴经商立牌者按下**）、沙漏 `frame = clamp(floor((1-剩余/60)*5), 0, 4)` 且 `_5` = 可用、大酬宾布尔走**第 8 个 DataSlot** 且标题带 **8 tick/帧**流光、卡名**禁止截断**（`scale = min(1, 40/文本宽)` + 居中 + 白字无阴影；可选短名键 `item.<ns>.<id>.short` 有键才用）、余额数字与玩家物品栏余额栏**同锚点**（+88/+7、白字、无阴影）。④ **复核**：DSH `code_review` run `939f0e02-956a-4c2d-89e0-8543f4a573ce` 判 **无 findings**（R1–R7 成立、R4 十二条逐条一致）。⑤ **1.20.1 镜像** = 同一语义（平台改写：`new ResourceLocation` / `ModNetwork` id 14 / `mouseScrolled` 三参 / `CuriosCompat` ×2 / `PacketDistributor`→`ModNetwork`），行级 LCS 对等（屏幕 16 行、菜单 16 行差异全为平台项）。⑥ **素材源**：22 张卡面逐字节等于 `images/card+event/**`，工程内按**物品注册名**取图；`shop_transfer_button.png` 与 `starlight_exchange.png` 目前仍**逐字节相同**（用户 21:17 替换后实测未变）。

26. **「卡牌商店」方块美术改由 Blockbench MCP 导入（2026-10-08；P0 两线同批）**：用户**废弃** Hilo 版设计（`Astral Dice/astral dice 商店方块设计/**` 不再使用），改以 **`models/cardshop.bbmodel`** 为唯一美术源，并要求**经 Blockbench MCP 导入**。① **导入链（headless 形态 = 23 个 `bbmodel_*` 工具；`bun run D:\MCProject\blockbench-mcp-plugin\headless\index.ts --root <仓库根>`，MCP over stdio）**：`bbmodel_info`（`java_block` 5.0 / 32×32 / **6 cubes** / 包围盒 **[0,0,0]-[16,14.5,16]**）→ `bbmodel_validate`（通过；2 条 warning = `table` 与 `cube` 两 group **互穿 0.75**，属美术取舍，未改模型）→ `bbmodel_edit update_texture`（把贴图重命名为 **`astral_dice:block/card_shop`**，⚠️ **必须显式传 `material: null`**，否则报 `No material named or identified ""`）→ `bbmodel_export_java_block`（⇒ `models/block/card_shop.json`：`textures {"1":"astral_dice:block/card_shop"}`、`texture_size [32,32]`、6 element、含 `display`）→ 从 bbmodel 内嵌 data URI **提取 64×64 贴图** ⇒ 两线 `textures/block/card_shop.png`（**含 1030 个全透明像素**）→ `bbmodel_render`（`three-quarter`，512²，透明）出预览。⚠️ 插件形态（Streamable HTTP `:3000/bb-mcp`，17 工具）需要 **Blockbench GUI 在跑**，本轮 GUI 未运行故走 headless；两形态工具集**零重叠**。② **透明渲染（带源码行证据）**：**1.21.1 与 1.20.1 都支持块模型 JSON 的 `render_type`** —— NeoForge `client/model/ExtendedBlockModelDeserializer.java:66-69`（`render_type` → `setRenderTypeHint`）+ `SimpleUnbakedGeometry.java:28-31` + `NamedRenderTypeManager.java:46`（预注册 `cutout`）；Forge 同名子类 `net/minecraftforge/client/model/ExtendedBlockModelDeserializer` 同款，且 `ChunkRenderDispatcher.java:633` 按 `BakedModel#getRenderTypes` 分派 ⇒ 世界渲染生效。⇒ 1.21.1 只写 JSON `"render_type": "minecraft:cutout"`；1.20.1 另在 `client/ModClientEvents#onClientSetup` 保留 `ItemBlockRenderTypes.setRenderLayer(CARD_SHOP, RenderType.cutout())` 作为**物品层双保险**（代价 1 条弃用告警）。③ **形状**：`private static final VoxelShape SHAPE = Shapes.box(0, 0, 0, 1, 14.5/16, 1)` 同时用于 `getShape`/`getCollisionShape`（取模型包围盒顶面：只包到 14/16 会让台面上 0.5/16 装饰「看得见、点不中」，返回满方块则多出隐形墙）；`ModBlocks` 的 `CARD_SHOP` 加 **`.noOcclusion()`**（非满格必须声明，否则相邻面被错误剔除）。④ **平台差异**：1.20.1 **无** `useWithoutItem` ⇒ 交互入口是六参 `use(...)`（两线形状表达式相同）；`models/item/card_shop.json` 继续 `parent` 到方块模型，配方/掉落**未动**。⑤ **守门**：两线 `compileJava` + `jar` `BUILD SUCCESSFUL`、`verify_resource_integrity` 两线 PASS。⑥ **未实机**：切面/透明观感与 14.5/16 碰撞手感需一次 runClient 手工确认（本轮未跑）。

27. **「转账」二级面板落地（2026-10-08；P0 两线同批）**：① **设计定稿** = `temp/t81/UI-TRANSFER-DESIGN.md`（含两轮「★ 增补」，用户三轮中途裁决）：面板原点屏幕 **(81,26)**，搜索框 (5,4) 82×12、返回 (94,0) 16×16、确认 (94,24) 32×22、金额框 (94,46) 32×14、四档 (94, 60+i*15) 24×15、滑轨 (81,20) 6×111 与滑块 x=78 12×16、列表自 y=24 起**行高 18 / 可见 6 行**；行内 = 头像 16×16 @(6,+1)、悬停**半透明灰** 0x66AAAAAA (2,+0)-(78,+18)、玩家名 @(24,+0)（**超 42px 只左右滚动 marquee、禁止缩放/截断**）、`star_coin_small` 7×7 @(24,+10) 与金色余额 @(33,+9) **顶边对齐**、**选中箭头 `shop_transfer_select.png` 原生 13×12 @(66,+1)（指向玩家名行）**。② **交互**：搜索/金额都是**原版 `EditBox`**（输入即本地过滤；金额纯数字 5..20、非法回落 5，**失焦/回车/每次输入三处兜底**），滚动条 = **`AbstractSliderButton` 子类 `TransferScrollBar`**（拖手柄/点轨道翻页/滚轮逐行，滑轨仅 6px ⇒ 控件矩形放宽到 **12px**）；三个控件**不进 renderables**（否则被面板底图盖住）⇒ 手工 render + 手工转发鼠标/键盘，**必须覆写 `keyPressed`**（否则 `AbstractContainerMenu` 会把 e / 1..9 / Q 当容器热键）。⚠️ **踩过的坑（code_review 抓到）**：`TP_*_FIELD_*` 是「相对素材矩形的内缩量」，构造时必须写 `panelX + TP_SEARCH_X + TP_SEARCH_FIELD_X` —— 漏掉素材原点会让金额框落到面板 (6,3)、与搜索框重合（输入内容看不见），并且 `TP_SEARCH_REFRESH_X` 还要补 `TP_SEARCH_X`（否则放大镜热区多吃 5px 文本区）。③ **规则（用户裁决）**：目标 = 除自己外**任意在线玩家**；**不默认选中**，点击某行才出现箭头成为目标；确认门控 = 有选中 && 冷却 0 && 5≤金额≤20 && **金额 ≤ 持有余额**；**转账成功后自动退回商店主界面**并用**第 9 个 DataSlot**「本店会话已用过转账」锁住本店会话（`showTransferDisabledHint` 按真实原因分档：冷却 → 会话已用 → 星币门槛）；**冷却 = 转账即写 `now+60s`，并在菜单关闭（服务端 `removed(Player)`）时顺延为「出店时刻 + 60s」** ⇒ 掉线也拿不到白送的转账。④ **载荷**：S2C 名单每项 = **UUID + 名 + 余额**；C2S 发**完整名单下标**（客户端维护「过滤行号 → 完整下标」映射，`transferOriginalIndex`）。⑤ **顺带修复既有缺口**：`clickMenuButton` 原先不处理 `BUTTON_TRANSFER(16)` ⇒ 打开面板名单恒空。⑥ **平台差异（1.20.1）**：无 `PlayerSkin` record ⇒ 头像用 `PlayerInfo#getSkinLocation()` + `PlayerFaceRenderer.draw(GuiGraphics, ResourceLocation, int,int,int)`，离线回落 `DefaultPlayerSkin.getDefaultSkin(uuid)`；`new ResourceLocation`、`mouseScrolled` 三参、`ModNetwork`（沿用既有 id 12 的 `CardShopTransferListMessage`，`List<String>` → `List<Entry>`）；`EditBox`/`AbstractSliderButton`/10 参 `blit`/`containerTick()` 两线同形。⑦ **判据**：两线 `.55` 产物 `MT_BUILD: OK`、两线 lang **876** 键、`verify_resource_integrity` 两线 PASS、两线 `compileJava` SUCCESSFUL；**复核** = DSH `code_review` run `7a8548d9…`（R1–R11 逐条，判 neo 全成立；抓出 forge 两处 EditBox 漏加素材原点 = P1、放大镜热区少算 = P2、会话锁提示误报「星币不足」= P2、名单重发注释与实现不符 = P3）⇒ **四处已全部修复并重编译/重跑守门**；两线 `git diff --no-index` 屏幕文件差异 63 行全部为平台项。⑧ **未实机**（皮肤头像观感 / IME / 滚动条手感待实机）。

28. **卡牌商店=工作方块 + 村民职业「卡牌交易员」+ 卡牌配方移除 + JEI 获取方式（2026-10-09；P0 两线同批）**：① **工作方块**：新增 `world/ModPoiTypes`（`PoiType astral_dice:card_shop` = 卡牌商店方块全部 BlockState，maxTickets=1 / validRange=1）并写进 **`data/minecraft/tags/point_of_interest_type/acquirable_job_site.json`**（`replace:false` 合并且不覆盖 vanilla 13 项；⚠️ 标签必须写在 `data/minecraft/…`，写到 `data/astral_dice/…` 会造出另一个标签 ⇒ 村民永不转职）。② **职业**：`world/ModVillagerProfessions` 注册 `astral_dice:card_trader`（`VillagerProfession.ALL_ACQUIRABLE_JOBS` + 自有 POI 谓词 + 职业覆盖贴图 `textures/entity/villager/profession/card_trader.png`）；显示名键 = **`entity.minecraft.villager.astral_dice.card_trader`**（命名空间段**在中间**，两线同款，源码取证）。③ **交易表**（`trade/CardTraderTrades`，两线都走平台的 `VillagerTradesEvent`）：每级 1 条卡牌报价 + L3 一条固定兑换；权重**直接复用商店池的 6/3/2**、抽卡走 `CardShopCatalog.pickWeighted`；价格 = `minPrice + CardRegistry.maxRoll(卡)` 封顶档上限，档位 = L1 稀有 2–3 / L2 稀有+史诗 3–6 / L3 史诗 6–9 / L4 史诗+传奇 9–14 / L5 传奇 14–20；`maxUses=12`、xp 2/5/10/15/30；**「1 绿宝石 → 1 星币」仅老手(L3)解锁**，`BasicItemListing(...,12,1,0.0F)` 且 **priceMultiplier 必须 0.0F**（否则卖完 demand 累积把 1 抬成 2）。④ **严格排除（单一判据）**：`shop/CardTradeFilter.isSellable` = 非 `astral_dice:is_exclusive` 标签 ∧ 库 `AstralRarities.tierOf` 档位 ∉ {PINNACLE, BIZARRE}；商店池与五级村民池**启动期逐张校验 + `LOGGER.error`（fail-loud 不崩服）**，另有「标签解析出 0 张即 error」防空转。⑤ **戴绿宝石骰子隐藏兑换条目**：村民报价表是**村民级共享**的 ⇒ 必须**按玩家在发包时过滤**，且**三处同口径**（`ServerPlayer#sendMerchantOffers` 的入参、`MerchantMenu#getOffers`、`MerchantContainer.updateSellItem` 的 `Merchant#getOffers`），否则客户端回传的是过滤后下标、会「点 A 成交 B」；过滤只包住**原 MerchantOffer 实例**（不深拷贝）。⚠️ **1.20.1 的 `getBaseCostA()` 被既有改价 mixin 覆写**（1.21.1 没有该问题）⇒ 本线加软接口 `trade/MerchantOfferRawAccess`（Mixin 接口注入）+ `createTag()` 兜底读原字段。⑥ **卡牌配方移除**：22 条卡牌配方（`attack_card_*` 6 + `defense_card_*` 3 + `effect_card_*` 13，与商店 22 张卡同集）**归档到 `docs/archive/card-recipes-2026-10-09/**` 并从两线删除**，`datagen/ModRecipeProvider.java` 对应 **170 行/线**一并删除（否则 `runData` 会重新生成）；非卡牌配方未动（含**以卡牌为材料**的筹码配方）。⑦ **购买即「获得」**：新增 `VitaminPillChipItem#notifyCardObtained(Player,ItemStack)`（只触发获得语义：药丸治愈 + 教主狐光；**不插物品、不计 mimi**），接入**卡牌商店购买**（`handleBuy` 写入槽位后）与**卡牌交易员成交**（`MerchantResultSlotMixin#onTake` RETURN）；**原先两个 `ItemCraftedEvent` 监听器（药丸 `onCardCrafted`、教主 `onItemCrafted`）按用户裁决删除**，相关玩家可见文案的「合成」措辞一并订正（三语 × 两线：药丸 tooltip+手册、教主 tooltip+手册、看板娘手册、AGENTS 对应行）。⑧ **JEI**：新建插件（`compat/jei/`）加自定义类别 **「卡牌商店」**，每张可售卡一条记录（**方块缩略图 + 星币 + 「通过在卡牌商店进行交易获得」**），并把类别挂到商店方块做催化剂（查卡牌=获取方式、查方块=该类别）；卡表取 `CardShopCatalog.entries()` 过滤 `isSellable`。⑨ **判据**：两线 `.56` 产物 `MT_BUILD: OK`、`verify_resource_integrity` 两线 PASS、`tooltip_color_audit` PASS、配方唯一性 `collisions=0`、两线 `compileJava` SUCCESSFUL、1.21.1 三语 **881** 键（含 4 个 JEI 键）/ forge 补完同数。⑩ **未实机**（职业认领/交易表/兑换解锁/隐藏条目/索引一致性需实机确认）；**P1 两线（26.1.2 / fabric）尚未移植整套卡牌商店与职业务，且仍保留卡牌配方** —— 已在 `docs/compat-26.1.2-neoforge.md` 登记待移植。

29. **筹码商人 = 工作方块 + 村民职业 `astral_dice:chip_trader`（2026-10-13；P0 两线同批，镜像第 28 条卡牌交易员）**：① 工作方块 = `world/ModPoiTypes.CHIP_SHOP`（PoiType "chip_shop" = 筹码商店全部 BlockState，maxTickets=1 / validRange=1），并并入 `data/minecraft/tags/point_of_interest_type/acquirable_job_site.json`。② 职业 = `ModVillagerProfessions.CHIP_TRADER`，显示名键 `entity.minecraft.villager.astral_dice.chip_trader`，职业覆盖贴图 `textures/entity/villager/profession/chip_trader.png`（由 `models/chipshop_villager.bbmodel` 提取，两线同 md5 `802e4fd0`）。③ 交易表 = `trade/ChipTraderTrades`（镜像 CardTraderTrades）：池 = `ChipShopCatalog.entries()` 66 枚、权重 6/3/2（`weightOf`）、抽卡 `pickWeighted`；档位绑定 L1 稀有 / L2 稀有+史诗 / L3 史诗 / L4 史诗+传奇 / L5 传奇；**定价 = `minPrice + (tier-1)`**（筹码无卡面点数，与卡牌的 `CardRegistry.maxRoll` 口径差异）；「1 绿宝石 → 1 星币」L3 解锁、priceMultiplier 0.0F，佩戴绿宝石骰子由既有 `EmeraldDiceTrade` 通用 mixin 剔除（判据 baseCostA=EMERALD ∧ result=STAR_COIN，与职业无关，无需另写）。④ 1.20.1 平台差异：FORGE 总线 `@Mod.EventBusSubscriber(bus=Bus.FORGE)`、栈式 `MerchantOffer(ItemStack...)`（无 ItemCost）、`RegistryObject`+`ForgeRegistries`。

29. **卡牌商店运行规则（2026-10-10 用户裁决，P0 两线；改商店前必读）**：① **换牌唯一时机 = 沙漏归 0 那一刻**（`CardShopCycleTicker.refreshIfDue`）；重新开店/关闭再开/玩家进出**都不重抽**（货架持久化在**玩家附件** `shop_shelf`，每人一份、彼此独立）。② 沙漏 = **4 档**（60s 切 4 份，`ceil(剩余/15)` 封顶 4，0 = 就绪并保持）且**不显示任何数字**；一轮内**转账 1 次、星光兑换 1 次**，买牌不限次数。③ **装备经商立牌 / 触发大酬宾只补差额牌**（`CardShopShelf.topUp`：先促销 2 格、后团队 1 格，**只增不减、幂等、保留 `enterRewardPaid`**），原牌/售价/已售/**计时器一律不动**；取下立牌或窗口过期**不缩架**，改动留到下次归零重排；补差只有一种判定（开店 / 大酬宾 / 界面开着时 ticker 每 10t 复检）。④ **反刷钱**：**方块交互**进店返现绑定货架批次（`enterRewardPaid`，只有 `roll()` 换批才归 false）⇒ 同一批只发 1 枚；⚠️ **主动技能进店路径当前实现为「必发 1 枚」**（由技能自身 120 秒冷却兜底），**是否也应受「每批一次」约束尚未裁决**（2026-10-10 已向用户提出，未获答复）—— 改这条之前必须先向用户确认。⑤ **界面禁令（用户多次强调）**：按钮上**不得绘制任何文字**，按钮 tooltip **只留按钮名**（「转账」「星光兑换」），**禁止新增任何解释性文本/HUD**；转账页**完全独立**（不渲染商店页），**不得**在面板上加深色遮罩；素材加大后**只重排位置**，文本/头像/控件尺寸与相对布局**不变**。⑥ **黑箱原则**：tooltip 与手册**不得暴露内部机制**（攻击力括号说明等一律删）。⑦ 配方 = `TTT/BBB/MMM`（T=`minecraft:smooth_stone_slab`、B=`astral_dice:star_coin`、M=`#minecraft:logs`），**两线必须逐字一致**（1.20.1 用 `result.item`、1.21.1 用 `result.id` 属平台差异）；手册「方块」类别含 `patchouli:crafting` 配方页。⑧ 收尾判据：`SHOP-V`/`SHOP-L` 等用例**必须冷启动**；实机截图 + 机器行缺一不可。
30. **协作规则（2026-10-10 用户裁决；⛔ 2026-10-11 已作废 —— 现行 = 「## 子代理与测试环境硬规则」第 7 条「开发操作流程」（**2026-10-12 二次修订版**）：P0 基准线 `neoforge-1.21.1` 派子代理编写 → 一次性独立 `subagent` 载 `review-agent` 技能复核 → 另一个独立子代理功能审查 → 确认无误后才移植 `forge-1.20.1`）**：~~编码一律由主 Agent 亲自完成，不并行下发给子代理~~（原文保留仅作追溯）；**只有「代码功能验证」与「测试」两类任务交给子代理**；**子代理校验主 Agent 成果是必须的**（每次非平凡改动后至少一轮独立校验），且**若子代理回报的一致性结论有偏差，主 Agent 必须先自行复查**（复算其证据）再决定修改，不得直接采信、也不得忽略。
1. **实施方式：代码修改一律走 subagent，三个版本并行（⛔ **2026-10-10 起已作废，现行 = 「## 子代理与测试环境硬规则」第 1/7 条**）（用户 2026-09-19 裁决，必须遵守）**：① 每次代码修改**必须创建 subagent**；② **三个版本各一个 subagent**（`v121` / `v120` / `v2612`）**并行实施**同一语义改动；③ 批次较大时再在**每条线内**按子系统拆更多 subagent；④ **同一文件同一时间只能有一个 owner**：共享文件（`lang/*.json`、`ModTooltipHandler`、注册表类、探针脚本等）由主 agent 预先指派唯一 owner，其余 subagent 只**报告**自己需要的改动，不得同时写同一文件；⑤ 跨文件接口（新方法签名、新 lang 键、新探针读数格式）由主 agent 在派活前**先固定并写进各 subagent 的任务描述**。
2. **主 agent（队长）的职责（必须遵守）**：① 侦察/定范围、固定接口与文件 ownership、派活；② **构建与冒烟测试一律由主 agent 亲自执行**（`scripts/test` 阶段 P/B/E/L/C/R、`mt_build`、`gradlew build`、`--phase launch`、`--phase cases`、`mt（已删除）` 全流程）——**禁止**把这些放进 subagent，以保证改动与测试过程**对用户可见**；③ 汇总报告、解决冲突、跑静态闸门、同步 CHANGELOG、本地提交。构建/冒烟失败时**优先**把错误回报给该文件所属 subagent 修；其已结束或连续两次未修好时主 agent 可接手并在交付说明里记明。
   ⚠️ **2026-09-27 起叠加用户新规**：本条约束的是「谁来跑」，**不改变**「能跑什么」——`mt（已删除）` 全流程与阶段 C 的整目录批量此时**已被闸门禁用**（见下方第 5 条与 `TESTING-RULES-OVERVIEW.md` §3.1）。主 agent 亲自执行时同样受闸门约束，须改用「单条用例 + 手动逐条注入」范式；要恢复批量执行需用户显式裁决或临时加 `--allow-auto`。
3. **平台差异**：按 `docs/compat-26.1.2-neoforge.md`（26.1.2 相对 1.21.1）与 `docs/compat-1.20.1-forge.md`（1.20.1 相对 1.21.1）的差异映射实现，允许并**必须逐条登记**平台差异（如 26.1.2 无 Iron's Spells 联动、`ItemTags.SPEARS` 只在 26.1.2 存在、26.1.2 的 KubeJS 探针 API 形态不同等）。**禁止**用「能启动/跑通了」代替一致性结论。
4. **一致性测试**：各线落地后按 `scripts/test/TESTING-SPEC.md` §13.2 的方法（**同探针 + 同用例 + 三侧读数 diff**）在 26.1.2 上复跑 1.21.1 已通过的用例，逐条比对读数；差异要么修掉、要么作为**平台差异**登记并写明原因。
5. **版本号与发布**：26.1.2 子项目当前版本号 = **`1.3.7-beta.2+neoforge_26.1.2`**（保留 `-beta` 以与发布线 `1.3.7-hotfix` 的发布态区分；改动只动 `neoforge-26.1.2/gradle.properties`，**不得**连带改 1.20.1 / 1.21.1）；26.1.2 **不单独发版** —— CI 对其跑 lang 同步 + 三子项目构建，并把**已构建出的 jar 作为第三个附件附到发布线的 Release**（2026-09-17 用户要求「将 26.1.2 加入 Action 和 Release」），但**不打自己的 tag、不建自己的 Release**（版本号不是裸 `x.y.z`，不满足打 tag 门槛）；tag/Release 的创建仍只在发布线分支触发。
6. **一次内容更新的验收口径**：① 各线均已落地且各自构建通过；② 核心改动按「变更分级与验证口径」跑**定向最小冒烟**（**只跑与该改动直接相关的用例**，各线各一遍；顺序 1.21.1 → 1.20.1 → 26.1.2，逐线出结论）；命中该节的「**完整冒烟**」五种情形之一（发版批次 / 跨模块公共路径 / 门槛类规则自身改动 / 用户显式要求 / 26.1.2 迁移与一致性验收批次）时才跑**全清单**；纯脚本/文本/tooltip/文档/注释类改动免冒烟，但仍须构建 + 静态闸门全绿；③ 两份 CHANGELOG 同步且条目数一致；④ 26.1.2 侧的一致性测试结论已写入 `scripts/test/TESTING-SPEC.md`（工程口径记录写§附录 A，不写玩家侧 CHANGELOG）。
   ⚠️ **2026-09-27 起**：②的「跑用例」在**执行方式上**受批量编排闸门约束（§第 5 条）——「定向最小冒烟」仍按本节判定**该跑哪些**，但落地时逐条发（`--case <X>` 或 `mt_inject（已删除） cmd`），不再用 `run-dir` / 全流程一次性跑完。这是**用户可见性**上的收紧，不改变本节的分级判据。7. **禁止「顺路一起改」与「分批补线」**：不得以某条线更快为由先把该线改完、另两条线留待以后（同批必须各线对齐）；确需分步时必须由用户明确裁决，并把未落地的那条线登记为**阻塞项**（不是「以后再说」）。

### forge-1.20.1 子项目关键差异速记(相对 neoforge-1.21.1)
- **Mixin Booster 是硬前置:未安装 → 直接拒绝启动(2026-09-15 固化,不得删除)**:Forge 1.20.1 的 FML **没有 Mixin 集成**,Sponge Mixin 0.8.5 完全由 `mixinbooster`(Modrinth `mixinbooster`,纯 ModLauncher 服务 jar,内嵌 `fabric-mixin.jar`;模组条目与版本号由自带 `IModLocator` 读 jar 根 `mixinbooster_version.txt` 得到,实装 `0.1.3+1.20.1`,实机 debug.log:`Found valid mod file transmog-mod.jar with {mixinbooster} mods - versions {0.1.3+1.20.1}`)提供——**缺它时本模组不报任何错、全部 Mixin 静默失效**,故必须在 FML **依赖排序阶段**硬拒。三处必须同时保持:① `templates/META-INF/mods.toml` 的 `[[dependencies.${mod_id}]]` 段 `modId="mixinbooster"` + `mandatory=true` + `versionRange="[0.1.3,)"` + `ordering="AFTER"` + `side="BOTH"`(**禁止**写成 `"*"`/省略:旧版本前置同样静默失效);② `build.gradle` 的 `modImplementation "maven.modrinth:mixinbooster:rOaAYvZPZ"`(dev 运行时);③ 防回归执行体 = **独立脚本** `python scripts/verify/verify_forge_loader_gate.py`(自包含:零 `Import-Module scripts/test/lib/*`、不读写 `run/**`、不读 `cases/*.json`;`-Root` 缺省由 `$PSScriptRoot` 上两级派生 ⇒ 任意 cwd 下都校验**同一棵树**;判据 S1..S6 与读数前缀 `AP_LG_*` 沿用旧执行体,末行为 `AP_LG_VERDICT:…:range_only=1:overall=0|1|2`;退出码 **0 = 门槛成立 / 1 = 明确偏差(逐条 `LG_FAIL:<key>`)/ 2 = 无法判定(`LG_UNDECIDABLE:<key>` + `LG_REMEDY:<key>:<命令>`),且**明确偏差优先于无法判定**(`LG_FAIL` 非空即 1,即使并存 `LG_UNDECIDABLE`)**;`-SkipArtifacts` 只跳过「生成资源 + 产物 jar」两段、模板段仍查,并显式回显 `artifacts=skipped`;真树基线 `exit 0`)。旧形态(`装载门禁脚本（已删除）` + `scripts/test/cases/LOADER-GATE-FORGE-1.20.1.json`)已按用户指令废弃并删除,见 `TESTING-SPEC.md` 附录 A 续 28。拒绝文案 = FML 原生 `Missing or unsupported mandatory dependencies:` + Mod ID / Requested by / Expected range / Actual version。⚠️ **1.20.1 的依赖段不支持 `reason` 字段**(实测 `ModInfo$ModVersion` 构造器常量池只读 modId/mandatory/versionRange/ordering/side/referralUrl;`reason` 是 NeoForge 的字段),写了也不会显示给用户。
- 无数据组件/附件 API:物品数据走 `component/ItemDataKey`(ItemStack NBT),玩家数据走 `component/AttachedDataKey`(AstralData Capability;30 个 synced 键经 `ModNetwork.AttachmentSyncMessage` 同步(完整清单以 `component/ModAttachments.java` 的 `SYNCED_KEYS` 为准,含 `LIVING_PAGE_CYCLE_BONUS`/`FU_CARD_CYCLE_BONUS`/`EMPOWER_DECAY_AT`/`ELECTRIC_GLOVE_AOE`/`AIRBAG_COOLDOWN_END`/`RAILGUN_COOLDOWN_END` 等)。`ModDataComponents`/`ModAttachments` 常量名与 getX/setX 包装器签名与 1.21 分支一致。
- **伤害事件映射(2026-09-15 校正,旧写法作废)**:`LivingIncomingDamageEvent` ↔ 1.20.1 `LivingAttackEvent`(**减伤前**、可取消);**`LivingDamageEvent.Pre` ↔ 1.20.1 `LivingDamageEvent`(护甲 + 附魔减免之后)**。1.20.1 侧另在 `LivingAttackEvent`(HIGHEST 记原始值)+ `LivingHurtEvent`(LOWEST 读当前伤害)组合还原 original/current 语义(见 `FateGuidanceCardItem.onCurseMitigation`)。⚠️ 旧写「`LivingDamageEvent.Pre` → `LivingHurtEvent`」是**错误映射**:1.20.1 的 `LivingHurtEvent` 派发于**护甲前**(`LivingEntity.java:1665`,早于 `:1667-1668` 的护甲/附魔减免),在 1.21.1 **没有对应事件**(NeoForge `CommonHooks` 无 `onLivingHurt`)。**吸收(黄心)阶段两版本相反**:1.20.1 的 `LivingDamageEvent` 在**吸收之后**(吸收 `:1669-1670` 早于派发 `:1680`),1.21.1 的 `LivingDamageEvent.Pre` 在**吸收之前**(`:1789` 早于 `:1790-1792`)。**法伤主链路必须按本映射挂事件(2026-09-15 用户裁决,必须遵守)**:`event/DamageEffectCardHandler` 在 1.21.1 挂 `LivingDamageEvent.Pre`、1.20.1 挂 `LivingDamageEvent`,其 `combat/SpellDamageContext.event` 的类型随之同步(1.20.1 曾挂 `LivingHurtEvent = 护甲前`,导致**电击手套 3 格 AOE 以「护甲前原始值」为基准**、带甲目标周围多打一截 —— 已按本口径统一,取证见 `docs/scan2/P2-numeric-modifiers.md` 的 `P2-C7`);**禁止**再把 1.20.1 的法伤主链路挂回 `LivingHurtEvent`。残余(平台固有):目标带**吸收(黄心)**时两侧基准仍有差(1.20.1 在吸收后派发、1.21.1 在吸收前),普通目标无吸收故实际影响可忽略。
- Curios:槽位经 FMLCommonSetup IMC 注册(`SlotTypeMessage`,dice=1/stand=1/chip=0);`CuriosApi.getCuriosInventory` 返回 LazyOptional,统一经 `item/CuriosCompat` 包装为 Optional。
- 神秘遗物+ 联动 ID 两子项目**均为 `enigmaticlegacyplus:`**(`cursed_ring`/`the_acknowledgment`/`the_twist`);`enigmaticaddons:the_bless` 保留(forge `templates/META-INF/mods.toml` 里的 `enigmaticlegacy` 仅出现在注释,非依赖声明)。
- 「青之诅咒」附魔(注册名仍是 `astral_dice:curse_marker`)代码注册于 `effect/ModEnchantments`(1.21 分支为数据驱动 JSON:`data/astral_dice/enchantment/curse_marker.json`)。它是**内部标记附魔**(仅供千咒卷轴计 1 点诅咒),已做三处隐藏(见 `event/HiddenCurseEnchantment`):从创造栏「材料/搜索」页与 JEI 摘除附魔书条目、tooltip 不显示附魔行、1.20.1 侧关 `isDiscoverable`/`isAllowedOnBooks`/`canApplyAtEnchantingTable`(1.21 侧由「不在 `#minecraft:in_enchanting_table` + `supported_items` 不含书」天然阻断)。⚠️ 隐藏不得触及诅咒计数判据(`#minecraft:curse` 标签 / `isCurse()`)。
- 数据包目录 `recipes/advancements/loot_tables/structures`、`data/forge/` 前缀、`pack.mcmeta`(pack_format 15)、`META-INF/mods.toml`。
- **通用标签命名空间必须用 `forge:`(2026-10-04 用户实报缺陷,必须遵守)**:1.20.1 Forge **只提供 `forge:` 命名空间**、**不存在任何 `c:` 标签的提供者**(`c:` 是 NeoForge 1.21+ 与 Fabric 的社区标签体系)⇒ 配方 / 代码里写 `c:xxx` 会**静默失效**(材料永不可满足 ⇒ 配方永远做不出来,且**不报任何错**)。本线唯一被引用的通用标签是「砖物品」:1.21.1 用 NeoForge 自带的 `c:bricks`(= `c:bricks/normal` ∪ `c:bricks/nether`),本线改用 **`forge:bricks`** 并在 `src/main/resources/data/forge/tags/items/bricks.json` **自建汇总标签**(= `#forge:ingots/brick` ∪ `#forge:ingots/nether_brick`)—— Forge 47.x **自带这两条、但没有汇总的 `forge:bricks`**,故必须自建。⚠️ 语义等价:普通砖或下界砖皆可,与 NeoForge 侧一致。⚠️ 标签目录是 `data/<ns>/tags/items/`(**复数**)。见 `docs/compat-1.20.1-forge.md` 第五节与 `KNOWN-ISSUES.md` KI-F5。
- **三个子项目均有帕秋莉手册**(1.21.1 原有;1.20.1 已于 1.1.3 移植,含 Patchouli 1.20.1-85-forge 依赖;26.1.2 同持,依赖取自 `maven.modrinth:patchouli`);手册结构各线一致(`{assets,data}/astral_dice/patchouli_books/`)。
- 物品类已按 `item.dice/card/chip/sign` 拆分子包,与 1.21.1 结构一致(见「包结构规范」)。
- 产物清理规则只匹配 `astral_dice-*+forge_1.20.1.jar`,不会误删 1.21.1 产物;部署目标为仓库根 `run/forge-1.20.1/mods`(版本隔离开发测试目录,自动推送)+ `D:/.minecraft/versions/1.20.1-Forge 模组测试/mods`(**随 build 默认自动推送**,与 1.21.1 标准一致;目录名 2026-09-29 由 `1.20.1 模组测试` 修正为带平台后缀的现名)。
- **Mixin refmap 是生产硬需求(2026-09-16 生产事故,禁止再删)**:Forge 1.20.1 生产运行的是 **reobf(SRG 名)jar**,而 mixin 的 `@Inject(method = "…")` / `@Shadow` 是**注解里的字符串选择器**(Mojmap 名),reobf **改不动注解字符串** ⇒ 必须由 **refmap** 在运行时翻译成 SRG 名。三处缺一不可:① `build.gradle` 的 `annotationProcessor 'org.spongepowered:mixin:0.8.5'` + gson/guava/asm(注解处理器);② `mixin { add sourceSets.main, 'astral_dice.refmap.json' }`;③ `src/main/resources/astral_dice.mixins.json` 里的 `"refmap": "astral_dice.refmap.json"`(**缺该字段 Mixin 根本不加载 refmap**)。⚠️ **Mixin Booster 不能替代 refmap**:它只提供 `org.sinytra.mixinbooster.MixinModlauncherRemapper` 重映射**字节码引用**,不翻译注解选择器字符串;**dev 永远看不出该缺陷**(dev 类是 Mojmap 名,选择器直接命中,refmap 不参与)⇒ 只有生产会崩。实测故障:`InvalidInjectionException ... could not find any targets matching 'startUseItem()V' ... No refMap loaded` → 启动 FATAL。**已排除加载顺序**(ModLauncher 在 01:06:29.297 就加载了 booster、01:06:29.335 Mixin 子系统已以 booster 为 Source、我们的 config 01:06:31.906 才注册;`mods.toml` 里 `mixinbooster` 为 `mandatory=true` + `ordering="AFTER"`;全部 22 条 mixin 错误只属于本模组,其它带 refmap 的模组无一报错)。历史:`01be1fb` 曾加入该机制修生产 `@Shadow` 映射,`127a2b7` 因「Booster 自动重映射」这一**错误前提**整体移除 ⇒ 生产自此必崩;`7a980b4` 已恢复。**回归判据**(构建后必查):jar 内存在 `astral_dice.refmap.json`、`mixins.json` 声明了它、且配置里的每个 mixin 类在 refmap 中都有条目(1.20.1 目前 11/11)。
- **客户端 tick 的可视状态推进必须唯一且判相位(2026-09-16 修复,禁止再出现第二个调用点)**:Forge 1.20.1 的 `TickEvent.ClientTickEvent` **每客户端 tick 派发 START + END 两次**(1.21.1 对应 `ClientTickEvent.Post`,每 tick 一次)⇒ 「每客户端 tick 推进一次」的客户端可视状态(伤害数字存活 tick 等)只能有**一个调用点**,且必须写相位判断 `if (event.phase == TickEvent.Phase.END)`(或只在 `ClientTickEvent.Post` 里推进)。历史缺陷:伤害数字在 1.20.1 被推进**三次/tick**(`client/ClientTickHandler` 未判相位 2 次 + `client/KeyBindingSetup` 的 END 回调 1 次),同一个 `DURATION = 40` 只存活约 **13 tick(0.67 秒)**且透明度同步衰减到 0(1.21.1 为 2 秒,故只有 1.20.1 有此问题)。⚠️ **不要把「玩家完全看不到跳字」归因于本条**:1.20.1 当时另有一条更致命的**独立**缺陷——视矩阵算错,正前方目标被判为「相机背后」而**每帧剔除、从不绘制**(见下一条);本条只是让存活窗口偏短。**实机判据**(tick 推进速率 = 存活毫秒 ÷ 50):修复后应读到 **40 次推进 / ≈1963~1970 ms**(即每 tick 恰好一次);取证口径见 `docs` 与本次 CHANGELOG 条目(玩家持剑 + 佩戴骰子近战攻击**存活**怪物 → 服务端 `send` → 客户端 `add … hasEntity=true` → 覆盖层 `draw … alpha=242`)。⚠️ 复现该链路时**不要**用探针的 `/astralprobe spelltdhit` 取证绘制:它在同一 tick 末尾 `discard()` 掉全部靶子,客户端下一帧就查不到实体,只能读到 `reason=no_entity`(是测试资产假象,不是产品缺陷)。
- **客户端「世界→屏幕」投影必须按**本版本原版**的视图旋转构造,禁止把 1.21.1 的写法照搬到 1.20.1(2026-09-16 生产事故,必须遵守)**:两版本原版的视图旋转**并不等价** —— ① 1.21.1 `GameRenderer#renderLevel`(neoforge 源 1272–1273 行)= `Quaternionf q = camera.rotation().conjugate(new Quaternionf()); Matrix4f view = new Matrix4f().rotation(q);`;② 1.20.1 `GameRenderer#renderLevel`(forge 源 1127–1128 行)= `mulPose(Axis.XP.rotationDegrees(camera.getXRot()))` 紧接 `mulPose(Axis.YP.rotationDegrees(camera.getYRot() + 180.0F))`(roll 单列,来自 `ViewportEvent.ComputeCameraAngles`,相机不保存、正常为 0)。1.20.1 的 `camera.rotation()` 是 `rotationYXZ(-yRot, xRot, 0)`(`Camera#setRotation`),其逆与 ① 只差**绕 Y 的 180°**与 **pitch 符号**,但「正前方」的符号判定正好相反 ⇒ 照搬 ① 会让正前方目标的 `w` 为负,被 `w <= 0` 的「相机背后」分支**每帧**剔除,**跳字永远不绘制**;1.21.1 因公式与自身原版一致而不受影响,故障表现为「**只有 1.20.1 丢跳字**」。**判据**:取证时必须核对目标在**正前方** 3 格时 `w > 0`(照搬错误写法实测恒为 `w = -3.0`,`1064 次 skip / 0 次 draw`;修复后同一构造为 `w = +3.0` 且有 `draw`)。FOV 取 `options.fov()` 原值(原版 `getFov(…, true)` 为 private,冲刺激活时略有偏差)。**推广**:任何手算矩阵的客户端代码(世界→屏幕、朝向、视锥)都**不得跨版本抄公式**,必须先在**目标版本的 sources jar** 里找到同一处原版写法再照抄。
- **伤害跳字的口径(2026-09-26 用户裁决整体重写 —— 旧的「各点直发 + 客户端按 entityId 单槽覆盖」实现已废除)**:跳数字现在**只有一条通路**:服务端 `combat/DamageNumberAggregator` 挂在伤害管线**终值事件**上,按 **(受击者, 组别, 收件人)** 在**同一 tick 内累加**（收件人 = 造成这次伤害的玩家本人；2026-10-08 裁决落地）,每个组合在 tick 末尾(`ServerTickEvent.Post` / forge `TickEvent.ServerTickEvent` 的 `Phase.END`)**只发一条**包、且**只发给该收件人本人**（不再 `sendToPlayersTrackingEntity` 广播 ⇒ 其他玩家看不到你打的伤害数值；收件人解析 = `getEntity()` → `getDirectEntity()` → 受击者本人若为玩家 → 都没有则不发送）;客户端落在 `client/DamageNumberStore`(按 `(entityId, 颜色)` 双键),载荷自带**冻结世界坐标**。① **取值 = 伤害管线终值(= 实际扣血量)**:neo 两线挂 `LivingDamageEvent.Post`,**但两条线的取值方法名不同、不可互抄** —— 1.21.1 是 `getNewDamage()`,26.1.2 把该字段拆成了 `getHealthDamage()`(本序列扣掉的生命值)/ `getInflictedDamage()`(全部修正后的伤害),本模组要**前者**;1.20.1 是**单类** `LivingDamageEvent`,`getAmount()` 即最终值(源码 `LivingEntity.java` 1669-1670 先扣吸收、1680 才 fire,事件 javadoc 明写「this is FINAL value」),且它是 `@Cancelable` ⇒ 必须跳过 `isCanceled()`(聚合器订阅优先级取 **LOWEST**,以便在这些改数值的处理器之后读到最终值)。⇒ 带吸收(黄心)的目标上各线取值口径**终于一致**(旧实现 1.21.1 取「吸收之前」的 `Pre` 值,与 1.20.1 的「吸收之后」天然不同)。② **组别只有红 / 绿两类**:`ATTACK(0xFF5555)` = 攻击力 + 伤害加成类(骰战主伤害、额外加伤、大当家溅射、反击);`SPELL(0x7CFC00)` = 法伤 + 技能伤害类(活体书页、法伤加成段、定向爆破 / 电击手套范围波及、怪力侦探技能)。⚠️ **电击手套 AOE 原为青色 `0x00E5FF`,现统一为绿**;⚠️ 旧实现「同一实体同 tick 只有最后一个数字可见」的单槽语义随本次改造消失 ⇒ 同一目标同 tick 可**同时**看到红、绿两条各代表该类型的**总值**。③ **组别判定 = 显式 `tag` 优先、类型回落兜底**:`DamageNumberAggregator.tag(target, source, group)` 必须在 `hurt(...)` **之前**调用,且传入**同一个** `DamageSource` 实例(内部按 `(entityId, identityHashCode(source))` 索引 ⇒ 嵌套伤害不会串味,例如大当家溅射的真伤嵌在骰战主伤害的事件内部)。**回落**只认「本模组自定义、且由玩家造成、且不是自伤」的类型:`dice_damage` / `extra_damage` → 红,`card_spell` / `skill_damage` → 绿;`true_damage` **故意不回落** —— 它被三路复用(大当家溅射=红 / 范围波及与法伤加成=绿),必须显式登记;飞星、火卡、电磁炮雷击、绯红骰子自伤因此**继续不显示**数字(与改造前一致)。⚠️ **骰战主伤害自身用的是原版 `player_attack` 伤害源**(本模组只在事件里 `setNewDamage` / `setAmount` 改数值、**不改类型**)⇒ 那一处 `tag` 是**必需项**,删掉就会出现「近战没有红字」。④ **禁止任何调用点自行发包**:改造前的 8 处直发点及其私有帮助方法已全部删除(各线 `DiceCombatEvents.sendDamageNumber` 两个重载 + 4 个调用点、`LivingPageImpact` 的直发与 `SPELL_DAMAGE_COLOR` 常量、`DamageEffectCardHandler.sendBonusDamageNumber`、`SpellDamageRegistry.sendAoeDamageNumber`、`SherryThrowManager.sendSkillDamageNumber`)⇒ 新增伤害渠道时**只登记组别,绝不直发**;判据 = `grep -rn "DamageNumberPayload.send\|DamageNumberMessage.send"` 只应命中聚合器自身。⑤ **渲染**(`client/ModClientEvents.DamageNumberOverlay`):仍只输出数值(**禁 `+` 前缀**);坐标改用载荷下发的**冻结值**,不再每帧读实体位置 ⇒ 数字**不再跟随敌对目标跳动**,且**击杀那一下目标已被客户端移除时照常显示**(旧实现会整条丢数字);「移出扩散」保留 30 像素位移量,并新增 **±30° 随机扩散角**(每条数字在 `DamageNumberStore` 生成时抽定,按该角旋转位移向量;θ=0 时与旧实现逐像素一致)⇒ 同目标同 tick 的红、绿两条不再完全重叠。⑥ **刻意不改前置库**:`starenginelib` 的 `ClientDamageNumbers`(单键覆盖语义)是它对外的既有契约,改键会牵动「bump 版本 + `publishToMavenLocal` + 各线 pin + 五处文案」整条链 ⇒ 本模组自建 mod 侧 `client/DamageNumberStore`,库那一份不再被喂数据、保持原样。

## 包结构规范（Package Layout）— 必须遵守

`item` 包按物品类别拆分子包，新增物品类必须放入对应子包；**公共/共享类保留 `item` 根包**：

| 子包 | 内容 |
|---|---|
| `item`(根) | `ModItems`(注册中心)、`CurioSlotUtil`(通用装备工具)、`StarLightManager`/`HealingManager`/`MarkManager`/`ChargeManager`(玩家资源管理器)、`BossEntityUtil`、`InvestigationEventUtil` |
| `item.dice` | 骰子:`DiceCurioItem`、`DiceTier`、`DiceTierRegistry`、`NetherStarDiceItem`、`ObsidianDiceItem` |
| `item.card` | 卡牌:`CardItem`、`BaseEffectCardItem` + 全部效果牌、`RandomCardHandler`、`EffectCardPeriod`、`EffectCardUtil`、`ExclusiveCardUtil` |
| `item.chip` | 筹码:`BaseChipItem` + 全部筹码 |
| `item.sign` | 立牌:`BaseSignItem` + 全部立牌 |

规则:新增骰子/卡牌/筹码/立牌类分别放入 `item.dice`/`item.card`/`item.chip`/`item.sign`;跨包引用需显式 import(禁止依赖同包隐式可见性)。

**顶层 API / 内容包（2026-11-15 起）**：`api/` 只放对外门面（`AstralDiceApi`），`content/` 只放主模组内置内容注册（`BuiltinContent`）；附属模组不得把类塞进这两个包，也不得从这两个包之外再开第二个公开注册入口。`api` 是唯一公开门面，`content` 是主模组内部实现；完整规范见「StarEngine / AstralDiceApi 强制 API 规范」。

**网络 payload / message 类不得直接引用 `net.minecraft.client.**`（2026-10-11 用户交接裁决）**：专用服务器按 dist 裁剪类（`RuntimeDistCleaner`），payload 一旦被专服加载并触达客户端类型即崩 ⇒ 客户端动作（弹卡 / GUI / 音效）一律下沉到 `client/` 包的 helper 类，payload 本体只在 `FMLEnvironment.dist == Dist.CLIENT`（或平台等价守卫）之内间接触达；判据 = 专服启动冒烟 `Done` 且 `RuntimeDistCleaner` 命中 0 + `javap` 反证 payload 类无客户端类型引用。

## 物品一览（Item Registry）— 新增/修改前必读

所有物品在 `ModItems` 用 `registerItem("<注册id>", ...)` 注册（唯一例外:`astral_guide` 为 Patchouli 书籍 id,经 `ItemModBook.forBook` 生成,见下表）;稀有度按「骰子槽位与配置规范」的映射标准选择。

### 材料（materials）

| 中文名 | 注册 id | 品质 | 备注 |
|---|---|---|---|
| 规则书《恋的规则书》 | `astral_guide` | — | 帕秋莉书籍 id(**非 `ModItems` 注册物品**;经 `ItemModBook.forBook` 生成,创造栏首位;lang 无 `item.astral_dice.astral_guide` 键) |
| 星币 | `star_coin` | 白(普通 COMMON) | 货币;袋装星币可 9:1 互转(`star_coin_bag`) |
| 袋装星币 | `star_coin_bag` | 蓝(稀有 RARE) | 9 枚星币打包 |
| 星盘 | `star_plate` | 紫(史诗 EPIC) | 骰子/立牌/筹码合成材料;可从原版宝箱开出 |
| 黄金星盘 | `golden_star_plate` | 金(传奇 UNCOMMON) | 两条配方(「星盘×1 + 下界之星×1」无序 / 「星盘×3 + 星币×6」有序);击杀掉落:凋灵 100%×5、监守者 100%×3-5、远古守卫者 100%×1-3、恶魂 100%×1、凋灵骷髅 / 守卫者 5%×1;不祥宝库可开出 |
| 空白立牌 | `blank_sign` | 白(普通) | 立牌合成核心,3×3 中央 |
| 空白筹码 | `blank_chip` | 白(普通) | 筹码合成核心,3×3 中央 |

### 骰子（dice）

| 中文名 | 注册 id | 品质 | 阶层标签 | 筹码栏(0★~3★) | 特性 |
|---|---|---|---|---|---|
| 基础骰子 | `dice` | 白(普通 COMMON) | `dice_t0` | 0/1/2/3 | — |
| 黄金骰子 | `golden_dice` | 蓝(稀有 RARE) | `dice_t1` | 1/2/3/4 | — |
| 玻璃骰子 | `glass_dice` | 蓝(稀有 RARE) | `dice_t1` | 1/2/3/4 | 战斗牌点数恒取最大;死亡丢失该骰子及已装备卡牌 |
| 下界岩骰子 | `netherrack_dice` | 蓝(稀有 RARE) | `dice_t1` | 1/2/3/4 | 下界采矿 30% 掉星币 / 5% 掉星盘;猪灵中立(`PiglinAiMixin`) |
| 钻石骰子 | `diamond_dice` | 紫(史诗 EPIC) | `dice_t2` | 2/3/4/5 | — |
| 绿宝石骰子 | `emerald_dice` | 紫(史诗 EPIC) | `dice_t2` | 2/3/4/5 | 村民交易用星币支付并享 20% 折扣 |
| 黑曜石骰子 | `obsidian_dice` | 紫(史诗 EPIC) | `dice_t2` | 2/3/4/5 | +3 基础防御力(折算 +6 护甲);爆炸伤害 -50% |
| 诡异骰子 | `weird_dice` | 紫(史诗 EPIC) | `dice_t2` | 2/3/4/5 | 立牌主动冷却 -50%;战斗骰低点数(1-3)概率 +50% |
| 紫晶骰子 | `amethyst_dice` | 紫(史诗 EPIC) | `dice_t2` | 2/3/4/5 | 远程/魔法攻击也触发战斗骰并追加骰点伤害(不触发赐福、不耗卡牌耐久) |
| 下界合金骰子 | `netherite_dice` | 金(传奇 UNCOMMON) | `dice_t3` | 3/4/5/6 | — |
| 绯红骰子 | `crimson_dice` | 金(传奇 UNCOMMON) | `dice_t3` | 3/4/5/6 | 战斗骰高点数(4-6)概率 +50%;骰出 1 自身受 6 点伤害 |
| 末影骰子 | `ender_dice` | 金(传奇 UNCOMMON) | `dice_t3` | 3/4/5/6 | 致命伤害触发不死图腾(5:00 冷却;**保命时只清除有害效果 HARMFUL,保留全部增益**)+ 安全瞬移;雨中/水下受伤 +40% |
| 下界之星骰子 | `nether_star_dice` | 金(传奇 UNCOMMON) | `dice_t4` | 4/5/6/7 | 卡牌栏与费用恒按最高档(12 格、费用上限 6);每提升 1 星级攻防 +2;自带附魔光效 |

升级配方:全部经 `astral_dice:dice_upgrade` 有序配方**以阶层标签为母体**升级(非锻造台)——`dice_t1`←`dice_t0`、`dice_t2`←`dice_t1`、`dice_t3`←`dice_t2`、`dice_t4`←任意 `dice_t3`(下界之星骰子,4 颗下界之星十字环绕 `" N "/"NDN"/" N "`)。新增骰子必须加入对应 `dice_t*` 标签与 `dices` 汇总标签,否则无法作为升级母体。

- **铁砧升星白名单覆盖全部 13 种骰子**(`AnvilUpgradeHandler`):基础/黄金/玻璃/下界岩/钻石/绿宝石/黑曜石/诡异/紫晶/下界合金/绯红/末影/下界之星;★0→★3 每级消耗 15/20/25 星币。**下界之星骰子(T4)的 tooltip 不显示星级费用行**(其卡牌栏与费用上限恒为最高档、不随星级变化),只显示星级与「每提升 1 星级 +2/+2(护甲 +4)」。
- **诡异/绯红骰子的概率口径以文案为准**:单面权重 ×3.0 → P(低点数/高点数) 由 50% 升至 **75%**(相对 +50%),与 tooltip「概率提升 50%」严格一致;改动权重时必须同步核对文案。
- **绿宝石骰子交易:客户端报价必须在「数据层」替换(2026-09-13,必须遵守)**:村民报价的换币(绿宝石→星币 + 20% 折扣)分两条路径——**服务端匹配与扣款**继续走 `MerchantOfferMixin` 的取值覆写(交换上下文内 `getBaseCostA`/`getItemCostA`/`satisfiedBy`);但**发给客户端的报价**必须在数据层替换:`ClientboundMerchantOffersPacket` 的网络编码由 `Connection.sendPacket` 投递到 Netty 事件循环后才执行,那时 ThreadLocal 交换上下文已经关闭,只靠取值覆写客户端永远看到未替换的绿宝石费用(服务端实际扣款仍是星币)。基线实现:1.21.1 注入 `MerchantOffer` 的私有复制构造(数据包构造时**同步**执行 `offers.copy()`,此刻上下文仍活跃);1.20.1 在 `sendMerchantOffers` 内重建报价(NBT 往返,保留 uses/maxUses/rewardExp/xp/priceMultiplier/specialPrice/需求)后自行发包并取消原版。**通用推论**:凡「让客户端看到不同数据」的需求都不得依赖 ThreadLocal 窗口内的取值覆写,必须在数据层产出副本。
- **绿宝石骰子交易:成交后立即重发报价(2026-09-13,必须遵守)**:客户端的职业经验条与职业等级只读数据包(`ClientPacketListener.handleMerchantOffers` → `MerchantMenu.setXp/setMerchantLevel`),原版只在开界面/补货/升级时重发;故在 `MerchantResultSlot.onTake` 结束后由 `EmeraldDiceTrade.resendOffers` 补发一次,使经验/等级即时刷新。
- **活体书页的专属绑定**:发放路径(`AstralEventSystem.applyRinSignPassive` / `RinSignItem` 主动)在创建副本时 `ExclusiveCardUtil.setOwner` 绑定获得者(获得者只可能是装备调查员立牌的玩家);`LivingPageItem` 在首次使用时再以 `bindIfAbsent` 兜底,指令/创造栏取出的未绑定副本由首位使用者获得所有权。
**卡牌栏星级规则(平衡,与品阶无关)**:卡牌栏总格数仅由骰子星级决定——0★=4(攻防各2)、1★=6(各3)、2★=8(各4)、3★=12(各6),所有骰子同星级格数相同,不再按品阶区分(`DiceCurioItem.getCardSlots` 查 `CARD_SLOTS_BY_STAR`);星级超出 0-3 按最近档钳制。槽位收缩时已放卡牌由容器边界截断——升级前请先取下多余卡牌。

### 战斗牌（combat cards）

注册 id:`attack_card_*` / `defense_card_*`,费用/耐久由 `CardRegistry` 集中定义(耐久:中/大/特大/暗影突袭/防御=10、名刀=5、蓄力=1、全力攻击=5、**撕咬=1、龙之咆哮=5**)。

| 中文名 | 注册 id | 品质 | 效果 |
|---|---|---|---|
| 攻击-中 | `attack_card_medium` | 蓝 | 攻击力 1~3 |
| 攻击-大 | `attack_card_large` | 蓝 | 攻击力 1~6 |
| 攻击-特大 | `attack_card_epic` | 蓝 | 攻击力 1~10 |
| 暗影突袭 | `attack_card_shadow_strike` | 蓝 | 攻击力 +3 + 黑暗 0:03 |
| 名刀嘎呜切 | `attack_card_meito` | 紫 | 攻击力 1~20(装备护法立牌时费用降至 3) |
| 蓄力 | `attack_card_charge` | 金 | 攻击力 +5(赐福期间卡牌栏锁定);骰神赐福结束返还「全力攻击」 |
| 全力攻击 | `attack_card_full_power` | 金 | 攻击力 +6,最终攻击力 +50%(仅由蓄力返还获得,不在随机卡池) |
| 撕咬 | `attack_card_bite` | 奇特 | 攻击力 +3;装备且**触发骰神赐福**时获得 **1 层觉醒** 并 +`min(当前觉醒,4)` 攻击力,持续到本次赐福结束(多张叠加);**费用 2 / 耐久 1**;蛟龙立牌**专属**(`owner_uuid` 绑定、无配方、不进任何卡池,由主动「连锁反应」发放) |
| 龙之咆哮 | `attack_card_dragon_roar` | 奇特 | 攻击力 +3;命中目标施加**缓慢 III 1:00** + 破防(`ARMOR -8` = 减 4 点防御)1:00(重复命中只刷新);**费用 3 / 耐久 5**;蛟龙立牌**专属**,仅**真龙形态**可获(进入真龙形态时手中/背包/骰子卡牌栏内的撕咬逐张转换、骰子内费用放不下的丢弃) |
| 防御-中/大/特大 | `defense_card_medium/large/epic` | 蓝 | 防御力 1~3 / 1~6 / 1~10 |

> **战斗牌品质(2026-09-26 用户裁决)— 必须遵守**:战斗牌**统一为蓝(稀有 `AstralRarities.rare()`)** ——
> 上述 7 张常规战斗牌(`attack_card_medium/large/epic/shadow_strike` + `defense_card_medium/large/epic`)全部稀有。
> **例外只有 3 张**:名刀·嘎呜切(史诗 `epic`)、蓄力(传奇 `legendary`)、全力攻击(巅峰 `pinnacle`)保持原档。
> 撕咬 / 龙之咆哮 = **奇特**(`bizarre`,沿用「专属牌 = 奇特」惯例,同日经用户确认保留 —— 不得改成稀有)。
> ⛔ **2026-10-22 用户裁决（专属牌品质总则）**：所有**专属牌**（`neoforge-1.21.1/src/main/resources/data/astral_dice/tags/item/is_exclusive.json` 内登记的物品）一律 **奇特**（`AstralRarities.bizarre()`）；该标签当前 7 项 = 活体书页 / 命运的指引 / 福 / 祸 / 撕咬 / 龙之咆哮 / 强化拒止，2026-10-22 全部已对齐（强化拒止原 `epic` 在此批改为 `bizarre`）。新增专属牌**先定奇特档**再注册；改档必须同步该牌的规格文档 / CHANGELOG / P1 两线移植清单（§「效果牌」一览表若尚未收录该牌 —— 强化拒止与路障目前都不在表内，属既有缺行 —— 先补行或只做前两项，**不得**以「表中无行可改」跳过文案同步）。
> ⚠️ 改战斗牌(或任何入池物品)的品质**必须**同步各线赏金池 `astral_rews.json` 的 `"rarity"` 字段 ——
> 守门 `scripts/verify/verify_bountiful_pools.py` 按「物品档位 ↔ 数据层 rarity」映射逐项比对,漏改即红。

> **随机数战斗牌的掷骰口径(2026-09-26 用户裁决)— 必须遵守**:随机点数战斗牌(攻击-中/大/特大、防御-中/大/特大、
> 名刀)一律**单次**掷骰,实现**唯一入口** = `combat/DiceCombatModifiers.rollDiceDescending(int min, int max)`
> (由 `CardRegistry` 的 `rollCard(...)` 调用)。权重为**线性递减**:`n = max - min + 1`、`j = 结果 - min`(0 基),
> `w(j) = (2n - 1) - j` ⇒ 最低点权重 : 最高点权重 ≈ **2 : 1**,**点数越高命中率越低**。
> 抽样 = **一次** `nextInt(n(3n-1)/2)` + 线性累计权重扫描(n ≤ 20,无需二分)。
> - 中位数落在取值范围**半程附近**:1~3 → 2、1~6 → 3、1~10 → 5、1~20 → 9;
> - 满值命中率 = `2/(3n-1)`:25% / 11.8% / 6.9% / 3.4%(旧口径「掷 2 次取最大值」为 55.6% / 30.6% / 19% / 9.8%);
> - 期望值 1.83 / 3.16 / 4.93 / 9.37(旧 2.44 / 4.47 / 7.15 / 13.82,下调 25%~32%)。
> ⚠️ **旧口径「掷 2 次取最大值」已删除** —— 它把中位数抬到区间 67%~100% 处、满值率最高达 55.6%,
> 是「战斗牌提供的伤害非常可观」的主因。新牌**禁止**再写「掷两次取最大/最小」。
> ⚠️ **玻璃骰子 / 上班族「真的生气了」的「本次点数取最大值」不走该权重** —— 仍由 `CardRegistry.maxRoll` 直给上限
> (`roll(typeId, ctx, maxMode=true)` 分支),该能力不受本次改动影响。

### 效果牌（effect cards）

全部继承 `BaseEffectCardItem`(详见「效果牌命名与结构规范」),注册 id 统一 `effect_card_*`:

| 中文名 | 注册 id | 品质 | 效果 | 备注 |
|---|---|---|---|---|
| 狂暴 | `effect_card_berserk` | 蓝 | 攻击力 +3/层、受到伤害 +1/层(最多叠 3 层,上限取常量 `MAX_EFFECT_STACKS` = 3),3:00(重复使用叠层并刷新时长,时长取 `max(旧,3:00)`) | 效果牌,参与复制计数 |
| 王之力 | `effect_card_king_power` | 紫 | 受到 8 点伤害,攻击力 +5/层(最多叠 3 层,上限取常量 `MAX_EFFECT_STACKS` = 3),3:00(重复使用叠层并刷新时长) | 效果牌,参与复制计数 |
| 岿然不动 | `effect_card_unwavering` | 紫 | **文案口径「防御力 +4」**(2026-09-28 用户裁决:底层仍是每层 `ARMOR` **+8** 属性修饰器,只改文案;最多叠 3 层,重复使用叠层并刷新时长)+ 抗性提升 II,3:00 | 功能牌,参与复制计数 |
| 以毒攻毒 | `effect_card_fight_poison_with_poison` | 蓝 | 中毒 8 秒后移除最多 3 个原版负面效果,生命恢复 II 30 秒 | 延迟触发 |
| 巧克力蛋糕 | `effect_card_chocolate_cake` | 蓝 | 恢复 20% 最大生命值 | 治疗类 |
| 汉堡 | `effect_card_hamburger` | 紫 | 恢复 40% 最大生命值 | 治疗类 |
| 奢华大餐 | `effect_card_luxury_feast` | 紫 | 治疗目标及周围 6 格内**友方玩家** 30% 最大生命(已加入队伍时仅同队;未加入任何队伍时为全体在线玩家,统一经 `EventTargetCollector.collectTeamPlayers`) | 治疗类,可对他人 |
| 你有我有 | `effect_card_you_have_i_have` | 蓝 | 仅能对其他玩家使用,双方各获得一张随机卡牌 | 互动类 |
| 加急加快 | `effect_card_express_delivery` | 紫 | 目标获得 迅捷 II 1:00 | 可对他人 |
| 命运的指引 | `effect_card_fate_guidance` | 紫 | 出牌数 +1;主动技能冷却**减少「当前最大冷却 ÷ 2」的时间**;**玩家战斗骰点始终为 6**(2026-09-28 新增;与上班族立牌「下次必 6」同口径 —— 见 `DiceCombatEvents` 的 `baseDice` 段,且**位置在「未装骰子 ⇒ 恒 0」之前**);对虚弱印记目标伤害 +20%;饱食翻倍,5:00 | **专属牌**,仅获得者可用 |
| 对怪激光 | `effect_card_monster_laser` | 蓝 | **目标选择器**（敌对 ∪ 中立(宠物除外) ∪ 未驯服可驯服，**不含玩家**；手持即选）⇒ 对选中目标造成 **4 + 效果牌伤害加成** 点**法术伤害**；FX = 延迟 0.5 秒后在目标头顶生成**红色激光线（无限高）**并射中目标、光束持续 1 秒；**伤害在 FX 命中时点才落地** | 法伤牌·有 FX |
| 对怪板砖 | `effect_card_monster_brick` | 紫 | 同上选择器 ⇒ 对选中目标造成 **6 + 效果牌伤害加成** 点法术伤害；FX = 向目标**头顶**投掷一块**红砖**（= 原版砖物品 `minecraft:brick` 的图标，0.5 格 ≈ 成年僵尸头部边长，2026-10-07 用户 m02524 裁决；用 `Display.ItemDisplay` 承载），悬停 3 tick 后自由落体砸下（初速 0.30 / 加速 0.22 / 上限 2.40 格/tick），底面贴住头顶的接触帧保留 1 tick 后结算，命中处产生碎裂粒子 | 法伤牌·有 FX |
| 轨道炮 | `effect_card_orbital_strike` | 金 | 同上选择器 ⇒ 对选中目标造成 **8 + 效果牌伤害加成** 点法术伤害；FX = 延迟 0.5 秒后在目标头顶生成**金色信标光束（无限高）**并射中目标、光束持续 1 秒、命中时产生发光飞溅粒子 | 法伤牌·有 FX |
| 定向爆破 | `effect_card_directional_blast` | 金 | 同上选择器 ⇒ 对选中目标造成 **5 + 效果牌伤害加成** 点法术伤害，**并对选中目标周围 6 格内的其他目标同时造成同样的伤害**（同值同时点）；FX = 延迟 0.5 秒后在目标处爆开 | 法伤牌·有 FX·AOE |
| 活体书页 | `effect_card_living_page` | 紫 | 本轮出牌数**命中前已有 ≥3 层标记的目标时 +1**(仅当前周期,封顶 9);**敌对目标选择器**(仅敌对目标、手持即选、无倒计时、**锁定范围 32 格且含垂直高度差**);书页以箭矢 4/5 速度(2.4 格/tick)飞向目标、必定命中、可穿透方块(**轨迹 = 连续 END_ROD 粒子带**);命中造成 **2 + 此前已命中的页数** 点法伤(`astral_dice:card_spell`,⚠️ **不含本次使用**:首张固定 **2**,本次的 +1 在伤害与标记之后才累计;页数加成**静默上限 120**)并施加 1 层标记 | **专属牌**;法伤牌;命中结算 |

备注说明:法伤牌(激光/板砖/轨道炮/定向爆破/活体书页)的伤害受忍者立牌「效果牌伤害增益」加成;**复制计数范围为全部效果牌**——治疗/伤害/互动/专属牌同样计入忍者立牌、魔法秘典与魔法箭袋的计数(原 `countsForCopy()` 类型过滤已移除);⚠️ **魔法箭袋例外**(2026-09-24 用户裁决第二版):它**只统计伤害效果牌**(激光/板砖/轨道炮/定向爆破/活体书页,判定 `BaseEffectCardItem.isDamageEffectCard`)——非伤害类效果牌不再参与箭袋追踪;治疗类牌(`isHealingCard()`)使用后触发大当家被动;专属牌见 `ExclusiveCardUtil`。

### 立牌（signs）— 命名规范见下节

> **内置立牌连接（2026-11-15）**：36 个内置立牌由 `BuiltinContent.register()` 在五线 `onCommonSetup` 通过 `AstralDiceApi.registerSign` 写入 StarEngine；`blank_sign` 不注册。立牌物品注册与 StarEngine 描述符是两件事；新增 / 删除时同步 `ModItems` 与 `BuiltinContent`。

### 筹码（chips）— 一览见「筹码一览」节

> **内置筹码连接（2026-11-15）**：70 个内置筹码（`offers.json` 全集，排除 `blank_chip`）由同一入口通过 `AstralDiceApi.registerChip` 注册；`school` / `category` / `tier` 以 `offers.json` 为准，`price=10`、`weight` 按 tier 6/3/2 由 `BuiltinContent` 映射。新增 / 删除时同步 `offers.json`、`ModItems`（若有物品）与 `BuiltinContent`。

> **筹码状态图标口径（2026-10-01 用户裁决）— 必须遵守**：筹码的 HUD 状态图标就是一枚本模组的 `MobEffect`，
> 显示条件由 `event/PlayerTickEvents#updateChipBonusIndicators`（或各筹码自己的 `updateXxxEffect`）**每 tick 维护**。
> 🚨 **伤害增加型筹码的指示器时长一律 `MobEffectInstance.INFINITE_DURATION`**（口径 = 「可生效即常驻」），
> 禁止再用短倒计时（会误导玩家以为加成只剩几秒）；条件消失即移除，移除走 `ModEffectRemoval`。
> ⚠️ 维护点**不得**放进 `if (!diceGated)` 这类短路分支里 —— 一旦短路，图标就再没人负责移除，
> 卸下骰子后会残留成「功能已关、图标还在」（2026-10-01 实测踩中）：正确写法是**每 tick 都跑**，把闸门下沉进各自条件。
> 新增指示器三步缺一不可：① `ModEffects` 注册（各线）；② `mob_effect/<id>.png`（= `images/<筹码名>.png` 的逐字节副本，
> 32×32）；③ 三语 `effect.astral_dice.<id>`。守门 = `scripts/verify/verify_effect_icons.py`（② 的机器判据）。

## 立牌命名规范（Sign Naming Convention）— 必须遵守

立牌使用**固定的英文 id** 作为其唯一标识，贯穿 Java 代码（类名/字段/方法/注册名/注释中的英文标识）与 MC 数据包（lang key、效果注册 id、纹理文件名）。**禁止**再使用中文翻译生成的英文词（如 guardian/sweeper/business/ninja/vampire/investigator）作为标识符。

**玩家可见名称**取 `lang` 的 `item.astral_dice.<id>_sign`，必须与本表「中文名」列逐字一致（改名时**只动这些 lang 值**，id / 注册名 / 类名 / 附件键 / tag / 配方一律不变）。**英文译名优先采用日语罗马音的二次元（ACG）写法**，不采用直译英文词 —— 先例（2026-09-25 用户裁决）：`mimi_sign` 由「看板立牌 / Board Sign」改为「**看板娘立牌 / Kanban Musume Sign**」，并同步 `msg.astral_dice.mimi_active`（actionbar）与手册 `astral_dice.guide.entry.playstyles.2` 里的旧名，三处之内英 + 各线全部统一（此前英文三处写法各异：Board Sign / Noticeboard sign / Bulletin Board signs）。

### 现有立牌 id 对照表

| 中文名 | 英文 id | 物品注册名 | 类名 |
|---|---|---|---|
| 看板娘 | mimi | mimi_sign | MimiSignItem |
| 经商 | parunan | parunan_sign | ParunanSignItem |
| 扫地机 | jasmine | jasmine_sign | JasmineSignItem |
| 护法 | misaki | misaki_sign | MisakiSignItem |
| 史莱姆 | lulu | lulu_sign | LuluSignItem |
| 忍者 | komachi | komachi_sign | KomachiSignItem |
| 上班族 | padman | padman_sign | PadmanSignItem |
| 大侦探 | fanny | fanny_sign | FannySignItem |
| 调查员 | rin | rin_sign | RinSignItem |
| 占星师 | haiqing | haiqing_sign | HaiqingSignItem |
| 吸血鬼 | papara | papara_sign | PaparaSignItem |
| 秘密侦探 | bonnie | bonnie_sign | BonnieSignItem |
| 大当家 | fen | fen_sign | FenSignItem |
| 骇客 | nancy_lu | nancy_lu_sign | NancyLuSignItem |
| 枪匠 | moses | moses_sign | MosesSignItem |
| 肉弹战车 | pandaman | pandaman_sign | PandamanSignItem |
| 游戏大师 | ren | ren_sign | RenSignItem |
| 风水师 | zhao | zhao_sign | ZhaoSignItem |
| 教主 | teru | teru_sign | TeruSignItem |
| 绿洲女王 | nardis | nardis_sign | NardisSignItem |
| 蛟龙 | mamushi | mamushi_sign | MamushiSignItem |
| 怪力侦探 | sherry | sherry_sign | SherrySignItem |
| 人偶师 | hanna | hanna_sign | HannaSignItem |
| 机械师 | megas | megas_sign | MegasSignItem |

### 立牌技能一览（Active/Passive Skills）

| 立牌 | 主动技能 | 被动技能 |
|---|---|---|
| 看板娘 mimi | 商品补货:回收物品栏全部卡牌(含专属牌),返还 N+1 张随机卡牌(不含专属牌) | 过期回收:返还卡牌时每获得 1 张战斗牌 +1 星币;装备时筹码栏 +1;主动每次返还累计 25 张战斗牌获得 1 个随机筹码(蓝 60%/紫 35%/金 5%);⚠️ **一次主动至多产出 1 个**(2026-10-01 用户裁决 —— 旧实现按张逐次结算,玩家持大量卡牌时一次能连发多个;现改**整批结算**,**余数保留**(旧实现在每次发放时把计数归零、直接丢余数);⚠️ 余量变化 = `−25 + 本次返还张数` ⇒ **某次返还 ≥ 25 张时余量不降反增**(连续 5 次各返 100 张:旧 20 个 / 新 5 个,大仓场景产出大幅降低),而长期小幅返还时因保留余数会**高于**旧实现;逐张入口 `onBattleCardReturned(Player)` 已删除) |
| 经商 parunan | **网络购物**(2026-10-08 用户裁决重写):右键 / 立牌栏按键**远程打开卡牌商店**界面 —— 购买卡牌、**星光兑换星币(2:1,无冷却,佩戴者 +50%)**、向其他在线玩家**转账星币(5~20,60 秒一次)**全部在界面内完成;主动本身不施加任何效果 ⇒ **不进锁定(生效中)态**,触发即起**玩家级冷却 120 秒**(佩戴时;未佩戴按通用常量 `SIGN_ACTIVE_COOLDOWN_TICKS`;与枪匠/机械师同款链:先按充能上限封顶,再按诡异骰子 -50%) | **传奇商人**(2026-10-08 用户裁决**整条替换**旧被动「每 60 秒 +1 星光 / 赐福首次骰点 ×2 星光」):① **进入商店时 +1 星币**(仅佩戴者本人)② **自身与团队成员的商店可购买战斗牌 +1**(全队光环)③ **自身与团队成员进入商店后每张牌 10% 概率降至 1 星币**(全队光环)④ **转账后当前商店内第一张未降价卡牌降至 1 星币**(仅佩戴者本人)⑤ **星光兑换额外 +50% 收入**(仅佩戴者本人;截断后不足 1 枚时至少 +1)。五条**全部结算在** `shop/CardShopMenu` |
| 扫地机 jasmine | 能量过载:2:00 内移速 +20%、护甲 -30%;随机获得:抗性提升 2:00 / 力量 2:00;**触发后进入「锁定(生效中)」态,须等本技能施加的全部计时器跑完才进入主动技能冷却**(锁定期内按键无效并提示「主动技能生效中!」) | 移动充能:每移动 300 米(**三维位移**)交替提升 1 点攻击力与防御力(各自上限 20);使用「加急加快」效果牌后主动冷却立即减少最大冷却的 50% |
| 护法 misaki | 樱花裂空斩:2:00 内攻击力 +4 + 骰子星级追加(1★+1/2★+2/3★+3)、名刀伤害下限按星级增加;**触发后进入「锁定(生效中)」态,须等本技能施加的全部计时器跑完才进入主动技能冷却**(锁定期内按键无效并提示「主动技能生效中!」);剑气满 3 层时消耗 2 层兑换一张名刀 | 剑气:触发骰神赐福 +1 层(最多 3),每层攻击 +1,3 层时额外 +2;名刀费用降至 3 |
| 史莱姆 lulu | 治愈粘液(**目标选择器类**,2026-09-19 重写):选择任意玩家(或右键对自身)⇒ **目标**获得 +3 治愈 + 瞬间治疗;并以**目标为中心** 16 格内**敌对生物**施加缓慢 1:00(选自身时即以自己为中心)。**2026-09-28 用户裁决:移除原「对范围内玩家/宠物/可骑乘生物施加瞬间治疗」整段(描述与代码一并删除)** ⇒ 范围部分只剩「敌对生物缓慢」;主体效果不变 | 细胞分裂:受到**敌对目标攻击** +1 治愈,主动技能冷却 -10 秒;**每 15 秒最多触发一次**(300 tick;2026-10-22 用户裁决,原 20 tick) |
| 忍者 komachi | 忍术连击:**一次性**——当前出牌轮出牌数 +1(**无出牌银行**;`EffectCardPeriod.grantBonusPlay`);**锁定跟随效果牌周期,冷却从"该轮出牌状态完全重置那一刻"开始;宽限 1:00 内自始至终未出任何效果牌则强制重置出牌状态并进入冷却**(一旦出过牌 ⇒ 保险失效、遵循周期);**效果牌冷却进行中 / 出牌数已达封顶 9 张 / 本轮已授予过**时不释放**且不进入主动技能冷却** | 复制者:每使用 3 张效果牌,复制最后一张使用的效果牌 + 主动冷却立即减少 30% + 效果牌伤害增益 +1 |
| 上班族 padman | 真的生气了:重置被动计数器,本次攻击/防御点数取最大值 | 毫无主见:每 60 秒基础攻防点数在 -2~+4 间变动;赐福中骰点为 6 时无视目标防御力(按本模组「目标防御力」口径 `4 + 护甲×0.30 + 0.85×韧性`,与贯穿之铳同一公式;护甲已含由防御力折算而来的部分),但**保留目标的防御骰与防御牌加成**;骰点为 1 时下次骰点必为 6 |
| 大侦探 fanny | 事件选择（2026-10-10 重做）：使用立牌弹出事件选择界面，从当前事件池随机抽 2 个全体事件（可重复、可任意正/负/中性），必须选中并点确认才触发；15 秒未选/死亡/退出 ⇒ 强制触发第一个；音效只在按下技能键时播放
| 调查员 rin | 活体书页:获得一张活体书页(若此前物品栏中无活体书页则共获得两张);**并追加「书页射程」状态 —— 活体书页使用射程 +50%,持续 2:00**(2026-10-03 用户裁决,可见状态效果 `rin_page_range`) | 调查发现:自身触发事件或受到事件影响时,向**触发者本人、其 32 格内的佩戴者与同队佩戴者**各发放一张活体书页;使用活体书页使其伤害永久 +1(死亡重生保留;**加成仅在佩戴立牌时生效**;移除立牌后重置) |
| 占星师 haiqing | 虚弱印记:按下主动进入 **30 秒待命**,待命期内攻击符合骰神赐福触发条件的目标即对其施加虚弱印记 5:00(受任意伤害 +10% + 虚弱效果);2.0.0 开发线(`multi-dev-next` / `wt/2.0.0-vnext`)改经目标选择器选目标,效果相同;**判定期内 30 秒待命窗口不算本技能的计时器**(不进入锁定态,超时未命中仍不消耗冷却) | 幸运星:赐福中骰点为 6 时立即 +6 星币;带虚弱印记目标被击杀时**占星师获得 3 星币**,「命运的指引」归**击杀者**(非玩家击杀不发牌) |
| 吸血鬼 papara | 嘬你一口:3:00 内攻击时恢复骰神赐福最终伤害的一半、受伤时恢复单次伤害的一半;**所有以血量条件决定是否生效的效果在主动技能期间均视为条件通过**——美工刀 ≥60%、肾上腺素/磨刀石 ≤50%、可口糖果"满血"、磨刀石"生命值 > 1"的不可击杀保护(⚠️ 该保护自 2026-09-24 起带 1:00 冷却,**汲取不绕过冷却**)等;**触发后进入「锁定(生效中)」态,须等本技能施加的全部计时器跑完才进入主动技能冷却**(锁定期内按键无效并提示「主动技能生效中!」) | 可爱即正义:生命值低于一半时攻击力/防御力 +3(汲取期间) |
| 秘密侦探 bonnie | 隐匿行动:按下主动进入 **30 秒待命**,待命期内攻击**符合骰神赐福触发条件的目标**即对其施加"隐匿调查";2.0.0 开发线(`multi-dev-next` / `wt/2.0.0-vnext`)改经目标选择器选目标(可选=敌对生物或非队友玩家,无队伍时对所有玩家生效),效果相同;**判定期内 30 秒待命窗口不算本技能的计时器**(不进入锁定态,超时未命中仍不消耗冷却) | 关键线索:攻击带标记目标攻击力 +3;击杀不少于 20 血带标记敌对目标后获得一张随机攻击牌;击杀隐匿调查目标触发"调查阶段"事件;**调查阶段用自定义效果「隐匿」(`astral_dice:concealment`,2026-09-28 取代原版「隐身」):持有期间生物无法索敌;玩家对怪物造成有效伤害(任意攻击方式)即解除,并在骰战中追加目标「标记」层数的伤害直至调查阶段增益结束;四阶段时长统一 1:00** |
| 大当家 fen | 运功:1:00 内攻击力 +3;**触发后进入「锁定(生效中)」态,须等本技能施加的全部计时器跑完才进入主动技能冷却**(锁定期内按键无效并提示「主动技能生效中!」);拥有养精蓄锐则恢复 6 血 + 迅捷 1:00 | 养精蓄锐:层数 >0 时攻击力/防御力 +2;1 分钟未触发赐福 +1 层;触发赐福 -1 层;触发赐福时养精蓄锐已满 5 层 → 消耗 2 层并**立即**对目标及其 6 格范围内的敌对目标造成本次攻击伤害 88%(下限 5 点)的**真实伤害**;使用治疗类效果牌 +1 层;**玩家死亡时清零** |
| 骇客 nancy_lu | 远程侵入:立即进入**完全隐身**(最多 30 秒;隐身效果实例 `visible=false` 不冒药水粒子,并由客户端 `client/NancyLuClientEvents`(`RenderPlayerEvent.Pre` + `RenderHandEvent`)抑制自身盔甲/手持/Curios 装饰渲染——原版隐身只隐藏本体,渲染层不检查 `isInvisible()`;旁观者视角不在本批范围内);**任何攻击行为(近战/远程/投掷物/魔法)**命中敌对目标并破除隐身时,立即获得固定 +6 攻击力,持续 2:00(2026-10-24 平衡调整:不再消耗战斗牌、不按牌费用计算;按下主动本身不给加成,隐身自然到期而未攻击同样不给);**触发后进入「锁定(生效中)」态,须等本技能施加的全部计时器跑完才进入主动技能冷却**(锁定期内按键无效并提示「主动技能生效中!」) | 网络防火墙:免疫末影珍珠传送摔落伤害(**在伤害判定最前置处取消**——1.21.1 `LivingIncomingDamageEvent`、1.20.1 `LivingAttackEvent` + `setCanceled(true)`,使 `LivingEntity.hurt` 直接返回 false,无红屏/屏幕震动/受伤音效与无击退同步;旧实现只把伤害改成 0,`hurt` 仍走完全流程);骰神赐福结束后,若周围 3 格内无敌对生物则攻击力 +3 并获得一张随机战斗牌,否则防御力 +3(2026-10-24:判定范围缩为 3 格) |
| 枪匠 moses | 弱点反击:按下主动进入 **30 秒待命**,待命期内攻击**符合骰神赐福触发条件的目标**(近战武器 + `isBlessingTarget`,不额外限制"普通敌对生物")施加破绽 2:00(未触发不冷却;被动精密技巧使冷却 120 秒;**所有按比例减免——加急加快 / 命运指引 / 电流核心消耗档位——一律以「起冷却时记录的实际基准」为准**(附件 `sign_active_max_cooldown`),不再按 180 秒过度减免、也不会再出现「免费立即完成」;史莱姆的 −10 秒为**绝对量**(与基准无关),同批修复的是冷却哨兵值判定);2.0.0 开发线(`multi-dev-next` / `wt/2.0.0-vnext`)改经目标选择器选目标;**判定期内 30 秒待命窗口不算本技能的计时器**(不进入锁定态,超时未命中仍不消耗冷却) | 弱点识破:**每次**触发闪避/反击、**每次**攻击带破绽目标，各获得 **1 层**（2026-10-02 用户裁决 —— 原先带「每目标每段破绽限一次」标记，对同一目标连续攻击只有第一下给层数），最多 **4 层**；**满层后继续攻击/被攻击仍会刷新 1 分钟计时器**（`WeaknessRevealEffect#addStacks` 同层刷新：原版 `MobEffectInstance#update` 在「等级相同且新时长更长」时刷新 duration）；每层攻击/防御 +1、骰点最低数 +1；**每分钟（效果自然到期）减 1 层**（2026-09-30 用户裁决，与骰神赐福起止解耦 —— 旧表述「赐福结束减 1 层」已作废） |
| 肉弹战车 pandaman | 大吃特吃:获得随机治疗类效果牌(汉堡/巧克力蛋糕/奢华大餐);对 16 格内敌对目标施加嘲讽 1:00(**嘲讽只对敌对生物生效,永不会施加给玩家**);被嘲讽目标攻击施加者时触发反击(不消耗反击层数) | 有好有坏:汉堡 +2 最大生命(≤100,卸下清除);汉堡/巧克力蛋糕使 8 格友方获得 2 点治疗与 1 点治愈;反击时生命未满附加缺失生命等值伤害 |
| 风水师 zhao | 白泽赐福(**目标选择器类**,2026-09-26 新增):选择 16 格内的玩家(鼠标右键可对自身使用)⇒ 目标获得「白泽赐福」—— 效果期内该玩家**溢出治疗等量转为攻击力**;**固定持续 2:00,但计时在被施加者首次进行**有效攻击**后才开始,只启动一次不重置,结束时移除**(2026-09-27 改版:此前为「持续到下一次骰神赐福结束后消失」,计时器现**不再绑定骰神赐福**;效果**施加即生效**;⚠️ 2026-09-28 扩围:启动判据由「近战武器攻击」改为**任意攻击行为(近战或远程)且须命中目标**,调用点已上移到 `isMeleeWeaponAttack` 闸门**之前**);施法者同时获得 1 张符卡-福并把自身**全部**符卡-祸转为符卡-福。**按下主动只开会话、确认前不进冷却**;冷却与电流核心写在动作自己的 `apply` 里;**不起锁定(生效中)态**(本技能不施加任何自己的计时器 ⇒ `startActiveLockOnUse` 走默认 false,与「三态化」无关) | 福祸相倚:骰战**定稿后的最终骰点** 1 ⇒ 1 张符卡-祸、6 ⇒ 1 张符卡-福(发放即绑定获得者;**一次结算只判定一次**);完美帮手:对**装备大当家立牌**的玩家施加白泽赐福时,该玩家「养精蓄锐」**直接全满(5 层)**(2026-09-28 用户裁决;新增 `FenSignItem#fillRecharge` 作为「全满」入口,复用大当家既有附件计数,不新建效果) |
| 绿洲女王 nardis | 女王特权(2026-09-27 新增,**非选择器类**):立即获得 **2 张战斗牌 + 1 张效果牌**(战斗池 = `CardCategory.BATTLE` 的「攻击+防御」**混合随机 2 张**、效果池 = `CardCategory.EFFECT` 随机 1 张;专属牌由既有池逻辑排除;走 `VitaminPillChipItem.giveCard` 发牌漏斗 ⇒ 维生素药丸治愈与教主狐光计层照常触发),并获得「女王特权」效果 **3:00**(HUD 计时器 + 图标 = 立牌贴图;**该效果实例同时是「临时牌是否仍在有效期」的唯一真值**);**临时牌只能装备与使用** —— 带**单层**附魔光效、**不可丢弃**(三处落点,缺一即失效,2026-09-24 补:① 两个牌根类 `CardItem` / `BaseEffectCardItem` 的 `onDroppedByPlayer` 拒绝**服务端**抛出;② `mixin/client/LocalPlayerDropGuardMixin` 在客户端 `LocalPlayer#drop(Z)Z` 的 HEAD 用同一判据拒绝 —— 否则客户端「本地删掉 + 服务端静默拒绝 + 无槽位校正包」⇒ **牌凭空消失、地上无掉落物**;③ `mixin/container/ContainerClickGuardMixin` 在 `AbstractContainerMenu#clicked` 的 HEAD 拦下容器内 Q(`THROW`)与「把光标栈拖出 GUI」(`PICKUP`+`-999`) —— 否则会**先把牌摘出槽位**再走「尽力退还」,满包即**销毁**)、**不可移入任何其它容器**(白名单 = 玩家物品栏 0..35 / 手中 / 骰子卡牌栏);⚠️ **自毁机制 + 提示行(2026-09-24 追加)**:第三方容器(AE2 存储总线 / 机械动力物品舱口)的插入路径**不经槽位校验**,且 NeoForge 自己的 `ItemStackHandler#insertItem` **只**问 `isItemValid`(缺省恒真)、**不**问 `canFitInsideContainerItems`(只有 `ComponentItemHandler` 会问)⇒ **拦不住** ⇒ 改成「看见即销毁」:每 20 tick 的 `TemporaryCardUtil#purgeOutOfPlace` 清掉 ① 当前打开容器菜单里**非白名单槽位**的牌 ② 玩家附近 16 格的**地面掉落物**;有效期由组件 `temporary_card_expires` 承载(发放 + 3:00) ⇒ 存进容器过夜再取回也会自毁(⚠️ 存储**内部**够不着、不主动清;旧存档无戳的牌按「不设限」)。tooltip 另加黄字提示行 `tooltip.astral_dice.temporary_card`(**不显示剩余时间** —— 客户端只同步自己的效果实例),到期(或效果被移除 / 死亡 / 离线到期后重登)时连同**已装配到骰子里的**一并清除(**骰子上的临时性存在 `AppliedStone.temporary`,物品标记由 `CardInventoryMenu` 双向透传**);背包放不下时只发能放下的张数、**绝不落地**;**不进入冻结(2026-09-27 最终裁决,推翻当日更早的冻结方案)** —— 效果生效期间**可以再次释放**,只受**冷却**限制(**释放当刻即开始玩家级冷却,默认 180 秒**,沿用既有减免机制);**再次释放不清空旧临时牌**,每次再发一整套 **2 战斗 + 1 效果**并**叠加**在现有牌上;**每次释放把「女王特权」有效期重置为 3:00(3600 tick)**;**牌被用光不再提前结束效果**(效果只由 **3:00 自然到期**、**玩家死亡**、**卸下立牌**、**内部 `ModEffectRemoval`** 结束 —— ⚠️ **外部 `/effect clear` / 牛奶会被产品拒绝**:`ModEffectEvents#onModEffectRemovalPrevented` 取消对任何 `astral_dice:*` 效果的外部移除,属本模组长期既定设计,`ZHAO-SIGN` 用例早有同形断言;效果消失时清空剩余临时牌含已装配者);⚠️ **卸下立牌 = 立即清理(2026-09-27 用户裁决「卸除即清理」)**:`NardisSignItem#clearSignData` 除归零护甲外,还**必须**「移除 `nardis_privilege` 效果(经内部通道 `ModEffectRemoval`)+ `TemporaryCardUtil#purgeAll` 清空全部临时牌(物品栏/副手/骰子已装配/打开的卡牌栏/光标)」——**不得**指望 tick 自检:卸下立牌**不移除**效果(效果自行倒计时 3:00)⇒ 不主动清就会出现「HUD 仍倒计时、临时牌仍可用」的滞留窗口;与死亡路径 `PlayerLifecycleHandler`(移除效果 + `purgeAll`)同款配对;两步**顺序固定 = 先移除效果、后清牌**;**临时牌上限 9 张**(`MAX_TEMPORARY_CARDS`,**已装配到骰子的也计入**)⇒ **已达上限则阻止释放**,否则发放**夹取到上限**(总数永不超 9);**判据顺序 = 冷却 → 上限 → 物品栏空位(<3)** | 威压:骰子**已装配**的每张攻击牌使攻击力 +2、每张防御牌使防御力 +2(**2026-09-21 用户裁决由 +1 加强**;常量 `NardisSignItem.BONUS_PER_CARD = 2`,读时现算:攻击走 `DiceCombatModifiers` 修饰器链 ⇒ 实战与 tooltip/GUI 同源,防御走 `setDefenseArmorBonus` 每 tick 现算、1 防御 = 2 护甲;卸下立牌或卸下卡牌立即失效;临时牌同样计入) |

| 游戏大师 ren | 熊孩子特权(**目标选择器类**,可选任意玩家与**自身**):使目标获得 1 张随机卡牌 + 鼠鼠护盾(选择器里该技能显示为「鼠鼠护盾」;确认前不进冷却,冷却/充能写在动作自己的 `apply` 里) | 鼠鼠救我:佩戴者超过 5:00 没有鼠鼠护盾时自动获得 1 张随机卡牌 + 鼠鼠护盾(作用对象即佩戴者本人;口径全文见下方「游戏大师立牌 ren『鼠鼠护盾』口径」) |
| 教主 teru | 降神(**目标选择器类**,只能选**其它玩家**,不能选生物与自身):锁定目标 50% 攻击力与防御力加给自己(施法瞬间快照),目标攻击敌对目标时触发**「追击」**:本次攻击**额外造成**「**施法者快照攻击力(施加时的基础攻击力 + 从降神目标获得的 50%) + 当前剩余层数**」的**伤害**;⚠️ **2026-09-28 用户裁决:这份加伤由「加进骰战攻击力」改为走独立伤害类型 `astral_dice:extra_damage`(额外加伤通道,命中落地后单独结算)⇒ 不再受目标防御力抵扣、也不参与全力攻击等倍率**;触发与消耗规则不变 —— 攻击**新目标**时消耗 1 层狐光,⚠️ **同一目标的后续攻击照常触发追击且不再消耗**(2026-09-25 用户裁决:旧实现「已攻击过的目标 return 0」使加伤只对每个目标**第一击**生效);层数已为 0 时攻击新目标**不消耗、不追加**;**固定持续 2:00,但计时在被施加者首次进行**有效攻击**后才开始,只启动一次不重置,结束时移除**(2026-09-27 改版:此前为「持续到该目标自己的下一次骰神赐福结束」,计时器现**不再绑定骰神赐福**;效果**施加即生效**;⚠️ 2026-09-28 扩围:启动判据由「近战武器攻击」改为**任意攻击行为(近战或远程)且须命中目标**),生效期间无法再次施放 | 狐光:层数资源(上限 20,**跨死亡保留**);自身(以及降神目标)获得/装备攻击牌 +1 层/张,施放降神立即 +3 层;**防刷**:拾取地面上的攻击牌不计层、反复把同一张战斗牌插入骰子卡牌栏再卸除也不计层(按「历史同时装备张数」去重) |
| 蛟龙 mamushi | 连锁反应(2026-09-27 新增,**非选择器类**):自身立刻获得 1 张专属战斗牌「撕咬」(**真龙形态**下改为「龙之咆哮」),并使 **12 格内的所有友方队友**各获得 1 张随机卡牌(**目标当前没有任何卡牌时额外再给 1 张**;未组队时自动对该维度所有其他玩家发牌;**总人数上限 32**,按**距离由近到远**发放;真龙形态下取消 12 格限制);**强制冷却 1:00,不可被充能/电流核心/命运指引等任何减免缩短**(`forcedActiveCooldownTicks()` + `forcedCooldownUntil()` 硬闸门,早于电流核心判定);**不起锁定(生效中)态** | 湖沼之王:佩戴者**使其他角色获得卡牌**时按**受益人数**获得「觉醒」层数(**同一发牌事件内按受益人去重、单次封顶 3 层**;自己给自己发牌不计),**觉醒达 8 层**即进入「**真龙形态**」(锁存):攻击力 **+5**、主动取消范围限制、手中/背包/骰子卡牌栏内的「撕咬」→「龙之咆哮」(骰子内转换后**费用放不下的丢弃**)、此后主动发放的也是「龙之咆哮」,并以立牌图标常驻显示该效果;**觉醒与真龙形态死亡不重置(`.copyOnDeath()` + `DeathPreservedBonuses` 第 3 槽位)、仅卸下立牌归零**(觉醒在 8 层封顶)。触发源收敛到**唯一发牌漏斗** `VitaminPillChipItem.giveCard(giver,receiver,card)` ⇒ 本主动、**「你有我有」**与今后任何给牌功能的卡牌一并生效，⚠️ **计数器失效(2026-09-24 用户裁决)**：进入真龙形态后「觉醒」**不再累计**（加层入口直接早退，值恒为 8），tooltip 也不再显示「觉醒：x / 8」计数器行，只留「真龙形态」标注 |
| 怪力侦探 sherry | 怪力投掷(2026-09-21 新增,**非选择器类**):把 **12 格内所有敌对目标**按抛物线扔到**准星指向的地面或水面**(距玩家 **1–6 格**;2026-09-22 用户裁决,替换原「玩家面前 2 格内」),**落地之后**对被投掷目标造成 **2 点伤害**(走本模组**法伤**类型 `astral_dice:card_spell`、**显示法伤数字**;⚠️ **2026-09-24 用户裁决「为技能类伤害创建单独的伤害标签,避免与法伤混用」** —— 伤害类型已由 `astral_dice:card_spell` 改为 **`astral_dice:skill_damage`**(此前用 card_spell 时,那是法伤白名单的第 4 条 matcher ⇒ 立牌的固定点数会被忍术飞镖 / 贯穿之铳 / 紫晶骰子 / 标记喷罐 / 魔法箭袋 / 效果牌加成层层放大,并触发电击手套的范围波及);不再按玩家近战结算 ⇒ 不吃骰伤、不触发战斗伤类筹码)并施加 **1 层「标记」**;「推理时间」达 **5 层**时额外造成 **5 点伤害**;落点 = **准星射线优先 + 自动回退**(2026-09-22 用户补充裁决;`ClipContext.Block.COLLIDER` + `Fluid.ANY`,射线最长 6 格:命中地面/水面 ⇒ 用该处;射到天空/更远处 ⇒ **基准落点 = 面前 6 格**;基准落点被掩体/高方块阻挡 ⇒ **向内逐 1 格靠近**重试 —— 「可落地面」三条判据 = 该列向下 8 格内有碰撞面且面高 ≤ 玩家脚底 +1 格、该面之上 **3 格净空**(`noCollision`)、自眼睛到落点的路径无方块遮挡;面前 1–6 格**全部不可落** ⇒ 拒绝施放。常量 `DROP_STEP = 1.0` / `DROP_CLEARANCE = 3.0`,入口 `resolveThrowDestination` + `groundBelow`；**水中落点（2026-09-23 实测定量，用户裁决「维持现状」）**：玩家没入水中时，向下射线起点（脚底+1）已在液体内 ⇒ 首个命中面 = **玩家脚底所在格的顶面** ⇒ 落点 = 脚底 + 0.05~1.05 格，**恒在水中、与玩家身体同高，不是水面**。实测 26.1.2：水面在脚底 +3 时落点 `dy=+1.04` / `hd=1.62`；对照「岸上、前方水面低于脚底 2 格」`dy=-1.95`（= **水面**）⇒ 水面路径确实存在，只是被水位高低决定；故 A、B 两段合起来才是完整判据，用例 `SHERRY-WATER-26.1.2` 常驻)、多目标围绕落点沿垂直方向 ±0.9 格铺开;**目标须视线可达**(`hasLineOfSight` —— 隔墙的怪不投掷,用户 2026-09-22 裁决「阻止怪被从墙后拉出来」);**冷却基础 120 秒(与枪匠同款链:先按充能上限封顶、再按诡异骰子减半 ⇒ 仍受既有减免)**;投掷飞行期间目标 `noAi` 且 `fallDistance` 归零(`SherryThrowManager.FLIGHT_TICKS` = 10 tick);**落地后再保留 2 秒 `noAi`**(`LANDING_FREEZE_TICKS` = 40,2026-09-22 用户裁决的保险冻结:落点就在玩家面前,恢复 AI 会被反手秒杀;解冻时同时清掉索敌目标);范围内没有可投掷目标时**零消耗**(提示 `msg.astral_dice.sherry_no_target`);**面前 1–6 格全部不可落(被方块堵死)时同样零消耗**(提示 `msg.astral_dice.sherry_bad_ground`,其文案已同步为「面前 1-6 格内被方块阻挡,无法投掷到地面」;**注意「射到天空/更远处」不再拒绝** ⇒ 该提示只在被堵死时出现;`castThrow` 返回 `THROW_BAD_GROUND`,经 `handleUse` 返回 FAIL ⇒ 不进冷却/不充能/不发牌);**不起锁定(生效中)态** | 侦探出击:每攻击一个**新的**、**最大生命值 ≥ 20** 的**敌对目标**获得 1 层「推理时间」(上限 **4**,2026-09-25 由 5 下调);**每个目标仅提供 1 层** —— 已提供过的目标 UUID 记在附件 `sherry_reasoning_targets`(上限 256、超出按最旧淘汰),首次命中即登记、已登记的直接跳过;**卸下立牌时记录与层数一起清空**(记录刻意**不**跨死亡,与手电筒筹码同款口径);每层攻击力 **+1**、受到伤害 **−1**;**每次骰神赐福结束扣除 1 层**;**层数跨死亡保留(`.copyOnDeath()` / 白名单 + `DeathPreservedBonuses` 第 4 槽位)、仅卸下立牌归零**;计层只认玩家**直接近战**(`getDirectEntity()` 是本人才计;弹射物/法术/AOE/环境伤害不计)。挚友守护:同队伍内若有玩家装备**人偶师立牌**(按注册 id `astral_dice:hanna_sign` 字符串匹配),则**该玩家**受到的伤害 **−1**(无队伍不生效) |
| 人偶师 hanna | 漂浮魔法(2026-09-21 新增,**非选择器类**):使自身获得「魔女漂浮」**1:00**;效果期间四条语义 —— **移动速度 +20%**(`hanna_float` 的 `MOVEMENT_SPEED` 修饰器)、**掉落伤害 -100%**(`LivingIncomingDamageEvent`/`LivingAttackEvent` 对 `DamageTypes.FALL` 直接取消)、**任何近战攻击被闪避**(判定「直接伤害实体是生物」后走 `DiceCombatEvents#applyDodgeCancel` 的**最前置取消**,弹射物/法术/AOE 不算近战)、**无法使用末影珍珠**(取消 `RightClickItem` 里的末影珍珠使用,珍珠不消耗);**冷却走全局默认 180 秒**(用户 2026-09-21 裁决,仍受诡异骰子/充能链减免);**不起锁定(生效中)态** | 幻想千金:① **战斗骰点 = 6** ⇒ 自身 **+1 星币**;② **路过友方玩家**(半径 **3 格**,用户裁决)⇒ 该玩家 **+1 星币** + 自身 **+1 层「人偶制作」**;**自身处于「魔女漂浮」时**该玩家改为 **+3 星币**;③ 「人偶制作」满 **7 层** ⇒ **归零并转为「人偶完成」**(用户裁决),此后路过友方玩家使该玩家**额外**获得 **迅捷 II (1:00) + 3 星币**;④ **本被动整体每 1:00 仅触发 1 次**(骰点 6 与路过**共享**同一冷却附件;一次触发最多结算**一名**玩家 = 距离最近者)。挚友祝福:**路过装备「怪力侦探」立牌的玩家**(按注册 id `astral_dice:sherry_sign` 字符串匹配)⇒ 该玩家获得 **力量 II (1:00) + 抗性提升 (1:00) + 1 层「推理时间」**;**每 1:00 仅触发 1 次**(与幻想千金**各自独立**计时)。层数真值在附件、效果只作 HUD 镜像;**不跨死亡保留**，⚠️ **计数器失效(2026-09-24 用户裁决)**：进入「人偶完成」后「人偶制作」**不再累计**（唯一写入漏斗 `setCraftLayers` 在已完成时直接早退）⇒ 不会在归零后重新爬满 7 层、「人偶制作」图标也不会复现 |
| 机械师 megas | 轨道轰炸(2026-09-26 新增,**选择器类**):指定 1 个敌对目标 ⇒ **按「快捷栏(0-8) → 副手 → 背包(9-35)」的顺序取用卡牌、取至基础总伤害达单轮上限即停**(2026-09-28 用户平衡性调整 —— 原口径为「立即消耗物品栏内所有手牌」;**多余卡牌原样留在物品栏**;全部取完仍达不到上限(如清一色 0 费牌)则照旧全部用掉;实现 = `MegasSignItem#orderedCardSlots` + `slotStack`/`slotClear`(副手走各线平台访问器,不硬编码容器索引) + `consumeCards`(同栈只扣所需张数);判据 `ModItems.isCardItem`,主物品栏 0-35 + 副手),对指定目标及其周围 **12 格**范围进行轨道轰炸;**轰炸次数 = min(取用卡牌数 ÷ 2, 10)**(激活需 ≥2 张卡);**单次命中范围内随机 1 个怪物**(**首炸必命中指定目标**,之后**高威胁偏好**加权随机 = 精英/Boss 与高血量权重更高、低威胁保留低概率),造成 **2 点基础伤害 + 所取用战斗牌费用总和 ×1**(**仅战斗牌有费用**,效果牌只计张数不加伤);**单次伤害上限 80 点、单轮(一次释放)总输出上限 800 点**(2026-09-27 用户平衡性调整:常量 `MAX_SINGLE_STRIKE_DAMAGE` / `MAX_TOTAL_DAMAGE_PER_CAST`,夹取在唯一执行器 `OrbitalBombardmentManager#impact`,由 `Job.dealtTotal` 记账;额度用尽后剩余轰炸不再产生**基础**伤害;**2026-09-28 用户平衡性调整:两条上限只约束基础部分** —— 「精准打击」加伤在夹取**之后**另行叠加、**不占单次 80 也不占单轮 800**,额度也只按基础部分累加(`job.dealtTotal += base`);故额度用尽后剩余轰炸仍会以**纯精准加伤**结算(有意副作用,量级为个位数));伤害类型 **`astral_dice:skill_damage`**(技能伤:无视护甲、不进法伤链、击杀归属施法者);**相邻轰炸间隔 0.5 秒(`STRIKE_INTERVAL_TICKS = 10`)**、粒子下落 `FALL_TICKS = 8`(0.4 秒);**范围内无存活目标 ⇒ 丢弃剩余次数**;单次**取用** **≥6 张**触发「精准打击」(该次每次命中给目标 +1 层;判据用**实际取用张数**,不是物品栏手牌总数 —— 否则与「保留多余卡牌」互相打架);冷却基础 **120 秒**(与枪匠/怪力侦探同款减免链:充能封顶 + 诡异骰子减半);手牌 <2 张 ⇒ 拒绝并提示;不起锁定(生效中)态 | 物资补充:物品栏手牌数**不足 6 张**时,**每 1:00 自动获得 1 张随机卡牌**(走统一发牌漏斗 `RandomCardHandler.giveCardTo(ALL)` ⇒ 触发维生素药丸等钩子);**手牌 ≥6 张时只推进计时基准、不发放**(计时基准存附件 `megas_resupply_next_tick`) |
| 超天酱 kangel | 网络天使(2026-10-16 新增,**非选择器类**):立即获得 min(1+粉丝数, 10) 星币(走钱包漏斗);粉丝数 ≥3 ⇒ 生命值立即回满;≥9 ⇒ 友方玩家各得 3 星币(**有队伍=全队,无队伍=64 格内其他玩家**,均不含自己);冷却走全局默认 180 秒链(未覆写 `activeCooldownBaseTicks`) | 小天使请安:佩戴者**近战直接命中**(照 sherry 判据)/被**敌对攻击**的目标 ⇒ 施加「粉丝」(`kangel_fan`,HARMFUL,无限时长);粉丝目标攻击佩戴者(或一心同体的地雷女佩戴者)时伤害 **-1**(`ChipDamageHandler` @LOWEST 固定减,允许扣到 0);粉丝数**上限 10**、每目标每人一次(UUID 集 256 截断)、**跨死亡保留**(copyOnDeath + `DeathPreservedBonuses` 双层)、卸下清零;指示器 = 佩戴者自身的 `kangel_fan_indicator`(等级=粉丝数,无限时长,BENEFICIAL,图标 `images/粉丝.png` 原版·逐字节复制 —— 金色描边版归目标标记 `kangel_fan`;2026-10-17 从 `kangel_fan` 拆出 —— 目标标记与指示器不再共 id,`kangel_fan` 只保留「目标标记」语义)。备注「一心同体」:队内存在地雷女佩戴者 ⇒ 她的攻击/被攻击目标也上粉丝(粉丝数归队内每个超天酱佩戴者)、粉丝目标打她也 -1 |
| 地雷女 ame | 感情过量摄入(2026-10-16 新增,**非选择器类**):立即恢复 爱层数x2 生命 + **移速 +20% 持续 1:00**(`ame_overdose`;生效期**锁定(三态化)**);**仅自然到期**(`MobEffectEvent.Expired`)结算:爱 **-4**(下限 0)、上限 **+1**(封顶 32);奶/命令清除**不**结算 | 无法承受的爱:基础防御 **6**;受敌对攻击 +1 层爱(**30 秒闸门**,含一心同体供给);上限初始 4;**装备时 0→2 层**;每层爱 攻+1(修饰器带 `wearsSign` 闸门)/防-1(最低 0);**爱>4 时每超出 1 层 +1 最大生命**(瞬态修饰器,20t 节流幂等重挂);层数与上限**跨死亡保留**、卸下清零;指示器 `ame_love`(等级=层数,无限时长,图标 `images/爱.png`)。备注「一心同体」(**供给方口径**,2026-10-16 用户裁决):队内超天酱佩戴者**仅得 6 点基础防御**(由 kangel 侧 20t 自维护自撤销)、其受敌对伤害时队内**每个**地雷女各 +1 爱(各过自身闸门与上限);超天酱不攒爱、无攻防修正、无最大生命加成 |

### 立牌品质（配方决定）

| 配方(骰子 + 星盘) | 品质 | 立牌 |
|---|---|---|
| 基础骰子 | 稀有(RARE) | 经商 parunan、扫地机 jasmine、看板娘 mimi、肉弹战车 pandaman |
| 基础骰子 | 史诗(EPIC) | 游戏大师 ren(2026-09-25 用户裁决:配方仍在基础骰子档,品质改史诗) |
| 黄金骰子(无星盘) | 稀有(RARE) | 史莱姆 lulu、上班族 padman(该档模板 `WYW/TET/TDT`)、绿洲女王 nardis(2026-09-27 新增;**不得照抄 padman 整张表** ⇒ 实为 `CYC/TET/TDT`,凋灵骷髅头×2 换成仙人掌×2,见「配方网格必须全局唯一」) |
| 黄金骰子 + 星盘 | 史诗(EPIC) | 大侦探 fanny、吸血鬼 papara |
| 钻石骰子(±星盘) | 史诗(EPIC) | 忍者 komachi、占星师 haiqing、骇客 nancy_lu、枪匠 moses |
| 钻石骰子 + 黄金星盘 | 传奇(UNCOMMON) | 调查员 rin、护法 misaki、大当家 fen(该档模板 `RPR/RER/GDG`)、风水师 zhao(`GCG/RER/ZPZ`;2026-09-26)、教主 teru(2026-09-27;**与 zhao 区分材料** ⇒ `GCG/LEL/ZPZ`,红石块×2 换成**荧石**×2、2026-09-23 由荧石粉改荧石)、蛟龙 mamushi(2026-09-27;**与 fen 区分材料** ⇒ `SPS/SES/GDG`,红石块×4 换成**海晶灯**×4、2026-09-23 由海晶碎片改海晶灯) |
| 下界合金骰子 + 黄金星盘 | 传奇(UNCOMMON) | 秘密侦探 bonnie |
| 紫晶骰子 + 黄金星盘 | 史诗(EPIC) | 怪力侦探 sherry(2026-09-25 用户裁决:骰子由**钻石骰子**改**紫晶骰子**、网格 `PBP/AEA/IDI` 不变) |
| 紫晶骰子 + 黄金星盘 ×2 | 稀有(RARE) | 人偶师 hanna(2026-09-25 用户裁决:两个**线**位改**黄金星盘**、骰子由**黄金骰子**改**紫晶骰子** ⇒ `GQG/LEL/TDT`) |
| 紫晶骰子 + 黄金星盘 ×2（奇特档） | 奇特(BIZARRE) | 超天酱 kangel(`GNG/WEW/ADA`:音符盒/白色羊毛×2/红石灯×2)、地雷女 ame(`GKG/WEW/CDC`:黑色羊毛/蜘蛛网×2/墨囊×2)(2026-10-16 新增;⚠️ 上两行 sherry/hanna 的品质列「史诗/稀有」是 2026-09-25 改奇特**之前**的旧快照,未回改,以 `ModItems` 的 `AstralRarities.bizarre()` 为准) |

### 已统一命名的效果/数据（参考）

- 效果注册 id(**2026-11-14 实测（按 `register("<id>")` 的**唯一 id** 计数）：1.21.1 = **75**、1.20.1 = **75**（2026-10-25 实测订正：含本批新增 `dorothy_socialite`（交际花，BENEFICIAL，1200t，**ATTACK_DAMAGE +1 属性修饰符**、与主动窗口解耦）与 2026-10-18 forge 线已移植的 `lingling_surge`，两 P0 线 id 集合一致）；fabric-1.20.1 = **75**、fabric-1.21.1 = **75**；26.1.2 = **76**（多 `railgun_ready`）**（2026-10-18 怪力乱神批新增 `lingling_surge`（能量突击，BENEFICIAL，1200t，无原版属性修饰符、属性由 tick 刷新，图标 = `images/怪力乱神立牌.png` 逐字节复制）**已在两 P0 线（1.21.1 + 1.20.1）落地** ⇒ 两线 id 集合一致）；（2026-10-16 超天酱/地雷女批新增 3 个 + 2026-10-17 拆分出的第 4 个，仅两 P0 线落地：`kangel_fan`（粉丝，HARMFUL，无限时长，**目标标记** = 「是否粉丝」与 −1 减伤的唯一真值，图标 = `images/粉丝.png` 加金色描边的视觉变体，生成器 `tools/gen_kangel_fan_indicator_texture.py`）、`kangel_fan_indicator`（粉丝数，BENEFICIAL，无限时长，**等级 = 粉丝数**、只做佩戴者自己的 HUD 计数镜像、**不参与任何战斗判据**；2026-10-17 从 `kangel_fan` 拆出，拆前同 id 会让超天酱互殴误判 −1、被标记者被自己的镜像清标记；图标 = `images/粉丝.png` 原版·逐字节复制）、`ame_love`（爱，BENEFICIAL，无限时长层数镜像，图标 `images/爱.png`）、`ame_overdose`（感情过量摄入，BENEFICIAL，1200t，移速 +20%，图标 = 地雷女立牌贴图字节复制））（2026-10-10 事件指示器批新增 3 个：red_heat_warning / storm_approaching / problem_delivery，仅两 P0 线已落地；本行此前记「各线各 53 个」为**旧快照**，必须实测订正而不是在旧数字上 +1）(2026-10-03「书页射程」批后**实测复核**:取 `register("<id>")` 的**唯一 id** 计数:1.21.1 = 53、1.20.1 = 53、26.1.2 = 53 —— 各线 id 集合**逐项一致、差集为空**;⚠️ 本行此前的 46 是 2026-09-28 的陈旧快照,已按实测订正,勿再沿用旧数字),完整以 `effect/ModEffects.java` 为准;**两侧注册条数与 id 集合一致,但不是逐行相同** —— 平台包装类型不同:neo 用 `DeferredHolder<MobEffect, MobEffect>`、forge 用 `RegistryObject<MobEffect>`,核对时请按 id 集合而非逐行):`misaki_burst`(爆发)、`papara_bite`(汲取;2026-09-12 由「嘬一口」更名,主动技能名「嘬你一口」不变)、`jasmine_sweep`(清扫)、`magic_tome_count`(魔法秘典计数)、`fen_frenzy`(战斗爽)、`nancy_lu_hack`(远程侵入)、`weak_mark`(虚弱印记)、`weakness_reveal`(弱点识破)、`undercover_investigation`(隐匿调查)、`investigation_bonus`(调查阶段加成)、`concealment`(隐匿;**2026-09-28 新增** —— 秘密侦探立牌「调查阶段」取代原版「隐身」:持有期间生物无法索敌,玩家攻击怪物即解除,解除后骰战追加目标「标记」层数伤害直至调查阶段增益结束;有限时长 1200 tick = 1:00(四阶段统一)、BENEFICIAL、走 `ConcealmentEffect.apply`(**自定义效果 ⇒ 由 `MobEffectEvent.Added` 自动登记 `EffectTimerGuard`,不得再用 `EffectTimerGuard.apply` 包装**);图标 `textures/mob_effect/concealment.png` = 原版 `assets/minecraft/textures/mob_effect/invisibility.png` **逐字节复制**)、`fate_guidance`(命运指引)、`healing`(治愈)、`cutter_ready`/`cutter_blade_ready`(美工刀)、`flashlight_ready`(手电筒-强光;2026-09-27 新增 —— 佩戴筹码 + **处于骰神赐福状态** + 星光/4 ≥ 1(确有额外加伤)时显示的 HUD 指示器,见「美工刀/手电筒效果指示器」)、`revenge_halberd`(复仇之戟)、`blue_curse`(青之诅咒)、`berserk`/`king_power`/`unwavering`(功能效果牌)、`monster_laser`/`monster_brick`/`orbital_strike`/`directional_blast`(法伤牌加成)、`living_page`(活体书页)、`dice_blessing`(骰神赐福)、`marked`(标记)、`pandaman_taunt`(嘲讽)、`charge`(充能)、`moses_broken`(破绽)、`empower`(赋能)、`ren_shield`(鼠鼠护盾)、`ren_counter`(反击;层数附件的可见镜像,图标 `images/反击.png`)、`zhao_blessing`(白泽赐福;32→34 的两个新效果之一,图标**复用风水师立牌贴图**)、`misfortune`(厄运;层数镜像效果,图标 `images/厄运.png`)、`nardis_privilege`(女王特权;绿洲女王立牌主动,有限时长 3600 tick = 3:00,同时是「临时牌是否仍在有效期」的唯一真值;图标**复用立牌贴图**,见 §「绿洲女王立牌(nardis)实现契约」)、`mamushi_dragon`(真龙形态;蛟龙立牌被动,觉醒 ≥ 8 且佩戴时**常驻** `Integer.MAX_VALUE` + 玩家 tick `refresh`、**不登记 `EffectTimerGuard`**(照 teru 降神/zhao 赐福);图标 `textures/mob_effect/mamushi_dragon.png` 从立牌贴图**逐字节复制**)、`dragon_roar_break`(破防(龙之咆哮);专属战斗牌「龙之咆哮」命中时施加,`ARMOR` **-8** 属性修饰器 = **减 4 点防御**(1 防御 = 2 护甲),HARMFUL 1:00、重复命中只刷新不叠层;图标 `textures/mob_effect/dragon_roar_break.png` 从「龙之咆哮」卡牌贴图**逐字节复制**)、`sherry_reasoning`(推理时间;怪力侦探立牌 sherry 的唯一资源,**层数真值在附件、效果只作 HUD 镜像**(层数 = `amplifier + 1`)、BENEFICIAL、常驻 `Integer.MAX_VALUE`、**不登记 `EffectTimerGuard`**(照 teru 狐光/降神);图标 `textures/mob_effect/sherry_reasoning.png` 从**立牌贴图逐字节复制**)、`hanna_doll_craft`(人偶制作;人偶师立牌 hanna 的**层数镜像效果**,真值在附件 —— **0..6,永不为 7**(达 7 时由立牌归零并转挂 `hanna_doll_complete`);层数 = `amplifier + 1`、BENEFICIAL、`Integer.MAX_VALUE`、**不登记 `EffectTimerGuard`**;图标 `textures/mob_effect/hanna_doll_craft.png` = `images/人偶制作.png`)、`hanna_doll_complete`(人偶完成;hanna 的**完成态常驻状态**,由「人偶制作」满 7 层**归零转换**而来,无限时长、卸下立牌时由 `clearSignData` 移除;图标 `textures/mob_effect/hanna_doll_complete.png` = `images/人偶完成.png`)、`hanna_float`(魔女漂浮;hanna 主动,**有限时长 1200 tick = 1:00**,`MOVEMENT_SPEED` +20% 属性修饰器 —— ⚠️ neo 用 `ADD_MULTIPLIED_TOTAL` + ResourceLocation id、forge 用 `MULTIPLY_TOTAL` + **UUIDv5 字符串** id(`uuid5(NAMESPACE_URL, "astral_dice:hanna_float_speed")` = `aef19f28-557c-564f-bb6c-e72d5f6926d9`,生成口径同 `jasmine_sweep_speed`);掉落免疫 / 近战闪避 / 禁用末影珍珠三条语义在 `HannaSignItem` 的事件里;图标 `textures/mob_effect/hanna_float.png` 从**立牌贴图逐字节复制**)、`precision_strike`(精准打击;机械师立牌 megas 的**轨道轰炸层数真值效果** —— 每层使该目标受到的轨道轰炸伤害 **+1**、**永久持续直到目标死亡**(时长 = 原版**真·无限时长** `MobEffectInstance.INFINITE_DURATION` —— 2026-09-28 由 `Integer.MAX_VALUE` 改此值,由原版实体生命周期保证移除;⚠️ 同批裁决:其**每层 +1 的加伤独立于轨道轰炸的单次 80 / 单轮 800 上限**,两条上限**只约束基础部分**、额度也只按基础部分记账,见 `OrbitalBombardmentManager#impact`);层数 = `amplifier + 1` = 该目标被轨道轰炸命中的次数;**作用对象是 `LivingEntity`(怪物)而非 Player**,层数**只增不减** ⇒ 叠层直接 `addEffect` 施加更高 amplifier(同 `MarkManager.apply` 机制、**不需要「先移除再施加」**);HARMFUL;**构造参数口径 `ambient=false, visible=true, showIcon=true`** —— ⚠️ **`visible` 一度误写为 `false`**(2026-09-27 修复):该字段控制**效果粒子**是否对客户端可见(`LivingEntity#DATA_EFFECT_PARTICLES` = `SynchedEntityData` ⇒ 按实体跟踪范围同步,在场玩家都能看到);写 `false` 时效果在世界上**完全不可见** ⇒ 玩家无法判断「有没有上精准打击 / 叠了几层」,观感等同「效果不存在」;⚠️ 另注意:`showIcon` 只对**玩家自己**的 HUD 生效(原版 `Gui#renderEffects` 只遍历 `minecraft.player` 的 `getActiveEffects()`)⇒ 本效果挂怪物身上**永远不会**出现在玩家屏幕上,这是原版语义、不是缺陷;图标 `textures/mob_effect/precision_strike.png` = `images/精准打击.png`))、`rin_page_range`(书页射程;调查员立牌 rin 主动**追加**的状态 —— 持有期间活体书页的目标选择距离 **+50%**,有限时长 1200 tick = 2:00、BENEFICIAL、`false, false, true`(可见图标)、无属性修饰符、无粒子;加成读取点唯一 = `target/SelectorRangeModifiers`(与探天卫星筹码的常驻 +50% **相加**,上限 64 格);图标 `textures/mob_effect/rin_page_range.png` = **`images/调查员立牌.png`(与 `textures/item/rin_sign.png` 同一张)逐字节复制** —— **复用调查员本身图标、不自创**(2026-10-03 用户裁决;同 `zhao_blessing` / `mamushi_dragon` / `sherry_reasoning` 惯例)）。**26.1.2 线曾为例外，2026-09-19 已收口**：`neoforge-26.1.2` 原为旧「待命」等待器实现(自带该线本地 `effect/ReadyEffect`),实测 **33** 个,比两个发布线多 `haiqing_ready` / `bonnie_ready` / `moses_ready`;**2026-09-19「立牌主动前置门控收口」移植到该线后为 32 个、当时 id 集合与两个发布线逐项一致**(⚠️ **2026-09-27 晚些复核:上一句「26.1.2 停在 32 个、尚缺 5 个效果」的记载亦已过时** —— 直接取各线 `effect/ModEffects.java` 的 `register("…")` **id 集合**逐项比对:`1.21.1 = 1.20.1 = 26.1.2 = 44 个（该时点快照;2026-09-28 隐匿批后为 **46**、2026-10-03「书页射程」批后为 **53**）、**差集为空**`(`zhao_blessing`/`misfortune`/`teru_descent`/`teru_huguang`/`nardis_privilege` 全部就位);`NARDIS-GATE-26.1.2` 实机 PASS 亦佐证 `nardis_privilege` 可正常施加(`fx_dur=3600:n_fx_on=1`)。⚠️ 计数一律以**实取 id 集合**为准,不要沿用本条内的任何历史数字)(该移植同时删掉 `BaseSignItem.isSkillWaiting`/`tickSignReadyTimeout` 及其调用点、本地 `effect/ReadyEffect.java`、三个立牌子类的 `READY_TYPE` 与 `addEffect(…,MAX_VALUE)`、`AstralPartyCommand` 的伴生清理,把 `handleUse` 从 `abstract` 改为发布线同款「默认实现 + WARN」,并按实测删除该线多出的 3 个 `effect.astral_dice.*_ready` lang 键与 3 张 `mob_effect/*_ready.png` ⇒ lang 键 **686→683**、`textures/mob_effect/` **35→32**,两侧一致);主线分支 `multi-1.20.1-1.21.1` 的 1.21.1 子项目仍为 **33** 个(该三件套由本合并 KI-M1 只在两个发布线移除,见 KNOWN-ISSUES)。⚠️ 该移植还证明一条硬约束:**`@EventBusSubscriber` 不能留在「零 `@SubscribeEvent` 方法」的类上**(`net.neoforged:bus:8.0.5` 对这种情况直接抛异常)⇒ 删掉某个类里全部订阅器时必须同时去掉注解。
- 2026-11-14 新增效果（五线）：`holy_sword_guard`（圣剑守护，BENEFICIAL，1200t，攻击力 +2 / 受到伤害 -2，石中剑-精良）与 `super_energy`（超强精力，BENEFICIAL，无限时长，amplifier + 1 = 层数，最多 10 层，每层攻击力 +2 / 防御力 +1，完美树枝）。
- 数据组件注册 id(共 12 个,完整以 `component/ModDataComponents.java` 为准):`temporary_card`(**临时牌标记**,绿洲女王立牌 nardis 批新增:Boolean,1.21.1 走 `DataComponentType`、1.20.1 走 `ItemDataKey`;装配进骰子后改由 `AppliedStone.temporary()` 承载并由 `CardInventoryMenu` 双向透传)、`temporary_card_expires`(**临时牌到期刻**,2026-09-24「自毁机制」批新增:long、绝对 `gameTime`,发放写「现在 + 3:00」、由 `TemporaryCardUtil#realignExpiry` 在**发放 / 再次释放 / 登录**三处按效果剩余重写;**刻意不 `.networkSynchronized`** —— 纯服务端判定,客户端不读)、`misaki_sign_stacks`、`card_uses`(战斗牌剩余次数)、`weapon_enhancement`(**骰子**铁砧升星 + 已装配卡牌/费用配置;立牌无此组件)、`owner_uuid`(专属牌绑定)、`jasmine_atk_bonus`/`jasmine_def_bonus`、`padman_atk_bonus`/`padman_def_bonus`/`padman_last_refresh`/`padman_force_six`
- ⚠️ **附件键计数口径（2026-10-08 实测）**：机械计数 `ATTACHMENTS.register(` / `AttachedDataKey.builder(` 现两线各 **108**（2026-10-08 快照；2026-10-15 安全气囊批 +1 后请以实测为准）（1.21.1 与 1.20.1 同数；其中含 `LivingEntity` 等**非玩家作用域**键）。下面那条「玩家级 91 / 93、机械 93 / 95」是 **2026-09-21 飞星批时点**的历史数字，其后各批新增键（含本批卡牌商店的 `shop_promotion_until` / `shop_transfer_cooldown_end`）已使其作废；需要精确的玩家级数字时按「访问器签名是否收 `Player`」重新实测，**不要**机械套用旧数。
- 玩家附件注册 id(共 **92** 个(**2026-10-15 本批 1.21.1 侧 +1**:`airbag_hit_charge_cooldown_end` —— 安全气囊**受击充能**冷却,15 秒,不 `.sync()`、与 `airbag_cooldown_end` 各自独立;forge-1.20.1 线尚未移植 ⇒ 该线仍为 93);1.20.1 为 **93** 个,多 `damage_effect_bonus` 与 `curse_original_amount`(**2026-09-21 飞星批新增 1 键后重新计数:1.21.1 = 86+1 = 87、1.20.1 = 88+1 = 89 —— ⚠️ 本行口径始终是**玩家级**附件;若机械计数 `ATTACHMENTS.register(` 行数会得到 **93 / 95**(差额 9/10 为 `LivingEntity` 等非玩家作用域的键),两者不要混用;新增键 = `mamushi_awakening`(int,**两线均 `.sync()`** 供 tooltip 读 + `.copyOnDeath()`;觉醒层数,**8 层封顶**)、`mamushi_bite_bonus_active`(boolean,不同步,撕咬加成锁存)、`mamushi_forced_cooldown_until`(long,不同步,强制冷却硬闸门,**不受任何减免**)—— 三者同时进 `DeathPreservedBonuses` 第 3 槽位(仅 awakening)与 1.20.1 的 `AstralData#onPlayerClone` 白名单;**1.20.1 的 synced 键 29 → 30**(+`mamushi_awakening`);**2026-09-26 本批新增 7 键后计数:1.21.1 = 78、1.20.1 = 80;2026-09-25 的计数为 71/73(1.21.1 = 67、1.20.1 = 69 + 游戏大师 ren 的 4 键);此前记的 62/64 为「立牌主动技能三态化」之前的数字,当时新增的 5 个锁定态键两版本均有,不属差异项;上批新增的 `sign_active_max_cooldown` 同样两版本均有**),完整以 `component/ModAttachments.java` 为准;1.20.1 的 30 个 synced 键见上方「forge-1.20.1 子项目关键差异速记」):忍者 `komachi_use_count`/`komachi_last_card`/`komachi_damage_bonus`(旧 `komachi_extra_plays` 出牌银行附件已删除)、治愈 `healing_points`/`healing_prev_blessing`/`healing_timer_end`(见「治愈流派规范」)、调查员 `rin_pages`/`rin_gift_signature`/`rin_gift_tick`、骇客 `nancy_lu_passive_type`/`nancy_lu_active_bonus`/`nancy_lu_active_bonus_until`/`nancy_lu_hidden_until`/`nancy_lu_ender_pearl_immune_until`、大当家 `fen_recharge`/`fen_last_blessing_tick`、看板娘 `mimi_returned_card_count`、枪匠 `moses_broken_attack_rewarded`/`moses_dodge_counter_rewarded`、肉弹战车 `pandaman_max_health_bonus`/`pandaman_taunt_source`、魔法秘典 `magic_tome_use_count`/`magic_tome_last_card`、来源 `weak_mark_source`/`undercover_source`、`investigation_stage`(调查阶段)、`player_starlight`(星光)、`sign_active_cooldown_end`(立牌主动冷却,玩家级)、`sign_active_max_cooldown`(立牌主动技能**本次冷却实际使用的最大冷却 tick**,是全部冷却减免方的唯一基准;**仅服务端使用、不 `.sync()`**。**语义已变更(2026-09-25「立牌主动技能三态化」)**:旧写法是"由 4 个「开始冷却」入口与 `sign_active_cooldown_end` **成对写入**";现改为「**锁定开始时先写基准**(供锁定期间各减免方读它并累加进减免池);**真正进入冷却时按 `max(0, 基准 − 减免池)` 抵扣后改写并把冷却起点设在当前时刻**」——即"锁定态下 `cooldown_end` 为 0,基准先写、抵扣后改写",**不再与 `cooldown_end` 成对写入**。三态判定入口 `BaseSignItem.isSignActiveLocked`(**硬上界 `sign_active_lock_end` 未到 且 本立牌门控效果实例仍在**;外部把同一效果刷新得更长**不会**延长锁定,因为硬上界不随刷新重算;`lock_end==0` 的忍者只按锁定标记判定)、结束迁移 `endLockAndStartCooldown`)、`sign_active_cooldown_end`(立牌主动冷却,玩家级)、**锁定态 5 键(均玩家级、均不 `.sync()`)**:`sign_active_lock_sign`(锁定中的立牌注册 id,**全限定**如 `astral_dice:komachi_sign`;`""` = 未锁定)、`sign_active_lock_end`(门控计时器**硬上界**:触发时刻算定的本技能施加的全部计时器到期刻取 max;`0` = 无自身计时器,仅忍者)、`sign_active_reduction_pool`(锁定期间累计的冷却减免池,进入冷却时一次性抵扣并归零)、`sign_active_lock_grace_end`(忍者 1:00 宽限到期刻;`0` = 宽限已失效/不适用)、`sign_active_lock_played`(忍者宽限期内是否出过效果牌;`true` = 宽限保险失效、改为遵循出牌周期)、`sign_ready_type`/`sign_ready_expire`(待命等待器:当前主线在用,见下方「需指定目标的技能」)、`magic_quiver_tracking`/`magic_quiver_first_card`/`magic_quiver_cooldown_end`、`buffer_shield_cooldown_end`、`star_coin_hammer_bonus`、`cursed_sword_bonus`/`cursed_sword_blessing_triggered`、`candy_chip_play_bonus`、`satellite_give_cooldown_end`/`satellite_play_bonus`/`satellite_play_bonus_cooldown_end`、`fight_poison_with_poison_regen_at`、`effect_timer_ends`(计时器守卫)、`defense_card_consumed_blessing`、`warp_engine_portal_cooldown_end`、`ender_die_totem_cooldown_end`、`guide_book_given`(首次加入赠书)、`eight_sided_roll_accum`、`damage_effect_bonus`、`dice_curse_ratio`、`effect_card_cooldown_end`/`effect_card_play_count`/`effect_card_bonus_plays`(出牌轮一次性 +1 标记)、`fate_active_until`、`lulu_last_hurt_tick`、小猪存钱罐 `piggy_bank_use_count`、`flashlight_granted_targets`(手电筒已发放目标;**2026-09-28 起手电筒改「击杀」触发后已无读写方,键保留但闲置、勿再引用**)、`airbag_cooldown_end`(安全气囊冷却)、`airbag_hit_charge_cooldown_end`(安全气囊**受击充能**冷却,15 秒;**2026-10-15 新增,当前仅 1.21.1**)、`electric_glove_aoe`(电击手套法伤扩散武装)、`railgun_cooldown_end`(电磁炮冷却)、`empower_decay_at`(赋能递减计时)、`living_page_cycle_bonus`(活体书页本周期出牌数加成)——以上 6 个为**两版本共有**(此前漏列);`sherry_reasoning_layers`(int,怪力侦探 sherry 的「推理时间」层数真值;**两线均进死亡保留** —— 1.21.1 `.copyOnDeath()`、1.20.1 走 `AstralData#onPlayerClone` 白名单 **+** `DeathPreservedBonuses` **第 4 槽位**;**不 `.sync()`** ⇒ 不进 `SYNCED_KEYS`(客户端 tooltip 的层数计数器读的是**镜像效果实例** `sherry_reasoning` 的 amplifier)、`sherry_reasoning_targets`(String,怪力侦探「**已推理目标**」UUID 逗号串 —— 「每攻击一个**新**目标获得 1 层、**每个目标仅 1 层**」的唯一判据;**卸下立牌即清空**(与层数同寿命)、**刻意不跨死亡**、不 `.sync()`;上限 256、超出**按最旧淘汰**(与手电筒筹码 `flashlight_granted_targets` 的「满则停发」不同,理由见 `SherrySignItem#MAX_TRACKED_TARGETS`))、`hanna_doll_craft_layers`(int,人偶师 hanna 的「人偶制作」层数真值 —— **0..6,永不为 7**(满 7 由立牌归零转挂 `hanna_doll_complete`);**两线均不跨死亡保留**(技能原文未声明 ⇒ 按未声明即不保留的既定口径,故**不**进 1.20.1 白名单、也**不**占 `DeathPreservedBonuses` 槽位)、`hanna_doll_complete`(boolean,hanna「人偶完成」状态真值;同上不跨死亡)、`hanna_fantasy_cooldown_end`(long,hanna「幻想千金」的 1:00 触发冷却;**骰点 6 与路过共享同一冷却** —— 字面「该能力每 1:00 仅触发 1 次」的口径)、`hanna_blessing_cooldown_end`(long,hanna「挚友祝福」的 1:00 触发冷却,**与幻想千金各自独立**)——以上 4 键**两版本均有**、**均不 `.sync()`**、均仅服务端使用、`curse_original_amount`(青之诅咒原始值)为**仅 1.20.1**。**2026-09-26 本批(风水师 zhao)新增 7 键,两版本均有且键名逐字相同**:`zhao_blessing_active`(是否持有白泽赐福的真值)/`zhao_blessing_skip_cycles`(两分支用的跳过计数)/`zhao_prev_blessing`(上一 tick 的骰神赐福真值,下降沿基准)/`zhao_overflow_bonus`(Int,溢出治疗转来的攻击力加分)/`zhao_overflow_remainder`(Float,取整余数累加器)/`huo_card_next_damage_tick`(Long,厄运下一次周期伤害的绝对刻) + 出牌轮 `fu_card_cycle_bonus`(符卡-福本周期出牌数加成;**本批唯一 `.sync()` 的新键** —— 1.21.1 内联 `.sync`、1.20.1 经 `SYNCED_KEYS`,依据是客户端预检 `isBlockedOnClient → isBurstFull → getMaxAllowed` 必须在本轮上限上看到这份额外 +1,否则客户端会误判「已打满」)。**死亡重生保留的键为 `rin_pages`、`komachi_damage_bonus` 与 `guide_book_given` 三个**,由**两层机制**共同保证(2026-09-15 用户裁决,必须遵守):① **克隆复制**——1.21.1 经 `AttachmentType.Builder#copyOnDeath()`、1.20.1 经 `AstralData#onPlayerClone` 的死亡分支复制这三个键(两侧键集合必须一致);② **死亡暂存/重生回写**——`component/DeathPreservedBonuses`(`LivingDeathEvent` 暂存;`PlayerEvent.Clone` 以 `priority=LOWEST` 回写、`PlayerRespawnEvent` 兜底,表项取走即空操作)。**为什么必须两层**:默认 gamerule(`keepInventory=false`)下死亡会把立牌从饰品槽丢出,Curios 的 tick 轮询判定"已离身"→ `onUnequip` → 各立牌 `clearSignData` 把这两个键清零,且**早于**克隆复制——只做①会被抢先抹掉(测试世界是 `keepInventory=true`,永远测不出这个坑);回写 handler **必须保持 LOWEST**,否则会被克隆复制覆盖成 0。其余键与 1.21 附件默认行为一致——死亡不复制;死亡清理(`LivingDeathEvent`,在旧实体上执行)不得清除这些键(尤其**禁止清除 `guide_book_given`**——清了就必然在下次登录补发一本)。**《恋的规则书》的赠书守卫(2026-09-15 用户裁决,必须遵守)**:**仅在玩家第一次进入世界时发放一次,此后任何情况下都不得自动发放**——退出重进、**死亡重生后再次登录**、把书丢弃/放进箱子/销毁后重登,一律不得补发;守卫是附件 `guide_book_given`(发放前只查它,**不查背包**;`GameplayConstants.GIVE_GUIDE_BOOK_ON_FIRST_JOIN` 为**类初始化读一次**的静态开关,改配置须重启生效),因此它**必须在死亡保留集合内**(否则死亡后回默认 `false`,而发放挂在 `PlayerLoggedInEvent` ⇒ 下次登录必再发一本——2026-09-15 实测缺陷,已修)。注意手册物品本身是 `patchouli:guide_book`,`astral_dice:astral_guide` 只是数据组件里的书籍 id。此外**这两个值只在佩戴对应立牌时才作为加成生效**:唯一判定入口是 `SpellDamageRegistry#effectCardDamageBonus`(忍者)与 `#livingPageBonusPages`(调查员),伤害结算与 tooltip 显示都必须走它们,禁止直接读原附件值做加成或显示加成(死亡掉落立牌后累计值保留但不再加成,直至重新装备)。**2026-09-24 本批(磨刀石保命冷却 + 保命优先级显式化)新增 1 键,两版本均有且逐字相同**:`whetstone_guard_cooldown_end`(Long,磨刀石「保留 1 血」的 1:00 触发冷却;**不 `.sync()`** —— 仅服务端 `event/ChipDamageHandler` 判定用),写入点 = `WhetstoneChipItem#modifyIncomingDamage` 里 cap **实际削减了伤害**时(不致命的攻击不耗冷却);保命优先级同时明确为 **安全气囊 > 磨刀石**(气囊接管即 `return`,磨刀石本次完全不参与,连 -2 减伤也不叠加)。 **2026-09-24 本批(onEquip 参数语义修复 + 星光发放闸门)新增 1 键,两版本均有且逐字相同**：`starlight_equip_grant_flags`(Int 位掩码,「装备时获得 N 层星光」的**装备会话发放闸门**；**不 `.sync()`**、不进 1.20.1 `SYNCED_KEYS` —— 仅服务端判定)。位含义 = `StarLightManager.GRANT_BIT_{ATM,STAR_COIN_HAMMER,BANK_CARD_UNLIMITED,FEN_SIGN}`(2026-09-25 又加 `BANK_CARD_LOW = 16` / `BANK_CARD_HIGH = 32`,银行卡-余额少/多;`FEN_SIGN` 位是大当家立牌的「1 分钟计时重置」、**非星光发放**),置位/清位入口 `StarLightManager#claimEquipGrant`/`#releaseEquipGrant`,清位点 = 各筹码 `onChipUnequip`(星币锤复用既有那个)与大当家立牌 `clearSignData`。 **2026-09-25 本批(「卸除即扣除」)再新增 1 键,两版本均有且逐字相同**：`starlight_equip_grant_amounts`(Int,**发放账本**,每位 4 bit 打包存「本次装备**实际**获得的星光量」;槽位序 = `GRANT_BIT_*` 的位号 bit0→最低 4 bit;**不 `.sync()`**、不进 1.20.1 `SYNCED_KEYS` —— 仅服务端判定)。读写入口 `StarLightManager#grantedStarlight`(读)/ `starLightEquipGrantAmounts` 附件(经由 `ModAttachments#getStarlightEquipGrantAmounts`),写入点 = `StarLightManager#grantStarlightOnEquip`,归零+扣回点 = `StarLightManager#revokeStarlightOnUnequip`(P0 两线自 2026-10-24 起星光发放写入只剩这一处,P1 两线仍由 `#grantStarlightFloorOnEquip` 写入;兑换成功后的补充走 `#replenishOnExchange` 的普通 `add`,**不写**本账本)。 **2026-09-26 本批(机械师立牌 megas)新增 1 键,各线均有且键名逐字相同**：`megas_resupply_next_tick`(Long,被动「物资补充」的下一次发放基准刻 —— 绝对 `gameTime`;**不 `.sync()`**、不进 1.20.1 `SYNCED_KEYS` —— 仅服务端判定;手牌 <6 张时每 1:00 发放 1 张随机卡牌,手牌 ≥6 张时只推进基准不发放;卸下立牌时由 `clearSignData` 归零)。
- 游戏大师立牌 ren 的 4 个玩家级附件(**均为非同步**,仅服务端使用;2026-09-25):`ren_shield_last_seen_tick`(最后一次「持有鼠鼠护盾」的世界时刻 —— 被动「鼠鼠救我」的 5 分钟计时基准;跨重登由 level.dat 的 Time 继续累加)、`ren_shield_baseline_absorption`(授予护盾时已有的吸收值基线:护盾只在此基础上 +10、清空时只回收这 10 ⇒ 不吞掉金苹果/不死图腾等外部来源)、`ren_shield_own_resistance`(那份抗性提升是否由护盾施加;清空时只移除自己那份,玩家药水/更高等级一律保留)、`ren_counter_charges`(一次性反击层,0/1)
- **游戏大师立牌 ren「鼠鼠护盾」口径(2026-09-25 用户裁决,必须遵守)**:①护盾 = **5 黄心(10 点吸收)** + 抗性提升 + **1 层一次性反击**;HUD 图标口径 = **护盾与反击显示图标、我们施加的那份抗性提升隐藏图标**(`showIcon=false`;`ren_counter` 只是层数附件的**可见镜像**,层数 0 就立即摘掉,层数附件 `ren_counter_charges` 才是真值)。②被动「鼠鼠救我」**只作用于佩戴者本人**(作用对象由佩戴判定决定,文案不再写「仅佩戴者本人」):佩戴 ren 且超过 **5:00**(`PASSIVE_INTERVAL_TICKS` = 6000)没有护盾时,自动获得 **1 张随机卡牌 + 鼠鼠护盾**(2026-09-25 用户裁决追加卡牌,与主动同口径;发奖入口 `RenSignItem#onPassiveTriggered`);计时基准 = 玩家级附件 `ren_shield_last_seen_tick` + `level.getGameTime()`(首次观察(值 ≤ 0)只把基准置为当前刻,故装备后满 5 分钟才首次补盾;卸下立牌**不**清已有护盾)。③黄心被打空 ⇒ 最多 1 tick 内清空(每 tick 轮询 `getAbsorptionAmount() <= max(0, 基线)`,覆盖 `/effect clear`/牛奶/死亡/他模组直改等**不派发伤害事件**的路径),清空内容 = 护盾效果 + 我们那份抗性 + 反击层(及其图标) + 基线,并按基线回收我们那份黄心。④反击 = 带盾被**非自身**生物攻击时消耗 1 层并复用既有 `injectCounterDamage` 注入一次反击伤害(**不新增反击流派/层数体系**,递归由 `isInCounterChain()` 结构性截断);NEO 用 `LivingDamageEvent.Pre`、FORGE 用 `LivingDamageEvent`,两线都保证「被黄心完全吃掉的一击同样触发」。⑤主动「熊孩子特权」= **目标选择器**选任意玩家或**自身**(`allowSelf=true`;自选放行做在消费方 `SelectorTargets` 4 参重载,不动前置库);**确认前不进冷却**,冷却与 `CurrentCoreChipItem.onActiveSkillUsed` 写在动作自己的 `apply` 里。⚠️ **选择器里的技能名显示「鼠鼠护盾」,而 tooltip/手册里的主动名仍是「熊孩子特权」**(`msg.astral_dice.target_select.skill.ren_privilege` 与 `tooltip.astral_dice.sign.ren_active` 两条键有意不同名)。⑥护盾外观 = **完整球体**(球心 = 脚底 + 身高 × 0.5、半径 1.2 ⇒ 完全包住 0.6×1.8 的玩家)、深青蓝、**加色混合**外层辉光壳、球面 UV 滚动 `textures/special/ren_shield.png`(六边能量单元,生成器 `tools/gen_ren_shield_texture.py`,可平铺)⇒ 动态纹理 + 沿极角上行的能量带;渲染条件源是**同步的 mob effect**(1.20.1 的附件同步只发给本人,不能用作条件源),第一人称**跳过自己**那一个(相机在球内会糊满整屏)。⑦用例:`REN-SHIELD-*`(真实等待 5 分钟的端到端被动 + 反击 + 清空 + 主动)、`REN-SHIELD-VISUAL-*`(第三人称截图取证,探针 `renprep`/`rengrant`/`renvoid`/`renread`;`renState` 读数含 `counterfx` 反击图标位)。⑧**护盾存续期间红心一滴不掉(2026-09-24 用户裁决)**:只要还有黄心,`item/RenShieldManager#onRenShieldAbsorb` 就把这一击的**最终伤害钳到 `remainingShieldAbsorption()`(= 总吸收 − 基线)以内** ⇒ 原版吸收必然整份吃掉,**超出的部分被丢弃、而不是漏到红心**(⚠️ 原版吸收只吃「能吃的部分」:5 黄心挡不住一发 200 伤害里的 190)。⚠️ **锚点按线不同(事件时序决定)**:1.21.1 / 26.1.2 = `LivingDamageEvent.Pre`(护甲后、吸收前),**1.20.1 = `LivingHurtEvent`**(护甲前、吸收前 —— 该线 `LivingDamageEvent` 派发在吸收**之后**,不可用);两线都挂 `LOWEST`(必须排在所有「改最终伤害」的处理器之后,否则后置加成会把伤害重新抬到黄心之上 ⇒ 又漏血)。⇒ 1.21.1 精确消耗掉「剩余黄心」,**1.20.1 因钳制值还要过一遍护甲而消耗得更少**(更保守,绝不漏血)。配套:`event/ChipDamageHandler` 增「`remainingShieldAbsorption() > 0` 即早退」守卫 ⇒ 气囊/磨刀石/侦探减伤不在这类被完全吃掉的一击上白扣充能,且与同为 `LOWEST` 的 `ChipDamageHandler` 注册顺序无关(它已加守卫)。⚠️ 与**同为 `LOWEST` 的 `PaparaSignItem`(汲取回血)**仍有顺序依赖:本处理器先跑 ⇒ 回血按**钳制后**的值算(更贴近「实际掉的血」)。⚠️ **边界**:钳制不看伤害类型 ⇒ 连 `/kill`(`generic_kill`)/他模组真伤这类「无视无敌」的伤害,在护盾存续时也只吃掉黄心、不秒杀(与安全气囊的口径一致,见 2026-09-15 用户裁决);虚空(`out_of_world`)因每 tick 生效,黄心会在 1–2 tick 内自然耗尽 ⇒ 无需为它单开例外。
- 纹理:`textures/mob_effect/` 下与效果注册 id 同名(全量见目录,含 `misaki_burst.png`、`jasmine_sweep.png`、`papara_bite.png`、`nancy_lu_hack.png`、`fen_frenzy.png` 等)
- **效果/立牌/筹码图标取材规则(2026-09-13,必须遵守)**:效果纹理优先使用**该效果自带的专用图标**(如 `blue_curse` = `images/青之诅咒.png`);**没有专用图标时**才改用其载体物品的图标(立牌→`textures/item/<id>_sign.png`,筹码→`textures/item/<id>_chip.png`,效果牌→`textures/item/effect_card_<id>.png`)。新增效果时必须按此顺序取图,不得用占位图(感叹号/灰十字/黄菱形)。
- **本模组状态效果的施加必须用六参构造 `(…, ambient, visible, showIcon)`,且 `showIcon=true`(2026-09-16 修复,必须遵守)**:`MobEffectInstance` 的**五参构造** `(效果, 时长, 等级, ambient, visible)` 在字节码层面等价于 `showIcon = visible`(两版本合并 jar 的 `javap -c` 均为 `iload 5; iload 5` → 六参 `(…ZZZ)V`),因此「只想关掉药水粒子」而传 `visible=false` 会**连 HUD 图标一起隐藏**;而客户端 `Gui` 的 HUD 效果栏渲染**以 `showIcon()` 为门控**(1.20.1 `Gui` 约 149 行 / 1.21.1 `Gui` 152 行),物品栏的效果面板**不读 `showIcon`** ⇒ 症状是「物品栏能看到该效果、HUD 上看不到」（骰神赐福曾如此:只在物品栏可见、玩家无法判断赐福剩余时间）。口径:**关粒子、留图标** = `(…, false, false, true)`(充能/赋能/弱点识破/治愈/调查阶段/骰神赐福均如此);确需连图标一起隐藏(如标记伴随的 `GLOWING`、暗影突袭的 `DARKNESS`)才传 `false`。改任何 `new MobEffectInstance(` 后必须用 `javap -c` 核对发货 jar 里该调用前的 `iconst_*` 序列。
- 立牌主动技能冷却为**玩家级**(`sign_active_cooldown_end`,默认 180 秒),不随立牌装卸重置;**本次冷却实际使用的基准记录在 `sign_active_max_cooldown`**(枪匠 120 秒、诡异骰子减半、充能上限(160 秒)都在**起冷却时**写定),全部减免方一律读它作基准。**三态化后(2026-09-25)语义变更**:主动仍处于**锁定(生效中)**态时 `sign_active_cooldown_end` **保持为 0**(锁定期内按键无效,提示「主动技能生效中!」);基准在**锁定开始时**就写进 `sign_active_max_cooldown`,锁定期间各减免方只把减免**累加进 `sign_active_reduction_pool`**,锁定结束(门控计时器跑完,或忍者宽限/出牌轮完全重置)时由 `endLockAndStartCooldown` 一次性抵扣:`effective = max(0, 基准 − 减免池)` ⇒ 写 `cooldown_end = now + effective` 并把 `max_cooldown` 改写为 `effective`,随后清空全部锁定键。判定入口 `BaseSignItem.isSignActiveLocked`(硬上界 + 门控效果仍在;外部刷新更长**不延长**;`lock_end==0` 的忍者只按锁定标记)
- **立牌主动技能不再掷骰**:主动效果为直接效果或"随机获得以下任一效果"(代码内 ThreadLocalRandom 直接随机选,不再有 1d10 掷骰/骰点显示)。`roll_result`/`roll_cooldown` 数据组件已删除。
- **饰品卸下(`onUnequip`)的参数语义与已知缺口(2026-09-15)**:Curios 三参签名 `onUnequip(slotContext, newStack, stack)` —— **第 3 参 `stack` 才是被卸下的那件饰品**,第 2 参 `newStack` 是调用方传入的"将要占槽"的栈。本仓判据 `CurioSlotUtil.isIntentionalUnequip`:**第 3 参为空 ⇒ 不清理**(无可清理对象,同时杜绝把组件写进 `ItemStack.EMPTY` 全局单例);第 2 参为空、或与被卸下者**不是同一物品** ⇒ 真实移除 ⇒ 清理;**同物品但组件变化 ⇒ 视为 Curios 自身重载、不清理**。**为什么必须有这一支**:本模组自己在 `curioTick` 里往**装备中的栈**写组件(护法剑气/扫地机移动累计/上班族攻防),Curios 的 tick 轮询会把这类写入判为"变化"而触发一次 onUnequip + onEquip,无条件清理会让这些累计值被自己的写入反复清零。**已知缺口(2026-09-15 逐条核对字节码后如实记录;**仍未修复;用户已裁定「接受现状、只写文档、不引入 mixin」,理由见本段末尾**)**:Curios 的 tick 轮询调用的是 `prevCurio.onUnequip(ctx, 槽位**当前**内容)`,桥接 `ItemizedCurioCapability#onUnequip` 再以「第 2 参 = 调用方传入的那个栈、第 3 参 = `getStack()` = `getPreviousStackInSlot` 留下的 **copy 快照**」进入本模组 ⇒ **GUI 卸下**时第 2 参已是 `EMPTY`(物品已离开槽位)、第 3 参是副本,故护法剑气 / 扫地机 / 上班族的**物品组件**归零写进副本会丢失(玩家侧清理如护甲修饰器/移动累计表仍照常执行;**死亡路径已覆盖** —— `PlayerLifecycleHandler` 在 LOWEST 按 `findFirstCurio` 直接清装备中的栈)。**「让 tick 路径操作槽内真实栈」经证实不可行**:该回调触发时槽位已空(没有真实栈可操作),而被卸下的那件在容器点击中已被 `ItemStack#split/copyWithCount` **复制**后放进背包,回调内既不能按引用也不能按槽位取到它 ⇒ 只能改用「卸下前清理(`ICurio#canUnequip`/`DynamicStackHandler#extractItem` 在提取**之前**回调,但该回调在 `simulate=true` 的提取尝试中也会触发)」「装备时清理(`onEquip` 的 tick 路径第 3 参才是真实现槽内栈,可达但只保证"不再继承旧累计")」「背包按值反查(启发式)」三者之一。**用户最终裁定(2026-09-15):接受现状,只写文档,不引入 mixin。**裁定依据(均为字节码级取证,全文见本地文档 `docs/batch3/D-B1-optionA-proof.md` 与 `docs/batch3/D-B1-BC-inject-proof.md`):① **「卸下前清理」已证不安全且不可用** —— `DynamicStackHandler#extractItem` 的 `simulate` 形参直到方法末尾才被消费(N 偏移 177 / F 174),`CurioCanUnequipEvent`/`ICurio#canUnequip` 在其**之前无条件触发**,而 `SlotContext`(identifier/entity/index/cosmetic/visible)与事件载荷(slotContext+stack+result)**都不含** simulate;Curios **自身**即把 `simulate=true` 当查询(`SlotItemHandler#mayPickup` N L65-66 / F L102-104 → `extractItem(i,1,true)`,且 `CurioSlot` 未覆写 `mayPickup`,原版 `doClick` 在 QUICK_MOVE/PICKUP/SWAP/PICKUP_ALL **六处**调用它)⇒ **点一下饰品格即会误清累计**。② 其余可行组合均需 **2~3 处 mixin 深入 Curios 与原版容器内部**(B = `DynamicStackHandler#extractItem` 的 super 调用**之前**,N 偏移 178 / F 175,此处槽内仍是 `NonNullList.get` 取出的真实栈;C = `CurioSlot#set` HEAD,F 显示名 `m_5852_`,偏移 0-4 的 `getItem()` 全程无 `copy()`;D = `ItemStackHandler#setStackInSlot` HEAD + `instanceof DynamicStackHandler` 守卫;E = `AbstractContainerMenu#moveItemStackTo` HEAD 补 shift 快捷移动),且即便全上仍有 `CPacketDestroy` 因 `isIntentionalUnequip` 判「同物品」而跳过(该缺口已记于 `item/CurioSlotUtil.java:120-121`)。BREAK(耐久耗尽)无需覆盖。③ **缺口实际影响很小**:后果仅为「经 GUI 摘下立牌后,护法剑气 / 扫地机累计 / 上班族攻防的旧值仍留在物品上,重新戴上会继承」,不影响对局正确性 ⇒ **不值得以 3 处 mixin 换取**。**禁止**再以「让 tick 路径操作槽内真实栈」或「卸下前清理」为方向实施。
- **需指定目标的技能按分支有两套实现**:`multi-1.20.1-1.21.1`(当前主线)为**"待命"等待器**——占星师/秘密侦探/枪匠按下主动后进入 30 秒等待期(`GameplayConstants.SKILL_WAIT_SECONDS`,附件 `sign_ready_type`/`sign_ready_expire` + 提示效果 `haiqing_ready`/`bonnie_ready`/`moses_ready`),等待期内攻击目标即释放对应效果;**2.0.0 开发线(`multi-dev-next` / `wt/2.0.0-vnext`)**改为目标选择器会话(`TargetSelectionManager`,见「目标选择器规范」),该开发线已废弃等待器。**待命超时归零改由玩家级 tick 负责(2026-09-15)**:`BaseSignItem.tickSignReadyTimeout` 挂在 `event/PlayerTickEvents`,与立牌是否仍在饰品槽**无关**(原先写在各立牌自己的 `onCurioTick` 里,死亡掉落等不回调 `onUnequip` 的路径会让残留计时器永远成立);主动技能冷却的门槛**只看 `sign_ready_type`**——**残留计时器不再导致主动技能永不冷却**(`isSkillWaiting` 语义不变,仍要求"待命且未过期")。
- **立牌联动规则**:大侦探(fanny)与秘密侦探(bonnie)之间**无主动技能联动**(fanny 不再因附近有 bonnie 而能抽取"调查阶段"事件);但 fanny/bonnie 触发事件时均会触发调查员(rin)立牌被动(`AstralEventSystem.applyRinSignPassive`,佩戴 rin 的玩家获活体书页)。"调查阶段"事件仅由 bonnie 击杀"隐匿调查"目标触发。
- **友方/队伍发放规则**:所有“向友方/队友发放奖励或加成”的判定统一为——触发者已加入队伍时只影响同队/队友(EventTargetCollector 收集 MC/FTB/OPAC);**未加入任何队伍时,目标改为全服在线玩家**(核心在 `EventTargetCollector.collectTeamPlayers`,调查员 rin/真相揭露等均经此统一判定)。⚠️ **例外:银行卡-用不完 / 大碗炖肉**自 2026-10-15 起改走 `PartyRelations.hasTeam` 判别,**不再**使用该「全服在线玩家」兜底(该兜底在 FTB/OPAC 反射失效时会把友方效果放大到全服):银行卡-用不完无队伍一侧改为**自身 32 格内**、大碗炖肉无队伍一侧为**自身 16 格内所有玩家**。
- **调查员给牌去重**:`applyRinSignPassive(triggerer, eventId)` 按"触发者 UUID + 事件 ID"签名去重——同一事件在 2 tick 窗口内被重复分发(如多立牌槽导致 onKill 多次调用)时每个 rin 玩家只获得一张活体书页。触发入口必须携带独立事件 ID:调查阶段=`"investigation"`、大侦探主动=`"fanny_active"`、通用事件=`type.id().getPath()`;去重附件 `rin_gift_signature`/`rin_gift_tick`。

### 风水师立牌(zhao)与符卡-福/符卡-祸实现契约(2026-09-26)— 必须遵守

> 本批在**两条发布线**落地(`neoforge-1.21.1` + `forge-1.20.1`);`neoforge-26.1.2` 本批**未改动**,迁移项见「模组内容更新规则 — 26.1.2 迁移清单与批次记录」段首的迁移清单。独立验证结论 = `scripts/test/TESTING-SPEC.md` 附录 A 续 25(t4:无 blocker / 无 high)。

1. **id 与注册点(冻结值,不得改名)**:物品 `zhao_sign`(风水师立牌,传奇 = 物品层 `ASTRAL_DICE_LEGENDARY`)/`fu_card`(符卡-福，**稀有** = `ASTRAL_DICE_RARE`)/`huo_card`(符卡-祸，**稀有** = `ASTRAL_DICE_RARE`)在 `item/ModItems` 注册 + `init/ModCreativeTabs` 入创造栏 + `datagen/ModItemModelProvider`、`datagen/ModRecipeProvider`(配方 = 钻石骰子 + 黄金星盘档,shape 里立牌骰子固定中下)+ 标签四处(`data/astral_dice/tags/{item|items}/signs.json` 立牌汇总、`data/curios/tags/{item|items}/stand.json` 饰品栏、**`effect_cards.json`** 与 **`is_exclusive.json`** 两张符卡);效果 `zhao_blessing`(白泽赐福,`effect/ZhaoBlessingEffect`)/`misfortune`(厄运,`effect/MisfortuneEffect`)在 `effect/ModEffects` 注册(两线效果注册 **32 → 34**);玩家附件 7 键(两线同名同型,见「玩家附件注册 id」条目);手册 `assets/astral_dice/patchouli_books/astral_guide/en_us/entries/{signs/zhao_sign,cards_effect/{fu_card,huo_card}}.json`(中英文案键 `astral_dice.guide.entry.*`);tooltip 冻结键 = `tooltip.astral_dice.sign.{zhao_active,zhao_passive,zhao_cards}`、`tooltip.astral_dice.sign.fen_xinyi`(大当家侧)、`tooltip.astral_dice.{fu_card,huo_card,huo_card_curse}`(**无 `.card.` 段**;⚠️ `huo_card_no_drop` 已随 2026-09-20「禁止丢弃」移除而**不再是冻结键**)。图标:`textures/item/{zhao_sign,fu_card,huo_card}.png` + `textures/mob_effect/{zhao_blessing,misfortune}.png`,均取自仓库根 `images/` 同名文件;**白泽赐福复用风水师立牌贴图**(无专用图)。
2. **主动「白泽赐福」= 目标选择器技能,动作 id `zhao_blessing`**:`TargetSelectionAction` + `SelfTargetable`,`TargetType.PLAYER` + `allowSelf=true`(可选**任意玩家或自身**);门控只覆写 `selectorActionId()`(按下主动只开会话并给「请选择目标」提示),**确认前不进冷却**;冷却(统一入口 `signCooldownTicks`,含诡异骰子 -50% 与充能封顶)与 `CurrentCoreChipItem.onActiveSkillUsed` 写在动作自己的 `apply` 内。本技能**不施加自己的计时器** ⇒ 不覆写 `startActiveLockOnUse`(默认 false)、**不起锁定态**,确认后立即起冷却。
3. **白泽赐福的移除时机(2026-09-27 改版:固定 2:00 + 首次合格近战攻击启动计时;判定点唯一 = 效果实例时长 + 玩家级 tick)**:

   状态模型 = **两态时长**(`ZhaoBlessingEffect`,各线同一口径):`apply` 施加时用 `PENDING_DURATION_TICKS = -1` ⇒ `MobEffectInstance#isInfiniteDuration() == true`,效果**立即生效但倒计时不走**;`startTimer` 把时长改写成 `DURATION_TICKS = 2400`(2:00)⇒ 倒计时开始走,`tickDownDuration` 每 tick −1,归零即到期。

   | 阶段 | 效果时长 | 计时器附件 |
   |---|---|---|
   | 施加瞬间(`ZhaoSignItem#applyBlessing`) | `-1`(视同无限,只生效不计时) | `zhao_blessing_timer_started = false` |
   | 首次合格近战攻击(`onBlessingTimerAttack`) | `2400`(2:00 倒计时开始) | `true` |
   | 到期/移除 | 效果消失 | 复位 `false` |

   **启动计时器的唯一入口** = `DiceCombatEvents` 在 `isMeleeWeaponAttack(player)` 闸门之后、`isBlessingTarget(target, player)` 为真时调 `ZhaoSignItem#onBlessingTimerAttack(player)`(各线同一挂点;1.21.1 L190 之后 / forge L196 之后 / 26.1.2 L236 之后)。判据 = ① 是**近战武器攻击**(`DiceCombatEvents#isMeleeWeaponAttack`,**黑名单**口径,2026-10-03 回退)**、② 目标通过 `isBlessingTarget`(敌对 ∪ 中立(宠物除外) ∪ 非队友玩家 ∪ Boss)、③ 该玩家身上有白泽赐福、④ `timer_started` 仍为 `false`(**只启动一次,后续命中不重置**)。

   边界(全部必须保持):① **计时器不再绑定骰神赐福** ⇒ `tickBlessing` 已删除全部 `zhao_prev_blessing` / `zhao_blessing_skip_cycles` 下降沿逻辑,改为读效果实例时长做收尾自检;`DiceCombatEvents#onDiceBlessingExpired` 的既有语义属**骰神赐福自身**(两线各 9 处),不得改动或误删。② 效果被外力移除(如 `/effect clear`)⇒ `tickBlessing` 自检复位真值并回收溢出;`MobEffectEvent.Remove`(经本模组统一移除通道)即时回收,**与自检互为双保险、两者都幂等**。⚠️ **不得**订阅 `MobEffectEvent.Expired` 做收尾(外力移除/死亡/重连清场时不触发,各线派发时机不一致)。③ `refresh(player, timerStarted)` **不刷新已存在的效果**(`if (player.hasEffect(...)) return;`)⇒ 倒计时不会因 tick 刷新而回满;`timerStarted` 只作时长选择依据。④ **死亡清场**(`PlayerLifecycleHandler` 死亡段,与骰神赐福同段)与**重登复位**(重登清骰神赐福同一段):两者都移除效果 + 复位 `active`/`timerStarted` + 溢出归零;**差别** = 重登**保留**厄运(真值 = 持有张数,由玩家级 tick 重新镜像),死亡额外清厄运与 `huo_card_next_damage_tick`。⑤ 新增附件 `zhao_blessing_timer_started`(Boolean,各线同名同义:**1.21.1/26.1.2 = `AttachmentType` 走 `player.getData(X.get())`,1.20.1 = `AttachedDataKey` 走 `X.get(player)`**;不 `.sync()`)。
4. **溢出治疗 → 攻击力**:`LivingHealEvent` @`LOWEST`(两线各自的事件类,语义同一)⇒ 溢出 = 请求治疗量 − `min(请求量, 最大生命 − 当前生命)`;`isCanceled` 直接返回;**双前置** = 附件真值 `zhao_blessing_active` **且** 效果实例存在于身上;溢出 ≤ 0(含刚好回满)**不写入**。整数化:`addZhaoOverflowBonus` 把整数部分进 `zhao_overflow_bonus`、小数尾数写回 `zhao_overflow_remainder`(**不静默丢数**,余数可与后续溢出凑成新整数点);消费点 = `combat/DiceCombatModifiers` 的攻击力加算项;回收动作**唯一**(`clearZhaoOverflowBonus`),在「状态机收尾 / tick 自检 / `MobEffectEvent.Remove` / 死亡与重登」四条路径上幂等调用。**已登记边界**:直接 `setHealth(...)` 绕过 `heal()` 的路径不产生溢出(本仓加血入口一律走 `heal()`)。
5. **厄运层数镜像规则**:层数(`amplifier + 1`)**恒等于**当前持有的符卡-祸张数,计数源**只取主物品栏** `player.getInventory().items`(与 `SmartWatchChipItem#countCards` 同口径 ⇒ **放进普通容器后不再计入**厄运与周期伤害);镜像由 `HuoCardItem#tick` **每 20 tick** 做一次,层数未变不写(避免无谓同步);**降层必须「先移除再施加」**(原版 `MobEffectInstance#update` 只接受更高 amplifier,否则可见层数永不下降);张数归 0 ⇒ **移除效果且把 `huo_card_next_damage_tick` 一并归 0**(下一次持有重新起算)。
6. **周期伤害(计时器与结算分离)**:间隔 `CURSE_PERIOD_TICKS = 2400`(2:00);计时器只在「张数 0 → &gt;0」时起算一次,**之后只由结算推进** —— 张数在 &gt;0 区间内任意增减(1↔5)**都不改写计时器**;伤害 = **结算时刻**的张数、真伤、无来源实体(击杀归属仅记玩家自身施加的真实伤害口径不适用 ⇒ 不重走命中判定);追赶上限 = 离线/卡顿导致到期刻已过很久时**只补结算一次**并把计时器重定到 `now + 2:00`。**禁止丢弃已移除(2026-09-20 用户指令,整套清空)**:原三通道 —— `onDroppedByPlayer` 返回 false 拒绝、`canFitInsideContainerItems`(1.21.1 两个重载 / 1.20.1 一个)返回 false 拒绝收纳、`ItemTossEvent` 兜底取消并**退还** —— 连同两个 lang 键、手册半句、`ModTooltipHandler` 的两处 tooltip 行与全部注释**一律删除**;本牌现可自由丢弃与收纳,持有代价只余上面的厄运层数与 2:00 周期伤害(放进容器即不计入)。**重建用例时不写「丢弃被拒」类断言。**
7. **被动「福祸相倚」**:挂点 = `combat/DiceCombatEvents` 在攻击方骰点**定稿之后**(含上班族立牌的强制 6 等修正之后)调 `ZhaoSignItem#onDiceRollResult`;1 ⇒ 1 张符卡-祸、6 ⇒ 1 张符卡-福;**一次结算一次判定**由 `tryClaimDiceJudgment`(纯静态槽位,不写附件、不持久化;同一玩家同一 tick 的第二次判定视为同一次结算)**必须**先经它再发牌,否则同一挥击命中 N 个目标会发 N 张牌(1.20.1 侧此前缺该守卫,已按 1.21.1 同形补齐)。
8. **专属绑定策略**:数据层 `ModDataComponents.OWNER_UUID` + `item/card/ExclusiveCardUtil`;`FuCardItem#give`/`HuoCardItem#give` **发放即绑定获得者**,`bindIfAbsent` 只在首次使用时兜底;拒绝非获得者**双处**:客户端预检与**服务端权威**都由基类按 `ExclusiveCardUtil#canUse` 拒绝,且**手持即选择**路径连选择会话都不开(`tickHeldSelector` 不 started);专属注册 = `RandomCardHandler.registerExclusiveCard`(随机卡牌池强制排除)+ `data/astral_dice/tags/{item|items}/is_exclusive.json`(**当前 4 项** = `effect_card_living_page` / `effect_card_fate_guidance` / `fu_card` / `huo_card`);**专属效果牌一律不进赏金池**(见「Bountiful 联动」小节)。**获取途径只剩创造栏与对应立牌发放**(骰点 1/6 的被动、主动白泽赐福、大当家心意相连),配方与战利品表均无。
9. **被动「完美帮手」= 复用既有附件计数,不新建效果**:对**装备大当家立牌**(`FenSignItem.isEquipped`)的玩家成功施加白泽赐福时调 `FenSignItem.addRecharge(receiver, 1)`(唯一写入入口,封顶 `MAX_RECHARGE = 5`),与「使用治疗类效果牌 +1 层」共用同一附件 `fen_recharge` ⇒ **不得**新增养精蓄锐效果类、图标或第二套层数。
10. **「心意相连」(大当家侧调用)**:触发点 = `FenSignItem` 主动技能**真正成功之后**调 `ZhaoSignItem#onAllyActiveSkill`;**必须先判 `EventTargetCollector.hasAnyTeam`**(这一步不能省 —— 否则库的「未组队 ⇒ 全服在线玩家」既有回退会把它放大成全服发牌),再取 `EventTargetCollector.collectTeamPlayers` ∩ `isEquipped`,`ally == fenOwner` 一律排除;**未组队时不生效**(返回 0)。只读读数辅助 `linkedReceiverIds`/`teamGateOpen` 与发放同一套闸门(只读、不写状态)。
11. **目标选择器的可选目标集合(冻结)**:

    | 动作 id | `TargetType` | `allowSelf` | 玩家可见口径 |
    |---|---|---|---|
| `zhao_blessing` | `PLAYER` | true | 16 格内的**任意玩家(不限队伍)或自身** |
| `fu_card` | `PLAYER` | true | 同上(符卡-福;**手持即选择**,无倒计时) |
| `huo_card` | `ENEMY_OR_RIVAL` | false | 敌对生物 ∪ 中立生物(宠物除外) ∪ 可驯服但未驯服且会被激怒的动物(羊驼/行商羊驼) ∪ **非同队玩家**;**队友玩家 / 被动生物 / 自己不可选** |

12. **两线平台差异与已登记的未对齐项**(差异必须逐条登记,不得用「能跑就行」代替):① 附件形态 —— 1.21.1 `AttachmentType`(`fu_card_cycle_bonus` 内联 `.sync`)↔ 1.20.1 `AttachedDataKey` + `SYNCED_KEYS`(**29 条**),键名/类型/12 个访问器签名逐字相同;跨线集合差仪器 `temp/t75/parity-zhao（已删除）` 基线 `PARITY_FAIL=0`。② 符号差异 = 冻结键名同形 + 各类同形(`tryClaimDiceJudgment`/下降沿/幂等回收),1.20.1 额外用 `MobEffectEvent.Expired` 处**不**新增(两线各 9 处既有语义未改)。③ **未对齐项(t4 findings,已登记待裁决,本批未改代码)**:VER-01 英文卡名两线分歧(1.20.1 = `Fortune / Misfortune Talisman Card`,1.21.1 冻结值 = `Blessing / Misfortune Talisman`;19 个 en 键值、zh 1 处);VER-02 **已失效（2026-09-20 随「禁止丢弃」移除）**：两线 `guide.entry.huo_card.2` 现均只写「存入容器后不再计入厄运与周期伤害」；VER-03 `FuCardItem.countFu` 口径分歧(1.21.1 仅主物品栏 ↔ 1.20.1 主物品栏 + 副手,而立牌 tooltip 两栏同屏显示);VER-04 **已失效（2026-09-20）**：被拒丢弃的 actionbar 反馈路径与 `onDroppedByPlayer`/`ItemTossEvent` 一并删除,该差异不存在了。④ 用例资产:1.21.1 三条(`ZHAO-SIGN-1.21.1` / `ZHAO-BLESSING-1.21.1` / `HUO-CURSE-1.21.1`)、1.20.1 一条合并(`ZHAO-SIGN-1.20.1`),**两线探针命令集不同**(1.21.1 19 条 `zhao*` ↔ 1.20.1 9 条)⇒ 本批**未**满足 §13.2「同探针 + 同用例 + 两侧读数 diff」的字面条件,跨线一致性以集合差仪器 + 独立代码验证给出,覆盖缺口见附录 A 续 25 的「验证边界」。

### 新增立牌时的要求

1. 选定一个新的唯一英文 id（3~8 个小写字母，语义化，如 `dragon`），将中文名与 id 追加到上方对照表。
2. 类名 `XxxSignItem extends BaseSignItem`，物品注册名 `xxx_sign`。
3. 关联的效果注册 id / 数据组件 id / 附件 id 一律以该 id 为前缀（如 `xxx_burst`、`xxx_sign_stacks`）。
4. 纹理图标文件名与效果注册 id 一致（`textures/mob_effect/xxx_*.png`）。
5. lang 中物品/效果/tooltip key 使用该 id。**新立牌文案里的字面百分号必须写成 `%%`**（如 `§e50%%§7`）：立牌 tooltip 经 `ModTooltipHandler.translationString` 无条件 `String.format`，裸 `%` 会让**把鼠标指向该立牌就崩客户端**（2026-09-21 教主立牌 `teru_active` 即因此崩过，见「语言文件同步规范」）；写完跑 `python tools/check_lang_sync.py` 确认退出码 0。
6. 在 `ModItems` 注册、`ModCreativeTabs` 加入创造栏、`datagen/ModItemModelProvider` 加入模型、`datagen/ModRecipeProvider` 加入配方、`curios/tags/item/stand.json` 加入标签、**`astral_dice:signs` 汇总标签（`data/astral_dice/tags/item/signs.json`）**加入标签（新增立牌必须进汇总标签，否则图鉴/联动按标签检索时会漏）。
   - **配方统一使用 shape(`ShapedRecipeBuilder`)**:空白立牌/空白筹码(升级配方为上一级物品)始终在 3×3 **中央**;立牌骰子固定**中下**且只能 1 个;**非进阶**筹码基础配方中星币/星盘固定**最下一排**;原版材料对称填充;空槽用空格,禁止用 `_`。进阶筹码不适用本条,一律走「通用升级」模板(见「筹码一览 → 筹码配方规范」)。
   - **配方网格必须全局唯一(2026-09-27 用户裁决「三组一起拆开」,必须遵守)**:两条「形状 + 材料完全相同、只有产出不同」的配方里,**原版合成台只会产出其中一条** —— `RecipeManager#getRecipeFor`(`RecipeManager.java:94-104`)取 `byType(CRAFTING)` 中**第一条** `matches()` 命中的配方,而 `byType` 是 `ImmutableMultimap`,其顺序来自 `SimpleJsonResourceReloadListener#prepare` 的 **`HashMap` 迭代序**(`SimpleJsonResourceReloadListener.java:32`)⇒ 另一条**永远合不出来**(连 JEI 里点它,合成台给的也是赢家)。⇒ **同档立牌不得照抄另一立牌的整张合成表**,填充材料必须换成该立牌专属材料(且该材料在同类配方中未被同格位使用);新增/改写配方后必须跑 `python scripts/verify/verify_crafting_recipe_uniqueness.py`(⚠️ **必须在 `runData` 之后**,只看生成目录 + 手写目录)并保持 **0 重合**;该脚本已挂进 `scripts/test/TESTING-SPEC.md` §9 静态守门清单。**已修的三组实例**:`zhao_sign` 保留 `GCG/RER/ZPZ` ⇒ `teru_sign` 改 `GCG/LEL/ZPZ`(**荧石**;2026-09-23 由荧石粉改)、`padman_sign` 保留 `WYW/TET/TDT` ⇒ `nardis_sign` 改 `CYC/TET/TDT`(仙人掌)、`fen_sign` 保留 `RPR/RER/GDG` ⇒ `mamushi_sign` 改 `SPS/SES/GDG`(**海晶灯**;2026-09-23 由海晶碎片改)。
7. **禁止**将中文名直译为英文标识符（如把"护法"写成 guardian、"扫地机"写成 sweeper）——一律使用约定 id。
8. 若立牌有专属卡牌/事件等联动，专属卡注册到 `RandomCardHandler.registerExclusiveCard`；事件的**统一附加效果**(触发后 +星币/给牌等)接入 `AstralEventSystem.onEventTriggered`(事件本体由立牌自行实现，2026-09-12 起已无事件类型注册表)。
9. 需指定目标的技能(占星师/秘密侦探/枪匠)在**当前主线**用"待命"等待器(`SIGN_READY_TYPE`/`SIGN_READY_EXPIRE` 附件 + `haiqing_ready`/`bonnie_ready`/`moses_ready` 提示效果,等待期内攻击目标即释放);**2.0.0 开发线(`multi-dev-next` / `wt/2.0.0-vnext`)**已改为注册 `TargetSelectionAction` 到 `TargetSelectionRegistry` 并经 `TargetSelectionManager.start` 进入目标选择模式(见「目标选择器规范」)。按所在分支选择实现,勿混用两套。
10. 在帕秋莉手册 `entries/signs/` 新增条目与 lang 键(见「帕秋莉手册同步规范」)。

### 注意：非立牌物品不受此规范约束

筹码（chip，如忍术飞镖 `ninja_star_chip`、魔法秘典 `magic_tome_chip`）、卡牌、骰子等物品的英文名按其自身命名约定，与立牌 id 无关（例如 `NinjaStarChipItem` 是筹码而非立牌，保留 ninja 词根是正确行为）。

## 效果牌命名与结构规范（Effect Card Convention）— 必须遵守

效果牌**不再区分"功能效果牌/伤害效果牌"**,全部统一继承 `BaseEffectCardItem`(item.card 包),共用同一套使用流程(专属校验→出牌锁→施加效果→出牌登记→复制计数→消耗)。

### 结构要求
1. 类名 `XxxCardItem extends BaseEffectCardItem`,物品注册名统一 `effect_card_xxx`(如 `effect_card_monster_laser`),在 `ModItems` 注册。
2. 效果实现二选一:
   - **简单状态牌**:覆写 `getEffect()` 返回效果引用(基类自动施加 `getEffectDuration()` 默认 60 秒);
   - **复杂逻辑牌**:覆写 `applyEffect(Level, Player, LivingEntity, ItemStack)`(施加实际效果)。
3. 按需覆写:
   - `selectorActionId()`:**是否走目标选择器释放**（缺省 `null` = 自身牌,按下即对自己生效;返回非 null = **手持（主手）即自动开会话**、确认后才生效并消耗;2026-09-25 起四张可对他人使用的牌全部走这条路,**旧的 `canUseOnOtherPlayers()` 已删除**;触发/收官/抑制闩口径见目标选择器规范的 `### 现行口径` 第 14 条);**目标类型由注册时传入** —— `registerSelectorAction(String actionId, TargetType targetType, boolean allowSelf)`(两参重载缺省 `TargetType.PLAYER`,既有四张牌不变),**活体书页是首个 `TargetType.ENEMY` 的效果牌**(2026-09-25);
   - `cardTypeId()`:复制计数使用该类型 id;**复制计数范围为全部效果牌**(治疗/伤害/互动/专属牌都计入忍者立牌/魔法秘典/魔法箭袋的计数,原 `countsForCopy()` 过滤已移除);
   - `isExclusive()`:专属牌(绑定获得者,见 `ExclusiveCardUtil`;活体书页/命运的指引= true);
   - `isHealingCard()`:治疗类标识(使用后触发大当家被动 `FenSignItem.onHealingCardUsed`)。
4. 效果注册:在 `ModEffects` 注册对应 MobEffect;法伤/攻防加成结算分别注册到 `SpellDamageRegistry`/`DiceCombatModifiers` 修饰器。

### 冷却机制(EffectCardPeriod 统一管理,无需在各牌实现)
- **效果牌轮次定义(必须遵守)**:效果牌轮次指当前出牌周期——**不论出牌数是否已达上限**——只要**出牌冷却**未结束,周期即未结束。当**出牌冷却走完(出牌数归零)**后,该周期才算结束(**2026-09-30 起不再等待「效果牌自身的效果结束」**);周期边界用于"每轮一次"类计数清理与新一轮开牌锁判定。**"完全重置"另有专用回调节点 `EffectCardPeriod.onRoundFullyReset`(第二批「三态化」新增)——只在 `tick` 情形 1(冷却到期后计数归零)与 `registerPlay` 的周期边界块两处触发,情形 2(不变量违例修复)不算完全重置、不得调用;另有 `EffectCardPeriod.forceResetRound`(出牌数、出牌冷却与全部"每轮一次"标记一并归零,且**不**回调 `onRoundFullyReset`,由调用方自行决定后续迁移),忍者立牌主动的宽限保险走它。**轮次归零的统一清理口径 = `EffectCardPeriod.clearRoundBonuses`(2026-09-15 本批 C1 收口)**:它清除"一次性出牌数加成 / 可口糖果 / 探天卫星 / 活体书页本周期累计",**并同时解除电击手套本周期已武装的法伤扩散**(`ElectricGloveChipItem.disarmAoe(player)`,下个周期可重新武装)——该调用此前只写在 `tick` 情形 1,导致忍者宽限期满走的 `forceResetRound` 不解除武装(两条"完全重置"路径口径不等价);现已上移到 `clearRoundBonuses`,三条归零路径(`tick` 情形 1 / `registerPlay` 周期边界 / `forceResetRound`)**共用同一套清理项**,禁止再在任一调用点单独补写(含 `registerPlay` 边界块——那里的解除武装是**期望**行为:轮次完全重置即解除武装)。
- **出牌数**:基础 1 + 固定来源(大背包/忍术飞镖)+ 临时来源(活体书页:**命中前已有 ≥3 层标记的目标时累计 +1**(仅当前周期;补记入口 `EffectCardPeriod.grantLivingPageCycleBonus`,在**命中时**结算而非使用时,自带跨轮保护 `getPlayCount(player) > 0` 与封顶);命运指引:效果存在即 +1(覆盖式,不累计);可口糖果满血触发:每周期一次;探天卫星轨道炮触发:每 1:00 一次;立牌主动的**一次性 +1**),由 `registerFixedSource`/`registerTemporarySource` 与 `EffectCardPeriod.grantBonusPlay` 提供;单轮总出牌数**固定封顶 9 张**——`getMaxAllowed` 返回 `min(1 + 全部加成, GameplayConstants.MAX_EFFECT_CARD_PLAYS)`(常量 = 9,**固定常量、不写入配置文件**,原 `max_effect_card_plays` 配置项不再提供),加成来源仍可叠加但不得超过上限。**封顶 9 是全局限制,对全部来源与全部立牌一律生效(不是忍者专属上限):忍者立牌主动的一次性 +1、大背包/忍术飞镖、活体书页/命运指引/可口糖果/探天卫星等任何增加出牌数的手段都只能把上限推到 9,永远不能绕过 9;忍者主动在「已达封顶 9」时拒绝释放,只是在全局上限之外**多加一道「没空间就不释放」的前置检查**,并非独立于 9 的另一套上限。
  - 忍者立牌主动「忍术连击」= **一次性 +1(2026-09-14 用户裁决后完全重写,必须遵守)**:语义只有一条——**把当前出牌轮的可出牌数 +1**,调用唯一入口 `EffectCardPeriod.grantBonusPlay(player)`(附件 `effect_card_bonus_plays`,0/1,随出牌轮归零清除)。**禁止**再引入任何形式的「出牌银行」或主动技能来源注册:旧附件 `komachi_extra_plays`、旧常量 `GameplayConstants.KOMACHI_EXTRA_PLAYS_CAP`、以及 `EffectCardPeriod` 静态块里为主动注册的 `ExtraPlaySource` **已全部删除**,不得复活(残留检查:`grep -r komachi_extra_plays` 必须 0 命中)。出牌轮清理只有 `EffectCardPeriod.clearRoundBonuses` **一个入口**,现有 **三处**调用——`registerPlay` 的周期边界、`tick` 的周期结束、以及 `forceResetRound`(忍者宽限期满的强重置;三处共用同一套清理项,含 2026-09-15 本批 C1 上移进来的 `ElectricGloveChipItem.disarmAoe`)(**玩家死亡路径 `PlayerLifecycleHandler` 已移除该调用**:相关键都不是 `copyOnDeath`,重生后的新实体上本就是默认值,写它属空操作),禁止在各处再列一遍清理项。立牌装卸**不得**回收已授予的 +1(授予即已消耗;中途回收会造成"上限在周期中途下降"的不变量违例,见下条)。释放前置(**2026-09-30 用户裁决后只剩两条** —— 任一不满足即**不释放且不进入主动技能冷却**,仅回 ActionBar 提示):① 当前出牌数上限已达封顶 9 张(提示 `msg.astral_dice.komachi_active_capped`)——**只要本轮上限未达 9 就允许释放**,直接 +1 次出牌机会;② 本轮已授予过这次 +1(提示 `msg.astral_dice.komachi_active_used`)。⚠️ 原第 ① 条「效果牌冷却进行中→拒绝」(`EffectCardPeriod.isCooldownActive`,提示键 `msg.astral_dice.komachi_active_cooldown`)**已删除、该语言键已从各线三语一并移除** —— 冷却自 2026-09-30 起每次出牌都会启动,保留该闸门会把主动技能彻底锁死。主动技能自身冷却中的拒绝仍由 `BaseSignItem.performSkill` 统一拦截。**三态化补充(第二批)**:触发成功后**不立即进入冷却**,锁定跟随出牌周期(**冷却从"该轮出牌状态完全重置那一刻"开始**:`EffectCardPeriod.onRoundFullyReset` → `BaseSignItem.onEffectCardRoundReset`),另有**宽限 1:00** 保险——期内自始至终未出任何效果牌 ⇒ 强制重置出牌状态并进入冷却(`forceResetRound` + 起冷却);一旦出过牌 ⇒ 保险失效、遵循周期;**锁定期间用 `registerPlay` 把 `sign_active_lock_played` 置真**(跨周期边界保持,不能读 `effect_card_play_count`/`effect_card_bonus_plays`,两者都会被周期边界归零)。
  - **忍者立牌被动**(`KomachiSignItem.onEffectCardUsed`,每使用 3 张效果牌触发一次):复制最后一张使用的效果牌到物品栏 + 主动技能冷却立即减少 30%(剩余部分) + 伤害类效果牌伤害加成 +1(计数器"效果牌伤害增益",附件 `komachi_damage_bonus`,无上限,卸下立牌重置)。伤害加成经 `SpellDamageRegistry` 计入激光/板砖/轨道炮/定向爆破/活体书页的法伤;tooltip 按观看者实时显示加成后的伤害数值。**活体书页自 2026-09-25 起改为「命中时结算」的法伤伤害**(命中伤害 = 2 + 页数 + 本汇总值,经 `SpellDamageRegistry#livingPageImpactDamage`,伤害类型 `astral_dice:card_spell`);它**不再**附着到其它远程/魔法伤害上,故 `ModTooltipHandler#addActiveDamageBonusTooltip` 不再计入它。
- **效果待定(2026-09-30 起不再锁牌)**:该注册表**仍然存在**(`EffectCardPeriod` 静态块里的 `registerEffectPendingSource(Holder<MobEffect>)`),但**已不参与出牌锁** —— 出牌锁只看出牌数,旧语义「冷却归零但效果未结束则禁止开新轮」**已废除**。注册表现在只服务只读入口 `effectPendingEffects()`(调试命令 `/astralparty clearcardeffect`)与 `effectPendingSources()`/`effectPendingSourceIds()`(`/astralparty dump` 的 E 组);新增效果牌**可以不注册**,注册了也不改变出牌行为。当前已注册:激光/板砖/轨道炮/定向爆破/命运指引/王之力/狂暴/岿然不动(活体书页 2026-09-19 起不再注册,其 `applyEffect` 只做「绑定获得者 + `rin_pages` +1 + 登记飞行」三件事,曾用的 1:00 标记效果已整段删除)。
- **出牌即进入冷却,且同一轮内每次出牌都重置(2026-09-30 用户裁决,取代 2026-09-15 口径)**:`registerPlay` 在**每次出牌**时都把冷却到期时刻写成 `now + COOLDOWN_SECONDS × 20`(模组侧常量 `EffectCardPeriod.COOLDOWN_SECONDS` = **45 秒**;不再要求「打满上限」才进冷却 —— 打满与否走同一条路径)。同一轮内连续出牌会不断把到期时刻推后(最后一次出牌之后 45 秒冷却结束)。**冷却与「效果牌自身的效果时长」彻底分离**:效果时长**不再锁住出牌**(`isBlocked` 只判 `isBurstFull`),冷却归零后即便效果仍在生效也能立即开新一轮。冷却归零出牌数归零(`tick` 由 `event/PlayerTickEvents.onPlayerTick` 驱动),`tick` 现在只保留两条分支:①冷却到期归零;②不变量违例修复(计数已达上限却无冷却在跑,只可能来自「上限在周期中途下降」)。**拥有「充能」时效果牌冷却的封顶由 20 秒改为 30 秒**(`EffectCardPeriod.CHARGE_COOLDOWN_CAP_SECONDS`,取值口径见 `ChargeManager.effectCardCooldownTicks`)。⚠️ 未打满一轮的其余规则不变:冷却期间仍可继续用掉剩余出牌数、`isBurstFull` 在未打满时保持为假、可口糖果「每轮一次」标记随周期归零清除、探天卫星「每 1:00 一次」由附件 `satellite_play_bonus_cooldown_end` 独立计时。⚠️ **历史口径已废止**:2026-09-15「未打满的一轮在全部计时器结束后同样进入一轮收尾冷却」与 2026-09-20「牌类 +1 抬高上限时豁免收尾冷却」**均不再适用**。⚠️ **这两个数值刻意不放进共享库 `GameplayConstants`**(库 `next` 线 2.0.0-SNAPSHOT 与消费方引用的稳定线 1.0.5 有落差,改库需跨分支 bump + 重发 + 各线 refresh),由模组侧持值、`EffectCardPeriod` / `ChargeManager` / `ModTooltipHandler` 三处共源。
- **出牌周期状态机的不变量(2026-09-14 严重 BUG 后固化,必须遵守)**:`effect_card_play_count`(本轮已出牌数)**只在「周期存活」时有意义**,周期的唯一权威标志是 `effect_card_cooldown_end`(冷却结束时刻):① 计数达到**当轮上限**时 `registerPlay` 必然启动冷却,**禁止**出现「计数 ≥ 上限却没有冷却在跑」的状态;② 上限 `getMaxAllowed` 是**实时**计算的,任何来源变小(卸下大背包/忍术飞镖/可口糖果/探天卫星、命运指引效果到期…)都可能让计数瞬间"超标",故 `tick` **必须**把这种状态当成周期结束处理(补上这一轮冷却),**禁止**像旧实现那样在 `cooldown <= 0` 时直接 `return` —— 那会让 `isBurstFull` 永久为真、**效果牌永久不可用**,且摘掉任何筹码/立牌都救不回来(计数在玩家附件上,与物品无关);③ 新增/修改任何"每轮一次"的临时出牌数来源时,必须同时确认它在周期归零时被清除(`tick` 与 `registerPlay` 的周期边界**两处**都要覆盖)。
- **长按右键一次按下只出一张牌(2026-09-14 外部 BUG 汇报,必须遵守)**:原版在右键按住时每 4 tick 调一次 `Minecraft#startUseItem`(自动重复),而客户端 `MultiPlayerGameMode#useItem` 在 `startPrediction` 内**无论** `Item#use` 返回什么都会把 `ServerboundUseItemPacket` 发出去(**连物品冷却命中的分支也照样发包**)——所以在 `Item#use` 里返回 `fail` 或做客户端预检都**拦不住服务端**。抑制点必须在 `Minecraft#startUseItem` 的 HEAD(`client/EffectCardUseGuard` + `mixin/client/AstralUseItemGuardMixin`,两子项目同文):同一次按下只放行第一张,**松键后由 `client/ClientTickHandler` 复位**;且只对手持效果牌生效(不影响放置方块/进食/弓箭等右键行为)。**禁止**把该守卫改到 `Item#use` 或 `isBlockedOnClient` 里实现。
- **效果牌叠层口径(2026-09-13 用户裁决,必须遵守)**:① **活体书页页数永久累计（存储值无上限），但有效加成上限 120**——**每次命中**使 `rin_pages` +1(永久累计),**命中伤害 = 2 + 此前已命中的页数**(该页数经 `SpellDamageRegistry#livingPageBonusPages` 读取时按 `SIGN_DAMAGE_BONUS_CAP = 120` **静默夹取** ⇒ 命中伤害最多 2 + 120;夹取口径见上文「立牌伤害加成的静默安全上限 = 120」;与本周期出牌数加成 `living_page_cycle_bonus` 是两个互不相干的计数)。⚠️ **本次使用的那一页不计入本次伤害**(2026-09-19 用户裁决「先执行伤害,后施加标记,最后使活体书页伤害+1」):出牌时**不再** +1,改由 `combat/LivingPageImpact#resolve` 在命中结算的**最后**补记 ⇒ **首张命中固定 2**(与 tooltip 显示一致;旧行为是 3)、其后 3/4/…;**未命中的书页不计页数**(目标中途死亡/失效/换维度/超龄)。**2026-09-25 重写**:伤害在**命中时**结算(见 `combat/LivingPageImpact`),不再是"效果期间对其它远程/魔法伤害的被动加成";**后续修正(2026-09-19)**:效果已整段移除,该牌为纯即时伤害、不给玩家任何效果。⚠️ **连续出牌(+1)的判定基准 = 命中前层数**(2026-09-19 两发布线实机复验):**把目标打到 3 层的那一次本身不触发** —— 「命中后显示 3 层」≠「命中前 3 层」,只有第 4 次命中(命中前恰 3 层)才补记 +1,补记后本周期上限由 1 变 2(可立即再出一张,不必等冷却)。结算与判定的固定顺序 = **先结算伤害**(忍术飞镖等筹码加成一律按**命中前**层数,即本次新增的 1 层不参与本次伤害)→ **再施加 1 层标记** → **再补记 `rin_pages` +1** → **最后判 `markBefore >= 3`**;顺序、门槛与页数口径各由两发布线的一条回归断言钉死(用例 `LIVING-PAGE-{1.21.1,1.20.1}` 的 `LK1/LK2`(忍术飞镖 0/2 层 ⇒ `dmg=2/4`)、`LS1..LS4`(跨轮累积到命中前 3 层 ⇒ `credit=1:max=2`)与 `LI2/LI3`(佩戴 rin 立牌且页数归零后连续两张 ⇒ **`dmg=2` 然后 `dmg=3`**)步)。② **狂暴/王之力各自最多 3 层**(层数上限由常量 `MAX_EFFECT_STACKS` = 3 支撑:`BerserkCardItem`/`EffectCardItem` 取 `min(已有效果层+1, GameplayConstants.MAX_EFFECT_STACKS-1)`,重复使用同时刷新时长为 `max(旧, 3:00)`);**岿然不动**同属"功能效果牌最多 3 层"的口径,**已按口径实现叠层**(2026-09-13):`UnwaveringCardItem` 取 `min(已有效果层+1, MAX_EFFECT_STACKS-1)`、护甲修饰器随 amplifier 线性放大(1.21.1 用 `MobEffect#addAttributeModifier` 的 curve 重载,1.20.1 覆写 `getAttributeModifierValue`),抗性提升仍固定 II;③ **命运的指引为覆盖式刷新**——不累计:只要效果在生效就 +1 出牌数(覆盖式),重复使用仅刷新 5:00 时长与"主动冷却减半"的即时结算,不叠加层数、不叠加出牌数。

- **活体书页飞行视觉口径(2026-09-19 用户要求,必须遵守)**:轨迹粒子**只发 `ParticleTypes.END_ROD`(白/发光)**,命中爆发 = `END_ROD` + `FLASH`;⚠️ **禁止再引入 `ParticleTypes.GLOW`** —— 用户报告「使用活体书页出现了未预期的深绿色粒子」,而调度器一共只发过三种粒子(END_ROD / GLOW / FLASH),GLOW 是发光鱿鱼墨那种**深青绿**小点,即该报告的来源,已于 2026-09-19 移除。**密度与流畅度**:粒子沿**本 tick 的位移线段插值投放**(`event/LivingPageFlightScheduler#emitTrail`,间距 `TRAIL_SPACING = 0.45` 格、每投放点 `TRAIL_PARTICLES_PER_STEP = 2` 个、速度参数 0 = 无随机漂移),**不得**退回旧的「每 tick 只在采样点放一次」(速度 2.4 格/tick ⇒ 相邻两团之间空 2.4 格,肉眼可见分段/断点 —— 正是本次要消除的观感缺陷)。**第一人称不得遮挡视野(2026-09-19 用户要求,必须遵守)**:发射起点**不得**取施法者眼位,而应沿「眼位 → 目标包围盒中心」方向前移 `LAUNCH_FORWARD_OFFSET = 1.0` 格(目标更近时最多前移到 `距离 * 0.5`,绝不越过目标);并且**凡落在任一在线玩家眼位 `EYE_CLEAR_RADIUS = 1.25` 格球内的粒子一律不发送**(`insideEyeClear` 遍历 `level.players()`,**拖尾与命中爆发/FLASH 共用同一判据**)—— 理由:粒子在相机近平面处会被渲染成一大块白光,糊住第一人称视野。**有意接受的代价**:贴脸目标(眼位 1.25 格内)看不到命中特效,伤害与标记结算照常。⚠️ 该口径在游戏内由探针只读读数 **`:mineye=`**(`LivingPageFlightScheduler#lastFlightMinEyeDistance` = 最近一次飞行中「离施法者眼位**最近的已发射**拖尾粒子」距离,两位小数;-1 = 本次未发射)取证,用例 `LIVING-PAGE-{1.21.1,1.20.1}` 断言其 **≥ 1.25**(正则同时排除 -1/na/err ⇒ 「一个粒子都没发」不能假通过)。

### 活体书页命名规范(LIVING_PAGE)— 必须遵守
活体书页相关命名**一律使用 `LIVING_PAGE`**(统一命名标准):Java 标识符用 `ModItems.LIVING_PAGE`/`ModEffects.LIVING_PAGE`/`LivingPageItem`/`LivingPageEffect`,禁止 `LIVING_BOOK_PAGE` 等变体;效果注册 id 为 `living_page`,物品注册 id 为 `effect_card_living_page`(snake_case 已是 LIVING_PAGE 形式)。中文显示名仍为「活体书页」。

### 新增效果牌检查清单
1. `ModItems` 注册 + `ModCreativeTabs` + `datagen/ModItemModelProvider` + `datagen/ModRecipeProvider`;
2. `ModEffects` 注册效果(如需);
3. `EffectCardPeriod` 注册效果待定源(如需);
4. 参与随机发放则加入 `RandomCardHandler` 卡牌池;专属牌注册 `registerExclusiveCard`;
5. 法伤/攻防加成注册到对应修饰器注册表;
6. 禁止在牌内自行实现 `use()` 出牌/冷却逻辑(统一由基类处理)。
7. 在帕秋莉手册 `entries/cards_effect/` 新增条目与 lang 键(见「帕秋莉手册同步规范」)。

## 筹码一览（Chips）

全部筹码继承 `BaseChipItem`(不需要任何"筹码类型"判定链,`isChipItem` 已移除);创造栏按流派分组(星光/治愈/标记/充能/无流派)。属性类筹码(速度轮滑/摩托头盔/夹心饼干)通过 Curios 属性修饰器即时生效,不进入骰战修饰器注册表。

### 筹码配方规范（必须遵守）— 两档，互不越界

筹码配方分**两个互不重叠的档位**。**任何「筹码配方统一/生成」的工作只作用于非进阶筹码**（基础/流派/新补），**一律不得改写进阶筹码**；进阶筹码永远走自己的「通用升级」模板，与统一规范无关。

**① 非进阶筹码（基础 / 流派 / 新补）——统一规范**
- **第三行一律按品质取物**：稀有=`星币`（`C`）/ 史诗=`星盘`（`P`）/ 传奇=`黄金星盘`（`G`）。
- **第二行中位 = 空白筹码**（`B`）。
- **流派类筹码第二行两侧按流派替换**：治愈=再生试剂 `R` / 星光=星币尘 `D` / 标记=标记涂料 `M` / 充能=导电线材 `W`。
- 新补配方左右对称；排除 星币/星盘/黄金星盘/空白筹码/空白立牌 作为材料。
- 例外：星币锤第一行中位为 1.21 独有的重锤 `Items.MACE`，1.20.1 用 `Items.ANVIL` 替代（平台差异，按「模组内容更新规则 — 26.1.2 迁移清单与批次记录」逐条登记）。

**①′ 本批新增的 5 枚筹码（`flashlight_burst_chip` / `fortune_stick_chip` / `abyss_reagent_chip` / `infinite_grid_chip` / `sensor_chip`）的配方暂未实装** —— `ModRecipeProvider.java` / `ChipCommon（已删除）` / 配方资源本批**均未改动**（`verify_chip_recipes` / `verify_chip_acquisition` 对这 5 枚报「缺配方」属**预期**）；建议稿（星盘/黄金星盘底行 + 流派材料夹空白筹码）见 `docs/chip-recipe-plan.md` 表末 5 行。

**② 进阶筹码（15 个）——通用升级模板，一律遵循，无例外**

进阶筹码**不复用基础版的图案与材料**，一律按品质走下表两套固定模板；第二行中位固定为**其上一等级的筹码**，`unlockedBy` 也指向该上一等级筹码。

| 档位 | 品质 | 图案 | 材料（行1 / 行2两侧 / 行3） |
|---|---|---|---|
| 蓝 → 紫 | `EPIC`（史诗） | `LGL / GTG / PPP` | 青金石 `Items.LAPIS_LAZULI` / 金锭 `Items.GOLD_INGOT` / 星盘 `STAR_PLATE` |
| 紫 → 金 | `UNCOMMON`（传奇） | `RDR / DTD / GGG` | 红石粉 `Items.REDSTONE` / 钻石 `Items.DIAMOND` / 黄金星盘 `GOLDEN_STAR_PLATE` |

- 表中 `T` = 上一等级筹码（如拳击手套-中级 → 拳击手套-初级；美工刀-锋利 → 美工刀）。
- **无例外条款**：肾上腺素-一般（史诗）本身的基础配方为 `ZXZ/DCD/PPP`（Z=再生药水、X=下界之星、D=凋零玫瑰、C=空白筹码、P=星盘），其进阶版「肾上腺素-高效」仍沿用通用紫→金模板（原版字母写作 `RZR/ZOZ/PPP`，材料集合等价），**不因基础版特殊而特殊**。
- 权威数据表：`scripts/verify/ChipCommon（已删除）` 的 `GRID`（非进阶）/ `UPGRADE`（进阶关系）/ `UPGRADE_TEMPLATE`（本表）。校验：`（历史命令）scripts/verify/verify_chip_recipes（已删除）` 三档（源码 / 生成资源 / jar）× 双版本全绿。

### 星光类（Starlight）

| 中文名 | 注册 id | 品质 | 效果 |
|---|---|---|---|
| 手电筒-强光 | `flashlight_chip` | 紫 | **击杀不少于 20 血的敌对目标**时星光 +1(2026-09-28 用户平衡性调整 —— 原口径为「攻击敌对目标 +1 星光、同一目标仅一次」,靠附件 `flashlight_granted_targets` 记 UUID 去重;改「击杀」后天然一次性 ⇒ **UUID 去重与「记录满 256 后停发」的隐性截断一并取消**,旧附件键保留但**已无任何读写方**)。唯一入口 `FlashlightChipItem#onHostileKill`(`@EventBusSubscriber` + `LivingDeathEvent`),判据与「诅咒之剑」`CursedSwordChipItem#onCursedSwordKill` **一字不差**:跳过客户端 → 取**击杀者**(`getSource().getEntity()`)→ `isEquipped(killer)` → `HostileTargets.isHostile(killer, target)` → `target.getMaxHealth() < 20` 则跳过;每 4 点星光 +1 点**攻击伤害**(2026-09-25 起走**额外加伤**通道 `astral_dice:extra_damage`,不再计入攻击力)。**HUD 指示器**:佩戴筹码 **且处于骰神赐福状态** 且星光/4 ≥ 1 时显示 `flashlight_ready` 图标(2026-09-27 用户裁决) |
| 八面骰 | `eight_sided_dice_chip` | 蓝 | 触发骰神赐福后掷 1d10,累计每满 8 点 +1 星光;骰点恰为 8 时立即获得 8 星币(卸下清除累计;**星光已满时保留累计点数**) |
| ATM机 | `atm_chip` | 蓝 | **2026-10-08 用户裁决重写**:装备后**每次向其他在线玩家转账星币**时,**转账双方各额外获得 1 星光与 2 星币**(由**转账发起者**是否装备判定;结算 `shop/CardShopMenu#handleTransfer`)。⚠️ 原两项能力(**装备时星光 +1** 与其账本扣回、**兑换 +40%**)已按同一次裁决**移除** |
| 银行卡-余额少/余额多 | `bank_card_low_chip`/`bank_card_high_chip` | 蓝/紫 | **P0 两线（neoforge-1.21.1 / forge-1.20.1）**：**装备时一次性发放星光 4/7**（2026-10-24 用户裁决：原「装备期间常驻基础值(下限)、下限不可兑换」口径在该两线**作废**；`BankCardChipItem.STARLIGHT_LOW/HIGH`,经 `StarLightManager#grantStarlightOnEquip` 申领装备会话闸门、按**实际**抬升量记账),**卸下按账本严格扣除** ⇒ 装卸不再刷星光;每次**星光兑换成功后**按当前佩戴补充(本筹码计 4/7,见星光流派规范)。⚠️ **P1 两线（neoforge-26.1.2 / fabric-1.20.1）尚未移植**:仍是「装备期间提供星光基础值(下限)+4/+7」(`BankCardChipItem.BASE_LOW/HIGH`、`StarLightManager#grantStarlightFloorOnEquip`,可兑换量 = 当前值 − 基础值),且**兑换后不补充** |
| 银行卡-用不完 | `bank_card_unlimited_chip` | 金 | **P0 两线（neoforge-1.21.1 / forge-1.20.1）**:装备时一次性发放星光 +3(`STARLIGHT_ON_EQUIP`,走 `#grantStarlightOnEquip`,**卸下按账本扣除**);每次**星光兑换成功后**按当前佩戴补充(本筹码计 3)。⚠️ **P1 两线（neoforge-26.1.2 / fabric-1.20.1）未移植补充**:装备时 +3 与卸下扣回在两线同样存在(该两线为 `grantStarlightOnEquip(..., 3)`),但**兑换成功后不补充**。两线共同:每次骰神赐福结束后,自身及友方玩家(同队成员,**不限半径**;未加入任何队伍时为**自身 32 格内**的玩家 —— `ALLY_RANGE = 32`,2026-10-15 用户裁决收紧)获得 3 星币(`onBlessingEnd`,死亡清场不发放) |
| 星币锤 | `star_coin_hammer_chip` | 金 | **P0 两线（neoforge-1.21.1 / forge-1.20.1）**:装备时一次性发放星光 +5(`STARLIGHT_ON_EQUIP`,走 `#grantStarlightOnEquip`,**卸下按账本扣除**);每次**星光兑换成功后**按当前佩戴补充(本筹码计 5)。⚠️ **P1 两线（neoforge-26.1.2 / fabric-1.20.1）未移植补充**:装备时 +5 与卸下扣回在两线同样存在(该两线为 `grantStarlightOnEquip(..., 5)`),但**兑换成功后不补充**。两线共同:持有星币**至少 32 枚**时,每次进入骰神赐福消耗 **18** 星币并按持有总数 30% 提升**攻击伤害**(**加成上限 100**)(2026-09-25 起走**额外加伤**通道)(`THRESHOLD_COINS = 32`、`CONSUME_COINS = 18`、`MAX_ATTACK_BONUS = 100`,2026-09-27 用户平衡性调整:门槛 20→32 **且语义由「超过」改为「至少」**、消耗 6→18、新增加成上限 100)(星币袋按 9 算;**零散星币不足时自动拆开 1 个星币袋**再按枚扣除,拆袋前做「可存放性预检」——优先拆单袋槽位,否则必须已存在可容纳整袋 9 枚的空槽或未满星币堆,预检不通过则整次消耗放弃,**绝不因物品栏已满而让星币掉落到地上**;加成附件 `star_coin_hammer_bonus`,赐福结束清除) |

| 紫色飞星 | `purple_shooting_star_chip` | 紫 | 路过**敌对目标**时,使其受到 **1 点**伤害(真伤 `astral_dice:true_damage`,忽略护甲值/盔甲韧性;击杀归属玩家)并使自身星光 **+1**;判定半径 3 格(原先的「不对其发动攻击」条件已于 2026-09-25 删除 —— 它读的 `getLastHurtByMob()` 是单槽位、会被任意实体覆盖且 100 tick 后被原版自动清空,实测无效)。粒子(**自发光「发光尘」** `astral_dice:glowing_dust`)自目标**头顶上方**下落(行程 = 旧口径的 **3.6 倍**〔历史 1.2 × 高度 3〕、**下落 10 tick = 0.5 秒** ⇒ 速度 = 原口径的 **6 倍**;落体几何入口 `fallDistance`/`launchOrigin`/`impactPoint`),**落到目标头顶(碰撞箱上沿)即视为命中**并结算;**每 10 秒触发一次**。⚠️ **只对敌对目标生效**(2026-09-24 裁决):中立生物须**已被激怒**才触发(判据 `isStarTarget`) |
| 金色飞星 | `golden_shooting_star_chip` | 金 | 同上,但基础伤害 **2 点**;若目标为**精英怪物或 Boss**(见 `combat/EliteTargets`:血量 > 40 或 护甲 > 20 / `BossEntityUtil` / 神化 mod 持久化 NBT 的 `apoth.boss`、`apoth.miniboss`),额外造成**自身当前星光层数**的伤害。**与紫色飞星共享同一 10 秒冷却计时器**(用户裁决;附件 `shooting_star_cooldown_end`;两枚同时装备时先落紫色粒子、命中后隔 **0.5 秒**(原 1 秒)再落金色);该计时器**不创建效果**,只在 tooltip 显示剩余秒数。执行器 `combat/ShootingStarManager`(两线各一套) |
| 手电筒-爆闪 | `flashlight_burst_chip` | 金 | **攻击「该玩家未攻击过的目标（玩家×目标判重）」**时星光 +1 —— 去重载体 = **玩家级**附件 `flashlight_burst_targets`(逗号分隔 UUID 串,写法照同族 `flashlight_granted_targets` / `sherry_reasoning_targets` 的字符串集口径;**上限 256,记录满则不再发放**;旧的**目标级**附件(本体挂 `LivingEntity`)已随本次改动删除),**同一目标对不同佩戴者各可发放一次**(旧口径下后出手的佩戴者拿不到);**目标须为敌对**(`PartyRelations.isHostileTo` —— 队友豁免 + 全局敌对规则,**含被激怒的中立生物**)⇒ 打被动动物不刷星光;触发落点 = `DiceCombatEvents#onLivingDamagePre` 的「玩家直接攻击另一实体」处(`FlashlightBurstChipItem#onAttack`,位于「骰神赐福 / 近战武器」闸门**之前** ⇒ 不要求赐福与近战武器,但远程弹射物因 `directEntity` 不是玩家而不计)。每 **2** 层星光 +1 点**攻击伤害**(走**额外加伤**通道 `astral_dice:extra_damage`,`FlashlightBurstChipItem.extraDamage`,**含 `hasDiceEquipped` 总闸门** —— 与上方「手电筒-强光」在修饰器里只判 `hasCurio` 的写法**有意不同**)。tooltip = 文案 + 星光计数 |
| 财运签 | `fortune_stick_chip` | 紫 | **骰神赐福期间击杀第一个怪物**时触发一次(每赐福周期一次):自身 + 周围 **16** 格内友方玩家各随机获得 **1~7** 层星光。周期闸门 = 玩家级附件 `fortune_stick_blessing_claimed`(置位于 `FortuneStickChipItem#onHostileKill`,复位于 `DiceCombatEvents` 的**赐福新周期开始处**,与 `setCursedSwordBlessingTriggered` 同批同处);击杀口径 = **怪物**(`target instanceof Monster`,按需求「击杀第一个怪物」逐字落地;`PartyRelations.isHostileTo` 那条「敌对目标」口径会把**被激怒的中立生物**也放进来,已不再使用。订阅形态仍照「诅咒之剑」的 `LivingDeathEvent` 先取击杀者);友方口径 = 有队伍仅同队 / 无队伍为范围内所有玩家。**加权随机**:逐获得者按**其自身**当前星光 s 计算 `b = clamp(s/10, 0, 1)`,权重 `w(v) = v·(1-b) + (8-v)·b`(s = 0 偏大号、s 越大越偏小号),**s ≥ 10 ⇒ 恒为 1**。tooltip = 文案 + 星光计数 |

### 治愈类（Healing）

| 中文名 | 注册 id | 品质 | 效果 |
|---|---|---|---|
| 医疗箱-紧急/完备 | `medkit_emergency_chip`/`medkit_complete_chip` | 蓝/金 | **装备时** / 重生与重登与切维度后 / 触发骰神赐福时 / 每 1:00 结算时 +1/+3 治愈点(前两者经 `HealingManager#triggerMedkitOnEquip` **完整触发**,后两者经 `addChipPoints`);卸下按账本回撤装备触发累计的层数 |
| 维生素药丸 | `vitamin_pill_chip` | 紫 | 获得任意卡牌时,治愈 +1(拾取地面卡牌不触发) |
| 美工刀-初级 | `cutter_chip` | 紫 | 生命值 ≥ 60% 时**攻击力** +2（**攻击力修饰器** `ATTACK_MODIFIERS`），并额外使**攻击伤害**增加「当前治愈点数」（额外加伤通道，**每枚各计 1 份**）—— ⚠️ **两段伤害类型不同，必须严格区分**（2026-09-28 用户裁决：基础 +2/+4 曾被误并入额外加伤，已修正；本线沿革 = 2026-09-26「由额外加伤通道改回 `ATTACK_MODIFIERS`」）。处于汲取 `papara_bite` 状态时视为满血，跳过生命值判定。**HUD 指示器**（`cutter_ready`）= 佩戴筹码 && 生命≥60%（或汲取）&& **骰神赐福中**（2026-09-27 用户裁决） |
| 美工刀-锋利 | `cutter_blade_chip` | 金 | 与初级同构但基础**攻击力** +4（治愈点数那一段同为额外加伤，**每枚各计 1 份**）；与初级为不同物品，可同时装备，两者的攻击力与治愈点数加成各自叠加。**HUD 指示器**（`cutter_blade_ready`）条件同初级 |
| 缓冲盾牌 | `buffer_shield_chip` | 蓝 | 受到攻击时 +2 治愈 +3 星币,每 15 秒一次(冷却附件 `buffer_shield_cooldown_end`) |
| 可口糖果 | `candy_chip` | 紫 | 每使用一张效果牌治愈 +1 并恢复 1 点生命;满血使用效果牌时本轮出牌数 +1(每个出牌轮次最多一次) |
| 友情徽章 | `friendship_badge_chip` | 紫 | 对友方玩家施加治疗效果时,双方各获得 2 点治愈(同一治疗者 1 秒内去重) |
| 大碗炖肉 | `big_bowl_stew_chip` | 金 | 骰神赐福效果结束后(`BigBowlStewChipItem.onBlessingEnd`,由 `DiceCombatEvents.onDiceBlessingExpired` 调用),使**自身和** 16 格(`RANGE = 16`)范围内所有**友方玩家**各 **+2 治愈点 + 恢复 2 点生命值**(2026-09-28 用户裁决:治愈点 1 → **2**,并把「自身在列」写进文案);**已移除对非玩家友方的治疗**(原 `isFriendlyMob` / `isOwnedByAlly` 一并删除);筹码拥有者死亡时不发放。⚠️ **2026-10-15 用户裁决口径固化**:无队伍一侧 = **16 格内所有玩家**(判据改走 `PartyRelations.hasTeam`,不再经 `collectTeamPlayers` 的「未组队 ⇒ 全服在线玩家」兜底 —— 该兜底只在 FTB/OPAC 反射失效时被放大成全服;有队伍一侧 = 同队在线玩家,口径不变、仍按 16 格过滤) |
| 试剂-深渊 | `abyss_reagent_chip` | 紫 | **装备时治愈层数 +2、卸下 -2**(防重走玩家级持久化闸门 `abyss_reagent_granted` —— Curios 会在登录 / 重生 / 切维度后**重放 `onEquip`**,空槽守卫挡不住;层数一律经 `HealingManager.add/spend`,`spend` 自带下限 0;⚠️ 本条按需求为**名义值**增删,不做「实际抬升量」账本,与医疗箱/星光的按账本扣回口径不同);死亡时释放闸门(治愈点已由 `HealingManager#clear` 清零),重生后重放 `onEquip` 重新发放。**触发骰神赐福时 / 每 1:00 治愈结算时各 +2**(2026-10-15 用户裁决「与医疗箱同口径」:`BOON_POINTS = 2`,由 `HealingManager#addChipPoints` 在 `onBlessingTriggered` / `onTimerEnded` 两条入口统一追加,加点时机与医疗箱的 `MEDKIT_*_POINTS` 完全一致)。**触发治愈回血时**获得「**有效治疗量 ×2**」的伤害吸收(黄心),有效治疗量 < 1 时至少 **2**(= 1 颗黄心);有效治疗量 = `min(请求量 total×2, 最大生命 − 当前生命)`,口径照 `ZhaoSignItem#onLivingHeal`,在 `HealingManager#triggerHealing` 内**开的唯一通知点**求值(必须在 `heal()` 之前读血量)。⚠️ **1.21.1 吸收上限实测(取证结论写进类注释)**:`setAbsorptionAmount` 把入参钳到 `[0, getMaxAbsorption()]`,而 `generic.max_absorption` **基础值 0**;`MobEffects.ABSORPTION` 注册时挂 `MAX_ABSORPTION += 4.0`(ADD_VALUE、按 level+1 倍 ⇒ N 级上限 4×(N+1)),且 `AbsorptionMobEffect#onEffectStarted` 会**直接把数值顶到 `max(当前, 4×(1+级))`**、而 `LivingEntity#addEffect` 的 `onEffectStarted` 调用在 if/else **之外**(每次 addEffect 都顶一次)⇒ 实现必须:①**先读**当前吸收再 `addEffect`;②按目标值反推层数(且不低于已有层数以便同层刷新时长);③最后 `setAbsorptionAmount(min(目标, 上限))` 写回精确值。时长 1200t(60s),每次触发治愈都重施/刷新。tooltip = 文案 + 治愈层数计数 |

### 标记类（Mark）

| 中文名 | 注册 id | 品质 | 效果 |
|---|---|---|---|
| 普通瞄具 | `scope_chip` | 紫 | 攻击力 +2(**无条件**);⚠️ **骰神赐福期间**攻击时对目标施加 1 层标记(2026-09-24 用户裁决「瞄具类攻击受**骰神赐福门控** —— 不按骰神赐福模式攻击(近战类)则不应该触发」⇒ `DiceCombatModifiers` 的攻击修饰器已按 `DICE_BLESSING` **补齐门控**;旧实现只判「是否佩戴」;同日第二版裁决:**tooltip 与手册已删去「骰神赐福期间」字样,仅改文本、代码门控保留** ⇒ **文案不再体现该门控**,属用户有意裁决) |
| 鹰眼瞄具 | `eagle_scope_chip` | 金 | ⚠️ **骰神赐福期间**对带标记目标追加「标记层数 × 2」的**额外攻击伤害**并施加 1 层标记(门控口径同普通瞄具:「骰神赐福期间」= `DICE_BLESSING` 生效,修饰器只判「是否佩戴」的旧实现已修;**tooltip 与手册同日已删去该字样**,代码门控保留)。⚠️ **2026-10-15 用户裁决**:原「本次战斗 ap += 标记层数×2」走的是**攻击力**通道(吃暴击 ×1.5、并参与骰战「攻击点 − 防御点」差值结算),现改为**攻击伤害** —— 与手电筒-爆闪同款的 `registerExtraDamageModifier`(`astral_dice:extra_damage` 独立伤害实例;`EagleScopeChipItem.DAMAGE_PER_MARK = 2`);层数取**命中前**层数(由攻击修饰器在 `MarkManager.apply` **之前**写入 `DiceCombatContext#eagleScopeMarkLevel`),数值与改动前一致;**附带结果(如实登记)**:该加伤自此不进反击伤害(`injectCounterDamage` 只汇总攻击修饰器、不消费额外加伤) |
| 标靶 | `target_chip` | 蓝 | 骰神赐福期间攻击力 +1;触发骰神赐福后对**本次攻击目标之外**距离最近的敌对目标施加 1 层标记(无范围限制;⚠️ 2026-09-24 裁决「不判定正在攻击的那个目标」⇒ 代码里排除本次 `target` 与玩家自身) |
| 标记喷罐 | `marker_sprayer_chip` | 蓝 | 对目标造成远程或魔法伤害后,使其获得 1 层标记 |
| 忍术飞镖 | `ninja_star_chip` | 金 | 效果牌出牌数 +1(固定来源);对目标造成的远程/魔法伤害获得目标标记层数加成(**佩戴即生效**,2026-09-24 起无「已使用伤害效果牌」前提) |
| 手持风扇-小 | `hand_fan_small_chip` | 蓝 | 使用主动技能后,对周围 16 格敌对目标施加标记 |
| 手持风扇-大 | `hand_fan_big_chip` | 紫 | 使用主动技能后,获得一张随机效果牌(不含专属)并对周围范围内敌对目标施加标记 |
| 魔法箭袋 | `magic_quiver_chip` | 紫 | **使用过伤害效果牌**(激光/板砖/轨道炮/定向爆破/活体书页,判定 `BaseEffectCardItem.isDamageEffectCard`)并对**已有标记**目标造成法伤 → 施加一层标记并返还**本次使用的那张**伤害效果牌(2026-10-15 用户裁决:原「第一张」语义改为「每次使用都覆盖」,冷却中仍不记录;每 30 秒一次(`COOLDOWN_TICKS = 600`))。⚠️ **2026-09-24 用户裁决第二版**:**取消**首版「活体书页命中必定触发」的例外(活体书页本身即计入该集合,但仍须先「用过一张」);**追踪只统计伤害效果牌**。追踪附件 `magic_quiver_tracking`/`magic_quiver_first_card`(⚠️ 附件注册 id 为**历史名**,Java 侧字段/访问器已随本次改名 `MAGIC_QUIVER_LAST_CARD` / `getMagicQuiverLastCard` / `setMagicQuiverLastCard`),冷却 `magic_quiver_cooldown_end`;**卸下筹码清除追踪记录**)。⚠️ **「带标记」按命中那一刻判定**:修饰器的 `isActive` 在全部 `onHit` 之前统一求值,而活体书页自己那一层是在 `hurt` 返回**之后**才施加 ⇒ **首次打干净目标不触发**(需先用标记喷罐/上一发书页留下标记);2026-09-19 两线实机验证见 `TESTING-SPEC.md` 附录 A「（续 7）」 |
| 感测装置 | `sensor_chip` | 紫 | ①**攻击的目标每有 3 层标记 ⇒ 其战斗骰点 -1**(最多 -4,下限 0;2026-10-15 用户裁决 `MARK_PER_DICE_MALUS` 4 → 3)—— 在 `DiceCombatEvents` 的「目标掷骰」两处(玩家目标 `rollCombatDie` / 怪物目标 `nextInt(1,7)`)经 `SensorChipItem#reduceTargetDice` 扣减,**只影响目标方骰点、不影响攻击方**;②**闪避成功后给攻击者 1 层标记** —— 挂在 `DiceCombatEvents#applyDodgeCancel`(枪匠破绽 / 肾上腺素 / 魔女漂浮**全部闪避来源的统一取消入口**),带 `isInCounterChain()` 递归守卫,攻击者取 `getSource().getEntity()`(弹射物同样记在发射者头上)。标记类,**tooltip 无计数器** |

### 充能类（Charge）

流派规则见「充能流派规范(Charge System)」。创造栏顺序:跃迁引擎 → 能量回收器 → 电流剑 → 高级外设 → 电流核心 → 电击手套 → 安全气囊 → 永动机 → 电磁炮 → 原初核心。

| 中文名 | 注册 id | 品质 | 效果 |
|---|---|---|---|
| 跃迁引擎 | `warp_engine_chip` | 蓝(稀有) | 触发指定传送后充能 +2 并获得迅捷 0:10。计入的传送:末影珍珠、末影骰子不死图腾后的安全瞬移、维度传送门、Waystone(经 `WaystoneWarpCompat` 反射接入)。**传送门与 Waystone 触发共享 3:00 冷却**(2026-10-15 用户裁决 5:00 → 3:00;`PORTAL_WAYSTONE_COOLDOWN_TICKS = 20*60*3`,`ModAttachments` 附件 `warp_engine_portal_cooldown_end`);末影珍珠与末影骰子瞬移不受该冷却限制 |
| 能量回收器 | `energy_recycler_chip` | 蓝(稀有) | 每累计移动 150 米充能 +1(常量 `DISTANCE_THRESHOLD = 150`)。经 `curioTick` 逐 tick 累计**三维位移**;**单 tick 位移 > 10 视为传送/切维度,不累计**;卸下清除进度(`onChipUnequip`)。**当前充能 ≥ 5 层时移动速度 +5%**(常量 `SPEED_BONUS_CHARGE_REQUIRED = 5` / `SPEED_BONUS = 0.05`,`ADD_MULTIPLIED_TOTAL`):因该加成随充能升降,**不**走 Curios `getAttributeModifiers`(仅在装备变更时求值),而在 `curioTick` 中实时维护**瞬态属性修饰器**(达门槛时添加、低于门槛或卸下立即移除),修饰器 id 经 `attributeModifierId("charge_speed")` 派生 |
| 电流剑 | `electric_sword_chip` | 蓝(稀有) | 每拥有 4 层充能攻击力 +1(向下取整,常量 `CHARGE_PER_ATTACK = 4`;经 `DiceCombatModifiers` 攻击修饰器);累计击杀 10 个敌对目标充能 +2(常量 `KILLS_REQUIRED = 10`/`CHARGE_GAIN = 2`,监听 `LivingDeathEvent` 且目标须为 `Enemy`;计数卸下清除) |
| 高级外设 | `advanced_peripherals_chip` | 紫(史诗) | 充能层数 ≥ 4(`CHARGE_REQUIRED = 4`)时攻击力 +4(`ATTACK_BONUS = 4`,经 `DiceCombatModifiers`);每次触发骰神赐福移除 1 层充能(`BLESSING_CONSUME = 1`,由 `DiceCombatEvents` 赐福新周期开始处调用) |
| 永动机 | `perpetual_motion_chip` | 金(传奇) | 触发骰神赐福时,若当前充能不足 8 点则**补充至 8 点**(2026-10-15 用户裁决 6 → 8;常量 `CHARGE_TARGET = 8`,由 `DiceCombatEvents` 赐福新周期开始处调用);**装备期间原版近战攻击冷却 -50%**(2026-10-15 用户裁决追加能力:换算式 = 原版攻击冷却时长 `1 / 攻击速度 × 20t` ⇒ 冷却减半 ⇔ 攻击速度 ×2,故用 `Attributes.ATTACK_SPEED` 的 `ADD_MULTIPLIED_TOTAL = 1.0`(`ATTACK_SPEED_MULTIPLIER`),照「速度轮滑 / 夹心饼干-美味」的 `getAttributeModifiers` 先例、装备期间生效);✅ **骰战冷却系数已排除本修饰器(2026-10-15 修复,原「副作用登记」项已闭环)**:骰战基础段用原版蓄力系数 `0.2 + cd²×0.8` 缩放攻击力(`DiceCombatEvents` 攻击方结算),而攻速 ×2 会让**同一真实点击节奏**下的 `cd` 变大 ⇒ 曾把**未满蓄力连点**的骰战攻击力一并抬高(不只是挥得更快)。现由 `DiceCombatEvents#diceBattleAttackStrengthScale(Player)` 取值:按 `PerpetualMotionChipItem#attackSpeedModifierId()`(由 `BaseChipItem#attributeModifierId(Item,String)` 静态派生,与 `getAttributeModifiers` **同源**,防两处漂移)**从属性实例取出本修饰器**,临时叠加一个抵消修饰器(`ADD_MULTIPLIED_TOTAL`[neo] / `MULTIPLY_TOTAL`[forge] = `1/(1+a) − 1`,a 取该修饰器的 `amount()` 而**不写死常量**)后再调原版 `getAttackStrengthScale(0.5F)`,`finally` 立即移除 ⇒ 得到的正是「未装备永动机时」的精确等价值(离线逐 tick 复算 0..40 tick,**0 处不等**);**同一次攻击的这一个值同时驱动基础段缩放 / 暴击判定 / 附魔加伤缩放**(与原版「同一个 f2 驱动三处」同构)。⚠️ **不得改用「按比例换算」(`cd × AS'/AS`)**:`getCurrentItemAttackStrengthDelay() = 20 / 攻击速度`、`getAttackStrengthScale` 对 `(ticker + 0.5) / delay` 取 clamp,而 `attackStrengthTicker` 在 `Player#tick` 里**无上限自增**、只在 `attack()` 末尾清零(1.21.1 `Player.java:319/1414`;1.20.1 `Player.java:275/1274`)⇒ `cd` 一旦被 clamp 到 1(**真实点击间隔 ≥ 芯片冷却时长,即常见节奏**),ticker 信息已丢失,比例法只余「等效值下限 0.5」(离线复算:系数口径最大偏差 **−0.60**)⇒ 等于把本筹码变成纯负收益;**金品筹码,可进入 Bountiful `astral_rews` 奖励池(2026-09-25 起传奇档开放)** |
| 电磁炮 | `railgun_chip` | 金(传奇) | 充能 ≥ 6(`CHARGE_REQUIRED = 6`)时攻击力 +5(`ATTACK_BONUS = 5`,经 `DiceCombatModifiers`);**仅该玩家本人的近战武器攻击**命中敌对目标时消耗 6 层充能(判据 `DiceCombatEvents#isPlayerMeleeAttack(player, source)`:归属者与直接制造者都是该玩家本人、伤害类型为玩家攻击、主手持近战武器 —— 排除荆棘/反伤与宠物攻击),延迟 1 秒(`STRIKE_DELAY_TICKS = 20`,经 `RailgunStrikeScheduler`)**对目标 3 格内敌对目标降下雷击**并进入 1:00 冷却(`COOLDOWN_TICKS = 1200`)。**雷击伤害 = `STRIKE_DAMAGE_BASE = 5` + 本次攻击(骰战最终)伤害 × `STRIKE_DAMAGE_RATIO = 0.5`,且不低于 `STRIKE_DAMAGE_MIN = 5` 点**——`onAttack` 在伤害结算前段以即时伤害兜底登记,`DiceCombatEvents` 在 `setNewDamage/setAmount` 之后用 `finalDmg` 回填;降雷时经原版 `LightningBolt#setDamage` 覆写字段默认值 5.0F(点火与闪电苦力怕由 `!visualOnly` 分支独立驱动)。雷击为独立的**真伤**伤害源(`astral_dice:true_damage`,登记于 `minecraft:bypasses_armor` → 无视护甲值与盔甲韧性;由 `mixin/EntityThunderHitMixin` 只对电磁炮降下的闪电替换伤害源,标记集合见 `damage/RailgunBolts`,详见「真伤伤害类型」章节)。**命中范围已收窄为仅敌对目标**(= 敌对生物 ∪ 中立生物(宠物除外),见「「敌对目标」判定规范」一节;其余实体整段取消:不受伤也不被点燃),不进入骰战结算、不触发骰神赐福;金品筹码,可进入 Bountiful 奖励池(2026-09-25 起传奇档开放) |
| 原初核心 | `primordial_core_chip` | 金(传奇) | 每消耗 1 层充能获得 1 层赋能(`EmpowerManager.onChargeConsumed`,经 `ChargeManager.consume` 统一挂钩);每层赋能攻击力 +1、防御力 +1(经 `DiceCombatModifiers` 计入,防御力按 1 防御力 = 2 护甲值折算)。赋能上限 10 层、每 0:30 递减 1 层(`DECAY_INTERVAL_TICKS = 600`),卸下筹码清除全部赋能;**金品筹码,可进入 Bountiful `astral_rews` 奖励池(2026-09-25 起传奇档开放)** |
| 电流核心 | `current_core_chip` | 紫(史诗) | ①**使用主动技能时充能 +1**(`CurrentCoreChipItem.onActiveSkillUsed`;普通立牌在 `BaseSignItem.performSkill` 触发成功并开始冷却处调用,需指定目标的立牌在其等待释放成功处——`DiceCombatEvents` 三处——调用,等待超时未释放不发放);②**主动技能冷却中按下主动技能键** → 按剩余冷却占比消耗充能并**立即使主动技能冷却完成**(`BaseSignItem.performSkill` 冷却分支内 `tryFinishCooldown`)。消耗档位:剩余冷却 ÷ **本次冷却实际使用的最大冷却(附件 `sign_active_max_cooldown`;记录缺失时回退 `MAX_COOLDOWN_SECONDS = 180` 秒)**的占比 × `MAX_COOLDOWN_COST = 6` 向上取整,钳制 1~6 点(每 1/6 一档);充能不足则不生效并提示。完成后**不直接释放技能**,需再次按键使用(既有行为不变)。**三态化补充(第二批)**:该「耗充能立即完成冷却」**仅在真实冷却态可用** —— 主动技能处于**锁定(生效中)**态时**不可触发、不消耗充能**,并抛与三态化**同一条**提示「%s:主动技能生效中!」(`msg.astral_dice.sign_active_in_effect`);按键在 `BaseSignItem.performSkill` 的锁定分支即被拦下(该分支判定在冷却分支之前),`CurrentCoreChipItem.tryFinishCooldown` 另加 `isSignActiveLocked` 同判据作纵深防御 |
| 电击手套 | `electric_glove_chip` | 紫(史诗) | 使用效果牌时充能 +1(`CHARGE_GAIN_PER_CARD = 1`);充能不少于 4 层(`CHARGE_REQUIRED = 4`)时,**使用伤害类效果牌**会消耗 4 层充能,并**把「本次可扩散」绑定到这张牌自己投出的那一次伤害**上(2026-10-05 用户裁决**重写**,原「本周期武装」口径已废)——该牌**主目标**命中时,远程/魔法伤害同时命中目标 3 格(`AOE_RADIUS = 3`)范围内的**其他目标**。⚠️ **旧「周期溅伤」已整体删除**:不再有任何玩家级武装状态(原附件键 `electric_glove_aoe` + `isAoeArmed` + `disarmAoe` 三处一并移除,`EffectCardPeriod` 的周期解除与 `resetcardlock` 的复位随之删掉)⇒ **期间其它来源的远程/魔法伤害(原版箭矢、别家法术、以及本牌自己的 AOE 波及)一律不吃扩散**。绑定载体 = 两个调度器 `Pending` 上的 `glovePaid`(四张 FX 牌走 `DamageCardFxScheduler#markLatestGlovePaid(caster, cardStack)`,按 `Kind` 配对;活体书页走 `LivingPageFlightScheduler#markLatestGlovePaid`),**认领失败(该牌本次没投出载体:目标被击杀 / 投出失败)则不扣充能**。⚠️ **定向爆破**:手套扩散**只从其主目标算一次**,爆破自身的 6 格 AOE 走**独立结算段、不带手套窗口** ⇒ **不二次触发、不递归**(2026-10-05 用户裁决)。⚠️ **同一次用量内同一目标只吃一次扩散/波及**(2026-10-05 第二轮裁决「已经吃到一次溅伤的目标应避免重复吃」):手套 3 格扩散与爆破 6 格 AOE 半径 **3 ⊂ 6**、两条枚举共用同一锚点(那张牌的主目标)⇒ **交集必非空**,交集目标会先后被交给 `hurt` 两次。为此该卡本次结算整体包进 `combat/DiceCombatEvents#runAsCardSplashResolution` 开的**先到先得登记窗口**:手套扩散(在 ① 的主目标 `hurt` 内部**同步**跑完)先把被波及目标登记进去,② 的 AOE 循环 `markCardSplashHit` 返回 false 即 `continue` ⇒ 交集按**手套口径**结算一次(= 主目标实际承伤),爆破 AOE 只补 3~6 格那一圈。⚠️ 改造前**只是恰好没翻倍**:手套用 `astral_dice:true_damage`(在 `minecraft:bypasses_cooldown` 里)先落地并写无敌帧,爆破 AOE 用 `astral_dice:card_spell`(不在该标签里)⇒ 被原版「无敌帧内不更高伤害予以差减」削掉 —— 该保证依赖**标签表内容 + 结算顺序**,任一变化即成真·重复吃,故改为结构性登记。⚠️ **触发判定实际是「法伤白名单」而非字面的远程/魔法**:任何经 `DamageEffectCardHandler` 修饰器链的伤害都算,故**活体书页**(`card_spell`)同样触发,且**不要求目标已有标记**(与魔法箭袋相反)、首次打干净目标也扩散;`apply` 为空操作 ⇒ **主目标不吃额外伤害**,唯一表现是 3 格内**其它**敌对目标掉血(单挑时机理上「看不到变化」);扩散用 `astral_dice:true_damage` ⇒ 不进骰战、不影响书页的标记/credit/返还牌。⚠️ **波及选目标用 `isBlessingTarget` 闸门**(与法伤链一致)且**显式排除施法者自己**(`e != ctx.attacker`,2026-09-24 修复;定向爆破同病同批同修)。⚠️ 2026-10-05 起,**该扩散与爆破 AOE 的 `aoeProcessing` 窗口均改为「保存 / 恢复」式**(与 `DiceCombatEvents#runAsInternalAoe` 同款)⇒ 嵌套时不再提前关掉外层窗口;扩散另有独立重入闸门 `gloveSplashSettling`(`runAsGloveSplashSettlement`)⇒ 即便将来 `true_damage` 被加进法伤白名单也不会指数递归 |
| 安全气囊 | `airbag_chip` | 紫(史诗) | 受到致命伤害时消耗 6 层充能(`CHARGE_COST = 6`)使本次伤害无效,随后进入 1:00 冷却(`COOLDOWN_TICKS = 1200`,附件 `airbag_cooldown_end`);充能不足或冷却中不生效。经 `ChipDamageHandler` 在最终伤害阶段以最低优先级拦截,**保命优先级高于磨刀石 > 不死图腾 > 末影骰子**;致命判定一律按**吸收(黄心)之后**的伤害(1.21.1 手动换算 `damage - getAbsorptionAmount()`(下限 0);1.20.1 的 `LivingDamageEvent` 天然在吸收之后);对**无视无敌**(`DamageTypeTags.BYPASSES_INVULNERABILITY`,如 `/kill`、其它模组真伤)的致死伤害**同样有效**(伤害阶段不再按该标签排除),**但虚空伤害 `minecraft:out_of_world` 例外**——虚空击杀优先级最高,气囊与磨刀石一律不阻止(刻意**只按伤害类型**排除 `out_of_world`:同一标签还含 `generic_kill`,一律查标签会把 `/kill` 也变成不可救);并另有死亡事件兜底(`EventPriority.HIGHEST`:绕过伤害管线直接致死时取消死亡并抬血到 1,同样跳过 `out_of_world`)。**另(2026-10-15 用户裁决追加能力):受到伤害时充能 +1(冷却 15 秒)** —— 挂点 `LivingDamageEvent.Pre`(`AirbagChipItem#onIncomingDamage`,`HIT_CHARGE_GAIN = 1`;任意伤害来源,含环境伤害与自伤,刻意不做敌对/来源收紧),冷却记在**独立附件** `airbag_hit_charge_cooldown_end`(`HIT_CHARGE_COOLDOWN_TICKS = 300`)上 ⇒ 与保命冷却 `airbag_cooldown_end`(1:00)**互不干扰**(保命冷却中照样攒充能;被气囊自己无效化的那一击同样照常 +1);⚠️ **同拍耦合(2026-10-15 复核登记,认作预期)**:`onIncomingDamage` 为 NORMAL 档、先于 LOWEST 档的保命判定落地 ⇒ 5 层充能的玩家吃致命一击时,本击的 +1 会先把他顶到 6 层而获救;且「鼠鼠护盾完整吃掉的一击」也照常 +1(未加 ChipDamageHandler 那条早退守卫) |
| 无线输电杆 | `infinite_grid_chip` | 紫(史诗) | ①效果牌出牌数 +1(`EffectCardPeriod.registerFixedSource`,与大背包 / 忍术飞镖同款「佩戴即提供」);②**每次获得充能时**使自身周围 **8** 格内的**其他**友方玩家各获得 **1** 层充能。钩子 = `ChargeManager#addStacks` 在**层数实际增加**时回调 `InfiniteGridChipItem#onChargeGained`(与「消耗充能 → `EmpowerManager#onChargeConsumed`」对称;一次调用无论加几层只广播一次)。**防递归**:广播走 `ChargeEffect#addStacks` **直通道**(不经 `ChargeManager`) + reentrancy 守卫 `broadcasting` 双重保险。队伍口径 = 有队伍仅同队、无队伍为半径内所有其他玩家(半径自算 `distanceToSqr <= 64`)。**已登记进 `ChargeManager.isChargeChipItem` 名单**(漏登记 ⇒ 该筹码持有者看不到充能图标)。tooltip = 文案 + `addChargeCounter` |

注意事项:
- 充能类筹码的获得/消耗一律经 `ChargeManager.addStacks/consumeOne`(见「充能流派规范」),禁止直接操作 MobEffect 层数。
- **每个充能筹码的 tooltip 一律追加「当前充能」计数器,统一格式无例外**——新增充能筹码时,除注册/模型/配方/tooltip 文案外,必须在其 `stack.is(...)` 分支调用 `addChargeCounter`(格式与 lang key 见「充能流派规范 → 充能筹码一律追加充能点数计数器」)。
- 跃迁引擎的 Waystone 联动为**反射式可选接入**:未安装 Waystones 时自动降级,不影响构建与运行。⚠️ 其反射目标须逐条来自实物（《第三方联动取源与反射纪律》§2）。

### 无流派（Other）

| 中文名 | 注册 id | 品质 | 效果 |
|---|---|---|---|
| 魔法秘典 | `magic_tome_chip` | 紫 | 每使用 3 张效果牌,复制最后一张使用的效果牌并返回物品栏(独立计数,**卸下筹码/死亡时清除计数**) |
| 大背包 | `big_backpack_chip` | 紫 | 效果牌出牌数 +1(固定来源) |
| 拳击手套-初/中/高级 | `boxing_gloves_low_chip`/`medium_chip`/`high_chip` | 蓝/紫/金 | 骰神赐福攻击力 +2/+4/+8(`BONUS_LOW/MEDIUM/HIGH`,`DiceCombatModifiers` 攻击修饰器) |
| 速度轮滑-初/中/高级 | `speed_skates_low_chip`/`medium_chip`/`high_chip` | 蓝/紫/金 | 移动速度 +5%/+15%/+25%(`SPEED_LOW/MEDIUM/HIGH`,属性修饰器) |
| 摩托头盔-一般/中级/高级 | `moto_helmet_low_chip`/`medium_chip`/`high_chip` | 蓝/紫/金 | **防御力** +2/+4/+6(常量 `DEFENSE_LOW/MEDIUM/HIGH`;代码层按 `ARMOR_PER_DEFENSE = 2` 折算为真实护甲 `Attributes.ARMOR` +4/+8/+12);盔甲韧性 +2 仅高级(属性修饰器)。**防御力口径:文案一律写「防御力」并保持该数字,护甲值只在代码层换算,禁止在文案里写护甲值** |
| 夹心饼干-一般/可口/美味 | `sandwich_low_chip`/`medium_chip`/`high_chip` | 蓝/紫/金 | 最大生命值 +4/+8/+8(属性修饰器);美味额外:最大生命值超过 20 点时,超出部分每 4 点生命值 +1 攻击力(经 `DiceCombatModifiers` 攻击修饰器计入,见 `SandwichChipItem.getAttackBonus`) |
| 肾上腺素-一般 | `adrenaline_low_chip` | 紫 | 生命值为 50% 或更低时:攻击力/防御力 +3(1 防御力 = 2 护甲值,代码折算为真实护甲) |
| 肾上腺素-高效 | `adrenaline_high_chip` | 金 | 生命值为 50% 或更低时:攻击力/防御力 +8(1 防御力 = 2 护甲值,代码折算为真实护甲);触发加成时被敌方攻击:20% 概率闪避单次攻击 |
| 磨刀石 | `whetstone_chip` | 紫 | 生命值为 50% 或更低时:攻击力 +4、受到伤害 -2;生命值 > 1 点时:使受到的伤害不超过剩余生命值(至多扣到剩 1 点,不会因一次伤害被击倒;⚠️ **入参口径 = 吸收(黄心)之后仍会扣的生命** —— 1.21.1/26.1.2 由 `ChipDamageHandler` 换算后传入、并把省下的部分扣回事件(黄心消耗量不变),1.20.1 事件天然在吸收之后;**该保命能力每次生效后进入 1:00 冷却**(附件 `whetstone_guard_cooldown_end`,只在 cap 实际削减了伤害时写入),冷却中该保护不生效、-2 减伤与攻击力 +4 不受影响;**保命优先级低于安全气囊** —— 致命一击先由气囊接,气囊不可用(未佩戴 / 冷却中 / 充能不足)才轮到本条) |
| 诅咒之剑 | `cursed_sword_chip` | 蓝 | 装备时始终受到青之诅咒(护甲 -20%、韧性 -50%);骰神赐福期间每击杀 1 个不少于 20 血的敌对目标攻击力 +1(每次赐福至多触发 1 次,上限取**前置库常量** `GameplayConstants.CURSED_SWORD_BONUS_MAX`(**当前 32**;2026-10-02 由 16 上调,随该次改动库版本升 `1.0.6` → `1.0.7` / `1.0.6-alpha.1` → `1.0.6-alpha.2`;原配置文件项已移除);**累计加成死亡不清、只有真正卸下筹码才清除**,青之诅咒效果仍在卸下时移除) |
| 复仇之戟 | `revenge_halberd_chip` | 紫 | 装备时若身上出现指定负面/诅咒效果(攻击类:虚弱/缓慢/挖掘疲劳/失明/黑暗/蓄风/盘丝/渗浆/寄生/青之诅咒;防御类:饥饿/反胃/中毒/凋零/袭击之兆/试炼之兆/标记),攻击力 +6、防御力 +6(代码折算护甲 +12)(每类只触发一次,不叠加)。 ⚠️ 2026-09-24:文案(tooltip + 手册)已**删去「每类只触发一次」与「不叠加」**——行为不变,只是不再说明。**1.20.1 侧仅支持该版本存在的效果**:攻击类只有 虚弱/缓慢/挖掘疲劳/失明/黑暗/青之诅咒,防御类只有 饥饿/反胃/中毒/凋零/标记(蓄风/盘丝/渗浆/寄生 为 1.21 新增、袭击之兆/试炼之兆 为 1.21 新增),故 1.20.1 的 lang 文案按此删减——**这是两子项目 lang 允许差异的唯一登记项** |
| 贯穿之铳 | `piercing_gun_chip` | 金 | **佩戴时**对目标造成的远程/魔法伤害额外增加目标防御力点数(**无「已使用伤害效果牌」前提、无任何目标范围判定**,2026-09-24 起与忍术飞镖**完全同形**;目标侧由法伤链的 `isBlessingTarget` 闸门统一把关)(**公式 = 2 + min(护甲,20)÷2 + 1.4×韧性,结果向下取整**;与骰战 `defensePower` 前三项逐字同构、与骰战界面显示口径一致;不含防御骰/防御卡。护甲上限 20 与骰战一致,来源为原版 `CombatRules.MAX_ARMOR`) |
| 探天卫星 | `satellite_chip` | 金 | 物品栏中轨道炮少于 6 张时每 1:00 补充 1 张;使用轨道炮后本轮出牌数 +1(每 1:00 仅一次);**佩戴即生效:效果牌的目标选择距离 +50%**(2026-10-03 用户裁决,取代原「轨道炮生效期间远程/魔法击杀敌方目标后获得一张随机效果牌」;只作用于效果牌,与「书页射程」相加、上限 64 格) |
| 会员推荐信 | `member_recommendation_chip` | 蓝 | 每次触发骰神赐福时获得一张随机卡牌(`MemberRecommendationChipItem.onBlessingStart`,由 `DiceCombatEvents` 赐福触发块调用,卡池 `CardCategory.ALL`);**2026-10-08 追加能力**:装备期间**自己商店内所有卡牌价格恒 -1 星币**(非随机、卸下即失效;与经商立牌的 10% 降价叠加后可为 **0** —— 用户明确「价格降低至 0」;`MemberRecommendationChipItem#shopPriceReduction` → `CardShopMenu#priceOf`) |
| 书签 | `bookmark_chip` | 蓝 | 使伤害效果牌伤害加成 +2(2026-10-15 用户裁决 +1 → +2;`BookmarkChipItem.damageBonus`,`DAMAGE_BONUS = 2`,无上限、无计数;经 `SpellDamageRegistry.effectCardDamageBonus` 计入激光/板砖/轨道炮/定向爆破/活体书页) |
| 小猪存钱罐 | `piggy_bank_chip` | 蓝 | 每使用 2 张效果牌(`CARDS_REQUIRED = 2`)获得 3 星币(`COIN_REWARD = 3`);计数存附件 `piggy_bank_use_count`,卸下清除(`onChipUnequip`),与魔法秘典/忍者立牌计数互不关联 |
| 智能手表 | `smart_watch_chip` | 紫 | 玩家物品栏中卡牌数量不足 6 张(`CARD_THRESHOLD = 6`,2026-09-24 由 10 下调)时,**每击杀 1 个敌对目标**获得一张随机卡牌(`SmartWatchChipItem.onHostileKilled`,`LivingDeathEvent` + `HostileTargets` 判定,无冷却无计数;达到阈值后不再发放) |

注意事项:
- **【已被取代（2026-09-18 目标选择器迁移）】需指定目标的三个立牌(占星师/秘密侦探/枪匠)的释放触发条件与骰神赐福完全一致**:近战武器攻击(`isMeleeWeaponAttack`)+ 目标符合赐福判定(`isBlessingTarget`),三个立牌的释放块共用同一外层判定,禁止再附加"普通敌对生物"等额外限制。（**现状**：这三个立牌的**主动**已迁到目标选择器、**改由主动技能键触发**，攻击路径已无任何立牌释放逻辑 —— 见 `DiceCombatEvents` 的「不再于攻击时自动释放」注释；攻击路径只保留枪匠**被动**「攻击已带破绽的目标 ⇒ +1 层弱点识破」。另：**游戏大师 `ren` 同样需指定目标，但只由主动技能键触发，从不走攻击释放**。本条目仅存历史沿革。）
- **「破绽」在持续 2:00 内始终有效**:该期限内目标的**每一次**攻击都会被枪匠闪避并触发一次反击;`moses_dodge_counter_rewarded` / `moses_broken_attack_rewarded` 只用于限制"每目标每段破绽的弱点识破层数 +1",**不得**用来拦截闪避/反击本身(曾因把奖励标记当作闪避门槛导致只生效一次);重新施加破绽时两个标记都会被重置。
- **百分比计算的「下限为 1」策略(必须遵守)**:任何按比例算出的产出/伤害(经商立牌兑换 +50%、星币锤 30% 攻击加成、治疗类牌按最大生命百分比等)在截断后不足 1 时一律按 **1** 计,禁止出现"按比例算出来是 0"的情况。**例外(有明确数值下限,不再走 1)**:大当家立牌溅射 88% 下限 **5 点**(`FenSignItem.SPLASH_DAMAGE_MIN`)、电磁炮雷击下限 **5 点**(`RailgunChipItem.STRIKE_DAMAGE_MIN`);新增此类"下限高于 1"的比例伤害必须在常量里显式声明下限,不得只依赖 1 的兜底。**同理:凡有数值上界的比例加成,上界也必须在常量里显式声明** —— 先例 `StarCoinHammerChipItem.MAX_ATTACK_BONUS = 100`(星币锤 30% 攻击加成,2026-09-27 用户平衡性调整新增)。
- 属性类筹码(速度轮滑/摩托头盔/夹心饼干)覆写 `ICurioItem.getAttributeModifiers`,修饰器 id 用 `BaseChipItem.attributeModifierId` 按物品派生(同属性不同筹码不得共用 id,否则后装覆盖先装)。
- **防御力口径(必须遵守)**:面向玩家的文案一律写「防御力」并保持设计数值;护甲值(原版 `Attributes.ARMOR`)只在**代码层**按 `1 防御力 = 2 护甲值` 换算(`MotoHelmetChipItem.ARMOR_PER_DEFENSE`、`DiceCombatModifiers.setDefenseArmorBonus`),禁止在文案里直接写护甲值;攻击/防御加点统一经 `DiceCombatModifiers` 注册。
- **攻击/防御类筹码加成的生效窗口**:所有经 `DiceCombatModifiers` 注册的攻击/防御修饰器(拳击手套/标靶/手电筒/电流剑/高级外设/夹心饼干-美味/肾上腺素/磨刀石/复仇之戟/鹰眼瞄具)只在**骰神赐福期间的骰战**里结算(`DiceCombatEvents` 在无赐福时提前 return);文案惯例是仅在措辞本身需要区分时标注「骰神赐福期间」(如拳击手套),其余条目按条目自身语义书写。⚠️ **鹰眼瞄具自 2026-10-15 起不在本清单内** —— 其加成改走额外加伤通道(`registerExtraDamageModifier`,与手电筒-爆闪同款),`ctx.eagleScopeMarkLevel` 仅在赐福期间写入 ⇒ 门控与原先逐字一致;额外加伤只在骰战结算段求值(同一「骰神赐福期间的骰战」窗口)。
- **「跟随骰神赐福显示」的 HUD 指示器(必须遵守,2026-09-27 用户裁决)**:凡**只在骰神赐福期间才可能生效**的筹码加成(美工刀/手电筒-强光/瞄具等),其 HUD 状态图标**必须**把 `player.hasEffect(ModEffects.DICE_BLESSING)` 作为**必要前置**——赐福结束即隐藏。理由:图标是「加成生效中」的可见提示,若在无赐福时仍显示,玩家会误以为加成可用,而实际 `DiceCombatEvents` 早已提前 return、一点都不会结算。
  - 落地范式:**各线** `event/PlayerTickEvents#updateCutterEffect` 复用 `refreshIndicator(player, <effect>, shouldShow)`(需要显示且缺失/剩余 ≤ 20 tick 时施加 100 tick、`ambient=false, visible=true, showIcon=true`;不需要显示且存在时经 `ModEffectRemoval.remove` 内部移除)。**不要**每 tick 无条件 `addEffect`(会产生效果更新/同步包风暴)。
  - 裁决口径:① 美工刀 `cutter_ready`/`cutter_blade_ready` = `佩戴 && 生命≥60%(或 `papara_bite`)&& 赐福中`;② 手电筒-强光 `flashlight_ready` = `佩戴 && 赐福中 && 星光/4 ≥ 1`(即「确有加伤」才显示);③ 未来同类筹码照此办理。
  - ⚠️ **`showIcon` 与 `visible` 缺一不可**:`visible` 控制世界粒子、`showIcon` 控制 HUD 图标;五参构造 `(…, ambient, visible)` 会把 `showIcon` 一并设为 `visible` ⇒ 传 `false` 会连 HUD 图标一起关掉。本模组状态效果一律用六参 `(…, false, false, true)`。
  - ⚠️ **图标纹理**:按「效果图标取材规则」——无专用图标时用载体物品图标(`textures/mob_effect/flashlight_ready.png` = `textures/item/flashlight_chip.png` **逐字节复制**;`cutter_ready`/`cutter_blade_ready` 同理来自对应筹码贴图)。新增效果须**各线**同时补 `mob_effect/<id>.png` + 三语 lang 键 `effect.astral_dice.<id>`(键序按字母序插入)。
- **筹码配方分两档且互不越界（必须遵守）**：非进阶筹码走统一规范，**进阶筹码（15 个）一律遵循「通用升级」模板**（蓝→紫 `LGL/GTG/PPP`、紫→金 `RDR/DTD/GGG`），任何筹码配方统一/生成工作**只作用于非进阶筹码**、不得改写进阶筹码；肾上腺素-高效同样沿用通用紫→金模板，**无例外**。完整规则与模板表见「筹码一览 → 筹码配方规范」。
- 魔法箭袋追踪在**伤害效果牌**使用后开启(2026-09-24 用户裁决第二版:只统计伤害效果牌、取消活体书页例外 —— 判定见 `BaseEffectCardItem.isDamageEffectCard`;返还卡类型映射见 `BaseEffectCardItem.cardByTypeId(String)`,旧文档里的 `MagicQuiverChipItem.effectCardByType` 已不存在,2026-09-19 修正)。⚠️ **2026-10-15 用户裁决**:记录语义由「第一张使用的效果牌」改为「**本次使用的那张**」(每次使用都覆盖 ⇒ 返还的永远是最近一次使用的那张;冷却中不记录);附件注册 id 仍为历史名 `magic_quiver_first_card`(Java 侧已改名 `MAGIC_QUIVER_LAST_CARD` / `getMagicQuiverLastCard`)。
- 星币锤/银行卡-用不完的赐福开始/结束钩子位于 `combat/DiceCombatEvents.onLivingDamagePre`(triggeredBlessing 块)与 `DiceCombatEvents.onDiceBlessingExpired`(顶部,早于骰子检查);会员推荐信走同一赐福触发块(`onBlessingStart`),大碗炖肉走 `onDiceBlessingExpired`(`onBlessingEnd`)。
- **「效果牌伤害加成」只有一个汇总出口(必须遵守)**:忍者立牌「效果牌伤害增益」(`komachi_damage_bonus`)与书签筹码等任何新增的伤害效果牌加成,**一律**经 `combat/SpellDamageRegistry.effectCardDamageBonus(Player)` 汇总后计入法伤(激光/板砖/轨道炮/定向爆破/活体书页),禁止在各筹码/牌内自行叠加或另开出口;tooltip 同样按观看者实时读取该汇总值,保证显示与结算一致。
- **立牌伤害加成的静默安全上限 = 120(2026-09-19 用户要求,必须遵守)**:忍者立牌「效果牌伤害增益」与调查员立牌累计页数(`rin_pages`,只作用于活体书页命中伤害)**各自的加成上限为 `SpellDamageRegistry.SIGN_DAMAGE_BONUS_CAP = 120`**,由唯一入口 `SpellDamageRegistry#cappedSignDamageBonus(int)` 夹取(`effectCardDamageBonus` 夹忍者那一项、`livingPageBonusPages` 夹页数那一项);书签筹码的固定加成**不在**此列。⚠️ **口径是「不说明不提示」**:不得为此新增任何 tooltip 文案 / actionbar 提示 / lang 键或配置项(玩家侧只表现为数值不再增长);存储值本身仍继续累计(不做写入侧截断),夹取只发生在读取出口 ⇒ 换牌/卸下再戴回不会丢进度。`ModTooltipHandler` 的忍者计数行也走同一入口,故 tooltip 与结算**恒一致**。
- **法伤作用域里的「军火类黑名单保险」现由公共配置控制(2026-09-19,必须遵守)**:`SpellDamageRegistry.isSpellDamage()` 的第一道判定是军火类排除(按伤害类型 msgId 与弹丸实体类名关键词 `bullet`/`gun`/`firearm`/`cannon`/`shell`/`missile` 识别,实现在私有方法 `isFirearmDamage`)。该排除原先**写死**,现改由公共配置 **`allow_firearm_damage`(默认 `false`)** 控制,库侧常量为 **`GameplayConstants.ALLOW_FIREARM_DAMAGE`**(库 `1.0.0-SNAPSHOT.12` 起才有该字段):`false` = **默认仍屏蔽**(枪弹/炮弹类伤害不计入法伤、吃不到任何法伤加成,**与历史行为逐字等价**);`true` = 该类伤害不再被关键词直接排除,改为与其他弹射物一样继续走白名单 matcher 判定。⚠️ 三条硬约束:① 该常量由消费方 `ModCommonConfig.snapshot()` 构造 `GameplayConfigValues`(record,**位置即契约**)后经 `GameplayConstants.applyConfig(...)` 推入(库不读配置文件),本次是**末尾追加第 7 分量**`allowFirearmDamage`,消费方实参顺序必须同步,增删/改序会让消费方编译期失败;② 库侧 `applyConfig` 里**必须**有 `ALLOW_FIREARM_DAMAGE = config.allowFirearmDamage();` —— 漏了会**静默**停在默认 `false`(玩家改成 `true` 也不生效、不报错);③ 配置在**启动时**读取(`FMLCommonSetupEvent`,无 reload 监听),改后需重启。另注:该开关只决定「是否被排除」,**不等于**「一定计入法伤」(仍需 matcher 命中)。
- **军火(枪弹/炮弹/**激光武器**/**爆炸类**)判定自 2026-10-03 起为「证据表驱动」(必须遵守)**:`SpellDamageRegistry.isFirearmDamage` 不再只靠关键词 —— 判定顺序为 ① **42 个精确伤害类型 key**、② 5 条**军火弹丸包名前缀**、③ 关键词兜底(仅服务未纳入分析表的模组)。证据表落在 **`tools/firearm-detection-evidence.json`**(逐条附 `messageId`、弹丸类继承链、jar 名与版本),守卫脚本 **`tools/verify_firearm_detection.py`**(校验各线同构 + 与证据表逐项一致 + 回查实物 jar,0 = 通过)。⚠️ 两处**已修复的漏判**(旧关键词法的必然结果):① **沉浸工程左轮全家族** —— 其弹丸 `IEProjectileEntity extends AbstractArrow`(会命中法伤白名单 matcher #1),而伤害标识 `ieRevolver_*` 里**没有 `gun`/`bullet` 子串** ⇒ 左轮子弹被当成法伤吃满加成;② **卓越前线霰弹** —— `GrapeshotEntity extends FastThrowableProjectile extends ThrowableItemProjectile`(同样命中 matcher #1),标识 `grapeshot_hit` 也无关键词。⚠️ 另记一处**肯定性**证据:**方块前线**唯一伤害类型的标识是 **`generic`**(字面与枪弹无关),且其 1690 个类全部混淆、无任何弹丸实体 ⇒ **只能**按伤害类型 key 命中。🆕 **2026-10-03 用户追加**:证据表补入卓越前线的 **3 个激光武器类型**(`laser`/`laser_headshot`/`laser_static`)与 **5 个爆炸类类型**(`projectile_explosion`/`custom_explosion`/`vehicle_explosion`/`mine`/`lunge_mine`)—— 其弹丸与爆炸装置同样落在 matcher #1 范围内。未纳:载具/近战/维修通道(`air_crash`/`vehicle_strike`/`drone_hit`/`shock`/`super_star_*`/`phosphorus_fire`/`burn`/`ammo_consumption`/`beast`/`repair_tool`)。⚠️ 改这张表必须**同时**改证据 JSON 与各线常量,否则守卫脚本报错。
- **定向爆破 AOE 伤害口径(2026-09-13 用户裁决 B / 2026-10-04 迁移,必须遵守)**:对选中目标周围 6 格内其他目标造成的 AOE 伤害 = **定向爆破自身 5 点 + 效果牌伤害加成(书签/忍者)**,**不**计入激光/板砖/轨道炮/活体书页等其它伤害牌自身加成;与主目标**同值、同一时点**结算。⚠️ 2026-10-04 起该段实现位于 `combat/DamageCardFxScheduler#resolveBlast`(不再在 `SpellDamageRegistry` 的修饰器里;旧文档所称的回归用例 `DIRECTIONAL-BLAST-AOE` 已不存在,勿引用)。⚠️ **与电击手套的关系(2026-10-05 用户裁决)**:本段 AOE 与电击手套的 3 格扩散**各自独立结算** —— 手套只从**命中的主目标**算一次,且本段的**每一次波及命中都不带手套扩散窗口**(`applySpellDamageAmount` 的 `gloveSplash` 参数在本段传 false / 本段直接 `hurt`)⇒ **不二次触发、不递归**。⚠️ **去重(2026-10-05 第二轮裁决)**:本段 AOE 循环在 `DiceCombatEvents#markCardSplashHit(e)` 返回 `false`(该目标本次用量内已吃过电击手套 3 格扩散)时**跳过**它 ⇒ 一次用量内同一目标只结算一次;本段连同 ① 的主目标命中整体包在 `runAsCardSplashResolution` 窗口内,**未开启窗口时登记恒放行**(激光/板砖/轨道炮/活体书页这些单枚举牌行为不变)。
- **伤害效果牌(对怪激光 / 对怪板砖 / 轨道炮 / 定向爆破)的 FX 与结算时点(2026-10-04 用户裁决,必须遵守)**:四张牌由「自身牌 + 使用后获得 1:00 远程/魔法增伤」改为「**目标选择器**(`TargetType.CREATURE`,手持即选) + 对选中目标直接造成法术伤害」,且**伤害不落在使用瞬间,而是在 FX 动画播到命中时点才结算**。唯一执行器 = `combat/DamageCardFxScheduler`(各线各一份;fabric 由 `AstralDiceMod#registerListeners` 显式登记)—— 时序(`DELAY_TICKS=10` 起手延迟 / `BEAM_TICKS=20` 光束持续 / 板砖 `BRICK_HOVER_TICKS=3` + 自由落体 0.30/0.22/2.40 + 接触帧 1 tick)与伤害公式(固定基础值 + `SpellDamageRegistry.effectCardDamageBonus`)都只在那一处,禁止在牌内自行结算或另开通道。伤害类型 = `ModDamageTypes.cardSpell`(法术伤害,与活体书页同链),且必须用 `DiceCombatEvents.runAsInternalAoe(...)` 包裹—— 法术伤害源的 `getEntity()` 仍是施放者,不包裹会被当成玩家直接攻击重走骰战。音效:释放 = `damage_effect_card_cast`(四张共用;`BaseEffectCardItem#playUseSound` 对 `isDamageFxCard(...)` **静默**,避免与通用出牌音叠加)、命中 = `monster_laser_hit` / `monster_brick_hit` / `orbital_strike_hit` / `directional_blast_hit`。
- **四张伤害效果牌的「增伤能力」已移除但接口保留(2026-10-04)**:`SpellDamageRegistry` 里四个`monster_laser` / `monster_brick` / `orbital_strike` / `directional_blast` 修饰器 `isActive` **恒 false**(骨架与 `apply` 公式保留,便于日后恢复);四个 `MobEffect` 仍在 `ModEffects` 注册但**不再被任何牌施加**;`ModTooltipHandler#addActiveDamageBonusTooltip` 骨架保留但**无加成时不显示该行**(避免出现「…提升:0」)。⚠️ **重新启用任一修饰器前必须先删掉 `DamageCardFxScheduler` 里对应的结算**(定向爆破的 AOE 已整段迁过去),否则重复结算。
- **扩散伤害(顺劈/溅射/法伤波及/投掷落地/流星/轨道轰炸)的递归防护口径(2026-10-05,必须遵守)**:
  ① **扩散/追加伤害的伤害源一律用 `directEntity == null` 的类型**(`ModDamageTypes.trueDamage` / `skillDamage` /
  `extraDamage` / `unreducibleDamage`)—— 这样 `DiceCombatEvents#onLivingDamagePre` 的
  `directEntity instanceof Player` 闸门天然早退,被波及目标不会重走骰战结算;**唯一**以玩家为 directEntity 的注入
  是「反击」(`diceDamage`),它走 `counterDepth` **深度计数**。
  ② **每次扩散必须包在 `DiceCombatEvents.beginAoe()/endAoe()` 内部波及窗口内**,闸门顶部
  `if (isInternalAoe() || counterDepth > 0) return;` 统一早退。
  ③ ⚠️ **窗口必须是深度计数**(2026-10-05 由布尔 `aoeProcessing` 升级):实测存在**嵌套** ——
  活体书页命中(`LivingPageImpact` 开窗)→ 该伤害是 `astral_dice:card_spell`、命中法伤白名单 ⇒
  进入 `DamageEffectCardHandler` → `onHit` 再开定向爆破/电击手套的窗 ⇒ 布尔下内层 `endAoe()` 会
  **提前清零外层守卫**(与已修复的 `counterProcessing` 同类缺陷)。
  ④ **`ModDamageTypes.cardSpell(...)` 不得用作扩散伤害源**:它是法伤白名单里**唯一**的本模组类型,
  用作波及即形成「波及 → 法伤链 → 再波及」无限递归(`SherryThrowManager` 的类注释早已记录该裁决)。
  ⑤ **同一次扩散内目标不重复**:一律用 `getEntitiesOfClass`(天然去重);除大当家「战斗爽·溅射」
  **刻意含主目标**(且只结算 1 次、对主目标临时清零无敌帧)外,其余扩散点均显式排除主目标与施法者。
  不变量由 `tools/verify_aoe_spread_invariants.py` 钉住(A1 窗口早退 / A2 旧布尔退役 / A3 开窗配对 /
  A4 扩散伤害不得用会重入法伤链或骰战的类型 / A5 `beginAoe()` 的**下一行必须**是 `try {`)。
  ⚠️ **A5 不是形式洁癖**:`beginAoe()` 与 `try` 之间若夹了会抛异常的语句,配对的 `endAoe()` 不会被调用 ⇒
  守卫卡死,此后**所有**骰战结算都会被早退(表现为「打谁都不结算骰战」)。
  ⚠️ **开发线例外（2026-10-06 反向合并同步）**：四张伤害效果牌的 FX 重做把「定向爆破 AOE」整段搬到了 `combat/DamageCardFxScheduler#resolveBlast`（**已不在修饰器链里**）⇒ 该段的波及用 `astral_dice:card_spell` 也**不会**「再波及」（链里已无对应修饰器可被触发）；符卡-祸的立即命中同属此例外。其递归由**开发线新增的两道闸门**结构性挡住：`combat/DiceCombatEvents#gloveSplashSettling`（扩散结算重入闸门）与 `#markCardSplashHit`（一次用量内同一目标只结算一次，先到先得）。据此 `tools/verify_aoe_spread_invariants.py` 的开窗期望表与 A4 白名单已按开发线架构同步（`SpellDamageRegistry` 2 → 1；新增 `DamageCardFxScheduler` 2、`HuoCardItem` 1）。
- **文案口径:「攻击时」= 触发骰神赐福的规则(近战武器 + `isBlessingTarget`)**;当描述的是效果伤害时,一律写成「使用远程/魔法伤害」(斜杠可写作「或」),不得混用「攻击时」指代效果伤害。
- **近战武器攻击判定(骰战 / 骰神赐福门控)自 2026-10-03 起 = **黑名单**(必须遵守)**:`DiceCombatEvents.isMeleeWeaponAttack` 只排除 **空手 / 盾牌 / `ProjectileWeaponItem`(弓/弩/各模组弹弓) / `BlockItem` / 枪械本体(`isFirearmItem`) / 非武器工具(`Items.SHEARS`|`Items.FISHING_ROD`|`Items.FLINT_AND_STEEL`|`Items.BRUSH`)** **六项**,其余**一律计入** —— 包括**全部挖掘工具**(镐/锹/锄/斧)与各模组武器。⚠️ **「非武器工具」一条系 2026-10-03 同日二版按用户裁决补入**(黑名单回退时曾一度重新计入,现已排除);它**必须排在显式纳入清单之后**,否则将来某模组的合法武器若恰好是这四件的子类会被误杀。目的 = 兼容**不继承** `SwordItem`/`PickaxeItem` 的第三方模组(匠魂/灾变那类自带武器体系者)。⚠️ **2026-10-03 当天曾一度改为「按原版物品标签的白名单」,随即按用户裁决回退** —— 白名单会把上述模组整类漏掉;若将来再有同类诉求,**正确做法是给该模组加白名单例外,而不是退回白名单主体**。⚠️ **显式纳入清单 `MELEE_WEAPON_EXTRA_INCLUDES`(按注册名)优先于所有排除**:`enigmaticlegacy:eldritch_pan`(1.20.1 联动模组的饕餮之锅,`TieredItem`,不在任何物品标签里)与 `enigmaticdelicacy:voracious_pan`(1.21.1 联动模组的饕餮之锅,`BlockItem`,同时可放置)⇒ **后者必须靠这一步才不会被 `BlockItem` 排除**。⚠️ 判据一律用**接口 + 注册名**,**不得**引用 `SwordItem`/`PickaxeItem`/`DiggerItem`/`TieredItem` 等类名(26.1.2 已把这几类整体重构掉)。⚠️ 消费方 `isPlayerMeleeAttack`(电磁炮)与 `FateGuidanceCardItem` 自动继承本口径。
- **效果牌可选中生物自 2026-10-03 起 = `CreatureTargets.isCreatureTarget`(必须遵守)**:**只服务伤害效果牌**(活体书页 `LivingPageItem` / 符卡-祸 `HuoCardItem`),口径 = `HostileTargets.isHostile(e)` ∪ **未驯服的可驯服生物**(`CreatureTargets#isUntamedTamable`:未驯服的 `TamableAnimal`(狼/猫/鹦鹉)或无主的 `OwnableEntity`(马/驴/骡/骆驼/羊驼)),并显式排除 `Npc`(村民/流浪商人)。⚠️ **已驯服的宠物与已被认领的坐骑不计入**。⚠️ **立牌选择器 / 法伤闸门 / 飞星 / 派对关系仍走 `HostileTargets` 原口径** —— 对应 `TargetType.CREATURE` / `CREATURE_OR_RIVAL`(库 `1.0.9` 起;**追加在枚举末尾** ⇒ 既有 ordinal 不变,消费方 `TargetType.values()[ordinal]` 的网络编码兼容)。⚠️ 判据只用三平台签名一致的接口(`TamableAnimal#isTame` / `OwnableEntity#getOwner`);**不得**用 `getOwnerUUID()`(26.1.2 已删)或任何类名/包路径(26.1.2 把 `animal/horse/**` 改名 `animal/equine/**`、把 `AbstractVillager` 移到 `npc/villager/`)。取证与完整理由见 `CreatureTargets` 类注释。
- **效果牌操作方式文案统一(必须遵守,2026-09-25 二次改口径:tooltip 两行式)**:凡**目标选择器类**效果牌(加急加快 `express_delivery` / 奢华大餐 `luxury_feast` / 狂暴 `berserk` / 你有我有 `you_have_i_have`),tooltip 一律**两行** —— **第一行 = 精简用法**,固定写「§e左键§7 对准其他玩家使用，§e右键§7 对自身使用」(不能自用的你有我有写「§e左键§7 对准其他玩家使用（不能对自己使用）」);**第二行 = 该牌本身的功能**,只写效果、不写释放手势与消耗规则(加急加快 = 使目标获得 迅捷 II (1:00);奢华大餐 = 治疗目标及 6 格内友方玩家,各恢复使用者最大生命值 30%%;你有我有 = 自身与目标各获得一张随机卡牌;狂暴 = 攻击力 / 受伤 / 持续时长的效果行)。三张单键牌用**值内 `\n`** 分行(`tooltip.astral_dice.card.{express_delivery,luxury_feast,you_have_i_have}`);狂暴的卡牌 tooltip 由 `ModTooltipHandler` 组装 ⇒ 用法行用 `tooltip.astral_dice.card.berserk`、功能行复用 `effect.astral_dice.berserk.description`(该键同时是「狂暴」状态自身的描述,故**只留效果、不留用法**)。⚠️ **2026-09-19 改口径(用户裁决:「描述过于复杂」+「伤害数字未染色」)**:**活体书页**(`living_page`)是首个**敌对目标**选择器类效果牌,其 tooltip **不再两行**,改**一行** —— 用法并入效果句,键 `tooltip.astral_dice.card.living_page`,值 =「瞄准敌对目标使用，对目标造成 §e%s§7 点法术伤害，并施加一层“标记”。命中已有 §e3§7 层及以上标记的目标时，本出牌周期出牌数 §e+1§7」(`%s` = 随观看者实时计算的 `SpellDamageRegistry#livingPageImpactDamage`);`tooltip.astral_dice.card.use_on_enemy` 自此为**死键**(键保留、勿删,与 `target_select.active` 同类)。⚠️ **行内数值染色必须走 `tt(...)`**(该类里 = `ModTooltipHandler#tt`:`String.format` 之后把整串包成**一个** `literal`)——**禁止** `Component.translatable(key, 数值).withStyle(…)`:数值参数会成为**继承父样式的兄弟组件**,行内 `§e` 只覆盖它**前面**的文本 ⇒ 数字仍显示灰色(即用户报告「伤害数字未染色」的根因)。⚠️ 同一写法在另外四张伤害牌上仍存在(`monster_laser` / `monster_brick` / `orbital_strike` / `directional_blast` 的 `Component.translatable(tooltipKey, baseDamage + effectCardBonus)`)⇒ 它们的数值同样未染色,属**已登记的同类缺陷**,修法逐字相同(本轮按用户范围只改活体书页)。⚠️ **「手持此牌（主手）自动开启目标选择器（…无倒计时）…移出手持即关闭、未确认不消耗卡牌」的写法已从 tooltip 撤下**(该口径作废;**完整口径仍写在手册条目** `astral_dice.guide.entry.effect_card_*.1` 里,手册继续用长句式)。⚠️ 更旧的「使用后进入目标选择模式（30 秒内…）」与「右键-自身使用，下蹲右键-对其他玩家使用」两种写法一律作废;自身牌(王之力/岿然不动/以毒攻毒/巧克力蛋糕/汉堡/命运的指引)tooltip 不写释放手势——⚠️ 2026-10-04:「对怪三张 + 定向爆破」已由自身牌改为**目标选择器类**,其 tooltip 与「活体书页」同款**一行式**(用法并入效果句,键 `tooltip.astral_dice.card.{monster_laser,monster_brick,orbital_strike,directional_blast}`,`%s` = 随观看者实时计算的「基础值 + 效果牌伤害加成」),且数值**必须走 `tt(...)`**(2026-10-04 已顺手修掉这四处此前的「数值显示为灰色」同类缺陷)。
- ⚠️ **2026-10-15 三张伤害牌 tooltip 精简(用户裁决)**:对怪激光 / 对怪板砖 / 轨道炮(`monster_laser` / `monster_brick` / `orbital_strike`)**只保留「使用方式 + 法术伤害点数」** —— zh「瞄准敌对目标使用，对其造成 §e%s§7 点法术伤害」/ en「Aim at a hostile target: deals §e%s§7 spell damage」/ ja「敵対ターゲットを狙って使用、§e%s§7 の魔法ダメージを与える」;原先的**延迟秒数 / 激光线颜色 / 光束持续时间 / 投掷物外观**等细节整段撤下,三语同批。⚠️ **细节只留在手册条目**(`astral_dice.guide.entry.effect_card_*.1` 与手册条目**不随 tooltip 精简** —— 手册定位是详细介绍,与 `directional_blast` 同类:该牌 tooltip 含「6 格范围」信息故**未动**)。
- **移动距离类来源一律按三维位移统计(含垂直)**:扫地机立牌(300 米)、能量回收器筹码(150 米)均取 `pos.y` 参与,文案不得再写「水平位移」。
- **效果牌冷却显示必须为实际值**:tooltip 经 `ModTooltipHandler.effectCardCooldownSeconds` 取 `ChargeManager.effectCardCooldownTicks`(有充能时基础值封顶 20 秒),不得直接显示配置基准值。
- **「嘲讽」(`pandaman_taunt`)只对敌对生物生效**,施加点必须带 `!(entity instanceof Player)` 守卫。
- **死亡清理口径(2026-09-13 定案)**:养精蓄锐(`fen_recharge`)死亡清零;「骇客无敌」(`INVULNERABLE_TICKS`/`nancy_lu_invulnerable_until`)因无授予点已整段删除,含死亡清理中会强制解除任何来源(其他模组/指令)无敌的 `player.setInvulnerable(false)` 残留;其余冷却类附件维持现状(仅在创建/修改时的约定要求下才清除)。
- **`damage_effect_bonus` 死键**:1.21.1 侧已删除(无任何调用);1.20.1 侧因该键在 `SYNCED_KEYS` 同步协议内而保留——属「功能一致、实现允许不一致」的已登记差异。
- **物品名「标记喷罐」是唯一正确写法(2026-09-15 用户裁定,必须遵守)**:zh 显示名、帕秋莉手册、文档与**代码注释**一律写「喷罐」,**禁止**写成「标记喷灌」(「喷灌」在中文里指农田灌溉,与喷涂无关;早期曾被误判为《吉星派对》专有名词而「保留原名」,该旧口径作废)。判定入口:`item.astral_dice.marker_sprayer_chip`(类 `MarkerSprayerChipItem`,英文名 `Marker Sprayer` 不受影响)。
- **技能名硬编码**:立牌 tooltip 的主动/被动技能名仍以中文字面量传入 `active_title`/`passive_title`(既定实现,不改);玩家侧功能与数值一致即可。- **敌对目标血量门槛统一为「不少于 20 血」(必须遵守)**:所有以「20 血」为门槛的筹码/立牌判定一律为**不少于 20 血**(`getMaxHealth() >= 20`,恰好 20 血/10 心计入),禁止写成「大于/超过 20 血」。当前两处:诅咒之剑筹码(`CursedSwordChipItem.onCursedSwordKill`,用 `getMaxHealth() < 20` 提前 return)与秘密侦探立牌「关键线索」(`BonnieSignItem.onKill`);新增同类判定必须沿用该阈值与措辞,tooltip/手册文案同步写「不少于 20 血」。

## 治愈流派规范（Healing System）— 必须遵守

治愈点数由 `HealingManager` 统一管理(玩家级共享资源,与具体饰品解耦)。
**2026-09-30 用户裁决:治愈体系与骰神赐福彻底解绑** —— 使用独立的 **1:00** 计时器,一旦启动就自行运转到点数归 0。

### 点数构成
- **治愈点为单一数值池**(存储于附件 `healing_points`,恒 ≥ 0,上限固定 32 点,由 `HealingManager.HEALING_POINT_CAP` 提供,不再随最大生命值变化)。
- 来源:史莱姆立牌被动(受击 +1)/主动(+3)、缓冲盾牌(受击 +2)、医疗箱(**装备时** / 重生与重登与切维度后 / 每次结算后)、试剂-深渊(**装备时 +2**、卸下 -2;2026-10-15 起**触发骰神赐福时 / 每 1:00 结算时各 +2**,`BOON_POINTS = 2`)、维生素药丸(获得卡牌 +1)、可口糖果(使用效果牌 +1)、友情徽章(治疗友方双方 +2)、大碗炖肉(赐福结束后 16 格内友方玩家 +1)。

### 运行规则(1:00 治愈计时器,与骰神赐福解绑)
1. **触发骰神赐福时**(`combat/DiceCombatEvents` 赐福触发块末尾调用 `HealingManager.onBlessingTriggered`;**触发点之一,不再是唯一入口**):
   ① 先增加装备的医疗箱筹码治愈点(紧急 +1、完备 +3,可叠加,受上限);
   ② 再获得 **当前治愈点 × 2** 的治疗量(回血,不扣点;对应 MC 1♥/层);
   ③ 启动/重置 **1:00 治愈计时器**(`healing_timer_end`,周期 = `HealingManager.HEALING_TIMER_SECONDS` = 60)。
   ⚠️ 该周期常量刻意**不放进共享库** `GameplayConstants`(库 `next` 线 2.0.0-SNAPSHOT 与消费方引用的稳定线 1.0.5 有落差,改库要跨分支 bump + 重发 + 各线 refresh)。
2. **治愈计时器到期**(`HealingManager.onTimerEnded`,由 `tick` 驱动,**与赐福无关**):
   ① 治愈点**减半(向下取整)** → ② **再**追加医疗箱点数 → ③ 结算后点数 > 0 ⇒ 按 点数 ×2 回血并重起计时器;点数归 0 ⇒ 计时器清零,`updateEffect` 随即移除效果。
   **示例(用户给定)**:4 点 + 完备医疗箱(3 点) ⇒ 减半 2 → +3 = 5 ⇒ 回血 10 点 ⇒ 开始下一轮 1:00 计时。
3. **骰神赐福结束不再做任何事**:原 `onBlessingEnded` 与附件 `healing_prev_blessing` **已删除**(2026-09-30),`tick` 不再做赐福边沿检测。
   ⚠️ **核心不变量:只要有治愈层数,计时器就必须在流动** —— 点数 > 0 而计时器未在跑(仅靠受击/护盾攒点、从未触发过赐福等)时,`updateEffect` 会**立即起一轮完整周期**,不存在「有点数却没倒计时」的状态。结算时**有剩余层数(或医疗箱补上)就继续下一轮,归 0 则计时器清零并移除效果**。
4. **执行优先级**:回血一律排在该轮点数结算**之后**;触发路径的加点在回血前(医疗箱),到期路径的加点在减半之后、回血之前。

### 医疗箱筹码
- **四个触发时点(2026-10-01 用户裁决)**:① **装备时**;② **死亡重生 / 重新登录 / 切换维度后**(筹码仍在槽位);
  ③ 触发骰神赐福时;④ 此后每次 1:00 结算时。①② 走 `HealingManager#triggerMedkitOnEquip`(**完整触发**:
  追加该件治愈点 → 按当前层数 ×2 回血 → 起/重置 1:00 计时器,顺序与赐福触发一致);③④ 走 `addChipPoints`
  (只加点,回血由各自的结算路径负责)。⚠️ ①② 修复的是用户 2026-10-01 实报的「装备后未能立即触发治愈、
  重生后也不触发」—— 根因是 1.2.0-rc1 删掉 `onEquip` 后**没有建立任何装备侧入口**。
- **装备触发按件记账、卸下按账本回撤(「卸除即扣除」)**:①② 给的点数记入 `medkit_equip_grant_amounts`
  (每件 4 bit,**按实际抬升量** —— 层数已到上限 32 时装备一点没涨 ⇒ 记 0,绝不按名义值扣);
  **卸下时**按账本回撤并释放闸门;③④ 给的点数是战局表现奖励,**不随卸下回撤**。
  ⚠️ 回撤按 `max(0, ...)` 截断(层数可能已被 1:00 减半或被其它来源消耗),**绝不回退到负值**。
  ⚠️ 已结算过的回血不追回(装备触发的即时收益不可逆)。
- 🚨 **必须有「装备会话闸门」**(`medkit_equip_grant_flags`,位掩码;`claim` / `release` 见 `HealingManager`):
  Curios 只持久化 `stacks`、**不持久化 `previousStacks`** ⇒ 登录 / 重生 / 切维度后首 tick 的 `prevStack`
  恒为空栈而槽里有物品,Curios 会把这判成一次装备变化并**重放 `onEquip`** ⇒「空槽守卫」挡不住。
  闸门把「Curios 重放」与「生命周期事件里的显式触发」**二选一**,否则同一时点会被触发两次。
  释放时机:**卸下** / **死亡**(`HealingManager#clear`)/ **登录与切维度**(`refreshMedkitEquipSession`,视为新会话)。
  ⚠️ **重生路径只 claim、不 release** —— release 的语义是「新装备会话开始」,而这个边界已由**死亡**
  (`HealingManager#clear`,它本身就会 release)划定,重生只是同一次死亡会话的收尾。
  🚨 **别把它读成「不 release 是为了防双触发」**(那种归因不成立):实测时序是 `PlayerRespawnEvent` /
  `ServerPlayerEvents.AFTER_RESPAWN` 在 `PlayerList#respawn` 里**同步**发出,而 Curios 的重放发生在
  **其后一个 tick**(`CuriosCommonEvents#tick` 的 `EntityTickEvent.Post`)⇒ 无论这里是否 release,显式触发
  都会先 `claim` 并置位闸门、把重放挡掉。保持不 release 只是为了让「释放 = 新会话开始」只有**一个**语义落点。
  ⚠️ fabric 线的切维度派发源在 `mixin/bridge/ServerPlayerDimensionTravelBridgeMixin` 的 `@At("RETURN")`
  (该线的 `PlayerChangedDimensionEvent` 自 2026-10-01 起才第一次有订阅者)。
- **卸下不影响其它来源的治愈点**(治愈点是玩家资源,与装备状态解耦)。
- ⚠️ **已知残余(见 `KNOWN-ISSUES.md` KI-G2)**:登录与切维度这两条路径每次都会**先释放闸门再触发**
  ⇒ **每次重登 / 每次过门都会再完整触发一次**(未满层 +1/+3;**层数已满 32 时仍会按 32×2 回血**)。
  这是「这两个时点也要触发」该裁决的**数学推论**,不是实现缺陷;是否节流(冷却 / 只在死亡后触发 / 撤掉这两个时点)
  **待用户裁决**。

### 美工刀筹码
- **额外加伤**:生命值 ≥60%(或处于「汲取」)时,初级 +治愈点数、锋利 +治愈点数(两枚各计一份),注册在 `DiceCombatModifiers` 的额外加伤表;**仍只在骰战结算内生效**(`DiceCombatEvents` 的赐福门控之内)—— 2026-09-30 用户裁决:加伤不脱离骰战。
- **图标显示与骰神赐福完全解绑**(2026-09-30 用户裁决):`event/PlayerTickEvents#updateCutterEffect` 只判「佩戴对应筹码 + 生命值 ≥60%(或汲取)」,用 `refreshIndicatorInfinite` 施加**无限时长**效果 ⇒ 只要自身条件成立就常驻显示。
  ⚠️ **原版「无限时长」(`INFINITE_DURATION`)在本项目只允许用于「自身条件型」指示器** —— 当前唯一归属就是美工刀这两枚;凡需要绑定倒计时的指示器一律走各自计时器刷新(如治愈),**不得**走 `refreshIndicatorInfinite`。

### 关键实现
- `tick`(onPlayerTick 驱动):上限收缩(最大生命降低时收缩点数)+ 治愈计时器到期检测 + 效果刷新。
- `add`/`spend`/`clear`(死亡清零):纯点数增减,不触发回血。
- 效果显示:等级 = 当前治愈点;时长 = 治愈计时器**剩余 tick**(HUD 显示 1:00 倒计时)—— **恒为有限值,不使用原版「无限时长」**。⚠️ 因为它是有限时长,会进入 `EffectTimerGuard` 记账(自定义效果由 `MobEffectEvent.Added` 记录);而效果已存在时原版只发 `Changed`、`Added` 不触发 ⇒ 守卫的结束刻不会刷新、下一 tick 会把时长截断回旧值,故 `updateEffect` 在施加后**显式 `EffectTimerGuard.record` 一次**(内部取 max,不会缩短)。点数 > 0 即显示,归 0 自动移除。
- 死亡:清空治愈点与计时器(`HealingManager.clear`)。

## 星光流派规范（Starlight System）— 必须遵守

星光点数由 `StarLightManager` 统一管理(玩家级共享资源,与具体饰品解耦)。

- **星光为固定点数,不随时间衰减,无计数器,只有增加与减少**(存储于附件 `player_starlight`,上限为常量 `MAX_STARLIGHT` = 32)。
- **可兑换池只有一个（2026-10-24 用户裁决；2026-11-11 五线源码复核统一）**：五线星光**均无「不可兑换的基础值（下限）」**—— 当前值**全部**可兑换；客户端 `CardShopScreen#canExchange` 与服务端 `ResourceConversion#starlightToStarCoins` 同源判定「当前值 ≥ `STARLIGHT_PER_COIN`（2）」。五线源码已无 `getBasePoints` / `grantStarlightFloorOnEquip`（2026-11-11 全仓 Java 0 命中）；**禁止复活**旧下限语义。
- **装备发放（普通发放；五线统一）**：银行卡-余额少 / 余额多 / 用不完与星币锤在**装备时**一次性发放 **4 / 7 / 3 / 5** 层（`BankCardChipItem.STARLIGHT_LOW/HIGH`、`BankCardUnlimitedChipItem.STARLIGHT_ON_EQUIP`、`StarCoinHammerChipItem.STARLIGHT_ON_EQUIP`），统一走 `#grantStarlightOnEquip`（申领装备会话闸门 + 按**实际**抬升量记账）；五线均**不再有「下限型」发放入口**，禁止重新引入 `getBasePoints` / `grantStarlightFloorOnEquip`。
- **兑换后补充**:每次**兑换成功**(`ResourceConversion#starlightToStarCoins` 的 `gained > 0` 分支)按当前佩戴的上述四件物品数值之和调用 `StarLightManager#replenishOnExchange` 一次性补充(普通 `add`,封顶 `MAX_STARLIGHT` = 32);补充**不申领闸门、不写装备账本** ⇒ 卸下扣回的始终只是装备时那一笔,补充量不会被当成可扣回额度。
- **兑换按偶数扣除**:每轮按 `coins = 可用星光 / STARLIGHT_PER_COIN`(2:1)算币,再扣 `coins × 2` ⇒ **奇数余数(1 点)保留**、不参与本次兑换;实际扣除量为 0 时不发币、也不补充。
- **消耗后不自动补回**:`spend()` 只把当前值减去实扣量,`set()` 仅按 `0..MAX_STARLIGHT` 钳制(2026-10-24 起**没有**基础值回填);补充只发生在**兑换成功后**的 `#replenishOnExchange`。
- **⚠️ 「卸除即扣除」全筹码底线（2026-09-25 用户裁决，必须遵守；2026-11-11 五线统一）**：**任何**「装备时获得星光」的筹码，其卸下清理**必须**调用 `StarLightManager#revokeStarlightOnUnequip(player, bit)` 把本次装备**实际**获得的星光扣回；发放侧**必须**走统一入口（一次性 +N → `#grantStarlightOnEquip`；银行卡-余额少/多同样如此），申领装备会话闸门并**按实际抬升量记账**。
  - **严禁**「装备加、卸除不加回」(2026-09-25 用户实报的「银行卡刷星光」即此根因:反复装卸可无限累积——旧下限口径下,银行卡卸下后下限消失、原本不可兑换的 4/7 点立刻变成可兑换 ⇒ 稳定的星币产线)。
  - **严禁**照名义值扣:星光已到上限(`MAX_STARLIGHT = 32`)时装备**一点没涨**,照名义值扣 = 白扣玩家自己攒的星光。
- **扣回不许走 `set()`**：扣回发生在 Curios 的卸下回调里，此刻**槽位状态未必已更新**。⚠️ 五线自 2026-10-24 / 2026-11-11 起均无基础值下限，`set()` 的「下限抬回」理由已不成立；但**仍必须**直接写附件：① `set()` 末尾还会套一层 `getCap()` 截断，若存量曾越出上限（旧存档/他模组直写），按账本扣回会被这层截断多吞一截；直接写能严格只扣账本量。② 与全仓保持同一条纪律，避免将来下限口径回流时被静默吞掉。因此必须**直接写** `ModAttachments#setStarlight`。⚠️ **该写入口不做任何范围钳制**（各线实现都是把入参原样写进附件）⇒ **调用方必须自己保证 `0..MAX_STARLIGHT`**（本仓写法 `Math.max(0, get(player) - granted)`）。
  - 新增同类筹码**未接这条底线 = 违规**(发放与扣回必须**一一配对**,位号在 `StarLightManager.GRANT_BIT_*` 里登记);**兑换后的补充是普通 `add`,不申领发放位、不写账本**。
- **显示**:所有影响星光(或与星光兑换直接相关)的立牌/筹码 tooltip 显示当前星光点数(手电筒/八面骰/银行卡/星币锤等筹码经 `tooltip.astral_dice.chip.starlight`;**经商立牌保留自己的计数器 `tooltip.astral_dice.sign.parunan_starlight`** —— 2026-10-08 起它不再产星光,但它是「星光兑换星币」的入口,计数器对玩家判断可兑换量仍有意义)。
- 获取来源(2026-10-08 更新):手电筒、八面骰(骰点累计)、银行卡/银行卡-用不完、星币锤等装备型筹码、占星师(骰点 6 → 6 星币)等。⚠️ **经商立牌被动与 ATM 机筹码自本批起不再产出星光** —— 前者改为商店向被动(进店 +1 星币 / 兑换 +50%),后者改为「转账双方 +1 星光 +2 星币」的转账奖励。
- **兑换/消耗入口（2026-10-08 起；2026-11-11 五线统一）**：星光 → 星币改由 **卡牌商店**（方块 `card_shop`）界面的「星光兑换」按钮承担（2:1，**无冷却**；五线均按偶数扣除、成功后按当前佩戴补充，源码复核：五线 `ResourceConversion#starlightToStarCoins` 均调用 `replenishOnExchange`；服务端 `ResourceConversion.starlightToStarCoins`）；星币消耗 = 商店购买卡牌（基价 3，10% 概率降价为 1）与玩家间转账（5~20/次，60 秒冷却）。经商立牌主动不再套现，只负责开店。
- **看板娘立牌(mimi)被动与星光无关**:每获得/变换 1 张战斗牌获得 1 星币(获得:经 `RandomCardHandler.giveCardTo` 发放战斗牌;变换:看板主动变化已装备卡牌并插入 1 张,每张 1 星币)。

## 反击伤害注入规范（Counterattack Damage Injection）— 必须遵守

反击**不再是效果/流派**:没有 `counterattack` 效果、没有层数、没有持续反噬目标周期。具体触发源命中时调用 `DiceCombatEvents.injectCounterDamage` 做**单次**伤害计算并注入,不登记目标、不持续返还。

- **当前触发源**:
  - 肉弹战车立牌「嘲讽」:被嘲讽目标攻击施加者时触发一次反击伤害。
  - 枪匠立牌「破绽」:带破绽目标攻击枪匠被闪避后,自动触发一次反击伤害。
  - 安全气囊筹码「无效化」(`item/chip/AirbagChipItem#counterAttacker`,2026-10-08 用户裁决):无效化致命伤成功后,对**造成该次伤害的施加者**反击一次(施加者取 `DamageSource.getEntity()`;自伤与无归属来源(例如 `/kill` 的 `generic_kill`)不反击;伤害口径与上两条完全同源,由 `injectCounterDamage` 统一执行)。
- **单次伤害公式**:手持(主手+副手)伤害最高的近战武器基础伤害(不含附魔;无近战武器按空手 1.0)+ 骰战攻击力加成链(`DiceCombatModifiers` 攻击修饰器)+ 已装备攻击牌随机掷骰(`ctx.attackCardSum`);**不含 1d6、不自动赐福**。随后对总伤害计算七咒减益(`applyCurseToDicePoints`),并可受「全力攻击」×1.5 修正;肉弹战车立牌装备时若生命未满再附加缺失生命值等值伤害。
- **注入方式**:以玩家为伤害来源经 `hurt()` 单次结算(目标护甲按原版减伤;击杀计入玩家击杀来源),由 `DiceCombatEvents.injectCounterDamage` 统一执行(**2026-10-08 起该方法为 `public`** —— 安全气囊筹码与效果牌侧共建共用)。
- **递归保护**:`DiceCombatEvents.counterDepth` **深度计数**包裹注入伤害结算,`onLivingDamagePre` 顶部以 `if (isInternalAoe() || counterDepth > 0) return;` 统一早退,防止注入伤害再次进入骰战结算/递归触发。⚠️ **2026-10-05**:AOE 窗口的 `aoeProcessing` **布尔**已同批升级为 `aoeDepth` 深度计数 + `beginAoe()/endAoe()`(理由见本节「扩散伤害…递归防护口径」条)。

## 充能流派规范（Charge System）— 必须遵守

充能为**玩家级层数资源/效果**,效果注册 id `charge`(`ModEffects.CHARGE`;纹理 `textures/mob_effect/charge.png`,取自 `images/充能.png`),层数 = amplifier + 1,上限常量 `GameplayConstants.CHARGE_MAX_STACKS = 20`;效果时长无限(`ChargeEffect.DURATION_TICKS = Integer.MAX_VALUE`),层数归零时移除。

- **固定流派效果(与层数多少无关)**:只要拥有至少 1 层充能:
  - **立牌主动冷却至多 160 秒、效果牌公共冷却至多 20 秒(2026-09-25 改口径)**:改为把**基础值**封顶 —— 常量 `GameplayConstants.CHARGE_SIGN_COOLDOWN_CAP_SECONDS = 160` 与 `CHARGE_EFFECT_CARD_COOLDOWN_CAP_SECONDS = 20`;立牌入口 `ChargeManager.signCooldownTicks(player, baseTicks)`、效果牌入口 `ChargeManager.effectCardCooldownTicks(player, baseTicks)`(内部 `capByCharge`;无充能或基础值本就更低时原样返回)。**上限只作用于基础值**:先封顶、再由调用方叠加其它减免(诡异骰子 -50% ⇒ 有充能时 160/2 = 80 秒;枪匠「精密技巧」的 120 秒基础值低于上限 ⇒ 有充能时不受影响)。**已在进行的倒计时不受影响**(只在开始冷却时取值)。旧的按比例减免常量 `CHARGE_COOLDOWN_REDUCTION = 0.2` 与其入口 `ChargeManager.cooldownTicks(...)` **已删除**(共享库 `starengine_lib` 侧一并删除,库版本 `1.0.0-SNAPSHOT.10` → `.11`),**不得复活**。
  - ⚠️ **充能流派不提供任何防御力/护甲加成**(2026-09-11 起):`ChargeEffect` 不再为 `Attributes.ARMOR` 注册属性修饰器,`GameplayConstants.CHARGE_ARMOR_MULTIPLIER` 已删除。**禁止**重新为充能添加护甲/防御类加成。
- **粒子禁用(2026-09-12,必须遵守)**:充能与赋能的实例**一律**以 `visible=false` 构造(`MobEffectInstance` 第 5 参;现写法 `false, false, true` = ambient / visible / showIcon)——这两个是**常驻资源类效果**,药水粒子只会糊住视野、无信息量。
  **显示不受影响**:HUD 与物品栏效果面板的显示闸门是 `showIcon`(外加 Forge/NeoForge 扩展 `isVisibleInGui`,默认 `true`),`visible` 只控粒子。已核实两版本原版源码:1.20.1 的 `PotionUtils.getColor` 跳过不可见效果、全部不可见时返回 0,`LivingEntity` 据此不生成粒子;1.21.1 由 `LivingEntity#updateSynchronizedMobEffectParticles` 逐效果经 `EffectParticleModificationEvent` 判定(事件默认取 `MobEffectInstance#isVisible()`,NeoForge 侧也能用 `setVisible(false)` 覆盖)。
  **禁止**用 `showIcon=false` 关粒子(会把图标/层数/倒计时一起关掉);今后新增同类「常驻 + 层数/倒计时可见」的资源效果必须同样 `visible=false`。改动由 `EFFECT-DECAY-FLICKER` 用例的 `AP_F1_STATE:…:vis=…` 读数守护(旧的 `*_VIS:0` 读数随已移除的旧用例一并移除)。
- **增删入口**:统一使用 `ChargeManager.addStacks / consumeOne / removeAll / getStacks / hasCharge`(内部委托 `ChargeEffect`,移除走 `ModEffectRemoval` 内部通道以绕过"禁止移除本模组效果"的拦截);**禁止直接 addEffect/removeEffect 改层数**。
- **充能筹码一律追加充能点数计数器(统一格式,无例外,必须遵守)**:所有充能类筹码(现有 11 个:跃迁引擎/能量回收器/电流剑/高级外设/电流核心/电击手套/安全气囊/永动机/电磁炮/原初核心/无线输电杆;今后新增的同样适用)的 tooltip **必须**追加「当前充能」计数器,且**只能**经统一入口与统一 lang key 实现,不得各筹码自行拼字符串或另建 key:
  1. **实现**:`event/ModTooltipHandler.addChargeCounter(tooltip, player)`(共享辅助方法,内部走 `addSignCounter`;`player` 为空自动跳过)。每个充能筹码的 `stack.is(...)` 分支在其 `addChipLines` 描述之后各调用一次。
  2. **lang key(中英成对)**:`tooltip.astral_dice.chip.charge` —— 中文 `"当前充能：§e%s§7 / §e%s§r"`、英文 `"Current Charge: §e%s§7 / §e%s§r"`。
  3. **参数与顺序**:`ChargeManager.getStacks(player)`(当前层数)在前、`GameplayConstants.CHARGE_MAX_STACKS`(上限 20)在后,顺序不得颠倒。
  4. **排版与配色(统一格式)**:位于该筹码 tooltip **末尾**,前置一个空行(`addSignCounter` 自动插入),即「描述(可多行)→ 空行 → `当前充能: X / 20`」;标签「当前充能」为普通灰 `§7`、数值为黄 `§e`、` / ` 分隔符为灰、行尾以 `§r` 完整复位(实测两版本 zh/en 行尾均为 `§r`;`§r` 位于值串末尾、不影响显示,`scripts/audit/tooltip_color_audit.py` 的 R0 规则不判违规)。
  5. **禁止**:省略计数器、改标签文字、改颜色或分隔符、把上限改成配置项或硬编码非 `CHARGE_MAX_STACKS` 的值、为单个筹码另写一份计数器。
- **死亡不丢失**:`PlayerLifecycleHandler` 死亡前调用 `ChargeManager.preserveOnDeath`、重生时 `restoreAfterDeath` 恢复层数(内存态 `UUID → 层数` 映射;`clearDeathPreserved` 为登出/异常路径兜底)。
- **冷却接入点**:立牌主动入口经 `WeirdDiceHandler.signCooldownTicks` 与 `MosesSignItem.signCooldownTicks` 调用 `ChargeManager.signCooldownTicks`(**先封顶、再按诡异骰子减半**);效果牌入口在 `item/card/EffectCardPeriod` 设置冷却处与 `ModTooltipHandler.effectCardCooldownSeconds` 统一调用 `ChargeManager.effectCardCooldownTicks`。**新增立牌主动/效果牌冷却入口时必须走这些方法**,否则充能上限不生效。
- **获得/消耗来源(已接入)**:详见「筹码一览 → 充能类」的 11 个筹码(跃迁引擎 +2 / 能量回收器 每 150 米 +1 / 电流剑 每 10 击杀 +2 / 高级外设 赐福 -1 / 电流核心 每次使用主动技能 +1 / 电击手套 每次使用效果牌 +1 / 安全气囊 致命伤害 -6、受击 +1(2026-10-15 新增) / 永动机 赐福补至 8(2026-10-15 由补至 6 上调) / 电磁炮 攻击敌对目标 -6 / 原初核心 消耗充能转赋能 / 无线输电杆 每次获得充能时向 8 格内其他友方玩家各 +1)。赐福类钩子在 `combat/DiceCombatEvents` 骰神赐福**新周期开始处**;攻击力加成在 `combat/DiceCombatModifiers`;**消耗**类(电流核心立即完成立牌主动冷却)在 `BaseSignItem.performSkill` 的冷却分支。新增来源一律调用 `ChargeManager.addStacks/consumeOne`。
- **跨版本一致**:两子项目共用同一套 `ChargeManager`/`ChargeEffect` 语义(类名、常量名、调用点一致),仅底层存储与属性修饰器写法按平台差异实现(1.20.1 无数据组件/附件 API,走 `component/AttachedDataKey` Capability)。

## 目标选择器规范（Target Selector）— **现行口径（以 `multi-dev-next` 实装为准）**

> **沿用与边界**:本节上半部分是历史沿革（`dev-targetselector` 分支已不存在,现存 dev 线**只有** `multi-dev-next`（历史上并存的 `wt/2.0.0-vnext` 已于 2026-09-17 删除,见上方版本号说明）,版本号随「每提交一版」递增、以各线 `gradle.properties` 为准);该分支 mod 内 `target/` 包在现存 dev 线**只剩五个文件:`TargetSelectionManager.java`、`SignSelectionGate.java`、`SelectorTargets.java`、`SelfTargetable.java`、`HoldToSelect.java`**（2026-09-18 t26 按实测清单更正为两个;同日晚 **t46** 再按实测更正为四个 —— `SelectorTargets` 由 `f6f03a3` 引入、`SelfTargetable` 由 `e9fc7b4` 引入、`HoldToSelect` 由 2026-09-25 本批引入,三者均为**移植必带项**,见下方 `### 现行口径` 第 12 条与第 14 条）,`TargetType`/`TargetSelectionAction`/`TargetSelectionRegistry` 已下沉到共享库 `com.merlinkitsune.starenginelib.target`;现存 dev 线另有 `client/TargetSelectionHighlighter`、`client/TargetOutlineCapture`、`network/TargetSelect{Start,Confirm,Cancel}Payload`、`event/TargetSelectionTestCommand`（⛔ **该测试钩子已于 2026-09-22 交付清理在各线一并删除** —— 连同它注册的 `test_echo_*` 演示动作与对应的 3 条 lang 键；`/astral_dice targetselect` 命令随之消失，自动化用例已同步清空）。主线仍无 `target/` 包、仍用「待命」等待器(见「已统一命名的效果/数据」)。
>
> ⚠️ **`target/SignSelectionGate` 属现行口径,移植（`forge-1.20.1` / `neoforge-26.1.2`）时必须一并带上**:它是**五个**「选择器类」立牌（占星师 `haiqing_weak_mark` / 秘密侦探 `bonnie_undercover` / 枪匠 `moses_apply_broken` / 游戏大师 `ren_privilege` / 史莱姆 `lulu_healing_slime`,2026-09-19 追加）的**前置门控登记处** —— 「按下主动键只开会话、不施效」靠它 `arm` 记下待执行动作，确认合法目标后才由 `BaseSignItem.resumeGatedActiveSkill` 恢复原流程；**漏掉它会让这五个立牌退化成「按下即施效」**。两发布线现存实现逐字节对等（`SignSelectionGate.java` 均 2975 字节、内容同构）;移植口径见下方「### 现行口径」第 12 条与「立牌选择器类主动的『前置门控』」小节。
>
> ⚠️ **下半部分（`### 现行口径`）是移植的唯一依据**:`forge-1.20.1` / `neoforge-26.1.2` 的移植**必须**按它实现 —— 上半部分若干条目是**已删除的旧行为**（Enter 确认键、客户端键盘拦截 Mixin、`LevelRenderer.renderLineBox` 描边），按上半部分照搬会把刚移除的行为带回来（见 `### 现行口径` 末尾的「禁止回归」）。

目标选择器为**通用第一人称指定目标框架**：立牌主动技能 / 效果牌可注册 `TargetSelectionAction` 到 `TargetSelectionRegistry`（现存 dev 线二者已移至共享库 `com.merlinkitsune.starenginelib.target`），再调用 `TargetSelectionManager.start(ServerPlayer, actionId)` 进入选择模式；玩家准星瞄准目标、确认后由服务端对该目标施加动作效果。

- **架构**（`neoforge-1.21.1/src/main/java/com/merlinkitsune/astral_dice/`）：
  - `TargetType`（现存 dev 线位于共享库 `com.merlinkitsune.starenginelib.target`）：PLAYER / ENEMY / LIVING / **ENEMY_OR_RIVAL**（客户端过滤 + 服务端权威校验共用；排除选择者自身）。ENEMY_OR_RIVAL = 敌对生物(红) 或 非队友玩家(黄,选择者无队伍时对所有玩家生效),供占星师(虚弱印记)/秘密侦探(隐匿调查)等立牌主动使用;**匹配规则（该描述已过时,见下）**: `target instanceof Enemy` 或 `target instanceof Player other && other != selector && (selector.getTeam() == null || selector.getTeam() != other.getTeam())`。⚠️ 现行口径 = 可选中判定统一走 `target/SelectorTargets`（`ENEMY` → `HostileTargets.isHostile(target)` = 敌对生物 ∪ 中立生物(宠物除外)；`ENEMY_OR_RIVAL` → 该判定 ∪ 非队友玩家分支），**禁止**在玩法代码里再写裸 `instanceof Enemy`（2026-09-18 t46b 按 R2-03 标注）。
  - `TargetSelectionAction`（现存 dev 线位于共享库 `com.merlinkitsune.starenginelib.target`）：`id()/targetType()/radius()/apply(player,target)`；动作自行负责前置校验（如立牌冷却 / 效果牌出牌锁）。
  - `target/TargetSelectionManager`：服务端会话（每玩家一个，token 随机），start/confirm/cancel/过期/登出·死亡清理；确认时二次校验 token、时效、目标存活、类型、距离。
  - `client/TargetSelectionClient`：客户端状态机（准星 `player.pick(radius,...)` 射线、确认/取消、输入接管）。
  - `client/TargetSelectOverlay`：中央 HUD **只画一行**「目标名 + 距离 + 类型标签」（`hud.astral_dice.target_select.target` + 字面量 `" · "` + `hud.astral_dice.target_select.tag.<后缀>`，整行用 `highlightColor` 着色；后缀由 `TargetSelectionClient#targetTagKey(...)` 推导 = hostile / teammate / pet / neutral / player），`Component` 经 `guiGraphics.drawString`，注册于 CROSSHAIR 之上，**F1 隐藏 HUD 时整层不画**；其余提示一律走 actionbar（见 `### 现行口径`）。
- **确认 / 取消（❌ 旧口径已作废）**：~~确认 = 鼠标右键（默认）或 `CONFIRM_TARGET_KEY`（默认 Enter，可改绑）；取消 = Esc（不打开暂停界面）~~ ⇒ 见下方 `### 现行口径` 第 1–5 条与第 16 条（左键释放 / 右键 = 对自身使用或**收起** / 下蹲+右键 = 收起 / ESC 菜单取消；**主动技能键自 2026-10-05 起完全不参与选择器**）。
- **输入锁定（❌ 旧口径已作废）**：~~键盘经 `mixin/client/KeyboardHandlerMixin`（`KeyboardHandler.keyPress` HEAD）拦截除 移动键(WSAD/跳跃/潜行/疾跑)/Enter/J/Esc 外的全部按键…；`InputEvent.MouseButton.Pre` 右键=确认~~ ⇒ 该 Mixin **已删除**、键盘不再被模组吞掉、右键不再作确认；现行输入锁定口径见下方 `### 现行口径` 第 6 条。
- **高亮渲染（❌ 旧口径已作废）**：~~`RenderLevelStageEvent.Stage.AFTER_ENTITIES` + `LevelRenderer.renderLineBox` 描边 AABB~~ ⇒ 现为**公开 API 构造的实体棱柱边框** + **可见外框包围盒**，见下方 `### 现行口径` 第 7–8 条；颜色 友方绿 `0x55FF55` / 敌对红 `0xFF5555` / 中立黄 `0xFFFF55`、仅本地渲染（单向）不变。敌我判定：同队玩家 / `OwnableEntity`(owner=选择者) = 友方；`net.minecraft.world.entity.monster.Enemy` = 敌对（**该行口径已过时**：按现行「敌对目标」判定规范，应为 `Enemy` **或**中立生物（宠物除外），见下方「「敌对目标」判定规范」一节）；其余中立。整合包 Sodium 0.8.13 + Iris 1.8.14-beta.1 下须保持正常（自动化测试 TC11 验证）。

### 现行口径（移植依据 · 2026-09-18 起，`multi-dev-next` 实装）

> 逐条 = 现实现事实（含代码锚点，可直接核对）。移植 `forge-1.20.1` / `neoforge-26.1.2` 时**按本节实现**，上方的历史条目只作沿革参考。
>
> **锚点口径（2026-09-18 t26 校正）**：本节锚点一律以「**文件 + 符号名**（类/方法/常量/分支）」为准 —— 行号只随**同一版本**的代码存在意义，重构或移植后必然漂移，**不构成契约**；按符号名搜索即可定位（例：`client/TargetSelectionClient.java` 的 `#onMouseButton(...)`）。历史行号锚曾出现 ±5 行内的偏移（内容仍在，属可定位性瑕疵）。

1. **左键 = 确认**：准星命中合法目标即提交（`TargetSelectConfirmPayload`）；**无有效目标时不提交**，只弹 actionbar `msg.astral_dice.target_select.no_target`（`client/TargetSelectionClient.java#confirmByPrimaryClick()`，DEBUG 行 `[Astral Dice][TargetSelectPrompt] key=left action=confirm|no_target`）。
2. **右键（不潜行）= 对自身使用 / 收起（2026-10-03 用户裁决「只能对目标释放的主动技能，右键改为取消」）**：分两支 —— ① 动作同时实现 `target/SelfTargetable` 且 `allowSelf()` 为 `true`（`ren_privilege` / `lulu_healing_slime` / `zhao_blessing` 三个立牌动作，以及四张可自用效果牌 `express_delivery` / `luxury_feast` / `berserk` / `fu_card`）⇒ 发 `TargetSelectConfirmPayload(token, 自己)` 并 `deactivate()`，稳态提示走 `prompt.no_target_self`；② 未实现 `SelfTargetable`（`allowSelf()` 恒 `false` =「只能对目标释放」：立牌动作 `haiqing_weak_mark` / `bonnie_undercover` / `moses_apply_broken` / `megas_orbital_bombardment` / `teru_descent`，以及效果牌 `you_have_i_have` / `living_page` / `huo_card`）⇒ **收起（取消选择）**（`TargetSelectionClient.java#useOnSelfBySecondaryClick()`，DEBUG 行 `key=right action=cancel`；走与服务端 `TargetSelectionManager#cancel` 同一路径 = 清会话 + 手持类写抑制闩 + 弹 `cancelled`）。⚠️ 旧行为「只弹 actionbar `msg.astral_dice.target_select.self_unsupported`、**不发包、会话保留**」**已作废**，该 lang 键自此零引用（死键保留、勿删）。**注意**：库内 `TargetType.matches` 仍排除选择者自身 ⇒ 自用放行做在消费方 `SelectorTargets` 4 参重载（见 `target/SelfTargetable` 的 javadoc）。
3. **右键 + 潜行 = 取消**（`TargetSelectionClient.java#onMouseButton(...)` 的「右键 + 潜行」分支，DEBUG 行 `key=right_sneak action=cancel`）。
4. **ESC = 原版照常打开暂停菜单，菜单一打开即取消**：键盘 ESC 不再被模组拦截（键盘 Mixin 已删除），取消时机在 `ScreenEvent.Opening` 收到 `PauseScreen` 时（`TargetSelectionClient.java#onScreenOpening(ScreenEvent.Opening)` 的 `PauseScreen` 分支，DEBUG 行 `key=esc action=cancel`）。⚠️ 会打开菜单是**现行为**，不再是旧口径的「不打开暂停界面」。
5. **主动技能键 `ACTIVATE_SIGN_KEY`（默认 J）= 完全不参与选择器【2026-10-05 用户裁决；撤销 2026-10-03「按键收口」的「J = 收起」口径】**：仍走 `KeyMapping#consumeClick` 消费（`client/KeyBindingSetup.java#ClientEvents.onClientTick(...)`），**不是**键盘拦截；但**不再判 `TargetSelectionClient.isActive()`**，按键**无条件**转发 `SignActivatePayload`（原 DEBUG 行 `key=j action=cancel` 已随之删除）⇒ 选择会话期间按键**照常触发立牌主动技能**，主动技能的释放权完全归玩家。选择器的取消与收官改由第 3 条（下蹲+右键）、第 4 条（ESC 菜单）、不潜行右键（只能对目标释放时）与超时承担。⚠️ 服务端仍有自己的闸门：`BaseSignItem#performSkill` 的**第 2 步**对「按键开启的」会话直接 `return`（`isSelectingByKey`，防重复进入）⇒ 正在为该技能选目标时再按 J 会**静默无效**；「手持即选择」会话不在其列 ⇒ **手持效果牌时按键照常生效**（2026-09-24 那个 BUG 的根治口径）。`target/TargetSelectionManager#isSelectingByKey` 仍是**服务端唯一判据**，用途只剩第 14 条的「第 2 步守卫 / 第 6 步是否延后冷却」。
6. **输入锁定（鼠标 + 滚轮 + 界面）**：
   - `InputEvent.MouseButton.Pre`：选择期间按下左键=释放（确认）、右键=对自身使用 / 收起；**只对左键与右键** `setCanceled(true)`（2026-10-03 收口：原实现任何按键都取消，把中键「选取方块」也一并吞掉；`TargetSelectionClient.java#onMouseButton(...)`）；
   - `InputEvent.MouseScrollingEvent`：选择期间**拦截滚轮**（防切栏/缩放；`TargetSelectionClient.java#onMouseScroll(...)`）——⚠️ **「手持即选择」类会话例外（2026-09-19 用户报告并裁决）**：效果牌主手一持就自动开会话，此时**必须放行滚轮**（玩家正是靠滚轮换槽把牌换下主手来收官，见第 14 条与 `target/HoldToSelect#stillHeld`），拦滚轮等于把牌焊在手上（旧行为：可释放时滚轮不可用）。判据 = 客户端会话的 `holdToSelect` 标记（`false` 才 `setCanceled(true)`），故**立牌主动（按键开局）会话的拦截行为逐字不变**；回归由 `LIVING-PAGE-*` 的 `SW1/SW2`（放行：滚一档 ⇒ `selectedSlot` 0→1 且会话按 `cancel (released)` 收官）与 `SELECTOR-KEYS-*` 的 ⑥-a/⑥-b（拦截：会话中滚轮不改槽位；取消后正对照改槽位）双向钉死；
   - `ScreenEvent.Opening`：打开任意界面即取消；**两处例外/特例** —— `ChatScreen` **豁免**（命令聊天是刻意保留的通道，含自动化注入命令）、`PauseScreen` = 上面的 ESC 取消时机（`TargetSelectionClient.java#onScreenOpening(ScreenEvent.Opening)`）；
   - **键盘不再被模组吞掉**：移动键/F3/E/T/H/第三方模组按键全部照常工作。
7. **边框渲染 = 公开 API 构造的实体棱柱**（`client/TargetSelectionHighlighter.java` 的 `PRISM = RenderType.create(...)` 常量 + `emitPrismBorder`/`emitBoxSides`/`emitQuad` 三个私有方法）：`RenderLevelStageEvent.Stage.AFTER_ENTITIES` + `RenderType.create("astral_dice_target_prism", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, false)` + `RENDERTYPE_ENTITY_SOLID_SHADER` + 半透明关闭/`LEQUAL_DEPTH_TEST`/`COLOR_DEPTH_WRITE`/`CULL`/`LIGHTMAP`/`OVERLAY` + 纯白纹理 `assets/astral_dice/textures/special/blank.png`（新增 16×16 全不透明，颜色完全由顶点色给出）+ 12 条边各 4 个侧面四边形（半宽 = 线宽/2、`FULL_BRIGHT`、`NO_OVERLAY`、UV(0,0)、法线 (0,1,0)），`buffers.endBatch(PRISM)` 收尾。**不是** `LevelRenderer.renderLineBox`、**不是** `RenderType.lines()`（该路径已删除）。
8. **框盒 = 可见外框包围盒（左右/前后/顶面只外扩；底面按 `BOTTOM_LIFT` 抬升）**：`TargetOutlineCapture.outlineOf(entity)` = **碰撞盒 ∪ 逐帧实测模型外框**，再按方向处理（`TargetSelectionHighlighter.java#borderBox(...)`、`client/TargetOutlineCapture.java#outlineOf(...)`/`#measure(...)`）—— 左右/前后/顶面 = `inflate(线宽/2)`；**底面 = `Math.min(outline.minY + h + BOTTOM_LIFT, outline.maxY + h)`**（`h` = 线宽/2、`BOTTOM_LIFT = 0.02` 格，2026-09-18 `b6b4e37` 按用户要求「避免嵌入地面造成闪烁」引入）⇒ 下棱柱最低点 = `outline.minY + BOTTOM_LIFT`，**与线宽无关、恒高于脚底 0.02 格**。实测外框来自 `RenderLivingEvent.Post` 里把该实体当前姿态的模型画进「只记坐标」的 `VertexConsumer` 探针取 min/max，天然包含模型几何、部位动画旋转、幼年体模型内缩放与 `SCALE` 属性。线宽：命中目标 1/16、准星命中但不可选 1/24、半径内其它可选 **1/128**（第三档 2026-09-19 由 1/64 收细一半，加大「已指向 / 未指向」的区分度）；着色 友方绿 `0x55FF55` / 敌对红 `0xFF5555` / 中立黄 `0xFFFF55`。
9. **提示分工**：中央 HUD **只有一行**「目标名 + 距离 + 类型标签」（`client/TargetSelectOverlay.java#render(...)` 的 `guiGraphics.drawString` 行，整行组成见上方「架构」的 `client/TargetSelectOverlay` 条），**F1 隐藏 HUD 时整层不画**（见第 13 条）；其余提示**每 tick 经 `ActionBarManager.show(component, 40)` 走 actionbar**（`TargetSelectionClient.java#refreshActionBarPrompt(...)`，内调 `ActionBarManager.show(prompt, ACTIONBAR_TICKS)`）—— 稳态 = 四态 `prompt.{valid|rejected|no_target_self|no_target}` + 末尾黄色 `time`（见第 1/2 条与第 9 条上方「架构」），瞬态 = `cancelled` 等 40 tick 点击反馈（**不带**剩余时间，F-V2 裁决；⚠️ `self_unsupported` 自 2026-10-03 起零引用 ——「只能对目标释放」的主动技能右键改为**收起**，见第 2 条）。⚠️ `msg.astral_dice.target_select.active`、`…rejected` 与（2026-10-03 起）`msg.astral_dice.target_select.self_unsupported` 现为**死键（源码零引用）**，lang 条目保留仅为兼容，**不得**再当作「默认常驻提示」引用（2026-09-18 t46b 按 R2-01 更正）。**四态的可断言读数（2026-09-19 用户裁决「补，仅 DEBUG，各线对等」）**：① 有效目标 → DEBUG `[TargetSelectionClient] target=<id>(<名字>) hostile=… friendly=…`；② 准星命中但不可选 → **新增** DEBUG `[TargetSelectionClient] rejected=<id>(<名字>) hostile=… friendly=…`（复位时 `rejected=none`）；③ 无目标 → DEBUG `target=none`（**只在 `newTarget != currentTarget` 时打印**，故必须先有目标再让它消失）；④ 无目标且该技能允许对自身使用 → 常驻提示走 `prompt.no_target_self`（**2026-09-25 起可达**：实现 `SelfTargetable` 且 `allowSelf()=true` 的动作 = 游戏大师 `ren_privilege`、三张可自用效果牌（`express_delivery` / `luxury_feast` / `berserk`）与**史莱姆立牌 `lulu_healing_slime`**（2026-09-19 目标选择器重写时追加）；其余动作仍走 `prompt.no_target`）。各线（1.21.1 / 1.20.1 / 26.1.2）**同口径、同措辞**；②态的实例化口径见 `scripts/test/cases/SELECTOR-PRISM-REJECTED-26.1.2.json`（**必须在会话激活状态下**把不可选实体（村民）放在**准星正前方** `~ ~ ~4`；`mt_inject` 不能移动视角，加横向偏移会命中失败 —— 实测踩坑）。 ⚠️ **26.1.2 专属口径**：本线文本 API 为 `GuiGraphicsExtractor#text(Font, …)`，其 color **必须是显式 ARGB**（第一步 `if (ARGB.alpha(color) != 0)`，alpha=0 时静默不画、不报错；1.21.1 的 `Font#adjustColor`「alpha=0 视为不透明」兜底已移除）⇒ `client/TargetSelectionClient` 的三色常量在本线写作 `0xFF55FF55` / `0xFFFF5555` / `0xFFFFFF55`，1.21.1 / 1.20.1 / fabric 各线**保持无 alpha** 的 `0x55FF55` / `0xFF5555` / `0xFFFF55`（属平台差异，勿统一）。
10. **禁止回归（移植时逐条守住）**：已删除的 Enter 确认键 `CONFIRM_TARGET_KEY`（与其 10 tick 就绪门槛、键盘白名单判定）与客户端键盘拦截 Mixin（`mixin/client/KeyboardHandlerMixin`，含 `astral_dice.mixins.json` 的 `client` 数组条目）**不得再被引入**；`LevelRenderer.renderLineBox` 描边路径同样不得再引入（边框一律走第 7 条的实体棱柱）。
11. **可见外框捕获的已知边界（2026-09-18 t23 登记；t26 按源码口径校正措辞；t46 补底面口径）**：`outlineOf(entity)` = **碰撞盒 ∪ 逐帧实测模型外框**，左右/前后/顶面再 `inflate(线宽/2)`、底面按第 8 条 `BOTTOM_LIFT` 抬升 ⇒ **除底面这一处有意抬升（0.02 格）外，只外扩、绝不内缩**。两类退化：
    - ① 渲染器各自覆写的 `scale()` / `setupRotations()` 分支（1.21.1 例：充能苦力怕 2× 脉冲、死亡/睡眠/旋转攻击姿态、`CreeperRenderer#scale`）**无法**在 `TargetOutlineCapture#measure(...)` 里重放 ⇒ 这类实体取「**碰撞盒 ∪ 未施加该覆写变换的实测外框**」——**不是**「只剩碰撞盒」：实测外框仍参与并集，故结果仍 ≥ 碰撞盒、也 ≥ 无该覆写时的可见模型；
    - ② **从未被渲染**的实体（视锥外/被其它模组取消渲染）**没有实测值** ⇒ 真正退化为碰撞盒（此时该实体自己也不在画面上）。
    ⇒ 判定口径：**正常（准星命中 / 已被渲染过至少一帧）情况下边框绝不小于可见模型**（底面按第 8 条抬升 0.02 格除外 —— 那是有意为之，不算内缩）；两类退化都**只可能偏大、绝不内缩**，属**已登记边界**，不要当作「边框小于模型」的同类缺陷重开（目标重新进入画面并渲染一帧后，实测外框立即恢复）。源码口径见 `client/TargetOutlineCapture.java` 的类 javadoc「已知未覆盖」段与 `#measure(...)` 实现。
12. **立牌门控 `SignSelectionGate` 与可选中判定 `SelectorTargets` 都属现行口径（移植必须一并带上；2026-09-18 t26 登记门控、t46 补可选中判定与 `SelfTargetable`）**：`target/` 包现行**五个文件** —— `TargetSelectionManager.java`、`SignSelectionGate.java`、`SelectorTargets.java`、`SelfTargetable.java`、`HoldToSelect.java`（`SignSelectionGate` 与 `SelectorTargets` 都曾被本文档漏写：**移植者据旧文会漏掉门控、或让可选中判定退回裸 `instanceof Enemy`**）。五个「选择器类」立牌（占星师 `haiqing_weak_mark` / 秘密侦探 `bonnie_undercover` / 枪匠 `moses_apply_broken` / **游戏大师 `ren_privilege`** / **史莱姆 `lulu_healing_slime`**（2026-09-19 追加）,**共五个**）走「先开会话、确认后才施效」两段式：按下主动键时 `BaseSignItem.performSkill` 的第 2.5 步只做 `TargetSelectionManager.start` + `SignSelectionGate.arm(...)` 登记待执行动作并立即 `return`（**不施效/不发牌/不进冷却/不充能**）；`TargetSelectionManager#confirm` 校验通过后**先发通用「已确认」提示**、再调用动作 `apply`（效果/冷却/充能由动作自写；动作自带的专属提示因此成为该 tick 最后一条、可见的那条），再由恢复点 `BaseSignItem.resumeGatedActiveSkill` 完成「风扇筹码发牌 + 抛 `SignActiveTriggeredEvent`」；取消/超时/会话被替换/登出/死亡 ⇒ 待执行记录清除、该次主动等同**未使用**。移植时**四个部件都要**：`SignSelectionGate`（门控登记处）、`BaseSignItem` 的第 2.5 步门控 + `resumeGatedActiveSkill`（恢复点）、各立牌的 `selectorActionId()` 覆写、**`SelectorTargets`（可选中判定唯一入口，三处调用点 = 客户端准星判定 / 客户端半径内高亮 / 服务端 `TargetSelectionManager#confirm`）**；**缺 `SignSelectionGate` 会让立牌退化为「按下即施效」；缺 `SelectorTargets` 会让判定退回裸 `instanceof Enemy` ⇒ 被激怒的中立生物不可选（`f6f03a3` 刚修掉的缺陷会在移植线重现）**。另有 `SelfTargetable`（`allowSelf()` 缺省 `false` 的可选接口，`TargetSelectStartPayload.allowSelf` 的来源）—— **当前由游戏大师 `ren_privilege`、三张可自用效果牌与史莱姆立牌 `lulu_healing_slime`（2026-09-19 追加）实现并返回 `true`**：该会话允许对自身施放（**2026-10-03 追加 `zhao_blessing` 与 `fu_card`**），客户端常驻提示走 `prompt.no_target_self`；未实现它的动作 `allowSelf` 恒为 `false`，右键 = **收起（取消选择）**（2026-10-03 用户裁决；旧行为「弹 `self_unsupported` 并保留会话」已作废，见第 2 条）。另有 `HoldToSelect`（`boolean stillHeld(Player)`）——「手持即选择」的收官判据接口，**缺它效果牌会话不会随松手关闭**（见第 14 条）。两发布线现存实现对等（`SignSelectionGate` 两线均 2975 字节、内容同构）。

13. **F1（隐藏 HUD）下本模组 overlay 一律不画（2026-09-18 t46，用户裁决「加守卫对齐 1.20.1」，两线同形）**：`client/TargetSelectOverlay#render(...)` 与 `client/ModClientEvents$ActionBarOverlay#render(...)` 首行均为 `if (mc.options.hideGui) return;`。背景：1.20.1 原版 `GameRenderer#render` 在 `hideGui` 时**整块跳过** `gui.render`（forge 源 `:949-953`，该线天然不画），1.21.1 原版无此整块跳过（neoforge 源 `:1075-1079` 只包住 `renderItemActivationAnimation`）⇒ 不自行守会让选择器 HUD 与 actionbar 提示在 F1 下仍然显示、两发布线行为不一致。该差异已作为**已修平台差异**登记进 `scripts/test/TESTING-SPEC.md` 附录 A。细节见下方「立牌选择器类主动的『前置门控』与冷却约定」小节。

14. **效果牌「手持即选择」（2026-09-25 用户裁决；两发布线同构，移植必带）**：四张可对他人使用的效果牌（加急加快 `express_delivery` / 奢华大餐 `luxury_feast` / 你有我有 `you_have_i_have` / 狂暴 `berserk`）**不再需要按键** —— 把卡牌拿在**主手**上即自动开启目标选择器，**卡牌离开主手即关闭**，且该会话**没有倒计时**（服务端 `Session.holdToSelect = true` ⇒ `expireTick = 0`、下发载荷 `durationTicks = 0`；客户端 `expireTick = Long.MAX_VALUE`、`remainingSeconds()` 恒 0）。四件套缺一即退化：
    - **服务端触发**：`PlayerTickEvents` 每 tick 对 `ServerPlayer` 调 `BaseEffectCardItem.tickHeldSelector(ServerPlayer)` —— 主手是选择器类效果牌、当前不在会话中、且未被抑制闩挡住时 `TargetSelectionManager.start(...)`；1.20.1 的 `PlayerTickEvent` 每 tick 派发两次，该路径**幂等**（第二次因 `isSelecting` 直接返回），无副作用。
    - **收官两路**：服务端 `TargetSelectionManager#tick` 用 `target/HoldToSelect#stillHeld(player)`（`SelectorAction` 的实现 = 比对主手物品 `heldCardMatches`）判定，松手即 `cleared … reason=released`（手持类会话**不参与** 30 秒超时）；客户端 `client/TargetSelectionClient#tick` 用同源判据 `holdsCardForAction(mc)`，松手走 `releaseByHeldItem()`（**只本地 `deactivate()`、刻意不发取消包** —— 否则服务端收尾会从 `reason=released` 变成 `cancel`，并多写一条无意义的抑制闩）。
    - **抑制闩**：显式取消（**下蹲+右键 / 不潜行右键（只能对目标释放时）**）会写 `HOLD_SUPPRESSED`（`TargetSelectionManager#cancel`，日志 `hold suppressed … (release the card to re-arm)`）——**只要该牌仍在主手上就不会再次自动开会话**；卡牌离开主手时由 `tick` 清除（日志 `hold suppression cleared`）；登出 / 死亡 / `cancelSessionForTests` 由 `clearSessionState` 一并清理。
    - **主动技能键（2026-10-05 起完全不参与选择器；各线同构）**：`client/KeyBindingSetup` 不再判 `isActive()`，按键**无条件**转发 `SignActivatePayload`（见第 5 条）；`target/TargetSelectionManager#isSelectingByKey`（= 有会话且 `!session.holdToSelect`）仍是**服务端唯一判据**，用途只剩 `BaseSignItem.performSkill` 的**第 2 步守卫**与**第 6 步「是否延后冷却」**：第 6 步若改写成 `isSelecting`，玩家握着效果牌放出的技能会被误判成「本次主动开了选择会话」⇒ **不进冷却/锁定，电流核心也不充能**。手持类会话在技能触发后**保持瞄准**。
    - **提示**：手持类会话用 `msg.astral_dice.target_select.prompt.hold.{no_target,no_target_self,rejected,valid}`（末句「移出主手即退出选择」；**2026-10-05 起各线三语统一、不再出现「按 J 收起」**），`steadyPrompt()` **不追加**「（剩余 N 秒）」；立牌等按键类会话仍用原四态 + 时间后缀、仍走 `GameplayConstants.SKILL_WAIT_SECONDS`（30 秒）窗口。
    - **移植检查**：`target/HoldToSelect.java`（`boolean stillHeld(Player)`）与 `BaseEffectCardItem#tickHeldSelector` / `#heldCardMatches` / `selectorActionId()` 的 **`public` 可见性**缺一不可；只补 `use()` 而不补 tick 触发会退化成「必须按键」，漏 `HoldToSelect` 则会话不会随松手关闭。
    - **目标类型（2026-09-25 追加）**：`BaseEffectCardItem#registerSelectorAction(String, TargetType, boolean)` 显式传入目标类型（两参重载 = `TargetType.PLAYER`，既有四张牌逐字不变）；**活体书页 `living_page` 是首个 `TargetType.ENEMY` 的效果牌**（仅敌对生物 ∪ 中立生物(宠物除外)；不含玩家、不可对自己使用）。可选中判定仍统一走 `target/SelectorTargets`，**禁止**在效果牌侧另写判定；`SelectorAction` 因而持有 `targetType` 字段（构造注入），`targetType()` 不再是常量。
    - **治疗 / 功能效果牌 = `TargetType.NON_HOSTILE`（2026-10-03 用户裁决；库 `1.0.10` 起，**同日 `1.0.11`
      定稿口径**）**：**狂暴 / 奢华大餐 / 加急加快** 三张「可对他人使用」的牌由 `PLAYER` 改注册为
      `NON_HOSTILE`（`SelectorTargets` 把该类型路由到 **`!HostileTargets.isHostileMob(target)`** ——
      **只看原版 `Enemy` 标志**）⇒ 可选集合 = **非敌对生物**（玩家 / 已驯服宠物 / 被动家畜 / 村民 /
      **未驯服的狼 / 铁傀儡 / 北极熊 / 蜜蜂等中立生物**），**只有原版敌对生物不可选**。
      ⚠️ `HostileTargets` 现有**两套并列口径、不得互替**：`isHostile`（**战斗口径**：敌对 ∪ 中立生物(宠物除外)
      ∪ 会被激怒的可驯服动物 ∪ 消费方额外声明）与 `isHostileMob`（**生物类别口径**：仅 `Enemy`）——
      两者都是各自场景的**唯一入口**，玩法代码禁写裸 `instanceof Enemy`。
      ⚠️ 与**伤害**效果牌的 `CREATURE` 系**方向相反**（那条含未驯服的可驯服生物、**排除**村民），两者不得混用；
      三个常量（`CREATURE` / `CREATURE_OR_RIVAL` / `NON_HOSTILE`）均
      **追加在 `TargetType` 末尾** —— 既有 ordinal 不变，`values()[ordinal]` 的会话网络编码因此兼容。
      ⚠️ **`LuxuryFeastCardItem#applyEffect` 的主目标必须单列一次**（它可能**不是玩家**）：旧实现只遍历
      `Player`，对生物使用会**整张牌空放**（效果、扩散全落空、卡牌照样消耗）。⚠️ 同牌对**亡灵目标**
      （口径 = 原版 `#minecraft:undead`：1.21.1 / 26.1.2 走 `EntityType#builtInRegistryHolder().is(EntityTypeTags.UNDEAD)`，
      **1.20.1 的 `EntityTypeTags` 无该常量、改用 `LivingEntity#getMobType() == MobType.UNDEAD`**）改为
      `hurt(damageSources().magic(), …)` —— **与阵营无关**，友方亡灵同样受伤（原版治疗药水语义）。

15. **锁定范围（半径）与「指向」判定（2026-09-19 用户要求，两发布线同构）**：
    - **半径来源**：`BaseEffectCardItem#registerSelectorAction(String, TargetType, boolean, double radius)` 四参重载（2026-09-19 新增）让**单张牌**声明自己的锁定范围；{@code radius <= 0}（= 三参重载）继续沿用前置库配置 `GameplayConstants.TARGET_SELECT_RADIUS`。`SelectorAction#radius()` 覆写：显式声明者原样返回，否则 `TargetSelectionAction.super.radius()`。
    - **夹取上限 = 32 格**（`TargetSelectionManager.MAX_SELECT_RADIUS`，对应前置库 `TargetSelectionAction#radius()` javadoc 的「配置上限 32 不可突破」）：`start` 用 `min(action.radius(), 32)` 生成会话半径 —— ⚠️ **不得**再写成 `min(action.radius(), 配置值)`（`GameplayConstants.TARGET_SELECT_RADIUS`（前置库**固定常量 16**，非配置项）现在只表示**缺省**范围，按它夹取会把声明 32 的活体书页静默截成 16）；`confirm` 自 2026-10-08 起**只按 `session.radius`** 校验距离（不再是 `max(配置值, session.radius)`）：客户端 UX（准星射线 / 半径高亮 / 提示）与服务端确认同源，声明 16 / 24 的牌不会被 16 格缺省值放宽，声明 32 的会话也不会被拦下。
    - **各牌声明的初始射程（2026-10-08 用户裁决，各线同构）**：每张牌在自己类里声明 `public static final double LOCK_RANGE = <n>;` 并用四参重载注册 —— 对怪激光 `MonsterLaserCardItem` = **32**、对怪板砖 `MonsterBrickCardItem` = **16**、轨道炮 `OrbitalStrikeCardItem` = **24**、定向爆破 `DirectionalBlastCardItem` = **24**、活体书页 `LivingPageItem` = **32**、符卡-祸 `HuoCardItem` = **32**；**所有对友方使用的功能类效果牌统一 16 格** —— 狂暴 `BerserkCardItem`、加急加快 `ExpressDeliveryCardItem`、奢华大餐 `LuxuryFeastCardItem`（⚠️ 与本类既有的 `RANGE = 6.0`「治疗扩散半径」不是同一概念）、你有我有 `YouHaveIHaveCardItem`、符卡-福 `FuCardItem`。
      未声明半径的动作（各立牌与三参注册）仍取前置库**固定缺省值** `GameplayConstants.TARGET_SELECT_RADIUS = 16`（`public static final`、库注释明写「不写入配置文件」、`GameplayConstants.applyConfig` 不涉及 ⇒ 当前不可配置，2026-10-08 核实）；新增牌**必须**用四参重载显式声明 —— 显式声明后即便将来该值改为可配置，单张牌的射程也不会被意外改变。

    - **玩家侧加成（2026-10-03 用户裁决，两发布线同构）**：声明值之上还有一层**按玩家**的加成，唯一入口 = `target/SelectorRangeModifiers#apply(player, actionId, baseRadius)`（在 `TargetSelectionManager#start` 里调用）：
      ① **探天卫星筹码** `SatelliteChipItem.EFFECT_CARD_RANGE_BONUS = 0.5`（**佩戴即生效**，`isEquipped` 含骰子总闸门）—— 只作用于**效果牌**动作（判据 `BaseEffectCardItem#isEffectCardAction(actionId)` = 注册表实例 `instanceof SelectorAction`）；
      ② **「书页射程」状态** `RinPageRangeEffect.RANGE_BONUS = 0.5`（调查员立牌 rin 主动追加的 2:00 状态）—— 只作用于**活体书页**（判据 `LivingPageItem#isLivingPageAction(actionId)`）。
      ⚠️ **两处按「相加」合并**，再按 `SelectorRangeModifiers.MAX_ENHANCED_RADIUS` = **64 格**夹取（32 × (1+0.5+0.5)）⇒ **两段夹取**：声明值仍不得越 32（`MAX_SELECT_RADIUS` 不动），只有**加成后**的会话半径可越 32。客户端射线 / 半径高亮 / 服务端 confirm 读的都是这个夹取后的会话半径（随 `TargetSelectStartPayload` 下发）⇒ 三处天然同源。⚠️ **加成不走动作的 `radius()`**：前置库该接口无玩家参数（契约固定），故只能在会话开局处注入；新增加成来源时必须走本类，禁止在 `start` 里再写第二份判定。
    - **距离一律三维（含垂直高度差）**：服务端 `Player#distanceToSqr`、客户端 `distanceToSqr` 与射线长度共用同一 `radius`，**没有**「只算水平距离」的分支（本次用户要求「包括垂直距离」即指此）。
    - **活体书页 = 32 格**：`LivingPageItem.LOCK_RANGE = 32.0D`（取契约上限；该值同时决定客户端准星射线长度、半径内高亮范围与「距目标多远还能确认」）。
    - **「指向」= 指向外框（不是指向碰撞盒）**：准星判定只认**外框盒**的相交 —— 盒 = `TargetSelectionHighlighter#hitFrameBox(entity)`（与描边同源：`TargetOutlineCapture.outlineOf` 的「碰撞盒 ∪ 逐帧实测模型外框」再按**命中档**半线宽外扩、底面按 `BOTTOM_LIFT` 抬升；⚠️ 命中档 1/16 的盒与「半径内其它可选目标」1/128 描边盒每侧差 0.027 格 —— 判定取前者，故「指向更细的那圈框」自然也算命中）；`TargetSelectionClient#updateRaycastTarget` 用 `pickFrameTarget(...)` 遍历搜索盒内实体、以 `AABB#clip` 求射线与盒的交点并取**沿视线最近**的一个。⚠️⚠️ **视点落在盒内必须单独判为距离 0**（`frame.contains(eye)` 分支）——vanilla `AABB#clip` 只认「严格从板外进入」的相交（`getDirection` → `clipPoint` 的 `startSide < minSide` 条件），起点已在盒内时**必返回 empty**；原版 `ProjectileUtil#getEntityHitResult` 正是靠 `aabb.contains(startVec)` 分支覆盖这种情况（1.21.1 `ProjectileUtil.java:77-82`、1.20.1 `:64-69`）。**贴脸正对时（僵尸伸直双臂使外框盒前伸约 0.75 格，而玩家与生物的最小中心距约 0.6 格）框会把视点整个包住**，漏掉该分支就会「画面里画着框、左键却只弹『没有可用的目标』」，与「指向外框即可选中」的初衷相反（该缺陷由 2026-09-19 独立代码验证发现并当场修掉）。⚠️ **不得**退回原版 `ProjectileUtil.getEntityHitResult`（只测碰撞盒 ⇒ 僵尸抬臂 / 蜘蛛伸腿 / 马头颈这类「可见但在碰撞盒之外」的部位点不中，正是本次要修的观感缺陷）。方块射线截断照旧（`player.pick(radius)` 的终点作为射线末端 ⇒ 墙后目标仍选不中），实体搜索盒 `inflate(1.5)`（已知边界：模型外框比碰撞盒外扩 >1.5 格的巨型实体，以及未被渲染/未被 `isTracked` 收录的实体，其盒退化为碰撞盒 —— 与描边「画不出来的也不参与判定」同源）。
    - **回归**：`SELECTOR-KEYS-*`（按键语义 / 四态读数）与 `LIVING-PAGE-*`（`SW1/SW2` 滚轮放行）不受半径/线宽改动影响；跨版本读数口径见 `scripts/test/TESTING-SPEC.md` 附录 A 的 2026-09-19（续 6）条目。

16. **选择会话的输入收口（2026-10-05 修订：主动技能键不再参与；各线同构，移植必带）**：会话期间（含效果牌的「手持即选择」会话）模组**只**接管下列三项，**其余一律放行**：
    - **鼠标左键 = 释放**（确认目标；`confirmByPrimaryClick()`，DEBUG `key=left action=confirm|no_target`）；
    - **不潜行的鼠标右键 = 对自身使用**（`allowSelf=true`，见第 2 条 ①）**或 收起**（`allowSelf=false`，见第 2 条 ②，DEBUG `key=right action=cancel`）；
    - **下蹲 + 鼠标右键 = 收起**（DEBUG `key=right_sneak action=cancel`）；
    ⚠️ **主动技能键（默认 J）自 2026-10-05 起放行**（原「J = 收起」口径作废；见第 5 条）—— 不再出现在本清单里（会话中照常触发立牌主动技能）。
    ⚠️ **鼠标中键 / 侧键放行**（原实现无条件 `setCanceled(true)`，连「选取方块」都吞掉；现在**只对左键与右键**取消）。
    ⚠️ **卡牌栏键 H**：只被**按键开启的立牌会话**拦（老口径不变）；**「手持即选择」会话放行** —— 该类会话本来就不因开界面而取消（`onScreenOpening`），吞掉它自相矛盾。
    ⚠️ **滚轮**：立牌会话拦、手持类会话放行（2026-09-19 裁决，见第 6 条第二项；`onMouseScroll` 对 `holdToSelect` 早退）。
    ⚠️ **收起 ≠ 永久禁用**：收起走服务端 `TargetSelectionManager#cancel`（手持类同时写抑制闩）⇒ 该牌仍在主手期间选择器**不自动重开**；把牌移出主手再握回来即可重新开局，J 也随之恢复为「施放立牌主动技能」。
    ⚠️ **旧口径作废**：`key=right action=self_unsupported`（右键只提示、会话保留）**不得**再出现；`!isHoldToSelect()` 的 J 豁免同样不得再引入。

- **渲染口径的平台差异（1.20.1 实装 / 实测，26.1.2 迁移按此逐条处理；2026-09-18 t26 入档）**：
  - **(a) 状态常量的取名方式**：`RenderStateShard` 的 `NO_TRANSPARENCY` / `LEQUAL_DEPTH_TEST` / `COLOR_DEPTH_WRITE` / `CULL` / `LIGHTMAP` / `OVERLAY` / `RENDERTYPE_ENTITY_SOLID_SHADER` 在 **1.20.1 是 `protected static final`**（1.21.1/NeoForge 可直接引用）。取法 = 以子类**只读再导出同一批常量对象**：`private static final class States extends RenderStateShard { … static final TransparencyStateShard TRANSPARENCY_NONE = NO_TRANSPARENCY; … }` —— vanilla `RenderType` 本身就是这么用的（1.20.1 反编译源 `RenderType.java:22` = `public abstract class RenderType extends RenderStateShard`；`:40` 的 `ENTITY_SOLID` 直接按简单名取 `RENDERTYPE_ENTITY_SOLID_SHADER` / `NO_TRANSPARENCY` / `LIGHTMAP` / `OVERLAY`，且同为 `NEW_ENTITY + QUADS + 256 + TextureStateShard(..., false, false)` —— 与第 7 条 PRISM 的 CompositeState 逐项相同；该源取自 `forge-1.20.1-47.4.10-sources.jar`，t26 已复核）。**不复制、不重建 ⇒ 仍是原版同一个对象实例（`==` 同一）⇒ CompositeState 与 1.21.1 逐项相同**，故**不需要 mixin 访问器、也不需要 AT，refmap 零风险**（t13 已用最小 javac 工程验证该 protected 继承访问合法）。锚：`forge-1.20.1` 的 `client/TargetSelectionHighlighter` 内「只读再导出」子类（`States`）。
  - **(b) 无 `Entity#getScale()`（SCALE 属性是 1.20.5+ 才有）**：1.20.1 的渲染管道没有这一步 ⇒ `measure(...)` **不放** `pose.scale(getScale())`，该线**不存在「缩放体」形态**（t14 的缩放体用例在 1.20.1 只能以「无缩放」为基线）；**幼年体仍可测** —— 其 young 缩放在 `AgeableListModel#renderToBuffer` 的 young 分支内（1.20.1 `AgeableListModel.java:44-74`），由模型自己画进探针 ⇒ 会被捕获。该线读数行因此**不含 `scale=`**（字段为 `entity/baby/collision/model/used`；1.21.1 为 `entity/scale/baby/…`）。
  - **(c) 覆写 `scale()` / `setupRotations()` 的实体无法重放**（1.20.1 例：`StriderRenderer` / `VillagerRenderer` 幼年 0.5 缩放、死亡/睡眠/旋转攻击姿态、充能苦力怕脉冲）⇒ 框盒退化为「**碰撞盒 ∪ 未缩放实测外框**」，**只可能偏大、绝不内缩**（与第 11 条 ① 同一局限；底面按第 8 条抬升 0.02 格除外）。

- **缺省半径**：`GameplayConstants.TARGET_SELECT_RADIUS` = 前置库**固定常量 16 格**（`starenginelib`；`public static final int`、库注释明写「不写入配置文件」、`GameplayConstants.applyConfig` 不涉及 ⇒ **无 `target_select_radius` 配置键**，各线消费方与前置库均无该键，2026-10-08 核实）；语义 = **缺省**半径（不再充当硬上限，单项声明见第 15 条）；服务端确认距离校验自 2026-10-08 起**只按会话半径** `session.radius`（不再取 `max(配置值, 会话半径)`），会话半径由 `TargetSelectionManager.start` 夹到契约上限 32。⚠️ **与前置库文档的措辞差异（已登记，不改库）**：`TargetSelectionAction#radius()` 的 javadoc 仍写「服务端确认校验仍以配置值为准」，而本模组按用户要求让**显式声明更大半径**的动作（当前只有活体书页 = 32）在确认时按会话半径放行；行为取向是「配置值 = 缺省值」而非「配置值 = 上限」。**2026-10-08 已消除该不一致**：`confirm` 改为只按 `session.radius` 判据（见第 15 条）。由于该缺省值是**固定 16**、且现有动作的声明半径均 ≥ 16，本次改动对现有动作**行为等价**；它消除的是「将来该缺省值可配置、或新增声明小于 16 格的牌时服务端比客户端宽」的隐患，并让客户端 UX 与服务端确认同源。
- **调试 LOGGER（必须）**：目标选择器相关代码统一 `[Astral Dice][TargetSelection*]` 前缀 —— 现有前缀：`[TargetSelectPrompt]`（按键语义，`TargetSelectionClient#logPrompt`）、`[TargetSelection]`（服务端会话落账，`TargetSelectionManager`）、`[TargetSelectBounds]`（可见外框读数，`TargetOutlineCapture`）；标记见自动化测试流程子配置的断言清单；dev run 已 `logLevel=DEBUG`。（**已删除**的客户端键盘拦截 Mixin 不再出现在任何前缀清单里。）
- **接入方式**：动作注册后即可被任何立牌/效果牌调用；当前已注册：**占星师立牌 `haiqing_weak_mark`**（`ENEMY_OR_RIVAL`）、**秘密侦探立牌 `bonnie_undercover`**（`ENEMY_OR_RIVAL`）、**枪匠立牌 `moses_apply_broken`**（`ENEMY`）、**游戏大师立牌 `ren_privilege`**（`PLAYER`，并实现 `SelfTargetable#allowSelf()` 返回 `true` ⇒ 允许对自身使用）、**史莱姆立牌 `lulu_healing_slime`**（`PLAYER` + `allowSelf=true`；2026-09-19 由「自身 3 层治愈 + 瞬间治疗」重写为「对自身或被指向的玩家施加，两项范围能力以被指向的目标为中心」）、**四张效果牌动作**（加急加快 `express_delivery` / 奢华大餐 `luxury_feast` / 狂暴 `berserk` —— `PLAYER` + `allowSelf=true`；你有我有 `you_have_i_have` —— `PLAYER` + `allowSelf=false`；2026-09-25 用户裁决从旧的「下蹲右键对其他玩家」迁到选择器）。新增真实动作时在对应立牌/效果牌类中注册并调用 `TargetSelectionManager.start`；调用方必须自行处理冷却/出牌锁等前置校验（效果牌侧的触发与统一门控见 `BaseEffectCardItem#selectorActionId` / `tickHeldSelector` / `useViaSelector` / `playFromSelector`）。⛔ **2026-09-22 交付清理**：调试命令 `/astral_dice targetselect` 与三个演示动作 `test_echo_{player,enemy,living}` 已随 `event/TargetSelectionTestCommand` 在各线一并删除（连同 3 条 lang 键），正式动作与效果牌动作不受影响。
- **效果牌走选择器的门控口径（2026-09-25 用户裁决，四张牌已迁移；必须遵守）**：`BaseEffectCardItem` 的 `selectorActionId()` 返回非 null 时，**触发方式是「手持即选择」而不是按键**（见第 14 条）：服务端每 tick 由 `PlayerTickEvents` 调用 `BaseEffectCardItem.tickHeldSelector(ServerPlayer)`，主手持有该牌、当前不在会话中且未被抑制闩挡住时才 `TargetSelectionManager.start`；`use()` 与 `interactLivingEntity()` 保留为**幂等兜底**（会话已开时直接返回，不会二次开会话）。开会话前的服务端前置校验顺序：专属校验 → `EffectCardPeriod.isBlocked` → `TargetSelectionManager.isSelecting` 兜底。确认目标后由 `SelectorAction#apply` 取回 `SignSelectionGate.arm(player, actionId, stack)` 登记的那张牌：按**物品**在背包里找回那张牌（⚠️ gate 存的是 `stack.copy()` **快照**，不能按对象身份消耗；1.21.1 用 `ItemStack.isSameItemSameComponents`、1.20.1 用 `isSameItemSameTags`）→ `playFromSelector(...)` 走完原出牌流程（专属校验 → 出牌锁 → `applyEffect` → `registerPlay` → 糖果/电击手套/扫地机/大当家等钩子）→ **成功才消耗一张**。取消 / 会话被替换 / 登出 / 死亡 / **松手（卡牌离开主手）** ⇒ 记录清除、**卡牌不消耗**（与立牌口径一致）；卡牌已不在身上 ⇒ `msg.astral_dice.effect_card_selector_no_card`；开会话之后出牌锁才被占满/进入冷却 ⇒ `msg.astral_dice.effect_card_selector_blocked`，同样**不消耗**。目标类型与半径**逐牌显式声明**（伤害效果牌 = `CREATURE` / `CREATURE_OR_RIVAL`，功能类 = `NON_HOSTILE` / `PLAYER`；半径见第 15 条「各牌声明的初始射程」，**不再**取缺省常量统一值，也不是原来「准星 5 格」），`allowSelf` 决定能否右键自用。
- **actionbar 只有一槽位（2026-09-25 实测口径，必须遵守）**：客户端 actionbar 由 `starenginelib` 的 `ActionBarManager` 承载 —— `message`/`endTick` 各只有一个字段，`show()` 直接覆盖 ⇒ **同一 tick 内后发者覆盖先发者，玩家只看到最后一条**（`GameplayConstants.ACTIONBAR_DURATION_TICKS` 只决定这条显示多久，不排队、不叠行）。因此凡是「一次操作会连发多条提示」的路径都必须显式排定顺序：目标选择器确认路径的通用提示 `msg.astral_dice.target_select.applied` 已改为**在 `action.apply` 之前**发出，让各动作自带的专属提示（`bonnie_undercover_applied` / `haiqing_weak_mark_applied` / `ren_privilege_applied`）成为可见的那条；新增动作若自带提示，**不要**在 apply 之后再补一条通用提示。
- **立牌选择器类主动的「前置门控」与冷却约定（2026-09-17 用户裁决，取代旧「经 `isSelecting` 判断」表述）**：占星师 / 秘密侦探 / 枪匠 / **游戏大师** / **史莱姆**五个立牌的主动技能在 `BaseSignItem.performSkill` 的**第 2.5 步**（第 2 步 `isSelecting` 守卫之后、第 3 步 `handleUse` 之前）做前置门控 —— 按下主动键**只开启目标选择会话**（`TargetSelectionManager.start` 成功后 `SignSelectionGate.arm` 登记待执行记录）并立即 `return`：**不发牌、不抛 `SignActiveTriggeredEvent`、不写玩家级冷却/锁定、不施加效果、不计电流核心充能**。选择窗口取 `GameplayConstants.SKILL_WAIT_SECONDS`（秒；`expireTick = gameTime + SKILL_WAIT_SECONDS * 20L`，不写死数字）。
  - **确认合法目标后才继续原流程**：`TargetSelectionManager#confirm` 通过 token / 时效 / 目标存活 / 类型 / 距离校验后**先发通用「已确认」提示**（`msg.astral_dice.target_select.applied`），再调用 `TargetSelectionAction#apply`（施加效果 + 玩家级冷却 + 电流核心充能由各动作自行写入；各动作的专属提示在这里发出并因此成为可见的那条），最后由恢复点 `BaseSignItem.resumeGatedActiveSkill` 执行「风扇筹码发牌 + 抛 `SignActiveTriggeredEvent`（订阅方行为不变）」；门控路径**有意不补发**默认「主动技能已启动」提示（2026-09-17 用户裁决 O1，**结论不变**；理由已随 2026-09-25 F8 顺序修复更新：该 tick 已由通用提示与动作专属提示反馈过，再补发它会成为唯一可见的一条）。
  - **未选（取消 / 超时 / 会话被替换 / 登出 / 死亡）⇒ 该次主动等同「未使用」**：待执行记录被清除，**不发牌、不进冷却、不施效、不充能**。这五个立牌因此**不再保留**自己的 `handleUse`（门控分支在其之前 `return` ⇒ 原覆写不可达，且其体内是第二处 `TargetSelectionManager.start` 入口；2026-09-17 用户裁决 O2 已删除），`BaseSignItem#handleUse` 默认实现返回 `fail` 并打一条 WARN（弥补去掉 `abstract` 后失去的编译期约束）。
  - **边界（必须守住）**：只作用于**这五个**覆写 `selectorActionId()` 返回非 `null` 的立牌；其余立牌与效果牌的主动路径**逐字不变**（`selectorActionId()` 缺省 `null` ⇒ 不进第 2.5 步，走原流程立即执行并在第 5 步照旧发默认提示）。
  - **新增门控立牌时**：只覆写 `selectorActionId()` 返回自己的 action id（效果 / 冷却 / 充能写进对应 `TargetSelectionAction#apply`），**不要**再写 `handleUse`；两发布线同构实现（`neoforge-1.21.1` + `forge-1.20.1`）；26.1.2 线**已有**目标选择器全套（`target/` 四件 + `client/TargetSelectionClient` + 三个 `TargetSelect*Payload`，见 `docs/compat-26.1.2-neoforge.md`），但本批「效果牌改走选择器」尚未同步到该线（**待迁移清单见 `scripts/test/TESTING-SPEC.md` 附录 A 的 2026-09-25「效果牌『手持即选择』」条目第 ④ 条**：触发 / 收官 / 抑制闩 / 提示键 / 文案 / 探针 / 用例逐项）。旧等待器附件 `SIGN_READY_TYPE/EXPIRE` 已废弃（定义保留，禁止新代码读写）。

## 立牌 tooltip 格式规范（Sign Tooltip Format）— 必须遵守

所有立牌 tooltip 由 `event/ModTooltipHandler.onItemTooltip` 的统一辅助方法(`addSignLines`/`addChipLines`)渲染,格式如下:

```
主动技能（按下 <按键> 触发）:
<标准项>
<带子项>:
- <子项>
被动技能:
<标准项>
<带子项>:
- <子项>

<备注信息(紫色,无符号)>

<立牌计数器>
```

- 标题:金(§6),结尾带冒号;主动技能标题不含冷却倒计时(冷却由底部"冷却中"行单独显示)。
- 列表:普通项无符号、无缩进;子项带 `- ` 前缀(以 lang 中两个空格开头的行识别);**无前导空格缩进**。
- 备注区:浅紫(§d)、无标题、无列表符号。
- **第二被动（联动技能，如「心意相连」「完美帮手」「挚友守护」「挚友祝福」）一律放备注区**，用 `addSignNoteLines(...)` 单独一个键承载（**不要**塞进 `*_passive` 正文，也不要写成 `- ` 子项）：渲染行序 = …被动正文 → `tooltip.add(Component.empty())` → 备注区 → 计数器 → 冷却中。键名沿用语义拼音（`fen_xinyi` / `zhao_wanmei_bangshou` / `sherry_zhishou_shouhu` / `hanna_zhishou_zhufu`）。⚠️ 备注区底色是 `§d`，行内高亮后回落请写 `§7`（`addSignNoteLines` 会统一替换成 `§d`）；写 `§r` 会复位成纯白。
- 颜色约定:标题=金(§6)、时间=蓝(§9)、数值=黄(§e)、效果=青(§b)、负面/冷却中=红(§c)、普通=灰(§7)、备注=浅紫(§d)。
- 时间格式:持续时间统一 `§9MM:SS§7`(蓝,尾部 §7 恢复灰),不加外括号;速率/数值保持原样。
- **彩色代码后统一用 `§7` 恢复普通灰,禁止使用 `§r`**:`§r`(RESET)会把后续文本重置为纯白 #FFFFFF(亮白),与 tooltip 普通灰不一致;`§7` 只恢复灰色,后续若再有彩色代码会被其覆盖,安全无害。
- 战斗牌 tooltip:费用置于**最上方**、**整行黄色**,格式 `费用：◆◆`——**本地化标题**(lang 键 `tooltip.astral_dice.card_cost`:zh「费用：」/ en「Cost: 」/ ja「コスト：」;实现 = `Component.translatable(key).append(Component.literal("◆".repeat(cost)))`)+ 用 `◆` 符号按费用重复(1费=◆、2费=◆◆),费用由 `CardRegistry.cost(type, player)` 动态提供(含护法名刀折扣);下方为描述行(`点数 | 剩余次数: X`)。⚠️ **2026-09-24 用户裁决改版**:原为硬编码 `Cost: ` 前缀 + `⨀`(U+2A00,未本地化、字形可疑)。
- **筹码/物品 tooltip 的 lang 值若含 `\n` 换行,必须在 `ModTooltipHandler` 中用 `addChipLines(...)` 逐行拆分后添加**,禁止整段 `Component.translatable(...)` 直接入列——整段组件中的真实 `\n` 会被渲染成方块占位符(如夹心饼干-美味曾经出现的问题);与立牌 `addSignLines` 同理。
- **创建筹码必须同步创建 tooltip**:每个新增筹码物品必须同步完成 lang 的 tooltip key(zh_cn/en_us 成对)与 `ModTooltipHandler.onItemTooltip` 中对应的 `stack.is(ModItems.XXX)` 分支(多行一律经 `addChipLines`);禁止创建只有注册与 lang 名称、没有 tooltip 渲染分支的筹码。

### 新增内容 tooltip 文案的唯一基准（2026-09-21 用户裁决）— 必须遵守

**新增立牌 / 卡牌 / 骰子 / 筹码的 tooltip 文案，唯一基准是「玩家创建该内容时给出的主动技能 / 被动技能（或功能）原文」。代理不得自行添加注释，也不得把「技能补充说明」段的内容搬进 tooltip。**

| # | 规则 | 说明 |
|---|---|---|
| 1 | **逐字照搬** | 实词、语序、条件、数量一律照抄玩家原文。只允许四类**排版级**处理：① 按句边界插 `\n` 分行；② 行首两空格标记子项；③ 染色码（`§e` 数值 / `§9` 时间 / `§7` 复位）；④ 标点归一（`"…"` → `「…」`、字面 `%` → `%%`）。**改词、调序、增删信息都算违规** |
| 2 | **「补充说明」「备注」段隔离** | 玩家常在同一条消息里附「技能补充说明」与「备注」——那是**给代理实现技能用的数值与口径资料，不是玩家文案**。整段不进 tooltip |
| 3 | **典型误引入项（黑名单）** | 范围格数（16 / 12 格）、内部上限（狐光 20 层）、容量上限（临时牌 9 张）、人数安全上限（32 人）、强制冷却（1:00）、发牌构成（2 战斗 + 1 效果）、快照 vs 实时口径、死亡 / 重登 / 离线的清除分支、效果图标说明、目标选择器的「排除生物与自身」。**判据：原文里写了才写，代理选的数字一律不写** |
| 4 | **玩家后续追加的指令要并入** | 玩家在创建之后单独发的技能要求（如「狐光防刷」「主动不进入冻结、叠加补给并重置有效期」）**属技能正文的延展，应当并入**；但必须在交付说明里逐条标注来源时间戳供复核 |
| 5 | **基准来源优先级** | ① DSH 会话 `user/message` 原话（唯一权威，多帧 zstd 需 `zstandard` 流式读，或读导入产物 `temp/t-import-dsh/raw/*.jsonl`）② DSH engram 项目记忆（用户后续追加指令）③ `docs/features/*-spec.md` 的「用户口径（原文要点）」段。⚠️ **`docs/features/*-spec.md` 是代理产出**：其数值表多为代理自选，只可当索引，**不得当文案基准** |
| 6 | **自检判据** | 逐句问「这句话的字面来源是哪条用户消息？」——答不上来就删 |
| 7 | **原文笔误按最小改动修正并声明** | 玩家原文里明显的笔误按**最小改动**修正（实例：nardis 被动「每装备一张攻击牌**牌**」→「攻击牌」，2026-09-21 `f3d92e70`），**必须在交付说明里单独声明**，不得静默改写，更不得借机"顺手润色" |
| 8 | **适用范围含手册条目与卡牌 tooltip** | `astral_dice.guide.entry.*` 的**技能描述段**与 `tooltip.astral_dice.card.*` 同样适用本表（2026-09-21 用户裁决，把原先「手册是另一套文本」的口径扩到本约束下）；手册**专用的导航信息**（配方档、由哪张牌发放）保留为客观事实，其余按玩家原文回归 |
| 9 | **精简优先、保留黑箱（2026-10-26 用户裁决）** | tooltip 只交代「做什么」，**不解释「怎么算 / 内部状态」**：叠层口径、结算次序、内部计时器与图标、层数上限、冷却或范围的常数、目标筛选细则、「共 N 点」这类算术合计**一律不写**。玩家能自己在游戏里发现的细节都属于可删项。详细口径见下方〈tooltip 精简原则（保留黑箱）〉 |

⚠️ **手册条目不重复配方清单（2026-10-26 用户裁决，补充本表第 8 行）**：Patchouli 条目已有独立的 `recipe` 页展示配方 ⇒ `astral_dice.guide.entry.*` 正文**不再复述**「配方：<材料清单>（<档位>）」整句，档位由物品稀有度与配方页承载。首个清理对象 = `astral_dice.guide.entry.lingling_sign.3`（三语 × P0 两线一并删除该句，其余技能描述一字未动）。

#### tooltip 文本书写规范（标点与留空）— 必须遵守（2026-11-07 用户裁决）

> 起因：2026-11-07 用户两次指出 sykes 立牌 tooltip 的括号写错（用了 `【】` 与全角时长括号、且 `缓慢 II(0:30)` 缺空格）。为使后续所有 content 的写法不再各写一套，本节把**标点与留空**固化为规则，机器判据见 `tools/verify_tooltip_format.py`，可读版见 `docs/tooltip-color-rules.md` §6。

| # | 规则 | 判据 / 正反例 |
|---|---|---|
| 1 | **专有名一律直角引号 `「」`**，禁止方头括号 `【】` | 角色 / 物品 / 机制 / 状态效果 / 区域等：`「魔渊触须」`、`「魔渊区域」`、`「渊蚀印记」`。存量已于 2026-11-07 五线 × 三语全量改净（15 个 lang 文件、133 个值） |
| 2 | **时长后缀一律半角括号，且括号前留一个空格** | `攻击力 §e+2§7 (§92:00§7)` ✅ / `攻击力 §e+2§7（§92:00§7）` ❌ 全角 / `攻击力 §e+2§7(§92:00§7)` ❌ 无空格 |
| 3 | **自然语言夹注仍用本语言全角括号** | 中文 / 日文 `（每人一次，自身可叠加）`；不要把夹注也改成半角 |
| 4 | **罗马数字等级与中日文名之间留一个空格** | `缓慢 II`、`移動速度上昇 II`、`Speed II`；禁止 `移動速度上昇II` / `缓慢II` |
| 5 | **续行符号由渲染器负责，lang 值不得自带** | `addSignLines` 会把「行首两空格」的续行渲染成 `§7- 文本` ⇒ lang 里不要写 `-`、`•`，也不要用行首两空格做缩进 |

**守门**：`python tools/verify_tooltip_format.py`（扫描五线 × `zh_cn` / `en_us` / `ja_jp` 的 `tooltip.*` / `effect.*` / `astral_dice.guide.entry.*` 值，四条规则逐条判定；通过时打印 `TOOLTIP_FORMAT: OK checked=N files=15 …`，失败打印 `TOOLTIP_FORMAT_VIOLATION:` 明细并 exit 1）。改动 lang 文案后必须与 `python tools/check_lang_sync.py` 一起跑。

#### tooltip 精简原则（保留黑箱）— 必须遵守（2026-10-26 用户裁决）

> **起因**：2026-10-26 用户实读界面后指出，tooltip 此前为「把玩法解释清楚」塞进大量机制注释（结算口径、算术合计、内部计时器/图标有无、联动叠层方式），**破坏了可读性，也违背「保留黑箱」的设计取向**。用户亲自把 `tooltip.astral_dice.sign.jill_active` 的效果牌行改成极简式；本小节以该改写为**正样本**固化口径。

1. **一句话原则**：tooltip 回答「这张牌 / 这个筹码干什么」，**不回答「内部怎么算」**。不需要把玩法讲全，**保留一定黑箱性**。
2. **长度预算**：单条技能正文（不含标题、备注区）**≤ 4 行**，每行尽量 **≤ 40 汉字**（en ≤ 100 字符 / ja ≤ 45 全角）。超预算时**先删解释，不删事实**。
3. **每行一个可执行事实**，模板 `<牌型 / 条件>：<对象><数值效果>（<时间>）`；数值 `§e`、时间 `§9`、行内回落 `§7`（与〈立牌 tooltip 格式规范〉一致）。
4. **禁止项（黑名单，可 grep 复核）**：`按张数叠加`、`各自结算`、`逐张…结算`、把「全效果牌」当 tooltip 术语、`计时器`、`图标`、`共 N 点` 这类算术合计、内部联动说明（如「温暖按治疗次数叠层」）、冷却 / 范围的常数秒数。**唯一例外** = 玩家原文里本来就写了（本表第 1 行「逐字照搬」优先）。
5. **正样本（2026-10-26 用户亲改，`neoforge-1.21.1` zh_cn）**：
   - 改前（臃肿，228 字符）：`效果牌：每张使目标立即恢复 §e2§7 点生命（按张数叠加，且每张各自结算为一次治疗 —— 三张 = 三次治疗、共 §e6§7 点；「温暖」按治疗次数叠层）；三张均为效果牌（全效果牌）时不给计时器与图标`
   - 改后（正样本，148 字符）：`效果牌：目标恢复 §e2§7 点生命`
   - 被删的只有**结算口径与内部状态**；「牌型 → 对象 → 数值」这条信息链一字不少。en / ja 对应行同批收敛为 `Effect card: target heals §e2§7 HP` / `効果カード：対象のHPを §e2§7 回復`。
6. **三语 + P0 三线同批**：zh 改完必须同批改 `en_us` / `ja_jp`（键集一致、行结构与染色位置一致）；P0 = `neoforge-1.21.1` + `forge-1.20.1` + `neoforge-26.1.2` 同批；P1 两线（`fabric-1.20.1` / `fabric-1.21.1`）待用户下达。
7. **手册分档（Patchouli）**：`astral_dice.guide.entry.*` 是查阅面，允许比 tooltip 详细（可以写「怎么算」），但同样禁止把内部实现细节写成玩家文案。⚠️ 2026-10-26 **只**精简了 tooltip，手册条目是否同口径**待用户裁决**（欠账见交接正本 §5）。
8. **自检三问**：① 这句删掉，玩家会玩不出来吗？（不会 ⇒ 删）② 这句在解释内部实现吗？（是 ⇒ 删）③ 超了行数预算吗？（超 ⇒ 先删解释）。
9. **守门**：`python -B tools/verify_sign_balance_changes.py` 对 4 个受裁决角色（dorothy / jill / deepseek / nancy）的 **tooltip 键**按精简口径检查（关键事实必须出现 + 黑名单措辞不得复活）；**手册键仍按详细口径**检查。染色另跑 `scripts/audit/tooltip_color_audit.py`；标点与留空跑 `python tools/verify_tooltip_format.py`（见〈tooltip 文本书写规范〉）。
落地流程、实现细节词表与校验见技能 `astral-dice-tooltip-optimizer`；染色另见 `tooltip-color-rules`。

## 动作栏（ActionBar）口径 — 必须遵守（2026-09-29 成文）

> 背景：tooltip 染色规则**明确不适用于动作栏**（见 `docs/tooltip-color-rules.md` 首部「不适用」名单），而动作栏此前**没有任何成文规范** ⇒ 同一条 UI 长期存在「值内自带 `§` 码 vs 外层 `withStyle`」的冲突、拒绝类该红却黄、以及两套渲染通道并存。本节把现行做法固化，各线一致。

1. **唯一通道 = `ActionBarPayload`（各线）**：1.21.1 / 26.1.2 走 `PacketDistributor.sendToPlayer(sp, new ActionBarPayload(msg, ticks))`，1.20.1 走 `ModNetwork.sendToPlayer(sp, new ModNetwork.ActionBarMessage(msg, ticks))`；客户端侧本机提示走 `ActionBarManager.show(msg, ticks)`。
   ⚠️ **禁止**用裸 `player.displayClientMessage(msg, true)`（或 26.1.2 的 `sendOverlayMessage`）发动作栏 —— 那是**原版覆盖层**：白色、绘制在 `guiHeight-68`、原版计时，与模组动作栏（带样式、**位置随状态条动态**、固定时长）**不是同一块 UI**，混用会出现「颜色与位置都不一致」。**例外（唯一）**：双端加载类（如 `item/card/BaseEffectCardItem` 的 `isBlockedOnClient`）**不得**引用客户端类 `ActionBarManager`（否则专用服务端 `NoClassDefFoundError`），此类只能保留原版通道，但**必须显式 `.withStyle(...)` 着色**，不得留默认白。
2. **文案值内禁止任何 `§` 色码，整条颜色由外层 `.withStyle(...)` 决定**（用户 2026-09-27 裁决，`BaseSignItem#sendSignActionBarColored` 类头有原始记录）。
   原因：外层统一是 `YELLOW`，此时 `§e` 是**空操作**，而收尾的 `§7` 会把后半句**重置成灰色** ⇒ 出现「**前半黄、后半灰**」的断层（实测：机械师「手牌不足」）。⇒ 语言值里**一律不写** `§e`/`§7`/`§9`；需要强调数值时改文案措辞，不改颜色。
   ⚠️ 动作栏**时间也不用蓝**（与 tooltip 的 `§9` 口径不同）：`target_select.time` 的既有口径就是黄色，故 `hanna_float` 的 `§9魔女漂浮 (1:00)§7` 已按本条清掉。
3. **配色只有两档**：**正常 / 成功 / 引导 = 黄**（`ChatFormatting.YELLOW`），**拒绝 / 阻止 / 失败 = 红**（`ChatFormatting.RED`）。判据看**文案本身**是否在说「无法 / 未释放 / 不足 / 没有 / 已达上限 / 生效中（拒绝）」。
   落点：立牌类走 `BaseSignItem#sendSignActionBar`（黄）与 `#sendSignActionBarColored(player, RED, …)`（红）；`notifyActionBar(player, key, signName, color)` 为带色重载。⚠️ **`sendSignActionBarColored` 不是留给个别消息的特例** —— 2026-09-27 只改了机械师一条，其余 11 条拒绝类长期留黄（2026-09-29 补齐）；今后新增拒绝类提示**必须**用它。
   ⚠️ **禁止第三种颜色**：`item/chip/CurrentCoreChipItem` 的 `AQUA` 已拆为「充能不足 ⇒ 红 / 冷却立即完成 ⇒ 黄」，其 `sendActionBar(Player, ChatFormatting, String, Object...)` 形参即色档，勿再写死颜色。
4. **各线同一条消息必须同色**：同一 lang 键在各线不得出现不同色档（历史缺陷：`msg.astral_dice.mamushi_cooldown_locked` 在 1.21.1/26.1.2 经 `CurrentCoreChipItem` 为青、在 1.20.1 经 `MamushiSignItem#notifyForcedCooldown` 为白）。
5. **`withStyle` 在 `MutableComponent` 上，不在 `Component` 接口上**：写法只能是「`Component.translatable(...).withStyle(...)`」（`translatable` 返回 `MutableComponent`）。把样式套在**形参类型为 `Component`** 的变量上会编译失败（`符号: 方法 withStyle(ChatFormatting)` 位置: 类型为Component的变量）⇒ 需要着色的 helper 其形参类型要写 `MutableComponent`，或把着色放到调用点。
6. **取证**：动作栏是客户端可见状态，服务端探针判不了；改动的可断言面 = 语言键存在性（各线 × 三语）+ `msg`/`hud` 前缀值内 `§` 计数为 **0** + 开 jar 核对。
   守门脚本：**`python tools/audit_actionbar.py`（退出码 0 = 通过）** —— 一次跑齐三条硬约束（值内禁 `§` / 键各线×三语齐 / 原版覆盖层通道白名单），实现要点：扫「helper 名并集 + 直接构造 + 原版通道」三类落点、**先去注释再扫**（否则 26.1.2 javadoc 里的 `{@code sendOverlayMessage(...)}` 会误报）、**排除以 `.` 结尾的动态拼接键**（`"msg.astral_dice.fanny_event." + roll`）；新增动作栏 helper 必须登记进该脚本的 `HELPERS`，否则其调用点的键会被漏扫（假绿）。键数由脚本自行报告，**规范里不写死数字**（各分支键数不同，写死必然漂移）。
   另跑 `python -B tools/check_lang_sync.py`（0 = 通过，stdout 直接读）与 `python -B scripts/audit/tooltip_color_audit.py`。

7. **位置与时长（2026-10-03 用户裁决，必须遵守）**：模组动作栏的文字基线取 **`guiHeight-68`**（与原版 actionbar 同高）。
   原版 hotbar **物品名提示**固定在 `guiHeight-59` 且随护甲/血量行上移；此前本模组写 `58` ⇒ 二者**仅差 1px**，
   同时出现时同一行互相压盖（用户实报「ActionBar 文本有时会和物品名称提示重叠」）。**改这个坐标要改前置库**
   （`client/ActionBarManager#render`，四平台各一份、不在 `common`）。
   两项时长（原配置 `actionbar_duration_ticks` / `actionbar_fade_ticks`）**已移出配置文件**、改为**固定常量**：
   **总时长 60 tick = 3 秒、淡出 10 tick = 0.5 秒**。权威常量在**前置库** `GameplayConstants#ACTIONBAR_DURATION_TICKS`
   / `#ACTIONBAR_FADE_TICKS`；消费方 `config/ModCommonConfig` 保留**同值**的 `public static final int` 并在
   `snapshot()` 里注入（库 `GameplayConfigValues` 的字段按 1.x 契约不删）。这么做的目的是让新值对**所有玩家
   强制生效** —— 框架对「已存在且校验通过」的配置键**原样保留文件值**，只改默认值对已安装玩家无效；旧配置里的
   `[actionbar]` 段会被框架自动清除。⚠️ 改这两项必须**同时改库 + 消费方**，且消费方 `CONFIG_VERSION` 要 +1。
8. **位置公式跨线不同（2026-10-05，库 `starengine_lib` 1.0.12）**：模组动作栏的 y 由库 `client/ActionBarManager` 给出 ——
   **两条 NeoForge 线**（`neoforge-1.21.1` / `neoforge-26.1.2`）**复刻原版** `Gui#renderOverlayMessage`：
   `y = guiHeight - max(max(Gui.leftHeight, Gui.rightHeight) + (68 - 59), 68)` ⇒ 血条（含**黄心/吸收心**）、护甲、
   坐骑血、氧气等任一侧状态条堆高时**跟着上抬**，与物品名提示恒保 9 px 间距（NeoForge 把 `Gui.leftHeight` /
   `Gui.rightHeight` patch 成 `public`，可直读）；`forge-1.20.1` / `fabric-1.20.1` **固定** `guiHeight - 68`
   （原版 1.20.1 **没有**该机制 —— 其物品名与 actionbar 均为固定位置）⇒ 属**平台差异**，见
   `porting/CROSS-VERSION-DIFFS.md` **N17**。⚠️ 跨线把位置「统一」成任一写法都会错位。

## 语言文件同步规范（Lang Sync）— 必须遵守

- 语言文件位于 `src/main/resources/assets/astral_dice/lang/`:`zh_cn.json`(中文)、`en_us.json`(英文)与 `ja_jp.json`(日语,2026-09-22 起各线各一份);三者 key 必须一一对应(**以 `zh_cn.json` 为基线**)。
- **每次手动修改 `zh_cn.json` 必须同步修改 `en_us.json`**:同一 lang key 的中英文本保持对应(内容、换行结构、占位符 `%s`/`%%`、彩色代码 § 尽量一致)。
- **lang 值中的字面百分号必须写成 `%%`（2026-09-21 已实机崩溃，红线）**:单个 `%` 经 `I18n.get`/`String.format` 会抛异常 —— 在**帕秋莉手册文本**路径上显示 `Format error: ...`，在**本模组自己的 tooltip 组装路径**上（`ModTooltipHandler.translationString` 无条件 `String.format`，事件链上无人接异常）**直接崩客户端**。实测：1.21.1 把鼠标指向创造物品栏里的「教主立牌」即崩（`UnknownFormatConversionException: Conversion = '§'`，`tooltip.astral_dice.sign.teru_active` 的 `§e50%§7`，见 `run/neoforge-1.21.1/crash-reports/crash-2026-09-21_15.12.05-client.txt`）。⚠️ **裸 `%` 有两种抛错形态**：`%` 后跟 `§`/中文 → `UnknownFormatConversionException`；`%` 后跟「空格 + 字母」（英文文案 `50% of …`）会被解析成「带空格标志的 `%o`」→ `MissingFormatArgumentException`。两种都必须按 `%%` 修。`check_lang_sync.py` 对未转义的单 `%` **输出 `[FAIL]` 且退出码 1**（2026-09-21 由 WARN 升为 FAIL，因为它是必然的客户端崩溃源）；`translationString` 另有 `escapeStrayPercents` 兜底（把非法 `%` 就地转义），故第三方资源包改坏 lang 也只会显示字面 `%`，不再崩游戏。⚠️ **加固范围**：全仓「对 lang 值做 `String.format`」只有 `translationString` 一个站（各线各一份），2026-09-21 只加固了**发布线两处**（1.21.1 + 1.20.1）；**`neoforge-26.1.2` 的 `ModTooltipHandler.translationString`（约 `:240`）仍未加固** —— 该线今天不会崩（lang 内 0 个裸 `%`），但其新文案再写裸 `%` 仍会崩客户端 ⇒ **登记为待办**，按各线优先级待发布线内容完成后迁移（迁移 = 把发布线那段 `VALID_PERCENT` + `escapeStrayPercents` 原样搬过去，改动仅限该方法）。**该加固仍在待办（本轮未做）。**⚠️ 白名单 `%(?:%|\d+\$[sdbfxoeg]|[sdbfxoeg])` 是**刻意收窄**的集合（与闸门逐字一致，本仓只用 `%s`）：要引入 `%-5s`/`%02d`/`%.2f`/`%S`/`%n` 这类 Java 合法写法，**必须同时扩代码白名单与 `check_lang_sync.py` 的扫描口径**，否则会被闸门判为违规、或被代码转义成字面量。
- 新增/删除 lang key 时两侧必须同步新增/删除;禁止只改一侧。
- **各线的 lang 默认保持一致**(便于对照维护);允许的差异只有「某条描述依赖版本专有的原版内容」——已登记一处:(a) 复仇之戟 `tooltip.astral_dice.chip.revenge_halberd` 与 `guide.entry.revenge_halberd_chip.{1,2}`:1.20.1 缺 6 个 1.21 新增效果,见「筹码一览 → 无流派 → 复仇之戟」;新增差异必须同步登记到 AGENTS.md,禁止随手分叉。
- ⚠️ 上述差异**在日语侧同样存在**,翻译时不能各线共用一份:`temp/ja/gen_ja_lang.py` 的 `OVERRIDE` 已按线覆盖这些键。
- ⚠️ **对齐不变量:各线 × 三语共 805 键逐键一致、取值 diff = 0(2026-09-23 `/astralparty finishsigncooldown` +2)(2026-09-22 怪力侦探批 +1:`msg.astral_dice.sherry_bad_ground`)(2026-09-22 复核;原 805 —— 当日交付清理删掉了只服务于已删测试钩子的 3 条 `msg.astral_dice.target_select.skill.test_echo_{player,enemy,living}`)**。比对必须**逐键比取值**,不能只比键集 —— 26.1.2 的 lang 早期用「缺键就补」的方式同步,**已有键的取值从不回改**,于是单侧漂移会只增不减。当日已据此删除 26.1.2 单侧多出的 3 处**实现细节注释**(属「多余注释」,一律不进 tooltip / 手册):(a) `energy_recycler` 的「单 tick 位移过大视为传送,不累计」(`tooltip.astral_dice.chip.energy_recycler` 与 `guide.entry.energy_recycler_chip.1`);(b) `tooltip.astral_dice.sign.moses_passive` 的首行「装备时,主动技能冷却时间减为 120 秒」—— 该被动(「精密技巧」,`MosesSignItem.ACTIVE_COOLDOWN_SECONDS = 120`)**照旧生效**,只是不进 tooltip(tooltip 唯一基准 = 玩家原文)。配套删除了 `temp/ja/gen_ja_lang.py` 的 `neoforge-26.1.2` 覆盖块(**不要加回来**,否则重跑会把注释写回 ja);该脚本现只剩 `forge-1.20.1` 覆盖块。⚠️ **键序仍未对齐**(不影响运行,JSON 对象无序):26.1.2 把 `hud.astral_dice.target_select.*`(6 键)与 `msg.astral_dice.target_select.*`(38 键)两段放在文件后段,1.20.1 / 1.21.1 放在中段 ⇒ 逐行 `diff` 仍不干净;若要收口需**同时**重排线的 `en_us.json` 并重跑日语生成器(ja 的键序派生自各线 zh 的键序)。
- 修改后必须运行同步检查:`python tools/check_lang_sync.py -LangDir <子项目>/src/main/resources/assets/astral_dice/lang`(对被修改的子项目执行;key 不一致退出码非 0);CI(build.yml)在构建前也会自动对**三个子项目**(`neoforge-1.21.1` / `forge-1.20.1` / `neoforge-26.1.2`,各线各一步)执行该检查,key 不一致会导致 CI 失败。
- 🚨 **删除 lang 键之前，必须先查「谁在引用它」——尤其帕秋莉手册**（2026-10-01 实测缺陷）：本仓已有**两处**「删了 lang 键、手册页没跟着删」的事故 —— `guide.entry.special_effects.6`（随「效果待定」机制取消而删）与 `guide.entry.teru_sign.3`（随「手册无效注释全面清理」而删），两处都使**游戏内手册页直接显示原始键名**（`astral_dice.guide.entry.*`）。⚠️ **`tools/check_lang_sync.py` 查不出这类问题**（它只比三语之间的键集，不负责「手册引用 ⊆ lang」）。⇒ 删键前先 `grep -rn "<键名>" */src/main/resources/assets/astral_dice/patchouli_books/`，删完后跑 **`python tools/audit_patchouli_keys.py`**（各线手册引用 ⊆ 同线三语 lang；0 = 通过）。
- **默认自动本地提交、不推送 GitHub**:每次改动完成后由代理自动执行本地提交(见「子项目修改默认规则」),但**不执行 `git push`**。
- **早提交、勤提交(2026-11-07 用户裁决,强制)**:每完成一个可独立验证的改动单元(功能 / 修复 / 文档 / 规则 / 版本号)**立即本地提交**,不得把多轮改动堆在工作树里等批量提交;一个提交只做一个可描述、可回滚的变更,提交信息如实写明改动面与验证读数;完成后工作树应回到「只剩已知未跟踪残留」状态。仍然**不执行 `git push`**。

### 日语（ja_jp）本地化 — 2026-09-22 起各线各一份

- **文件**：各线 `lang/ja_jp.json`（各 **803 键**；2026-09-22 怪力侦探批后基线，原 802 → 更早 805），**以 `zh_cn.json` 为基线**（键集必须完全一致）。`key.categories.astral_dice`（1.20.1/1.21.1）与 `key.category.astral_dice.main`（26.1.2）是**预期平台差异键**，各线各留其一。
- **守门**：`tools/check_lang_sync.py` **已扩展**为「zh 基线 + `en_us` + 可选 `ja_jp`」——ja 的 key 集合与**未转义字面 `%`** 同口径判 `[FAIL]`（`%` 是崩溃红线，见上条），结构标记差异仅 `[WARN]`；ja 不存在时工具行为与旧版完全一致。**已做反例验证**（临时植入裸 `%` / 删一个键 ⇒ 均 `[FAIL]` + 退出码 1）。
- **生成方式**：`temp/ja/gen_ja_lang.py`（**逐行定点写，禁 `json.dump` 整写**；UTF-8 无 BOM / CRLF / 2 空格缩进 / 每 key 独占行 / 末尾换行）；翻译数据在 `temp/ja/t_*.py`。脚本自带三道校验：键集覆盖、换行数/`§`/`%` 与**各线自己的中文原文**守恒。
- **专有名词一律取官方日语名**（《星引擎派对》英文名 Astral Party，**日服 2025-05-20 开服**，日文名「アストラルパーティー」）：角色 / 世界术语 / 有官方名的筹码。术语表与来源见 `docs/i18n/`：`ja-terms.json`（机器可读）、`ja-glossary.md`（角色与世界术语）、`ja-items.md`（物品）。**权威源 = B站《吉星派对》wiki 的结构化 `日文名` 字段 + 日服玩家实测文章**（note.com）；⚠️ wiki.gg 的日文名有 3 处复制错误（Fen/Padman/Mimi 被写成同一个名），不可采信。
- **「立牌」= `スタンド`**（2026-09-22 用户裁决：沿用原有名词，**不用**「看板／支架」）；「看板娘」这一角色直接用其官方日语名 **ミミ**。立牌名统一 = `<角色官方日语名>のスタンド`（如 `jasmine_sign` → ジャスミンのスタンド、`mimi_sign` → ミミのスタンド、`blank_sign` → 空白のスタンド）。
- **原版效果名取 MC 官方 ja_jp**（`effect.minecraft.*`），不要按中文自译：`resistance`=`耐性`（不是「耐性上昇」）、`saturation`=`満腹度回復`（不是「飽和」）、`blindness`=`盲目`、`wind_charged`=`蓄風`、`weaving`=`巣張り`、`oozing`=`滲出`、`infested`=`虫食い`、`raid_omen`=`襲撃の予感`、`trial_omen`=`試練の予感`。**离线取证**：官方 ja_jp 已留档 `temp/ref/mclang/ja_jp_1211.json` 与 `ja_jp_1201.json`。
- **术语统一口径**（已按英文原文对齐，勿改）：骰神赐福=ダイス神の加護、筹码=チップ、卡牌=カード、出牌数=プレイ可能枚数、充能=チャージ、星光=スターライト、治愈=治癒、标记=マーキング、养精蓄锐=充填エネルギー(Recharged Energy)、剑气=剣気(Sword Qi)、弱点识破=弱点看破(Weakness Insight)、狐光=狐光、降神=降神、觉醒/真龙形态=覚醒/真龍形態、推理时间=推理の時間、人偶制作/完成=人形製作/人形完成、白泽赐福=白澤の加護、鼠鼠护盾=ネズミのシールド、模组名「星之骰戏」=アストラルダイス。
- ⚠️ **`gen_ja_lang.py` 的 `OVERRIDE` 只服务「版本专有的原版内容」差异**（现仅 `forge-1.20.1` 的复仇之戟 6 个 1.21 新增效果）。**26.1.2 曾多出的两处原文差异（`energy_recycler` 的「单 tick 位移过大视为传送，不累计」、`moses_passive` 的「装备时，主动技能冷却时间减为 120 秒」一行）已于 2026-09-22 作为「多余注释」从 26.1.2 的 zh / en / ja 三份文件删除，其 `neoforge-26.1.2` 覆盖块同时删除 —— 不要再往 `OVERRIDE` 里加回它们**，否则重跑会把已删注释写回 ja。重跑后三份 ja 应与重跑前**逐字节相同**（`md5` 判据），这是脚本改动的验收方式。
- ⚠️ **帕秋莉手册的框架 UI**（`Categories` 等按钮、搜索框）走 Patchouli **自身**的语言文件；上游未提供 ja ⇒ 那部分会回落英文。**条目内容 / 类目名 / 落地页 / 书名**走本模组 lang，均为日语（`data/astral_dice/patchouli_books/astral_guide/book.json` 的 `i18n: true`）。这不属本模组可修范围。
- **实机取证**：`scripts/test/cases/JA-VISUAL-1.21.1.json` — 临时把 `run/<子项目名>/options.txt` 的 `lang` 改为 `ja_jp`，① `/astralparty dump` 的命令反馈走 `msg.*`；② `/give @s patchouli:guide_book[patchouli:book="astral_dice:astral_guide"]` + 选中 + 右键打开，书页走 `astral_dice.guide.*`。断言含 `absent /Format error/`（手册遇到裸 `%` 会直接打出该串）与 `crash`。⚠️ 取证后**必须把 `options.txt` 的 `lang` 还原为 `zh_cn`**。

## 骰子槽位与配置规范（Dice Slots & Config）— 必须遵守

- **稀有度标准(2026-09-25 起 = 「自有 5 档 + 原版普通」,权威实现在前置库 `starengine_lib`)**:
  - **档位与颜色**(2026-09-25 二次修正:**稀有/史诗改用原版 RARE/EPIC 的配色**):
    白 = 普通 → 原版 `Rarity.COMMON`;**水蓝 `#55FFFF`** = 原版 RARE(`ChatFormatting.AQUA`)= 稀有 → `ASTRAL_DICE_RARE`;
    **粉紫 `#FF55FF`** = 原版 EPIC(`ChatFormatting.LIGHT_PURPLE`)= 史诗 → `ASTRAL_DICE_EPIC`;
    金 `#FFC24B` = 传奇 → `ASTRAL_DICE_LEGENDARY`;亮红 `#FF4D4D` = 巅峰 → `ASTRAL_DICE_PINNACLE`;
    **彩虹(流动)** = 奇特 → `ASTRAL_DICE_BIZARRE`(⚠️ 文字色 = 亮红,与巅峰同色 `#FF4D4D`;流动彩虹只在边框上)。
  - ⚠️ **边框策略(2026-10-01 三次修订:史诗从「随原版」改为「显式写入档位色」)**:
    **稀有 = 完全随原版**(消费方不干预边框 —— 原版边框与稀有度无关的紫蓝渐变保留,只染物品名,
    与原版稀有物品观感一致;用户以原版稀有物品「神秘蠕虫」截图定调:文字水蓝、边框紫蓝,两者本就不同色);
    **史诗 / 传奇 / 巅峰 = 自定义单色边框**(`Rarity#frameColor(long)` = `0xFF000000|rgb()`,与物品名同色)
    ⇒ 史诗 = 原版 EPIC 配色 `#FF55FF`;
    **奇特 = 两色流动渐变**(`rainbowBorderStart/End` 写进边框起/止色 ⇒ 原版竖直渐变随时间流动;实现面见下方「边框的实现面」条)。
    🚨 **史诗为什么必须「写色」而不是「不动」(2026-10-01 实测根因)**:整合包里**本模组没有写色的 tooltip 会沿用
    上一次的边框色**(被第三方缓存后回灌)。判据三条:① 与本模组无关的 `oritech:adamant_block` 边框实测为**纯色 `#FFC24B`**
    (= 本模组传奇档的档位色,且「整圈纯色」正是本类的绘制风格,原版是紫蓝渐变);② 全包 **491 个 jar 递归展开
    (含 JarJar 内嵌)**扫描色值 `0x00FFC24B`,命中的类**只有本模组内嵌的 `Rarity.class`**;③ 本模组史诗物品
    `ren_sign` 物品名已是正确的淡紫、边框却是金色。
    ⇒ **设计准则:凡是我们「不写色」的档位都会成为别人缓存的受害者;只要我们自己写色,该 tooltip 就一定用我们的值**
    (事件值直送原版绘制:`ClientHooks.onRenderTooltipColor` → 事件 → `renderTooltipBackground(..., event.getBorderStart(), event.getBorderEnd())`)。
    ⚠️ **稀有档目前仍不写色**(用户 2026-10-01 明确只要求改史诗),按同一机理它同样可能被残留污染 ——
    要一并改就删掉 `client/RarityTooltipFrame` 守卫里的 `tier == Rarity.RARE`(稀有档色 = `#55FFFF`)。
  - **奇特档当前挂载**(2026-09-25 用户裁决;⚠️ **2026-09-25 二次修正:上一批把「人偶师」误认成 `ren_sign`(实际 = 游戏大师)
    ⇒ `ren_sign` 被误改奇特、`hanna_sign` 漏改,本批纠正**):6 张**专属牌**(= `is_exclusive.json` 全表:`effect_card_living_page` /
    `effect_card_fate_guidance` / `fu_card` / `huo_card` / `attack_card_bite` / `attack_card_dragon_roar`)
    + **怪力侦探**(`sherry_sign`)+ **人偶师**(`hanna_sign`)共 **8 件**;游戏大师(`ren_sign`)**改回史诗**(其注释本就写「史诗」)。
    赏金池随品质同步:`hanna_sign` 移出各线 `astral_rews`(奇特不入池,守门 fail-loud)、`ren_sign` 按 **EPIC/1800** 加回
    (插在 `pandaman_sign` 之后,= ModItems 注册序)。
  - **调用面(唯一写法)**:`.rarity(AstralRarities.rare() / epic() / legendary() / pinnacle() / bizarre())`
    (`com.merlinkitsune.starenginelib.item.AstralRarities`);普通档仍写 `Rarity.COMMON`。
    ⚠️ **禁止**再写**原版那三档常量**（`Rarity` 的 `RARE` / `EPIC` / `UNCOMMON`）—— 那套「借用原版枚举」的旧映射已废弃。
  - **机制**:库 `item.Rarity` 是等级 / 常量名 / 序列化名 / **颜色码的唯一权威**(`textColor()` / `apply(Style)` / `styleModifier()`),
    其平台接线把这 5 档**扩展进原版 `net.minecraft.world.item.Rarity`** ⇒ **原版 tooltip 链路自己套色**
    (`ItemStack#getTooltipLines` → `Rarity#getStyleModifier()`),本模组**不写任何 tooltip 染色代码**;改色 = 改库里那一个常量。
    · NeoForge 两线(1.21.1 / 26.1.2):本 mod 的 `src/main/resources/META-INF/enumextensions.json`(**5 条 entry 指向库类字段**)
      + `neoforge.mods.toml` 的 `enumExtensions="META-INF/enumextensions.json"`;FML 的 `RuntimeEnumExtender` 在 `Rarity` 类加载时注入常量。
    · Forge 1.20.1:`Rarity implements IExtensibleEnum` ⇒ 库 `AstralRarities` 的**静态初始化**里 `Rarity.create(name, styleModifier)` 登记
      (方法体在类加载时被 `fmlloader` 的 `RuntimeEnumExtender` 换成真正的构造 + 追加 `$VALUES`)。
  - ⚠️ **FML 两条命名硬约束(作用对象不同,别混)**:① `enumextensions.json` 的 **`name` 键 = 注入进枚举的字段名**,
    **小写后必须以「声明该 json 的 mod」的 modId 开头**(当前 = `astral_dice` ⇒ 只能 `ASTRAL_DICE_*`);
    ② `parameters` 里那个 **name 参数 = 枚举的 `getSerializedName()`**,必须以 **`<modId>:`(冒号)** 开头
    (⇒ `astral_dice:rare` / `astral_dice:epic` / `astral_dice:legendary` / `astral_dice:pinnacle` / `astral_dice:bizarre`)——
    写错第 ② 条会在 `Rarity` 类加载时抛 `IllegalArgumentException: Name parameter must be prefixed by mod ID`,**游戏直接起不来**(实测)。
    三处互相约束:**库里的 `EnumProxy` 字段名** ↔ **json 的 `field`/`name`** ↔ **modId 前缀**,
    改名必须三处同改;`constructor` 描述符 = 原版 `Rarity(int,String,UnaryOperator<Style>)` 的**声明**参数
    (`enumextensions` 会自动前置 `(String,int)` 合成参数 ⇒ 写成 `(ILjava/lang/String;Ljava/util/function/UnaryOperator;)V`)。
  - **实测结论(2026-09-25,用例 `RARITY-SYNC-1.21.1` 实证)**:扩展档位**确实进了**原版 `Rarity.CODEC` 与 `BY_ID`
    (`ByIdMap.continuous`)——尽管这两者都是 `<clinit>` 里的**静态字段初始化器**,而 FML 把扩展常量的构造插在
    `$VALUES=$values()` **之前**(`RuntimeEnumExtender` 第 117-120 行,javac 分支)。⇒ ① 数据组件 `minecraft:rarity`
    能携带自有档位并**跨网络同步到客户端**(实测客户端读到 `enum=ASTRAL_DICE_LEGENDARY` / `ASTRAL_DICE_BIZARRE`);
    ② 客户端 `getRarity()` 是**真值** ⇒ 任何「按档位生效」的客户端表现(名字染色、边框彩虹)都可靠。
    ⚠️ **写法不同**:原版档位的序列化名**不带命名空间**(`rare` / `epic` …,写成 `minecraft:rare` 解析失败),
    自有档位**带**(`astral_dice:rare`)——命令/NBT 里写错会静默不生效(命令直接报解析错)。
  - **「传奇/巅峰/奇特」边框的实现面(2026-09-25 二次裁决 = 放弃 Mixin 自绘顺时针,改回 `RenderTooltipEvent.Color` 两色渐变)**:
    原版 tooltip **边框颜色与稀有度无关**,`RenderTooltipEvent.Color` 只给「顶/底」两色
    (`renderFrameGradient`:上横线=start/下横线=end/左右竖线=竖直渐变)。**放弃**「沿边框顺时针环绕」的诉求
    (那需要逐像素按周长相位取色、必走 Mixin,实测各线都有 lambda 包裹/签名陷阱),改回最初的**两色流动渐变**:
    · 1.21.1/1.20.1 = `client/RarityTooltipFrame`(`@EventBusSubscriber(Dist.CLIENT)` + `RenderTooltipEvent.Color`):
      非本模组档位(原版/其它模组物品)+ **本模组稀有档** = **return 不动**(随原版边框);
      **史诗 / 传奇 / 巅峰 = `frameColor(now)` 单色(起=止)**;奇特 = `rainbowBorderStart(now)` / `rainbowBorderEnd(now)` 两色
      ⇒ 原版画出的竖直渐变随时间流动。⚠️ **史诗必须走这条,别改回「不动」**(残留根因见上方「边框策略」条)。
      26.1.2 **无颜色事件**(边框是九宫格贴图;平台给的是 `ClientHooks#onRenderTooltipTexture` 的**贴图 ID**,不是颜色)
      ⇒ 不接,保持原版贴图(史诗/奇特在该线无自定义边框,已登记平台差异)。
    · 色环周期 = `Rarity.RAINBOW_CYCLE_MILLIS`(3000ms);`rainbowBorderEnd` 相位 = 起始 + 1/3 圈(120°)。
    · 🚨 **Iceberg(`[冰山]`,由「进度牌匾」/LegendaryTooltips 带入)会把「上一次的自定义边框色」缓存并回灌给下一个保持原版色的 tooltip**
      (2026-10-01 字节码实证,这是「边框残留」在**当前整合包**里的真正源头):`Tooltips.currentColors` 是 `public static`
      **可变**字段,其 `TooltipRenderUtilMixin`(在 `iceberg.mixins.json` 的 client 列表里,`required:true`)拦截
      `TooltipRenderUtil` 的逐线绘制原语:**传入色 ≠ 原版哨兵色** ⇒ `new TooltipColors(..., 传入色, ...)` 并 `putstatic currentColors`;
      **传入色 = 原版哨兵色**(`BACKGROUND_COLOR`/`BORDER_COLOR_TOP`/`BORDER_COLOR_BOTTOM`) ⇒ **改用缓存的 `horizontalLineColor` 绘制并 `cancel` 原版**。
      `currentColors` 的写入点只有「类静态初始化(= `DEFAULT_COLORS`,原版紫蓝)」与「line-handler」两处,**没有任何逐 tooltip 复位**
      ⇒ **凡是保持原版边框色的 tooltip(本模组稀有档、其它模组物品、原版物品)都会沿用上一次的自定义颜色**。
      实测症状就是用户截图里的 `oritech:adamant_block`(与本模组无关)拿到**纯色 `#FFC24B`** = 本模组传奇档色。
      ⚠️ **结论:只要我们自己写色,该 tooltip 就一定用我们的值;不写色的档位必然被残留污染** —— 这正是「史诗必须显式写色」的依据。
      ✅ **2026-10-01 已针对 Iceberg 单独开发缓解措施**(`client/IcebergTooltipCacheGuard`,各线各一份,并**按 Iceberg 两代实现自适应**)——
      在**每次 tooltip 渲染的最开头**把 `Tooltips.currentColors` 反射写回**它自己的** `DEFAULT_COLORS`(不是我们发明的颜色)。
      · 🚨 **必须按代判别**(独立复验实测的反例):**1.3.2 一代**(1.21.1 报障包)该字段**只在绘制期被写、无逐 tooltip 复位**,且
      `DEFAULT_COLORS` = 原版四色 ⇒ **每次都复位**(这才是本类存在的理由);**1.4.1.1 一代**(26.1.2 测试包)的
      `neoforge/mixin/GuiGraphicsMixin#preRenderTooltipForge`(注入点 = `GuiGraphicsExtractor#tooltip` 的**方法头**,早于我们的 `Pre` 事件)
      **自己就在每个 tooltip 开头写这个缓存**,且它的 `DEFAULT_COLORS` = **纯白**(`TextColor.fromRgb(-1)×4`)
      ⇒ **硬复位会把 LegendaryTooltips 经 `RenderTooltipEvents.ColorExt` 设好的颜色抹白 = 引入新缺陷**。
      判据 = 反射探测 `Tooltips` 上是否存在 1.4.1.1 引入的两个 `public static boolean` 标志
      `gradientBackground`/`gradientBorder`(1.3.2 上**没有**这两个字段):不存在 ⇒ 每次复位;存在且任一为 true ⇒ **跳过**;存在且皆 false ⇒ 等值 no-op。
      落点:neo-1.21.1 / forge-1.20.1 / neo-26.1.2 = `RenderTooltipEvent.Pre`(1.21.1 源码 `GuiGraphics:1495`,早于 `Color` `:1516` 与绘制 `:1517`;
      26.1.2 落 `GuiGraphicsExtractor#tooltip` `:1148`);fabric-1.20.1 **没有该事件的派发源** ⇒ 在
      `mixin/bridge/ClientTooltipBridgeMixin` 的 `renderTooltipInternal` `HEAD` 里**先复位、再派发 `Color`**(顺序不可颠倒)。
      ⚠️ **纪律**:① 复位点必须是「**同一次 tooltip 渲染之前**」,不能放帧末(缓存写在绘制过程中,帧末复位会让同一次绘制后半段读到已复位值);
      ② **只写 `currentColors` 一个字段**,`gradientBackground`/`gradientBorder` **只读不写**;③ 不硬依赖 Iceberg(字符串名探测、缺席走 debug);
      失败**永久停用**并打一条 warn,**绝不抛**(渲染线程抛异常 = 崩客户端);④ 逃生口 `-Dastral_dice.icebergTooltipGuard=false`。
      ⚠️ 该缓解**不改**本模组「稀有档仍随原版不干预」的既有裁决 —— 有了它,稀有档不再需要靠「自己写色」自保。
      ⚠️ **归因陈述必须带时间点**:报障当时(当日 13:0x)该包的 TO 是 `.jar.disabled`,但**当天 15:02 的日志里它又被加载了**(玩家可随时改回)
      ⇒ 别在文档里写死「TO 已停用」;本缓解对 TO 开/关都无害(TO 若接管,它自己画整个提示框,Iceberg 的绘制原语根本不执行,复位退化为 no-op)。
      完整取证见 `KNOWN-ISSUES.md` **KI-D2** 与技能 `mc-thirdparty-tooltip-frame` §4.3
    · 🚨 **另一类接管者:Tooltip Overhaul(自己画整个提示框)**(2026-09-25 实测,整合包 `狐の航空学 Voxy Edition`;
      ⚠️ **当前该包里的 TO 已是 `.jar.disabled`,故这条现在不生效,别再据它下结论** —— 先 `ls mods | grep <modid>` 确认启用状态,
      并用 `logs/latest.log` 的 `Reloading ResourceManager:` 长串 `mod/<modid>` 复核「本局到底加载了谁」):它**自己画**提示框
      ⇒ 我们写进事件的颜色被**完全忽略**,而且「自定义稀有度」会落进那家的**未知档位兜底色**。实测 Tooltip Overhaul 2.0.4:
      `ColorUtils#getColorsPerRarity` 用 `==` 比原版 `COMMON/UNCOMMON/RARE/EPIC`,其余一律 `Palette.CUSTOM_RARITY`
      (= 配置 `CUSTOM_RARITY_PALETTE_COLORS` 默认 `0xFFE8B84A, 0xFFB5832A, 0xFF6B4A12`,**金→褐**)⇒
      **症状 = 「物品名按档位变色,但边框一律金色」**(自有档位越多越明显)。
      · **对接方式(已内置)**:它按 `<任意命名空间>/tooltipoverhaul/custom_frames.json` 扫描资源包
        (`CustomFrameLoader#discoverSources` → `listResources("tooltipoverhaul", path.endsWith("custom_frames.json"))`),
        每条 frame 的 `rarities` 按 **`Rarity#name()`**(= `ASTRAL_DICE_*`)匹配(`CustomFrameData#matchesRarity`),
        `gradientType:"custom"` + 3 个 `gradientColors` 会**覆盖**兜底调色板(`getInnerOverlayColors` 先判 `gradientType == CUSTOM`),
        `priority` 高者胜(`findMatch` 先比 priority 再比 score)⇒ 本仓各线内置
        `assets/astral_dice/tooltipoverhaul/custom_frames.json`(**5 档全写**,priority 10;非 TO 环境惰性数据)。
        ⚠️ **每一档都必须写进去**(2026-09-25 四次裁决:上一批「删条目=退回原版」是错的 ——
        TO 的 `getColorsPerRarity` 用 `==` 比原版枚举,自有枚举**永远**掉金兜底;删条目 = 该档变金框)。
        **帧没命中 ⇒ `getInnerOverlayColors` 走 `getColorsPerRarity` ⇒ 非原版档位一律 `CUSTOM_RARITY`(金色)**
        ⇒ **「某档位显示金色」的唯一判据就是「那条 frame 没命中」**,候选只有四个:文件没扫到 / `rarities` 字符串
        与 `Rarity#name()` 不符 / 被更高 priority 或 matchScore 抢走 / 压根没写。
        · RARE = `#4D9BE8/#2B66B5/#123A6B`(蓝渐变,`borderType:"gradient"`)= **照抄 TO 画原版 RARE 的确切调色板**
          (从 TO jar 反汇编 `TooltipsConfig` 默认值取真值)⇒ TO 环境下与原版稀有档**同框**。
        · EPIC = **纯色 `#FF55FF`**(`borderType:"static"`,2026-10-01 三次修订)= 与本模组自绘路径的史诗档一致;
          **不再**沿用 TO 的 EPIC 渐变(`#B14BE0/#7A28A8/#431463`)—— 用户口径是「史诗 = 原版 EPIC 色」,
          两条路径(自绘 / TO 对接)必须同色。
        · 2.0.6 复核(2026-10-01):包名改为 `dev.xylonity.tooltipoverhaul.*`,但发现谓词(`p.getPath().endsWith("custom_frames.json")`)、
          `rarities` 匹配、`matchScore` 权重(4/3/2/1)、`priority` 语义、`gradientType` 解析(`toUpperCase()+valueOf`,小写合法)**均未变**
          ⇒ 本仓那份文件不需要为 2.0.6 改写;新增的是 7 个预设枚举(`COMMON…CHAOS/CUSTOM_RARITY`,可直接写 `"gradientType":"epic"`)。
      · ⚠️ 该模组**没有逐帧动画能力**(特效表 + 调色板全查过,无 rainbow)⇒ 奇特在它下面用**静态三段彩虹渐变**
        (`borderType:"gradient"`,取库 `hsvToRgb(h,0.85,1.0)` 的相位 0 / 1/3 / 2/3 = `#FF2626` / `#26FF26` / `#2626FF`);
        不装它时 = 真·两色流动渐变。传奇/巅峰 = 档位色(与文字同色,`#FFC24B` / `#FF4D4D`)。
      · ⚠️ **别把「颜色不对」直接归因于本模组** —— 先确认整合包是否装了边框类模组(另两条线的包用 **LegendaryTooltips**,
      · 🚨 **第四家:Modern UI(`现代化 UI`)**(2026-10-04 用户实报 + 实物 jar `ModernUI-NeoForge-1.21.1-3.12.0.2` 反汇编)——
        **它也不用 Mixin 改 `GuiGraphics`**:两个 mixin 配置里**没有任何 tooltip / `GuiGraphics` 注入**;它改为订阅
        `RenderTooltipEvent.Pre` 的两个处理器(`UIManagerForge#onRenderTooltipH` @`EventPriority.HIGH` 自己画、
        `#onRenderTooltipL` @`EventPriority.LOW` `setCanceled(true)`),两者都以 `if (!TooltipRenderer.sTooltip) return;` 开头
        ⇒ **现代提示框一开,`RenderTooltipEvent.Color` 永不派发**(本模组 `client/RarityTooltipFrame` 整体空转
        —— 这就是「彩色边框不生效」的根因)。
        · **框色链**:`TooltipRenderer.sStrokeColor`(4 槽) → `computeWorkingColor()` → `mWorkStrokeColor`
          → `updateBorderColor()` → `mActiveStrokeColor` → `chooseBorderColor()` 绘制。
        · ⚠️ **只写 `sStrokeColor` 不够**:`adaptiveColors=true`(默认)时 `computeWorkingColor` **不读**它的 RGB
          (只借 alpha),颜色改从**物品名逐字色**取(`applyRarityTo` = `Rarity#getStyleModifier()`)并过一步 HSV 压缩
          (`s = min(s,0.9)` / `v = clamp(v,0.2,0.85)`)⇒ 对我们的影响是**双杀**:① 档位色明度都是 1.0,
          **必被压暗**(传奇 `#FFC24B` → 约 (217,179,64)),与物品名 / 原生路径 `RarityTooltipFrame` **不同色**;
          ② 奇特档的名字只有**一个**基准色(`Rarity#styleModifier()` 只能给 `rgb()`),拿不到色环 ⇒ **做不出流动彩虹**。
          🚨 **别写成「单色物品名下槽 1/2 从未赋值」** —— 那是 2026-10-04 我方的**误读**(源自被截断的反汇编窗口),
          实物字节码里 `n == 1` 分支连调 3 次 `adjustColor` 填满槽 1/2/3、**四槽都有色**;
          错的是**取色精度**,不是**槽位缺失**。
        · **对接方式(已内置,1.21.1 / 1.20.1 两线各一份 `client/ModernUITooltipCompat`)**:写在 `EventPriority.HIGHEST`
          (早于它的 `HIGH`)、还在 `EventPriority.LOWEST` + **`receiveCanceled = true`**(晚于它的 `LOW`;
          ⚠️ **该标志不可省** —— Modern UI 正是在 `LOW` 把 Pre 事件取消,而事件总线对已取消事件会**跳过未声明它的处理器**
          (`SubscribeEventListener#invoke` / `ASMEventHandler#invoke` 都判 `receiveCanceled()`);
          而 `computeWorkingColor` 只在 `drawTooltip` 内同步跑一次)
          ⇒ `sStrokeColor` 只在**一次事件派发**期间是脏的;并按需临时把 `sAdaptiveColors` 置 false、随后写回 true。
          **只碰这三个公开静态成员**,私有字段一概不碰;彩虹档四槽各差 1/4 圈 ⇒ 得整圈流动彩虹。
        · 开关:配置项 `modernui_tooltip_frame_compat`(默认 true) + 系统属性 `-Dastral_dice.modernUITooltipCompat=false`;
          ⚠️ 与 TO/Iceberg 不同,它**没有任何资源包级扩展点**(`MuiModApi` 里没有 tooltip 相关 API)⇒ 只能走状态注入。
        · ✅ **范围:各线均已落地(2026-10-04 收口)** —— 1.21.1 / 1.20.1 / fabric 各线**有** `client/RarityTooltipFrame`(原生路径写 `RenderTooltipEvent.Color` 的 borderStart/End);**26.1.2** 的平台只提供 `RenderTooltipEvent.Texture`(贴图 id)、**没有颜色事件**(1.21.1 的 `Color` 已被取代),但 Modern UI 是**自绘**(实测有 26.1.2 构建,`UIManagerForge` 的接管链与 1.21.1 同构)⇒ 该线改走同一个 `client/ModernUITooltipCompat`(对接 Modern UI 自身的 `sStrokeColor`),是**该线唯一的档位边框染色途径**。⚠️ 判据教训:**「平台有无某事件」≠「第三方模组是否影响本模组」** —— 第三方自绘时不经过平台事件,必须看它自己的接管链(下载实物 jar + `javap`)。
  - ⚠️ **附魔不再升档**:原版「附魔升一档」的 switch 只覆盖原版 4 档,自有档走 `default` 原样返回(各线一致,可接受)。
  - ⚠️ **解析面耦合(改语法必改)**:`scripts/verify/ChipCommon（已删除）` 与 `scripts/verify/verify_bountiful_pools.py`
    **正则解析 `ModItems` 的 `.rarity(...)`** 推断档位(前者决定进阶配方模板,后者核对赏金池数据层 rarity)⇒ 调用语法一变必须同步
    「正则 + 大写档名归一 + 表键(`UNCOMMON`→`LEGENDARY`)」,否则闸门按 COMMON 计算 ⇒ **假红/假绿**。
  - **赏金数据层**:稀有 → `RARE`、史诗 → `EPIC`、传奇 → `LEGENDARY`、普通 → `COMMON`(一一对应);
    ⚠️ **巅峰档与奇特档都没有数据层对应值 ⇒ 一律不得写入任何赏金池**(守门脚本 `$EXCLUDED_TIERS = @('PINNACLE','BIZARRE')`
    会对 `$null` 期望当场报错,fail-loud)。
  - **骰子按升级链配色**:基础 = 普通(白)、黄金 = 稀有(浅蓝)、钻石 = 史诗(粉紫)、合金 = 传奇(金)、
    **下界之星 = 巅峰(亮红,T4 奇异品阶)**;⚠️ **合金(传奇)自 2026-09-25 起可参与赏金板**,下界之星(巅峰)**不参与**。
    (「奇特」已有 8 件挂载,见本节「奇特档当前挂载」;想实测任意物品仍可用数据组件:
    `/give @s <任意物品>[minecraft:rarity="astral_dice:bizarre"]`(1.21.1 / 26.1.2 可用;1.20.1 无组件系统,只能注册时设档)。
  - 新增物品的 `.rarity(...)` 按此标准选择,并与图标边框颜色一致(图标边框色即品质色);1.2.0 新增骰子按各自阶层定品质。
- **立牌品质由合成配方决定**(见「立牌品质(配方决定)」表;立牌本身的 `.rarity(...)` 与配方分级保持一致)。

- **立牌栏固定 1**(`stand.json size=1`),所有骰子一致,不随骰子/星级变化——`DiceTier` 无立牌加成字段,`DiceCurioItem` 不做立牌槽位动态调整。
- **骰子闸门（2026-10-01 用户裁定「骰子装备和卸除调整」）**：筹码与立牌的**一切功能**都以「已佩戴骰子」为前提 ——
  未佩戴时功能一律不生效，但**已经累计的数值保留**（不清零，仍在附件 / 物品数据上）。实现分两层，缺一会漏：
  ① **不经 `isEquipped` 的路径**在统一入口拦截：`BaseSignItem#curioTick`（覆盖 12 个覆写 `onCurioTick` 的立牌持续被动）、
  `BaseSignItem#performSkill`（全部立牌主动）、`TargetSelectionManager` 的 `action.apply`（选择器类主动）、
  `DiceCombatModifiers#hasCurio`（战斗数值修饰器总入口）、`PlayerTickEvents`（立牌 / 筹码的玩家级状态机）、
  5 个覆写 `curioTick` 的筹码；
  ② **其余**在各自的 `XxxItem#isEquipped(Player)` 首行统一加闸门（各线各 43 处）。
  闸门本体 = `CurioSlotUtil#hasDiceEquipped`（本次由 private 提升为 public）。
  **强制复位**只在 **登录 / 克隆（重生）** 两处触发（`DiceCurioItem#enforceNoDiceState` ⇒ 未佩戴骰子时把筹码栏收缩为 0 并把筹码退回物品栏），
  **不**挂在 `/reload` 的全量数据包同步分支上（重载不应改变玩家状态）。
  **换装强制收缩**：`DiceCurioItem#onEquip` 按**刚装上的那件骰子**算目标尺寸并走 `forceRemove=true` ⇒ 佩戴可用筹码栏更少的骰子时，超出的筹码当场退回物品栏；
  与此相对，登录 / 数据包同步 / 每 20 tick 对账仍走 `forceRemove=false` 的**防御式**路径（那些路径下 dice 槽可能瞬时为空、目标会算成 0）。
  ⚠️ 筹码栏尺寸**只走**「自有 `chip_slots` 绝对修饰符 + `update()`」：Curios 15.0.0 已把 `grow/shrink/getSizeShift` 从 `ICurioStacksHandler` 移除，
  绝对修饰符是 9.5.1 / 5.14.1 / 15.0.0 三版**唯一都成立**的写法（另注：1.20.1 的修饰符 key 是 `UUID`，1.21+ 是 `ResourceLocation` / `Identifier`）。
  ⚠️ 三版的「槽位激活」API 不一致（1.20.1 无 `setSlotActive`）⇒ **不要**用 `active` 做闸门。


- **立牌无独立升星**(骰子升星不受影响,仍走数据组件 `weapon_enhancement.starLevel`):立牌铁砧升星与 `SIGN_STAR_LEVEL` 数据组件已移除;护法立牌(misaki)爆发/名刀的星级加成一律取**玩家装备骰子的星级**(`WeaponEnhancement.starLevel`,经 `DiceCombatContext.misakiStar` 传递),未装备骰子或 0 星骰子则无星级加成。
- 筹码栏必须佩戴骰子才有(`chip.json size=0`;1.20.1 侧 base=0 来自 IMC 注册,不是数据包 JSON),数量由 `DiceTier.chipBonus` 按星级计算(基础=星级;金=1+星级;钻石=2+星级;合金=3+星级,即 0★~3★ 分别为 0/1/2/3、1/2/3/4、2/3/4/5、3/4/5/6),由 `DiceCurioItem` 动态调整。
  - **`onEquip(SlotContext, ItemStack prevStack, ItemStack stack)` 的第 2 参是 prevStack、第 3 参才是刚装上的骰子**(Curios 5.14.1 `ICurioItem.java:81-90` / 9.5.1 `:83-92` 的 javadoc,与 `ItemizedCurioCapability#onEquip` 的 `(slotContext, prevStack, this.getStack())` 转发同构)。**禁止**把第 2 参当「刚装备的那件」用:往空槽装备时它是 `ItemStack.EMPTY`,按它推导的逻辑会**静默变成空操作**(2026-09-18 筹码栏「偶发不增加」的根因即此 —— 目标恒 0,只能靠 `curioTick` 每 20 tick 兜底,表现为「装备后要等约 1 秒」)。要「当前佩戴的那件」就**回读栏位**(`getStacksHandler("dice").getStacks().getStackInSlot(0)`),不要信任事件入参。(`onUnequip` 相反:第 3 参才是被卸下的那件。)⚠️ **同款参数误用已于 2026-09-24 全仓清完(六处)**:`AtmChipItem` / `StarCoinHammerChipItem` / `BankCardChipItem` / `BankCardUnlimitedChipItem` 的 `if (!prevStack.isEmpty()) return;` 全部写在第 3 参上 ⇒ **恒 return、装备时星光从未发放**(用户实报「所有银行卡都无法提供星光点数」)；`CursedSwordChipItem` 把「千咒刻印」写到第 2 参 ⇒ 往空槽装备时写进了 `ItemStack.EMPTY` **全局单例**并立刻丢弃；`FenSignItem` 的「装备时重置计时起点」同样恒 no-op。🚨 **更隐蔽的一条:一次性发放不能用「空槽守卫」挡重放** —— Curios 只持久化 `stacks`、**不持久化 `previousStacks`**(`DynamicStackHandler.previousStacks` 是纯内存字段,`deserializeNBT` 不写它)⇒ **登录 / 重生 / 切维度**后首 tick 的 `prevStack` 恒为空栈而槽里有物品 ⇒ `!ItemStack.matches(stack, prevStack)` 成立 ⇒ Curios **重放 `onEquip`**;而重放时 `prevStack` 恰好就是空栈 ⇒ `prevStack.isEmpty()` 守卫**放行**。故「装备时一次性发放」必须走**玩家级持久化闸门**(`claimEquipGrant`,见附件 `starlight_equip_grant_flags`):装备时置位、卸下时释放 —— 装卸循环照旧每次装备发一次,但不吃登录重放。**五线统一（2026-11-11 源码复核）**：「装备时一次性发放」的筹码（含银行卡-余额少/多 = 4/7）**全部**都必须走闸门；只有**不改变星光总量**的纯读取/显示路径才不需要闸门。旧下限型 `grantStarlightFloorOnEquip` / `getBasePoints` 已从五线源码删除，禁止复活。
  - **槽位尺寸只能用「自有 id 的绝对槽位修饰符」改写**:`removeModifier(id)` → `addPermanentModifier(new AttributeModifier(id, target, ADD_VALUE/ADDITION))` → `update()`(归零时**保留 0 值修饰符**;值未变时早退,否则每 tick 都会触发一次 `SPacketSyncModifiers`)。**禁止**用 Curios 的 `grow/shrink` 差值驱动 —— 它只在 `curios:legacy`(1.20.1 = 固定 UUID `0b0eabbd-4220-4e9f-bafb-34100da2bd7e`)这个**相对累加器**上加减,而尺寸是存档里的缓存值,读到一次偏差就永久漂移且不会自愈;1.2.x 旧实现留下的 legacy 修饰符必须在迁移时清除,否则与自有修饰符**叠加翻倍**(自有 id:1.21.1/26.1.2 用 `astral_dice:chip_slots`,1.20.1 用 UUID `a5d1c9e2-6f34-4b7a-8c21-0e5d9b3f7a64`)。
  - **尺寸是缓存值,必须有主动对账入口**:登录(`PlayerLoggedInEvent`)、数据包同步(`OnDatapackSyncEvent`,用 `LOWEST` 保证晚于 Curios 自己的处理器)、复活克隆(`PlayerEvent.Clone`)各按当前骰子重算一次 ⇒ `/curios reset`、同步丢包、旧存档残值都能自愈。`getStacksHandler(id)` 落空时**必须记 WARN**(禁止 `flatMap(...).ifPresent(...)` 这种静默 no-op:该支「Curios 时序/槽位表问题」与「有 handler 但尺寸没长」的修复方向完全不同)。
  - **收缩必须保护占用中的槽位**:先把目标抬到「最靠后的非空槽位 + 1」再改写,否则「骰子槽瞬时为空 ⇒ 目标读成 0」会把筹码连同槽位一起交给背包。看板娘立牌的 +1 只在**佩戴骰子时**生效(未佩戴骰子不给筹码栏)。
- 卡牌栏槽位**只由骰子星级决定**(与品阶/阶层无关):`DiceCurioItem.CARD_SLOTS_BY_STAR = {4,6,8,12}`(0★4 / 1★6 / 2★8 / 3★12,攻防各半);`DiceTier` **没有** `cardSlots` 字段。详见「物品一览 → 骰子」的「卡牌栏星级规则」。
- **卡牌栏赐福锁定**:玩家处于骰神赐福期间,卡牌界面禁止插入/移除卡牌(`CardInventoryMenu.clicked`/`quickMoveStack` 双端拦截),界面**下方(选择区域以外)**显示红色提醒(`gui.astral_dice.card_inventory.locked`);关闭界面保存不受影响。修改卡牌栏逻辑时遵守。
- 骰神赐福持续时长现为**固定常量**:秒值 `GameplayConstants.DICE_BLESSING_DURATION_SECONDS = 60`,tick 派生值 `DICE_BLESSING_DURATION_TICKS` 在 `refresh()` 中按 ×20 计算;配置项 `dice_blessing_duration_seconds` **已删除**(历史上曾为配置项),引用一律经该常量,禁止硬编码。
- **公共配置版本号规则(用户裁决,必须遵守)**:`ModCommonConfig.CONFIG_VERSION` **只在增/删/改配置项时才 +1**;纯常量迁移、文案与文档改动一律不动版本号(2026-09-15「配置项精简」即按此规则保持 2)。版本号唯一用途是「旧配置自动备份」判据(`AstralDiceMod#backupOldConfigIfNeeded`:文件版本 < `CONFIG_VERSION` 时把旧文件复制为 `.bak`),**不**代表模组功能版本(功能版本看 `mod_version`)。代码层已核实:`config_version` 走 generic `define`,加载器 `correct()` 不会把它改写成新值,故文件里的旧版本号会长期保留,不能靠读它判断是否已升级。
- 新增骰子:在 `ModItems` 静态块注册 `DiceTier` 即可(item 参数必须传 `Supplier` 延迟解析,禁止静态初始化调用 `.get()`)。同时需在帕秋莉手册 `entries/dice/` 新增条目(见「帕秋莉手册同步规范」)。
- 新增筹码:在 `ModItems` 注册 + `ModCreativeTabs` + `datagen/ModItemModelProvider` + `datagen/ModRecipeProvider` + `curios/tags/item/chip.json` + **`astral_dice:chips` 汇总标签（`data/astral_dice/tags/item/chips.json`）** + lang(名称/tooltip) + `ModTooltipHandler.onItemTooltip` 对应分支(无需任何"筹码类型"判定链);**品质必须按图标边框颜色确定**(蓝=稀有 `ASTRAL_DICE_RARE`、紫=史诗 `ASTRAL_DICE_EPIC`、金=传奇 `ASTRAL_DICE_LEGENDARY`,见「物品图标约定」);属性类筹码(速度轮滑/摩托头盔/夹心饼干)覆写 `ICurioItem.getAttributeModifiers(SlotContext, ResourceLocation, ItemStack)`,修饰器 id 用 `BaseChipItem.attributeModifierId` 按物品派生(同属性不同筹码不得共用 id,否则后装覆盖先装);同时需在帕秋莉手册 `entries/chips_*` 对应流派目录新增条目(见「帕秋莉手册同步规范」)。

## 星币钱包规范（Star Coin Wallet）— 必须遵守（2026-09-21 用户裁决）

### 面额与分层

- **面额**：`1 星币 = 1`、`1 星币袋 = 9`（常量 `economy/StarCoinCurrency` 的
  `STAR_COIN_VALUE` / `STAR_COIN_BAG_VALUE`）。改面额必须同时核对
  `StarCoinHammerChipItem.COINS_PER_BAG`（星币锤拆袋）与 `ResourceConversion.STARLIGHT_PER_COIN`
  （星光 2:1 换星币）—— 三处口径必须一致。
- **余额账本在前置库**：`starengine_lib` 的 `economy` 包（`StarEngineEconomy` 对外 API +
  `EconomyStorage` 平台 seam + `StarCoinCommand` + `CommandPermissionGate`）；消费方只做「物品语义」
  （星币是物品、面额多少、物品栏怎么折算）。
- 库**不注册任何注册表条目** ⇒ 余额落**玩家持久化 NBT**（`starengine_lib.star_coin_wallet`，离线可读），
  由 `PlayerEvent.Clone` 显式复制 ⇒ **不受死亡掉落影响**。
- ⚠️ 改库必须 **bump 库版本 + `publishToMavenLocal`**，并同步**各线** `gradle.properties` 的
  `starengine_lib_version`（**唯一的版本量**；区间规则已于 2026-09-25 移除）—— 库版本不以 `-SNAPSHOT` 结尾
  ⇒ Gradle 不当它是 changing module，不 bump 就永远解析旧 jar，运行期 `NoClassDefFoundError`）；
  **还要同步消费方 `.github/workflows/build.yml` 里 checkout 前置库的 `ref:` 提交钉值**（库每次 bump 一行）。
  各线自 2026-09-22 起同钉 **`1.0.0`**；26.1.2 已于 2026-09-17 接入库，**不再有「未接入」线**
  （`StarEngineEconomy` 在各线均可用）。

### 交互口径（用户裁决，勿擅自改）

| 入口 | 行为 |
|---|---|
| 物品栏左上角**星币钱包按钮**（18×20） | 点击 = 把物品栏 36 格 + **副手**的全部星币/星币袋按面额折算存入。**「存入」只有这一个入口** |
| **星币**按钮（13×13） | 「兑换」= **取出**：左键取 1 枚、Shift + 左键取尽可能多 |
| **星币袋**按钮（13×13） | 同上，按袋取 |

- **取出**受**双重约束**：余额可换枚数 ∩ 物品栏剩余空间（空间口径与 `Inventory#add` 一致，= 主物品栏
  36 格，**副手不参与取出**）；取不出时**零改动**（不扣余额）并在 actionbar 说明原因。
- **生存 / 创造各一套**基座（相对 `guiLeft/guiTop` 的偏移）：

```
  控件        尺寸    生存 (x, y)   创造 (x, y)
  余额条      96x24   (0, -26)      (0, -76)     ← 钱包按钮位置再 (-2, -2)
  星币钱包    18x20   (2, -24)      (2, -74)
  星币        13x13   (77, 7)       (127, 5)
  星币袋      13x13   (77, 23)      (127, 21)
```

- **余额条**（96×24 深色圆角面板）显示当前余额：数字**右对齐**、右端固定「钱包按钮 x + 88」（= 条左端 + 90）、
  y = 钱包按钮 y + 7、纯白 `0xFFFFFF`、**不带阴影**。它由**钱包按钮自己在 `renderWidget` 里先画**再画按钮本体
  —— 顺序天然正确（条在按钮之下，图标不会被面板压住），且跟随同一个 y 偏移移动；
  条不做成独立 widget 是为了避免额外的鼠标拦截与「谁在上」的排序问题。
- **贴图来源与形状（2026-09-21 玩家换版）**：不复制第三方像素；**当前 7 张为玩家提供的原画**
  （余额条改成**金色描边**、钱包按钮改成金币叠图；此前那版由生成脚本自绘）。形状约定不变：
  钱包按钮为裸美术 18×20、余额条 96×24、星币/星币袋按钮 13×13 用**原版槽位风格边框**
  （浅灰描边 + 左上白高光 + `C6C6C6` 填充 + 右下暗边，圆角 2），中心放货币图标 ——
  ⚠️ 内区是 9×9，但图标**必须用 7×7 居中**（四周各留 1px 填充）。铺满 9×9 会让图标紧贴高光/暗边，
  看起来像「溢出了边框」（参考实现的硬币美术也正是 7×7）；
  三个按钮各带一张 `_highlighted` 悬停贴图（钱包 = 暖金描边光晕，取款按钮 = 描边/填充转蓝）
  ⇒ **不要**再用白色蒙版做悬停。
- ⚠️ 图标是像素画，缩小会糊：生成脚本一律「LANCZOS 下采样 → **量化回源图调色板** → alpha 二值化」，
  否则棋盘格状中间色会让它看起来发虚。**历史生成器**：`temp/wallet_gui_tex.py`（2026-09-21 玩家换版后
  不再由它产出这 7 张图，保留备查）。⚠️ **换版后必须两版逐字节同步**（`md5` 核对 7 张）。

- 创造模式**只在「物品栏」标签页**显示按钮（其它标签页隐藏且不可点）；位置**每帧渲染时重算**
  （创造栏切标签会移动 `guiLeft/guiTop`）—— 因此悬停高亮**不能**用 `isHovered()`（它在进入
  `renderWidget` 前就按旧坐标算好了）。
- 配置偏移叠加在上述基座之上。客户端不建独立界面：按钮注入 `InventoryScreen` /
  `CreativeModeInventoryScreen`，点击只发 C2S **意图包**（不带数量/金额），
  全部判定在服务端（`economy/StarCoinWalletActions`）—— 伪造包无法多拿星币。

### 钩子（「获得星币直接入钱包」）

- **发放路径**：唯一中央漏斗 `ResourceConversion.giveItem`（经商立牌 `ParunanSignItem` →
  `starlightToStarCoins` 同样经过它）⇒ 新增发放路径**只要走漏斗就自动生效**，不得各自加判断。
- **拾取路径**：`economy/StarCoinPickupHandler`（neo：`ItemEntityPickupEvent.Pre` +
  `setCanPickup(TriState.FALSE)`；forge：`EntityItemPickupEvent` + `setCanceled(true)`），
  顺序是**先入账、成功才**阻止拾取并 `discard()` 实体 —— 账本不可用时物品照常进物品栏，
  **绝不出现「实体被删但钱没到账」**。
- ⚠️ **物品栏消费口径不得改**：星币锤 `StarCoinHammerChipItem`、铁砧升级等只认物品栏/副手的
  **实物**星币与星币袋，钱包余额**不参与**这些消耗（用户裁决）。

### 配置（COMMON，7 项；`CONFIG_VERSION 3 → 4`）

`enable_star_coin_wallet`（默认 true）、`deposit_star_coin_on_obtain`（默认 true，**仅在钱包启用时生效**）、
`star_coin_wallet_offset_x/y`、`star_coin_convert_offset_x/y`、`star_coin_bag_convert_offset_x/y`。
钱包关闭时**不创建任何按钮**，界面与改动前完全一致。

### 余额同步（服务端 → 客户端，供余额条显示）

- 客户端**看不到**权威余额（在服务端玩家 NBT 里），所以余额条的数字必须由服务端推上来：
  `economy/StarCoinBalanceSync`（服务端）→ neo `StarCoinBalancePayload` / forge `ModNetwork.StarCoinBalanceMessage`
  （S2C，只带一个 `long`）→ `economy/StarCoinWalletState`（纯静态缓存，**刻意不含任何客户端类型 import**
  —— 专用服务端也会加载到它）。
- ⚠️ **不用「每个改动点各自推一次」**：改余额的路径有自身按钮、发币漏斗、拾取吸收、库的 `/starcoin`、
  以及第三方（FTB）直接调 API，挨个挂必然漏。改用**每 20 tick（1 秒）轮询 + 与「上次发给该玩家的值」
  不同才发包**（`Map<UUID, Long>`）；钱包功能关闭时不发任何包。
- 登录 / 重生时客户端缓存不可信 ⇒ `forceResend`（清掉 last-sent 记录）无条件重发一次。
  ⚠️ forge 的 `PlayerTickEvent` 每 tick 派发两次，靠上面的「值相同即早退」天然幂等。
- 该数字**只用于显示**：一次点击存/取多少仍全部由服务端判定，篡改客户端缓存拿不到额外星币。

### 未实现（按用户「未提及的功能一律不实现」）

`/starcoin pay`、钱包物品、战利品表注入、跨币种换算；**已预留**「星币掉落」的位置。
（余额显示**已实现**：见上面的余额条与 S2C 同步小节。）

### 不兼容模组黑名单（Magic Coins / SG-Economy）— 必须遵守

- 黑名单与检查在**消费方** `init/ModCompatibilityCheck`（各线行为与文案逐字一致；平台差异只有 import
  与抛出的异常形态）：`magic_coins`、`sg_economy` 命中任意一个 ⇒ 抛**平台加载异常** ——
  neo 为 `new ModLoadingException(ModLoadingIssue.error(文案))`，
  forge 为 `new ModLoadingException(selfInfo, ModLoadingStage.COMMON_SETUP, 文案, null)`。
- ⚠️ **前提条件：仅当「星币钱包」启用时才拒绝**（2026-09-22 用户裁决）。判定读
  `economy/StarCoinCurrency#isWalletEnabled()`（内部读 `ModCommonConfig.ENABLE_STAR_COIN_WALLET`；
  读不到配置时退回默认值 `true` = 启用，与改这一版之前的拒绝行为一致）。`false` ⇒ **完全放行** ——
  钱包一关，本模组就不再维护玩家级货币账本，「同一枚星币被两套系统记账」的前提随之消失。
  提示文案里同时给出两条出路（关钱包 / 移模组）。
  ⚠️ 两项**同条件**：SG-Economy 是 Magic Coins 的前置（总是一起安装），只放行 `magic_coins`
  而硬拒 `sg_economy` 等于两条路都走不通。
- ⚠️ **调用点必须在 `FMLCommonSetupEvent` 内，不能在 mod 构造阶段**（这是本检查唯一允许的位置）：
  配置是在**构造阶段之后**才加载的（neo `CommonModLoader.begin`：构造 → 注册表初始化 → **Config loading**；
  forge 状态机：CONSTRUCT → CONFIG_LOAD → COMMON_SETUP），构造阶段读 `ConfigValue#get()` 会抛
  「配置尚未加载」—— 这也是「越早越好、放在一切注册之前」这条旧口径必须作废的原因。
  挂到 common setup 后**提示上屏的链路完全不变**（已读 FML 源码逐条核实）：neo
  `ModLoader.addLoadingIssuesFromException` 对 `ModLoadingException` **原样采用 `getIssues()`**；
  forge `ModContainer.buildTransitionHandler` → `ModList.completableFutureFromExceptionList`
  （把它挂到汇聚异常的 suppressed 上）→ `ModLoader.waitForTransition` 挑出全部 `ModLoadingException`
  组成 `LoadingFailedException`。
  ⚠️ **不要**改挂 `ModConfigEvent`：那是 CONFIG_LOAD 阶段，forge 侧该阶段走 `handleInlineTransition`、
  **没有 try/catch** ⇒ 异常会冒出去退化成上游的「There was a crash during startup」，本模组文案就没了。
- **提示怎么上屏**（这条决定了**不能**用 `IllegalStateException`）：Forge 的 `LoadingErrorScreen` 逐条渲染
  `ModLoadingException#formatToString()`（= 对构造时传的 i18n 串 `parseMessage` 后显示），
  NeoForge 用 `Component.translatable(issue.translationKey(), args)`；两边那个 key 在语言文件里
  **不存在** ⇒ 按原版行为**原样显示 key 本身** ⇒ 我们传的文案直接出现在错误界面。
  ⚠️ 因此**不要**把这段文案写进 lang（会被翻译覆盖），文案里也**不要出现 `%` 或 `{}`**（会被当格式化占位符）。
- **为什么两版都走 Java 检查、不写进 mods.toml**：NeoForge 的 `[[dependencies]]` 支持
  `type="incompatible"`，但 **Forge 1.20.1 不支持**（其依赖解析只认 `mandatory` 布尔，见
  `ModInfo$ModVersion` 的 `Missing required field mandatory in dependency`），且声明式的提示文案由 FML
  生成、不受本模组控制 ⇒ 统一走本类，两版行为与提示逐字一致。
- ⚠️ 新增不兼容项只改 `BLACKLIST` 一处（`Entry(modId, 玩家可读名称, onlyWhenWalletEnabled)`）；
  **不要**把检查挪出 `FMLCommonSetupEvent` 的监听器体（挪前读不到配置，挪后被 FML 的异常汇聚路径漏掉）。
  检查放在 `event.enqueueWork(...)` **之前**（同步执行，不与其它 mod 的延迟任务交错）。
- 新增/修改不兼容项时，同步两版 CHANGELOG 的星币钱包条目与该表。

## Bountiful 赏金联动规范(可选前置)— 必须遵守

- 联动为纯数据驱动(无 Java 依赖),文件位于 `src/main/resources/data/bountiful/`:
  - `bounty_pools/bountiful/astral_objs.json`:需求材料池(**非「不进池档」骰子 + 货币**:星币/袋装星币/星盘/黄金星盘);
  - `bounty_pools/bountiful/astral_rews.json`:可兑换奖励池(**astral_objs ∪ 全部卡牌 ∪ 非「不进池档」筹码 ∪ 非「不进池档」立牌 —— 专属牌除外**);
  - `bounty_pools/bountiful/astral_currency.json`:填充货币池(**`currency: true`**;星币/袋装星币/星盘/黄金星盘,供「奖励价值不足时补齐差额」—— 见「奖励机制」段);
  - `bounty_decrees/bountiful/astral.json`:悬赏令(objectives=`astral_objs`, rewards=`astral_rews`)。
- **入池判定(闭集规则)**——`scripts/verify/verify_bountiful_pools.py` 是唯一守门(0 = 一致):
  - `objs` = 非「不进池档」骰子 + 货币 4 项(`star_coin`/`star_coin_bag`/`star_plate`/`golden_star_plate`);
  - `rews` = `objs` + 全部卡牌(**卡牌同样受 `$EXCLUDED_TIERS` 档位约束，且专属牌一律除外** —— 「卡牌不受档位限制」是 2026-09-26 前的旧口径)+ 非「不进池档」筹码 + 非「不进池档」立牌;
  - ⚠️ **「不进池档」= 巅峰(`ASTRAL_DICE_PINNACLE`) + 奇特(`ASTRAL_DICE_BIZARRE`)** —— 这两档的**骰子/筹码/立牌**一律不进任何池
    (**二者都没有数据层 rarity 对应值** ⇒ 入池即让 `$want` 取到 `$null`、fail-loud)。
    ⚠️ **传奇档(`ASTRAL_DICE_LEGENDARY`)自 2026-09-25 用户裁决「加入传奇物品，排除巅峰和奇特」起已进池**
    (此前与巅峰/奇特一并排除;**数据层 rarity = `LEGENDARY`**);货币与卡牌不受档位限制(`golden_star_plate` 为传奇但属货币,仍在池中)。
    判据集中在守门脚本的 `$EXCLUDED_TIERS = @('PINNACLE','BIZARRE')`,勿在别处另写档位比较;
  - **专属效果牌一律不进任何池(2026-09-26 用户裁决,必须遵守)**:原话「"符卡-福"与"符卡-祸"均为专属效果牌。**严禁通过除风水师立牌以外的途径获得**,遵守全局专属效果牌规则,**因此禁止进入赏金池**」。判据为**双权威且必须同时一致**:数据层 `data/<ns>/tags/{item|items}/`**`is_exclusive.json`** + 代码层 `item/card/RandomCardHandler`(`EXCLUSIVE_CARDS` / `registerExclusiveCard`)与 `item/card/ExclusiveCardUtil#isExclusive`;当前 **6** 项 = `effect_card_living_page` / `effect_card_fate_guidance` / `fu_card` / `huo_card` / `attack_card_bite` / `attack_card_dragon_roar`(后两项见下条)。**理由**:赏金板是一种**获取途径**,专属牌只允许由对应立牌发放(随机卡牌池早已由 `RandomCardHandler` 强制排除,赏金池同属该规则的适用面)。守门脚本已把期望集合改为「卡牌 **− 专属效果牌**」,池内残留任一专属 id 即报**致命偏差**。✅ **既有违规已按用户裁决一并清出(2026-09-26 同一轮)**:`effect_card_living_page` 与 `effect_card_fate_guidance` 原先**早已**在 `astral_rews` 内(本批之前的既存状态),用户选定「**一并清出**」⇒ 已全部删除,**闸门不再保留任何例外白名单**(`$LEGACY_POOL_EXCEPTIONS` 已清空)。⚠️ **2026-09-25 复核发现 26.1.2 的 `astral_rews.json` 仍残留这 2 项**(该线此前未同步 ⇒ 属**各线不一致**),已一并清出。⚠️ 该删除属**玩家可见的平衡性变更**(赏金板少两个奖励)⇒ 必须写入两份 CHANGELOG 的「内容与平衡性调整 / Content & Balance」小节。⚠️ 运行守门脚本**必须显式传 `-Root <dev 工作树绝对路径>`**:其 `-Root` 默认 `'.'`,在非目标工作树的 cwd 下运行会去校验**另一棵树**并输出 `结果: ALL OK` 的**假绿**(2026-09-26 实测踩坑)。
  - **专属战斗牌同口径 + 一处既有架构缺口(2026-09-27 蛟龙批补齐,必须遵守)**:两张专属战斗牌 `attack_card_bite` / `attack_card_dragon_roar` 现为专属列表的 **5、6 项**(共 **6 项** = 上表 4 项 + 这两张),同样**无配方、不进随机池、不进赏金池**、只由蛟龙立牌发放。⚠️ **重要缺口**:专属守门在**效果牌**侧本来有三处(`BaseEffectCardItem` 的选择器开局 / 客户端预检 / `tryUseCard` 首行),但 **`CardItem`(战斗牌)此前完全没有 owner 检查** —— `CardItem` 没有 `use()` 覆写、`CardInventoryMenu` 的攻/防槽 `mayPlace` 只判类型与费用 ⇒ **专属战斗牌必须自行在装备入口加守门**:两个 `mayPlace` 各加 `if (ExclusiveCardUtil.isExclusive(stack) && !ExclusiveCardUtil.canUse(player, stack)) return false;`(本批已加)。新增专属战斗牌时的完整清单:① `ModItems` 注册(`stacksTo(64)` + `rarity` + `CARD_USES` 默认值;1.20.1 不写 `.component`)、② `CardRegistry` 的 `CardType` **与 `defaultUses` switch 分支**(⚠️ 漏了会静默回退 10 次耐久)+ 定值牌的 `minRoll`/`maxRoll`(`maxRoll` 参与「闪避失败攻击点数最大值」结算,不是纯显示)、③ `RandomCardHandler.registerExclusiveCard`(**不要**加进 `attackCards()`)、④ `ExclusiveCardUtil.isExclusive` 硬编码列表、⑤ `data/<ns>/tags/{item|items}/is_exclusive.json`、⑥ 装备入口 owner 守门、⑦ 贴图/lang/手册/创造栏/模型 provider。
  - 材料(4 种材料 + `blank_chip`/`blank_sign`)不进池。
- **稀有度双层映射**:本 mod 品质(白=普通/蓝=稀有/紫=史诗/金=传奇)在 Bountiful 数据层写 `"rarity"`:`COMMON`/`RARE`/`EPIC`/**`LEGENDARY`(金=传奇,金色,权重最低 6,声望门槛最高 30)**——注意与 MC 物品层不同,金品在赏金数据中必须是 `LEGENDARY` 而非 `UNCOMMON`;数据层**省略 `rarity` 字段 = `COMMON`**。
- **价值 `unitWorth` 约定**(新增条目须落在同类同品质既有价值带内,数值可微调但不得越带):
  - 骰子按阶层:基础(T0)800/700、T1(黄金档:`golden_dice`/`glass_dice`/`netherrack_dice`)3000/2800、T2(钻石档:`diamond_dice`/`emerald_dice`/`obsidian_dice`/`weird_dice`/`amethyst_dice`)8000/7500(前者 `astral_objs`,后者 `astral_rews`);**T3(传奇档:`netherite_dice`/`crimson_dice`/`ender_dice`)24000/12000**(2026-09-25 传奇进池时定的新带,= T2 的 3 倍);T4(巅峰:`nether_star_dice`)不入池;
  - 货币:星币 250/220、袋装星币 = 9×星币、星盘 4000/3800、黄金星盘 16000/9500;
  - 卡牌:中 300、稀有 1500~1800、史诗 4000~6000、传奇 9000~10000;筹码:稀有 1200~1500、史诗 3500~4500;立牌:稀有 1200~1600、史诗 3500~4500;**传奇筹码/立牌 10000**。
  - ⚠️ **2026-09-28 卡牌品阶重排后的 `unitWorth` 待裁决项**:本轮把 9 张卡下调档位(攻击/防御-中·特大 + 狂暴/以毒攻毒/你有我有 → 蓝;王之力 金→紫),但**未同步调整 `unitWorth`** —— 那是独立的赏金经济数值,用户本轮只要求改档位 ⇒ 按本条「同品质价值带」这 9 条**已越带**:
    `attack_card_medium` / `defense_card_medium` = 300(蓝带应 1500~1800);`attack_card_epic` / `defense_card_epic` / `effect_card_you_have_i_have` = 4600、`effect_card_fight_poison_with_poison` = 5000、`effect_card_berserk` = 5400(蓝带应 1500~1800);`effect_card_king_power` = 9500(紫带应 4000~6000)。
    `verify_bountiful_pools.py` **不校验「档位 ↔ `unitWorth`」**(只校验池集合、数据层 rarity 映射与价值平衡式)⇒ 各线仍 **ALL OK**,故这是**约定层面的偏差、不是守门失败**。待裁决:① 保持现值(赏金收益不变);② 按新档位重映射 `unitWorth`(会改变赏金收益)。
  - ⚠️ 2026-09-25 重排(用户裁决「每档价值带不重叠、材料品质与兑换物品质对应」):卡牌/筹码/立牌价值带按「每档不重叠、与骰子品质对齐」整体重排——原卡牌稀有 600~1800/史诗 1500~4500/传奇 2000~6500、筹码史诗 2400~3400、立牌史诗 1600~3500 与骰子带严重重叠,导致「材料品质↔兑换物品质」脱钩(传奇材料骰子 24000 可能换到传奇卡牌 2000,倒挂 12 倍)。
- **价值平衡式**(必须保持,Bountiful 加载时校验,违反会告警 `top value rewards cannot be matched`):
  `astral_objs` 最高价值条目(1 条,`amount.max × unitWorth`) ≥ `astral_rews` 最高价值(2 条之和) × 0.9。当前:传奇骰子(objs)24000 ≥ (传奇骰子 12000 + 传奇骰子 12000) × 0.9 = 21600 ✓(重排后卡牌最高 10000、筹码/立牌 10000 均未超过传奇骰子 12000)。
- **奖励机制(填充货币池)**(2026-09-25 用户裁决「建货币填充池」):Bountiful 生成赏金时,若「奖励价值 < 材料价值」,会用 `bounty.fillerCurrencyPool` 指向的 **currency 池**自动补齐差额(`BountyCreator.genFillerEntries`)。本仓提供 `astral_currency.json`(`currency: true`,星币 250/袋装星币 2250/星盘 4000/黄金星盘 16000)。⚠️ **该配置是整合包级(`config/bountiful/bountiful.json` 的 `bounty.fillerCurrencyPool`),mod 数据包管不到**——不设它(默认 `null`)则高价值材料(如传奇骰子 24000)无法靠「奖励+货币」凑齐价值 ⇒ 刷不出匹配赏金。整合包侧须设 `"fillerCurrencyPool": "astral_currency"`(游商/整合包维护者负责)。守门脚本第 5 步已把 `astral_currency.json` 纳入「双版本逐字节一致」检查。
- **条目顺序** = `ModItems` 注册序(按类别分组:骰子 → 货币 → 卡牌 → 立牌 → 筹码);新增条目插在同类别既有条目之间,不重排既有条目。
- **文件格式**:UTF-8、**CRLF**、Tab 缩进、末尾换行(与 lang 的 LF 规则不同);改动后双版本四份文件必须逐字节一致(md5 相同)。
- 新增物品(骰子/星币/星盘/卡牌/筹码/立牌)时,除常规注册外,需同步维护 `astral_objs`/`astral_rews` 对应条目(若属于可兑换类)。
- 🚨 **改动任何物品的档位(稀有度)时,必须同步该物品在池文件里的 `"rarity"` 字段**(RARE/EPIC/LEGENDARY;缺省字段 = COMMON):守门第 4 条会逐条比对「数据层 rarity ↔ 物品品质映射」,不一致即 fail-loud。档位改动是**跨 6 处**的改动面 = `ModItems` 的 `.rarity(...)` × 3 线 + `astral_rews.json` 的 `rarity` 字段 × 3 线(各线池文件必须仍逐字节一致)。
- 整合包自定义方式见 `docs/bountiful-integration.md`(config pack 增补/替换/排除、概率/声望调整、故障排查)。

## 战利品箱初次赠礼与战利品注入 — 必须遵守（2026-09-27 用户裁决）

**用户原话**：「玩家进入一个新世界（刚创建自身存档之后），开的第一个战利品箱子中必定包含一个空白骰子（如果装了较多模组导致物品太多，确保骰子必定出现，需要强行顶掉一个随机物品）。同时略微提高空白筹码的战利品获取概率。」
**裁决口径**：① 「空白骰子」= **`astral_dice:dice`（基础骰子）**（本模组无同名物品，只有 `blank_sign` 空白立牌 / `blank_chip` 空白筹码）；② 「第一个」= **每个玩家各一次（按玩家 × 按存档）**；③ 空白筹码 = **其余箱子 3% + 埋藏宝藏仍 100% 必出**。

### 首次开箱赠礼（`event/FirstLootChestHandler`，各线各一份）

- ⚠️ **必须容器侧直写，不得做成战利品池（GLM / `add_table`）**：原版 `LootTable#fill` 在「结果列表长度 > 容器空位数」时，`shuffleAndSplitItems` 末尾的 `Util.shuffle` 已把顺序打乱，随后 `for` 循环遇到无空槽即 `LOGGER.warn("Tried to over-fill a container"); return;` —— 是**整叠丢弃**而非丢弃数量 ⇒ 装了很多模组、箱子被塞爆时，塞进去的骰子会被随机抽签抽掉，「必定出现」不成立。现做法 = 玩家真正打开箱子时先按原版口径补货，再**直接 `setItem` 覆盖一个槽位**：优先**随机空槽**；整箱装满则**随机顶掉一个槽位**（= 用户要求的「强行顶掉一个随机物品」）。骰子不参与任何抽签。
- ⚠️ **必须显式 `unpackLootTable(player)` 再写入**：`RandomizableContainerBlockEntity#getItem/setItem/removeItem/removeItemNoUpdate/isEmpty` **都会先调 `unpackLootTable(null)`**（1.21.1 L50/59/68/77/86；26.1.2 L49/55/61/67/73）⇒ 若放任我方写入触发无玩家口径补货，会缺 `LootContextParams.THIS_ENTITY` 且不触发 `GENERATE_LOOT` 进度准则，与原版（`createMenu` 里带玩家补货）不一致。
- ⚠️ **必须挂 `PlayerEvent.Clone` 搬运标记**：标记存在 `Entity#getPersistentData()`（落盘于玩家 `.dat` 的 `NeoForgeData` / 1.20.1 `ForgeData` 段；根键 = `astral_dice`、字段 `first_loot_chest_done`），**不随实体克隆复制** ⇒ 不搬过去等于「死一次 → 再开箱」能刷第二次。不注册任何注册表条目。
- **触发面**：方块容器 = `PlayerInteractEvent.RightClickBlock` + 战利品表判据；实体容器（运输矿车）= `PlayerInteractEvent.EntityInteract` + `ContainerEntity`。**仅当战利品表 id 落在 `chests/` 前缀下才生效**（玩家自放箱子没有表 ⇒ 天然排除），排除 `chests/jungle_temple_dispenser`（发射器不是箱子）；箱子被方块压住 / 猫坐在箱子上（`ChestBlock#isChestBlockedAt`）跳过且**不抢先消费标记**。
- **大箱子两半**：表可能挂在另一半上 ⇒ `partnerChestWithLoot` 用 `ChestBlock.TYPE != SINGLE` + 水平邻居扫描补齐（原版 `MENU_PROVIDER_COMBINER` 对两半都补货）；相邻独立箱子必为 `SINGLE`，不会误判成一对。

### 各线 API 差异（逐条核过 sources jar，**勿互抄**）

| 事项 | 1.21.1 | 1.20.1 | 26.1.2 |
|---|---|---|---|
| 方块容器接口 | `net.minecraft.world.RandomizableContainer` | **无该接口**（1.21 才引入）⇒ 用具体类 `RandomizableContainerBlockEntity` | `RandomizableContainer` |
| 方块容器取表 | `getLootTable()` | **无 getter**（仅 `protected ResourceLocation lootTable`）⇒ 反读 NBT | `getLootTable()` |
| 实体容器取表 | `ContainerEntity#getLootTable()` → `ResourceKey<LootTable>` | 同左但返回 **`ResourceLocation`** | **改名** `getContainerLootTable()` |
| 资源键取值 | `ResourceKey#location()` | `ResourceLocation#getPath()` | `ResourceKey#identifier()` |
| NBT 取值 | `getCompound` / `getBoolean` | 同 1.21.1 | **改名** `getCompoundOrEmpty` / `getBooleanOr` |

- 1.20.1 反读原理：`RandomizableContainerBlockEntity#trySaveLootTable`（L55）把 `lootTable` 用 `toString()` 写进 `"LootTable"`，子类 `ChestBlockEntity#saveAdditional`（L78-84）在 `lootTable != null` 时**只**写该键、不写物品列表（Barrel / ShulkerBox / Dispenser / Hopper 同构）⇒ 「存在非空 `"LootTable"` 字符串键」⇔ `lootTable != null`；只读字段、不碰 `getItem`，故不会顺带触发 `unpackLootTable(null)`。
- ⚠️ **`CompoundTag#getCompound` 缺键时返回「新实例」且不挂回父标签**（26.1.2 为 `getCompoundOrEmpty`）⇒ 改完**必须 `put` 回父标签**。

### 战利品概率注入（`event/LootInjectionHandler`）

- 运行期注入（`LootTableLoadEvent`），**只处理 `name.getPath().startsWith("chests/")`**；**防重复判据 = `table.getPool("<池名>") != null`**（重复注入会让同一池叠加）。
- 🚨 **前缀判据之后必须再排除本模组命名空间**（2026-09-27「方案 A」修复一例**双通道重复注入**）：上面那条判据只看**路径前缀**，而自有表 `astral_dice:chests/star_plate` / `astral_dice:chests/golden_star_plate` 的 path 正好就是 `chests/...` ⇒ 它们会被一并注入这一整套四池。偏偏数据包 GLM `star_plate_all_chests`（1.21.1/26.1.2 用 `neoforge:add_table`、1.20.1 用 `astral_dice:add_table`）是**无条件（100%）**把 `astral_dice:chests/star_plate` 这张表挂到一长串原版箱表上（`forge:loot_table_id` 的 `any_of` 清单，含 `simple_dungeon` / `end_city_treasure` / `buried_treasure` 等）⇒ 开一个箱子要滚「主表 + 附加表」**两张**表，同一池被**二次判定**：合成概率 `1−(1−p)²` ⇒ **星币 5% → 9.75%、空白筹码 3% → 5.91%、玻璃骰子 2% → 3.96%；星盘为特例（自有表自身另有 5% 星盘权重）⇒ 修复前 6.89%、修复后 5.95%（= 主表 1% + 星盘表 5%；末地城修复后 9.75% = 5% + 5%）**。修法 = 在路径判据**之后**补一行早退 `if (name.getNamespace().equals(com.merlinkitsune.astral_dice.AstralDiceMod.MODID)) return;`（各线同源写法；1.20.1 编译后是 SRG 名 `m_135827_`）。**自有表由 GLM 自行引用，本 handler 不得再注入**；新增任何自有 `chests/*` 表时同样自动被这条早退保护。回归判据 = 用例 `LOOT-POOL-<版本>` 的 `AP_SELF_LOOT` / `AP_SELFG_LOOT`（断言 `pools=none`，即「自有表上没有任何 astral 池」）。
- 现有池：星币 5%（末地城 9%，1~2 个）、**空白筹码（埋藏宝藏 100% 必出；其余箱子 3% —— 2026-09-27 起）**、星盘 1%（末地城 5%）、**玻璃骰子 2%（末地城 5% —— 2026-09-27 起；此前战利品箱不出任何骰子）**。
- 🆕 **生物击杀掉落（`onLivingDrops`，与上面的箱表池是两条独立通道；两者对同一只怪各自判定、互不影响）**：
  - **星币**（`rollKillStarCoin`，2026-09-30 用户指定）：**仅当击杀者为玩家**时判定
    （`DamageSource#getEntity()` ⇒ 箭矢 / 投掷物等间接击杀同样计入）；僵尸 / 僵尸猪灵 **1%**、
    末影人 / 猪灵 **3%**、猪灵蛮兵 **20%**，每次 1 枚。⚠️ `PiglinBrute` **不是** `Piglin` 的子类
    （两者同继承 `AbstractPiglin`）⇒ 必须先判蛮兵，否则 20% 会被 3% 吞掉；「僵尸」按 `Zombie` 类族
    （含尸壳 / 溺尸 / 僵尸村民，僵尸猪灵亦继承自 `Zombie`，概率一致故归并）。
  - **星盘**（`starPlateDropCount`，2026-09-30 用户指定扩展为分档）：凋灵 **5 个**、监守者 **3-5 个**、
    远古守卫者 **1-3 个**、恶魂 **1 个**（四者均 100%）；凋灵骷髅 / 守卫者 **5%** 掉 1 个；
    其余 `Monster` **0.3%** 掉 1 个。
    ⚠️ **判定顺序即优先级、所有档位互斥**（同一只怪不会被判两次）：① `ElderGuardian` **继承** `Guardian`
    ⇒ 远古守卫者必须先判（否则 100% 被 5% 档吞掉）；② 恶魂 / 凋灵骷髅 / 守卫者 / 远古守卫者 / 监守者
    **都是** `Monster` 子类 ⇒ 必须排在 0.3% 兜底档**之前**（否则双档命中，概率 1−(1−p)²）。
    ⚠️ 凋灵（`WitherBoss`）与凋灵骷髅（`WitherSkeleton`）是两个互不相干的类。
    ⚠️ **26.1.2 包差异**：`WitherSkeleton` 在 `monster.**skeleton**`、`Zombie` 在 `monster.**zombie**`
    （1.21.1 / 1.20.1 均在 `monster`）。
- ⚠️ **调整任何战利品概率一律改这里**，不要在数据包 GLM 里另开一套；按现行 **P0/P1 两级模型**落地（P0 三线同批 + P1 fabric 两线待移植；⛔ 2026-10-12 起原「各线同步」口径已作废，见「## 版本优先级与跨线移植纪律」）+ 重跑构建 + **开 jar 核符号与常量**。

### 取证红线

- ⚠️ **1.20.1 产物被 SRG 重映射**（原版成员 → `m_XXXXX_`；NeoForge 两线不重映射）⇒ 开 jar 核符号时，1.20.1 **必须先用 `forge-1.20.1/build/moddev/artifacts/intermediateToNamed.srg` 把 `m_XXXXX_` 反混回可读名**再断言，否则会把 `unpackLootTable` / `isChestBlockedAt` / `setChanged` / `randomChance` 等**全部误判为「缺失」**（2026-09-27 实测踩坑）。
- 断言只落在**最终产物**上：解 jar 内 class → `javap -p -c -constants` → 断言 + **jar 时间戳晚于源码**。

## 骰战闪避与防御规范（Dodge & Defense）— 必须遵守

骰战结算位于 `combat/DiceCombatEvents.onLivingDamagePre`,适用条件 = **近战攻击(主手武器)** + **目标属于骰战适用目标 `isBlessingTarget`**,且**不以「是否装备骰子」为门槛**(2026-09-26 用户裁决:骰战对玩家常驻)—— 装备骰子时另需**攻击者骰神赐福生效**;未装备骰子时跳过赐福要求,但**双方骰点一律按 0 计算**(一方没有骰点,另一方也不得掷):

- **玩家侧闪避判定已停用**(`PLAYER_DODGE_ENABLED = false`):未佩戴骰子的玩家不再进行闪避对骰,直接进入常规防御结算。
  闪避代码**保留供未来使用**——对骰与闪避失败结算仍在 `targetDiceResult.isEmpty()` 分支内,改回 `true` 即可恢复。
  - **闪避失败伤害 = 基础伤害值 + 攻击方骰点 + 卡牌加成**;基础伤害值 = 属性攻击 + 立牌/筹码/效果攻击修饰器;
    攻击方骰点/卡牌加成均取本次实际掷出的值(非最大值);全力攻击倍率在最终伤害处适用。
- **怪物(含无护甲)**:不闪避,始终防御。⚠️ **防御骰只在攻击方装备了骰子时掷 1d6**(2026-09-26 用户裁决:一方没有骰点,另一方也不得掷);枪匠「破绽」期间目标的防御骰同样恒为 0。最终伤害 = 攻击力 - 防御力。怪物与玩家防御公式**同步但系数不同**:防御 = **初始值(敌对 0 / 中立 0 / 被动 0 / 友好 0) + 护甲×0.40 + 1.0×韧性**(向下取整) + 防御骰 + 防御卡/修饰器(1 防御力 = 2 护甲值)。
- 其余目标(玩家)维持防御结算:防御 = **4 + 护甲×0.30 + 0.85×韧性** + 防御骰(仅在**攻击方也装备了骰子**时掷) + 防御卡/修饰器。两式均取自前置库 `CombatFormula`,本模组**不再内联任何系数**;**两侧均无 20 上限**,护甲一律取属性终值。
- **防御力折算规范(必须遵守)**:效果牌/立牌/筹码提供的防御力一律折算为**真实护甲**(1 防御力 = 2 护甲值),经 `DiceCombatModifiers.setDefenseArmorBonus` 挂到玩家 ARMOR 属性(瞬态修饰器,数值变化才增删)——骰战经护甲项(护甲×0.30)自动计入,原版伤害管线(骰战伤害无穿透标志)同样按真实护甲减伤;**骰战防御修饰器仅保留战斗防御牌**(只有防御牌数值是区间变动,由 `CardRegistry` 掷骰)。负防御受护甲属性下限 0 约束自然失效。⚠️ **折算系数 2.0 是旧公式「2 + 护甲÷2」的遗留**(现行护甲系数 0.30 ⇒ 2 护甲只兑现 0.6 防御力,即 `defensePoints` **实际只落地 60%**);是否改为 `1 ÷ 0.30 ≈ 3.333` **待用户裁决**,本版未改。

## 物品图标约定（Item Texture Convention）— 必须遵守

- **取图规则**:新物品的图标一律从仓库根目录 `images/` **按同名文件搜索**获取（通常为中文名，例如 `images/维生素药丸.png`、`images/肾上腺素-一般.png`），复制到 `src/main/resources/assets/astral_dice/textures/item/<注册名>.png`。
- 若 `images/` 中**不存在**该物品的同名文件，或存在**疑似但文件名不重名**的文件（命名相似、仅前后缀差异等），**直接向用户询问**确认图标文件，不得擅自使用其他图标充当正式图标、不得自行猜测改名。
- **品质由图标边框颜色决定（必须遵守）**:创建/新增**筹码**（以及遵循同一标准的其他物品）时，**必须查看图标（`images/` 原图或落地纹理）的边框颜色**来确定品质，不得凭感觉或沿用模板：**蓝框 = 稀有 `ASTRAL_DICE_RARE`**、**紫框 = 史诗 `ASTRAL_DICE_EPIC`**、**金框 = 传奇 `ASTRAL_DICE_LEGENDARY`**（2026-09-25 起为自有档，见 `ModItems` 顶部稀有度标准注释）。图标边框与代码 rarity 必须一致；若发现不一致，以图标为准修正代码，并同步 AGENTS.md 筹码表「品质」列。

## 帕秋莉手册同步规范（Patchouli Handbook Sync）— 必须遵守

本 mod 的物品图鉴《恋的规则书》（`astral_dice:astral_guide`，英文 Ren's Rulebook）由 **Patchouli** 数据驱动生成，位于 `src/main/resources/data/astral_dice/patchouli_books/astral_guide/`。**新增任何物品（材料/骰子/卡牌/立牌/筹码）后，必须同步在手册中新增对应条目**，否则图鉴缺失该物品。

### 首次加入赠送
- 《恋的规则书》首次加入赠送由 common 配置 `give_guide_book_on_first_join`（默认 `true`，GameplayConstants 常量 `GIVE_GUIDE_BOOK_ON_FIRST_JOIN`）控制；仅在玩家第一次加入世界且未领过时发放（每个玩家每世界一次，附件 `guide_book_given`，`PlayerLifecycleHandler.giveGuideBookOnFirstJoin`）。配置文件版本号保持 `1` 不变。

### 手册结构
- `book.json` 位于 `data/<modid>/patchouli_books/<书id>/book.json`(注册用);**目录/条目内容必须放在 `assets/<modid>/patchouli_books/<书id>/en_us/` 下**(Patchouli 客户端资源监听器按 `en_us` 加载,放错位置或缺少语言层级会导致章节全部不显示,且日志无报错)。
- 类别映射(新增物品按物品类别放入对应目录):
  - 材料 → `entries/materials/`;骰子 → `entries/dice/`;
  - 攻击牌 → `entries/cards_attack/`;防御牌 → `entries/cards_defense/`;效果牌 → `entries/cards_effect/`;
  - 筹码按流派 → `entries/chips_starlight/`(星光)、`entries/chips_healing/`(治愈)、`entries/chips_mark/`(标记)、`entries/chips_charge/`(充能,类别文件 `categories/chips_charge.json`,sortnum 44)、`entries/chips_other/`(泛用/无流派,sortnum 45);
  - 立牌 → `entries/signs/`。
- 类别文件(`categories/*.json`)仅在新增**类别**时修改;`book.json` 一般不动(已含必要字段 `use_resource_pack: true`——**缺少该字段 Patchouli 会判定书籍无效**)。

### 条目 JSON 模板(必填字段)
```json
{
  "name": "item.astral_dice.<注册id>",
  "category": "astral_dice:<类别目录名>",
  "icon": "astral_dice:<注册id>",
  "pages": [
    {
      "type": "patchouli:spotlight",
      "item": "astral_dice:<注册id>",
      "text": "astral_dice.guide.entry.<注册id>"
    }
  ],
  "sortnum": 0
}
```
- 有配方的物品追加 `patchouli:crafting` 页(`"recipe": "astral_dice:<配方id>"`);配方 id 必须与实际存在的配方文件一致,注意**配方 id 可能与物品 id 不同**(现有例外:星币→`star_coin_from_bag`、空白筹码→`blank_chip_duplicate`、大/史诗卡牌→`*_from_medium`/`*_from_large` 升级配方、黄金星盘→`golden_star_plate_from_plates`/`golden_star_plate_from_nether_star` 两条);无配方物品(如 `star_plate`、`attack_card_full_power`、`effect_card_fate_guidance`、`effect_card_living_page`)不写 crafting 页。
- `sortnum` 与同类物品的创造栏顺序一致。

### 语言文件
- 条目正文在 `zh_cn.json`/`en_us.json` 新增键 `astral_dice.guide.entry.<注册id>`(两侧同步,遵守「语言文件同步规范」);描述物品用途/机制,中英对应。
- **手册文本换行必须用 Patchouli 宏 `$(br)`**,不要用 `\n`/真实换行(Patchouli 1.21.1 不识别 `\n` 换行)。
- 条目正文 key 采用**分页编号** `astral_dice.guide.entry.<id>.1/.2/...`(每页 ≤ ~200 中文字符),条目 JSON 的 `pages` 逐页引用;有配方的条目,合成页独立成页放在最后。
- **介绍章节「流派」必须覆盖当前全部流派**:`entries/getting_started/playstyles.json` + `astral_dice.guide.entry.playstyles.*` 需为**星光/治愈/标记/充能四流派各一页**(充能页写明:玩家级层数资源、上限 20、由移动/传送/击杀/骰神赐福积累、**拥有充能时立牌主动冷却至多 160 秒、效果牌冷却至多 20 秒(基础值封顶)**、可换算为攻击力与移动速度或由电流核心消耗以立即结束立牌主动冷却),再加「泛用筹码(无流派)」与「队友组合技」各一页(共 7 页);**流派数量或机制变化时必须同步重写该章节 + 两份 CHANGELOG**,禁止残留「三类资源」等旧版表述(该章节曾长期停留在三流派旧版,被用户发现并要求重写)。
- **介绍章节另有「战斗系统改动」条目(2026-10-15 新增)**:`entries/getting_started/battle_system_changes.json`(`sortnum` 5) + `astral_dice.guide.entry.battle_system_changes.{name,1..6}`,面向玩家汇总 2.0.0 开发线的战斗改动(骰战伤害链 / 攻击速度不再影响骰战 / 额外加伤通道 / 四大体系 / 闪避与反击口径 / 伤害跳字配色);**战斗口径再变更时必须同步更新该条目**(它是「本轮改了什么」的唯一手册入口,避免散落在各物品条目里而无人维护)。
- **手册文本禁用 § 染色**(影响阅读);立牌条目可在第一页顶部用 `$(italic)点评$(reset)$(br2)` 放置一句斜体评语,其余内容保持精炼准确。
- 新增类别时才需要 `astral_dice.guide.category.*` 与 `*.desc` 键。

### 校验
- 新增物品后对照 `entries/` 目录逐一核对:每个注册物品都有条目、条目内 icon/text 键无拼写错误、crafting 页引用的配方文件存在。
- **已知待补(2026-10-15 审计结论,登记现状、本批未修)**:`entries/blocks/` 现只有 `card_shop.json`,而 `block/ModBlocks` 已注册 **3** 个方块 ⇒ **`chip_shop`(筹码商店)与 `event_drawer`(抽奖盒)缺条目**;物品侧仅 **`event_ticket`(奇怪的问号,事件牌)** 缺条目(其余 **142** 个 `item.*` 均有手册条目);村民职业 `卡牌交易员` / `筹码商人`(`entity.minecraft.villager.astral_dice.*`)亦无条目。补条目时按本节的目录映射与分页键办理,并三语同步(2026-10-15 审计脚本口径:按 `item.astral_dice.*` 逐个反查 `astral_dice.guide.entry.<id>` 与 `entries/**/<id>.json`)。 ⚠️ **2026-10-15 同日更新**:上述 5 条(筹码商店 / 抽奖盒 / 两村民职业 / 奇怪的问号)条目已在**两条 P0 线**落地(`.126`;26.1.2 / fabric 待移植),本节「缺条目」结论**已过时**;抽奖盒的合成配方落地后,该条目已同步补 `patchouli:crafting` 页(见 CHANGELOG 未发布小节)。
- 手册文件是纯数据包 JSON(不参与 datagen),直接写 `src/main/resources/data/...` 即可,无需重新运行 runData。

## 神秘遗物(+) 联动适配（Enigmatic Legacy Link）— 必读（2026-09-30 成文）

- 🚨 **物品 id：两版 path 完全相同，只有命名空间不同**（2026-09-30 逐项核对两版 jar 的 lang 物品表）：

  | path | 1.21.1 / 26.1.2 | 1.20.1（2.30.1） |
  |---|---|---|
  | `cursed_ring` 七咒之戒 | ✓ | ✓ |
  | `the_acknowledgment` 启示之证 | ✓ | ✓ |
  | `the_twist` 倒转之启 | ✓ | ✓ |
  | `the_bless` 恩惠之典 | ✓ | **✗ 该版无此物品** |
  | `cursed_scroll` 千咒卷轴 | ✓ | ✓ |
  | `soul_crystal` 灵魂水晶 | ✓ | ✓ |
  | `dimness_charm` 黯淡之证 | ✓ | ✗ |

  ⇒ `ENIGMATIC_*` 常量**必须按线取值**。⚠️ **曾整条链静默失效**：1.20.1 侧照抄了 `enigmaticlegacyplus:`，
  `hasEnigmaticCurse()` 恒 false ⇒ 骰点七咒减益 −40%、启示之证 −20%、倒转之启免疫、第一诅咒修正、
  `MosesEnigmaticLink` 两条诅咒修正**全部不生效**，tooltip 备注区门控同样恒 false（2026-09-30 修复）。
  ⚠️ `the_bless` 属 `enigmaticlegacyplus` 自身，**不是** `enigmaticaddons`（本仓两整合包都没有后者这个 id）。
- ⚠️ **「青之诅咒」附魔（旧显示名「千咒刻印」；注册名仍是 `astral_dice:curse_marker`，改名只动显示名）的计数口径两版等价、实现方式不同**：1.21.1 移植版按
  `EnchantmentTags.CURSE`（⇒ 必须落 `data/minecraft/tags/enchantment/curse.json`，本仓已有）；
  1.20.1 按 `Enchantment#isCurse()`（⇒ 附魔类必须覆写 `isCurse()` 返回 true，本仓已有）。**两者都不能漏**。

- **两条线的第三方是两个不同模组**：`neoforge-1.21.1` / `neoforge-26.1.2` 用 **神秘遗物+**
  （modId `enigmaticlegacyplus`，1.21 移植版）；`forge-1.20.1` 用 **神秘遗物**
  （modId `enigmaticlegacy`，原版 2.30.1）。**物品 id 与内部实现都不同** ⇒ 任何联动都要分线取值，
  且备注区文案也随之分线（`moses_enigmatic` 首行：「神秘遗物+联动：」↔「神秘遗物联动：」）。
- ⚠️ **护甲诅咒的修饰器 id 两版不同**（已反编译取证）：移植版用 `IItemHelper.getLocation(item)`
  = **物品注册 id**（`enigmaticlegacyplus:cursed_ring`）；原版用**固定 UUID**
  （ARMOR `457d0ac3-69e4-482f-b636-22e0802da6bd`、ARMOR_TOUGHNESS
  `95e70d83-3d50-4241-a835-996e1ef039bb`，name 为 `enigmaticlegacy:armor_modifier` /`…armor_toughness_modifier`）。
- ⚠️ **摘护甲诅咒必须在「服务器 tick 末尾」**：第三方 `CursedRing#curioTick` **每 tick 重挂**瞬时修饰器，
  早于它的移除会被加回。范本 = `item/sign/MosesEnigmaticLink#onServerTick`。
- ⚠️ **第三方 `SoulCrystal` 的调用形态两版不同**（移植版 `static`、原版**实例方法**）⇒
  **一律反射 + 失败即永久关闭**，禁止硬引用第三方类（未装该模组时 `NoClassDefFoundError`）；⚠️ **但反射目标必须逐条来自实物**（见《第三方联动取源与反射纪律》§2）。
- 🚨 **「死亡不掉落灵魂水晶」纯本模组侧只能「死后补偿」**：第三方在 `LivingDropsEvent`(**LOWEST**)
  里调 `SoulCrystal#createCrystalFrom(player)`（内部只做 `lostCrystals + 1`）并生成
  `PermanentItemEntity`；最后优先级**无法**被更晚的监听覆盖 ⇒ 正解 = 死亡瞬间快照 `lostCrystals`，
  ① **每 tick**（含死亡当 tick）回收死亡点新生成的灵魂水晶 ② 玩家重生后还原计数并 `updatePlayerSoulMap`。
  ⚠️ 只还原计数不回收掉落物 ⇒ 玩家捡回后**双倍收益**。
- 🚨 **载体实体 `PermanentItemEntity` 是 `extends Entity`，不是原版 `ItemEntity`**（2026-10-03 修的缺陷，必须遵守）：
  旧实现用 `level.getEntitiesOfClass(ItemEntity.class, box)` 找水晶 ⇒ **永远匹配不到** ⇒ 回收是**静默的
  no-op**，水晶永久残留；又因为计数已被本类还原，`SoulCrystal#retrieveSoulFromCrystal` 在
  `lostCrystals <= 0` 时返回 **false** ⇒ **连水晶主人也捡不起来**（实测症状：「死亡点留一个无法拾取的
  灵魂水晶」，而最大生命值确实已恢复）。⇒ **必须按第三方实体类检索**，类名是**分线常量**（已用实物 jar 的
  `javap` 取证）：1.21.1 / 26.1.2 = `auviotre.enigmatic.legacy.contents.entity.misc.PermanentItemEntity`；
  1.20.1 = `com.aizistral.enigmaticlegacy.entities.PermanentItemEntity`。
  ⚠️ **该反射解析与 `SoulCrystal` 的那套相互独立**（`holderClass()` vs `initSoulApi()`）：载体类解析失败
  只停用「回收」，**不影响计数还原** —— 避免第三方改包名时把整条修正一起拖死。
  判定**四连**（缺一不动）：① 实体是该载体类 ② 主人 UUID == **本次死亡**的玩家（防误删他人水晶）
  ③ 持有物 == 灵魂水晶 ④ 实体 `age <= FRESH_SOUL_CRYSTAL_MAX_AGE`(40t)（防误删该玩家**早先**留在附近的
  合法水晶 —— 那是可以从死亡点捡回灵魂的正经物品）。
  ⚠️ `discard()` 会走到它的 `remove(DISCARDED)` 覆写 ⇒ **自动** `SoulArchive.removeItem(this)`；
  若绕过 `discard()` 自行移除，灵魂罗盘会指向一个不存在的水晶。
  ⚠️ 第三方在「飞升护符 + 存储水晶」分支里掉的是**存储水晶**（不同物品），**不得**一起删 —— 那是它的
  保底功能；本类只按「持有物 == 灵魂水晶」过滤，天然不会命中。
  ⚠️ **回收必须从死亡当 tick 开始、每 tick 做**，不能只在重生后做：水晶在死亡当 tick 的
  `LivingDropsEvent`(LOWEST) 里生成，而 `onServerTick` 跑在 `ServerTickEvent.Post`（当 tick 末尾）⇒
  同一拍就能看到；只在重生后回收会留窗口，且玩家掉线/服务端重启时 `PENDING`（内存 Map）丢失 ⇒ 水晶
  **永久残留**。
- 门控一律 `ModList.get().isLoaded("<本线 modId>")`（**1.20.1 的 ModList 在 `net.minecraftforge.fml`**，
  另两线在 `net.neoforged.fml`）；tooltip 备注区渲染走 `ModTooltipHandler#addSignNoteLines`
  （紫色 `§d`、无标题、独立空行段，范本 = `misaki_enigmatic`）。

## Mixin 注入规范（Mixin Injection）— 必须遵守（2026-09-30 成文）

- 🚨 **`require` 是「最少匹配数」，不是「容忍失败的次数」**：`@Inject` / `@Redirect` / `@ModifyVariable`
  的 `require = N` 表示**该方法内至少要有 N 个匹配的注入点**，不足即抛 `InjectionError`（fatal）。
  只写 `require = 1`（或留空、走 `injectors.defaultRequire`）就已获得「上游签名一变就报错」的 fail-loud 效果，
  **不要**为了「允许失败 1 次」而写 2。实测教训：`forge-1.20.1` 的
  `mixin/client/EffectRenderingInventoryScreenMixin` 两处 `@Redirect(method = "renderEffects")`
  写了 `require = 2`，而该方法内 `MobEffectUtil.formatDuration` 与 `List.of` **各只有 1 处**
  ⇒ 首次加载该类（打开物品栏）即崩，且**同时让 1.20.1 的 datagen 整体失败**（见下条）。

- ⚠️ **1.20.1 的 datagen 会加载客户端类、并应用 `client` 组 Mixin**：该线的 JEI / Embeddium / Oculus /
  KubeJS 等是由 `build.gradle` 的 `modImplementation` 引入（**不是**放进 `run/forge-1.20.1/mods`），
  故 `runData` 时它们也在 classpath 上；加上 datagen 带 `--all` 会生成 assets（物品模型），
  客户端类被真实加载 ⇒ **`astral_dice.mixins.json` 的 `client` 数组里的 Mixin 会在 datagen 阶段被应用**。
  ⇒ 任何 client Mixin 的注入错误都会**先炸 datagen**；这是好事（比进游戏才炸便宜得多），
  故「各线 build SUCCESSFUL」**不等于** Mixin 正确 —— 至少要让 1.20.1 跑过一次 datagen。

- ⚠️ **datagen 的 JVM 可能不退出**（1.20.1 尤其明显）：成功判据是日志出现
  `[minecraft/HashCache]: ... written: N`（数据已落盘），**不要**等 `BUILD SUCCESSFUL`。
  确认落盘后手工结束进程时，只杀命令行含 `fml.modFolders`（datagen JVM）与 `gradle-wrapper.jar`（wrapper）的
  java 进程 —— **玩家的 Minecraft 是 `net.minecraft.client.main.Main`（常伴随 `net.caffeinemc.sodium`），绝不能杀**。

## 编译产物上传规则（Build Deploy Rule）— 必须遵守

各子项目 `build.gradle` 已内置分发任务，`gradlew build` **构建后自动触发**，无需手动指定任务。部署目标按子项目区分：

> **整合包推送的分支口径（2026-09-17 用户裁决，必须遵守）** — 用户原话：「**该分支内所有内容均不推送整合包(严格),只推送到游戏测试目录。除非用户另行规定。**」据此的三项口径：
> ① **严格不推整合包**：`multi-dev-next` 上不向任何整合包目录写入任何内容 —— `pushToGame` 在**执行期**判定当前分支不在白名单即 `return`，只打印 `pushToGame: skipped — 分支 '…' 不在整合包推送白名单 …`；
> ② **只推游戏测试目录**：本仓库根 `run/<子项目名>/mods`（`pushToDevRun`）与仓库根 `build/libs`（`pushToRootBuild`）**保留**、照常随 `build` 触发，不受分支限制；
> ③ **需要时由用户另行规定**：仅当用户显式要求时才出包 —— 用 `-PdeployToPack` / `-PpackPush` 手动强推（跳过白名单），或把目标分支加入 `packPushBranches` 白名单；两种方式都属**用户另行规定**，代理不得自行启用。

**编译产物集中规则(必须遵守)**:任何版本的编译产物统一复制到**仓库根目录 `build/libs/`**(任务 `pushToRootBuild`,随各子项目 build 自动触发;按**本子项目完整版本后缀**清理旧产物,与其他版本互不误删)。根目录 `build/libs/` 为全部版本产物的统一交付目录。
⚠️ **后缀必须写全(2026-09 各线并存、2026-10-01 各线并存后为硬需求)**:自 `multi-26.1.2-neoforge` 分支起仓库同时存在 `+neoforge_1.21.1` 与 `+neoforge_26.1.2` 两个 neoforge 产物,`pushToRootBuild` 的过滤条件因此从 `contains('+neoforge_')` 收紧为 `contains('+neoforge_1.21.1')` / `contains('+neoforge_26.1.2')`——宽泛前缀会让两个 neoforge 版本**互相删除** jar。**2026-10-01 起 P1 线 `+fabric_1.20.1` 也写进同一个根 `build/libs/`**,其清理过滤是正则 `/astral_dice-.+\+fabric_1\.20\.1\.jar/`(与其余各线同口径)⇒ **各线的后缀一个都不能省**。

| 子项目 | 项目测试环境(pushToDevRun) | 整合包/用户测试环境(pushToGame) | pushToGame 触发条件 |
|---|---|---|---|
| `neoforge-1.21.1` | `run/neoforge-1.21.1/mods`（仓库根 run/） | `D:\.minecraft\versions\狐の航空学 Voxy Edition\mods` | 随 build 触发；**仅发布线分支 `multi-main` 会真正推送整合包**，其它分支（含 `multi-dev-next`）**严格跳过**并只打印 `pushToGame: skipped — 分支 '…' 不在整合包推送白名单 …` |
| `forge-1.20.1` | `run/forge-1.20.1/mods`（仓库根 run/） | `D:\.minecraft\versions\1.20.1-Forge 模组测试\mods` | 随 build 触发；**仅发布线分支 `multi-main` 会真正推送整合包**，其它分支（含 `multi-dev-next`）**严格跳过**并只打印 `pushToGame: skipped — 分支 '…' 不在整合包推送白名单 …` |
| `neoforge-26.1.2` | `run/neoforge-26.1.2/mods`（仓库根 run/） | `D:\.minecraft\versions\26.1.2-NeoForge 模组测试\mods` | 随 build 触发；**仅发布线分支 `multi-main` 会真正推送整合包**，其它分支（含 `multi-dev-next`）**严格跳过**并只打印 `pushToGame: skipped — 分支 '…' 不在整合包推送白名单 …` |
| `fabric-1.20.1` | `run/fabric-1.20.1/mods`（仓库根 run/） | `D:\.minecraft\versions\1.20.1-Fabric 模组测试\mods` | 随 build 触发；**2026-09-29 接入，2026-10-01 并入 `multi-main`**。本线是**独立的 P1 线**，其整合包目录 `1.20.1-Fabric 模组测试` 亦为**本线专属**（与 forge 线的 `1.20.1-Forge 模组测试` 互不相干，不存在跨分支误写）⇒ 白名单 = `packPushBranches = ['multi-main']`（**2026-10-01 由 `['1.20.1-fabric']` 改来** —— 原分支已删，不改则本模块**静默不再部署**）、**在发布线分支上会真正推送**；其余分支（含 worktree 的 `wt/*`）**严格跳过**并只打印 `pushToGame: skipped — 分支 '…' 不在整合包推送白名单 …` |

规则要点：
1. **推送任务随 build 触发，但整合包推送受分支白名单限制**：`pushToDevRun`/`pushToRootBuild`/`pushToGame` 三个任务均由 `finalizedBy` 随 build 触发；**`pushToGame` 在 `doLast` 里先做执行期分支判定** —— 分支不在白名单 `packPushBranches = ['multi-main']` 内（或无法确定分支，如 detached HEAD / 无 `.git`）时只打印 `pushToGame: skipped — 分支 '…' 不在整合包推送白名单 …` 并 `return`，**不写整合包目录**（`multi-dev-next` 即属此类，见上方「整合包推送的分支口径」）。**`-PdeployToPack` / `-PpackPush` 仍被任务读取**（各线 `build.gradle` 均有 `def forcePackPush = project.hasProperty('deployToPack') || project.hasProperty('packPush')`，并在 `pushToGame` 的 `doLast` 里以 `if (!forcePackPush) { … }` 包裹上述白名单判定）—— 作用 = **跳过白名单手动强推整合包**（手动出包通道，保留）；强推时同时会触发「库 jar 与 mod jar 成对自检」的告警（1.21.1 / 1.20.1 原有，26.1.2 自 2026-09-17、fabric 自 2026-09-29 接入库后同形）。
   ⚠️ **原文档此处曾称「该参数不再被任何任务读取（源码中仅存注释）」，与代码矛盾，已于 2026-09-17 以代码为准更正**（各线定义行/使用行：`neoforge-1.21.1/build.gradle:295`+`:335`、`forge-1.20.1/build.gradle:333`+`:381`、`neoforge-26.1.2/build.gradle:277`+`:314`）。
2. 推送时**先删除、后复制**:`pushToDevRun`/`pushToGame`/`pushToRootBuild` 三个任务均先清空目标目录中的旧产物、再复制新 jar,各目录只保留本次构建产物。清理匹配范围(**实测**,勿按"都会按后缀过滤"理解):forge-1.20.1 三个任务统一用 `/astral_dice-.+\+forge_1\.20\.1\.jar/`(仅带 `+forge_1.20.1` 后缀);`neoforge-1.21.1` 与 `neoforge-26.1.2` 的 `pushToRootBuild` 带**各自完整后缀**过滤(`contains('+neoforge_1.21.1')` / `contains('+neoforge_26.1.2')`,根目录 `build/libs/` 多版本共存,不得写成宽泛的 `+neoforge_`);`neoforge-26.1.2` 的 `pushToGame` **同样**带 `contains('+neoforge_26.1.2')`(2026-09-17 收紧:整合包目录属用户环境,不得误删其它分支放进去的产物),仅 `pushToDevRun` 与 1.21.1 侧的 `pushToGame` 匹配**任意** `astral_dice-*.jar`(这两个目标目录本身只放单一版本,故无需过滤,同时也保证旧版本号残留会被清掉)。
3. 整合包根目录不存在时（如 CI 环境）`pushToGame` 自动跳过并仅输出警告，不影响构建。⚠️ 因此**静默不部署**是最容易发生的形态，且**本类缺口已实测复发两次**：① 26.1.2 侧长期指向并不存在的 `D:\.minecraft\versions\26.1.2-NeoForge_26.1.2.109`；② **2026-09-29 实测** —— 1.20.1 与 26.1.2 两侧**同时**指向已不存在的 `1.20.1 模组测试` / `26.1.2 模组测试`（整合包目录已被重命名为带平台后缀的 `1.20.1-Forge 模组测试` / `26.1.2-NeoForge 模组测试`），产物停在上次路径尚存在的时刻。⇒ **`packModsDir` 禁止凭命名规则推测**：换机、整合包改名或新开子项目后，必须 `ls D:/.minecraft/versions/` 核对**本机实测存在**的目录名，并在构建日志里确认出现 `pushToGame: pushed … -> <目标>` 一行（两条线都要各看一遍——只改一侧是常见疏漏），**不得只看 `BUILD SUCCESSFUL`**。
4. forge-1.20.1 子项目产物分两级：`pushToDevRun` 取 `build/devlibs` 未重混淆 jar（dev 环境 Mojmap 名），`pushToGame` 取 `build/libs` 重混淆 jar（生产 SRG 名），推错方向会 `NoSuchFieldError`——不要改动该取值逻辑。
5. **禁止自动启动 runClient / 冒烟测试（自动化测试流程子配置例外）**：无流程的手动 runClient / 冒烟测试一律禁止，游戏内验证默认由用户手动运行；**仅当经「自动化测试流程（Automated Testing）」子配置（见下方章节）启动的自动化 runClient 允许**，且必须按该流程执行并产出报告。
   **⚠️ 2026-09-27 用户裁决——进一步收紧：禁用批量编排，改为纯手动下达命令。** 测试台保留「单条用例执行」与「手动命令注入」两种能力，**禁掉一切自动批量编排**。落地形式 = **运行时闸门**（可开关恢复，改动可逆可审计），拦截清单与放行清单见 `scripts/test/TESTING-RULES-OVERVIEW.md（已删除 2026-11-05）` §3.1。要点：

   | 被拦 | 触发形态 | 拒因 |
   |---|---|---|
   | 全流程 | `mt（已删除）` **无 `--phase`** | 各线顺序自动跑完 P→B→E→L→C→R |
   | 整目录批量 | `mt（已删除） --phase cases` **无 `--case`**；`mt_case（已删除） run-dir` | 自动跑完该线全部用例 |
   | 报告收集 | `mt（已删除） --phase report` | 收集自动跑出来的结果 |
   | 各线顺序 | 单阶段 **无 `--version`** | 对各线顺序批量执行 |
   | 停滞自动收停 | `mt_watchdog（已删除） -Action stop` | 服务「无人值守长流程」 |

   **放行**（与「自动跑用例」无关的基础设施，手动测试恰恰需要）：`--phase build` / `env` / `launch` / `stop`（须带 `--version`）、单条 `--phase cases --case <X>`、`mt_case（已删除） run` / `validate`、`mt_watchdog（已删除） -Action report`。
   **临放行开关**（仅排查/对照用）：`--allow-auto` 或环境变量 `MT_ALLOW_AUTO=1`（三脚本统一认）。
   拦截退出码 = **2 / ERROR**，stderr 首行 `MT_AUTO_DISABLED: …` ⇒ **不是产品缺陷，是调用方式非法**，改调用方式而非排查代码。
   **推荐工作流**：① 用放行的 `build`/`env`/`launch` 把客户端弄起来；② 用 `mt_inject（已删除） cmd --command "/astralprobe …"` **逐条**注入、逐条看回显；③ 用 `mt_assert（已删除） log --version <v> --pattern "…"` 手动读数；④ 需要复用已有条目时逐条 `--phase cases --case <X>`；⑤ `--phase stop --purge-saves` 收尾。
6. **自动本地提交 + 禁止自动推送 GitHub**：每次改动完成（含构建部署）后由代理**自动执行本地提交**；但所有 `git push` 必须由用户手动执行（`deploy（已删除）` 需显式 `-Push` 才推送），不得自动推送远程。
7. **编译后必须先清除 `run/mods` 中旧的本模组 jar,再置入新产物(必须遵守)**:每次执行版本编译(`gradlew :neoforge-1.21.1:build` / `:forge-1.20.1:build` / `:neoforge-26.1.2:build` / `build`)后,对每个 `run/<子项目名>/mods`(即 `run/neoforge-1.21.1/mods`、`run/forge-1.20.1/mods`、`run/neoforge-26.1.2/mods`)按**先删除、后复制**的固定顺序处理:
   1. 先删除该目录下本模组的**全部**旧 jar——匹配任意 `astral_dice-*.jar`(含版本号不同/旧 `-rcN`/旧后缀的残留),不按后缀过滤;
   2. 确认目录内已无本模组 jar 后,再把本次构建的新产物复制进去。
   **禁止"直接覆盖式复制"**(旧版本号 jar 与新产品并存时游戏会同时加载两个本模组副本,导致行为异常甚至 `NoSuchFieldError`)。判定通过:该目录内本模组 jar **有且仅有一个**,且文件名版本号与 `build/libs` 本次产物一致、修改时间不早于本次构建。
   `pushToDevRun` 已内置该"先删后拷"逻辑(见上表第 2 条),本规则为**代理侧的强制复核要求**——自动推送失败后手工补推、或临时手工部署时同样必须遵守该顺序。

> 「发送到整合包」即上表 `pushToGame`：**随 `gradlew build` 触发**，无需额外参数 —— **但只有发布线分支 `multi-main` 会真正推送整合包**；其它分支（含 `multi-dev-next`）**严格跳过**，只打印 `pushToGame: skipped — 分支 '…' 不在整合包推送白名单 [multi-main] 内`，整合包目录不被写入、旧 jar 也不会被删。开发分支每次更新的默认落点是 `run/<子项目名>/mods`（`pushToDevRun`）与仓库根 `build/libs`（`pushToRootBuild`）。

### 新版本发布流程（自动本地提交）

完成一个新版本的功能/修复后，由代理自动执行（无需用户逐项指示）：
1. 更新两个更新日志文件（`CHANGELOG_ZH.md` + `CHANGELOG.md`，条目一一对应）；
2. 递增**四个**子项目 `gradle.properties` 的 `mod_version`（`deploy（已删除） -Target neoforge|forge` 可自动递增 `x.y-SNAPSHOT.N` / `x.y.z-rcN` / `x.y.z`，或用 `-Version` 显式指定；各线保持同号，后缀各自为 `+neoforge_1.21.1` / `+forge_1.20.1` / `+neoforge_26.1.2` / `+fabric_1.20.1`；⚠️ `deploy（已删除）` **只存在于发布线（`multi-main`）树根**（2026-10-06 实测 8824 B）；本工作树若无此文件，以其实际为准）；
3. 若改过 lang 文件，分别对**四个**子项目跑 `python tools/check_lang_sync.py -LangDir <子项目>/src/main/resources/assets/astral_dice/lang`；
4. `gradlew build` 同时编译并部署**四个**版本(fabric-1.20.1 与其余各线同规则)——`pushToDevRun` / `pushToRootBuild` / `pushToGame`(整合包) 均默认随 build 自动触发（整合包推送仅发布线分支执行，本流程即运行在发布线上；失败则回滚版本号，不提交）；
5. **自动本地提交**（`deploy（已删除）` 自动提交 `release: v<版本>`，或手工 `chore: bump version to X.Y.Z` 等），**默认不执行 `git push`**。

### CurseForge 上传（2026-09-30 起；**发布动作，与本地部署无关**）

- 工具 = `tools/curseforge_upload.py`（**纯标准库**）。**`--dry-run` 是默认动作** —— 先看计划，确认无误再去掉它。
- 凭据解析顺序：`--token` > 环境变量 `CURSEFORGE_TOKEN`（CI 用 GitHub secret）> `<仓库根>/.curseforge/token`（**已 gitignore，不入库**）。⚠️ token 是账号级凭据，任何情况下都不得写进入库文件。
- ⚠️ 站点域**必须**是 `minecraft.curseforge.com`（换 `www.` 会拿到**另一个游戏**的版本表）；**直连必被 Cloudflare 403**（加浏览器 UA 也无效）⇒ 本机一律加 `--proxy http://127.0.0.1:7897`。
- 版本 id **动态解析**（`/api/game/version-types` + `/api/game/versions`，缓存 7 天），提交的 `gameVersions` = `Client` + `Server` + MC 版本 + 加载器。
- 项目 `projectId = 1662159`（slug `astral-dice`）；完整实测口径与踩坑见 `scripts/test/TESTING-SPEC.md` **附录 A 续 33**。
- ⚠️ **自动推送规则（触发时机 / 是否并入 CI）待用户设定** —— 在此之前**不要**把 CurseForge 上传接进 `build` 或 CI 流程。
- ⚠️ **项目说明（Description）无法经 API 修改（2026-10-02 实测，别再试）**：`.curseforge/token` 是**legacy 上传 token** —— `https://api.curseforge.com/v1/mods/{id}/description` 对它返回 **403**（0 字节，非 Cloudflare 页），Core API 的 `PUT /v1/mods/{id}` 同理不可用；legacy 上传 API 本身**没有**改描述的接口；项目页 `/minecraft/mc-mods/astral-dice` 与站点 JSON `/api/v1/mods/{id}` 均被 **Cloudflare 403**（即使挂了 `--proxy` 也一样，拿不到现有正文）。⇒ **说明全文维护在 `tools/curseforge-description.md`**（中英各一份，含 Fabric 前置），改版时由人工在项目页 Description 编辑器整段替换；产物上传仍走上面的脚本（`--jar` / `--update-file`）。

> ⛔ **2026-10-23 用户裁决（m07502）**：Modrinth 发布链路**永久移除**（上游始终不给过审）。下面这一段是实现原文，**仅作历史**，不要照着做。

### Modrinth 上传（2026-10-01 起；**发布动作，与本地部署无关**）

- 工具 = `tools/modrinth_upload.py`（**纯标准库**）。`--dry-run` **不需要 token**（只读公开标签表与依赖项目名），先看计划再去掉它。
- 绑定 = `tools/modrinth.json`（**入库**，只放非敏感信息）。主项目 id = `5xDtrJ8X`；前置库 StarEngine Lib 是**独立项目** id = `2dIXA5wO`。
- 凭据解析顺序：`--token` > 环境变量 `MODRINTH_TOKEN`（CI 用 GitHub secret）> `<仓库根>/.modrinth/token`（**已 gitignore，不入库**）。⚠️ token 形如 `mrp_` + 60 字符，是账号级凭据，任何情况下不得写进入库文件。
- ⚠️ 三个**极易写错**的接口细节（2026-10-01 实测）：
  1. 认证头 = `Authorization: <裸 token>` —— **不要加 `Bearer`**（那是 OAuth 的写法；加前缀会得到 `Invalid Authentication Credentials`）。
  2. `User-Agent` 是**硬要求**且必须能唯一识别调用方（官方原文：只写 `okhttp/4.9.3` 这类会被拦）。脚本内置 `merlin-kitsune/astral-dice-publisher/1.0.0 (…)`。
  3. 建版本走 `POST /v2/version` 的 multipart：`data`（JSON 字符串）+ **至少一个文件字段**，且该字段名必须出现在 `data.file_parts` 里。
- ⚠️ **Modrinth 与 CurseForge 是两套 id 体系**：CurseForge 用数字 projectID（curios = 309927），Modrinth 用 base62 project id（curios = `vvuO3ImH`）。绑定文件里存的是后者，**不要互相搬运**。
- 路由：**按产物文件名前缀**自动分流 —— `astral_dice-*` ⇒ 主项目、`starengine_lib-*` ⇒ 库项目。库产物**必须**另传它自己的项目，不得混进主项目。
- 版本号 = `<版本>+<加载器>_<MC版本>`：一个项目下各线并存，裸版本号在 1.21.1 与 1.20.1 上**同名**（都是 `1.3.7-hotfix`）⇒ 带上加载器/MC 才可区分，而这正是 jar 文件名与 GitHub 产物本来的写法。
- 渠道 `version_type` 与 CurseForge **同口径**（由版本号后缀派生）：`-alpha` ⇒ alpha、`-beta`/`-rc`/`-pre` ⇒ beta、其余（含 `-hotfix`）⇒ release。
- 🆕 **版本标题（version name）统一口径（2026-10-02 用户裁决）**：**`<项目前缀> <基础版本>`**，前缀取 `tools/modrinth.json` 的 `namePrefix`（主项目 `Astral Dice`、库项目 `StarEngine Lib`），基础版本 = `version_number` 剥掉 `+<加载器>_<MC版本>` 与 `-alpha.N`/`-beta.N`/`-rc.N`/`-pre.N`/`-hotfix` ⇒ **同一基础版本的各线标题完全一致**（例：1.3.6 的各线都叫 `Astral Dice 1.3.6`），各线靠 `version_number` 与加载器标签区分。⚠️ **`version_number` 不改**（唯一标识、与 jar 名一致）。上传时由脚本自动生成（`--version-name` 可覆盖）；**已发布**版本用 `python tools/modrinth_upload.py --rename-versions --dry-run` 先看计划、再去掉 `--dry-run` 全量 PATCH 归一（`PATCH /v2/version/{id}` 就地改，不重传）。
- ⚠️ **Modrinth 没有覆盖已发布文件的能力**（不存在 `--clobber` 的对等物）⇒ 幂等只能靠「先查后跳」：脚本上传前 `GET /v2/project/{id}/version`，`version_number` 已存在即 `SKIP`（`--force` 可强制重传）。⚠️ 项目若处于 draft/unlisted，**匿名**查版本会被 404 挡掉 ⇒ 此时只告警、不拦（宁可漏判也不要误拦）。
- 依赖登记（`tools/modrinth.json` 的 `dependencies`；type 仅 `required` / `optional` / `incompatible` / `embedded`）：各线 = Curios；forge 另加 Mixin Booster；**fabric = Fabric API + Puzzles Lib + Trinkets（required）+ Accessories（optional）**。⚠️ fabric 那条 `Trinkets required` 是**商店页面口径**（2026-10-01 用户裁决），**不是** `fabric.mod.json` 的改动 —— 模组自身仍把 Trinkets / Accessories / Patchouli 都写在 `recommends`，因为硬改成 `depends` 会让「只装 Accessories」的玩家直接起不来。⚠️ **CurseForge 自 2026-10-02 起与 Modrinth 同口径**：fabric 线 **Trinkets = required、Accessories = optional**（此前误以为「CF 上没有 Trinkets」—— 实际存在，`slug=trinkets` / projectID **341284**，且有 1.20.1 Fabric 的 `trinkets-3.7.2.jar`）。⚠️ **改已发布文件的 relations 只能重传**（`update-file` 恒 500，见 `scripts/test/TESTING-SPEC.md`「关键发现」节）。
- 前置库在主项目的版本里**可以**登记为 **`embedded`**（JarJar 内嵌）：Modrinth 启动器**不会**因为 embedded 去装它，页面上又能说明「本模组已内嵌该库」。⚠️ **当前并未登记**（2026-10-01 实测：刚发的 4 个主项目版本 `dependencies` 里都没有 `2dIXA5wO`）—— 该引用要求库项目**已公开**，而库项目状态仍是 `processing`。待过审后两种补法任选：新版本走 `--with-lib-dep`；**已发布**的版本走 `PATCH /v2/version/{id}`（Modrinth 支持就地改 `dependencies`，无需重传，这点与 CurseForge 的 relations 只能重传**正好相反**）。
- CI：`.github/workflows/build.yml` 末步 `Publish to Modrinth`，触发口径与上方两个 Release 步骤一致（发布线分支 push 或 tag push）；**缺 `MODRINTH_TOKEN` secret 只告警不失败**（⚠️ 这是个**静默坑**：步骤照样 success，但什么都没传 —— 曾连续三批发版都只发了 GitHub 而 Modrinth 空着）。🆕 **2026-10-03 已把该 secret 配到本仓**（`gho_` PAT + `pynacl` sealed box 经 Actions secrets API 写入，HTTP 201；幂等仍由脚本「先查后跳」保证）⇒ 此后 CI 会**真的上传**。库产物取自 `.ci/starengine_lib/*/build/libs`（同 job 的 `Publish to mavenLocal` 已经构建过），并**显式过滤** `-sources.jar` / `-javadoc.jar` —— 它们过不了文件名解析，会把整批判非法而中止。
- ⚠️ **触发时机的边界**：Modrinth 已按用户 2026-10-01 要求接入 CI（见上）；**CurseForge 仍待用户设定** —— 在此之前不要把它接进 `build` 或 CI。
- ⚠️ **发布后必须核对 Modrinth 是否真的上了该版本（2026-10-02 实测教训）**：本机同日 CI 三次全绿，但 Modrinth 主项目上**仍只有 1.3.5** —— 因为 `MODRINTH_TOKEN` secret 未配置 ⇒ 该步**静默跳过**（只打 warning）。核对 = `python tools/modrinth_upload.py --list --project-id 5xDtrJ8X`（脚本自身先查后跳）；缺失时本地补发，**必须带 `--proxy http://127.0.0.1:7897`**（`--dry-run` 免 token，可先看计划）。⚠️ 项目 `status=processing` 时**匿名** `GET /v2/project/{id}/version` 返回 **404** —— 那不是「项目不存在」，带上 `Authorization: <token>` 即可读到（主项目 5xDtrJ8X 当前即处于该状态）。⚠️ 补发时**别忘库项目**：同一次跳步也会漏掉库产物（该滞后**已于 2026-10-03 根治**：secret 配好 + 当批补发完成 —— 实测 `--list` 主项目出现 `1.3.7+forge_1.20.1` / `1.3.7+neoforge_1.21.1` / `1.3.7-beta.1+neoforge_26.1.2` / `1.3.7-alpha.1+fabric_1.20.1`，库项目出现 `1.0.11+` 四平台）。

**2026-10-23 现状（本节作废后的事实，施工以这几条为准）**：

- **已删除**：`tools/modrinth_upload.py`、`tools/modrinth.json`；`tools/update_store_page.py` 的 Modrinth PATCH 分支（现只保留 CurseForge 的计划打印）；`.modrinth/` 本地凭据目录仍被 `.gitignore` 忽略（本地缓存，不是发布链路）。
- **CI 现状（已实测）**：`.github/workflows/build.yml` 里 `modrinth` / `curseforge` 关键字命中各 **0** —— 只有 tag + 两个 GitHub Release 步骤；上方原文里「末步 `Publish to Modrinth`」在本仓**当前工作树中不存在**（历史描述）。
- **保留（不是发布链路，禁止误删）**：`maven.modrinth:` **依赖源**（各线 `build.gradle` 共 43 处）、``scripts/test/win/mt.sh --phase env`` 的测试模组下载、`tools/check_mod_sources.py` 与 `scripts/verify/verify_probe_class_refs.py` 的 Maven 源校验、`ref/**` 参考源。
- **历史 id（只作考古，禁止再用）**：主项目 `5xDtrJ8X`、库项目 `2dIXA5wO`；「版本标题统一 = `<namePrefix> <基础版本>`」「`version_type` 由版本后缀派生」等 Modrinth 侧口径随链路一并作废。
- **现行唯一商店发布通道 = CurseForge**：`tools/curseforge_upload.py`（子命令 `push` / `update-info`，默认 dry-run，`--apply` 才写）。⚠️ 2026-10-23 实测：python urllib 打 `minecraft.curseforge.com/api/**` 会被 Cloudflare 按 **TLS/HTTP 指纹**拦成恒 403「Just a moment...」，而 `curl.exe` 直连 200 ⇒ 该脚本已内置 curl 回退（`--noproxy *` 直连优先、代理兜底；多部分表单必须 `-F "metadata=<tmpfile"`，内联 JSON 会被判 400）。
- **发布后核对**：`api.cfwidget.com/minecraft/mc-mods/<slug>` 有缓存延迟（实测新上传件立刻查仍只显示旧件），判据以 Upload API 返回的 `fileId` + 稍后复查为准。

## 自动化测试流程（Automated Testing）— 必须遵守（子配置）

> **2026-11-05 重写**：本章已按现行 **bash + python** 测试台整体重写（Windows 侧跑在 MSYS2 / Git Bash，Linux 侧原生 bash）。旧 原生 shell 资产（`scripts/test/mt（已删除）`、`scripts/test/lib/Mt.*（已删除）`、`scripts/verify|devtools|tools` 下的 `（已删除）`/`（已删除）`）已于 2026-11-04 **全部退役并删除**，退役登记见 `docs/features/devnext-test-asset-retirement-register.md`。本章不再包含任何可执行的 旧 shell 命令；凡见到 `mt（已删除）` / `-File` / `-Version` 一类写法，一律当作**历史溯源**，不是现行入口。
>
> **调用约束**：本项目只允许通过 `ops_bash` 调用工具（见〈命令执行规范（Shell）〉）。禁止用 原生 shell 7 执行任何测试命令。

> ⚠️ **2026-10-18 通道变更（用户指令）：实机测试的运行时求值主通道 = AutoJS（MCP，`http://127.0.0.1:25585/mcp`），KubeJS 注入降为 legacy。** 新用例一律 `"channel": "autojs"`（`eval_js` / `await_state` / `mcp_status` 原语 + `eval` / `state` 断言）；端点没起记 **BLOCKED** 而非 FAIL。**mixin / crash / 禁 AI 审计 / vision 四类日志判据不得用 eval 取代**。规范正本：`scripts/test/TESTING-SPEC.md` §7A、`scripts/test/TESTING-RULES-OVERVIEW.md（已删除 2026-11-05）` §15；存量用例迁移欠账：`docs/features/autojs-legacy-debt.md`。

### 0. 三分钟上手（唯一入口）

```bash
# 单阶段（最常用；--version 缺省 = 按登记顺序逐条跑）
bash scripts/test/win/mt.sh --version 1.21.1 --phase env        # 阶段 E：装兼容模组 + 重建世界
bash scripts/test/win/mt.sh --version 1.21.1 --phase build      # 阶段 B：gradlew :<子项目>:classes + 产物校验
bash scripts/test/win/mt.sh --version 1.21.1 --phase launch     # 阶段 L：起客户端 + 等就绪 + 进世界
bash scripts/test/win/mt.sh --version 1.21.1 --phase cases --case scripts/test/cases/X-1.21.1.json
bash scripts/test/win/mt.sh --version 1.21.1 --phase report     # 阶段 R：收集证据 + 出结论
bash scripts/test/win/mt.sh --version 1.21.1 --phase stop --purge-saves          # 收停：只打印 PENDING PID（终止由 Agent 经 windows MCP 执行）+ 清存档

# 全流程（各线顺序 + 门控；--allow-auto 过批量闸门）
bash scripts/test/win/mt.sh --allow-auto

# fabric 双 run 目录 / 显式开 AutoJS 注入
bash scripts/test/win/mt.sh --version fabric-1.20.1 --side server --phase launch
bash scripts/test/win/mt.sh --version fabric-1.20.1 --enable-autojs --phase launch

# 只看会执行什么（不启动任何进程）
bash scripts/test/win/mt.sh --version 1.21.1 --phase build --dry-run
```

**登记版本**（`scripts/test/lib/mt_paths.py:26` `VERSIONS`，顺序即批量顺序）：`1.21.1` → `1.20.1` → `26.1.2` → `fabric-1.20.1`。**默认测试端 = 1.21.1**，日常验证一律显式 `--version 1.21.1`；26.1.2 只在平台差异专项（图形 / 渲染栈 / 26.1.2 专属 API）时使用。`fabric-1.21.1` 尚未接入本编排（该线是新移植线，实机入口待接入后再写进本表）。

**退出码（全台统一，脚本只用这一套）**：

| 退出码 | 含义 |
|---|---|
| `0` | OK |
| `1` | FAIL（断言 / 构建 / 收尾失败） |
| `2` | 用法错误或执行器 ERROR |
| `10` | PREFLIGHT（前置检查不通过） |
| `11` | BLOCKED（环境/能力缺失，本机无法判定，不放行） |
| `12` | TIMEOUT（到预算上限） |
| `130` | 中断（Ctrl-C） |

**机器行族（供报告与断言消费，勿改格式串）**：`MT_ERROR:` / `MT_INFO:` / `MT_WARN:` / `MT_PHASE:` / `MT_RUN:` / `MT_VERSION_VERDICT:` / `MT_AUTO_DISABLED:` / `MT_DEPRECATED:`（旧 shell 委托标记，P2–P4 后已无产出）/ `MT_<阶段>: OK|FAIL|BLOCKED|TIMEOUT|ERROR`。收停另有 `MT_STOP: PENDING pid=…`（发现阶段，脚本不终止进程）与 `MT_STOP: OK|FAIL`（`--verify` 复核三端口 LISTENING 与 `jps -lvm` 行）；终止动作由 Agent 用 `ops_bash` 的 `taskkill /F /PID <pid>` 执行。

**四个批量闸门（2026-09-27 规则，逐字保留）**：① 无 `--phase` 的全流程；② `--phase cases` 未带 `--case`；③ `--phase report`；④ 无 `--version` 的单阶段 —— 一律拦下并 `exit 2`，除非显式 `--allow-auto`。这不是防呆，是防「无意识跑满各线把机器占住」。

### 1. 测试资产清账（2026-09-20 清零结论仍有效）

> 用户指令原文：「执行项目与AGENTS自检：清理所有测试项，已进行或未进行的测试项全部作废并删除……保留测试规则……将完整的测试流程和规则向用户完整展示。」

- **2026-09-20 之前的一切自动化 / 游戏内测试结论全部作废**，不得作为验收依据；本章与 `TESTING-SPEC.md` 里出现的旧用例名与旧读数一律只作历史记录。
- 「清零」只作废旧结论 —— 用例与探针已随各批次重建，`--phase cases` / `--phase launch` 照常可用；**重建后的实测读数照常有效**（改动后旧证据仍按〈子代理与测试环境硬规则〉第 6 条作废）。
- 现行用例清单以 `scripts/test/cases/*.json` 实测为准；规范正本 `scripts/test/TESTING-SPEC.md`；规则总览 `scripts/test/TESTING-RULES-OVERVIEW.md（已删除 2026-11-05）`。

- ⚠️ **测试环境必须窗口模式**（2026-09-21 实测 + 用户裁决）：`run/<子项目名>/options.txt` 的 `fullscreen` 必须为 `false`。全屏会让键鼠注入**完全送不到**（全屏切换换窗口句柄 / 焦点），launch 阶段硬闸门因此稳定 FAIL —— 症状极具迷惑性：脚本自发的 tick 心跳照常出现在 `latest.log`，唯独「注入命令」没有任何回应，极易误诊为「探针未加载」。env 阶段在**冷启动之前**幂等强制（`scripts/test/win/lib/common.sh` 的窗口化强制逻辑）。
- ⚠️ **冒烟测试结束后必须关闭游戏进程**（2026-09-21 用户裁决；2026-11-09 起终止由 Agent 执行）：不得让 runClient 驻留。用例**不得**设 `on_fail=keep_game_running` —— 现行 bash 收停链路（`win/stop.sh`）**并不读取** `cases/.mt_keep_alive-<版本>` 标记，设了它只会让现场悄悄留成常驻进程（标记只有 `mt_preflight.py` 的前置检查会看见并报 FAIL）；标准收尾 = `mt.sh --version <V> --phase stop --purge-saves` 取 PID → Agent 经 windows MCP 终止 → 再跑一次 `--phase stop` 复核 `MT_STOP: OK — 未发现本 repo 的 Minecraft 客户端`。
- **测试分支（任意分支均可，2026-09-17 用户裁决）**：分支**不再是前置门槛** —— 阶段 P 的分支检查只作**信息性回显 + WARN**，一律放行、不拦停。报告「分支」一栏取运行时实际分支名（读失败回落 `unknown`）。其余前置断言（输入法 / 遗留进程 / 模组来源闸门 / Gradle 包装器 / 兼容栈 / run 可写）**逐条保留、一项未减**。
- **「长按」类回归必须真的按住，且必须有对照步（2026-09-14 实测教训）**：旧注入器曾**静默忽略** hold 时长（始终 down→100ms→up），于是「长按右键」类用例走不到原版自动重复分支，用单击也能「通过」——判据形同虚设。现行 `scripts/test/mt_inject.py` 用 `--hold-ms` 表达按住（`--hold-ms 0` = 保留单击行为，输出行回显按住时长）。凡结论依赖「重复触发」的用例，必须附一条**对照步**证明重复真的发生（如生存模式投 16 枚鸡蛋、长按 3 秒后必须只剩 1 枚；创造模式下物品不消耗，**不能**用作对照）。

### 2. 变更分级与验证口径（2026-09-19 用户裁决）— 必须遵守

> **核心口径（2026-09-19 二次裁决 —— 用户要求「减少非首要测试项目……仅执行最小测试」）**：
> ① **非核心功能修改不执行冒烟测试**（不启动游戏、不跑 `scripts/test` 的自动化流程）。
> ② **核心修改默认只跑「定向最小冒烟」**：只运行与该改动直接触及的模块对应的用例；与改动无直接关系的模块一律本批**取消**（不计入未完成/遗留项）。
> ③ 判据是「改动是否触及**运行期行为**」，**不是文件扩展名**；「不影响」必须举证；拿不准按更高一级处理。

| 级别 | 典型改动 | 必需验证（缺一不可） | 不执行 |
|---|---|---|---|
| **非核心** | ① 工具链/脚本：`scripts/**`、`tools/**`；② 纯文本与文案：`**/lang/*.json`、tooltip 文案、帕秋莉手册内容；③ 文档：`*.md`、`docs/**`；④ 代码注释 / javadoc；⑤ 测试夹具：`scripts/test/resources/**`、`scripts/test/cases/**` | 受影响子项目 `gradlew build`（随 build 的 `pushToDevRun` / `pushToRootBuild` / `pushToGame` 链不变）+ 相关**静态**闸门（改过 lang 必跑 `python tools/check_lang_sync.py`；改过测试台本身跑「语法与守门自检」见下）+ 自动本地提交 | **冒烟测试 / 游戏内自动化流程一律不跑**：阶段 L、阶段 C、`mt.sh` 全流程 |
| **核心（默认 → 定向最小冒烟）** | 玩法逻辑与数值、网络与协议、存档/同步、注册表与数据组件、mixin、客户端渲染与输入、**数据包内容**（`src/main/resources/data/**`）、`build.gradle` 的行为性改动 | ① 构建；② 只跑与该改动直接相关的用例（举证见第 7 条）；③ 一旦启动游戏，**必须**通过启动期硬闸门（noai 生物 AI / 史莱姆压制 / preflight 各项），不得以「最小测试」为由跳过 | 与改动无直接关系的模块用例（本批取消并登记） |
| **完整冒烟（例外 —— 命中即必须跑全清单）** | ① 发版 / Release 批次；② 跨模块公共路径（共享前置库 `starengine`、注册表与数据组件结构、网络协议、存档/读档结构、全局伤害结算出入口）；③ 门槛类规则自身改动（版本互通门槛、加载器门槛、mixin 目标串、`mods.toml` / `neoforge.mods.toml` 依赖区间）；④ 用户显式要求；⑤ 版本迁移 / 多线一致性验收批次 | 构建 + 本规范全流程（阶段 L + 阶段 C 全清单，按「测试顺序」逐线各一遍，逐线出结论） | — |

**边界与例外（必须遵守）**：

1. **同一提交内以最高级别为准**：非核心改动与核心改动在同一批时，整批按**核心**处理。
2. **`assets/**/lang/*.json` 与 `**/patchouli_books/**` 属非核心，`src/main/resources/data/**` 属核心** —— 前两者只改玩家可见文本，后者直接改玩法；**不得**按扩展名一刀切。
3. **tooltip 属非核心**（用户明确列入）：只改 tooltip 文案/染色时免冒烟；但 tooltip 若是**用户指定要验证**的内容，则按「用户指定内容」走自动化流程。
4. **注释 / javadoc 属非核心**，且「只改注释 ⇒ 类字节不变 ⇒ Gradle 报 `…:jar UP-TO-DATE`」是**正常结果**，**不要**为了「让 jar 时间戳变新」而 `clean` 重编。
5. **免冒烟 ≠ 免验证**：非核心改动仍必须**构建通过 + 静态闸门全绿**，且不得据此跳过 CHANGELOG 同步、多线对等等既有约定。
6. **静态闸门与等级自查（2026-11-05 重订）**：静态闸门 = `python -B tools/check_lang_sync.py`（改过 lang）、`python -B tools/gen_agents_toc.py --check`（改过 `docs/agent/AGENTS-full.md` 的标题）、`bash -n scripts/test/win/*.sh scripts/test/win/lib/*.sh`（改过 bash）、`python -m py_compile`（改过 python）—— 全部为**不启动游戏**的自检。**变更分级自查脚本已退役**（原 `scripts/test/mt_scope（已删除）` 随 旧 shell 资产删除，按 2026-11-05 用户裁决「直接退役，后续按需求另写」），当前**无自动判级器**：**级别由执行者按本表人工判定并在批次记录里写明依据**。
7. **「不影响」的举证责任（2026-09-19 新增，必须遵守）**：要把某模块排除在最小集之外，必须给出**可证伪的影响面证据** —— 至少是「改动的入口符号 → 全仓调用点/消费点**双侧枚举** → 与用例的映射」。只有枚举结果为空、或全部落在同一模块内时，才允许只跑该模块的用例。**禁止**用「大概不影响」「以前也没坏」来缩小范围；**拿不准就按高一级**。**先例（可照抄）**：`allow_firearm_damage` 只改 `SpellDamageRegistry.isSpellDamage()` 的第一道判定，实测该函数在两条发布线各只有 2 个消费点（`DamageEffectCardHandler` / `SatelliteChipItem`）⇒ 最小集只取覆盖这两条路径与相邻结算的 7 条用例，其余本批**取消**。
8. **取消 vs 推迟（必须写进批次记录）**：默认是**取消**本批运行，并在附录 A 记一行「按最小测试规则未运行 ×N（与改动无关）」；只有当某项在可预见窗口内确实需要时才登记为**推迟**并写明触发条件。**禁止**把「取消」写成「遗留问题」反复追讨。
9. **最小集 ≠ 免验证**：`gradlew build` + 静态闸门照旧必跑；启动期硬闸门（noai / slimeguard / preflight）属 launch 阶段的一部分，**不得**跳过。改动触及**共享前置库**或**跨模块公共路径**时，直接按「完整冒烟」处理。
10. **二重验证不因本条缩减**：用户要求二重验证时，第一轮「独立代码验证」照旧完整（与用例数量无关）；只有第二轮游戏内验证按本条定向最小集执行。
11. **非核心改动不写「未做游戏内验证」为遗留项**：交付说明里只写「按变更分级（非核心）未执行冒烟」，**不再**列为待办或未完成事项。
12. **构建与冒烟测试一律由主 agent 执行，禁止放进 subagent（2026-09-19 用户裁决）**：阶段 P / B / E / L / C / R（含 `gradlew build`、`--phase launch`、`--phase cases`、`mt.sh` 全流程）**必须**由主 agent 亲自执行 —— 目的是让改动与测试过程对用户可见。subagent 只负责代码修改与代码侧复核，**不得**运行构建或任何游戏内流程。构建失败时优先把错误回报给该文件所属 subagent 修，其已结束或连续两次未修好时主 agent 可接手，并在交付说明里记明接手原因。⛔ **2026-10-12 口径修订**：本条「subagent 只负责代码修改……由主 agent 统一构建」的**前半段作废**（现行见〈子代理与测试环境硬规则〉第 7 条：P0 基准线的实现同样派子代理），**「构建与冒烟测试一律由主 agent 亲自执行」部分继续有效**。

### 3. 测试顺序（必须遵守）

| 顺序 | 版本 | 子项目 | 执行条件 | 结论要求 |
|---|---|---|---|---|
| 1 | `1.21.1` | `neoforge-1.21.1` | 前置检查通过 | 独立给出 PASS / FAIL |
| 2 | `1.20.1` | `forge-1.20.1` | **1.21.1 判定 PASS**（门控） | 独立给出 PASS / FAIL |
| 3 | `26.1.2` / `fabric-1.20.1` | 同名子项目 | 平台差异专项或用户指定时单独跑 | 独立给出 PASS / FAIL |

- 1.21.1 未通过时，1.20.1 记为 `GATED`（因门控未执行），报告中显式标注为「未执行」而非「失败」——避免用未运行的版本污染结论。
- 结论汇总在 `scripts/test/reports/<运行id>/SUMMARY.md`；每版本明细在同级 `<版本>/report.md`。
- 退出码：全部通过 `0`；任一版本失败 `1`；综合报告未全部通过同样返回 `1`。

### 4. 测试前清场（Pre-Test Field Cleanup）— 必须遵守

**时机**：每次冷启动**进入世界之后、运行任何条目之前**做一次即可（同一会话内跑多条时只在第一条之前做；用例之间不必重复）。

**落地方式**：现行 bash 编排**不再自动清场**（旧 shell 的 `--preclean` 与 `MT_PRECLEAN` 机器行随资产删除一并消失，见 6.2 的「无替代」清单）。清场改为**用例内动作**：由条目在 setup 步骤里 `inject_command ""` 发 `/kill @e[type=!player,distance=..128]`（连发两次、间隔 ≥600ms），或由执行者手工发一次。**不要**指望 launch 阶段替你清场。

手工补做（或换机制）时二选一：

1. **`/kill` 清场**：`/kill @e[type=!player,distance=..128]`（清玩家 128 格内的非玩家实体）；去掉 `distance=..128` 即清全图。
2. **难度切换清场**：`/difficulty peaceful` → 等 **≥1 秒**（敌对生物立即消失）→ `/difficulty <原难度>`。本仓库测试世界的难度是 **`easy`**（由 env 阶段写 `server.properties`），切回时不要凭记忆写别的值。

**为什么必须做**：`AP_*` 读数里有两类是**世界级差值**，会被任何残留实体污染 —— `self`（施放者 HP 原始差值，不区分伤害来源）与 `bolt_delta`（全局雷击生成计数器差值）。实测 1.20.1 testworld 里一只常驻蜘蛛在 `forced_survival` 下近战玩家，使一次 read 内 `php` 掉 6 点、`self` 非 0，一度被误判成「电磁炮雷击打到自己」。

**禁止事项**：

- **禁止**在用例的两次读数**之间**清场（会改变 `bolt_delta` 基线，前后读数不可比）；清场只能发生在**用例自身 setup 之前**。
- **不要**把清场写成用例内部固定步骤：`/kill @e[type=!player]` 会连掉落物 / 展示框 / 盔甲架一起删。需要保留实体的用例改用**距离限定**或**难度切换**。
- 1.21.1 的命令在 **tick 末**才生效（1.20.1 立即生效）：清场后必须 `wait ≥500ms` 再摆靶 / 读基线，**不要**在同一 tick 里「清场 + 摆靶」。
- 用难度切换法时**必须切回原难度**（`easy`），否则会改变敌对生物伤害与刷新行为，污染后续用例。

### 5. 测试后收尾（Post-Test Teardown：关闭测试端 + 清理旧存档）— 必须遵守

> **2026-09-17 用户规则**：测试任务完成后**关闭测试端**并**清理旧存档数据**，避免游戏进程长时间驻留。

```bash
# 标准收尾（分步路线的必做动作）
bash scripts/test/win/mt.sh --version <版本> --phase stop --purge-saves

# 其它直调（实现层，注意二者不是同一套实现）
python scripts/test/mt_cleanup.py status                    # 只看残留：0=干净 / 1=有残留 / 11=无法枚举（Windows 缺失）
bash scripts/test/win/stop.sh --all --purge-saves           # 各线全收（--version 与 --all 互斥）
```

- **全流程**（`mt.sh --allow-auto`，不带 `--phase`）**已自动收尾**：每个版本跑完都会 `mt_phase_stop`（`scripts/test/win/mt.sh:308`），最终统一走 `win/stop.sh`。**没有**额外的退出钩子层 —— `mt.sh:228` 明写「P1 简化点：不做全局 `--run-timeout` 预算、不做退出清理」，`trap` 只退编排层、**不动游戏进程**。
- **分步执行**（`--phase launch` / `--phase cases` …）：单阶段默认**不**清理（客户端要跨阶段存活），故**最后一次读数之后必须显式跑收尾命令** —— 这是硬性纪律，不是建议。
- **清理范围**（只动 `run/<子项目名>/` 内的世界目录，绝不碰 run 之外，也绝不碰种子包 `scripts/test/resources/testworld-seed-<版本>.zip`）：① `run/<子项目名>/saves/<世界名>`（客户端读取位置）；② `run/<子项目名>/<世界名>`（服务端生成世界的中间位置）；③ `run/<子项目名>/saves/` 下其它含 `level.dat` 的历史遗留世界（逐个回显后删除）。fabric 线另有 `fabric-1.20.1/run/<client|server>` 双侧目录。删除结果回显 `PURGE: removed <N>` / `PURGE: would-remove`（`--dry-run`）；python 手工链路（`mt_cleanup.py --purge-saves`）另打 `MT_CLEANUP_SAVES: PURGED <N>` / `KEPT`。
- **为什么删得起**：与阶段 E「每次开新的自动化测试都必须重建世界」同源 —— 旧存档本来就必须重建，留着只会掩盖「忘了跑 env 世界重建」，还白占磁盘。
- ⚠️ **两阶段/重登类用例（`CHIP-RELOG-*`）中途的 stop 禁止加 `--purge-saves`**：那类流程是 `saveall` → `stop`（**保留存档**）→ `launch` 读回，删了就没得读。故 `--phase stop` **默认不清理**，只有显式 `--purge-saves` 才清。
- **失败取证标记（契约缺口，已知）**：`.mt_keep_alive` 的「只提示不执行」语义**目前只在 `mt_preflight.py` 与 `mt_cleanup.py` 里成立** —— 前置检查看见标记会判 FAIL 并给出原因，python 收停会 SKIP；但**显式 `--phase stop` 走的是 `win/stop.sh`，它不读标记、也不终止进程**（只打印 `MT_STOP: PENDING pid=…`；`--force` 接受但 no-op）。⇒ 需要保留现场时**不要**跑 `--phase stop`，改用 `python scripts/test/mt_cleanup.py run --version <V>`；取证完再按 stop → Agent 终止 → `--verify` 释放。
- **不要在测试任务之间留着客户端**：进入世界后若长时间不再读数，进程会一直驻留（占内存/显卡，且下一次 launch 的前置检查可能因此中止）。这与「前置检查自动收停遗留进程」是两道互补保险，不能互相替代。
- **收停是「交棒 + 复核」而非同步杀**：`win/stop.sh` 只打印 `MT_STOP: PENDING pid=…`；Agent 用 windows MCP 终止后，再跑一次 `--phase stop` 复核三端口无 LISTENING 且无匹配 `jps -lvm` 行（`mt.sh` 不接受 `--verify`，2026-11-12 实测）；`mt_cleanup.py` 仍以 `SETTLE_SECONDS = 20.0`（步长 0.5）观测进程表。
- **收停范围覆盖「专用服务端 / 数据生成 / run 任务包装器」**：判据有**两套实现**（不共用一个单点）—— bash 侧 `scripts/test/win/lib/common.sh:259-279` 的 `mt_cmdline_matches_version`（命令行含 `:<子项目>:` 或 `run/<子项目名>` / `run\<v>`，fabric 另加 `run*client|server` 兜底）；python 侧 `scripts/test/lib/mt_compat.py:742-790` 的 `test_client_process` / `test_pipeline_process`（窗口标题含版本号，或 fabric `devlaunchinjector` / `KnotClient`，加 `gradle-wrapper.jar` + 运行入口）。⚠️ **只认 `run` 家族选择器** —— `:neoforge-1.21.1:build` 之类的构建任务不属于测试流程，**绝不能杀**（构建中途被收停会毁产物）。

### 6. 工具链（`scripts/test/`；脚本入库，仅 `mt.conf`、`reports/*`、`cases/.mt_*` 为本地忽略的运行时产物）

#### 6.1 三层分工（2026-11-04 定稿）

| 层 | 位置 | 职责 | 现行实现 |
|---|---|---|---|
| 编排层 | `scripts/test/win/mt.sh` | 唯一入口：阶段路由、版本顺序与门控、批量闸门、退出码归一、`--allow-auto` | **bash 原生** |
| 阶段层 | `scripts/test/win/{env,build,launch,stop,live}.sh` + `lib/{common,phases,fabric}.sh` | 装模组 / 建世界 / 起客户端 / 等就绪 / 收停 / fabric 双目录与实机批次编排 | **bash 原生** |
| 能力层 | `scripts/test/mt_*.py` + `scripts/test/lib/mt_*.py` | 前置检查、构建守护、注入、断言、用例执行、截图、报告、清理、条目生成 | **python 原生** |

> 与旧 shell 台的关系：机器行、退出码、开关面**逐字对齐**；唯一差异是「能力缺口记 BLOCKED(11)」——`--channel native`（窗口定位 / user32 合成输入）随 旧 shell 资产删除而失效，见 6.2 与第 9 节。

#### 6.2 脚本职责（现行实现）

| 脚本 | 语言 | 职责 | 不做什么 |
|---|---|---|---|
| `scripts/test/win/mt.sh` | bash | **唯一入口**：阶段编排、版本顺序与门控、结果汇总、批量闸门 | 不含任何断言逻辑 |
| `scripts/test/win/lib/phases.sh` | bash | 阶段实现与委托表；`cases` 阶段对 fabric 走 bash 原生解析，其余委托 `lib/mt_case.py` | 不定义条目 schema |
| `scripts/test/win/lib/common.sh` | bash | 机器行 / 退出码常量 / 进程与端口判据 / 收停（`mt_winstop()`）/ 窗口化强制 | 无流程决策 |
| `scripts/test/win/lib/fabric.sh` | bash | fabric 线双 run 目录（`--side client|server`）、Loom 内嵌件补齐、Sodium 条件依赖开关 | 不碰其它线 |
| `scripts/test/win/{env,launch,stop,live}.sh` | bash | 阶段 E / L / D / 实机批次编排 | 不做断言 |
| `scripts/test/mt_preflight.py` | python | 前置检查（分支/输入法/遗留进程/模组来源/Gradle 包装器/兼容栈/可写性/前置库配对） | 不启动游戏进程 |
| `scripts/test/mt_env.py` / `win/env.sh` | python + bash | `mods` 装兼容模组（含渲染栈与光影）/ `world` 重建世界（含 NBT 改写）/ `shaders` / `debug` | 不做功能断言 |
| `scripts/test/win/launch.sh` | bash | 起 `runClient`、轮询就绪（AutoJS 探活为主、日志 marker 兜底）、兼容栈信号输出 | 不定义测试条目（**没有** `mt_launch.py`，launch 全在 bash） |
| `scripts/test/mt_inject.py` | python | 输入注入（`--hold-ms` 长按语义；注入前把目标窗口线程切 en-US） | 不做断言 |
| `scripts/test/lib/mt_ime.py` | python | 输入法：列出布局、校验 en-US 可用、按窗口线程切换（`list` / `selftest` / `status`） | 不改系统全局默认输入法 |
| `scripts/test/mt_cleanup.py` | python | 手工收停链路：收停本流程进程 + `gradlew --stop`，**尊重失败取证标记**、`--force` 才清标记 | ⚠️ **无编排层调用方**（`--phase stop` 走 `win/stop.sh`）；不要把「它没被调用」误读成「没有收停」 |
| `scripts/test/mt_capture.py` | python | 截图采集 + 世代登记；`list` / `prune` | 不判定像素内容 |
| `scripts/test/mt_assert.py` | python | 断言引擎：增量日志标记、反向断言、崩溃、KubeJS、Mixin | 不发起动作、不做视觉判定 |
| `scripts/test/lib/mt_case.py` | python | 条目执行器（封闭原语）+ schema 校验（`validate` / `audit` / `run`） | 不生成条目、不做视觉判定 |
| `scripts/test/mt_gen_case.py` | python | 条目生成器（子技能）：三态输入 → 条目文件 | 不执行、不启动游戏 |
| `scripts/test/mt_report.py` | python | 证据收集、单版本报告、版本结论汇总（`mark` / `collect` / `summary`） | 不替代人工判断 |
| `scripts/test/lib/mt_autojs.py` | python | AutoJS MCP 客户端：TCP→`initialize`→`tools/call status` 三段探活；`eval_js`（自动 `JSON.stringify` / `!!()`）；HTTP 4xx 自动重握手一次 | 不承载业务断言（`eval_js` / `await_state` / `mcp_status` 是 `mt_case.py` 的**用例原语**，不是本模块方法） |
| `scripts/test/lib/mt_channel.py` / `mt_compat.py` / `mt_paths.py` / `mt_ps.py` | python | 通道选择、兼容栈信号、路径与进程标记单点、进程/窗口原语 | 不含流程逻辑 |
| `scripts/test/mt.conf` | — | 机器本地路径（整合包 mods 源）；**不含解释器项**（`MT_PYTHON` / `MT_NODE` 已随迁移作废） | 不含流程逻辑 |
| `scripts/test/TESTING-SPEC.md` | — | 测试条目 schema 规范 | 不含流程逻辑 |

**已退役 / 无替代（2026-11-05 用户裁决「直接退役，后续按需求另写」）**：变更分级自查、看门狗、加载器门槛独立脚本、`ChipCommon` 模块、松散引用修复脚本 —— 旧 shell 实现已删除，**当前无等价物**；需要时按新需求重写为 python，不在本章承诺。

#### 6.3 调用顺序

```
mt.sh
 ├─ python scripts/test/mt_preflight.py --version <v>|--all ... 前置检查（失败即中止，退出码 10）
 └─ for 版本 in 1.21.1 → 1.20.1 → 26.1.2 → fabric-1.20.1:   （1.20.1 受 1.21.1 门控）
     ├─ win/env.sh       --version <v> ....... 装模组 / 重建世界（python mt_env.py 实现）
     ├─ win/mt.sh --version <v> --phase build .. gradlew :<子项目>:classes + 产物校验
     ├─ win/launch.sh    --version <v> ...... 起 runClient + 等就绪 + 进世界 + 清场
     ├─ lib/mt_case.py   run --run-dir … .... 逐条执行（内调 mt_inject.py / mt_assert.py；截图原语当前 BLOCKED）
     ├─ mt_report.py     collect --version <v> --verdict <PASS|FAIL>
     ├─ win/stop.sh      --version <v> --purge-saves ... 收停（与 cleanup 不共用实现）
 ├─ python scripts/test/mt_report.py summary ... 各版本结论 + 综合结论
 └─ （无退出钩子：trap 只退编排层，游戏进程由各版本 stop 阶段收）
```

> 收停有两套**独立**实现：`win/stop.sh` 是编排链路上的唯一入口（阶段 D 与全流程收尾都用它），`mt_cleanup.py run` 是**手工链路**（尊重失败取证标记，无调用方）。两者不共用代码，改动时**必须两边都看**。

#### 6.4 契约：机器行 / 退出码 / 编码与行尾

- **机器行是一等接口**：报告、断言、对外汇报都只认 `MT_*` / `WIN_*` / `AP_*` 机器行，**不解析人类可读叙述**。新增机器行必须写进本节表格与 `TESTING-SPEC.md`。
- **退出码单一来源**：`scripts/test/win/lib/common.sh` 与 `scripts/test/lib/mt_paths.py` 常量；python 侧不得自定义新码。
- **编码**：Windows 下一律 `PYTHONIOENCODING=utf-8` 跑 python 脚本（本机默认 cp936 会把中文写成 GBK）；bash 侧输出 UTF-8 无 BOM。
- **行尾**：`scripts/test` 下 `.sh` / `.py` 一律 **LF**；`run/<子项目名>` 内的日志与配置保持游戏自己的口径（`options.txt` 等为 LF，`server.properties` 按生成器写出），不要手工改行尾「对齐」。
- **路径**：一律用仓库相对路径进脚本；脚本内部换算绝对路径走 `scripts/test/lib/mt_paths.py`（唯一路径来源）。**不要**在命令里手写 `D:\` / `/mnt/d/` 前缀 —— 双宿主（Windows MSYS2 / 原生 Linux）都要能跑。

#### 6.5 收停、清理与端口互斥

自动化测试最容易留下的后患是**残留进程**：dev 客户端没关、Gradle 守护一直挂着，下一次运行就撞上前置检查的「遗留进程」。现行实现有两条**互不共用代码**的收停路径：

| 路径 | 入口 | 何时用 | 行为 |
|---|---|---|---|
| **编排链路（唯一自动路径）** | `scripts/test/win/stop.sh`（`--phase stop` 与全流程收尾都走它，`mt.sh:208` / `:308`） | 每轮结束、全流程收尾 | 用 `jps -lvm` + pidfile + 三端口发现本流程进程 → 打印 `MT_STOP: PENDING pid=…`（不终止） → 由 Agent 用 `ops_bash` 的 `taskkill /F /PID <pid>` 终止 → `--verify` 复核 `MT_STOP: OK` → `--purge-saves` 清存档 → `--stop-daemon` 停守护；打 `MT_STOP: …` / `PURGE: …` |
| **手工链路** | `python scripts/test/mt_cleanup.py status\|run` | 需要「尊重失败取证标记」或只想看残留时 | 读 `cases/.mt_keep_alive-<版本>`（存在即 SKIP 并保留现场）、`--force` 才清标记、固定 `SETTLE_SECONDS = 20.0` 复核；打 `MT_CLEANUP*` |

⚠️ **没有全局退出钩子**：`mt.sh:228` 明确写着「P1 简化点：不做全局 `--run-timeout` 预算、不做退出清理」，`trap` 只退编排层、**不动游戏进程**。⇒ 分步执行（`--phase launch` / `--phase cases`）时**最后一次读数之后必须自己跑收停命令**，这是硬纪律。

⚠️ **`.mt_keep_alive` 与 `--force` 在 bash 链路是失效的**（已知契约缺口）：`scripts/test/win/**` 里没有任何读取点，`stop.sh --force` 只赋值不分支，`phases.sh:304-306` 还会打印 `MT_INFO: STOP: --force 在 bash 侧是 no-op`。需要保留现场时**不要**跑 `--phase stop`，改用 `mt_cleanup.py run --version <V>`。

**端口互斥（必须遵守）**：

- AutoJS 端点 **`25585`** 在测试台脚本里是**硬编码**的（`scripts/test/win/lib/common.sh:433-437`，可被 `MT_AUTOJS_ENDPOINT` 或 `mt.conf` 覆盖）⇒ **同一时刻只能有一条线占着它**。
- **`25585` / `25565` 被占用时绝不能 launch**：注入会打进别人那台游戏，产生**跨线污染的假绿**（结论看似通过，实际测的是另一个版本）。launch 前置必须记 `BLOCKED(11)` 而不是重试。
- fabric-1.20.1 还有**第三个端口**：RCON `127.0.0.1:25575`（口令 `astralft`，`scripts/test/win/lib/fabric.sh:16-17`）—— 该线**默认走 RCON 注入**，AutoJS 是条件依赖（`--enable-autojs` 才注入）。
- 每轮结束必须 `mt.sh --version <线> --phase stop --purge-saves` 放端口；启动前可 `python scripts/test/mt_cleanup.py status` 自查。
- 看端口：`bash -c "netstat -ano | grep -E ':25585|:25565|:25575'"`（MSYS2 自带 netstat）。

### 7. 阶段 P — 前置检查

**前置条件**：无（本阶段自行校验环境）。

```bash
# 全流程时自动执行；单独执行：
python scripts/test/mt_preflight.py --version 1.21.1
python scripts/test/mt_preflight.py --all --channel autojs
```

**检查项（条目名与顺序写死在 `scripts/test/mt_preflight.py:483-493`）**：**5 个全局项** + **每个版本 4 项** ⇒ 单版本 **9 项**、`--all`（各线）**21 项**。

| 范围 | 项 | 判定 |
|---|---|---|
| 全局 | `分支` | `git rev-parse --abbrev-ref HEAD`；非发布线只 **WARN 不拦停** |
| 全局 | `输入法` | **仅 native 通道实质检查**（`mt_ime.langid_of_thread` + en-US 可用性）；`autojs` 通道直接 OK |
| 全局 | `AutoJS 通道` | 端点 health / 工具面 / 逐线 jar 与 provenance sha256（`MT_PREFLIGHT_AUTOJS: <STATE>`） |
| 全局 | `模组来源` | 转调 `tools/check_mod_sources.py` 并解析 `MOD_SOURCE_GATE:` 行；闸门不复制逻辑 |
| 全局 | `Gradle 包装器` | `os.path.isfile(<root>/gradlew)` |
| 每版本 | `遗留进程 <v>` | 枚举 + 本流程判据；命中后**先自动收停**（`mc.stop_version_processes(…, quiet=True)`，回显「自动收停中…」；存在失败取证标记时按设计保留现场不动），**收停后仍残留**才 **FAIL 并列 PID + 给 `--phase stop` 建议**；收停成功判 OK 并回显「已自动收停 N 个」 |
| 每版本 | `兼容栈 <v>` | 读该线依赖区间 / 加载器门槛 |
| 每版本 | `run 可写 <v>` | 目标 run 目录可写性探测 |
| 每版本 | `前置库配对 <v>` | `gradle.properties` 的库引脚与配对规则（`run/<子项目名>/mods` 内 `starengine-*.jar` 必须恰 1 份且版本后缀一致；**缺 jar 放行**、**版本不一致 FAIL**） |

**输出与三态优先级**：每项一行 `  [OK  ] <名字>: <详情>`（`mark` 只有 `OK  ` / `WARN` / `FAIL` / `BLOCKED` 四态）；末行三选一 —— `MT_PREFLIGHT: FAIL — n 项不满足`（exit **10**）→ `MT_PREFLIGHT: BLOCKED — n 项能力缺失`（exit **11**）→ `MT_PREFLIGHT: OK — n 项全部满足`（exit 0）；WARN 不阻塞。

**能力缺失不得伪装 PASS**：枚举不了进程（非 Windows 分支缺失）、跑不了模组来源闸门、探不到 AutoJS 端点 —— 一律记 BLOCKED(11)，**绝不**静默跳过或当 0 个进程。

**失败处理**（输出即中止，**不触达游戏**；前置失败不计功能缺陷）：

| 失败项 | 处理 |
|---|---|
| 分支（仅 WARN） | 无需处理：任何分支都可运行，报告按实际分支名标注 |
| 输入法（native 通道） | 在 Windows「语言和区域」安装英语(美国)键盘（**只需可用**，不必设为当前输入法）；autojs 通道此项恒 OK |
| 遗留进程（**自动收停后仍残留**） | 按回显 PID 跑 `mt.sh --version <V> --phase stop`；`RESIDUAL` 仍在则查权限（收停失败多为权限受限或进程枚举被挡） |
| 遗留进程 + 失败取证标记 | 该标记会让判定带原因 FAIL：确认取证已完成后 `mt_cleanup.py run --version <V> --force` 释放 |
| 模组来源闸门 | 按 `tools/check_mod_sources.py` 的回显修正来源（整合包 mods 目录口径） |
| 兼容栈 / run 可写 | 检查 `mt.conf` 指向的整合包与磁盘权限 |
| 前置库配对 | 按回显的期望版本号重新部署 `run/<子项目名>/mods` 内的库 jar，或把 `gradle.properties` 的引脚订正 |

#### 7.1 阶段 B — 构建

**前置条件**：阶段 P 通过。**实际动作**：`cmd //c gradlew.bat :<子项目>:classes`（`scripts/test/win/lib/phases.sh:232-252`）—— 是**编译校验**，不是打 jar；出包要另外跑 `./gradlew build`。

```bash
bash scripts/test/win/mt.sh --version 1.21.1 --phase build [--dry-run]
```

**预期结果**：`MT_BUILD: OK`。**失败处理**：`MT_BUILD: FAIL` → 打印末 15 行日志并以退出码 `2` 中止（编排层错误，不是产品结论）；失败则回滚版本号、不提交（依〈新版本发布流程〉）。

#### 7.2 阶段 E — 环境装配

**前置条件**：阶段 B 通过。

```bash
bash scripts/test/win/mt.sh --version 1.21.1 --phase env
bash scripts/test/win/env.sh                 # 直调：不给 --version = 各线全查（18 组检查，末行 ENV_RESULT: OK|WARN|FAIL）
python scripts/test/mt_env.py world --version 1.20.1 --timeout 900   # 大世界易超时，直调并放长预算
python scripts/test/mt_env.py mods  --version 1.21.1                  # 只查模组就位
```

**预期结果**：`MT_MODS: OK` 与 `MT_WORLD: OK — …`（两条世界规则须在行内回显）。

**行为要点（必须遵守）**：

- **模组就位判据已改口径**：`mt_env.py mods` 不再「下载安装」，而是**检查要求的 jar 是否已就位**，缺即 `BLOCKED(11)`（原 旧 shell 的 `Install-*` 安装器**未复原**）。渲染栈 / 光影包 / 优化模组 / 史莱姆压制 / AutoJS 的落位改由**各线 `build.gradle` 与人工投放**保证；缺件请按回显补齐，不要指望工具链替你下载。
- **兼容栈（渲染）**：1.21.1 走 Sodium + Iris + ModernFix；26.1.2 走 Sodium `mc26.1.2-0.9.2-neoforge` + Iris + 光影包；fabric-1.20.1 走 `build.gradle` 的条件依赖（Sodium / Iris / Indium，`MT_TEST_SODIUM=false` 可关，Loom 内嵌件缺失按 6.2 的 `fabric.sh` 补齐）；1.20.1 的 dev run **不装** Embeddium / Oculus（mixin refmap 在 MDG mojmap 命名下无法解析 ⇒ Mixin apply failed），渲染兼容性属**生产环境人工验证项**。
- **光影包必须就位**：`ComplementaryReimagined_r5.9.3.zip` 落位 `run/<子项目名>/shaderpacks/`（fabric 为 `fabric-1.20.1/run/client/shaderpacks/`），可用 `python tools/fetch_shaderpacks.py --all-lines` 补齐（机器行 `SHADERPACK: OK|NEED|FAIL`）。**26.1.2 起不再由工具链强制写 `enableShaders`**：只写 `shaderPack`，开/关由测试自行决定，未启用时 `SHADERS=disabled` 属正常；需要时 `mt_env.py shaders --version 26.1.2 --state on`。
- **世界重建**：删除旧存档 → 写 `server.properties`（超平坦 / 创造 / `allow-cheats` / `max-players=2`）→ 取消失焦暂停 → 生成世界（默认 180 秒上限，`--timeout` 放长）→ 停服 → 迁移到 `run/<子项目名>/saves/testworld` → **原生 NBT 改写 `level.dat`**。
- **测试世界规则（必须，两条都要满足）**：① `Data.allowCommands=1`（TAG_Byte，单人存档的「允许命令」由它决定）；② **`Data.GameRules.keepInventory="true"`（TAG_String）** —— 用例会主动击杀/被击杀，死亡掉物会污染背包基线与世界实体。NBT 键**大小写敏感**。任一写不进时 `MT_WORLD: BLOCKED` 并退出 `11`，**不得**带缺规则的存档继续跑。
- **`mobGriefing=false` / `doFireTick`（2026-09-19 复核登记，仍待裁决）**：该风险（会接近并自爆的苦力怕 / 雷击点火蔓延）现由 **noai 硬闸门**（launch 要求 128 格内 `mobs == noai`）与用例自带取证前清理覆盖；「补执行方」还是「改措辞」待用户裁决。
- **1.20.1 优先走种子快恢复**：`scripts/test/resources/testworld-seed-1.20.1.zip` 存在时直接解压恢复（恢复后同样强制写入上面两条规则），规避 dev 世界生成的渲染栈崩溃。
- **强制规则**：每次开新的自动化测试都必须重建世界，不接受复用上一轮存档。

#### 7.3 阶段 L — 启动与就绪

**前置条件**：阶段 E 通过（`run/<子项目名>/saves/testworld/level.dat` 存在）。

```bash
bash scripts/test/win/mt.sh   --version 1.21.1 --phase launch --timeout 600
bash scripts/test/win/launch.sh --version 1.21.1 --launch-mode bg --timeout 600 --quickplay testworld
bash scripts/test/win/launch.sh --version fabric-1.20.1 --side client --enable-autojs
```

| 开关 | 默认 | 说明 |
|---|---|---|
| `--version <v>` | **必填** | 缺即 `exit 2` |
| `--timeout <sec>` | `MT_LAUNCH_READY_TIMEOUT_SEC` 或 **600** | 等 AutoJS 客户端就绪的预算 |
| `--wait-world <sec>` | `MT_LAUNCH_WAIT_WORLD_SEC` 或 0 | 进世界后的额外等待 |
| `--quickplay <世界>` / `--no-quickplay` | `testworld` | 直进测试世界 |
| `--launch-mode bg\|start` | `bg` | 后台脱离式启动（**不要**用等待整棵进程树的方式） |
| `--side client\|server` | 仅 fabric | 双 run 目录 |
| `--enable-autojs` / `--disable-autojs` | 仅 fabric | 追加 `-PautojsTestMod=1` |
| `--kill-on-timeout` / `--log-dir <dir>` / `--dry-run` | 关 / `$WIN_DIR/logs` / — | 见 `launch.sh:99-109` |

**预期结果**：`MT_LAUNCH: OK (NNs)`。**就绪判据是三段式探活**：`initialize` → `notifications/initialized` → `tools/call status`，并要求客户端侧 `available=true`（`scripts/test/win/lib/common.sh:533-579`、`launch.sh:475`）；日志 marker（ModernFix 的 `Total time to load game and open world was`）**只在**无 AutoJS jar 或 `MT_ALLOW_NO_AUTOJS=1` 时兜底。崩溃报告或进程退出即判失败。pidfile 落 `run/<子项目名>/win-run.pid`。

**进入世界后同阶段完成**：输出兼容栈信号（1.21.1 `SODIUM_LOADED` / `IRIS_LOADED`；26.1.2 另加 `KUBEJS_LOADED` / `SHADERS=` / `SHADERPACK_LOADED=`；1.20.1 dev run 预期 `EMBEDDIUM_LOADED=false`；fabric 另加 `SODIUM_LOADED` / `IRIS_LOADED`）。

**测试前清场（不再自动）**：旧 shell 台的 `--no-preclean` 与 `MT_PRECLEAN:` **在 bash 编排里不存在**（`scripts/test/win` 全无 preclean 字样）。清场当作**用例 setup 动作**（见第 4 节），别等 launch 替你做。

**窗口搬移规则已全局移除（2026-09-17 用户裁决）**：不再把客户端搬到第二屏、不再固定 1920x1080，日志里不再有 `MT_WINDOW:` 读数。**禁止把该规则（含「默认搬到第二屏」的隐式默认）加回来。** 需要窗口矩形的工具（截图裁剪 / 注入坐标映射）继续用保留下来的窗口定位原语（`mt_capture.py --hwnd`、`mt_inject.py --hwnd`）。

**能力缺口（必须明示）**：`--channel native` 随 旧 shell 资产删除而失效 —— NeoForge/Forge 各线在 launch 阶段直接 `BLOCKED(11)` 并打印原因（`phases.sh:266-272`）；⚠️ **fabric-1.20.1 不受这段拦截**（`phases.sh:260-263` 提前 `return` 到 `mt_fab_phase_launch`，`fabric.sh` 内无 channel 分支）⇒ 该线传 `--channel native` 会**静默按 fabric 自身链路启动**，不要以为它被拦住了。另：**编排层 `mt.sh` 只接受 `autojs|native`**（`mt.sh:107-110`，传 `kubejs` 直接 `MT_ERROR` + exit 2）；`kubejs` 只在阶段 `cases` 由 `phases.sh:344-348` 透传给用例执行器（legacy 通道），详见第 12 节。

**失败处理**：`MT_LAUNCH: BLOCKED`（未在时限内就绪）→ 查 `run/<子项目名>/win-run.log` 末 30 行，退出码 `11`；检测到崩溃报告 → 退出码 `2`，进 `crash-reports` 定位。

> **快照点与断言窗口**：阶段 L 成功后记 `latest.log` / `debug.log` / `kubejs/server.log` 的**字节游标**与 crash 基线并冻结为 `launch_offsets`；阶段 C 的**每条用例开始**再刷新 `case` 窗口 ⇒ 断言窗口是「自本用例起」，而不是「自 launch 起」（旧写法会让前序用例把断言喂饱 ⇒ 假 PASS，实测命中数随用例递增 14→28→…→126）。用例可用 `assert.scope` 显式切换：`case`（缺省）/ `launch` / `whole`；非法值在 `validate` 阶段即被拦下。**`mixin` 断言固定读 launch 窗口**（跟随 case 会退化成恒真），`crash` 基线亦随每条用例刷新。⚠️ **反向断言注意**：`absent` 收窄后只检测本用例窗口 —— 凡「文本不是本用例产生」（尤其启动/数据包解码期文本）的反向断言**必须显式写 `scope: whole`**，否则会静默丢掉启动期覆盖。

### 8. 全局测试规则（测试环境硬性要求，2026-09-17 用户裁决）— 必须遵守

> 本节规则对所有登记版本同时生效；任一条不满足时该轮测试**无效**（`MT_MODS: BLOCKED` / `MT_LAUNCH: ERROR`），**禁止**静默降级或手工绕过。

1. **测试环境必须装齐「反干扰 + 优化 + 探针宿主」三类模组**（jar 由 `build.gradle` 与人手投放保证，`mt_env.py mods` 只校验就位）：
   - **史莱姆压制（硬闸门）**：`superflat-world-no-slimes` + 其 required 前置 `collective`。超平坦世界 y<40 处处是史莱姆区块（实测同一位置 128 格内 103 只）⇒ 会污染实体类读数。**1.20.1 例外**：由 `forge-1.20.1/build.gradle` 的 `modImplementation` 提供，**不得**再放进 `run/forge-1.20.1/mods`（会被判重复模组）。判据 = latest.log 已加载模组清单行里的 modId（**版本相关**）：NeoForge 线取 `显示名 版本 (modId)`；**Forge 线没有括号清单行**，改取 `logs/debug.log` 的 `Found valid mod file … with {modId} mods - versions {…}`（沿用括号判据会把已装载判成缺失）。缺则 `MT_LAUNCH: ERROR`。
   - **优化类（兼容性验证对象）**：`FerriteCore`（26.1.2 另有 `ModernFix`）按现行引脚装，坐标一律 Modrinth Maven、版本 id 钉死；launch 回显 `FERRITECORE_LOADED` / `MODERNFIX_LOADED` / `IMMEDIATELYFAST_LOADED`（缺装载只 WARN，但要看得见）。**`ImmediatelyFast` 在 1.20.1 的 forge 线装不了** —— 上游硬冲突：IF 1.20.1 构建 `IrisCompat.init()` 第 0 条指令就 `Class.forName("net.coderbot.iris.vertices.ImmediateState")`（Iris 1.6 包名），而该线光影加载器 Oculus 基于 Iris 1.7+ ⇒ 构造期 `ClassNotFoundException` 直接终止客户端。**fabric-1.20.1 例外**：改用 Iris 1.7.6 + ImmediatelyFast 1.5.5（同族 API 已对齐），可正常装载。
   - **探针宿主**：`KubeJS` + `Rhino`（NeoForge 线另加 `Architectury API`）。**AutoJS 通道自带 Rhino 内核、不需要 KubeJS**；但 legacy `kubejs` 通道与 `/astralprobe` 命令仍依赖它 —— 缺 KubeJS ⇒ legacy 断言 `BLOCKED`、`/astralprobe` 不存在。
   - **查看类（2026-09-19 用户要求）**：`JEI` + `Jade` 各线全装，**均为测试环境依赖、不进发货产物**，一律走各线 `build.gradle`：neo 线用 `implementation`，**`forge-1.20.1` 必须用 `modImplementation`**（LegacyForge 需解析期重映射，直接塞原版坐标系 jar 会崩）。坐标与版本**必须与整合包内现有 jar 同版**。Jade 两侧均 `optional` ⇒ 不属「纯客户端模组」，**不需要**进世界生成期移出名单；两者都**不是**硬前置，**禁止**写进 `mods.toml` / `neoforge.mods.toml` 依赖段，也**不得**纳入加载器门槛用例。
2. **光影包必须就位且默认启用**（26.1.2 起例外，见 7.2）：路径按版本取 —— Iris 线 = `config/iris.properties`，**1.20.1 的 Oculus = `config/oculus.properties`**（该线根本没有 `iris.properties`）。launch 回显 `SHADERS=enabled pack=…` + `SHADERPACK_LOADED=true`（**版本相关**：1.20.1/1.21.1 读 latest.log 的 `Using shaderpack:` 行，⚠️ 该行**出现在进入世界之后**，必须放在已进世界的闸门里判；26.1.2 读 `config/iris.properties` 的 `enableShaders`）。需要「关光影冷启动」的用例必须自己显式 `mt_env.py shaders --state off`，不依赖默认值。
3. **禁止游戏失焦打开 ESC 菜单**（2026-09-17 用户裁决）：launch 在**每次冷启动之前**强制把 `run/<子项目名>/options.txt` 的 `pauseOnLostFocus` 写成 `false` 并回显 `PAUSE_LOCK: on` —— 失焦暂停会让后台注入与截图全部失效，还会把暂停菜单顶在画面上。统一入口：`python scripts/test/mt_env.py debug --version <V> [--pause-lock on|off|status] [--shaders on|off|status] [--keybinds status|repair]`。**据本条删除测试流程里不必要的 Esc 按键**：注入器在「pause-lock 生效 + `--no-esc`」时一律跳过；只有真要清空容器/聊天界面时才去掉 `--no-esc`。
4. **游戏进程捕获/等待时长必须严格受控**：所有等待都有硬上限且**必须回显耗时**，禁止无限等待 ——

   | 环节 | 硬上限 | 回显 |
   |---|---|---|
   | 进入世界就绪（launch） | **600s**（`--timeout` / `MT_LAUNCH_READY_TIMEOUT_SEC`） | `MT_LAUNCH: OK (NNs)` |
   | 单条用例 | `--case-timeout`，编排层缺省 **600s**（`MT_CASE_TIMEOUT_SEC`，`phases.sh:326-349`） | `MT_CASE_RESULT: … = TIMEOUT` 后继续下一条 |
   | 单阶段 / 全局预算 | **编排层未实现**（`--run-timeout`、`MT_<阶段>_TIMEOUT_SEC` 命中即 `MT_ERROR` + `exit 2`，`mt.sh:86-88`、`:228`） | 分步执行 + 外层作业超时自己兜 |

   ⚠️ **调用方约定**：长驻阶段（launch）若被外层管道捕获必须改成文件重定向 —— 否则整条链路要等长驻子进程放开 stdout 句柄，表现为「launch 早已 `MT_LAUNCH: OK`，命令行却迟迟不返回」。
5. **注入按键语义依赖的绑定不得漂移（潜行/冲刺不变量，2026-09-19 实测踩坑）**：工具链以**真实按键注入**表达语义（右键 + 潜行 ⇒ 真实 `SendInput(LEFT SHIFT)`），而游戏侧读的是 `options.keyShift`（潜行）**当前绑定** —— 两者只有在绑定未改动时才等价。实测 `run/neoforge-1.21.1/options.txt` 的 sneak/sprint 被换绑后，「右键 + 潜行 = 取消」的用例注入的 LEFT SHIFT 被当成**冲刺** ⇒ 客户端一直走「右键 = 自用提示」分支，断言**稳定失败**，而绑定未变的 1.20.1 同一用例全绿 —— 是**环境漂移**而非被测代码缺陷。处置：env 阶段幂等修回并回显 `MT_KEYBINDS: OK` / `MT_KEYBINDS: REPAIRED <旧值→新值>`。**禁止**把「shift/潜行类用例失败」先归因于被测代码。
6. **瞬间效果（instant mob effect）在「下一 tick」结算 —— 涉及治疗的判据必须延后读数（2026-09-19 实测确立）**：`MobEffects.HEAL` 经 `LivingEntity#addEffect` **只把实例放进 `activeEffects`**，真正回血发生在**下一 tick**（`MobEffectInstance#tick → MobEffect#applyEffectTick`）。⇒ 同一 tick 读 `getHealth()` **必然读到旧值**，会把「瞬间治疗已生效」写成假 FAIL。**口径**：凡判据依赖「一次性回血 / 瞬间治疗效果」，读数一律排到 **≥1 tick 之后**（本仓先例 = 探针的 `AP_<tag>_AFTER:delay=2:` 行，由 `ServerEvents.tick` 回调落 latest.log）。同一类坑的另一面：**不要用「按类型搜索取靶」** —— 实机两轮实测该匹配不可靠（取到过施放者自己、`minecraft:spider` 一条也匹配不到），取靶应由 setup 命令**发布句柄**、判据只读句柄。

### 9. 阶段 C — 测试条目

**前置条件**：阶段 L 通过（客户端已进世界、读数通道就绪）。

```bash
bash scripts/test/win/mt.sh --version 1.21.1 --phase cases --case scripts/test/cases/X-1.21.1.json
# 直调用例执行器（--run-dir 必填；编排层会自动补 --version / --case-timeout / --run-dir）
python scripts/test/lib/mt_case.py run --version 1.21.1 --run-dir run/neoforge-1.21.1 --case <id|path> --channel autojs
python scripts/test/lib/mt_case.py validate --cases-dir scripts/test/cases    # 只校验，不执行
python scripts/test/lib/mt_case.py audit  --cases-dir scripts/test/cases      # 清单 + 判定率
```

**机器行**：每条开始 `MT_CASE_BEGIN: <case_id> (channel=…)`，结束 `MT_CASE_RESULT: <case_id> = PASS|FAIL|BLOCKED|TIMEOUT`（取值域由 `mt_case.py:811-813` 逐字对齐，**另起** `MT_CASE_DETAIL:` / `MT_CASE_WARN:` / `MT_CHANNEL: delegated_count=N` 不混入结果行）；全部结束时 `MT_CASE_SUMMARY: total=N pass=N nonpass=N`。fabric-1.20.1 走 bash 原生解析，另打 `MT_CASE_RCON:` / `MT_CASE_LOG:` / `MT_CASES: total=… ok=… fail=… blocked=…`。

**单条失败不终止后续**（条目相互独立）。

**动作原语（封闭集，`mt_case.py:57-72`；写错即 `validate` 报错）**：

| 原语 | 关键参数 | 说明 |
|---|---|---|
| `mcp_status` | — | AutoJS 端点探活 |
| `eval_js` | `code` / `side`（auto\|server\|client） | 求值；只取最后一个表达式 ⇒ 代码须是 IIFE |
| `await_state` | `code` / `timeout` | 轮询直到为真 |
| `inject_key` | `key` | 真实按键注入 |
| `inject_command` | `command` / `no_esc` | 聊天命令（不带前导 `/`） |
| `inject_mouse` | `button` / `notches` | 鼠标点击与滚轮 |
| `jar_stats` | `path` 等 | 读产物 jar 统计（条目 / 类数 / 资源） |
| `wait` | `ms` | **已退役**（新条目不要用；节奏改用 `await_state`） |
| `screenshot` | `tag` / `mode` | ⚠️ **当前恒 BLOCKED(11)**：`mt_case.py:430-433` 直接 `raise Blocked("screenshot 通道未移植")` |
| `assert` | 见下表 | 取数判定 |
| `note` | `text` | 只写进报告，不判定 |

> `kubejs_reload` 已显式废除（`{"active": False}`），autojs 通道里出现即校验报错。

**断言类型（11 种，`mt_case.py:73-74`）**：`log` / `absent` / `crash` / `kubejs` / `mixin` / `vision` / `eval` / `state` / `jar` / `bytecode` / `bytecode_absent`。

| 类型 | 判定 | 说明 |
|---|---|---|
| `log` | 正向（数量 / 正则） | 读日志窗口内的标记 |
| `absent` | 反向 | 用例窗口内**不得**出现；跨启动期文本必须 `scope: whole` |
| `crash` | 崩溃 | 用例期间新增 `crash-reports` 即 FAIL |
| `kubejs` | 探针读数 | `/astralprobe` 等命令返回值 |
| `mixin` | 注入完整性 | 固定读 launch 窗口，`InvalidInjectionException` 即 FAIL |
| `vision` | 画面 | 依赖 `screenshot` 原语 ⇒ **当前恒 BLOCKED(11)**；恢复后也只产出提问、不自动判 PASS |
| `eval` / `state` | 运行时求值 | AutoJS `eval_js` / `await_state` 的判据形态 |
| `jar` / `bytecode` / `bytecode_absent` | 产物与字节码 | 读 jar 条目 / 类常量池，不需起游戏 |

**失败处理**：`FAIL` = 真实缺陷（取证后按〈新版本发布流程〉修）；`BLOCKED` = 依赖缺失（**不得**计功能缺陷，补齐后重跑）；`TIMEOUT` = 单条超预算（`--case-timeout`，编排层缺省 600s），记 TIMEOUT 后继续；`MT_CASE_WARN` 表示结果落盘失败（证据缺失，要补）。

**窗口锁定**：注入动作一律带 `--version`；同版本出现多个候选窗口且无法唯一确定时**报错退出**，不取第一个（`mt_inject.py --hwnd` 可显式指定）。

**输入法**：注入前把**目标窗口线程**的输入法切到 en-US（`scripts/test/lib/mt_ime.py`，作用域 = 目标窗口线程的 `WM_INPUTLANGCHANGEREQUEST`；失败用 `AttachThreadInput` + `ActivateKeyboardLayout` 兜底）；**不改系统默认输入法**，进程退出自动复原。注入时校验失败即拒绝注入（ERROR）；`--layout as-is` 仅排障。

**条目文件字段**：`case_id` / `title` / `version` / `target` / `fixtures` / `steps` / `asserts` / `evidence` / `on_fail` / `channel`；`version` 与目标不符时自动 `SKIP`，`channel` 缺省按 `kubejs`（legacy）解析，新条目一律显式写 `autojs`。

### 10. 阶段 R — 报告与结论

**前置条件**：阶段 C 完成（无论成败）。

```bash
python scripts/test/mt_report.py mark    --version 1.21.1 --case <id> --result PASS
python scripts/test/mt_report.py collect --version 1.21.1 --verdict PASS
python scripts/test/mt_report.py summary
```

**预期结果**：`MT_REPORT: OK — <path>（结论 <verdict>）`；产出 `scripts/test/reports/<run_id>/<版本>/report.md` 与 `reports/<run_id>/SUMMARY.md`（`mt_report.py:12-13`）。

**失败处理**：`MT_REPORT: ERROR` 出现在生物 AI 禁用审计未通过时（测试环境硬性要求，先修环境）；报告生成失败**不影响测试结论**，但**证据缺失要显式标注**，不静默跳过。

### 11. 截图识别规则（必须遵守）

- **入口**：`python scripts/test/mt_capture.py capture --version <v> --tag <tag> [--mode f2|window] [--crop-to-window]`。
- **不用固定目录环境变量**：路径按版本推导，产物为 `run/<子项目名>/screenshots/<tag>_<run_id>.png`，清单 `run/<子项目名>/screenshots/.mt_shots.json`。
- **只识别当前世代**：世代由 `cases/.mt_active_run` 记录，`prune` 只留当前世代；不得 glob 整个目录（会把上一轮残留当本轮证据）。
- **两种模式**：`f2` = 向游戏窗口投递 F2（默认 3 次重试、每次等 10s，失败降级 `window`）；`window` = GDI 抓屏（DPI 已按 PER_MONITOR_AWARE_V2 处理）。
- **机器行与退出码**：`MT_CAPTURE: OK|WARN|ERROR`；0 = 成功 / 2 = 参数错或抓取失败。非 Windows 记 ERROR，**不假装成功**。
- ⚠️ **`--keep <n>` 只解析不使用**（与旧 ps1 已知缺陷一致），清理请用 `prune`；⚠️ **用例级截图未接入**：`mt_case` 的 `screenshot` 原语恒 BLOCKED ⇒ 现阶段截图只能作为**人工取证**，不能当 `vision` 断言的证据。

### 12. 桌面驱动与游戏内注入（AutoJS 优先）

| 用途 | 通道 | 说明 |
|---|---|---|
| **游戏内读数 / 铸作 / GUI 驱动（最高优先级）** | **AutoJS** | 端点 `http://127.0.0.1:25585/mcp`；自带 Rhino 内核、**不需要 KubeJS**；新用例 `"channel": "autojs"`；端点没起记 **BLOCKED** |
| 游戏内按键语义 | `mt_inject.py` | SendInput 扫描码；文本用 `KEYEVENTF_UNICODE` 整串发送（不按 `/`）；注入前把目标窗口线程切 en-US |
| fabric-1.20.1 注入 | **RCON**（默认）/ AutoJS（可选） | 缺省 RCON `127.0.0.1:25575`、口令 `astralft`（常量在 `fabric.sh:34-35`，且会**优先读 `server.properties` 的 `rcon.port` / `rcon.password`**，`fabric.sh:254-264`）；要 AutoJS 必须 `--enable-autojs` |
| KubeJS | legacy 通道 | 只在 AutoJS 不覆盖的探针命令上使用；**不得**用它替代 mixin / crash / 审计判据 |
| 窗口外 UI / 对照取证 | `mcp__wincu__windows_computer_use_*` | **不用于**游戏内镜头与攻击（GLFW 抓取光标下不可靠） |
| `--channel native` | **已失效** | 随 旧 shell 资产删除 ⇒ launch 记 `BLOCKED(11)` |
| mineflayer bot | **已移除（2026-09-14）** | 原版协议进不了 Forge/NeoForge 服务器（NeoForge 配置期直接拒、Forge `Channels [astral_dice:main,patchouli:main,curios:main] rejected vanilla connections`）⇒ 只保留单客户端 + 注入 |

**mixin / crash / 禁 AI 审计 / vision 四类判据不得用 AutoJS eval 取代**：那四类必须走日志与报告通道。

### 13. 环境与兼容栈速查

| 版本 | run 目录 | 加载器 | 备注 |
|---|---|---|---|
| 1.21.1 | `run/neoforge-1.21.1` | NeoForge | 默认测试端 |
| 1.20.1 | `run/forge-1.20.1` | Forge | dev run 不装 Embeddium / Oculus |
| 26.1.2 | `run/neoforge-26.1.2` | NeoForge | Sodium 固定 `0.9.2` |
| fabric-1.20.1 | `fabric-1.20.1/run/client`、`…/run/server` | Fabric | 默认 RCON 注入；渲染栈走 build.gradle 条件依赖 |
| fabric-1.21.1 | `fabric-1.21.1/run/{client,server}` | Fabric | **尚未接入编排**（`mt_paths.py:26` 未登记） |

- **环境自检**：`bash scripts/test/win/env.sh`（不给 `--version` = 各线全查）的 **18 组检查**（repo / git_root / fs / gradlew / conf / java / 逐线 JDK-run-mods-autojs / AutoJS 端点与健康 / fabric RCON / 残留 / 可写 / git autocrlf / 锁 / gradle 守护 / tmp / tools / 整合包目录），末行 `ENV_RESULT: OK|WARN|FAIL`，退出码 0/1/2。
- 测试世界 `testworld`：超平坦 / 创造 / 允许命令 / `keepInventory=true`；光影包 `ComplementaryReimagined_r5.9.3.zip`（`tools/fetch_shaderpacks.py` 补齐）。
- DEBUG 标记读 `logs/debug.log`（dev 形态 DEBUG 行不进 `latest.log`）。
- **1.20.1 Mixin 依赖二选一**：Mixin Booster（`mixinbooster [0.1.3,)`）或 Sinytra Connector，`mandatory=false` + `init/MixinRuntimeGate` 门控（2026-09-29 起）；**必须有 refmap** —— 它只重映射字节码引用、不翻译注解选择器，缺 refmap 的生产 reobf jar 启动即 FATAL。

### 14. KubeJS 辅助命令（权威数值出口）

供 `log` / `kubejs` 断言取数，一条命令一个可断言的机器行：

| 命令 | 用途 |
|---|---|
| `/astraldice_ts_count <半径>` | 半径内实体计数 |
| `/astraldice_ts_present <实体id> <半径>` | 存在性（0/1） |
| `/astraldice_ts_equip <sign>` | 装备指定立牌 |
| `/astraldice_ts_clearcd` | 清冷却 |
| `/astraltest equip <0-3>` / `/astraltest slotcheck0..3` | 1.20.1 专用槽位读数 |

**前置**：`/astralparty` 与 `/astralprobe dumpstate` 需权限级 2（单人 quickplay 集成服实测 `hasPermissions(2)=1`、`level=4`），不满足记 `BLOCKED(11)`；**禁止**降低 `requires` 或加后门。

### 15. 新增内容 / 用户指定内容的测试（子技能）

```bash
python scripts/test/mt_gen_case.py --version 1.21.1 --new <注册id>
python scripts/test/mt_gen_case.py --version 1.21.1 --feature <功能名>
python scripts/test/mt_gen_case.py --version 1.21.1 --spec "<自然语言描述>"
```

**约束**：生成器**不执行、不启动游戏**（`MT_GEN: OK|ERROR`、`MT_GEN_NEXT: 执行 …` 提示下一步）；产物必须过 schema（未知原语 / 非法字段 / 无断言一律**拒绝落盘**）；断言优先级 = 可机械判定优先，无法机械判定的标注「人工复核」（**禁**像素级硬编码）；`SMOKE-TOOLCHAIN.json` 可在无游戏环境下自检工具链。

### 16. 超时预算与进度可见性

**卡死根因**（历史教训，仍然成立）：早期用「等整棵进程树」—— Gradle 守护是子进程，等它就等于等一个永不退出的父进程，实测卡过 7分45秒。现行口径：**长驻阶段脱离式启动（`--launch-mode bg`）+ 轮询终态标记**。

**现行预算（真实实现，别照抄旧表）**：

| 层级 | 变量 / 开关 | 现状 |
|---|---|---|
| launch 就绪 | `--timeout` / `MT_LAUNCH_READY_TIMEOUT_SEC` | **600s**，已实现 |
| launch 进世界 | `--wait-world` / `MT_LAUNCH_WAIT_WORLD_SEC` | 缺省 0，已实现 |
| 单条用例 | `--case-timeout` / `MT_CASE_TIMEOUT_SEC` | 编排层缺省 **600s**，已实现 |
| 单阶段 / 全局 | `--run-timeout`、`MT_<阶段>_TIMEOUT_SEC` | **未实现**：命中即 `MT_ERROR` + `exit 2`（`mt.sh:86-88`、`:228`） |
| 停滞心跳 | `MT_WAIT:`（10s）/ `cases/.mt_progress.json` | **未实现**（仅存在于旧文档与 `TESTING-SPEC.md` 历史段） |

⇒ 结论：**现无外部看门狗、无全局预算、无进度信标**。分步执行时由调用方（人或外层作业）自己设超时；`TIMEOUT` 只能从单条用例结果行看到。原 `mt_watchdog（已删除）` 已按 2026-11-05 裁决**退役**，后续按需求另写 python 版，本章不承诺。

**禁止**用文件大小 / mtime 或 DEBUG 行当存活证据（ModernFix 空闲时每分钟仍写 `Worker-ResourceReload-N shutdown`）；收停只由 `--phase stop` 执行，**禁止** 强制终止 任意 java 进程（判据见 6.5）。

### 17. 注意事项

1. **注入器默认 `sendinput`**（扫描码；文本用 `KEYEVENTF_UNICODE` 整串，**不按 `/`**）。历史两条误判作废：「PostMessage 被 GLFW 丢弃」「按 / 会顶开暂停」。真根因是**变量遮蔽** —— 旧 shell 注入器的 `$script:Transport` 被同名顶层变量覆盖成空串 ⇒ 落进 postmessage 分支、Esc 归一化恒真 ⇒ 每条命令先发 Esc 顶开暂停菜单，日志出现 `Saving and pausing game...`、后续输入全丢而脚本仍打成功。**教训**：新增入口变量一律带 `Arg` 后缀（已写入 python 侧命名约定）。
2. **「注入没反应」的排查顺序**：① 注入那一刻日志有无 `Saving and pausing game...` ② `options.txt` 的 `pauseOnLostFocus:false` ③ 用桌面插件真实点击做对照，或跑 `SMOKE-TOOLCHAIN` 区分工具链问题与产品问题。
3. **游戏内瞄准**：把生物传送到固定朝向（+Z）的准星正前方，桌面鼠标**不用于**镜头。
4. **必须串行**：runClient 独占（见 6.5 的端口互斥）。
5. **产物与忽略项**：`scripts/test/mt.conf`、`reports/*`、`cases/.mt_*` 是本地忽略产物；`AGENTS.md` 自 2026-09-15 起入库。
6. **旧 shell 资产**：归档包 `docs/archive/legacy_scripts_20260912.zip`；仓内 `（已删除）` / `（已删除）` 现计 **0 / 0**（2026-11-04 全部删除，退役登记见 `docs/features/devnext-test-asset-retirement-register.md`）。
7. **文档欠账（已知，待补）**：`scripts/test/TESTING-SPEC.md` 与 `scripts/test/TESTING-RULES-OVERVIEW.md（已删除 2026-11-05）` 仍是 旧 shell 口径（watchdog / `mt_scope` / `mt_loadergate` / 顺序 gate），与现行实现对不上；以本章与源码为准。

## NeoForge 上游 BUG 补丁（neoforge_fixes）— 必须遵守

**背景（已用字节码核实，2026-09-13）**:NeoForge 21.1.235 的 `LivingEntity#hurt` 在方法开头把新建的 `DamageContainer` 压入 `damageContainers`,随后调用 `CommonHooks.onEntityIncomingDamage`;**事件被取消时直接 `return false` 而不 `pop`**,容器永久残留。`javap -p -c` 实证:`hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z` 的全部 `IRETURN` = {9, 21, 30, 52, 88, 402, 1063};`Stack.push` 仅 1 次(off 66),`Stack.pop` 仅 2 次(off 397 无敌帧出口、off 1057 方法结尾),**off 88 的取消出口没有 pop** ⇒ 每取消一次泄漏一层。上游修复(取消分支补 `pop`,PR #3101)只落在 **26.1.x / 26.2.x**,**21.x 全线(含 21.1.250)未 backport**。

**本模组的三处取消点**(都走 `LivingIncomingDamageEvent#setCanceled(true)` ⇒ 命中泄漏路径;取消频率随闪避修复上升):骇客「网络防火墙」末影珍珠免疫(`NancyLuSignItem`)、枪匠破绽闪避、肾上腺素-高效闪避(`DiceCombatEvents.applyDodgeCancel`)。

**实现（仅 1.21.1 侧;1.20.1 无 `DamageContainer` 伤害管线,属平台差异,不是遗漏）**:
- `mixin/fixes/LivingEntityDamageContainerMixin`:`@Shadow protected Stack<DamageContainer> damageContainers` + `HEAD` 记录进入栈深 / `RETURN` **把栈截断回该深度**(逻辑在 `mixin/fixes/DamageStackSanitizer`,纯 JDK、可单测),**不是**盲目 `pop`;用完整描述符定位目标方法,避免未来同名重载选错。
- 独立配置 `src/main/resources/astral_dice.neoforge_fixes.mixins.json`:**`required: false`** + `injectors.defaultRequire: 0` + 两个注入器 `require = 0`;并在 `src/main/templates/META-INF/neoforge.mods.toml` 追加第二个 `[[mixins]]`(neo 侧唯一登记通道;若将来有人仿 1.20.1 加清单通道,须把该配置一并加入)。
- **为什么是「恢复进入深度」而不是补 `pop`**:未修复路径补 1 次、已 backport 路径 0 次、两个正常出口 0 次,**结构上绝不弹到低于进入深度** ⇒ 不会重复弹栈、不会 `EmptyStackException`;ThreadLocal 深度栈支持 `hurt` 嵌套逐层配对,`MAX_NESTING`/无记录分支一律保守 no-op。
- **未来三情形(按运行时 `sponge-mixin 0.15.2+mixin.0.8.7` 与 FML `loader 4.0.42` 源码逐条核验)**:① 上游只补 `pop`(结构不变)⇒ 照常注入、0 次 pop,行为正确,只多一行存活日志;② 上游重命名/重构 `hurt`(如 26.x 的 `hurtServer`)⇒ 注入器 `require = 0` 静默跳过,**连 WARN 都没有**,启动正常;③ 上游删除 `damageContainers` 字段 ⇒ `@Shadow` 失败被 per-mixin try/catch 吞掉,`config.isRequired()==false` ⇒ `ErrorAction.WARN`,仅一条 `Mixin apply for mod astral_dice failed …` WARN,启动正常(补丁不生效)。**三者都不会导致启动失败**。`require = 0` 是必需项:`requiredCallbackCount>0` 时抛 `InvalidInjectionException`,该异常发生在 `preApply` 阶段、**不受 `required:false` 保护**。

**验证与回归纪律（必须）**:
- 语义:`python tools/run_mixin_stack_sanitizer_test.py`(纯 Java 10/10:未修复补 1 次 / backport 后 0 次 / 嵌套逐层 / null 与哨兵边界 / 两个正常出口 0 次 / 绝不低弹 / 配对失同步 no-op / 存活日志每 JVM 一次)。
- 游戏内:冷启动进入世界后 `run/neoforge-1.21.1/logs/latest.log` **必须出现** `[astral_dice/neoforge_fixes] DamageContainer leak patch active (first hurt: entryDepth=…, beforeRestore=…, popped=…)`;增量区间**不得**有 `Mixin apply failed`(阶段断言已覆盖后者)。
- **该存活日志是「补丁活着」的唯一正面证据**:`required: false` 的代价是上游重构时补丁会**静默失效**(情形②连 WARN 都没有),因此**升级 NeoForge 版本后必须重新 grep 这行**;日志缺席 = 补丁已失效,须重新评估。**禁止**为了让失败更显眼而把它改成 `required: true` 交付——那会让未来一次上游重构直接变成启动崩溃。
- 临时排障:本地把该配置临时改为 `"required": true` 跑一次冷启动,任何 apply 级问题会立刻以 `MixinApplyError` 暴露;确认后**必须改回 `false`**。

## 「敌对目标」判定规范（Hostile Target）— 必须遵守

**口径（2026-09-14 用户裁决；2026-09-15 补充带上下文重载；2026-09-24 重写；2026-09-27 追加第三类）**：`敌对目标 = 敌对生物 ∪ 中立生物(宠物除外) ∪ 可驯服但未驯服且会被激怒的动物(宠物除外)`（带上下文时**并**「非同队伍且主动攻击过观察者的玩家」）。**唯一入口** = **前置库** `starengine_lib` 的 `combat/HostileTargets`（2026-09-22 已下沉出本仓；**1.0.5 起含第三类判定 `isAngerableTamedMount`**）：单参 `isHostile(Entity)` 与带上下文 `isHostile(Entity viewer, Entity target)`；另有消费方注入入口 `installExtraHostileProbe`（把库不该知道的实体，如第三方测试假人，声明为敌对）。任何新增/修改的敌对判定一律调用该入口，**不得**再就地内联写裸判据；**能给上下文的调用点一律用两参重载**。

- **敌对生物** = `net.minecraft.world.entity.monster.Enemy` 实例 —— 含 `Monster` 全部子类，以及 `Ghast`/`Phantom`/`EnderDragon`/`Slime`（含岩浆怪）/`Shulker`/`Zoglin`/`Hoglin`。
- **平静（未激怒）的「敌对类中立生物」同样计入**（用户 2026-09-14 裁决：维持现状）：末影人 `EnderMan`、僵尸猪灵 `ZombifiedPiglin`、猪灵 `Piglin`/猪灵蛮兵 `PiglinBrute`、疣猪兽 `Hoglin`/僵尸疣猪兽 `Zoglin` —— 它们**本身就是 `Enemy`**，不额外要求 anger 判定（原版铁傀儡索敌、UI 敌对配色同样如此）。
- **中立生物（宠物除外）** = `NeutralMob` 实例，且**不是已被驯服的宠物**（`TamableAnimal#isTame()`，即狼/猫/鹦鹉）。⚠️ **2026-09-24 用户裁决重写**：旧口径要求中立生物「已被激怒」（`isAngry()` = `getRemainingPersistentAngerTime() > 0`，20~39 秒）才计入，现**一律计入**。全原版 `NeutralMob` **直接实现者只有 6 个**（已从本机反编译源码逐个核对）：`EnderMan`/`ZombifiedPiglin`（二者即 `Enemy`，由上一条覆盖）＋ **狼 `Wolf` / 铁傀儡 `IronGolem` / 北极熊 `PolarBear` / 蜜蜂 `Bee`**——**只有这 4 个**是靠「中立生物」这一条进入敌对集合的。**「宠物除外」只用 `TamableAnimal#isTame()`**：它在三平台签名一致（库的 common 源码硬约束），且语义上无遗漏——另一个「有主人」的家族 `AbstractHorse`（马/驴/骡/骆驼）**本身不是 `NeutralMob`**，根本不在此集合里；`OwnableEntity` 在 26.1.2 已改为 `EntityReference` 体系、不再有 `getOwnerUUID()`。**实测影响面**：唯一「既是 `NeutralMob` 又是 `TamableAnimal`」的原版生物就是**狼**，故本条实际等价于「狼在**未驯服**时算敌对目标、驯服后不算」。
- **🆕 可驯服但未驯服、且会被激怒的动物（2026-09-27 用户需求追加的第三类）** = `Mob` 且**未驯服**（`getOwner() == null`，即 `OwnableEntity` 无主）且**会被激怒**（`Mob#getTarget() != null` **或** `LivingEntity#getLastHurtByMob() != null`）。**动机**：羊驼 / 行商羊驼**可被驯服却未实现 `NeutralMob`**（故上一条的「中立生物」覆盖不到），但玩家一打它就反击 ⇒ 按「只要会激怒就该算敌对」的**能力口径**理应纳入。**实测影响面**：原版同时满足「可驯服」与「会被激怒」的非宠物生物就是**羊驼 `Llama` / 行商羊驼 `TraderLlama`** 两种；⭐ **上一条「永不算敌对目标」名单里的 `羊驼/行商羊驼` 自本条起已改为「算敌对目标（未驯服时）」，勿再照旧文照抄**。⚠️ 判据**刻意不用类名/包名**（26.1.2 把 `animal/horse/**` 改名到 `animal/equine/**` ⇒ 库 common 源码会编译不过），也**不用 `Mob#isAggressive()`**（`Panda` 覆写它表示「攻击型基因」、`Llama` 不覆写 ⇒ 语义不可靠）。库侧实现 = `HostileTargets.isAngerableTamedMount`（私有谓词，仅被 `isHostile` 调用）。
- **永不算敌对目标**：熊猫/骆驼/山羊/海豚/狐狸等 —— 它们**不是** `NeutralMob`、没有愤怒计时器，也不满足上一条的「可驯服 + 会被激怒」（依据同上：`NeutralMob` 直接实现者只有那 6 个）。玩家**默认不计入单参 `isHostile`**（无上下文时无法判断「曾主动攻击过谁」）；玩家侧另有既有规则独立处理（如 `isBlessingTarget` 的「非队友玩家」、骇客的「敌对目标**或**玩家」），而带上下文的两参重载会把**非同队伍且主动攻击过观察者的玩家**计入敌对目标（见下条）。
- ⚠️ **两套口径并存（2026-09-24 审计确立，必须遵守）**：**「需要敌对目标」的入口只有上一条的 `HostileTargets`**，但**法伤链与骰神赐福的闸门是另一套、且更宽** —— `DiceCombatEvents.isBlessingTarget(target, player)` = 任意**非同队玩家** ∪ `HostileTargets.isHostile(target)` ∪ Boss ∪ (`mob.getTarget()==player` || `mob.isAggressive()`)。
  ⇒ **凡 `isBlessingTarget` 已放行的地方，不得再用 `HostileTargets` 二次收窄**（那会静默漏掉三类目标：① **非同队但从未攻击过你的玩家**；② **Boss 实体**（不属 `Enemy`/`NeutralMob` 时）；③ **`isAggressive()` / `getTarget()==player` 为真却不属上述两类**的怪 —— 典型就是**山羊/狐狸/熊猫**等「会反击但原版未标中立」的生物；⚠️ **羊驼/行商羊驼自 2026-09-27 起已归入 `HostileTargets` 第三类**，不再属于本条的收窄理由）。
  2026-09-24 已按此修掉 5 处：贯穿之铳的目标判定、枪匠被动、定向爆破与电击手套的范围波及、大当家立牌溅射、骰战「调查阶段增益」**（`SpellDamageRegistry` 内亦同）。
- **判定顺序固定**：先 `Enemy`，再 `NeutralMob` 且**非已驯服宠物**（`!TamableAnimal#isTame()`）。三条禁令：① **禁止**只写 `instanceof Enemy` 就宣称覆盖了「中立生物」；② **禁止**用全限定名 `net.minecraft.world.entity.monster.Enemy` 绕过统一入口（历史上正是这种写法让 5 处判据点漏改）；③ **禁止**用 `instanceof Monster` 代替（`Monster ⊂ Enemy`，会漏掉恶魂/幻翼/岩浆怪/末影龙等）。
- **唯一豁免（它根本不是敌对判定）**：`event/LootInjectionHandler#starPlateDropCount` 用 `instanceof` 选**星盘掉落档位**（2026-09-30 起为分档：凋灵 / 监守者 / 远古守卫者 / 恶魂必掉、凋灵骷髅 / 守卫者 5%、其余 `Monster` 0.3%，详见「战利品概率注入」节）。这是掉落池口径，**不得**改调 `HostileTargets`（改了会让**未列档位**的怪 —— 岩浆怪 / 幻翼 / 末影龙等 —— 也开始掉星盘）。⚠️ **旧文把「恶魂」列为「不该掉星盘」的举例已过时** —— 恶魂自 2026-09-30 起被用户显式指定为 100% 掉 1 个；档位表仍**只按生物类型**判，与敌对 / 中立立场无关。
- **第二处豁免（有意的玩法收窄，2026-09-24 用户裁决「飞星应当只对敌对目标生效」）**：`combat/ShootingStarManager#isStarTarget`（飞星 = 被动自动触发）只认「敌对生物 ∪ **已被激怒**的中立生物 ∪ 消费方额外声明者 ∪ 敌对玩家」，即回到 2026-09-24 重写**之前**的中立判据 —— 为了保住「平静的末影人 / 僵尸猪灵」，该处**先判 `Enemy` 再判 `NeutralMob#isAngry()`**（这两者同时实现两个接口，顺序颠倒会错杀），其余情形仍**完全交给入口**。允许在此内联这两步的理由：宽口径（中立一律计入）是为**主动技能**的释放目标判定（秘密侦探 / 枪匠）定的，而飞星是**被动自动触发**（路过即落星）—— 不该凭空砸到未激怒的狼 / 铁傀儡 / 北极熊 / 蜜蜂。🚫 **禁止**把它当成放宽上面三条禁令的借口：其它任何判据点仍必须只调入口。
- **敌对玩家规则与带上下文重载（全局，2026-09-15 用户裁决，必须遵守）**：`HostileTargets` 新增带上下文重载 `isHostile(Entity viewer, Entity target)`，把「**非同队伍、且曾主动攻击过 viewer 的玩家**」计入敌对目标（故大当家溅射等范围/波及效果、以及**电磁炮落雷**（2026-09-15 本批 D-B2 对齐，viewer = `LightningBolt#getCause()`，见下条）现在对这类玩家生效）；记录表为 `combat/PlayerHostilityTracker`（服务端内存静态表，不持久化）。口径细节：① **记录 = 只记「主动攻击」** —— 排除本模组内部 AOE/溅射/反击结算（`DiceCombatEvents.isInternalAoe()` / `isInCounterChain()` 闸门）、自伤、任一侧非玩家、以及被取消的伤害（挂点在最终伤害事件，晚于可取消的减伤前事件）；② **双方都没有队伍时可互为敌对**（同队才豁免；任何一方无队伍都不算同队——`EventTargetCollector`「未加入队伍视为全服玩家」的发奖约定**不适用于此处**）；③ 玩家**死亡**（`LivingDeathEvent`，`priority=LOWEST`，晚于保命方的「取消死亡」）/死亡克隆/登出时**双向**清除该立场（作为攻击者与作为目标的记录一并清）；④ **例外**：`PandamanSignItem` 的嘲讽**刻意只对敌对生物生效**（单参 `isHostile(e)` + `!(e instanceof Player)` 守卫，保持既有约定，永不施加给玩家）。
- **统一现状（2026-09-15 复核；2026-09-15 本批 D-B2 后更新计数）**：双版本各 **24 处玩法判据点**已改调该入口，另有 `damage/RailgunBolts#isValidLightningTarget` 委托同一入口，合计 **25 个调用点 / 17 个文件**（两版本行号同构、逐条 `Compare-Object` 零差异）。其中 **23 个调用点**改用带上下文的 `isHostile(viewer, target)` 重载（含本批改口径的 `RailgunBolts#isValidLightningTarget`，viewer = `LightningBolt#getCause()`），仍用单参的 2 处为：`DiceCombatEvents.isBlessingTarget`（口径含「非队友玩家」，无法交给本入口）、`PandamanSignItem` 的嘲讽（**刻意**只对敌对生物生效，见上条）。判据同族的既有分支（`DiceCombatEvents.isBlessingTarget` 的「Boss 或正在追打该玩家的生物」、`NancyLuSignItem#clearNearbyMobTargets` 的 `mob.getTarget() == player`、`BossEntityUtil.isBossEntity`）**不是** `Enemy` 判定，保持原样。
- **🆕 队友 / 盟友判定的唯一入口 = `combat/PartyRelations`（2026-09-30 用户裁决，必须遵守）**：此前全仓队友判定一律是裸原版计分板 `getTeam()` —— 而整合包里的队伍**不一定**走计分板：`FTB Teams` 与 `Open Parties and Claims`（OPAC）各有独立的一套队伍数据，这类玩家的 `getTeam()` 恒为 `null` ⇒ 队友判定**完全失效**（用户实报：同一 FTB 队伍内仍能互相造成伤害、电磁炮仍命中友方）。现统一走 `combat/PartyRelations`：`isSameTeam(a, b)` = 原版计分板 ∪ FTB ∪ OPAC（含 OPAC 的**盟友队伍**）；`hasTeam(e)` = 任一队伍系统中已入队（供「任一方无队伍即友方」这类宽松口径）；`isHostileTo(viewer, target)` = **先做盟友豁免，再委托库 `HostileTargets.isHostile`**（故**上一条「敌对唯一入口」不变**，只是前面多一道盟友闸门）；`collectTeamPlayers(Player)` = 队伍收集（语义与库 `EventTargetCollector` 一致，含「未加入任何队伍 ⇒ 返回全服在线玩家」的兜底）。**新增或修改任何队友判定（含「同队才生效」的加成 / 波及 / 治疗范围）一律调本类，不得再写裸 `getTeam()`。**
  - 🆕 **「事件效果目标」= `collectEventTargets(triggerer, radius)`（2026-10-03 用户裁决，必须遵守）**：与 `collectTeamPlayers`
    的旧口径（无队伍 ⇒ **全服在线玩家**）**不同**，事件广播的目标集合为 —— 触发者**有队伍** ⇒ 全体队友 ∪ 半径内
    **非队友**（队友不按距离重复判定）；触发者**无队伍** ⇒ 全部**无队伍**在线玩家 ∪ 半径内**所有**玩家（范围内
    **不**筛选无队伍）。当前半径 = **64 格**（常量 `AstralEventSystem.EVENT_TARGET_RADIUS` /
    `InvestigationEventUtil.EVENT_TARGET_RADIUS`）。落点三处：① 大侦探主动的 11 项随机事件效果（`FannySignItem`
    —— 效果**广播**，但**锁定/冷却仍只按触发者自己的施加结果**判定）；② 事件附加被动（`AstralEventSystem`：
    大侦探 +3 星币、调查员活体书页，均按目标集合逐个持有立牌者发放）；③ 隐匿调查四阶段效果
    （`InvestigationEventUtil#applyStageEffects`，**不再限定 stage 4、不再要求「附近有 boss」**）。
    ⚠️ 未装备队伍系统的玩家（三条开关全关）时 `hasTeam` 为假 ⇒ 走「无队伍」分支。
  两条实现纪律：① **两个第三方后端一律走反射 + `Class.forName` 惰性解析**（⚠️ 反射目标须逐条来自实物：《第三方联动取源与反射纪律》§2 —— 本条下面的签名清单即该纪律的产物）（安装实况：1.21.1 包有 FTB Teams + Library；**1.20.1 完全没有 FTB**；26.1.2 只有 Library、**没有 Teams**；三个包**均未安装** OPAC）⇒ 解析或调用失败**一次即永久关闭该后端**并退回原版计分板口径，**绝不因第三方模组改版而崩溃**；② FTB 按 `isClientSide()` **分流**：客户端 `ClientTeamManager#getTeamForPlayer(Player)`、服务端 `TeamManager#arePlayersInSameTeam(UUID, UUID)`（先 `isManagerLoaded()`；`getManager()` 在客户端会抛 NPE）—— **不要用 `isManagerLoaded()` 猜侧**，客户端连远程服务器时集成服务端可能同时存在，会读到错误的队伍数据。
  ⚠️ `starengine_lib` 的 `event/EventTargetCollector` **同名功能已坏**（其 FTB 反射查的是并不存在的 `getTeamForPlayer(Player)` / `getTeamForPlayer(UUID)`，真实签名是 `getTeamForPlayer(ServerPlayer)` / `getTeamForPlayerID(UUID)`；OPAC 分支查的 `dev.darkhax.opac.*` 亦不存在，真实包名为 `xaero.pac.*`）⇒ FTB 玩家被判为「未加入任何队伍」并落进「无队伍 ⇒ 全服皆友方」的兜底，**友方效果（大碗炖肉 / 银行卡「用不完」/ 奢华大餐 / 挚友守护 / 挚友祝福）实际扩散到了全服**。**该缺陷属库侧，应在库的下一次发版中一并修**；当前由 `PartyRelations` 顶住（本仓不改库、不动库版本 pin）。
  ✅ **为什么不必给库加 seam**：库 `target/SelectorTargets` 用的是**单参** `isHostile(target)`（类注释明确「不含玩家」）⇒ 目标选择器**天然不存在**队友缺口 ⇒ 无需 bump 库版本即可闭环。



**伤害类型**:`astral_dice:true_damage`(`<子项目>/src/main/resources/data/astral_dice/damage_type/true_damage.json`,两版本同源),并登记进 `data/minecraft/tags/damage_type/bypasses_armor.json`(标签按合并式追加,只列本模组条目即可)⇒ 结算时**完全跳过护甲值与盔甲韧性**;保护附魔与抗性提升**仍生效**(分别由 `bypasses_enchantments`/`bypasses_resistance` 标签控制,不在「无视防御力(护甲值/盔甲韧性)」的口径内)。今后新增「无视防御力」类伤害一律复用该类型,禁止让这类伤害继续吃护甲。

**不可削减真伤**:`astral_dice:unreducible_damage`（2026-10-02 新增）—— 登记于 `bypasses_armor` + `bypasses_enchantments` + `bypasses_resistance` + `bypasses_cooldown`（护甲 / 盔甲韧性 / 保护附魔 / 抗性提升**全跳过**、不受受击无敌帧约束），并被 `event/ChipDamageHandler` 识别为**不可削减** ⇒ 本模组的**固定点数减伤**（磨刀石 -2、怪力侦探立牌 -N）对它一律跳过；**保命**机制照常（安全气囊、不死图腾、末影骰子、磨刀石「不可被一次击倒」）。⚠️ **不**登记 `bypasses_invulnerability`（创造模式 / 重生无敌期仍免疫）。用途 = 「伤害增加」类机制（狂暴「受到任意伤害 +1/层」）落地后另打的**独立真伤段**，与 `DamageEffectCardHandler` 的法伤加成同范式（ThreadLocal 重入闸门 + 独立 `hurt`）。

**王之力自伤（卡牌代价）**：`astral_dice:card_cost` **自 2026-10-02 起**同样登记 `bypasses_armor` + `bypasses_enchantments` + `bypasses_resistance` ⇒ 8 点必须真扣（旧口径只登记 `bypasses_cooldown`，被护甲/保护/抗性削减后「形同虚设」）；并被同一「不可削减」判定覆盖（固定点数减伤对它跳过），**保命机制照常**。

**真伤穿透无敌帧(2026-09-15)**:另有 `data/minecraft/tags/damage_type/bypasses_cooldown.json`(**两版本原版 client-extra 资源 jar 里都没有该标签文件** ⇒ 本模组的文件即其定义),把 `astral_dice:true_damage` 登记进去 ⇒ 真伤**穿透无敌帧**(`LivingEntity#hurt` 的 `invulnerableTime > 10` 早退分支不再对真伤生效;两版本同一处判据,1.21.1 `LivingEntity.java:1190` ⚠️ 2026-09-24 起 `astral_dice:skill_damage`(技能类伤害)**亦**登记于本标签(用户裁决「技能伤害增加真伤修饰器,使其始终造成真伤」)⇒ 技能伤害同样穿透无敌帧。 / 1.20.1 `:1131`)。**副作用如实写明**:电磁炮雷击走**同一个** `astral_dice:true_damage` 类型,因此同样受益;`astral_dice:dice_damage`(反击注入与绯红骰/王之力自伤)**不在其中**,行为不变。

**活体书页命中伤害类型(2026-09-25 新增)**:`astral_dice:card_spell`(`<子项目>/src/main/resources/data/astral_dice/damage_type/card_spell.json`,两版本同源,内容与 `true_damage` 同构),同样登记进 `bypasses_armor.json` ⇒ 基础值**完全跳过护甲值与盔甲韧性**;它**自 2026-10-08 起同样登记进** `bypasses_cooldown.json`(旧口径「单张书页只会命中一次,不需要穿透无敌帧」已被证伪:目标若在前 9 tick 内被**更小**的伤害打过(如正午日光燃烧每秒 1 点),原版 `LivingEntity#hurtServer` 会按 `damage - lastHurt` **差额结算** ⇒ 四张伤害效果牌实测伤害比常量少 1(板砖 6 → 5、激光 4 → 3);同族另外 5 个自定义类型早已全部登记该标签,本条属遗漏)。**为什么必须是独立类型**:该伤害要**登记为法伤**(`SpellDamageRegistry` 的第 4 条 matcher `source.is(ModDamageTypes.CARD_SPELL)`)才能让 `event/DamageEffectCardHandler` 原样跑完整法伤修饰器链;复用 `true_damage` 不会被判为法伤,复用 `dice_damage` 则会把一次卡牌命中变成一次骰战发起。伤害源形状 = `cardSpell(level, causing)`(直接伤害实体为空、击杀归属玩家,与 `trueDamage(level, causing)` 同形状)。

**技能类伤害类型(2026-09-24 新增)**:`astral_dice:skill_damage`(`<子项目>/src/main/resources/data/astral_dice/damage_type/skill_damage.json`,各线同源,内容与 `card_spell` 同构),同样登记进 `bypasses_armor.json`(⇒ 无视护甲值 / 盔甲韧性),**并**登记 `bypasses_cooldown`(⇒ **穿透受击无敌帧**,与真伤同等待遇;2026-09-24 用户裁决「技能伤害增加真伤修饰器,使其始终造成真伤」);⚠️ **绝对不得加入法伤白名单**(`SpellDamageRegistry.MAGIC_DAMAGE_TYPES` 或任何 matcher —— 该文件里已留警告注释)。用途 = 立牌 / 技能的**固定点数**伤害(当前唯一使用者:怪力侦探「怪力投掷」落地结算 `SherryThrowManager#settle`)。用户裁决原话:「为技能类伤害创建单独的伤害标签,避免与法伤混用」。**三种自定义类型别混选**:`card_spell`(法伤 —— 要吃修饰器链) / `skill_damage`(技能类固定点数 —— 不吃) / `true_damage`(真伤 —— 修饰器加成的独立结算与各类 AOE 波及,且穿透无敌帧)。


**保命一律按「吸收之后」判定(2026-09-15;2026-09-24 起**磨刀石同口径**)**:**安全气囊的致命判定**与**磨刀石的一切修正计算**(减伤 / 「保留 1 血」/ 其冷却判定)都按**吸收(黄心)之后**的伤害(1.21.1/26.1.2 手动换算 `damage - getAbsorptionAmount()`(下限 0);1.20.1 的 `LivingDamageEvent` 天然在吸收之后,不做换算)。⚠️ **1.21.1/26.1.2 上磨刀石还要把「它省下的那部分」扣回事件**(`setNewDamage(damage - 吸收后净掉血 + 修正后净掉血)`)⇒ **黄心消耗量保持不变**、只有红心扣血被磨刀石改动(否则写回含黄心的新值会让黄心少扣);曾因「只喂给气囊、磨刀石按原值」而**过度削减** —— 带黄心时连黄心都少吃(血量 5 + 黄心 10 挨 8 点被削成 4),2026-09-24 用户实报「1.21.1 不符合预期、1.20.1 正确」;**虚空(`minecraft:out_of_world`)不受气囊保护**(伤害阶段与死亡兜底两处都只按该伤害类型整段跳过),`/kill`(`generic_kill`)仍可被气囊救回(不查 `bypasses_invulnerability` 标签,否则会把 `/kill` 一同变成不可救)。末影骰子保命改为**只清除有害效果**(`MobEffectCategory.HARMFUL`)**外加随标记一同施加的 `GLOWING`**(显式白名单 = HARMFUL ∪ {GLOWING},绝不用 `removeAllEffects()`;两版本同步)而非清空全部,增益一律保留。**为什么必须补 `GLOWING`(2026-09-15 本批 C4)**:`MarkManager.apply` 在施加 `MARKED`(HARMFUL)的同时经 `EffectTimerGuard.apply` 施加同寿命的 `GLOWING`(NEUTRAL,不属 HARMFUL)⇒ 只清 HARMFUL 会留下**残留发光轮廓**,与守卫 `ModEffectEvents.onModEffectRemovalPrevented`「标记仍存在时发光不得被单独清除」(发光与标记同寿命)的口径不一致。**口径收窄**:仅当玩家**确实带着本模组 `MARKED`** 时才连带移除 `GLOWING`——`GLOWING` 另有原版来源(光灵箭 `spectral_arrow`、`/effect`、其它模组),无标记时不得顺手清掉别人的发光;有标记时该效果实例即"标记随身的那份",随标记一起走。

**额外加伤类型(2026-09-25 新增)**:`astral_dice:extra_damage`(`<子项目>/src/main/resources/data/astral_dice/damage_type/extra_damage.json`,各线同源、与 `card_spell` 同构),登记进 `bypasses_armor.json` 与 `bypasses_cooldown.json`(⇒ 无视护甲/韧性与受击无敌帧,与 `skill_damage` 同待遇)。**用途 = 手电筒星光 / 星币锤星币 / 美工刀「治愈点数」三项加伤**(⚠️ 2026-09-28 修正:美工刀**只有治愈点数**这一段走本通道,其**基础 +2/+4 已于同日改回「攻击力修饰器」** —— 两者伤害类型不同,基础值会影响按「攻击力快照」结算的技能,如教主立牌降神的狐光基数) —— 它们自 2026-09-25 起**从「攻击力修饰器」(`ATTACK_MODIFIERS`)搬到「额外加伤修饰器」(`DiceCombatModifiers.EXTRA_DAMAGE_MODIFIERS`)**:命中落地后由 `DiceCombatEvents` 在骰战定稿处(`setNewDamage` 之后)**单独结算一段伤害**(复用大当家溅射范式:临时清零 `invulnerableTime` → `hurt` → 还原)。**为什么必须分开(用户裁决)**:并入 `ap` 会污染依赖「攻击力快照」的效果(教主立牌降神的狐光攻击基数 `B`)。⚠️ **文案口径(必须遵守)**:额外加伤一律写「**攻击伤害**」(en `Attack Damage` / ja `攻撃ダメージ`);加到玩家**基础伤害**的才写「**攻击力**」(en `Attack Power` / ja `攻撃力`)。

**Java 入口**(`damage/ModDamageTypes`):`trueDamage(Level)` = 无来源实体(用于电磁炮雷击:与旧的原版闪电一致,不算玩家攻击、无击杀归属);`trueDamage(Level, Entity causing)` = 直接伤害实体为空 + 击杀归属 causing(用于大当家溅射,与旧 `explosion(null, player)` 同形状)。 另有 `skillDamage(Level, Entity causing)` / `extraDamage(Level, Entity causing)` = 同形状(直接伤害实体为空 + 击杀归属 causing),但类型为 `astral_dice:skill_damage`(**技能类伤害,不进法伤链**,见下「技能类伤害类型」段)。**直接伤害实体必须为空**:`DiceCombatEvents#onLivingDamagePre` 以 `source.getDirectEntity() instanceof Player` 作为骰战入口判据,直接实体一旦是玩家,溅射/雷击就会被当成玩家攻击重走骰战并递归触发赐福。 **反向同理(2026-10-01 用户裁决)**:判定「本次是玩家攻击」也**不能只看 `getDirectEntity()`** —— `damageSources().thorns(owner)` 的归属者与直接制造者**都是被攻击的玩家本人**,与玩家挥击在旧判据下完全同形;唯一入口 `DiceCombatEvents#isPlayerMeleeAttack(player, source)` 还必须校验 `getEntity()` 与**伤害类型**(荆棘反伤 `minecraft:thorns`、宠物 `mob_attack`、远程与法术因此全部落空;1.21.1/26.1.2 走 `DamageTypeTags.IS_PLAYER_ATTACK`,1.20.1 无该常量且原版数据包本版也无该 tag ⇒ 按 `DamageTypes.PLAYER_ATTACK`)。

**死亡消息**:自定义伤害类型必须自带 lang 键,否则聊天栏会显示原始 key。`DamageSource#getLocalizedDeathMessage`(已核对 1.21.1 `:78-93` / 1.20.1 `:71-91`)的三种形态对应三个键:`death.attack.<msgId>`(1 参=受害者;受害者有 killer credit 时走 `.player`)、`death.attack.<msgId>.player`(2 参)、`death.attack.<msgId>.item`(3 参,击杀者主手为命名物品)。**base 键只写 `%1$s`**,使 1 参/2 参两种调用都安全;六个 lang(中英日 × 各线)必须齐全。

**电磁炮雷击为什么要 Mixin**:原版闪电自身不带伤害——`LightningBolt#tick` 只挑目标(箱体 ±3 格、垂直 +6+3、谓词 `Entity::isAlive`;`onEntityStruckByLightning` 事件可 veto)并把每个目标交给 `Entity#thunderHit`;真正的结算在 `Entity#thunderHit` 内用 `damageSources().lightningBolt()`,且火焰在 hurt **之前无条件**设置。`minecraft:lightning_bolt` **不在** `bypasses_armor` 里(已从本机 client-extra 资源 jar 逐条核对)⇒ 原版雷击会被护甲与韧性减免,这就是电磁炮此前"不是真伤"的原因。故 `mixin/EntityThunderHitMixin`(`@Inject(method = "thunderHit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LightningBolt;)V", at = HEAD, cancellable = true)`)只对**本模组电磁炮降下的闪电**接管:复刻原版点火两行(1.21.1 `igniteForSeconds(8.0F)` / 1.20.1 `setSecondsOnFire(8)`,版本差异仅此),把伤害换成 `trueDamage(level)` 后 `ci.cancel()`。

- **标记机制**:`damage/RailgunBolts`(弱引用 `Set<LightningBolt>`,仅服务端线程),`RailgunChipItem#strike` 在 `addFreshEntity` 前 `mark`。**禁止**改成"无条件替换伤害源"——那会连带改掉雷暴、引雷三叉戟等一切原版/其它模组闪电。
- **保持不变的部分**:点火(`spawnFire`,按原版保留,受 `doFireTick` 控制)、闪电苦力怕(`Creeper#thunderHit` 在 `super` 之后无条件置充能)、盔甲架/悬挂物(空覆写,不受伤)、避雷针/铜块氧化等世界行为。
- **目标筛选与事件层(2026-09-14 用户裁决,必须遵守)**:命中范围**不在这里拦,而是在 `LightningBolt#tick` 的目标筛选处拦** —— `mixin/LightningBoltStrikeScopeMixin`(`@ModifyArg` 作用于 `tick` 内**第二个** `Level#getEntities(Entity, AABB, Predicate)` 调用,`ordinal = 1` / `index = 2`,已用 `javap -c` 从两版本合并 jar 逐条核对):把原谓词 `Entity::isAlive` 与白名单**与**起来,非敌对目标**在进入循环之前**就被剔除 —— 既不受伤、也不被转化、也不触发 `onEntityStruckByLightning`、也不进入 `CHANNELED_LIGHTNING`("Very Very Frightening")成就的实体列表(成就吃的是同一份 list)。**为什么必须上移**:海龟/村民/猪/蘑菇牛**覆写了 `thunderHit` 且不调用 `super`**(海龟自算 `Float.MAX_VALUE` 秒杀、村民转女巫、猪转僵尸猪灵、蘑菇牛换肤),只在 `Entity#thunderHit` 里 `ci.cancel()` 对它们完全无效,事件与成就也不受实体白名单约束(2026-09-14 独立验证发现并修复)。`EntityThunderHitMixin` 里的同口径检查**保留为纵深防御**。
- **风险等级**:`EntityThunderHitMixin` 与 `LightningBoltStrikeScopeMixin` 都登记在**主配置** `astral_dice.mixins.json`(`required: true` + `injectors.defaultRequire: 1`)⇒ 上游若重命名/改签名 `thunderHit`、或改动 `tick` 内 `getEntities` 的调用顺序(使 `ordinal = 1` 指向别处),**启动即崩**。这是刻意取舍:真伤与命中范围属玩法语义,静默失效会造成"看起来没改"的平衡事故;升级 MC/NeoForge/Forge 版本后必须冷启动确认日志无 `Mixin apply failed`。

**法伤(伤害效果牌)一律真伤(2026-09-14 用户裁决)**:`event/DamageEffectCardHandler` 不再把加成并进本次伤害事件(`setNewDamage/setAmount(旧值 + bonus)`——那样会连同武器伤害一起吃护甲值/盔甲韧性/保护附魔),改为对加成单独 `target.hurt(ModDamageTypes.trueDamage(level, player), bonus)`,并用 `ThreadLocal` 重入闸门`APPLYING_TRUE_BONUS` 防止自递归;**基础武器伤害仍走原规则**(只有效果牌那部分穿甲)。效果牌的两处范围波及伤害(定向爆破、电击手套)同样改用 `trueDamage`。

**大当家溅射对主目标的缺陷(2026-09-14 实机发现并修复)**:原版 `LivingEntity#hurt` 是「先写 `lastHurt`/`invulnerableTime`(用**骰战结算前**的武器伤害)→ 再进 `actuallyHurt` → 触发本模组的`LivingDamageEvent.Pre`」;溅射正在该事件内,于是"无敌帧内不更低的伤害被丢弃"规则把**主目标**那份溅射整段吞掉(实测主靶只掉近战那 3 点、5 点溅射凭空消失)。修法:只对主目标临时清零 `Entity#invulnerableTime` 再 `hurt`,结算后还原(`DiceCombatEvents` 两侧同改)。副目标不受影响(它们没有在飞的伤害)。

**电磁炮雷击命中范围(2026-09-14 用户裁决;2026-09-15 本批 D-B2 对齐双参口径)**:`RailgunBolts.isValidLightningTarget(Entity, LightningBolt)` 放行的只有 —— ① 统一入口 **带上下文** 的 `HostileTargets.isHostile(viewer, target)` 认定的**敌对目标**(敌对生物 `Enemy`,或中立生物(宠物除外);**以及「非同队伍、且曾主动攻击过 viewer 的玩家」**),其中 **`viewer` = 落雷来源玩家 = `bolt.getCause()`**(由 `RailgunChipItem#strike` 的 `bolt.setCause(cause)` 写入,故两版本都拿得到来源玩家;无闪电实例的退化重载 `isValidLightningTarget(Entity)` 的 viewer 为 null ⇒ 玩家不计入敌对)——电磁炮落雷由此与其它 AOE 的双参敌对口径完全一致,**会打你视为敌对的玩家**;**且** ② **不是雷击施放者自己拥有的宠物**(`OwnableEntity#getOwnerUUID()` 等于 `bolt.getCause().getUUID()`)——自己养的驯服动物(如自己养的狼)属"友方宠物",永不挨自己的雷击;其它玩家拥有的宠物不在此列。其余实体(攻击者自己、被动动物、盔甲架等)**在 `LightningBolt#tick` 的目标筛选处就被剔除**:不受伤、不转化、不触发 `onEntityStruckByLightning`、不发成就;方块着火按原版保留。实机取证:`/astralprobe railgunfriendly` 读数 `self=0:enemy=1:neutral=0:friendly=0`。

## 管理员调试命令 `/astralparty`（Admin Debug Commands）— 必须遵守

**定位**:本命令是**正式管理员功能**,随 jar 发布(不加 dev/测试专用开关、不加配置开关、不做「仅调试模式注册」),**只在服务端**注册与执行(`RegisterCommandsEvent` 的服务端命令派发器 + `CommandSourceStack` 的 `ServerPlayer` 路径,不存在仅客户端生效的分支);入口唯一 = `requires(src -> src.hasPermission(2))`——根字面量与每个子命令都带该门槛,**禁止**任何降低门槛的旁路(配置项、非 OP 别名、客户端旁路)。实现位于 `command/AstralPartyCommand`(两子项目各一份,API 差异见本节末)。

| 子命令 | 语义 | 作用范围 |
|---|---|---|
| `cleareffect [目标]` | 清除**全部本模组效果**(`ModEffects.ALL`,33 个) | 排障兜底(含立牌主动效果) |
| `clearcardeffect [目标]` | 只清**效果牌施加的效果**(`EffectCardPeriod.effectPendingEffects()`,9 个) | 出牌锁第 ③ 条的**最小**解锁手段 |
| `resetcardlock [目标]` | 重置出牌锁的 **①②** | **仅效果牌轮次**,不含立牌锁定态 |
| `resetcardcolddown [目标]` / `resetcardcooldown [目标]` | `resetcardlock` 的**别名**(原话拼写 + 拼写正确版) | 与主字面量**共用同一实现**,禁止写第二份逻辑 |
| `finishsigncooldown [目标]` | 立即**结束立牌主动技能的玩家级冷却**(把 `sign_active_cooldown_end` 写成当前时刻) | **只结束冷却计时** —— 不碰锁定(生效中)态、不碰冷却基准 `sign_active_max_cooldown`、不碰蛟龙强制冷却硬闸门;不带数值参数 |
| `dump [目标]` | **只读**转储本模组自身的关键状态为 `APDUMP\|<组>\|<键>=<值>` 行 | 排障与自动化断言取数;**不改变任何状态** |

目标参数可选(`@a`/玩家名),省略时作用于执行者自己;执行者不是玩家且未给参数、或选择器解析不出玩家时返回可读失败文案而**不抛异常**。反馈文案一律走 lang key(`command.astral_dice.astralparty.*`,经 `Component.translatable`),禁止内联文本。

**出牌锁的唯一判据**(2026-09-30 起,判据见 `EffectCardPeriod#isBlocked`):**出牌数达当轮上限**(`isBurstFull`)—— `isBlocked` 只返回它。冷却进行中**不**拦(玩家仍可用掉本轮剩余出牌数);原第 ③ 条「效果待定」(`isEffectPending`)**已废除**。

- `resetcardlock` **只解 ①(出牌数)与出牌冷却** —— 调 `EffectCardPeriod.forceResetRound(player)`:出牌数、出牌冷却、全部「每轮一次」标记一并归零(⚠️ 2026-10-05 起电击手套**已无**玩家级武装状态,原先随本条一并复位的 `ElectricGloveChipItem#disarmAoe` **已移除**)。**明确不做 ③**:不清 `EFFECT_PENDING_SOURCES` 对应的效果、**不清立牌锁定态 `sign_active_lock_*`**、**不清待命等待器 `sign_ready_*`**、不补 `onRoundFullyReset` 回调。该入口对「未处于任何轮次状态」的玩家**幂等安全**(全是无条件写默认值,不读旧值)。
- ③ **只能靠清掉效果实例**解除(`forceResetRound` 覆盖不到),由 `clearcardeffect` 负责。
- `cleareffect` 与 `clearcardeffect` 的区别:前者 = **全部本模组效果**(含立牌主动效果 `misaki_burst`/`papara_bite`/`nancy_lu_hack`/`weak_mark` 等);后者 = **仅效果牌留下的那批效果**(= 出牌锁第 ③ 条的权威来源),不碰立牌主动效果,也不碰效果牌顺带施加的原版 rider(迅捷/中毒/生命恢复/抗性提升——它们不参与出牌锁且来源众多)。

**`finishsigncooldown [目标]`(立即结束主动技能冷却)**:把玩家级冷却附件 `sign_active_cooldown_end` 写成**当前时刻**,等价于「这一瞬间冷却正好走完」(与电流核心筹码的「立即完成冷却」同款写法 —— `CurrentCoreChipItem` 也写当前时刻),用于排障时立刻重试立牌主动技能。

- **边界(用户 2026-09-23 裁决「只结束冷却计时,不动冻结期」)**:冷却判定在 `BaseSignItem.performSkill` 侧是**三道**闸门,本命令**只解最后一道** ——
  - **锁定(生效中)态 `sign_active_lock_*`(五个键)一律不动**:主动技能「生效中」窗口由各立牌自己的计时器决定,提前解开会让同一技能被重复施放(效果叠加、计时器重挂)。锁定态下执行本命令**不产生任何效果** —— 此时本来就没有"正在跑的冷却"(进入锁定时只写基准、不写 `cooldown_end`,冷却要等锁定结束才起)。
  - **`sign_active_max_cooldown` 不动**:它是「本次冷却实际使用的基准」,锁定态下**尚未**用于那次还没开始的冷却(冷却开始那一刻按 `max(0, 基准 − 减免池)` 起算)。一并清零等于把玩家**冻结期结束后本该开始的冷却**也取消 ⇒ 越界。
  - **蛟龙立牌(mamushi)的强制冷却硬闸门 `mamushi_forced_cooldown_until` 不动**:它在冷却判定侧优先级**高于** `sign_active_cooldown_end`(无条件早退,连电流核心的"消耗充能立即完成冷却"都不允许触发),属「不受任何减免的硬闸门」,与"冷却计时"不是同一个东西;若要一并解除需另开子命令。
- **不带数值参数**(能力边界红线②:禁止 `setcooldown <tick>` 这类任意值写入):本命令只有一个动作「结束计时」,目标参数仍是可选的玩家选择器。
- **幂等**:仅一次无条件赋值,不读旧值、不依赖前置状态 ⇒ 对「本来就不在冷却中」的玩家重复调用无任何副作用。执行后可用 `dump` 的 `SIGN` 组核对 `sign_active_cooldown_end` 与 `sign_active_lock_*`(前者应 ≤ `game_time`,后者逐字不变)。

**`dump [目标]`(只读转储,机器格式)**:语法 `/astralparty dump [目标]`,权限门槛与其它子命令**完全相同**(`requires(src -> src.hasPermission(2))`,服务端注册/执行);目标参数可选(`@a`/玩家名),省略时作用于执行者自己,执行者不是玩家且未给参数时 `sendFailure` 可读文案、**不抛异常**。**本命令不改变任何状态**——只经 getter 与 `is*` 判定取值(含判定入口方法),不写任何附件/组件/效果,也不提供任何"设置/给予"入口;同理**不得越界**:只 dump 本模组自己的状态(效果清单只遍历 `ModEffects.ALL`,非本模组效果一行都不输出)。

**为什么存在**:测试流程的断言 100% 是对 `run/<子项目名>/logs/latest.log` 的正则匹配,原生 shell 侧没有读游戏内状态的能力;`dump` 用**一条命令**把关键状态倾倒出来,以替换那批"纯读探针"代码。**所以输出格式的稳定性就是本命令的核心价值**(不是给人看的漂亮输出)——改形状 = 破坏既有断言,新增字段只能**追加**、不得改名/改序。

- **输出格式**:每个目标玩家一段,段首一行 `APDUMP|HEAD|<玩家名>=<UUID>`;其后每行固定为 `APDUMP|<组>|<键>=<值>`,分隔符固定为 `|`。组固定为 `LOCKRAW`(出牌锁原始值:`game_time`、`effect_card_cooldown_end`、`effect_card_play_count`、`effect_card_bonus_plays`、`living_page_cycle_bonus`、`max_allowed`、`remaining_block_ticks`)、`LOCKDERIVED`(`is_burst_full`/`is_cooldown_active`/`is_effect_pending`/`is_blocked`)、`SIGN`(`sign_active_lock_sign`/`sign_active_lock_end`/`sign_active_reduction_pool`/`sign_active_lock_grace_end`/`sign_active_lock_played`/`sign_active_cooldown_end`/`sign_active_max_cooldown`/`sign_ready_type`/`sign_ready_expire` + 派生 `is_sign_active_locked`)、`EFFECTS`(每行 `effect=<注册id>|amplifier=<n>|duration=<n>`)、`PENDING`(每行 `source=<稳定标识>|effect=<注册id|none>|is_active=<bool>|remaining=<n>`)。
- **约定**:数值一律十进制、tick 用 long、布尔用 `true/false`;**`APDUMP` 行内不得出现颜色码(§)**——颜色码会破坏正则;`APDUMP` 正文**不走 lang key**(它是机器格式),只有紧随其后的人类可读摘要走 lang key(`command.astral_dice.astralparty.dump.summary`)且**不得**带 `APDUMP|` 前缀。同时走**两条通道**:`source.sendSuccess(...)`(玩家 chat)与 `LOGGER.info(...)`(保证进 `latest.log`,不依赖 chat 渲染)。多玩家按选择器顺序输出,段内行序**固定**(键序写死;效果组按注册 id 序数排序;来源组按注册顺序;禁止依赖任何 `HashMap` 迭代序)。
- **原始值优先于派生值**:断言一律锚定 `LOCKRAW`/`SIGN`/`EFFECTS`/`PENDING` 的原始值。`LOCKDERIVED` 组与 `SIGN` 组的 `is_sign_active_locked` 是**判定入口字段**(它们的布尔值由多条原始值实时推导),行尾固定带 `|assert=forbidden` 标记——**禁止作为断言落点**,只作人工参考。

**能力边界(红线,违反即不合格)**:命令只做「**重置 / 清除 / 只读转储本模组自身状态**」这一件事。**不得**新增 —— ① 任何资源给予/设置(物品、卡牌、筹码、星币、星光、治愈、剑气层数、最大生命…);② 任何「把任意数值/状态设成任意值」的通用写入(如 `seteffect <效果> <时长>`、`setcooldown <tick>`、`setplaycount <n>`);③ 跨玩家扩散(默认只作用于执行者,给了选择器才作用于该玩家;**禁止**隐式作用于全体或影响选择器之外的人);④ 被任何游戏内正常玩法路径调用,或为「方便测试」在产品逻辑里加调试分支/后门;⑤ 去动原版或其它模组的玩家状态(如光灵箭施加的 `GLOWING`、经验、背包)。判定不清时的默认答案是**不做**。

**实现纪律(三条)**:

1. **效果移除只走 `ModEffectRemoval` 内部通道**:`ModEffectEvents.onModEffectRemovalPrevented` 会拦截并取消**全部 `astral_dice:` 命名空间效果**的外部移除(牛奶/`/effect clear`),直接 `removeEffect` 会让命令**完全无效**。走内部通道另有两个附带收益(**不要**另行重写):`onEffectTimerForget` 遗忘 `effect_timer_ends`(否则 `EffectTimerGuard.tick` 的 `inst == null` 分支会把效果**原样施加回来**)、`InvestigationEventUtil.onUndercoverRemoved` 清 `undercover_source`。
2. **只清与所清效果「同生共死」的耦合状态**:`fate_active_until`(效果只是显示,功能由附件驱动)、`weak_mark_source`(印记来源归属,唯一读取点被 `hasEffect` 守卫)、`sign_ready_type`/`sign_ready_expire`(`*_ready` 提示效果是待命窗口的显示,只清效果会让按主动键被 `isSkillWaiting` **静默拒绝**且无任何提示)。**不动**玩家资源与进度计数器(`healing_points`/`healing_timer_end`、`investigation_stage`、`cursed_sword_*`、`empower_decay_at`)与立牌锁定态 `sign_active_lock_*`(后者由玩家级 tick `tickSignActiveLock` 自动迁移为冷却:无空档、无残留)。**不得**去清原版效果(如 `marked` 的伴生 `GLOWING`)——已知后果:清掉 `marked` 后发光按自己的计时自然结束,期间可能短暂出现「发光但无标记」;这是该边界下的既定取舍,不要"顺手修"。
3. **只读入口**:`ModEffects.ALL`(派生自 `DeferredRegister#getEntries()` 的活视图,新增效果自动纳入)、`EffectCardPeriod.effectPendingEffects()`(由效果待定注册表去重派生)与 `EffectCardPeriod.effectPendingSources()`/`effectPendingSourceIds()`(同一注册表的逐条只读视图 + 稳定来源标识,供 `dump` 输出每条来源自己的 `isActive`);两子项目保持一致,**禁止**改成手写清单(必然漂移)。
4. **⚠️ 禁止在 `MobEffectEvent.Expired` / `Remove` 回调里新增或移除效果(2026-09-25 实测;违反即静默 bug)**:原版 `LivingEntity#tickEffects` 的顺序是「**先发 `Expired`、后 `iterator.remove()`**」,而它对 `activeEffects` 用的是 for-each + `iterator.remove()`;处理器此刻若 `addEffect`/`removeEffect`(= 结构性修改该 map),`iterator.remove()` 就抛 `ConcurrentModificationException`,而原版把它 `catch (ConcurrentModificationException) {}` **静默吞掉** ⇒ **该效果本拍不被移除**,其 duration 已为 0 ⇒ 下一拍 `tick()` 直接返回 false ⇒ **`Expired` 每拍再发一次**,回调里的副作用被**逐拍重放**,直到「不再改 map」为止。⚠️ **降层类效果的镜像必然命中**:原版 `MobEffectInstance#update` 只接受更高的 amplifier ⇒ 降 1 层必须「先 `removeEffect` 再 `addEffect`」。**判据/范式**:这类「效果结束时的副作用」一律**登记到下一 tick 的服务端 tick 末尾**执行 —— 1.21.1/26.1.2 用 `ServerTickEvent.Post`、1.20.1 用 `TickEvent.ServerTickEvent` + `phase == Phase.END`;既有先例 = `MarkManager#PENDING_DECAY`(标记减层)、新增 = `DiceCombatEvents#BLESSING_END_PENDING`(赐福结束的立牌减层:怪力侦探「推理时间」/ 枪匠「弱点识破」)。⚠️ **实测代价(两轮逐 tick 采样)**:一次赐福结束时的减层次数**恰等于当时层数**(4 层 ⇒ 连扣 4 拍直接归 0),即用户所报「骰神赐福结束变成全扣」;同批还会**放大**赐福结束段的全部其它副作用(用不完银行卡发星币、骇客刷新被动并发牌、大碗炖肉治疗、蛟龙/星币锤清锁存)——修好本陷阱即一并归位。⚠️ 仍存疑(未取证、勿据传闻改):`MarkManager#onMarkExpired` 的 `EffectTimerGuard.apply(GLOWING)` 在 GLOWING **缺失**时会 `put`(结构性)⇒ 理论上同类风险;正常路径下标记与发光同寿命、`update` 路径不结构性,故未观察到风暴。

**两版本 API 差异(已用本机 moddev 反编译源码核对)**:①「全部效果」集合的元素类型 —— 1.21.1 `DeferredHolder<MobEffect, ? extends MobEffect>`(本身即 `Holder<MobEffect>`)/ 1.20.1 `RegistryObject<MobEffect>`(需 `.get()`);② 移除签名 —— 1.21.1 `LivingEntity#removeEffect(Holder<MobEffect>)` / 1.20.1 `LivingEntity#removeEffect(MobEffect)`;③ 命令事件 —— 1.21.1 `net.neoforged.neoforge.event.RegisterCommandsEvent`(GAME bus)/ 1.20.1 `net.minecraftforge.event.RegisterCommandsEvent`(FORGE bus);④ **效果待定来源的 `effect()` 返回类型**(`dump` 的 E 组用)—— 1.21.1 `Holder<MobEffect>`(注册 id 经 `Holder#unwrapKey()`) / 1.20.1 `MobEffect`(注册 id 经 `BuiltInRegistries.MOB_EFFECT.getKey(effect)`);⑤ **`getEffect`/`hasEffect` 的入参**随之不同(1.21.1 收 `Holder<MobEffect>`,1.20.1 收 `MobEffect`);⑥ `LOGGER` 在 `AstralDiceMod` 里是 **private**,两个子项目的命令类各自声明 `LoggerFactory.getLogger(AstralPartyCommand.class)`。命令树、权限门槛、参数形态、文案与 **`APDUMP` 行的组名/键名/行序**两版本逐字一致。**新增子命令前必须重读本节的能力边界。**

## 版本历史与发布记录

历史功能/平衡性/BUG 修复记录见 `CHANGELOG_ZH.md`(中文)与 `CHANGELOG.md`(英文),两文件按版本号一一对应、条目数一致;配方细节以 `datagen/ModRecipeProvider.java` 实际生成内容为准。

## 待办交接：fengshui-sign 批（2026-09-20，更新：测试资产已清零）

> **来源**：本批由 agent team `fengshui-sign` 实施；2026-09-20 用户指令终止剩余任务并解散团队（未完成项移交本文件），同日指令「完全删除所有 agent team」⇒ 团队与全部归档状态已删除。
> **工作树**：产品改动全部在 `D:\MCProject\astral_dice_multiloader-next`（分支 `multi-dev-next`）；**已于 2026-09-20 按用户指令「提交所有更改」本地 commit（未 push）**。⚠️ 提交时本批**仍无游戏内证据**（测试资产已清零、探针与用例全删）。
> **⚠️ 测试资产已清零（2026-09-20 用户指令）**：本批的 4 条用例（`ZHAO-SIGN-*` / `HUO-CURSE-1.21.1` / `ZHAO-BLESSING-1.21.1`）与全部探针改动已随全仓测试项一并删除作废；历史 run1–run3 与冻结件已删除且结论全部作废。只剩产品与文档待办。

### A. 产品与文档待办（按优先级）

| # | 事项 | 状态 | 入口 / 判据 |
|---|---|---|---|
| A2 | **移除符卡-祸「禁止丢弃」（含 1.20.1 镜像）** | **✅ 已完成（2026-09-20 用户指令：整套清空）** | 三通道 + 潜影盒/收纳袋限制 + 两个 lang 键 + 手册半句 + tooltip 行 + 注释全部删除；落点与判据见 §C |
| A5 | 文档同步 | **✅ 已完成（2026-10-08）** | ① 规格 `docs/features/fengshui-sign-spec.md` 的 §3.3 / §11 跨线能力对照表 / §12.1 入口符号表 / §14 头部 / §14.1 五处加「⛔ 已作废（2026-09-20 用户指令「整套清空」）」标注，§1 修订记录新增 `t38` 条；**历史原文一律保留不删** |
| | | | ② `TESTING-SPEC.md` 探针/通道描述**早已同步**（`:1536` 整套移除说明 / `:1539` `VER-02`·`VER-04` 标失效 / `:1636` 规格过期警示 / `:1639` 断言已改为「丢弃成功」）⇒ 本批未再改 |
| | | | ③ 两份 CHANGELOG 的「弃置移除条目」= **无需新增**：1.3.0 节符卡-祸条目（`CHANGELOG_ZH.md:1430` / `CHANGELOG.md:1786`）本批之前就是「该牌可以自由丢弃，也可以放进潜影盒、收纳袋等任意容器（**放进容器后**不再计入厄运与周期伤害）」，且「禁止丢弃」在全仓 CHANGELOG **零命中** ⇒ 玩家从未见过该限制，不构成玩家可见变更 |
| | | | ④ 「裁决 C 玩家侧条目」= **不适用、不写**（详见下方 B 第 1 条）—— 其 Java 守卫随 2026-09-30「出牌即冷却」裁决整体消失，玩家可见行为已由 `CHANGELOG_ZH.md:665`（1.3.5 节「效果牌冷却重做」）覆盖。工程口径记录见 `scripts/test/TESTING-SPEC.md` 附录 A 续 63 |
| A6 | 本批提交（**禁止 `git push`**，除用户明确要求） | **✅ 已完成（2026-09-20 用户指令「提交所有更改」）** | 本地 commit 已落地、未 push；⚠️ 本批仍**没有**游戏内证据（探针与用例已全删），重建用例后须按 §13.2 复跑 |

### B. 用户待决（原 3 项；第 1、2 项已闭环，**现剩第 3 项**）

1. ~~**裁决 C 的纳入清单是否含活体书页**~~ **已不适用、自动关闭（2026-10-08 复核）** —— 原实现 = `EffectCardPeriod.tick` 的**情形 2「未打满的收尾冷却」**分支内的豁免
   `if (ModAttachments.getFuCardCycleBonus(player) > 0 || ModAttachments.getLivingPageCycleBonus(player) > 0) return;`（真实符号就是这两个附件读取；引入提交 = `0f6c6fe3` 风水师批）。
   该「情形 2」分支已随 **2026-09-30 用户裁决「效果牌冷却与效果时长分离 —— 出牌即冷却、每次出牌重置 45 秒」**（提交 `c0d67abc`）**整体删除** ⇒
   现行 `EffectCardPeriod.tick`（1.21.1 `:501-522`）只余「冷却进行中 / 已到期清理 / 不变量违例修复」三支，**没有可豁免的「情形 2」**，故本项无判据可改。
   若仍想要「弃打的一轮不自动收尾」，**属新裁决**（须先恢复收尾冷却这一概念），不再是 B 项。
2. ~~**「禁止丢弃」的移除范围**~~ **已执行（2026-09-20 用户指令）：整套清空（含潜影盒/收纳袋限制）** —— `onDroppedByPlayer` 拒绝、`ItemTossEvent` 兜底退还 + `refundToContainerSlot`、`canFitInsideContainerItems`（1.21.1 ×2 / 1.20.1 ×1）全部删除。本项关闭。
3. **H5 口径**（重建用例时适用）：若修复后伤害读数仍低于 5，断言基准改「伤害事件额」还是维持「HP 差值」。

### C. A2 的落点清单（已侦察，含「无 mixin」结论）

> ✅ **2026-09-20 用户指令：以下落点全部删除，A2 完成** —— 本清单转为**已执行的删除记录**；B2（潜影盒/收纳袋限制）一并删除。⚠️ 早前此处登记的「用户裁决：保留、不移除」与本次指令相反，经复核该登记**无来源可考**（判定为过期/失实记录），已按本次指令覆盖。
> 执行前复核（实测）：三通道两线**均实存**（1.21.1 `HuoCardItem.java:260-268` / `:277-285` / `:296-323`；1.20.1 `:260-269` / `:331-334` / `:280-307`），lang 4 文件相关键齐全 ⇒ 「是否已实施」= **是**，据此按指令删除。

- **产品（两线，已删）**：`item/card/HuoCardItem.java` 的 `#onDroppedByPlayer`、`#onItemToss` + `#refundToContainerSlot`、`canFitInsideContainerItems`（1.21.1 两个重载 / 1.20.1 一个），以及仅供其注册用的 `@EventBusSubscriber` / `@Mod.EventBusSubscriber` 类注解、随之失效的 import 与 `LOGGER` 字段。
- **⚠️ 无 mixin**：各线的 mixin 配置与源码里不存在实现该限制的 mixin ⇒ 「mixin 一并删除」不适用，勿再重复检索。
- **文案（已删/已改）**：`msg.astral_dice.huo_card_no_drop` 与 `tooltip.astral_dice.huo_card_no_drop` 两个键（zh_cn + en_us × 两线 = 4 文件全部删除，`ModTooltipHandler` 两处 `tooltip.add` 同时移除）；`astral_dice.guide.entry.huo_card.2`（中英）改写为「存入容器后不再计入厄运与周期伤害」；`ExclusiveCardUtil` / `RandomCardHandler` / `ModItems` 注释里的「禁止丢弃」表述已清理；两份 CHANGELOG 的对应句子同批改写。
- **测试流程（已清零，待用户重新授权后重建）**：移除已执行 ⇒ 旧口径作废。重建时 `_TOSS` 类断言应写成**丢弃成功的正向证明**（手持 -1、地面 +1），并删除「`canFitInsideContainerItems` 拒绝收纳」相关断言。

### D. 实测状态（2026-09-20 已作废）

原「run3 = 254 PASS / 35 FAIL」等记录与冻结件已删除并作废，不得引用。当前唯一有效机器证据 = 两线 `mt_build` 均 `MT_BUILD: OK`（含裁决 C 的 Java 改动）；游戏内行为未验证。

### E. 已登记但未处置（低优先）

- 【2026-09-20 复核（S4）：未复现，登记过期】历史登记「`mt（已删除）` 对 `MT_LAUNCH: ` 的大小写敏感判定会把 launch 被挡误落成 rc=2」——当前两树 `mt_launch（已删除）` 终态输出均为大写，`mt（已删除）:232` 的 marker 可正常匹配 ⇒ 本条不再成立；保留作「登记须复核」样例。
- ~~``scripts/verify/verify_probe_case_args.py``（探针↔用例参数离线校验）~~ —— **2026-09-21 按用户裁决删除**（`git rm`）：输入对象已随测试资产清零、当前无输入可用，不在重建之列；需要时用 `git log --oneline -- `scripts/verify/verify_probe_case_args.py`` 定位删除前的版本取回。
- 文档内 55 处未来日期（09-25×38 / 09-26×17）待裁决；本批口径已统一为 2026-09-19/20。
- `neoforge-26.1.2` 侧本批未落地：该批功能待按 `docs/compat-26.1.2-neoforge.md` 迁移（**裁决 C 已不适用、勿再移植其守卫**，见 §B 第 1 条）。⚠️ **迁移时不得带上「禁止丢弃」（2026-09-20 已删除）**：即 26.1.2 侧的 `HuoCardItem` 只需 `tick` 镜像 + 周期伤害与选择器发牌路径，**不要**移植 `onDroppedByPlayer` / `onItemToss` / `canFitInsideContainerItems` / `msg.astral_dice.huo_card_no_drop` / `tooltip.astral_dice.huo_card_no_drop`（两线已删，26.1.2 从一开始就不该有）。
- ~~用户已知边界（接受、仅记录）：裁决 C 下「弃打的一轮」不再自动收尾（+1 保留到被用掉 / 死亡 / `forceResetRound`）；停滞期间 `onRoundFullyReset` 不触发 ⇒ 忍者立牌主动冷却不起步。~~
  **⚠️ 2026-10-08 复核：本条已过期** —— 与 B 第 1 条同源，其守卫随 2026-09-30「出牌即冷却」裁决一并消失。**现行口径** = 出牌即启动/重置 45 秒冷却，
  冷却到期后由 `EffectCardPeriod.tick` 清理出牌数与全部「每轮一次」加成 ⇒「弃打的一轮」在最后一次出牌后 45 秒自动收尾；`onRoundFullyReset` 亦在同一支正常触发（忍者主动冷却照常起步）。原文保留仅作历史。

## 待办交接：teru-sign 批（教主立牌 / 降神 · 狐光，2026-09-27）

> **工作树**：`D:\MCProject\astral_dice_multiloader-next`（分支 `multi-dev-next`）。规格文档 = `docs/features/teru-sign-spec.md`（id 表 / 注册点 / 状态机 / 防刷守卫 / 生命周期 / 26.1.2 待迁移 / 验收）。
> **范围**：发布线双版本（`neoforge-1.21.1` + `forge-1.20.1`）功能对等；`neoforge-26.1.2` **零改动**（只登记待迁移）。

### 关键口径（实现按此，勿再改）

1. **主动「降神」**：`TargetType.PLAYER` + **不实现 `SelfTargetable`** ⇒ 只能选**其它玩家**（排除生物与自身）。锁定目标 `⌊攻击力×0.5⌋` / `⌊防御力×0.5⌋` 给施法者（施法瞬间快照）；**狐光攻击基数 `B` = 施加时的施法者攻击力（基础攻击力）+ `⌊目标攻击力×0.5⌋`**，即**施法者「获得目标 50% 加成后」的快照攻击力**（写法等价于 `⌊施法前施法者攻击力⌋ + ⌊目标攻击力×0.5⌋`；此后施法者的攻击力成长**不计入**）；目标**每攻击一个新目标**消耗 1 层狐光并按 `B + 消耗后剩余层数` 追加**骰战攻击力**（层数 0 ⇒ 不消耗不加成；施法者离线 ⇒ 不加成不消耗）。⚠️ **2026-09-21 用户口径（本条的权威表述）**：追加值 = **施加者的快照攻击力（施加时的基础攻击力 + 从降神目标身上获得的 50% 攻击力）+ 施加者自身狐光层数（按消耗后计算）**；落地位置 `TeruSignItem#castDescent`（基数快照）与 `#consumeHuguangForNewTarget`（消耗 + 加算）。
2. **结束锚点 = 固定 2:00、首次合格近战攻击启动计时（2026-09-27 改版,计时器不再绑定骰神赐福）**。状态模型与 zhao 侧**逐字同构**：`TeruDescentEffect` 两态时长（`apply` 用 `PENDING_DURATION_TICKS = -1` ⇒ `isInfiniteDuration()` 视同无限、只生效不计时；`startTimer` 改写为 `DURATION_TICKS = 2400` = 2:00 开始倒计时）；启动入口 = `DiceCombatEvents` 在 `isMeleeWeaponAttack` 闸门 + `isBlessingTarget` 之后调 `TeruSignItem#onDescentTimerAttack(player)`；`tickTargetSide` 改为读效果实例时长做收尾自检（已**删除**全部 `teru_prev_blessing` / `skip_cycles` 下降沿逻辑）；新增附件 `teru_descent_timer_started`（各线同名同义、不 `.sync()`）。**生效中拒绝重复施放**：门控钩子 `BaseSignItem#canBeginSelectorSession`（缺省 `true`，只有 teru 覆写）⇒ 只提示、不开会话、不进冷却、不发牌、不充能。
3. **真值归属**：降神 7 键**全在目标身上**（含状态机三键与「已攻击目标集」），施法者侧只有「层数 + 目标指针 + 攻击加成镜像缓存」⇒ 施法者死亡/登出**不影响**目标身上的降神，回来后由每 tick `resolveTarget` **自愈重建**；只有「目标效果结束 / 死亡 / 登出 / 重登」才真正移除（`endDescent` 唯一收敛点）。
4. **防刷（2026-09-27 用户指令，两条守卫，缺一不可）**：
   - ① **拾取不计层** —— `TeruSignItem` **刻意不订阅任何拾取事件**（源码里不出现 `ItemEntityPickupEvent` / `EntityItemPickupEvent` / `PlayerEvent.ItemPickupEvent`）⇒「丢弃→捡起」零收益；
   - ② **装备计层按「历史同时装备水位」去重** —— `teru_equip_watermark`（只升不降、跨死亡保留）⇒「插入→卸除→再插入」零收益。**为什么不能用物品级标记**：`CardInventoryMenu#saveToDice` 只把卡牌写成 `AppliedStone(type,uses)` 并销毁物品栈，卸除时由 `loadFromDice` 经 `CardRegistry.typeToItem` **重建全新栈**，标记必被抹掉（见规格 §4.2）。
5. **跨死亡保留**：`teru_huguang_layers` 与 `teru_equip_watermark` 在 1.21.1 为 `.copyOnDeath()`（该线 copyOnDeath 键 3 → **5**），在 1.20.1 已加入 `component/AstralData#onPlayerClone` 死亡白名单（3 → **5**）。
6. **跨维度链接解析必须用** `getServer().getPlayerList().getPlayer(uuid)`，**不得**用 `level.getPlayerByUUID`（只查本维度 ⇒ 跨维度会误判"链接失效"并错误清零）。
7. **1.20.1 每 tick 派发 START+END 两次** ⇒ `TeruSignItem#tick` 必须幂等（下降沿第一次调用即落 `prev=false`，第二次不再消费 `skip`）。
8. **`consumeHuguangForNewTarget` 的自目标防护必须保留**（`if (victim == attacker) return 0`）：显示/快照路径（`DiceCombatModifiers#getDisplayAttackRange` 与 `TeruSignItem#attackPowerOf`）都以 `ctx.target == attacker` 复用同一套攻击修饰器链 ⇒ 少了这一行，「打开卡牌栏看一眼攻击力」或「施法瞬间快照」都会**误消耗 1 层狐光**并把施法者自己写进已攻击目标集。真实骰战链路 `target == player` 直接 return，故实战零影响。
9. **每 tick 调用的代价已收敛**：`resolveTarget` 的"全服扫描自愈"只在「佩戴立牌 或 仍有攻击加成缓存」时发生（否则 N 个玩家 = 每 tick O(N²)）；`teru_prev_blessing` 等镜像写入一律**同值不写**（避免附件脏化）。

### 状态（实现完成，游戏内验证已完成 2026-09-20）

| 项 | 状态 | 判据 |
|---|---|---|
| 1.21.1 实现 + 构建 + datagen | ✅ | `MT_BUILD: OK`；jar 含 3 新类 + 3 贴图 + 手册 + 模型 + 配方 |
| 1.20.1 实现 + 构建 + datagen | ✅ | 同上（平台写法差异见规格 §2.2） |
| 语言键 15 个 × 4 文件 | ✅ | `tools/check_lang_sync.py` 退出 0（各线各自「zh_cn ↔ en_us key 完全一致」） |
| 文档 | ✅ | `docs/features/teru-sign-spec.md`、两份 CHANGELOG（各 +1 条，同一分类） |
| **游戏内行为验证** | ✅ **双侧全绿** | 3 条 teru 用例 + 1 条选择器门控回归用例，**两线各 4/4 PASS**（1.21.1：91+53+83+43 断言；1.20.1：91+53+83+43），无 `_ERR`/`_EX`、KubeJS 0 错误、无崩溃报告。命令：`旧 shell -File scripts/test/mt（已删除） --version <V> --phase cases --case cases/<用例>.json` |
| 顺带修复（**drive-by**） | ✅ | 本树两线 `build.gradle` 的 `exclude("src/generated/**/.cache")` 改为相对模式 `exclude("**/.cache")`（原写法永不命中 ⇒ 产物 jar 带 3 条 `.cache` 条目、本地与 CI 字节不一致）；修复后两线 `build/libs/*.jar` 的 `.cache` 条目 = **0** |
| 26.1.2 迁移 | ⏳ 登记 | 该线**连 zhao 批次都还没迁**（`entries/signs` 17 vs 18）⇒ 迁移顺序必须「先补 zhao、再补 teru」；不得回移该线专有差异（如 `ItemTags.SPEARS`） |

### 游戏内测试资产（2026-09-20 重建，随用例入库）

| 用例 | 覆盖 | 关键读数（两线一致） |
|---|---|---|
| `TERU-SIGN-<V>` | 注册/冻结数值（含 `signs`+`curios:stand` 标签、两个效果 id、四个常量）、主动只能选其它玩家（自身/生物双拒 + 真实按键路径 debug 行）、对**真玩家 bot**（Carpet）**真实施法**的 50% 快照与 `+3` 层（⚠️ 2026-09-28 范围 C 起：单机脚手架命令 `terucastfake`/`terulink`/`teruhit` 已删除，改用 `terucastreal`/`terulinkreal`/`teruhitreal`，见下方范围 C 小节）、生效中不可重复施放（门控 session=0 + 服务端二次校验）、骰神赐福下降沿两分支（`skip` 语义）、效果自检、死亡清场、**自目标防护** | `AP_CRE_CASTREAL:cast=1:target=Bot1:A_t=20:D_t=12:A_c=6:bonus_atk=10:bonus_def=6:base=16:atk_ok=1:def_ok=1:base_ok=1:layers=3:cache=10:armor=0>12:armor_ok=1`（旧读数串为 `AP_F_CASTFAKE:…`）；`AP_GA_GATE:session=0:recast_other=0:layers=7>7`；`AP_G_GUARD:layers=7>7:newt=0>0`；`AP_RD1_R1:caster=0:base=0:armor=0:layers=7`；`AP_RD2_R2:skip=1→0:caster=1`；`AP_RD3_R3:caster=0:layers=5` |
| `TERU-EXTRA-ATTACK-<V>` | 逐层消耗 + 追加攻击力 + 新目标去重 + 0 层不追加（走真实 `Player#attack` ⇒ 骰战攻击修饰器链、目标为 1000 血蜘蛛靶） | `AP_H1_HIT:layers0=5:newt0=0:h0_dmg=208:h0_api=player_attack:h0_layers=5>4:newt=1`；同一靶二次 `h0_dmg=8:h0_layers=4>4`；换靶 `h0_layers=4>3:newt=2`；0 层对照 `h0_dmg=3:h0_layers=0>0:newt=0` |
| `TERU-HUGUANG-ANTIFARM-<V>` | 守卫②（**真实卡牌栏** 插入→卸除→再插入）、守卫①（地面牌被真实拾取但层数不变）、发牌漏斗三点计层（攻击 +2 / 防御 0 / 非卡牌 0 / 背包满走掉落分支 0）、**真死+重生后层数与水位保留** | `AP_E1_EQ:wm=->medium=1:layers=0>1:dl=1`；`AP_E2_EQ:wm=medium=1>medium=1:layers=1>1:dl=0`；`AP_E3_EQ:cards_after=…x1:inv=1>0:wm=medium=1>medium=1:layers=1>1:dl=0`（关键：真的插进去了却一层不加）；`AP_DR_DROP:added=1:ground=1` → `AP_RB5_RB5:inv_atk=2:ground_atk=0:layers=1`；`AP_C4_CARD:filled=36:inv=0>0:ground=1:dl=0`；`AP_RB7_RD:layers=1:wm=medium=1`（重生后） |
| `LULU-SIGN-<V>`（回归） | `BaseSignItem#canBeginSelectorSession` 新增钩子后**其它选择器立牌行为不变**（lulu 的 `allowSelf=true` 自选路径 + 范围能力仍全绿） | 该用例原有 43 断言全 PASS |

> ⚠️ **2026-09-28（范围 C：单人专用测试项清理）——上表三组用例的目标侧已从「FakePlayer / 自身脚手架」整体改为 Carpet 真玩家 bot**：`TERU-SIGN` 的 ③⑤⑥⑦⑧ 相位全部走 `terucastreal`/`terulinkreal`/`terufx <bot>`/`terudie <bot>`；`TERU-EXTRA-ATTACK` 的攻击者 = bot（`teruhitreal`），靶句柄与 bot 的 link 边分开持有；`LULU-SIGN` 用 `luluconfirm <bot>` 走**真门控链路**（`session=1:token_seen=1:confirm_called=1`）+ `/tp <bot> ~ ~ ~24` 后的路由判据（`spider_by_bot=0/12xx` 而 `spider_by_player=-`）。**三条单机专用命令 `terucastfake`/`terulink`/`teruhit` 与 `TeruFakePlayerFactoryClass` 句柄已删除**，`terufx`/`terudie`/`terugate`/`terulinkreal`/`luluconfirm` 改为带目标名（`terugate` 读数 `fake_effect` → `other_effect`）。上表读数串里的 `AP_F_CASTFAKE` 现为 `AP_CRE_CASTREAL`。详见下方「范围 C」小节。

> **本轮新增的 KubeJS 环境坑（写探针必看，各线通用）**：`scripts/test/resources/kubejs/**` 跑在 KubeJS Rhino 上，以下**原版方法不可见**（实测 `TypeError: Cannot find function …`），写脚手架时必须绕开或分层兜底：
> 1. `ServerPlayer#getUUID` → 用本仓既有的容错取值器 `playerUuid(p)`（退到 KubeJS 实体包装的 `p.uuid`）；
> 2. `ServerPlayer#closeContainer` → 它才负责「`containerMenu.removed(player)`（卡牌栏 `saveToDice` 挂在这里）+ 发 `ClientboundContainerClosePacket`」；漏了后者客户端会**一直停在卡牌栏界面**，后续注入的聊天命令全被 GUI 吃掉（**整条用例链一条读数都没有**）。探针 `teruCloseMenu` 手动补齐：`removed` + 按真实 `containerId` 发包 + 复位 `containerMenu`；
> 3. `ItemEntity#setPickupDelay` → 必须**单独 try**（与 `addFreshEntity` 同 try 会让异常跳过添加 ⇒ 实体压根没进世界，读数 `spawn=1` 但永远捡不到）；
> 4. `ItemStack#getOrDefault`（1.20.1 侧）→ 取不到组件就传 `null`（生产方法内部按 `WeaponEnhancement.EMPTY` 处理）；
> 5. `EntityType#getDescriptionId/_holder`、`Item#getClass`、`AttributeInstance#getModifier(UUID)`（1.20.1）同样不可见 ⇒ **不要用 `typeIdOf()`（`getKey(getType())`）判实体类型**：`BuiltInRegistries.ENTITY_TYPE` 是 DefaultedRegistry，未知/反查失败一律回落 `minecraft:pig`（本批实跑把蜘蛛报成猪；可靠判据是 `mob instanceof Spider` 与 `type_req`）。修饰器读数同理：判据用**属性真值**（`p.getArmorValue()`）而不是修饰器对象。
> 6. `Java.loadClass("X").cast(obj)` 不可用（属性查找落在被表示类的静态成员上）⇒ 直接传 `p.level`（Rhino 按运行时类型解析）。
> 7. 死亡相位：`/kill @s` 后客户端会停在死亡界面并把下一次注入当「重生」点击（`GUIDE-BOOK` 用例的老办法）⇒ 新用例统一 `/gamerule doImmediateRespawn true`，死亡后紧接的读数才可信。

---

## 待办交接：新立牌/卡牌批（nardis · mamushi · sherry · hanna + 撕咬 / 龙之咆哮）— 2026-09-27（**只纪录，未动任何代码**）

用户要求（原话）：「提前计划下一步新增内容（只纪录，不动代码）：立牌：绿洲女王立牌（nardis，稀有）、蛟龙立牌（mamushi，传奇）、怪力侦探立牌（sherry，史诗）、人偶师立牌（hanna，稀有）；卡牌：撕咬（战斗牌、蛟龙专属）、龙之咆哮（战斗牌、蛟龙专属）」。

> 本段只是**实施前的规划与本机侦察结论**（2026-09-27 记录）：清单、命名/注册触点、待裁决项、顺序与风险。**尚未新增任何物品/效果/配方/lang/测试资产**；待裁决项定稿后才动代码。本批属**玩家可见新内容** ⇒ 实施时两份 CHANGELOG 必须同步补条目（现在**不**写，避免未落地内容进日志）。

> **实施进展（2026-09-21 补记；26.1.2 侧当时未落地，迁移项见上方清单第 13 / 17 / 18 / 19 条，已于 2026-09-25 完成）**：
> - ✅ **绿洲女王 nardis**（1 号）—— 资产 + 技能 + 临时牌机制，两发布线已落地。
> - ✅ **蛟龙 mamushi**（2 号）+ **撕咬 / 龙之咆哮**（5 / 6 号）—— 资产 + 技能 + 两张专属战斗牌，两发布线已落地。
> - ✅ **怪力侦探 sherry**（3 号）—— 资产 + 技能 + 投掷飞行执行器，两发布线已落地（2026-09-21；三项用户裁决：配方档 = **钻石骰子 + 黄金星盘**、投掷 = **逐 tick 插值飞行**、英文名 = **`Sherry Sign`**）。
> - ✅ **人偶师 hanna**（4 号）—— 资产 + 技能 + 路过判定，两发布线已落地（2026-09-21；四项用户裁决：配方档 = **黄金骰子（无星盘）**、路过半径 = **3 格**、主动冷却 = **全局默认 180 秒**、人偶制作满 7 层 = **归零并转为「人偶完成」**）。原 §3 第 5 条待裁决项（`人偶完成.png` / `人偶制作.png` 的用途）**已由本批技能原文解答**：二者分别是「人偶制作」（层数镜像）与「人偶完成」（完成态）两个效果的图标。⚠️ sherry 的被动「挚友守护」按注册 id 字符串 `astral_dice:hanna_sign` 预留的判定**现已自动生效**（无需回头改 sherry）；另**同步把 sherry 的两处英文引用由 `Puppeteer Sign` 改为 `Hanna Sign`**（hanna 英文名定为 `Hanna Sign`，角色名风格与 `Sherry Sign` 一致）。
> ⇒ 本批 7 件**全部落地**；§0–§3 的「待裁决」条目现已全部作废，仅保留作追溯。
> ⇒ 本段 §0–§3 的「待裁决」条目对**已落地**的三件仅在**追溯**意义上有用；**hanna 相关条目仍然有效**。

### 0. 清单（7 件）与已定/待定字段

| # | 中文名 | 拟定注册 id | 类型 | 品质（用户给定） | 物品层 `Rarity`（既有映射，冻结） | 贴图（仓库根 `images/` 已有） |
|---|---|---|---|---|---|---|
| 1 | 绿洲女王立牌 nardis | `nardis_sign` | 立牌 | 稀有 | `ASTRAL_DICE_RARE` | `绿洲女王立牌.png` ✅ |
| 2 | 蛟龙立牌 mamushi | `mamushi_sign` | 立牌 | 传奇 | `ASTRAL_DICE_LEGENDARY`（**本仓「传奇」用的就是 `UNCOMMON`**，见品质表） | `蛟龙立牌.png` ✅ |
| 3 | 怪力侦探立牌 sherry | `sherry_sign` | 立牌 | 史诗 | `ASTRAL_DICE_EPIC` | `怪力侦探立牌.png` ✅ |
| 4 | 人偶师立牌 hanna | `hanna_sign` | 立牌 | 稀有 | `ASTRAL_DICE_RARE` | `人偶师立牌.png` ✅（另有 `人偶完成.png` / `人偶制作.png`，用途待裁决，见 §3） |
| 5 | 撕咬 | `attack_card_bite` | **战斗牌**·蛟龙专属 | 待定 | 白=`(无)` / 蓝=`RARE` / 紫=`EPIC` / 金=`UNCOMMON` ⇒ **待裁决** | `撕咬.png` ✅ |
| 6 | 龙之咆哮 | `attack_card_dragon_roar` | **战斗牌**·蛟龙专属 | 待定 | 同上 | `龙之咆哮.png` ✅ |

**配方档（本仓规则 = 配方决定品质；同品质存在多个档位 ⇒ 逐件待裁决）**：稀有(RARE) 可选 `基础骰子`（同 经商/扫地机/看板娘/肉弹战车）或 `黄金骰子(无星盘)`（同 史莱姆/上班族）；史诗(EPIC) 可选 `基础骰子`（游戏大师先例）/`黄金骰子+星盘`（大侦探/吸血鬼）/`钻石骰子±星盘`（忍者/占星师/骇客/枪匠）；传奇(UNCOMMON) 可选 `钻石骰子+黄金星盘`（调查员/护法/大当家/风水师）或 `下界合金骰子+黄金星盘`（秘密侦探）。

### 1. 命名/ID 契约（照既有惯例；用户未另行指定前不得改名）

- 立牌类名 = 角色罗马音 + `SignItem`（既有 `ZhaoSignItem`/`TeruSignItem`/`LuluSignItem`… 同形）⇒ `NardisSignItem` / `MamushiSignItem` / `SherrySignItem` / `HannaSignItem`；物品 id = `<角色>_sign`。
- 战斗牌**不新建物品类**：现有 10 张战斗牌全部是通用 `CardItem` + `typeId` 字符串（`ModItems.ATTACK_CARD_*` 逐条 `new CardItem(props.stacksTo(64).rarity(…).component(CARD_USES, AppliedStone.defaultUses("<typeId>")), "<typeId>")`）⇒ 新增两张照此写，注册 id `attack_card_<typeId>`。
- 专属牌复用既有机制：`protected boolean isExclusive()` + `ExclusiveCardUtil` + `owner_uuid` 数据组件 + 标签 `is_exclusive.json`；**随机卡池必须排除**（`RandomCardHandler`）—— 参考既有专属牌（命运的指引 / 活体书页 / 符卡-福 / 符卡-祸）。
- 效果/附件/文案键的命名口径沿用 zhao 批契约（`effect/ModEffects`、`component/ModAttachments`、`tooltip.astral_dice.*`、`astral_dice.guide.entry.*`）。

### 2. 注册与资产触点清单（实施时逐条打勾；路径以 1.21.1 为准，1.20.1 见括号）

**A. 每个新立牌**
1. `item/sign/<X>SignItem.java`（继承 `BaseSignItem`；主动 `handleUse`、被动钩子，若为选择器类再覆写 `selectorActionId()`，必要时 `startActiveLockOnUse`）。
2. `item/ModItems` 注册（`.rarity(<品质映射>)`）+ `init/ModCreativeTabs` 入创造栏。
3. `datagen/ModRecipeProvider` 形状配方（立牌 + 骰子/星盘，**立牌固定中下**）+ 生成物 `recipe/<id>.json`、`advancement/recipes/misc/<id>.json`。
4. 标签：`data/astral_dice/tags/item/signs.json`（1.20.1 为 `tags/items/signs.json`）、`data/curios/tags/item/stand.json`（1.20.1 `tags/items/stand.json`）。
5. 贴图 `textures/item/<id>_sign.png`（自 `images/<中文名>立牌.png` 复制；两条发布线**逐字节相同**）。
6. `datagen/ModItemModelProvider`（两发布线单根 `src/generated/resources`）+ `lang/zh_cn.json` / `lang/en_us.json`（物品名 + tooltip 键）。
7. 手册：`assets/astral_dice/patchouli_books/astral_guide/en_us/entries/signs/<id>.json`（**手册只有 `en_us` 目录**，中英由 lang 键 `astral_dice.guide.entry.*` 承担；现有 signs 目录 **26** 条,2026-10-16 实测）。
8. 若新建效果：`effect/ModEffects`（两线现各 **59** 个,2026-10-16 实测）+ `textures/mob_effect/<effect>.png`（无专用图时按取材规则复用载体物品图）+ lang `effect.*`。
9. 若新增玩家附件：`component/ModAttachments`（1.21.1 视需要 `.sync()`；**1.20.1 新增同步键必须同时进 `SYNCED_KEYS`**）并更新 AGENTS.md 的附件计数（2026-10-16 实测口径 = 注册声明计数：1.21.1 `ATTACHMENTS.register` = **120** / 1.20.1 `AttachedDataKey` 声明 = **122**）。
10. 赏金池：复跑 `python scripts/verify/verify_bountiful_pools.py -Root <该线工作树>`；明星牌入池/出池口径待裁决。
11. AGENTS.md 三处表：**立牌技能表**、**立牌品质表**、效果/附件/数据组件清单；`neoforge-26.1.2` 迁移清单追加迁移项（见 §4）。

**B. 每张战斗牌**
1. `item/ModItems` 注册 `ATTACK_CARD_<TYPE>`（`CardItem` + `CARD_USES` 组件；品质映射见 §0）。**2026-09-26 起战斗牌品质统一为蓝(稀有)**，例外只有名刀/蓄力/全力攻击；撕咬/龙之咆哮 = 奇特；改品质**必须**同步各线 `astral_rews.json` 的 `"rarity"`。
2. `combat/CardRegistry`：`init()` 里注册 `new CardType("<typeId>", false, <uses>, <cost>, <item>, <roller>)`，**并且**在 `defaultUses(String)` 的 `switch` 里补分支（该方法在 `ModItems` 静态初始化阶段就被调用，`CardRegistry.init()` 更晚 ⇒ **不能**只依赖 `BY_ID`，否则耐久静默回退为 10 的既有坑）。
3. 结算/加算落点：`combat/DiceCombatModifiers`（攻击力加算）或该牌自己的 `roller`。⚠️ **随机点数牌必须走** `DiceCombatModifiers.rollDiceDescending(min, max)`（单次随机 + 递减权重）；**禁止**再写「掷两次取最大/最小值」。
4. 标签：`data/astral_dice/tags/item/combat_cards.json`（**战斗牌汇总标签，两线各一份**）+ 专属牌另进 `is_exclusive.json`（1.20.1 同为 `tags/items/`）。
5. tooltip 两行：费用行在最上方、黄色 `费用：◆…`（**本地化标题** lang 键 `tooltip.astral_dice.card_cost` + `◆` 按费用重复；费用由 `CardRegistry.cost(type, player)` 动态给），描述行 `点数 | 剩余次数: X`。
6. lang（中英）+ 手册 `entries/cards_attack/<id>.json`（现有 `cards_attack/` 7 条）。
7. 获取渠道：蛟龙专属 ⇒ 由蛟龙立牌技能（主动或被动）发放/回收，**具体入口与"专属绑定"时机待裁决**；若走随机发放则必须排除（§1）。

**C. 两线对等与测试资产（照 zhao 批）**
- 先 1.21.1 落地 → 按 `docs/compat-1.20.1-forge.md` 同步 1.20.1；共享文件（`lang/*.json`、`ModItems`、`CardRegistry`、探针）单一 owner。
- 探针新增只读读数段（立牌身份/状态、两张战斗牌的费用/耐久/骰点、专属拒绝、被动触发），用例按 zhao 批形态（前置归一化 → 双人 Carpet bot → 断言 `AP_` 读数），并复用 zhao 段的 9 条踩坑 + 2 条工具层坑（见《风水师立牌（zhao）…双人测试流程》段）。

### 3. 待用户裁决（**动代码前必须定稿**）

1. **4 个立牌的主动/被动技能**：名称、数值、时长、冷却、是否目标选择器类（`PLAYER` / `ENEMY_OR_RIVAL` / `allowSelf`）、是否起「锁定(生效中)」态（是否施加自己的计时器）。
2. **两张战斗牌**：费用、耐久（次数）、骰点/效果、品质色；「撕咬」「龙之咆哮」是否为纯攻击加算或有附加效果（造成真伤/多段/对带厄运目标加成等）。
3. **专属牌的获取与回收**：蛟龙主动技能发放？被动触发？使用后是否回收/绑定 `owner_uuid`；是否入赏金池。
4. **配方档位**：每个立牌在 §0 的同品质可选档中取哪一个。
5. **`人偶完成.png` / `人偶制作.png`**：是「人偶师」技能的两个阶段/状态图标（⇒ 需 2 个新效果或 1 个效果 + 1 个 UI 状态），还是别的东西？这决定要不要新建效果与同步键。
6. **英文名**：4 个立牌与 2 张战斗牌（`lang/en_us.json`）的英文命名。
7. **是否同步 26.1.2**：⛔ **2026-10-12 起「各线同批实施」口径已作废** —— 现行 **P1 次要优先级**（见「## 版本优先级与跨线移植纪律」），实施方式见〈子代理与测试环境硬规则〉第 7 条（2026-10-04 用户裁决两级优先模型；本条原文保留仅作追溯）。落地时按 `docs/compat-26.1.2-neoforge.md` 处理平台差异，并补 `src/generated/clientResources` 的 `items/*.json` 物品模型定义（26.1.4+ 硬需求）。

### 4. 实施顺序（裁决后）

① 1.21.1 代码（2026-10-12 起**派子代理编写**（主 Agent 不亲自写代码），「subagent 并行」口径已作废，见硬规则第 7 条）→ ② 1.20.1 同步 → ③ 双线构建 + 全流程冒烟（`preflight→build→env→launch→cases→report→stop`）→ ④ 测试资产（探针 + 用例）并逐条 `--case` 单跑取 PASS（**不要**依赖全目录跑，见下）→ ⑤ 文档（AGENTS.md 三表 + `scripts/test/TESTING-SPEC.md` 附录 A 工程条目）→ ⑥ **两份 CHANGELOG 同步补玩家侧条目**（中英条目数一致）→ ⑦ 本地提交（**不 push**）→ ⑧ 26.1.2 按 **P1 次要优先级**后续落地（⛔ 2026-10-12 起「同批落地」口径已作废 —— 现行见〈子代理与测试环境硬规则〉第 7 条与「## 版本优先级与跨线移植纪律」）+ 三侧读数 diff 一致性测试（`TESTING-SPEC.md` §13.2）。

### 5. 风险与照抄即可避免的坑

- **Rhino 侧**（探针）：顶层 `var`/`function` 重复声明 ⇒ 整脚本加载失败；实例方法必须调在实例上；1.20.1 的 `ModEffects.X` 是 `RegistryObject`，判效果必须 `findEffect(p,"<id>")`。
- **断言侧**：读数必须按实际字段顺序写正则；`zhaocard` 类成对读数用 `before>after`。
- **测试工具侧**：全目录 `--phase cases` 会给另一版本条目写 `SKIP` 记账，`report.md` 自动判定把非 `PASS` 全判 ❌；且其预算是固定 `90+90×用例数`，`MT_CASES_TIMEOUT_SEC` 管不到 ⇒ 一律逐条 `--case` 单跑，必要时用 `mt_report.py collect --version <V> --verdict PASS` 重算并留痕（详见 zhao 测试流程段）。
- **数据生成**：改资源前必须按「Gradle 构建守护规则」第 7 条移开 `run/<子项目名>/mods` 里的旧产物 jar，否则 `runData` 静默用旧代码；两发布线 `exclude("**/.cache")` 口径不得回退。
- **26.1.2 的当前归属（P0，2026-11-11）**：26.1.2 与 `neoforge-1.21.1` + `forge-1.20.1` 同属 **P0 三线**（见「## 版本优先级与跨线移植纪律」）；功能/修复先落三线，实施方式见〈子代理与测试环境硬规则〉第 7 条（基准线派子代理编写、`review-agent` 复核与另一子代理功能审查后移植）。确有不落该线的例外时，必须在本清单追加迁移项。

---

## Carpet: NeoForged（玩家 bot / 双人联动测试）— 2026-09-27

用户要求（原话）：「向 1.21.1 和 1.20.1 测试端插入 Carpet: NeoForged 模组（Fabric Carpet 的 Forge/NeoForge 移植，https://github.com/chililisoup/neoforge-carpet）……同时 clone 源代码到本地用于分析功能（1.21.1 为 master 分支，1.20.1 为 1.20.1 分支）……在测试脚本中，插入 `/player` 命令用于创建玩家 bot，该 bot 可被用作测试 2 人及更多玩家的联动功能；使用 `/kill` 命令击杀 bot 玩家可使其退出……26.1.2 版本不使用该模组，mojang 在高版本加入了可以创建 bot 的管理员指令。后续再进行学习。」

**动机**：单人测试世界此前**没有第二名真实玩家** ⇒ teru 降神的「另一名玩家」只能用 FakePlayer（不在玩家列表 ⇒ 施法者侧指针每 tick 被判链接失效、读数只能取在施法同一次调用内）或「自身脚手架」（施法者 = 目标）。Carpet 的 `/player` bot 是**真 ServerPlayer**，于是补上了三条此前覆盖不到的语义：真实双人链接跨 tick 存续、目标中途离线/死亡后的施法者侧自愈、**被指定者（bot）真实近战**触发的狐光「新目标」消耗。

### 装配（各线机制不同，禁止照抄）

| 线 | 机制 | 闸门读数 |
|---|---|---|
| **1.21.1** | `mt_env（已删除）` 的 `$script:CarpetByVersion['1.21.1']` → Modrinth Maven `maven.modrinth:neoforge-carpet:lnOeoKcQ`（`neoforge-carpet-1.21.1-1.0.8+v251027.jar`，1498683 B，sha1 `fffcc899…`）下载进 `run/neoforge-1.21.1/mods`（NeoForge 1.21.1 无 reobf，生产 jar 即 Mojmap 命名） | `CARPET_LOADED=true` |
| **1.20.1** | **`forge-1.20.1/build.gradle` 的 `modImplementation "maven.modrinth:neoforge-carpet:XMYeNIOx"`**（`forge-carpet-1.20.1-1.0.8+v251027.jar`，1740072 B，sha1 `e9406d06…`）；`mt_env` 对该版本只回显来源 + 清理 `run/forge-1.20.1/mods` 里的历史副本 | 同上 |
| **26.1.2** | **不装**（用户裁决：该线用 Mojang 自带 bot 管理指令，后续再学） | 无闸门 |

为什么 1.20.1 必须走 build.gradle：Modrinth/CF 给的是**生产(SRG)字节码 + SRG refmap** 的 Forge jar，手工放进 `run/mods` 既不会被重映射、refmap 也不会被改写 ⇒ **mixin 静默失效**（与 FerriteCore/Jade/collective/superflat 同一类限制）。实测 MDG 解析后 `caches/9.2.1/transforms/…/neoforge-carpet-XMYeNIOx.jar` 内确有 `carpet.mixins.json` + `carpet.refmap.json`（150 KB）。

`mt_launch（已删除）` 的硬闸门：`Test-MtModLoaded 'carpet'`（NeoForge 读 latest.log 已加载清单行的 `(carpet)`，Forge 读 debug.log 的 `Found valid mod file … with {carpet} mods`；**只认清单行**，避免把存档里的 `carpet (version X -> MISSING)` 误判成已加载）⇒ 缺装载直接 `MT_LAUNCH: ERROR`；唯一例外 `MT_ALLOW_NO_CARPET=1`（对照实验，留 WARN）。

### 源码分析（本地 clone 在 gitignore 的 `temp/` 下）

- `temp/carpet_src/1.21.1`（branch `master`，HEAD `44360a0` = 1.0.8）、`temp/carpet_src/1.20.1`（branch `1.20.1`，HEAD `4b3f3ddc` = 1.0.8）；经本地代理 clone。
- 关键类：`carpet/commands/PlayerCommand.java`（`/player` 全部子命令）、`carpet/patches/EntityPlayerMPFake.java`（bot 生命周期）、`carpet/CarpetServer.java`（命令注册）、`carpet/api/settings/SettingsManager.java` + `carpet/CarpetSettings.java`（`/carpet` 规则表）。
- **全量命令面**（两线基本一致；1.20.1 多一个 `/tick`）：`/carpet <rule> <value>`（`/carpet list|defaults|setDefault|removeDefault`；1.21.1 **93** 条 `@Rule`，1.20.1 **97** 条）、`/player`、`/spawn`、`/counter`、`/log`、`/profile`、`/info`、`/distance`、`/perimeterinfo`、`/draw`、`/track`、`/script`、`/tick`（仅 1.20.1）、dev 环境另有 `/testcarpet`；vanilla `/perf` 在非专用服务器也会被 Carpet 注册。
- **`/player` 子命令**：`spawn [in <gamemode>] [at <pos> [facing <rot> [in <dim> [in <gamemode>]]]]`、`kill`、`shadow`、`stop`、`use|jump|attack|drop|dropStack|swapHands [once|continuous|interval <ticks>]`、`drop|dropStack <all|mainhand|offhand|slot>`、`hotbar <1-9>`、`mount [anything]`、`dismount`、`sneak|unsneak`、`sprint|unsprint`、`look <north|south|east|west|up|down|at <pos>|<rot>>`、`turn <left|right|back|<rot>>`、`move [forward|backward|left|right]`。
- **bot 语义（源码级，已实测）**：
  - `EntityPlayerMPFake#createFake` 用**离线 UUID** 兜底（规则 `allowSpawningOfflinePlayers=true` 默认）⇒ bot 名不必是真实账号；入口 `CommandHelper.canUseCommand(source, CarpetSettings.commandPlayer)`，`commandPlayer="ops"` ⇒ **需要 OP**（单机开作弊 = 权限 4）。
  - bot 是**真 ServerPlayer**：进玩家列表（`list=N`）、参与 tick、可被命令/选择器当目标；连接实现是 `NetHandlerPlayServerFake` —— 探针用 `"" + player.connection` 的 toString 判定 `bot=1`（Rhino 下 `getClass()` 不可用）。
  - `kill()`（无参；vanilla `/kill <name>` 与 `/player <bot> kill` 都落到它）⇒ `kill(Messenger.s("Killed"))` ⇒ `connection.onDisconnect(...)` ⇒ 玩家列表移除，日志 `Bot1 lost connection: Killed`；`die()` 也调 `kill(死亡消息)` ⇒ **`/kill` 就是让 bot 退出**（不会躺在死亡界面）。
  - **bot 的背包/手持/属性跨用例重跑保留**（走正常存档）⇒ 用例必须 `/clear <bot>` 归一化。
  - `cantReMove` 拒绝真实玩家 ⇒ `/player <真实玩家> kill` 无效（只能 kill bot）；`/player <name> shadow` 是「真玩家转 bot」的另一条路（本批未用）。
- **复用片段（新用例要在游戏内造 bot 时照抄这五行）**：`/carpet allowSpawningOfflinePlayers true`（规则面，默认已是 true，显式写更稳）→ `/player <bot> spawn at ~3 ~ ~1`（建 bot，继承施法者的维度/朝向/游戏模式，`at` 可省）→ `/clear <bot>`（**必须**，见踩坑 1）→ 断言 `/astralprobe terubot <tag> <bot>` 得 `found=1:…:bot=1:…:list=N` → 收尾 `/player <bot> kill`（或 vanilla `/kill <bot>`）后再断言同命令得 `found=0`（`list` 相应减 1）。

### 游戏内测试资产（两线同步）

- 探针 teru 段新增（命令名两线一致）：`terubot <tag> <name>`（只读身份/在线名单）、`teruequipbot`（给 bot 装骰子 = 骰战链硬前提）、`terublessreal <tag> <give|clear> <name>`（给/撤 bot 的骰神赐福）、`terucastreal`（**真实施法**指向真实玩家，且**不**自动收尾 ⇒ 可跨 tick）、`terureadreal`（跨 tick 读施法者侧 + 目标侧）、`teruendreal`（显式 `endDescent` 并读双侧归零）、`teruhitreal`（**攻击者 = 真实 bot** 的真实近战，复用 `meleeHit`）。
- 用例：`scripts/test/cases/BOT-2P-1.21.1.json` / `BOT-2P-1.20.1.json`（84 步 / 43 断言）——bot 生命周期与命令面、真实双人降神（快照 + 双侧派生值）、跨 tick 链接存续、被指定者真实近战触发狐光「新目标」消耗（含同靶对照）、三种收尾（`/player kill` 登出 / 显式 `endDescent` / `/kill` 真实死亡）后施法者侧同 tick 自愈。
- **实测（2026-09-27，两线各跑一次全流程，均通过）**：1.21.1 与 1.20.1 全流程（preflight → build → env → launch → cases → report → stop）均 **PASS**，用例 **5/5 PASS**（新增 `BOT-2P` + 回归 `TERU-SIGN`/`TERU-EXTRA-ATTACK`/`TERU-HUGUANG-ANTIFARM`/`LULU-SIGN`，⇒ Carpet 的 200+ mixin 未影响既有行为）；报告 `scripts/test/reports/20260920-114651/{1.21.1,1.20.1}/report.md`。闸门读数：1.21.1 `Carpet: NeoForged 1.4.147+v1.0.8-251027 (carpet)`；1.20.1 `Found valid mod file neoforge-carpet-XMYeNIOx.jar with {carpet} mods - versions {1.4.112+v1.0.8-251027}`（Carpet 自身的内部构建号两线不同，属正常）。
- 关键读数（两线逐字段一致）：`AP_CRE_CASTREAL:cast=1:target=Bot1:A_t=20:D_t=12:A_c=6:bonus_atk=10:bonus_def=6:base=16:atk_ok=1:def_ok=1:base_ok=1:layers=3:cache=10:cache_ok=1:armor=0>12:armor_ok=1`；跨 tick `AP_RDK_KEEP:caster=0:target=1:cache=10:ap=16:dp=8:armor=12:armor_mod=12`（FakePlayer 路径下一 tick 就会被清零）；`AP_HR1_HITREAL:t_newt0=0:h0_dmg=42:…:t_newt=1` → `AP_RDA1_A1:layers=2:…:cache=10`（新目标消耗 1 层）→ `AP_HR2_HITREAL:t_newt0=1:h0_dmg=24:…:t_newt=1` → `AP_RDA2_A2:layers=2`（同靶不再消耗；两次掉血差 18 = `base 16 + 剩余层数 2`）；`/player Bot1 kill` 后 `AP_RDG_GONE:cache=0:armor=0:armor_mod=0`、`/kill Bot2` 后同形 ⇒ 链接目标离线/死亡时施法者侧自愈。

### 踩坑（本批实测，写用例必看）

1. **bot 玩家数据持久**：第二次跑同一用例时 Bot1 仍握着上一轮 `/item replace` 给的铁剑 ⇒ 施法快照 `A_t` 20→25、`bonus_atk` 10→12、`base` 16→18、`cache` 10→12，断言整段失效。⇒ 建完 bot 立刻 `/clear <bot>`（curios 槽里的骰子不在背包，`/clear` 不影响）。
2. **进世界后若暂停菜单开着，所有注入被吞**：一次重跑时日志只有 `Saving and pausing game...`、连一条 `AP_` 都没有、43 断言全 FAIL。⇒ 重跑前确认没有暂停菜单（激活游戏窗口按 ESC 回到游戏）；`mt_case` 的 `ESC_SKIP: pause-lock 生效 + -NoEsc` 表示它**不会**替你按 ESC 归一化。
3. **join/leave 文案是本地化的**（`Bot1加入了游戏` / `Bot1退出了游戏`）⇒ 断言必须用**语言无关**判据：`Bot1\[[a-z]+\] logged in with entity id [0-9]+`（登录）与 `Bot1 lost connection: Killed`（退出），不要用 `joined/left the game`。
4. `terucastreal` 内部的 `teruClearState(目标)` 会**清掉目标身上的骰神赐福**（脚手架归一化）⇒ 施法读数里 `t_bless=0:t_skip=0:t_prev=0` 是预期值；骰战链在 bot 首次攻击时自动补赐福（`HR1` 读数可见 `t_bless=1`）。
5. 降神效果实例是**无限时长**（`t_fx_d=0/2147483647`）⇒ `teruTargetRead` 的 `t_fx_d` 断言只写 `[0-9]+/[0-9]+`，不比精确值。
6. 骰战链（含狐光追加攻击）的前提（**2026-09-26 修订**）：**主手近战武器** + **目标属于骰战适用目标 `isBlessingTarget`**；**装备骰子时另需骰神赐福**。⚠️ 旧口径「`diceStack == null` 处直接 return」**已废除** —— 未装备骰子**仍进骰战**（双方骰点恒 0）；因此**未装骰子也能消费狐光额外攻击**（攻击修饰器链照常求值，`descendExtraAttack` 不再被骰子闸门拦下）。读数为「没反应」时按新前提逐条排查（是否近战武器 / 目标是否属于 `isBlessingTarget` / 装备骰子时是否有赐福），**别再套用旧的「没骰子就没有额外攻击」结论**。

---

## 风水师立牌（zhao）+ 符卡-福 / 符卡-祸 —— 双人测试流程 — 2026-09-27

用户要求（原话）：「创建新测试流程，测试风水师立牌以及关联的符卡-福和符卡-祸。使用 carpet 完成双人测试。」

**范围**：本批**只做测试资产**（探针 zhao 段 + 4 条用例），**产品代码零改动** —— `zhao_sign` / `fu_card` / `huo_card` 的功能在 2026-09-26 批次已落地。语义契约 = 冻结件 `docs/features/fengshui-sign-spec.md`（§14 的 Q1–Q4 裁决、§14.5–§14.12 已回填），用例只对该契约取证；本批未新增/修改任何 CHANGELOG 条目。

### 资产（两线同步）

| 资产 | 路径 | 规模 |
|---|---|---|
| 探针 zhao 段 | `scripts/test/resources/kubejs/{1.21.1,1.20.1}/server_scripts/astral_bugfix_probe.js` | 两线**逐字节相同**的 1081 行块（插在 `ServerEvents.commandRegistry(...)` 之前：1.21.1 自 ≈6354 行起）＋ 分发表 25 条（插在 `teruclear` 分发块之后） |
| 立牌用例 | `scripts/test/cases/ZHAO-SIGN-{1.21.1,1.20.1}.json` | 142 步 / 50 断言 |
| 符卡用例 | `scripts/test/cases/FUHUO-CARD-{1.21.1,1.20.1}.json` | 137 步 / 46 断言 |

⚠️ **改探针必须冷启动**：KubeJS 的 `/kubejs reload` **不重绑 Brigadier 命令** ⇒「`--case` 复用在线客户端」只在**探针未改动**时成立；动过探针就要重新 `--phase launch`。

### 探针命令（25 条，两线同名同参；读数行前缀 `AP_<tag>_`，除基线/脚手架外全部只读）

| 组 | 命令 |
|---|---|
| 基线/归一化 | `zhauprep <tag> [clear]`（给自身 风水师立牌 + 骰子 + 铁剑，清卡/状态/效果/计时器/出牌轮）、`zhaoclear <tag> [name]`、`zhaosign <tag> <name> <zhao\|fen\|none>`（给真实玩家/bot 装备或卸下立牌） |
| 发牌/归属 | `zhaogive <tag> <fu\|huo> <n> [name]`（给**受赠者**，绑定非获得者）、`zhaosethuo <tag> <n> [name]`（张数设 n + 立即镜像厄运 + 计时器解耦证据） |
| 只读 | `zhauread <tag> <phase> [name]`（全量状态）、`zhaureg <tag>`（注册/冻结数值/标签/cardByTypeId） |
| 施法与门控 | `zhaocast <tag> <self\|name\|mob> [name]`（服务端权威 `applyBlessing`）、`zhaogate <tag> <self\|name> [name]`（真实选择器路径 `performSkillForCurio` → `confirm`） |
| 骰点被动 | `zhaodice <tag> <1\|6> <times>`、`zhaodedup <tag> <1\|6>`（同 tick 两次判定 ⇒ `tryClaimDiceJudgment` 去重） |
| 效果/溢出 | `zhaobless <tag> <give\|clear> [name]`（骰神赐福：施加走原版 `/effect give`、移除走**内部通道** ModEffectRemoval）、`zhaoheal <tag> <amount> <gap> [name]`、`zhaoseq <tag> [name]`（溢出链整跑 10/0、6/4、0.5/0、0.5/0、4/4 收进**一条**读数）、`zhaofx <tag> [name]`（外力移除白泽赐福 → 下一 tick 自检） |
| 符卡 | `zhaocard <tag> <fu\|huo> <self\|name\|mob> [name] [owner]`（主手 → `tickHeldSelector` → confirm **会话路径**）、`zhaoplay <tag> <fu\|huo> <self\|name\|mob> [name] [owner]`（直接 `playFromSelector` 权威路径）、`zhaohand <tag> <fu\|huo> <main\|off>`（§14.11）、`zhaofu <tag> <times>`（连用 n 次，逐次 `ok/play/max/fubonus/cool`）、`zhaohuotick <tag> <now\|force> [name]`、`zhaohuobox <tag> <main\|off\|ender> [name]`、`zhaodrop <tag>`（真 `ServerPlayer#drop`） |
| 生命周期/收尾 | `zhaolife <tag> <die\|relogin> [name]`、`zhaolink <tag> <read\|call>`（心意相连）、`zhaonuclear <tag>`（清卡/效果/状态/计时器 + 卸立牌 + 清主手） |

### 双人怎么造（复用上一节的五行）

`/carpet allowSpawningOfflinePlayers true` → `/player Bot1 spawn at ~3 ~ ~1` → `/clear Bot1` → 断言登录行 → 收尾 `/player Bot1 kill`（或 vanilla `/kill Bot1`）→ 断言 `Bot1 lost connection: Killed`。**本批新增的归一化要求**：bot 的 **curios `stand` 槽 + 7 个 zhao 附件跨轮保留**，所以每条用例开头都必须先 `zhauprep` / `zhaoclear`（同时清背包**与地面**的卡、清白泽/厄运/骰神赐福、回满血、把 bot 拉回主手位），否则上一轮残留会直接污染 `z_fu`/`z_huo` 计数。

### 覆盖（4 条用例；两线各跑一次，均 PASS）

- **`ZHAO-SIGN`**：注册冻结值（物品 id / 动作 id / `HEAL_AMOUNT=2` `DAMAGE=1.0` `CURSE_PERIOD_TICKS=2400` `DURATION_TICKS=MAX_VALUE` `MAX_RECHARGE=5` / `astral_dice:signs` + `curios:stand` 标签）；`zhaocast` 门控（**生物被拒 / 自身放行**）；双人施法 + **完美帮手**（断言用 `t_fen_delta=1`，**不比 `z_fen` 绝对值** —— 大当家立牌会被动积累养精蓄锐）；**心意相连**（team 0→1、`granted=1`）；结束判定的**下降沿**（已带骰神赐福 ⇒ `skip=1` 跳过本次，随后真结束）；`zhaoseq` 溢出链 + 结束归零**无残留**；`zhaofx` 外力移除后下一 tick 自检（`active=0`）；`zhaolife die/relogin`；**`/effect clear` 拦截证明**（外部移除被取消 ⇒ bot 仍 `z_bless=1`）；收尾真实 `/kill Bot1`。
- **`FUHUO-CARD`**：符卡-福 对 bot **+2** 治疗；`zhaofu 10` 净 0（消耗 1 / 返回 1）+ `min(9,1+extra)` 封顶 + 专属拒绝链；专属牌在**选择器开局与服务端权威两处都被拒**；§14.11 主手唤起 / 副手不唤起；符卡-祸 对 敌对/同队/自身/生物；厄运层数 = 主物品栏 **+ 副手**（**末影箱不计**）；2400 tick 结算按**结算时刻**张数；`timer_same=1`（计时器与张数解耦）；**丢弃必须成功**（`dropped=1:inv=1>0:ground=0>1`）；骰点被动 1/6 与同 tick 去重、卸下装备后 no-op。
  ⚠️ 「符卡-祸 禁止丢弃」已于 **2026-09-20 按用户裁决整体移除** ⇒ 用例断言的是**丢弃成功**；冻结规格 §3.3 / §14.1 里那句已过期。

### 实测（2026-09-27，两线各 7/7 PASS）

- 逐条：`ZHAO-SIGN`（192 步 / 142 步 + 50 断言 / **0 FAIL**）、`FUHUO-CARD`（183 步 / 137 + 46 / **0 FAIL**）＋ 5 条回归 `BOT-2P`、`LULU-SIGN`、`TERU-EXTRA-ATTACK`、`TERU-HUGUANG-ANTIFARM`、`TERU-SIGN` 全 **PASS**；两线收尾闸门一致：`CARPET_LOADED=true`、`MT_ASSERT_KUBEJS: PASS — server.log 0 errors`、`MT_ASSERT_CRASH: PASS — 无 crash-reports`。
- 报告：`scripts/test/reports/20260920-114651/1.21.1/report.md` 与 `.../1.20.1/report.md`，结论均 **✅ PASS**。
- ⚠️ **「全目录跑」与报告自动判定互相打架（本批实测踩到，两条工具层坑）**：
  1. `--phase cases`（不带 `--case`，即 run-dir）会给**另一版本**的条目写 `SKIP` 记账；而 `report.md` 的自动判定是「`cases` 字典里非 `PASS` 即 ❌」（`mt_report.py` 的 `$allPass` 只判 `-ne 'PASS'`），`SKIP` 因此把整版判失败（`SUMMARY.md` 侧判据反而容忍 `SKIP` —— 两处口径不一致）。实测形态：`phases` 为空、7 条真用例全 `PASS`，`report.md` 仍给 ❌。**混用「全目录跑」与「`--case` 单跑」后**用编排器接口重算并留痕：`python scripts/test/mt_report.py collect --version <V> --verdict PASS`（本批 1.21.1 即按此重算；单跑 `--case` 不写 `SKIP`，所以 1.20.1 走自动路径就是 PASS）。
  2. 全目录跑的**预算公式是固定的 `90 + 90×用例数`（7 条 = 720s）**，`MT_CASES_TIMEOUT_SEC` 只影响外层阶段预算、**管不到内层**该公式；7 条重用例（实测 ≈140s/条）必然超预算被截断，**剩余用例直接不再执行**（本批实测两次，都在第 5 条之后被杀，`TERU-SIGN`/`ZHAO-SIGN` 从未轮到）⇒ 复核请逐条 `--case` 单跑。

### 未覆盖（如实登记）

`zhaogate` 的**真实按键会话路径**（`performSkillForCurio` → `confirm`）本批**未进用例** —— 立牌的「按键 → 会话」接线与其余选择器立牌共用 `BaseSignItem` / `TargetSelectionManager`，该共享路径已由 `LULU-SIGN` / `TERU-SIGN` 覆盖；本批的立牌门控改从**服务端权威入口**取证（生物被拒 / 自身放行）。另：跨维度选择、26.1.2 一致性测试均未覆盖（26.1.2 本批**零改动**；该线三侧读数 diff 仍待补，见 `TESTING-SPEC.md` §13.2）。

### 踩坑（本批实测，写用例必看）

1. **Rhino 同作用域重复 `var` / `function` 声明 ⇒ 整个探针脚本加载失败**（`TypeError: redeclaration of var …`，表现为 `/astralprobe` **一条命令都没有**、launch 闸门报 61 条 KubeJS 错误）。本批因 `EffectCardPeriodClass` 与既有声明重名踩过一次 ⇒ 给探针加段前先扫「顶层名是否与既有重复」（探针里已有该自检）。
2. **实例方法必须调在实例上**：`stack.getItem().playFromSelector(...)`。对类调用（`SomeItemClass.playFromSelector(...)`）会抛 `InternalError: Java class "…" has no public instance field or method named "playFromSelector"`。
3. **1.20.1 的 `ModEffects.X` 是 Forge `RegistryObject`**：`p.hasEffect(ModEffects.X)` / `new MobEffectInstance(ModEffects.X, …)` 会触发 KubeJS 的注册表强转（`RegistryInfo.wrap` → `UtilsJS.getMCID`），抛 `ResourceLocationException` / `NPE: No such element with id null in registry minecraft:mob_effect`，**且该异常逃出 JS `try/catch`**（`guard` / `zhaoBool` 都捕不到）⇒ 判效果一律用 `findEffect(p, "<id>")` **字符串匹配**；施加骰神赐福用 `/effect give`，移除用内部通道（本批 1.20.1 客户端中途退出即因此）。
4. **断言正则必须按实际字段顺序**：`zhaoStateRead` 的顺序 = `z_fu, z_huo, z_equipped, z_active, z_skip, z_prev, z_fx, z_fx_on, z_over, z_rem, z_ap, z_mis, z_mis_on, z_mis_fx, z_next_delta, z_play, z_max, z_bonus, z_fubonus, z_cool, z_fen, z_team, z_links, z_hp, z_maxhp, z_bless, z_alive, z_hand, z_off`（`z_mis` 系列在 `z_hp` **之前**；`z_fx` 在 `z_fx_on` 之前）。`zhaocard` 行的 `owner=…` 与 `can_use` 之间**夹着** `hand=…`；`zhaocard` 的 `play/max/fubonus/cool` 是 `before>after` **成对**，`zhaoplay` 是**单值**。本批 17→16→4→1 条断言 FAIL 全部是这类字段序/形态问题。
5. **单用例注入步骤多 ⇒ 会撞默认 180s 闸门**（实测分别在 107/201、118/186 处超时）⇒ 合并步骤（5 次治疗 → `zhaoseq`、10 次出牌 → `zhaofu`）+ 压缩等待，并以 `MT_CASE_TIMEOUT_SEC=300` 跑（全目录 `MT_CASES_TIMEOUT_SEC=2400`）。
6. `zhaoclear` 会**回满血并复位养精蓄锐** ⇒ `zhaoheal` 的 `hp0` 必须读在压血之后、断言读 `heal` 之后（clamp 后值）；`zhaoheal` 与 `zhaoclear` 之间不要插别的读数步骤。
7. **用例 JSON 里的 `{` 必须写成 `\\{`**：断言文本含 `{` 时写单反斜杠会让整份 JSON 解析失败（`--- JSON …` 报 invalid escape）。
8. **参数位写错会让该步静默不产出读数**：`zhaocard` / `zhaoplay` 的尾部是 `[name] [owner]` 两个位置参数，本批误写成 `… Bot1 - Bot1`（多一个 `-`）导致该步零读数、无任何报错。
9. 1.20.1 的 `zhaohuobox ender` 计时器要到**下一个 tick** 才清 ⇒ 该断言要么等一拍、要么只断言张数与效果。

---

## 蛟龙立牌（mamushi）+ 撕咬 / 龙之咆哮 —— 双人测试流程 — 2026-09-28

用户要求（原话）：「对蛟龙立牌以及关联卡牌执行验证。随后对之前遗留测试项进行补全测试。」

**范围**：本批以**测试资产**为主（探针 mamushi 段 + mamushi 用例），**外加一处经用户裁决的 1.20.1 产品修复** —— 1.20.1 `DragonCardUtil#convertEquippedBites`（骰子卡牌栏「撕咬 → 龙之咆哮」转换）原先与规格/1.21.1 语义不符（多销毁卡牌，实测 `maxCost=9/7/4` 只留 **3/1/0**，规格与 1.21.1 为 **3/2/1**）⇒ 已按 1.21.1 `convertEquipped` 改写为「基准扣除 + 逐项累加判超支」（用户 2026-09-28 裁决 A：对齐 1.21.1/规格；**1.21.1 侧零改动**）。其余产品功能在 2026-09-27 批次（`4fa9c907`）已落地并经 R1/R2 代码级二重验证。语义契约 = 冻结件 `docs/features/mamushi-sign-spec.md`（§0 四项用户裁决、§1 冻结常量/键名、§2 技能语义、§3 实现落点、§6 交叉验证清单、§7「需游戏内读数」边界）。本批同时修掉 `LOCK-OFFLINE-*` 遗留草稿的用例缺陷并首次跑通（见下方「遗留项」）。

### 资产（两线同步）

| 资产 | 路径 | 规模 |
|---|---|---|
| 探针 mamushi 段 | `scripts/test/resources/kubejs/{1.21.1,1.20.1}/server_scripts/astral_bugfix_probe.js` | 两线**逐字节相同**的 2137 行 impl 块（插在 `ServerEvents.commandRegistry(...)` 之前）＋ 166 行 dispatch（插在 `// NARDIS-DISP-END(插入器用)` 之前）；插入器 `temp/build_block（已删除） -Name mamushi`（幂等：按标题行 + `// MAMUSHI-IMPL-END` / `-DISP-END` 整段摘除重插） |
| 用例 | `scripts/test/cases/MAMUSHI-{REG,PASSIVE,DRAGON,ACTIVE,COMBAT,GUARD}-{1.21.1,1.20.1}.json` | 12 个文件（两线同构，仅 `case_id`/`version` 不同） |
| 采集脚手架 | `temp/MAMUSHI-COLLECT-{1.21.1,1.20.1}.json` | 219 步、**零行为断言** ⚠️ **不得放进 `cases/`**（会被 `--phase cases` 全量枚举并记成 PASS = 假绿）；只用于「一次冷启动把全部读数打进日志」 |

### 探针命令（17 条，两线同名同参；读数行前缀 `AP_<tag>_`，除基线/脚手架外全部只读）

| 组 | 命令 |
|---|---|
| 基线/收尾 | `mamuclear <tag>`（清两张专属牌 + 立牌 + 骰子 + 效果 + 锁存 + 冷却 + 出牌轮 + 测试筹码，并打全量快照 `ZERO_*`）、`mamuprep <tag> [bot]`（装立牌 + 骰子 + 铁剑；给 bot 时另报 `bot_clear/bot_sign/bot_dice/bot_stand` 回读证据） |
| 只读 | `mamureg <tag>`（物品/效果 id、`REG_CONST` 逐条冻结值 `x=…:x_ok=0/1`、标签成员、`typeId`↔物品）、`mamuread <tag> <phase> [name]`（六行 `_MAW/_MCARD/_MDICE/_MFX/_MCD/_MBASE`） |
| 被动/发放 | `mamuawake <tag> <set\|add> <n> [name]`、`mamugive <tag> <giver> <receiver>`、`mamubatch <tag> <cap\|three\|four\|twice\|other\|nosign> <n1> <n2> <n3>`（同一 tick 内多受益人 ⇒ 单次封顶 3）、`mamuwatch <tag> <count\|self\|give15\|random\|random2\|selfonly> [name]`（逐目标 `rows`：`has_any_before` + 本拍实发张数） |
| 真龙形态/转换 | `mamuform <tag> <mark\|on\|off> [name]`、`mamuconv <tag> <inv\|dice> [arg] [name]` |
| 主动/冷却 | `mamucast <tag> [self\|noop] [name]`（真实主动路径）、`mamucd <tag> <read\|fresh\|past\|present\|busy\|cast\|recast>`、`mamucore <tag> <ready\|charge\|nocharge>`（**需要 ≥1 个筹码槽** ⇒ 前面必须 `equipslot dice "astral_dice:golden_dice"` 之类，基础 `astral_dice:dice` 在 0★ 给 0 槽） |
| 战斗牌/命中 | `mamubite <tag> <clean\|light\|three\|dragon>`（撕咬：触发赐福 +1 层/张、锁存、`min(觉醒,4)` 实时）、`mamuroar <tag> <read\|apply> [name]`（**直调产品 `applyRoarDebuff`**，与命中路径同一份代码）、`mamujump <tag>`（真实近战 + 护甲/修饰器读数 + 减伤对照） |
| 专属守门/生死 | `mamuguard <tag> <mark\|seven>`（`isExclusive` / `canUse` / **服务端真 `CardInventoryMenu` 的 `mayPlace`** / 不在随机池）、`mamudie <tag> <keepinv>`（真死亡 + 原版 `getPlayerList().respawn` 真重生；`latch_kept` 期望 0 —— 规格 §1 明确锁存不 `copyOnDeath`） |

### 多人怎么造

`/carpet allowSpawningOfflinePlayers true` → `/player Bot1|Bot2|Bot3 spawn at ~±3 ~ ~1` → **立刻 `/clear BotN`** → 每条用例开头 `mamuclear` + `mamuprep` 归一化 → 收尾 `/player BotN kill` + `mamuclear`。
**现场要 4 人**（自己 + 3 bot）：「单次发牌事件封顶 3 层」的**上界**需要同一 tick 内 ≥3 个不同受益人。
⚠️ **`/kill @s` 的死亡界面会吞掉之后所有注入**：真人玩家死亡时客户端打开死亡界面（没有聊天栏）⇒ 其后**所有聊天注入整段被吞**（本批实测：`/kill @s` 之后步骤全丢，紧随的独立用例 8 条断言全 FAIL 且该标签全会话命中 0）。**现行口径**：环境不变量由 `mt_launch（已删除）` 在进世界后注入 `/gamerule doImmediateRespawn true`（硬闸门 + 原版回显自证，见 TESTING-SPEC §10-31）⇒ 客户端**根本不创建死亡界面**，`/kill @s` 与 `mamudie` 都安全；死亡保留仍优先走 `mamudie`（服务端真重生，一次执行内拿全读数）。
⚠️⚠️ **`mamudie` 自身并不能避免死亡界面**：旧注释「客户端收到 `ClientboundRespawnPacket` 后自动离开死亡界面」已被 2026-09-28 实测**推翻**（死亡包带 `PacketSendListener`、写盘走事件循环 ⇒ 可能晚于重生包到达，界面随后被新建并永久驻留；同刻服务端 `respawn_ok=1:p_alive=1`）。详见踩坑 10 与 TESTING-SPEC §10-31。

### 覆盖（6 条用例 × 2 线）

- **`MAMUSHI-REG`**：§1 冻结常量逐条（`awk_max=8` / `cap=3` / `bite_cap=4` / `dragon_bonus=5` / `range=12` / `max_t=32` / `forced=1200` / `bite_cost=2` `bite_uses=1` `bite_atk=3` / `roar_cost=3` `roar_uses=5` `roar_atk=3` `roar_ticks=1200` `roar_amp=2` `break_delta=-8`）、物品与效果 id、`typeId`↔物品、4 个标签成员、专属守门注册面。
- **`MAMUSHI-PASSIVE`**：觉醒按受益人去重 + 单次封顶 3 + 自己给自己 +0 + 非佩戴者不计（`mamubatch` 的石器口径：`three` 1→4→7 各 +3、7→8 只 +1 = `AWAKEN_MAX` 截断、`twice` 同一人两次只 +1）；**撕咬**：1 张触发赐福 +1 层、`latch` 锁存且**耐久被消耗后仍在**、`ap += min(觉醒,4)` 实时、7 层 + 撕咬 ⇒ 立即进真龙。
- **`MAMUSHI-DRAGON`**：8 层 ⇒ `mamushi_dragon` 常驻 + 攻击力 **+5**（`ap 6→11`）、摘下 ⇒ 回 6；牌转换（背包/副手/骰子栏 撕咬→龙之咆哮、费用 2→3、放不下丢弃、`owner_uuid` 绑定保留、幂等）。
- **`MAMUSHI-ACTIVE`**：主动自身 1 张（非真龙=撕咬 / 真龙=龙之咆哮）、目标集合（同维度 / 距离 ≤12 / 距离升序）、**D1「发放前判定目标无卡 ⇒ 额外 +1 张」**、无合格目标仍成功、强制冷却 1200 且**不可被减免绕过（含电流核心被拒）**。
- **`MAMUSHI-COMBAT`**：龙之咆哮命中侧 —— `applyRoarDebuff` 两拍 ⇒ `缓慢 III`（`slow_amp_ok=1`）+ `dragon_roar_break`（`break_amt=-8`、`break_mods=1`）+ 第二拍**刷新不叠层**（D8）；`mamujump` 侧的护甲与修饰器读数（`break_after=-8/<n>`、`break_mod_id`、`exp_reduction`）。
- **`MAMUSHI-GUARD`**：`isExclusive` 覆盖两张牌、非获得者 `canUse=0`、服务端真 `CardInventoryMenu` 的 `mayPlace` 三态、不在随机池；卸下立牌 ⇒ 觉醒 0 / 锁存 false / 效果移除 / **冷却不重置**；死亡保留（`mamudie`）。

### 未覆盖（如实登记）

① **客户端路径**（服务端探针判不了）：真龙形态与破防的**效果图标**、tooltip 文案与染色、觉醒行 `觉醒：%s/%s` 的实际显示、actionbar 文案（`msg.astral_dice.mamushi_*`）、创造栏/手册渲染 —— 走 `mt_capture.py` 截图人工判读或静态键名核对；② **伤害跳字**是 S2C 客户端包 ⇒ 数值落地一律用「实体实扣血量 + `DiceCombatModifiers.attackPowerOf` 差值」两条客观读数替代；③ **32 人截断**只有常量断言（现场起不了 32 人）；④ **跨维度 / 同队过滤**只覆盖「未组队 + 同维度 + 距离 ≤12」分支（bot 全同维度未组队）；⑤ `isAlive()` 过滤与「三条队伍开关全关 + 玩家仍有队伍 ⇒ 空集」边界未构造；⑥ **「命中触发 ⇒ 破防」端到端链**受探针装配能力限制（见踩坑 7/8）—— 目前用 `mamuroar apply`（同一份产品代码）取证。

### 踩坑（本批实测，写用例必看）

1. **Brigadier 的 `executes` 处理器必须返回 `int`**：`dumpState` 曾以 `return rc;` 收尾（`rc` = 字符串 `"rc=undefined"`）⇒ `EvaluatorException: Cannot convert rc=undefined to int`，**且该异常逃出 `guard`/`try-catch`、并打断同一 tick 里排队执行的命令**（实测那一拍 `astralparty dump` **一条都没跑**：该时刻 `APDUMP` 行数 = 0）。⇒ 断言里挂一条全局 `absent: "Cannot convert .* to int"`。
2. **Rhino 下「块内函数声明」不可见**：`try { function hasTag(…) {…} … }` 内的声明在块内调用得到 `undefined`（`TypeError: hasTag is not a function`）⇒ 助手一律声明在**函数体顶层**（本文件已有的 `flag`/`hit`/`giveOne`/`snapRow`/`emitRow`/`collect`/`drive` 都是这么写的）。
3. **`[name]` 参数不接受字面量 `self`**：缺省或 `-` 才是自身；传 `self` 会当作玩家名去查 ⇒ `AP_<tag>_ERR:no_target:self` 且**无主读数**。例外：`mamucast` 与 `mamuwatch` 的**模式位** `self` 合法。
4. **1.20.1 的 `ModEffects.X` 是 `RegistryObject`，裸传给 Java API 会在 Rhino「参数转换」阶段抛 `ResourceLocationException`，而转换错误逃得出 `try/catch`** ⇒ 命令在 `send(...)` **之前**中断、**整条用例零读数**（本批实测：`LOCK-OFFLINE-1.20.1` 30 条断言全 FAIL、`kubejs/server.log` 680 条 error）。统一写法：`var c = ModEffects.X; try { var g = c.get(); if (g != null) return g; } catch (e1) {} return c;`（见 `domEffectHolder` / `mamuEffectHolder` / `signLagFxHolder`）。
5. **`mamucore` 需要 ≥1 个筹码槽**：筹码槽数 = 骰子品阶公式（`ModItems.java:213-232`）—— 基础 `astral_dice:dice` 是 `s -> s`（**0★ = 0 槽**）、`golden_dice`/`glass_dice` 是 `1+s`（0★ 1 槽）、`diamond_dice`/`emerald_dice` 是 `2+s`（0★ 2 槽）⇒ 先 `/astralprobe equipslot dice "astral_dice:golden_dice" <tag>` 再 `mamucore`。
6. **导出读数的白名单正则会漏掉 `_ERR:`/`_EX:` 行**（本批一度把「命令报了前置错误」误判为「静默失败」）⇒ 采集导出必须抓**全部** `AP_*` 行，且体检要单独看 `_ERR:` / `_EX:` / `no_*`。
7. **`mamuconv <tag> dice <maxCost>` 的参数位曾把 `maxCost` 当成目标玩家名**（`who = arg` 后又喂给 `mamuResolve`）⇒ `no_player:9` 且 return ⇒ 骰子侧转换不可取证（已修）。
8. **没有任何既有路径能把 `dragon_roar` 写进 `appliedStones`**（唯一写入口 `domBuildTempStone` 类型写死 nardis；`mamubite` 写死 bite；`cardprep` 只进主手）⇒ 端到端命中链依赖 `mamuconv dice` 修复；`doMamuJump` 自身也有时序陷阱（破防臂的 `arm1` 在攻击**前**读、第二击落在上一击的**无敌帧**内 ⇒ `meleeHit` 三连 API 全失败、`hit_break=-1`）。
9. **`signprep` 的 `stand` 字段取的是纳德丽专属判定**（`NardisSignItem.isEquipped`）⇒ 对 parunan/jasmine/komachi 恒为 0，且紧接 `putInSlot` 之后同 tick 读回为空；不要把它当「任意立牌已装备」的通用门控（LOCK-OFFLINE 的断言已改为不依赖它，待探针改通用判定后可复原）。
10. **「零读数」先怀疑死亡界面，再怀疑探针/产品**：`mamudie`（kill + 同 tick 服务端重生）在客户端**仍会留下死亡界面**（`ServerPlayer#die` 的死亡包带 `PacketSendListener`，写盘走事件循环 ⇒ 可能晚于 `PlayerList#respawn` 的重生包到达；客户端 `handleRespawn` 只在「界面**已是** DeathScreen」时才 `setScreen(null)`，此刻界面还没创建 ⇒ 迟到的死亡包随后新建界面）。实测：`mamudie` 之后 `latest.log` 直到本轮结束只剩 `AP_NOAI` 心跳、**0 条用例读数**，把紧随的 `LOCK-OFFLINE-1.21.1`（47 断言）与 `LOCK-OFFLINE-RELOG-A-1.21.1`（16 断言）整片染红；而**同一刻**服务端读数是 `respawn_ok=1:p_alive=1`、HUD 满血、截图确认界面停在「你死了！」⇒ **玩家其实活着，纯客户端界面卡死**。**修法/排查口径见 TESTING-SPEC §10-31**（启动期 `doImmediateRespawn=true` 硬闸门；`inject_mouse` 只能点窗口中心，重生按钮点不到 ⇒ 手工恢复用 `mcp__wincu__windows_computer_use_*` 的真实点击或 stop+launch）。
11. **`pos_restored` 曾恒为 0（坐标被朝向连坐）**：`getYRot()/getXRot()` 在本环境 Rhino **不可见**（全探针只出现在这一处、此前从未真正执行过）⇒ 与坐标挤在同一个 `try` 时把**坐标一起丢掉**（`pos_how=no_pos`）。后果是功能性的：重生会把玩家丢回**世界出生点**，用例尾部 `/kill @e[type=!player,distance=..64]` 清场静默打空、污染下一个用例。已拆两个 `try`，朝向退化 `getter → 裸字段 p.yRot/p.xRot → 0`（走字段回退时 `pos_how` 后缀 `_yawfield` 留痕）。
12. **`mamudie <tag> 1` 会把玩家留在「0 血濒死」态**：`PlayerList#respawn(p, true, …)` 走 `keepEverything=true` ⇒ `ServerPlayer#restoreFrom` **连血量一起复制**（1.21.1 `:1443` 先满血、`:1446` 再 `setHealth(that.getHealth())` = 0；1.20.1 `:1157-1159` 直接复制）⇒ `LivingEntity#isAlive()` 读 0（实测 `hp=20>0:p_alive=0`），不放任会被 `tickDeath` 真移除。探针**已在读数前补满血**（仅读到 0 才动手）并记 `revive_hp=0>20`；这是**命令契约**（结束时玩家活着），不是产品语义，不影响 `awake_kept`/`copied_ok` 判据。
13. **单条用例预算已由 180 s 放宽到 600 s**（2026-09-28）：用例规模从 ~20 步涨到 105~164 步，而**每一步**都要过注入器 ⇒ 实测稳定 ≈ **1.7 s/步**，105 步的 `MAMUSHI-GUARD` 刚好被 180 s 判 TIMEOUT（只剩最后 3 步）。**写用例不必再为预算压缩等待/合并步骤**；标定数据与覆写方式见 TESTING-SPEC §12。
14. **探针 `string()` 参数里的 id 必须加引号**（Brigadier 的 `readUnquotedString` **不接受 `:`**）⇒ 写成 `equipslot dice astral_dice:golden_dice CC0` 时命令在**客户端解析阶段**就被拒收：服务端**零痕迹**（没有读数、没有 `_EX`/`_ERR`、`absent` 闸门照样全绿），极易误判成探针坏了。本批实测 8 步中招（`MAMUSHI-ACTIVE` 2 + `MAMUSHI-GUARD` 6），其中 GUARD 的三处 `equipslot stand "minecraft:air" …` 正是它「纯卸载 ⇒ 产品归因」相位的硬前置。⚠️ **原版命令不要一并加引号**：`/give … astral_dice:x`、`/effect clear @s minecraft:slowness` 走的是 resource-location 参数（`ResourceLocation.read` 自己允许 `:`），未加引号合法。
15. **`any_card` 不是「两张专属牌」的计数**：它是产品 `MamushiSignItem#hasAnyCard` = 背包 + 副手 + **骰子卡牌栏**里的**任意**本模组卡牌 ⇒ `mamuprep` 清不掉（只清两张专属牌 + curios），拿 `any_card=0` 断言「目标身上无卡」在发过随机牌之后必然假红。断言专属牌用 `inv_bite/inv_roar/eq_bite/eq_roar`；断言「发牌前有没有卡」用 `mamuwatch <tag> active` 的 `has_any_before`/`tot`/`granted_cards`（唯一走产品 `handleUse` 的档，也是 D1 的唯一观测面）。
16. **`mamuwatch` 的 `gate` 恒为 `n/a`**（该档不走 `MU_CAST` 的四道前置）⇒ 在 watch 档判「主动真的生效」只能用 `fired=1`；写 `gate=open` 必红。
17. **相邻字段之间多写 `[^\n]*` 与「漏写」同样致命**（那个 `:` 已被前一字段吃掉 ⇒ 永不匹配，实测 `AP_CR1_ROAR`/`AP_GDD_MU_CD` 各一条）；**「预期数值」必须来自本次实测**，本批 `raw=5`/`ap_delta=5`/`inv_total=1>0`/D1S Bot3 `granted_cards=2` 四处外推猜值全部假红 ⇒ 能写「域 + 不变量」就别写死数值。
18. **`mamudie <tag> 1` 档必须先把世界 `keepInventory` 置 true**：否则 `ServerPlayer#die` 的 `dropAllDeathLoot` 在**重生之前**就把 curios 掉在地上，`keepEverything=true` 只能拿到「已被清空的旧实体」⇒ 立牌照样丢（实测 `sign=1>0`），与该档「`keepInventory=true` 场景」的意图不符（GUARD 已在 GDS 前补 `/gamerule keepInventory true`、之后还原）。
19. **1.20.1 侧探针「随机池」读数恒为 `pool_n=0:pool=[-]` 且零异常文本 —— 是 Rhino 对 JDK 包私有类的成员分派差异，不是池空**（2026-09-28 定位并修复）：`RandomCardHandler#getCardPool` 尾句 `items.stream().map(ItemStack::new).toList()` 在 Java 16+ 返回 JDK **包私有**内部类 `java.util.ImmutableCollections$ListN`。1.20.1 的旧 Rhino（`rhino-forge-2001.2.3-build.10`）成员分派经 `MemberBox` 反射，**实测矩阵**（两线真 jar + `Context.compileString`，独立验证代理复核）：`size()` / `isEmpty()`（由**公开**类 `java.util.AbstractCollection` 实现）与 `iterator()` / `toArray()` **可用**，只有 `get(int)` **抛** `IllegalAccessException: … MemberBox cannot access a member of class java.util.ImmutableCollections$ListN (in module java.base) with modifiers "public"`（它声明在包私有 `ImmutableCollections$AbstractImmutableList` 上）⇒ 循环跑满 22 轮、每轮 `get(i)` 都落进**内层** `catch` 被吞掉（`st=null` ⇒ `continue`）⇒ 读数恰好 `pool_n=0:pool=[-]`（外层零异常文本，极易误判成「池是空的/专属牌真的不在池里」—— 而 1.21.1 的 `rhino-2101.2.8-build.91` 已修该路径，同源代码在 1.21.1 一直读到 22，故只有一条线红）。**修法**：读取前先复制 —— `new ArrayListClass(pool)`（构造函数声明在**公开**类 `java.util.ArrayList` 上，复制在 Java 内部完成、不经 Rhino 成员分派；**不得**改成 `pool.toArray()/iterator()/get()`，`size()` 只是侥幸可用，不要把侥幸写进契约）。修后两线 `pool_n=22`（6 攻击 + 3 防御 + 13 效果；6 张专属牌本就不在这三表内 ⇒ 剔除 0 项；`BATTLE=9 ⊂ ALL` ⇒ 并集 22）、`pool_rawn=22:pool_null=0:pool_err=-`；`MAMUSHI-REG/GUARD` 的 `pool_n=[1-9][0-9]*` 断言在 1.20.1 由**必 FAIL 转 PASS**。同源既有修法见 `countEffectCards`（`EffectCardUtil#getRandomEffectCardPool`，2026-09-18 T14-F1）。
20. **1.20.1「撕咬 → 龙之咆哮」转换算法与规格/1.21.1 不符（多销毁卡牌）—— 已按用户裁决 A 修复**（2026-09-28）：1.20.1 `DragonCardUtil#convertEquippedBites` 原实现是「先按**全部转换**投影总占用，再从最后一张撕咬往前丢，每丢一张只把投影减 1」（把**已被移出装配表**的撕咬旧费用又加回去 ⇒ 净 −1 而非 −3）⇒ 实测 3 张撕咬在 `maxCost=9/7/4` 下只留 **3/1/0**；规格 §2.3 第 2 条与 1.21.1 `convertEquipped`（基准 = `usedCost − biteCount×biteCost`，再按装配顺序逐项 `runningCost + roarCost > maxCost` 即丢弃）给的是 **3/2/1**。裁决 A = **对齐 1.21.1/规格**（1.21.1 侧零改动），已改写成与 1.21.1 逐字同源的循环（`dropped` 由 `Set<Integer>` 改 int 计数、删两行 import），独立 javac（`--release 17`，`build/classes/main + moddev merged + client-extra + DFU + starengine_lib + curios`）单文件与联编调用点 `MamushiSignItem` 均 EXIT=0。修复后 `MAMUSHI-DRAGON-1.20.1` 131/131 PASS（`eq_roar=3/2/1` 三级阶梯逐条命中）。⚠️ 该缺陷**同一提交（`4fa9c907`）内两线就已分叉**，属「同批写出但语义不同」，不是平台差异；26.1.2 尚无蛟龙代码 ⇒ 随将来整批迁移带走。玩家侧 CHANGELOG 无需新增条目（`未发布(2.0.0-SNAPSHOT.10)` 的「龙之咆哮」条目本就写「费用放不下的会被丢弃」，按「合并约定」不追加「再次修改」条目）。
21. **`dragon_roar_break` 的护甲修饰器两线形态不同（平台 API 差异，不是缺陷）**：1.21.1 的 `MobEffect#addAttributeModifier` 取 `ResourceLocation` ⇒ 探针读 `break_mod_kind=rl:break_mod_id=[astral_dice:dragon_roar_break_armor]`；1.20.1 的同名 API **只接受 UUID 字符串**（`MobEffect.java:169-173`）⇒ 读 `uuid:break_mod_id=[effect.astral_dice.dragon_roar_break 0]`（修饰器 `getName()` = `effect.<效果 id> <amp>`）。`MAMUSHI-COMBAT` 的两条 `*_JARM` 断言因此写成 `(rl:…|uuid:…)` **二选一**（twin 保持逐字节相同）。
22. **1.20.1 探针的「怪物侧近战」不可用**：`Vindicator#hurt/damage` 不在 KubeJS 1.20.1 的白名单内 ⇒ `MAMUSHI-COMBAT` 的 `mamujump` 读数里固定带 `ex:[] Error: no_melee_api:mob_hurt:TypeError: Cannot find function hurt in object Vindicator[…]`，探针自动退回 `player_attack` 路径（`hit_plain` 仍由玩家攻击给出，`hit_break_first`/`break_first` 等判据不受影响；1.21.1 侧同一读数无此错误）。该错误串落在 `ex:[]` 字段内，**不**触发 `absent` 闸门；不要为它放宽断言。

### 实测（2026-09-28，两线各 6/6 用例、各 808/808 断言全绿）

- **1.21.1**（最终探针字节 + 产品零改动）：`REG 86/86` · `PASSIVE 141/141` · `DRAGON 131/131` · `ACTIVE 199/199` · `COMBAT 110/110` · `GUARD 141/141` = **808/808 PASS**（用时 123/224/195/313/179/221 s，逐条 `--case`）。日志 `temp/suite-1211-*.log`；关键读数 `pool_hits=0:pool_n=22:pool_rawn=22:pool_null=0:pool_err=-`（`run/neoforge-1.21.1/logs/latest.log:955`，22 项全池且不含 bite/roar）。
- **1.20.1**（最终探针字节 + 转换算法修复后的产品 jar）：`REG 86/86` · `PASSIVE 141/141` · `DRAGON 131/131` · `ACTIVE 199/199` · `COMBAT 110/110` · `GUARD 141/141` = **808/808 PASS**（用时 121/226/198/317/176/215 s）。日志 `temp/suite-1201-*.log`；**首轮失败版**归档在 `temp/r1_triage/`（保留对比证据）。
- 两线**同一探针字节**（mamushi impl 块 2409 行逐字节相同，`temp/mamu_blockcheck（已删除）` 报 `IMPL/DISP/COMBINED-identical=True`）+ **同一套 twin 用例**（仅 `case_id`/`version` 不同）⇒ 逐字段可对照，满足 TESTING-SPEC §13.2「同探针 + 同用例 + 双侧读数 diff」的一致性口径。
- **1.20.1 首跑四项失败**（全部定位并修复，详见上方踩坑 19/20/21/22）：`REG` 1 条（随机池读数恒 0 —— 探针 Rhino 陷阱）· `DRAGON` 2 条（转换算法缺陷 —— **产品修复**，用户裁决 A）· `COMBAT` 2 条（`break_mod_kind` 两线形态不同 —— **断言改二选一**）· `GUARD` 1 条（同 pool）。`PASSIVE`/`ACTIVE` 首跑即全绿。
- 报告：`（历史命令）scripts/test/mt（已删除） --version <V> --phase report` → `scripts/test/reports/20260920-114651/<V>/report.md`；**两线结论均为 ✅ PASS**（收口时的本轮世代 `20260921-101550`）。⚠️ **报告的条目表只统计「本轮世代」的标记**：同一 run id 下更早跑过的用例会被归档进 `history`（本批报 `已归档 4 个 / 101 条标记`），故本轮表里只出现**最近一次跑过**的用例（1.20.1 = `REG/GUARD/LOCK-OFFLINE/RELOG-A/RELOG-B`；1.21.1 = `REG/GUARD/PASSIVE/RELOG-A/RELOG-B`）——其余蛟龙用例属更早世代，其 PASS 证据见 `temp/suite-{1201,1211}-*.log`、`temp/final*-*.log` 与 `temp/r1_triage/`。**判 PASS 的完整清单以逐条 `--case` 日志为准**，报告表只作本轮小结。
- 独立验证（R1，只读代理）：① 1.20.1 转换算法与 1.21.1 `convertEquipped` 归一化后 44/47 条语句逐字相同、余 3 条仅可见性/守卫位置/换行，且用独立 `javac --release 17` 联编 `DragonCardUtil + MamushiSignItem` EXIT=0；② 探针池修法在真 Rhino 下复现了 `get(int)` 抛 `IllegalAccessException`（`size()/isEmpty()` 反而可用）并逐条回放 21 条相关断言全 PASS、确认无断言受影响。

### 遗留项：`LOCK-OFFLINE-*` 的补全（本批首次跑通）

`LOCK-OFFLINE-{1.21.1,1.20.1}` + `LOCK-OFFLINE-RELOG-{A,B}-{1.21.1,1.20.1}` 是 2026-09-27 批次写下但**从未执行**的草稿。本批首跑抓出 **16 条用例侧缺陷**并修复（`stand` 字段 5 + `gap=6000` 字面量 5 + 相邻字段直连 6）+ **1 条相位竞态**：parunan 主动是**三选一随机**（饱和 30s / 幸运 5:00 / 村庄英雄 15:00，`lock_end = now + 该分支时长`），L1–L3 的滞后电池已耗 ~25 s ⇒ 抽到 30 s 分支时锁定会在 `L4R/L5E` 之前自然到期（实测该轮 `L1C lock_end = now + 600`）⇒ 在 `L4R` 前插入**相位重铸**（`signprep` + `signcast`），与 K 组「每相位重铸」同口径。
（1.21.1 已 **PASS**；1.20.1 因上方踩坑 4 的探针缺陷首跑全灭，修好后复跑。）

**2026-09-28 收口（两线实测）**：`LOCK-OFFLINE-1.20.1` **PASS 126/126**；`LOCK-OFFLINE-RELOG-A-1.20.1` **PASS 35/35**、`LOCK-OFFLINE-RELOG-B-1.20.1` **PASS**（成对跑法：A → `--phase stop`（**保留存档**）→ `--phase launch` → B）；1.21.1 同三组 PASS（RELOG-A 35/35、RELOG-B 20/20）。
⚠️ **A 相的存档步骤必须用「原版暂停存盘」，禁止再用 `/save-all flush`**（本批 3/3 复现，见 TESTING-SPEC 附录 A 第 6 条）：该命令经聊天注入时**前导斜杠被吃掉**、变成一条聊天消息（原始日志原文 `[CHAT] save-all flush<--[此处]`）⇒ 命令**从未执行**、`saves/<world>/playerdata/<uuid>.dat` 不落盘（宿主机 mtime 核对），B 相于是读到旧状态而假红。改用 `Esc`（触发 `Saving and pausing game...` + 逐维度 `Saving chunks…`，**真正写盘**）→ 再 `Esc` 返回；并以原版日志行 `Saving chunks for level 'ServerLevel[testworld]'/minecraft:overworld` 作为**存盘证据**断言。判据：A 相跑完后宿主机上 `.dat` 的 mtime/字节数会变（实测 1.20.1 `2015→1956 B`、1.21.1 `2067→2223 B`）。

### 范围 C：单人专用测试项清理（2026-09-28，用户裁决 C · 两线）

**目标**：把 TERU/LULU 三组用例里「因为单人世界没有第二名玩家」而存在的**单机脚手架**改成 **Carpet 真玩家 bot** 路径，并删除已被真玩家版本取代的探针命令。施工单 `temp/sp_cleanup_plan.md`、执行报告 `temp/sp_cleanup_report.md`。

**探针（两线改动区间逐字节相同；两线 `node --check` rc=0）**：
- **新增** `terulinkreal <tag> <name> <atk> <def> <base> <skip> <blessed> <layers> [wm]`（把目标侧七键写在**真玩家**身上、施法者侧只拿指针与镜像）、`luluconfirm <tag> <name>`（真门控链路：按键开会话 → 服务端 confirm(bot) → 管理器校验 → `action.apply`）、`teruOwner`（只读 owner 归属）。
- `terufx` / `terudie` / `terugate` **加目标名**（`terugate` 读数 `fake_effect` → `other_effect`）。
- **删除** `terucastfake` / `terulink` / `teruhit` 三条单机专用命令 + `TeruFakePlayerFactoryClass` 句柄 + 对应 dispatch 注册块（dispatch 引用完整性已静态复核：177/176 条 `doXxx` 引用全部有定义）。

**用例（两线 twin，仅 `case_id`/`version`/`title` 不同）**：`TERU-SIGN`（③⑤⑥⑦⑧ 全部走真玩家目标；**下降沿必须作用在目标的骰神赐福上** —— `terubless` 只能改施法者自己）、`TERU-EXTRA-ATTACK`（攻击者 = bot；靶句柄与 bot 的 link 边**分开持有**）、`LULU-SIGN`（`luluconfirm` 真链路 + `/tp <bot> ~ ~ ~24` 后的路由判据：`spider_by_bot=0/12xx` 而 `spider_by_player=-` ⇒ 范围中心确实跟着目标）。

**实测（冷启动后逐条 `--case`）**：`1.21.1` = `TERU-EXTRA-ATTACK` **71/71** · `TERU-SIGN` **112/112** · `LULU-SIGN` **70/70**；`1.20.1` = 同三条 **71/71 · 112/112 · 70/70** ⇒ **六条全绿**（日志 `temp/sp_tea_1211.log` / `temp/sp_ts_1211.log` / `temp/sp4-LULU-1211.log` / `temp/sp2-TERU-EXTRA.log` / `temp/sp2-TERU-SIGN.log` / `temp/sp4-LULU-1201.log`）。

**本批踩坑（写探针/写用例必看）**：
1. **清场函数必须跳过玩家（含 Carpet 假人）**：新写的 `luluDiscardNearby` 注释写「丢弃半径内全部**非玩家**实体」，实现却只 `if (e == p) continue;` ⇒ 目标段在 `confirm` **之前**把目标假人一起 `discard`，`TargetSelectionManager#confirm` 随即解析不到实体 id ⇒ `confirm FAIL: target_invalid`（目标 = Bot2 时 100% 复现；直接 `apply` 段不受影响，因为它用的是实体对象而不是 id）。已修为「`e instanceof Player` 就跳过」并留注释。
2. **`performSkillForCurio` 之后必须复位 `SignSelectionGate`**：只跑 `luluprep`（清治愈点/主动冷却/残留会话）**不清门控** ⇒ 紧随的 `confirm` 拿 `token=-1`、`session=0`。正确顺序 = 先 `signreset`（清门控/锁定/冷却并清空 stand 槽）再 `luluprep`（重新装牌 + 归零）。
3. **探针内 `runCmd`（`performPrefixedCommand`）移动不了 Carpet bot**：`/tp Bot2 …` 对假人完全无效、无异常、1.21.1 返回 void（无法从返回值判失败）⇒ 移动 bot 必须用**注入的原版命令**（用例侧 `inject_command`）。
4. **`cd_after` 的口径**：走**真门控链路**（`performSkillForCurio` → confirm）成功施放会**写主动冷却** ⇒ 该相位必须断言 `cd_after=1`（旧锚点段的 `cd_after=0` 是直接 `apply` 的旧口径，照抄必假红）。
5. **待办（已裁决：本轮不扩范围，登记待办；2026-09-28 用户裁决）**：施工单 §B 末行「`signprep`/`signstate` 的 `stand` 字段改用**通用**判定」未做 —— 它现在仍读 `NardisSignItem.isEquipped`（对 parunan/lulu/jasmine/komachi 恒 0，且 `putInSlot` 之后同 tick 读回为空）⇒ LOCK-OFFLINE 的 `stand=1` 断言继续按「不依赖该字段」处理。**补做时的口径**：改成按槽内物品类型（`SignItem` 基类 / 槽位标签）判定，并连带复核 LOCK-OFFLINE 两线的 `stand` 相关断言（不得只改探针不回跑用例）。
6. **疑似产品行为（已裁决：登记为待办/限制，本轮收口；2026-09-28 用户裁决 —— 不动产品代码，保留放宽后的断言）**：`terufx` 作用在**真实目标（bot）**上把实例移除后，施法者侧镜像（`caster`/`target`/`cache`）在 **30 tick 内没有收敛**（`AP_X_FX:who=Bot1:removed=1:fx_d_on=0` 之后仍 `caster=0:target=1:cache=4`），与用例注释「真值仍在而实例没了 ⇒ 下一 tick 必然收敛」不符；该相位断言已改为只锚定「命令被正确调用 + 实例确实移除」。**注意：这是「探针用外力移除效果实例」的人造路径，不等于自然结束路径有问题**。⇒ **后续做「镜像/附件同步」专项时一并处理**（届时先加只读读数 + 冷启动两线复跑，先判定是产品缺陷还是 bot 目标特有的测试态差异，再决定是否改产品代码）。详见 `temp/sp_cleanup_report.md` §6.1。


31. **事件体系运行规则（2026-10-10 用户裁决；改事件前必读）**：① 事件是**注册项**（`event/AstralEventRegistry`），字段 = id / 三语名称键 `event.astral_dice.<id>.name` / 图标 `textures/gui/event/<id>.png` / 类型（**纯标签，只用于文本染色**：正面绿 §a、中性黄 §e、负面红 §c）/ 是否秘密专属 / 是否入公共池 / 触发器 / 半径 / 效果 / 计时时长。
② **所有触发必须走 `AstralEventDispatcher.trigger(...)`**（客户端调用即 no-op；未注册 id 记 `AP_EVENT_UNKNOWN` warn 后跳过；来源未被该事件允许时记 `AP_EVENT_SRC_DENIED`）。作用域默认 64 格 ∪ 团队全体（`PartyRelations.collectEventTargets`）。
③ **阶级闸门**：只有 `secretOnly` 事件有阶级；**只有 `INVESTIGATION_KILL` 来源允许提升**（写 `min(当前+1,4)`），其它任何来源只触发当前阶级。阶级**属于施加者**（秘密侦探本人），故击杀者 ≠ 施加者时要用 `trigger(triggerer, tierOwner, …)` 重载；作用域仍以**触发者**为中心。
④ **计时器**（`EventTimerStore`）是**每事件 × 每玩家**独立量，重复触发 = **覆盖/重置**；到期用**惰性检测**（首个查询到 0 的调用方打一次 `AP_EVENT_TIMER: expired:<id>`），不新增 tick 钩子。
⑤ **状态指示器不显示**（用户裁决）—— 不得为事件新增任何 HUD/解释性文本。
⑥ 大侦探立牌的主动技能已**清空待重做**（原 11 项随机事件删除）；秘密侦探「调查阶段」保留原行为（1200t 隐匿、阶段 II 起调查增益），只换分发入口。
⑦ 抽事件的两条入口**独立注册**：物品 `astral_dice:event_ticket`（`ITEM_USE`，生存消耗 1）与方块 `astral_dice:event_drawer`（`BLOCK_USE`，可重复）；公共池为空必须安全失败（只 warn，不崩）。
⑧ 守门：两线 `scripts/verify/verify_event_registry.py`（id 唯一 / 三语键齐 / 图标存在 / 调查阶段 4 张阶级图 / 字面量散落 warn）+ `tools/check_lang_sync.py`；**临时测试事件（`event/AstralEventTestFixtures.java` 等）只允许短期插入，验证后必须整体删除并留删除证据**。


32. **事件体系补丁（2026-10-10 第二次裁决，改「调查阶段」前必读）**：① **先触发当前阶级、触发之后再升阶**（`AstralEventDispatcher` 里升阶写在触发与日志之后；首杀 = 阶级 I）；② **击杀路径作用对象**：`tier < 4` ⇒ **只有 {该标记的施加者, 击杀者}**；`tier == 4（真相揭露）` ⇒ 恢复常规 64 格 ∪ 团队；③ **无击杀者的其它来源**：取同队**阶段最高**的秘密侦探（`InvestigationArbitration.pickHighestTier`），**并列最高 ⇒ 随机抽一名并使其成为该事件的触发者**，作用对象 = {原触发者, 该侦探}（机器行 `AP_EVENT_TIER_PICK` 可追溯）；④ **已带 `UNDERCOVER_INVESTIGATION` 的目标不可再被任何人施加**（服务端闸门 + 选择器标签 `hud.astral_dice.target_select.tag.undercover`，**不发 ActionBar**）；⑤ **池闸门**：`investigation_stage` 静态在池内，但 `publicPool(Player)` 要求**该玩家团队内有秘密侦探**才可能抽到（队内没有时该事件永不出现）；⑥ **阶段效果广播（64 格 ∪ 团队）保持原样** —— 收窄的只是「事件代码」的作用对象。


33. **事件效果实现口径（2026-10-10，改「事件效果」前必读）**：① 12 个事件的效果集中在 `event/EventEffects.java`（两线各一份），由 `AstralEventRegistry.publicEvent(id, polarity, radius, durationTicks, effect)` 逐条接线；**带时长的事件把时长写在注册处**，并在效果体里用 `EventTimerStore.start(player, event.id(), ticks, onExpire)` 登记**到期回调**（该 4 参重载是 2026-10-10 新增；3 参版转调 null）。② **「攻击力」= `Attributes.ATTACK_DAMAGE` 的瞬态修饰符**（口径同 `NetherStarDiceItem`）；**「防御力」= `DiceCombatModifiers.setDefenseArmorBonus(player, key, points)`**（1 防御 = 2 护甲）；敌对生物暂用其自身 `ATTACK_DAMAGE` / `ARMOR`（+2 / +4）。③ 瞬态属性修饰符**不跨重登持久**，到期由计时器回调移除。④ **平台差异（1.20.1 vs 1.21.1）**：修饰符键 `UUID` vs `ResourceLocation`；修饰符金额读 `getAmount()` vs `amount()`；操作常量 `Operation.ADDITION` vs `Operation.ADD_VALUE`；`getAttribute(...)` 收 `Attribute` vs `Holder<Attribute>`。⑤ **暂缓项**：三个事件的**状态指示器**（取 `images` 同名图标）与「屏蔽中毒/饥饿自带指示器 + 显示专用指示器」需客户端 HUD + 服务端→客户端同步；雷暴的「夜间刷怪数量 ×2」需新增刷怪钩子 —— 均等用户补充细节。⑥ **计时器到期必须有周期调用点**：`EventTimerStore#remaining` 是惰性的（不新增独立 tick 钩子），因此 `EventEffects#onPlayerTick`（**每 10 tick**）会遍历 `EventTimerStore.activeEventIds(player)` 逐个调用 `remaining(...)` —— 到期回调（撤销属性增益、解除治疗封锁）**只在这里触发**；改动这段时不得删掉该钩子，否则属性增益与治疗封锁会**永久残留**。平台差异：1.21.1 = `PlayerTickEvent.Post`，1.20.1 = `TickEvent.PlayerTickEvent`（须判 `phase == END`）。
⑦ **教训（2026-10-10 实测）**：给方法**新增形参却在方法体里忘了使用**，`javac` **不报错** ⇒ 12 条事件静默退化为 `NOOP`/时长 0（`code_review` 才查出）。⇒ 改签名后必须逐条核对**方法体内确实消费**了新参数（可用 `grep` 核 `effect,` / `durationTicks));` 是否出现在方法体里）。
⑧ 「取长补短」是**集合层结算**，由 `AstralEventDispatcher` 在逐目标施加后调用 `EventEffects.afterDispatch(event, targets)`；其余事件都是逐目标效果。

34. **事件状态指示器与效果钩子（2026-10-10 用户裁决 1–4）**：① **指示器 = 自有 MobEffect**（与既有效果实现一致：showIcon=true ⇒ 原版效果 HUD **双端自动同步**），共 3 个：RedHeatWarningEffect（BENEFICIAL，3600t）/ StormApproachingEffect（NEUTRAL，2400t）/ ProblemDeliveryEffect（HARMFUL，300t），注册在 effect/ModEffects；② **图标 = 同名事件图标**：tools/gen_event_indicator_textures.py（纯标准库，无第三方依赖）把 64×64 的 textures/gui/event/&lt;id&gt;.png **NEAREST 降采样**为 32×32 的 textures/mob_effect/&lt;id&gt;.png（两线各一份；--check 幂等开关；python scripts/verify/verify_effect_icons.py 已纳入守门，neo/forge 实测 registered=56 covered=56）；③ **夜间刷怪 ×2 = 平台刷怪钩子**（非 mixin）：1.21.1 = FinalizeSpawnEvent、1.20.1 = MobSpawnEvent.FinalizeSpawn（注意 **1.20.1 的 getEntity() 已声明为 Mob** ⇒ 不能写 instanceof Mob 模式），实现见 EventEffects#onFinalizeSpawn（夜间 + 64 格内有带「雷暴将至」的玩家 ⇒ 再刷一只同类，机器行 AP_EVENT_EFFECT: storm_night_spawn_x2）；④ **攻击力/防御力一律走本模组战斗模型**：DiceCombatModifiers.setAttackPowerBonus(LivingEntity,String,int)（新）与 setDefenseArmorBonus(LivingEntity,String,int)（新重载，1 防御力 = 2 护甲由内部折算）；**瞬态**：死亡/重登即丢失（用户裁决）。⑤ **待办**：屏蔽原生中毒/饥饿 HUD 图标的客户端 mixin（问题外卖专用指示器已就位，原生图标隐藏尚未落地）。
      ⚠️ **2026-10-23 修复（详见本文件 `## 52.`）**：③ 的 ×2 复制域已收窄为 **`MobSpawnType.NATURAL` 白名单**（此前 `/summon`（COMMAND）、刷怪笼（SPAWNER）、僵尸增援（REINFORCEMENT）、转化（CONVERSION）、袭击（EVENT）、结构（STRUCTURE）全都会被 ×2），复制体改为「`create` → 落点校验 → **直接** `finalizeSpawn` → `addFreshEntity`」并尊重 `isCanceled()` / `isSpawnCancelled()`；④ 的「防御力走 `setDefenseArmorBonus(LivingEntity,…)`」**仍与实现不一致**（实现走私有 `setMobAttribute` 到原版 `ATTACK_DAMAGE +2` / `ARMOR +4`；该 `LivingEntity` 重载零调用者），待裁决；另新增「施放瞬间立即刷一波怪」功能。
35. **超天酱立牌(kangel) + 地雷女立牌(ame)（2026-10-16；P0 两线同批落地，26.1.2 / fabric 待移植）**：① **物品** `kangel_sign` / `ame_sign`（均**奇特** = `AstralRarities.bizarre()`、`stacksTo(1)`；英文名 `KAngel Sign` / `Ame Sign`），类 `item/sign/KangelSignItem` / `AmeSignItem`；冻结规格 = `docs/features/kangel-ame-sign-spec.md`（8 条用户裁决：移速固定 +20% / 爱卸下清零上限回 4 / 一心同体 ame 侧=供给方口径 / 配方 `GNG/WEW/ADA` 与 `GKG/WEW/CDC` / 粉丝上限 10 / 指示器「等级=计数、无限时长」）。② **3 个新效果**（两线效果数 56 → **59**）：`kangel_fan` / `ame_love` / `ame_overdose`（2026-10-17 追加拆分：`kangel_fan` 拆出 `kangel_fan_indicator`，两线 **59 → 60**，`kangel_fan` 只保留目标标记语义）。③ **5 个新附件**：`kangel_fan_count` / `kangel_fan_targets`（String）/ `ame_love_layers` / `ame_love_cap` / `ame_love_gain_cd_end`；**死亡保留两层齐备**（1.21.1 = `.copyOnDeath()` + `DeathPreservedBonuses` 扩 3 int 槽 + 1 String 并行表；1.20.1 = `AstralData#onPlayerClone` 白名单 4 键 + 同款兜底）。④ **审查与修复留痕**：A1 = ame 到期结算曾因「`getEffect()!=null` 早退」**永不触发**（NeoForge `tickEffects` 在派发 `Expired` **之后**才移除实例 ⇒ 事件期间 `getEffect` 必非 null；已删该早退，javadoc 留证）；A2 = 粉丝 -1 保护面收窄为「kangel 佩戴者本人 或（ame 佩戴者且队内有 kangel 佩戴者）」；A4 = 一心同体 6 防御重构为 **kangel 侧 `onCurioTick` 20t 自维护自撤销**；A7 = ame 侧一心同体粉丝施加入口初版缺失（后补 `AmeSignItem.onAttackHostile` + `onHurt` 分支）；另有配方笔误 `GNG/WEW/ALA`→`ADA` 与 `x2`→`×2` 逐字偏差回改。⑤ **守门**：两线 `runData` + `mt_build` OK；`verify_crafting_recipe_uniqueness`（neo 97 / forge 97 条 0 碰撞）、`verify_effect_icons`（各线 224 全覆盖）、`audit_patchouli_keys`（0 悬空）、`check_lang_sync`（两 P0 线 964 键三语一致）全绿；`tooltip_color_audit` 64 处红为**既有欠账**（本批新键 0 命中）。⑥ **登记待裁决**：`kangel_fan` 同 id 复用的两处 PvP 边界（佩戴者指示器会被误认为「目标标记」）；`tooltip_color_audit` 既有 64 处红。**实机未做**（等用户下达）。

36. **立牌批验证闭环 + 选卡界面 + Jade 倒计时（2026-10-17）**：⛔ **勿据本条的「已完成」推断实机已验收** —— 本批两项实机仍为欠账（见 ⑥）。交接基线：分支 `multi-dev-next`，HEAD = **`b63ed1bf`**，各线 `mod_version` 均为 `2.0.0-SNAPSHOT.128+<后缀>`，**全部提交仅本地、未 push**。① **本批提交链（`git log --oneline`，时间正序）**：`17634b80`（feat 超天酱 kangel / 地雷女 ame 立牌，见第 35 条）→ `029b4e0e`（实机验证 1.21.1 全 5 例 PASS + 1.20.1 抽查；报告 `docs/reports/kame-sign-2026-10-16-2.0.0-SNAPSHOT.128.md`，该轮抓到「单次自然到期结算 3 次」**FAIL** 与 1.20.1 `teamN=0` **无法判定**）→ `6e06cf4c`（`ame_overdose` 自然到期结算幂等修复：根因 = `MobEffectEvent.Expired` 内镜像改写 `activeEffects` 触发原版 `tickEffects` 的 `iterator.remove()` **CME**，且被原版 `catch` **静默吞掉** ⇒ 该实例本拍不移除、`Expired` 逐拍重发；修法 = Expired 只用 `MapMaker().weakKeys()` 身份键**幂等登记一次**，改在服务端 tick 末尾结算（1.21.1 `ServerTickEvent.Post` / 1.20.1 `TickEvent.ServerTickEvent` + `phase == END`））→ `fcd2e882`（该修复两线实机复测 PASS；报告 `docs/reports/kame-ame-expire-idempotent-2026-10-17-2.0.0-SNAPSHOT.128.md`）→ `5695832e`（`kangel_fan` 拆双效果 id：`kangel_fan` 只保留**目标标记**真值（是否粉丝 / −1 减伤唯一判据），新增 `kangel_fan_indicator`（BENEFICIAL、无限时长、等级 = 粉丝数）只作**佩戴者 HUD 计数镜像**；修超天酱互殴误判 −1 与「计数镜像（先移除再施加）清掉他人标记」两条 PvP 缺陷；两线效果数 59 → **60**）→ `a904e667`（拆双 id 回归 + 1.20.1 一心同体实机，两线 PASS；报告 `docs/reports/kame-sign-pvp-2026-10-17-2.0.0-SNAPSHOT.128.md`）→ `914861b7`（图标归属**对调**：`kangel_fan_indicator` = `images/粉丝.png` 原图逐字节复制，`kangel_fan` = 金色描边版；生成器 `tools/gen_kangel_fan_indicator_texture.py` 带 `EXPECTED_SHA1` + `--check`）→ `f12f5df8`（Jade 商店冷却倒计时，见 ④）→ `c4ed57cc` + `c86027e0` + `cda0b3df` + `b63ed1bf`（选卡界面通用组件 + 两轮审查修复，见 ③）。② **实机闭环状态**：10-16 报告的两项遗留**均已闭环** —— 「结算 3 次」FAIL 由 `6e06cf4c` 修复、`fcd2e882` 两线复测 PASS（4 项判据全 PASS，`ConcurrentModificationException` 0 处）；「1.20.1 `teamN=0`」在 `a904e667` 轮**定位为非产品缺陷**（见 ⑤），1.20.1 一心同体 `tm=2` 复现 PASS（该轮 1.20.1 抽查 B1/B2/B3/B4 + 减伤判据，B5 客户端 HUD 与 B6 死亡重建未跑）。证据目录 `temp/kame-20261017/{1.21.1,1.20.1}/`（`latest.log` / `kubejs_server.log` / `client.log` / `sha256.txt`，`temp/` 不入库）。③ **选卡界面组件（P0 两线，本批只做通用组件、不接具体技能）**：入口 `CardChoiceManager.start(player, slotCount, CardChoiceType, handler)`（服务端权威菜单路线，`slotCount` ∈ {1,3}，`CardChoiceType` = `COMBAT / EFFECT / ANY`）；放满才渲染确认按钮、Esc 零消耗、死亡掉牌（落死亡点）+ 会话清理、掉线兜底、1.20.1 打开失败回读 `player.containerMenu` 判 `reject:reason=open_failed`；冻结规格 `docs/features/card-choice-screen-spec.md`（§9 实机用例 8 条、§10 审查 P1/P2/P3、§11 第三轮「1 中 + 3 低」、§8/§8.1 未做与已知边界）。④ **Jade 商店冷却倒计时（P0 两线）**：卡牌商店悬浮框追加「补货倒计时 §9M:SS§7」（二级转账冷却 60 s），筹码商店 / 抽奖盒追加「可进入倒计时 §9M:SS§7」（各 5:00），`M:SS` 秒**向上取整**（`(ticks+19)/20`，与 `CardShopMenu#computeTransferCooldownSeconds` 同口径），**仅剩余 > 0 时显示**；`neoforge-1.21.1` 走 `IServerDataProvider`（Jade 15.10.6 对 BlockEntity = null 照常调用），`forge-1.20.1` 因 Jade 11.13.3 的 `registerBlockDataProvider` 只收 `Class<? extends BlockEntity>` 且三块**均无 BE** ⇒ 改客户端读**已同步附件**（`SHOP_TRANSFER_COOLDOWN_END` / `CHIP_SHOP_STATE` 补 `.sync()` 并进 `SYNCED_KEYS`，`EVENT_DRAWER_COOLDOWN_UNTIL` 补进 `SYNCED_KEYS`）；两线各一个 `compat/jade/` 包（`AstralDiceJadePlugin` / `ShopCooldownClientProvider` / 仅 neo 有 `ShopCooldownServerDataProvider`），**不写** `mods.toml` 依赖、未装 Jade 自动降级；规格 `docs/features/jade-shop-cooldown-spec.md`（§5 实机用例 5 条、§6 已知边界）。⑤ **1.20.1 一心同体双人测试根因（已定位，替换 10-16 报告的「bot 前缀 / `getTeam()` 不可见」猜想）**：Carpet 假人的**真实 profile 名大小写**与 `/team join` 输入不一致（实测 `AP_JT_TEAM:who=Fake3:profileName=FAKE3:joined=blue` ⇒ `getTeam()` 为 null、`PartyRelations.collectTeamPlayers` 返回 0），**不是**「bot 前缀不可见」；修法 = 按 `getGameProfile().getName()` 的真实名入队。**用户裁决：假人一律用非 bot 前缀用户名**（本轮 `Fake1`/`Fake2`… 实测 `tm=2`）。⑥ **待办：实机验证欠账 ×2 —— 均须用户明确下达才可执行（AGENTS 第 5 条），未做即不得声称验收**：(a) **选卡界面实机** —— 用例 = `docs/features/card-choice-screen-spec.md` **§9**（8 条：双击放入/取回、拖回、类型过滤、未满无按钮、放满确认、Esc 零消耗、拖到已占用格原路还原、开界面死亡掉牌 + 重生后可再次打开）；(b) **Jade 三店倒计时悬浮框实机** —— 用例 = `docs/features/jade-shop-cooldown-spec.md` **§5**（5 条：卡牌店补货倒计时逐秒递减、筹码店/抽奖盒可进入倒计时、无冷却时无该行、未装 Jade 正常启动）。⚠️ **对账差异（如实登记）**：`docs/reports/` 下**没有** Jade 的独立交付报告文件（现有三份均为 kame 实机报告）⇒ 这项实机的**唯一用例来源就是 spec §5**，交接时勿引用不存在的报告。⑦ **搁置（等用户下达批次）**：P1 两线（`neoforge-26.1.2` / `fabric-1.20.1`）移植 —— **立牌批 + 选卡界面 + Jade 倒计时三项均未移植**（按「两级优先模型」，勿擅自开工）；`models/` 下两个未跟踪 `.bbmodel`（`models/强化拒止 - Converted.bbmodel`、`models/路障 - Converted.bbmodel`）**归属未定**；既有红（非本批）：`tooltip_color_audit` **64 处**、`verify_bountiful_pools` **6 项**。⑧ **遗留观察（已登记、不阻塞）**：(a) **观众模式能打开选卡界面，但点击被服务端丢弃**（`ServerGamePacketListenerImpl#handleContainerClick` 对 spectator 只 `sendAllDataToRemote()`）⇒ 放不进卡、点不了确认，只能手动 Esc 关闭（零消耗、零回调）；如要挡住，可在 `CardChoiceManager#start` 入口按 `isSpectator()` 直接返回失败（spec §8.1 明记**本批未做**，勿视为缺陷）；(b) **`PlayerTossEvent` / `ItemTossEvent` 被其它 mod 取消时掉落物蒸发的理论边界**：临时牌守卫 `event/TemporaryCardEvents.java` 在事件取消后自行「尽力退还」，但取消**不会**把物品退回背包（javadoc 原文 "will not prevent them being removed from the inventory"），背包满即**直接销毁**；若他 mod 同时取消/抢占同一条抛掷链，存在掉落物蒸发／双不落地的理论边界 —— **纯代码推论，未实机取证**。⑨ **推送与工作树**：全部提交**未 push**（推送须用户明确要求，且经代理 `http://127.0.0.1:7897`）；`git status --short -uall` 余 **6 行既有未跟踪残留**（4 × `%SystemDrive%/…/*.db` + 2 × `models/*.bbmodel`）—— **勿提交、勿删除**；WSL 下 `.git/hooks/post-commit` 报 `旧 shell: not found` 属**非致命**（提交本身已成功，hook 未执行）。

37. **选卡界面+Jade 双线实机验证闭环与 4 项修复（2026-10-17 晚）**：交接基线：分支 `multi-dev-next`，HEAD 链 `f7ee13e0`（第 36 条交接文档）→ `96352433`（双线首测报告 + 11 个用例文件）→ `71e38e43`（产品修复）→ `2cb56b13`（Jade 构建开关）→ `b05ce817`（mt 工具链 + 回归报告/用例），**HEAD = `b05ce817`**；另有本轮 旧 shell 健壮性改动**仍在工作区未提交**（见 ⑥-b）。各线 `mod_version` 仍为 `2.0.0-SNAPSHOT.128+<后缀>`；**全部提交仅本地、未 push**（`git status -sb` = `ahead 323`）。① **双线实机首测（`96352433`）**：用例 = 选卡界面 `docs/features/card-choice-screen-spec.md` §9（8 条）+ Jade `docs/features/jade-shop-cooldown-spec.md` §5（5 条）；报告两份 —— `docs/reports/card-choice-jade-2026-10-17-2.0.0-SNAPSHOT.128.md`（`neoforge-1.21.1`：§9 **7 PASS + §9-3 部分成立**，Jade §5 **4 PASS + J5 无法判定**）与 `docs/reports/card-choice-jade-forge-1.20.1-2026-10-17-2.0.0-SNAPSHOT.128.md`（`forge-1.20.1`：§9 **7 PASS + C3 原地还原 FAIL**，J1–J4 PASS、**J5 未执行**）。② **首轮暴露 4 类问题（两线报告 D 编号不同，按现象归并；勿按单一编号引用）**：(a) **类型过滤「原地还原」不成立** —— 「不进卡槽」成立，但卡仍被原版 `PICKUP` 拿到光标：neo §5-D1（左键单击/双击）、forge §5-D2（拖动松手 `carried=effect_card_berserkx3`）；(b) **一次双击填满全部空卡槽** —— forge §5-D1 实测 `put_filled=3`；修复前两线 `CardChoiceMenu#quickMoveStack` **逐字同源**（均 `moveItemStackTo(整栈, 0, slotCount, false)`）⇒ **同一缺陷、非 forge 独有**（`71e38e43` 的行内注释亦记「forge 线实测 `put_filled=3`」）；(c) **J5「未装 Jade 启动」无法验证** —— neo §5-D4 / forge §5-D5（Jade 是 Gradle **无条件运行时依赖**，`run/<子项目名>/mods` 无 Jade 文件，构造缺席环境必须改构建）；(d) **mt 工具链** —— `preflight-op` 进世界后注入竞态（neo §5-D2：4/4 失败、手工重注立即成功）+ **两线 dev 客户端不能共存**（forge §5-D4 / neo §9.8-D4-4：同刻 `glfw.dll` 原生崩溃 `EXCEPTION_ACCESS_VIOLATION`，该轮 7 次 `USER_TERMINATED`）+ 从 WSL 起 旧 shell 时 `& <exe>` 子进程 stdout/退出码丢失（neo §9.8-D4-5）。另登记非阻塞项：neo §5-D5（筹码店「空白筹码投入⇒冷却清零」真实交互未跑）、§5-D6（复用旧世界把上一轮掉落物算进 drops）、forge §5-D3（探针回调 `List.copyOf` 在 Rhino 读不到逐项 id，只有 `picked=3` 间接证据）。③ **修复（用户指令「全修」；`71e38e43` + `2cb56b13` + `b05ce817`）**：`71e38e43` **产品修复（两线对等）** —— 类型过滤拒绝扩展到**左键 / 右键 / 创意模式拾取键**三个按下入口（`isPickItemClick` = `keyPickItem.matchesMouse(button)` + 创意判定 `hasInfiniteMaterials()` / `getAbilities().instabuild`；命中即吞、不发包、不进拖动；右键/中键只吞按下、不置 `pressIntercepted`），`quickMoveStack` 的「物品栏→卡槽」改为**一次只搬 1 张**（`copyWithCount(1)` + `return EMPTY`，阻断原版 QUICK_MOVE 的 while 复调），并同步 `card-choice-screen-spec.md` §9-3 新口径与 §12 第四轮小修登记；`2cb56b13` 新增 **`-PtestJade=false`** 运行时排除开关（两线：`compileOnly` 恒在编译类路径 + 条件 `runtimeOnly`，不影响发货产物、不写 `mods.toml`/JarJar）；`b05ce817` **mt 工具链** —— preflight-op「聊天就绪等待 + 注入后回读 + 重试」、失败取证标记**按线隔离**（`.mt_keep_alive-<版本>` + 兼容旧无后缀）+ **启动段全机锁**（`Enter-MtLaunchLock`）、launch 预算**联动 900s**（锁等待 600 + 就绪 180 + 余量 120）、构建守卫**只读恢复**（`mt_preflight.py` 本线 `:sub:` 包装器检测）、`--force` **清除全部**取证标记、启动锁 **TOCTOU**（先 rename 抢占再复核 token）与**锁龄边界**（`max(StaleSec, 就绪预算+60)`）修复；同提交带双线回归报告追加与 6 个新用例文件 + 2 个改写（`CC-RIGHTCLICK` / `CC-DBLCLICK` / `CC-FILTER` / `JADE-NOJADE`，两线）。中间经**一轮独立复核**（spec §12 记「评审 R1 部分成立」，登记「1 中 + 1 低」⇒ **小范围返工**：补齐右键 / 中键拦截 + 清理 `quickMoveStack` 未使用变量）。④ **回归结果（`b05ce817` 报告 §9 / R0）**：**两线全部 PASS** —— neo：`CC-FILTER`（25 步 / 15 断言）、`CC-RIGHTCLICK`（27 步 / 17 断言）、`CC-DBLCLICK`（5 张栈双击只入 1 张）、`CC-OCCUPIED`（§9-7 未误伤）+ **J5 无 Jade 启动**（`logs-nojade/latest.log` Mod List 0 处 jade、`0 ERROR/FATAL`、0 crash-reports）；forge：R1–R10（含 `-PtestJade=false` 正常进世界、4 张 / 2 张栈双击只入 1 张、右键 / 中键 / 非卡物品原版语义）。`preflight-op`：neo 三次干净启动均**首次注入即 OK**，当日全部 `mt_launch` 日志 `PREFLIGHT_OP_RETRY` = **0**；forge 11 次冷启动中 **9 次首次即 OK**（余 1 次在 preflight 前被 GLFW 崩溃打断、1 次是嵌套 `&` 子进程未执行），不再需要手工重注。⑤ **待用户裁决（逐条，未擅自取舍）**：(a) **D4-4 未修** —— 两线 dev 客户端**运行期共存**仍互撞 `glfw.dll` 原生崩溃（驱动级；启动锁只护「spawn → 进世界」，已进世界的客户端仍会被另一线启动杀死）⇒ 是否升级为**会话级互斥**（= 回到串行）或**分机**执行；(b) **Shift+点击现在也一次只搬 1 张** —— 与双击共用 `QUICK_MOVE → quickMoveStack` 路径（`CardChoiceScreen` 注释明写），spec 只规定双击语义、未规定 Shift 语义 ⇒ 是否符合预期；(c) **键盘改绑的拾取键未拦截** —— 屏幕只重写 `mouseClicked`，**未重写 `keyPressed`**，spec §9-3 也只写「改绑到其他鼠标键」⇒ 键盘绑定的 `keyPickItem`（`CLONE`）仍可能把类型不符的卡拿到光标上（**代码推论，未实机取证**）；(d) **`mt_loadergate` 既有 FAIL** —— `装载门禁脚本（已删除）:278` 要求 `mixinbooster` 三段 `mandatory=true`，而 `forge-1.20.1/src/main/templates/META-INF/mods.toml:131` 自 `34e8f7cfb`（2026-09-29，Sinytra Connector 共存）起**故意**为 `mandatory=false` ⇒ 门禁口径与设计冲突，**本批改动前就存在**；(e) **范围外同类 `& <exe>` 写法残留**：`scripts/test/fabric/ft_launch（已删除）:137`（`& cmd.exe /c …`）与 `scripts/verify/**`（如 `verify_forge_loader_gate.py:794/803/806` 的 `& $javac` / `& $java`）—— 注意 `verify_chip_acquisition.py` 的 `& $walk` 是**函数调用**，不属同类。⑥ ⛔ **【2026-10-22 用户裁决：本段整段失效，仅作历史背景，勿据以施工 —— 工具链已回 Windows 原生，取代口径见第 38 条】** **WSL 环境新知（本会话实测；已写入 `scripts/test/TESTING-RULES-OVERVIEW.md（已删除 2026-11-05）` §2.1）**：(a) **`旧 shell.exe` 不在 WSL PATH**（实测 `command -v 旧 shell.exe` 空；`C:\Program Files\原生 shell\7\旧 shell.exe` 存在）⇒ 一律写全路径，禁止用 Linux 侧 旧 shell 跑本仓脚本；(b) **从 WSL 起的 旧 shell 里 `& <exe>` 静默不执行子进程**（无 stdout、`$LASTEXITCODE` 不被创建）⇒ 新原语 **`Invoke-MtChildProcess`**（`scripts/test/旧进程包装模块（已删除）:184`，`旧启动实现 -PassThru` + `Process.ExitCode`；`-Capture` 落临时文件回读），已接入 `mt_launch` / `mt_stop` / `mt_loadergate` 等；**该批改动尚未提交**（工作区 M：`TESTING-RULES-OVERVIEW.md` / `旧进程包装模块（已删除）` / `mt_capture.py` / `mt_ime（已删除）` / `mt_launch（已删除）` / `mt_loadergate（已删除）` / `mt_preflight.py` / `mt_stop（已删除）`）；(c) **git hook 四件套**（`post-commit` / `post-checkout` / `post-merge` / `post-rewrite`，位于**共享** `astral_dice_multiloader/.git/hooks`、**未跟踪**）已加 **旧 shell 三级探测**（PATH 旧 shell → PATH `旧 shell.exe` → `/mnt/c/Program Files/原生 shell/7/旧 shell.exe`）+ **WSL 经 `cmd.exe` 中转**（Windows 版 旧 shell 读不到 `/mnt/f/…`，先用 `wslpath -w` 翻译）+ 全找不到**静默 `exit 0`**；原文件备份为同目录 `*.bak-20261017`。⑦ **继续有效的旧账（与第 36 条同口径，勿重复立项）**：P1 两线（`neoforge-26.1.2` / `fabric-1.20.1`）移植**仍搁置**（立牌批 + 选卡界面 + Jade 倒计时三项均未移植）；`models/` 下两个未跟踪 `.bbmodel`（`强化拒止 - Converted.bbmodel`、`路障 - Converted.bbmodel`）**归属未定**；既有红（非本批）：`tooltip_color_audit` **64 处**、`verify_bountiful_pools` **6 项**；全部提交**未 push**（推送须用户明确要求，且经代理 `http://127.0.0.1:7897`）。

38. **工具链回 Windows 原生（2026-10-17 深夜；取代第 37 条 ⑥ 的「WSL 驱动」口径）**：交接基线：分支 `multi-dev-next`，HEAD = `61968fc5`（第 37 条 + 索引同步），各线 `mod_version` 仍 `2.0.0-SNAPSHOT.128+<后缀>`；全部提交仅本地、**未 push**。① **动作（Windows 上用原生 旧 shell 7 接手后一次性收敛，与 92fbeaf「工具链收敛为纯 旧 shell」同一目标；2026-10-13 的 WSL 回退口径作废）**：(a) **删除** WSL 专属构建入口 `scripts/test/mt_build.sh`（取回：`git show 71f15929:scripts/test/mt_build.sh`）；(b) **重写** `docs/handover-new-session-context.md` 为 Windows 口径 —— §0 改为「位置与自证 / 纯 旧 shell 工具链」，WSL 三条硬事实降级为 §0.2「历史知识（不要据此施工）」，铁律 ⑦ 由「跨环境纪律（Linux 侧）」改为「工具链纪律（Windows 原生）」；(c) `scripts/test/TESTING-RULES-OVERVIEW.md（已删除 2026-11-05）` §2.1 由「从 WSL 驱动工具链」改为「**工具链运行环境（Windows 原生，唯一支持）**」，WSL 三条事实折成一行历史；(d) `docs/agent/AGENTS-full.md`〈Gradle 构建守护规则〉第 6 条由「WSL 回退」改为「**构建一律 Windows 原生**（`mt_build（已删除）` 唯一入口，`mt_build.sh` 已删）」；(e) `docs/handover-2.0.0-dev-next.md` 顶部「新会话提示词 / 环境口径」两行同步；(f) `mt_launch` / `mt_stop` / `mt_loadergate` / `mt_capture` / `mt_ime` / `mt_preflight` 与 `旧进程包装模块（已删除）` / `mt_build（已删除）` 的 **WSL 归因注释**改为 Windows 原生表述，**零行为改动**；`Invoke-MtChildProcess` **保留**并升格为统一子进程原语（`Process.ExitCode` + 可选 `-TimeoutSec` 强杀，不读 `$LASTEXITCODE`）。② **Windows 侧实测证据（本会话、全部原生 旧 shell 7）**：语法门 `scripts/devtools/Test-MtSyntax（已删除）` ⇒ `RESULT: 104 个文件（ps1/psm1=57 / js=47），解析失败 0 个，跳过 0 个`；构建 `mt_build（已删除）` 各线 ⇒ `MT_BUILD: OK (1s)`（`neoforge-1.21.1`，输出含 BUILD SUCCESSFUL 且产物存在）/ `MT_BUILD: OK (23s)`（`forge-1.20.1`）/ `MT_BUILD: OK (3s)`（`neoforge-26.1.2`，产物已更新）；守门 `scripts/verify/verify_chip_shop_ui.py` ⇒ `CHIPUI_TOTAL_FAIL: 0` / `CHIPUI_RESULT: OK`；`tools/check_lang_sync.py -LangDir neoforge-1.21.1/src/main/resources/assets/astral_dice/lang` ⇒ `OK: zh_cn.json(974 keys) 与 en_us.json(974 keys) key 完全一致；ja_jp.json(974 keys)…`（另含既有 `tooltip.astral_dice.chip.perpetual_motion` 结构标记 WARN，改动前即有）。③ **未做与边界（如实登记）**：**未跑实机**（`mt（已删除） --phase env/launch/cases`，须用户下达）；`.git/hooks` 四件套仍是第 37 条 ⑥-c 的**探测版**（Windows 侧命中 `PATH 旧 shell` 第一条，行为不变；未回退成 2026-09-12 的纯 Windows 版）；fabric 线仍走 `scripts/test/fabric/ft_build（已删除）`（`mt_build（已删除）` 不认该线）；第 37 条 ⑤ 的待裁决项（两线 dev 客户端共存互撞 `glfw.dll`、Shift+点击、键盘拾取键、`mt_loadergate` 既有 FAIL）与 ⑦ 的 P1 移植搁置**均未变动**。

④ **复核回填（2026-10-17 深夜；复核对象 `2f27175b`）**：`code_review` 实例在 `protocol-correction` 循环后卡死（20 checkpoints 后连续多次等待约 6 分钟无进展、无终态）⇒ 按第 14 条**立即改派一次性独立子代理**复核，R1–R7 判定 = R1/R2/R4/R5/R6/R7 SUPPORTED、R3 部分成立。已按复核结论改正：`handover-new-session-context.md` §0.2 行尾句**沿用旧版错误**（实测 `neoforge-1.21.1` 的 Java = crlf 315 / lf 41 / mixed 2、`AGENTS.md` = LF、`docs/handover-1.3.0.md` = w/crlf）⇒ 改为「逐文件以 `git ls-files --eol` 实测为准」并附实测数；`ahead 323` 改为「随提交递增、以实测为准」。复核另报的两个 tracked `AGENTS.md.bak-*` 过时陈述（回滚快照要求逐字节一致）与第 37 条 ⑥-b「尚未提交」（实物已在 `95b29313` 落地）**均不回填**，理由记录于此。

39. **AutoJS 求值通道语义 + 怪力乱神用例 + 强化拒止牌面收正（2026-10-18）**：交接基线：分支 `multi-dev-next`，HEAD = **`3c90e653`**，各线 `mod_version` 均为 `2.0.0-SNAPSHOT.132+<后缀>`，**全部提交仅本地、未 push**；工作区只剩 2 个未跟踪 `models/*.bbmodel`（用户 Blockbench 资产）。① **AutoJS 求值语义（写用例必读）**：`eval_js` **只求最后一个表达式** —— 顶层 `return` ⇒ `EvaluatorException: invalid return (autojs-eval#N)`；**非标量返回值被序列化成字符串 `"[object Object]"`** ⇒ 必须自己 `JSON.stringify(...)`；bool 检查必须 `!!(...)`，且 `-Mode Bool` 回来的是**字符串** `"true"/"false"`（按长度判真会恒真）。② **测试台闸门**：`scripts/test/lib/Mt.AutoJs（已删除）` 的 `Invoke-MtAutoJsEval` 增 `-Mode Raw|Json|Bool`（Json = 包 `JSON.stringify(...)`、Bool = 包 `!!(...)`）并对 JSON 文本给出 `ValueParsed`（解析失败为 `$null`、不抛）；``scripts/test/lib/mt_case.py`` 的 `eval_js` 走 `-Mode Json`、`await_state` 走 `-Mode Bool` 且**按 bool 本身判真**（早期把字符串 `"false"` 当真值 ⇒ 假通过）；`scripts/test/cases/AUTOJS-SMOKE-1.21.1.json` 全部改为 IIFE 表达式。③ **怪力乱神用例**：`scripts/test/cases/LINGLING-1.21.1.json`（42 step / 22 assert）在 1.21.1 实机 `MT_CASE_RESULT: LINGLING-1.21.1 = PASS`；冷却实测 `cd=3600t=180s`（规格写 120s ⇒ 记 REFUTED），`d_damage` 判据后由 `3c90e653` 改为 ArmorStand 承伤以规避骰战覆写。④ **强化拒止牌面（`c00b13fc`）**：两线 `textures/entity/repulsion.png` 的北面块 (4,10)-(28,34) := 南面块 (32,10)-(56,34) **逆时针 90°**（`np.rot90(S,1)`），sha256 两线同为 `B59C576BD944F226D8B1C9BB51F984BD42477530660EAEA944E4FD0252088EBE`（改前 `DDD9E97C…4A9E`）；判据 `FRONT vs BACK best=id IoU 1.000`（`OVERALL: PASS`）。⚠️ 早期「南面显示 = 块旋转 180°」口径**作废**：菱形四角 → 正方形角的象限分配带 90° 系统偏移，只有「正面 vs 背面」相对量可靠。⑤ **本批坑**：`/kill` 对 `RepulsionEntity` 无效（`hurt()` 恒 false）⇒ 用 `e.discard()`，且实体 `noPhysics=true`、召唤必须带 `{NoGravity:1b}`；截图判据必须放**纯色背景墙**（天空与云会把连通域掩膜连成一片）、先 `time set 4000` + `gamerule doDaylightCycle false`（否则夜景全黑）、拍照前确认 `mc.screen === null`（GUI 遮挡 ⇒ 假 FAIL）；`mcp_status` 的 save_as 键是**大写开头** `Ok`/`Payload`；用例里 `MA.getSignActiveCooldownEnd(p) - mcp().getTickCount()` **跨服务器重启差 12000t**（冷却种在世界时钟、tick 计数归零）⇒ 先 `--phase env` 重建世界再跑。⑥ **遗留**：「牌面厚度边在相反两侧」**无法测度**（两帧牌面 bbox 平均像素差 1.6/765，N/S 面共享同一方向性明暗且图案现已相同）⇒ 替代证据 = 同一对机位修前判 r180、修后判 id 1.000；forge 线无对应实机用例；26.1.2 / fabric 两线未移植。
⑤ **补充（2026-10-18 复核补跑 + 第三次崩溃，只追加、不改上文）**：(a) **`code_review` 补跑闭环** —— 首跑 job `b766f2a0-2273-4fbd-9bc4-e58e6deacb8e`：两线 `client/RepulsionModel.java` `completed` / 0 findings、`scripts/test/cases/LINGLING-1.21.1.json` `failed` `MODEL_INVALID_JSON`、两张 `textures/entity/repulsion.png` `blocked`（`The encoded data was not valid for encoding utf-8`）；重试 job `24e1c33b-4441-43e7-89b7-a0c4b3198e15`：**同一份 JSON `completed` / 0 findings**（其余 4 个文件走缓存复用 = `excluded`）⇒ **3 个文本件全部完成复核、共 0 findings**，唯一缺口 = 二进制贴图（已用双线同 sha256 `B59C576B…2088EBE` + `rot90(newNorth,3)==south` 逐像素断言 + 实机 `FRONT vs BACK` IoU `1.000` 三重核对替代）。(b) **第三次 DSH 崩溃**（2026-10-18 18:0x）：PTC 报 `warning[PTC-R002] Restored the durable head and skipped 48 unreconstructable historical cell(s)` 并回滚到 `bcae58f9`；当轮工作已先本地提交 ⇒ **零数据丢失**，仅会话历史 cell 受影响 ⇒ 教训 = 阶段成果及时本地提交，崩后先 `git log -1` + `git status` 核对落盘范围（崩溃 cell 内的 `tools.edit` 可能根本没执行）。(c) **并发写事故**：`docs-harness` 与 `autojs-eval-fix` 曾同时改 `docs/handover-2.0.0-dev-next.md` 与 `docs/handover-new-session-context.md` ⇒ 「已完成」行与第 39 条条目出现重复段，已合并去重；预防 = 派活时在共享任务 `write_scopes` 声明写域、写前先看 `git diff`。
## 待办交接：欠账角色立牌登记（2026-10-19，只登记、未实现）

40. **欠账角色立牌（2026-10-19 登记；余 4 个各线仍未实现）**：以下 4 个 Astral Party 角色在本仓各线均**无立牌**（Sykes 已于 2026-11-06 在 P0 两线落地，立牌 id `sykes`；P1 三线待裁决）——判据：`item/sign/` 无对应 `*SignItem.java`、`ModItems.java` 无对应注册、无贴图（各线 `src` 内 grep `Z3000|Luka|A\.L\.|InkShadow|ink_shadow|z3000|a_l` 仅命中 `sea_lantern`/`VANILLA` 等无关字面）。建议 id 与 Wiki 顺序位置：**垃圾桶/Z3000 → `z3000`（编号 109）· 摩托车手/Luka → `luka`（编号 119；wiki 称号=午夜闪光）· 少主/A.L. → `a_l`（编号 118；wiki 称号=暗区少主）· 小猎手/InkShadow → `ink_shadow`（编号 111；wiki 名=墨影）**。下批做立牌时接续顺序按 Wiki 角色编号升序：**Z3000(109) → InkShadow(111) → A.L.(118) → Luka(119)**；开工前须先按〈立牌命名规范〉复核 id 契约，并核对 Luka「摩托车手」与 wiki 称号「午夜闪光」的口径。常态交接见 `docs/handover-2.0.0-dev-next.md` §5.x。
41. **立牌计划正本化 + 金鲤 P1 移植（2026-11-10；只追加，不改 #40 上文）**：仓库根未入库的 `立牌计划表.txt`（用户维护，六项）与 `#40` 的欠账角色对齐后，新增 `docs/features/sign-roadmap.md`（状态总表 + 三项未实现立牌规格 + 顺序 + 开工必做项）。同日状态实读：**金鲤 `souri_sign`** P0 两线已落地并实机通过（规格 `docs/features/souri-sign-spec.md`），P1 三线移植进行中（2026-11-10 用户裁决）；**少主**已以 `al_sign` 在 P0 落地（⚠️ id 与 `#40` 建议的 `a_l` 不同，命名契约待复核）；**魔渊幼体 `sykes_sign`** 五线已落地。仍未实现三项：垃圾桶（建议 `z3000`，wiki 编号 109）、小猎手（建议 `ink_shadow`，wiki 名「墨影」，111）、摩托车手（建议 `luka`，wiki 称号「午夜闪光」，119），顺序沿用 wiki 编号升序。链路现状：`multi-dev-next` 已 push 到 `c02c6b57`，随后五线升版 `26.4-SNAPSHOT.11`（本地提交 `c2494b77`，**未 push**）。
42. **金鲤立牌 P1 三线移植（2026-11-10）**：按用户裁决把 `souri` 推到 `fabric-1.20.1` / `fabric-1.21.1` / `neoforge-26.1.2`，三线 `:compileJava` 均 BUILD SUCCESSFUL，**未实机、未重跑 datagen**（fabric 两线生成产物直接取 P0 同版本，26.1.2 四个 generated 为手工补写、provider 已同步）。语义差异：两条 fabric 线与 26.1.2 均无 `activateForEntity`（非玩家持牌生物主动施放缺失，玩家路径等价）；fabric-1.20.1 不移植 forge 残留键 `souri_awakening`（死亡保留 9 槽、金鳞 index 8）；26.1.2 `MamushiSignItem.addAwakening` 由 `private` 放宽为 `public static`，GeckoLib 5 泛型边界用原始类型绕过（1 条 unchecked）。同时修复 P0 缺陷：`forge-1.20.1` 缺 `assets/astral_dice/animations/souridrink.animation.json`（`SouriDrinkModel` 引用但从未入库）→ 已从 neoforge-1.21.1 补入同 md5 文件。命名门禁 `tools/sign_display_names.json` 金鲤 `lines` 补两条 fabric 线（110,059 项 PASS）；门禁 `LINES` 仍未覆盖 26.1.2（欠账）。
43. **金鲤 P1 三线 datagen 跑通 + 实机闭环（2026-11-10 晚；只追加，不改上文）**：按用户「先补 P1 三线 datagen 再实机，确认无误之后再提交」执行。① **datagen 四处阻塞（均已修在源码）**：(a) `fabric-1.20.1` 的 `runDatagen` 从来跑不通 —— `ModItemModelProvider extends FabricModelProvider` 触发原版 `ModelProvider` 的 blockstate 差分校验（`Missing blockstate definitions for: [card_shop, chip_shop, event_drawer, barricade_collision, abyss_tentacle_collision]`），而本模组方块全为手写 blockstate/model；修法 = 该 provider 改 `implements DataProvider`（照 fabric-1.21.1 手法），156 条 flat item 用 `DataProvider.saveStable` 手写，产出与既有 generated 逐字节一致。(b) `neoforge-26.1.2:runClientData` 首跑 SIGBUS（exit 134，Sodium 探到 RTX 5090 后打 `[NVIDIA_THREADED_OPTIMIZATIONS_BROKEN, NO_ERROR_CONTEXT_UNSUPPORTED]`，崩在 `ld-linux-x86-64.so.2`，JRE 25）⇒ 跑前把 sodium + iris 一起临时移出 `run/neoforge-26.1.2/mods`（只移 sodium 会因 iris 硬依赖失败）。(c) 移走 sodium 后暴露真实缺陷：26.1.2 的 `registerBlockStates` 漏登记 `ModBlocks.ABYSS_TENTACLE_COLLISION` ⇒ 补手写模型 `models/block/abyss_tentacle_collision.json` + `createSimpleBlock` 登记。(d) `fabric-1.21.1` 重跑 datagen 会删掉 `sykes_sign` 产物（provider 漏登记）⇒ `ModItemModelProvider` 补 sykes、`ModRecipeProvider` 补 sykes 配方（MYM/YCY/GDG）。四任务一条命令跑通 `BUILD SUCCESSFUL in 13s`，连跑两遍暂存区摘要不变（md5 `7dfbf0e31550fc41f5034b9fa585df91`）⇒ 幂等。② **按 datagen 为真值接受的漂移**：souri 的 recipe/model 仅 key 顺序与尾换行；advancement 判据键 `has_star_coin_dust` → provider 实际 `has_blank_chip`；1.20.1 格式另加 `sends_telemetry_event:false`；26.1.2 补出原本缺失的 sykes advancement。**本仓 generated JSON 由 Gson 写出、无尾换行**，手抄文件带尾换行 ⇒ 统一以 datagen 输出为准。③ **测试台补 fabric 支持**：`launch.sh`/`stop.sh`/`env.sh` 版本表加 `fabric-1.21.1`（toolchain 21）；fabric 线 `RUN_DIR` 改 `fabric-<ver>/run/client`（Loom runDir）；fabric 启动自动追加 `-PautojsTestMod=1`（否则无 AutoJS），并把 AutoJS 计数置 1 以保持主判据。前置：`~/.m2` 需有 `cc.sighs.autojs:AutoJS-fabric-<线>:1.0.0`（本次用 `publish_autojs_maven.py` 装入，仓库零改动）。④ **P1 三线实机冒烟全部通过（串行，端口不重叠）**：fabric-1.20.1 开世界 **16.794s**、fabric-1.21.1 **21.449s**、neoforge-26.1.2 **14.125s**；三线 AutoJS 两侧 `registered/available=true`，`stop.sh` 全 `LINUX_STOP: OK`，收尾三端口全空、无 java 残留、crash-report 计数等于基线。注册读数：物品恰 1 个 `astral_dice:souri_sign` + `souri_drink` 实体 + `souri_gold_scale`/`souri_dragon` 双效果；三线 `goldScales=0`、`hasDragon=false`（fabric-1.20.1 无 `isEquipped` API，属移植差异）。26.1.2 在 sodium+iris 在位时普通 `runClient` **不崩** ⇒ 前述 SIGBUS 是 datagen 路径专属。⑤ **新修一条 26.1.2 资源问题**：GeckoLib 5（StarEngine 包装）会 eager bake 动画文件，空的 `geckolib/animations/souridrink.animation.json` 报 `No animation definitions found in animation file!`（非致命）⇒ 补最小 idle 动画（`animation.souridrink.idle`，`RotationFix` 恒等旋转 1s 循环），复跑确认该 ERROR 消失（log `scripts/test/linux/logs/26.1.2-20261110-132723.log`）。⑥ **顺带修掉的跨线缺陷**：`abyss_tentacle_collision`（蛟龙触手锚点/不可见碰撞块）的 blockstate/model 原本**五线全缺** —— SykesSignItem 会把它放到世界里，客户端只能退化成 missing model（紫黑方块）。26.1.2 由本批 datagen 的 `createSimpleBlock` 补出；P0 两线与 fabric 两线按同构 invisible 模型补齐（`elements: []` + `particle: minecraft:block/sculk`，与既有 `barricade_collision` 同手法）。实机取证：1.21.1 在 `(100,-60,106)` 与 1.20.1 在 `(13,-60,1)` 放置后，客户端 `getBlockModel(...).getQuads(...)` 七个桶合计 **0 quad**（missing model 会是棋盘面片），日志无 missing model 警告。**遗留**：26.1.2 的 KubeJS `astral_wallet_vision.js` 仍报 `StarCoinWalletState` ClassNotFound（降级为既有噪声，世界可加载）；命名门禁 `LINES` 仍未覆盖 26.1.2。⑦ **提交切分（四笔，均未 push）**：`df801ad8` datagen provider 修复 + generated 产物；`2d11f4bc` 26.1.2 葫芦饮 idle 动画；`132a0412` 测试台 fabric 支持；第四笔 = 文档（本批 + `docs/features/souri-sign-spec.md` §6.1·§7 + `docs/agent/AGENTS-dsh-linux.md` §5.1 与测试台节）。

44. **少主 `al_sign` P1 三线移植（2026-11-10 下午；只追加，不改上文）**：按用户裁决把少主立牌推到 `fabric-1.20.1` / `fabric-1.21.1` / `neoforge-26.1.2`，实现**编译 → datagen → 三线串行实机 → 文档 → 提交**闭环。① **结构性基建（P1 三线原缺）**：`choice/CardChoiceManager.start(player, slotCount, minSlots, type, handler)` 变长下限重载 + `MIN_SLOTS=1`、`Session.minSlots`、`effectiveMinSlots = Math.max(MIN_SLOTS, Math.min(minSlots, slotCount))`；`choice/CardChoiceType.titleKey(slotCount, minSlots)` → `gui.astral_dice.card_choice.title_variable_{any,combat,effect}`；`screen/CardChoiceMenu` 增 `minSlots` 字段与 `OpenData(token, slotCount, minSlots, type)`（VAR_INT 编解码）、`canConfirm() = filledSlots() >= minSlots`，空槽跳过不消耗；旧 4 参重载委托 `minSlots=slotCount`（既有调用点行为逐字不变）。② **代码落点**：每线 4 个 Java —— `item/sign/AlSignItem.java`（P0 语义冻结：`ACTION_ID="astral_dice:al_gift"`、`COIN_PER_CARD=2`、`STARLIGHT_PER_GIFT=1`、`STARLIGHT_PER_ATTRIBUTE=4`、`BATCH_EXPIRE_TICKS=20`、`allowSelf()=false`）、`item/sign/CardGivenHooks.java`、`shop/ChipShopDiscounts.java`、`target/PlayerLikeTargets.java`；集成 `ModItems`（史诗）/ `VitaminPillChipItem` 给牌钩子 / `ModAttachments` 三附件（`AL_PENDING_TARGET` + `CHIP_DISCOUNT_AMOUNT`/`_UNTIL`）/ `TargetSelectionManager`+`TargetSelectionClient` 类玩家放行 / `ChipShopMenu` 三处价格同源 / `ModTooltipHandler` / 创造栏 / datagen×2 / tags×2；三语各 13 键。③ **datagen 实跑**（跑前把 `run/neoforge-26.1.2/mods` 的 sodium+iris 移到 `temp/datagen/parked/`，跑完放回）：`./gradlew --no-daemon :fabric-1.20.1:runDatagen :fabric-1.21.1:runDatagen :neoforge-26.1.2:runServerData :neoforge-26.1.2:runClientData` ⇒ `BUILD SUCCESSFUL in 13s`，日志 `temp/datagen/al-run1.log`，**generated 只新增 10 个 al 文件、无 D 无漂移**；配方三线均 `BXB/KCK/XDX`（black_dye / star_coin_dust / gold_block / blank_chip / diamond_dice），result 键按线各异（1.20.1 `item`、1.21.1 `id`+`count`、26.1.2 `id`）。④ **实机三线串行 PASS**（报告 `temp/live-al/report.md` 163 行；截图 `temp/live-al/*.png`；世界就绪 16.220 s / 18.137 s / 12.184 s；三线 `LINUX_STOP: OK`；crash 计数 4/6/3 = 基线）：三线均 `rarity=ASTRAL_DICE_EPIC` / maxStackSize=1；tooltip **1.21.1 与 26.1.2 运行时全行取证**（四段齐、26.1.2 为「栏位: 立牌」、1.21.1 为 Trinkets「可装备于 立牌 饰品槽」），1.20.1 因 Rhino 对 `TooltipFlag$Default` 嵌套枚举不暴露成员而改 lang + 源码静态取证（`ModTooltipHandler.java:1560/1562`）；选卡会话三线均 `start(p,3,1,ANY,token,handler)` ⇒ `startRet=true`/abandon 后关闭（5 参重载在 1.20.1 Rhino 下二义）；折扣 100→95、`until > gameTime`、`effectivePrice(8)=5`；星光 0→1；未佩立牌时赠卡 no-op（无 `AP_AL_GIFT_STARLIGHT` 锚点）；souri 回归（`getGoldScales=0`/`hasDragon=false`/`GOLD_SCALE_MAX=4`）全绿；ERROR 行去重后全为既有噪声。⑤ **门禁**：`tools/sign_display_names.json` 的 al 条目 `lines` 补两条 fabric 线（26.1.2 仍不在门禁 LINES）⇒ `GATE: PASS` 检查项 **110,663**；`docs/agent/verify-split.py` 全部通过（1 警告＝.bak 快照比对跳过）；`tools/gen_agents_toc.py` 重建后 OK。⑥ **语义差异**：三线均不覆写 `activateForEntity`（P1 无 `SignEntitySkills`，P0 本身恒 deny，玩家路径等价）；刷新只发 `ServerPlayer`（P1 `ChipShopState` 形参是 `Player`）；fabric-1.20.1 补 `CardChoiceType` 两参 `titleKey`；neo26 动作 id 写 `al_gift`、`Inventory#items` 私有 ⇒ `getNonEquipmentItems()`+副手索引、`spawnAtLocation(ServerLevel, ItemStack)`、附件序列化补 `fieldOf("value")`。⑦ **未验证**：1.20.1 tooltip 运行时、星光被动的实际战斗数值、主动技能完整赠卡链路（testworld 无卡）、RCON/专用服。规格文档 `docs/features/al-sign-spec.md`（新建，含 §7 实机读数）；`docs/features/sign-roadmap.md` 的 al 行改为「五线已落地」。
45. **小猎手立牌 `inkshadow_sign` P0 双线首版（2026-11-10 晚；只追加，不改上文）**：按用户 m02258 要求「先做第一版供验收，显示效果由我自己定」落地 `neoforge-1.21.1` + `forge-1.20.1`。① **定名**：注册 id `astral_dice:inkshadow_sign`（用户指定 `inkshadow`；roadmap §2.1 原建议 `ink_shadow` 作废），中文「小猎手立牌」/ en `InkShadow Sign` / ja `インクシャドウのスタンド`（wiki API 本轮 403 反爬，en/ja 暂推定待核实）；`tools/sign_display_names.json` 追加条目 `lines=[neoforge-1.21.1, forge-1.20.1]`。② **冻结常量**（`item/sign/InkShadowSignItem.java`：`WINDOW_TICKS=600`、`PAIR_LIFETIME_TICKS=6000`、`PLACE_RANGE=8.0D`、`SPEED_AMPLIFIER=0.10D`(ADD_MULTIPLIED_TOTAL)、`ACTIVE_COOLDOWN_TICKS=2400`、`STACK_ATTACK_BONUS=2.0D`、`STACK_DURATION_TICKS=2400`、`PORTAL_HAZARD_RADIUS=2.5D`、`PORTAL_HAZARD_DAMAGE=2.0F`、`RETRIGGER_TICKS=60`）。③ **两线统一到 forge 状态机**（本批关键裁决）：首门放置即 `startActiveLockOnUse` → `beginActiveLock(...pendingDeadline)` 进锁定；第二次按键由网络入口前置钩子消费（neo21 `network/SignActivatePayload.handle` 加 `if (player instanceof ServerPlayer sp && InkShadowSignManager.tryPlaceEndFromKey(sp)) return;`；forge 在 `ModNetwork`），**不经 `performSkillForCurio`** —— 否则一次技能会二次触发风扇筹码发牌 / 电流核心 / 技能音效 / `SignActiveTriggeredEvent`。④ **代码落点（每线 6 个 Java）**：`item/sign/InkShadowSignItem.java`、`item/sign/InkShadowSignManager.java`、`entity/InkShadowPortalEntity.java`、`client/InkShadowPortalModel.java`、`client/InkShadowPortalRenderer.java`、`event/InkShadowSignEvents.java`；集成 `ModItems`（史诗/`stacksTo(1)`）、`ModCreativeTabs`、`ModEntityTypes`、`ModClientEvents`、`ModAttachments`（6 个 primitive 附件：pending uuid/dim/deadline、locked slot、stacks、stacks expire）、`ModTooltipHandler`、datagen×2、tags×2、三语各 11 键。⑤ **资产**：`models/inkshadoweffect.bbmodel` 经 `tools/bbmodel_to_geo.py` 转 `geo/inkshadoweffect.geo.json`（28,770 B，9 骨 59 cube）；手写 `animations/inkshadoweffect.animation.json`（idle 2.0 s，四骨 Y 轴自转）；`textures/entity/inkshadoweffect.png`（64×64）、`textures/entity/inkshadow_vortex.png`（64×64 黑色螺旋）、`textures/item/inkshadow_sign.png`（32×32 紫黑拱门）均为首版占位。⑥ **datagen 两个新坑（P0 专属）**：(a) **`runData` 的 launch classpath 会带上 `run/<子项目名>/mods/astral_dice-*.jar`**（日志 `Found valid mod file`），与 `build/classes` 同名 mod 冲突 ⇒ datagen 实际跑旧 jar 代码，新增 provider 全不生效（连跑两遍均「成功但无 inkshadow 产物」）；跑前必须把该 jar 移出 `run/<子项目名>/mods`（同 26.1.2 park sodium/iris 手法）。(b) **`runData` 收尾不退出**：provider 与 `HashCache: … written: N` 行出现即产物已落盘，之后 JVM 卡在 Collective 更新检查线程，`BUILD SUCCESSFUL` 永不到达 ⇒ 判据用 HashCache 行 + `git status <线>/src/generated`，再 `pkill -f dataRunProgramArgs`（pattern 别写进会匹配自身 shell 的字符串）。⑦ **顺带修掉的 P0 datagen 欠账**：`sykes_sign` 配方在 P0 两线**都不是 provider 产物**（neoforge generated 里那份是 `34f5a8f3` 手写进去的、forge 连 json 都没有），本批给两线 `ModRecipeProvider` 补 `MYM/YCY/GDG`（ender_eye / sculk_catalyst / blank_sign / golden_star_plate / diamond_dice）；`forge-1.20.1` 的 `al_sign` 同样只有手写 json、provider 未登记 ⇒ datagen 会把它当 stale 删掉，已补 `basicItem` + `al` 配方（`BXB/KCK/XDX`）。⑧ **漂移口径**：P0 两线 25 个既有 generated JSON 出现纯格式漂移（键序 / 去尾换行）= datagen 真值，接受；`sykes_sign` 的 advancement 在 P0 两线首次生成。⑨ **门禁**：`verify_sign_display_names.py` GATE: PASS（111,290 项）；`docs/agent/verify-split.py` 全部通过（1 警告＝.bak 跳过）；`gen_agents_toc.py` 重建后 OK。⑩ **未做**：P1 三线（红线：不自动跟进）、实机取证（用户未下令）、配方/冷却/显示数值待用户验收。规格 `docs/features/inkshadow-sign-spec.md`（新建，§7 实机取证待回填）。

46. **小猎手立牌第二轮验收改版（2026-11-10 夜，仅 `neoforge-1.21.1`；只追加，不改上文）**：用户 m02953 提了 7 条验收意见（门缺「末影传送门」文本 / 门没贴地 / 门面没黑底没平铺 / 门面改末地传送门样式且不超外框 / 未成对不渲染门面 / 传送一次就失效、要 5 s 间隔且无 actionbar、踩门等 1.5 s 再传 / 刚放好的一对门不要立刻传放置者，需先走出范围），并补「机制参考 Apex 恶灵大招：两扇折跃门双向传送」「被动用立牌图标作状态指示器」「继续完善设计并跑实机，重点放门机制与跨维度」；m03003 更正成对存活 **3:00**。① **常量**（`item/sign/InkShadowSignItem.java`）：`PAIR_LIFETIME_TICKS` 6000→**3600**；删 `RETRIGGER_TICKS=60`，新增 `TELEPORT_COOLDOWN_TICKS=100`（5 s 静默）、`STAND_TICKS=30`（1.5 s 站定）、`OWNER_ARM_RADIUS=4.0D`（放置者保险半径）；`ACTIVE_COOLDOWN_TICKS` 及其覆写已于上一批删除（走全局 180 s 规则）。② **实体**（`entity/InkShadowPortalEntity.java` 重写）：`Map<UUID,Long> teleportCooldown` + `Map<UUID,Integer> standingTicks` + `boolean ownerArmed`（NBT `OwnerArmed` 持久化）；每 2 tick 扫 `inflate(0.6)` 内玩家累计站定、≥30 tick 且不在冷却才 `teleportToPair`（落点 `pairY+0.05`），成功后写本门 5 s 冷却 + 给对面门写冷却并清其站定、`visitedUuids` 首次为真才结算被动叠层、再调 `WarpEngineChipItem.onPortalOrWaystoneTeleport`；离开即清站定；不再用原版 `setPortalCooldown`；ACTIVE 门每 20 tick 对 `Monster` 造 2.0 `SKILL_DAMAGE`（2.5 格）。③ **渲染**（`client/InkShadowPortalRenderer.java` 重写）：删竖立 billboard 漩涡；`MODEL_SCALE=1.6`、`GROUND_LIFT=0.10`（geo 最低点 -0.9945×1.6/16≈-0.0995）、`SURFACE_Y=0.02`、`SURFACE_RADIUS=0.62`、`SURFACE_SPIN_TICKS=200`、`PENDING_RENDER_SCALE=0.95`；地面门面贴图 `textures/entity/inkshadow_portal_surface.png`（64×64 黑底+紫星+圆形 alpha），`entityTranslucentEmissive` + `LightTexture.FULL_BRIGHT`，**只在 `isActive()` 时渲染**；因模型零厚度底板整片遮挡，先 `MultiBufferSource.BufferSource.endBatch()` 再 `disableDepthTest + depthMask(false)` 画门面并立刻恢复。④ **贴图 UV 真缺陷**：geo 声明 32×32 而 `textures/entity/inkshadoweffect.png` 是 64×64 ⇒ GeckoLib 只采样左上 1/4；两线 png 用 LANCZOS 缩到 32×32（2,008 B，两线同 hash `11663bf6…`）。⑤ **被动指示器**：新 `effect/InkShadowStackEffect` + `ModEffects.INKSHADOW_STACK`（BENEFICIAL，`textures/mob_effect/inkshadow_stack.png` = 用户素材 `images/小猎手立牌.png`），`refreshStackHud` 在层数/过期/卸下三处同步 amplifier=层数-1；语言三份补 `tooltip…inkshadow_active.5`、`entity.astral_dice.inkshadow_portal`（末影传送门）、`effect.astral_dice.inkshadow_stack(.description)`，并把 5:00 文案改 3:00。⑥ **实机取证（1.21.1，AutoJS 服务端探针 + 窗口截图；log `scripts/test/linux/logs/1.21.1-20261110-205203.log`）**：起始门 `y=-60` 严格贴地、未配对 `isActive=false` 且不画门面；`tryPlaceEndFromKey` 后两门 ACTIVE、`Expire` 同值（同一 `now+3600`）、20:56:35 建的门 20:59:50 复查 `count=0`；放置者站自己门 26 s 不传，离开 5 格再站 1.5 s ⇒ (46.5,-60,48.5)→(40.5,-60,42.5)；到达后站 2.5 s 不动、5 s 后再站 1.5 s 反向传回（双向 + 5 s 冷却成立）；**跨维度** 下界 (0.5,129,0.5)→主世界 (60.5,-60,62.5)；穿越后 `INKSHADOW_STACK` amplifier=1 / duration=2236、`ATTACK_DAMAGE` base 1→value 5；husk（NoAI，20 hp）在门旁 hp 18→16→14（t=4138/4165/4193）；穿越播 `ENDERMAN_TELEPORT` + 40 粒 `PARTICLE_PORTAL`。⑦ **两坑（已写进 `docs/agent/AGENTS-dsh-linux.md` §5.1）**：(a) **runClient 会把 `run/<子项目名>/mods/astral_dice-*.jar` 当额外 mod 载入**，与 `-Dfml.modFolders` 的 `build/classes` 同名冲突 ⇒ 实机跑旧 jar（源码已改 `setPos(pos.getY())` 而实机门仍 -59.75 就是这条）；跑前 `mv run/<子项目名>/mods/astral_dice-*.jar temp/live-parked/`，跑完放回；(b) 后台 job 里 `DISPLAY`/`XAUTHORITY` 为空 ⇒ 客户端 6 分钟后失败并报 `Authorization required, but no authorization protocol specified`，三份 `run/start-*.sh` 已加兜底（`/tmp/.X11-unix/X0` ⇒ `DISPLAY=:0`；`/run/user/$(id -u)/xauth_*` ⇒ `XAUTHORITY`）。⑧ **未做**：forge-1.20.1 未同步（仍 2400 冷却、无末影音效、门 +0.25、旧一次性穿越逻辑）；P1 三线未做；门面尺寸/转速/模型缩放待用户逐项目视验收；死亡与退出作废在第二轮代码下未重跑。文档：`docs/features/inkshadow-sign-spec.md` §1/§2.1/§2.2/§2.3/§2.4/§3/§4/§5/§6/§7/§8 全量回填、`docs/features/sign-roadmap.md` 状态更新。
47. **小猎手 `inkshadow_sign` 同步到 forge-1.20.1 + 少主 `al_sign` 创造栏缺项（2026-11-11 00:0x；只追加，不改上文）**：用户 m04349「将小猎手最新更改推到 1.20.1，另外之前的少主立牌（al）在创造栏和 JEI 中都没有，先修复 AL 这个问题，拉起实机，另一路做小猎手 1.20.1」。① **AL 根因**：P0 两线 `init/ModCreativeTabs.java` 的 `dice_tab` `displayItems` 里都漏了 `output.accept(ModItems.AL_SIGN.get())`（fabric 两线与 neo26 都有；物品注册 / lang / generated model / 贴图均在位）⇒ 两线各补一行（提交 `f19bf1a4`）。实机：1.21.1 `CREATIVE_MODE_TAB.get(astral_dice:dice_tab).getDisplayItems()` 含 `astral_dice:al_sign`；JEI 19.70 `Internal.getJeiRuntime().getIngredientManager().getAllItemStacks()` 1,923 项含 al_sign 与 inkshadow_sign；1.20.1 forge 创造栏 161 项裸名含 `al_sign`（forge KubeJS 的 `String(list)` 去掉命名空间，须搜裸名）。② **forge 同步面**（teammate `port-forge-1201-ink`，报告 `temp/port-forge-inkshadow/report.md` 175 行；20 改 + 4 新文件 +874/−603）：11 个 Java 改 + 新 `effect/InkShadowStackEffect.java`，覆盖稀有品质（`AstralRarities.rare()`）、简化配方（`X=ModItems.STAR_COIN`、`D=ModItems.DICE`）、门对 3:00（`PAIR_LIFETIME_TICKS=3600`）、门贴地（`setPos(x+0.5, y, z+0.5)`，去 +0.25）、站定 1.5 s（`STAND_TICKS=30`）+ 每门 5 s 静默冷却（`TELEPORT_COOLDOWN_TICKS=100`）、主人先离 4 格（`OWNER_ARM_RADIUS=4.0D`）、跨维度双向、下界传送门三件套音效（`PORTAL_AMBIENT`/`PORTAL_TRIGGER`/`PORTAL_TRAVEL`，跨维度起点补 `PORTAL_TRAVEL`）、被动按存活门对（第 7 附件 `INKSHADOW_PAIR_EXPIRIES`）+ `inkshadow_stack` HUD、门面平铺且仅成对渲染。资源：geo/animation/entity png/item png 换成 neo 同 hash 版（`f1384edc…` / `cd8f5a44…` / `bb157dfa…` / `35a1f3c7…` 全部与 1.21.1 逐字节一致），新增 `inkshadow_portal_surface.png`、`inkshadoweffect.png.mcmeta`（blur:false）、`mob_effect/inkshadow_stack.png`；三语各 14 键。③ **1.20.1 平台差异**：渲染层由 `GeoModel#getRenderType(entity, texture)` 决定（1.20.1 GeckoLib 无 `GeoEntityRenderer` 的 1.21 钩子），顶点写法仍是 `vertex(pose,…).color().uv().overlayCoords().uv2().normal().endVertex()`；玩家 tick 用 `TickEvent.PlayerTickEvent` END phase；提示走 `SignActionBar`；多 `isAttackable()` / `skipAttackInteraction(Entity)`；保留旧附件键与旧 `inkshadow_vortex.png`；存档键换成 neo 口径 ⇒ 旧首版门实体重载后退回非 ACTIVE（临时实体，可接受）。④ **datagen**：跑 `:forge-1.20.1:runData` 前 park `run/forge-1.20.1/mods/astral_dice-*.jar`，`HashCache … written: 1` 后 `pkill -f 'dataRunProgramArg[s]'`；只改 `src/generated/resources/data/astral_dice/recipes/inkshadow_sign.json`（X=`astral_dice:star_coin`、D=`astral_dice:dice`）。⑤ **实机（1.20.1，log `scripts/test/linux/logs/1.20.1-20261110-235422.log` 11,972 行，game_pid 239325）**：`rarity=ASTRAL_DICE_RARE`、`getHoverName()`=「小猎手立牌」、配方 `byKey(astral_dice:inkshadow_sign).isPresent()=true`；`placePortal` 两次 ⇒ 两门 ACTIVE、y=-60 贴地、`getDisplayName()`=「末影传送门」；(310.5,-60,300.5) 再站 (315.5,-60,302.5) 3.5 s ⇒ (321.5,-60,306.5)；跨维度 主世界 (340.5,-60,320.5) ⇒ 下界 (0.5,128,3.5)；装备立牌穿**新门对** ⇒ `INKSHADOW_STACK amp=0 dur=3474`、`ATTACK_DAMAGE=3.0`（base 1+2.0），同一对门再穿不加层；无 unknown soundEvent、无新增 crash（ERROR 仅既有 Embeddium taint）。⑥ **未验证**：1.20.1 tooltip 运行时文本（该线 Rhino 取不到 `TooltipFlag$Default`，也无 `Java.type`）⇒ 只做静态核对；门面尺寸/转速/视效仍待用户目视；死亡/退出作废在 forge 终态代码下未重跑。文档：`docs/features/inkshadow-sign-spec.md` §6 改「forge 已同步」+ 新增 §7.1f、`docs/features/sign-roadmap.md` 小猎手行更新、`CHANGELOG.md`/`CHANGELOG_ZH.md` .11 段补两条（AL 创造栏、forge 同步）。
48. **小猎手 `inkshadow_sign` 移植 P1 三线 + 三线实机（2026-11-11 01:0x–02:1x；只追加，不改上文）**：用户 m04892「将墨影做到P1三线，并依次做好实机」。① **代码面**（三笔提交）：`5777004a` fabric-1.20.1、`4caa00ff` fabric-1.21.1、`18d5d89c` neoforge-26.1.2；每线 8 个 Java（`item/sign/InkShadowSignItem`、`item/sign/InkShadowSignManager`、`entity/InkShadowPortalEntity`、`client/InkShadowPortalModel`、`client/InkShadowPortalRenderer`、`effect/InkShadowStackEffect`、`event/InkShadowSignEvents` 或平台等价物）+ 集成点（`ModItems` 稀有品质、`ModCreativeTabs`、`ModEntityTypes`、`ModEffects`、`ModAttachments`、实体渲染注册、`ModTooltipHandler`、网络入口前置钩子、datagen×2）+ 主资源（ink128 geo/png、idle 动画、门面贴图、物品图标、状态图标、手册中英、`signs`/`stand` 标签、三语各 14 键）+ generated（model / recipe / advancement；配方 `BXB/KCK/XDX` = ender_pearl / star_coin / yellow_dye / blank_chip / dice）。② **平台差异（必须记住的两条）**：(a) fabric 两线的 `platform.event` 垫片**每 tick 触发两次** ⇒ `TickEvent.PlayerTickEvent` 必须判 `Phase.END`，否则站定 30 tick 变 15 tick；(b) fabric 两线 `curioTick`→`onCurioTick`、`onUnequip`→`clearSignData`，fabric-1.21.1 走 Trinkets 饰品槽，26.1.2 按新版 API 全改写（`Identifier.parse` / `Optional<Holder>` / `getSelectedSlot`+`createInventoryUpdatePacket` / `sendOverlayMessage` / `ResourceKey.identifier()` / `ValueInput`·`ValueOutput` / `hurtServer` / 8 参 `teleportTo` / GeckoLib 5 `adjustRenderPose`·`postRenderPass`）。③ **datagen**：`:fabric-1.20.1:runDatagen :fabric-1.21.1:runDatagen :neoforge-26.1.2:runServerData :neoforge-26.1.2:runClientData` ⇒ BUILD SUCCESSFUL 13s，只新增 10 个 inkshadow 产物、无删除无漂移；**跑前必须 park 五枚 `run/*/mods/astral_dice-*.jar`**（同 P0 两坑）。④ **实机（三线串行，全 PASS）**：fabric-1.20.1 log `fabric-1.20.1-20261111-014318.log`（门对 (9.5,-61,16.5)+(14.5,-61,21.5)，站定 3.5 s 传、2.6 s 不动、7.1 s 反向传回）、fabric-1.21.1 log `fabric-1.21.1-20261111-015857.log`（(14.5,-61,36.5)+(20.5,-61,42.5)，3.6 s 传 / 7.6 s 反向）、26.1.2 log `26.1.2-20261111-020546.log`（(106.5,-61,103.5)+(112.5,-61,109.5)，3.6 s 传 / 7.4 s 反向）；三线物品 / 创造栏 / 门对 ACTIVE 均核、`stop.sh` 全 `LINUX_STOP: OK`、端口清零。⑤ **新发现的真缺陷（待裁决）**：**跨维度放置门对在 P1 线不成立** —— `resolvePendingPortal` 用 pending 维度的 level 查起点门实体（`fabric-1.20.1/.../InkShadowSignManager.java:175-183`），起点门区块卸载即查不到 ⇒ 红字「起始之门已消失」+ 保留窗口；实体级 `activate(...)` 本身支持跨维度。候选修法：区块 ticket / 存起点坐标后强制 `getChunk` / 延长窗口；改一需同步五线。⑥ **环境三坑（已写进 Linux 规则）**：`XAUTHORITY` 必须显式给（KDE 会话重启后 Xwayland 的 `-auth` 文件改名，本轮 `/run/user/1000/xauth_reiZZS`；缺则 `GLFW error 65548` + `Authorization required`）；显示器休眠时 `mcp__computer-use-linux__screenshot` 全黑（Xwayland 无 DPMS）⇒ 视觉取证要等人醒；**NeoForge 1.21.1 的 early display 在会话锁屏时无法交接窗口**（`EARLYDISPLAY: Failed to initialize the mod loading system and display` + `We seem to be having trouble handing off the window, tried for 1 second`），fabric 线与 26.1.2 不受影响。⑦ **未做**：P0 1.21.1 的跨维度放置决策性验证（受锁屏阻塞）、三线视觉取证（截图全黑）、跨维度缺陷修法。文档：`docs/features/inkshadow-sign-spec.md` 头部「五线已落地」+ §5 缺陷条 + §6 三行 + §7.1g + §8 四条，`docs/features/sign-roadmap.md` 快照与三行状态，`CHANGELOG.md`/`CHANGELOG_ZH.md` .11 段各两条。

49. **小猎手传送门跨区块/跨维度放置修复（2026-11-11 下午；只追加，不改上文）**：用户 m05330「先修复区块卸载问题，用方案1，需要实机验证」。① **真因（推翻先前的「只是找不到实体」判断）**：`resolvePendingPortal` 用 pending 维度的 level `getEntity` 在区块卸载时返回 null，只是表层；根因是**门实体在没有玩家 ticket 的区块里连第一次 tick 都跑不到，因此不会被写进区块存档** —— 实测 `placePortal` 放的门从不出现在 `run/forge-1.20.1/saves/testworld/entities/*.mca` 里，而 `/summon astral_dice:inkshadow_portal` 生成的同类实体可以落档；把区块强制拉回后 `level.hasChunk(cx,cz)` 为 true 但 `getEntity(uuid)` 仍为 null。② **修法（五线同构）**：(a) 方案1 —— 每线 `component/ModAttachments.java` 增 `INKSHADOW_PENDING_POS`（`Codec.LONG`，`Long.MIN_VALUE` = 无；neo 两线 `DeferredHolder`，fabric/forge `AttachedDataKey`，行号见 `neoforge-1.21.1/.../ModAttachments.java:873` 与 getter/setter `:919/:923`），`placeStartPortal` 写 `pos.asLong()`、`clearPending` 复位，`resolvePendingPortal` 取不到实体时按坐标 `level.getChunk(...)` 再解析一次；(b) 门实体自钉区块 —— `entity/InkShadowPortalEntity.java:186` 起 `chunkForced` 字段 + `forceOwnChunk()`（`:188`，`setChunkForced((int)Math.floor(getX())>>4, …)`）+ `releaseOwnChunk()`（`:194`），`tick()` 每拍 `forceOwnChunk()`（`:209`），覆写 `remove(RemovalReason)` 释放（`:202`）；`item/sign/InkShadowSignManager.java:106/:132` 在起始门/终点门 `addFreshEntity` 后各钉一次。**1.20.1 的 `Entity#discard()` 与 `Entity#setRemoved(RemovalReason)` 都是 final，只能覆写 `remove`**。③ **实机（`forge-1.20.1`，log `scripts/test/linux/logs/1.20.1-20261111-130421.log`，wrapper 402705 / game 402886）**：跨区块放置 ⇒ `start=true end=true`、两门 ACTIVE、站定 4 s 从 (150002,-60,150002) 侧传到 (171002.5,-60,171002.5)；跨维度放置（主世界 ↔ 下界屋顶）⇒ 两门 `start=true end=true`，玩家不在下界时门实体在且 `forcedChunks=1`；双向穿越 主世界→下界 (300.5,128,300.5)、落点 5 s 冷却后回主世界 (210002.5,-59.95,210002.5)；`stop.sh` ⇒ `LINUX_STOP: OK`。`neoforge-1.21.1` 轮次因 NeoForge early display 无法交接窗口未实机（其余四线只编译通过）。④ **调试教训**：(a) 门「30 s 就消失」= `WINDOW_TICKS=600` 窗口到期自毁（`remove reason=DISCARDED tick=600`），是设计行为不是 bug，探针须在同一 cell 内放完两门或脚本延长 deadline；(b) 实机前必须 park `run/<子项目名>/mods/astral_dice-*.jar`，否则跑的是 jar 里的旧代码（本轮先踩：`javap` 有 `getInkShadowPendingPos`、jar 里没有，日志 `Found valid mod file astral_dice-26.4-SNAPSHOT.11+forge_1.20.1.jar`）；(c) 跨维度落点被原版安全定位压到 `dy=-1` 时门对反向需跳到 y+1 才符合站定判定 `dy ∈ [-0.5,1.0]`。⑤ **文档 / 规则**：`docs/features/inkshadow-sign-spec.md` §2.3/§5/§7.1h/§8 回填；`docs/agent/AGENTS-dsh-linux.md` 增「实机期间必须阻止 KDE 锁屏与睡眠」（用户 m05435：`systemd-inhibit --what=idle:sleep:handle-lid-switch … --mode=block sleep 7200` + `ScreenSaver.Inhibit` 开、`kill` + `UnInhibit <cookie>` 关）。⑤ **补证（2026-11-11 13:29–13:56，四轮串行）**：`neoforge-1.21.1`（log `scripts/test/linux/logs/1.21.1-20261111-132958.log`）跨维度放置 + 穿越双成立 —— 主世界 (5002,-60,5002) 放起始门、下界 (302,128,302) 放终点门 ⇒ `end=true pending=false`、两门 ACTIVE，玩家站定 4 s 由下界落到主世界 (5002.5,-60.0,5002.5)，两维 `getForcedChunks()` 各 1；`neoforge-26.1.2`（log `scripts/test/linux/logs/26.1.2-20261111-135118.log`）主世界→下界放置 ⇒ `start=true end=true`，逐维实体扫描 overworld 3 门全 ACTIVE / the_nether 1 门 ACTIVE。**P1 三线视觉取证补齐**（上轮显示器休眠截图全黑）：fabric-1.20.1 / fabric-1.21.1 / 26.1.2 的 ink128 门环 + 黄眼 + 平铺紫色星盘门面正常且严格贴地（window 8156118636023553 / 1415715373759046 / 6287081372416062）。探针口径（写入 spec §7.1i）：门 y 取 `sl.getHeight(Heightmap$Types.MOTION_BLOCKING,x,z)` 的返回值（即空气层，用 -1 会埋进地面）；`placePortal` 连调两次即成对且不要求装备立牌；26.1.2 上 `p.serverLevel()` 不存在（用 `p.level` 属性）、`getForcedChunks()` 已改名（改逐维扫实体）、`level.getEntities()` 直接可迭代（无 `getAll()`）；1.21.1 Rhino 无 `getClass()`（用 `String(e.type)` 过滤）、`srv.getLevel(ResourceKey)` 二义（改 `getAllLevels()` 逐维比对 `String(lv.dimension)`）。仍未实机：fabric 两线的跨维度放置（视觉已取证、逻辑同源）。

## ⛔ WSL 口径失效对照（2026-10-22 用户裁决，仅存历史）

> **背景**：DSH 改为 Windows 原生作业（当时口径：git bash 只承担 git、测试台一律 原生 shell 7；⛔ 该 旧 shell 测试台已于 2026-11-04 整体作废为 bash + python），下述 WSL 专用条款**全部失效**，出现在旧文里只当历史背景，**不得据以施工**。源条款位置：`AGENTS.md` 开头「## ⛔ 回滚裁决」块（原 1–5 条）、全局 `~/.codex` 规则、以及本文件〈Gradlew 构建守护规则〉第 6 条与第 37 条 ⑥（已就地标注失效）。

| WSL 条款（原文位置：AGENTS.md 回滚裁决 / 全局 `~/.codex` 规则） | 现行 Windows 口径（2026-10-22 起） |
|---|---|
| `/etc/profile.d` 代理注入（`99-wsl-proxy.sh`、`99-wsl-github.sh`）、`wsl-env-restore.sh` | Windows 侧代理走系统环境变量（Clash `http://127.0.0.1:7897`）；**无注入脚本、无需恢复** |
| `/opt/zulu` + `use-jdk` 切换 JDK | JDK = `C:\Program Files\Zulu\zulu-21`（21.0.12）；`forge-1.20.1` 的 toolchain 17 由 Gradle 从 `%USERPROFILE%\.gradle\jdks` 取（已缓存 Adoptium 17.0.20），不要手改 |
| `rsync` 到 `~/work/adm-*` 副本再编译 | 副本口径**作废**：直接在 `D:\MCProject\astral_dice_multiloader` 工作树跑 `gradlew.bat :<线>:classes|jar`，产物与提交同源 |
| WSL git 对 worktree 报 `not a git repository` 的变通（`--git-dir=` / 改走 `cmd.exe`） | **该问题不存在**：git 一律用 git bash 的 `git`，写 `git -C D:\MCProject\<工作树> <子命令>` 或先 `cd` 进工作树 |
| 「bash 里没有 旧 shell / 只能 `sh` 跑测试」类兼容说明 | ⛔ 本行已于 2026-11-04 反转（原文「测试台一律 `（历史命令）<绝对路径>（已删除）`」作废）：测试台现为 `bash scripts/test/win/mt.sh` + `python scripts/test/mt_*.py` |

补充说明：
1. 上表 5 条已改写进 `AGENTS.md` 开头「## ⛔ 回滚裁决」块（现为 1–6 条，另加收尾第 7 条）；本文件末尾只保留此对照表作历史记录。
2. `~/.codex/AGENTS.md` 里的 WSL 注入脚本说明描述的是 **Codex 侧（Linux/容器）自己的环境**，与 DSH 无关；**2026-10-22 决定不改该文件**，但 DSH 不得再引用其 WSL 路径/脚本。
3. 本文件〈Gradlew 构建守护规则〉第 6 条早已是「构建一律 Windows 原生」；第 37 条 ⑥（WSL 环境新知）已就地标注整段失效，第 38 条即其取代口径。
4. 每次改动本文件后必须跑 `python docs/agent/verify-split.py`，四项 `[OK]`（快照保序包含 / 红线区逐字 / 索引无空洞 / 体量 < 32K）才算过，并同步 `AGENTS.md` 索引末行行号与终止行。
## 待办交接：DSH 原生批次（2026-10-22）

41. **DSH 接手批（Windows 原生）—— 规则口径改写 + 守门假红修复 + 立牌冷却补齐（2026-10-22）**：交接基线：分支 `multi-main`，交接点 `7df4dab2`（其后一条 `docs(handover)` 提交 = `5b134a38`），版本 `1.5.0-pre.3`，各线 `mod_version = 1.5.0-pre.3+<后缀>`、`starengine_version = 1.1.0-pre.2`。① **WSL→Windows 口径改写（提交链 `cf872bfb` → `76b2c4d2` → `3e90be38`）**：`AGENTS.md` 开头「## ⛔ 回滚裁决」原 1–5 条整体改写为 1–6 条 Windows 口径（测试台唯一 旧 shell 7 / 编译与实机都 Windows 原生 / 产物以 `build\libs` 为唯一来源并核 sha256 / git 一律 git bash 的 `git -C` 不需 `--git-dir=` 与 `cmd.exe` / `~/work/adm-*` 与 `/mnt/**` 副本作废 / 注入脚本与 `/opt/zulu`+`use-jdk` 作废），原「测试收尾关游戏」顺延第 7 条；`docs/agent/AGENTS-full.md` 就地标注 L2861（WSL 等价命令）与第 37 条 ⑥（WSL 环境新知）失效，并新增本文件末尾〈WSL 口径失效对照〉5 行表；`docs/handover-1.5.0-pre.3-main.md` §1/§7 改 Windows 口径。判据 `python docs/agent/verify-split.py` 四项 `[OK]`。⚠️ **坑**：`AGENTS.md` 正文不得出现「生效红线区」两个分隔标记的完整字面量（脚本按它切分，实测报「红线区 19,092 字符 vs 原文 11,520 字符 [FAIL]」）；`tools.edit` 插多行会把整文件转成 LF，需全量 `\r\n` 归一化。② **`verify_probe_class_refs` 六处红点全部定性为「守门自身缺陷 / 产物陈旧」，无一是源码缺口**：JEI 走 **Curse Maven**（`neoforge-1.21.1/build.gradle:187` `curse.maven:jei-238222:8512040`、`forge-1.20.1/build.gradle:272` `curse.maven:jei-238222:8778011`）而脚本原只解析 `maven.modrinth`；`org.lwjgl.glfw.GLFW` 由加载器运行期提供（gradle 缓存 `lwjgl-glfw-3.3.x.jar`）；`net.minecraftforge.registries.ForgeRegistries` 只出现在 `kubejs/1.21.1/server_scripts/astral_bugfix_probe.js:16817`/`:16833` 的 JSDoc 反例里；`client.DamageNumberStore` 红因 `neoforge-26.1.2/build/libs` 最新仍为 `astral_dice-1.3.7-beta.2+neoforge_26.1.2.jar`（2026-10-05），该 jar 内该类条目 0（源码侧 2026-09-26 由 `46986687` 加入）⇒ 产物与源码不同源。脚本修正 = 新增 `$script:CurseRe` + `curse.maven` 缓存解析循环、白名单加 `org.lwjgl.`、新增 `Remove-JsComments`（先删 `/*…*/` 再删 `(?<!:)//…`，不吃 URL 的 `://`）。修正后：1.21.1 = 150 处 / 1.20.1 = 142 处 / 均 **0 处不可解析**，26.1.2 = 108 处 / 剩 1 处（陈旧产物）⇒ 末行 `RESULT: FAIL（1 处）`；该脚本判 FAIL 时 **`exit 1`**（2026-10-22 实测），判据只看末行。「处数比修前多 2/1/1」的根因 = 旧剥注释实现会误删真代码，被删掉的 `Java.loadClass` 不进判据；现实现为单趟字符串感知扫描，并对 `build.gradle` 同样先剥注释（顺带消掉 `maven.modrinth:immediatelyfast` 误报）。③ **立牌冷却口径补齐（9 个而非 11 个）**：`item/sign/` 下 `BonnieSignItem` / `DorothySignItem` / `HaiqingSignItem` / `JillSignItem` / `MegasSignItem` / `MosesSignItem` / `RenSignItem` / `TeruSignItem` / `ZhaoSignItem` 各 +2 行（注释 + `ModAttachments.setSignActiveMaxCooldown(<receiver>, (long) (<与 setSignActiveCooldownEnd 同一表达式>))`），P0 两线同改（整份 diff = 23 文件：18 java + 4 文档 + 1 脚本；两线 9 个立牌的匿名 action 内部类字节码内含该调用，外层类不含）；`JasmineSignItem:121` 与 `KomachiSignItem:150` **故意不改** —— 它们只缩短已有冷却（Jasmine 读 `maxCooldown` 后 `cdEnd - maxCooldown/2`、Komachi 把剩余 ×0.7），是 max 的**消费者**，写 max 会改错基准。判据：`gradlew.bat :neoforge-1.21.1:classes :forge-1.20.1:classes` BUILD SUCCESSFUL。④ **`run/<子项目名>/mods` 已重投**：两份 pre.3 产物 sha256 与 `build\libs` 逐一相符（neo `09980b2e…`、forge `70b347ba…`），两个 P0 整合包本即同一对 jar（各自成对带 `starengine-*-1.1.0-pre.2.jar`）。⑤ **复核工具坑**：`code_review_execute` 内联跑会撞 cell 600s 墙钟且超时后拿不到结果（`code_review_status` 缺 `jobId` 报 `Invalid review job id`），预览还会过期（`Preview missing, expired or owner/model/directory changed`）⇒ 正解 `code_review_preview({})`（传绝对路径会报 `Unsafe repository path`）→ `code_review_start({phase:'execute',previewId,confirmed:true})` → `code_review_wait`。⑥ **未做（如实登记）**：1.20.1 创造模式扣卡**实机复验仍未做**（静态判据成立：`forge-1.20.1/.../item/card/BaseEffectCardItem.java:337`/`:423` 与 `.../screen/CardChoiceMenu.java:134` 均 `if (!player.isCreative())`；neo 侧用 `consume(1, player)` 内建 instabuild 判定），须用户明确下达实机；P1 两线（26.1.2 / fabric）一律未动；未 push、无 tag。
## 🧰 代码审查 / 复核通道（2026-11-07 用户裁决：改用一次性 subagent + `review-agent` 技能，`dsh_code_review` 弃用）

> ⛔ **2026-11-07 用户裁决（现行正本，取代 2026-10-22 的 `@michengai/dsh-code-review` 口径）**：代码复核 = **一次性独立 `subagent` + `review-agent` 技能**（只读、缺陷优先）。
> **`dsh_code_review` 工具与插件 `@michengai/dsh-code-review`（含 `/review`、`/review-status`、`/review-cancel`）一律弃用，不得再调用**。本节以下即现行口径；旧接口表已删除，历史批次条目按下一段「历史条目读法」理解。

**现行唯一口径**（AGENTS.md 红线区〈二次验证规范〉与〈子代理与测试环境硬规则〉第 4 条已同步为同一口径）：

| 项 | 值 |
|---|---|
| 执行方 | 一次性独立 `subagent`（全新 context、单任务、用完即弃）；派单前先 `skill({ name: "review-agent" })` 载入技能 |
| 范围 | brief 里写清绝对路径 / 提交号 / 提交区间（例「审查工作树未提交改动，含未跟踪文件」「审查提交 `7e7cf978`」）；子代理自行取 git status、git diff 与相关代码 |
| 判据 | R1..Rn 一次性写全（复核对象 + 背景 + 逐项判据 + 输出要求）；禁止喂主会话结论（会诱导附和） |
| 输出 | 判定 SUPPORTED / REFUTED / 部分成立 + 逐字证据 `文件:行号` + 未验证项 + 最小修法 |
| 与功能审查的关系 | 同一个子代理不得既写码又复核；复核走 review-agent，功能审查（静态取证 / `:<线>:classes` 编译 / `scripts/verify/**` 守门 / 与需求逐字对账）由另一个一次性独立子代理执行 |

**历史条目读法**：本文档「待办交接各批」里的 `dsh_code_review` / `code_review` 及其 run id / jobId 均为历史记录（2026-10-22～2026-11-06 的执行方），2026-11-07 起不再可执行；要复核就按上表派 review-agent 子代理。

## 🧭 派活口径：只用 DSH 自己的子智能体（2026-10-22 用户裁决）

**用户原话（2026-10-22）**：「DSH 的 AGENTS 中，不要使用 Codex 的 Delegate Task。而是使用 DSH 自己的子智能体工作。仍然遵循之前主 Agent 识别需求、分配工作、验收成果的要求，Subagent 用来干活和汇报。」

### 1. 背景：为什么换

旧文档里的派活口径写的是 Codex 侧 MCP 委派服务（`C:\Users\xmace\.codex\mcp\delegation\server.mjs` 的 `delegate_task`，超时钳制 `[60,1800]`、同 cwd 互斥 `DELEGATION_BUSY`、日志 `…\delegation\server.log` 的 `done code=0 timedOut=false`、`codex resume` 回放）。那是**另一个宿主**（Codex / Linux 容器侧）的工具，DSH 会话里既连不上那个服务，也没有它的互斥兜底 —— 照旧文档施工只会得到「派不出去 / 等不到回报 / 以为是并发其实是空转」。**自 2026-10-22 起：DSH 会话唯一派活通道 = DSH 自带子智能体。**

### 2. 工具映射（现行）

| 场景 | 用什么 | 关键约束 |
|---|---|---|
| 一次性、可独立验收的活（写码 / 取证 / 移植 / 功能审查） | `subagent` | **全新 context，看不到本会话** ⇒ brief 必须完全自包含（目标 + 路径 + 判据命令 + 交付格式）；派发即返回 `subagentId`，结果由子代理 `send_message` 回报，运行时另有完成通知 |
| 接续本会话上下文（续写、二次核查；**复核不算**，见下一行） | `subagent_fork` | 继承本会话**已完成回合**（不含当前进行中的这一轮）⇒ 不必重复背景，但新事实仍要写清 |
| 需要多人并行 / 长期角色（跨文件、跨模块） | `spawn_teammate`（Team Lead 专属）+ 共享任务板 `team_task_create` / `team_task_update` / `team_task_list` | 每个 teammate 的 `write_scopes` 必须**互不重叠**；`send_message` 中途改需求；`wait_agent` 长超时一次到位；`interrupt_agent` 止血 |
| 复核（二次验证） | `subagent` + `review-agent` 技能 | **一次性独立子代理**（2026-11-07 起）；`dsh_code_review` 已弃用；见〈二次验证规范〉与〈代码审查 / 复核通道〉 |

### 3. 纪律（与契约 §A「A 方案」并用）

1. **主 Agent 分工不变**：识别需求 → 分配工作 → 验收成果；Subagent 只负责干活与汇报。
2. **一次派发只做一件事、只给一个编译目标**；brief 缺项时子代理只能自行决定 ⇒ 宁可多写 3 行判据，也别事后返工。
3. **禁止轮询**：子代理完成由**运行时通知**；`list_agents` / `job_list` / 反复 `wait_agent` 探进度一律不执行（每轮询 ≈ 一次主 Agent 全上下文请求）。
4. **验收只看产物**：`文件:行号` + 命令输出片段 + `git rev-parse --short`；不看子代理的自述。
5. 子代理回报「没收到任务 / 需要澄清」⇒ 用 `send_message` 补一次，**最多重试 1 次**；仍失败**如实上报用户**，禁止在主会话反复重派。
6. 模型路由**固定且唯一**（2026-10-22 用户裁决）：`provider: "deepseek-official"` + `model: "deepseek-flash"`（= DeepSeek-V4.1-Flash），**用且只能用**它，不得随意更改模型 —— ⛔ 原「确需深推理才换更强 model」与「可用 provider/model 用 `list_subagent_models` 现查」两种口径**作废**；`list_subagent_models` 仅核注册表，不得据此换模型；路由失效 ⇒ 停下报用户。

### 4. 手册与同步位置

操作手册（工具选择 / 四条收敛规则 / 标准流程 / 中断三查 / brief 模板 / 失败模式）：`docs/agent/delegation-runbook.md`（2026-10-22 整篇重写为 DSH 口径，Codex `server.mjs` 字段只留在末尾〈历史〉段）。
规则本体：`AGENTS.md` 契约 §A 第 3 / 6 条、§B 首句与③、新增 **§B-2**（派活只用 DSH 自己的子智能体）。

### 5. 历史条目读法

旧版 `docs/agent/delegation-runbook.md`（2026-10-22 之前，已整篇重写）与 `docs/handover-new-session-context.md:85` 旧文里出现的 `delegate_task`、`timeout ≤1800s`、`DELEGATION_BUSY`、`fork_turns="none"`、`server.log` 等字样，**均为 2026-10-22 之前的 Codex 侧记录**，一律读作「DSH 子智能体派活」；那些超时/互斥字段在 DSH 侧不存在（并发编译靠人守，见手册 §1 第 2 条）。

---

43. **pre.4 批次：实体拆除口径 + 两个管理命令 + 筹码效果图标（2026-10-22）**：交接基线 `afdcd453`（pre.3 周期末条，`docs(modpack)` 整合包交接单），本批把版本从 `1.5.0-pre.3` 升到 **`1.5.0-pre.4`** 并落五件事。
    ① **强化拒止可被玩家拆除**（P0 两线 `entity/RepulsionEntity.java`）：`hurt(DamageSource,float)` 收窄为「只认 `Player` 来源」——`isClientSide` / `isRemoved` / `isDeadOrDying` 直接 `false`，`!(source.getEntity() instanceof Player)` 也 `false`；命中时 `markHurt()` + `broadcastDamageEvent`，`dealt = max(MIN_PLAYER_DAMAGE = 1.0F, amount)`，归零走 `shatter()`；`getHurtSound(DamageSource)` 改 `SoundEvents.GLASS_HIT`；`die(DamageSource)` 服务端直接 `shatter()`。
    ② **死亡观感改「船 / 盔甲架」口径**（两实体）：路障 `die()` = `super.die` + `release(false)` + **同 tick** `remove(RemovalReason.KILLED)`，不播放生物式躺倒/变红动画。
    ③ **两实体各补 `public void kill()` 覆写** —— 根因：原版 `/kill` 的路径是 `Entity#kill()` → `hurt(damageSources().genericKill(), Float.MAX_VALUE)`，而 `genericKill` 的 `getEntity()` 为 `null`，`hurt` 一旦收窄成「只认玩家/生物来源」就恒返回 `false` ⇒ 实体**杀不掉且无任何提示**。`RepulsionEntity#kill` 直接 `shatter()`；`BarricadeEntity#kill` 走 `die(this.damageSources().genericKill())`。
    ④ **`/astralparty killbarricade|killrepulsion [<radius>|all]`**（两线 `command/AstralPartyCommand.java`）：权限 2；省略半径默认 **64 格**，显式 `radius` 取 1..1024，`all` 清当前维度；实现先收集再 `discard()`，每次落 `LOGGER.info` 机器行 `AFTERM|type=…|killed=…|mode=…|radius=…|dim=…|x=…|y=…|z=…`；lang key `command.astral_dice.astralparty.<verb>.success`（zh/en/ja 三语）。
    ⑤ **11 个筹码类状态效果图标换无边框素材**（P0 两线各 11 张 `textures/mob_effect/*.png`）：`cutter_ready` / `cutter_blade_ready` / `electric_sword_ready` / `railgun_ready` / `adrenaline_ready` / `adrenaline_high_ready` / `flashlight_ready` / `whetstone_ready` / `cursed_sword_ready` / `magic_tome_count` / `revenge_halberd` ← `images/shop/unbord_chips/<中文名>.png`（32×32）。工具 = `tools/gen_chip_effect_icons.py`（`--apply` / `--check`）+ 清单 `tools/chip_effect_icon_map.json`（11 条，**守门唯一事实源**）。
    ⑥ 版本与文案：各线 `gradle.properties` 的 `mod_version` 升 `1.5.0-pre.4`（`neoforge-1.21.1:37` / `forge-1.20.1:41` / `neoforge-26.1.2:54` / `fabric-1.20.1:29`），`starengine_version` 不动；`README.md` / `README_ZH.md` 各 5 处版本串；两份 CHANGELOG 各 3 处改写 + 2 条新条目。
    **产物（`gradlew.bat :neoforge-1.21.1:jar :forge-1.20.1:jar`，BUILD SUCCESSFUL）**：neo `2,556,723 B` `7198cc75a559514e1f982074dae7d8f4a875845491fc6a7409ee47daa03c7878`；forge reobf `2,602,280 B` `fbb776271b8fa3b7189c3d5c810282c58b0de1b0db042b7affe03825c0139227`；forge dev named `2,572,814 B` `6a445c8fa2451b394e05c9228279e1c579d18d5c3006f29caacaa2ec35cf5cba`。投放 **4 处**（`run/neoforge-1.21.1/mods` = reobf、`run/forge-1.20.1/mods` = named dev jar、两个 P0 整合包 = reobf），逐处 sha256 MATCH，旧 pre.3 已删。
    **判据（全绿）**：`python tools/gen_chip_effect_icons.py --check` ⇒ `effects=22 misses=0 unaligned=0`（exit 0）；`python scripts/verify/verify_effect_icons.py` ⇒ `RESULT: PASS`（各线 65/65/53/53）；`python tools/check_lang_sync.py` ⇒ exit 0（P0 两线 zh/en/ja 各 **1045** 键一致）；jar 内 `javap`：neo `RepulsionEntity` 含 `hurt` / `getHurtSound` / `die` / **`kill()`**，`BarricadeEntity` 含 `die` / **`kill()`** / `remove(RemovalReason)`，forge reobf 对应 SRG `m_6469_` / `m_7975_` / `m_6667_` / **`m_6074_`**（kill）/ `m_142687_`；11 张图标与源文件 md5 全等。
    **坑（新增）**：`ja_jp.json` 也必须补 key（`check_lang_sync.py` 核三语，只补 zh/en 直接 FAIL）；脚本化插 key 别塞成同一行（JSON 合法但 diff/grep 漏）；效果图标守门**必须靠清单**，纯「图标像素 == 筹码物品图」启发式在素材被覆盖后永远空跑绿。
    **未做（如实登记）**：pre.4 的拆除口径**未实机**（需玩家实砍 + 目视死亡观感，待用户下达）；P1 两线（26.1.2 / fabric）的筹码效果图标仍是带边框版；未 push、无 tag。
    **交接文档**：`docs/handover-1.5.0-pre.3-main.md` → **`docs/handover-1.5.0-pre.4-main.md`**、`docs/handover-1.5.0-pre.3-modpack.md` → **`docs/handover-1.5.0-pre.4-modpack.md`**（`git mv` 保历史），引用同步 `docs/agent/AGENT-SPLIT.md:40` 与 `docs/handover-new-session-context.md`（3 处）。
44. **史莱姆立牌被动改为「每 15 秒最多触发一次」（2026-10-22 用户裁决）**：用户要求 tooltip 被动描述末尾补「每 15 秒触发一次」，实读发现实现是 **1 秒**（`HURT_COOLDOWN_TICKS = 20`）⇒ 报差异后用户选「实现也改成 15 秒」。落点：
    ① P0 两线 `item/sign/LuluSignItem.java` 常量 **20 → 300**（neo `:68` / forge `:70`；`onHurt` 的 `nowTick - getLuluLastHurtTick(player) < HURT_COOLDOWN_TICKS` 判据与 `COOLDOWN_REDUCTION_TICKS = 200L` 未动）；
    ② P0 两线 × zh_cn/en_us/ja_jp：`tooltip.astral_dice.sign.lulu_passive` 末尾各追加一行（`每 §915 秒§7 触发一次§r` / `§7at most once per §915s§r` / `§915 秒§7 に 1 回のみ発動§r`）、`astral_dice.guide.entry.lulu_sign.2` 句末补括注（每 15 秒最多触发一次）；
    ③ 本文件 L986 立牌技能一览 lulu 行被动列订正为「受到**敌对目标攻击** +1 治愈，主动技能冷却 -10 秒；**每 15 秒最多触发一次**（300 tick；原 20 tick）」（顺带订正原文误写的「受到伤害」）；
    ④ 两份 CHANGELOG 各 1 条（写在 `#### 平台与兼容性` / `#### Platform & Compatibility` 之前）。
    判据：`gradlew.bat :neoforge-1.21.1:jar :forge-1.20.1:jar` BUILD SUCCESSFUL；`javap -p -c -constants` 命中 `private static final int HURT_COOLDOWN_TICKS = 300;` 且 `onHurt` 在；jar 内三语 tooltip/手册文本核对通过；`tools/check_lang_sync.py` exit 0（P0 三语各 **1,045** 键一致）；`scripts/audit/tooltip_color_audit.py` **174 处 = 基线 174 处**（用 `git archive HEAD` 导出副本复跑同数，命中项无 `lulu_passive`）。
    坑：多行 tooltip 追加带色句子必须三语 **§ 数相等**，否则 `check_lang_sync` 报「结构标记不一致」（详见 `docs/handover-1.5.0-pre.4-main.md` §6 坑 15）。
    未做：P1 两线（26.1.2 `LuluSignItem.java:170` / fabric `:161` 内联 20）仍 1 秒且文案未改（欠账，随 P1 批次）；**无实机读数**（「15 秒内只吃一次受击」属计时行为，待用户下达实机）。
45. **派子代理一律屏蔽人格注入（2026-10-22 用户裁决）**：红线区〈子代理与测试环境硬规则〉新增第 8 条，`AGENTS.md` 与 `docs/agent/AGENTS-full.md` 同批逐字落地（红线区两文件必须字节一致）。口径：
    ① 所有 `subagent` / `subagent_fork` / `spawn_teammate` 的 brief，除「你是一位……」职业声明外**必须原文带**一句「不要使用任何人设 / 角色扮演 / 语气修饰 / 昵称自称，按你的职业身份以中性技术口吻输出」；② 复核 / 审查 / 取证类任务**必须用全新上下文的 `subagent`**（`subagent_fork` 会把主会话里带人设的对话一并继承）；③ 子代理回报出现人格化表达（自称、卖萌、情绪表演）即**交付不合规**，主 Agent 要求重发中性版结论，**不把带情绪的段落当证据**；④ 主 Agent 自己对用户的回复不受此限 —— 人设只作用于表达层，不进入派活与验收。
    判据：`python docs/agent/verify-split.py` 四项全 [OK]（红线区仍与快照 L2–L120 逐字一致、索引覆盖到新末行）；`grep -c '屏蔽人格注入' AGENTS.md docs/agent/AGENTS-full.md` 两文件均 ≥1；`grep -c '不要使用任何人设' AGENTS.md docs/agent/AGENTS-full.md` 均 ≥1。本批只做规则落地，未实派子代理。
46. **强化拒止品质改为奇特（2026-10-22 用户裁决）**：① 用户原话「强化拒止稀有度改为『奇特』（它是专属效果牌，按照规则所有专属牌都应该是奇特品质）」。② 实测 `is_exclusive` 标签 7 项中 6 项早已是 `AstralRarities.bizarre()`（活体书页 / 命运的指引 / 福 / 祸 / 撕咬 / 龙之咆哮），只有 `effect_card_repulsion` 是 `epic` ⇒ 本批把它改成 `bizarre()`，两线各一处：`neoforge-1.21.1/src/main/java/com/merlinkitsune/astral_dice/item/ModItems.java` 与 `forge-1.20.1/src/main/java/com/merlinkitsune/astral_dice/item/ModItems.java` 的 `EFFECT_CARD_REPULSION`（`.rarity(AstralRarities.epic())` → `.rarity(AstralRarities.bizarre())`），同处注释「品质:史诗(用户需求)」→「品质:奇特(bizarre;2026-10-22 用户裁决:专属牌一律奇特,原为史诗)」。③ 规格侧：本文档〈战斗牌品质〉块后新增「专属牌品质总则」一行（专属牌 = 奇特，标签 7 项全对齐，新增专属牌先定奇特档）；`docs/features/repulsion-card-spec.md` 在用户原文引用之后追加 2026-10-22 裁决注记（原文逐字不改）；`CHANGELOG_ZH.md` / `CHANGELOG.md` 的「新增专属效果牌强化拒止」条目品质由「史诗 / Epic」改为「奇特（bizarre）/ Bizarre」。④ 影响面：rarity 只改tooltip 边框色 / 名称色 / 稀有度文案（`client/RarityTooltipFrame` 与库 `AstralRarities` 的 `bizarre` 档），不影响功能、配方与池子 —— 本牌本来就在 `is_exclusive` 标签里，`CardShopJeiRecipes` 排除 `pinnacle` / `bizarre` 与 `ExclusiveCardUtil` 均按标签走，无二次改动。⑤ 判据：P0 两线 `:neoforge-1.21.1:classes` + `:forge-1.20.1:classes` BUILD SUCCESSFUL；jar 内 `javap` 的 `EFFECT_CARD_REPULSION` 初始化块调用库的 `bizarre()`（neo 生产为 `bizarre` 方法引用、forge reobf 见对应 SRG 名）；`python docs/agent/verify-split.py` 四项 [OK]。⑥ P1 两线（`neoforge-26.1.2` / `fabric-1.20.1`）未动，登记为欠账（同 1.5.0 正式版前的移植批）。实测欠账形态 = **整张牌尚未移植**：`grep -rni repulsion neoforge-26.1.2/src` 与 `fabric-1.20.1/src` 各 0 命中，两线 `is_exclusive` 标签各 6 项、无 `effect_card_repulsion` ⇒ 随 P1 批次整体移植（item / entity / lang / patchouli / tag 全套），**不是**「一行 rarity 待改」。
47. **电击手套命中 FX：Irons 粒子库电火花 + 落雷冲击音（2026-10-22 用户请求）**：① 用户原话「为『电击手套』命中的目标创建 FX 效果：优先读取之前的 Irons 粒子库，使用电火花的粒子效果，并寻找一个合适的音效添加上」。
    ② **粒子取证**：`particle/LibraryVariants.java` 共 179 张，实测拼图对比后选 `COMET_AZUR_FILAMENT=57`（锯齿蓝丝，唯一像电弧）、`GLINTSTONE_SPARK=111`（亮青火花芯）、`FROST_SPARK=100`（细碎十字闪）；`client/LibraryParticle.java:30-34` 证实 `rgb` 走 `setColor` **逐通道相乘**（= 染色）、`quadSize = scale * 0.35F`、寿命 12–20 tick、全亮、无重力。
    ③ **音效取证**：本机**无 ffmpeg** ⇒ 不新增 `.ogg`；`javap` 两线确认 `net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_IMPACT` 在 1.21.1 与 1.20.1 都存在（`LIGHTNING_BOLT_THUNDER` 是雷鸣尾音，不用）。
    ④ **实现（P0 两线）**：新类 `combat/ElectricShockFx.java` —— `victimCenter(LivingEntity)`（脚底 + 半身高）、`sparksAt(ServerLevel, Vec3)`（三批 `sendParticles(new LibraryParticleOptions(...))`：电弧×2 scale 1.7 / 火花×7 scale 0.9 / 细闪×4 scale 0.7，rgb `0x9BE8FF` 与 `0xE8FBFF`）、`shockSound(ServerLevel, Vec3)`（`LIGHTNING_BOLT_IMPACT`，音量 0.5 / 音调 1.5）；`audio/SoundPlayback` 新增 `playAt(Level, double, double, double, SoundEvent, float, float)` 重载（旧 5 参委托它，`volume<=0 || pitch<=0` 直接返回）；`item/chip/ElectricGloveChipItem#executeShock` 在 `if (!dealt) continue;` **之后**逐目标放火花（只有真吃到伤害的目标有电光），循环外 `if (hitAny)` 只在中心播**一次**音效（避免半径 3 格多目标叠成轰鸣）。
    ⑤ **判据（静态全绿）**：`gradlew.bat :neoforge-1.21.1:jar :forge-1.20.1:jar` BUILD SUCCESSFUL；两 jar 均含 `combat/ElectricShockFx.class` 且 `javap` 三方法签名齐全；neo `SoundPlayback` 两个 `playAt` 重载（5 参 / 7 参）齐全；4 处投放 `Get-FileHash` 全 MATCH。
    ⑥ **未做（如实登记）**：**无实机读数**（火花观感 / 音效音量音调需用户明确下达）；P1 两线（26.1.2 / fabric）未移植。
    ⑦ **踩坑**：粒子库没有「球形电爆」题材，别硬找；`LibraryParticleOptions` 的 `rgb` 是**乘法染色**，冷白（0x9BE8FF）会压暗原贴图，想保亮要用接近白色的值。
    ⑧ **复核**（`dsh_code_review` run `cdda4ad6-b3c6-4ca1-bda8-692d4a87b9fb`）：R1–R7 **全部 SUPPORTED**，无代码 / 产物缺陷；提 3 项文档订正**已就地修** —— `docs/handover-new-session-context.md.md` 的 forge devlibs 仍写旧哈希（2,572,866 / `544b61de…` ⇒ 2,574,494 / `67bc4d24…`）与 18:09 时间戳；`playAt` 重载参数数写成「6 参 / 8 参」（实为 **5 参 / 7 参**）；未推送数写 31（实况 30，FX 批未提交）⇒ 顺带把正本 §0 第 1/2 条与第 14 条「未提交」对齐。
48. **筹码商店品质外框恢复 + 卡牌购买补钱包音效（2026-10-22 用户报障）**：① 用户原话「筹码商店表示品质的外框（3种颜色）莫名其妙丢失了，需要补回来。然后购买卡牌也没有 wallet 音效，补上。」
     ② **丢框根因**：提交 `fe4aa05f`（2026-10-21「筹码无边框图标」批）本意只换图标的**素材**，却把 `neoforge-1.21.1` / `forge-1.20.1` 的 `screen/ChipShopScreen` 里 `TEX_QUALITY_1/2/3` 常量、`qualityTex(int)` 助手与 `renderOffers` 的品质外框 blit 一起删了；三张 28×28 描边环 `assets/astral_dice/textures/gui/shop/chipshop_quality_{1,2,3}.png` 一直都在（无需补美术）。
     ③ **恢复绘制**：`renderOffers` 里 `int frame = ChipShopClientState.qualityCode(chip)` 优先（DataSlot 码）→ `frame <= 0` 退 `qualityFrameIndexOf(stack)` → `frame != QUALITY_FRAME_NONE` 才 `blitStrip(guiGraphics, tex(qualityTex(frame)), QUALITY_X[chip], QUALITY_Y, QUALITY_SIZE, QUALITY_SIZE)`；`qualityTex` 1→`TEX_QUALITY_1`、2→`TEX_QUALITY_2`、其它→`TEX_QUALITY_3`；24×24 图标仍内缩 `CHIP_ICON_OFF`（`(QUALITY_SIZE - CHIP_ICON_SIZE) / 2`）。`client/ChipShopClientState:24`、`shop/ChipShopCatalog` javadoc 同步口径。
     ④ **钱包音效**：`shop/CardShopMenu#handleBuy` 成功尾段（`actionBar(... "msg.astral_dice.card_shop_bought" ...)` 之后）补 `SoundPlayback.playTo(buyer, ModSounds.WALLET_DEPOSIT.get())`；拒绝/失败分支不响（既有先例 = `block/EventDrawBlock` 抽奖盒购买成功、同文件转账成功）。
     ⑤ **守门口径反转**：`scripts/verify/verify_chip_shop_ui.py` 的 G2b 由「断言不画外框」改成**正向**（5 条 `$frameNeed` + `qualityTex` 方法体三档映射正则 + 输出行 `CHIPUI_FRAME`），`$drawnTexNames` 恢复全部 13 张；``scripts/verify/mutate_chip_shop_ui.py`` 的 M38（neo 挖掉绘制入口）/ M39（forge `frame == 2` → `frame == 9`）同步反转。
     判据：`verify_chip_shop_ui.py` ⇒ 两线 `CHIPUI_ASSETS: 13/13` / `CHIPUI_LAYOUT: 31/31` / `CHIPUI_TOTAL_FAIL: 0` / `CHIPUI_RESULT: OK`；`mutate_chip_shop_ui（已删除）` ⇒ `MUT_TOTAL: 39，判红 39` / `MUT_RESULT: OK`（**先建 `temp\t87`**，否则报 `Could not find a part of the path ...\temp\t87\mutation.log`）；`gradlew.bat :neoforge-1.21.1:jar :forge-1.20.1:jar` BUILD SUCCESSFUL（18:32）⇒ neo `2,558,631 B` `742132dd…` / forge `2,604,187 B` `4b984008…` / devlibs `2,574,721 B` `8f81e4c3…`，4 处投放 sha256 全 MATCH；`javap -p -c` 两线 `CardShopMenu` 的 `SoundPlayback.playTo` 与 `WALLET_DEPOSIT` 各 2 次（原转账 + 新购买），`ChipShopScreen` 的 `qualityTex` 2 / `qualityCode` 4 / `blitStrip` 7。
     ⑥ **坑（新）**：反向断言守门对「用户可见的既有行为」会变成假绿（外框被误删时它照样全绿）⇒ 特性回归类守门必须正向；变异套件单跑 2–4 分钟，`run_code` 默认 120s 打断会把变异留在源码里（本批残留 `if (chip > 0) {`，已改回 `if (chip >= 0) {`）。
     ⑦ **未做（如实登记）**：**无实机读数**（三色外框观感 / 购买音效待用户下达）；P1 两线（26.1.2 / fabric）未移植本批。
49. **pre.4 全量实机测试（2026-10-22 19:00–19:40，用户下达「pre.4 以上所有更改全部做一遍实机测试并输出报告」）**：① 范围 = pre.4 落地的全部改动（强化拒止可拆 / `/kill` / `/astralparty killbarricade|killrepulsion` / 11 个筹码效果图标换无边框 / 史莱姆立牌被动 15 秒 / 电击手套命中 FX / 筹码商店三色品质外框恢复 / 卡牌购买钱包音效）；**P0 两条线各 10 条用例 = 9 条机器判据 PASS + 1 条截图取证**（4 条新用例 × 2 线 + 6 条回归）——`PRE4-CHIPSHOP-FRAME-*` 的 `assert/vision` 在 ``scripts/test/lib/mt_case.py`:1623` 是 **DELEGATED**（`:2439` 标 `→VIS`），不判红绿；产品源码**零改动**。
     ② **新增的探针能力（测试资产，两线各一份）**：`scripts/test/resources/kubejs/<线>/server_scripts/astral_fixbatch_probe.js` 加 `/astralfixbatch hurtby <tag>`（现场造 NoAI 掠夺者 → 施加一次怪物近战伤害 → 同 tick 读 `heal/last/now/since/hp` → 攻击者立刻 discard；伤害链 `p.damage` → `p.attack` → `mob.doHurtTarget` → `mob.attack`，`api=`/`tried=` 全落机器行）与 `fbxDoLuluHealRead` 的 `now` 改用既有 `fbxNow(p)`（`p.level.getGameTime()` 在 Rhino 下取到 -1）；`scripts/test/resources/kubejs/<线>/server_scripts/astral_bugfix_probe.js` 加 `/astralprobe barplace <tag> <dx> <dz>`（复刻 `item/card/BarricadeCardItem#applyEffect`：落 `ModBlocks.BARRICADE_COLLISION` → `create` → `placeAt(x+0.5,y,z+0.5)` → `setCollisionPos` → `addFreshEntity`）并给 `doLuluPrep` 补装金骰子（`putInSlot(p,"dice",…,0)`，骰子总闸门 `BaseSignItem#performSkill:84-90`）。
     ③ **首轮 3 条红全部定性为「测试资产陈旧/缺能力」，不是 pre.4 回归**：(a) `PRE4-BARR-KILL` —— 裸 `/summon astral_dice:barricade` 的实体在 `BarricadeEntity#tick` 首段 `if (collisionPos == null) { discard(); return; }` 自毁 ⇒ `killed=0` 恒真，改走 `barplace`；(b) `PRE4-LULU-15S` —— 探针读 `now=-1`（`getGameTime()` 派发失败）且玩家被怪打死（附件清零）⇒ 改 `fbxNow` + 保命 regeneration + `/effect clear @s`；(c) `LULU-SIGN` —— 两条断言还要求「友方 pig 被瞬间治疗 6→10」，该能力已在 **2026-09-28 用户裁决**删除（`LuluSignItem` javadoc 与 `apply()` 逐字可查），且该用例自 **2026-10-01** 骰子闸门（`3c8f0d36`）起就开不出会话 ⇒ 断言改 `pig_hp=6->6`、prep 补骰子。
     ④ **判据读数**：强化拒止 `AP_FX_RP1R_REP_READ:n=1` → 怪物近战 `RP2R:n=1` → 玩家 999 点 `RP3R:n=0` → `/kill` 后 `RP4R:n=0` → `AFTERM|type=repulsion|killed=2|mode=all` / `killed=1|mode=radius|radius=8`；路障 `AP_B1_BARR:placed=1:n=1` / `AP_B2_BARR:placed=1:n=2` → `AFTERM|type=barricade|killed=2|mode=all`、重建后 `/kill @e[type=astral_dice:barricade]` ⇒ `killed=0`（已由 `kill()` 覆写接管）、`killbarricade 8` ⇒ `killed=1`；15 秒冷却 `LL1 heal=1:since=0` → `LL2 heal=1:since=132`（300 tick 闸门挡住）→ `LL3 heal=2:since=0`（1.20.1 同形 `since=131`）；收尾 `MT_STOP: OK` / `MT_CLEANUP_SAVES: PURGED 1` / `MT_CLEANUP_RESULT: OK`，`Get-Process java` 仅 3 个 Gradle 守护。
     ⑤ **判据边界（如实登记）**：观感类（火花像不像电 / 音效音量音调 / 图标美术 / 碎裂粒子 / 死亡动画帧）**无字节判据**，机器行只证明「结算发生 / 实体同 tick 消失」；卡牌购买钱包音效只到「购买路径确实调了 `SoundPlayback`」（`javap` 2 次 + `CHIP-CLIENT-BUY` 回归）；三色外框只有截图（vision = DELEGATED，机器判据在静态守门 `verify_chip_shop_ui.py` 的 G2b）。P1 两线按用户口径不测。复核（`dsh_code_review` run `5f2955ef-125c-420b-8f5b-498d03d206df`）R1/R2/R4–R7 SUPPORTED、R3 部分成立，两处 finding 已修：vision=DELEGATED 的 PASS 口径（坑 27）与 `LULU-SIGN-*` 残留「友方 6→10」文案；改过的 4 条用例双线重跑全 PASS。
     ⑥ **新增三条测试坑（正本 §6 坑 23–26）**：`ServerPlayer#hurt` 在 Rhino 下派发不到（`TypeError: … It is not a function, it is "boolean"`，声明在 `LivingEntity`）且 **1.20.1 没有 `/damage` 命令**（1.20.2 才进原版）⇒ 两线共用的玩家受伤用例必须走 `hurtby` 链；裸 summon 路障必自毁；陈旧用例会把「规格已变」误报成回归；长效增益用例必须 `/effect clear @s` 否则污染后续用例（实测把 `hp=12->16` 顶成 `20->20`）。
50. **`models/` / `images/` / `sound/` 是随时更新的素材目录（2026-10-22 用户裁决）**：① 用户原话「`astral_anvil.bbmodel` 是用户下一步更新准备用的素材，不要乱动。models、images、sound 这 3 个目录随时更新。有新文件是正常的。」
     ② **仓库事实**：`models/` 有 7 个已跟踪 `*.bbmodel`（cardshop / cardshop_villager / chipshop / chipshop_villager / eventblock / `强化拒止 - Converted` / `路障 - Converted`），`models/astral_anvil.bbmodel` 是**未跟踪的用户素材**；`images/`（324 文件）与 `sound/`（24 文件）由 `.gitignore:63`（`images/`）/ `.gitignore:67`（`sound/`）**整目录忽略** ⇒ `git status --short -uall` 里本就不会出现它们，看不到属正常。
     ③ **纪律**：这三个目录里出现未跟踪 / 变动的文件**属正常现象**，一律**不得**当成「不属于自己的改动」写 `docs/agent/CONFLICT.md`、**不得**删除 / 移动 / 重命名 / 擅自纳入提交；需要其中某个文件入库时先问用户。
     ④ **`models/astral_anvil.bbmodel` 专指**：用户下一步更新（铁砧相关）要用的素材，**只读**，不得改写、不得作为交付物挪出 `models/`。
     ⑤ **判据**：`git status --short -uall` 只剩这三个目录下的新文件时**不算工作树脏**；提交一律用显式路径 `git add <具体文件…>`，禁止 `git add -A` / `git add .`（会把用户素材一起卷进提交）。



## 51. pre.5 指示器批 + 激光卡顿归因（2026-10-22 用户裁决）

**背景**：用户一次提三件事 —— ① 电磁炮的「就位」效果指示器多余，删掉；② 磨刀石 / 安全气囊触发后没有任何「还要多久才能再触发」的提示，要做**同名**倒计时指示器（把冷却时间关联到效果计时器）；③「在整合包环境里发射激光会让客户端卡一下」，查原因。版本同时 bump 到 `1.5.0-pre.5`。

**① 删电磁炮指示器（P0 两线）**

- `effect/ModEffects.java`：删 `RAILGUN_READY`（`railgun_ready`，0x81D4FA）。
- `event/PlayerTickEvents#updateChipBonusIndicators`：6 枚 → **5 枚**（删 `refreshIndicatorInfinite(..., ModEffects.RAILGUN_READY, RailgunChipItem.isEquipped(player) && ChargeManager.getStacks(player) >= RailgunChipItem.CHARGE_REQUIRED)`），import 由 `RailgunChipItem` 换 `AirbagChipItem`。
- 资源：删两线 `textures/mob_effect/railgun_ready.png`、删三语 `effect.astral_dice.railgun_ready`、删 `tools/chip_effect_icon_map.json` 的 railgun 条目。

**② 磨刀石 / 安全气囊冷却倒计时（P0 两线）**

- 新效果 `WHETSTONE_GUARD_CD`（`whetstone_guard_cd`，0xCFD8DC）/ `AIRBAG_GUARD_CD`（`airbag_guard_cd`，0xFFB74D），均 `ChipReadyEffect`。
- 与既有 ∞「生效中」指示器**语义不同**：只在保命**真的触发后**出现，`duration = 剩余冷却`；显示名沿用筹码本名（用户要求「名称仍然用磨刀石、安全气囊」）。
- `PlayerTickEvents#updateChipCooldownIndicators(player)` + `refreshIndicatorRemaining(player, effect, equipped, endTick)`：`remaining = endTick - player.level().getGameTime()`；`!equipped || remaining <= 0` ⇒ 有则移除；否则偏差 > `REMAINING_TOLERANCE = 40` tick 才重施加（原版效果自己递减，与剩余冷却天然同步，不必每 tick 发包）。
- **不能**放进 `!diceGated` 分支 —— 卸下骰子后就没有人负责移除图标。
- 为什么在 tick 里统一同步而不是触发点 `addEffect` 一次：冷却自然结束 / 卸筹码 / 摘骰子 / 死亡重登（效果实例被清而附件里的冷却仍在）四条路径都要收尾，单点施加必漏。
- 资源：两线新增 `textures/mob_effect/{whetstone_guard_cd,airbag_guard_cd}.png`（410 / 483 B，取对应筹码的无边框素材）；三语各 +2 行；`tools/chip_effect_icon_map.json` 现 12 条。

**③ 激光「卡一下」= 不是光束渲染（已在真整合包内取证）**

- 结论：`client/BeamFxRenderer` 的光束绘制**不是**成因。真整合包（614 mod、Iris + Complementary + EuphoriaPatches、Voxy、Veil 4.3.2 经 sable jar-in-jar、RTX 5090、2560×1441）内**全帧**统计：有光束 n=366 avg **6.05 ms** / 无光束 n=8774 avg **6.24 ms**（p90 9.57 vs 9.78）；`beamDrawUs` ≤ **66 µs**；\>20 ms 的帧 14/10677 且**全部** `beams=0`（进世界区块 churn）。
- 旁证：电磁炮 chip（`item/chip/RailgunChipItem`）不走 `combat/DamageCardFxScheduler` 的光束路径，它走 `event/RailgunStrikeScheduler`（延迟 1 秒的雷击）。
- 因此本批**产品源码零改动**；若仍有卡顿需要真实场景（位置 / 朝向 / 光影 / 是否多人 / F3 读数）。
- dev 侧两轮加压（Iris + Sodium + Complementary；再叠 voxy + particular）同样复现不出卡顿。

**判据（全绿，静态）**：`:neoforge-1.21.1:classes :forge-1.20.1:classes` 与 `:jar` + `:pushToRootBuild` BUILD SUCCESSFUL；`python scripts/verify/verify_effect_icons.py` 各线 66/66/53/53 PASS；`python tools/gen_chip_effect_icons.py --check` effects=24 misses=0；`python tools/check_lang_sync.py` P0 三语各 **1046 keys** exit 0；jar 内 `META-INF/jarjar/` = 0、`ClientFrameProbe` / `AP_FP_` **0 残留**、新图标在位、`railgun_ready.png` 0；四处投放 sha256 全 MATCH。

**四条新坑**（详见 `docs/handover-1.5.0-pre.5-main.md（已删除 2026-11-05）` §6 坑 29–32）：① 还原被插桩文件不能用 `git show … | 写文件`（原生 shell 管道把多行塌成 1 行）⇒ node 取字节；② 整合包内不能用 kubejs tick 脚本驱动命令序列（该包无 AutoJS；`ServerEvents.tick` 版本会静默不执行、无报错）⇒ 聊天框手打 + `execute as @a at @s run` 前缀；③ PCL2 冷启动约 3 分钟、标题屏「退出游戏」单击不稳、进程核对要用 ``jps -lvm`` 的 `CommandLine` 匹配 `net.minecraft.client.main.Main`、双屏拼接时左屏虚拟 x 为负；④ 判「某特效是不是卡顿源」必须做**全帧**基线对比，只看特效可见窗口会把进世界 churn 算到特效头上。



## 52. 「雷暴将至」修复 + 立即刷怪波（2026-10-23 用户裁决）

**背景**：用户先下达「雷暴降至事件的代码验证，判定其功能是否正常或者有缺陷」（只读审计，结论见 ①），随后裁决「执行修复」，并追加新功能：「玩家附近立即刷新 5-7 只怪，只能是僵尸、骷髅、蜘蛛（僵尸和骷髅必须戴头盔避免白天被烧死），小概率刷新一个女巫。如果玩家半径 32 格内有其他玩家，则该区域内只刷新一波」。

**① 修复前的缺陷（审计结论，本轮已全部修复）**

- P1-① **刷怪域过宽**：`onFinalizeSpawn` 只判 `Mob` + `Enemy`，不看 `getSpawnType()` ⇒ 夜间 64 格内 `/summon`（COMMAND，`SummonCommand` 仅在 randomizeProperties 时派发）、刷怪笼（`BaseSpawner` 用 `EventHooks.finalizeMobSpawnSpawner` 无条件派发同一事件）、僵尸增援（REINFORCEMENT）、转化（CONVERSION）、袭击（EVENT）、结构（STRUCTURE）**全部被 ×2**。
- P1-② **复制体未 `finalizeSpawn`**：丢掉 `setCanPickUpLoot(0.55f)`、幼年、鸡骑士、难度配装等原版初始化。
- P2-① **无视取消**：不查 `isCanceled()` / `isSpawnCancelled()` ⇒ 保护类模组取消后**仍多一只**（javadoc 逐字：cancel 只跳过 `Mob#finalizeSpawn`，实体照样生成；要阻止必须 `setSpawnCancelled`）。
- P2-② **落点不校验**：固定 `+1/+1` 直接 `addFreshEntity`，无碰撞 / 液体 / 虚空判定。
- 已排除（不是缺陷）：重复触发覆盖钩子（`GlobalEventGate` 40+2400+20 tick 独占）、指示器卡住（自然到期**不经** `MobEffectEvent.Remove`）、下界 / 末地误触发（`Level#isNight()` 对固定时间维度恒 false）、数值口径（+4 护甲 = +2 防御力）。

**② 新功能：施放瞬间立即刷一波（两线 `event/EventEffects.java`）**

- 常量：`WAVE_MIN = 5` / `WAVE_MAX = 7` / `WAVE_RING_MIN = 8.0D` / `WAVE_RING_MAX = 16.0D` / `WAVE_CLUSTER_RADIUS = 32.0D` / `WAVE_WITCH_CHANCE = 0.15F` / `WAVE_PLACE_TRIES = 12`。
- `spawnStormWave(ServerLevel, Player)` 在 `stormApproaching` 施放瞬间调用，**位置在取 `AABB` / 加攻防之前** ⇒ 新波怪同批吃到 +2 攻 / +4 护甲，并进到期清零列表。
- 「半径 32 格内只刷一波」= 同 tick 静态 `WAVE_ORIGINS`（`List<WaveOrigin>` = **维度 + 坐标**，`waveTick != level.getGameTime()` 时清空；**维度不同不参与聚类**，防同 tick 跨维度坐标巧合被误判同区）；新原点距任一已刷原点 ≤ 32 格 ⇒ 打 `AP_EVENT_EFFECT: storm_wave_skip:player={}:reason=nearby_wave` 并直接 return；**只有 `placed + witch > 0` 才登记原点**（否则同区第二个玩家还能补刷）。
- 种类：`createWaveMob` 等概率 `ZOMBIE` / `SKELETON` / `SPIDER`；女巫 `EntityType.WITCH` 以 `0.15` 概率**额外**追加一只（**不计入** 5–7）。
- 落点：`placeStormMob` 最多 12 次尝试，随机角度 + 距离 8–16 格；Y 由 `findSpawnY` 在 `player.y ± 4` **纵向扫描**（`isSpawnFloor` = 脚下非空上方空），洞穴 / 下界基地里也能刷在玩家身边，扫不到再退 `Heightmap.Types.MOTION_BLOCKING_NO_LEAVES`；随后 `level.noCollision(mob)` + `mob.checkSpawnObstruction(level)` 双校验；全失败 `mob.discard()`。
- 头盔：`equipStormHelmet` **只对** `Zombie` / `AbstractSkeleton`，且 HEAD 槽为空时才塞 `Items.IRON_HELMET` + **不可破坏标记**（1.21.1 `DataComponents.UNBREAKABLE` + `new Unbreakable(false)`；1.20.1 `getOrCreateTag().putBoolean("Unbreakable", true)`）+ `setDropChance(HEAD, 0.0F)`（不掉落 ⇒ 不给铁装备农场；随机配装已给头盔则不覆盖）。不可破坏是**必需的**：原版日光点燃判定会给头盔扣耐久（0.04/tick × 均值 0.5 ⇒ 铁 165 耐久约 6.9 分钟碎、随即点燃），标了之后 `ItemStack#isDamageableItem()` 为假，既不扣耐久也不点燃（`flag` 仍被置 false）。
- 机器行：`AP_EVENT_EFFECT: storm_wave:player={}:want={}:placed={}:witch={}`。

**③ ×2 钩子收窄（同文件 `onFinalizeSpawn`）**

- 判定顺序：`getSpawnType() != MobSpawnType.NATURAL` 早退 → `isCanceled() || isSpawnCancelled()` 早退 → `Mob` + `Enemy` → `ServerLevel` → `level.isNight()` → `hasStormWatcherNear(level, mob)`（64 格内持 `STORM_APPROACHING` 的玩家）。
- 复制体：`mob.getType().create(level)` → `placeStormCopy` 7 个候选偏移（四正方向 + 对角 + 原地）逐个 `noCollision` / `checkSpawnObstruction` → **直接** `copy.finalizeSpawn(...MobSpawnType.NATURAL, null)` → `level.addFreshEntity(copy)`；全失败 `discard()`；日志 `AP_EVENT_EFFECT: storm_night_spawn_x2:type={}` 格式未变。

**④ 平台差异（改这段代码必读）**

- `Mob#finalizeSpawn` **两线签名不同**：1.21.1 = **4 参** `(ServerLevelAccessor, DifficultyInstance, MobSpawnType, SpawnGroupData)`；1.20.1 = **5 参**，末位多 `@Nullable CompoundTag dataTag`。
- 必须**直接调 `finalizeSpawn`**，**不得**走 `EventHooks.finalizeMobSpawn` / 再手动派发事件 —— 否则复制体又触发本钩子造成连锁翻倍。两者方法体都是纯原版初始化、**不派发事件**。
- forge **reobf 产物**里该方法是 SRG `Mob.m_6518_`（5 参含 `CompoundTag`）⇒ 核字节码**别按 `finalizeSpawn` 名字 grep**（会假阴性）；dev 侧看 `build/devlibs` named jar 才是原名。
- 事件 API 名：1.21.1 = `FinalizeSpawnEvent`（`getSpawnType` / `isCanceled` / `isSpawnCancelled`）；1.20.1 = `MobSpawnEvent.FinalizeSpawn`（同名三件）。

**⑤ 已知限制（如实登记，待裁决）**

- ~~铁头盔会因原版日光点燃判定缓慢掉耐久…约 6.9 分钟碎~~ **已收口（2026-10-23 复核 P3）**：头盔改为不可破坏后 `isDamageableItem()` 恒假 ⇒ 不扣耐久、不点燃；无需换钻石 / 下界合金。
- 波怪在**任意维度 / 任意时刻**都会刷（用户未附加限制）；`+2 攻 / +4 护甲` 仍走原版 `Attributes` 瞬态修饰符，`setDefenseArmorBonus(LivingEntity,…)` 死重载未启用（规格第 34 条 ④ 与实现的分歧仍未裁决）。
- 波怪不 `setPersistenceRequired()`（允许原版远距消失）；被怪物 / 玩家击杀后的掉落照常。

**⑥ 判据（静态全绿）**：`gradlew.bat :neoforge-1.21.1:classes :forge-1.20.1:classes` BUILD SUCCESSFUL；`javap -p` 两线均见 `spawnStormWave` / `createWaveMob` / `placeStormMob` / `findSpawnY` / `isSpawnFloor` / `equipStormHelmet` / `placeStormCopy` + 7 个 `WAVE_*` 常量；字节码命中 `FinalizeSpawnEvent` / `MobSpawnEvent$FinalizeSpawn` 的 `getSpawnType` / `isCanceled` / `isSpawnCancelled` 与 4 参 / 5 参 `finalizeSpawn`（reobf 为 `Mob.m_6518_`）；jar 内 `META-INF/jarjar/` = 0；产物重建（2026-10-23 13:40，neo 2,569,892 B `6c13fbe0…` / forge 2,615,326 B `0c85cd3e…` / devlibs 2,585,937 B `00151870…`）+ 4 处投放 sha256 全 MATCH；独立复核 `dsh_code_review` run `e7302744…`（R1–R5/R7 SUPPORTED、3 条 finding 全修）。**无实机读数**（刷怪数量 / 头盔防烧 / 32 格一波三项需用户下达实机）。

## 53. 村民职业工作方块改职业专用标签（2026-10-23 用户裁决）

**① 报障与裁决**

- 用户截图：JEI 风格两卡片「卡牌交易员」/「筹码商人」右侧的工作方块图标**完全相同**。
- 裁决原文：「卡牌交易员和筹码商人指向的工作方块混乱，应该避免使用公用 tag，而是专用于特定工作方块。」

**② 根因链（实证）**

- 展示方：JEP（Just Enough Professions 4.0.5）`NeoForgeProfessionPlugin.registerRecipes` 对数据包内每个 POI 调 `profession.acquirableJobSite().test(holder)` 决定展示哪些方块。
- 我们两线 `world/ModVillagerProfessions.java` 的 `acquirableJobSite` 都传 `VillagerProfession.ALL_ACQUIRABLE_JOBS`（= `p -> p.is(PoiTypeTags.ACQUIRABLE_JOB_SITE)` 原版**共享**标签）⇒ 两职业列表相同。

**③ 原版语义（`neoforge-21.1.235-sources.jar` 实读；决定改法安全边界）**

- `VillagerGoalPackages.java:37` `ValidateNearbyPoi.create(profession.heldJobSite(), JOB_SITE)`；`:38` `ValidateNearbyPoi.create(profession.acquirableJobSite(), POTENTIAL_JOB_SITE)`；`:43` `AcquirePoi.create(profession.acquirableJobSite(), JOB_SITE, POTENTIAL_JOB_SITE, true, Optional.empty())`；`:48` `AssignProfessionFromJobSite.create()`。
- `Villager.java:186` 的 `POI_MEMORIES[JOB_SITE]` 用 `heldJobSite`；`:188` 的 `POTENTIAL_JOB_SITE` 用 `VillagerProfession.ALL_ACQUIRABLE_JOBS`；转职判定 `AssignProfessionFromJobSite.java:39` `.filter(p -> p.heldJobSite().test(poiHolder))`。
- ⇒ 把职业的 `acquirableJobSite` 收窄成专用标签只影响「转职后只认本站点」与 JEP 展示，**不影响**无业村民靠共享标签发现工作站；**原版共享标签必须保留**（`data/minecraft/tags/point_of_interest_type/acquirable_job_site.json` 里两个方块都别删）。

**④ 代码（P0 两线各 4 处）**

- `world/ModPoiTypes.java`：新增 import `net.minecraft.tags.TagKey`；新增 `public static final TagKey<PoiType> CARD_TRADER_JOB_SITES = TagKey.create(Registries.POINT_OF_INTEREST_TYPE, ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "card_trader_job_site"));` 与 `CHIP_TRADER_JOB_SITES`（`"chip_trader_job_site"`）；类头补 ⚠️ 段「职业专用标签，勿与共享标签混用」。
- `world/ModVillagerProfessions.java`：`acquirableJobSite` 由 `VillagerProfession.ALL_ACQUIRABLE_JOBS` 改为 `holder -> holder.is(ModPoiTypes.CARD_TRADER_JOB_SITES)` / `CHIP_TRADER_JOB_SITES`；`heldJobSite` 不变（`holder.is(ModPoiTypes.CARD_SHOP_KEY | CHIP_SHOP_KEY)`）。
- 新增 4 个标签文件（CRLF）：`data/astral_dice/tags/point_of_interest_type/{card_trader_job_site,chip_trader_job_site}.json`，值分别为 `astral_dice:card_shop` / `astral_dice:chip_shop`。**1.20.1 的 POI 型标签目录同样是单数 `point_of_interest_type`**。
- 顺手修 axe 采掘标签不对称（`chip_shop` 与 `card_shop` 同为 `MapColor.WOOD` / `SoundType.WOOD`）：两线 `data/minecraft/tags/{block|blocks}/mineable/axe.json` 各补 `"astral_dice:chip_shop"`（**1.21.1 目录 `block`、1.20.1 目录 `blocks`**，写错目录静默为空）。

**⑤ 判据（静态全绿，2026-10-23 13:49）**

- 两线 `gradlew.bat :neoforge-1.21.1:classes :forge-1.20.1:classes` BUILD SUCCESSFUL。
- 字节码：`ModVillagerProfessions.class` 的 `acquirableJobSite` lambda 内 `getstatic ModPoiTypes.CARD_TRADER_JOB_SITES` / `CHIP_TRADER_JOB_SITES` 各 1、`VillagerProfession.ALL_ACQUIRABLE_JOBS` **0**；`ModPoiTypes.class` 公开字段含两个 `TagKey<PoiType>`。
- 产物（`build/libs` / `build/devlibs`）：neo **2,570,891 B** `ad65a8d5…` / forge reobf **2,616,420 B** `cb8bc93c…` / forge dev named **2,586,934 B** `589a027b…`；4 处投放（`run/neoforge-1.21.1/mods`、`run/forge-1.20.1/mods`=devlibs、两个 P0 整合包）+ 根 `build/libs` 逐处 sha256 MATCH；`META-INF/jarjar/` = 0。
- **无实机读数**：JEP 面板两卡片是否各显示自己的方块、无业村民认领/转职是否仍正常，需用户下达实机。
- **P1 欠账**：`neoforge-26.1.2` / `fabric-1.20.1` 未移植（同第 52 条口径，随 P1 批次处理）。

## 54. 实机欠账验证批：五类欠账销账 + forge Jade 图标 mixin 静默失效修复（2026-10-23 用户下达）

- **用户指令**：「以上修改完之后，补所有欠账实机验证。」⇒ P0 双线（`neoforge-1.21.1` / `forge-1.20.1`）逐项实机。
- **结果**：10 条用例 **10 跑 10 PASS** —— `scripts/test/cases/DEBT-{EFFECT,STORM,POI,STORMX2,JADE}-{1.21.1,1.20.1}.json`；机器行原文见交接正本 §4.11–§4.15、销账条目 §5-31。
- **五类欠账判据**：① 玩家侧效果保护 = 原版效果被 `/effect clear` 后按余量补回（`present=1:dur=427`）、`astral_dice:marked` 可清（`present=0`）、自定义效果移除被取消（`present=1`）、mob 侧不保护（`present=0`）；② pre.5 冷却指示器 = `AP_IC8_INDREAD` 的 `wPresent=0` / `aPresent=1:aDur=1138`；③ 「雷暴将至」= 波怪 `want=5:placed=5` / `want=6:placed=6`、5–7 只、8–16 格、`helmet>0`、白天 `onfire=0`；④ Jade 生物防御力 = 图标已换（neo 1 半 / forge 8 满 + 1 半）+ `AP_G1_DEF:armor=4:tough=0:cat=HOSTILE:def=1`；⑤ 村民工作方块 = `AP_D1_POI` 两线逐字相同（专用标签各 1 项 / 共享标签 15 项 / 职业谓词对角矩阵）。
- **×2 收窄判据**：午夜 + storm 效果下，刷怪笼（SPAWNER）与 `/summon`（COMMAND）造出 15–19 只怪 ⇒ `storm_night_spawn_x2` **0 行**；forge 同一轮里 4 行 x2 全部是自然刷怪的 `skeleton`×2 / `creeper`×2（`MobSpawnType.NATURAL` 白名单双向成立）。
- **新缺陷（已修）**：forge `mixin/jade/ArmorElementIconMixin` 的 `@Redirect` 处理器写成 `private static`，与 Mixin 0.8.5 的 `checkTargetModifiers(target, true)` 冲突 ⇒ `InvalidInjectionException: 'static' modifier of handler method does not match target`，因 `required: false` **静默失效**（Jade 护甲图标一直是原版）；改为非 static 后重建 forge 产物（15:09）。neo 的 Mixin 0.8.7 放宽该检查，故同代码两线表现不同。
- **测试资产**：两线探针新增 10 条 `debt*` 子命令（`debtpoi` / `debtpeff` / `debtpeffread` / `debtmob` / `debtmobread` / `debtind` / `debtindread` / `debtstorm` / `debtwave` / `debtvill`；forge 另有 `debtdef` 读 `armor/tough/cat/def`）；新建 10 条 `DEBT-*` 用例；**产品源码只改 1 行**（上述 mixin 修饰符）。
- **新踩坑（三条，详见交接正本 §6-35–§6-37）**：① Mixin 0.8.5 处理器 static 性必须与目标一致、`required:false` 会吞异常；② 探针改动 = `mt_env（已删除） kubejs` 同步 + 用例内 `/reload` + `wait ≥12000`，否则跑旧脚本（用例还必须至少有 1 条断言，否则 0 步执行）；③ Rhino 下 `TagKey` 不能进 Java、`Holder` 无 `getTags()`（用 `tags().toList()` / `containsTag`）、实体类型要用 `ent.getEncodeId()`（`ENTITY_TYPE.getKey(...)` 恒返回同一类型）。
- **限制（留痕）**：村民转职在测试台内因 `astral_test_noai.js` 强制 NoAI 而不可观测（`prof=minecraft:none:noai=1`），要测须 `MT_ALLOW_MOB_AI=1`；×2 正面证据目前只有 forge 一次样本（测试世界自然刷怪极少）；Jade tooltip「防御力 X」一行未做（用户未裁决）。


## 55. 村民带 AI 轮 + Jade 护甲图标尺寸口径（2026-10-23 用户裁决/请求）

### 55.1 任务原文
- 用户：「为村民单独起一轮带AI的，另外Jade上护甲图标显示似乎有问题（图标大小溢出），请获取Jade上护甲图标的正确大小，我在本地测修」
  ⇒ ① 村民认领/转职要在**带 AI** 条件下实机验（此前因 NoAI 闸门不可观测）；② **只读取证** Jade 护甲图标的真实尺寸口径，代码由用户本地修。

### 55.2 NoAI 闸门的显式豁免（测试资产，已永久落地）
- 文件：`scripts/test/resources/kubejs/1.21.1/server_scripts/astral_test_noai.js` 与 `.../1.20.1/.../astral_test_noai.js`（各 7,785 → 8,013 字符，CRLF 保留）。
- 新增 `var NOAI_ALLOW_TAG = "astral_allow_ai";`；`noaiKeepAi(e)` 由「按实体 id 豁免村民」的临时版改为 `e.getTags().contains(NOAI_ALLOW_TAG)`；`noaiSweep` 的 `if (noaiKeepAi(m)) continue;` 与 `EntityEvents.spawned` 的 `if (e instanceof MobClass && !noaiKeepAi(e)) e.setNoAi(true);` 是既有接线，未改。
- 语义：**带该标签的实体保留 AI，其余实体照旧每 2 tick 强制 NoAI**（闸门不变）。用例里 `{NoAI:0b,Tags:["astral_allow_ai"],PersistenceRequired:1b}` 即可单独放行。

### 55.3 新用例与判据（双线 PASS）
- `scripts/test/cases/DEBT-POI-AI-1.21.1.json` / `DEBT-POI-AI-1.20.1.json`：24 步 / 4 断言（`AP_VSHOP:ok=1` / V0 `noai=0` / V2 `prof=astral_dice:card_trader` + `noai=0` / crash）。
- 实测（两线逐字相同）：`AP_VSHOP:ok=1`、`AP_V0/V1/V2_VILL:ok=1:n=1:prof=astral_dice:card_trader:lv=1:noai=0` ⇒ **村民带 AI 时 1.2 s 内认领 `astral_dice:card_shop` 并转职 `astral_dice:card_trader`**（AcquirePoi → AssignProfessionFromJobSite 全链成立）。
- 教训：要验证 brain 类行为（认领 POI / 寻路 / 转职）必须先解除 NoAI；但**只能对被测实体豁免**，不能整体关闸门（否则用例互相污染）。

### 55.4 Jade 护甲图标正确尺寸（唯一定义 = 有效 8×8 px / 画布 9×9 px / 横向步距 8 px）
- neo 1.21.1 / Jade 15.10.6 `snownee.jade.impl.ui.ArmorElement#render`：`blitSprite(sprite,(int)(x+xOffset),(int)(y+yOffset),9,9)` ⇒ 每 quad **9×9**；步距 **8**（`xOffset=(iconCount-1)%iconsPerLine*8`，循环 `-=8`）；纵向 `yOffset=lineCount*4-4`，换行 `-=4`；`getSize()=Vec2(8*iconsPerLine+1, 5+4*lineCount)`。
- forge 1.20.1 / Jade 11.13.3 同名方法：`DisplayHelper.renderIcon(gui,x+xOffset,y,8,8,IconUI.ARMOR|HALF_ARMOR|EMPTY_ARMOR)` ⇒ 每 quad **8×8**，源 = 8×8、图集格 = 9×9（`IconUI.ARMOR(34,9,9,9)` / `HALF_ARMOR(25,9,9,9)` / `EMPTY_ARMOR(16,9,9,9)`，无背景层）；步距 8，换行 `y+=10`；`iconsPerLine` 默认 10，阈值 `MC_ENTITY_ARMOR_MAX_FOR_RENDER` 默认 20；`getSize()=Vec2(8*iconsPerLine, 10*lineCount)`。
- **原版同款设计**：`assets/minecraft/textures/gui/sprites/hud/armor_full.png` 也是 9×9，但第 8 列只有中部 3 行不透明 ⇒ 原版按 8 px 步距留白。

### 55.5 我方「图标溢出」根因与修法（代码留给用户本地改）
- 根因：两线 `assets/astral_dice/textures/gui/defense_{full,half,empty}.png` 是 **9×9 且 alpha bbox = 0..8（满画布，无透明 padding）**；而 HUD `CombatPowerHud` 用 `ICON_SIZE=9 / ICON_STEP=8`（:101-:107，绘制 :225-226）、neo mixin `DisplayHelperArmorIconMixin.java:73` 也按 9×9 直绘 ⇒ **相邻图标互相压 1 px 描边**；forge mixin `ArmorElementIconMixin.java:105` 入参 `sx=sy=8` 再裁掉右/下 1 px（左右不对称）。
- 修法（像素级）：图标本体画在 **9×9 画布的左上 8×8**，**第 9 列与第 9 行全透明（alpha 0）** ⇒ forge 裁 8×8 拿到完整图标、neo/HUD 多出的 1 px 是透明 padding，相邻不再叠描边，视觉宽度回到 8 px。
- 对照图：`temp/jade-size/jade-armor-row-compare.png`（1288×700，仅作取证，temp 不入库）。

### 55.6 判据命令（⛔ 历史命令：旧 shell 已废弃，仅供溯源）
```text
（历史命令已删除；现役等价命令见 `scripts/test/win/mt.sh --phase …` 与 `mcp__wincu__windows_computer_use_*`（窗口 / 桌面）+ `ops_bash`（进程）口径）
```

## 56. Java 源代码许可改为 GPL-3.0-only（2026-10-23 用户裁决）

### 56.1 裁决原文

> 「将Java源代码许可协议从MIT改为GPL-3.0，1.3.7及以前版本仍保持MIT协议」

### 56.2 落地文件与口径

- `LICENSE`：换成 **GPL-3.0 全文**（取自 <https://www.gnu.org/licenses/gpl-3.0.txt>，35,149 字符，LF→CRLF 归一后 39,383 字符（追加 StarEngine 指针与删 `LICENSE-MIT` 措辞后为 **39,913 字符 / 755 行**，见 §57）），末尾追加〈Project licensing notes (not part of the GNU GPL text above)〉四节：① SOURCE CODE = **GPL-3.0-only**（仅第 3 版，不是 "any later version"）；② LEGACY RELEASES = 截至并含 **1.3.7** 仍 MIT、不可撤回；③ GAME ASSETS = **CC BY-NC-SA 4.0**，并明写 GPL **不延伸**到这些文件；④ THIRD-PARTY（ier 粒子库 MIT）。
- `LICENSE-MIT`：**同日（2026-10-23）二次裁决要求删除**，本批先新增后移除，最终**不在工作树保留独立 MIT 文件**；≤ 1.3.7 的 MIT 原文改为指向「对应发布 tag 的 `LICENSE`」（`1.3.7` / `fabric-1.3.7-alpha.2` 等），授权范围含 `1.3.7-hotfix` 与 `1.3.7-alpha` / `1.3.7-beta` 预发布。
- `README.md` / `README_ZH.md`：`## License` / `## 许可` 改写为六条 —— 源代码 GPL-3.0-only（附「每个已发布 jar 的源码 = 本仓库对应 tag 的树」）/ 1.3.7 及以前仍 MIT（指向对应发布 tag 的 `LICENSE`，不再有独立 MIT 文件）/ 游戏内资产 CC BY-NC-SA 4.0 / 数据与 `lang/*.json` 随代码 GPL-3.0-only / 商业用途需授权 / 第三方例外。
- 两份 `CHANGELOG(-_ZH).md` 在 1.5.0 段末尾新增〈许可与授权 / Licensing〉段（4 条）。

### 56.3 元数据

四处 `gradle.properties` 的 `mod_license=` 与 `fabric.mod.json` 的 `"license"` 统一改为 `GPL-3.0-only (code) / CC BY-NC-SA 4.0 (assets)`：`neoforge-1.21.1/gradle.properties:35`、`forge-1.20.1/gradle.properties:38`、`neoforge-26.1.2/gradle.properties:48`、`fabric-1.20.1/gradle.properties:23`、`fabric-1.20.1/src/main/resources/fabric.mod.json:11`。`mods.toml` / `neoforge.mods.toml` 用 `license="${mod_license}"` 自动跟随，无需单独改。

### 56.4 第三方归属不是自有许可（勿批量替换）

源码里仍有 **12 处** `MIT License` 字样（各线 × 3 个文件，每文件 1 处），全部是 **Iron Elden Ring 粒子库（shuimo0413）的归属注释**：`LibraryParticle.java`、`LibraryParticleOptions.java`、`LibraryVariants.java` 各线（另 `tools/gen_particle_library.py:6/:59`、`docs/third-party/Iron-Elden-Ring-Particle-library-LICENSE.txt`、`scripts/test/TESTING-SPEC.md:4128`）。**必须保持原样**；将来任何「MIT → GPL」批量替换都要排除这些文件。

### 56.5 未做与风险（如实留痕）

- **未重建 jar**：`build\libs` 与四处投放的 jar 内 `mods.toml` 的 `license` 仍是旧值（MIT）；是否重建 P0 两线 + 重投 4 处待用户裁决。
- 已在交付报告提示：GPL 与 Minecraft 闭源映射 / Mojang EULA 的兼容性存在社区争议；GPL 要求随二进制提供源码，本仓每个 tag 的树即源码（可自证）。
- P1 两线（`neoforge-26.1.2` / `fabric-1.20.1`）元数据已同步改，但按规则不为其重建 / 不验证。

### 56.6 判据命令（⛔ 历史命令：旧 shell 已废弃，仅供溯源）

```text
（历史命令已删除；现役等价命令见 `scripts/test/win/mt.sh --phase …` 与 `mcp__wincu__windows_computer_use_*`（窗口 / 桌面）+ `ops_bash`（进程）口径）
```

## 57. 许可二次裁决：删 `LICENSE-MIT` + 前置库 StarEngine 同步改 GPL-3.0-only（2026-10-23 用户裁决）

### 57.1 裁决原文

「StarEngine库也需要重新声明为GPL-3.0。另外，LICENSE-MIT不保留，直接删除」—— 即：① 第 56 条的 GPL 化要延伸到前置库仓；② 上一批为「≤1.3.7 仍 MIT」而新建的 `LICENSE-MIT` **不保留**。

### 57.2 本仓（`D:\MCProject\astral_dice_multiloader`）

- `LICENSE-MIT` **删除**（`git rm`）。该文件只存在于提交 `7e4e4f17`，需要时从该提交取回。
- `LICENSE` §2 改为：「That grant is irrevocable and cannot be withdrawn; the MIT text for those versions is the LICENSE file at the corresponding release tag (for example the `1.3.7` or `fabric-1.3.7-alpha.2` tags of this repository). This working tree no longer ships a separate MIT file…」。
- `LICENSE` §1 末尾新增一段：前置库 StarEngine（`https://github.com/merlin-kitsune/StarEngine`）是**独立项目**、同为 GPL-3.0-only、**不由本文件重新授权**；仍以 JarJar 内嵌它的平台线按同一许可内嵌。
- 引用清理 9 处：`README.md:133` / `README_ZH.md:133` / `CHANGELOG.md:693` / `CHANGELOG_ZH.md:561` 的「原文逐字保存在 [LICENSE-MIT]」改为「见对应发布 tag 的 `LICENSE`；本工作树不再单独保留 MIT 文本」；`docs/handover-1.5.0-pre.5-main.md（已删除 2026-11-05）` §0-23、§5-35 ②③⑦ 与 `docs/handover-new-session-context.md` 第 19 条同步改写。
- **≤1.3.7 仍 MIT 的授权不变**（不可撤回），只是不再随工作树附带独立 MIT 文本。

### 57.3 前置库仓（`D:\MCProject\starengine`，分支 `main`，独立仓库）

- 改造前 HEAD `6d2a96d`（`release(lib): 版本号 1.1.0-pre.1 -> 1.1.0-pre.2`），工作树干净。
- `LICENSE`（702 行 / 37,148 字符 / 全 CRLF）= GPL-3.0 全文（与 astral 侧同源）+ 分隔线 +〈Project licensing notes〉三节：① SOURCE CODE = GPL-3.0-only；② LEGACY RELEASES = 2026-10-23 之前发布的版本仍 MIT —— `1.0.0`–`1.0.12` 全部 tag 与已分发到消费方 / mavenLocal / 整合包的 `1.1.0-pre.1` / `1.1.0-pre.2` 构建，原文见对应 tag 的 `LICENSE`；③ THIRD-PARTY = 无捆绑第三方源码，`gradlew` / `gradlew.bat` / `gradle/wrapper/**` 仍 Apache-2.0。
- 元数据 5 处：`neoforge-1.21.1/gradle.properties:203`、`forge-1.20.1/gradle.properties:88`、`neoforge-26.1.2/gradle.properties:75`、`fabric-1.20.1/gradle.properties:27` → `mod_license=GPL-3.0-only`；`fabric-1.20.1/src/main/resources/fabric.mod.json:11` → `"license": "GPL-3.0-only"`（两个 `mods.toml` 模板仍 `license="${mod_license}"`）。
- 文档：`README.md:326` / `README_ZH.md:324` §License 改写；两份 CHANGELOG 的 `2.0.0-SNAPSHOT.15` 未发布段各加〈许可 / Licensing〉条目。
- 提交 `c545b75`（10 文件 +732/−28；原 `c545b75` 已 `--amend` 补 §2 的 tag 边界）。**未 push、未重建产物**：mavenLocal 与整合包里的 `starengine-*-1.1.0-pre.2.jar` 内 `mods.toml` 仍写 `MIT License`。

### 57.4 判据命令（⛔ 历史命令：旧 shell 已废弃，仅供溯源）

```text
（历史命令已删除；现役等价命令见 `scripts/test/win/mt.sh --phase …` 与 `mcp__wincu__windows_computer_use_*`（窗口 / 桌面）+ `ops_bash`（进程）口径）
```

### 57.5 未做与风险

- 两仓都**未重建产物**：本仓 pre.5 jar 与前置库 1.1.0-pre.2 jar 的元数据仍是旧串，对外发布前必须重建并成对重投。
- 前置库的「历史版本仍 MIT」边界按**发布时间**（2026-10-23 之前）划，不按版本号；若用户要按版本号划（例如「≤1.1.0-pre.2 仍 MIT，之后全部 GPL」），改 `LICENSE` §2 一句即可。
- `D:\MCProject\starengine_next` 是**坏掉的 worktree**：其 `.git` 文件指向 WSL 路径 `gitdir: /mnt/d/MCProject/starengine/.git/worktrees/starengine_lib_next`，Windows 侧 `git` 解析不了（`fatal: not a git repository: (NULL)`），本批未动它，也未改其 `LICENSE`（2.0.0-SNAPSHOT 开发线文件同样还是 MIT 文本）。

## 58. Jade 护甲图标换 8×8 留白版（2026-10-23 用户裁决）

### 58.1 裁决原文
「防御力图标已更新（jade专用），位于images目录下Def_0_jade、Def_1_jade、Def_2_jade。直接替换原资产，替换后应该显示正常了。」

### 58.2 素材与映射
`images/Def_{0,1,2}_jade.png`（9×9 画布、alpha bbox `(0,0,8,8)` ⇒ 第 9 列 / 第 9 行全透明）→ `defense_empty`（0）/ `defense_half`（1）/ `defense_full`（2）；三文件均 50 个不透明像素（旧版 66，且 col8 = 6 行 / row8 = 3 列有像素）。`images/` 目录被 `.gitignore:63` 忽略 ⇒ 素材本身不入库，只入库替换后的 `src/main/resources` 贴图。

### 58.3 落地与判据
两线 `src/main/resources/assets/astral_dice/textures/gui/defense_{empty,half,full}.png` 直接覆盖；sha256 前 16 位 = `64DAB94879B17962…`（140 B）/ `A9BDA341395E366B…`（167 B）/ `8C1F6CCCABE0E174…`（173 B），两线一致；jar 内同哈希；`META-INF/jarjar/` = 0；2026-10-23 17:00 两线同时重建 pre.5 并重投 4 处（这批 jar 首次带 `license="GPL-3.0-only (code) / CC BY-NC-SA 4.0 (assets)"`）。

### 58.4 为什么不新增 `*_jade` 分叉文件
三张贴图被 HUD（`client/CombatPowerHud.java`：`ICON_SIZE=9` / `ICON_STEP=8`，9×9 quad @ 8 px 步距）与两线 Jade（neo `DisplayHelperArmorIconMixin` 重定向 `blitSprite(rl,x,y,9,9)`；forge `ArmorElementIconMixin` 从 `(0,0)` 取 `sx=sy=8`、图集 9×9）共用；留白版对三条路径都正确（HUD / neo 多画 1 px 透明、forge 正好取本体）⇒ 一条资产修三处，无需分叉。

### 58.5 未做
无实机读数（用户本地自测，本批未开客户端）；Jade「防御力 X」tooltip 一行仍待裁决（第 57 条同批遗留）；P1 两线（`neoforge-26.1.2` / `fabric-1.20.1`）的 `defense_{empty,half,full}.png` 仍是旧 9×9 满画布版（`948dee4c…` / `14855590…` / `d1d851bc…`，126 / 159 / 153 B），随 P1 批次替换，本批不动。

### 58.6 复核
`dsh_code_review` run `7a9f5b2e-a51c-45bf-8dbe-5890231638e7`：R1–R7 全部 SUPPORTED（映射/50 不透明像素与 bbox/三条绘制路径/文档数字对实物/索引 3891 与 verify-split 四项/jar 内贴图与 license 与 jarjar=0/四处投放），仅两条 P3 措辞已修 —— ① 本节 58.3 原写「sha256 前 8 字节」但只给 8 位十六进制（= 4 字节）⇒ 改为 16 位；② 交接 §4.19 原写「与原版护甲条同宽」多算 1 px（原版本体 9 px 跨 8 px 步距会重叠 1 px，整行 81 px vs 我方 80 px）⇒ 改为「基本同宽（少 1 px）」。复核另发现 26.1.2 / fabric 仍是旧贴图，已登记于 58.5。

## 59. 全量重建 + 推送 + 整合包更新（2026-10-23 用户裁决）

### 59.1 裁决原文

> 重新构建所有产物，提交并推送，同时更新整合包。

此前 12 个提交一直积压未推（用户 2026-10-22 的「默认不 push」口径），本轮**用户明确放行**；打 tag 仍未获指示。

### 59.2 前置库仓 `D:\MCProject\starengine`（分支 `main`，HEAD `c545b75`）

命令：`gradlew.bat build publishToMavenLocal`（`JAVA_HOME=C:\Program Files\Zulu\zulu-21`）⇒ **BUILD SUCCESSFUL in 13s / 35 actionable tasks**。四份 jar（各自 `build\libs`，由各平台 `pushToRootBuild` 汇总）：

| 产物 | 字节 | sha256 前 16 | 元数据 |
|---|---|---|---|
| `starengine-neoforge-1.21.1-1.1.0-pre.2.jar` | 98,737 | `76C7B9108D5278BE` | `license="GPL-3.0-only"` |
| `starengine-forge-1.20.1-1.1.0-pre.2.jar` | 103,609 | `15DC9B8A27A0608D` | `license="GPL-3.0-only"` |
| `starengine-neoforge-26.1.2-1.1.0-pre.2.jar` | 98,976 | `43F1EC6C01CE1CBE` | `license="GPL-3.0-only"` |
| `starengine-fabric-1.20.1-1.1.0-pre.2.jar` | 112,639 | `46EA2494C5F83B7E` | `"license": "GPL-3.0-only"`（`fabric.mod.json`） |

四者 `META-INF/jarjar/` 计数均为 **0**（`python zipfile` 实读）。`publishToMavenLocal` 已跑，消费方解析到的是新元数据。

### 59.3 本仓 P0 两线

命令：`gradlew.bat :neoforge-1.21.1:jar :forge-1.20.1:jar` + 6 个推送任务（`pushToDevRun` / `pushToGame` / `pushToRootBuild` × 两线）⇒ **BUILD SUCCESSFUL in 5s / 17 tasks**。

**产物与 2026-10-23 17:00 的构建逐字节一致**（`jar` 任务 `UP-TO-DATE`；forge `reobfJar` 重跑但输出相同）⇒ 构建可复现，本轮**源码零改动**：

- neo `astral_dice-1.5.0-pre.5+neoforge_1.21.1.jar` — 2,570,968 B — `8796e6cf4db317b4f35fc295eb0a968ff58cdeb9b941678cb576d0ff5c57078b`
- forge `astral_dice-1.5.0-pre.5+forge_1.20.1.jar` — 2,616,502 B — `1519f22142bfd911e39ad7e1934d2051d08b85ba7753961e7663b15f15b61284`
- forge dev named `build/devlibs/astral_dice-1.5.0-pre.5+forge_1.20.1.jar` — 2,587,015 B — `5eac2ac6e637ca88c79c678759611e429a55385067d38b3798fb4c17c82e46bf`

### 59.4 投放与整合包

| 位置 | 内容 | 字节 / sha256 前 16 |
|---|---|---|
| `run/neoforge-1.21.1/mods` | astral reobf | 2,570,968 / `8796E6CF4DB317B4` |
| `run/forge-1.20.1/mods` | astral **named devlibs** | 2,587,015 / `5EAC2AC6E637CA88` |
| `D:\.minecraft\versions\狐の航空学 Voxy Edition\mods` | astral reobf + **库 jar（新 pre.2）** | 2,570,968 / `8796E6CF4DB317B4`；库 98,737 / `76C7B910…` |
| `D:\.minecraft\versions\1.20.1-Forge 模组测试\mods` | astral reobf + **库 jar（新 pre.2）** | 2,616,502 / `1519F22142BFD911`；库 103,609 / `15DC9B8A…` |

两个整合包的旧库 jar（98,733 / 103,604 B，`license` 仍是 MIT）被**同名覆盖**，每目录仍只有一份；根 `build/libs` 也换成新 pre.2 一对。

### 59.5 P1 两线不重建（有意）

`neoforge-26.1.2` / `fabric-1.20.1` 虽已 bump 到 `1.5.0-pre.5`，但**源码仍是 1.3.7 时代、未移植 1.5.0 内容**；重建只会产出「版本号 pre.5、内容陈旧」的 jar，且明令「1.5.0 正式版前不验证、不移植」⇒ 等用户下达。守门 `verify_probe_class_refs` 的 26.1.2 红点因此仍在（交接正本 §5-1）。

### 59.6 push（用户本轮放行）

- 本仓：`git push origin multi-main`（12 个提交）；
- 前置库：`git -C D:\MCProject\starengine push origin main`（1 个提交 `c545b75`）；
- 网络走仓库级 `http.proxy` / `https.proxy` = `http://127.0.0.1:7897`（Git 代理规范）；
- **均不打 tag**（`1.5.0-pre.3` / `pre.4` / `pre.5` 仍无）；后续 push / 打 tag 仍需用户逐次放行。

### 59.7 判据（⛔ 历史命令：旧 shell 已废弃，仅供溯源）

```text
（历史命令已删除；现役等价命令见 `scripts/test/win/mt.sh --phase …` 与 `mcp__wincu__windows_computer_use_*`（窗口 / 桌面）+ `ops_bash`（进程）口径）
```

## 60. Modrinth 发布链路永久移除 + StarEngine 四产物上 CurseForge（2026-10-23 用户裁决）

### 60.1 裁决原文

> 「永久移除所有Modrinth推送链路（MR管理员死活不给过审，脑子有泡）。将StarEngine新产物推送到CurseForge」（m07502）。

⇒ 两件事：① Modrinth **发布 / 上传**链路永久删除（**只删发布**，不删依赖源）；② StarEngine `1.1.0-pre.2` 四平台产物上传 CurseForge 库项目。

### 60.2 Modrinth 链路：删了什么、留了什么

- **删除**：`tools/modrinth_upload.py`、`tools/modrinth.json`、`.gitignore` 的 Modrinth 凭据说明注释（3 行 → 1 行；**`.modrinth/` 忽略项保留**，本地 token 仍需忽略）；`tools/update_store_page.py` 整份重写为**只更新 CurseForge 计划**（`--modrinth-*` 参数与 PATCH 分支全删）。
- **未动 CI**：`.github/workflows/build.yml` 本就没有商店上传步骤（只有 tag + 两个 GitHub Release 步骤），`modrinth` / `curseforge` 关键字命中各 0。
- **保留（不是发布链路）**：`maven.modrinth:` **依赖源**（各线 `build.gradle` 共 43 处）、``scripts/test/win/mt.sh --phase env`` 的测试模组下载、`tools/check_mod_sources.py` 与 `scripts/verify/verify_probe_class_refs.py` 的 Maven 源校验、`ref/**` 参考源。
- **历史 id 只作考古**：主项目 `5xDtrJ8X`、库项目 `2dIXA5wO`；配套「版本标题统一 = `<namePrefix> <基础版本>`」等口径随之作废。
- **文档改口径**：`AGENTS.md` 索引 L2198 行主题、`AGENTS-full.md` 的〈Modrinth 上传〉节改写为「永久移除 + 只留历史」、`scripts/test/TESTING-SPEC.md` 附录 A 续 40 加 ⛔ 横幅、`README.md` / `README_ZH.md` 的 Download 段把 Modrinth 条目换成 CurseForge（含 `astral-dice` 1662159 / `starengine` 1755415 两个 project id）、`docs/store/starengine-page-en.md:42` 改「CurseForge carries the platform jars」。
- `docs/AGENT-HANDOFF.md（已删除 2026-11-05）` 是 multi-main @9825cf1e 的**历史快照**，按规则不改（其中的 Modrinth 叙述只作背景）。

### 60.3 StarEngine 四产物上传 CurseForge（项目 1755415）

| jar | 大小 | sha256 | fileId |
|---|---|---|---|
| `starengine-neoforge-1.21.1-1.1.0-pre.2.jar` | 98,737 B | `76C7B9108D5278BE…` | **9296227** |
| `starengine-forge-1.20.1-1.1.0-pre.2.jar` | 103,609 B | `15DC9B8A27A0608D…` | **9296225** |
| `starengine-neoforge-26.1.2-1.1.0-pre.2.jar` | 98,976 B | `43F1EC6C01CE1CBE…` | **9296221** |
| `starengine-fabric-1.20.1-1.1.0-pre.2.jar` | 112,639 B | `46EA2494C5F83B7E…` | **9296224** |

- 全部 `HTTP 200`，`releaseType=beta`（`infer_release_type('1.1.0-pre.2')` ⇒ beta），gameVersions 由脚本离线表解析：neo 1.21.1 `[9638,9639,11779,10150]`、forge 1.20.1 `[9638,9639,9990,7498]`、neo 26.1.2 `[9638,9639,16082,10150]`、fabric 1.20.1 `[9638,9639,9990,7499]`（9638=Client / 9639=Server）。
- ⚠️ **同名旧件需清理**：forge / neo 两条线上一次（2026-10-20 17:44，MIT 元数据）已发过同名 jar —— `9269334`（forge）/ `9269333`（neo）；CurseForge 允许同名并存，旧件只能在作者后台删（该 token 无删除端点）。
- ⚠️ **cfwidget 缓存**：上传后立刻查 `api.cfwidget.com/minecraft/mc-mods/starengine` 仍只列旧两件 ⇒ 判据用 Upload API 返回的 `fileId`，cfwidget 稍后复查。
- astral 本体项目 `1662159` 的最新 CF 文件仍是 2026-10-05（1.3.7-hotfix）；`1.5.0-pre.5` **未上传**（用户本轮只要 StarEngine）。

### 60.4 `tools/curseforge_upload.py` 增加 curl 传输回退（本轮真缺陷修复）

- **现象**：脚本原用 python urllib，`POST /api/projects/1755415/upload-file` 与 `GET /api/game/versions` 一律 `HTTP 403` + Cloudflare「Just a moment...」；`Invoke-WebRequest` 同样 403；**`curl.exe` 直连 200**，走代理 403 ⇒ 是 **TLS/HTTP 指纹**级封锁（不是 token、不是网络）。
- **实现**：新增 `CURL_BIN` / `CURL_PROXY` / `CF_CHALLENGE_MARKERS` / `_is_cf_challenge()` / `_curl_run()` / `_curl_attempts()` / `_curl_with_fallback()` / `_hdr_args()` / `_curl_multipart()` / `_curl_json()`；四处 API 入口（`api_get_url` / `api_put_json` / `api_upload` / `api_post_metadata`）在命中挑战页时打印 `[curl] Cloudflare 拦截 urllib（HTTP 403）⇒ 改用 curl 重试…` 并改走 curl（**直连优先、代理兜底**，`make_ctx` 把 proxy 注入 `CURL_PROXY`）。
- ⚠️ **metadata 必须走文件**：`-F "metadata=<file"`；内联 `-F "metadata={json}"` 会被服务端判 400 `errorCode 1002 / Invalid JSON`。
- 判据（本轮实测）：`python -c "import sys;sys.path.insert(0,'tools');import curseforge_upload as m;m.api_get(m.make_opener(None),'/game/version-types','<token>')"` ⇒ 打印两行 `[curl] …` 后返回 **31 个类型 / 7623 个版本**；`_curl_multipart` 对不存在的 project id 返回 `status=400 body={"errorCode":1003,…"Missing field `file`."}`（证明 curl 写通道真的执行、非挑战页响应原样回传）。

### 60.5 判据命令（⛔ 历史命令：旧 shell 已废弃，仅供溯源）

```text
（历史命令已删除；现役等价命令见 `scripts/test/win/mt.sh --phase …` 与 `mcp__wincu__windows_computer_use_*`（窗口 / 桌面）+ `ops_bash`（进程）口径）
```

### 60.6 未做 / 风险

- **未重建任何 jar**：本轮只删工具与改文档，产物与 17:00/17:10 的 pre.5 一致（mod jar 不含 `tools/**`，故无需重建）。
- **未推送**：按默认口径不 push（需用户放行）。
- **StarEngine 仓**：只改了发布说明与 README 的 Modrinth 字样（见该仓提交），无上传脚本（该仓 CI 从来不传商店）。

### 60.7 复核（2026-10-23，`dsh_code_review` run `65fa9e63-a130-4b13-8517-aec9a1a65e1e`）

- 判定：无 P0/P1；R1 / R2 / R3 / R5 / R6 / R8 SUPPORTED、R4 / R7 部分成立。
- 四条 finding 全部已修：①【P2】「`.gitignore` 删 `.modrinth/` 块」与实物矛盾（只换了注释、忽略项必须保留）⇒ 文档改为「保留 `.modrinth/`」、判据改判 `curseforge_upload.py` 的 `MODRINTH_TOKEN`；②【P2】`maven.modrinth:` 处数 **79 → 43**（7+12+4+20）；③【P2】`_curl_json` 走 curl 时丢 `Content-Type`（`--data-binary` 默认 urlencoded）⇒ `_hdr_args(headers, drop_content_type=True)`、`_curl_json` 传 `False` 并补 `-H "Content-Type: application/json"`（抓包复测 `PUT ct=application/json`、`GET ct=null`、multipart 不变）；④【P3】handover 的索引末行 `L4002 → L4023`。
- **有意不改**：curl multipart 的 `metadata` 分片不带 `Content-Type: application/json`（urllib 路径带），CF 实测 200 接受，属未文档化依赖 —— 已跑通的写通道不动。
- **无法判定**：四个新 fileId 本身（cfwidget 缓存未刷、CF v1 端点无 key 一律 403）；`python -m py_compile` 在本机被 `tools/__pycache__` 的 ACL 拒写挡下（未改动文件同样失败），改用 `py_compile.compile(cfile=…)` 判语法。
- **后续裁决（2026-10-23，用户）**：① 撤掉 `tools/curseforge-description.md` 中英两行的 Modrinth 项目链接（CF 商店描述只留 GitHub 源码 / 发布页）；② **本体 pre 版本不发 CurseForge** —— `1.5.0-pre.5` 不上传，astral 项目 `1662159` 维持 2026-10-05 的 1.3.7-hotfix 为最新文件（StarEngine 库项目 `1755415` 那四件是唯一例外，已发）。判据：`Select-String -Path tools/curseforge-description.md -Pattern 'modrinth'` 期望无输出。

### 61. 收尾发布批（2026-10-25）：rc.1 + 前置库 1.1.0 推送、CurseForge 6 文件、玩家更新日志、CF 关系补登

#### 61.1 提交与推送（两仓均已同步远端）

- **本体** `D:\MCProject\astral_dice_multiloader`：玩家日志提交 `6ee75a34`「docs(release)：1.5.0-rc.1 玩家更新日志（中英，2 文件 +460）」；此前累计的 28 个未推送提交一并推送 —— `git push origin multi-main` 后远端 `origin/multi-main` = `6ee75a34b…`，`git rev-list --count origin/multi-main..HEAD` = **0**。
- **前置库** `D:\MCProject\starengine`：`16b48c4`「release(lib)：1.1.0（1.1.0-pre.2 定版；四平台版本号/README/CHANGELOG 同步）」⇒ `git push origin main` 得 `413cc39..16b48c4  main -> main`，`rev-list --count origin/main..HEAD` = **0**。
- 版本号实测（`lib_version` / `mod_version` 全为 1.1.0）：`neoforge-1.21.1\gradle.properties:196`（`1.1.0`）/ `:198`（`1.1.0+neoforge_1.21.1`）、`forge-1.20.1\gradle.properties:82` / `:83`（`1.1.0+forge_1.20.1`）、`neoforge-26.1.2\gradle.properties:68` / `:70`（`1.1.0+neoforge_26.1.2`）、`fabric-1.20.1\gradle.properties:52` / `:53`（`1.1.0+fabric_1.20.1`）。
- **未打 tag**、**未建 GitHub Release**（用户未下达）。

#### 61.2 玩家更新日志（1.3.7 → 1.5.0 全量，中英双份）

- `release/1.5.0-rc.1/PLAYER_CHANGELOG_ZH.md` **218 行 / 24,201 B**、`release/1.5.0-rc.1/PLAYER_CHANGELOG.md` **242 行 / 23,492 B**，均 **CRLF、裸 LF 0**。
- H2 顺序：安装与前置（必读）/ 新增内容（商店与村民 · 事件体系 · 立牌与效果牌 · 界面与表现）/ 战斗系统重做 / 平衡与数值调整 / BUG 修复 / 1.3.7-hotfix 的修复 / 文案与手册 / 许可变更。
- 素材来源：`CHANGELOG_ZH.md` 的 `## 1.5.0`（L7–L773）+ `## 1.3.7-hotfix`（L774–L832）+ `release/1.3.7/PLAYER_CHANGELOG_ZH.md` 的既有房格（玩家视角改写，不复述工程条目）。

#### 61.3 CF 关系补登（真缺口，必须与本版同批）

- `tools/curseforge.json` 的 P0 两线 `neoforge_1.21.1` / `forge_1.20.1` 在 curios（forge 另含 mixinbooster）之后追加 `{"slug":"starengine","projectID":1755415,"type":"requiredDependency"}`，并在 `_relationsNote` 追加「2026-10-25 起 P0 两线 StarEngine 独立前置、P1 两线仍内嵌」；`json.load` 自检通过，文件 5,233 → **5,736 B**（LF）。
- 理由：库自 1.1.0 起从 P0 两线 jar 内移除（`META-INF/jarjar/` 计数 0）⇒ 不登记关系时 CF 玩家下载后直接 `Missing or unsupported mandatory dependencies`。
- `neoforge_26.1.2` / `fabric_1.20.1`（P1）**未加**（它们仍内嵌库 jar）。

#### 61.4 CurseForge 上传（6 文件全部 HTTP 200）

| 项目 | jar | 大小 | fileID | 渠道 |
|---|---|---|---|---|
| astral-dice `1662159` | `astral_dice-1.5.0-rc.1+neoforge_1.21.1.jar` | 2,588,804 B | `9320026` | **beta** |
| astral-dice `1662159` | `astral_dice-1.5.0-rc.1+forge_1.20.1.jar` | 2,633,788 B | `9320028` | **beta** |
| starengine `1755415` | `starengine-neoforge-1.21.1-1.1.0.jar` | 98,734 B | `9320029` | **release** |
| starengine `1755415` | `starengine-forge-1.20.1-1.1.0.jar` | 103,605 B | `9320030` | **release** |
| starengine `1755415` | `starengine-neoforge-26.1.2-1.1.0.jar` | 98,970 B | `9320031` | **release** |
| starengine `1755415` | `starengine-fabric-1.20.1-1.1.0.jar` | 112,634 B | `9320032` | **release** |

- relations 随同一次 POST：neo = curios(309927) + starengine(1755415)；forge = curios + mixinbooster(980731) + starengine；库四文件用 `--no-relations`。
- gameVersions：neo 1.21.1 `[9638,9639,11779,10150]`；forge 1.20.1 `[9638,9639,9990,7498]`；neo 26.1.2 `[9638,9639,16082,10150]`；fabric 1.20.1 `[9638,9639,9990,7499]`。
- changelog 入参：本体两文件用 `release/1.5.0-rc.1/PLAYER_CHANGELOG.md`（英文 23,134 字符）；库四文件用 `temp/cf-changelog-starengine-1.1.0.md`（1,335 字符，temp 不入库）。
- 每次上传都打印「Cloudflare 拦截 urllib（HTTP 403）⇒ 改用 curl」，即 `_curl_json` 回退通道仍是 CF 的唯一可行链路。

#### 61.5 库「1.1.0 是否已改号并重编译」复核（2026-10-25 18:37）

- 重编译：`D:\MCProject\starengine` 跑 `gradlew.bat build --console=plain`（JAVA_HOME=Zulu 21）⇒ **BUILD SUCCESSFUL in 6s**，`25 actionable tasks: 4 executed, 21 up-to-date`；各线 `jar` / `forge:reobfJar` / `fabric:remapJar` **全 UP-TO-DATE** ⇒ 与 15:30 那批产物逐字节相同（本次只由 `pushToRootBuild` 重新拷到 `D:\MCProject\starengine\build\libs`）。
- 产物（`build\libs`，mtime 2026-10-25 18:37:30）：`starengine-neoforge-1.21.1-1.1.0.jar` 98,734 B sha256 `62C92595B012929D2FBA6098CC2D71E6AB2A9A14DDAAC52869E2BBEC6B476AC8`；`starengine-forge-1.20.1-1.1.0.jar` 103,605 B `73DA2E599E60DAB047E3640EB396F1DB6F6EEDD5A0DD95494AFDE471F43AF304`；`starengine-neoforge-26.1.2-1.1.0.jar` 98,970 B `625057E19C114F7F1F452BA176A588D8E58A303B9D48002B6438C031B7DFF8C8`；`starengine-fabric-1.20.1-1.1.0.jar` 112,634 B `4F5CB0ECA44C48840355ECACA4A752F0DE1C3D0D89C8363B46C3A0283F3E6955`。
- jar 内版本字符串实测：`META-INF/neoforge.mods.toml` `version="1.1.0+neoforge_1.21.1"` / `1.1.0+neoforge_26.1.2`、`META-INF/mods.toml` `version="1.1.0+forge_1.20.1"`、`fabric.mod.json` `"version": "1.1.0"`。
- mavenLocal 同步存在：`%USERPROFILE%\.m2\repository\com\merlinkitsune\starengine\starengine-<line>\1.1.0\*.jar` 四件（15:30–15:31，尺寸与 build/libs 相同），消费方按 `starengine_version=1.1.0` 可解析。
- 与 CF 上那 4 个库文件的对应关系：文件名与字节数完全一致（98,734 / 103,605 / 98,970 / 112,634），且 jar 任务 UP-TO-DATE ⇒ 内容未变，无需重传。

#### 61.6 坑（新增）

- `tools/curseforge_upload.py` 的 `--project-id` **只改目标项目、不改关系来源**：`find_line()` 只按 loader+MC 匹配 `curseforge.json` 的线 ⇒ 上传库 jar 会命中 astral 的线并把 curios/mixinbooster 挂到库文件上，**库/前置类产物一律带 `--no-relations`**。
- `run_code` 的 120s 程序级 deadline 会掐断 `git push`（本轮首次 push 被中断，实际已推完，重跑得 `Everything up-to-date` 才发现）⇒ 推送/批量上传必须同时给 `run_code` 的 `timeoutMs`（≥540000）。
- CF 判成功只看 Upload API 返回的 fileID；cfwidget 与公开列表会滞后，勿据此判失败。

## 🎌 立牌 / 物品英日命名规则（2026-10-26 用户裁决）

### 起因
立牌 id 全部取自 Astral Party 的角色名（`bonnie` / `jill` / `dorothy` …），但英文名一度被写成**中文职称的机翻**（Secret Detective Sign / Cult Leader Sign / Bartender Sign / Sister Sign），日文名也混入中文职称（超天酱 / 地雷女 / 怪力乱神 / シスター / バーテンダー），与官方译名脱节。⇒ 固化本规则，并配权威表 + 门禁脚本，杜绝下次再「乱套」。

### 规则（改任何立牌 / 角色相关英日文案前必须遵守）
1. **先查 wiki，不许机翻**：EN / JA 名字一律取官方 wiki 的角色名，不得把中文职称（秘密侦探 / 大当家 / 教主 / 调酒师 / 修女 …）翻成英文或日文。
2. **EN = `<wiki 英文页名> Sign`**：miraheze 页面标题即英文名（`Jill` ⇒ `Jill Sign`、`Nancy Lu` ⇒ `Nancy Lu Sign`）。
3. **JA = `<wiki nameJapanese>のスタンド`**：模板 `{{CharPlayable|nameJapanese = ジル}}` 给日文名（⇒ `ジルのスタンド`）。
4. **wiki 无条目 ⇒ 用 id 的人名，禁止机翻职称**；本模组自制形象（`deepseek` = 大肥鱼）保留既有专名 `Big Fat Fish Sign` / `大食い魚のスタンド`，不套角色规则。
5. **zh 侧不动**：中文保持游戏内职称式（秘密侦探立牌 / 教主立牌 / 调酒师立牌 …），本规则只约束 EN / JA。
6. **改名要改全部引用**：同一角色名会被 `item.*` / `tooltip.*` / `msg.*` / `astral_dice.guide.entry.*` 复述，只改 item key 会留半截；散文里的指代（`the Astrologer gains`、`怪力乱神が…`）同样要换成人名。
7. **既有专名不动**：`Ninja Star`（筹码）、`Ninja Combo` / `Healing Slime` / `Legendary Merchant`（技能名）、泛指 `Boss`（敌人）不属于立牌命名，不要顺手改。

### 权威来源与拉取方法
- **EN + JA 一次拿全**：`https://astralparty.miraheze.org/w/api.php?action=parse&page=<英文页名>&prop=wikitext&format=json&formatversion=2` ⇒ `parse.title` = EN 名、wikitext 里的 `nameJapanese` = JA 名（`nameChinese` 可交叉校核）。
- **角色页清单**：`action=query&prop=links&titles=Characters`。
- **中文校核**：`https://wiki.biligame.com/starengine/`（星引擎 Party 中文 wiki）——⚠️ 非首页请求会返回反爬 HTML，只有 `api.php?action=query&list=search` 偶尔可用，**不能**当自动化数据源。
- **脚本（首选，免手抄）**：
  ```
  python tools/sign_names_from_wiki.py                 # 校验权威表与 wiki 是否一致（漂移 ⇒ exit 1）
  python tools/sign_names_from_wiki.py --write         # 有漂移则写回权威表
  python tools/sign_names_from_wiki.py --proxy http://127.0.0.1:7897   # 需要代理时
  ```
- **权威表**：`tools/sign_display_names.json`（32 条，字段 `id` / `zh` / `en` / `ja` / `wiki_page` / `note`）——**这是本仓立牌命名的唯一事实源**，改名字先改表再改 lang。

### 门禁
```
python tools/verify_sign_display_names.py      # 期望 GATE: PASS
```
三项判据：① P0 两线（`neoforge-1.21.1` / `forge-1.20.1`）的 `item.astral_dice.<id>_sign` 必须与权威表**逐字一致**（zh 只读，`--strict-zh` 才判失败）；② EN 任意文案不得再出现 `<旧职称>(?:'s)? ?[Ss]ign`（20 个旧职称，含 Secret Detective / Boss / Cult Leader / Bartender / Sister …）；③ JA 不得含 `超天酱` / `地雷女` / `怪力乱神`。表与 lang 的立牌 id 集合也必须一致。

### 对照表（2026-10-26 实测：连 wiki 30/30 一致，2 条 wiki 无条目）

| id | zh（游戏内显示，保持职称式） | EN | JA | wiki 页面 / 备注 
|---|---|---|---|---
| `blank` | 空白立牌 | Blank Sign | 空白のスタンド | （非角色，通用基材） 
| `bonnie` | 秘密侦探立牌 | Bonnie Sign | ボニーのスタンド | Bonnie 
| `fanny` | 大侦探立牌 | Fanny Sign | ファニィのスタンド | Fanny 
| `fen` | 大当家立牌 | Fen Sign | ヒメのスタンド | Fen 
| `haiqing` | 占星师立牌 | HaiQing Sign | カイセイのスタンド | HaiQing 
| `jasmine` | 扫地机立牌 | Jasmine Sign | ジャスミンのスタンド | Jasmine 
| `komachi` | 忍者立牌 | Komachi Sign | コマチのスタンド | Komachi 
| `lulu` | 史莱姆立牌 | Lulu Sign | ルルのスタンド | Lulu 
| `mimi` | 看板娘立牌 | Mimi Sign | ミミのスタンド | Mimi 
| `misaki` | 护法立牌 | Misaki Sign | ミサキのスタンド | Misaki 
| `nancy_lu` | 骇客立牌 | Nancy Lu Sign | ナンシー・ローのスタンド | Nancy Lu 
| `moses` | 枪匠立牌 | Moses Sign | モーゼスのスタンド | Moses（wiki nameJapanese 为空 ⇒ 手填，日服 モーゼス） 
| `padman` | 上班族立牌 | Padman Sign | パッドマンのスタンド | Padman 
| `papara` | 吸血鬼立牌 | Papara Sign | パパラのスタンド | Papara 
| `parunan` | 经商立牌 | Parunan Sign | パルナンのスタンド | Parunan 
| `rin` | 调查员立牌 | Rin Sign | リンのスタンド | Rin 
| `pandaman` | 肉弹战车立牌 | Pandaman Sign | パンダマンのスタンド | Pandaman 
| `ren` | 游戏大师立牌 | Ren Sign | レンのスタンド | Ren 
| `zhao` | 风水师立牌 | Zhao Sign | ユメのスタンド | Zhao 
| `teru` | 教主立牌 | Teru Sign | テルのスタンド | Teru 
| `nardis` | 绿洲女王立牌 | Nardis Sign | ナーディスのスタンド | Nardis 
| `mamushi` | 蛟龙立牌 | Mamushi Sign | 真夢梓のスタンド | Mamushi 
| `sherry` | 怪力侦探立牌 | Sherry Sign | 橘シェリーのスタンド | Sherry 
| `kangel` | 超天酱立牌 | KAngel Sign | 超てんちゃんのスタンド | KAngel 
| `ame` | 地雷女立牌 | Ame Sign | あめちゃんのスタンド | Ame 
| `lingling` | 怪力乱神立牌 | LingLing Sign | リンリンのスタンド | LingLing 
| `hanna` | 人偶师立牌 | Hanna Sign | 遠野ハンナのスタンド | Hanna 
| `megas` | 机械师立牌 | Megas Sign | メガスのスタンド | Megas 
| `deepseek` | 大肥鱼立牌 | Big Fat Fish Sign | 大食い魚のスタンド | （本模组自制形象，wiki 无条目 ⇒ 保留既有专名，不按 id 套译） 
| `alana` | 修女立牌 | Alana Sign | アランナのスタンド | Alana 
| `dorothy` | 多萝西立牌 | Dorothy Sign | ドロシーのスタンド | Dorothy 
| `jill` | 调酒师立牌 | Jill Sign | ジルのスタンド | Jill |

### 沿革
- 2026-10-26：本规则成文；EN 每线改 58 处、JA 每线改 23 处（含 2 处「怪力乱神」散句），zh 零改动；新增 `tools/sign_display_names.json` / `tools/sign_names_from_wiki.py` / `tools/verify_sign_display_names.py`。
- 历史遗留：`CHANGELOG.md` 里 57 行含旧职称名属**历史记录**，按「只追加不改旧条」保留，另加新条目说明改名。

### 62. rc.5 收尾发布批（2026-10-28，用户下达实机与发布）：各线 bump、筹码门禁致命化 + CI、1.21.1 实机、CF 两文件

#### 62.1 提交与推送（已 push，未推 0）

- 各线 `mod_version` → **`1.5.0-rc.5+<后缀>`**（`50e5e406`，4 文件 +4/−4：`neoforge-1.21.1` / `forge-1.20.1` / `neoforge-26.1.2` / `fabric-1.20.1`）；`starengine_version` 仍 `1.1.0`（本轮未动库）。
- `1368b837`（2 文件 +15/−4）：`scripts/verify/verify_chip_acquisition.py`（+11/−4，见 62.5）+ `.github/workflows/build.yml`（+8，见 62.5）。
- `79e3b183`（5 文件 +1077/−6）：`release/1.5.0-rc.5/PLAYER_CHANGELOG_ZH.md` 375 行 / `release/1.5.0-rc.5/PLAYER_CHANGELOG.md` 382 行 / `release/1.5.0-rc.5/PLAYER_CHANGELOG_MCMOD.html` 314 行 + `CHANGELOG.md` / `CHANGELOG_ZH.md` 各 6 行。
- **HEAD = `79e3b183`**；push 原文 `cce71efb..79e3b183  multi-main -> multi-main`（远端操作经 `-c http.proxy=http://127.0.0.1:7897`），推送后 `git rev-list --count origin/multi-main..HEAD` = **0**。
- tag 实读（`git ls-remote --tags --refs origin`）：`1.5.0-rc.1` / `1.5.0-rc.2` / `1.5.0-rc.3` / `1.5.0-rc.4` / **`1.5.0-rc.5`** 共 5 个，**无正式 `1.5.0`**；`refs/tags/1.5.0-rc.5` 为注解 tag（对象 `db3b1796…`）→ `79e3b183` ⇒ CI 已按 push 打成 tag。**GitHub Release 与附件已确认**（`releases/expanded_assets/1.5.0-rc.5` 200：neo 2,598,301 B / `c97ea383…`、forge 2,647,158 B / `d4e48687…`，见 62.8）。

#### 62.2 构建产物（三件，含哈希）

- 命令：`gradlew.bat :neoforge-1.21.1:build :forge-1.20.1:build --console=plain` ⇒ `BUILD SUCCESSFUL in 5s`（2026-10-28 13:48）。
- `neoforge-1.21.1/build/libs/astral_dice-1.5.0-rc.5+neoforge_1.21.1.jar` **2,599,540 B / `949560A7A6F8575343D988CD0B1D6B1A7502DABDEDBEBBE0D255EA859DE17775`**
- `forge-1.20.1/build/libs/astral_dice-1.5.0-rc.5+forge_1.20.1.jar`（reobf SRG）**2,648,370 B / `B54CE7F5BC7E78EAAFE06880B117E3FB0B36A15DDDB82D3AC3C0CBBE964BAFB1`**
- `forge-1.20.1/build/devlibs/astral_dice-1.5.0-rc.5+forge_1.20.1.jar`（dev named，不进发货面）**2,618,955 B / `E8111544C8D9ACB065B8CF777A75181D3BA1017665DA9758779DFAB38E9A913A`**
- 打包判据：两件生产 jar 的 `META-INF/jarjar/` 条目 = **0**（库不内嵌 ⇒ CF 关系必须登记 starengine）；forge reobf 证据 `m_\d+_` **3132** / `f_\d+_` **710**（同一 jar 的 dev named 为 66 / 0）。

#### 62.3 部署三处（逐处哈希）

- `run/neoforge-1.21.1/mods`：rc.5 neo 件（62.2 哈希）+ `starengine-neoforge-1.21.1-1.1.0.jar`（98,734 B / `62C92595B012929D2FBA6098CC2D71E6AB2A9A14DDAAC52869E2BBEC6B476AC8`）。
- 整合包 A `D:\.minecraft\versions\狐の航空学 Voxy Edition\mods`：按用户裁决**删除** PCL 加前缀旧件 `[星之骰戏] astral_dice-1.5.0-rc.4+neoforge_1.21.1.jar`（2,599,540 B / `284A9FC0…`）；复查 **510** 个 jar、`prefixed_count=0`、`astral_dice` 1 份 + `starengine` 1 份，全量 modId 扫描无第二份、无 jarjar 副本。
- 整合包 B `D:\.minecraft\versions\1.20.1-Forge 模组测试\mods`：`pushToGame` 自动换 rc.5 forge 件（62.2 哈希）+ `starengine-forge-1.20.1-1.1.0.jar`（103,605 B / `73DA2E599E60DAB047E3640EB396F1DB6F6EEDD5A0DD95494AFDE471F43AF304`）。

#### 62.4 实机判据（只跑 1.21.1 一次；2026-10-28 13:51–13:55）

- 驱动（长驻相位走分离包装器，`scripts/test/TESTING-SPEC.md:121-124` 要求；**不跑 `--phase env`**，否则按清单重写 `run/neoforge-1.21.1/mods`）：`（历史命令）scripts\devtools\Start-MtDetached（已删除） -Script scripts\test\mt（已删除） -Out temp\mt_detached\tester1211_launch_20261028-1355.log -ScriptArgs --phase launch --version 1.21.1`
- 就绪原文：`MT_LAUNCH: OK (54s)`（已进入世界，quickplay=testworld）；`MT_LAUNCH: OK — AutoJS 端点已就绪（http://127.0.0.1:25585/mcp，protocolVersion=2025-06-18）`。
- 主判据：`[patchouli/]: Recipe astral_dice:` 命中 = **0**（停机前 `latest.log` 5,733 行与停机后 8,501 行各测一次均 0；`debug.log` 亦 0）。
- `[patchouli/]` 全量 9 行分类：`Files found in <n> μs` ×6 / `preloaded 212 jsons` ×1 / `Could not locate JEI keybindings` ×1（dev 无 JEI 的既存噪声）/ `Sending reload packet to clients` ×1；**无 ERROR**。
- 假归零排除三条：① `run/neoforge-1.21.1/config/astral_dice-common.toml` 的 `[chips] enable_chip_recipes = false`（配方确为关闭态）；② AutoJS 读 `vazkii.patchouli.common.book.BookRegistry` 得 `{"bookCount":2,"found":true,"errored":false,"entries":164,"categories":15}`，与资源侧 164 个 entry json 对齐；③ 同一 Patchouli 构建的改前归档 `debug-1.log.gz` / `debug-2.log.gz` / `2026-10-26-1.log.gz` 各有 62 条同类告警。
- 版本行：`Astral Dice 1.5.0-rc.5+neoforge_1.21.1 (astral_dice)`（`latest.log:24`）/ `StarEngine 1.1.0+neoforge_1.21.1 (starengine)`（:50）/ `astral_dice (version 1.5.0-rc.4+neoforge_1.21.1 -> 1.5.0-rc.5+neoforge_1.21.1)`（:260）；FATAL=0 / 缺强依赖=0 / Incompatible mods=0。
- 收尾：`MT_CLEANUP_SAVES: PURGED 1` / `MT_CLEANUP_RESULT: OK` / `MT_STOP: OK (0s)`；仅剩 Gradle 守护 `java`，未杀用户进程。
- **销账**：正本 §4.1ap-8（配方页 not found 是否归零）与 §5-Minor-25 至此闭合。

#### 62.5 守门致命化 + CI + 变异自证

- `scripts/verify/verify_chip_acquisition.py`：`stale_page` / `no_note` 由 `isFatal=$false` 升为 **`$true`**（输出标签随之改 ❌），`no_page` 保持告警；逐线「无致命问题」条件同步补两项；头部退出码契约改写。
- 变异自证：`…/chips_starlight/star_coin_hammer_chip.json` 的 `text` 改成 `astral_dice.guide.chip_source.note_BROKEN` ⇒ `❌ 手册未说明筹码获取途径 1: ['star_coin_hammer_chip']` / `RESULT: FAIL` / `exit 1`；还原后 `PASS`（文件与 HEAD 逐字节一致）。
- CI：`.github/workflows/build.yml` 在 parity 之后、Gradle 构建之前新增 `Check chip acquisition gate (P0)`（`run: python scripts/verify/verify_chip_acquisition.py`）⇒ 筹码获取途径守门成为 push / PR 的硬拦。

#### 62.6 CurseForge 发布（2 文件 HTTP 200 + 回读校验）

| 项目 | jar | 大小 | fileID | 渠道 |
|---|---|---|---|---|
| astral-dice `1662159` | `astral_dice-1.5.0-rc.5+neoforge_1.21.1.jar` | 2,599,540 B | `9349843` | **beta** |
| astral-dice `1662159` | `astral_dice-1.5.0-rc.5+forge_1.20.1.jar` | 2,648,370 B | `9349844` | **beta** |

- changelog 入参 `release/1.5.0-rc.5/PLAYER_CHANGELOG.md`（**49,242 字符**，显式 `--changelog`；rc 版本 `pick_changelog` 永远匹配不到该目录）；relations 随同一次 POST：neo = `curios(309927)` + `starengine(1755415)` `requiredDependency`，forge 另加 `mixinbooster(980731)`。
- 上传通道：`urllib` 被 Cloudflare 403 ⇒ 自动走 `curl` 成功（`_curl_json` 回退仍是唯一可用链路）。
- 回读校验：`edge.forgecdn.net/files/9349/843/…` 与 `/9349/844/…` 下载件 = 2,599,540 B / `949560A7…`、2,648,370 B / `B54CE7F5…`，与本地构建件逐字节同哈希（本机留档 `temp\cf_neo.jar` / `temp\cf_forge.jar`）。
- **rc.6 补录（2026-10-29 20:5x）**：`1.5.0-rc.6` 两件同法 `--apply` 上传（显式 `--changelog release/1.5.0-rc.6/PLAYER_CHANGELOG.md`，51,546 字符）⇒ fileID neo **`9361839`**（2,607,086 B）/ forge **`9361840`**（2,655,492 B），渠道 **beta**，relations 同上。**本次无法 CDN 回读**：`mediafilez` / `edge.forgecdn.net` 的 `/files/<4位>/<3位>/<名>` 对新旧 fileID 一律 HEAD 403 / GET 404，`api.cfwidget.com/1662159` 仍指 rc.5 `9349844`（滞后）⇒ 按本文件 :4105 口径只认 Upload API fileID（正本 `docs/handover-1.5.0-main.md` §4.1au-3）。

#### 62.7 坑（正本 §6 记为 48–51）

- `ops_bash`（git bash 子进程）在本宿主**写文件全部被拒**（`git add` → `index.lock Permission denied`；`写文件` / `[System.IO.File]::Create` → `UnauthorizedAccessException`，`%TEMP%` 与仓库 `temp/` 皆然），读正常 ⇒ 写操作一律原生 旧 shell 或 write/edit；bash 只做只读查询。
- `mt（已删除）` 的 `--phase launch` 必须走 `scripts\devtools\Start-MtDetached（已删除）` 分离启动（直呼会等到整棵进程树超时）；纯实机取证**不跑 `--phase env`**（会按清单重写 `run/<子项目名>/mods`，可能删掉已核验 jar）。
- 筹码配方门禁的实际配置键 = `config/astral_dice-common.toml` 的 `[chips] enable_chip_recipes`；`astral_dice:chip_recipes_enabled` 只是 datapack recipe condition 的 id。
- Patchouli 的 book id 不出现在 INFO 日志；要证手册真的加载必须用 AutoJS 读 `BookRegistry.INSTANCE.books`（该版本无 `getBook()`）。

#### 62.8 遗留（同步正本 §5-Major-20）

- **GitHub Release 已确认（14:0x 闭环）**：Release `1.5.0-rc.5` 存在，附件 neo 2,598,301 B / `c97ea383…` + forge 2,647,158 B / `d4e48687…`（下载件与页面 sha256 一致）；与本地构建条目集相同，差异仅 JSON 的 CRLF/LF 与 forge 5 个类常量池序（`javap` 逐字相同）⇒ 功能等价。
- **1.20.1 未实机**：本批只跑 1.21.1，forge 线仅构建 + 投放 + 哈希。
- **P1 两线**（`neoforge-26.1.2` / `fabric-1.20.1`）按「只发 P0」红线仍未验证 / 未移植。


## Codex 接手与本地交付规则（2026-11-28）

- Codex 宿主以 `docs/agent/AGENTS-codex.md` 为正本，代码写完后运行其内建 Agent Review。DSH 和 Kimi 按各自规则执行。
- 默认在本地提交并归集产物。提交后主仓根 `build/libs` 须包含五条线各自匹配的 Astral Dice 和 StarEngine 生产 jar。仅文档或 CI 改动可复用已核验产物。前文的整合包自动投放和历史发布矩阵按根 `AGENTS.md` 的现行规则执行。
- 远端 push 可触发 CI 自动上传 CurseForge。push、tag、GitHub Release 和 CI 补传须由用户明确下达。发布前核对各线测试证据与固定的 StarEngine 提交是否能从远端检出。
