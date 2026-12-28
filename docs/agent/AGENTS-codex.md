# AGENTS-codex.md · Codex 工作约定

适用于 multi-dev-next 和 multi-main。按根目录的路径与分支对应关系选择工作树。先读根 `AGENTS.md` 的共同规则，再读本文件。领域规则按 `AGENTS-TOC.md` 检索 `AGENTS-full.md`。分支、版本、依赖、脚本能力和产物以当前工作树实读为准。

## 工作树与改动范围

- Codex 按用户下达的任务开发、翻新和验证 Astral Dice，并在车万女仆附属 `tlmdice` 的 `main` 分支开展日常开发。Astral Dice、StarEngine、`tlmdice` 与 KubeJS 附属分别确认分支、改动和提交范围。操作前用 `git -C <绝对路径> status --short -uall` 核实工作树。附属的工程契约见其根 `AGENTS.md`，Codex 按当前用户授权执行。
- 遇到他人改动先记录冲突并等用户裁决。允许保留既有改动继续时，只编辑和暂存获准的路径。写文件、提交或运行 Gradle 前检查 `D:/MCProject/.agent-locks/`（`kimi.lock` / `dsh.lock` / `gemini.lock` 及未知锁），持有自己的 `codex.lock`，记录 `PID`、`TIME`、`TASK`，收尾清理本轮锁。
- Windows 命令优先走 Git Bash。禁止使用 Windows PowerShell 5.1（`powershell.exe`）；确需通过 `pwsh`（PowerShell 7+）启动 Git Bash 时按 `--noprofile --norc -c` 入口执行。文本写入用 UTF-8 无 BOM，编辑时保留文件换行。用户明确下达实机测试后，先检查根规则列出的端口和其他实机任务，再按测试台流程执行。

## 工程入口

| 仓库 | 代码入口与边界 |
|---|---|
| Astral Dice | 三个加载器子项目分别提供 `AstralDiceMod`、注册与客户端入口。各线 Gradle 都编译 `common/src/main/java`，平台差异收在本线适配类。三条线入口先安装 `AstralDicePlatforms`，再向 StarEngine 的 `AstralDiceApi` 安装 `AstralDiceServiceImpl`。 |
| StarEngine | 开发线对应 D:/MCProject/starengine_next（next），主线对应 D:/MCProject/starengine（main）。三线共享 `common/src/main/java`，各自编译平台实现和对应的 vendored GeckoLib。对外 Astral 契约位于 `com.merlinkitsune.starengine.api.astral`，通用骰战、伤害钩子、钱包和目标选择在库侧。Astral Dice 通过 `mavenLocal` 按平台消费外置库。 |
| 车万女仆附属 `tlmdice` | 日常使用 `D:/MCProject/touhou_little_maid_astraldice` 的 `main` 分支。保留 `dev-next` 和独立工作树，遵守附属根 `AGENTS.md` 第 8.1 节。Forge 1.20.1 和 NeoForge 1.21.1 各有 `TLMDice` 入口和 TLM 扫描的 `TlmdiceMaidExtension`。`MaidDiceEquipment` 从女仆的 Curios `dice` 槽取骰，`AstraGate` 通过 StarEngine 的公开 `AstralDiceApi` 接入骰战和类玩家能力。联动变更需核对两线实现和附属锁定的 Astral Dice、StarEngine 版本。 |
| Astral Dice KubeJS | `D:/MCProject/astral_dice_kubejs`。支持 Forge 1.20.1、NeoForge 1.21.1 和 NeoForge 26.1.2，插件注册脚本全局 `AstralDice`，重载时清理脚本注册的钩子。附属直接编译依赖 StarEngine 公开 API。变更时同步核对 `AstralDiceBinding` 调用、编译依赖与三线运行时版本范围，禁止回退到旧包名和反射。 |

Astral Dice 和 StarEngine 的开发、构建和验收覆盖 Forge 1.20.1、NeoForge 1.21.1 和 NeoForge 26.1.2。FFAPI（Forgified Fabric API）专用于 NeoForge 兼容，战利品注入和重载需保留两条 NeoForge 线的对照。

跨线共享源码遵守 Java 17 和各版本共同具备的 API，Java 21/25 语法和版本专有签名留在对应子项目。

## 立牌资料同步

- 每次修改立牌技能、数值、联动、升级或文案时，须在同一轮同步更新仓库根目录的立牌表格 `sign_skills.xlsx`。按立牌 ID 核对「立牌技能」「技能备注」与「立牌升级」中受影响的记录。提交前将表格内容与三条开发线实际生效的数值和提示文案交叉核对。
- 合成配方改动按立牌 ID 同步 `sign_skills.xlsx` 的「立牌配方」页。C、D、E 分别对应工作台左、中、右列，每格三行按上、中、下排列。核对三线生成配方、配方书解锁条件与生产包，检查材料替代项和左右镜像。

## 立牌卸除与重装

- 强制冷却只惩罚主动卸牌的本人，按玩家 UUID 和立牌种类记录。禁止向受益者、队伍、女仆或其主人写入施放者的惩罚。重新装备时从当前刻按注册的原始冷却计时，不套用装备减免。首次佩戴、重登和原位升级不触发。
- 已经发给其他友方玩家、女仆及其他友方目标的收益归受益者。卸牌、换牌或重装不得撤销、缩短、重置或暂停这些收益，包括护盾、反击层、治疗、卡牌、增益状态和后续结算所需的施法记录。目标自己的到期、消耗、破盾等条件仍有效。已发出的鼠鼠护盾与反击层数同样不得因来源被卸下而回收。
- 卸牌须解除本人施加的敌对控制。按目标、控制类型和施放者核对归属，跨维度和目标重新加载同样适用。不得清除他人的控制或用全队清理代替逐项核对。
- 新增或修改立牌时，按[反击与重装规则](../features/counter-and-sign-reequip.md)核对外发收益、外部留存、纯自强化及敌方控制。回归至少覆盖施放者、其他友方玩家、友方女仆和另一名施放者，分别断言冷却归属、增益存续及控制解除。

## Context7 与 API 核验

- 引入或变更外部 API 调用、判断版本兼容性或采纳复核提出的新接口前，先从构建配置和解析结果确认各线的加载器及依赖版本，再用 Context7 插件查证。用 `resolve-library-id` 选择对应库，再用 `query-docs` 指定版本、语言和待核实的接口。只提交必要的公开技术问题，不上传用户对话、私有代码或凭据。
- 检查返回文档实际覆盖的版本。逐线对照已解析依赖的源码或 JAR（可用 `javap`），核实类、方法签名、映射和可用端。插件不可用、缺少目标版本、回退到其他版本或资料冲突时，记录缺口，改查目标版本的官方文档与实际依赖。项目内部 API 以对应版本公开源码和构建产物为准。无法证实的调用不得写入代码。改动后逐线编译验证。
- Codex 将库 ID、请求版本、实际返回版本和本地核验依据随改动交给 Neon。涉及外部 API 时，Neon 在只读复核中独立调用 Context7 的 `resolve-library-id` 和 `query-docs`，报告版本差异或查证缺口。按 `agy_dev.py --json` 输出的 `context7_calls` 和复核正文核对结果。其他 MCP、命令、网页访问和写文件仍被禁止。Helium 和 `--edit` 权限不变。

## Agent Review

- 写完代码后运行 Codex 自带的 Agent Review。可用 `codex review --commit <SHA>` 定向审查本地提交。干净工作树也可在提交前用 `codex review --uncommitted`。有用户保留的未跟踪文件时，用提交范围限定审查对象。
- 所有改动均须通过 `agy-cli` 交给 Neon 独立只读复核。每次更新代码后运行 `agy_dev.py neon --effort xhigh --json -`，核对返回模型为 `gemini-4-neon-xhigh`，修订后按同一强度再次复核。每次提交复核材料时，单列「用户原话」，按时间顺序逐字附上本次任务的原始要求、相关补充、更正和用户对澄清问题的答复。选项答复连同原问题提供，冲突处以用户最新更正为准。将 Codex 的分析、假设、改动差异和验证证据另列，请 Neon 逐条对照原话核查遗漏和偏差。
- 发送前核对实际输入，防止原话为空、被截断、变成占位符或被摘要替代。只传本次复核需要的内容，敏感信息用明确标记脱敏。原话缺失时先找回原文，无法恢复则标明未核对范围，不得将转述冒充原话。核实返回模型、状态和工具错误，复核未完成时如实说明。
- 核实并修正可复现的审查发现，重跑受影响的验证，再审查修正后的改动。交付时记录审查范围、结果及未验证项。构建、静态检查和获准的实机测试各自提供验收证据。

## 快照版本、本地提交与产物

- `multi-dev-next` 每次功能新增或翻新，P0 三线 `gradle.properties` 的 `mod_version` 同步递增一个 `SNAPSHOT` 序号，保留平台后缀，并同步更新 `CHANGELOG.md` 与 `CHANGELOG_ZH.md`。单纯 bug 修复和文档、协作规则调整沿用当前快照。根 `AGENTS.md` 第 10 条已与本节统一。
- 每个独立改动单元本地提交。P0 三线的 Astral Dice 与匹配的 StarEngine 生产 jar 归集到当前 Astral Dice 工作树的 `build/libs`。仅文档或 CI 调整可复用经核验的现有产物。产品或依赖发生变化时，按对应版本重建受影响线后再归集。
- Astral Dice 使用各线 `pushToRootBuild` 归集本模组。库的同名任务输出到库自己的根 `build/libs`，将匹配的 StarEngine 生产 jar 同步到当前 Astral Dice 工作树的 `build/libs`。NeoForge 用 `jar`，Forge 用 `reobfJar`。校验加载器、MC、版本、jar 入口和 SHA-256。Forge 的 `devlibs` 供开发运行，两个附属各按自己的交付流程处理。
- 需要本地构建时显式选择归集或打包任务。部分 Astral Dice 子项目的 `build` 会调用 `pushToGame`，默认交付仅落当前 Astral Dice 工作树 `build/libs`。检查该次执行涉及的任务后再启动构建。
- push、tag、投放、CI 补传与发布均需用户明确下达。先构建并核验 StarEngine，再由 Astral Dice 检出固定的库提交，校验三线版本并发布到本机 Maven 后构建主模组。仅正式版主线推送可自动打标签。pre 和 rc 默认仅本地提交，不推送、不投放整合包、不发布 GitHub Release、不上传 CurseForge。得到明确指令后，选取与版本一致的标签手动运行工作流。release_apply 与 cf_apply 分别控制 GitHub Release 与 CurseForge，均默认关闭。cf_only 只选择平台。

## 工具入口

| 工具 | 调用和验证 |
|---|---|
| AutoJS | 读取 `autojs` 技能。端点 `http://127.0.0.1:25585/mcp` 随被测 Minecraft 实例启动。用户授权实机并且对应端就绪后，检查 `/health`，再通过 MCP 或 `scripts/test/lib/mt_autojs.py` 调用 `status`，按用例选择 `server` 或 `client`。连接验证可用 `eval_js` 执行只读表达式。 |
| Blockbench MCP | 启动 Blockbench 后用已注册的 MCP 工具调用 `get_capabilities`，可在没有打开模型时验证。HTTP 入口为 `http://127.0.0.1:3000/bb-mcp`，用 `tools/list` 核对注册。 |
| Computer Use | Windows 原生应用使用 `computer-use:computer-use` 技能与 `@oai/sky`。用 `list_windows` 定位目标，再用 `get_window_state` 读取状态并据此操作。 |
