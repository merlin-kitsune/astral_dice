# Agent Instructions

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

- **各宿主执行方**：DSH 见 `docs/agent/AGENTS-dsh.md`（一次性独立 `subagent` + `review-agent` 技能，`dsh_code_review` 已弃用）；Codex 见 `docs/agent/AGENTS-codex.md`（内建 Agent Review）；Gemini 见 `GEMINI.md`（第二开发者独立验证与测试结论）。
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

## StarEngine / AstralDiceApi 强制 API 规范 — 必须遵守

本节统一「主模组 ↔ StarEngine ↔ 附属模组 / KubeJS」的内容注册与查询入口。旧文档里的 `starengine_lib` 命名与直接写 StarEngine 注册表的写法视为历史，不得复制。

### 1. 唯一公开入口
- 对外公开门面为 StarEngine 仓的 `com.merlinkitsune.starengine.api.astral.AstralDiceApi`（`D:/MCProject/starengine/common/src/main/java/com/merlinkitsune/starengine/api/astral/AstralDiceApi.java`）。2.0.0-pre.2 随从、真实库存及终端研究的公开入口、注册示例和服务端权限边界见[接入说明](../features/companion-and-research-api.md)。
- 主模组侧实现为 `common/src/main/java/com/merlinkitsune/astral_dice/apiimpl/AstralDiceServiceImpl.java`；三条线入口先安装 `AstralDicePlatforms`，再向 `AstralDiceApi` 安装 `AstralDiceServiceImpl`。
- 附属模组、KubeJS、数据包脚本、新功能代码**只能**调用 `AstralDiceApi` 的公开静态方法；**禁止**直接调用内部注册表 `Signs` / `Chips` / `WalletRegistry` / `DamageHooks` / `CombatStatHooks` 的注册方法或绕过门面写入。
- StarEngine 的描述符、枚举与回调接口（`api.astral.*`）可作为参数 / 返回类型使用；允许使用类型不等于允许绕过门面注册。
- 主模组内部实现层（`DiceTierRegistry`、`DamageBridge` 等）仅供主模组内部对接，不是第二公开入口。

### 2. 内容注册与查询矩阵

查询入口返回内容快照，返回后不受后续注册影响。

| 需求 | 方法 | 行为 / 约束 |
|---|---|---|
| 注册可玩骰子 | `registerDiceTierView(String id, Supplier<Item> item, int cardSlots, IntUnaryOperator chipSlots)` | 绑定实际物品，筹码栏函数返回该星级的绝对栏位数。 |
| 查询骰子 | `diceTierView(String id)` / `diceTierViews()` / `diceTierIds()` | 统一读取可玩骰子注册表，视图通过 `chipSlotsAt(star)` 查询栏位。 |
| 注册立牌 | `registerSign(String id, String school, int activeCooldownTicks)` | 写 StarEngine `Signs`，返回 `SignDescriptor`；内置立牌 `school` 统一 `generic`。 |
| 查询立牌 | `sign(String id)` / `signs()` / `signIds()` | 读 `Signs` 快照。 |
| 注册筹码 | `registerChip(String id, ChipSchool school, ChipCategory category, int price, int weight)` | 写 StarEngine `Chips`，返回 `ChipDescriptor`。 |
| 查询筹码 | `chip(String id)` / `chips()` / `chipIds()` | 读 `Chips` 快照。 |
| 查询 / 冻结内容 | `isContentFrozen()` / `freezeContent()` | 仅主模组在服务器启动后冻结；冻结后写入抛 `IllegalStateException`。 |

### 3. 钱包矩阵

钱包是**服务端权威状态**：KubeJS 仅在 server scripts 暴露这些入口。

| 需求 | 方法 | 行为 / 约束 |
|---|---|---|
| 注册钱包 | `registerWallet(String id, Predicate<LivingEntity> matches, EntityWallet wallet)` | 写 `WalletRegistry`；玩家始终解析到 `PlayerWallet`，无需注册。 |
| 查询可用 / 余额 | `walletAvailable` / `walletBalance` / `walletHasBalance` | 无钱包或实体为 `null` 时不可用 / 余额 `0`；`amount < 0` 返回 `false`。 |
| 存入 / 取出 | `walletDeposit` / `walletWithdraw` | 金额必须为正。 |
| 转账 | `walletTransfer(from, to, amount)` | 非原子：先取后存，存入失败时尽力退回并记录日志。 |

### 4. 伤害链与战斗属性矩阵

三线由 `AstralDiceServiceImpl` 将伤害和属性钩子接到 StarEngine。

- **伤害阶段**：`INCOMING`（护甲前，可取消 / 改原始值）、`AFTER_ARMOR`（护甲后）、`POST`（通知；改 `amount` 不影响已落地伤害）、`DEATH`（可取消死亡）；优先级越大越先执行，非 `PASS` 短路。
- **伤害分类**按命中结果匹配 `DICE_MELEE / MELEE / RANGED / GUN / EXPLOSION / MAGIC / EXTERNAL_MAGIC / SKILL / COUNTER / OTHER`。仅传伤害源查询时无法区分依赖攻防双方的骰战判定。
- **属性阶段**：`BASE` / `ADDITIVE` / `MULTIPLICATIVE` / `FINAL`，仅挂在**骰战（近战）**结算里，钩子必须自行返回新数值；`CombatStatContext.display == true` 时不执行。

### 5. 生命周期与冻结
- **注册窗口**：模组构造 / `onCommonSetup` 至服务器启动完成前；内置内容在三线 `onCommonSetup` 调用 `BuiltinContent.register()`。
- **冻结点**见各线 `AstralDiceMod` 的 `AstralDiceApi.freezeContent()` 调用。
- **禁止提前冻结**：附属模组与脚本不得调用 `freezeContent()`；`/reload` 不能新增内容注册表条目，但伤害 / 属性钩子可在脚本重载时注销并重注册。

### 6. 骰子注册
- 通过 `registerDiceTierView` 绑定物品。主模组只维护一份 `DiceTierRegistry`，附属不直接写内部注册表。

### 7. 内置内容连接（2026-12-19 实读）
- `common/src/main/java/com/merlinkitsune/astral_dice/content/BuiltinContent.java` 当前登记 **42 个立牌**（排除材料 `blank_sign`，`ModItems` 共 43 个 `*_sign`）和 **81 个筹码**（排除材料 `blank_chip`，`ModItems` 共 82 个 `*_chip`）；`DiceTierRegistry` 为 **13 个骰面阶级**。
- `common/src/main/resources/data/astral_dice/astral_dice/shop/offers.json` 当前为 `chips=81`、`cards=23`。
- 新增 / 删除内置立牌或筹码时，必须同步 `ModItems`、`BuiltinContent`、`offers.json`（筹码）、`tools/sign_display_names.json`（立牌）及对应资料表并验证三线。

### 8. 命名、依赖与 KubeJS 附属契约
- 库名 **StarEngine**，开发仓 `D:/MCProject/starengine_next`（分支 `next`），包名 `com.merlinkitsune.starengine`；不得在新代码 / Gradle / 文档中新增 `starengine_lib`。
- **KubeJS 附属**位于 `D:/MCProject/astral_dice_kubejs`。Forge 1.20.1 与 NeoForge 1.21.1 均使用本平台的 StarEngine 公开 API 编译。主模组只作为运行时服务提供方。
- 变更公开 API 时，同步更新附属 `gradle.properties`、两线加载器依赖范围及 `AstralDiceBinding` 调用。只支持当前契约，不为旧版本保留别名、反射或动态代理。

### 9. 验证门
- **代码审查**：检索直接绕过门面的注册调用，确保只出现在主模组内部实现层；新代码不得新增 `starengine_lib`。
- **附属审查**：KubeJS 仅从 StarEngine 的公开 API 包引入类型，通过 `AstralDiceApi` 注册和查询。禁止导入主模组内部类。
- **构建与探针**：三线检查通过；涉及 KubeJS 附属时补跑附属仓两线构建，实机核验期望值随实际内置内容数量动态更新（当前基线 `signs=42;chips=81;diceTiers=13`）。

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

## Git 工作树核验

使用 `git worktree list`、`git branch --show-current` 和 `git rev-parse --verify HEAD` 核对目标。分支状态由 Git 读取，不能仅根据松散引用文件是否存在判断。

## Gradle 构建守护规则（Gradlew Watchdog）— 必须遵守

本项目 Gradle 存在已知现象：**任务执行完成后守护进程可能不自行退出**。代理执行构建时必须遵守：

1. `gradlew` 命令设合理超时（建议 60 秒起步，全量构建视冷热缓存适当放宽）。
2. 等待期内正常结束的，按退出码与输出判定结果。
3. **超过超时未退出**：先检查日志中的 `BUILD SUCCESS` / `BUILD FAILED` / `error:` 及目标产物时间戳，再决定是否 `./gradlew --stop` 或仅终止卡住的 Gradle wrapper / daemon 进程；禁止在未做「日志 + 产物」双重验证前直接判成败。
4. 常用构建入口（在仓库根目录执行）：
   - `./gradlew --no-configuration-cache --console=plain :forge-1.20.1:check :neoforge-1.21.1:check :neoforge-26.1.2:check` — 三线检查；
   - `./gradlew --no-configuration-cache --console=plain :forge-1.20.1:pushToRootBuild :neoforge-1.21.1:pushToRootBuild :neoforge-26.1.2:pushToRootBuild` — 仅归集本地生产 jar 到根 `build/libs/`（**注意**：直接执行 `:<线>:build` 会通过 `finalizedBy` 触发 `pushToDevRun` / `pushToGame`）。
5. **数据生成（`runData`）前必须移开 `run/<子项目名>/mods` 中的旧产物 jar**：旧 jar 会遮蔽刚编译的 dev 类，导致生成结果不变且不报错；`neoforge-26.1.2` 为两段式（`:runClientData` + `:runServerData`），还须移开探针运行时模组。
6. **`runData` JVM 写盘后不退出**：日志出现 `HashCache … written: N` 即产物已落盘；排查时用 `jps -lvm` 精确识别带 `fml.modFolders=` 的 datagen JVM 后终止，切勿误杀客户端或他人 Java 进程。
7. **datagen 增量差异核查**：提交前以 `git diff --name-only` / `git diff --numstat` 核对真实差异，无关文件逐个回退。
8. **`run/<子项目名>/mods` 与 `build/libs` 的 Forge jar 区分**：`forge-1.20.1` 的 `pushToDevRun` 推 `build/devlibs`（Mojmap dev jar），`pushToRootBuild` / `pushToGame` / CI 推 `build/libs` 的 `reobfJar`（SRG 生产 jar）；禁止互换来源。
9. **datagen 增量缓存 `**/.cache` 不得进产物**：`sourceSets.main.resources` 的 `exclude` 必须写成相对模式 `exclude("**/.cache")`，打包后核验 `jar tf <产物>.jar` 无 `.cache/` 条目。
10. **`fileHashes.lock` 占锁**：排查 `jps -lvm`，仅终止卡住的 Gradle wrapper / daemon，绝不误杀 Minecraft 客户端。


## 多版本子项目矩阵(Multi-Version Subproject Matrix)— 必须遵守

平台由子项目承载，见 `docs/multiloader-layout.md`。功能、修复、平衡和文案在三线同批维护。主线和开发线分别维护版本号。

| 子项目 | Minecraft | 加载器 | Java | 版本后缀 |
|---|---|---|---|---|
| `forge-1.20.1` | 1.20.1 | Forge | 17 | `+forge_1.20.1` |
| `neoforge-1.21.1` | 1.21.1 | NeoForge | 21 | `+neoforge_1.21.1` |
| `neoforge-26.1.2` | 26.1.2 | NeoForge | 25 | `+neoforge_26.1.2` |

各平台的版本号和依赖读取其 `gradle.properties` 及加载器元数据模板。接口差异见 `docs/compat-1.20.1-forge.md` 与 `docs/compat-26.1.2-neoforge.md`。
- 按用户指定范围逐项移植主线修复，核对目标版本实现及兼容差异。
- 第三方反射后端需按目标版本的实际发布包复核签名，兼顾依赖不存在和实际安装时的调用结果。

### StarEngine 版本与兼容性

- 开发工作树为 `D:/MCProject/astral_dice_multiloader-next`（`multi-dev-next`）和 `D:/MCProject/starengine_next`（`next`）。发布工作树分别使用 `multi-main` 和 `main`，两套产物独立归集。
- 两仓包含同名的三个加载器子项目。StarEngine 以 `com.merlinkitsune.starengine:starengine-<子项目名>:<lib_version>` 发布到本地 Maven。公开 API 的不兼容变更应在更新日志中说明，正式版按语义化版本规则升版。
- `starengine_version` 对应库的 `lib_version`。运行时依赖为独立必需前置，Forge 使用 `mandatory=true`，NeoForge 使用 `type="required"`。主线 2.0.0-pre.1 使用分段区间，支持 pre.1 起的 pre、rc 和 2.0.0 正式版。开发快照范围为 `[${starengine_version},27.2-alpha)`。
- 变更库版本时同步三线依赖和 CI 的库提交 SHA。重建并核对游戏版本、加载器、库版本、入口类和产物哈希。Forge 归集 `reobfJar`，NeoForge 归集 `jar`。库与主模组各自构建，最终把匹配的 JAR 放在对应开发树的 `build/libs`。
- CI 需要能检出库的固定提交。开发机本地构建不代表远程可检出，远程写入和部署仍遵守根 `AGENTS.md` 的授权规则。
### neoforge-26.1.2 关键差异速记(相对 neoforge-1.21.1)

完整清单见 `docs/compat-26.1.2-neoforge.md`;以下 5 条是**踩过坑、必须照做**的硬约束:

1. **物品注册必须走 `registerItem(name, props -> new XxxItem(props…))`(2026-09-16 实测)**:26.1.2 起 `Item` 构造器经 `Item.Properties#itemIdOrThrow` 推导默认描述 id,而 `DeferredRegister.Items#register(String, Supplier)` **不注入 id** ⇒ 旧写法(`ITEMS.register(name, () -> new X(new Item.Properties()…))`)会在注册阶段直接
   `NullPointerException: Item id not set` 让模组加载失败。属性链一律挂在传入的 `props` 上;也**不要**用 `XxxItem::new` 方法引用形式(构造器带额外参数时 `p -> …` 链会被逗号截断)。
2. **数据生成是两段式,且两条运行的 `--output` 必须不同(2026-09-16 实测)**:26.1.2 **没有** `data` 运行类型,只有 `runClientData`(`GatherDataEvent.Client` → `assets/` 物品模型)与 `runServerData`(`GatherDataEvent.Server` → `data/` 配方/进度)。原版 `HashCache#purgeStaleAndWrite()` 会**删除输出根下不属于本次运行 provider 的一切文件**,故共用输出目录时**后跑的那次会清空前一次的全部产物**(实测 246 个物品模型 / 217 个 data 文件被互删)。本仓库因此用**双输出根**:`src/generated/resources`(server)+ `src/generated/clientResources`(client),两者都作为 `sourceSets.main.resources.srcDir`。改动资源后必须
   `gradlew :neoforge-26.1.2:runClientData :neoforge-26.1.2:runServerData` **两个任务一起跑**,且**禁止**把两者指向同一 `--output`。
3. **`GatherDataEvent` 在 26.1.2 是抽象类**:监听器必须注册在 `GatherDataEvent.Client` / `GatherDataEvent.Server` 上;注册到抽象父类会让模组构造期直接失败(`Cannot register listeners for abstract class …`)。客户端 provider(继承原版 `net.minecraft.client.data.models.ModelProvider`)与服务端 provider **必须分属两个类**,客户端那个还要加 `@EventBusSubscriber(value = Dist.CLIENT, …)`(服务端数据生成运行的 classpath 不含客户端类)。
4. **`@EventBusSubscriber` 只剩 `value()`/`modid()`**(`bus = Bus.MOD` 已删除);`ExistingFileHelper`、NeoForge 的 `client.model.generators.ItemModelProvider`、Parchment 的 26.1.x 数据**均不存在**;原版 `ModelProvider` 对重复登记**抛异常**(1.21.1 侧 `ModItemModelProvider` 里 `STAR_COIN` 重复登记在旧 API 下被静默覆盖,26.1.2 已删重复行)。
5. **Mixin 目标字符串不受编译器保护**:每次换 26.1.2.x 小版本都要按 `docs/compat-26.1.2-neoforge.md` §3 逐条对目标版本源码复核(已发现 `PiglinAi#isWearingGold→isWearingSafeArmor`、`Gui#renderEffects→extractEffects`、`EffectRenderingInventoryScreen→EffectsInInventory`;`MerchantOffer` 复制构造仍在,无需改)。该线**已删除** NeoForge 伤害容器泄漏修复 mixin(26.1.2 上游已修),该线**无 Iron's Spells 'n Spellbooks 联动**(上游无 26.1.x 构建)。

7. **26.1.2 的 `items/*.json` 物品模型定义是硬需求**:1.21.4+ 起物品必须有模型定义文件 `assets/<ns>/items/<id>.json`(datagen 生成的 123 个由 `ModItemModelProvider` 负责);**非 `ModItems` 物品**(如帕秋莉手册 `astral_guide`)必须**手工**补一份 —— 缺失时客户端只在日志里留一行 `Missing item model for location …`,游戏照常运行,属「不崩但玩家可见」的静默回归(2026-09-17 实跑发现并修复)。
8. **Curios 15 的饰品栏尺寸只能经「槽位修饰符 → `update()`」改写,禁止直接 `getStacks().grow/shrink`(2026-09-17 实测崩服,必须遵守)**:1.21.1 用的是 `ICurioStacksHandler#grow/shrink`(由 `CurioStacksHandler` **同时**调整 `stacks` 与 `cosmeticStacks`);Curios 15 已把这两个方法从接口移除(只留在 `IDynamicStackHandler` 上),移植时若图省事写成
   `handler.getStacks().grow(n)`,**只改 `stackHandler`**,而 Curios 自身 tick 循环(`CuriosCommonEvents`,行 599)以 `getSlots()`(= `stackHandler` 尺寸)为循环上界、却**无保护地**读 `getCosmeticStacks().getStackInSlot(i)` ⇒ 两者不等时玩家每 tick 抛 `Slot 0 not in valid range - [0,0)` 并**崩服**(实测:装备 2★ 骰子使筹码栏 0→2 后立即崩);同一失配在**每次登录**还会让 `CurioInventory.loadInventoryConfiguration`(行 161/162,同样是 `getSlots()` 上界 + 读 cosmetic)抛同错,表现为 `Couldn't place player in world`、玩家弹回主菜单(工具链看着像 `MT_preflight-op: ERROR` 卡住),且**该存档此后每次登录都崩**——修代码救不回来,只能删 `saves/<world>/players/data/<uuid>.dat(.dat_old)`(26.1.2 玩家数据在 `players/data/`,不是旧版 `playerdata/`;地形与 `level.dat` 不动)。
   正确写法(`DiceCurioItem#applySlotCount`):`removeModifier(id)` → **`addPermanentModifier`**(new `AttributeModifier(id, target, Operation.ADD_VALUE)`;它内部先 `addTransientModifier`(会 `flagUpdate()`)再登记到 `persistentModifiers`)→ `handler.update()`(`CuriosCommonEvents` 同级的 `CurioStacksHandler#update()` 会按 `baseSize + Σ ADD_VALUE` 重算并调用私有 `resize()`,`resize()` 同步 `stacks`/`cosmeticStacks`/`renderHandler`/`activeStates`);**归零时也要保留 0 值修饰符**(移除后无修饰符可 `flagUpdate`,尺寸会停在旧值)。`getSlots()` 的取值只由 `baseSize + 修饰符` 决定,故**直接改 NBT/直接 grow 都会被下一次 `update()` 抹掉或造成失配**。用 permanent 而非 transient 的理由:存档里带 `PermanentModifiers`(`CurioStacksHandler#deserialize` 逐条 `addPermanentModifier`),登录第一刻槽数即目标值,不必等 `curioTick` 20 tick 补回、也不让登录迁移看到新旧槽数不一致。

9. **数据包格式随 26.1 变了三处(2026-09-17 实测,配方因此曾静默全灭)**:
   - **NeoForge 26.1.2 配方材料**。单一物品用字符串 `"minecraft:dirt"`，标签用 `"#c:ingots"`。多个可选物品可用字符串数组，如龙娘立牌的 `["minecraft:dragon_head", "minecraft:dragon_breath"]`。请通过 `Ingredient.of(...)` 与该线 datagen 生成，不能直接复制 1.21.1 的 `{"item":"…"}` 格式。检查生成数据、手写配方和生产包中的配方 ID，避免沿用旧版本的总数。
   - **`data/neoforge/loot_modifiers/global_loot_modifiers.json` 索引已废除**:26.1 的 `LootModifierManager` 是扫描目录的 `SimpleJsonResourceReloadListener`(FOLDER=`loot_modifiers`,类里**没有** `global_loot_modifiers`/`entries`/`replace` 字面量)⇒ 旧的索引文件会被**当成一个 GLM 去解析**并报 `No key type in MapLike[{"replace":false,"entries":[…]}]`。**必须删除该索引文件**,14 个 `data/astral_dice/loot_modifiers/*.json` 仍会被自动扫描加载。
   - **`minecraft:crafting_special_suspiciousstew` 序列化器已不存在**:26.1 把「特殊合成」全部数据化(vanilla 现以 `suspicious_stew_from_<花>` 的 shapeless 配方 + 结果组件 `minecraft:suspicious_stew_effects` 表达)⇒ 旧的 special 配方文件及其配方解锁 advancement 一并删除。
10. **26.1.2 新增「长矛」已纳入骰神赐福的近战武器判定(2026-09-17)**:26.1.2 新增 7 种长矛(木/石/铜/铁/金/钻石/下界合金),**没有独立物品类**,是 `Item.Properties#spear(...)` 参数化的普通 `Item`,故只能按 vanilla 物品标签 `net.minecraft.tags.ItemTags.SPEARS`(=`minecraft:spears`,7 项)判定;`DiceCombatEvents#isMeleeWeaponAttack` 现为「剑标签 + **长矛标签** + `AxeItem` + `MaceItem` + `TridentItem`」。用标签而非逐个 Item,可自动覆盖后续新增与其它模组的长矛。⚠️ 该判定只在 26.1.2 线存在(`ItemTags.SPEARS` 是 26.1.2 才有的常量),**不得**回移到 1.21.1/1.20.1 线。⛔ **本条描述的「白名单 = 剑/长矛标签 + `AxeItem`/`MaceItem`/`TridentItem` 类名」已三次作废**(2026-09-30 改黑名单 → 2026-10-03 一度改物品标签白名单 → 同日回退黑名单) —— 现行口径见下方「近战武器攻击判定…= **黑名单**」红线;此处仅保留「`ItemTags.SPEARS` 只在 26.1.2 存在」这一仍然成立的事实。
11. **StarEngine**。26.1.2 使用 `starengine-neoforge-26.1.2`，与另两条线同步更新库版本。
12. **gamerule 族的存放位置与命名随 26.1 全变(2026-09-19 实测,踩过一次假失败)**:① **键名一律 snake_case** —— `naturalRegeneration` → `natural_health_regeneration`、`keepInventory` → `keep_inventory`;`doFireTick` **已被删除**,火势改由整数规则 `fire_spread_radius_around_player`(置 **0** 即等价于旧的 `doFireTick=false`;原版 datafix `GameRuleRegistryFix` 就是这么折算的)表达。⇒ 旧名在 26.1.2 上被 Brigadier **静默拒绝**,`CARD-SELECTOR-26.1.2` 的 4 条 HP 基线断言因此假失败(`naturalRegeneration false` 未生效、自然回血照常,`FoodData` 的分数回血让血量出现 `17.3` 这类小数;修用例、产品未动,复跑后与 1.21.1 读数逐条相同);探针里凡执行该族的命令都按此映射(1.20.1/1.21.1 用 `doFireTick false`,26.1.2 用 `fire_spread_radius_around_player 0`)。② **存储位置**改为 `saves/<world>/data/minecraft/game_rules.dat`(gzip NBT,键带 `minecraft:` 前缀、布尔值是 **TAG_Byte** 0/1 而非旧版 TAG_String),**不再放在 `level.dat` 里**(26.1.2 的 file fix `LevelDatToSavedDataFileFix` 只认 `level.dat` 的 `game_rules` 键,不认旧版 `GameRules`)。⇒ 该线的环境写入一律走该文件(`mt_env（已删除）` 的 `Get/Read/Test/Set-MtGameRule*File` 系列;只有 26.1.2 分支会写它,另两线的 `level.dat` 路径与文案逐字不变),且**必须从真实文件读回复核**(读回通过才回显 `MT_WORLD: keepInventory 落地于 …game_rules.dat`),禁止「写进去再读自己刚写的数据」式的自我复核。引用 gamerule 读数时**必须写明观测时刻**——`mt_env world` 重建世界会把规则恢复默认。⚠️ 相关未决项:`AGENTS` 要求的 `mobGriefing=false` 目前**没有代码执行方**(详见 `TESTING-SPEC.md` 续 21),当前靠 2026-09-18 的 noai 硬闸门与本模组用例自带的取证前清理覆盖。

13. **原版类的包结构调整(2026-09-30 实测)**:26.1.2 把部分怪物类**拆进了子包** —— `Zombie` / `ZombifiedPiglin` / `Husk` / `Drowned` / `ZombieVillager` 位于 `net.minecraft.world.entity.monster.**zombie**`(1.21.1 是 `monster.Zombie`);`Piglin` / `PiglinBrute` / `AbstractPiglin` 仍在 `monster.piglin`,`EnderMan` 仍在 `monster`。⚠️ **另有 `WitherSkeleton` 位于 `monster.**skeleton**`**(1.21.1 / 1.20.1 均为 `monster.WitherSkeleton`)—— 与 zombie 拆包同类,2026-09-30 引入「凋灵骷髅 5% 掉星盘」档位时实测踩到;`Ghast` / `Guardian` / `ElderGuardian` 各线均仍在 `monster`。照抄 1.21.1 的 import 会以「找不到符号」编译失败(实测 `event/LootInjectionHandler` 引入僵尸猪灵/猪灵判定,以及其后引入凋灵骷髅判定时两度踩到)。


> Curios 15 与平台差异见 `docs/compat-26.1.2-neoforge.md`。

## 版本优先级与跨线移植纪律

### 一、开发与交付范围

| 优先级 | 子项目 | 更新时序 | 一致性要求 |
|---|---|---|---|
| **P0 最高** | `forge-1.20.1` · `neoforge-1.21.1`（**基准线**） · `neoforge-26.1.2` | 任何功能 / 修复 / 平衡 / 文案改动**先落这三条线**；三线同处一个提交批次 | 三者必须**功能一致**（逐项对等）；差异只能来自第二节「三类合理差异」，且**必须逐条登记** |

- **基准线 = `neoforge-1.21.1`**：一切功能面的差异判定以它为基准。`forge-1.20.1` 与 `neoforge-26.1.2` 是 P0 同侪（功能面与基准线一致，MC 版本差异另计）。
- `forge-1.20.1` 是向下移植，`neoforge-26.1.2` 是向上移植。
- **P0 内部的落地时序**：以 `neoforge-1.21.1` 为语义基准先实现并复核，确认无误后移植至 `forge-1.20.1` 与 `neoforge-26.1.2` 并逐线复核，三线同批交付对等（DSH 的子代理派活流程见 `docs/agent/AGENTS-dsh.md`；Codex / Gemini 协作流程分别见各自宿主文件）。

### 二、P0 内部允许的三类差异（其余一律要求对等）

| # | 类别 | 判据 | 示例 |
|---|---|---|---|
| ① | **游戏版本差异** | MC 版本存废的原版 API / 物品 / 效果 | `MaceItem` / `Items.MACE`（1.21 新增）；`MobEffects.{WIND_CHARGED,WEAVING,OOZING,INFESTED,RAID_OMEN,TRIAL_OMEN}`（1.21 新增）；`ItemTags.SPEARS`（26.1.2 才有） |
| ② | **平台差异** | Forge 和 NeoForge 的事件、注册和数据组件 API 不同，按各版本 API 适配并保持行为一致。 |
| ③ | **联动模组本身差异** | 某线装 / 未装某模组，或其注册名不同 | 1.20.1 神秘遗物注册名 = `enigmaticlegacy:` 而非 `enigmaticlegacyplus:`；26.1.2 无 Iron's Spells |

### 三、联动口径

- **平台不存在该模组 ⇒ 该线该联动整体移除**（数据包、lang 键、手册条目、伤害类型 key、tooltip 分支一并删除）：
  - `neoforge-26.1.2`：**Iron's Spells 'n Spellbooks 与神秘遗物+（`enigmaticlegacyplus`）均已移除；GeckoLib 自 2026-11-03 起已 vendor 进 StarEngine，三线不再声明独立前置**（2026-10-04 二次清理，口径无例外）；
- **平台存在的模组联动一律保留**：`patchouli` / `waystones` / `curios`（P0 三线）/ `bountiful`/ **Modern UI**（**各线均已适配**：Forge 1.20.1 与 NeoForge 1.21.1 走 `RenderTooltipEvent.Color` 方案；26.1.2 平台只提供 `RenderTooltipEvent.Texture`、无颜色事件 ⇒ 改为对接 Modern UI 自身的 `TooltipRenderer#sStrokeColor`，见 `client/ModernUITooltipCompat`）。

### 四、逐项对照清单（移植作业索引）

| 线 | 优先级 | 功能差异清单 | 平台独有待解决问题清单 |
|---|---|---|---|
| `neoforge-1.21.1` | P0（基准） | 三线公共实现和平台适配 | `KNOWN-ISSUES.md` |
| `forge-1.20.1` | P0 | `docs/compat-1.20.1-forge.md` | `KNOWN-ISSUES.md` |
| `neoforge-26.1.2` | P0 | `docs/compat-26.1.2-neoforge.md` | `KNOWN-ISSUES.md` |
> 移植时逐线核对调用点、资源与构建结果。尚未解决的跨线差异记入 `KNOWN-ISSUES.md`。

### 五、平台范围

Forge 1.20.1、NeoForge 1.21.1 和 NeoForge 26.1.2 同属开发与交付范围。FFAPI 兼容仅面向两条 NeoForge 线。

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
  重生与 `onEquip` **必须**引用。期望守门结果为 `GATE: PASS`）。
  2026-10-05 扩散伤害批次 → 新增守门 **`tools/verify_aoe_spread_invariants.py`**
  （A1 各线 `onLivingDamagePre` 的内部窗口早退在位 / A2 旧布尔 `aoeProcessing` 已彻底退役 /
  A3 六处扩散点（`DiceCombatEvents` 2、`LivingPageImpact` 1、`OrbitalBombardmentManager` 1、
  `SherryThrowManager` 1、`ShootingStarManager` 1、`SpellDamageRegistry` 2）的 `beginAoe()` 计数与配对 /
  A4 扩散伤害不得使用会重入法伤链或骰战的类型;
  A5 每处 `beginAoe();` 的下一行必须是 `try {`。⚠️ **A4 必须分「文件级 / 窗口块级 / 直接实参级」三层** ——
  只查「直接实参」会漏掉「经局部变量传递」与「跨行调用（`ModDamageTypes\n  .foo(`）」两种形态,那是**永真门**
  （本轮实测踩到,五条反证现已全部有效）。
  ⚠️ 有些旧问题在现有调用路径上不可达。运行时验证无法覆盖的分支要配套源码检查，
  这类改动只能靠**静态守门**长期钉住、不能靠运行时读数证明 ⇒ 结案时**必须写明「哪一条读数有判别力、哪一条只是结构性成立」**。

## 模组依赖添加规则(统一口径,1.20.1 + 1.21.1)— 必须遵守

**来源只剩两个**:任何第三方**模组**依赖必须经 **Curse Maven**(`https://www.cursemaven.com` → `curse.maven:<slug>-<projectId>:<fileId>`)
或 **Modrinth Maven**(`https://api.modrinth.com/maven` → `maven.modrinth:<slug>:<versionId>`)获取,且这两个仓库必须在
**各线各自的 `build.gradle`** 里声明(发布线 `forge-1.20.1` / `neoforge-1.21.1` 与 `neoforge-26.1.2` 均已声明;Gradle 的项目级仓库是累加的,同一文件内不得重复声明)。
**禁止**用本地 jar(`fileTree`/`files`)、作者的官方 maven 或其它站点作为**模组**来源;**非模组库**(mixin / gson / guava / asm / sponge-mixin 等)不受此限。
**Gradle 侧同时强制(2026-09-17 用户要求)**:三个子项目的 `repositories` 均以 `exclusiveContent` 把 `curse.maven` / `maven.modrinth` 两个 group **独占**给这两个 Maven —— 其它任何仓库(含本地镜像 `.oss-basemod-repo`)都不得解析这两个 group,故模组坐标不可能从别处拿到;第三方模组 jar **一律不入库**(`base-mod-libs/`、`base-mod-compile-libs/` 等目录已写入 `.gitignore`)。

1. **坐标写全、版本钉死**:Curse 用 `<slug>-<projectId>:<fileId>`(fileId = CF 文件 id),Modrinth 用 `<slug>:<versionId>`(versionId 是 Modrinth 的版本 id,不是版本号字符串);**禁止** `latest.release`/`+` 之类浮动版本。
2. **同一模组跨线同源**（2026-12-19 实读 `build.gradle`）：`Curios` / `Patchouli` / `JEI` / `MezzConfig` / `Jade` / `Iron's Spellbooks` / `Collective` / `Superflat World No Slimes` / `FerriteCore` / `Carpet` / `Enigmatic Addons` / `Caelus` / `Mixin Booster` / `ModernFix` / `Sable` → **Modrinth Maven**；`Rhino` / `Architectury API` / `Embeddium` / `Oculus` / `Enigmatic Legacy` → **Curse Maven**；**GeckoLib 已 vendor 进 StarEngine**。`forge-1.20.1` 当前 5 Curse + 15 Modrinth，`neoforge-1.21.1` 0 Curse + 9 Modrinth，`neoforge-26.1.2` 0 Curse + 5 Modrinth。只有目标 MC 版本在某来源确实没有构建时才允许分叉，并在 `build.gradle` 注释里写明理由。
3. **dev 编译 vs 生产运行**:build.gradle 的声明只服务**开发/编译**(1.20.1 走 `modImplementation`/`modCompileOnly` 由 MDG 重映射;1.21.1 / 26.1.2 走 `implementation`/`compileOnly`,NeoForge 侧无 reobf);生产由整合包提供同一模组,**不得**把整合包 jar 复制进仓库或 `run/mods` 当依赖。
4. **硬前置必须进同一套闸门**(与下方「加载器版本门槛」「版本互通门槛」同一体系):若某模组是**运行期硬前置**(缺失会让本模组不报错却静默失效,如 1.20.1 的 `mixinbooster`),必须
   ① 在对应 `mods.toml`/`neoforge.mods.toml` 的依赖段声明 `mandatory=true` + **钉死 `versionRange`**(现状:1.20.1 `forge`/`minecraft`/`curios [5,6)`;1.21.1 `neoforge [21.1,21.2)`/`curios [9,)`;26.1.2 `neoforge [26.1.0.0,26.2)`/`curios [15,)`;⚠️ 1.20.1 的 `mixinbooster` 自 2026-09-29 起**不再是 `mandatory=true`**,走 ③),**并且** ② 纳入**独立的离线加载器门槛守门脚本** —— **现行唯一执行体 = `scripts/verify/verify_forge_loader_gate.py`**(2026-09-19 用户裁决「将 1.20.1 加载器版本门槛 / Mixin Booster 硬前置**单独置于独立脚本**」);它**不挂 `scripts/test` 用例链**:零 `Import-Module scripts/test/lib/*`、不读写 `run/**`、不读 `cases/*.json`。旧形态已废弃删除，现行口径见 `scripts/test/TESTING-SPEC.md`。
   ③ **(2026-09-29 新增)两个「运行期硬前置」提供同一能力且互斥时,必须改为 `mandatory=false` + 运行时门控**:先例 = 1.20.1 的 `mixinbooster` ↔ Sinytra Connector(`connectormod`)。Sinytra Connector 自带同一套 Mixin 运行时,**Booster 会在自己的 `MixinTransformationService` 里主动让位**(实机日志 `[mixin-booster/]: Disabling Mixin Booster in favor of Connector`)⇒ `mixinbooster` 这个 mod 条目**根本不会注册**;此时声明式 `mandatory=true` 会把「另一条同样合法的路」判成缺失,FML 在依赖排序阶段以 `Missing or unsupported mandatory dependencies: Mod ID 'mixinbooster' ... Actual version '[MISSING]'` 硬拒 —— **玩家即使正确安装了 Mixin Booster 也进不去游戏**(2026-09-29 BMC4/Better MC 玩家实测报告定位)。写法三件套:①`mandatory=false`(**保留** `versionRange="[0.1.3,)"`:Booster 在场但版本过低仍是静默失效,必须继续报错);②运行时门控类 —— **现行唯一实现 = `forge-1.20.1/src/main/java/com/merlinkitsune/astral_dice/init/MixinRuntimeGate.java`**,在 `FMLCommonSetupEvent` 同步判定「A 或 B 至少一个」,皆无则抛 `ModLoadingException` 逐条上屏;③守门脚本补「门控在位」断言(`verify_forge_loader_gate.py` 的 **S2b**:门控源文件存在 + 产物 jar 内该 class 常量池含 `mixinbooster` 与 `connectormod` **两个** modId + 主类 `AstralDiceMod.class` 含调用点 = 真被调用,不是空壳类)。
   ⚠️ **当前只有 1.20.1 有该独立门槛脚本**(`scripts/verify/verify_forge_loader_gate.py`):1.21.1 / 26.1.2 侧**新增硬前置前必须先补同形态独立脚本**(同一写法:门控声明三段一致 + 离线判定器复刻 FML 实际比对实现 + `AP_*` 读数 + 退出码 0/1/2),不得只改 toml 了事。
   ⚠️ 门槛必须在 **FML 依赖排序阶段**拒绝不合格环境,不得依赖「先加载再在代码里检查」——mixin 变换早于 mod 构造器。
   ⚠️ **(2026-09-29 例外,仅限上条 ③ 的互斥硬前置)** 「二选一」关系无法用声明式表达(Forge FML 的 `[[dependencies]]` 只有 mandatory/optional 两态、不支持 OR,`type="incompatible"` 又是 NeoForge 专有),只能退到运行时门控;此时口径变成:**拒绝点从「FML 依赖排序」后移到「本模组 COMMON_SETUP」,承诺不变** —— 玩家仍然进不去游戏、仍会看到原文提示,不会带着「Mixin 静默失效」的状态进入世界。残留差异(必须知情):在「两者皆无」的环境里,Mixin 变换确实**已经**发生且已静默失效(门控无法回退已完成的类变换),门控只是兜住「让这种环境进不去游戏」这一层。⛔ **不得把这条例外扩大到普通硬前置**(如 `curios`):它们没有互斥对象,继续留在 FML 依赖排序阶段拒绝。
5. **守门(唯一实现)**:`python tools/check_mod_sources.py` —— 同时挂在阶段 P(`scripts/test/mt_preflight.py` 的「模组来源」一项)与 `scripts/test/TESTING-SPEC.md` §9 静态守门。它检查:**R1** 两个发布线都声明了 Curse + Modrinth 两个仓库且同一文件内不得重复声明;**R1b(对各线全部生效)** 用了 `curse.maven:` / `maven.modrinth:` 坐标就必须声明对应仓库(2026-09-17 实测踩坑:26.1.2 缺 Curse Maven 仓库时用它取 JEI 直接 `BUILD FAILED`);**R2** 模组坐标只能是这两个来源、**实际命中**的本地 jar 兜底一律 FAIL、库按 `LIBRARY_GROUPS` 白名单放行;**R3** 未被引用的本地 jar 只回显。**官方 maven 的模组例外当前为空**(``MOD_EXCEPTIONS = {}`;原 `mezz.jei` / `dev.architectury` 已于 2026-09-17 迁到 Curse Maven);将来若必须临时用官方 maven,须在 `MOD_EXCEPTIONS` 登记(每轮以 `[EXC]` 行回显,不允许静默),新增库同理登记到 `LIBRARY_GROUPS` 并写明理由。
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

先构建并核验 StarEngine，再由 Astral Dice 检出固定的库提交，校验三线版本并发布到本机 Maven 后构建主模组。仅正式版主线推送可自动打标签。pre 和 rc 默认仅本地提交，不推送、不投放整合包、不发布 GitHub Release、不上传 CurseForge。得到明确指令后，选取与版本一致的标签手动运行工作流。release_apply 与 cf_apply 分别控制 GitHub Release 与 CurseForge，均默认关闭。cf_only 只选择平台。

**Release 正文取自玩家侧发布说明**(2026-09-17 起,用户要求):`release/<tag>/PLAYER_CHANGELOG_ZH.md` + `release/<tag>/PLAYER_CHANGELOG.md`,中文在前、中间插 `---`、英文在后,经 `gh release ... --notes-file` 整文件传入(不再用内联单行 `--notes`);两份文件都不存在时只打 `::warning::` 并退回「附件清单」兜底,**不阻断发布**。⇒ 发布前必须确认该版本目录的两份文件已存在且与 `CHANGELOG_(ZH|EN).md` 同步(见「更新日志约定」)。
**CI / Actions 状态由用户自行观察(2026-09-17 用户裁决,必须遵守)**:本机无 GitHub token、不安装 `gh`,因此**代理不得监视、轮询或尝试查询** GitHub Actions / Release 状态(不跑 `gh run view|list`、不装 CLI、不改用 API 轮询)。推送后代理只在交付说明里列明**预期结果**与失败时的排查入口(远端 job 日志),由用户到 Actions 页面自行核对;禁止把「本机看不到 CI」写成未完成事项反复追问。

## 版本互通门槛（Version Gate）— 必须遵守

**规则**:客户端与服务端只有在 `mod_version` 的**二号位（major.minor）相同**时才允许互联。

| 组合 | 结果 |
|---|---|
| `1.2.x` 客户端 ↔ `1.2.y` 服务端 | **必须放行**（同二号位） |
| `1.1.x` 客户端 ↔ `1.2.0` 服务端 | **必须拒绝**（跨二号位） |

- **判据自动派生，禁止硬编码**：判据链 = `gradle.properties` 的 `mod_version` →（构建期 `build.gradle` 的 `generateModMetadata` 任务把模板 `src/main/templates/astral_dice_version.properties` 展开成资源 `astral_dice_version.properties`，随 jar 发布）→（运行期 `com.merlinkitsune.astral_dice.network.VersionGate`）→ 互通号 = 前两段数字（`1.2.1+neoforge_1.21.1` / `1.2.1+forge_1.20.1` → `1.2`；`1.1.3` → `1.1`）。**任何代码/配置里都不得出现硬编码的具体版本号（如 `"1.2"`）**；`VersionGate.majorMinor(String)` 是唯一解析入口，两个子项目各有一份（源码不共享）。
- 三线从本线 `mod_version` 和 `network/VersionGate` 取得互通号。核对实际构建资源与加载器元数据，调整时检查客户端、服务端和内嵌服务器。
- **实现机制**
  - `neoforge-1.21.1`：`network/ModPayloads` 把互通号交给 `RegisterPayloadHandlersEvent#registrar(String)`。NeoForge 在**配置阶段**做通道协商，逐通道用 `String.equals` 比较两端版本号字符串（`NetworkComponentNegotiator#validateComponent`），不等即协商失败：服务端先下发 `ModdedNetworkSetupFailedPayload`（含失配原因）再断开连接。
  - `forge-1.20.1`：① `network/ModNetwork` 把互通号作为 `SimpleChannel` 的通道协议版本号，`clientAcceptedVersions`/`serverAcceptedVersions` 均为 `VersionGate::accepts`——FML 在**登录握手**中经 `S2CModList`/`C2SModListReply` 交换各通道版本并各自校验（`validateServerChannels`/`validateClientChannels`），不匹配即断开；② `AstralDiceMod` 经 `ModLoadingContext#registerDisplayTest` 用同一判据注册 `IExtensionPoint.DisplayTest`，**取代 Forge 默认的 `MATCH_VERSION`**——默认值比较的是**完整版本号**（`1.2.0+forge_1.20.1`），比本规则更严，会把 `1.2.0` ↔ `1.2.1` 这类同二号位组合在多人服务器列表里误标为不兼容。该 DisplayTest 只影响服务器列表的「兼容」标记，不构成连接门槛（硬门槛是 SimpleChannel）。
- **拒绝时的用户可见表现（不是静默握手失败）**：
  - `1.21.1`：客户端进入 NeoForge 的「连接已丢失 / Connection Lost」**模组版本不匹配**屏幕，表格「通道名称」列出本模组的载荷 id、「原因」为「模组网络通道 "Astral Dice" 连接失败：…版本…」（同一失配原因的多条通道会合并为一行 + `[+N more]`）。⚠️ **已知 NeoForge 自身文案缺陷**：`NetworkComponentNegotiator` 传参为 `(服务端版本, 客户端版本)`，而语言文件把第一个占位符写成「客户端期望」——两个版本号本身正确，但角色标签是反的；这是上游措辞问题，不要为此放弃原生门槛。
  - `1.20.1`：客户端显示 Forge 的**模组不匹配**屏幕（`fml.modmismatchscreen.mismatchedmods` + 表格「模组名称 / 你拥有 / 服务端拥有」），列出模组名与**两端完整 `mod_version`**，并明确提示「安装与服务端相同版本的这些模组以加入此服务器」。
  - 两侧服务端日志都会留痕（NeoForge 协商失败原因 / Forge `Channels [...] rejected their client side version number`）。
- **不得破坏单机与开发环境**：单人游戏的「内嵌服务端」与客户端来自**同一构建**，互通号必然相同，照常可玩；`scripts/test` 的自动化流程依赖该能力。改动本规则后必须复跑**各线**构建与冒烟流程(版本互通门槛在三个子项目各有一份实现)。
- **兜底顺序**：`VersionGate` 先读构建期资源，读不到才回退到加载器元数据（`ModList` → `IModInfo#getVersion()`）；两者都失败时互通号退化为固定值并打印 ERROR 日志（只为不崩游戏，正常构建绝不会走到）。改动本规则时**必须保留**「读不到就退化」的行为，不得改成抛异常启动失败。

## 版本号递增约定 — 必须遵守（2026-12-19 统一采用 `AGENTS-codex.md` 口径）

- **`multi-dev-next` 开发线**：每次**功能新增或翻新**，三线 `gradle.properties` 的 `mod_version` 同步递增一个 `SNAPSHOT` 序号，保留平台后缀（`+forge_1.20.1` / `+neoforge_1.21.1` / `+neoforge_26.1.2`），并同步更新 `CHANGELOG.md` 与 `CHANGELOG_ZH.md`。**单纯 bug 修复、文档和协作规则调整沿用当前快照**。
- **格式**：`<年份>.<季度>-SNAPSHOT.<序号>+<平台>`（当前快照序列为 `27.1-SNAPSHOT.*`；换季度才动前两段）。
- **StarEngine `next` 独立计数**：接入新版库时同步三线 `starengine_version`、三线模组元数据 `versionRange`（当前 `[${starengine_version},27.2-alpha)`）与 `.github/workflows/build.yml` 固定的 StarEngine 提交 SHA。发布或运行 CI 前确认该 SHA 可从远端检出。
- **构建与顺序**：涉及升版时必须先改三线 `gradle.properties` 与双语 `CHANGELOG` 段头，再重建受影响线并归集至本工作树根 `build/libs/`，最后本地提交；不得把升版拆成独立的空版本号提交。
- **`multi-main` 发布线**：独立维护正式 / 预发布版本号，不与 `multi-dev-next` 同步递增。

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
- 开新版本（按「版本号递增约定」触发时）：先升三线 `gradle.properties` 的 `mod_version`，再在两份更新日志顶部新建对应版本号小节，后续改动合并记录到该节。
- **同步自检**:改动后按版本号比对两文件的 `- ` 条目数,同版本条目数必须相等(不等即为漏改一侧)。

### 子项目修改默认规则 — 必须遵守
- **功能和修复默认同步三线**。以 `neoforge-1.21.1` 的语义为基准，按 `docs/compat-1.20.1-forge.md` 和 `docs/compat-26.1.2-neoforge.md` 处理平台差异，在 `forge-1.20.1` 与 `neoforge-26.1.2` 同批实现并逐项核对。
- **实施分工与复核**：按「先 `neoforge-1.21.1` 基准线 → 复核 → 再移植 `forge-1.20.1` / `neoforge-26.1.2` → 复核」的顺序执行，遵守单文件单写者。各宿主专属派活 / 模型 / 复核工具见对应规则文件（`AGENTS-dsh.md`、`AGENTS-codex.md`、`AGENTS-kimi.md`、`GEMINI.md`）。
- 按对应宿主的版本规则同步更新日志、构建并核对受影响的产物，完成后本地提交。`multi-dev-next` 的生产包归集到本工作树 `build/libs/`。只有 `multi-main` 在整合包投放白名单内。实机、投放和远程发布须有用户明确授权。
- **单侧改动仅限用户明确要求**:只有当用户明确说“只改 1.21.1 / 先不移植”时,才允许只改一个版本;禁止擅自只改单侧或长期让 **P0 三线**功能不对等。
- 平台差异按各子项目规范实现(1.21.1 / 26.1.2 用数据组件/附件,1.20.1 用 `component/*DataKey` 与 Capability;事件、Curios 注册、Mixin、数据包目录均不同),**不得为了“看起来一致”而破坏目标平台的正确写法**。
- 用户在任一线测试时报告的 BUG/需求,默认在 **P0 三线同批修复**。



### forge-1.20.1 子项目关键差异速记(相对 neoforge-1.21.1)
- **Mixin Booster 是硬前置:未安装 → 直接拒绝启动(2026-09-15 固化,不得删除)**:Forge 1.20.1 的 FML **没有 Mixin 集成**,Sponge Mixin 0.8.5 完全由 `mixinbooster`(Modrinth `mixinbooster`,纯 ModLauncher 服务 jar,内嵌 `fabric-mixin.jar`;模组条目与版本号由自带 `IModLocator` 读 jar 根 `mixinbooster_version.txt` 得到,实装 `0.1.3+1.20.1`,实机 debug.log:`Found valid mod file transmog-mod.jar with {mixinbooster} mods - versions {0.1.3+1.20.1}`)提供——**缺它时本模组不报任何错、全部 Mixin 静默失效**,故必须在 FML **依赖排序阶段**硬拒。三处必须同时保持:① `templates/META-INF/mods.toml` 的 `[[dependencies.${mod_id}]]` 段 `modId="mixinbooster"` + `mandatory=false` + `versionRange="[0.1.3,)"` + `ordering="AFTER"` + `side="BOTH"`（因与 Sinytra Connector 互斥，改由 `init/MixinRuntimeGate` 在 COMMON_SETUP 做二选一门控）;② `build.gradle` 的 `modImplementation "maven.modrinth:mixinbooster:rOaAYvPZ"`(dev 运行时);③ 防回归执行体 = **独立脚本** `python scripts/verify/verify_forge_loader_gate.py`(自包含:零 `Import-Module scripts/test/lib/*`、不读写 `run/**`、不读 `cases/*.json`;`-Root` 缺省由 `$PSScriptRoot` 上两级派生 ⇒ 任意 cwd 下都校验**同一棵树**;判据 S1..S6 与读数前缀 `AP_LG_*` 沿用旧执行体,末行为 `AP_LG_VERDICT:…:range_only=1:overall=0|1|2`;退出码 **0 = 门槛成立 / 1 = 明确偏差(逐条 `LG_FAIL:<key>`)/ 2 = 无法判定(`LG_UNDECIDABLE:<key>` + `LG_REMEDY:<key>:<命令>`),且**明确偏差优先于无法判定**(`LG_FAIL` 非空即 1,即使并存 `LG_UNDECIDABLE`)**;`-SkipArtifacts` 只跳过「生成资源 + 产物 jar」两段、模板段仍查,并显式回显 `artifacts=skipped`;真树基线 `exit 0`)。旧形态已废弃删除，现行口径见 `scripts/test/TESTING-SPEC.md`。拒绝文案 = FML 原生 `Missing or unsupported mandatory dependencies:` + Mod ID / Requested by / Expected range / Actual version。⚠️ **1.20.1 的依赖段不支持 `reason` 字段**(实测 `ModInfo$ModVersion` 构造器常量池只读 modId/mandatory/versionRange/ordering/side/referralUrl;`reason` 是 NeoForge 的字段),写了也不会显示给用户。
- 无数据组件/附件 API:物品数据走 `component/ItemDataKey`(ItemStack NBT),玩家数据走 `component/AttachedDataKey`(AstralData Capability;30 个 synced 键经 `ModNetwork.AttachmentSyncMessage` 同步(完整清单以 `component/ModAttachments.java` 的 `SYNCED_KEYS` 为准,含 `LIVING_PAGE_CYCLE_BONUS`/`FU_CARD_CYCLE_BONUS`/`EMPOWER_DECAY_AT`/`ELECTRIC_GLOVE_AOE`/`AIRBAG_COOLDOWN_END`/`RAILGUN_COOLDOWN_END` 等)。`ModDataComponents`/`ModAttachments` 常量名与 getX/setX 包装器签名与 1.21 分支一致。
- 伤害桥按线核实事件顺序。Forge 和两条 NeoForge 的入伤、吸收与扣血点不同。一次命中沿用同一分类，禁止复算减免或重复派发扣血回调。详见 `docs/features/damage-rule-registry.md`。
- Curios:槽位经 FMLCommonSetup IMC 注册(`SlotTypeMessage`,dice=1/stand=1/chip=0);`CuriosApi.getCuriosInventory` 返回 LazyOptional,统一经 `item/CuriosCompat` 包装为 Optional。
- 神秘遗物+ 联动 ID 两子项目**均为 `enigmaticlegacyplus:`**(`cursed_ring`/`the_acknowledgment`/`the_twist`);`enigmaticaddons:the_bless` 保留(forge `templates/META-INF/mods.toml` 里的 `enigmaticlegacy` 仅出现在注释,非依赖声明)。
- 「青之诅咒」附魔(注册名仍是 `astral_dice:curse_marker`)代码注册于 `effect/ModEnchantments`(1.21 分支为数据驱动 JSON:`data/astral_dice/enchantment/curse_marker.json`)。它是**内部标记附魔**(仅供千咒卷轴计 1 点诅咒),已做三处隐藏(见 `event/HiddenCurseEnchantment`):从创造栏「材料/搜索」页与 JEI 摘除附魔书条目、tooltip 不显示附魔行、1.20.1 侧关 `isDiscoverable`/`isAllowedOnBooks`/`canApplyAtEnchantingTable`(1.21 侧由「不在 `#minecraft:in_enchanting_table` + `supported_items` 不含书」天然阻断)。⚠️ 隐藏不得触及诅咒计数判据(`#minecraft:curse` 标签 / `isCurse()`)。
- 数据包目录 `recipes/advancements/loot_tables/structures`、`data/forge/` 前缀、`pack.mcmeta`(pack_format 15)、`META-INF/mods.toml`。
- **通用标签命名空间必须用 `forge:`(2026-10-04 用户实报缺陷,必须遵守)**:1.20.1 Forge **只提供 `forge:` 命名空间**、**不存在任何 `c:` 标签的提供者**(`c:` 是 NeoForge 1.21+ 的社区标签体系)⇒ 配方 / 代码里写 `c:xxx` 会**静默失效**(材料永不可满足 ⇒ 配方永远做不出来,且**不报任何错**)。本线唯一被引用的通用标签是「砖物品」:1.21.1 用 NeoForge 自带的 `c:bricks`(= `c:bricks/normal` ∪ `c:bricks/nether`),本线改用 **`forge:bricks`** 并在 `src/main/resources/data/forge/tags/items/bricks.json` **自建汇总标签**(= `#forge:ingots/brick` ∪ `#forge:ingots/nether_brick`)—— Forge 47.x **自带这两条、但没有汇总的 `forge:bricks`**,故必须自建。⚠️ 语义等价:普通砖或下界砖皆可,与 NeoForge 侧一致。⚠️ 标签目录是 `data/<ns>/tags/items/`(**复数**)。见 `docs/compat-1.20.1-forge.md` 第五节与 `KNOWN-ISSUES.md` KI-F5。
- **三条线共用帕秋莉图文手册**：`common/src/main/resources/assets/astral_dice/patchouli_books/` 下含《恋的规则书》（`astral_guide`）与《米米的设计稿》（`mimi_design`）；各线 Patchouli 依赖均取自 `maven.modrinth:patchouli`。
- 物品类已按 `item.dice/card/chip/sign` 拆分子包,与 1.21.1 结构一致(见「包结构规范」)。
- 产物清理规则只匹配 `astral_dice-*+forge_1.20.1.jar`,不会误删 1.21.1 产物;部署目标为仓库根 `run/forge-1.20.1/mods`(版本隔离开发测试目录,自动推送)+ `D:/.minecraft/versions/1.20.1-Forge 模组测试/mods`(**随 build 默认自动推送**,与 1.21.1 标准一致;目录名 2026-09-29 由 `1.20.1 模组测试` 修正为带平台后缀的现名)。
- **Mixin refmap 是生产硬需求(2026-09-16 生产事故,禁止再删)**:Forge 1.20.1 生产运行的是 **reobf(SRG 名)jar**,而 mixin 的 `@Inject(method = "…")` / `@Shadow` 是**注解里的字符串选择器**(Mojmap 名),reobf **改不动注解字符串** ⇒ 必须由 **refmap** 在运行时翻译成 SRG 名。三处缺一不可:① `build.gradle` 的 `annotationProcessor 'org.spongepowered:mixin:0.8.5'` + gson/guava/asm(注解处理器);② `mixin { add sourceSets.main, 'astral_dice.refmap.json' }`;③ `src/main/resources/astral_dice.mixins.json` 里的 `"refmap": "astral_dice.refmap.json"`(**缺该字段 Mixin 根本不加载 refmap**)。⚠️ **Mixin Booster 不能替代 refmap**:它只提供 `org.sinytra.mixinbooster.MixinModlauncherRemapper` 重映射**字节码引用**,不翻译注解选择器字符串;**dev 永远看不出该缺陷**(dev 类是 Mojmap 名,选择器直接命中,refmap 不参与)⇒ 只有生产会崩。实测故障:`InvalidInjectionException ... could not find any targets matching 'startUseItem()V' ... No refMap loaded` → 启动 FATAL。**已排除加载顺序**(ModLauncher 在 01:06:29.297 就加载了 booster、01:06:29.335 Mixin 子系统已以 booster 为 Source、我们的 config 01:06:31.906 才注册;`mods.toml` 里 `mixinbooster` 为 `mandatory=true` + `ordering="AFTER"`;全部 22 条 mixin 错误只属于本模组,其它带 refmap 的模组无一报错)。历史:`01be1fb` 曾加入该机制修生产 `@Shadow` 映射,`127a2b7` 因「Booster 自动重映射」这一**错误前提**整体移除 ⇒ 生产自此必崩;`7a980b4` 已恢复。**回归判据**(构建后必查):jar 内存在 `astral_dice.refmap.json`、`mixins.json` 声明了它、且配置里的每个 mixin 类在 refmap 中都有条目(1.20.1 目前 11/11)。
- **客户端 tick 的可视状态推进必须唯一且判相位(2026-09-16 修复,禁止再出现第二个调用点)**:Forge 1.20.1 的 `TickEvent.ClientTickEvent` **每客户端 tick 派发 START + END 两次**(1.21.1 对应 `ClientTickEvent.Post`,每 tick 一次)⇒ 「每客户端 tick 推进一次」的客户端可视状态(伤害数字存活 tick 等)只能有**一个调用点**,且必须写相位判断 `if (event.phase == TickEvent.Phase.END)`(或只在 `ClientTickEvent.Post` 里推进)。历史缺陷:伤害数字在 1.20.1 被推进**三次/tick**(`client/ClientTickHandler` 未判相位 2 次 + `client/KeyBindingSetup` 的 END 回调 1 次),同一个 `DURATION = 40` 只存活约 **13 tick(0.67 秒)**且透明度同步衰减到 0(1.21.1 为 2 秒,故只有 1.20.1 有此问题)。⚠️ **不要把「玩家完全看不到跳字」归因于本条**:1.20.1 当时另有一条更致命的**独立**缺陷——视矩阵算错,正前方目标被判为「相机背后」而**每帧剔除、从不绘制**(见下一条);本条只是让存活窗口偏短。**实机判据**(tick 推进速率 = 存活毫秒 ÷ 50):修复后应读到 **40 次推进 / ≈1963~1970 ms**(即每 tick 恰好一次);取证口径见 `docs` 与本次 CHANGELOG 条目(玩家持剑 + 佩戴骰子近战攻击**存活**怪物 → 服务端 `send` → 客户端 `add … hasEntity=true` → 覆盖层 `draw … alpha=242`)。⚠️ 复现该链路时**不要**用探针的 `/astralprobe spelltdhit` 取证绘制:它在同一 tick 末尾 `discard()` 掉全部靶子,客户端下一帧就查不到实体,只能读到 `reason=no_entity`(是测试资产假象,不是产品缺陷)。
- **客户端「世界→屏幕」投影必须按**本版本原版**的视图旋转构造,禁止把 1.21.1 的写法照搬到 1.20.1(2026-09-16 生产事故,必须遵守)**:两版本原版的视图旋转**并不等价** —— ① 1.21.1 `GameRenderer#renderLevel`(neoforge 源 1272–1273 行)= `Quaternionf q = camera.rotation().conjugate(new Quaternionf()); Matrix4f view = new Matrix4f().rotation(q);`;② 1.20.1 `GameRenderer#renderLevel`(forge 源 1127–1128 行)= `mulPose(Axis.XP.rotationDegrees(camera.getXRot()))` 紧接 `mulPose(Axis.YP.rotationDegrees(camera.getYRot() + 180.0F))`(roll 单列,来自 `ViewportEvent.ComputeCameraAngles`,相机不保存、正常为 0)。1.20.1 的 `camera.rotation()` 是 `rotationYXZ(-yRot, xRot, 0)`(`Camera#setRotation`),其逆与 ① 只差**绕 Y 的 180°**与 **pitch 符号**,但「正前方」的符号判定正好相反 ⇒ 照搬 ① 会让正前方目标的 `w` 为负,被 `w <= 0` 的「相机背后」分支**每帧**剔除,**跳字永远不绘制**;1.21.1 因公式与自身原版一致而不受影响,故障表现为「**只有 1.20.1 丢跳字**」。**判据**:取证时必须核对目标在**正前方** 3 格时 `w > 0`(照搬错误写法实测恒为 `w = -3.0`,`1064 次 skip / 0 次 draw`;修复后同一构造为 `w = +3.0` 且有 `draw`)。FOV 取 `options.fov()` 原值(原版 `getFov(…, true)` 为 private,冲刺激活时略有偏差)。**推广**:任何手算矩阵的客户端代码(世界→屏幕、朝向、视锥)都**不得跨版本抄公式**,必须先在**目标版本的 sources jar** 里找到同一处原版写法再照抄。
- **伤害跳字的口径(2026-09-26 用户裁决整体重写 —— 旧的「各点直发 + 客户端按 entityId 单槽覆盖」实现已废除)**:跳数字现在**只有一条通路**:服务端 `combat/DamageNumberAggregator` 挂在伤害管线**终值事件**上,按 **(受击者, 组别, 收件人)** 在**同一 tick 内累加**（收件人 = 造成这次伤害的玩家本人；2026-10-08 裁决落地）,每个组合在 tick 末尾(`ServerTickEvent.Post` / forge `TickEvent.ServerTickEvent` 的 `Phase.END`)**只发一条**包、且**只发给该收件人本人**（不再 `sendToPlayersTrackingEntity` 广播 ⇒ 其他玩家看不到你打的伤害数值；先从 `getEntity()`、再从 `getDirectEntity()` 取攻击者。缺少同维度玩家攻击者或攻击者就是受击者时不发送。客户端也跳过本人的实体 ID）;客户端落在 `client/DamageNumberStore`(按 `(entityId, 颜色)` 双键),载荷自带**冻结世界坐标**。① **取值 = 伤害管线终值(= 实际扣血量)**:neo 两线挂 `LivingDamageEvent.Post`,**但两条线的取值方法名不同、不可互抄** —— 1.21.1 是 `getNewDamage()`,26.1.2 把该字段拆成了 `getHealthDamage()`(本序列扣掉的生命值)/ `getInflictedDamage()`(全部修正后的伤害),本模组要**前者**;1.20.1 是**单类** `LivingDamageEvent`,`getAmount()` 即最终值(源码 `LivingEntity.java` 1669-1670 先扣吸收、1680 才 fire,事件 javadoc 明写「this is FINAL value」),且它是 `@Cancelable` ⇒ 必须跳过 `isCanceled()`(聚合器订阅优先级取 **LOWEST**,以便在这些改数值的处理器之后读到最终值)。⇒ 带吸收(黄心)的目标上各线取值口径**终于一致**(旧实现 1.21.1 取「吸收之前」的 `Pre` 值,与 1.20.1 的「吸收之后」天然不同)。② **组别只有红 / 绿两类**:`ATTACK(0xFF5555)` = 攻击力 + 伤害加成类(骰战主伤害、额外加伤、大当家溅射、反击);`SPELL(0x7CFC00)` = 法伤 + 技能伤害类(活体书页、法伤加成段、定向爆破 / 电击手套范围波及、怪力侦探技能)。⚠️ **电击手套 AOE 原为青色 `0x00E5FF`,现统一为绿**;⚠️ 旧实现「同一实体同 tick 只有最后一个数字可见」的单槽语义随本次改造消失 ⇒ 同一目标同 tick 可**同时**看到红、绿两条各代表该类型的**总值**。③ **组别判定 = 显式 `tag` 优先、类型回落兜底**:`DamageNumberAggregator.tag(target, source, group)` 必须在 `hurt(...)` **之前**调用,且传入**同一个** `DamageSource` 实例(内部按 `(entityId, identityHashCode(source))` 索引 ⇒ 嵌套伤害不会串味,例如大当家溅射的真伤嵌在骰战主伤害的事件内部)。**回落**只认「本模组自定义、且由玩家造成、且不是自伤」的类型:`dice_damage` / `extra_damage` → 红,`card_spell` / `skill_damage` → 绿;`true_damage` **故意不回落** —— 它被三路复用(大当家溅射=红 / 范围波及与法伤加成=绿),必须显式登记;飞星、火卡、电磁炮雷击、绯红骰子自伤因此**继续不显示**数字(与改造前一致)。⚠️ **骰战主伤害自身用的是原版 `player_attack` 伤害源**(本模组只在事件里 `setNewDamage` / `setAmount` 改数值、**不改类型**)⇒ 那一处 `tag` 是**必需项**,删掉就会出现「近战没有红字」。④ **禁止任何调用点自行发包**:改造前的 8 处直发点及其私有帮助方法已全部删除(各线 `DiceCombatEvents.sendDamageNumber` 两个重载 + 4 个调用点、`LivingPageImpact` 的直发与 `SPELL_DAMAGE_COLOR` 常量、`DamageEffectCardHandler.sendBonusDamageNumber`、`SpellDamageRegistry.sendAoeDamageNumber`、`SherryThrowManager.sendSkillDamageNumber`)⇒ 新增伤害渠道时**只登记组别,绝不直发**;判据 = `grep -rn "DamageNumberPayload.send\|DamageNumberMessage.send"` 只应命中聚合器自身。⑤ **渲染**(`client/ModClientEvents.DamageNumberOverlay`):仍只输出数值(**禁 `+` 前缀**);坐标改用载荷下发的**冻结值**,不再每帧读实体位置 ⇒ 数字**不再跟随敌对目标跳动**,且**击杀那一下目标已被客户端移除时照常显示**(旧实现会整条丢数字);「移出扩散」保留 30 像素位移量,并新增 **±30° 随机扩散角**(每条数字在 `DamageNumberStore` 生成时抽定,按该角旋转位移向量;θ=0 时与旧实现逐像素一致)⇒ 同目标同 tick 的红、绿两条不再完全重叠。⑥ **刻意不改前置库**:`starenginelib` 的 `ClientDamageNumbers`(单键覆盖语义)是它对外的既有契约,改键会牵动「bump 版本 + `publishToMavenLocal` + 各线 pin + 五处文案」整条链 ⇒ 本模组自建 mod 侧 `client/DamageNumberStore`,库那一份不再被喂数据、保持原样。

## 包结构规范（Package Layout）— 必须遵守

`item` 包按物品类别拆分子包，新增物品类必须放入对应子包；**公共/共享类保留 `item` 根包**：

| 子包 | 内容 |
|---|---|
| `item`(根) | `ModItems`(注册中心)、`CurioSlotUtil`(通用装备工具)、`StarLightManager`/`HealingManager`/`MarkManager`/`ChargeManager`(玩家资源管理器)、`BossEntityUtil`、`InvestigationEventUtil` |
| `item.dice` | 骰子:`DiceCurioItem`、`DiceTier`、`DiceTierRegistry`、`NetherStarDiceItem`、`ObsidianDiceItem` |
| `item.card` | 卡牌:`CardItem`、`BaseEffectCardItem` + 全部效果牌、`RandomCardHandler`、`EffectCardPeriod`、`ExclusiveCardUtil` |
| `item.chip` | 筹码:`BaseChipItem` + 全部筹码 |
| `item.sign` | 立牌:`BaseSignItem` + 全部立牌 |

规则:新增骰子/卡牌/筹码/立牌类分别放入 `item.dice`/`item.card`/`item.chip`/`item.sign`;跨包引用需显式 import(禁止依赖同包隐式可见性)。

**顶层 API / 内容包（2026-11-15 起）**：`api/` 只放对外门面（`AstralDiceApi`），`content/` 只放主模组内置内容注册（`BuiltinContent`）；附属模组不得把类塞进这两个包，也不得从这两个包之外再开第二个公开注册入口。`api` 是唯一公开门面，`content` 是主模组内部实现；完整规范见「StarEngine / AstralDiceApi 强制 API 规范」。

**网络 payload / message 类不得直接引用 `net.minecraft.client.**`（2026-10-11 用户交接裁决）**：专用服务器按 dist 裁剪类（`RuntimeDistCleaner`），payload 一旦被专服加载并触达客户端类型即崩 ⇒ 客户端动作（弹卡 / GUI / 音效）一律下沉到 `client/` 包的 helper 类，payload 本体只在 `FMLEnvironment.dist == Dist.CLIENT`（或平台等价守卫）之内间接触达；判据 = 专服启动冒烟 `Done` 且 `RuntimeDistCleaner` 命中 0 + `javap` 反证 payload 类无客户端类型引用。

## 物品一览（Item Registry）— 新增/修改前必读

三线分别检查 `ModItems`、物品标签、模型、创造栏、配方及四语言包。完整注册清单由源码与生成数据提供。

- 骰子品阶、星级、费用和筹码栏按各线 `DiceCurioItem` 与配置实读。不要把骰子的星级和立牌的 LV 混用。
- 战斗牌与效果牌按注册及标签判定。专属、特殊与可购牌池要分开验证，变更同步 `card_skills.xlsx`。
- 立牌改动同步 `sign_skills.xlsx`，筹码改动同步 `chip_skills.xlsx`，全体事件改动同步 `global_events.xlsx`。
- 材料要同时核对配方、战利品和 JEI 来源。黄金星盘不提供合成配方，筹码按商店、来源与研究许可判定。
## 立牌命名规范（Sign Naming Convention）— 必须遵守

立牌使用**固定的英文 id** 作为其唯一标识，贯穿 Java 代码（类名/字段/方法/注册名/注释中的英文标识）与 MC 数据包（lang key、效果注册 id、纹理文件名）。**禁止**再使用中文翻译生成的英文词（如 guardian/sweeper/business/ninja/vampire/investigator）作为标识符。

**玩家可见名称**取 `lang` 的 `item.astral_dice.<id>_sign`，必须与本表「中文名」列逐字一致（改名时**只动这些 lang 值**，id / 注册名 / 类名 / 附件键 / tag / 配方一律不变）。**英文译名优先采用日语罗马音的二次元（ACG）写法**，不采用直译英文词 —— 先例（2026-09-25 用户裁决）：`mimi_sign` 由「看板立牌 / Board Sign」改为「**看板娘立牌 / Kanban Musume Sign**」，并同步 `msg.astral_dice.mimi_active`（actionbar）与手册 `astral_dice.guide.entry.playstyles.2` 里的旧名，三处之内英 + 各线全部统一（此前英文三处写法各异：Board Sign / Noticeboard sign / Bulletin Board signs）。

### 立牌 ID、技能、品质与合成

角色 ID 与英日名按 `tools/sign_display_names.json` 核对，先确认实际注册名。新增或调整后逐线核对默认数值、LV1 至 LV6、潜能、冷却时机和四语言文本。升级改变技能数值时同时核对低等级和已升级的提示。

| 角色 | 主动 | 被动 |
| --- | --- | --- |
| 骇客 nancy_lu | 远程侵入：选择敌对目标，传送到目标附近并获得完全隐身 (0:30)。攻击任意目标会立即解除完全隐身，并获得 +6 攻击力 (2:00)。隐身期间主动技能处于锁定状态，破隐或隐身到期后开始冷却。 | 网络防火墙：免疫末影珍珠传送伤害。骰神赐福结束时，先清除上一次的被动攻防加成。周围 6 格内没有敌对生物，或仍处于完全隐身时，获得一张随机战斗牌和各 +3 攻击力、防御力，持续到下次骰神赐福结束。 |

- 所有立牌技能都要求佩戴骰子。对外发放收益的立牌按 `docs/features/counter-and-sign-reequip.md` 判定重装冷却。
- 品质改变时连带复核配方成本。中间为空白立牌，中下为指定骰子。以三线生成配方为准，勿从历史说明还原配方。
- 立牌初始 LV0，上限 LV6。未注册潜能的立牌不在星愿铁砧上展示潜能配方。
### 已统一命名的效果/数据（参考）

- 以各线的效果注册表和语言文件核对效果 ID。移除某个类的全部订阅方法时，同时移除 `@EventBusSubscriber` 注解，避免 NeoForge 注册空订阅器。
- 以当前数据组件、附件注册和各线存档读写实现为准。验证重生复制、服务端同步、跨维度与旧存档缺字段。
- 游戏大师的鼠鼠护盾按独立额度管理，默认伤害吸收 6 点（3 心）。不能把所有来源的吸收值都计为护盾，护盾耗尽不回收已发的反击层数。
- **效果/立牌/筹码图标取材规则(2026-09-13,必须遵守)**:效果纹理优先使用**该效果自带的专用图标**(如 `blue_curse` = `images/青之诅咒.png`);**没有专用图标时**才改用其载体物品的图标(立牌→`textures/item/<id>_sign.png`,筹码→`textures/item/<id>_chip.png`,效果牌→`textures/item/effect_card_<id>.png`)。新增效果时必须按此顺序取图,不得用占位图(感叹号/灰十字/黄菱形)。
- 施加状态时显式区分粒子与状态栏图标。隐藏计时、属性载体等例外须符合专用规则，需显示的状态检查图标资源与所有施加点。
- 主动技能按每张立牌登记的基础冷却和起算时机处理。即时与持续型分开核对，确认锁定、提前结束、重新装备和登录恢复。充能只影响效果牌。
- 卸下饰品时核实当前 Curios 版本的 `onUnequip` 参数和实体身份。按卸下的旧栈和新栈区别换装、同位更新和失效，禁止依赖临时栈引用或在卸下前提前清理。对外收益与敌方控制分开处理。
- 对外增益、重装冷却、敌方控制按 `docs/features/counter-and-sign-reequip.md` 分开处理。玩家和随从关系按 `docs/features/party-system.md` 核对。
- 公共事件与隐匿调查走同一派发入口。调查员按事件和领取者 UUID 去重，不能合并同刻的不同事件。施加者、触发者和队伍变化见 `docs/specs/event-system-rewrite.md`。

### 风水师、教主与目标确认

详见 `docs/features/fengshui-sign-spec.md` 和 `docs/features/teru-sign-spec.md`。两者按立牌实际等级检查距离，验证自选权限、首次有效攻击前后的状态、正常与提前结束。符卡与技能各自判定目标，不能直接复用另一动作的允许范围。
### 新增立牌时的要求

1. 确认唯一角色 ID，同步角色名对照表和物品注册。
2. 类名 `XxxSignItem extends BaseSignItem`，物品注册名 `xxx_sign`。
3. 关联的效果注册 id / 数据组件 id / 附件 id 一律以该 id 为前缀（如 `xxx_burst`、`xxx_sign_stacks`）。
4. 纹理图标文件名与效果注册 id 一致（`textures/mob_effect/xxx_*.png`）。
5. lang 中物品/效果/tooltip key 使用该 id。**新立牌文案里的字面百分号必须写成 `%%`**（如 `§e50%%§7`）：立牌 tooltip 经 `ModTooltipHandler.translationString` 无条件 `String.format`，裸 `%` 会让**把鼠标指向该立牌就崩客户端**（2026-09-21 教主立牌 `teru_active` 即因此崩过，见「语言文件同步规范」）；写完跑 `python tools/check_lang_sync.py` 确认退出码 0。
6. 在 `ModItems` 注册、`ModCreativeTabs` 加入创造栏、`datagen/ModItemModelProvider` 加入模型、`datagen/ModRecipeProvider` 加入配方、`curios/tags/item/stand.json` 加入标签、**`astral_dice:signs` 汇总标签（`data/astral_dice/tags/item/signs.json`）**加入标签（新增立牌必须进汇总标签，否则图鉴/联动按标签检索时会漏）。
   - 立牌使用 `ShapedRecipeBuilder`。3×3 网格中央固定 1 个空白立牌，中下格固定 1 枚指定等级的骰子，其他格不得再用骰子。默认左右对称，角色设计可指定不对称用料。用空格表示空槽，保证网格不会因裁去空行或空列而平移。获取空白立牌后解锁配方书条目。
   - 生成三线数据后执行 `python scripts/verify/verify_crafting_recipe_uniqueness.py`。同时展开材料标签和同格可选项，检查网格及左右镜像，避免两份配方同时匹配。例如风水师和教主仅中排两侧的材料不同，分别使用红石块和荧石。
7. **禁止**将中文名直译为英文标识符（如把"护法"写成 guardian、"扫地机"写成 sweeper）——一律使用约定 id。
8. 若立牌有专属卡牌/事件等联动，专属卡注册到 `RandomCardHandler.registerExclusiveCard`；事件的**统一附加效果**(触发后 +星币/给牌等)接入 `AstralEventSystem.onEventTriggered`(事件本体由立牌自行实现，2026-09-12 起已无事件类型注册表)。
9. 指定目标时按照「目标选择器规范」接入服务端确认、取消和前置门控。
10. 更新《米米的设计稿》的角色条目、目录和关联链接，核对语言键。
11. **潜能激发专属成就**：每开放一张立牌的潜能激发（`SignPotentialUpgrade.Awakenable`），必须同步新增至少 1 项该立牌专属潜能成就（`common/src/main/advancements/catalog.json`、触发逻辑、`tools/advancement-tests/AdvancementTest.java` 及《米米的设计稿》潜能条目与成就索引），并保持 `n21` 等通用描述不写死立牌列表。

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
- 同一轮从首次成功出牌持续到冷却结束。每次出牌刷新本轮计时。效果是否仍在持续不决定本轮是否结束。
- 无充能时基础冷却 45 秒，有充能时 30 秒。固定出牌数、临时加次与本轮已用次数分开记录。
- 核对忍者、活体书页、甜点旗帜与小克特别许可的触发条件。忍者使用效果牌不缩短主动技能冷却。
### 活体书页命名规范(LIVING_PAGE)— 必须遵守
活体书页相关命名**一律使用 `LIVING_PAGE`**(统一命名标准):Java 标识符用 `ModItems.LIVING_PAGE`/`ModEffects.LIVING_PAGE`/`LivingPageItem`/`LivingPageEffect`,禁止 `LIVING_BOOK_PAGE` 等变体;效果注册 id 为 `living_page`,物品注册 id 为 `effect_card_living_page`(snake_case 已是 LIVING_PAGE 形式)。中文显示名仍为「活体书页」。

### 新增效果牌检查清单
1. `ModItems` 注册 + `ModCreativeTabs` + `datagen/ModItemModelProvider` + `datagen/ModRecipeProvider`;
2. `ModEffects` 注册效果(如需);
3. `EffectCardPeriod` 注册效果待定源(如需);
4. 参与随机发放则加入 `RandomCardHandler` 卡牌池;专属牌注册 `registerExclusiveCard`;
5. 法伤/攻防加成注册到对应修饰器注册表;
6. 禁止在牌内自行实现 `use()` 出牌/冷却逻辑(统一由基类处理)。
7. 同步 `card_skills.xlsx` 和《米米的设计稿》卡牌条目。

## 筹码一览（Chips）

当前默认商店共 81 枚筹码。逐项清单见 `docs/chip-shop-logic-plan.md`，界面见 `docs/chip-shop-ui-spec.md`。

- 通过四种 `school_*` 物品标签和 `exclusive_chips` 判定研究许可。未解锁不能购买、取得、读取或装备。
- 最多装备两种流派，每页至多两种流派。达到上限后过滤未装备流派，已装备的同款筹码不再出现。
- 校验商店抽取、价格、刷新、兑换券和失效请求。使用服务端实际玩家状态重查，不信任客户端的本地报价。
- 新增或改动筹码需同步物品和商店图标、数据表、显示顺序、说明与公开数值，并核对实际属性和卸下清理。
## 治愈流派规范（Healing System）— 必须遵守

`HealingManager` 管理每个目标自己的治愈池。层数范围为 0 至 30，上限取 `AstralGameplayConstants.MAX_HEALING`。

### 点数构成

- 装备医疗箱（紧急 +1、完备 +3）、深渊试剂（+2）时记录发放，结算时按当前有效装备回补。
- 史莱姆、缓冲盾牌、维生素药丸、可口糖果、友情徽章、大碗炖肉和小史莱姆等来源共用上限。

### 运行规则（每 1:00 结算）

1. 治愈首次入账时启动独立计时器。追加层数不重置时间。骰神赐福不触发周期结算。
2. 到期先减半并向下取整，再补装备基础层数，最后按剩余层数乘 `HEALING_HP_PER_POINT`（2）回血。原有 7 层、装备补 2 层时，结算后 5 层，尝试恢复 10 点生命。
3. 史莱姆潜能按减半时实际扣除的层数累计。深渊试剂按实际回血量计算吸收，最多 20 点。
4. 女仆和其他注册的友方类玩家目标独立结算，周期同为 1:00，不借用主人装备。

### 友情徽章

- 服务端按实际行为判定，不要求同队。治疗其他玩家或受支持的类玩家目标（含女仆）、单独赠送治愈层数、向他人成功转账，双方各 +2，分别受上限约束。
- 定向治疗走 `FriendlyHealing.heal`，定向赠层走 `giveLayers`。同一施治者对同一目标每秒最多触发一次。转账由 TransferRewards 独立通知友情徽章和 ATM 机。商店转账、人偶师路过赠币（含完成奖励只计一次）、大肥鱼预付和带薪干饭给他人发币均计入，自领和外包掷骰结算除外。
- 自身补层、徽章奖励、拾取小史莱姆均走个人结算。双方都有徽章也不递归触发。

### 医疗箱筹码
- 装备时按件发放基础层数，再按当前总层数每层恢复 2 点。重生时回填基础层数，不额外回血。
- 每到 1:00，减半后补回仍装备的基础层数。层数与发放记录分开存储。
- **装备触发按件记账、卸下按账本回撤(「卸除即扣除」)**:①② 给的点数记入 `medkit_equip_grant_amounts`
  (每件 4 bit,**按实际抬升量** —— 层数已到上限 30 时装备一点没涨 ⇒ 记 0,绝不按名义值扣);
  **卸下时**按账本回撤并释放闸门，周期回补的层数不随卸下回撤。
  ⚠️ 回撤按 `max(0, ...)` 截断(层数可能已被 1:00 减半或被其它来源消耗),**绝不回退到负值**。
  ⚠️ 已结算过的回血不追回(装备触发的即时收益不可逆)。
- 🚨 **必须有「装备会话闸门」**(`medkit_equip_grant_flags`,位掩码;`claim` / `release` 见 `HealingManager`):
  Curios 只持久化 `stacks`、**不持久化 `previousStacks`** ⇒ 登录 / 重生 / 切维度后首 tick 的 `prevStack`
  恒为空栈而槽里有物品,Curios 会把这判成一次装备变化并**重放 `onEquip`** ⇒「空槽守卫」挡不住。
  闸门把「Curios 重放」与「生命周期事件里的显式触发」**二选一**,否则同一时点会被触发两次。
  卸下时释放该件记录，死亡时由 `HealingManager.clear` 统一清空。
  ⚠️ **重生路径只 claim、不 release** —— release 的语义是「新装备会话开始」,而这个边界已由**死亡**
  (`HealingManager#clear`,它本身就会 release)划定,重生只是同一次死亡会话的收尾。
  🚨 **别把它读成「不 release 是为了防双触发」**(那种归因不成立):实测时序是 `PlayerRespawnEvent` /
  `ServerPlayerEvents.AFTER_RESPAWN` 在 `PlayerList#respawn` 里**同步**发出,而 Curios 的重放发生在
  **其后一个 tick**(`CuriosCommonEvents#tick` 的 `EntityTickEvent.Post`)⇒ 无论这里是否 release,显式触发
  都会先 `claim` 并置位闸门、把重放挡掉。保持不 release 只是为了让「释放 = 新会话开始」只有**一个**语义落点。
- **卸下不影响其它来源的治愈点**(治愈点是玩家资源,与装备状态解耦)。
- 登录时由 `resumeOnLogin` 校准计时器，保留已发放的装备记录。

### 美工刀筹码
- **额外加伤**:生命值 ≥70%时,初级 +治愈点数、锋利 +治愈点数(两枚各计一份),与两种手电筒和星币锤一起在全力攻击后加入攻防差，不另起伤害，**仍只在骰战结算内生效**(`DiceCombatEvents` 的赐福门控之内)—— 2026-09-30 用户裁决:加伤不脱离骰战。
- **图标显示与骰神赐福完全解绑**(2026-09-30 用户裁决):`event/PlayerTickEvents#updateCutterEffect` 只判「佩戴对应筹码 + 生命值 ≥70%」,用 `refreshIndicatorInfinite` 施加**无限时长**效果 ⇒ 只要自身条件成立就常驻显示。
  ⚠️ **原版「无限时长」(`INFINITE_DURATION`)在本项目只允许用于「自身条件型」指示器** —— 当前唯一归属就是美工刀这两枚;凡需要绑定倒计时的指示器一律走各自计时器刷新(如治愈),**不得**走 `refreshIndicatorInfinite`。

### 关键实现
- `tick` 在服务端处理治愈计时器到期与效果刷新。最大生命值只限制实际回血。
- `add`/`spend`/`clear`(死亡清零):纯点数增减,不触发回血。
- 效果显示:等级 = 当前治愈点;时长 = 治愈计时器**剩余 tick**(HUD 显示 1:00 倒计时)—— **恒为有限值,不使用原版「无限时长」**。⚠️ 因为它是有限时长,会进入 `EffectTimerGuard` 记账(自定义效果由 `MobEffectEvent.Added` 记录);而效果已存在时原版只发 `Changed`、`Added` 不触发 ⇒ 守卫的结束刻不会刷新、下一 tick 会把时长截断回旧值,故 `updateEffect` 在施加后**显式 `EffectTimerGuard.record` 一次**(内部取 max,不会缩短)。点数 > 0 即显示,归 0 自动移除。
- 死亡:清空治愈点与计时器(`HealingManager.clear`)。

## 星光流派规范（Starlight System）— 必须遵守

星光点数由 `StarLightManager` 统一管理(玩家级共享资源,与具体饰品解耦)。

- **星光为固定点数,不随时间衰减,无计数器,只有增加与减少**(存储于附件 `player_starlight`,上限为常量 `AstralGameplayConstants.STARLIGHT_CAP` = 30)。
- **可兑换池只有一个（2026-10-24 用户裁决；2026-11-11 三线源码复核统一）**：三线星光**均无「不可兑换的基础值（下限）」**—— 当前值**全部**可兑换；客户端 `CardShopScreen#canExchange` 与服务端 `ResourceConversion#starlightToStarCoins` 同源判定「当前值 ≥ `STARLIGHT_PER_COIN`（2）」。三线源码已无 `getBasePoints` / `grantStarlightFloorOnEquip`（2026-11-11 全仓 Java 0 命中）；**禁止复活**旧下限语义。
- **装备发放（普通发放；三线统一）**：银行卡-余额少 / 余额多 / 用不完与星币锤在**装备时**一次性发放 **4 / 7 / 3 / 5** 层（`BankCardChipItem.STARLIGHT_LOW/HIGH`、`BankCardUnlimitedChipItem.STARLIGHT_ON_EQUIP`、`StarCoinHammerChipItem.STARLIGHT_ON_EQUIP`），统一走 `#grantStarlightOnEquip`（申领装备会话闸门 + 按**实际**抬升量记账）；三线均**不再有「下限型」发放入口**，禁止重新引入 `getBasePoints` / `grantStarlightFloorOnEquip`。
- **兑换后补充**:每次**兑换成功**(`ResourceConversion#starlightToStarCoins` 的 `gained > 0` 分支)按当前佩戴的上述四件物品数值之和调用 `StarLightManager#replenishOnExchange` 一次性补充(普通 `add`,封顶 `AstralGameplayConstants.STARLIGHT_CAP` = 30);补充**不申领闸门、不写装备账本** ⇒ 卸下扣回的始终只是装备时那一笔,补充量不会被当成可扣回额度。
- **兑换按偶数扣除**:每轮按 `coins = 可用星光 / STARLIGHT_PER_COIN`(2:1)算币,再扣 `coins × 2` ⇒ **奇数余数(1 点)保留**、不参与本次兑换;实际扣除量为 0 时不发币、也不补充。
- **消耗后不自动补回**:`spend()` 只把当前值减去实扣量,`set()` 仅按 `0..AstralGameplayConstants.STARLIGHT_CAP` 钳制(2026-10-24 起**没有**基础值回填);补充只发生在**兑换成功后**的 `#replenishOnExchange`。
- **⚠️ 「卸除即扣除」全筹码底线（2026-09-25 用户裁决，必须遵守；2026-11-11 三线统一）**：**任何**「装备时获得星光」的筹码，其卸下清理**必须**调用 `StarLightManager#revokeStarlightOnUnequip(player, bit)` 把本次装备**实际**获得的星光扣回；发放侧**必须**走统一入口（一次性 +N → `#grantStarlightOnEquip`；银行卡-余额少/多同样如此），申领装备会话闸门并**按实际抬升量记账**。
  - **严禁**「装备加、卸除不加回」(2026-09-25 用户实报的「银行卡刷星光」即此根因:反复装卸可无限累积——旧下限口径下,银行卡卸下后下限消失、原本不可兑换的 4/7 点立刻变成可兑换 ⇒ 稳定的星币产线)。
  - **严禁**照名义值扣:星光已到上限(`AstralGameplayConstants.STARLIGHT_CAP = 30`)时装备**一点没涨**,照名义值扣 = 白扣玩家自己攒的星光。
- **扣回不许走 `set()`**：扣回发生在 Curios 的卸下回调里，此刻**槽位状态未必已更新**。⚠️ 三线自 2026-10-24 / 2026-11-11 起均无基础值下限，`set()` 的「下限抬回」理由已不成立；但**仍必须**直接写附件：① `set()` 末尾还会套一层 `getCap()` 截断，若存量曾越出上限（旧存档/他模组直写），按账本扣回会被这层截断多吞一截；直接写能严格只扣账本量。② 与全仓保持同一条纪律，避免将来下限口径回流时被静默吞掉。因此必须**直接写** `ModAttachments#setStarlight`。⚠️ **该写入口不做任何范围钳制**（各线实现都是把入参原样写进附件）⇒ **调用方必须自己保证 `0..AstralGameplayConstants.STARLIGHT_CAP`**（本仓写法 `Math.max(0, get(player) - granted)`）。
  - 新增同类筹码**未接这条底线 = 违规**(发放与扣回必须**一一配对**,位号在 `StarLightManager.GRANT_BIT_*` 里登记);**兑换后的补充是普通 `add`,不申领发放位、不写账本**。
- **显示**:所有影响星光(或与星光兑换直接相关)的立牌/筹码 tooltip 显示当前星光点数(手电筒/八面骰/银行卡/星币锤等筹码经 `tooltip.astral_dice.chip.starlight`;**经商立牌保留自己的计数器 `tooltip.astral_dice.sign.parunan_starlight`** —— 2026-10-08 起它不再产星光,但它是「星光兑换星币」的入口,计数器对玩家判断可兑换量仍有意义)。
- 装备 ATM 机后，发起者每次向他人成功转账，双方各获得 1 层星光和 2 星币。只检查发起者的装备、骰子和研究权限，奖励不重复触发转账。
- **兑换/消耗入口（2026-10-08 起；2026-11-11 三线统一）**：星光 → 星币改由 **卡牌商店**（方块 `card_shop`）界面的「星光兑换」按钮承担（2:1，**无冷却**；三线均按偶数扣除、成功后按当前佩戴补充，源码复核：三线 `ResourceConversion#starlightToStarCoins` 均调用 `replenishOnExchange`；服务端 `ResourceConversion.starlightToStarCoins`）；星币消耗 = 商店购买卡牌（基价 3，10% 概率降价为 1）与玩家间转账（5~20/次，60 秒冷却）。经商立牌主动不再套现，只负责开店。
- **看板娘立牌(mimi)被动与星光无关**:每获得/变换 1 张战斗牌获得 1 星币(获得:经 `RandomCardHandler.giveCardTo` 发放战斗牌;变换:看板主动变化已装备卡牌并插入 1 张,每张 1 星币)。

## 反击

按 `docs/features/counter-and-sign-reequip.md` 执行。反击层数各来源共用，反击伤害单独分类，不触发赐福或递归反击。闪避、获得层数、开启状态及命中分别核验。

## 充能

上限 20 层。仅影响效果牌的公共冷却。立牌主动冷却按各自配置与独立修饰处理。电流核心另按已装备立牌的最大冷却分档，主动技能持续期不触发。
## 目标选择器规范（Target Selector）— **现行口径（以 `multi-dev-next` 实装为准）**

立牌主动技能和效果牌通过 `TargetSelectionRegistry` 注册动作。`TargetSelectionManager` 管理服务端会话，`TargetSelectionClient` 处理客户端准星与输入。服务端确认时重新检查范围、阵营和技能可用状态。立牌动作还应核对 `SignSelectionGate`。

### 现行口径

三线以相同的交互和服务端结算为目标，具体实现按下列文件与符号核验。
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
9. **提示分工**　中央 HUD 显示目标名、距离与类型，F1 隐藏 HUD 时整层不绘制。其余提示交给 `ActionBarManager`。分别核对可选、拒绝、无目标但可自选、无目标四种状态与倒计时，以及取消等瞬时反馈。验证拒绝态时检查识别的目标和操作结果，不能仅凭颜色推断能否施放。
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
    - **活体书页**默认 16 格，调查员立牌 LV5 起为 24 格。客户端预览与服务端确认均使用修正后的距离。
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
- 接入前检查动作注册、目标类型、自选资格、距离和当前等级。注册生物按技能定义纳入，玩家关系按服务端内置队伍。
- 效果牌在服务器确认成功后才扣牌、登记出牌和联动。取消、超时、失去资格、换手或会话替换需验证不会重复结算。
- **actionbar 只有一槽位（2026-09-25 实测口径，必须遵守）**：客户端 actionbar 由 `starenginelib` 的 `ActionBarManager` 承载 —— `message`/`endTick` 各只有一个字段，`show()` 直接覆盖 ⇒ **同一 tick 内后发者覆盖先发者，玩家只看到最后一条**（`GameplayConstants.ACTIONBAR_DURATION_TICKS` 只决定这条显示多久，不排队、不叠行）。因此凡是「一次操作会连发多条提示」的路径都必须显式排定顺序：目标选择器确认路径的通用提示 `msg.astral_dice.target_select.applied` 已改为**在 `action.apply` 之前**发出，让各动作自带的专属提示（`bonnie_undercover_applied` / `haiqing_weak_mark_applied` / `ren_privilege_applied`）成为可见的那条；新增动作若自带提示，**不要**在 apply 之后再补一条通用提示。
- **立牌选择器类主动的前置门控**。按当前动作注册判断是否需要选择目标，不能依赖历史角色清单。
  - **确认合法目标后才继续原流程**：`TargetSelectionManager#confirm` 通过 token / 时效 / 目标存活 / 类型 / 距离校验后**先发通用「已确认」提示**（`msg.astral_dice.target_select.applied`），再调用 `TargetSelectionAction#apply`（施加效果 + 玩家级冷却 + 电流核心充能由各动作自行写入；各动作的专属提示在这里发出并因此成为可见的那条），最后由恢复点 `BaseSignItem.resumeGatedActiveSkill` 执行「风扇筹码发牌 + 抛 `SignActiveTriggeredEvent`（订阅方行为不变）」；门控路径**有意不补发**默认「主动技能已启动」提示（2026-09-17 用户裁决 O1，**结论不变**；理由已随 2026-09-25 F8 顺序修复更新：该 tick 已由通用提示与动作专属提示反馈过，再补发它会成为唯一可见的一条）。
  - **未选（取消 / 超时 / 会话被替换 / 登出 / 死亡）⇒ 该次主动等同「未使用」**：待执行记录被清除，**不发牌、不进冷却、不施效、不充能**。这五个立牌因此**不再保留**自己的 `handleUse`（门控分支在其之前 `return` ⇒ 原覆写不可达，且其体内是第二处 `TargetSelectionManager.start` 入口；2026-09-17 用户裁决 O2 已删除），`BaseSignItem#handleUse` 默认实现返回 `fail` 并打一条 WARN（弥补去掉 `abstract` 后失去的编译期约束）。
  - 新增选择器动作时同步客户端预览与服务端确认条件，不要把无选择器的即时技能挂入延迟确认。

## 立牌 tooltip 格式规范（Sign Tooltip Format）— 必须遵守

从 `ModTooltipHandler` 核对各线实际入口，避免在物品类重复输出。

- 首页显示属性小图标、按当前绑定的主动键显示就绪或冷却、Shift 提示，再按段落显示主动、被动、联动与备注。
- 升级页显示当前 LV 或潜能状态、各等级奖励和已注册的潜能说明。首页技能数值应反映当前等级，未注册潜能不编造效果。
- 标题、图标与文本基线保持一致。通用技能冷却不重复写入技能说明。
- 列表:普通项无符号、无缩进;子项带 `- ` 前缀(以 lang 中两个空格开头的行识别);**无前导空格缩进**。
- 备注区:浅紫(§d)、无标题、无列表符号。
- **第二被动（联动技能，如「心意相连」「完美帮手」「挚友守护」「挚友祝福」）一律放备注区**，用 `addSignNoteLines(...)` 单独一个键承载（**不要**塞进 `*_passive` 正文，也不要写成 `- ` 子项）：渲染行序 = …被动正文 → `tooltip.add(Component.empty())` → 备注区 → 计数器 → 冷却中。键名沿用语义拼音（`fen_xinyi` / `zhao_wanmei_bangshou` / `sherry_zhishou_shouhu` / `hanna_zhishou_zhufu`）。⚠️ 备注区底色是 `§d`，行内高亮后回落请写 `§7`（`addSignNoteLines` 会统一替换成 `§d`）；写 `§r` 会复位成纯白。
- 固定数值按含义染色。增益为绿色、负面为红色，减伤与冷却缩短等负数增益仍用绿色。其他数值与状态参阅 `docs/tooltip-color-rules.md`。
- 状态效果与时长：有名称的限时状态用 `§9效果名 (M:SS)§7`；瞬时或无固定时限的状态仅给名称染蓝。无名称的限时加成先写获得的属性，再写持续时间，满 10 秒用 `M:SS`，不足 10 秒用秒数。属性加成直接写 `闪避率 +10%`。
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
| 8 | **书籍与卡牌** | 使用游戏内现行称呼，与实际功能、等级和提示一致。 |
| 9 | **精简优先、保留黑箱（2026-10-26 用户裁决）** | tooltip 只交代「做什么」，**不解释「怎么算 / 内部状态」**：叠层口径、结算次序、内部计时器与图标、层数上限、冷却或范围的常数、目标筛选细则、「共 N 点」这类算术合计**一律不写**。玩家能自己在游戏里发现的细节都属于可删项。详细口径见下方〈tooltip 精简原则（保留黑箱）〉 |

书籍配方用合成格表达，不重复罗列材料。

#### tooltip 文本书写规范（标点与留空）— 必须遵守（2026-11-07 用户裁决）

> 起因：2026-11-07 用户两次指出 sykes 立牌 tooltip 的括号写错（用了 `【】` 与全角时长括号、且 `缓慢 II(0:30)` 缺空格）。为使后续所有 content 的写法不再各写一套，本节把**标点与留空**固化为规则，机器判据见 `tools/verify_tooltip_format.py`，可读版见 `docs/tooltip-color-rules.md` §6。

| # | 规则 | 判据 / 正反例 |
|---|---|---|
| 1 | **P0 物品提示框直接显示专有名** | 角色、物品和效果名称省去「」与【】。正文数量用阿拉伯数字，数值与相邻汉字之间留空格。手册和冻结加载器沿用其原有规范。 |
| 2 | **时长后缀一律半角括号，且括号前留一个空格** | `攻击力 §e+2§7 (§92:00§7)` ✅ / `攻击力 §e+2§7（§92:00§7）` ❌ 全角 / `攻击力 §e+2§7(§92:00§7)` ❌ 无空格 |
| 3 | **自然语言夹注仍用本语言全角括号** | 中文 / 日文 `（每人一次，自身可叠加）`；不要把夹注也改成半角 |
| 4 | **罗马数字等级与中日文名之间留一个空格** | `缓慢 II`、`移動速度上昇 II`、`Speed II`；禁止 `移動速度上昇II` / `缓慢II` |
| 5 | **续行符号由渲染器负责，lang 值不得自带** | `addSignLines` 会把「行首两空格」的续行渲染成 `§7- 文本` ⇒ lang 里不要写 `-`、`•`，也不要用行首两空格做缩进 |

**守门**：`python tools/verify_tooltip_format.py`（扫描三线 × `zh_cn` / `en_us` / `ja_jp` 的 `tooltip.*` / `effect.*` / `astral_dice.guide.entry.*` 值，四条规则逐条判定；通过时打印 `TOOLTIP_FORMAT: OK checked=N files=15 …`，失败打印 `TOOLTIP_FORMAT_VIOLATION:` 明细并 exit 1）。改动 lang 文案后必须与 `python tools/check_lang_sync.py` 一起跑。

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
6. **三语 + P0 三线同批**：zh 改完必须同批改 `en_us` / `ja_jp`（键集一致、行结构与染色位置一致）；P0 = `neoforge-1.21.1` + `forge-1.20.1` + `neoforge-26.1.2` 同批。
7. **手册分档** 细节放在《米米的设计稿》，入门操作放在《恋的规则书》。
8. **自检三问**：① 这句删掉，玩家会玩不出来吗？（不会 ⇒ 删）② 这句在解释内部实现吗？（是 ⇒ 删）③ 超了行数预算吗？（超 ⇒ 先删解释）。
9. 调整数值后运行 `python -B tools/verify_sign_balance_changes.py`，同步检查两本书的实际内容。
落地流程、实现细节词表与校验见技能 `astral-dice-tooltip-optimizer`；染色另见 `tooltip-color-rules`。

## 动作栏（ActionBar）口径 — 必须遵守（2026-09-29 成文）

1. **普通反馈**由 common 的 `network/ActionBars` 分流。服务端用 `notice` 或 `deny`，已着色的组件用 `send`。只有 `ActionBarTransport` 负责按玩家发送，Forge 沿用 `ActionBarMessage`，NeoForge 沿用 `ActionBarPayload`。无服务端连接时跳过。
2. **本地反馈**用 `localNotice` 或 `localDeny`，包括卡牌预检、商店和首次 Esc 提示。HUD 绑定、客户端接包与选择器续期共用本线显示入口。Forge 1.20.1 和 NeoForge 1.21.1 走 `ModClientEvents.showActionBar`，先调用 `ActionBarAvoidance.recordShow` 记录消息和时长供铁魔法书 HUD 避让，再原样转发给 `ActionBarManager.show` 一次。NeoForge 26.1.2 直接走 `ActionBarManager.show`。共用类禁止直接引用客户端渲染类。原版覆盖层、带覆盖参数的系统消息与直接构造动作栏包均不作为业务入口。聊天消息保留聊天通道。
3. **颜色**按消息含义选择。普通、成功、引导用黄，拒绝、失败用红。同一条消息在所有入口和三线保持一致。立牌封装 `SignActionBar` 遵循同一规则。语言值内不得写入 `§` 格式码，样式在 `MutableComponent` 上设置。
4. **目标选择器**由客户端每 tick 在同一 HUD 续期。瞄准常驻提示保留原有绿、红、白四态与黄色倒计时。无目标的点击反馈用红色，取消与过期通知用黄色。瞬态提示保留 40 tick 优先窗口。出牌次数不足属于普通拒绝反馈。
5. **位置与时长**由 StarEngine 的 `ActionBarManager` 和 `GameplayConstants` 管理。普通提示总计 60 tick，含淡出 10 tick。调整时同步三线 `ModCommonConfig` 和库默认值。Forge 基线为 `guiHeight - 68`，NeoForge 随左右状态条上移。不要在调用点写死普通提示的时长或另绘第二层。
6. **离线检查**运行 `python tools/audit_actionbar.py` 和 `python scripts/verify/verify_event_choice_exit.py`。前者检查 common 和三线入口、原版覆盖层、静态键的简中、繁中、英文、日文及可推断的颜色，后者检查 Esc 长按、二次确认、退出包、服务端会话和动画接管。加入动态键时补充键展开和负例。另跑各线 `tools/check_lang_sync.py --line <子项目>`。打包后核对 jar。HUD 位置、遮挡和持续时间需在授权实机时取证。

## 语言文件同步规范（Lang Sync）— 必须遵守

- 语言文件位于 `src/main/resources/assets/astral_dice/lang/`:`zh_cn.json`(中文)、`en_us.json`(英文)与 `ja_jp.json`(日语,2026-09-22 起各线各一份);三者 key 必须一一对应(**以 `zh_cn.json` 为基线**)。
- **每次手动修改 `zh_cn.json` 必须同步修改 `en_us.json`**:同一 lang key 的中英文本保持对应(内容、换行结构、占位符 `%s`/`%%`、彩色代码 § 尽量一致)。
- **lang 值中的字面百分号必须写成 `%%`（2026-09-21 已实机崩溃，红线）**:单个 `%` 经 `I18n.get`/`String.format` 会抛异常 —— 在**帕秋莉手册文本**路径上显示 `Format error: ...`，在**本模组自己的 tooltip 组装路径**上（`ModTooltipHandler.translationString` 无条件 `String.format`，事件链上无人接异常）**直接崩客户端**。实测：1.21.1 把鼠标指向创造物品栏里的「教主立牌」即崩（`UnknownFormatConversionException: Conversion = '§'`，`tooltip.astral_dice.sign.teru_active` 的 `§e50%§7`，见 `run/neoforge-1.21.1/crash-reports/crash-2026-09-21_15.12.05-client.txt`）。⚠️ **裸 `%` 有两种抛错形态**：`%` 后跟 `§`/中文 → `UnknownFormatConversionException`；`%` 后跟「空格 + 字母」（英文文案 `50% of …`）会被解析成「带空格标志的 `%o`」→ `MissingFormatArgumentException`。两种都必须按 `%%` 修。`check_lang_sync.py` 对未转义的单 `%` **输出 `[FAIL]` 且退出码 1**（2026-09-21 由 WARN 升为 FAIL，因为它是必然的客户端崩溃源）；`translationString` 另有 `escapeStrayPercents` 兜底（把非法 `%` 就地转义），故第三方资源包改坏 lang 也只会显示字面 `%`，不再崩游戏。⚠️ **加固范围**：全仓「对 lang 值做 `String.format`」只有 `translationString` 一个站（各线各一份），2026-09-21 只加固了**发布线两处**（1.21.1 + 1.20.1）；**`neoforge-26.1.2` 的 `ModTooltipHandler.translationString`（约 `:240`）仍未加固** —— 该线今天不会崩（lang 内 0 个裸 `%`），但其新文案再写裸 `%` 仍会崩客户端 ⇒ **登记为待办**，按各线优先级待发布线内容完成后迁移（迁移 = 把发布线那段 `VALID_PERCENT` + `escapeStrayPercents` 原样搬过去，改动仅限该方法）。**该加固仍在待办（本轮未做）。**⚠️ 白名单 `%(?:%|\d+\$[sdbfxoeg]|[sdbfxoeg])` 是**刻意收窄**的集合（与闸门逐字一致，本仓只用 `%s`）：要引入 `%-5s`/`%02d`/`%.2f`/`%S`/`%n` 这类 Java 合法写法，**必须同时扩代码白名单与 `check_lang_sync.py` 的扫描口径**，否则会被闸门判为违规、或被代码转义成字面量。
- 新增/删除 lang key 时两侧必须同步新增/删除;禁止只改一侧。
- 各线核对 `zh_cn`、`zh_tw`、`en_us`、`ja_jp` 的键集与参数，保留平台专属差异。修改后运行 `python tools/check_lang_sync.py`。
- 删除键之前先查 Java、资源、两本手册及动态拼接引用。手册另跑 `python tools/audit_patchouli_keys.py`。
- **默认自动本地提交、不推送 GitHub**:每次改动完成后由代理自动执行本地提交(见「子项目修改默认规则」),但**不执行 `git push`**。
- **早提交、勤提交(2026-11-07 用户裁决,强制)**:每完成一个可独立验证的改动单元(功能 / 修复 / 文档 / 规则 / 版本号)**立即本地提交**,不得把多轮改动堆在工作树里等批量提交;一个提交只做一个可描述、可回滚的变更,提交信息如实写明改动面与验证读数;完成后工作树应回到「只剩已知未跟踪残留」状态。仍然**不执行 `git push`**。

### 日语（ja_jp）本地化 — 2026-09-22 起各线各一份

- 英日角色名使用 `tools/sign_display_names.json`，同时核对实际物品名和条目。
- 日语界面验证须明确实机授权，先保存实例语言设置，确认显示后恢复原值。

## 骰子槽位与配置规范（Dice Slots & Config）— 必须遵守

> 核对槽位请以当前骰子品阶、星级、配置值及实际装备为准。除普通骰子外均有额外 1 格筹码栏。

- **稀有度标准(2026-09-25 起 = 「自有 5 档 + 原版普通」,权威实现在 StarEngine)**:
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
      26.1.2 落 `GuiGraphicsExtractor#tooltip` `:1148`)。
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
        · 开关:客户端 `astral_dice-client.toml` 中的 `modernui_tooltip_frame_compat`(默认 true) + 系统属性 `-Dastral_dice.modernUITooltipCompat=false`;
          ⚠️ 与 TO/Iceberg 不同,它**没有任何资源包级扩展点**(`MuiModApi` 里没有 tooltip 相关 API)⇒ 只能走状态注入。
        · ✅ **范围:各线均已落地(2026-10-04 收口)** —— 1.21.1 / 1.20.1 各线**有** `client/RarityTooltipFrame`(原生路径写 `RenderTooltipEvent.Color` 的 borderStart/End);**26.1.2** 的平台只提供 `RenderTooltipEvent.Texture`(贴图 id)、**没有颜色事件**(1.21.1 的 `Color` 已被取代),但 Modern UI 是**自绘**(实测有 26.1.2 构建,`UIManagerForge` 的接管链与 1.21.1 同构)⇒ 该线改走同一个 `client/ModernUITooltipCompat`(对接 Modern UI 自身的 `sStrokeColor`),是**该线唯一的档位边框染色途径**。⚠️ 判据教训:**「平台有无某事件」≠「第三方模组是否影响本模组」** —— 第三方自绘时不经过平台事件,必须看它自己的接管链(下载实物 jar + `javap`)。
  - ⚠️ **附魔不再升档**:原版「附魔升一档」的 switch 只覆盖原版 4 档,自有档走 `default` 原样返回(各线一致,可接受)。
  - ⚠️ **解析面耦合(改语法必改)**:`scripts/verify/ChipCommon（已删除）` 与 `scripts/verify/verify_bountiful_pools.py`
    **正则解析 `ModItems` 的 `.rarity(...)`** 推断档位(前者决定进阶配方模板,后者核对赏金池数据层 rarity)⇒ 调用语法一变必须同步
    「正则 + 大写档名归一 + 表键(`UNCOMMON`→`LEGENDARY`)」,否则闸门按 COMMON 计算 ⇒ **假红/假绿**。
  - **赏金数据层**:稀有 → `RARE`、史诗 → `EPIC`、传奇 → `LEGENDARY`、普通 → `COMMON`(一一对应);
    ⚠️ **巅峰档与奇特档都没有数据层对应值 ⇒ 一律不得写入任何赏金池**(守门脚本 `$EXCLUDED_TIERS = @('PINNACLE','BIZARRE')`
    会对 `$null` 期望当场报错,fail-loud)。
  - **骰子按升级链配色**:基础 = 普通(白)、黄金 = 稀有(浅蓝)、钻石 = 史诗(粉紫)、合金 = 传奇(金)、
    **下界之星 = 巅峰(亮红,T4 奇异品阶)**;**赏金板的骰子池仅含 T0 普通和 T1 黄金档**。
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

- 立牌等级与潜能绑定立牌物品，另查玩家的对应潜能资格。与骰子的星级独立。
- 未佩戴骰子时筹码栏基础尺寸为 0。按当前骰子品阶与星级计算最终目标，满星下界之星骰子默认 8 格。
  - **`onEquip(SlotContext, ItemStack prevStack, ItemStack stack)` 的第 2 参是 prevStack、第 3 参才是刚装上的骰子**(Curios 5.14.1 `ICurioItem.java:81-90` / 9.5.1 `:83-92` 的 javadoc,与 `ItemizedCurioCapability#onEquip` 的 `(slotContext, prevStack, this.getStack())` 转发同构)。**禁止**把第 2 参当「刚装备的那件」用:往空槽装备时它是 `ItemStack.EMPTY`,按它推导的逻辑会**静默变成空操作**(2026-09-18 筹码栏「偶发不增加」的根因即此 —— 目标恒 0,只能靠 `curioTick` 每 20 tick 兜底,表现为「装备后要等约 1 秒」)。要「当前佩戴的那件」就**回读栏位**(`getStacksHandler("dice").getStacks().getStackInSlot(0)`),不要信任事件入参。(`onUnequip` 相反:第 3 参才是被卸下的那件。)⚠️ **同款参数误用已于 2026-09-24 全仓清完(六处)**:`AtmChipItem` / `StarCoinHammerChipItem` / `BankCardChipItem` / `BankCardUnlimitedChipItem` 的 `if (!prevStack.isEmpty()) return;` 全部写在第 3 参上 ⇒ **恒 return、装备时星光从未发放**(用户实报「所有银行卡都无法提供星光点数」)；`CursedSwordChipItem` 把「千咒刻印」写到第 2 参 ⇒ 往空槽装备时写进了 `ItemStack.EMPTY` **全局单例**并立刻丢弃；`FenSignItem` 的「装备时重置计时起点」同样恒 no-op。🚨 **更隐蔽的一条:一次性发放不能用「空槽守卫」挡重放** —— Curios 只持久化 `stacks`、**不持久化 `previousStacks`**(`DynamicStackHandler.previousStacks` 是纯内存字段,`deserializeNBT` 不写它)⇒ **登录 / 重生 / 切维度**后首 tick 的 `prevStack` 恒为空栈而槽里有物品 ⇒ `!ItemStack.matches(stack, prevStack)` 成立 ⇒ Curios **重放 `onEquip`**;而重放时 `prevStack` 恰好就是空栈 ⇒ `prevStack.isEmpty()` 守卫**放行**。故「装备时一次性发放」必须走**玩家级持久化闸门**(`claimEquipGrant`,见附件 `starlight_equip_grant_flags`):装备时置位、卸下时释放 —— 装卸循环照旧每次装备发一次,但不吃登录重放。**三线统一（2026-11-11 源码复核）**：「装备时一次性发放」的筹码（含银行卡-余额少/多 = 4/7）**全部**都必须走闸门；只有**不改变星光总量**的纯读取/显示路径才不需要闸门。旧下限型 `grantStarlightFloorOnEquip` / `getBasePoints` 已从三线源码删除，禁止复活。
  - **槽位尺寸只能用「自有 id 的绝对槽位修饰符」改写**:`removeModifier(id)` → `addPermanentModifier(new AttributeModifier(id, target, ADD_VALUE/ADDITION))` → `update()`(归零时**保留 0 值修饰符**;值未变时早退,否则每 tick 都会触发一次 `SPacketSyncModifiers`)。**禁止**用 Curios 的 `grow/shrink` 差值驱动 —— 它只在 `curios:legacy`(1.20.1 = 固定 UUID `0b0eabbd-4220-4e9f-bafb-34100da2bd7e`)这个**相对累加器**上加减,而尺寸是存档里的缓存值,读到一次偏差就永久漂移且不会自愈;1.2.x 旧实现留下的 legacy 修饰符必须在迁移时清除,否则与自有修饰符**叠加翻倍**(自有 id:1.21.1/26.1.2 用 `astral_dice:chip_slots`,1.20.1 用 UUID `a5d1c9e2-6f34-4b7a-8c21-0e5d9b3f7a64`)。
  - **尺寸是缓存值,必须有主动对账入口**:登录(`PlayerLoggedInEvent`)、数据包同步(`OnDatapackSyncEvent`,用 `LOWEST` 保证晚于 Curios 自己的处理器)、复活克隆(`PlayerEvent.Clone`)各按当前骰子重算一次 ⇒ `/curios reset`、同步丢包、旧存档残值都能自愈。`getStacksHandler(id)` 落空时**必须记 WARN**(禁止 `flatMap(...).ifPresent(...)` 这种静默 no-op:该支「Curios 时序/槽位表问题」与「有 handler 但尺寸没长」的修复方向完全不同)。
  - **收缩必须保护占用中的槽位**:先把目标抬到「最靠后的非空槽位 + 1」再改写,否则「骰子槽瞬时为空 ⇒ 目标读成 0」会把筹码连同槽位一起交给背包。看板娘立牌的 +1 只在**佩戴骰子时**生效(未佩戴骰子不给筹码栏)。
- 卡牌栏槽位**只由骰子星级决定**(与品阶/阶层无关):`DiceCurioItem.CARD_SLOTS_BY_STAR = {4,6,8,12}`(0★4 / 1★6 / 2★8 / 3★12,攻防各半);`DiceTier` **没有** `cardSlots` 字段。详见「物品一览 → 骰子」的「卡牌栏星级规则」。
- 赐福期间允许装卸卡牌。新装攻击牌在下一次赐福才计伤并消耗耐久，防御牌立即生效并正常消耗耐久。
- 骰神赐福持续时长现为**固定常量**:秒值 `GameplayConstants.DICE_BLESSING_DURATION_SECONDS = 60`,tick 派生值 `DICE_BLESSING_DURATION_TICKS` 在 `refresh()` 中按 ×20 计算;配置项 `dice_blessing_duration_seconds` **已删除**(历史上曾为配置项),引用一律经该常量,禁止硬编码。
- **公共配置版本号规则（用户裁决）** 仅在增删或修改配置项时将 `ModCommonConfig.CONFIG_VERSION` 加 1。纯常量迁移、文案和文档调整保持原值。此版本只用于配置升级，与 `mod_version` 分开。加载器不会主动升级已有的 `config_version`。注册配置前由 `ConfigMigration.prepare` 备份旧文件并写回版本号。公共配置 v13 起，物理客户端优先保留 `astral_dice-client.toml` 中已有的值，并从旧公共配置补齐缺少的显示选项。专用服务器只处理公共配置。
- 新增骰子:在 `ModItems` 静态块注册 `DiceTier` 即可(item 参数必须传 `Supplier` 延迟解析,禁止静态初始化调用 `.get()`)。同时需在帕秋莉手册 `entries/dice/` 新增条目(见「帕秋莉手册同步规范」)。
- 新增筹码需同步注册、模型、创造栏、筹码池、研究标签、图标、公开参数和文案。复核客户端显示与服务端装备限制。

## 星币钱包规范（Star Coin Wallet）— 必须遵守（2026-09-21 用户裁决）

### 面额与分层

- **面额**：`1 星币 = 1`、`1 星币袋 = 9`（常量 `economy/StarCoinCurrency` 的
  `STAR_COIN_VALUE` / `STAR_COIN_BAG_VALUE`）。改面额必须同时核对
  `StarCoinHammerChipItem.COINS_PER_BAG`（星币锤拆袋）与 `ResourceConversion.STARLIGHT_PER_COIN`
  （星光 2:1 换星币）—— 三处口径必须一致。
- **余额账本在前置库**：StarEngine 的 `economy` 包（`StarEngineEconomy` 对外 API +
  `EconomyStorage` 平台 seam + `StarCoinCommand` + `CommandPermissionGate`）；消费方只做「物品语义」
  （星币是物品、面额多少、物品栏怎么折算）。
- 库**不注册任何注册表条目** ⇒ 余额落**玩家持久化 NBT**（`starengine/star_coin_wallet`（各线 Storage 键 `WALLET_KEY = "star_coin_wallet"`），离线可读），
  由 `PlayerEvent.Clone` 显式复制 ⇒ **不受死亡掉落影响**。
- 修改库后按库仓约定更新版本并运行 `publishToMavenLocal`。三线同步设置 `starengine_version`，复核各自的硬前置范围和 `.github/workflows/build.yml` 中固定的 StarEngine 提交。核对本地实际解析的 JAR，防止同一坐标复用旧产物。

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

### 星币钱包配置

两份文件都沿用 `[star_coin_wallet]` 分组。

- `astral_dice-common.toml` 保留 `enable_star_coin_wallet` 和 `deposit_star_coin_on_obtain`，默认均为 true。钱包关闭时不创建按钮，自动入账也不生效。
- `astral_dice-client.toml` 保存 `star_coin_wallet_offset_x/y`、`star_coin_convert_offset_x/y` 和 `star_coin_bag_convert_offset_x/y`。Modern UI 边框开关在同一文件的顶层。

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

## Bountiful 赏金联动规范（可选前置）

- Forge 1.20.1 和 NeoForge 1.21.1 在 Bountiful 数据重载返回时以低优先级应用赏金规则。合并来源限于 Bountiful 自带的原版池、Astral Dice 内置池和已安装附属明确提供的池。锦致装饰及其他第三方覆盖不进入生效结果。
- 本模组池仅含普通和黄金级骰子、通用卡牌及材料。空白立牌提高权重，空白筹码和奇怪的问号只作为低权重奖励。专属牌、巅峰牌、可装备筹码和立牌不入池。魔力晶核沿用专属首领掉落。
- 三线的需求池、奖励池和悬赏令保持一致，填充货币池只在 NeoForge 数据中提供。新增条目须通过 `scripts/verify/verify_bountiful_pools.py` 的闭集、品质、权重和价值平衡校验。加载机制及附属接入方式见 [赏金联动说明](../bountiful-integration.md)。

## 战利品箱初次赠礼与战利品注入 — 必须遵守（2026-09-27 用户裁决）

**用户原话**：「玩家进入一个新世界（刚创建自身存档之后），开的第一个战利品箱子中必定包含一个空白骰子（如果装了较多模组导致物品太多，确保骰子必定出现，需要强行顶掉一个随机物品）。同时略微提高空白筹码的战利品获取概率。」
**裁决口径**：① 「空白骰子」= **`astral_dice:dice`（基础骰子）**（本模组无同名物品，只有 `blank_sign` 空白立牌 / `blank_chip` 空白筹码）；② 「第一个」= **每个玩家各一次（按玩家 × 按存档）**；③ 空白筹码 = **其余箱子 3% + 埋藏宝藏仍 100% 必出**。

### 首次开箱赠礼（`event/FirstLootChestHandler`，各线各一份）

- ⚠️ **必须容器侧直写，不得做成战利品池（GLM / `add_table`）**：原版 `LootTable#fill` 在「结果列表长度 > 容器空位数」时，`shuffleAndSplitItems` 末尾的 `Util.shuffle` 已把顺序打乱，随后 `for` 循环遇到无空槽即 `LOGGER.warn("Tried to over-fill a container"); return;` —— 是**整叠丢弃**而非丢弃数量 ⇒ 装了很多模组、箱子被塞爆时，塞进去的骰子会被随机抽签抽掉，「必定出现」不成立。现做法 = 玩家真正打开箱子时先按原版口径补货，再**直接 `setItem` 覆盖一个槽位**：优先**随机空槽**；整箱装满则**随机顶掉一个槽位**（= 用户要求的「强行顶掉一个随机物品」）。骰子不参与任何抽签。
- ⚠️ **必须显式 `unpackLootTable(player)` 再写入**：`RandomizableContainerBlockEntity#getItem/setItem/removeItem/removeItemNoUpdate/isEmpty` **都会先调 `unpackLootTable(null)`**（1.21.1 L50/59/68/77/86；26.1.2 L49/55/61/67/73）⇒ 若放任我方写入触发无玩家口径补货，会缺 `LootContextParams.THIS_ENTITY` 且不触发 `GENERATE_LOOT` 进度准则，与原版（`createMenu` 里带玩家补货）不一致。
- ⚠️ **必须挂 `PlayerEvent.Clone` 搬运标记**：标记存在 `Entity#getPersistentData()`（落盘于玩家 `.dat` 的 `NeoForgeData` / 1.20.1 `ForgeData` 段；根键 = `astral_dice`、字段 `first_loot_chest_done`），**不随实体克隆复制** ⇒ 不搬过去等于「死一次 → 再开箱」能刷第二次。不注册任何注册表条目。
- **触发面**：方块容器 = `PlayerInteractEvent.RightClickBlock` + 战利品表判据；实体容器（运输矿车）= `PlayerInteractEvent.EntityInteract` + `ContainerEntity`。**仅当战利品表 id 落在 `chests/` 前缀下才生效**（玩家自放箱子没有表 ⇒ 天然排除），排除 `chests/jungle_temple_dispenser`（发射器不是箱子）；箱子被方块压住 / 猫坐在箱子上（`ChestBlock#isChestBlockedAt`）跳过且**不抢先消费标记**。
- **大箱子两半**按方块状态的连接方向找另一半，要求同种方块、左右互补、朝向一致。任一半被挡时不预发赠礼。单箱、木桶和相邻的另一组双箱不参与配对。终端研究复用同一判据，打开时再核实菜单实际包含的容器。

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

### 战利品概率注入

- 分开核查普通箱、稀有箱、首次开箱、结构奖励与怪物掉落。读取当前表、标签和配置，避免在文档重复固化概率。
- 谜之闪存仅来自战利品箱。普通箱默认 8%，只出普通闪存。稀有箱默认 15%，可出霓虹。赏金、交易和开局赠送不提供闪存。
- 黄金星盘的精英及首领掉落检查钻石级以上骰子（含钻石级）。魔力晶核另查下界合金及下界之星级骰子。
- 两条 NeoForge 都要保留 FFAPI 路径。对比开启与关闭兼容时的最终战利品，防止缺注入或重复发放。
### 取证红线

- ⚠️ **1.20.1 产物被 SRG 重映射**（原版成员 → `m_XXXXX_`；NeoForge 两线不重映射）⇒ 开 jar 核符号时，1.20.1 **必须先用 `forge-1.20.1/build/moddev/artifacts/intermediateToNamed.srg` 把 `m_XXXXX_` 反混回可读名**再断言，否则会把 `unpackLootTable` / `isChestBlockedAt` / `setChanged` / `randomChance` 等**全部误判为「缺失」**（2026-09-27 实测踩坑）。
- 断言只落在**最终产物**上：解 jar 内 class → `javap -p -c -constants` → 断言 + **jar 时间戳晚于源码**。

## 骰战闪避与防御规范（Dodge & Defense）— 必须遵守

- 同一次命中共用分类。攻防差与骰点、战斗牌等分别核算。骰战和反击在减免前保底 1 点。
- 玩家与注册实体按骰子、武器及双方身份判定。普通怪物攻击未佩戴骰子的玩家时双方固定 1。敌对玩家间未佩戴者固定 1，持骰者正常掷骰。
- 守方点数更高或为 6 时按闪避率判定。攻击方被锁 0 时守方必闪避，锁零优先于迷幻海鲜汤。
- 普通格挡、反击、闪避和吸收分别核对实际扣血与回调。伤害类别、护甲和无敌帧规则见 `docs/features/damage-rule-registry.md`。
## 物品图标约定（Item Texture Convention）— 必须遵守

- **取图规则**:新物品的图标一律从仓库根目录 `images/` **按同名文件搜索**获取（通常为中文名，例如 `images/维生素药丸.png`、`images/肾上腺素-一般.png`），复制到 `src/main/resources/assets/astral_dice/textures/item/<注册名>.png`。
- 若 `images/` 中**不存在**该物品的同名文件，或存在**疑似但文件名不重名**的文件（命名相似、仅前后缀差异等），**直接向用户询问**确认图标文件，不得擅自使用其他图标充当正式图标、不得自行猜测改名。
- **品质由图标边框颜色决定（必须遵守）**:创建/新增**筹码**（以及遵循同一标准的其他物品）时，**必须查看图标（`images/` 原图或落地纹理）的边框颜色**来确定品质，不得凭感觉或沿用模板：**蓝框 = 稀有 `ASTRAL_DICE_RARE`**、**紫框 = 史诗 `ASTRAL_DICE_EPIC`**、**金框 = 传奇 `ASTRAL_DICE_LEGENDARY`**（2026-09-25 起为自有档，见 `ModItems` 顶部稀有度标准注释）。图标边框与代码 rarity 必须一致；若发现不一致，以图标为准修正代码，并同步 AGENTS.md 筹码表「品质」列。

## 帕秋莉图文手册规范（《恋的规则书》与《米米的设计稿》）— 必须遵守

三线共用 `common/src/main/resources/assets/astral_dice/patchouli_books/` 下的两本 Patchouli 图文书。

| 书籍 | 注册 id | 规格文档 | 编译 / 生成工具 |
|---|---|---|---|
| 《恋的规则书》（Ren's Rulebook） | `astral_dice:astral_guide` | `docs/features/ren-rulebook.md` | `node tools/compile_ren_rulebook.cjs <html路径>` |
| 《米米的设计稿》（Mimi's Design Notes） | `astral_dice:mimi_design` | `docs/features/mimi-design.md` | `node tools/compile_mimi_book.cjs <html路径>` |

- **共用结构**：`astral_guide/en_us/entries/rules.json`（正文 24 页 + 末两页目录）与 `mimi_design/en_us/entries/design.json`（正文 908 页、14 章、8 组双页状态速查）。这里的 `en_us` 是 Patchouli 回退目录，书名和简介沿用中英日三语翻译键。
- **获取与前置**：未安装 Patchouli 时不注册额外书籍物品、配方或创造栏入口；开局首次入服仅赠送《恋的规则书》（受 `give_guide_book_on_first_join` 与 `guide_book_given` 死亡保留守卫控制）；《米米的设计稿》由书和星盘无序合成。
- **动态键名与权限**：两本书的卡牌栏 / 立牌主动技能按键、研究许可与隐藏挑战状态均在客户端按实时状态渲染；改动《米米的设计稿》时需同步跑 `MimiBookTest`（见 `docs/features/mimi-design.md`），改动手册后运行 `python -B tools/audit_patchouli_keys.py`。
- **资源重载与缩放**：两本书需兼容资源包增补条目与资源重载，并兼顾无 Modern UI 与装有 Modern UI / ImmediatelyFast 的分辨率缩放校验。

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

- 同一个注入器按目标类分别计数。单个类内多个目标方法和多个 `@At` 可以合计，多次命中同一指令只计一次。`require` 为最小值，省略时按所属配置的 `defaultRequire`。`allow` 为显式上限，至少取 1 和有效最小值中的较大者。`expect` 为调试模式下的最小值。不要靠调低匹配数消除警报。
- 先构建对应平台的开发依赖，再运行 `python tools/audit_mixin_injection.py --hint-sources`。按各线 Gradle 版本定位本地 merged jar，用 `javap` 校验多方法、多位置和显式计数约束等敏感注入，输出描述符与可选项。退出码 0 表示检查通过，1 表示违规，2 表示证据不足。缺少构件、无法定位重载或不支持的敏感选择器不得视作通过。
- 三线护甲与韧性读取、26.1.2 死亡与存活结算各需同时覆盖两个位置。Forge 物品栏的两条 Redirect 分别命中一次。Forge 两处幽匿振动回调参数使用 `GameEvent`。新增特殊约束时补充 `tools/test_release_audits.py`。离线核验不能替代生产包重映射、数据生成及实际客户端加载检查。

## 编译产物上传规则（Build Deploy Rule）— 必须遵守

各子项目 `build.gradle` 已内置分发任务，`gradlew build` **构建后自动触发**，无需手动指定任务。部署目标按子项目区分：

> **整合包推送的分支口径（2026-09-17 用户裁决，必须遵守）** — 用户原话：「**该分支内所有内容均不推送整合包(严格),只推送到游戏测试目录。除非用户另行规定。**」据此的三项口径：
> ① **严格不推整合包**：`multi-dev-next` 上不向任何整合包目录写入任何内容 —— `pushToGame` 在**执行期**判定当前分支不在白名单即 `return`，只打印 `pushToGame: skipped — 分支 '…' 不在整合包推送白名单 …`；
> ② **只推游戏测试目录**：本仓库根 `run/<子项目名>/mods`（`pushToDevRun`）与仓库根 `build/libs`（`pushToRootBuild`）**保留**、照常随 `build` 触发，不受分支限制；
> ③ **需要时由用户另行规定**：仅当用户显式要求时才出包 —— 用 `-PdeployToPack` / `-PpackPush` 手动强推（跳过白名单），或把目标分支加入 `packPushBranches` 白名单；两种方式都属**用户另行规定**，代理不得自行启用。

**编译产物集中规则(必须遵守)**:任何版本的编译产物统一复制到**仓库根目录 `build/libs/`**(任务 `pushToRootBuild`,随各子项目 build 自动触发;按**本子项目完整版本后缀**清理旧产物,与其他版本互不误删)。根目录 `build/libs/` 为全部版本产物的统一交付目录。
归集或替换 JAR 时匹配完整后缀 `+forge_1.20.1`、`+neoforge_1.21.1` 或 `+neoforge_26.1.2`，避免误删另一条 NeoForge 线的产物。

| 子项目 | 项目测试环境(pushToDevRun) | 整合包/用户测试环境(pushToGame) | pushToGame 触发条件 |
|---|---|---|---|
| `neoforge-1.21.1` | `run/neoforge-1.21.1/mods`（仓库根 run/） | `D:\.minecraft\versions\狐の航空学 Voxy Edition\mods` | 随 build 触发；**仅发布线分支 `multi-main` 会真正推送整合包**，其它分支（含 `multi-dev-next`）**严格跳过**并只打印 `pushToGame: skipped — 分支 '…' 不在整合包推送白名单 …` |
| `forge-1.20.1` | `run/forge-1.20.1/mods`（仓库根 run/） | `D:\.minecraft\versions\1.20.1-Forge 模组测试\mods` | 随 build 触发；**仅发布线分支 `multi-main` 会真正推送整合包**，其它分支（含 `multi-dev-next`）**严格跳过**并只打印 `pushToGame: skipped — 分支 '…' 不在整合包推送白名单 …` |
| `neoforge-26.1.2` | `run/neoforge-26.1.2/mods`（仓库根 run/） | `D:\.minecraft\versions\26.1.2-NeoForge 模组测试\mods` | 随 build 触发；**仅发布线分支 `multi-main` 会真正推送整合包**，其它分支（含 `multi-dev-next`）**严格跳过**并只打印 `pushToGame: skipped — 分支 '…' 不在整合包推送白名单 …` |

规则要点：
1. **推送任务随 build 触发，但整合包推送受分支白名单限制**：`pushToDevRun`/`pushToRootBuild`/`pushToGame` 三个任务均由 `finalizedBy` 随 build 触发；**`pushToGame` 在 `doLast` 里先做执行期分支判定** —— 分支不在白名单 `packPushBranches = ['multi-main']` 内（或无法确定分支，如 detached HEAD / 无 `.git`）时只打印 `pushToGame: skipped — 分支 '…' 不在整合包推送白名单 …` 并 `return`，**不写整合包目录**（`multi-dev-next` 即属此类，见上方「整合包推送的分支口径」）。**`-PdeployToPack` / `-PpackPush` 仍被任务读取**（各线 `build.gradle` 均有 `def forcePackPush = project.hasProperty('deployToPack') || project.hasProperty('packPush')`，并在 `pushToGame` 的 `doLast` 里以 `if (!forcePackPush) { … }` 包裹上述白名单判定）—— 作用 = **跳过白名单手动强推整合包**（手动出包通道，保留）；强推时同时会触发「库 jar 与 mod jar 成对自检」的告警（1.21.1 / 1.20.1 原有，26.1.2 自 2026-09-17 接入库后同形）。
   ⚠️ **原文档此处曾称「该参数不再被任何任务读取（源码中仅存注释）」，与代码矛盾，已于 2026-09-17 以代码为准更正**（各线定义行/使用行：`neoforge-1.21.1/build.gradle:295`+`:335`、`forge-1.20.1/build.gradle:333`+`:381`、`neoforge-26.1.2/build.gradle:277`+`:314`）。
2. 推送时**先删除、后复制**:`pushToDevRun`/`pushToGame`/`pushToRootBuild` 三个任务均先清空目标目录中的旧产物、再复制新 jar,各目录只保留本次构建产物。清理匹配范围(**实测**,勿按"都会按后缀过滤"理解):forge-1.20.1 三个任务统一用 `/astral_dice-.+\+forge_1\.20\.1\.jar/`(仅带 `+forge_1.20.1` 后缀);`neoforge-1.21.1` 与 `neoforge-26.1.2` 的 `pushToRootBuild` 带**各自完整后缀**过滤(`contains('+neoforge_1.21.1')` / `contains('+neoforge_26.1.2')`,根目录 `build/libs/` 多版本共存,不得写成宽泛的 `+neoforge_`);`neoforge-26.1.2` 的 `pushToGame` **同样**带 `contains('+neoforge_26.1.2')`(2026-09-17 收紧:整合包目录属用户环境,不得误删其它分支放进去的产物),仅 `pushToDevRun` 与 1.21.1 侧的 `pushToGame` 匹配**任意** `astral_dice-*.jar`(这两个目标目录本身只放单一版本,故无需过滤,同时也保证旧版本号残留会被清掉)。
3. 整合包根目录不存在时（如 CI 环境）`pushToGame` 自动跳过并仅输出警告，不影响构建。⚠️ 因此**静默不部署**是最容易发生的形态，且**本类缺口已实测复发两次**：① 26.1.2 侧长期指向并不存在的 `D:\.minecraft\versions\26.1.2-NeoForge_26.1.2.109`；② **2026-09-29 实测** —— 1.20.1 与 26.1.2 两侧**同时**指向已不存在的 `1.20.1 模组测试` / `26.1.2 模组测试`（整合包目录已被重命名为带平台后缀的 `1.20.1-Forge 模组测试` / `26.1.2-NeoForge 模组测试`），产物停在上次路径尚存在的时刻。⇒ **`packModsDir` 禁止凭命名规则推测**：换机、整合包改名或新开子项目后，必须 `ls D:/.minecraft/versions/` 核对**本机实测存在**的目录名，并在构建日志里确认出现 `pushToGame: pushed … -> <目标>` 一行（两条线都要各看一遍——只改一侧是常见疏漏），**不得只看 `BUILD SUCCESSFUL`**。
4. forge-1.20.1 子项目产物分两级：`pushToDevRun` 取 `build/devlibs` 未重混淆 jar（dev 环境 Mojmap 名），`pushToGame` 取 `build/libs` 重混淆 jar（生产 SRG 名），推错方向会 `NoSuchFieldError`——不要改动该取值逻辑。
5. **禁止自动启动 runClient / 冒烟测试（自动化测试流程子配置例外）**：无流程的手动 runClient / 冒烟测试一律禁止，游戏内验证默认由用户手动运行；**仅当经「自动化测试流程（Automated Testing）」子配置（见下方章节）启动的自动化 runClient 允许**，且必须按该流程执行并产出报告。
   **⚠️ 2026-09-27 用户裁决——进一步收紧：禁用批量编排，改为纯手动下达命令。** 测试台保留「单条用例执行」与「手动命令注入」两种能力，**禁掉一切自动批量编排**。落地形式 = **运行时闸门**（可开关恢复，改动可逆可审计），拦截清单与放行清单见 `scripts/test/TESTING-SPEC.md`。要点：

   | 被拦 | 触发形态 | 拒因 |
   |---|---|---|
   | 全流程 | `bash scripts/test/win/mt.sh` **无 `--phase`** | 各线顺序自动跑完 P→B→E→L→C→R |
   | 整目录批量 | `mt.sh --phase cases` **无 `--case`** | 自动跑完该线全部用例 |
   | 报告收集 | `mt.sh --phase report` | 收集自动跑出来的结果 |
   | 各线顺序 | 单阶段 **无 `--version`** | 对各线顺序批量执行 |

   **放行**：`--phase env` / `build` / `world` / `launch` / `stop`（须带 `--version`）、单条 `--phase cases --case <X>`；临放行开关为 `--allow-auto` 或 `MT_ALLOW_AUTO=1`（拦截退出码 `2`，stderr 含 `MT_AUTO_DISABLED:`）。
6. **自动本地提交 + 禁止自动推送 GitHub**：按根 `AGENTS.md` 第 3 / 8 条执行早提交、勤提交；所有远程 `push` / `tag` / 发布仅在用户明确要求时执行。
7. **编译后必须先清除 `run/mods` 中旧的本模组 jar,再置入新产物(必须遵守)**:每次执行版本编译(`gradlew :neoforge-1.21.1:build` / `:forge-1.20.1:build` / `:neoforge-26.1.2:build` / `build`)后,对每个 `run/<子项目名>/mods`(即 `run/neoforge-1.21.1/mods`、`run/forge-1.20.1/mods`、`run/neoforge-26.1.2/mods`)按**先删除、后复制**的固定顺序处理:
   1. 先删除该目录下本模组的**全部**旧 jar——匹配任意 `astral_dice-*.jar`(含版本号不同/旧 `-rcN`/旧后缀的残留),不按后缀过滤;
   2. 确认目录内已无本模组 jar 后,再把本次构建的新产物复制进去。
   **禁止"直接覆盖式复制"**(旧版本号 jar 与新产品并存时游戏会同时加载两个本模组副本,导致行为异常甚至 `NoSuchFieldError`)。判定通过:该目录内本模组 jar **有且仅有一个**,且文件名版本号与 `build/libs` 本次产物一致、修改时间不早于本次构建。
   `pushToDevRun` 已内置该"先删后拷"逻辑(见上表第 2 条),本规则为**代理侧的强制复核要求**——自动推送失败后手工补推、或临时手工部署时同样必须遵守该顺序。

> 「发送到整合包」即上表 `pushToGame`：**随 `gradlew build` 触发**，无需额外参数 —— **但只有发布线分支 `multi-main` 会真正推送整合包**；其它分支（含 `multi-dev-next`）**严格跳过**，只打印 `pushToGame: skipped — 分支 '…' 不在整合包推送白名单 [multi-main] 内`，整合包目录不被写入、旧 jar 也不会被删。开发分支每次更新的默认落点是 `run/<子项目名>/mods`（`pushToDevRun`）与仓库根 `build/libs`（`pushToRootBuild`）。

### 版本核对与本地提交

1. 依照所属宿主规则核对三线 `mod_version`、`starengine_version` 与 `CHANGELOG_ZH.md`、`CHANGELOG.md`。
2. 若修改语言文件，对三个子项目分别运行 `python tools/check_lang_sync.py --line <子项目>`。
3. 核对受影响平台的构建和验证结果。完成独立改动后本地提交，并按 [工程参考](PROJECT-REFERENCE.md) 在当前工作树归集各线的生产包与匹配的库。
4. CI 的分支推送仅监听 `multi-main` 和 `multi-dev-next`，发布步骤另有事件与版本条件。远程推送和发布按根目录 `AGENTS.md` 的授权范围执行。

### CurseForge 上传（2026-09-30 起；**发布动作，与本地部署无关**）

- 工具 = `tools/curseforge_upload.py`（**纯标准库**）。**`--dry-run` 是默认动作** —— 先看计划，确认无误再去掉它。
- 凭据解析顺序：`--token` > 环境变量 `CURSEFORGE_TOKEN`（CI 用 GitHub secret）> `<仓库根>/.curseforge/token`（**已 gitignore，不入库**）。⚠️ token 是账号级凭据，任何情况下都不得写进入库文件。
- ⚠️ 站点域**必须**是 `minecraft.curseforge.com`（换 `www.` 会拿到**另一个游戏**的版本表）；**直连必被 Cloudflare 403**（加浏览器 UA 也无效）⇒ 本机一律加 `--proxy http://127.0.0.1:7897`。
- 版本 id **动态解析**（`/api/game/version-types` + `/api/game/versions`，缓存 7 天），提交的 `gameVersions` = `Client` + `Server` + MC 版本 + 加载器。
- 项目 `projectId = 1662159`（slug `astral-dice`）；完整实测口径与踩坑见 `scripts/test/TESTING-SPEC.md` **附录 A 续 33**。
- **CI 触发条件（以 `.github/workflows/build.yml:630-633` 为准）**：仅当 `push` 到 **`multi-main`** 且 `steps.tag.outputs.created == '1'`、`refs/tags/*` 或 `workflow_dispatch` 时执行 CurseForge 上传（`CURSEFORGE_TOKEN` 缺失直接硬失败）。**`multi-dev-next` 的普通 push 不会自动上传 CurseForge**。


### Modrinth 状态（2026-10-23 起）

- 不启用 Modrinth 商店上传。
- **`maven.modrinth:` 依赖源保留**（三线 `build.gradle` 依赖、测试模组下载与 `tools/check_mod_sources.py` 校验），禁止误删。

## 自动化测试流程（Automated Testing）— 必须遵守（子配置）

### 授权与隔离

- 启动客户端或服务端之前必须获得用户对本次实机范围的明确授权。未授权时仅做静态检查与离线验证。
- 仅操作测试实例，不更改个人存档、系统音量和其他程序。三线串行测试，一次只保留一个测试客户端。
- Windows 使用 `scripts/test/win/README.md`，Linux 使用 `scripts/test/linux/README.md`。用例约定见 `scripts/test/TESTING-SPEC.md`。
- 核对当前构建的版本、来源和摘要，检查依赖与加载器。客户端启动后 90 秒仍未正常加载，或停在报错界面时，保存证据并停止本轮测试实例。查明原因后再试。
- 按测试台约定使用 AutoJS。标准窗口 1920×1080，界面尺寸 2，游戏音量 20%。分辨率专项单列实际设置，测试后恢复。
- 测试世界开启立即重生。超平坦避免史莱姆与无关生物干扰。需要验证 AI 的目标按该项测试要求处理。

### 判定与清理

- `python scripts/test/lib/mt_case.py validate --require-judgment` 检查用例。校验通过仅代表用例满足离线结构要求。
- 每项功能写清前置、操作、可观测结果、对照和恢复步骤。进入世界、日志无崩溃或通道连通不能单独证明功能成功。
- 记录被测版本、环境、实际结果与失败原因。缺依赖、缺证据、未测、未通过需分开写。界面任务保留用户要求的截图。
- 结束后关闭本轮实例，恢复临时设置。报告使用 `scripts/test/reports/_template.md`，不得提交临时测试包、旧报告或个人存档。
## NeoForge 上游 BUG 补丁（neoforge_fixes）— 必须遵守

> 注：下文字节码取证基于 NeoForge `21.1.235`，当前 `neoforge-1.21.1` 已升至 `21.1.268`；升级时需按目标版源码复核补丁是否仍触发。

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

- 内置队伍由服务端管理，FTB Teams、OPAC 和原版队伍仅作为批量邀请来源，接受邀请后独立管理。参见 `docs/features/party-system.md`。
- 非队友默认中立。主动交战后双方临时敌对，死亡或下线解除。队长指定的固定敌对独立维护，不随临时状态一起清除。
- 注册生物按公开参与者接口判定与主人的关系。友方、其他玩家和玩家型实体不能互换，逐个核对技能的目标定义。
- 目标选择器预览与服务端二次校验使用相同身份、关系、维度和距离条件。明确要求只作用真人的技能不放宽到全部注册实体。
- 友方增益不能因施放者卸牌而被连带清除。敌方控制按施放来源解绑，避免影响另一名施放者。
- 公共全体事件按同服在线非旁观玩家结算。调查阶段单独判断秘密侦探和本队成员，禁止混入公共池。
## 管理员调试命令 `/astralparty`（Admin Debug Commands）— 必须遵守

**定位**:本命令是**正式管理员功能**,随 jar 发布(不加 dev/测试专用开关、不加配置开关、不做「仅调试模式注册」),**只在服务端**注册与执行(`RegisterCommandsEvent` 的服务端命令派发器 + `CommandSourceStack` 的 `ServerPlayer` 路径,不存在仅客户端生效的分支);入口唯一 = `requires(src -> src.hasPermission(2))`——根字面量与每个子命令都带该门槛,**禁止**任何降低门槛的旁路(配置项、非 OP 别名、客户端旁路)。实现位于 `command/AstralPartyCommand`(两子项目各一份,API 差异见本节末)。

| 子命令 | 语义 | 作用范围 |
|---|---|---|
| `cleareffect [目标]` | 清除**全部本模组效果**（`ModEffects.ALL`，活视图；2026-12-19 实读三线为 95 / 95 / 96 个） | 排障兜底(含立牌主动效果) |
| `clearcardeffect [目标]` | 只清**效果牌施加的效果**(`EffectCardPeriod.effectPendingEffects()`,9 个) | 出牌锁第 ③ 条的**最小**解锁手段 |
| `resetcardlock [目标]` | 重置出牌锁的 **①②** | **仅效果牌轮次**,不含立牌锁定态 |
| `resetcardcolddown [目标]` / `resetcardcooldown [目标]` | `resetcardlock` 的**别名**(原话拼写 + 拼写正确版) | 与主字面量**共用同一实现**,禁止写第二份逻辑 |
| `finishsigncooldown [目标]` | 立即**结束立牌主动技能的玩家级冷却**(把 `sign_active_cooldown_end` 写成当前时刻) | **只结束冷却计时** —— 不碰锁定(生效中)态、不碰冷却基准 `sign_active_max_cooldown`、不碰蛟龙强制冷却硬闸门;不带数值参数 |
| `dump [目标]` | **只读**转储本模组自身的关键状态为 `APDUMP\|<组>\|<键>=<值>` 行 | 排障与自动化断言取数;**不改变任何状态** |

目标参数可选(`@a`/玩家名),省略时作用于执行者自己;执行者不是玩家且未给参数、或选择器解析不出玩家时返回可读失败文案而**不抛异常**。反馈文案一律走 lang key(`command.astral_dice.astralparty.*`,经 `Component.translatable`),禁止内联文本。

**出牌锁的唯一判据**(2026-09-30 起,判据见 `EffectCardPeriod#isBlocked`):**出牌数达当轮上限**(`isBurstFull`)—— `isBlocked` 只返回它。冷却进行中**不**拦(玩家仍可用掉本轮剩余出牌数);原第 ③ 条「效果待定」(`isEffectPending`)**已废除**。

- `resetcardlock` **只解 ①(出牌数)与出牌冷却** —— 调 `EffectCardPeriod.forceResetRound(player)`:出牌数、出牌冷却、全部「每轮一次」标记一并归零(⚠️ 2026-10-05 起电击手套**已无**玩家级武装状态,原先随本条一并复位的 `ElectricGloveChipItem#disarmAoe` **已移除**)。**明确不做 ③**:不清 `EFFECT_PENDING_SOURCES` 对应的效果、**不清立牌锁定态 `sign_active_lock_*`**、不补 `onRoundFullyReset` 回调。该入口对「未处于任何轮次状态」的玩家**幂等安全**(全是无条件写默认值,不读旧值)。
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

- **输出格式**:每个目标玩家一段,段首一行 `APDUMP|HEAD|<玩家名>=<UUID>`;其后每行固定为 `APDUMP|<组>|<键>=<值>`,分隔符固定为 `|`。组固定为 `LOCKRAW`(出牌锁原始值:`game_time`、`effect_card_cooldown_end`、`effect_card_play_count`、`effect_card_bonus_plays`、`living_page_cycle_bonus`、`max_allowed`、`remaining_block_ticks`)、`LOCKDERIVED`(`is_burst_full`/`is_cooldown_active`/`is_effect_pending`/`is_blocked`)、`SIGN`(`sign_active_lock_sign`/`sign_active_lock_end`/`sign_active_reduction_pool`/`sign_active_lock_grace_end`/`sign_active_lock_played`/`sign_active_cooldown_end`/`sign_active_max_cooldown` + 派生 `is_sign_active_locked`)、`EFFECTS`(每行 `effect=<注册id>|amplifier=<n>|duration=<n>`)、`PENDING`(每行 `source=<稳定标识>|effect=<注册id|none>|is_active=<bool>|remaining=<n>`)。
- **约定**:数值一律十进制、tick 用 long、布尔用 `true/false`;**`APDUMP` 行内不得出现颜色码(§)**——颜色码会破坏正则;`APDUMP` 正文**不走 lang key**(它是机器格式),只有紧随其后的人类可读摘要走 lang key(`command.astral_dice.astralparty.dump.summary`)且**不得**带 `APDUMP|` 前缀。同时走**两条通道**:`source.sendSuccess(...)`(玩家 chat)与 `LOGGER.info(...)`(保证进 `latest.log`,不依赖 chat 渲染)。多玩家按选择器顺序输出,段内行序**固定**(键序写死;效果组按注册 id 序数排序;来源组按注册顺序;禁止依赖任何 `HashMap` 迭代序)。
- **原始值优先于派生值**:断言一律锚定 `LOCKRAW`/`SIGN`/`EFFECTS`/`PENDING` 的原始值。`LOCKDERIVED` 组与 `SIGN` 组的 `is_sign_active_locked` 是**判定入口字段**(它们的布尔值由多条原始值实时推导),行尾固定带 `|assert=forbidden` 标记——**禁止作为断言落点**,只作人工参考。

**能力边界(红线,违反即不合格)**:命令只做「**重置 / 清除 / 只读转储本模组自身状态**」这一件事。**不得**新增 —— ① 任何资源给予/设置(物品、卡牌、筹码、星币、星光、治愈、剑气层数、最大生命…);② 任何「把任意数值/状态设成任意值」的通用写入(如 `seteffect <效果> <时长>`、`setcooldown <tick>`、`setplaycount <n>`);③ 跨玩家扩散(默认只作用于执行者,给了选择器才作用于该玩家;**禁止**隐式作用于全体或影响选择器之外的人);④ 被任何游戏内正常玩法路径调用,或为「方便测试」在产品逻辑里加调试分支/后门;⑤ 去动原版或其它模组的玩家状态(如光灵箭施加的 `GLOWING`、经验、背包)。判定不清时的默认答案是**不做**。

**实现纪律(三条)**:

1. **效果移除只走 `ModEffectRemoval` 内部通道**:`ModEffectEvents.onModEffectRemovalPrevented` 会拦截并取消**全部 `astral_dice:` 命名空间效果**的外部移除(牛奶/`/effect clear`),直接 `removeEffect` 会让命令**完全无效**。走内部通道另有两个附带收益(**不要**另行重写):`onEffectTimerForget` 遗忘 `effect_timer_ends`(否则 `EffectTimerGuard.tick` 的 `inst == null` 分支会把效果**原样施加回来**)、`InvestigationEventUtil.onUndercoverRemoved` 清 `undercover_source`。
2. **只清与所清效果「同生共死」的耦合状态**:`fate_active_until`(效果只是显示,功能由附件驱动)、`weak_mark_source`(印记来源归属,唯一读取点被 `hasEffect` 守卫)。**不动**玩家资源与进度计数器(`healing_points`/`healing_timer_end`、`investigation_stage`、`cursed_sword_*`、`empower_decay_at`)与立牌锁定态 `sign_active_lock_*`(后者由玩家级 tick `tickSignActiveLock` 自动迁移为冷却:无空档、无残留)。**不得**去清原版效果(如 `marked` 的伴生 `GLOWING`)——已知后果:清掉 `marked` 后发光按自己的计时自然结束,期间可能短暂出现「发光但无标记」;这是该边界下的既定取舍,不要"顺手修"。
3. **只读入口**:`ModEffects.ALL`(派生自 `DeferredRegister#getEntries()` 的活视图,新增效果自动纳入)、`EffectCardPeriod.effectPendingEffects()`(由效果待定注册表去重派生)与 `EffectCardPeriod.effectPendingSources()`/`effectPendingSourceIds()`(同一注册表的逐条只读视图 + 稳定来源标识,供 `dump` 输出每条来源自己的 `isActive`);两子项目保持一致,**禁止**改成手写清单(必然漂移)。
4. **⚠️ 禁止在 `MobEffectEvent.Expired` / `Remove` 回调里新增或移除效果(2026-09-25 实测;违反即静默 bug)**:原版 `LivingEntity#tickEffects` 的顺序是「**先发 `Expired`、后 `iterator.remove()`**」,而它对 `activeEffects` 用的是 for-each + `iterator.remove()`;处理器此刻若 `addEffect`/`removeEffect`(= 结构性修改该 map),`iterator.remove()` 就抛 `ConcurrentModificationException`,而原版把它 `catch (ConcurrentModificationException) {}` **静默吞掉** ⇒ **该效果本拍不被移除**,其 duration 已为 0 ⇒ 下一拍 `tick()` 直接返回 false ⇒ **`Expired` 每拍再发一次**,回调里的副作用被**逐拍重放**,直到「不再改 map」为止。⚠️ **降层类效果的镜像必然命中**:原版 `MobEffectInstance#update` 只接受更高的 amplifier ⇒ 降 1 层必须「先 `removeEffect` 再 `addEffect`」。**判据/范式**:这类「效果结束时的副作用」一律**登记到下一 tick 的服务端 tick 末尾**执行 —— 1.21.1/26.1.2 用 `ServerTickEvent.Post`、1.20.1 用 `TickEvent.ServerTickEvent` + `phase == Phase.END`;既有先例 = `MarkManager#PENDING_DECAY`(标记减层)、新增 = `DiceCombatEvents#BLESSING_END_PENDING`(赐福结束的立牌减层:怪力侦探「推理时间」/ 枪匠「弱点识破」)。⚠️ **实测代价(两轮逐 tick 采样)**:一次赐福结束时的减层次数**恰等于当时层数**(4 层 ⇒ 连扣 4 拍直接归 0),即用户所报「骰神赐福结束变成全扣」;同批还会**放大**赐福结束段的全部其它副作用(用不完银行卡发星币、骇客刷新被动并发牌、大碗炖肉治疗、蛟龙/星币锤清锁存)——修好本陷阱即一并归位。⚠️ 仍存疑(未取证、勿据传闻改):`MarkManager#onMarkExpired` 的 `EffectTimerGuard.apply(GLOWING)` 在 GLOWING **缺失**时会 `put`(结构性)⇒ 理论上同类风险;正常路径下标记与发光同寿命、`update` 路径不结构性,故未观察到风暴。

**两版本 API 差异(已用本机 moddev 反编译源码核对)**:①「全部效果」集合的元素类型 —— 1.21.1 `DeferredHolder<MobEffect, ? extends MobEffect>`(本身即 `Holder<MobEffect>`)/ 1.20.1 `RegistryObject<MobEffect>`(需 `.get()`);② 移除签名 —— 1.21.1 `LivingEntity#removeEffect(Holder<MobEffect>)` / 1.20.1 `LivingEntity#removeEffect(MobEffect)`;③ 命令事件 —— 1.21.1 `net.neoforged.neoforge.event.RegisterCommandsEvent`(GAME bus)/ 1.20.1 `net.minecraftforge.event.RegisterCommandsEvent`(FORGE bus);④ **效果待定来源的 `effect()` 返回类型**(`dump` 的 E 组用)—— 1.21.1 `Holder<MobEffect>`(注册 id 经 `Holder#unwrapKey()`) / 1.20.1 `MobEffect`(注册 id 经 `BuiltInRegistries.MOB_EFFECT.getKey(effect)`);⑤ **`getEffect`/`hasEffect` 的入参**随之不同(1.21.1 收 `Holder<MobEffect>`,1.20.1 收 `MobEffect`);⑥ `LOGGER` 在 `AstralDiceMod` 里是 **private**,两个子项目的命令类各自声明 `LoggerFactory.getLogger(AstralPartyCommand.class)`。命令树、权限门槛、参数形态、文案与 **`APDUMP` 行的组名/键名/行序**两版本逐字一致。**新增子命令前必须重读本节的能力边界。**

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
- **权威表**：`tools/sign_display_names.json`（**当前 43 条**，含 `blank`；updated `2026-12-15`；字段 `id` / `zh` / `en` / `ja` / `wiki_page` / `note`）——**这是本仓立牌命名的唯一事实源**，改名字先改表再改三线 lang。

### 门禁
```
python tools/verify_sign_display_names.py      # 期望 GATE: PASS
```
三项判据：① **三线**（`neoforge-1.21.1` / `forge-1.20.1` / `neoforge-26.1.2`）的 `item.astral_dice.<id>_sign` 必须与权威表**逐字一致**（zh 只读，`--strict-zh` 才判失败）；② EN 任意文案不得再出现 `<旧职称>(?:'s)? ?[Ss]ign`（20 个旧职称，含 Secret Detective / Boss / Cult Leader / Bartender / Sister …）；③ JA 不得含 `超天酱` / `地雷女` / `怪力乱神`。表与 lang 的立牌 id 集合也必须一致。

### 对照表（2026-10-26 实测：连 wiki 30/30 一致，2 条 wiki 无条目）
完整 43 条对照表请直接读取 `tools/sign_display_names.json`（或运行 `python -B tools/verify_sign_display_names.py` 校验，2026-12-19 实测 `GATE: PASS`）。

### 沿革
- 2026-10-26：本规则成文；EN 每线改 58 处、JA 每线改 23 处（含 2 处「怪力乱神」散句），zh 零改动；新增 `tools/sign_display_names.json` / `tools/sign_names_from_wiki.py` / `tools/verify_sign_display_names.py`。
- 历史遗留：`CHANGELOG.md` 里 57 行含旧职称名属**历史记录**，按「只追加不改旧条」保留，另加新条目说明改名。

## 多宿主接手与本地交付规则（Codex / Gemini）

- Codex 宿主以 `docs/agent/AGENTS-codex.md` 为正本，代码写完后运行其内建 Agent Review；Gemini 宿主以根 `GEMINI.md` 为正本，作为第二开发者负责独立审查、测试验证与结论报告；DSH 与 Kimi 按各自正本执行。
- 默认在本地提交并归集产物。提交后本工作树根 `build/libs/` 须包含三条开发线各自匹配的 Astral Dice 和 StarEngine 生产 jar。仅文档或 CI 改动可复用已核验产物。
- 仅正式版的主线新标签或匹配的正式版标签推送会自动上传 CurseForge。预发布须从匹配标签手动勾选 `cf_apply`。`cf_only` 定向补传仅校验指定平台的版本，GitHub Release 始终要求三线同版。`multi-dev-next` 普通推送只做构建验证。推送、打标签、GitHub Release 和 CI 补传须由用户明确下达。
