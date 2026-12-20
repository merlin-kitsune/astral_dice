# Agent Instructions

## 🚀 会话启动第一步：加载 `using-superpowers`（2026-10-24 用户裁决，每次会话必做）

- DSH 宿主必须在**回复任何内容、调用任何其他工具之前**，先调用 `skill` 工具加载 `using-superpowers`（提供方 `superpowers-dsh`，正文 = 插件包 `skills/using-superpowers/SKILL.md`），再按它工作。
- 它要求的是：**任何**任务（含反问、翻文件、看 `git status` 这类小动作）动手前先查技能目录；只要 1% 可能适用就必须加载，不得以「这个简单 / 用不着 / 我记得」跳过；流程类技能（`brainstorming` / `systematic-debugging`）先定打法，再由领域技能接力；进计划模式前先 `brainstorming`；只按技能目录里的**确切名字**调 `skill`，不凭记忆套用。
- 用户显式打 `/using-superpowers` 同样有效；本条只保证「不靠用户提醒也会加载」。
- `skill` 工具不可见 / 加载报错时，在回复里明确写「本次会话未能加载 superpowers」，再照常干活，**不得**默认自己已经遵守。

<!-- BEGIN 代理协作契约（2026-10-16 用户裁决）— 如需挪位，整块剪切到别处即可 -->

## ⚙️ 环境与工具链口径（Windows 原生，优先级高于本文件其余测试 / 环境条款）

1. **一台机器、一种工作流**：DSH 直接在本机 Windows 工作树上动手 —— 没有第二个运行环境，也没有路径转译层。
2. **测试台唯一口径 = bash + python**：Windows 宿主上的 bash 由 **MSYS2 / git bash** 提供（不要求 WSL），Linux 宿主用原生 bash；测试入口一律 `bash scripts/test/win/mt.sh --version <线> --phase <env|build|world|launch|cases|report|stop>`（Linux：`bash scripts/test/linux/{env,launch,stop}.sh`），静态守门一律 `python scripts/verify/*.py` / `python tools/*.py`。**不再新增任何独立的原生 shell 脚本资产**：旧的原生脚本测试台已于 2026-11-04 起作废（退役登记见 `docs/features/` 下的历史登记文件），文档与脚本里的旧脚本引用只作溯源、不作执行口径。
3. **编译**：在**当前工作树根**执行 `./gradlew :<线>:classes|jar`（本分支工作树 = `D:\MCProject\astral_dice_multiloader-next`；主线工作树 = `D:\MCProject\astral_dice_multiloader`，两者不要混用）。
4. **实机**：`bash scripts/test/win/mt.sh --version <线> --phase <env|world|launch|stop>`（在工作树根执行；Windows 宿主经 MSYS2 / git bash，Linux 宿主见 `docs/agent/AGENTS-dsh-linux.md`〈测试台现状（Linux）〉）。
5. **产物投放**：以工作树 `build/libs` 为唯一来源，按线复制到 `run/<子项目名>/mods`，或**成对**投放两个 P0 整合包（`astral_dice-*.jar` + `starengine-*-<库版本>.jar`）；投完必须核 `sha256sum`（bash），别把同名当新构建。
   - **测试目录按子项目名区分**，分别使用 `run/neoforge-1.21.1`、`run/forge-1.20.1` 和 `run/neoforge-26.1.2`。
6. **git**：一律用 git bash 的 `git`，命令写全 `git -C D:\MCProject\<工作树> <子命令>`，或先 `cd` 进工作树。
7. **JDK**：`JAVA_HOME=C:\Program Files\Zulu\zulu-21`（21.0.12）；`forge-1.20.1` 的 toolchain 17 由 Gradle 从 `%USERPROFILE%\.gradle\jdks` 取（已缓存 Adoptium 17.0.20），不要手改。
8. **测试收尾必须关闭游戏进程（2026-10-18 用户裁决；2026-11-09 起终止动作由 Agent 执行）**：任何测试轮次（单条 / 全量 / 中断 / 失败）结束后，收尾分两步 —— ① `bash scripts/test/win/mt.sh --version <线> --phase stop` 只**发现并打印** `MT_STOP: PENDING pid=…`（脚本不终止任何进程）；② Agent 用 `ops_bash` 执行 `taskkill /F /PID <pid>` 终止这些 PID（用 `tasklist` / `jps -lvm` 核对 java 数量），随后**再跑一次** `bash scripts/test/win/mt.sh --version <线> --phase stop` 复核：必须输出 `MT_STOP: OK — 未发现本 repo 的 Minecraft 客户端`（25585/25565/25575 无 LISTENING 且无匹配 `jps -lvm` 行）。2026-11-12 实测 `mt.sh` **不接受** `--verify`（会 `MT_ERROR: 未知参数`），复核口径 = 再跑一次 stop。交付报告贴 `MT_STOP: OK` 原文 + `tasklist` / `jps -lvm` 的 `java` 数量核对。**禁止**让 Minecraft 客户端无人观察地驻留 —— 它持续占用 CPU/GPU 并污染下一轮冷启动的前置状态。唯一例外：用例 `on_fail=keep_game_running` 落了 `.mt_keep_alive-<版本>` 的取证现场，此时在报告里说明保留原因与路径，取证完成后立即按上述两步收停。
9. **命令通道 = `ops_bash` + 裸解释器名（2026-11-07 用户裁决）**：一切命令在 `run_code` 里用 `tools.ops_bash(...)` 执行，命令体里的 `bash` / `python` 一律写**裸名**，由 `ops_bash` 自行解析（Windows = PATH 上的 MSYS2 / git-bash；python = PATH 上的 **3.12.16**；Linux = 系统 bash / python3）。⛔ **禁止**写解释器绝对路径（`C:/msys64/usr/bin/bash`、`~/.dsh/dsh-runtimes/**/python.exe` 等）—— `ops_bash` 无法指定解释器，绝对路径只会让命令落到别的运行时。python 脚本**只依赖标准库**，缺库改实现，不得改指别的解释器。

10. **实机的「窗口 / 桌面」操作只走当前注册的 `wincu`（2026-11-11 用户裁决：`windows_mcp` / `dsh-windows-mcp` 已退役，当前环境不存在这些 server）**：当前 MCP server 名为 `wincu`，工具面 = `mcp__wincu__windows_computer_use_*`（`list_windows` / `snapshot` / `screenshot` / `click` / `move` / `type_text` / `keypress` / `scroll` / `wait` / `wait_for` / `find` / `invoke` / `set_value` / `activate_window` / `close_window`）。**没有 `windows` / `windows_mcp` / `Process` / `dsh-windows-mcp` 这些工具，不要再按这些名字调用。**
    - **进程**：当前环境没有进程 MCP；用 `ops_bash` 执行 `tasklist` / `jps -lvm` 查进程、`taskkill /F /PID <pid>` 终止。脚本只负责报告 PID（`MT_STOP: PENDING`），终止动作由 Agent 执行。
    - **窗口 / 桌面**：只用 `mcp__wincu__windows_computer_use_*`；先 `list_windows` 找目标，再 `snapshot` / `screenshot` 观察，动作后重新观察确认；`activate_window` 会抢焦点，非必要不调用。
    - ✅ **AutoJS**：游戏内状态仍走 AutoJS HTTP 端点 `http://127.0.0.1:25585/mcp`（`eval_js` / 探针 / 用例 / 断言），不是 `autojs` MCP 工具；它只管游戏内，不管进程与窗口。
    - 旧版进程 / 窗口脚本一律废弃；当前只允许 `ops_bash`（进程）、`mcp__wincu__windows_computer_use_*`（窗口 / 桌面）、AutoJS HTTP（游戏内）三条通道。
- 本地直接使用对应分支工作树，跨平台注意路径和文件换行。

> 红线区〈命令执行规范（Shell）〉已于 **2026-11-04 用户裁决**整体改写为现行口径（与本节〈⚙️ 环境与工具链口径〉一致）：**本项目只允许通过 `ops_bash` 调用工具**，bash 由 MSYS2 / git bash 提供、禁止用 `cmd.exe` 批处理替代（`.bat` 只保留 `gradlew.bat` / `run/Start-<线>.bat` 这类既有双击启动件）。原「一律使用平台原生 shell」条款**已整节删除**，不要再引用；`docs/agent/AGENTS-full.md` 同处已同步改写，两项仍受 `docs/agent/verify-split.py` 项 1b 的逐字比对约束。


## 下沉到 StarEngine 的判定规则 —— 必须遵守（2026-10-19 用户裁决）

1. **不包含饰品 API**：Curios 相关的一切（栏位校验、自动装备、平台 shim）**不下沉**。
   ⇒ `item/CurioSlotUtil` **明确排除**。
2. **不下沉与筹码流派 / 体系相关的类**：充能、治愈、星光、反击、标记等流派资源管理**不下沉**。
   ⇒ `item/ChargeManager`、`item/HealingManager`、`item/StarLightManager` 等**明确排除**。
3. **第三方 API 的注册放 starengine，只下沉「关键联动 / 调用」部分**：
   第三方库（FTB Teams、OpenPAC、Apotheosis、Bountiful 等）的探测与调用封装属可下沉项；
   注册本身在 starengine 内完成，主模组只留业务语义。

**按此规则修订后的下沉候选（2026-10-19）**

| 类 | 判定 | 依据 |
|---|---|---|
| `combat/PartyRelations` | 候选 | 规则 3：FTB Teams / OpenPAC 反射联动，且与库 `EventTargetCollector` 重复实现 |
| `combat/EliteTargets` | 候选 | 规则 3：Apotheosis 精英/Boss 口径 + `c:bosses` 标签 |
| `target/HoldToSelect` | 候选（最安全） | 零依赖纯接口 |
| `target/SelfTargetable` | 候选（须与 `TargetSelectionManager` 同批） | 目标选择扩展点 |
| `event/EffectTimerGuard` | 候选（需把计时表抽 seam） | 通用计时，非筹码体系 |
| ~~`item/CurioSlotUtil`~~ | **排除** | 规则 1（饰品 API） |
| ~~`item/ChargeManager`~~ | **排除** | 规则 2（筹码流派体系） |

## ⛔ 代理协作契约 —— A 方案 + 子代理职业指定（必须遵守，2026-10-16 用户裁决）

> 本节与下文「## 子代理与测试环境硬规则」第 1 / 4 / 7 条**并用**；任何冲突处取**更严格**的一方。
> 放在文件前部是**故意的**：只有前缀真正进入上下文 —— 长驻规则留在本文件，逐批历史与领域规格一律在 `docs/agent/AGENTS-full.md` 按需读取（索引见文末）。

### A. A 方案：主 Agent 的请求数 / 上下文硬指标（省额度）

**依据**：成本主要来自**主线程重复上下文**（每多一次工具往返 ≈ 把整份上下文再送一遍），子代理只承担一次性工作 ⇒ 硬指标针对「主 Agent 的动作数」，不针对「思考」。

1. **硬指标：主 Agent 每个用户回合的请求数 ≤ 6** —— 多一次工具往返 ≈ 把整份主上下文再送一遍。
2. **主 Agent 除「写计划 / 派活 / 验收 / 提交」外不得亲自执行任何动作**：`bash` / `python` / `read` / `grep`、
   跑 `gradlew`、跑 `bash scripts/test/win/mt.sh`、`git` 取证命令、"我再验一遍" **一律不执行** ——
   扩展为**不亲自跑任何命令**（要证据就派子代理，验收只看它回报的产物）。
3. **一次派发 + 一次等待**：`wait_agent` 用长超时（≥600s）一次到位；**禁止轮询**（`list_agents` / `job_list` / 反复 `wait_agent` 探进度）
   —— 每次轮询 ≈ 一次主 Agent 全上下文请求。子代理（`subagent` / `subagent_fork`）完成由**运行时通知**，更不要自己轮询。
4. **验收只看产物**：文件路径 + 行号 + 命令输出片段 + 哈希/`git rev-parse --short`；不要求主 Agent 复算。
5. **上下文闸门**：主 Agent 会话 >15–20 回合或上下文 >25 万 tokens ⇒ 把 `plan.md` / `findings.md` 落盘（`work/` 或任务文档）后
   **新开会话**；长日志、整份源码、长表格不进主会话。
6. **子代理模型固定且只能用一个**（2026-10-22 用户裁决）：每次显式写 `provider: "deepseek-official"` + `model: "deepseek-flash"`（= DeepSeek-V4.1-Flash），**不得随意更改模型**；
   **没有例外**：不存在「深推理换更强 model」，也不得改用 `kimi-subscription` / `moonshotai-cn` 等其它已注册 provider 的 model（原「确需深推理才换更强的 model」与「其它模型仅作备用」两种口径一律作废）。
   `list_subagent_models` 仅用于核对注册表，**不得据此换模型**；该路由若失效（下架 / 报错 / 鉴权失败）⇒ **停下报用户**，禁止自行改派别的模型。

### B. 子代理职业指定 —— 每次派发**必须**写明

`subagent` / `subagent_fork`（以及 `spawn_teammate`）的 brief **第一句必须是职业声明**，句式统一为「**你是一位……**」+ 该职业的交付标准；
**禁止派发没有职业的裸任务**。派活通道只有 DSH 子智能体；复核另派一次性独立 subagent 并载 `review-agent` 技能（`dsh_code_review` 已于 2026-11-07 弃用；见本节 B-2）。

| 本仓任务类型 | 必须使用的职业开场 |
|---|---|
| 写 / 改模组代码（任一子项目） | 「你是一位专业的 Minecraft 模组开发者（`<neoforge-1.21.1 / forge-1.20.1 / neoforge-26.1.2>` / MC `<版本>`），精通 mixin 与本仓多线对等纪律；交付前必须 `./gradlew :<线>:classes` 编译通过并贴出命令输出」 |
| 跨线移植 | 「你是一位 Minecraft 跨加载器移植工程师，按 `docs/compat-*.md` 差异映射逐项落地，禁止整分支 merge，移植后必须逐项核对本线特有内容未被覆盖」 |
| 读文件 / 取证 / 摸清现状 | 「你是一位专注的项目文件分析员，只做只读取证，输出结论 + `文件:行号` 证据，不做任何修改」 |
| 语言表 / 文案 / 术语 | 「你是一位 Minecraft 本地化（i18n）工程师，精通 lang/JSON 结构与术语一致性」 |
| 构建 / CI / 部署 | 「你是一位 Java 构建与 CI 工程师，精通 Gradle 与 GitHub Actions」 |
| 崩溃 / 报错排查 | 「你是一位 JVM 崩溃排查工程师，按日志-复现-根因-证据链作业」 |
| 功能审查（第 7 条⑤⑦） | 「你是一位独立功能审查员，按需求逐字对账 + 静态取证 + 守门脚本，逐条给 SUPPORTED / REFUTED + 逐字证据」 |
| CHANGELOG / 文档 / 手册 | 「你是一位技术文档工程师，与代码与提交事实逐字对账」 |
| 资源 / 模型 / Patchouli 手册 | 「你是一位 Minecraft 资源包与手册工程师，精通 JSON 结构与 texture/model 引用一致性」 |

**免人设句（2026-10-22 用户裁决，必须带）**：brief 里除职业声明外，必须原文加一句「**不要使用任何人设 / 角色扮演 / 语气修饰 / 昵称自称，按你的职业身份以中性技术口吻输出**」；**审查 / 取证类任务一律用全新上下文的 `subagent`**（`subagent_fork` 会继承主会话里带人设的对话；**复核同列**，复核一律用一次性独立 subagent 并载 `review-agent` 技能（`dsh_code_review` 已弃用））。子代理回报出现自称、卖萌、情绪表演即判**不合规**，要求重发中性版；**不得把带情绪的段落当作证据**。规则正本 = 红线区〈子代理与测试环境硬规则〉第 8 条。

**职业声明的三个作用**（派发时必须体现）：① **约束动作边界**（分析员只读不写、开发者必须编译取证、审查员不得改文件）；
② **约束质量标准**（把判据命令写进 brief）；③ **模型固定、不参与选型**（一律 `deepseek-official/deepseek-flash`；机械活与深推理用同一个模型，不得换）。

### B-2. 派活与复核只能走 DSH 自己的工具（2026-10-22 用户裁决）

**口径**：DSH 会话里**唯一**的派活通道 = DSH 自带子智能体，复核 = 一次性独立 `subagent` + `review-agent` 技能（`dsh_code_review` 已于 2026-11-07 弃用）。主 Agent 分工：**识别需求 → 分配工作 → 验收成果**；Subagent 只负责干活与回报。

| 场景 | 用什么 | 关键约束 |
|---|---|---|
| 一次性、可独立验收的活（写码 / 取证 / 移植 / 审查） | `subagent` | **全新 context，看不到本会话** ⇒ brief 必须完全自包含（目标 + 路径 + 判据命令 + 交付格式）；派发即返回 `subagentId`，结果由子代理 `send_message` 回报 |
| 接续本会话上下文的任务（续写、二次核查；**复核不算**，见下一行） | `subagent_fork` | 继承本会话**已完成回合**（不含当前进行中的这一轮）⇒ 不必重复背景，但**新事实仍需写清** |
| 需要多人并行 / 长期角色（跨文件、跨模块、互斥写作用域） | `spawn_teammate`（Team Lead 专属）+ 共享任务板 `team_task_*` | 每个 teammate 的 `write_scopes` 必须**互不重叠**；用 `send_message` 中途改需求，`wait_agent` 长超时一次到位，`interrupt_agent` 止血 |
| 复核（二次验证） | `subagent` + `review-agent` 技能 | 2026-11-07 起：一次性独立 subagent（`dsh_code_review` 已弃用），见〈二次验证规范〉 |

**纪律（与 A 方案并用）**：① 一次派发只做一件事、只给一个编译目标；② brief 缺项时子代理只能自行决定 ⇒ 宁可多写 3 行判据，也不要事后返工；③ 子代理回报「没收到任务 / 需要澄清」时用 `send_message` 补一次，**最多重试 1 次**，仍失败**如实上报用户**，禁止在主会话反复重派；④ 验收只看产物（文件 + 行号 + 命令输出片段 + `git rev-parse --short`），不看子代理的自述。

**跨宿主分工与互斥**依根 `AGENTS.md` 的共同规则执行，冲突记录流程见 `docs/agent/AGENT-SPLIT.md`。

### C. 交接文档用法

接手时先核对分支、HEAD、改动、版本与发布状态。参阅 `docs/agent/PROJECT-REFERENCE.md` 和 `KNOWN-ISSUES.md`。收尾更新本轮已核实结论、遗留问题与可复现依据，不代填其他宿主结果。历史交接按 Git 提交回查。

> **本文件的定位（2026-10-16 拆分；2026-10-24 迁入本文件）**
> - **本文件 = DSH 的规则正本**：每次必读的红线 + DSH 专用工作方式（环境口径 / 下沉判定 / 委派 / 交接）。
> - **现行领域规范** 见 `docs/agent/AGENTS-full.md`，引用章节时按当前标题定位。
> - **定位命令**：`grep -n '^#' docs/agent/AGENTS-full.md`；标题 + 行号总表见 `docs/agent/AGENTS-TOC.md`。
> - **派活必须带规则**：子代理看不到本文件 ⇒ brief 里要写清区间（`docs/agent/AGENTS-full.md` L<a>–L<b>，行号查 `AGENTS-TOC.md`）。
> - **交叉引用口径**：其它文件（脚本 / README / TESTING-SPEC 等）里写的「见 AGENTS.md〈X〉」，一律改到 `docs/agent/AGENTS-full.md` 里**按标题名检索**；标题文字未做任何改动。
> - **自检**　执行 `python -B docs/agent/verify-split.py --strict`，核对现行红线区、宿主分派、索引引用和体量。

## 🎌 立牌 / 物品英日命名规则（2026-10-26 用户裁决，按 `docs/agent/AGENTS-TOC.md` 查找同名章节）

**一句话**：立牌 id 全是角色人名 ⇒ EN / JA 名字一律取官方 wiki 的角色名，**禁止机翻中文职称**；zh 侧保持游戏内职称式命名、不动。

1. **EN = `<wiki 英文页名> Sign`**（`Jill` ⇒ `Jill Sign`、`Nancy Lu` ⇒ `Nancy Lu Sign`）；**JA = `<wiki nameJapanese>のスタンド`**（`ジルのスタンド`）。
2. **wiki 无条目 ⇒ 用 id 的人名，不机翻**；唯一例外：本模组自制形象 `deepseek` = `Big Fat Fish Sign` / `大食い魚のスタンド`。
3. **先改权威表，再改 lang**：`tools/sign_display_names.json` 是立牌命名的唯一事实源（36 条，字段 `id` / `zh` / `en` / `ja` / `wiki_page` / `note`，可选 `lines` 限定已实装该立牌的分支）；同一角色名在 `item.*` / `tooltip.*` / `msg.*` / `astral_dice.guide.entry.*` 里都有复述，散文指代（`the Astrologer gains`、`怪力乱神が…`）也要换成人名。既有专名（`Ninja Star` / `Ninja Combo` / `Healing Slime` / `Legendary Merchant` / 泛指的 `Boss`）不动。
4. **数据源与拉取**：`https://astralparty.miraheze.org/w/api.php?action=parse&page=<英文页名>&prop=wikitext&format=json&formatversion=2` ⇒ `parse.title` = EN 名、wikitext 里的 `nameJapanese` = JA 名；拉取/校验一律用 `python tools/sign_names_from_wiki.py`（`--write` 写回表，`--proxy http://127.0.0.1:7897` 走代理）。`wiki.biligame.com/starengine` 只作中文校核，非首页请求返回反爬 HTML，**不能**当数据源。
5. **门禁**：`python tools/verify_sign_display_names.py` ⇒ 必须 `GATE: PASS`（三条加载器线各 43 个 `item.astral_dice.<id>_sign`（含 `blank_sign`） 与权威表逐字一致 + 无 `<旧职称> Sign` 残留 + JA 无 `超天酱/地雷女/怪力乱神/蛟龍` + 结构性检查：EN 任意 `<Name> Sign`、JA 任意 `<Name>のスタンド` 的名字必须是表内人名后缀，专抓黑名单外的新机翻名）。
6. **新增立牌时**：按 id 找 wiki 页 → 写进权威表 → 改三条加载器线的 `en_us.json` / `ja_jp.json`（某线尚未实装时给表项加 `lines` 限定，避免门禁按「表缺键」判失败）→ 跑门禁 → 再提交。

> ✅ **执行口径**：下方红线区整块来自 `docs/agent/AGENTS-full.md` L2–L71（受 `docs/agent/verify-split.py` 项 1b 的**逐字比对**约束）。其中〈命令执行规范（Shell）〉已于 **2026-11-04 用户裁决**随本文件一起改写为『**只允许 `ops_bash` + bash（MSYS2 / git bash）+ python**』口径，旧的原生 shell 条款**已全部删除**；若与本节〈⚙️ 环境与工具链口径〉仍有出入，以本节为准并即时订正（两边应逐字一致）。

## 📍 生效红线区 —— 原文逐字（`docs/agent/AGENTS-full.md` L2–L71；原文 H1 由本文件 H1 取代）

> **开发范围**包括 `forge-1.20.1`、`neoforge-1.21.1` 和 `neoforge-26.1.2`。新功能、修复、平衡和文案保持三线一致。平台差异逐条登记到 `KNOWN-ISSUES.md`。默认只做本地提交，实机、部署、推送和发布均遵守根 `AGENTS.md`。**② tag 与 Release 命名红线（强制）**：GitHub Release 的 tag **只按 mod 版本**创建（例 `1.6.4`、`1.5.0-rc.1`）—— **禁止**按游戏平台建 tag、禁止 `v` 前缀、禁止 `+加载器` 后缀；**同一版本的三线 jar 放进同一个 Release**；带 `-rc` / `-pre` / `-alpha` / `-beta` 的版本一律标 prerelease、不占 latest。**③ 发布时序红线（2026-11-02 用户裁决，强制）**：**未经详细测试（含实机冒烟）的版本一律不得作为发布版本**；固定顺序为「构建 → 本地详细测试 / 实机冒烟取证 → 审核项全过 → 才允许 push / tag / Release / CurseForge 上传」。

## 发布流程硬规则（2026-11-02 用户裁决，强制）

- **没有详细测试就没有发布版本**：构建成功不等于可发布。任何版本对外分发前必须完成本地详细测试与**实机冒烟**取证（进世界、mod 清单与版本号、版本门行、关键功能日志/截图），证据缺失即视为未测试。
- **发布动作必须是最后一步**：固定顺序 = 构建 → 本地详细测试 → 实机冒烟取证 → 审核项全过 → 才允许 push / tag / GitHub Release / CurseForge 上传。禁止「先上传再补测」「边测边发」。
- **覆盖全部渠道**：GitHub Release、CurseForge、任何对外分发点一视同仁；构建产物本地生成不算发布。
- **违规处置**：若发现已在测试结论齐全之前发布 ⇒ 立即下架/归档该件并登记在案，不得用「后续补测通过」掩盖已发生的越序发布。
- **发布前须取得用户许可**：测试与实机取证完成后先汇报证据，**由用户明确点头后**才执行 push / tag / Release / CurseForge；用户已撤回的发布件不得自行重新上传。
- **CF 站点显示名与 changelog 口径**：上传件的显示名一律 `Astral Dice <版本> (<加载器> <MC>)`（`NeoForge` / `Forge`）；小版本更新（补丁 / hotfix / 预发布）不在 CF 写 changelog，只有主线版本 `X.Y.0` 才附带。

项目基线（以各线 `gradle.properties` 实读为准；以下为 2026-12-19 快照）：
- 基准线子项目 `neoforge-1.21.1`：MC 1.21.1 / NeoForge 21.1.268 / Java 21 / ModDevGradle（`net.neoforged.moddev` 2.0.141）
- 子项目 `forge-1.20.1`：MC 1.20.1 / Forge 1.20.1-47.1.47 / Java 17 / ModDevGradle LegacyForge（`net.neoforged.moddev.legacyforge` 2.0.144）
- 子项目 `neoforge-26.1.2`：MC 26.1.2 / NeoForge 26.1.2.130 / Java 25 / ModDevGradle（`net.neoforged.moddev` 2.0.147）；适配差异见 `docs/compat-26.1.2-neoforge.md`
- 两条 NeoForge 线均保留 FFAPI 的战利品兼容，回归时对照启动和数据重载结果。
- Base package/group：`com.merlinkitsune.astral_dice`；产物名 `astral_dice-<版本>.jar`，版本号带平台后缀（`+forge_1.20.1` / `+neoforge_1.21.1` / `+neoforge_26.1.2`）。

When extending this workspace:
- Prefer editing existing Gradle configuration before creating new files.
- Keep Forge/NeoForge and Minecraft version properties synchronized in each subproject's `gradle.properties` and `build.gradle`.
- New external Java libraries belong in the affected subproject's `dependencies` block; third-party **mod** dependencies must use **Curse Maven** (`curse.maven:`) or **Modrinth Maven** (`maven.modrinth:`), never local jars (`fileTree`/`files`).
- Reuse the existing MDK-style structure and keep mod metadata generation and resource declarations intact.

## 工作树与路径纪律（多 worktree 仓库）— 必须遵守

1. **分支归属纪律（禁止镜像 / 回填）**：任务属于哪个分支就**只在那个工作树的磁盘路径**上处理。
   - 开发线工作树为 `D:/MCProject/astral_dice_multiloader-next`（`multi-dev-next`），主线发布工作树为 `D:/MCProject/astral_dice_multiloader`（`multi-main`）；两棵树独立维护、各自归集产物。
   - 跨树核验一律带 `-C <工作树绝对路径>`，不依赖进程 cwd。发现 `models/` / `images/` / `sound/` 或他人未提交改动时按根 `AGENTS.md` 第 4 条停手报告。
2. **相对路径陷阱**：跨工作树写文件一律使用绝对路径，或先确认进程 cwd 就是目标工作树；收尾时核对未误改另一棵工作树。

## 二次验证规范（Independent Second-Pass Verification）— 必须遵守

任何非平凡改动（代码 / 资源 / 跨线移植 / 发布动作 / 结论型交付）收尾前必须经过**独立二次验证**，禁止仅凭编写者自述验收。

- **各宿主执行方**：DSH 见 `docs/agent/AGENTS-dsh.md`（一次性独立 `subagent` + `review-agent` 技能，`dsh_code_review` 已弃用）；Codex 见 `docs/agent/AGENTS-codex.md`（内建 Agent Review）；Gemini 见 `docs/agent/AGENTS-gemini.md`（第二开发者独立验证与测试结论）。
- **通用原则**：① brief / 审查范围必须自包含，不把「已经改好 / 已通过」当事实喂给审查方；② 逐条挂原始证据（命令 + 输出片段 + `文件:行号`），优先找反例与漏改线；③ 明确列出「不一致 / 无法判定 / 未覆盖」三类项；④ 主会话须逐条回应发现项，认同即修、不认同给反证；⑤ **机器判据**（`scripts/verify/**`、`tools/audit_*.py`、`tools/check_lang_sync.py` 等）与**独立审查**两层互补，不得互相替代。

## 测试环境与并发硬规则 — 必须遵守

1. **测试与演示一律使用非亡灵生物**：游戏内实机测试、连拍演示、探针靶子不得用僵尸等亡灵生物，一律改用非亡灵生物（如 `minecraft:pillager`、`minecraft:cow`），以免治疗 / 伤害反转污染判据。
2. **测试流程结束后必须关闭测试用游戏实例**：使用 `bash scripts/test/win/mt.sh --version <线> --phase stop --purge-saves`（只打印 `MT_STOP: PENDING pid=…` 时由宿主终止本轮测试 PID，再复跑 `stop` 确认输出 `MT_STOP: OK`），清理本轮临时探针，报告贴 `git status --short -uall`。
3. **实机验证必须由用户明确下达**：默认只做静态取证、编译与守门脚本；未实机的欠账如实登记。
4. **改动后旧实机证据一律作废，先停旧实例再测新构建**：任何代码或资源改动落地后，旧日志与截图立即失效，禁止在运行中的旧实例上叠加新构建。
5. **单文件单写者 + 实机测试互斥**：同一时刻一个文件只能有一个写者；测试台端口 `25585`（AutoJS）/ `25565`（游戏）与 `run/<子项目名>` 互斥，发现其他实机任务占用必须搁置并立即上报用户，不等待、不抢端口。
6. **实机存档一律超平坦**：必须为 `level-type=flat` / `generator=minecraft:flat`。Windows 启动前校验 `python scripts/test/mt_env.py world --verify --version <线>`（非超平坦以 `MT_WORLD: BLOCKED` 退出码 11 拒绝）；建图用 `bash scripts/test/win/mt.sh --version <线> --phase world`，完成后先停生成服务端释放 `25565` 再启动客户端。
7. **子代理协作细节按宿主规则执行**：DSH 专属的「单任务子代理 / 模型固定 / 屏蔽人格注入」见 `docs/agent/AGENTS-dsh.md`；Kimi 见 `docs/agent/AGENTS-kimi.md`。

## 命令执行规范（Shell）— 必须遵守（2026-12-19 统一口径）

- **默认 Shell 为 Git Bash**：Windows 下默认通过 `PATH` 调用 `bash`（MSYS / Git Bash），Linux 下使用系统 `bash`。命令写成 POSIX 形态（`./gradlew :<线>:<task>`、`bash scripts/test/win/mt.sh …`、`python -B tools/xxx.py`、`git -C <工作树> …`）。
- **PowerShell 限制口径（统一）**：**严禁使用 Windows PowerShell 5.1（`powershell` / `powershell.exe`）**及在其顶层编写 cmdlet / 语法。仅当确有必要运行 PowerShell 脚本（如 `.ps1`）时，允许通过 `PATH` 调用 **`pwsh`（PowerShell 7+）**，例如 `pwsh -NoProfile -File path/to/script.ps1`。
- **多行 / 复杂命令先落盘再跑**：含双引号、`$` 展开或多行逻辑的命令先写成 `.sh` / `.py` 脚本执行（放临时/scratch 目录，不污染仓库）。
- **解释器一律裸名走 `PATH`**：`bash`、`python`、`python3`、`node`、`pwsh` 不硬编码安装路径；Python 脚本优先仅依赖标准库。
- **双击启动件只作启动**：`gradlew.bat` / `run/Start-<线>.bat` 仅保留给用户手工双击；命令行启动走 `./gradlew :<线>:runClient`。
- **命令失败先看首条因果错误**（`BUILD FAILED` 之前的 `Caused by:` / `error:` 行）。
- **DSH 宿主专属通道**：DSH 在 Windows 上使用 `ops_bash` 与 `mcp__wincu__windows_computer_use_*`，详见 `docs/agent/AGENTS-dsh.md`。其他宿主使用各自登记的终端与工具通道。

## Git 代理规范（Git Proxy）— 必须遵守

访问远程 Git 仓库（fetch / pull / push / clone）必须经本地代理服务器 `http://127.0.0.1:7897`（原生 Linux TUN 全局接管环境除外，见 `docs/agent/AGENTS-dsh-linux.md`）：

```bash
git config http.proxy http://127.0.0.1:7897
git config https.proxy http://127.0.0.1:7897
```

- 代理失败时先检查 Clash / `127.0.0.1:7897`，不要绕过代理直连 GitHub。
- **默认不执行 `git push` / 打 `tag` / 发布**；本地提交按根 `AGENTS.md` 第 3 / 8 条「早提交、勤提交」执行。

<!-- END 生效红线区（原文逐字，AGENTS-full.md L2–L71） -->

## 上下文压缩（billion-context）— 必须遵守（2026-11-12 用户裁决）

- **禁止调用 DSH 自带的压缩工具**：`tools.compress` / 原生 `compress` 一律不得使用。本会话反复出现的 `PTC-X001`（`Compression REFUSED: ... requireNudge / requireRecommendation`）就是走错通道的直接证据；不要为了消掉压缩提示而重试自带 `compress`。
- 需要压缩时**只走 billion-context 代理**：
  1. `GET http://127.0.0.1:18789/__bili/plugin/status?fallback=latest` 取当前 `conversationId` 与 `compressibleRanges`（端口以 `BILLION_CONTEXT_PROXY` 为准，默认 18789）；
  2. `POST http://127.0.0.1:18789/__bili/plugin/tool`，body 为 `{ conversationId, tool: "compress", args: { content } }`；
  3. `content` 每个块只用 status 返回的**当前** ref 作头，旧 ref / 历史 nudge ref 一律不用。
- 成功判据：`outcome="applied"` 且 `blocksCreated >= 1`；失败先重读 status，不重试旧 ref，也不改走 DSH 自带 `compress`。
- 压缩不是任务推进的前提：代理拒绝或端口不可用时，继续正常干活，不反复调用压缩工具。

## ✅ 提交纪律（2026-11-07 用户裁决，必须遵守）

- **早提交、勤提交**：每完成一个可独立验证的改动单元（功能 / 修复 / 文档 / 规则 / 版本号），**立即本地提交**，不得把多轮改动堆在工作树里等批量提交。
- 一个提交只做一个可描述、可回滚的变更；提交信息必须如实写清改动面（哪些线 / 哪些行为）与验证读数，不得把互不相关的改动塞进同一提交。
- 改动单元完成后若仍需等实机或用户裁决，**先提交当前可编译状态**，再单独记录「待验项」，不得以「还没测完」为由长期不提交。
- 仍然 **默认不 `git push`**（见红线区末条）：本地提交是纪律，推送仍需用户明确要求且经代理 `http://127.0.0.1:7897`。

## 📇 规则索引

按 [标题索引](AGENTS-TOC.md) 定位 [完整规范](AGENTS-full.md)。修改章节后重新生成索引并检查红线一致性。
