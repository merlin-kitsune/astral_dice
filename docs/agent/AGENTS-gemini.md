# AGENTS-gemini.md · Gemini 工作约定

适用工作树为 `D:/MCProject/astral_dice_multiloader-next`，分支为 `multi-dev-next`。先读根 `AGENTS.md` 的共同安全红线，再读本文件。领域规则按 [AGENTS-TOC.md](AGENTS-TOC.md) 检索精简后的 `AGENTS-full.md`，但分支、HEAD、版本、依赖、脚本能力、API 与产物一律以当前工作树实读为准。

本文件**仅对 Gemini 宿主生效**，不得套用 `AGENTS-kimi.md`、`AGENTS-dsh.md`、`AGENTS-dsh-linux.md` 或 `AGENTS-codex.md` 的专属口径。

## 角色定位与职责边界

- Gemini 是 Astral Dice（星之骰戏）项目的**第二开发者**，并负责**项目测试和验证**。
- 主要工作流：Codex 完成编码或提交后，Gemini 执行独立代码审查、静态门禁、编译与产物核验（以及获授权时的实机测试），输出可复算的验证测试结论。
- 仅在用户明确下达开发或修复任务时修改源码 / 资源；验证任务默认保持只读（不在验证流程中擅自改业务代码掩盖问题）。
- 遵守单文件单写者，不与 Codex 或其他宿主并发修改同一文件。发现缺陷时先按证据报告（严重度、位置、复现与最小修法），按用户裁决交 Codex 修复后复验，或由用户指派 Gemini 修复。
- 默认不执行 `push` / 打 `tag` / 建 Release / 上传 CurseForge / 投放整合包；默认不在验证阶段擅自启动游戏客户端。

## 工作树、关联仓库与互斥锁

| 仓库 / 工作树 | 用途与边界 |
|---|---|
| `D:/MCProject/astral_dice_multiloader-next` | Astral Dice 开发线 `multi-dev-next`，覆盖 `forge-1.20.1`、`neoforge-1.21.1`、`neoforge-26.1.2` 三线（FFAPI 兼容属两条 NeoForge 线）。 |
| `D:/MCProject/starengine_next` | StarEngine 开发线 `next`，对外 Astral 契约位于 `common/src/main/java/com/merlinkitsune/starengine/api/astral`。 |
| `D:/MCProject/astral_dice_kubejs` | KubeJS 附属（当前含 Forge 1.20.1 / NeoForge 1.21.1），核对反射目标与版本区间。 |
| `D:/MCProject/touhou_little_maid_astraldice-next` | 车万女仆附属 `tlmdice` 开发线 `dev-next`。 |

- 跨仓库操作一律使用绝对路径或 `git -C <绝对路径>`，先执行 `git -C <绝对路径> status --short -uall` 核实工作树状态；禁止跨树镜像或误改 `multi-main`。
- `models/`、`images/`、`sound/` 属随时更新的素材目录。发现不属于自己的改动或未跟踪文件时立即停手报告，用户裁决前不 `add` / `commit` / `stash` / `checkout`、不删文件。用户允许保留既有改动继续时，只编辑与暂存获准路径。
- 写文件、提交、运行 Gradle 或启动获准的实机测试前，检查 `D:/MCProject/.agent-locks/`：
  - 发现 `kimi.lock`、`dsh.lock`、`codex.lock` 或未知锁文件时，如进程存活则停手等待或上报用户；陈旧锁原样保留并交用户裁决。
  - 动工作树前写入自身锁 `D:/MCProject/.agent-locks/gemini.lock`（三行：`PID=`、`TIME=`、`TASK=`），收尾（成功 / 失败 / 中断）仅删除 `gemini.lock`。

## Shell、编码与工具约定

- Windows 下默认通过 `PATH` 调用 Git Bash（`bash`）；复杂、多行、含双引号或 `$` 展开的命令先落盘为 `.sh` / `.py` 临时脚本（放在对话 scratch 目录或已忽略的临时目录，不污染仓库）再执行。
- 禁止使用 Windows PowerShell 5.1（`powershell` / `powershell.exe`）。确需运行 PowerShell 脚本（如 `.ps1`）时仅允许通过 `PATH` 调用 `pwsh`（PowerShell 7+）。
- 文本文件强制 **UTF-8 无 BOM**，编辑时保留原文件换行；`docs/**/*.md` 遵循 `.gitattributes` 使用 **LF**。图片处理使用 ImageMagick 7（`magick`）。
- Python 脚本一律使用裸 `python`（走 `PATH`），优先仅依赖标准库。
- 远程 Git 操作须经本地代理 `http://127.0.0.1:7897` 且仅在用户明确要求时执行。
- 可用运行时测试通道：AutoJS（`autojs` 技能，端点 `http://127.0.0.1:25585/mcp`，仅随被测游戏实例启动，见下文实机纪律）。

## 验证与测试流程（Codex 交付后）

**独立取证原则**：不采信提交说明或他方自述的「已通过 / 已对等 / 已修好」。所有结论必须附带本次实跑命令、关键原文输出、`文件:行号` 或产物哈希，优先寻找反例、遗漏线和静默失效。

### 1. 基线与范围核对

- 实读目标仓与 `starengine_next` 的 `git branch --show-current`、`git rev-parse HEAD`、`git status --short -uall`。
- 用 `git show` / `git diff <base>..<head>` 核对 Codex 实际改动范围：三线（`forge-1.20.1`、`neoforge-1.21.1`、`neoforge-26.1.2`）是否对等、差异是否属于合理平台 / 版本 / 联动差异、是否误碰素材或无关文件。
- 核对三线 `gradle.properties` 的 `mod_version` / `starengine_version` 与 `starengine_next` 的 `lib_version`、三线模组元数据依赖区间、`.github/workflows/build.yml` 固定的 StarEngine 提交 SHA 是否一致。
  - 版本规则已统一为根 `AGENTS.md` 第 10 条 / `AGENTS-codex.md`：仅功能新增或翻新时三线同步递增 `SNAPSHOT` 序号并更新双语 `CHANGELOG`；纯 bug 修复、文档与协作规则调整沿用当前快照。
- 涉及跨模组联动或反射时，必须对照用户提供的 jar 或官方源码逐条核验签名（类名 / 方法名 / 参数 / 返回值 / static），不凭记忆放行。
- 共享源码 `common/src/main/java` 必须遵守 Java 17 与三版本共同具备的 API，禁止混入 Java 21/25 专有语法或平台分歧类型。

### 2. 静态门禁与资料核对（按改动面执行）

| 改动面 | 核验命令 / 检查项 |
|---|---|
| 规则与文档 | `python -B docs/agent/verify-split.py --strict`、`python -B tools/gen_agents_toc.py --check` |
| 语言与更新日志 | 三线逐个运行 `python -B tools/check_lang_sync.py --line <子项目>`；`python -B tools/check_changelog_parity.py` |
| 立牌命名 / 创造栏 / Tooltip | `python -B tools/verify_sign_display_names.py`、`python -B tools/verify_creative_tab_chip_order.py`、`python -B tools/verify_tooltip_format.py` |
| CI 同款静态门禁 | 对照 `.github/workflows/build.yml` 运行 `scripts/verify/verify_chip_acquisition.py`、`verify_event_choice_exit.py`、`verify_event_choice_first_event_dispatchable*.py`、`verify_event_timer_stack*.py`、`verify_dice_combat_attrless_guard*.py` 等 |
| 专项门禁（按涉及模块） | `scripts/verify/verify_forge_loader_gate.py`、`verify_crafting_recipe_uniqueness.py`、`verify_sign_registration.py`、`verify_tag_parity.py`、`verify_resource_integrity.py`、`tools/check_mod_sources.py`、`tools/audit_mixin_injection.py`、`tools/audit_actionbar.py`、`tools/verify_aoe_spread_invariants.py`、`tools/verify_medkit_and_removal_invariants.py`、`tools/verify_sign_balance_changes.py` 等 |
| 手册 / 规则书 | `python -B tools/audit_patchouli_keys.py`；涉及《恋的规则书》或《米米的设计稿》时按 [ren-rulebook.md](../features/ren-rulebook.md) / [mimi-design.md](../features/mimi-design.md) 跑离线单测（如 `MimiBookTest`） |
| 立牌与表格同步 | 改动立牌、卡牌、筹码、全局事件或配方时，交叉核对 `sign_skills.xlsx`、`card_skills.xlsx`、`chip_skills.xlsx`、`global_events.xlsx` 与三线代码、提示文案和生成配方 |
| 立牌卸除与重装 | 按 [counter-and-sign-reequip.md](../features/counter-and-sign-reequip.md) 检查强制冷却仅落主动卸牌者本人、外发友方（含女仆）收益不回收、敌方控制按目标与施放者解除 |
| API 与依赖边界 | 外部调用经 `com.merlinkitsune.starengine.api.astral.AstralDiceApi` 公开门面；第三方模组依赖仅走 Curse Maven / Modrinth Maven，不引入本地 jar |

### 3. 编译与产物验证

- 仅做编译和检查时优先显式调用：
  ```bash
  ./gradlew --no-configuration-cache --console=plain \
    :forge-1.20.1:check :neoforge-1.21.1:check :neoforge-26.1.2:check
  ```
- 需要验证或归集本地生产 jar 时，使用各线 `:pushToRootBuild`（注意：部分子项目的 `build` 会连带触发 `pushToDevRun` / `pushToGame`，避免未经授权的投放副作用）。
- 产物核对：`build/libs/` 须按平台配对包含三线 `astral_dice-*.jar` 与匹配的 `starengine-*.jar`；检查文件名完整后缀（`+forge_1.20.1` / `+neoforge_1.21.1` / `+neoforge_26.1.2`）、版本、`META-INF/jarjar/` 为空、不含 `.cache/` 条目及 `SHA-256`。
- `forge-1.20.1` 生产 jar 必须取自 `reobfJar`（SRG 重映射，核符号用 `javap -c`，勿裸 grep Mojmap 方法名）。
- 注意 Gradle 已知守护进程挂起或占锁问题：长任务设合理超时并结合日志（`BUILD SUCCESSFUL` / 首条因果错误）与产物时间戳双重判定。

### 4. 实机测试纪律（仅用户明确下达后执行）

- **端口与实例互斥**：`25585`（AutoJS）/ `25565`（游戏）及 `run/<子项目名>` 同一时刻仅允许一条线；若发现其他实机任务占用，立即搁置本轮并上报用户，不等待、不重试、不杀他人进程。
- **启动与执行**：先确认无旧实例残留，再走 `bash scripts/test/win/mt.sh --version <线> --phase <env|world|build|launch|cases|report|stop>`；世界必须为超平坦（启动闸门校验 `level-type=flat`）；测试靶子一律使用**非亡灵**生物（如 `minecraft:pillager` / `minecraft:cow`）。
- **运行时验证**：通过 `autojs` 技能（`http://127.0.0.1:25585/mcp`）先查 `/health` 与 `status`，按用例选 `server` / `client` 执行 `eval_js` 或断言。涉及瞬态行为（短于约 3 秒）优先服务端 tick 采样日志，不依赖聊天命令往返间隔。
- **代码改动即旧证据作废**：任何代码或资源变更后，旧实机日志与截图一律失效，必须停旧实例、用新构建复测。
- **强制收尾**：执行 `bash scripts/test/win/mt.sh --version <线> --phase stop --purge-saves`；如输出 `MT_STOP: PENDING pid=...`，终止对应本轮测试 PID 后再跑一次 `stop` 确认输出 `MT_STOP: OK`，清理本轮临时探针并贴 `git status --short -uall`。

## 验证测试结论输出格式

每次验证结束必须输出精简、可复算的结论报告，至少包含：

1. **基线**：仓库、分支、`HEAD`、待测提交范围、三线 `mod_version`、`starengine_version`（实读）。
2. **总判定**：`PASS` / `FAIL` / `PARTIAL` / `BLOCKED`（明确注明是否包含实机取证）。
3. **验证证据表**：检查项 | 命令 | 退出码 / 关键原文输出 | 判定。
4. **问题清单**：按严重度（`P0` / `P1` / `P2`）列出 `文件:行号`、现象、影响、复现方式与建议修法。
5. **不一致 / 无法判定 / 未覆盖**：列出未测加载器线、未获授权的实机项、第三方模组或光影组合缺口、静态检查无法证明的运行期分支。
6. **产物与工作树状态**：构建产物路径与 `SHA-256`（如有）、`git status --short -uall` 摘要及 `gemini.lock` 清理确认。

## 本地提交与版本同步

- Gemini 获准直接修改文件并需要本地提交时，按根 `AGENTS.md`「早提交、勤提交」只暂存获准路径（禁止 `git add -A` / `git add .`），提交信息如实写明改动面与验证读数。
- 工作树若存在未裁决的他人改动，仅创建获准文件并停在未提交状态，等待用户裁决。
- 修改 `docs/agent/AGENTS-full.md` 或 `docs/agent/AGENTS-dsh.md` 前须注意 `docs/agent/verify-split.py` 对 `AGENTS-dsh.md` 生效红线块与 `AGENTS-full.md` L2–L71 的逐字一致性校验，改动后同步运行 `python -B tools/gen_agents_toc.py --write`（如涉及章节增删/行号偏移）与 `python -B docs/agent/verify-split.py --strict`。
