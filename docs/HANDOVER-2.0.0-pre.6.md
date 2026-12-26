# Astral Dice 2.0.0-pre.6 进度总结与交接文档

> 生成时间：2026-12-26（Asia/Shanghai）
> 本文档仅记录经实读命令核实的仓库状态、版本、提交与资产；后续请以实时 `git` / `gradle.properties` 输出为事实源。

## 一、基线与版本信息

| 项目 | 实测值 |
| --- | --- |
| 主仓路径 | `D:/MCProject/astral_dice_multiloader` |
| 当前分支 | `multi-main`（领先 `origin/multi-main` 69 个本地提交，**全部未 push**） |
| 交接前代码 `HEAD` | `e22a5470cae3152ce624e0fb234d09f0174fc222` |
| 三线 `mod_version` | `2.0.0-pre.6+forge_1.20.1` / `2.0.0-pre.6+neoforge_1.21.1` / `2.0.0-pre.6+neoforge_26.1.2` |
| 固定前置 `starengine_version` | `2.0.0-pre.2` |
| StarEngine 仓 | `D:/MCProject/starengine` · 分支 `main` · `516ba9a545edb8a4a6f3a47a376c70e62293bc90` · `lib_version=2.0.0-pre.2`（三线已发布到本机 Maven，工作树干净） |
| 旧版 `legacy` 分支（1.6.4） | 已停更，仅作留档，禁止修改或回移补丁 |
| 其他工作树 | `astral_dice_multiloader-next`（`multi-dev-next`）等保持独立，禁止跨树同步产物或误改 |

### 最新归档产物（`build/libs/`，对应 `e22a5470c`）

全部 6 份 JAR 均已核验 `META-INF/jarjar/` 为空（`jarjar=0`）且不含 `.cache/` 条目（`cache=0`）：

| 文件 | 大小 (B) | SHA-256 |
| --- | ---: | --- |
| `astral_dice-2.0.0-pre.6+forge_1.20.1.jar` | `12372020` | `9beb0b0f0cb2f0126d4075c089455773144f71577a48f5dc1fa37f53918da9dc` |
| `astral_dice-2.0.0-pre.6+neoforge_1.21.1.jar` | `12342596` | `0aff7af3f53c5503b2a3b68b0b6e5395e151676bf19bb28afe359acc22ac8373` |
| `astral_dice-2.0.0-pre.6+neoforge_26.1.2.jar` | `12444613` | `db87491a27b9031df9c15ef4c712cf2fea382ccdce1b807c15cd86b224d60022` |
| `starengine-forge-1.20.1-2.0.0-pre.2.jar` | `750139` | `3b5d97782d06b584733b94756b2db3bf3074da9fa43a3145a6bea1e8ec43cbe0` |
| `starengine-neoforge-1.21.1-2.0.0-pre.2.jar` | `786327` | `6f13f4e6da54b2552134b6118e6b9b24f06a2d90cf57f76fc72887844ca80126` |
| `starengine-neoforge-26.1.2-2.0.0-pre.2.jar` | `944212` | `f63ec341e632a6b253ad265e4c16488cf2aee16b1ee5fd4a213217fa14c50ea1` |

## 二、此前更新内容总览（`2.0.0-pre.3` → `2.0.0-pre.6`）

### 1. `2.0.0-pre.3`（基准提交 `b9ac399b2`）

- 统一战利品箱与击杀分级掉落控制器（Boss > 精英 > 普通敌对怪），扩充 121 条可选精英怪条目与 2 条 Boss 条目。
- 队伍邀请（单人与批量导入）、同意、拒绝、固定敌对设置与解除增加带 `[星之骰戏]` 前缀的双向聊天通知。
- 适配 Xaero 世界地图与 Xaero 小地图服务端追踪同步（与 FTB Teams / OPAC 同队时自动退让防重复）。
- 客户端本地将同队成员头顶名牌与 Tab 列表名字显示为黄色（不改原版计分板）。

### 2. `2.0.0-pre.4`（基准提交 `30dad066d`）

- 更新派对社区终端「谜之闪存-霓虹」（阿尔）默认与结题头像，并同步《恋的规则书》第 18 页；空终端中央增加“请插入闪存”提示；对话发言人为“我”时姓名显示为明黄色。
- 为「谜之闪存-弹性」（治愈）接入右键收获/自动补种、范围锄头与批量播种前后快照探针（兼容夸克、连锁挖矿、铁砧工艺等模组）。
- 重做「弹性」种植与繁殖任务为任意 4 种作物与 3 种动物；归档离线手册源文件并四语重编译《恋的规则书》第 19 页。
- 重做「显眼」（标记）任务：光灵箭 × 24 → 末影珍珠 × 12，跨界追缉重做为 2 维度 8 种精英怪；同步四语《米米的设计稿》。
- 重调星盘与黄金星盘在各等级战利品箱及精英怪击杀（按骰子阶级）中的掉落概率；全部 5 枚闪存子任务首次完成弹出 ActionBar 提示。

### 3. `2.0.0-pre.5`（`aaf954375` → `c6a269f78` 定版）

- 修复看板娘主动技能刷牌会产出专属牌与全力攻击的问题，统一走常规随机牌池。
- 优化终端界面：底部进度文字随闪存主题变色、多页详情右上角页码指示、取消 5 枚闪存首项合成前置并改为直接提交、优化四语文案可读性。
- 全面重做 5 枚谜之闪存任务（弹性、显眼、镀金、漏电、霓虹）：扩充精英判定（原版增补 + 生命 ≥30 或换算防御 ≥10）、首领与精英并列计入、Jade 精英/首领染色标识、绿宝石骰子 5 名不同村民各 5 笔交易、第三方容器与非精准采集适配、强化拒止无仇恨吸附、霓虹取消顺序限制并兼容模组/数据包结构。
- 61 条非瞬态 ActionBar 迁至带前缀聊天消息，新增 28 条接收端通知。
- 哈基米立牌主动冷却缩短至 2:00；全部 4 位 AI 娘 Token 说明移至 Shift 升级页（同款粉色配色）并优化钱包面板文案。
- 清理三线共 45 份未引用旧战利品表；同步 4 份设计表格与梯度榜至 `2.0.0-pre.5`。
- 新增扫地机立牌潜能激发（隐藏幸运且不覆盖更强/更长外部幸运药水、步行阈值减半、主动附加抗性提升与抗火）并调整 LV5；20 张被动属性立牌加成同步计入顶部数值栏（含赛克斯、墨影等客户端同步修复）。
- 新增「首次结题」「全部归档」「全功率清扫」成就；修复 NeoForge 1.21.1 / 26.1.2 未记录非玩家目标扣血导致战斗成就无法结算的问题；同步四语《米米的设计稿》（454 篇 / 908 页）。

### 4. `2.0.0-pre.6`（`37d652a33` → `e22a5470c`，开发中 / 尚未定版）

- **战斗、状态与事件平衡**（`c71475821`、`92daf46e5`）：
  - 「暗影突袭」移除黑暗效果，攻击敌对生物 3 秒内移除仇恨（每个生物限一次），对玩家不触发反击且不受反击伤害。
  - 「闪避反击」耐久改为 50，常规受击消耗耐久，闪避成功仅获得 1 层反击（下次被攻击触发，不同次触发）。
  - 合并「美工刀-初级 / 锋利」为单一「美工刀」状态指示器（等级表示触发数，沿用锋利图标）；装备「全力攻击」且处于骰神赐福期间显示同名状态指示器（复用全力攻击图标）。
  - 「以毒攻毒」延迟效果改为生命恢复（时长 30 秒不变）；「问题外卖」伤害频率改为每 3 秒一次、最多 5 次。
- **目标选择器、3D 定位标与 HUD**（`37d652a33`、`85884a166`、`088468657`、`df5855082`、`6feba03c6`、`5c19172fe`、`ec82f342f`）：
  - 新增紧凑菱形晶体 GeckoLib 3D 定位标（绿/红/无效三色，掉落物式 360° 旋转 + 上下浮动），配套动态涌动半透明圆形范围场与增强发光目标框。
  - 友方选择距离统一为目视可见距离；小克立牌统一为单一 16 格目标选择距离（保留敌 4 / 友 8 嵌套范围场）。
  - 怪力侦探（雪莉）、魔渊幼体（赛克斯）、金鲤（Souri）统一采用二步地面确认、取消与暂停取消逻辑（修补无效位置缺参、首帧瞄准、金鲤距离校验与分发前鼠标吞噬）。
  - 新增 3 个可自定义绑定按键：`目标选择器：选择目标`（默认左键）、`目标选择器：选择自身`（默认 Ctrl+左键）、`目标选择器：取消选择`（默认右键）；暂停菜单强制取消选择（含手持效果牌）；效果牌取消键不生效；ActionBar 动态显示绑定键名。
  - ActionBar 自动避让铁魔法书（Iron's Spells）法术条与蓝条。
- **列表目标选择器**（`8eda1ae75`、`d8854d945`、`1ae569ada`、`e22a5470c`）：
  - 新增独立模态界面 `ListTargetSelectScreen`（复刻转账界面左侧布局、搜索、滚动、自己粉色置顶、队友金色、手绘 7×7 红心图标与白色「当前/最大」血量、重绘粉色选中箭头，右侧保留返回与 `target_button` 确认钮），支持双击玩家名直接确认。
  - 少主（`al_sign`）、调酒师（`jill_sign`，含自己）、魔女（`ema_sign`）、大肥鱼（`deepseek_sign`，含自己）4 张立牌已切换为列表目标选择器。
  - 新增上方居中标题栏（`TITLE_Y = -14`，带顶边防裁切），四语 `gui.astral_dice.list_target.title` 更新为「选择释放技能的目标玩家」。
- **文案与表格同步**（`92daf46e5`、`d8854d945`、`ec82f342f`、`3fb93ac1f`）：
  - 全部获批优化文案（`M1–M8`、`S1–S8`、`C1–C3`、`P1–P7`、`N1–N4` 及四张列表选择器立牌、自选效果牌键位提示、小克单一距离说明）落地三线 12 份语言文件。
  - 全部 4 份策划表格（`sign_skills.xlsx`、`card_skills.xlsx`、`chip_skills.xlsx`、`global_events.xlsx`）已同步至 `2.0.0-pre.6`。
- **GitHub Issue #1 槽位/容器 Mixin 冲突根治**（`227ee2b16`）：
  - 查明与 `CuisineJournal 1.0.1` 的冲突点：`AbstractContainerMenu#doClick → quickMoveStack` 双 `@Redirect`。
  - 移除 `SignCounterClickMixin` 中全部 4 处 `@Redirect`，新增 `SignCounterSlotMixin`（`Slot#tryRemove`、`Slot#setByPlayer(ItemStack)` 纯 `@Inject`）与三线 `SignCounterQuickMoveMixin`（`doClick` `HEAD`/`RETURN` + 26.1.2 `ContainerInput` 适配），并补齐 `CrashReport.forThrowable` 异常兜底。
  - 三线 `MerchantContainerMixin` 将 `@Redirect(Merchant#getOffers)` 替换为 `@ModifyVariable(at = @At("STORE"), ordinal = 0)`。
  - `ChipInventoryMixin` 维持原样：Forge 1.20.1 Mixin AP 0.8.5 不支持接口注入（`Injector in interface is unsupported`），保留 `implements Container` + `@Override canPlaceItem` 以确保锁定筹码放置拦截不退化。
- **魔渊触须冗余名牌隐藏**（`cf2d2b28d`）：
  - 三线 `SykeTentacleRenderer#shouldShowName` 覆写返回 `false`（26.1.2 适配双参数签名），去除实体头顶多余名牌。

## 三、新增与更新资产清单（`pre.3` → `pre.6`）

### 1. 3D 模型与动画资产

- 源工程：`models/target_marker/{target_marker.bbmodel, target_marker.geo.json, target_marker.animation.json, target_marker_green.png, target_marker_red.png, target_marker_invalid.png}`
- 三线资源：
  - `forge-1.20.1` / `neoforge-1.21.1`：`assets/astral_dice/geo/target_marker.geo.json`、`assets/astral_dice/animations/target_marker.animation.json`
  - `neoforge-26.1.2`：`assets/astral_dice/geckolib/models/target_marker.geo.json`、`assets/astral_dice/geckolib/animations/target_marker.animation.json`
  - 三线贴图：`assets/astral_dice/textures/special/target_marker_{green,red,invalid}.png`

### 2. GUI 与状态贴图资产（三线同步）

- 列表目标选择器：`assets/astral_dice/textures/gui/shop/{target_button.png, target_button_highlight.png, target_button_push.png, target_list_select.png, target_stat_health.png}`
- 状态效果图标：`assets/astral_dice/textures/mob_effect/full_power_attack.png`
- 终端头像图集（更新阿尔头像）：`assets/astral_dice/textures/gui/terminal/faces.png`

### 3. 手册与图文页资产

- 离线手册：`docs/manuals/恋的规则书_离线交互版.html`、`docs/manuals/恋的规则书_逐页文案.json`、`docs/manuals/米米的设计稿_离线交互版.html`
- 《恋的规则书》四语重编译页：`common/src/main/resources/assets/astral_dice/textures/gui/ren/{,en_us/,ja_jp/,zh_tw/}page_{18,19}.png`

### 4. 数据、表格与战利品表资产

- 策划表格：`sign_skills.xlsx`、`card_skills.xlsx`、`chip_skills.xlsx`、`global_events.xlsx`
- 统一战利品表：
  - `forge-1.20.1`（`data/astral_dice/loot_tables/chests/`）：`star_coin_{common,rare}.json`、`star_plate_{third_party,treasure}.json`
  - `neoforge-1.21.1`（`data/astral_dice/loot_table/chests/`）：`star_coin_{common,rare}.json`、`star_plate_{structure,third_party,treasure}.json`
  - `neoforge-26.1.2`（`data/astral_dice/loot_table/chests/`）：`star_coin_{common,rare}.json`、`star_plate_{common,ominous_vault,structure,third_party,treasure}.json`
  - 已移除 45 份旧孤立战利品表
- 武器标签：`common/src/main/resources/data/astral_dice/tags/{item,items}/dice_combat_{weapons,extra_weapons}.json`

### 5. 本轮参考截图与审计稿（位于上一会话 Artifact 目录）

路径：`C:/Users/xmace/.gemini/antigravity/brain/781ba244-e976-4ae4-99e4-c3899f6f67c4/`

- `pre6_sykes_tentacle_no_name.png`、`pre6_cursor_target_selector.png`、`pre6_list_target_selector.png`（无标题初版）
- `pre6_souri_green_marker.png`、`pre6_sykes_red_marker_aoe.png`、`pre6_sherry_red_marker_aoe.png`、`pre6_lulu_glow_box_aoe.png`、`pre6_claude_nested_rings.png`、`pre6_hud_indicators.png`
- `text_audit_pre6.md`

## 四、验证状态与未覆盖项

### 已完成验证

- **三线构建与静态检查**：`:forge-1.20.1:check :neoforge-1.21.1:check :neoforge-26.1.2:check` 与 `:pushToRootBuild` 均 `BUILD SUCCESSFUL`（对应 `e22a5470c`）；`checkChipResearch` `BUILD SUCCESSFUL`（对应 `cf2d2b28d`）；三线 `check_lang_sync.py` 退出码 `0`（仅存既有无关条目 `[WARN]`）。
- **Mixin 与 Refmap 核验**：`python -B tools/audit_mixin_injection.py` 对本轮改动零新增报错（仅存既有无关项 `neoforge-1.21.1/SignEnchantmentLevelMixin:58`）；Forge 1.20.1 `astral_dice.refmap.json` 已逐条核实 `SignCounterClickMixin`、`SignCounterQuickMoveMixin`、`SignCounterSlotMixin`、`ChipInventoryMixin`、`MerchantContainerMixin` 的 SRG 映射。
- **`neoforge-1.21.1` AutoJS 实机（`ComplementaryReimagined_r5.10.zip`，1920×1080，`guiScale=2`，`zh_cn`）**：
  - `pre.6` 核心功能回归：`15/15` PASS（`run/.mt-tmp/pre6-live-verify/results.json`）。
  - Issue #1 槽位/交易 Mixin + 魔渊触须无名牌 + 光标/列表选择器截图：`9/9` PASS（`run/.mt-tmp/issue1-live-verify/results.json`）。

### 未覆盖项（下一棒注意）

- `e22a5470c`（列表目标选择器顶部标题栏）尚未启动实机复拍截图。
- `forge-1.20.1` 与 `neoforge-26.1.2` 仅完成编译、产物与（1.20.1）refmap 核验，尚未跑实机；亦未在挂载 `CuisineJournal 1.0.1` 的 Forge 1.20.1 实例上复测 Issue #1。
- `KNOWN-ISSUES.md` 中的候选包发布前核查项（如 Bountiful、FFAPI、YSM、Connector + 铁魔法、Sable 等组合）尚未逐项收口。

## 五、下一棒待办清单

1. **同步更新日志**：将 `3fb93ac1f`、`227ee2b16`、`cf2d2b28d`、`e22a5470c` 合并补入 `CHANGELOG_ZH.md` 与 `CHANGELOG.md` 的 `## 2.0.0-pre.6` 段，并运行 `python -B tools/check_changelog_parity.py`。
2. **同步手册内容**：核对并更新《米米的设计稿》/《恋的规则书》中涉及 `2.0.0-pre.6` 新机制的条目（列表目标选择器、可绑定按键、暗影突袭/闪避反击/美工刀/全力攻击/以毒攻毒/问题外卖等）。
3. **按指令执行实机验收**：
   - `neoforge-1.21.1` 复拍带标题的 `ListTargetSelectScreen` 截图。
   - `forge-1.20.1`（可选挂载 `CuisineJournal 1.0.1` 复验 Issue #1）与 `neoforge-26.1.2` 实机回归。
4. **回复 GitHub Issue #1**：告知问题已在 `multi-main` `2.0.0-pre.6`（`227ee2b16`）移除 `SignCounterClickMixin` `@Redirect` 根治，且 `legacy`（1.6.4）已停更。
5. **发布/推送**：仅在用户明确下达指令后执行 `pre.6` 定版、`git push`、打 tag、Release、CurseForge 上传或整合包投放。

## 六、关键红线与踩坑备忘

- **红线**：默认不启动实机、不 push/打 tag/发布/投放；不动 `models/`、`images/`、`sound/` 中的他人改动；写文件/跑 Gradle 前检查并独占 `D:/MCProject/.agent-locks/gemini.lock`（结束只删自己的锁）；Windows 下用 Git Bash 或裸 `python`，禁用 Windows PowerShell 5.1 语法。
- **测试台坑位**：
  - `mt.sh --version 1.21.1 --phase preflight` 会因缺少 `D:\.minecraft\versions\狐の航空学 Voxy Edition\mods` 失败，但 `run/neoforge-1.21.1/mods` 依赖栈已完整。
  - `mt.sh --version 1.21.1 --phase world` 可能遗留 `forgeserverdev` JVM 占 `25585`/`25565`，启动 `launch` 前先确认并清理自身残留；实机结束必跑 `stop --purge-saves` 至输出 `MT_STOP: OK`。
- **代码/API 坑位**：
  - AutoJS Rhino 禁止 `getClass()` / `Class.forName` / `getDeclaredField`，请用 `instanceof` 与公开 getter。
  - `SykeTentacleEntity` 免疫伤害，测试清理需用 `entity.discard()`（`/kill` 不会立即清除）。
  - `PartyApi.create(player, color)` 的 `color` 参数是 `0..7` 调色板索引（非 RGB 十六进制）。
  - 骰子基础物品 ID 是 `astral_dice:dice`（非 `basic_dice`）；触发立牌主动技能用 `BaseSignItem.performSkillForCurio(player)`。
  - `ChipInventoryMixin#canPlaceItem` 受 Forge 1.20.1 Mixin AP 0.8.5 限制，不可迁为 `@Mixin(Container.class)` 的接口 `@Inject`。
