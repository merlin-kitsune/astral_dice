# AGENTS-codex.md · Codex 工作约定

适用工作树为 `D:/MCProject/astral_dice_multiloader`。先读根 `AGENTS.md` 的共同规则，再读本文件。领域规则按 `AGENTS-TOC.md` 检索 `AGENTS-full.md`。分支、版本、依赖、脚本能力和产物以当前工作树实读为准。

## 工作树与改动范围

- Codex 按用户下达的任务读取、修改、验证与本地提交。操作前用 `git -C <绝对路径> status --short -uall` 核实工作树。Astral Dice、StarEngine 与 KubeJS 附属是三个独立仓库，各自确认分支、改动和提交范围。
- 遇到他人改动先记录冲突并等用户裁决。允许保留既有改动继续时，只编辑和暂存获准的路径。写文件、提交或运行 Gradle 前检查 `D:/MCProject/.agent-locks/`，持有自己的 `codex.lock`，记录 `PID`、`TIME`、`TASK`，收尾清理本轮锁。
- Windows 命令走 Git Bash，文本写入用 UTF-8 无 BOM，编辑时保留文件换行。默认不开实机。用户明确下达实机测试后，先检查根规则列出的端口和其他实机任务，再按测试台流程执行。

## 工程入口

| 仓库 | 代码入口与边界 |
|---|---|
| Astral Dice | 五个加载器子项目分别提供 `AstralDiceMod`、注册与客户端入口。各线 Gradle 都编译 `common/src/main/java`，平台差异收在本线适配类。五条线入口先安装 `AstralDicePlatforms`，再向 StarEngine 的 `AstralDiceApi` 安装 `AstralDiceServiceImpl`。 |
| StarEngine | `D:/MCProject/starengine`。五线共享 `common/src/main/java`，各自编译平台实现。对外 Astral 契约位于 `com.merlinkitsune.starengine.api.astral`，通用骰战、伤害钩子、钱包和目标选择在库侧。Astral Dice 通过 `mavenLocal` 按平台消费外置库。 |
| Astral Dice KubeJS | `D:/MCProject/astral_dice_kubejs`。当前仅含 Forge 1.20.1 和 NeoForge 1.21.1，插件注册脚本全局 `AstralDice`，重载时清理脚本注册的钩子。变更公共 API 时要核对 `AstralDiceBinding` 中的反射目标和方法签名。 |

P0 为 Forge 1.20.1、NeoForge 1.21.1、NeoForge 26.1.2，P1 为 Fabric 1.20.1、Fabric 1.21.1。跨线共享源码遵守 Java 17 和各版本共同具备的 API，Java 21/25 语法和版本专有签名留在对应子项目。

## Agent Review

- 写完代码后运行 Codex 自带的 Agent Review。可用 `codex review --commit <SHA>` 定向审查本地提交。干净工作树也可在提交前用 `codex review --uncommitted`。有用户保留的未跟踪文件时，用提交范围限定审查对象。
- 核实并修正可复现的审查发现，重跑受影响的验证，再审查修正后的改动。交付时记录审查范围、结果及未验证项。构建、静态检查和获准的实机测试各自提供验收证据。

## 本地提交与产物

- 每个独立改动单元本地提交。提交后确保 Astral Dice 和 StarEngine 的五对生产 jar 都归集到主仓根 `build/libs`。仅文档或 CI 调整可复用经核验的现有产物。产品或依赖发生变化时，按对应版本重建受影响线后再归集。
- Astral Dice 使用各线 `pushToRootBuild` 归集本模组。库的同名任务输出到库自己的根 `build/libs`，需把匹配的 StarEngine 生产 jar 同步到主仓根目录。NeoForge 用 `jar`，Forge 用 `reobfJar`，Fabric 用 `remapJar`。校验加载器、MC、版本、jar 入口和 SHA-256。Forge 的 `devlibs` 只供开发运行，KubeJS 附属随自己的交付流程处理。
- 需要本地构建时显式选择归集或打包任务。部分 Astral Dice 子项目的 `build` 会调用 `pushToGame`，默认交付仅落主仓 `build/libs`。检查该次执行涉及的任务后再启动构建。
- push、tag、CI 补传与对外发布均须用户明确下达。主仓发布分支 push 可触发 CurseForge 上传。CI 使用固定 StarEngine 提交，发布前检查该 SHA 已可从远端检出，且五条线的 `lib_version` 与主仓 `starengine_version` 一致。

## 工具入口

| 工具 | 调用和验证 |
|---|---|
| AutoJS | 测试实例使用 AutoJS 的独立 Rhino 内核。同步上游后从实际 AutoJS 构建目录执行 `python scripts/test/tools/publish_autojs_maven.py --autojs-root ../AutoJS --force`。测试台启动前运行 `mt_env.py runtime`，按所选实例清理旧探针、为 NeoForge 同步构建件并应用窗口设置。启动后先检查 `http://127.0.0.1:25585/health` 和 `status`，再用 `eval_js` 驱动实机。 |
| Blockbench MCP | 启动 Blockbench 后连接 `http://127.0.0.1:3000/bb-mcp`，用 `tools/list` 和 `get_capabilities` 核查连接。 |
| Computer Use | Windows 原生应用使用 `computer-use:computer-use` 技能与 `@oai/sky`。选定游戏或编辑器窗口后再读取状态和执行输入。 |
