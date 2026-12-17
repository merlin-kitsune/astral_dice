# 中文更新日志

> 本文件仅收录中文更新日志；英文版见 [`CHANGELOG.md`](CHANGELOG.md)。
> 两个文件按版本号一一对应：同一版本号在两边各出现一次，每次改动必须同时更新中英两份，禁止只改一侧。
> 约定：对当前版本已记录条目的后续改动，直接合并进原条目，仅保留改动后的最终版本，不追加“再次修改”条目。

## 1.6.4

### 玩法调整

- 深渊试剂在治愈周期内按实际回血量提供等量伤害吸收，仍最多补到 20 点。
- 安全气囊抵消致命伤害时播放不死图腾音效并爆出白色粒子。磨刀石触发保留 1 点生命值的保护时播放同一音效并爆出褐色粒子。
- 佩戴的末影骰子、安全气囊和磨刀石在触发保命后显示带屏障标记的状态图标和倒计时，冷却结束时图标消失。
- 五条线的筹码状态图标统一使用无边框筹码素材。直接复用效果牌美术的状态图标也已去掉牌面边框。

### BUG修复

- 卡牌商店、筹码商店和抽奖盒在重生后继续执行原冷却。卡牌商店同时保留当前货架和本轮转账限制。
- 立牌主动技能的冷却跨死亡保留。生效中的技能因死亡结束时照常进入冷却，以锁定代替冷却的技能保留原截止时间。
- 商店大酬宾显示专用状态图标。额外货架槽位与剩余时间跨死亡保留。
- 问题外卖在生效、第 5 秒和第 10 秒各造成 2 点伤害，第 15 秒结束。
- 奇怪的问号被当前事件阻挡时，动作栏以整数秒显示等待时间。

- 骇客的完全隐身会在重登时补偿离线时间，破隐、卸下立牌和自然到期都保留原版隐身药水。破隐攻击仍获得 120 秒的 +6 攻击力。
- NeoForge 26.1.2 的经商立牌可在零星光时开店，进店奖励直接入钱包。大侦探从两个全体事件中选择，确认或 15 秒到期均只结算一次。
- NeoForge 26.1.2 的占星师与人偶师奖励遵循星币钱包设置，少主只计主物品栏的卡牌。秘密侦探、看板娘和大当家的提示与实际技能一致。
- 各加载器统一史莱姆受击的 15 秒间隔与机械师的 180 秒基础冷却。教主按实际入包的攻击牌累积狐光，临时战斗牌扣耐久时保留获得者。
- 怪力乱神对被强化拒止吸附的目标追加 5 点骰战伤害。吸血鬼按实际扣血回血。修女只在单次近战实际扣除超过 10 点生命时失去被动加成。
- 秘密侦探的调查击杀现在通过同一个登记事件结算，连续击杀会逐次推进施加者的阶段。大侦探和调查员的联动奖励覆盖触发者同维度的全队和 64 格内玩家。
- 修复「以毒攻毒」对原版负面效果的筛选和「命运的指引」的饱和度加成。无线输电杆需要装备骰子，只有实际增加充能才会传递。
- NeoForge 26.1.2 恢复了手电筒-爆闪、财运签、安全气囊、感测装置、肾上腺素、鹰眼瞄具和大碗炖肉的联动，修复效果牌复制、赠牌及强化拒止的重力恢复。
- NeoForge 26.1.2 修复普通药水配方、19 条卡牌报价和两种商人的 3 级星币兑换。旧存档保留原有商品、使用次数与需求值。
- 修复了 Forge 1.20.1 在生成或加载含幽匿尖啸体或幽匿感测体的区块时可能发生的崩溃。

## 1.6.3

[玩家更新日志与安装要求](release/1.6.3/PLAYER_CHANGELOG_ZH.md)。

### 玩法调整

- 安全气囊消耗 6 层充能抵消致命伤害。触发前生命值不足 20 点时，恢复到 20 点，最高不超过最大生命值。触发时移除了对攻击者的反击，以及由此开启的反击状态。

### BUG修复

- Fabric 两线与 Forge、NeoForge 使用同一套反击状态。符合条件的近战命中消耗 1 层，开启 10 秒反击。状态期间的反击不再扣层，金鲤仅在状态激活时获得金鳞。同一刻的重复反击合并结算，守卫者光束按远程伤害处理。

## 1.6.2

[玩家更新日志与安装要求](release/1.6.2/PLAYER_CHANGELOG_ZH.md)。

### BUG修复

- 卸下扫地机、护法或上班族立牌会清除其累计加成和计数，Shift 快捷移回物品栏同样生效。
- 治愈按独立的一分钟周期回血，骰神赐福不再提前触发治愈。死亡会清除全部治愈层数，重生时根据保留在饰品栏的筹码一次性回填基础层数。每分钟先将治愈层数减半并向下取整，再按装备的医疗箱-紧急治疗（+1）、医疗箱-完备治疗（+3）和深渊试剂（+2）补充。治愈状态显示实际剩余时间，重登后也会校正。
- 深渊试剂只在治愈周期实际回血时提供伤害吸收，数值为实际回血量的两倍，最多补到 20 点。被伤害消耗的吸收量会等到下一次有效周期回血才补充。

## 1.6.1

[玩家更新日志与安装要求](release/1.6.1/PLAYER_CHANGELOG_ZH.md)。

### 玩法调整

- **骰战** — 斧和饕餮之锅仍可触发骰战。用镐、锹、锄、钓竿、剪刀等工具攻击时，不再触发骰战。同时属于镐、锹或锄类别的多功能工具按工具处理。

### BUG修复

- **NeoForge 1.21.1 和 26.1.2** — 修复装有跨加载器兼容层时，战利品箱、试炼宝库和生物掉落缺少星之骰戏奖励的问题。
- **Forge 1.20.1 和 NeoForge 26.1.2** — 修复箱子和生物重复抽取星盘。26.1.2 的不祥宝库只抽取一次金色星盘奖励。
- **NeoForge 1.21.1** — 修复在移动或旋转的飞船附近选不中目标的问题。准星命中和描边跟随目标，船壁可以正确遮挡目标。
- **NeoForge 26.1.2** — 修复手持效果牌进入目标选择后，ESC 菜单按钮无法点击的问题。返回游戏后可以继续选择目标。

## 1.6.0 (2026-11-29)

[自 1.5.1 以来的完整玩家更新日志](release/1.6.0/PLAYER_CHANGELOG_ZH.md)。需要 StarEngine 1.2.1 或以上版本，且低于 2.0.0。

## 1.6.0-rc.3

### BUG修复

#### 立牌与技能

- 修复看板娘立牌主动技能的星币奖励。每有一张返还的攻击牌或防御牌实际进入背包或副手，就奖励 1 枚星币。开启自动入账时，星币会存入钱包，超出钱包容量的部分按实物星币发放。动作栏统计钱包、背包或副手实际收到的星币。

- 修复随机战斗牌池遗漏暗影突袭的问题。秘密侦探的击杀奖励和其他从战斗牌池发放的奖励现在均可抽到暗影突袭。

#### 界面与交互

- 恢复战斗 HUD 满盾和半盾的原图比例。实体信息浮窗继续正常显示满盾、半盾和空盾。
- 新牌可放入费用允许的空攻击槽或防御槽。同种牌各自保留剩余耐久，放入新牌时已装备的旧牌留在原槽。
- 卡牌界面与战斗状态栏使用同一套攻防计算。状态栏显示区间下限，装卸牌时同步更新。固定值战斗牌按固定值计算，名刀的显示下限为 1。

#### 物品、筹码与交易

- 埋藏宝箱优先放入 1 枚空白筹码，即使生成的战利品超过空槽也会保留这枚筹码。常规和末地城战利品箱的空白筹码概率从 3% 提高到 6%。

### 安装要求

- 需要 StarEngine 1.2.1 或以上版本，且低于 2.0.0。

## 1.6.0-rc.2 (2026-11-27)

- 修复 Forge 1.20.1 战利品注入时机：在战利品表加载阶段即时注入，确保空白筹码及其他注入池在 1.6.0-rc.1 中丢失的问题不再出现。
- 其余四线（NeoForge 1.21.1 / 26.1.2、Fabric 1.20.1 / 1.21.1）保持原有注入路径；五线编译全绿。
- 修复 1.6.0 数据包化重构抄错战利品概率：五线 `chests/common` 的空白筹码 1%→3%、星盘 5%→1%，`chests/end_city` 的空白筹码 1%→3%；恢复重构前口径。
- 前置库 StarEngine 由 1.2.0 升到 1.2.1，随之带上 GeckoLib 4.8.6（1.20.1）/ 4.9.5（1.21.1）/ 5.5.3（26.1.2）。本批五线 jar 按这个引脚重新打包，jar 内声明的依赖区间也从旧构建残留的 1.2.0 换成 `[1.2.1,2.0.0)`（Fabric 为 `>=1.2.1 <2.0.0`）。

## 1.6.0-rc.1 (2026-11-25)

### 本次发布

- 版本线跳出 pre 后缀：五线 `mod_version` 由 `1.6.0-pre.5+<loader>` 升到 `1.6.0-rc.1+<loader>`；前置库 `starengine_version` 钉到正式版 `1.2.0`，Fabric 的 `depends.starengine` 区间改为 `>=1.2.0 <2.0.0`，NeoForge/Forge 为 `[1.2.0,2.0.0)`。
- 修复星愿铁砧使用时没有铁砧音效：五线 `AstralAnvilMenu` 在产物弹出的同一分支补 `levelEvent(1030)`（经 `this.access.execute` 下发），与界面开合音效区分。
- 修复末影传送门音效过大：五线 `InkShadowPortalEntity` 的音效定义整体下调 30% —— `0.5→0.35`、`0.6→0.42`、`0.8→0.56`，共 20 处。
- 更新魔渊幼体（`sykes_note`）立牌文本：五线 `zh_cn` / `en_us` / `ja_jp` 共 15 份语言文件换成 v2 文案，删除已废弃的反伤描述。
- 前置库 StarEngine 发布 `1.2.0` 正式版（与 `1.2.0-pre.2` 无功能差异，仅版本元数据）：`publishToMavenLocal` 五平台 `BUILD SUCCESSFUL in 8m 20s`（38 actionable tasks），产物 `starengine-{fabric-1.20.1,fabric-1.21.1,forge-1.20.1,neoforge-1.21.1,neoforge-26.1.2}-1.2.0.jar` 已落 `~/.m2/repository`。
- 换机适配（D: 盘）：`gradle.properties:10` 的 `org.gradle.java.installations.paths` 指向本机实际 JDK —— `C:/Program Files/Microsoft/jdk-17.0.21.102-hotspot`、`jdk-21.0.13.102-hotspot`、`jdk-25.0.5.102-hotspot`。
- 本批验收：五线 `compileJava` 一次调用全绿 —— `BUILD SUCCESSFUL in 2m 45s`，8 actionable tasks；主类产物 fabric-1.20.1 911 / fabric-1.21.1 901 / forge-1.20.1 681 / neoforge-1.21.1 657 / neoforge-26.1.2 665 个 class。构建需经本机代理（`-Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=7897`），直连 maven.neoforged.net / maven.fabricmc.net 不通。未 push、未打 tag、未发布。
## 1.6.0-pre.5 (2026-11-23)

### 本次发布

- 修复魔渊触须攻击动画不停止：五线 `sykestentacle.animation.json` 的 `animation.tentacleattack` 由 `loop: true` 改为 `false`，与 GeckoLib `RawAnimation.thenPlay` 的 `LoopType.DEFAULT` 语义一致，攻击动画只播放一次。
- 修复 NeoForge 1.21.1 星愿铁砧界面不显示物品 tooltip：`AstralAnvilScreen.render` 在 `super.render` 后补 `this.renderTooltip(guiGraphics, mouseX, mouseY)`，上层输入槽与下层背包槽均恢复原版物品提示；26.1.2 使用新 render-state API，不受影响。
- 修复快捷栏移出工具后攻击力读数短暂包含武器加成：五线 `DiceCombatModifiers.attackDamageExcludingHeldWeapon` 移除「当前未持有武器就直读属性」的早退，改为始终从 `AttributeInstance` 重算，并排除当前与上一 tick 的手持武器修饰器（`LAST_HELD_WEAPON_MODIFIERS`，`WeakHashMap`）；消除服务端骰子界面每 20 tick 刷新时最多约 1 秒的旧武器读数；另将 fabric-1.21.1 的 `heldWeaponModifierIds` 从 `Item.getDefaultAttributeModifiers()` 改为 `ItemStack.forEachModifier`，修复 1.21.1 组件化后武器修饰器枚举为空、显示仍含武器加成的问题。
- 魔渊触须第二版：移除攻击触手时的 1 点反伤；普通敌对生物保持对触手的仇恨；精英/Boss 攻击触手时先施加/叠加渊蚀印记，再把仇恨转给印记实际绑定者（该玩家在线、存活且同维度时）。owner 离线、死亡或跨维度时不改目标。
- 实现：五线 `SykeTentacleEntity` 的 `hurt` / `hurtServer` 只调用 `redirectEliteAggro`；helper 用 `EliteTargets.isEliteOrBoss` 过滤精英/Boss，用 `AbyssMarkManager.getOwner` 解析印记实际 owner。普通怪的 `aggroNearbyEnemies` 逻辑未改。
- 修复 NeoForge 26.1.2 触须无法被敌对生物选为目标：触手构造器 `setInvulnerable(true)` 会使 `canBeSeenAsEnemy` 返回 false，而 26.1.2 的 `Mob.setTarget` 会做该校验；新增 `canBeSeenAsEnemy()` 返回 `isAlive() && !isRemoved()`，保留伤害免疫、只恢复可被选为目标。
- 版本号：五线 `mod_version` 统一 `1.6.0-pre.4+<loader>` → `1.6.0-pre.5+<loader>`；`starengine_version` 保持 `1.2.0-pre.2`。
- 本批验收：五线 `compileJava` 通过；五线实机回归均验证触须攻击动画只播一次、星愿铁砧上下层物品 tooltip、移出工具后攻击力显示不含武器、触须 v2（普通怪保持仇恨，精英/Boss 施印转火，无反伤）；fabric-1.21.1 修复手持武器修饰器枚举后重编译（`BUILD SUCCESSFUL in 9s`）并复测。证据见 `work/live-pre5/<line>/evidence.md`。未 push、未打 tag、未发布。

## 1.6.0-pre.4 (2026-11-22)

### 本次发布

- 魔渊幼体被动性能优化：五线 `AbyssMarkManager` 新增 owner→目标 UUID 的 `MARKED_BY_OWNER` 索引；`apply` / `setOwner` / `clearOwner` 维护索引，`countMarkedFor` 只遍历该 owner 的目标，不再每次刷新扫描 `ServerLevel.getAllEntities()`；首次刷新或切换维度时惰性重建一次，实体卸载按 UUID 查询跳过，死亡 / 过期 / 移除时清理。
- 版本号：五线 `mod_version` 统一 `1.6.0-pre.3+<loader>` → `1.6.0-pre.4+<loader>`；`starengine_version` 保持 `1.2.0-pre.2`。
- 本批验收：五线 `compileJava` 通过；P0 `neoforge-1.21.1` 实机：10 只未施印僵尸不计入 `countMarkedFor`；玩家与第二 owner（FakePlayer）各 `count=1`、`ATTACK_DAMAGE=2`；击杀后分别回到 `0/1`；Husk 单层印记 125 秒后 `stacks=0`、owner 保留、`count=0`、`attack=1`，Husk 存活。其余四线未跑实机。
- 本批未 push、未打 tag、未发布。

## 1.6.0-pre.3 (2026-11-22)

### 本次发布

- 立牌配方修正：`al_sign`（少主）/ `inkshadow_sign`（小猎手）/ `souri_sign`（金鲤）五线的 3×3 中心材料由**空白筹码**改为**空白立牌**，同步改五线 `datagen/ModRecipeProvider` 的 `.define('C', …)`、`.unlockedBy("has_blank_sign", …)` 与 15 份生成配方 / 15 份进度 JSON；此前这三条配方与其它立牌（中心均为空白立牌）不一致，属首版占位遗留。
- 立牌配方更正（2026-11-22 用户追加）：`lingling_sign`（怪力乱神）中心由**红石块**改为**空白立牌**（pattern `PDP/DCD/PTP`），同步改五线 provider 与 5 份配方 / 5 份进度 JSON；此前登记为「用户指定 pattern 例外」，本次更正后撤销该例外，36 种立牌全部回到统一规则。
- 全量核对 36 种立牌配方（五线共 180 条）：改动后 35 种中心为空白立牌，`blank_sign` 自身为基材配方；无其它中心错用空白筹码或红石块的立牌。
- 魔渊幼体立牌（`sykes_sign`）被动重做：第一条改为进入「魔渊区域」的敌对目标立即获得 1 层「渊蚀印记」、此后每次被「魔渊触须」命中再 +1 层，上限 20 层；第二条去掉「最多 20 层」描述；新增第三条：场上每有 1 个由你施加且仍存活的「渊蚀印记」目标，你的攻击力 +1，目标被击杀后加成消失。
- 「渊蚀印记」绑定施印者且持续到目标被击杀：其他玩家无法再对其施印，但目标进入「魔渊区域」或被「魔渊触须」命中仍会增加层数；印记自然到期只掉层数与攻击力加成，不解除绑定。
- 实现：五线 `AbyssMarkManager` 用 `astral_dice_abyss_owner:<uuid>` scoreboard tag 存绑定、只统计存活 `Enemy`；`SykesSignItem.curioTick` 每 20 tick 刷新攻击力加成、卸下或未装备骰子时清除；`SykeTentacleEntity` 每 5 tick 扫描区域入场施印、`performStrike` 命中加层；玩家攻击不再施印，只按既有层数加伤。15 份语言文件同步更新。
- 本批验收：五线 `compileJava` 通过；立牌配方守门读数沿用同版上一轮（175/175 中心空白立牌、三线 collisions=0）。
- 版本号：五线 `mod_version` 统一 `1.6.0-pre.2+<loader>` → `1.6.0-pre.3+<loader>`；`starengine_version` 保持 `1.2.0-pre.2`。pre.2 条目里「pre.3 只是内部迭代号」的说法随本次实发布作废（版本号复用）。
- 验收：`temp/verify_sign_recipes.py` 退出 0（175 条立牌块 / 175 条中心空白立牌、无例外；四张目标配方 `key.C = astral_dice:blank_sign`）；`scripts/verify/verify_crafting_recipe_uniqueness.py` 三线各 shaped=115 / collisions=0；`tools/verify_sign_display_names.py` PASS。
- 本批未跑实机冒烟；未 push、未打 tag、未发布。

## 1.6.0-pre.2 (2026-11-19)

### 本次发布

本次是 2026-11-19 主线全量对齐的最终预发布构建；`1.6.0-pre.3`、`pre.4`、`pre.5` 只是内部迭代号，已并入本条。

- 公开 API 全量：StarEngine 提供 37 个逻辑类（38 个物理文件）的 `com.merlinkitsune.starengine.api.astral`；`AstralDiceApi` 103 个 `public static`，`AstralDiceService` 101 个。主模组旧的 39 个物理 API 文件 / 15 个唯一类全部删除。
- 主模组实现：新增 `apiimpl/AstralDiceServiceImpl` 与 `PlayerLikeTargetsAdapter`、`item/card/DiceCardLoadout`、五线 `item/dice/DiceLoadoutAccess`、五线 `combat/CombatApiAdapters`、三线 `item/card/CardUseService`；五个入口在内容注册前安装 `AstralDiceApi.install(new AstralDiceServiceImpl())`。
- 平台 seam：`AstralDicePlatform` 换成 dev 的 207 行契约，五线实现换成约 221 行版本（类玩家注册、立牌激活、战斗修饰器、事件/效果、经济、卡牌背包）。事件 4 类与 `AstralEvent` 记录进库；主模组 25 个 event API 与 5 个 `CardChoiceType` 删除，五份 `CardChoiceManager` 只保留实现并 import 库枚举。
- 战斗与经济：五线 `DiceCombatEvents` 在玩家侧与参与者侧各接一处 `CombatResolutionListeners`；`PlayerLikeWallets.resolve` 回落 `AstralDiceApi.playerLikeWallet`，`PlayerLikeTargets.giveItem` 走 `ResourceConversion`。`TargetType` 迁到 `api.target`，`HostileTargets` 迁到 `api.combat`。
- 验收：库 `clean publishToMavenLocal --offline --no-daemon` 13s，五份 m2 `1.2.0-pre.2` jar 各含 47 个 `api/astral` 条目；主模组五线 `clean assemble --no-daemon --no-configuration-cache` 11s，五份 jar 为 fabric-1.20.1 3,362,853 B、fabric-1.21.1 3,399,442 B、forge-1.20.1 3,121,422 B、neoforge-1.21.1 3,071,135 B、neoforge-26.1.2 3,290,021 B。
- 产物校验：五份 jar 均含 `apiimpl/AstralDiceServiceImpl.class`，旧 `AstralDiceApi` / `event/api/AstralEvent` / `choice/CardChoiceType` 均为 0；Forge build-info 为 `1d376ae0` / 681 类，NeoForge 1.21.1 同 commit / 657 类。
- C 拆分未改玩法数值；本批未跑实机客户端/服务端冒烟。未 push、未打 tag、未发布。

**Internal pre.4（已并入 pre.2）：C 常量拆分**

### 本次发布

- C 常量拆分：新增 `common/src/main/java/com/merlinkitsune/astral_dice/component/AstralGameplayConstants.java`，含 25 个 `public static final int` 内容字段与 `cardCostForStar(int)`。StarEngine `GameplayConstants` 只保留 8 个通用字段。
- 改写 178 个消费方文件（142 个纯内容、36 个混合）：429 处新简单名引用 + 182 处新全限定名引用。混合文件保留通用 `GameplayConstants` import，并追加新类 import；`GameplayConfigValues` 不变。
- StarEngine pin 升至 `1.2.0-pre.4`；五线 `clean assemble --offline --no-daemon` 通过。`C_VERIFY_OK`：旧内容引用为 0、五份 jar 均含 `AstralGameplayConstants`、五份库 jar 的 `GameplayConstants` 不再含内容字段。
- 未改玩法数值；内容字段改为 final，派生 tick 值改为编译期常量；`applyConfig` 只写通用配置字段。本批未跑实机客户端/服务端冒烟。

**Internal pre.3（已并入 pre.2）：A/B 内容归属**

### 本次发布

- A/B 内容归属：18 个 StarEngine MobEffect 类搬到 `common/src/main/java/com/merlinkitsune/astral_dice/effect`，`Rarity` 搬到 `.../astral_dice/item`，五线 `AstralRarities` shim 搬到各线 `.../astral_dice/item`；新增 24 个源文件。
- 改写 100 处 `starengine.effect` 引用、25 处 `starengine.item.Rarity` 引用、40 处 `starengine.item.AstralRarities` 引用；清理 95 条同包 import；两份 NeoForge `META-INF/enumextensions.json` 各 5 条改指 `com/merlinkitsune/astral_dice/item/AstralRarities`。
- StarEngine pin 升至 `1.2.0-pre.3`；五线 `clean assemble --offline --no-daemon` 通过。产物校验：五份 `1.6.0-pre.3` jar 均含 18 个新效果与 `Rarity`/`AstralRarities`，不含旧 `starengine` effect/Rarity 类；五份库 `1.2.0-pre.3` jar 不含旧类（`AB_VERIFY_OK`）。
- 未改玩法逻辑，本次只是包归属迁移；NeoForge 枚举扩展路径已变，仍需实机启动确认 5 个稀有度条目解析。本批未跑实机客户端/服务端冒烟。

**P1 去重基线（pre.2）**

### 本次发布

- P1 去重：删除 13 个与 StarEngine 重复的本地副本 —— `fabric-1.20.1`（`PartyRelations`、`EffectTimerGuard`、`EliteTargets`、`HoldToSelect`、`SelfTargetable`）、`fabric-1.21.1`（后四个）、`neoforge-26.1.2`（`PartyRelations` 加后三个）。相关引用统一改为 `com.merlinkitsune.starengine.{combat,event,target}`。
- 两条 Fabric 线在平台工厂之后安装 `EffectTimerGuard.setTimerSource(new SignTimerSourceAdapter())`；`SignTimerSourceAdapter` 与 `ModAttachments.EFFECT_TIMER_ENDS` 直接使用库版 `EffectTimerGuard.TimerEntry`，读写均做防御性拷贝。
- `PartyRelations#reportBackends()` 的机器行由 `AP_FAB_PARTY:` 改为 `AP_PARTY:`；两个测试夹具与 Fabric 入口注释同步改写，Fabric 1.20.1 改为调用库实现。
- StarEngine pin 升至 `1.2.0-pre.2`；五线 `clean assemble --offline --no-daemon` 通过（提交共 135 个 tracked 文件：132 个代码/版本/测试文件，119 修改 / 13 删除，另加 3 个文档/CHANGELOG，+246/−2179）。产物校验：五份 `1.6.0-pre.2` jar、无本地重复类、库版 `TimerEntry` 与 `setTimerSource` 均在、mavenLocal 五份 `1.2.0-pre.2` 库 jar（`P1_VERIFY_OK`）。
- 行为说明：Fabric 与 NeoForge 26.1.2 的本地 `EliteTargets` / `PartyRelations` 副本已移除；Fabric 旧 `EliteTargets` 恒返回 `false`，库版会走第三方接入 seam。本批未跑实机客户端/服务端冒烟。

## 1.6.0-pre.1 (2026-11-16)

### 本次发布

- 1.6.0 的首个预发布：把 `26.4-SNAPSHOT.1`–`.76` 开发线并入 `multi-main`。四条发布线仍是 NeoForge 1.21.1 / Forge 1.20.1 / NeoForge 26.1.2 / Fabric 1.20.1；Fabric 1.21.1 仍是 P1 脚手架。
- StarEngine 1.2.0-pre.1 五平台：内容注册表、钱包 API、四阶段伤害钩子、伤害分类、攻击/防御属性钩子、内置 GeckoLib，以及新增的 fabric-1.21.1 库线。主模组五线统一钉 `1.2.0-pre.1`，版本上界改为 `2.0.0`。
- `AstralDiceApi` 新增内容查询、钱包读写/转账、按分类过滤的伤害钩子，以及 `BASE`/`ADDITIVE`/`MULTIPLICATIVE`/`FINAL` 攻击/防御属性钩子。NeoForge 1.21.1 与 Forge 1.20.1 安装分类器与属性支持；其余三线只编译、不安装。
- 配套 KubeJS 附属 `0.0.2`（独立仓库）：服务端脚本可注册/查询内容、读写钱包、注册伤害钩子与属性钩子；带仓库根 `logo.png`，并把 `astral_dice` 声明为必需前置 `[1.6.0-pre.1,)`。脚本重载时清空钩子，客户端脚本拒绝调用。
- 把最新开发素材与文档带入 `multi-main`：`images/`、六个新增 `.bbmodel` 源文件、刷新后的 AGENTS/DSH 规则，以及 1.5.1 的发布修复（名刀减费 NPE、Forge 47.1.47 兼容、四线 CurseForge 上传）。
- 验证：五线发布构建与附属双线构建通过；NeoForge 1.21.1 与 Forge 1.20.1 的实机 KubeJS 探针（来自 `26.4-SNAPSHOT.76`）覆盖内容计数、冻结状态、伤害分类、钱包与伤害/属性钩子注册。本次发布除版本 pin 与附属元数据外未改动该代码路径。
- 立牌显示名对齐官方 wiki：Z3000 立牌为 `Z3000 Sign` / `ゼット3000のスタンド`（英文页名与 `CharPlayable.nameJapanese`），中文保留社区惯用「垃圾桶立牌」、不采用 wiki 职称「垃圾箱」；`mamushi_note` 两语文本改按 Souri 立牌物品名（`Amakawa Souri Sign` / `天川蒼鯉のスタンド`）指代。`tools/sign_display_names.json` 增至 37 条，`verify_sign_display_names` 通过。

- 转账面板布局：选中行粉色箭头右移（TP_SELECT_X 66 -> 78，距滚动条滑块左缘留 2px），玩家名列可显示宽度由 42px 加宽到 52px；五线同步。

## 26.4-SNAPSHOT.76

### 本线

- 新增公共战斗 API 包 `com.merlinkitsune.astral_dice.api.combat`：`DamageCategory`（`DICE_MELEE`、`RANGED`、`MAGIC`、`GUN`、`SKILL`、`OTHER`）、`DamageCategoryResolver`、`CombatStat`（`ATTACK`、`DEFENSE`）、`CombatStatStage`（`BASE`、`ADDITIVE`、`MULTIPLICATIVE`、`FINAL`）、`CombatStatContext`、`CombatStatHook`、`CombatStatHandle` 与 `CombatStatHooks`。钩子按优先级降序执行，异常被隔离并记录日志；展示态上下文跳过钩子；未安装支持前注册会被拒绝。
- `AstralDiceApi` 新增 `signs()`、`chips()`、`signIds()`、`chipIds()`、`diceTierIds()`、`isContentFrozen()`；钱包 `walletAvailable`/`walletBalance`/`walletHasBalance`/`walletDeposit`/`walletWithdraw`/`walletTransfer`（尽力转账，失败退款）；伤害分类 `installDamageCategoryResolver`/`damageCategory`/`isDamageCategorySupported`；按分类过滤的 `registerDamageHook`；以及 `installCombatStatSupport`/`isCombatStatSupported`/`registerCombatStatHook`。原有仅按阶段的 `registerDamageHook` 与 `freezeContent` 保留。
- NeoForge 1.21.1 与 Forge 1.20.1 在 common setup 安装 `SpellDamageRegistry::damageCategory` 与属性钩子支持；其余三线只编译、不安装。已接线的两线按 `SKILL` → `GUN` → `MAGIC` → `RANGED` → `DICE_MELEE` → `OTHER` 分类，复用现有枪械 / 法术证据表。GUN 归类不受 `GameplayConstants.ALLOW_FIREARM_DAMAGE` 影响，该配置只影响法术白名单。
- 两线 `DiceCombatEvents` 接入属性钩子：攻击 `BASE` 在基础攻击力之后、内置攻击修正之前；攻击 `ADDITIVE`/`MULTIPLICATIVE` 在内置循环之后；攻击 `FINAL` 在 `DiceBattleResolver.resolve` 之前；防御 `BASE` 在公式之后、累加 `defenseBaseDice`/`defenseCardSum` 之前；防御 `ADDITIVE`/`MULTIPLICATIVE`/`FINAL` 在 padman bypass 之后、结算之前。战斗上下文使用 `display=false`；HUD 与 tooltip 数值不包含脚本钩子。
- 新增独立 KubeJS 附属 `0.0.1`（独立仓库），两线共享反射绑定：内容注册 / 查询、钱包读写、按分类的伤害钩子、攻击 / 防御钩子、仓库根 `logo.png` 图标，元数据要求 `[26.4-SNAPSHOT.76,)`。附属仅限服务器脚本；`/reload` 会清空钩子。
- 验证：五线 `.76` `build` exit 0（`BUILD SUCCESSFUL in 8s`，44 tasks：32 executed / 12 up-to-date；五枚 `.76` jar），附属两线构建通过。NeoForge 1.21.1 实机（`scripts/test/win/logs/1.21.1-20261115-202859.log`）：`Astral Dice KubeJS 0.0.1 loaded (KubeJS 7, NeoForge 1.21.1)`；探针 `signs=36;chips=70;diceTiers=13;frozen=true;categorySupported=true;statSupported=true;magicCategory=magic;diceCategory=dice_melee;walletBalance=166`；行为探针 `cancelHealth=20->20`、`plainHealth=20->16`，攻击 `BASE` 钩子 `runs=1`，防御 `BASE` 钩子 `runs=1`。Forge 1.20.1 实机（`scripts/test/win/logs/1.20.1-20261115-203634.log`，测试期通过临时 Gradle init 脚本排除了无关的 Carpet 测试依赖）：`Astral Dice KubeJS 0.0.1 loaded (KubeJS 6, Forge 1.20.1)`；探针 `signs=36;chips=70;diceTiers=13;frozen=true;categorySupported=true;statSupported=true`；行为 `cancelSeen=magic/incoming/4/4;cancelHealth=20->20;plainHealth=20->16;statSeen=attack/base/0.20800000056624413;statTargetHealth=0;defenseSeen=defense/base/0;defenseTargetHealth=19`。

## 26.4-SNAPSHOT.75

### 本线

- 把主模组内置立牌 / 筹码接入 StarEngine 内容注册表。`BuiltinContent` 在五线 common setup 阶段注册 36 枚立牌与 70 枚筹码，早于服务器启动后的冻结；排除 `blank_sign` 与 `blank_chip`。立牌描述符的学派为 `generic`，冷却取 `GameplayConstants.SIGN_ACTIVE_COOLDOWN_TICKS`；筹码描述符的学派 / 分类来自商店数据，基础价格为 10，按品阶取权重 6/3/2（稀有 / 史诗 / 传说）。两张表为静态数据，需与物品 / 商店数据同步维护。
- 验证：五线 `.75` `build` exit 0（`BUILD SUCCESSFUL in 12s`，44 tasks：32 executed / 12 up-to-date；五枚 `.75` jar 在 `build/libs`）。NeoForge 1.21.1 实机（`scripts/test/win/logs/1.21.1-20261115-191546.log`）：`Signs.size()=36`、`Chips.size()=70`，两者在服务器启动后均已冻结；样例描述符 `parunan_sign/generic/3600` 与 `atm_chip/STARLIGHT/ECONOMY/10/6`；`blank_sign` / `blank_chip` 均解析为 null；70 枚筹码描述符全部非 null。冻结日志在 `:6421`，mod loaded 在 `:4795`。探针完成后已停止游戏。

## 26.4-SNAPSHOT.74

### 本线

- 内容注册表（`DiceTierRegistry`、`DiceTiers`、`Signs`、`Chips`）改为在服务器启动后冻结（NeoForge/Forge 为 `ServerStartedEvent`，Fabric 为 `ServerLifecycleEvents.SERVER_STARTED`），不再在 common setup 阶段冻结。KubeJS 服务器脚本在 common setup 之后才加载，若提前冻结会让脚本侧的 `AstralDice.registerSign/registerChip` 直接被拒；冻结后的迟到注册仍抛 `IllegalStateException`。
- 在 `DamageBridge` 注释中写明 DEATH 阶段取消语义：取消只阻止平台继续处理死亡（掉落、死亡消息等），不会恢复已扣生命值，也不会让实体回到存活状态；需要目标存活时应在 POST 阶段补回生命值，或在 INCOMING/AFTER_ARMOR 阶段改写伤害使其不致死。
- 验证：五线 `.74` `build` exit 0（`BUILD SUCCESSFUL in 24s`，44 tasks：37 executed / 7 up-to-date；五枚 `.74` jar 在 `build/libs`）。NeoForge 1.21.1 实机（`scripts/test/win/logs/1.21.1-20261115-185541.log`）：KubeJS 预冻结脚本在 :5964 注册 `kubejs_prefreeze_sign`，:6422 输出冻结日志；探针返回 `sign=true;signCount=1;frozenSign=true;frozenChip=true;frozenTiers=true;frozenRegistry=true;lateSign=...IllegalStateException: content registry sign is frozen`。本批未做客户端视觉检查。

## 26.4-SNAPSHOT.73

### 本线

- 修复共享商店数据中 9 张卡牌的物品 ID 与注册名不一致（`monster_laser_card` → `effect_card_monster_laser`、`chocolate_cake` → `effect_card_chocolate_cake`、`you_have_i_have` → `effect_card_you_have_i_have`、`monster_brick_card` → `effect_card_monster_brick`、`hamburger` → `effect_card_hamburger`、`luxury_feast` → `effect_card_luxury_feast`、`express_delivery` → `effect_card_express_delivery`、`orbital_strike_card` → `effect_card_orbital_strike`、`directional_blast_card` → `effect_card_directional_blast`）。这 9 个 ID 都解析为 `minecraft:air`，导致卡牌交易校验器打印 9 条「命中被排除项：<空气>」，商店池里出现空条目。
- `CardShopCatalog.applyData` 现在会跳过无法解析或未注册的卡牌物品 ID 并输出错误日志，不再把空气 `PoolEntry` 放进池子；错误的数据包不会再让空卡上架。
- 验证：五线 `.73` `build` exit 0（`BUILD SUCCESSFUL in 14s`，44 tasks：32 executed / 12 up-to-date；五枚 `.73` jar 在 `build/libs`）。NeoForge 1.21.1 实机（`scripts/test/win/logs/1.21.1-20261115-184222.log`）：23 张商店卡牌全部解析到已注册物品，`CardShopCatalog.entries()` 为 23 条，`CardTradeFilter.validatePool` 异常 0；日志 `:6137`（商店池 23 张、异常 0）与 `:7731`（smoke_reload 23 张、异常 0）。三条 Curios `scroll/feet/spellbook is not a registered slot type!` 错误与本次改动无关。

## 26.4-SNAPSHOT.72

### 本线

- Forge 1.20.1 与两条 Fabric 线补齐 StarEngine 的四个伤害阶段。Forge 仍无原生「扣血之后」事件，POST 改由 `LivingEntity#actuallyHurt` 的生命值差补齐：HEAD 记录进入时生命值，RETURN 仅在生命值真的下降时派发。
- Fabric 1.20.1 / 1.21.1 通过 `LivingDamageBridgeMixin` 增加 AFTER_ARMOR 与 POST：在 `LivingEntity#actuallyHurt` 内包裹 `setHealth` 调用，先按「护甲/吸收之后」的伤害派发 AFTER_ARMOR（可取消或改写），再按实际生命值损失派发 POST。该路径同时覆盖 Fabric 1.21.1 的 `AFTER_DAMAGE` 在致死伤害时不派发的缺口。
- 移除 Fabric 1.21.1 的 `AFTER_DAMAGE` 注册，避免 POST 重复并消除致死伤害漏派发；`ALLOW_DAMAGE` 仍只映射 INCOMING 且只能取消。
- Mixin 注册：Forge 为 `bridge.LivingDamagePostBridgeMixin`，两条 Fabric 线为 `bridge.LivingDamageBridgeMixin`。伤害来源用 ThreadLocal 栈保存，嵌套伤害仍能正确配对。
- 验证：五线 `build` exit 0（`BUILD SUCCESSFUL in 15s`，44 tasks：27 executed / 17 up-to-date；`.72` jar 在 `build/libs`）。Forge refmap 已映射到 `m_6475_`；Fabric 最终 jar 内已重映射为 `method_6074` / `method_6033`。本批未做实机客户端测试。

## 26.4-SNAPSHOT.71

### 本线

- 把 StarEngine 伤害钩子链接入主伤害事件。NeoForge 1.21.1 / 26.1.2 派发四阶段（INCOMING、AFTER_ARMOR、POST、DEATH）；Forge 1.20.1 派发 INCOMING、AFTER_ARMOR、DEATH（该线没有原生 Post 事件）；Fabric 1.21.1 派发 INCOMING、POST、DEATH；Fabric 1.20.1 派发 INCOMING、DEATH。
- Fabric 的 `ALLOW_DAMAGE` 只能取消、不能改写进入伤害；桥接层把 amount 改写视为建议值。Forge 缺原生 Post，Fabric 1.20.1 缺 Post/AfterArmor；这些差异已在桥接类注释中写明。
- 默认不注册任何钩子，因此未注册时事件接线不改变行为。
- 验证：五线 `build` exit 0（`BUILD SUCCESSFUL in 15s`，44 tasks：32 executed / 12 up-to-date；`.71` jar 在 `build/libs`）。本批未做实机客户端测试。

## 26.4-SNAPSHOT.70

### 本线

- 五线卡牌商店与筹码商店的池改为数据包驱动：`data/<namespace>/astral_dice/shop/*.json` 声明 23 张卡牌池与 70 枚筹码池（id、tier、school、category、weight、combat、星级门槛）；没有有效文件时继续使用内置池。
- 新增 `ShopData` 与 `AstralDiceDataStore` 的商店快照；五线各注册一个商店 reload listener；重载后 `ChipShopCatalog` / `CardShopCatalog` 直接切换 active pool/index，无需重启服务器。
- Fabric 1.20.1 / 1.21.1 使用同一份默认数据；路障卡仍通过 Fabric 的 `byItemId` 助手延迟解析，因此 Fabric 池与 Neo / Forge 语义一致。
- 验证：五线 `build` exit 0（`BUILD SUCCESSFUL in 15s`，44 tasks：32 executed / 12 up-to-date；`.70` jar 在 `build/libs`）。本批未做实机客户端测试。

## 26.4-SNAPSHOT.69

### 本线

- 五线星愿铁砧与战利品注入改为数据包驱动：`data/<namespace>/astral_dice/anvil/*.json` 控制星币成本、经验成本、最高星阶、材料标签与逐物品面额；`data/<namespace>/astral_dice/loot/*.json` 通过原版战利品表控制箱子与实体注入。
- 删除旧硬编码铁砧数值与 NeoForge 的 GLM / `onLivingDrops` / 四池通道。默认数据放在 `common/src/main/resources`；NeoForge / Forge 用延迟重载队列，Fabric 从 `LootTableEvents.MODIFY` 解析数据包（Fabric 1.21.1 在服务器启动前回退到内置默认数据）。
- 原生表覆盖 common / end_city / buried_treasure 箱子、星币与特殊星盘档位（凋灵、监守者、远古守卫者、恶魂、凋灵骷髅、守卫者、通用 Monster）。普通怪星盘统一 1%；凋灵 5；末影龙 100%。
- 验证：五线 `build` exit 0（`BUILD SUCCESSFUL in 14s`，44 tasks：32 executed / 12 up-to-date；`.69` jar 在 `build/libs`）。本批未做实机客户端测试。

## 26.4-SNAPSHOT.68

### 本线

- 五线星愿铁砧界面不再在玩家物品栏上方绘制灰色「物品栏」（`playerInventoryTitle`）。NeoForge 1.21.1 的界面不再调用 `super.renderLabels`；其余四线删除各自显式的物品栏标签绘制。
- 铁砧标题改为固定使用 `container.astral_dice.astral_anvil` 组件并带中文兜底，不再依赖菜单传入的标题，避免部分加载器传入空标题或原始 ID 时把界面标题显示成 `astral_dice:astral_anvil`。
- 验证：五线 `:build` exit 0（`BUILD SUCCESSFUL in 18s`，44 tasks：37 executed / 7 up-to-date；日志 `temp/build-68.log`）。NeoForge 1.21.1、Forge 1.20.1、NeoForge 26.1.2、Fabric 1.20.1、Fabric 1.21.1 五线实机打开星愿铁砧界面，标题均为「星愿铁砧」，物品栏上方均无灰色「物品栏」标签：`run/neoforge-1.21.1/screenshots/2026-11-15_14.26.40.png`、`run/forge-1.20.1/screenshots/2026-11-15_14.28.57.png`、`run/neoforge-26.1.2/screenshots/2026-11-15_14.29.25.png`、`fabric-1.20.1/run/client/screenshots/2026-11-15_14.30.00.png`、`fabric-1.21.1/run/client/screenshots/2026-11-15_14.30.28.png`。

## 26.4-SNAPSHOT.67

### 本线

- 星愿铁砧不再在 `experimental_star_upgrade` 开启时重置星级或归还卡牌；星愿铁砧与原版铁砧现在都固定只加 1 星，并保留输入骰子已装配的卡牌。
- 把重置移到骰子升阶合成（普通→黄金→钻石）：开启实验开关后，合成出的新骰子重置为 0★、清空已装配卡牌、已用攻/防费用归零，卡牌上限回到 0★ 基础值；母体骰子已装配的卡牌退回玩家。合成投入与卡牌费用不退（B 方案）。
- 五线新增 `DiceUpgradeCraftHandler`（仅服务端、仅实验开关开启时生效）；两条 Fabric 线在 `AstralDiceMod` 显式注册。删除铁砧菜单/事件处理器中的重置分支与 `ANVIL_STAR_RESET_CARDS_RETURNED` 日志。
- JEI `astral_dice:astral_anvil` 页面不再显示「重置 X★ → 0★」；15 份语言文件已删除 `star_reset` 键，配置注释改为描述升阶合成重置，而不是铁砧重置。
- 验证：五线 `compileJava` exit 0（`BUILD SUCCESSFUL in 17s`，8 tasks；日志 `temp/compile-b-all-2.log`）。五线 `.67` `:build` exit 0（`BUILD SUCCESSFUL in 21s`，44 tasks；37 executed，7 up-to-date；日志 `temp/build-67.log`）；五枚 `.67` jar 均含 `DiceUpgradeCraftHandler`，并已部署到 `run/<line>/mods`。NeoForge 1.21.1 实机（`experimental_star_upgrade=true`，`scripts/test/win/logs/1.21.1-20261115-134430.log`）：工作台用带 medium 卡的 2★ `astral_dice:dice` + 4 金锭 + 4 星币合成 `golden_dice`，产物为 0★、`appliedStones` 为空、已用攻/防费用 0/0、上限 3/3。取走后退回 1 张 `astral_dice:attack_card_medium`（日志 `:9453`：`CRAFT_STAR_RESET_CARDS_RETURNED player=Dev source=astral_dice:dice star=2->0 cards=1`），金锭与星币均未返还。另一枚带卡 2★ 骰子在星愿铁砧升到 3★、medium 卡保留，消耗 25 星币（64→39），确认铁砧不再重置。点击箭头打开 JEI `astral_dice:astral_anvil` 页面，显示「星阶 0→1 · 15 星币 / 升级花费：5」，没有「重置」文案；截图 `temp/astral-anvil-evidence/neoforge-1.21.1/jei-67-no-reset.png`（sha256 `1f58b4ca2bb801358fd1539dc6873b79661d2d89bdb23d2172d89a0d9c639a92`）。其余四线本批仅构建、未实机。

## 26.4-SNAPSHOT.66

### 本线

- 修复星愿铁砧的 JEI 空槽入口：不放入任何物品时，左键点击箭头也会打开 `astral_dice:astral_anvil` 类别并列出全部 39 条升星配方（13 种骰子 × 0/1/2 星），不再要求输入槽或结果槽有物品；「查看配方」tooltip 同样在空槽时显示。实现上 `AstralAnvilJeiBridge` 允许空栈，插件收到空栈时把完整配方列表交给 `RecipesGui`。
- 验证：五线 `.66` `:build` exit 0（`BUILD SUCCESSFUL in 15s`，44 tasks；32 executed，12 up-to-date；日志 `temp/build-66.log`）。NeoForge 1.21.1 实机（`scripts/test/win/logs/1.21.1-20261115-132255.log`，加载 `astral_dice-26.4-SNAPSHOT.66+neoforge_1.21.1.jar`，`experimental_star_upgrade=false`）：清空背包、在 `(8,-60,5)` 放星愿铁砧、打开空界面后，左键点击箭头，`mc.screen` 从 `AstralAnvilScreen` 变为 JEI `RecipesGui`，类别内共 39 条配方，页码 `1/14`，全部为升星页（星阶 0→1 / 1→2 / 2→3，升级花费 10）；截图 `run/neoforge-1.21.1/screenshots/2026-11-15_13.23.52.png`。其余四线本批仅构建、未实机。

## 26.4-SNAPSHOT.65

### 本线

- 修复五线星愿铁砧 JEI 页面的整体布局：类别宽度由 180 px 改为 128 px，JEI 会把配方面板居中，不再在右侧留下大片空白。
- 点击铁砧箭头时，现在会把全部 39 条升星页（13 种骰子 × 0/1/2 星）交给 JEI，并把与输入骰子、当前星阶匹配的那条排到最前。此前只传这一条，所以界面恒为 `1/1`，也只显示普通骰子的费用。
- 每条页面现在读取自己的骰子与星阶：关闭 `experimental_star_upgrade` 时所有骰子都显示 10 级费用；开启时 `dice_t0`…`dice_t4` 分别显示 5/10/15/20/30，未分阶骰子显示 5；星币成本仍按星阶为 15/20/25。
- 把 JEI 的费用文案从「附魔花费」改为「升级花费」（英文 `Upgrade Cost`，日文「アップグレード費用」），15 份语言文件均已更新。
- 验证：五线 `.65` `:build` exit 0（`BUILD SUCCESSFUL in 15s`，44 tasks；32 executed，12 up-to-date；日志 `temp/build-65.log`）；五枚 `.65` jar 均含 `AstralAnvilJeiCategory.recipesStartingWith` 与改名后的 `Upgrade Cost` 文案。NeoForge 1.21.1 普通模式实机（`scripts/test/win/logs/1.21.1-20261115-123420.log`，`experimental_star_upgrade=false`）：`diamond_dice` + 64 星币时 `cost=10`；点击箭头打开 `astral_dice:astral_anvil`，面板居中、页码 `1/14`，39 条（13 种骰子 × 0/1/2 星）全部显示 `升级花费：10`；截图 `temp/astral-anvil-evidence/neoforge-1.21.1/jei-65-normal.png`。实验模式（`scripts/test/win/logs/1.21.1-20261115-123622.log`，开关开启）：`nether_star_dice`（t4）+ 64 星币时 `cost=30`；JEI 页首条为「重置 0★ → 0★」「升级花费：30」，39 条按经验 5/10/15/20/30 的分布为 3/9/15/9/3；截图 `.../jei-65-experimental.png`。其余四线本批已构建、未实机。

## 26.4-SNAPSHOT.64

### 本线

- 五线星愿铁砧界面新增 JEI 配方入口：左键点击材料槽与结果槽之间的金色箭头，现在会打开专属的 `astral_dice:astral_anvil` JEI 类别，列出 13 种骰子 × 0/1/2 星共 39 条升星规则，并以星愿铁砧为催化剂显示星币成本与经验成本。具体页面按输入骰子的物品与当前星阶精确匹配，因此显示的是星愿铁砧升星规则，而不是骰子的工作台合成配方。JEI 可用时悬停箭头显示「查看配方」；界面只依赖不引用 JEI 类型的 `AstralAnvilJeiBridge`，未安装 JEI 时模组仍可正常加载。NeoForge/Forge 通过 `@JeiPlugin` 发现 `AstralAnvilJeiPlugin`，两条 Fabric 线在 `fabric.mod.json` 的 `jei_mod_plugin` 中注册；15 份语言文件均已加入新类别与提示键。
- 新增 `DiceStarUpgrade.starLevel(ItemStack)`（非骰子返回 -1），让 JEI 类别与箭头在不重复组件读取逻辑的前提下匹配到精确的升星页。
- 让该 JEI 页随模式切换：`experimental_star_upgrade` 开启时，每条规则显示「重置 X★ → 0★」，并保持与游戏内铁砧一致的 15/20/25 星币与分级经验成本；关闭时仍显示「星阶 X→Y · N 星币」。15 份语言文件均已加入新的重置键。
- 从玩法中隐藏残留的 `astral_dice:vacuum_piece`「管道原型」：五线创造栏均已移除，NeoForge 1.21.1 的三份语言名称也已删除。物品注册与物品模型保留，因为 `GrapplingHookRenderer` 仍用 `vacuum_piece` 作为 Z3000 抓钩管道的内部模型载体；直接删除会破坏该渲染器。
- 验证：五线 `.64` `:build` exit 0（`BUILD SUCCESSFUL in 3s`，44 tasks；21 executed，23 up-to-date；日志 `temp/build-64.log`）。五枚 jar 均含 `AstralAnvilJeiCategory.class`，五份 `zh_cn.json` 均含 `重置 %s★ → 0★`。NeoForge 1.21.1 实机（`scripts/test/win/logs/1.21.1-20261115-114726.log`）：打开星愿铁砧界面，把 1 枚 `astral_dice:dice` 与 64 枚 `astral_dice:star_coin` 放入输入槽，左键点击箭头；JEI 打开 `astral_dice:astral_anvil`，页码 `1/1`：铁砧 + 骰子 + 15 星币 → 骰子，显示「重置 0★ → 0★」「附魔花费: 5」（测试实例 `experimental_star_upgrade=true`；该配方自身 `coinCost=15`、`xpCost=5`）。JEI 运行时物品清单共 1928 个物品栈，`vacuum_piece` 命中 0；创造栏也无「管道原型」条目。其余四线本批已构建、未实机。截图证据：`temp/astral-anvil-evidence/neoforge-1.21.1/jei-astral-anvil.png` 与 `...-crop.png`（未提交）。


## 26.4-SNAPSHOT.59

### 本线

- 修复五线星愿铁砧的物品栏图标。方块模型缺少 `minecraft:block/block` 父模型，物品状态没有继承标准 GUI 显示变换，图标会变成扁平、过大的一个面，而不是正常方块图标。现改为继承原版方块 GUI 变换（30°/225° 旋转、0.625 缩放），与铁砧物品图标一致；世界内模型、UV、贴图、配方与物品模型均未改动。
- 验证：五线 `:build` exit 0（BUILD SUCCESSFUL in 10s，44 tasks；32 executed，12 up-to-date）；五枚 `.59` jar 均含带父模型的方块模型；`check_changelog_parity.py` 输出 `CHANGELOG_PARITY: OK sections=81 entries=1080/1080`。本轮未实机：改动只是原版方块 GUI 显示变换，不涉及新渲染代码。

## 26.4-SNAPSHOT.58

### 本线

- 五线新增 **星愿铁砧**（`astral_dice:astral_anvil`）：继承原版铁砧的下落、落地/破坏音效与水平朝向，且没有耐久、不会损坏。界面为 176×166 的铁砧式布局，三个输入槽（一个骰子 + 两个材料）和一个结果槽；材料槽由 `astral_dice:astral_anvil_materials` 物品标签控制，初始只接受 `astral_dice:star_coin`。方块由 `minecraft:anvil` + 2×`astral_dice:star_coin_bag` 无序合成。星愿铁砧**不**加入 `minecraft:anvil` 方块标签，菜单也不会调用 `AnvilBlock.damage`，因此原版铁砧的损坏/移除逻辑不会作用到它。
- 原版铁砧的骰子升星仍然保留。新增公共配置项 `experimental_star_upgrade`（默认 `false`，配置版本 8），同时控制**两种铁砧**上的实验性行为：开启后，升星成功产出 0★ 骰子，已装备卡牌退回玩家物品栏（生存模式满栏时掉落，创造模式直接丢弃），经验消耗按输入骰子的 `astral_dice:dice_t0`…`dice_t4` 标签分级（5/10/15/20/30，未命中回退 5）。关闭时两种铁砧均保持现有 10 级上限、星阶 +1、卡牌保留和 15/20/25 星币材料成本不变。
- 补齐五线资源与接线：176×166 GUI 贴图、32×32 方块贴图、方块模型/blockstate/物品模型、无序配方、战利品表、三语名称与提示、镐/铁工具标签、创造栏条目、菜单类型、Screen 注册，以及 26.1.2 的 blockstate/item model datagen 注册。
- 验证：五线 `:build` exit 0；增量复跑 BUILD SUCCESSFUL in 2s。五枚 `.58` jar 均含星愿铁砧类、GUI/方块贴图、模型、配方、战利品表与材料标签。复核跟进：菜单的经验消耗 `DataSlot` 改为只在逻辑服务端写入，专用服务端与客户端配置不同时不会再被客户端本地值覆盖。五线实机（NeoForge 1.21.1、Forge 1.20.1、NeoForge 26.1.2、Fabric 1.20.1、Fabric 1.21.1）均通过：关闭开关时，带卡 2★ 骰升到 3★ 且卡牌保留、快捷移动不复制；星愿铁砧界面/下落方块/音效正常，原版铁砧方块不被移除。开启开关时，两种铁砧均产出 0★ 骰、卡牌退回玩家、t0..t4 经验 5/10/15/20/30；满栏时生存掉落归还卡牌、创造直接丢弃。每线均截图留证：方块模型、两种 GUI、取走后背包与 t4 经验。
- 五线修复星愿铁砧方块模型：原 UV 按 32×32 贴图像素空间编写，超出 Minecraft 模型 0–16 的 UV 范围，导致上部结构采样到图集里的相邻贴图、显示成透明彩色框架。现已把全部 UV 归一化到 0–16；方块贴图与模型形状未改。
- 修复星愿铁砧菜单在快捷移动（Shift 点击）下的卡牌复制：`quickMoveStack` 会先把结果槽搬空再回调 `onTake`，传入的栈因此为空，0★/空卡判定会把输入骰子的卡牌退回，而产物其实仍带着这些卡。现改为在清空输入前从输入栈重算预期产物；NeoForge 1.21.1、Forge 1.20.1、NeoForge 26.1.2、Fabric 1.21.1 四线修复。另把 `cost.set(0)` 改为只在逻辑服务端执行（复核 P3-A）。Fabric 1.20.1 原已有空栈回退，只补了成本守卫。
- 修复五线原版铁砧 `onAnvilRepair` 的同一空栈问题：修复事件的 `output` 是 `onTake` 传入的栈，快捷移动后该栈为空，原逻辑会同时跳过卡牌归还与筹码商店刷新。现在改用 `DiceStarUpgrade.resultFor(...)` 从左槽输入重算预期产物，再用它做 0★/星阶 +1 判定，随后照常归还卡牌并授予刷新；实验开关关闭时，快捷移动曾静默丢失的刷新也随之恢复。

## 26.4-SNAPSHOT.53

### 本线

- 四个扁平筹码流派标签补齐 Fabric 1.20.1 / Fabric 1.21.1，五线现在全部带有 `astral_dice:school_starlight`（11 枚）、`school_healing`（10 枚）、`school_mark`（9 枚）、`school_charge`（11 枚），共 41 枚。Fabric 标签取值与 P0 三线逐字节一致，按 `ChipShopCatalog.POOL` 顺序，泛用 29 枚与 `blank_chip` 仍排除在外。
- 两条 Fabric 的 `ModTags.Items` 新增 `SCHOOL_STARLIGHT` / `SCHOOL_HEALING` / `SCHOOL_MARK` / `SCHOOL_CHARGE` 四个 `TagKey<Item>` 常量，沿用各线 `TagKey.create(Registries.ITEM, ...)` 工厂。标签目前仍只作数据用途，没有消费方，留给未来的研究系统。
- `tools/verify_chip_school_tags.py` 改为五线全部必需：缺文件、部分缺失、`item`/`items` 目录放错、多出 school 文件或常量、值顺序错或重复、GENERIC / `blank_chip` 泄漏、非 `chips.json` 成员，都会在对应线失败；Fabric 不再跳过。
- 验证：门禁五线 exit 0，均 `total=41 chips=71`；五线 `:build` → BUILD SUCCESSFUL in 9s（44 tasks；32 executed，12 up-to-date），五枚 `.53` jar 均含四个流派标签 JSON，Fabric 两枚也已包含。8 个新 Fabric JSON 与 NeoForge 1.21.1 副本逐字节一致，CRLF、无 BOM、末尾换行。本轮未实机：标签目前仍无游戏内消费方。

## 26.4-SNAPSHOT.52

### 本线

- NeoForge 1.21.1、Forge 1.20.1、NeoForge 26.1.2 三线新增四个扁平筹码流派物品标签：`astral_dice:school_starlight`（11 枚）、`school_healing`（10 枚）、`school_mark`（9 枚）、`school_charge`（11 枚），共 41 枚。取值按 `ChipShopCatalog.POOL` 顺序过滤；泛用 29 枚不打标签，`blank_chip` 不入标签。
- 三线 `ModTags.Items` 暴露 `SCHOOL_STARLIGHT` / `SCHOOL_HEALING` / `SCHOOL_MARK` / `SCHOOL_CHARGE` 四个 `TagKey<Item>` 常量；目前只作为数据标签，没有消费方，留给未来的研究系统接入。
- 新增 `tools/verify_chip_school_tags.py`：解析各线 POOL，精确校验标签值/顺序、三线映射一致、41/29 切分、`chips.json` 成员、平台对应的 `item`/`items` 目录、无多余 `school_generic`，以及新标签文件的 CRLF/BOM。Fabric 两线本轮未落标签，脚本在有文件前按跳过处理。
- 验证：门禁 exit 0，三线均 `total=41 chips=71`，`chips.json` 各 71 条；五线 `:build` → BUILD SUCCESSFUL in 6s（44 tasks；32 executed，12 up-to-date）；三枚 P0 `.52` jar 均含四个标签 JSON，两枚 Fabric jar 均不含。本轮未实机：标签目前无游戏内消费方。

## 26.4-SNAPSHOT.51

### 本线

- 修复三枚新筹码在五线缺失成员标签的问题：`sword_in_stone_epic_chip`、`sword_in_stone_legendary_chip`、`perfect_branch_chip` 原先只在 `astral_dice:exclusive_chips` 中，缺少 `astral_dice:chips` 与 `curios:chip`；现两处均已补入，Curios 槽位校验与筹码逻辑可正常识别。
- 1.21.1 实机：六枚专属筹码均返回 `astral_dice:chips`、`astral_dice:exclusive_chips`、`curios:chip`；对照 `atm_chip` 仍不在 `exclusive_chips`。
- FX 实机：12 只高血量尸壳，石中剑-传说落下绿色+金色粒子；两轮各 4 点伤害均在粒子命中后结算（200 → 192）。截图用 4 TPS 慢放便于观察，实际仍为蓄势 4 tick / 下落 3 tick。
- 验证：五线 `:build` → BUILD SUCCESSFUL in 7s（44 tasks；32 executed，12 up-to-date）；五枚 `.51` jar 均含修复后的 `chips.json` / `chip.json` 与六项 `exclusive_chips.json`。1.21.1 实机使用超平坦测试世界。未 push/tag。

## 26.4-SNAPSHOT.50

### 本线

- 创造栏 / JEI 筹码顺序：诅咒之剑、复仇之戟、贯穿之铳、石中剑-精良、石中剑-传说、完美树枝组成「专属筹码」块，统一排在筹码区最后、卡牌商店条目之前。NeoForge 1.21.1 / Forge 1.20.1 / NeoForge 26.1.2 三线完成重排，并把稀有/史诗/传奇分组计数从 8/12/9 修正为 7/10/6；两条 Fabric 线原本六枚已连续且顺序正确，只补分组注释。JEI 顺序取自创造栏，未改 JEI 代码。
- 五线新增 `astral_dice:exclusive_chips` 物品标签，并增加 `ModTags.Items.EXCLUSIVE_CHIPS` 常量；标签按同样顺序列出六枚筹码，目前无任何消费方，不改变商店、村民交易、赏金池或玩法。未复用 `is_exclusive`，该标签仍只用于卡牌。
- 验证：五线 `:build` → BUILD SUCCESSFUL in 6s（44 tasks；32 executed，12 up-to-date）；五枚 `.50` jar 均含 `exclusive_chips.json`（1.21.1 / 26.1.2 / Fabric 1.21.1 为 `tags/item/`，两条 1.20.1 为 `tags/items/`）。本轮未实机。

## 26.4-SNAPSHOT.49

### 本线

- 石中剑-传说：赐福结束的魔法伤害改为绿色+金色粒子落击。24 格内每个敌对目标头上 8 格生成粒子团，蓄势 4 tick 后用 3 tick 落下（约 2.67 格/tick），粒子抵达碰撞箱上沿时才结算 `astral_dice:card_spell` 伤害；多目标按最多 10 tick 错峰。延迟伤害包在内部波及窗口内，粒子复用仓库铁-艾尔登法环粒子库（`NATURE_SPARKLE` / `NATURE_GLOW` / `HOLY_STAR` / `HOLY_SPARK`），不新增贴图。
- 两条 fabric 线在 `AstralDiceMod#registerListeners` 显式登记 `SwordInStoneRainManager`；Forge / NeoForge 由事件总线注解自动订阅。漏登记会编译通过但 tick 永不触发。
- 完美树枝 tooltip 与手册条目不再重复「卸下筹码清空层数」这一句；卸下清空是所有筹码/立牌的公共约定。
- 验证：最终复核修复后五线 `:compileJava` → BUILD SUCCESSFUL in 2s；此前五线 `:build` 也已通过（3s）。本轮未实机，未目视检查粒子观感。

## 26.4-SNAPSHOT.48

### 本线

- 修复 .47 的 datagen 遗漏：补生成三枚筹码的物品模型、三条配方、配方进度；26.1.2 补 `items/` 模型定义与村民交易 JSON。五线 `src/generated` 已重新生成并纳入构建。
- 补三枚筹码的 tooltip 分支与 `tooltip.astral_dice.chip.*` 三语键（15 份 lang）；新键按「」、半角时长与颜色规则审计，新键无新增违规。
- 修复完美树枝死亡恢复时序：只在真正恢复后消费暂存层数，Clone 阶段未装备时保留给 Respawn 兜底；仅装备且有层数时暂存；三枚筹码的空值判断前置。
- 资产门禁：补 `vacuum_piece` 进入创造栏（此前缺口导致 `verify_fabric_assets.py` 失败），五线同步。
- 验证：五线 `:build` → BUILD SUCCESSFUL in 5s（44 tasks）；jar 内已确认三枚模型/贴图/配方，且 26.1.2 含 `items/` 定义与村民交易；本轮未实机。

## 26.4-SNAPSHOT.47

### 本线

- 新增三枚筹码：`sword_in_stone_epic_chip`（史诗）、`sword_in_stone_legendary_chip`（传奇）、`perfect_branch_chip`（传奇），以及效果 `holy_sword_guard`（圣剑守护）、`super_energy`（超强精力）。
- 石中剑-精良：触发骰神赐福时，自身、队伍内玩家，以及他们 64 格范围内由自己/队友拥有的、经 API 注册的骰战参与者（如车万女仆）获得「圣剑守护」1:00（攻击力 +2、受到伤害 -2）。-2 为筹码受击处理器中的固定减伤，跳过 `CARD_COST` / `UNREDUCIBLE_DAMAGE` / `SKILL_DAMAGE`；非玩家参与者同样生效。
- 石中剑-传说：自身骰神赐福结束时，对 24 格内所有敌对目标造成 `max(4, 状态总层数 × 2)` 的魔法伤害。层数按每个生效效果的 `amplifier + 1` 累加（本模组/原版/其他模组/隐藏效果都计入），排除刚刚结束的骰神赐福。
- 完美树枝：触发骰神赐福时 +1 层「超强精力」（最多 10 层）；死亡扣 1 层；每层攻击力 +2、防御力 +1。防御力通过每 tick 刷新的瞬态护甲修饰器落地，卸下筹码清零。
- 配方：精良 = 上排 绿宝石/金剑/绿宝石，中排 再生试剂/空白筹码/再生试剂，下排 星盘×3；传说 = 上/下 下界合金锭，左/右 黄金星盘，中心 精良筹码；完美树枝 = 上排 蒲公英/木棍/蒲公英，中排 附魔金苹果/空白筹码/附魔金苹果，下排 黄金星盘×3。三条配方均受现有 `ENABLE_CHIP_RECIPES` 开关控制。
- 接线：五线全部完成。商店池 67 → 70（稀有 19 / 史诗 30 / 传奇 21）；创造栏按既有稀有度分组追加，JEI 跟随创造栏；物品模型；每线 3 个 Patchouli 筹码条目（英文手册页，zh_cn / ja_jp 手册文本键写入 15 份 lang）；每线 8 张图标（物品 / 商店 / 效果）；15 份语言文件（zh_cn / en_us / ja_jp）。
- 队伍判定复用 `PartyRelations` 与 `DiceCombatParticipants`：车万女仆等由 API 注册、归属自己或队友的生物会被视为友方，核心模组不硬依赖女仆模组。
- 验证：五线 `:build` → BUILD SUCCESSFUL in 4s（44 tasks）；`.47` 产物已由 `pushToDevRun` 推入各 `run/<line>/mods`。本轮未实机。

## 26.4-SNAPSHOT.46

### 本线

- 立牌排序：创造栏与 JEI 现在按 Astral Party Wiki 主页当前的角色顺序（https://astralparty.miraheze.org/wiki/Main_Page）排列。36 个既有立牌已按该顺序重排；Wiki 上还有 Luka，但本模组尚未注册该立牌，因此跳过；本模组原创的 DeepSeek 保持在最后。
- JEI 侧没有独立的物品排序代码：JEI 的物品列表直接取自创造栏（ItemStackListFactory -> buildContents -> getDisplayItems），所以只改五线 ModCreativeTabs.java 的 displayItems 即可同时控制创造栏与 JEI。BLANK_SIGN 仍留在材料区。
- 验证：五线 :build -> BUILD SUCCESSFUL in 7s（44 tasks）；.46 产物已由 pushToDevRun 推入各 run/<line>/mods。本轮未实机。

## 26.4-SNAPSHOT.45

### 本线

- 葫芦饮：`astral_dice:souri_drink` 的两种变体（`GOURD` / `BREW`）在无人拾取时由 5:00 延长为 10:00（12,000 ticks）后自动销毁；成功拾取时在葫芦位置新增一层 `END_ROD` 光点，并保留原有的 cloud/END_ROD 反馈。实体显式覆写 `kill()` / `kill(ServerLevel)` 为 `discard()`，确保 `/kill` 始终能移除它（26.1.2 的普通伤害会被 `hurtServer` 过滤）。
- 新增 `/astralparty clearportals`（OP 权限级 2）：清除服务器全部维度里的 `InkShadowPortalEntity`，并复位在线玩家的待放传送门状态；向 `latest.log` 落 `AFTERM|type=inkshadow_portal|killed=N|mode=all|radius=-1|dim=all` 机器行。五线均补 `command.astral_dice.astralparty.clearportals.success`（`zh_cn` / `en_us` / `ja_jp`）。
- 验证：五线 `:build` → BUILD SUCCESSFUL in 6s（44 tasks）；`.45` 产物已推入各 `run/<line>/mods`。`1.21.1` 快速实机：`GOURD` / `BREW` 均以 `Life:20` 召唤并在等待后自动消失；默认召唤读到 `Life=12000`；`/kill` 移除了剩余实体。`clearportals` 未实机。

## 26.4-SNAPSHOT.44

### 本线

- 恢复：【仙酿】（`astral_dice:souri_drink` 且 `Variant=1`）重新使用 130 骨骼 / 724 方块的 `winegourdbetter` 模型。基岩导出的 180 个负尺寸方块已在离线预处理中归一化为正尺寸 AABB；面键按 x 轴翻转，逐面 UV/旋转按 GeckoLib 4.x `GeoQuad.build` 反解，UV 空间保持 128，贴图保留原始 256×256。归一化资产五线逐字节一致：geo sha256 `8f2b7b3c15db9588cfafba0994294910c2537585cbb8b0cfa8938f015121d510`（1,639,334 B），贴图 sha256 `8227d5b2fecafd985500e5a5976ccb8014ff869cd735662aaefc1a5204d4e498`（9,965 B）。`neoforge-26.1.2` 仍走 `assets/astral_dice/geckolib/models/` 路径。
- 验证：`.44` 构建产物在 `neoforge-1.21.1` 实机加载 130 骨骼 / 724 方块，四角度近景渲染连贯（`run/neoforge-1.21.1/screenshots/2026-11-14_16.25.15.png` 与 `2026-11-14_16.25.23.png`..`26.png`）；五线 `:build` → BUILD SUCCESSFUL in 3s（44 tasks），`.44` 产物已由 `pushToDevRun` 推入各 `run/<line>/mods`。
- 已知限制：本次只修复了几何显示；瓶身渐变与纹饰细节仍与 Blockbench 预览不一致，根因未解决。保留归一化资产，仅作为比原破碎导出更好的兜底。

## 26.4-SNAPSHOT.43

### 本线

- 回滚：【仙酿】（`astral_dice:souri_drink` 且 `Variant=1`）退回 `26.4-SNAPSHOT.39` 之前的 64×64 低模 `winegourdbetter` 几何与贴图。基岩风 130 骨骼 / 724 方块的导出在 Java 侧仍无法正确渲染，五线先恢复已知可用的低模资产，不再携带破碎的高模。五线逐字节一致：geo sha256 `0b7c63bead05ad803cc53d2959a3ec1e9292454c66645f2cb41bc52dea38b6f4`（98,906 B），贴图 sha256 `3f2d3b0d81fc9e6cbbacdf55225766a0f70988cbcc090a8854d8b1f1c1066966`（3,450 B）。
- 验证：五线 `:build` → BUILD SUCCESSFUL in 6s；`.43` 产物已由 `pushToDevRun` 推入各 `run/<line>/mods`。本轮未实机。

## 26.4-SNAPSHOT.42

### 本线

- 修复：`fabric-1.20.1` 与 `neoforge-26.1.2` 的状态栏防御行和 Jade 护甲行仍在画旧的 non-jade `defense_full/half/empty` 贴图。两线现改用 jade 素材（`images/Def_2_jade.png` -> full、`images/Def_1_jade.png` -> half、`images/Def_0_jade.png` -> empty）；其余三线原本就是同一份字节。现在五线 15 个文件逐字节一致：full `8c1f6cccabe0e1740ce091f3011b9b90c9ed419eb5fd3605c8a7ea762957434d`、half `a9bda341395e366bb4dfabd40eddc481c8a2fb3cccf6b3f85c559eed60f7f62f`、empty `64dab94879b17962d1da771d1a366a4a604d9df3a6265a96c48aec337ff5aa63`。
- 文件：`fabric-1.20.1/src/main/resources/assets/astral_dice/textures/gui/defense_{full,half,empty}.png` 与 `neoforge-26.1.2/src/main/resources/assets/astral_dice/textures/gui/defense_{full,half,empty}.png`（替换 6 张）。不改 Java：`CombatPowerHud.DEFENSE_FULL/HALF` 驱动状态栏防御行，同一组常量加 `DEFENSE_EMPTY` 驱动 `ArmorElementIconMixin` / `DisplayHelperArmorIconMixin` 的 Jade 钩子（`DEFENSE_EMPTY` 仅 Jade 用，状态栏空态保持透明、不画空槽）。
- 验证：五线 `:build` → BUILD SUCCESSFUL in 7s；`.42` 产物已由 `pushToDevRun` 推入各 `run/<line>/mods`。
- 实机验证（2026-11-14，fabric-1.20.1 + neoforge-26.1.2，`26.4-SNAPSHOT.42`）：fabric 状态栏防御行 = 2 满 + 1 半（玩家护甲 10 → 防御 5），Jade 护甲行 = 2 满 + 1 半 + 7 空，全部 jade（`fabric-1.20.1/run/client/screenshots/2026-11-14_15.27.40.png`）。26.1.2 状态栏 = 2 满 + 1 半；其 Jade 护甲行由 `ArmorValueProviderMixin`（`CombatFormula.mobDefenseInt`）驱动，防御 2/4/8 的僵尸分别显示 1/2/4 个满 jade 图标，防御 5 的奇数例显示 2 满 + 1 半（`run/neoforge-26.1.2/screenshots/2026-11-14_15.35.31.png`）。状态栏与 Jade 中都不再残留 non-jade 防御图标。

## 26.4-SNAPSHOT.41

### 本线

- 修复：【仙酿】（`astral_dice:souri_drink` 且 `Variant=1`）恢复 bbmodel 的完整渲染。导出器此前把所有方块归一成正尺寸，并按 bbmodel 的 `resolution`=128 写 `texture_width/height`，而实际贴图是 256×256——180 个 outline 方块因此丢掉带符号的面朝向，128 的 UV 比例又采样到透明空洞。五线现改为 Blockbench 原生带符号方块语义（`origin[0]=-(from.x+size.x)`、带符号 `size`、up/down 面 UV 翻转）加 256×256 UV 元数据：130 骨骼 / 724 方块 / 4344 面 / 180 个负尺寸方块。
- 文件：五份 `winegourdbetter.geo.json`（四线在 `assets/astral_dice/geo/`，26.1.2 在 `assets/astral_dice/geckolib/models/`），逐字节一致，sha256 `a426c6e20a9ec23df98fbcf47e4e07b64958a2d01cfe2e9ee9042427e3f8e465`（1,473,170 B）。
- 验证：五线 `:build` → BUILD SUCCESSFUL in 15s。产物 sha256：1.21.1 `b0d25fdb7f8fca099285083e9fd977a78e837ff0e3a3ddf329ef6755b9b8ce43`、1.20.1 forge `a06fafbc410b7d4fa9e3db40411482c03a07d515de26665836d3e016d99d0e74`、26.1.2 `fb365552297baa12de9658d06cea61e99178093c2f13bc56405600130d99d9b6`、fabric-1.20.1 `37053486cfa9c4db2fd57635f49044ef9a6cd6af3b71936f0ea8ca2913949233`、fabric-1.21.1 `d21d0ef16969ed66b8c84c08da94d069e3e8a026a671e94ddd8489e6ecb9b1f2`。
- 实机验证（2026-11-14，neoforge-26.1.2 + neoforge-1.21.1，`26.4-SNAPSHOT.41`）：两线均与 bbmodel 同形——蓝色瓶身、金色下半身、蓝色笼状条带/蝴蝶结、金色瓶盖，不再是此前的扁平蓝瓶或整体反色的金壳。截图：`run/neoforge-26.1.2/screenshots/2026-11-14_15.14.58.png`、`run/neoforge-1.21.1/screenshots/brew1211_sky3.png`；26.1.2 角度拼图 `build/tmp-dsh/signed2612_angles.png`。forge-1.20.1 与两条 fabric 线字节相同但本轮未实机。读数见 `docs/reports/2026-11-14-brew-uv-41.md`。

## 26.4-SNAPSHOT.40

### 本线

- 修复：`astral_dice:skill_damage` 对护甲值/韧性/保护附魔/抗性提升/固定点数减伤改为等值伤害。五线同时把它加入 `bypasses_enchantments` 与 `bypasses_resistance`（护甲/无敌帧原本已 bypass），并让 `ChipDamageHandler` 把 `SKILL_DAMAGE` 判为不可削减——磨刀石 -2、sherry 层数、kangel -1 不再生效。保命机制（安全气囊、磨刀石保留 1 血、RenShield 黄心吸收）不变；吸收黄心与摩西「破绽」闪避仍会先结算。
- 文档：`ModDamageTypes` javadoc 与攻击/法术伤害链表格改为等值口径；N11a 记录裁决与修前/修后读数。
- 验证：五线 `:build` → BUILD SUCCESSFUL in 15s。产物 sha256：1.21.1 `88a8767cefe935b79ca7c3ead039827110e387b7ee0ddaf4b37d32eb1f09224d`、1.20.1 `76bbd00e7f73c8cbf0486a20ff54e5614ac10a929e2b32e872aea5ee0b96e21c`、26.1.2 `483565d1dbe21772978184904e5871f9bc411995e3fba6e4c087fd36a2b7b252`、fabric-1.20.1 `8e5ba7055d000d0e8b256364b5860614f78944c99fa59359e87d3f5284b60bf5`、fabric-1.21.1 `1438531703e02c0f2f56e4bf26a7e2f6b4084d8ecb05c72d576c746dc60996e1`。
- 实机验证（2026-11-14，neoforge-1.21.1 + forge-1.20.1，`26.4-SNAPSHOT.40`）：抗性提升 II + 保护 IV 下，普通 `mob_attack` 10 被削到 3.37 / 3.83，而 `skill_damage` 5 恰好造成 5.0（修前：单独抗性 II 把 5 削到 3.0，单独保护 IV 削到 4.2）；真实 Z3000 四格拖拽同样从带防御的僵尸身上扣掉正好 5.0。读数见 `docs/reports/2026-11-14-skill-damage-equal-40.md`。

## 26.4-SNAPSHOT.39

### 本线

- 素材：【仙酿】（`astral_dice:souri_drink` 且 `Variant=1`）改用新的 `models/winegourdbetter.bbmodel`（130 骨骼 / 724 方块 / 128×128 UV），不再与【葫芦饮】共用同一份几何。
- 生成脚本 `build/tmp-dsh/gen_winegdbetter.py`：Blockbench bedrock 方块 → GeckoLib `1.12.0` 几何（x 镜像、旋转符号 `(-x, -y, z)`、逐面 UV 规则、底面负高度翻转），并用「把 `winegourd.bbmodel` 重新生成后与仓库内 `winegourd.geo.json` 逐骨骼比对」做自检（完全一致）。
- 五线同步更新 `geo/winegourdbetter.geo.json`（26.1.2 为 `geckolib/models/winegourdbetter.geo.json`）与 `textures/entity/winegourdbetter.png`（五线字节一致）。
- 验证：五线 `:build` → BUILD SUCCESSFUL in 10s。实机（2026-11-14，neoforge-1.21.1，`26.4-SNAPSHOT.39`）：`/summon astral_dice:souri_drink` + `Variant=1` 后四个朝向截图判读，蓝色瓶身 / 金色束带与绳结 / 金色瓶盖与底缘与 bbmodel 预览同形，瓶身贴图与 UV 对应正确；日志无缺贴图/模型告警。其余四线为同一份字节（geo sha256 `1c760d12da6b2047`、tex `8227d5b2fecafd98`），仅核对了路径与文件存在，未实机。读数见 `docs/reports/2026-11-14-brew-model-39.md`。

## 26.4-SNAPSHOT.38

### 本线

- 修复：两条 Fabric 线的反击闸门里保留了旧的「有盾 或 金鲤」早退，只装 Z3000（无盾）的玩家永远打不出反击层数。现改为唯一闸门 `counterCarrier`（盾 / 金鲤 / Z3000 任一）；1.20.1 仍按每次触发扣 1 层。
- 修复：fabric-1.20.1 的 `BonnieSignItem` 击杀分发补上 `DeathTriggerGuard`（`sign_kill`），与 1.21.1 和 P0 三线一致，避免嵌套 hurt 让同一次死亡的 `Z3000SignItem.onKill` 跑两遍。
- 文档：两条 Fabric 线的 Z3000 指南条目不再声称「10 秒反击状态」（该状态机 `CounterStateManager` 只在 P0 三线存在），改为一次性反击 + 最多 4 层的描述；补丁脚本曾把两个语言键挤在同一物理行，现已拆回两行。
- 验证：`:fabric-1.20.1:build :fabric-1.21.1:build` → BUILD SUCCESSFUL in 1s。产物：`astral_dice-26.4-SNAPSHOT.38+fabric_1.20.1.jar`（sha256 `1d65817bbf67d827715e3ac7ca2a51412526955c309a7465292a6e5ae92806a7`）与 `astral_dice-26.4-SNAPSHOT.38+fabric_1.21.1.jar`（sha256 `47bfc98f8b95fd9b06465c7e089e869c22d6d79b7ce15b45c20c34b5ab272061`）。
- 实机验证（2026-11-14，两条 Fabric 线，`26.4-SNAPSHOT.38`）：只装 Z3000、无盾、反击层数 1，被敌对僵尸近战命中 → 层数 1 → 0，僵尸受到反击伤害（1.20.1 1000 → 999.06，玩家 20 → 18.33；1.21.1 僵尸 20 → 19.06）；随后拖拽击杀仍只打一条 `AP_Z3000_DRAG_KILL`，层数 0 → 1。读数见 `docs/reports/2026-11-14-z3000-fabric-37.md`。

## 26.4-SNAPSHOT.37

### 本线

- 移植：垃圾桶立牌（Z3000）落地 fabric-1.20.1 与 fabric-1.21.1，行为与 P0 三线一致。两线各新增 item/sign/Z3000SignItem、entity/GrapplingHookEntity、client/GrapplingHookRenderer，三个玩家附件 z3000_attack_stacks / z3000_healthy_kills / z3000_last_cooldown_reduction，物品与实体注册、创造栏条目，以及以 z3000_status / z3000_passive 为键的 tooltip 分支。
- 战斗接线：DiceCombatEvents 的「反击」闸门把垃圾桶立牌与金鲤立牌同权（1.20.1 另把层数扣减一并走 counterCarrier 标志；金鳞奖励仍只认金鲤）。RenShieldManager 在 voidShield 与 cleanupStale 两处都保留计数器层数。
- 数据对齐（五线）：astral_dice:z3000_sign 此前既不在 Curios stand 标签、也不在 astral_dice:signs 标签里，而其他立牌都在。现在每条线的两个标签都登记了它。（stand 槽位本身由代码注册：Forge 线 AstralDiceMod 的 SlotTypeMessage，Fabric 线走 Trinkets 槽类型；标签是成员元数据，不是装备闸门。）
- 资源与数据：吸尘头/管线模型与贴图、垃圾桶立牌贴图复制到两条 fabric 线；datagen 生成配方（漏斗 / 红石 / 铁锭 / 空白立牌 / 铁粒 / 骰子）与物品模型；两线三语各补 11 个 z3000 语言键（zh_cn / en_us / ja_jp）。
- 验证：:fabric-1.20.1:compileJava :fabric-1.21.1:compileJava → BUILD SUCCESSFUL in 3s；:fabric-1.20.1:runDatagen :fabric-1.21.1:runDatagen → BUILD SUCCESSFUL in 15s（385 个文件缓存，写入 5 个）；:fabric-1.20.1:build :fabric-1.21.1:build → BUILD SUCCESSFUL in 4s。Fabric 的 Curios shim 位于 com.merlinkitsune.astral_dice.compat.curios，不是 top.theillusivec4.curios.api，复制来的类已按此改导入。
- 实机验证（2026-11-14，fabric-1.20.1 + fabric-1.21.1，`26.4-SNAPSHOT.37`）：两线均通过 Z3000 矩阵——4.5 格拉取 1000 -> 995、终点 1.5 格且带拖拽 tag；17 格拒绝（`AP_Z3000_REJECT reason=too_far`，冷却不变）；冷却闸门（cdEnd 不变、selecting=false）；拖拽后延迟击杀给 +1 反击并 -33% 冷却；两个 20 血击杀把攻击叠层 0 -> 1（`ATTACK_DAMAGE` 1.0 -> 2.0）。读数与实测坑见 `docs/reports/2026-11-14-z3000-fabric-37.md`。未覆盖：反击层数消耗路径、视觉、1200 tick 节流在连续击杀下的表现。

## 26.4-SNAPSHOT.36

### 本线

- 移植：目标选择器 ActionBar 的「选择一个{类别}目标」文案（六词闭集 敌对 / 友方 / 中立 / 任意 / 玩家 / 女仆，不再拼接技能或效果牌名）移植到 fabric-1.20.1 与 fabric-1.21.1。两线新增 target/TargetPromptCategories（同样的 TargetType 默认映射与附属覆写入口），并清掉同样的 28 个死语言键（每份语言文件的 msg.astral_dice.target_select* 键由 44 个减到 23 个）。
- 验证：:fabric-1.20.1:compileJava :fabric-1.21.1:compileJava → BUILD SUCCESSFUL in 3s；:fabric-1.20.1:build :fabric-1.21.1:build → BUILD SUCCESSFUL in 6s。产物：astral_dice-26.4-SNAPSHOT.36+fabric_1.20.1.jar（sha256 c334b98b65a81951f8ef2630c1d1dd6b23a43f0e37c60fc43b85f1300b6b1b8b）与 astral_dice-26.4-SNAPSHOT.36+fabric_1.21.1.jar（sha256 9bf15aacf244b4690747c46c1416e6726dc81de98017235cc1ca07ad45885e88）。
- 实机验证（2026-11-14，fabric-1.20.1 + fabric-1.21.1，`26.4-SNAPSHOT.36`）：按真实持卡右键路径（hotbar.0 + `gameMode.useItem`）分别读到 友方 / 中立 / 玩家 文案与「移出手持即退出选择」后缀；1.20.1 用 `TargetSelectionClient.steadyPrompt()` 反射判读，1.21.1 因 Java 21 限制反射被拒，改用 `fabric-1.21.1/run/client/screenshots/` 截图判读。读数与截图哈希见 `docs/reports/2026-11-14-target-selector-actionbar-36-fabric.md`。拒绝态与「任意」「女仆」词条在 Fabric 两线未覆盖。

## 26.4-SNAPSHOT.35

### 本线

- 变更：目标选择器的 ActionBar 不再拼接技能 / 效果牌名字，常驻提示改为「选择一个<类别>目标」，类别是闭集六选一：`hostile` / `friendly` / `neutral` / `any` / `player` / `maid`（中：敌对 / 友方 / 中立 / 任意 / 玩家 / 女仆）。
- 接口：P0 三线新增 `target/TargetPromptCategories`。默认类别按会话 `TargetType` 推导（`ENEMY` / `ENEMY_OR_RIVAL` → 敌对；`CREATURE` / `CREATURE_OR_RIVAL` → 中立；`NON_HOSTILE` → 友方；`LIVING` → 任意；`PLAYER` → 玩家）；附属模组可按 actionId 覆写：`registerActionCategory(actionId, category)`。女仆一词留给 TLMDice 附属（注册已登记为 P1 欠账 D13）。
- 清理（死条目）：九份语言文件删除 20 个 `msg.astral_dice.target_select.skill.`、5 个 `...valid_target.` 与零引用的 `active` / `rejected` / `self_unsupported`；客户端删除 `skillName()` / `validTargetName()`，三线 11 个物品类里的旧「技能名」注释一并清掉。
- 验证：`:neoforge-1.21.1:compileJava :forge-1.20.1:compileJava :neoforge-26.1.2:compileJava` → `BUILD SUCCESSFUL in 8s`，exit 0。实机验证见下；fabric 两线本轮不改文案（P1）。
- 实机验证（2026-11-14，P0 三线 `26.4-SNAPSHOT.35`）：1.21.1 覆盖敌对 / 友方 / 中立 / 玩家 / 拒绝态，1.20.1 覆盖敌对 + 友方，26.1.2 覆盖敌对 + 玩家，均为新文案且无技能名；截图与 sha256 前 16 位见 `docs/reports/2026-11-14-target-selector-actionbar-35.md`。「任意」「女仆」当前不可达（无 `TargetType.LIVING` 动作；女仆注册在 TLMDice，P1 欠账 D13）。

## 26.4-SNAPSHOT.34

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.34`（五线）；产品代码只有三线渲染器各 1 行。
- 修复：`.33` 漏改的 3 处 0.65 —— 1.21.1 / 1.20.1 的 `render()` 管道起点、26.1.2 的 `shouldRender()` 剔除 AABB，全部改为 `START_HEIGHT_FACTOR`（0.45），管道现在真的从玩家中心下方伸出。字节码复核：`GrapplingHookRenderer.class` 中 `0.45d` 出现 2 次、`0.65d` 0 次。
- 构建：`:neoforge-1.21.1:build :forge-1.20.1:build :neoforge-26.1.2:build` → `BUILD SUCCESSFUL in 20s`，EXIT=0。产物 SHA-256：1.21.1 `9f70316fa0e0411d6d0440b7f9fe969064d48f55067b3dca1c8655f41d995244`；1.20.1 `03fecaf1e6b7521e69cc3cb75b816d6cfa8f18ac184023445f7351d557fcd349`；26.1.2 `4ca7e6aa6f6eddcf6d9d164f73a829a657cc31e5a6431af99779a02bcd45dc57`。
- 实机：.34 已在 P0 三线（neoforge-1.21.1 / forge-1.20.1 / neoforge-26.1.2）重跑 Z3000 全矩阵：9 格拖拽 1000 -> 995、终点 1.5 格；17 格拒绝（`target_too_far`，冷却未扣）与 16.00 格施放；拖完 5-6 秒后再击杀仍给 +1 反击并 -33% 冷却；反击封顶 4；每 1200 tick 最多减一次冷却；攻击叠层封顶 12（基础 1 -> 13、基础 100 -> 112）；最大生命 <20 的击杀不计层；冷却门控生效。管道起点/接头视觉已由用户目视确认（2026-11-14，1.21.1 第三人称截图）。报告：`docs/reports/2026-11-14-z3000-devnext-34-acceptance.md`。未 push/tag/CF。

## 26.4-SNAPSHOT.33


### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.33`（五线）；产品代码/资源改动在 P0 三线（neoforge-1.21.1 / forge-1.20.1 / neoforge-26.1.2），fabric 两线仅版本同步。
- 修复（抓钩视觉）：`vacuum_piece` 模型中轴在模型 x=0，而 `vacuum_head` 中心在 (8,8,8)；`ItemRenderer` 会对物品 pose 统一平移 -0.5，导致管道相对头部横偏约半格。渲染器改为在 `rotateToDirection` 之后加 `PIPE_X_CENTER_FIX = 0.5` 平移，使管道接到头部正中心；头部模型本身不动。起点常量 `START_HEIGHT_FACTOR = 0.45` 已定义，但 1.21.1 / 1.20.1 的 `render()` 起点与 26.1.2 的剔除 AABB 仍残留 0.65（替换命中错行），.33 实机管道仍从胸口出线，由 .34 修正。
- 调整：`GrapplingHookEntity.PULL_STEP` 0.175 → 0.5 格/tick，拖拽速度约提升到 3 倍（1.5 格面前距离与 1.25 格停止距离不变）。
- 修复（拖拽击杀给反击的语义）：不再要求「本次拖拽的 5 点技能伤害直接击杀」才给层。`attach()` 给目标打上 `astral_dice.z3000_dragged.<owner uuid>` 标记，`Z3000SignItem.onKill` 在击杀者击杀带自己标记的目标时给 +1 层反击，不限击杀时机；删除 `grantCounterOnKill` 字段、五参构造与 `hitTarget()` 里的直接授予，击杀钩子成为唯一加层路径；`DeathTriggerGuard` 保证同一次死亡只分发一次，不会重复加层。
- 本地化：三线中英日 tooltip 与手册文案改为「被拖拽过的目标被击杀时获得 1 层反击，不限击杀时机」。
- 兼容：26.1.2 的 `Z3000SignItem` 用 `Entity#entityTags()` 读实体标签，1.20.1 / 1.21.1 仍用 `getTags()`。
- 验证：`:neoforge-1.21.1:build :forge-1.20.1:build :neoforge-26.1.2:build` → `BUILD SUCCESSFUL in 3s`，exit 0。产物 SHA-256：1.21.1 c76e5b8fcb3fa11403f842add19e964a8a12bb5bb73598bcb099176bd688ffd3；1.20.1 25954b9d92d9ec031f814112fb3e25a0a0fd21e89b8ac1f7295b8af2920f3866；26.1.2 ea86f9827bbc126ac472caa01b7cd30688cc17067e9ec975573ab789af5585b6。
- 实机：.33 在 1.21.1 跑通 Z3000 功能矩阵（9 格拖拽 1000→995 且停在 1.5 格、17 格拒绝 / 16.00 格可施放、延迟击杀 +1 层、反击封顶 4、-33% 冷却每分钟一次、攻击叠层到 12 后不再涨、<20 血不计、冷却门控）；1.20.1 / 26.1.2 未跑。管道起点问题见 .34。未 commit/push/tag/CF。

## 26.4-SNAPSHOT.32

### 本线

- 修复：26.1.2 的 `GrapplingHookRenderer` 在实体渲染器构造阶段创建 `ItemStack`，此时物品组件尚未绑定，资源重载抛 `Components not bound yet`（`Failed to create model for astral_dice:grappling_hook`），客户端停在标题画面无法进入世界；改为首次 `extractRenderState` 时惰性创建管道/头部物品栈。
- 构建：P0 三线重新构建并通过；1.21.1 / 1.20.1 / 26.1.2 产物 SHA-256 分别为 c4ff8df0e6348d039e86d83670f3548f59d6a18ea7c11b467fcb111d0c3130ca、9aa7b89dc525ce2b33c58ce411344afcfec469ba04f3271b46ec669e34818cfc、b1646981ca216380104ef0bbc048dcba8996708f3b3fbe49ecc1439380fee28a。
- 实机：26.1.2 修复后 READY，Z3000 全套 PASS（9 格拖拽 + 5 点伤害、17 格拒绝 / 16.00 格可用、拖拽击杀 +1 反击与 3550→2379 冷却缩减、同分钟第二杀不重复、攻击 12/13 封顶、低血不计、冷却门控）；报告见 `docs/reports/2026-11-14-z3000-acceptance.md`。

## 26.4-SNAPSHOT.31

### 本线

- 新增：垃圾桶立牌 z3000_sign（稀有）落地 P0 三线（neoforge-1.21.1 / forge-1.20.1 / neoforge-26.1.2）；fabric 两线仅版本同步。
- 主动「过来把你」：16 格内选定敌对目标后生成抓钩，目标被拖到玩家面前 1.5 格并受到 5 点技能伤害；若这次技能伤害直接击杀目标，获得 1 层「反击」。
- 被动「回收利用」：击杀敌对目标使主动剩余冷却缩短 33%，每分钟最多一次；每击杀 2 个最大生命 ≥20 的敌对目标攻击力 +1，最多 +12。攻击加成通过固定 id 的属性修饰符刷新。
- 兼容：Z3000 的反击层可在没有鼠鼠护盾或金鲤时触发 10 秒反击状态；护盾清理与反击状态过期不会清掉 Z3000 的层数。
- 配方：HRH / ISI / TDT（H=漏斗、R=红石、I=铁锭、S=空白立牌、T=铁粒、D=普通骰子），已生成三线 recipe/advancement；verify_crafting_recipe_uniqueness.py 三线 collisions=0。
- 资源与本地化：三线新增 z3000_sign 物品模型、32×32 贴图、创造栏条目与中英日 tooltip/手册文本；26.1.2 为隐藏物品 vacuum_piece 声明自定义模型，修复 runClientData 的 Missing item model definitions。
- 验证：:neoforge-1.21.1:build :forge-1.20.1:build :neoforge-26.1.2:build → BUILD SUCCESSFUL in 13s，exit 0。产物 SHA-256：1.21.1 3f3e2781a316b1bcffbadd40f071f5a86683e7a14489a325e2dceff5f7de1ebe；1.20.1 a9dd78593fc5a3cce88bcf6f29bb607d4806e2ab3eab4a6aa4b559d9e9d6dd09；26.1.2 305c19dc45e5850cc5563147cca682575254e50cf14bf353800011180095cff6。
- 实机（.31 产物）：1.21.1 与 1.20.1 主链路 PASS（9 格拖拽 + 5 点伤害、17 格拒绝 / 16.00 格可用、拖拽击杀 +1 反击、每分钟一次 -33% 冷却、同分钟第二杀不重复缩减、攻击叠层与 +12 封顶、低血不计；1.21.1 的叠层封顶与低血排除仅有链路日志，数值读数未留档）。26.1.2 在 .31 启动时因渲染器构造期 `Components not bound yet` 崩溃，改由 .32 修复后全套 PASS。报告见 `docs/reports/2026-11-14-z3000-acceptance.md`。未 commit/push/tag/CF。

## 26.4-SNAPSHOT.30

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.30`（五线）；仅 `neoforge-1.21.1` 有产品代码/资源改动，其余四线仅为版本同步。
- 清理（仅 neoforge-1.21.1 原型）：删除抓钩原型剩余的全部第三方派生内容——6 个 `grappling_hook_{attach,shoot}_*.ogg` 音效、`textures/entity/hook/grappling_hook.png`、声音注册与字幕、第三方声明/许可文件，以及 `GrapplingHookEntity`/`GrapplingHookRenderer` 里的 SPDX/许可头。
- 重写：`GrapplingHookEntity` 与 `GrapplingHookRenderer` 改为项目自有实现，保留同样的拖拽行为与 `vacuum_piece` 管道 / `vacuum_head` 头部视觉；无物品、无方块钩取、无玩家牵引、无伤害；临时入口仍是 OP 2 的 `/astralhook <target>`。
- 验证：五线 `:build` PASS（`BUILD SUCCESSFUL in 12s`，exit 0）；`astral_dice-26.4-SNAPSHOT.30+neoforge_1.21.1.jar` SHA-256 `fdea2efe2e62c5588e1f443654d61ef00180ced33980fa19804ab9f63dee6dcf`；本条未实机。未 commit/push/tag/CF。

## 26.4-SNAPSHOT.29

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.29`（五线）；仅 `neoforge-1.21.1` 有产品代码改动，其余四线仅为版本同步。
- 修复（仅 neoforge-1.21.1 原型）：`EntityRenderDispatcher` 已把 PoseStack 平移到实体位置，渲染器又叠加了世界坐标，导致管道/头部被画到偏移两倍处而不可见。现将 from/to/head 全部改成相对实体原点坐标。
- 验证：`:neoforge-1.21.1:build` 通过；1.21.1 在超平坦测试世界实机重跑，可见白色管道从玩家连到目标，目标被拖到正前方 1.5 格，管道随距离缩短；关键帧 `vac29-700/1100/1500/3000.png`，日志以 `AP_GRAPPLE_END reason=arrived age=53` 结束。头部可见，但源模型只有 1.8px 高，侧视仍像一块橙红扁板；是否加厚待用户目视裁决。

## 26.4-SNAPSHOT.28

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.28`（五线）；仅 `neoforge-1.21.1` 有产品代码改动，其余四线仅为版本同步。
- 修复（仅 neoforge-1.21.1 原型）：抓钩实体新增同步的 owner 实体 id；客户端 `Projectile#getOwner()` 不会解析 ownerUUID，导致渲染器拿不到玩家、整条管道不显示。渲染器改用 `getRenderOwner()`。
- 验证：客户端探针确认 owner 同步成功（`getRenderOwner()` 返回 `LocalPlayer Dev`）；实机重跑仍看不到管道/头部，原因是渲染器偏移，已在 `.29` 修复。

## 26.4-SNAPSHOT.27

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.27`（五线）；仅 `neoforge-1.21.1` 有产品代码改动，其余四线仅为版本同步。
- 改动（仅 neoforge-1.21.1 原型）：抓钩保留 `.26` 的发射/命中/拖拽动画与音效，把钩头换成我们的 `vacuum_head` 模型、铁链换成白色 `vacuum_piece` 管道逐节渲染；移除原 `GrapplingHookModel` 与锁链方块绘制。
- 验证：构建通过；1.21.1 实机重跑看不到管道/头部，原因是客户端 owner 为空且渲染器重复叠加实体偏移；两处已在 `.28`/`.29` 修复。

## 26.4-SNAPSHOT.26

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.26`（五线）；仅 `neoforge-1.21.1` 有产品代码改动，其余四线仅为版本同步。
- 修复（仅 neoforge-1.21.1 原型）：被拖拽目标进入停止阈值后，直接吸附到玩家正前方 1.5 格，避免 0.175 格步长把目标留在 2~3 格之外。
- 验证：`:neoforge-1.21.1:build` PASS；2026-11-13 19:06/19:08 实机 1.21.1 确认目标从 9 格拉到玩家正前方 1.5 格（z=-1.00），日志 `AP_GRAPPLE_END age=49`；截图见 `docs/reports/2026-11-13-grappling-hook-live.md`，待用户目视确认。

## 26.4-SNAPSHOT.25

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.25`（五线）；仅 `neoforge-1.21.1` 有产品代码/资源改动，其余四线仅为版本同步。
- 改动（仅 neoforge-1.21.1 原型）：抓钩不再作为物品，也不再抓方块把玩家拉过去。现在钩子飞向活体怪物、命中后勾住，并把目标拖到玩家视线前方 1.5 格；目标靠近时锁链同步缩短。临时入口为 OP 2 的 `/astralhook <target>`，只接受 `Mob` 目标且不结算伤害。
- 范围：仍是 1.21.1 单线视觉/机制原型；钩模型、锁链渲染与音效仍属临时验证素材。
- 验证：`:neoforge-1.21.1:build` PASS；2026-11-13 18:43 实机 1.21.1 确认锁链从玩家伸向目标、目标被拖动、链长随距离缩短；但目标停在距玩家约 2.7 格处，已由 `.26` 吸附修正。

## 26.4-SNAPSHOT.24

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.24`（五线）；仅 `neoforge-1.21.1` 有产品代码/资源改动，其余四线仅为版本同步。
- 新原型（仅 neoforge-1.21.1）：抓钩初版原型，当时为物品形态（右键发射/收回）；后续条目已改为 OP 2 命令并移除物品路径。
- 验证：`:neoforge-1.21.1:build` 在 `.24` PASS；未实机。
- 范围：1.21.1 单线效果原型，不是完整垃圾桶立牌，也未向其他四线移植。

## 26.4-SNAPSHOT.23

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.23`（五线）；仅 `neoforge-1.21.1` 有产品代码/资源改动，其余四线仅为版本同步。
- 修复（仅 neoforge-1.21.1 原型）：吸尘头模型的 UV 仍是 bbmodel 的 64 单位空间，而 `FaceBakery` 始终按 16 单位换算，导致取样越界、头部显示为白色平板。生成模型时把 UV 统一除以 4 转到 16 单位空间。
- 范围：仍是垃圾桶立牌原型（隐藏 `vacuum_piece` + OP 2 的 `/astralvacuum`），不是完整立牌。
- 验证：待构建与实机目视。

## 26.4-SNAPSHOT.22

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.22`（五线）；仅 `neoforge-1.21.1` 有产品代码改动，其余四线仅为版本同步。
- 修复（仅 neoforge-1.21.1 原型）：吸尘管道在拖回时真正变短。`DisplayRenderer` 完全不读取 `Entity.isInvisible()`，此前 `setInvisible(true)` 隐藏的旧节仍会被渲染，看起来像一条不会缩短的静态管道。现在隐藏的节还会被 `hideSegment(...)` 挪到 `level.getMinBuildHeight() - 8`。
- 修复（仅 neoforge-1.21.1 原型）：吸尘头在每次几何更新时显式恢复可见，并改为非等比缩放 `HEAD_SCALE_XZ=3`、`HEAD_SCALE_Y=4`（源模型只有 1.8 像素高），加 `HEAD_HOVER=0.02` 避免与地面 z-fighting。
- 修复（仅 neoforge-1.21.1 原型）：所有吸尘显示实体带 `astral_vacuum` 标签；`ServerStartedEvent` 清理中断测试遗留的孤儿显示实体，`ServerStoppingEvent` 清理仍在活动的管道。
- 诊断（仅 neoforge-1.21.1 原型）：每 5 tick 输出 `AP_VACUUM_GEOM age=... len=... visible=... head=... target=...`，报告当前管道长度与可见节数。
- 范围：仍是垃圾桶立牌原型（隐藏 `vacuum_piece` + OP 2 的 `/astralvacuum`），不是完整立牌。
- 验证：`./gradlew.bat :neoforge-1.21.1:build :forge-1.20.1:build :neoforge-26.1.2:build :fabric-1.20.1:build :fabric-1.21.1:build --console=plain` 结果为 `BUILD SUCCESSFUL in 10s`（exit 0）；根 `build/libs` 已有五枚 `.22` jar，`run/neoforge-1.21.1/mods` 已换成 `.22` neoforge jar。实机（仅 neoforge-1.21.1，超平坦世界 新的世界）：管道缩短与直线牵引已确认（AP_VACUUM_GEOM len 7.18 → 1.01、visible 10 → 1）；头部实体已选中 astral_dice:item/vacuum_head，但贴图取样仍越界、显示为白色平板，头部视觉未修好。

## 26.4-SNAPSHOT.21

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.21`（五线）；仅 `neoforge-1.21.1` 有产品代码改动，其余四线仅为版本同步。
- 修复（仅 neoforge-1.21.1 原型）：吸尘头不再悬空、不再看起来被压扁。`ItemRenderer` 在显示变换之后固定执行 `translate(-0.5)`，导致 scale=2 的模型三轴各偏移 +0.5 格；`baseDisplayTag()` 改为写 `translation = -0.5*(scale-1)`，头部底边落在地面。
- 变更（仅 neoforge-1.21.1 原型）：管道改为沿固定 `pullDir` 的贴地直线，从起点直达吸尘头；去掉二次贝塞尔侧向 `bow` 与逐节重取地面造成的弯曲。每节按 0.75 格等距排布，未伸到的节先隐藏；吸尘头从施放者面前出发，目标沿同一直线被拖回。
- 变更（仅 neoforge-1.21.1 原型）：速度降低 50%：`EXTEND_TICKS` 8 → 16、`PULL_STEP` 0.35 → 0.175；`MAX_LIFE_TICKS` 80 → 160，半速下留出余量。`HEAD_FRONT` 从 `4.072/16*2` 更正为实际模型前端 `3.986/16*2`。
- 范围：仍是垃圾桶立牌原型（隐藏 `vacuum_piece` + OP 2 的 `/astralvacuum`），不是完整立牌。
- 验证：`./gradlew.bat :neoforge-1.21.1:build :forge-1.20.1:build :neoforge-26.1.2:build :fabric-1.20.1:build :fabric-1.21.1:build --console=plain` 结果为 `BUILD SUCCESSFUL`（最终重跑 3s）；`.21` jar 内 `VacuumPipeManager$Pipe` 已含 `pullDir` 字段与 `pipeStart(ServerLevel, ServerPlayer, Vec3)`（`javap` 复核）。本轮未实机：头部贴地、直线牵引与半速均未目视验证。

## 26.4-SNAPSHOT.20

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.20`（五线）；仅 `neoforge-1.21.1` 有产品代码改动，其余四线仅为版本同步。
- 修复（仅 neoforge-1.21.1 原型）：动态吸尘管道的拉到位判定 `ARRIVE_DISTANCE` 从 `1.35` 改为 `1.60` 格。目标被 `FRONT_OFFSET=1.5` 拉到身前 1.5 格后，旧阈值 `1.35` 永远不满足，导致 `AP_VACUUM_DAMAGE` 不触发；现在到 1.5 格即判定到位并结算 5 点技能伤害。
- 范围：仍是垃圾桶立牌的原型（隐藏 `vacuum_piece` 物品 + OP 2 的 `/astralvacuum`），不是完整立牌。
- 实机（仅 neoforge-1.21.1）：超平坦世界 `新的世界`，目标为 1000 血的僵尸，玩家前方 8 格施放。生成 13 个 `Display.ItemDisplay`（12 节 + 1 头）；目标距离 8.00 → 7.65 → 4.15 → 1.50；日志出现 `AP_VACUUM_DAMAGE ... damage=5.0` 与 `AP_VACUUM_END reason=arrived age=27`，显示实体全部回收。基础伤害锚点为 5.0；目标实际掉血 28（1000→972），差值疑似来自伤害折叠效果牌加成，尚未隔离确认。

## 26.4-SNAPSHOT.19

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.19`（五线）；本轮新增垃圾桶立牌「动态吸尘管道」的 `neoforge-1.21.1` 单线原型，尚不是完整立牌。
- 原型（仅 neoforge-1.21.1）：隐藏物品 `astral_dice:vacuum_piece` 与 OP 2 命令 `/astralvacuum <target>`。管道由一串 `Display.ItemDisplay` 组成：最多 24 节直管（每节 0.75 格）加一个吸尘头。各节沿二次贝塞尔曲线排布并带轻微侧弯，按当地地面高度贴地；每 tick 只改实体位置与朝向，不重写 transformation NBT。
- 原型模型：`vacuum_head.json` 由 `models/vacuumhead.bbmodel` 转换（18 个元素，128x128 贴图从 data URI 解出）。Blockbench 的 16.38954 与 -26.56505 度不是原版允许的元素旋转角，已夹到 22.5 / -22.5 度；头部整体平移，使 +Z 前端位于显示中心前 0.509 格、底部贴地。`vacuum_piece.json` 是沿 +Z 的 1 格长灰白细管，每节缩放到 0.75。
- 原型机制：目标必须是 16 格内的 `Enemy`。前 8 tick 伸管，之后每 tick 把目标向施放者面前 1.5 格拉 0.35 格；目标进入 1.35 格时造成 5 点技能伤害；最长 80 tick。日志锚点：`AP_VACUUM_START`、`AP_VACUUM_PULL`、`AP_VACUUM_DAMAGE`、`AP_VACUUM_END`。
- 验证：两个生成的物品模型均通过 `BlockModel.fromStream` 解析（1 / 18 个元素）；`./gradlew.bat :neoforge-1.21.1:build` 通过；隐藏物品未加入创造栏。本轮未实机：渲染、头部朝向、贴地与牵引均未验证。
- 未包含：真正的垃圾桶立牌物品、主动/被动、配方、tooltip、手册条目，以及另外四线的移植。

## 26.4-SNAPSHOT.18

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.18`（五线）；本轮把反击改为 10 秒近战状态（P0 三线；fabric 两线在 P1 前保持旧语义）。
- 反击状态（26.1.2 / neo21 / forge）：新增 `CounterStateManager`。符合条件的近战命中激活 `ren_counter` 效果，固定 200 tick；状态期间每次符合条件的近战命中都免费反击。后续命中不刷新时长，效果也不再镜像可激活次数。
- 限制：只有近战命中能激活或触发状态；弹射物、爆炸、魔法与技能 / 卡牌伤害均排除；友方角色（玩家、车万女仆）既不激活也不被反击；其余目标（含中立 / 被动生物）都会被反击。
- 一致性（26.1.2 / neo21 / forge）：26.1.2 补上另外两线已有的 `DeathTriggerGuard.claimPair` 去重，一次挥击不会反击两次；`CounterStateManager.isMeleeDamage` 同时排除本模组全部自定义伤害（技能、卡牌法术、真实、额外、卡牌费用、不可减免、骰子伤害），技能或卡牌伤害不会激活或重复触发状态。
- 资源规则：只有成功激活才消耗 1 次可激活次数；「金鳞」也只在成功激活时 +1。游戏大师护盾在佩戴金鲤时上限为 4，不再把已有的 4 层压回 1 层；护盾消失不再移除已经激活的 10 秒状态。
- 安全气囊：近战致命伤仍会被无效化，并先激活 10 秒状态再反击攻击者；远程 / 魔法致命伤仍无效化，但不激活、不反击。
- 素材（五线）：`ren_counter` HUD 图标替换为 `images/反击.png`（392 B，SHA-256 `4e1131d856ab07ed3e68593d9fa11761b5eb505479e173d9a3368bde94fdfe3d`）。
- 构建：五线 `:build` 通过。实机验收（P0 三线，超平坦世界）：`neoforge-1.21.1` 全套 P0 反击用例通过，含车万女仆友方路径；`forge-1.20.1` 与 `neoforge-26.1.2` 核心 P0 用例通过，但两线测试环境未安装车万女仆，女仆友方路径未验证，不写 PASS。详情：`docs/reports/2026-11-12-counter-p0-acceptance.md`。

## 26.4-SNAPSHOT.17

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.17`（五线）；本轮扩展肾上腺素筹码的闪避。
- 肾上腺素（五线）：一般与高效在低血加成触发期间都获得 20%% 闪避；两枚同时装备时叠加为 40%%，每次受击只掷一次。
- 限制（五线）：只有敌对怪物的近战攻击可被闪避；玩家攻击、弹射物/远程攻击与环境伤害均不参与。
- 文案（五线，中 / 英 / 日）：两枚筹码 tooltip 与手册条目同步写明 20%% 闪避、叠加规则和仅怪物近战限制。
- 构建：五线 `:build`（仅编译 / 构建验证，本轮未实机）。

## 26.4-SNAPSHOT.16

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.16`（五线）；本轮新增蛟龙—金鲤联动、重写金鲤主动、更新两张侦探配方、修正若干立牌 tooltip，并清理手册文本。
- 素材（五线）：仙酿（Immortal Brew）效果图标替换为 `images/仙酿.png`。
- 金鲤（五线）：主动技能现在只放置饮品并使自身获得 1 层「反击」，不再获得「金鳞」；「金鳞」只能通过反击或蛟龙联动获得。tooltip 与手册文案同步重写。
- 蛟龙（五线）：主动技能使装备金鲤立牌的玩家获得卡牌时，使对方增加 1 层「金鳞」（每个目标每次主动最多 1 层）；tooltip 备注区新增说明。
- 配方（五线）：大侦探立牌改为 `RRR / GCG / BTB`（红石粉 / 金锭 / 空白立牌 / 星币 / 黄金骰子）；秘密侦探立牌的两枚望远镜改为标记涂料。
- Tooltip（五线）：少主立牌移除两处括号；小猎手立牌的放置说明第三行改为「放置期间无法攻击」开头；大当家立牌的「真实伤害」改为「技能伤害」。
- 手册（五线，中 / 英 / 日）：移除全部 `§` 染色；LF 换行改为制表符；缩短教主立牌主动描述，避免字体异常。
- 构建：五线 `:build`（仅编译 / 构建验证，本轮未实机）。

## 26.4-SNAPSHOT.15

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.15`（五线）；本轮把随机发牌收口到 `RandomCardHandler`，并修复 Bonnie 被动的随机池。
- 修复 / 功能（五线）：`RandomCardHandler.CardCategory.BATTLE` 固定为 8 张公共战斗牌——攻击-中 / 大 / 特大、防御-中 / 大 / 特大、名刀、蓄力；`ALL` 保留其余公共牌（含暗袭），但所有池都会移除专属牌与 `ATTACK_CARD_FULL_POWER`；新增 `HEALING`（汉堡 / 巧克力蛋糕 / 豪华大餐）与 `giveFixedCardTo` 公共入口。
- 修复（Bonnie，五线）：被动「击杀带标记的敌对目标」不再走私有 3 张攻击池，改为 `RandomCardHandler.giveCardTo(killer, BATTLE)`，防御 / 名刀 / 蓄力现在都能掉落。
- 重构（五线）：Pandaman 的私有治疗三选一改用 `HEALING`；Satellite 固定轨道炮、EventEffects 固定攻击-特大改走 `giveFixedCardTo`。公共牌已无私有随机池（发专属牌的能力除外）。
- 构建：五线 `:build`（仅编译 / 构建验证，本轮未实机）。

## 26.4-SNAPSHOT.14

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.14`（五线）；本轮修复 `ChipShopService.grantRefresh` 的封顶判断。
- 修复（商店三线 26.1.2 / neo21 / forge）：`grantRefresh` 原本用引用比较 `next == state`，而 `withRefreshGranted()` 即使 `refreshesLeft` 已被夹到 `REFRESH_MAX` 也总会新建记录；现改为比较 `refreshesLeft` 的值，封顶时返回 `false` 且不再写回 store。涉及 `neoforge-26.1.2/.../ChipShopService.java:105`、`neoforge-1.21.1/.../ChipShopService.java:103`、`forge-1.20.1/.../ChipShopService.java:71`。
- 构建：`:neoforge-26.1.2:build` / `:neoforge-1.21.1:build` / `:forge-1.20.1:build`（仅编译 / 构建验证，本轮未实机）。

## 26.4-SNAPSHOT.13

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.13`（五线 `neoforge-1.21.1` / `forge-1.20.1` / `neoforge-26.1.2` / `fabric-1.20.1` / `fabric-1.21.1`）；本轮为发布审计发现的两处 26.1.2 P0 行为缺口修复，以及三只特殊门禁扩到 P0 三线。
- 修复（26.1.2 秘密侦探立牌）：主动 `apply` 补回「目标已带 `UNDERCOVER_INVESTIGATION` ⇒ 记录 `AP_UNDERCOVER_REJECT` 并 return」的服务端早退闸门，与 1.21.1 / 1.20.1 对齐，避免重复施加与二次返币。
- 修复（26.1.2 会员推荐信）：`countHandCards` 原本把 `getNonEquipmentItems()` 统计两遍（主背包重复计数、副手从未计入），现改为主背包一次 + `Inventory.SLOT_OFFHAND` 副手一次；手牌 <5 的发牌门恢复正确口径。
- 门禁（P0 三线）：`verify_misaki_balance.py` / `verify_bonnie_active_order.py` / `verify_member_recommendation_hand_gate.py` 的 `LINES` 加入 `neoforge-26.1.2`；misaki 兼容 26.1.2 生成配方的字符串 `key` 与 datagen 的 `items` 首参；member 兼容 `getNonEquipmentItems()` / `SLOT_OFFHAND`。26.1.2 无 Bountiful，misaki 的 B1 赏金池检查跳过。三只门禁 exit 0（35 / 18 / 21 项）。
- 构建：五线 `.13` 一条命令 `:build` PASS（2026-11-12 01:10，21 executed / 23 up-to-date，构建源 `a248f13e`）；根 `build/libs` 五枚产物与 `.sha256` 已更新。本轮只做编译 / 静态门禁验证，未实机。

## 26.4-SNAPSHOT.12

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.12`（五线 `neoforge-1.21.1` / `forge-1.20.1` / `neoforge-26.1.2` / `fabric-1.20.1` / `fabric-1.21.1`）；本轮为 P1 欠账实机收尾 + P0 发布审计补齐。
- 修复（小猎手传送门回弹，工作树）：传送落地后新增 2.0 格「离开阈值」落地锁 —— 目标门在玩家真正走离门盘中心前不再累计站定，避免 5 秒冷却结束后原地被弹回；跨维度两门互指不再来回传送。五线同构；P0 1.21.1 实机验证同维度与跨维度均不弹回、走远后可再次使用。

- 实机（P1 三线，2026-11-11）：`fabric-1.20.1`、`fabric-1.21.1`、`neoforge-26.1.2` 均完成小猎手传送门同维度传送、跨维度放置/穿越、落地锁（6.5s 不弹回）与走远 >2 格再回门解锁；三线均 PASS。

- 文档 / 规则（2026-11-11 用户裁决重新划级）：P0 改为三线 `forge-1.20.1` / `neoforge-1.21.1` / `neoforge-26.1.2`，P1 改为两线 `fabric-1.20.1` / `fabric-1.21.1`；理由为 forge/neoforge 实现更接近、fabric 差异较大。同步更新 `docs/agent/AGENTS-full.md`、`AGENTS-dsh.md`、`AGENTS-dsh-linux.md`、`PROJECT-REFERENCE.md`、`tools/curseforge_upload.py` 的 P0 白名单，以及立牌 / 卡牌 / 伤害链 / 玩家类目标等当前规格与相关 Java 注释；历史批次记录保留原标签并加日期注记。本条只改文档 / 规则与注释，无产品代码改动，不额外 bump SNAPSHOT。

- 补齐（26.1.2 类玩家商店，P0 发布审计）：新增 `compat/playerlike/PlayerLikeWallet.java`、`PlayerLikeWallets.java` 与 `shop/ChipShopService.java`；`ChipShopState` / `ChipShopRoller` / `ChipShopOpener` 的存取与候选/开门入口由 `Player` 泛化到 `LivingEntity`，非玩家走 `PlayerLikeTargets.giveItem` 交付、失败按钱包 `deposit` 退款。玩家菜单路径不变；`:neoforge-26.1.2:build` PASS（编译/构建验证，未实机）。
- 补全（赏金池，neo21/forge）：`data/bountiful/bounty_pools/bountiful/astral_rews.json` 补 `al_sign`（EPIC）/ `inkshadow_sign`（RARE）/ `souri_sign`（LEGENDARY）/ `sykes_sign`（LEGENDARY），与 `ModItems` 的实际稀有度对齐；26.1.2 无 Bountiful，不参与。
- 门禁（2026-11-11 发布审计）：`verify_chip_shop_ui.py` 支持 `Player`/`LivingEntity` 两种签名与 neo21 泛化开门形态；`verify_bountiful_pools.py` 将 26.1.2 移出 Bountiful 版本集；`verify_forge_loader_gate.py` 对齐已提交的 `forge_version=1.20.1-47.1.47` 与 `[47.1.47,48)`；`verify_content_library.py` 移除已删除的 `moses_ready` 效果假阳性。前三项 exit 0；content-library 仍有 9 条 1.2.0 冻结快照漂移，脚本自述为一次性验收项，未计入常规门禁。

## 26.4-SNAPSHOT.11

### 本线

- 变更：版本号升至 `26.4-SNAPSHOT.11`（五线 `neoforge-1.21.1` / `forge-1.20.1` / `neoforge-26.1.2` / `fabric-1.20.1` / `fabric-1.21.1`）。前置库引脚与行为均不变（仍为 `26.4-SNAPSHOT.2` / `.2` / `.2` / `.11` / `.9`），本条只记录版本号推进，不含玩法改动。
- 文档：新增 `docs/features/souri-sign-spec.md`（**金鲤立牌**规格与实现记录：15 项冻结常量含 file:line、主动/被动/金鳞与化龙/饮品/蛟龙联动/卸下与死亡六组语义、跨线覆盖、P0 双线实机取证读数与复跑清单）。金鲤此前在 `docs/` 无任何落点，唯一真源是提交标题。
- 文档：README 依赖表改为 dev 树实际引脚并按线列出（NeoForge 1.21.1 / Forge 1.20.1 / NeoForge 26.1.2 = `26.4-SNAPSHOT.2`，fabric-1.20.1 = `.11`，fabric-1.21.1 = `.9`），版本区间说明改为「模板展开自同一引脚」；Fabric (1.20.1) 前置表第 6 行同步 `.11`。已发布的 `1.5.0` 产物仍 pin `26.4-SNAPSHOT.1`。
- 新增：**金鲤立牌**（`souri`）移植到 P1 三线 —— `fabric-1.20.1` / `fabric-1.21.1` / `neoforge-26.1.2`，至此**五线齐**。每线 9 个 Java（立牌物品 / 管理器 / 饮品实体 / 3 个效果 / 模型 + 渲染器）+ 主资源与生成产物（model / recipe / advancement），三语各 23 个 souri 键、27 个功能键与 P0 逐字一致。三线 `:compileJava` 均 BUILD SUCCESSFUL；datagen 与三线串行实机已于同日补跑通过（读数见 `docs/features/souri-sign-spec.md` §7）。语义差异：两条 fabric 线与 26.1.2 无 `activateForEntity`（仅「非玩家持牌生物主动施放」缺失，玩家路径等价）；26.1.2 的 `MamushiSignItem.addAwakening` 由 `private` 放宽为 `public static`，渲染器因 GeckoLib 5 泛型边界改用原始类型（1 条 unchecked）。
- 修复：`forge-1.20.1` 缺 `assets/astral_dice/animations/souridrink.animation.json` —— 该线 `SouriDrinkModel` 引用它但文件从未入库，饮品动画在 P0 线会静默缺失；已从 `neoforge-1.21.1` 补入同 md5 文件。
- 新增：**少主立牌**（`al`）移植到 P1 三线 —— `fabric-1.20.1` / `fabric-1.21.1` / `neoforge-26.1.2`，至此**五线齐**。每线 4 个新 Java（立牌物品 / 给牌钩子 / 筹码折扣 / 类玩家目标）+ 贴图、手册条目、三语各 13 键、生成产物（model / recipe / advancement）；并**补齐 P1 三线原本缺失的选卡基建**：`CardChoiceManager` 的 `minSlots` 变长下限重载、`CardChoiceType.titleKey(slotCount, minSlots)` 变长标题键、`CardChoiceMenu` 按 `minSlots` 判定可确认（旧 4 参调用点行为逐字不变）。三线 datagen 跑通（只新增 10 个 al 产物、无删除无漂移），三线串行实机 **PASS**（世界就绪 16.220 / 18.137 / 12.184 s，`LINUX_STOP: OK`，无新增 crash）。语义差异：三线均不覆写 `activateForEntity`（P1 无 `SignEntitySkills`，P0 本身恒 deny）；刷新只发 `ServerPlayer`；fabric-1.20.1 的 `CardChoiceType` 补两参 `titleKey`。
- 文档：新增 `docs/features/al-sign-spec.md`（**少主立牌**规格与实现记录：12 项冻结常量含 file:line、主动「强者怜悯」/ 被动「双赢」A 面给牌 / 星光属性 / 限时折扣四组语义、P1 选卡基建、13 键文本、五线覆盖与 5 条语义差异、§7 实机取证读数、复跑清单）；`docs/features/sign-roadmap.md` 的 al 行改为「五线已落地」；`tools/sign_display_names.json` 少主 `lines` 补两条 fabric 线（命名门禁 **110,663** 项 PASS）。
- 文档：新增 `docs/features/sign-roadmap.md`（立牌计划表六项状态 + 三项未实现规格 + 开工必做）；`docs/features/souri-sign-spec.md` 覆盖表改为五线；`tools/sign_display_names.json` 金鲤 `lines` 补两条 fabric 线（命名门禁现 **110,663** 项 PASS）。
- 重建：五线已按 `26.4-SNAPSHOT.11` 重建（2026-11-10 15:21，源提交 `011a6891`，一条命令跑五个 `:build`，28 executed / 16 up-to-date），README〈Build provenance〉表已换成 `.11` 真值（P0 两行含 `build-info.json` 的 commit/builtAt/classCount，另三线无描述符只有尺寸+哈希）；两枚 P0 jar 的 `<jar>.sha256` 旁证按最终字节重生成（`<line>/build/libs/` 与根 `build/libs/` 各一份）。`run/*/mods` 由各线 `pushToDevRun` 同步为 `.11`；`pushToGame` 因 `multi-dev-next` 不在整合包白名单而跳过。追加重建：P0 两线于 2026-11-11 00:21 按 `60deccc7` 再次重建（`al_sign` 创造栏修复 + 小猎手 forge 同步），neoforge-1.21.1 = 2,827,020 B / `3d4d5534…42e8` / classCount 588，forge-1.20.1 = 2,876,962 B / `6dd1d043…2f36` / classCount 613，两枚 `.sha256` 旁证已重算；`forge-1.20.1` 的 `run/1.20.1/mods` 副本由 `pushToDevRun` 重打包（2,846,569 B / `db656ab5…3bd0`），与 `build/libs` 字节不同，发布以 `build/libs` 为准。再次重建：配方换料（`273dc47a`）后 P0 两线于 2026-11-11 00:35 重建 —— neoforge-1.21.1 = 2,827,030 B / `ed22288b…380e`，forge-1.20.1 = 2,876,972 B / `8629e296…aecd`，旁证已重算（forge 的 `run/1.20.1/mods` 副本 2,846,578 B / `1a9bd4ea…2752`）。
- 新增：**小猎手立牌**（`inkshadow`，id `astral_dice:inkshadow_sign`，史诗/紫色）首版落到 P0 两线 `neoforge-1.21.1` + `forge-1.20.1`（用户 m02258：先做第一版供验收，显示效果由用户自定）。主动「暗影之门」：按技能键在准星 8 格内放**起始【传送门】**，30 秒内在另一处放**终点【传送门】**即配对；放置期间移速 +10%，且无法攻击、无法切换武器、无法与方块实体交互（服务端逐 tick 复位锁定槽位），放好终点后恢复；起始门在终点门放下前**无效**（半透明、不可穿越）；窗口超时 / 放置期死亡 / 退出 / 卸下立牌 ⇒ 本次作废、起始门消失，冷却照付。被动「双生之影」：每有一名玩家首次穿越一扇门，佩戴者攻击力 +2（2:00、可叠、按「每扇门每人」去重）；敌对目标靠近存活门每 20 tick 受 2 点技能伤害。一对门存活 5 分钟、可**跨维度**、到期直接消失、不可破坏不可攻击（非方块实体：`noPhysics` + `isInvulnerableTo` 恒真 + `hurt` 恒 false）。
- 变更（实现口径）：小猎手的**第二次按键不经过 `performSkillForCurio`** —— 由网络入口前置钩子（neo21 `SignActivatePayload.handle` / forge `ModNetwork`）先问 `InkShadowSignManager.tryPlaceEndFromKey`，命中即 return。理由：一次主动技能只结算一次，否则会二次触发风扇筹码发牌 / 电流核心 / 技能音效 / `SignActiveTriggeredEvent`。主动冷却按 2026-11-10 用户裁决改为**遵守全局立牌规则**（`GameplayConstants.SIGN_ACTIVE_COOLDOWN_SECONDS`，默认 180 秒，含充能封顶 180→160 秒与「额外电池筹码 ×0.5」减免），不再写死 2400；穿越音效与配方在后来的用户裁决中又改了两轮（见本版下方「音效 / 品质 / 配方」条）。本批**只改 `neoforge-1.21.1`**（用户要求先验收该线），forge 线暂留 2400，验收通过后同步。
- 新增（资产）：`models/inkshadoweffect.bbmodel` 经 `tools/bbmodel_to_geo.py` 转 `geo/inkshadoweffect.geo.json`（9 骨 59 cube），手写 `animations/inkshadoweffect.animation.json`（idle 2.0 s，四骨 Y 轴自转）；启用门中间单独一层黑色漩涡（`textures/entity/inkshadow_vortex.png`，独立旋转 quad，门模型本身不含）；物品图标、门贴图、漩涡贴图均为首版占位。
- 修复（小猎手闪烁，用户 m03439 / m03505 / m03548 / m03624 连续反馈）：门模型与黄色眼睛闪烁与光影无关（开关光影都闪）。三处根因一起修：①**降分辨率**——首版把 bbmodel 的 64×64 贴图缩到 32×32 去迁就 geo 的 `texture_width: 32`，本批改回 64×64 并把 geo 的 uv 空间整体 ×2；②**mipmap + cutout**——补 `inkshadoweffect.png.mcmeta`（`blur:false`），关掉 mipmap，避免 alpha 阈值在缩小采样时逐帧裁进裁出；③**z-fighting**——模型全是零厚度薄片：渲染层由 `entityTranslucent` 改 `entityCutoutNoCull`（进不透明通道、写深度），`GROUND_LIFT` 0.10→0.12 让两层地面贴片离开草地，`InkShadow` 骨的两片侧翼从 z=-6.6153 后移到 -6.75，让带黄色眼睛的中间平板永远在前。同时删掉门面渲染里的 `endBatch() + disableDepthTest` 状态 hack（Iris 延迟管线里会打乱通道顺序）。
- 修复（小猎手 tooltip 缺文本，用户 m03775 反馈）：`neoforge-1.21.1` 的主动/被动正文原本写成**编号键** `tooltip.astral_dice.sign.inkshadow_active.{1..5}` / `_passive.{1,2}`，但 `ModTooltipHandler.addSignLines` 只读**基键**再按 `\n` 拆行、不会遍历编号键 ⇒ 语言文件里的文本一句都没被读到，tooltip 里原样显示 `§7tooltip.astral_dice.sign.inkshadow_active` 这样的键名。三语（zh_cn / en_us / ja_jp）全部把编号键合并回单键多行（子项仍以两个空格开头，由 `addSignLines` 加 `- ` 前缀）。实机复核：tooltip 现输出完整 8 行主动正文（含「站入门内 1.5 秒后传送 / 每门 5 秒 / 放置者需先离开 4 格」）与 2 行被动正文。forge-1.20.1 本来就是单键写法，无此问题。
- 修复（P0 datagen 欠账）：`sykes_sign` 配方在 P0 两线**都不是 provider 产物**（neoforge 那份是手写进 `src/generated` 的、forge 连 json 都没有，只有 P1 三线有 provider 条目）⇒ 两线 `ModRecipeProvider` 补 `MYM/YCY/GDG`；`forge-1.20.1` 的 `al_sign` 同样只有手写 json、provider 未登记（重跑 datagen 会被当 stale 删掉）⇒ 补 `basicItem` + `BXB/KCK/XDX` 配方。本批 P0 两线 datagen 实跑后：`inkshadow` 与 `sykes` 的 advancement 首次生成，另 25 个既有 JSON 出现键序/去尾换行的纯格式漂移（以 datagen 为真值接受）。两个 P0 datagen 专属坑记入 `docs/agent/AGENTS-dsh-linux.md` §5.1：**跑前必须 park `run/<线>/mods` 里的 `astral_dice-*.jar`**（否则 launch classpath 带上旧 jar，datagen 跑旧代码、新 provider 全不生效）；**`runData` 收尾 JVM 不退出**（`HashCache` 行即产物落盘，随后卡在 Collective 更新检查）。
- 文档：新增 `docs/features/inkshadow-sign-spec.md`（小猎手规格与实现记录：常量表、主动/被动/门实体/渲染四组语义、落点与 datagen 登记、11 个文本键、边界与取舍、跨线覆盖、复跑清单）；`docs/features/sign-roadmap.md` 的小猎手行改为「P0 双线首版已落地、待验收」并订正 id（`inkshadow_sign`，原建议 `ink_shadow` 作废）；`tools/sign_display_names.json` 追加小猎手条目（命名门禁 **111,290** 项 PASS）；`docs/agent/AGENTS-dsh-linux.md` 按用户裁决订正出网口径（Linux 只有 TUN 直连、不适用 Win 的代理服务器方式，`~/.gradle/gradle.properties` 的 proxy 五行已删除）。
- 变更（提示口径，用户 m03850 裁决「只用单个 actionbar，优先公用通道，有覆写用覆写」）：小猎手主动技能已压成**单条**提示 —— 起始门那条改由公用事件 `SignActiveTriggeredEvent` 承载：`InkShadowSignEvents.onSignActiveTriggered` 先 `setHandled()` 压掉基类通用文案「<立牌>主动技能已启动!」，再代发 `msg.astral_dice.inkshadow_place_start`；`InkShadowSignManager.placeStartPortal` 自身不再发提示（早期两条叠在一起）。终点门走网络前置钩子、不经该事件，仍由 `placeEndPortal` 单选 `msg.astral_dice.inkshadow_place_end`。另按用户「动画太快，速度减半」把门体 idle 由 2.0 s 拉长到 4.0 s（`animation_length` 与四骨关键帧同步×2，运行时 `getAnimation('animation.inkshadoweffect.idle').length()` = 80 tick）。1.21.1 实机复核：起始门一条「暗影之门：起始之门已放置，30 秒内选择终点之门的位置」、终点门一条「暗影之门：终点之门已放置，配对存在 3:00」，无重叠（截图 `temp/shots/actionbar/{start-single,end-single}.png`）。
- 变更（站定判定与踩门反馈，用户 m03996）：「踩在门正上方」才算站上 —— 新增 `STAND_RADIUS = 0.55D`，按与门盘中心的**水平距离**判定（旧实现用实体包围箱 `inflate(0.6)`，等效半径约 1.2 格，贴边走过也会被传送），并要求脚底与门同层（`dy ∈ [-0.5, 1.0]`）；同时**踩上去就每 2 tick 播一次 `PORTAL` 粒子**（冷却中 / 门主人保险未解除也播），不再只在传送瞬间出效果。1.21.1 实机：距中心 1.3 格站 3 s 原地不动（旧判定会命中）；踩中心 ⇒ 传送到配对门；门面粒子可见（`temp/shots/actionbar/` 同批截图）。
- 变更（被动改按存活门对生效，用户 m04094「由持续 2:00 改成有属于自己的传送门存在时，效果就能生效」）：小猎手被动层数**不再按时间过期** —— 只要佩戴者名下还有存活门对（一对 3:00 存活的 ACTIVE 门）就一直生效；门对全部到期后下一拍即清零并撤攻击修饰符。实现上删掉 `STACK_DURATION_TICKS = 2400` 与层数到期刻的读写，新增玩家附件 `INKSHADOW_PAIR_EXPIRIES`（逗号分隔的存活门对到期刻）：`placeEndPortal` 成功时追加一条，`livePairDeadline` 每次读取顺手剪掉已过期项（不依赖门实体回写，登出/重启/跨维度都自洽），`refreshStacks` 以 `deadline > 0 && stacks > 0` 为生效条件；HUD `inkshadow_stack` 的持续时间改为最晚存活门对的剩余时间。1.21.1 实机：放置后 `stacks=2 / atk=5 / HUD dur=3600`；放置后 153 s（越过旧 2:00 计时）仍为 `stacks=2 / atk=5 / dur=540`；门对到期后 `stacks=0 / atk=1 / expiries 空 / HUD none`。本批**只改 `neoforge-1.21.1`**，forge-1.20.1 仍是 2:00 计时。
- 变更（文本，用户亲自改写）：1.21.1 中文 `tooltip.astral_dice.sign.inkshadow_active` / `_passive` 由用户手动改写并按其版本落盘（主动文案精简为四段、被动改为「场上存在自身放置的传送门时…每名玩家仅能触发一次加成（包括自身），可叠加」）；英日按同义重译，`effect.astral_dice.inkshadow_stack.description` 从「持续 2:00」改为「存在自身放置的传送门期间生效」。实机热重载后客户端 tooltip 输出 14 行，无编号键残留、无「2:00」字样。
- 变更（音效 / 品质 / 配方，用户 m04202）：小猎手传送门改用**下界传送门音效三件套**并移除旧的末影珍珠音效 —— ①门本身每 90 tick（4.5 s）播 `SoundEvents.PORTAL_AMBIENT`（`SoundSource.BLOCKS`，0.5 音量，起始门与成对门都响）；②玩家本次站定的第一拍播 `PORTAL_TRIGGER`（即原版「走进下界传送门」那一声，0.6）；③传送完成后在落点播 `PORTAL_TRAVEL`（0.8），**跨维度**时起点再补一次同一音效（目标维度的声音传不回来）。粒子不变（起落点各 40 粒 `PORTAL`，踩门期间每 2 tick 6 粒）。**品质由史诗降为稀有**（`AstralRarities.epic()` → `rare()`，实机读到 `ASTRAL_DICE_RARE`），配方随之简化：`BXB/KCK/XDX` 中 `X` 由星币尘改为**星币**、`D` 由钻石骰子改为**普通骰子**（B 墨囊 / K 金块 / C 空白筹码不变）。改的是 datagen provider，跑 `:neoforge-1.21.1:runData` 后 `src/generated/resources/data/astral_dice/recipe/inkshadow_sign.json` 与运行期配方表同时更新。1.21.1 实机复核：物品 `rarity=ASTRAL_DICE_RARE`、`getRecipeManager().byKey(astral_dice:inkshadow_sign).isPresent()=true`、直接造一对 ACTIVE 门后玩家站定 1.5 s 正常传送，日志无 `Unable to play unknown soundEvent` 与新增异常。本批仍**只改 `neoforge-1.21.1`**，forge-1.20.1 待验收后同步。
- 修复：**少主立牌 `al_sign` 在创造栏与 JEI 中缺失**（用户 m04349）—— 根因是 P0 两线的 `init/ModCreativeTabs.java` 在 `dice_tab` 的 `displayItems` 里都漏了 `output.accept(ModItems.AL_SIGN.get())`（P1 三线都有；物品注册、lang、generated model 与贴图均在位）。两线各补一行后实机复核：1.21.1 创造栏 `getDisplayItems()` 含 `astral_dice:al_sign`，JEI 19.70 的 1,923 项物品列表含 al_sign 与 inkshadow_sign；1.20.1 创造栏 161 项裸名含 `al_sign`。
- 新增：小猎手立牌**同步到 `forge-1.20.1`**（用户 m04349），该线自此与 1.21.1 终态同形 —— 稀有品质（`ASTRAL_DICE_RARE`）、简化配方（`star_coin` / `dice`）、门对 3:00、门体严格贴地（去掉 +0.25 悬浮）、站定 1.5 s 后传送、同一扇门 5 s 静默冷却、放置者需先离开 4 格、跨维度双向、下界传送门三件套音效、被动按存活门对叠层 + `inkshadow_stack` HUD、门面平铺且仅在成对 ACTIVE 时渲染。资源与 1.21.1 逐字节一致（geo / animation / 实体贴图 / 物品图标同 md5）。datagen 跑 `:forge-1.20.1:runData` 后只有 `recipes/inkshadow_sign.json` 一份变化（X=`astral_dice:star_coin`、D=`astral_dice:dice`，1.20.1 用复数路径）。forge 实机（log `scripts/test/linux/logs/1.20.1-20261110-235422.log`，11,972 行）：物品稀有度与名称、运行期配方、两门 ACTIVE 贴地、站定 3.5 s 从 (315.5,-60,302.5) 传到 (321.5,-60,306.5)、主世界 (340.5,-60,320.5) ⇒ 下界 (0.5,128,3.5)、装备立牌穿新门对后 `INKSHADOW_STACK amp=0 dur=3474` 且 `ATTACK_DAMAGE=3.0`（同一对门再穿不加层）；无 unknown soundEvent、无新增 crash。1.20.1 的 Rhino 取不到 `TooltipFlag$Default` 且没有 `Java.type`，tooltip 运行时文本改静态核对（`ModTooltipHandler` 块 + 三语键在位）。
- 变更（配方换料，用户 m04704）：小猎手立牌 `BXB/KCK/XDX` 的 `B` 由**墨囊**换成**末影珍珠**、`K` 由**金块**换成**金色染料**（原版无该物品，取色相最接近的 `minecraft:yellow_dye`；如需金粒/金锭等实际物品改 `.define('K', …)` 一行即可）。`X=星币`、`C=空白筹码`、`D=骰子` 不变。两线 `ModRecipeProvider` 与 datagen 产物同步更新（`neoforge-1.21.1` 单数 `recipe/`、`forge-1.20.1` 复数 `recipes/`），park 两线 jar 后 `:neoforge-1.21.1:runData :forge-1.20.1:runData` 各只写 1 个文件、无删除无漂移。
- 注意：小猎手**已在 P0 双线实机取证**（1.21.1 多轮：第二轮验收、闪烁修复、提示口径与动画时长、音效/品质/配方；forge-1.20.1 于 2026-11-11 00:0x 完成终态同步与实机）；P1 三线未移植（红线：不自动跟进）。

- 新增：**小猎手立牌**（`inkshadow`）移植到 P1 三线 —— `fabric-1.20.1` / `fabric-1.21.1` / `neoforge-26.1.2`，至此**五线齐**。每线 8 个 Java（立牌物品 / 管理器 / 传送门实体 / 模型 / 渲染器 / 效果 / 事件 / 状态效果）+ 集成点（`ModItems` 稀有品质、创造栏、实体注册、`ModEffects`、`ModAttachments`、渲染注册、tooltip、网络入口前置钩子、datagen×2）+ 主资源（ink128 低分辨率 geo/png、idle 动画、门面贴图、物品图标、状态图标、手册中英、`signs`/`stand` 标签、三语各 14 键）+ 生成产物（model / recipe / advancement；配方 `BXB/KCK/XDX` = 末影珍珠 / 星币 / 黄色染料 / 空白筹码 / 骰子）。三线 `:compileJava` 均 BUILD SUCCESSFUL；P1 三线 datagen 跑通（只新增 10 个 inkshadow 产物、无删除无漂移）；三线串行实机 **PASS**（物品 / 创造栏 / 门对 / 站定 1.5 s / 每门 5 s 静默冷却 / 双向传送均成立，`LINUX_STOP: OK`）。平台差异：两条 fabric 线的 `platform.event` 垫片每 tick 触发两次 ⇒ `TickEvent.PlayerTickEvent` 必须判 `Phase.END`（否则站定 30 tick 缩成 15 tick）；`curioTick`→`onCurioTick`、`onUnequip`→`clearSignData`；fabric-1.21.1 走 Trinkets 饰品槽；26.1.2 按新版 API 全改写（`Identifier.parse` / `Optional<Holder>` / `getSelectedSlot` + `createInventoryUpdatePacket` / `sendOverlayMessage` / `ResourceKey.identifier()` / `ValueInput`·`ValueOutput` / `hurtServer` / 8 参 `teleportTo` / GeckoLib 5 `adjustRenderPose`·`postRenderPass`）。
- 修复（跨维度 / 跨区块放置门对，2026-11-11 用户裁决「先修复区块卸载问题，用方案1，需要实机验证」）：原症状是起点门在 A 维度、玩家带窗口去 B 维度放终点门时回红字「起始之门已消失」（fabric-1.20.1 实机复现）。真因有两层 —— ①`InkShadowSignManager.resolvePendingPortal` 用 pending 维度的 level 直接 `getEntity`，区块已卸载就查不到；②更致命的是门实体在**没有玩家 ticket 的区块里根本没被 tick 过**，因此不会写进区块存档，区块拉回来也找不回（实测：拉回后 `hasChunk=true` 而 `getEntity=null`，而 `/summon` 生成的同类实体能正常落档）。修法 = 方案1（附件 `INKSHADOW_PENDING_POS` 记起点坐标，解析不到时按坐标 `level.getChunk(...)` 再试一次）**加**门实体自钉区块（放置即 `setChunkForced`，实体每 tick `forceOwnChunk()` 兜底、崩溃重开会重新钉住，`remove(RemovalReason)` 时释放）。五线同构，代价是一对门存活期内两块区块常载（最长 3:00）。
- 实机（`forge-1.20.1`，2026-11-11 13:0x，log `scripts/test/linux/logs/1.20.1-20261111-130421.log`）：跨区块放置（起始门在 (150002,-60,150002)、玩家 tp 到 5000 格外后再放终点门）⇒ `start=true end=true`、两门 `isActive()=true`，站定 4 s 由 (150002,-60,150002) 侧传到 (171002.5,-60,171002.5)；跨维度放置（主世界 ↔ 下界屋顶）⇒ `start=true end=true`，玩家不在下界时门实体仍在且 `forcedChunks=1`；双向穿越 主世界→下界 (300.5,128,300.5) → 落点 5 s 冷却后回主世界 (210002.5,-59.95,210002.5)。`neoforge-1.21.1` 那一轮因 NeoForge early display 无法交接窗口未能实机，其余四线只做到编译通过（后续补证见下条）。
- 实机（补证，2026-11-11 13:29–13:56，四轮串行、每轮 `stop.sh` 后端口清零）：`neoforge-1.21.1`（log `scripts/test/linux/logs/1.21.1-20261111-132958.log`）跨维度放置与穿越双双成立 —— 主世界 (5002,-60,5002) 放起始门、下界 (302,128,302) 放终点门 ⇒ `end=true pending=false`、两门 ACTIVE，玩家站定 4 s 由下界落到主世界 (5002.5,-60.0,5002.5)；`neoforge-26.1.2`（log `scripts/test/linux/logs/26.1.2-20261111-135118.log`）主世界→下界放置 ⇒ `start=true end=true`，逐维实体扫描 overworld 3 门全 ACTIVE / the_nether 1 门 ACTIVE。**P1 三线视觉取证补齐**（此前因显示器休眠截图全黑）：fabric-1.20.1 / fabric-1.21.1 / 26.1.2 三条线的 ink128 门环 + 黄色眼睛 + 平铺紫色星盘门面均正常、严格贴地（window 8156118636023553 / 1415715373759046 / 6287081372416062）；探针口径差异记入 spec §7.1i（26.1.2 用 `p.level` 属性、`getForcedChunks()` 已改名、`getEntities()` 直接可迭代）。仍未实机：fabric 两线的跨维度放置行为（视觉已取证、逻辑同源）。
- 文档 / 规则：`docs/features/inkshadow-sign-spec.md` 的 §2.3（区块常载）、§5（跨维度/跨区块放置已修复）、§7.1h（本轮实机读数）、§8（门「消失」的两个常见原因与排查三连）已回填；`docs/agent/AGENTS-dsh-linux.md` 新增「实机期间必须阻止 KDE 锁屏与睡眠」（用户 m05435 裁决：`systemd-inhibit` + `ScreenSaver.Inhibit` 开、`kill` + `UnInhibit` 关，漏关属环境残留）。
- 修复（tooltip 染色审计，提交 2754d905）：仓库级 `scripts/audit/tooltip_color_audit.py` 原报 302 处违规，覆盖五线 × 三语（41 组 key、15 个 lang 文件；R3 120 / R1 106 / R2 72 / R1b 4）。全部按行级改写清零，保留各文件原有字节布局（不使用 `json.dump`），审计现已 PASS。
- 修复（立牌命名门禁，提交 545978e6 + b0bc56ed）：五线现在全部跟随 `tools/sign_display_names.json` 的 wiki 角色名（36 条，2026-11-11 更新）。门禁已覆盖 `neoforge-26.1.2`，并新增对未知 `<name> Sign` / `<name>のスタンド` 形式的结构性检查，不再只依赖旧职称黑名单；26.1.2 的 46 处旧职称与五线其余散文指代已改写。`python tools/verify_sign_display_names.py` => GATE: PASS，164,786 项检查。本项取代上方 `souri` / `al` 移植条目里「P1 三线无 activateForEntity」的旧口径。
- 新增（P1 立牌主动入口，提交 6498dfa6）：`fabric-1.20.1`、`fabric-1.21.1`、`neoforge-26.1.2` 补齐 `SignEntitySkills` / `BaseSignItem.activateForEntity(LivingEntity)` 基建与 35 个立牌覆写，与 P0 契约对齐。Jasmine 与 Misaki 为真实实体级实现；其余返回机器可读的 `AP_SIGN_ACTIVE_ENTITY_DENIED: sign=...:reason=...` 拒绝原因。
- 修复（P0 InkShadow，提交 d8eb37d6）：P0 两线补齐 `inkshadow` 的 `activateForEntity` 覆写，以 `needs_player_session` 拒绝（暗影之门依赖 `ServerPlayer` 会话）；P0 覆写覆盖现为 36/36。
- 修复（P1 实体级击杀/受击 + Misaki，工作树）：三条 P1 线的 `BaseSignItem` 新增 `onKillEntity` / `onHurtEntity` 与 `invokeKillHooks(LivingEntity, LivingEntity)` / `invokeHurtHooks(LivingEntity, DamageSource, float)`；受击路径沿用 P0 的敌对闸门（玩家走 `isHostileAttack`，非玩家要求攻击者是存活且非自身的 `LivingEntity`）。三条 P1 线的 `MisakiSignItem` 改为通过 `PlayerLikeTargets.giveItem(owner, ...)` 交付名刀卡，不再掉落实体物品，与 P0 同口径。五线 `:build` 通过。
- 构建（2026-11-11）：五线 `.11` jar 已按当前树重建；`pushToRootBuild` 更新 `build/libs`，`pushToDevRun` 更新 `run/<line>/mods`。`pushToGame` 因 `multi-dev-next` 不在 `[multi-main]` 白名单继续 skipped；未写整合包。

## 26.4-SNAPSHOT.10

### 本线

- 变更：前置库引脚升到 `26.4-SNAPSHOT.2`（Forge / NeoForge 1.21.1 / 26.1.2）、`26.4-SNAPSHOT.9`（fabric-1.21.1）与 `26.4-SNAPSHOT.11`（fabric-1.20.1），两条 fabric 线的区间下界同步。该版库撤销了旧 modId `starengine_lib` 的钱包兼容，钱包只认 `starengine` 键。
- 新增：**金鲤立牌**（`souri`，传奇）落到 `neoforge-1.21.1` 与 `forge-1.20.1`。主动「把酒言欢」在指定地块放置【葫芦饮】（已获得【金鲤化龙】时改放【仙酿】），并给自身 1 层【金鳞】与 1 层【反击】。被动「不醉不归」：每次反击获得 1 层【金鳞】；任意角色拾取【葫芦饮】或【仙酿】后，佩戴者获得 1 层【反击】。【金鳞】（每层防御 +1，最多 4 层）满 4 层时转化为【金鲤化龙】，把场上所有未拾取的【葫芦饮】转成【仙酿】，并使每层【金鳞】提供攻击 +1。【葫芦饮】：攻击 +3（1:00）；【仙酿】：攻击 +4、迅捷（2:00），拾取时立即回复 6 点生命；两者一次只能持有一个。佩戴蛟龙立牌者拾取【葫芦饮】/【仙酿】分别获得 1/2 层觉醒。饮品是无碰撞的漂浮 GeckoLib 实体（新模型 `winegourd` / `winegourdbetter`），全亮自发光、像掉落物一样旋转与上下浮动，拾取有白色粒子。化龙后隐藏【金鳞】图标、只显示【金鲤化龙】；层数与化龙状态在死亡后保留。

## 26.4-SNAPSHOT.9

### 本线

- 变更：Magic Coins 与 SG-Economy 在五条线（`neoforge-1.21.1`、`forge-1.20.1`、`neoforge-26.1.2`、`fabric-1.20.1`、`fabric-1.21.1`）上一律**永久不兼容**。黑名单不再携带「仅在星币钱包启用时才拒绝」的标志：把 `enable_star_coin_wallet` 关掉不再恢复兼容。启动提示删去「关掉钱包即可共存」这条出路，只保留唯一处置——移除所列模组。

## 26.4-SNAPSHOT.8

### 本线

- 新增：两线（`neoforge-1.21.1` / `forge-1.20.1`）**全部 34 个立牌类**都覆写了 `activateForEntity(LivingEntity)`。茉莉的横扫与美咲的气爆给出真实现（效果、时长、扣层补卡与玩家路径一致）；其余立牌显式拒绝并给出机器可读原因（`AP_SIGN_ACTIVE_ENTITY_DENIED: sign=…:reason=…`）。完整支持矩阵见 `docs/features/player-like-entities-api.md`。
- 新增：钱包/商店的失败语义可区分 —— `PlayerLikeWallet#isAvailable(LivingEntity)` 与新的 `WALLET_UNAVAILABLE` 结果把「主人离线/账户冻结」同「无钱包」（`NO_WALLET`）、「余额不足」区分开；`PlayerLikeAbilities#deliverLikePlayer` 成为统一交付入口（背包 → 掉地兜底）。
- 修复：给牌钩子接受中立发牌方 —— `CardGivenHooks#fire(LivingEntity, LivingEntity)`（允许 null 发牌方，打 `AP_CARD_GIVEN` 锚点），非玩家发牌也能进被动链；旧 `ServerPlayer` 重载保留。neoforge 线补齐了 forge 线已有的该钩子类。
- 新增：类玩家实体在首次 `curioTick` 且商店状态无候选时自动播种一次（`AP_CHIP_SHOP_AUTOSEED`），下游不必再自己调 `prepareOffers`。播种只发生一次；已购完/冷却中/已拥有全部不重掷。
- 构建：版本号 `26.4-SNAPSHOT.8`；每个 jar 内嵌 `META-INF/astral_dice/build-info.json`（version / commit / builtAt / classCount）并附 `.sha256`；README 增加「版本 → 提交 → 构建时间 → jar 哈希」表，并给出清理陈旧 `26.4-SNAPSHOT.7` m2 坐标的命令。

## 26.4-SNAPSHOT.7

### 本线

- 修复：名刀·嘎呜切费用计算在未佩戴美咲护法立牌时传入空玩家，导致饰品栏查询空指针崩溃；同时把蓄力返还的费用口径统一到 `effectiveCost`，佩戴立牌时按 3 点结算。
- 新增：forge 1.20.1 线实装少主立牌（`al_sign`，史诗）——主动「强者怜悯」向选定玩家赠出 1~3 张卡牌，每张换 2 星币；被动「双赢」在给牌时让双方各得 1 层星光，对目标使用主动技能后双方购买筹码 -5 星币（最低 5）并各得 1 次刷新；每 4 层星光 +1 攻击力、+1 防御力。本线选卡器同时支持 1~3 张。
- 新增：骰战参与者（经 `DiceCombatParticipants` 注册的生物，如车万女仆）在骰战内按玩家口径吃筹码与战斗牌 —— 攻击侧跑骰战攻击修饰器并计入攻击牌点数、每击消耗一次攻击牌耐久，防御侧掷防御牌；玩家专属的账户/背包类加成（星币锤、七咒、狐光快照、治愈点等）对注册生物按不适用跳过，未注册生物路径逐值不变。neoforge 1.21.1 与 forge 1.20.1 两线同批。
- 新增：骰战参与者管线（G6）同步到 P1 三线 —— `neoforge-26.1.2`、`fabric-1.20.1`、`fabric-1.21.1`。注册生物在攻击侧沿用同一套骰战攻击修饰器与攻击牌点数、防御侧掷防御牌；玩家专属加成按不适用跳过，未注册路径逐值不变。
- 修复：注册参与者（女仆等）在 Curios 5.x 下拿不到筹码槽 —— 改为参战首击就地补齐筹码槽，使筹码通道在真实玩法可达；未注册生物路径不变。
- 修复：类玩家生物（经 `PlayerLikeTargets` 注册）在商店与立牌主动上的三处上游缺口 —— ① 商店候选从不播种，导致任何注册生物恒 `NO_OFFER`（新增 `ChipShopOpener#openFor` 与 `ChipShopService#prepareOffers`，候选掷取宿主放宽到 `LivingEntity`）；② 立牌主动对非玩家恒失败（`AlanaSignItem` 现实现 `activateForEntity`，只施「铁处女」免疫，其余立牌仍只对玩家）；③ 卸骰不缩回筹码栏、购买交付失败仍扣款并推进购买计数（现按剩余槽位防御式收缩；失败退款走 `PlayerLikeWallet#deposit` 且不推进购买）。neoforge 1.21.1 与 forge 1.20.1 两线同批。

- **Fabric 前置收敛**：`fabric-1.21.1` 与 `fabric-1.20.1` 均移除 Puzzles Lib 与 Forge Config API Port 依赖；13（1.21.1）/12（1.20.1）条事件桥改由 StarEngine 的 `api/event` 回调提供，只由 `StarengineBridges` 注册；库引脚分别为 `26.4-SNAPSHOT.8` / `26.4-SNAPSHOT.10`。13/12 条链均已在实机验证（1.21.1 全 13、1.20.1 全 12；继承的 `removeAllEffects` 行为按裁决保持原样）。`MODLIST` 不再要求已移除的两个模组。

## 26.4-SNAPSHOT.6

> 开发线吸收主线 `1.5.0` + `1.5.0-hotfix`（共 40 个提交），并把自己的版本号加一，以便与合并前的开发版区分。本线引脚不变：各线均为 `26.4-SNAPSHOT.6+<line>`，StarEngine 仍钉 `26.4-SNAPSHOT.1`。

### 吸收自主线

- **反同步（40 个提交）**：到 tag `1.5.0`（`6fe38138`）为止的 36 个提交，加上到 `9adfd9f3`（`1.5.0-hotfix`）的 4 个后续提交，以 `--no-ff` 合并。四棵树校验 `extra = 0` / `suspicious = 0`；合并后不再携带的 91 个文件全部是主线在各线 `src/generated` 下的合法删除。首轮合并漏掉的两个发布说明文件（`release/1.5.0-hotfix/`）已按字节原样补回。
- **Fabric 1.20.1 筹码配方门控**：67 条筹码配方与其 67 条进度改由 `fabric:load_conditions` 经 `ChipRecipesEnabledCondition` 门控，注册点放在 `onInitialize`（早于任何数据包装载），因此 `enable_chip_recipes` 开关重启后真实生效。
- **P1 两线的实体集合**：本线的动画实体 `astral_dice:sykestentacle` 与主线的 `astral_dice:barricade` / `astral_dice:repulsion` 并存。实体类型、属性注册、渲染器与模组入口在 NeoForge 26.1.2 与 Fabric 1.20.1 上人工收口；26.1.2 上重复出现的 `registerEntityRenderers` 方法（真实合并缺陷）已合并为一处。
- **文档与规则**：主线规则更新随合进入（`docs/agent/AGENTS-dsh.md` 新增发布时序红线），并带入 `release/1.5.0-hotfix/` 玩家更新日志与 1.5.0 发布文档集。

### 本线

- 各线 `mod_version` 由 `26.4-SNAPSHOT.5` 升至 `26.4-SNAPSHOT.6`，使合并后的开发版与既有开发版可区分。
- 合并过程守住版本纪律：逐线都不接受主线的 `1.5.0` / `1.5.0-hotfix` 号；StarEngine 仍钉 `26.4-SNAPSHOT.1`，声明区间 `[26.4-SNAPSHOT.1,27.0.0)`（Fabric：`>=26.4-SNAPSHOT.1 <27.0.0`）。
- StarEngine 在各线均为**外部前置**：四个 `build.gradle` 内已无 `jarJar(...)` 与内嵌指令，产物 jar 内也不含 `starengine` 条目与 `META-INF/jarjar` 目录。
- 合并后守门：`tools/check_lang_sync.py` 各线 `[OK]`，`tools/check_changelog_parity.py` 报 `CHANGELOG_PARITY: OK`，各线均 `BUILD SUCCESSFUL`，产物为 `astral_dice-26.4-SNAPSHOT.6+<line>.jar`。
- **Fabric 1.21.1 补齐 P0 对等（10 处）**：对 `neoforge-1.21.1` 的审计在 P1 Fabric 线查出 7 处真实缺口，本批全部修复。① 星盘箱表覆盖只有 43 张、P0 是 56 张，差的 13 张全是 `chests/trial_chambers/*`；黄金星盘也失去了不祥宝库掉落 —— 现按 P0 口径注入，把 `astral_dice:chests/golden_star_plate` 子表挂进 `chests/trial_chambers/reward_ominous`（子表自带 1:19 权重，Java 侧不再二次抽样）。② 法伤加成原先以**第二次嵌套真伤**结算，一次命中产生两条伤害实例、两次死亡派发与两套音效分档；现改为与 P0 相同的「并进同一事件 + 护甲预补偿」。③ 邦妮立牌可刷星币：缺「已带隐匿调查」闸门、按施加前层数返币、绕过钱包漏斗，且缺立牌冷却记录与击杀去重。④ 本线从不派发 `MobEffectEvent.Applicable`，HARMFUL 免疫与路障／拒止投药拦截一直静默失效；现从 Puzzles `MobEffectEvents.AFFECTS`（`canBeAffected` HEAD）接线，不新增 mixin。⑤ 露露立牌受击冷却为 20 tick，应为 300。⑥ 魔法箭袋记录的是「本周期的第一张」，应记「本次实际使用的那张」。⑦ 拒止力场的注释自称「本线无立牌系统」，从不随卸牌销毁。⑧ 法伤折叠原先直接在 `LivingDamageEvent` 折叠，而受击侧倍率在更早的 `LivingHurtEvent`（HIGH）就已乘进金额，加成因此漏乘倍率；现按 P0 的真实次序对齐：P0 的倍率挂在 `LivingDamageEvent.Pre`（护甲/魔抗之后、吸收之前），故目标值取「（护甲后本金 + 加成）× 倍率」再反解护甲前的输入值，嵌套 hurt 改写单槽时按（受害者, 伤害源）回落取倍率。⑨ 鼠鼠护盾的钳制发生在折叠之前，折叠抬高金额后会漏红心；现在折叠后再按剩余护盾重钳一次（另一处重钳在骰战结算出口）。⑩ 第三方法术伤害的 directEntity 是玩家时会误入骰战结算，覆盖式写值把折叠加成整段吞掉；骰战入口与 `isDiceBattleSettledDamage` 恢复 P0 同形的法伤排除。守门：`:fabric-1.21.1:compileJava --rerun-tasks` 报 `BUILD SUCCESSFUL`；实机冒烟已跑通：BOOT-READY 与 7 条回归用例全 PASS，并另跑定向断言（效果免疫、56 张箱表、不祥宝库子表产出、拒止力场随卸牌销毁）。
- 额外电池（`astral_dice:extra_battery_chip`）在两条 Fabric 线上没有 tooltip 描述行：`ExtraBatteryChipItem` 与 `BaseChipItem` 都不覆写 `appendHoverText`，描述行只由 `event/ModTooltipHandler` 注入，而该分支只在 neo/forge 三线存在（lang 键 `tooltip.astral_dice.chip.extra_battery` 一直都在）。本批按 P0 同构把 `fabric-1.21.1` 与 `fabric-1.20.1` 两条线一起补齐，实机各自取到「装备时，主动技能冷却时间 §e-50%§r」一行。
- 鼠鼠护盾在 `fabric-1.21.1` 上整条失效：1.21.1 的 `setAbsorptionAmount` 被 `generic.max_absorption`（基础值 0）钳制，而本线 `RenShieldEffect` 照抄了 1.20.1 的实现、没有带 `+10.0` 的 `MAX_ABSORPTION` 修饰器（P0 侧有），护盾吸收值恒被钳成 0、施加后下一 tick 即因「吸收 ≤ 基线」被清理。现按 P0 同形补上修饰器（原版 1.21.1 签名 `(Holder<Attribute>, ResourceLocation, double, Operation)`），实机读数：施加后 `max_absorption=10`、吸收 10；带标记的法伤 `5+3` 扣 6.4（8×抗性 0.8），`18+3` 则被重钳在剩余护盾 10 上（折后 8.0，红心零损失）。

- **Fabric 1.21.1 遗留对等项**：对 P1 Fabric 线的复核又收掉 6 处残留漂移。① 目标选择器缺 P0 那条 `undercover` 标签（对已带 `UNDERCOVER_INVESTIGATION` 的目标），现按 P0 同构补上（命中即早退，不发 ActionBar）；② `fabric.mod.json` 建议 `jei >=19.70.0`，而本线实际按 `19.56.0.441` 编译与测试，声明已降到 `>=19.56.0`（与 1.20.1 线同形）；③ 三处入口 javadoc 仍写「Fabric 1.20.1」（与鼠鼠护盾那个缺陷同源的照抄），已逐一订正；④ 三语各自的 3 个 `curios.modifiers.*` 在本线是死键（本线走 Trinkets，前置库 jar 也不读），已删除，三语键集仍一致；⑤ 队伍判定此前分裂成两套——本地 `astral_dice.combat.PartyRelations`（30 处调用，572 行）与前置库同名类（4 处），而 neo/forge 各线全用库版；现全部统一到库版并删除本地副本，起步诊断行随之变为与 P0 相同的 `AP_PARTY:`；⑥ 清理神秘遗物+ 的半截死链路：捕获处理器写入的 `curse_original_amount` 没有任何读取方，而消费者读的 `dice_curse_ratio` 在整条线没有写入点；死附件与处理器已删除，卡片 javadoc 也不再宣称本线不移植的功能（该模组没有 Fabric 构建）。守门：`:fabric-1.21.1:compileJava --rerun-tasks` 报 `BUILD SUCCESSFUL`，`tools/check_lang_sync.py --line fabric-1.21.1` 报 `[OK]`（三语各 1156 键）。

- **新增史诗立牌 `al`（少主立牌）**：主动「强者怜悯」选一名类玩家目标后打开卡牌选择器，可放 **1–3 张**（选择器改造为可变下限，放 1 张即可发送），卡牌直接进入目标物品栏、从佩戴者扣除，放不下的按失败掉在目标处，每送出 1 张得 2 星币；被动「双赢」刻意分成两个触发面：(A) **给牌**——一切走唯一发牌漏斗（`VitaminPillChipItem#giveCard`）的给牌（主动发卡、「你有我有」、附属注册生物收牌都算）双方各 +1 星光，同 tick 同受益人 20 tick 内去重；(B) **对目标使用主动技能**——双方筹码 -5 星币（下限 5，6000 tick）并各得一次商店刷新。每 4 层星光另加 +1 攻击 / +1 防御。附属模组可通过 `target/PlayerLikeTargets` 把生物注册成类玩家目标（原版玩家恒真，未注册生物仍被选择器拒绝）；星光、折扣与待定目标都挂在 `LivingEntity` 上，星币仍只走玩家账户。接线齐全：`ModItems.AL_SIGN`、datagen 配方 `B/X/B`、`K/C/K`、`X/D/X` 与模型/进度、贴图由 `images/少主立牌.png` 逐字节复制、`signs` 与 curios `stand` 标签、三语文案、帕秋莉手册条目，命名表新增 `lines` 字段让门禁只校验实装该立牌的线。守门：`:neoforge-1.21.1:compileJava` 与 `:neoforge-1.21.1:runData` 均 `BUILD SUCCESSFUL`，`check_lang_sync.py --line neoforge-1.21.1` 报 `[OK]`（三语各 1169 键），`verify_sign_display_names.py` 报 `GATE: PASS`（34 条）。

## 26.4-SNAPSHOT.4

> dev 线新增 GeckoLib 硬前置与动画实体 `astral_dice:sykestentacle`，并按 bbmodel 重导几何资源；版本号按「每提交 +1」递增。P1 两线本批**搁置**（见下）。

### 工程口径

- 前置：GeckoLib 升为**硬前置**（各线各自 `build.gradle` + 元数据区间；必须写 Modrinth **version id**，写版本号会解析到别的平台变体）：neo 1.21.1 `Grwn5rUB`（4.9.3）/`[4.9,5)`、forge 1.20.1 `aC5KMoNg`（4.8.4）/`[4.8,5)`、fabric 1.20.1 `SD2lOScS`（4.8.4）/`>=4.8.4`、26.1.2 `xfVfPcoC`（5.5.2）/`[5,6)`；不内嵌 JarJar，由玩家自备。
- 实体：`astral_dice:sykestentacle`（无刷怪蛋、无自然生成）。`idle` 控制器常驻循环 `animation.tentacleidle`（4.11 s）；`action` 控制器 `triggerableAnim("attack", …thenPlay("animation.tentacleattack"))`（2.46 s），**受伤成功时**（`super.hurt` 返回 true）触发一次，播完回落 `idle`。
- 几何重导（2026-10-29 用户裁决 A）：从 `models/sykestentacle/sykestentacle.bbmodel` 经 Blockbench MCP 重导 `models/sykestentacle/models/main.geo.json`。与旧文件的**唯一差异** = 新增空父骨 `bone`（`parent: root`、`pivot [0,0,0]`、无 cube，`bone2` 改为挂在它下面），共用 21 根骨逐值 0 处差异；旧 geo 缺这根骨会让新版 `animation.tentacleattack` 里那条 `bone` 轨被 GeckoLib **静默丢弃**（不报错、只是少一段运动）。
- 动画不重写：重编译结果与 21:02 那份导出逐值比 —— `tentacleidle` 差 0、`tentacleattack` 最大 |Δ| = 1e-5（导出只保留 6 位有效数字），故动画源保持 21:02 版本。
- 资源：各线 `geo/sykestentacle.geo.json` 51417 B 与 `animations/sykestentacle.animation.json` 93726 B（CRLF、裸 LF = 0、无 BOM），「CRLF→LF 归一化」sha256 与 `models/` 源相同（geo `9c7ceed1b811d089…`、anim `e26c5ec3c5a30811…`）；贴图 5647 B 逐字节同源。新增不变量：`动画骨名 ⊆ 几何骨名`（idle 21 / attack 22 对 geo 22，缺失集合为空）。
- 验证（P0 两线）：`:neoforge-1.21.1:jar :forge-1.20.1:jar` BUILD SUCCESSFUL（11 tasks）；jar 内 `SykeTentacleEntity` / `SykeTentacleModel` / `SykeTentacleRenderer` 与三份资源齐全、`mods.toml` 含 `modId="geckolib"`；`scripts/verify/verify_resource_integrity.py` 1.21.1 / 1.20.1 均 **PASS**；`tools/check_lang_sync.py` **exit 0**（P0 各 1067 键三语一致）。
- **P1 两线搁置（2026-10-29 用户裁决）**：本批只完成 P0 两线（`neoforge-1.21.1` + `forge-1.20.1`）；`neoforge-26.1.2` 与 `fabric-1.20.1` 的代码与资源已落盘但**不构建、不验证**，等上游把 1.5.0 完整移植进这两条线并合并 dev 后再跟进（移植映射见 `docs/compat-1.5.0-porting.md`）。**在移植完成前，这两线的缺功能属已知差异，不得当 bug 报。**
- 欠账：实机未验（红线：默认不启动）；geo/anim 的 X 镜像取向仍只有静态结论（重导证明它不是导出过期，见 `docs/features/sykestentacle-animation-spec.md` §4 / §6.4）；根 `build/libs` 未刷新（本批只跑 `:jar`，未跑 `pushToRootBuild`）。
- 版本号：各线 `mod_version=26.4-SNAPSHOT.4+<平台>`；`starengine_version` 保持 `26.4-SNAPSHOT.1`（本批无库变更，CI 库 ref 不动）。
## 26.4-SNAPSHOT.3

> dev 线新增 mob 侧骰战参与者接口与特殊骰能力注册表（2026-10-28），版本号按「每提交 +1」递增。

### 工程口径

- mob 侧骰战只认显式注册：唯一入口 `DiceCombatParticipants.registerExtraAttacker(String owner, Predicate<LivingEntity>)`；没有任何注册者时 `isParticipant` 恒 false，mob 打玩家 / mob 打 mob 的结算与改动前逐值一致（不存在配置文件、数据包、标签、命令、自动发现等旁路入口）。
- `resolveMobMeleeAttack` 的目标类型由 `Player` 泛化为 `LivingEntity`：已注册参与者攻击任意生物都进入骰战（攻击 = `TargetBattleStats.baseAttack` + 附魔加成 + 自己的骰点；防御 = 玩家仍走原公式，非玩家用 `TargetBattleStats.baseDefense` + 自己的骰点），`opposed` 判据为任一方带骰。
- 特殊骰可为非玩家持有者注册：`DiceCombatAbilities.register(Predicate<ItemStack>, DiceRollAbility)`，回调拿到 `RollContext`（holder / die / opponent / attackerSide / sides / defaultRoll）；`weird_dice` / `crimson_dice` 权重已内置，能力抛异常或返回值越界（不在 `1..sides`）时退回普通 d6。
- 攻守双方取骰统一收敛到 `CurioSlotUtil.findFirstCurioMatching(LivingEntity, Predicate<ItemStack>)`；触发骰战的参与者同时在**自己身上**获得骰神赐福（2026-10-28 用户裁决），沿用玩家侧判定条件与参数。
- 验证：dev 测试台 `1.21.1` —— `TLMDICE-PARTICIPANT-1.21.1` 58/58 PASS、`TLMDICE-ABILITY-1.21.1` 26/26 PASS；各线 `compileJava` 全绿。
- 版本号：各线 `mod_version=26.4-SNAPSHOT.3+<平台>`；`starengine_version` 保持 `26.4-SNAPSHOT.1`（本批无库变更）。

## 26.4-SNAPSHOT.2

> dev 线承接发布线 `multi-main` 的 `1.5.0-rc.5` 内容（2026-10-28 反向同步，38 个提交），版本号按「每提交 +1」递增。

### 工程口径

- 内容同步：`multi-main` 自 `cce71efb`（rc.4 基线）以来的 38 个提交全部并入 —— 手册筹码条目改「获取途径说明」（取代默认不加载的悬空配方页）、筹码获取途径守门 `stale_page` / `no_note` 升为致命项并接入 CI、近战 / 法伤 / 骰战等历史修复、交接文档与发布说明。
- 版本号：各线 `mod_version=26.4-SNAPSHOT.2+<平台>`；`starengine_version` 保持 `26.4-SNAPSHOT.1`（库 `next` 未变，仍为 `b78fe10`），fabric 的 `starengine_version_range` 同为 `>=26.4-SNAPSHOT.1`。
- 冲突 5 处：各线 `gradle.properties` 取 dev 版本号；`docs/agent/AGENTS-dsh.md` 索引行取发布线第 62 条文案并订正为 `L3047–L4244`（合并后 `AGENTS-full.md` 4,244 行）。
- 零删除：`multi-main` 自 `cce71efb` 以来 0 个文件删除；合并树集合比对 `extra` = 0、`lost` = 1（= 发布线把 `handover-1.5.0-rc.1-main.md` 改名为 `handover-1.5.0-main.md`，属预期）。
## 26.4-SNAPSHOT.1

> dev 线自本版起版本号规则改为 `<年份>.<季度>-SNAPSHOT.<序号>`（2026-10-26 用户裁决，本次 `26.4-SNAPSHOT.1`）；
> 本版由发布线 `multi-main`（`1.5.0-rc.4`）整体前移而来，功能内容即该版本的全量内容。

### 工程口径

- 代码基线：本工作树（`multi-dev-next`）前移到 `multi-main` 的 `cce71efb`，四子项目源码/资源/测试资产与发布线一致；迁移前 `multi-main...multi-dev-next` = 150 / 0（dev 线独有提交 0 个，无内容丢失）。
- 版本号：各线 `mod_version=26.4-SNAPSHOT.1+<平台>`、`starengine_version=26.4-SNAPSHOT.1`（fabric 另有 `starengine_version_range=>=26.4-SNAPSHOT.1`）；前置库 `starengine` 的 `next` 分支同批发布 `lib_version=26.4-SNAPSHOT.1`（库内 Java 源码与 `1.1.0` 完全一致）。
- 加载器门槛：两条 P0 线 `mods.toml` 的 starengine `versionRange` 上界 `2.0.0` -> `27.0.0`（新规则版本号首位 = 年份，只有破坏性更新才进位）。
- CI：`.github/workflows/build.yml` 的库 checkout `ref` 钉到库 `next` 提交 `b78fe10`（库 `next` 需先推送，否则该步 checkout 失败）。

## 1.5.0-hotfix (2026-11-02)

### 已修复BUG

- **修复 Fabric 1.20.1 的 `enable_chip_recipes` 开关此前无效**：该开关此前只被代码读取，筹码配方本身没有生成
  条件块，因此无论开关怎么配置，67 条筹码配方始终全部注册；现改用 Fabric 官方资源条件
  （`fabric:load_conditions`）门控筹码配方，67 条配方与其对应的 67 条进度（advancements）同步受控，
  改配置后重启即生效。

### 玩家可见变更

- **Fabric 1.20.1 版本号定为 `1.5.0-hotfix`**：仅本线升为热修号，另各线（NeoForge 1.21.1 / Forge 1.20.1 /
  NeoForge 26.1.2）仍为 `1.5.0`；互通号仍是 `1.5`，与三条 1.5.0 线照旧可互相联机。

## 1.5.0 (2026-11-02)

### 新增内容

- **新增两张奇特品质立牌「超天酱立牌」与「地雷女立牌」**（配方均为 紫晶骰子+黄金星盘×2 档）：
  - **超天酱立牌**：主动「网络天使」立即获得（1+粉丝数）星币（最多 10 个；粉丝数 ≥3 恢复全满、≥9 时友方玩家各得 3 星币，有队伍覆盖全队、无队伍覆盖 64 格内其他玩家）；被动「小天使请安」使你攻击或攻击你的目标成为「粉丝」（永久状态），粉丝攻击你时伤害 -1；备注「一心同体」：队内有地雷女时该被动同样对其生效（她的粉丝计数归你）。粉丝数上限 10、跨死亡保留、卸下立牌清零。
  - **地雷女立牌**：主动「感情过量摄入」立即恢复「爱」层数 x2 的生命值并获得 1:00 移动速度 +20%，时间结束后扣除 4 层「爱」且「爱」上限 +1（最多 32）；被动「无法承受的爱」：基础防御 6 点、受到敌对攻击每 30 秒 +1 层「爱」（装备时初始 2 层、上限初始 4 层），每层「爱」攻击力 +1、防御力 -1（最低 0），「爱」超过 4 层时每超出 1 层 +1 最大生命值；备注「一心同体」：队内有超天酱时她获得 6 点基础防御，且她受到伤害时队内所有地雷女各 +1 层「爱」。「爱」跨死亡保留、卸下立牌清零。
- **新增「筹码商人」村民职业**：筹码商店成为**工作方块**，村民可认领并转职为筹码商人，售卖筹码（品质与等级绑定：L1 稀有 / L2 稀有+史诗 / L3 史诗 / L4 史诗+传奇 / L5 传奇，出现权重 6/3/2），老手级解锁「1 绿宝石 → 1 星币」兑换（佩戴绿宝石骰子时自动隐藏）——机制与卡牌交易员同款。
- **新增效果牌「路障」**（稀有；图标取同名图片）：右键视线命中的方块面即可放置（遵循原版放置规则，最远 4.5 格（原版方块交互距离）；放不下时返回失败并且**不消耗卡牌**）。路障由**可见实体 + 隐形碰撞方块**组成：30 点耐久，被生物攻击一次固定 −1 点（无视伤害数值，玩家也可以把它拆掉）；碰撞箱 1.5 格高，像栅栏一样阻挡玩家与生物（怪物会走到贴身处被挡住并主动攻击路障；箭与弩弹在方块层被接住并同样 −1，爆炸也不会把它推开）；服务端每 4 tick 把半径 6 格（球形）内**非精英、非 Boss**的敌对生物的仇恨转移到路障，使其主动攻击路障（「精英 / Boss」判定沿用模组统一口径）。耐久耗尽或被拆掉时（耐久耗尽、被玩家打光、被 `/kill`，或 `/astralparty killbarricade` 清掉）解除范围内仇恨、删除碰撞方块、播放木头破碎音与少量暴击粒子；实体在同一 tick 内移除，**没有生物式躺倒 / 变红死亡动画**（船 / 盔甲架口径），**不掉落物品、不给经验**。路障的可见部分由「路障 - Converted.bbmodel」的几何与贴图生成。已加入随机效果牌池、`effect_cards` 标签、创造栏与赏金奖励池（RARE），帕秋莉手册「效果牌」章末新增条目。（P0 两线：neoforge-1.21.1 + forge-1.20.1）
- **新增专属效果牌「强化拒止」**（奇特（bizarre）；专属：仅获得者可用；图标取同名图片；属于后续将添加的「怪力乱神」立牌）：对视线命中的方块面右键即可放置（遵循原版放置规则，最远 4.5 格（原版方块交互距离）；放不下时返回失败并且**不消耗卡牌**）。强化拒止是一个**没有任何碰撞方块的实体**（50 点耐久；实体本身仍有拾取判定框，怪物与环境伤害对它无效，但**玩家攻击不再扣它的耐久** —— 改为**被放置者近战命中 5 次后回收成物品形式**（见下方物品条目；其他人打它不会有任何效果、只会收到「这个强化拒止不属于你」的提示；弹射物命中不算，耐久只由吸附目标消耗）；不参与方块碰撞、不会被爆炸 / 活塞 / 水流推动）：服务端每 1 秒把半径 12 格（球形）内**当前拥有仇恨目标的敌对生物 / 被激怒的中立生物**拉入吸附集合（无仇恨目标的敌对生物如未激怒的末影人、以及玩家宠物不吸附），并持续施加 缓慢 (0:10) 与 虚弱 (0:10)；每 tick 把 3D 距离超过 12 格的目标按 3D 方向拉回 11.5 格并清零速度（落点被方块/实体占据时退回水平钳制，**无法逃离影响范围**），每秒一次对 12 格内的吸附目标施加轻微向心拉力缓慢拉向自身；**不吸引仇恨**（全程不改写任何目标的 target）。每 10 秒按当前吸附目标数扣耐久（单次最多 5 点），耐久耗尽，或被 `/kill`（本实体覆写了 `kill()`，直接接到碎裂路径）与 `/astralparty killrepulsion` 清掉时，播放碎裂粒子（暴击 + 白烟）与玻璃破碎音后**同一 tick 内消失** —— 没有生物式躺倒 / 变红死亡动画，观感与船 / 盔甲架一致。可见部分由「强化拒止 - Converted.bbmodel」的几何与贴图生成。专属牌口径：**不进随机池、无配方、不进赏金池**（`is_exclusive` 标签 + `RandomCardHandler` + `ExclusiveCardUtil` 三处同步登记，商店与村民交易自动排除）；已加入创造栏、`effect_cards` 标签与帕秋莉手册「效果牌」章末条目（sortnum 18）。吸附口径更新：仅吸附有仇恨目标的敌对 / 被激怒中立（排除无目标敌对与玩家宠物）；被激怒而吸附的中立生物一旦平静、以及失去仇恨目标的敌对生物会被立即释放（不再拉扯/扣耐久）；被吸附的苦力怕无法自爆（引信被压制、爆炸被取消）。（P0 两线：neoforge-1.21.1 + forge-1.20.1）
- **新增物品形态「强化拒止」**（奇特（bizarre）；专属：仅获得者可以放置；最大堆叠 1；耐久条显示关联血量，且同原版工具一样只在受损后出现）：放置者对已放置的力场累计近战命中第 5 次时，力场**回收成物品（不是效果牌）**掉落 —— 掉落物携带**耐久（= 关联血量，上限 50）、已存活 tick（= 剩余寿命，上限 20:00）与已实际发放的充能（0–5）**三份状态；再次放置时按**与效果牌完全同一套判据**恢复这三份状态（视线命中的方块面、最远 4.5 格（原版方块交互距离）、同格已有力场则放不下；卡片与物品共用**唯一一份**落点解析，二者结果不可能不一致）。放置提示音 / 反馈文案 / 专属绑定与卡片同款（回收时 owner 随物品带走 —— 非获得者既无法放置、也无法把它打回物品（攻击被直接拒绝，只会收到「这个强化拒止不属于你」）；创造模式不消耗）。放置后物品形态与卡片形态完全同构（同样 12 格力场、50 点耐久、20:00 寿命、同样**不吸引仇恨**）；鼠标悬停显示三份状态与「右键放置」说明。**不**列入创造栏与 JEI（物品模型仍由数据生成器生成；见下方「强化拒止物品不再列入创造栏与 JEI」条目），效果牌的 tooltip 与帕秋莉手册条目同步改为「放置者命中 5 次会把它回收成物品形式（保留耐久 / 剩余寿命 / 已提供充能；其他人无法回收），再次放置即恢复先前的血量」。（P0 两线：neoforge-1.21.1 + forge-1.20.1）

- **`/astralparty` 新增两个清场子命令**：`/astralparty killbarricade [<radius>|all]` 与 `/astralparty killrepulsion [<radius>|all]`（权限等级 2；省略半径默认 64 格，`all` 清当前维度全部）。用于清掉「拿不到实体 id、`/kill` 也打不掉」的遗留实体：路障走正常拆除路径（解除仇恨 + 删除隐形碰撞方块），强化拒止同时释放被控目标的脱控 / 重力状态；每次执行在 `latest.log` 落一条 `AFTERM|type=…|killed=…|mode=…|radius=…|dim=…|x=…|y=…|z=…` 机器行。

- **史莱姆立牌被动「细胞分裂」改为每 15 秒最多触发一次**（此前为受击后 20 tick / 1 秒内限一次）：受到敌对目标攻击仍 +1 层治愈、主动技能冷却 -10 秒，只把触发间隔从 20 tick 放宽到 300 tick；tooltip 与帕秋莉手册条目均已注明「每 15 秒触发一次」。（P0 两线：neoforge-1.21.1 + forge-1.20.1）

- **绿洲女王的临时牌改为带获得者 UUID**（2026-10-27 用户裁决）：临时牌在发放时记录获得者的 UUID，成为「有主」的卡牌 —— ① 只能由获得者本人**持有与使用**：其他人经第三方存储（AE2 等）或任何别的途径拿到手的临时牌，**到手即刻销毁**（1.21.1 在拾取事件之后清理、1.20.1 在入包之前就把实体上的栈截断），即使对方自己也处于「女王特权」状态、甚至是绿洲女王本人也不放行；② 获得者**失去「女王特权」**（效果结束 / 死亡 / 卸下绿洲女王立牌）后，连他自己 uuid 的临时牌也一并清除（原有「没有效果就清空全部临时牌」的口径不变）；③ 已经装进骰子卡牌栏的临时牌同样带主：装配态把获得者记在卡牌记录里（装配会销毁物品栈，物品上的 UUID 会随之丢失），因此「把骰子转手给别人再卸下」这条洗白路径已被堵死，非本人装配的临时牌每 20 tick 清一次；④ 老存档里没有记录所有者的临时牌按「无主」处理并清除（临时牌寿命只有 3:00，宁可清掉也不留洗白窗口）。（P0 两线：neoforge-1.21.1 + forge-1.20.1）

- **强化拒止改为跟随「怪力乱神立牌」的依附关系**（2026-10-27 用户裁决）：强化拒止的卡牌与物品现在**依附于立牌**，只有装备「怪力乱神立牌」（立牌栏在位）的玩家才能持有与使用 —— ① 未装备立牌的玩家拿到**卡牌**时，卡牌立即变成**路障**；② 持卡期间主动卸下立牌，手里的卡牌立即变回路障，身上的强化拒止**物品立即销毁**；③ 已经**放置**的强化拒止会在立牌离身时**立即碎裂销毁**（玩家不在线或用命令移除立牌时，力场自救：每 10 tick 检查所有者没有立牌后自行碎裂）；④ 卡牌与物品放进背包、箱子或其它模组的存储（如 AE2）**不会被销毁**，但物品会记录**所有者 UUID 与名字**，其他人取到后既不能放置也不能使用（卡牌对未装备立牌者同样变成路障）；⑤ 物品 tooltip 新增「所有者：<名字>」一行，标明唯一可放置者。死亡掉落立牌不算「主动卸下」，不会触发销毁。（P0 两线：neoforge-1.21.1 + forge-1.20.1）

#### 平台与兼容性

- **新增 Fabric 1.20.1 版本**：本模组现同时支持 **NeoForge 1.21.1 / Forge 1.20.1 / NeoForge 26.1.2 / Fabric 1.20.1**
  四条平台线，各线**功能对等**。Fabric 版需要 **Fabric API** 与 **Puzzles Lib**（后者自带前置
  **Forge Config API Port**）两个前置；饰品栏使用 **Trinkets**（可选兼容 **Accessories**，装了就用、没装照旧）；
  战斗数值条、伤害数字、立牌 / 筹码 / 卡牌 / 骰子等全部玩法与另各线一致。

- **Fabric 版补齐「玉」(Jade) 的护甲显示**：装 Jade 后，看向玩家时悬浮框里的**护甲图标与数值**同样改为
  本模组的**防御力**（图标为本模组**满 / 半 / 空**三态盾形图，与原版外观同形），与另各线一致；
  生物仍显示其原版护甲值。**未装 Jade 时一切照旧**（不产生额外前置要求）。

- **不再内置 StarEngine（各线全部适用）**：四条发布线都已删除内嵌库，发货 jar 内不再含
  `META-INF/jarjar/`；NeoForge 26.1.2 的 `jarJar` 与 Fabric 1.20.1 的 Loom `include` 亦一并撤除。
  StarEngine（`starengine`，**1.1.0**）改为**独立前置**，必须自行安装到 `mods`，且版本要与本构建编译时
  所用的一致（`starengine-neoforge-1.21.1-1.1.0.jar` / `starengine-forge-1.20.1-1.1.0.jar` /
  `starengine-neoforge-26.1.2-1.1.0.jar` / `starengine-fabric-1.20.1-1.1.0.jar`，CurseForge 项目 1755415）；
  缺库或版本越界会以「Missing or unsupported mandatory dependencies」拒绝启动。编译期与 dev 运行期依赖不变
  （`implementation` / `modImplementation`），`mods.toml` / `fabric.mod.json` 仍把 `starengine` 声明为必需前置
  （NeoForge 两线 `versionRange="[1.1.0,2.0.0)"`，Fabric 线 `>=1.1.0 <2.0.0`）。

- **1.5.0 是四条平台线的同时正式发布**：`neoforge_1.21.1` / `forge_1.20.1` / `neoforge_26.1.2` / `fabric_1.20.1` 四个 jar 挂在同一个 GitHub Release 上，tag 为不带后缀的 `1.5.0`，发布类型为正式版（非 prerelease）。

- **各线的 StarEngine 一律作为普通外部依赖（构建侧）**：NeoForge 26.1.2 构建移除 `jarJar`、Fabric 1.20.1
  构建移除 Loom `include`；两边自检反转为「产物仍含 `META-INF/jarjar/`（NeoForge）或 `META-INF/jars/`
  （Fabric）才告警」。`neoforge-26.1.2/build.gradle` 的 `generateModMetadata` `replaceProperties` 新增
  `starengine_version`，使 `neoforge.mods.toml` 能展开出 `versionRange="[1.1.0,2.0.0)"`；Fabric 线把
  `gradle.properties` 的 `starengine_version_range` 由 `>=1.1.0` 收紧为 `>=1.1.0 <2.0.0`。Fabric 构建另加
  「整合包里缺独立 `starengine` jar」告警。实测产物：`astral_dice-1.5.0+neoforge_26.1.2.jar`（2,793,318 B，
  无 `META-INF/jarjar/`）与 `astral_dice-1.5.0+fabric_1.20.1.jar`（2,938,085 B，无 `META-INF/jars/`）。

#### 输入与界面

- **筹码类状态效果图标改为无边框筹码素材**：11 个筹码效果的 HUD 图标原先直接复用了带背包格边框的筹码物品图，现统一换成 `images/shop/unbord_chips/` 的无边框 32×32 素材（美工刀-初级 / 美工刀-锋利 / 电流剑 / 电磁炮 / 肾上腺素-一般 / 肾上腺素-高效 / 手电筒-强光 / 磨刀石 / 诅咒之剑 / 魔法秘典 / 复仇之戟；P0 两线）。映射清单 `tools/chip_effect_icon_map.json`，守门 `python tools/gen_chip_effect_icons.py --check`。
- **筹码商店三色品质外框恢复绘制**（2026-10-22 用户裁决）：筹码格脚下的 28x28 品质描边环（`chipshop_quality_1/2/3` = 稀有蓝 / 史诗紫 / 传奇金）在上一轮「状态图标改无边框」时被一并删掉，现补回：绘制时先读服务端同步的品质码，码未到（0）再按物品稀有度现算，档位为「不画」时跳过；24x24 无边框图标仍内缩 2 px 画在描边环内侧（P0 两线）。守门 `scripts/verify/verify_chip_shop_ui.py` 的 G2b 由「禁止绘制」的反向断言改为「必须绘制」的正向断言，变异测试 M38/M39 同步反转。
- **移除电磁炮的「就位」效果指示器**（2026-10-22 用户裁决）：电磁炮充能 ≥ 6（攻击力 +5 生效）时不再在效果栏挂「就位」图标；该效果整体删除（注册项、三语 `lang` 条目、`railgun_ready.png` 图标、`tools/chip_effect_icon_map.json` 映射一并移除），筹码「生效中」指示器由 6 枚降为 5 枚（P0 两线）。
- **磨刀石 / 安全气囊新增「冷却中」倒计时指示器**（2026-10-22 用户裁决）：这两个筹码的保命效果（磨刀石 = 单次伤害至多把生命降到 1 点；安全气囊 = 致命伤害无效化）**真的触发后**进入 1:00 冷却，此时效果栏显示**同名**（磨刀石 / 安全气囊）图标，**时长直接等于剩余冷却** —— 玩家不用记时间，数字归零即代表可以再次触发。新效果 = `whetstone_guard_cd` / `airbag_guard_cd`（`ChipReadyEffect`，色值 0xCFD8DC / 0xFFB74D，图标沿用对应筹码的无边框素材）；由 `event/PlayerTickEvents#updateChipCooldownIndicators` 每 tick 按附件里记录的冷却结束刻同步（偏差 > 40 tick 才重新施加，避免每 tick 发包），筹码未佩戴 / 冷却结束 / 死亡重登后自动收尾；与既有的 ∞「加成生效中」指示器**并存**，靠有没有跳动的数字区分（P0 两线）。

- **新增战斗数值条：防御力条与攻击力条**（2026-09-26 用户需求）：原版**护甲条所在的那一行**改成本模组的
  **防御力条**（原版护甲条不再显示；「护甲上限突破」(Overloaded Armor Bar) 的护甲条也一并隐藏，
  避免两条叠在同一行），**攻击力条**固定在**饱食度正上方**，不会被其它模组追加的信息条顶开。
  两条都直接读结算口径的防御力 / 攻击力，**不再显示原版护甲数值**。一行最多 10 个图标、每个图标 2 点
  （即一行 = 20 点），有**满档**与**半档**两种图标：每满 2 点画一个满档图标，余下的 1 点画一个**半档**
  图标（半档取满档的左半与空档的右半，外观与原版「半护甲」同源）；超出当前数值的槽位**保持透明**，
  不留空心图标；
  数值**超过 20 点**时退化为「**1 个满图标 + 数字**」。两条**只要数值存在就永远显示**
  （防御力下限 2、攻击力下限 1）；按 **F1** 隐藏界面时随原版 HUD 一起隐藏。骑乘时会主动让出右列的行位，
  不会遮挡载具血量条。**攻击力条的数值不含玩家手持的武器**（主手与副手都不算入；战斗结算仍按含武器的
  原口径，两者互不影响）——2026-09-26 用户指令。

- **「玉」(Jade) 的护甲显示改为本模组防御力**（2026-09-26 用户需求）：安装 Jade 后，看向生物时信息悬浮框里的
  **护甲图标与数值**改成本模组的**防御力**（图标为与原版外观一致的**满 / 半 / 空**三态；生物仍显示其
  原版护甲值，只有玩家走本模组口径）。

- **商店方块新增 Jade 冷却倒计时**（2026-10-17 用户需求）：安装 Jade 后看向**卡牌商店**时，悬浮框追加
  「补货倒计时 M:SS」；看向**筹码商店 / 抽奖盒**时追加「可进入倒计时 M:SS」。**仅在冷却中显示**
  （剩余 > 0），冷却结束该行自动消失；秒数向上取整、时间值蓝色。**未装 Jade 时一切照旧**
  （不产生额外前置要求）。

- **新增通用「选卡界面」组件**（2026-10-17）：服务端菜单 + 客户端界面，调用方指定槽位数（1 或 3）与
  可选卡牌类型（战斗牌 / 效果牌 / 任意卡牌）。玩家双击或拖动物品栏卡牌放入卡槽，**放满后才出现确认按钮**；
  确认时服务端权威校验并消耗所选卡牌、把结果回传给调用方（每槽 1 张）。按 Esc 或关闭界面
  **不消耗、不生效**。**本批只提供组件与接入接口，尚未接入任何具体技能。**

#### 音效

- **新增 5 条自定义音效，并重写 1 条**（2026-10-04）：四张伤害效果牌改用**专属释放 / 命中音效** ——
  释放音 `damage_effect_card_cast`（四张共用，源素材 `effect_card_use1.wav`）、命中音 `monster_laser_hit`
  （对怪激光，`laser.wav`）、`monster_brick_hit`（对怪板砖，`brick_hit.wav`）、`orbital_strike_hit`
  （轨道炮，`laser_big.wav`）、`directional_blast_hit`（定向爆破，`blast.wav`）；同时**重写**
  `damage_effect_card_hit`（活体书页命中伤害 **&lt; 8** 与符卡-祸命中共用）。

- **导入「铁-艾尔登法环」像素粒子库**（2026-10-08）：**179 张手工绘制的 32x32 粒子贴图**（作者 **shuimo0413**，
  [Iron-Elden-Ring-Particle-library](https://github.com/shuimo0413/Iron-Elden-Ring-Particle-library)，MIT 许可）
  随**四条平台线**一同发布，并作为新的粒子类型 **`astral_dice:particle_library`** 暴露（参数
  `variant` / `scale` / `rgb`），命令、数据包与本模组自身特效均可使用（1.21.1 / 26.1.2：
  `/particle astral_dice:particle_library{variant:12,scale:1.5,rgb:16755200}`；1.20.1 位置参数：
  `/particle astral_dice:particle_library 12 1.5 16755200`）。归属声明见 README，完整 MIT 全文见 `docs/third-party/`。

- **电击手套命中目标时新增电火花特效与电击音效**（2026-10-22 用户裁决；**P0 两线均已落地**）：
  电击结算里**真正吃到伤害**的每个目标，都在其**躯干位置**（包围盒高度中点）撒出一组**电火花** ——
  素材全部复用本模组内嵌的像素粒子库（`astral_dice:particle_library`），不新增贴图：`comet_azur_filament`
  （锯齿状蓝色电流，作电弧）×2、`glintstone_spark`（亮青火花芯，作电火花主体）×7、`frost_spark`
  （细碎十字闪，作电裂）×4；三者统一染成青白色（`rgb=0x9BE8FF` / `0xE8FBFF`），共用一套电光配色、不掺白。
  同时在整个电击的圆心**播放一次**音效：原版 `lightning_bolt_impact`（落雷的「劈啪」冲击段，**不含**
  雷鸣尾音）以**音量 0.5 / 音调 1.5** 播出，听感是电击而非天雷。**音效只播一次**（不按受害者叠加）——
  半径 3 格同时命中多个目标时不会叠成轰鸣；**未真正吃到伤害**的目标不会有电光。

- **卡牌商店购买成功补上钱包音效**（2026-10-22 用户裁决）：在卡牌商店（`CardShopMenu#handleBuy`）**成功**买到卡牌之后播放 `wallet_deposit`（与抽奖盒购买成功、星币转账成功同一条音效），只在这些成功路径的收尾处播一次；余额不足 / 已拥有 / 物品栏已满等任何拒绝分支都不响（P0 两线）。

<!-- 新内容在此登记 -->

#### 物品、筹码与交易

- **新增方块「卡牌商店」**（2026-10-08；配方与上架口径已随后续版本更新）：用**上排 3 个平滑石台阶、中排 3 枚星币、
  下排 3 个原木**在 3×3 工作台合成；放下后**右键打开商店**（无消耗、无冷却）。基础上架 **3 张卡牌**
  （同一货架不会出现两张同名卡），**基础价 3 枚星币**；每格买走后显示「已售出」，**同一批卡持续有效**
  —— 只有 60 秒轮询归零那一刻才换一批（见本版本「60 秒轮询」条目）。
  若**同队有玩家佩戴「经商立牌」**，则额外上架 **1 张战斗牌**，且每张牌各有 **10%** 概率降价为 **1 枚星币**；
  「蓄力」牌**只有在骰子星级 ≥ 2 时才会出现**。
- **新增方块「筹码商店」：66 枚筹码的成套抽取与售卖**（2026-10-12；本批落地 `neoforge-1.21.1` 与 `forge-1.20.1` 两条 P0 线，`neoforge-26.1.2` 与 `fabric-1.20.1` 待后续批次移植）：
  用**上排 3 个平滑石台阶、中排「星币 / 空白筹码 / 星币」、下排 3 个原木**在 3×3 工作台合成（图案与「卡牌商店」不同）；
  放下后**右键打开商店**（无消耗、无冷却）。商店一次给出 **3 个筹码格**，内容从**你尚未拥有的筹码**中按权重抽取
  （**同一批不会重复**），每格显示**该筹码自己的图标**，且三格**同价**。
  价格从 **10 枚星币**起步，**同一个玩家每买过一枚就 +5**、上限 **100**（刷新或重开商店都不会重置）。
  抽到的品质按**骰子星级**加权：**0–1★ = 稀有 60% / 史诗 37% / 传奇 3%**、**2★ = 40% / 45% / 15%**、
  **3★ = 25% / 50% / 25%**；你**已装备的同流派筹码**会让该流派更容易被抽到（每枚 **+60%**），
  而**上一次买下筹码的类别**在本批**第一个格子**里权重 **×2**（第二、三格衰减为 **×1.25**）。
  买下后筹码**直接进入物品栏**（需有空位）并**关闭商店界面**；余额不足、刷新次数用尽、物品栏已满都会在界面上**闪红提示**
  （余额不足闪**花费文本**、次数用尽闪 **N/N 文本**）。
  **刷新**：初始 **3 次**、上限 **5 次**，**用掉第一次刷新后**才开始计时，每 **30 分钟**恢复 1 次
  （**不在商店里也照常累积**）；次数用尽时刷新按钮**只闪红、不再发包**。
  **已集齐全部筹码**或**物品栏没有空位**时**无法开店**（给出提示）。
- **新增 5 枚筹码：手电筒-爆闪 / 财运签 / 深渊试剂 / 无线输电杆 / 感测装置**（2026-10-15；本批落地 `neoforge-1.21.1` 与 `forge-1.20.1` 两条 P0 线，`neoforge-26.1.2` 与 `fabric-1.20.1` 待后续批次移植 ⇒ 两条 P0 线的筹码池 **61 枚 → 66 枚**（稀有 19 / 史诗 28 / 传奇 19））：
  这 5 枚的**合成配方暂未实装**（`ModRecipeProvider` 与配方资源本批未改动，`verify_chip_recipes` / `verify_chip_acquisition` 对它们的「缺配方」属**预期**；建议稿见 `docs/chip-recipe-plan.md` 表末 5 行）：
  - **手电筒-爆闪**（传奇 / 星光）—— 攻击「**该玩家**未攻击过的**敌对**目标」时星光 +1（去重粒度 = **玩家 × 目标**：同一目标被不同佩戴者各可发放一次；上限 256，登记满后不再发放）；每 2 层星光 +1 点攻击伤害。
  - **财运签**（史诗 / 星光）—— 骰神赐福期间击杀第一个**怪物**时，自身及周围 16 格内的友方玩家各随机获得 1~7 层星光（每个赐福周期一次）。
  - **深渊试剂**（史诗 / 治愈）—— 装备时治愈层数 +2（卸下 -2）；触发治愈回血时获得「有效治疗量 ×2」的伤害吸收（黄心）；触发骰神赐福时 / 每 1:00 治愈结算时**各 +2**（与医疗箱同口径）。
  - **无线输电杆**（史诗 / 充能）—— 效果牌出牌数 +1；每次获得充能时，使自身周围 8 格内的其他友方玩家各获得 1 层充能。
  - **感测装置**（史诗 / 标记）—— 攻击的目标每拥有 3 层标记，其战斗骰点 -1（最多 -4）；闪避成功时给攻击者 1 层标记。
  ⚠️ **筹码商店不存在任何折扣路径**（「会员推荐信」的减价只作用于卡牌商店），商店界面也**不绘制标题**。
- **筹码商店界面调整**（2026-10-13，两条 P0 线同改）：花费栏改为「**星币小图标 + 金额数字**」（不再显示「花费：」文字前缀）；刷新计数**只显示当前剩余次数**（不再显示总次数）；候选筹码图标放大为 **24×24**（恰好填满品质框内净区、不溢出边框）。
- **筹码商店界面再调整**（2026-10-13，两条 P0 线同改）：**过长的筹码名**改为**左右滚动**显示（起始停 1 秒、滚到底停 1 秒后反向，不缩字号不截断）；星币图标与金额数字的间隔**加宽 1px**；**被选中的筹码格**名称改为**黑字**（选中标记改为画在文字下层），高亮状态下更清晰。
- **筹码商店候选筹码悬停提示**（2026-10-13，两条 P0 线同改）：鼠标指向任一枚候选筹码（**筹码格或其下方的标签框**都算命中）时，按原版 tooltip 样式弹出该筹码的名称与说明，移开即消失；不被选中也不影响购买流程。

- **商店内的「星光兑换」**：按 **2 点星光换 1 枚星币**兑换，**无冷却**（星光不足时给出提示）——
  这是「经商立牌」原主动技能「套现」迁入商店后的入口。
- **商店内的「转账」**：把星币转给**同一服务器上的其他在线玩家**，单次 **5~20 枚**（滚轮微调或点四档金额按钮），
  每次转账后 **60 秒**冷却（按钮上带**沙漏**倒计时）；目标在确认前离线会**自动刷新名单**并提示重新选择。
  **佩戴「经商立牌」的玩家转账成功后**，自己货架上**顺序第一张**未售出的卡牌会被**强制降价到 1 星币**。
- **ATM 机筹码重写**（2026-10-08）：装备后，**每次向其他玩家转账星币时，转账双方各额外获得 1 星光与 2 星币**
  （由转账发起者装备时触发）。⚠️ 原来的「装备时获得 1 星光」与「星光兑换 +40%」两项能力已移除。
- **会员推荐信筹码追加能力**（2026-10-08）：装备期间，**自己商店内所有卡牌价格恒 -1 星币**（非随机、卸下即失效）；
  与经商立牌的 10% 降价**可以叠加，最低 0 星币**——商店里的卡牌因此可能标价 **0 星币**（0 价直接拿走、不扣星币）。
- **卡牌商店界面按定稿重做，购买改为「拖拽成交」**（2026-10-08）：界面严格按素材样张重排 —— 标题带品红区**居中显示「卡牌商店」**；
  6 个卡框紧凑等距、**卡面图标填满卡框方格子**、**下方框内显示完整卡名**（过长时自动缩小字号，**不再截断**）；
  折扣牌在**卡面右下角**标出；左侧按钮 = **星光兑换星币**，中间按钮 = **进入转账界面**（**星币少于 5 枚或转账冷却中时灰化、点了没反应**），
  中间右侧的沙漏按**冷却进度从低到高**显示、冷却结束变成「可用」；左下为**星币余额条**（样式与玩家物品栏上方的余额栏一致），右下为**玩家物品栏**。
  「商店大酬宾」窗口内标题带会按 **8 帧/轮**流光（该事件后续实装，本批已接好显示与同步）。
- **购买方式改为拖拽**（2026-10-08 用户裁决）：**按住货架上的卡牌拖到右下物品栏才算购买** —— 拖动时卡牌跟随光标、
  原卡位显示为**已售出**底图；**没拖到物品栏就自动移回**（不扣星币）；**星币不足时拖不动**（红字提示所需星币）；
  落点格已被占用时会提示换一格；**只有正确落进物品栏才扣费**。星币兑换仍是 **2:1、无冷却**。
- **「卡牌商店」方块换用新的 Blockbench 模型**（2026-10-08）：外观由占位方块改为一张**带玻璃展示窗的木质柜台**——
  深色木纹柜体 + 浅色台面 + 黄铜包角与展示卡位，高度略低于一格（14.5/16）；**碰撞与选中框随外观收紧**
  （不再是一整格实心），透明部分按 **cutout** 渲染，物品栏图标同步为新的 3D 模型。
- **卡牌商店的「转账」二级界面重做**（2026-10-08）：新增**玩家名搜索框**（输入即筛选）、**滚动列表**（原生滚动条手感）、
  每行显示**玩家头像 + 玩家名 + 当前星币余额**（余额前带星币小图标）；**点击某位玩家**才把他设为转账目标（选中行有粉色箭头指示，
  悬停行有灰色高亮）；下方是 **5/10/15/20 四个金额按钮**（手动输入框已在后续版本删除）；
  右侧「确认转账」在有合法目标、金额不超过余额且不在冷却中时才可用。**转账成功后自动退回商店主界面**，
  且**同一轮内不能再次转账**；**冷却为固定 60 秒轮询**（与商店换牌共用同一个计时器，掉线也照算，不会白送一次转账）。
- **新增村民职业「卡牌交易员」**（2026-10-09）：**卡牌商店方块现在是工作方块**——把它的工作站点绑给了新职业，
  让村民认领后转职为**卡牌交易员**（白衬衫 + 红领带 + 银色扣腰带 + 黑西装裤 + 皮鞋，左胸别一枚星币徽章、右腰挂着皮包）。
  交易按**村民等级**开放：新手/学徒上架**稀有**卡（2–6 绿宝石）、老手/专家上架**史诗**、专家/大师上架**传奇**卡（最高 20 绿宝石），
  价格按卡牌本身的数值强度微调；**老手级**起可用 **1 绿宝石兑换 1 星币**。⚠️ 佩戴**绿宝石骰子**时不显示这条兑换。
- **卡牌不再能合成，改为交易获得**（2026-10-09）：**移除了全部卡牌合成配方**（22 条），卡牌只能通过卡牌商店 / 卡牌交易员 / 骰子与立牌等方式获得；
  **从商店购买视为「获得」**（会正常触发维生素药丸的治愈与教主立牌的狐光层数）。JEI 里新增**「卡牌商店」**页签：
  每张**可售卡**都会显示**方块缩略图 + 星币 + 获取说明**（「通过在卡牌商店进行交易获得」），查卡牌就能看到怎么拿。
- **文案订正**（2026-10-09）：维生素药丸、教主立牌、看板娘立牌说明中「**合成**卡牌」的措辞已按事实改写为「获得」。
- **严格排除**：**专属卡牌**（活体书页 / 命运的指引 / 符卡-福 / 符卡-祸 / 撕咬 / 龙之咆哮）与**巅峰、奇特品阶**的卡（如「全力攻击」）
  **不会**出现在卡牌商店货架，也**不会**出现在卡牌交易员的交易里。
- **卡牌商店界面细节修正**（2026-10-09）：**空卡牌槽位统一显示为「已售出」样式**（不再出现空的金框）；
  左下**星币余额框换成新素材**（星币图标内置在框内左侧，数字与图标居中对齐）；**卡名过长改为左右滚动显示**（不再缩小字号，完整卡名始终可读）。
- **卡牌商店界面全面翻新**（2026-10-10）：按钮改为纯图标（**不再在按钮上写字**，说明移到悬停提示）；**转账页面完全独立**（打开转账时不再叠在商店页上，商店内容一律不渲染）；转账金额改为 **4 档按钮**选择（删除了手动输入框），金额数字为白色；搜索框提示左对齐、空列表提示居中、返回键与搜索框对齐、玩家头像与两行文字对齐。
- **商店改为 60 秒轮询**：**只有倒计时归零那一刻才会换一批卡**；沙漏改为 **4 档**倒计时（**不再显示秒数**）；每一轮只能转账一次、星光兑换一次，买牌不限次数；关闭再打开商店**不再刷新卡牌**。
- **装上「经商」立牌或触发「商店大酬宾」不再整批换牌**：按缺口**补上应有的卡位**（立牌 +1 张战斗牌、大酬宾 +2 张），原有卡牌、售价、已售状态与倒计时**都不动**；取下立牌或活动结束**不会缩架**，改动留到下一次倒计时归零。
- **修复：反复进出商店重复领取星币**（同一批卡只发一次，换牌之后进店才能再领 1 枚）。
- **卡牌商店合成配方更新**：上排 3 个平滑石台阶、中排 3 枚星币、下排 3 个原木。
- 手册新增**「方块」**类别（卡牌商店条目内附配方页），手册封面改为**粉色**。
- **重写事件体系**（2026-10-10）：事件现在有统一的名称、图标、类型（正面 / 中性 / 负面，**只影响文本颜色**）、阶级、作用范围与可注册的触发方式，并支持**每事件独立计时器**（重复触发会重置计时）。
- **新增 12 个事件**（本轮先做好框架与图标，具体效果后续补全）：红温警告、疾行、雷暴将至、取长补短、商店大酬宾、手牌抹杀、天崩地裂、天降之物、天使降临、问题外卖、拥挤通道、战斗爽。
- **秘密侦探的「调查阶段」补齐 4 张图标**（调查阶段 I / II / III / 真相揭露，按阶级切换）；触发与升阶规则不变：**只有击杀「隐匿调查」目标才会提升一个阶级**，其它任何途径触发只按当前阶级生效。
- **大侦探立牌的主动技能暂时停用**：移除原先的 11 项随机事件（含提示文案），技能留待重做；立牌本身与被动（自身触发事件后获得 3 星币）不变，相关的悬停提示已同步清理。
- **新增两件可抽事件的入口**：物品**「抽事件券」**（使用后从事件池随机抽一条事件，生存模式消耗一张）与方块**「事件抽取机」**（右键抽取，可重复使用）。
- **「调查阶段」事件改为先按当前阶级触发、触发之后再升阶**（2026-10-10）：击杀「隐匿调查」目标时，玩家看到的是**当前**阶级（首杀即阶段 I），升级在其后发生。
- **修正团队内多名秘密侦探的处理**：每名秘密侦探的阶段完全独立、各自施加的「隐匿调查」也互不相干；**已被施加「隐匿调查」的目标不能再次被任何人施加**（目标选择器里会给出提示）；击杀该目标时，**除「真相揭露」阶级外**，事件只作用于**施加调查的那名秘密侦探与该击杀者**（真相揭露级别恢复常规范围）。若通过其它方式触发该事件（没有击杀者），则取**队内阶段最高**的秘密侦探；**并列最高时随机抽一名**，并由其作为该事件的触发者，事件作用于**原触发者与该秘密侦探**。
- **「调查阶段」只有在队伍里存在秘密侦探时才可能被事件池抽到**（写死的条件）。
- **12 个事件的功能实装**（2026-10-10）：**红温警告**（攻击力 +5，3:00）｜**疾行**（迅捷 II，2:00）｜**雷暴将至**（1 张随机卡牌；范围内敌对生物攻击力 +2、防御力 +2，2:00）｜**取长补短**（受影响玩家里生命值最低者 +8、最高者 −8）｜**商店大酬宾**（商店出售卡牌 +2，5:00）｜**手牌抹杀**（随机丢弃物品栏中一张随机卡牌）｜**天崩地裂**（立即 4 点伤害）｜**天降之物**（1 张随机卡牌 + 3 星币）｜**天使降临**（4 点治疗）｜**问题外卖**（立即 2 点伤害 + 中毒/饥饿各 0:15 + **15 秒内治疗无效**）｜**拥挤通道**（所有玩家被传送到触发者位置）｜**战斗爽**（2 张「攻击-特大」）。作用范围沿用「触发者 64 格 ∪ 团队全体」。
- **事件状态指示器**（2026-10-10）：红温警告 / 雷暴将至 / 问题外卖 现在会在效果栏显示**同名图标的指示器**（与既有效果一致，双端同步）；问题外卖生效期间原生中毒/饥饿图标将由专用指示器取代。
- **雷暴将至**：处于夜间且附近有该状态的玩家时，敌对生物的自然刷新**数量 ×2**（平台刷怪钩子实现）。
- 红温警告的攻击力加成与雷暴将至的攻/防加成统一改走**本模组战斗模型**（计入本模组攻/防口径），且仍是**瞬态**：死亡或重登即消失。
- **事件效果卡**（2026-10-10）：事件触发时会在**屏幕正中**弹出一张事件卡 —— 0.2s 淡入（同时放大）→ 1.0s 停留 → 0.2s **缩小淡出**；卡上格显示事件图（按其可见内容居中），下格两行居中文字：事件名（按类型染色：正面绿 / 中性黄 / 负面红）与计时器（无计时器则不显示）。弹卡瞬间播放 `event_fade_in`，**弹卡后约 1.9 秒（38 刻）**才真正结算事件并播放该事件的触发音效。
- **事件触发音效**：取长补短（治疗方）/ 天使降临 → `event_heal`；取长补短（受伤方）/ 天崩地裂 → `event_damage`；问题外卖 → `event_poisoning`；拥挤通道 → `event_transport`；天降之物 → `event_bonus`。
- **取长补短**改为**先治疗、1 秒后再伤害**（无论受影响人数，单人也是先 +8 后 −8）；**手牌抹杀**改为让卡牌**直接消失**（不再掉落到地上）；**天降之物**的 3 星币在星币钱包开启时**直接入账**。
- **事件类型订正**：红温警告、天降之物归为**正面**，拥挤通道归为**中性**，问题外卖归为**负面**（卡面文字与指示器随之变色）；状态指示器图标改用 `images/` 下的同名图标。
- **「调查阶段」4 张分阶图标接线上屏**：该事件与其他事件触发方式完全一致（物品/方块/自定义 + 击杀隐匿调查单位），仅**图标随当前阶级**切换 —— 阶级 1/2/3/4 分别取 `investigation_stage_1 / _2 / _3 / _revelation`（此前这 4 张图**从未被使用**，卡面恒显示旧的基础图）。
- **「调查阶段」卡面补 1:00 计时器**：该事件**所有阶级**持续时间均为 1:00（1200 刻），卡面第二行因此显示 `1:00`（此前该项时长为 0 ⇒ 不画计时器行）。
- **带时长事件的计时器改为「与效果同刻」登记**：计时器原先在**弹事件卡之前**就登记，导致它在卡片动画播放期间（约 1.9 秒）就开始倒数、比事件真正执行早 38 刻；现移入延迟结算块，与效果、音效同刻。
- **卡牌村民贴图更新**：由 Blockbench 建模源 `models/cardshop_villager.bbmodel`（modded_entity，64×64）经 Blockbench MCP 导出，替换 `textures/entity/villager/profession/card_trader.png`（577 B 职业叠加层 → 1743 B 完整皮肤；注意：新皮肤头部不透明，原版村民 type 皮肤不再透出）。
- **筹码商店素材落位（未接线）**：新增 `models/block/chip_shop.json` + `textures/block/chip_shop.png` + `textures/entity/villager/profession/chip_trader.png`（两线），来源 `models/chipshop*.bbmodel`；对应的方块/实体/配方/语言键属后续开发内容，本次**不接线**。
- **大侦探立牌主动技能重做为「事件选择界面」**：使用大侦探立牌会弹出居中面板（布局取自参考图），从**当前事件池随机抽 2 个事件**（可出现相同事件、可任意正/负/中性组合；含「调查阶段」，但仅在**队内存在秘密侦探**时才可能被抽到）。鼠标**指向**卡片会换成高亮底图，**单击**即选中并保持；确认按钮有默认/指向/按下三态。**必须选中并点确认**才会触发，触发后走与既有完全一致的事件流程（弹事件卡 → 1.4s 动画 + 0.5s → 结算与音效）。
- 该界面**限时 15 秒**：超时、玩家死亡或退出游戏/服务器时**强制触发第一个选项**（已确认的选择不会被覆盖）。使用立牌当下**立即播放**主动技能音效；确认时**不再播放**音效，并**当刻关闭界面、立即进入事件触发流程**（已无 1 秒等待）。
- **天降之物的星币真正进钱包了**：此前事件与立牌被动都绕过本模组「收入星币」的中央漏斗（`ResourceConversion#giveItem → StarCoinCurrency#tryAbsorbIntoWallet → 入账 + 余额同步`），只调底层账本不推余额 ⇒ 玩家看不到任何变化。现全部改走漏斗：事件 +3 与立牌被动 +3 **都直接计入钱包余额**（实机：余额 0→6、清空立牌槽后 6→9，物品栏未增加）。
- **事件卡动画与结算改为同一时间源**：`38 刻结算 = 28 刻可见动画（1.4s）+ 10 刻缓冲（0.5s）` 由服务端常量单点定义、客户端据此推导，并新增 `AP_EVENT_CARD_CLIENT` 机器行；同时修掉收起阶段进度越界导致**卡已透明但文字仍残留屏幕**的问题（弹卡期间逐刻实测：伤害/状态/禁疗全部为 0，直到第 38 刻一次性生效）。
- **事件选择界面顶部改为 15 秒倒计时**：不再显示「选择事件」文本，改为服务端权威下发的 `0:15`→`0:00` 倒计时。
- **大侦探主动技能音效回到「按下技能键立即播放」**（与其它立牌一致），确认时不再重复播放。
- **模组内所有星币发放统一「优先进钱包」**：海清（虚弱印记击杀奖励）、邦妮（标记奖励）、汉娜、米米、天降之物与大侦探立牌被动等原本直接塞物品栏（放不下就掉地上）的路径，现全部改走中央漏斗（`ResourceConversion.giveItem` → 钱包入账 + 余额同步；钱包关闭才给物品）—— 与卡牌商店、银行卡等既有口径一致。
- **大侦探主动技能：确认后不再等待 1 秒** —— 点确认的那一 tick 立即关闭界面并进入事件触发流程（弹卡 → 1.4s 动画 + 0.5s → 结算）；同时确认时**不再播放任何音效**，主动技能音效只保留「按下技能键那一刻」的一次。
- **大侦探立牌 tooltip 顺序修正**：主动技能标题与正文之间原本插了「被动技能」标题，导致主动说明显示在被动标题之下（看起来像丢了）。现按其它立牌的统一排版改为：主动标题 → 主动正文 → 被动标题 → 被动正文。

- **物品「强化拒止」不再列入创造栏与 JEI**（2026-10-25）：物品本身**仍照常注册、语义不变**（放置者把力场打回物品形式时仍得到它，力场碎裂时也仍会掉落它），只是**从创造模式物品栏的展示列表中移除**。JEI 的物品列表直接取自创造栏（`CreativeModeTabs.allTabs()` → `CreativeModeTab.getDisplayItems()`），因此这一处移除即**同时从 JEI 消失**，**没有新增任何 JEI 侧代码**；只有玩家在 JEI 里手动打开调试选项「显示隐藏物品」时它才会重新出现。效果牌「强化拒止」不受影响，仍在创造栏内。（P0 两线：neoforge-1.21.1 + forge-1.20.1）

- **创造栏 / JEI 内的筹码改为按稀有度排序**（2026-10-25）：五个流派分组与其先后顺序**保持不变**（**星光 → 治愈 → 标记 → 充能 → 无流派**），只调整**组内顺序** —— 改为**按稀有度升序（稀有 → 史诗 → 传奇）**，同档筹码沿用原有相对顺序。筹码本体与分档未动（仍是 67 个筹码，没有增删、没有改档）。（P0 两线：neoforge-1.21.1 + forge-1.20.1）















### 内容与平衡性调整

- **玩家初始防御力改为 2（1 面盾），原为 4。** 初始攻击力不变，仍取原版攻击伤害属性（空手为 1）。

- **诡异骰子不再缩短立牌主动冷却。** 保留低点数权重（1-3 由 50% 提升到 75%）与主动技能结束后恢复的 5 点生命值。（2026-10-28：残留的「把冷却减半」代码已在两条 P0 线全部删除，实机戴诡异骰子读到的主动冷却仍为 3600 tick / 180 秒，行为不变。）

- **卡牌栏格数改回按骰子品质决定、与星级无关**（2026-10-28 用户裁决，两条 P0 线同改）：此前「格数只由星级决定」的口径作废 —— 基础骰 **4** 格、黄金 / 玻璃 **8**、钻石 **10**、下界合金 **12**、绿宝石 **10**、黑曜石 **10**、下界岩 **8**、诡异 **10**、绯红 **12**、紫晶 **10**、末影 **12**、下界之星 **12**。升星现在**只**抬费用上限（下界之星骰本就是最高档），因此升星既不会收走、也不会额外开出卡牌格。中 / 英 / 日三语 tooltip 与帕秋莉手册骰子页已同步改为这一口径。

- **筹码经济调整**：① 新增筹码配方总开关 `enable_chip_recipes`（默认**关闭**，配置项）；关闭时创造栏隐藏再生试剂/导电线材/星币尘/标记涂料四种合成材料（空白筹码仍显示）。【2026-10-18 订正：这四种材料已解绑该开关，创造栏与 JEI 始终显示；筹码本身也始终显示】② 空白筹码战利品箱概率 3%→1%（埋藏宝藏仍 100%）。③ 筹码商店购买后进入 5:00 冷却；冷却中右键空白筹码可将空白筹码投入商店——立即解除冷却并 +1 次重抽，每 2:00 限一枚。④ 卡牌堆叠 64→16（含战斗牌：同步修正 `CardItem` 满耐久堆叠覆写里残留的硬编码 64，实机验证后补齐）。⑤ 看板娘立牌被动「换牌」阈值 25→100。
- **事件抽奖盒改为售卖机**：右键事件抽奖盒可花 5 星币购买一张事件抽奖牌（每 5:00 限购一次；余额不足或冷却中通过 ActionBar 红字拒绝）。事件抽取机/抽事件券更名为事件抽奖盒/事件抽奖牌；卡牌商店、筹码商店、事件抽奖盒三个方块改为不可堆叠。

- **筹码商店合成配方调整**：改为 `金锭·星盘·金锭 / 磨制黑石砖块·空白筹码·磨制黑石砖块 / 磨制黑石砖块·磨制黑石砖块·磨制黑石砖块`（3×3 有序）。

- **卡牌商店与筹码商店的破坏粒子改用主体材质**：破坏这两个方块时飞出的碎片不再混入收银机、屏幕等杂色——卡牌商店只显示木纹与白色大理石，筹码商店只显示黑色石料与金色。
- **筹码商店满包购买改为「照常成交」**（2026-10-13，两条 P0 线同改）：物品栏 36 格**没有空位**时购买不再被拒绝 —— 扣款、购买次数 +1、候选重抽与关店一律照常，装不下的那枚筹码**掉落在玩家脚边**，并补一条「物品栏已满，筹码已掉落在地上」的提示。⚠️ **创造模式遵循原版默认规则**：满包时新筹码被原版 `add` **吞掉**（不掉落、无提示）；只有**非创造模式（含旁观）**满包才会弹出掉落。
- **「事件抽奖盒」更名为「抽奖盒」并更换新贴图**（2026-10-13，两条 P0 线同改）：方块名由「事件抽奖盒」改为「**抽奖盒**」（英文 Lottery Box / 日文 抽選ボックス），方块贴图换成新的 `event_drawer.png`（源素材 `models/eventblock.bbmodel`）；售卖机机制（5 星币、每 5:00 限购一次）不变。
- **抽奖盒新增合成配方**（2026-10-15，两条 P0 线同改）：`星盘·星币·星盘 / 星币·钻石骰子·星币 / 星盘·星币·星盘`（3×3 有序合成，产出 1 个抽奖盒）；手册条目补上合成页，三语正文由「尚无合成配方」改为说明配方材料。
- **「事件抽奖牌」更名为「奇怪的问号」并更换新图标**（2026-10-13，两条 P0 线同改）：物品名由「事件抽奖牌」改为「**奇怪的问号**」（英文 Strange Question Mark / 日文 奇妙なハテナ），物品图标换成新素材；使用后仍从事件池随机抽取一条事件（生存模式消耗 1 张）。
- **卡牌商店：买牌 / 星光兑换不再锁住转账**（2026-10-26 用户裁决，两条 P0 线同改）：此前「本轮换架周期」与「转账锁」共用一个计时器，而周期可由**买牌**开启（买牌不限次数）⇒ 只要买过一张牌，中键转账就被一并锁到本轮结束，与实际玩法预期不符。现在两者拆成独立状态：换架周期只决定沙漏与星光兑换；**转账锁只由「本轮真的转过账」触发**（新增玩家级标记 `shop_transfer_used`，随菜单第 10 个 DataSlot 同步，到点换架或本轮重新开启时清零）。⇒ 买牌之后仍可正常转账；同一轮内转账成功过一次后，才锁到本轮剩余时间结束。

#### 伤害与结算

- **伤害跳字改为「最终值」并按伤害类型分色**（2026-09-26 用户需求）：不论近战伤害、法术伤害还是技能伤害，
  跳出的数字一律为**本次实际扣掉的生命值**（伤害管线的终值，已计入护甲、抗性、吸收等全部修正），
  不再显示结算前的中间值。颜色分**红 / 绿**两组：**攻击力与伤害加成**（含溅射、范围波及与反击）统一为
  **红色**；**法术伤害与技能伤害**统一为**绿色**（电击手套等原本单独配色的来源也一并归绿）。同一 tick 内
  对同一目标、同一色组的多次伤害**合并为一条总值**，不再互相覆盖。跳字**只发给造成这次伤害的玩家本人**（2026-10-08 用户裁决）：服务端不再向追踪受击者的客户端广播，其他玩家看不到你打出的伤害数值；收件人取伤害源里归属的玩家，伤害源没有玩家时（例如生物攻击玩家）则发给作为当事人的受击者本人。
- **符卡-祸的伤害类型改为法术伤害**（2026-10-04 用户裁决）：对目标的伤害由「真伤」改为
  `astral_dice:card_spell`（与活体书页同一条链）⇒ 会完整跑法伤修饰器（忍术飞镖 / 贯穿之铳 / 标记喷罐 /
  魔法箭袋等）。⚠️ 持有代价「厄运」的每 2:00 周期伤害**保持真伤不变**（那是持有者自身的有害代价，
  不属于本牌对目标的伤害）。

- **七咒伤害倍率重新以正确的基准取比值**（Forge 1.20.1；神秘遗物复测中发现，2026-10-28）：神秘遗物给受咒者的倍率，此前是拿**原版按难度缩放之前**的伤害做的基准（简单 `伤害 / 2 + 1`、困难 `x1.5`），所以在简单难度下命令 10 点落地是 6，2.0 倍的七咒被算成 1.2 倍；同样的问题在困难难度下会反过来膨胀成 3.0 倍。现在基准改取自 `LivingHurtEvent`（已过难度缩放、未过模组倍率），比值重新等于模组真实倍率：简单难度下机制日志读数为 `original=6.0 / current=12.0 / ratio=2.0`，落地伤害正好是骰战终值的两倍（pre 6.0 / 7.0 / 4.0 对应落地 12.0 / 14.0 / 8.0）。NeoForge 1.21.1 无需改动 —— 其 `LivingIncomingDamageEvent` 本就在难度缩放之后派发。
- **七咒倍率新增机器可读的证据链**：两条日志（捕获点 `AP_CURSE_RATIO`、应用点 `AP_CURSE_APPLY:channel=player|mob`）**仅在比值大于 1.0 时输出**，正常游玩零噪声，可在 `latest.log` 里复核整条链路。
#### 攻防与结算

- **防御力公式按「玩家 / 生物」分离，并移除护甲 20 点硬上限**（2026-09-26 用户需求；
  系数曲线于 2026-09-26 用户裁决时再校准）：
  - 玩家：`防御力 = 2 + 护甲值×0.30 + 0.85×盔甲韧性`（基数 4 → 2 依 2026-10-21 用户裁决下调）；
  - 生物：`防御力 = 初始防御力 + 护甲值×0.40 + 1.0×盔甲韧性`，**最终向下取整**；
  - 生物初始防御力：**敌对生物 0**，中立 / 被动 / 友好生物一律 **0**；
  - 本项与下一条「原版修饰器接入」同批把系数曲线再校准：**抬基数 + 凹斜率**（原先两侧共用的「护甲值÷2」除数已取消），
    让前期难度与后期数值都不再那么极端。
  - 此前对所有目标一律生效的 `min(护甲值, 20)` 上限，**两侧都去掉**；
  - 护甲值一律取**属性终值**（`getArmorValue()`）⇒ 状态效果与其它模组（如「七咒之戒」）对护甲的修饰**先**生效，
    本模组**不再二次换算**，确保其它模组的效果始终有效（最大模组兼容性）。原版影响护甲的状态效果按**等量置换**
    处理：先按其原本方式改完护甲值，再进入本模组的防御力换算。

- **防御力点数与护甲值恢复 1:1 折算（单位口径修正）**（2026-10-25 用户裁决；属平衡性红线 —— 旧折算使牌面与手册写的数值失真）：
  此前所有「防御力 +X」的来源都按 `X × 2.0` 加护甲，经 0.30 / 0.40 系数后只兑现 **0.6X**（玩家）/ **0.8X**（怪物）。
  P0 两线折算点现已统一走唯一入口 `DiceCombatModifiers#armorValueForDefensePoints(points, side)` = `点数 ÷ 系数`
  （**玩家 1 点 ≈ 3.33 护甲、怪物 2.5 护甲**），因此 **+X 防御力 = 实得 +X 防御力**：摩托头盔（+2 / +4 / +8）、
  黑曜石骰（固定 +10 护甲 = +3 防御力）、多萝西暖意每层 +1 防御力、Jill 每张防御牌给目标 +2 防御力、
  雷暴将至事件的生物护甲（按生物系数 +2 防御力）。骰战结算与 `defensePowerOf` 走同一折算（取整带 1e-6 浮点尘埃容差，
  避免 3 点被读成 2 点），多萝西「把当前防御力换成攻击力」改为经同一入口的反函数 `defensePointsForArmor` 读回，
  「当前防御力」同样是 1:1。**实际强度变化：玩家侧防御力加成是本版此前的 ×1.667**（怪物侧 ×1.25），公式其余部分未动。
  守门：`python tools/verify_defense_unit_parity.py`（D1–D8，任一回归即非零退出）。
- **防御力取整不再吞点**（2026-10-25 双版本实机暴露后修正）：护甲值一律取 `Attributes.ARMOR` 的 **double 终值**（新单一入口 `DiceCombatModifiers#effectiveArmorPoints`），不再经 `LivingEntity#getArmorValue()` 的向下取整 —— 此前 26.6667 护甲被截成 26，「防御力 +8」只兑现 **+7**（恰好整数的 +3 / +4 无感）。骰战两处结算与贯穿之铳的取甲同批改用该入口，保证「显示 = 结算」。守门新增 D9：`combat/**` 与穿甲枪里 `getArmorValue()` 必须 0 处。

- **手册 / 指南的防御力示例改用真实基数 2**（纯文案，不改游戏行为）：《战斗骰点》条目三语（`en_us` / `zh_cn` / `ja_jp`）
  仍写「玩家 防御 = 4 + …」与「1 防御力 = 2 护甲值」，自基数改为 2、单位改为「1 ÷ 护甲系数」后即失真；现 12 份文件
  （各线 × 三语）统一为「2 + 护甲×0.30 + 0.85×盔甲韧性」与「1 防御力 = 1÷护甲系数 护甲值（玩家约 3.33、怪物 2.5）」。

- **生物获得初始攻击力，其近战攻击正式纳入骰战**（2026-09-26 用户需求；数值于 2026-09-26 用户裁决时再校准）：
  **敌对生物初始攻击力 4**、**中立生物 3**、被动 / 友好生物 **0**；生物的攻击力 = **初始攻击力 + 攻击力属性值 +
  手持武器附魔提供的伤害加成**。**不再**计入「本次伤害事件值」—— 该值在原版链路上已经过护甲、抗性、保护三重减免，
  计入它等于把这三项算了两次。

- **对骰成立 = 双方都装备骰子；任一方没有骰子时双方骰点恒为 0，但骰战公式仍然生效**（2026-09-26 用户需求，
  同日修订）：攻击方与防御方**各自**只看自己是否装备了骰子；**只要任一方没有骰子，双方骰点一律按 0 计算**
  （一方没有骰点，另一方也不得掷）。具体：
  - **玩家作为攻击方**：装备骰子时按原口径进入骰战（仍需处于骰神赐福生效时）；**未装备骰子时不再退回原版战斗** ——
    只要目标是骰战适用目标（敌对 / 中立 / 非同队玩家 / Boss 等）就**照常按骰战公式结算**，只是自身骰点为 0，
    防御方的骰点也一并归零；
  - **玩家作为防御方**：装备骰子即掷防御骰（**不再要求身上有「骰神赐福」**），战斗牌点数同时计入防御点；
    未装备骰子则不掷，对方的骰点同样归零；
  - **生物近战攻击玩家**：只要**玩家装备了骰子**即触发对骰（双方各掷 1d6）；玩家没有骰子时双方都不掷，
    但**仍按骰战公式**（而不是原版护甲减免公式）结算 —— 「不装骰子」并不等于回到原版难度。
  **「骰神赐福」仍然只能由玩家主动近战攻击触发** —— 生物攻击玩家、以及防御方掷骰，都不会触发它。
  最终伤害仍按原有口径「基础攻击力 − 基础防御力 + 骰战骰点 + 战斗牌加成」，且**防御点大于等于攻击点时按下限结算：
  `max(1, 攻击力 × 15%)`**（原先为固定 1 点）；玩家的伤害减免类效果（磨刀石、怪力侦探立牌等）
  在**最终伤害算完之后**再扣除，**允许扣到 0**。
  - **帕秋莉手册《战斗骰点》条目同步改写（三语）**：明确「未装备骰子也按骰战公式结算，但双方骰点一律按 0 计算」，
    并把防御公式更正为**按阵营分别计算**（玩家 `2 + 护甲×0.30 + 0.85×韧性`；怪物 `初始防御 + 护甲×0.40 + 1.0×韧性`，
    向下取整），同时补注伤害下限已由固定 1 点改为「攻击力 × 15%」。
  - **工程文档同步（不影响游戏行为）**：`AGENTS.md`「骰战闪避与防御规范」段与各线 `DiceCombatEvents` 注释
    按新口径重写（骰战适用条件、怪物防御骰仅攻击方有骰子时掷、两侧防御公式与「无 20 上限」）；
    `tools/balance_sim/` 仿真器与报告生成器补标「旧模型（重标定前）」过期提示（**未改模型常量**，
    以保留已提交报告的可复现性）。

- **战斗牌掷骰改为「单次掷取 + 点数越高越难命中」，「掷 2 次取最大值」取消**（2026-09-26 用户需求）：随机数
  战斗牌（攻击-中 / 大 / 特大、防御-中 / 大 / 特大、名刀·嘎呜切）改为**单次**掷骰，并按**点数越高概率越低**
  的递减权重取点：取值范围 `[下限, 上限]`，权重 `w = (2n - 1) - 偏移`（`n` = 取值范围长度、偏移为 0 基），
  即最低点权重 : 最高点权重 ≈ **2 : 1**，**中位数落在取值范围的一半附近**（1~3 → 2、1~6 → 3、1~10 → 5、
  1~20 → 9）。**满值命中率大幅下调**：1~3 由 55.6% → **25%**、1~6 由 30.6% → **11.8%**、1~10 由 19% →
  **6.9%**、1~20 由 9.8% → **3.4%**；对应期望值下调 **25%~32%**（1~10：7.15 → 4.93；1~20：13.82 → 9.37）
  —— 战斗牌提供的平均伤害不再显著偏高。
  - 名刀·嘎呜切「护法立牌爆发抬高下限」照常生效（下限抬升后仍走同一递减权重）。
  - **玻璃骰子 / 上班族立牌「真的生气了」的「本次点数取最大值」不受影响** —— 那条路仍直接取上限。
  - 卡牌 tooltip 与帕秋莉手册《战斗骰点》三语条目同步改写（去掉「取 2 次最大值」的表述）。
  - `tools/balance_sim/` 仿真器的卡牌点数模型同步重标定（`rand2of` → `decline`）。

- **防御牌耐久上限 10 → 150，扣减为「每次受到骰战攻击时装备的所有防御牌各扣 1 点」**（2026-09-26 用户需求）：防御类
  战斗牌（中 / 大 / 特级防御牌）耐久上限提高到 **150**；**每次受到一次骰战攻击**，卡牌栏中装备的**所有防御牌各扣
  1 点**，任一张扣到 0 即移除该牌并返还其费用。触发口径为**每一次**受骰战攻击（不按骰神赐福周期计数），旧的「每
  个骰神赐福周期一次、全部防御牌各扣 1」机制被替换。远程、法术、技能等**不触发骰战**的伤害**不消耗防御牌**。

- **原版伤害修饰器在骰战下正式生效**（2026-09-26 用户裁决）：骰战此前以自算值**整段覆盖**伤害，原版已算完的整条
  前置链被丢弃 ⇒ **锋利、暴击、攻击冷却、保护、抗性提升**在骰战下全部失效。本次把五项显式重建回来：
  - **锋利**（武器伤害附魔）：经原版附魔接口计入攻击力，与原版同源；
  - **暴击**：复刻原版触发条件（下落中、未着地、未攀爬、未入水、未失明、未骑乘、未疾跑），**×1.5 只作用于原版
    基础段** ⇒ 实测增益恰为 **+50%**，与原版完全一致；
  - **攻击冷却**：按原版 `0.2 + 蓄力²×0.8` 缩放基础段；
  - **保护**（附魔）与**抗性提升**（效果）：在骰战结算**之后**作为一个乘算因子生效 ⇒ 保护 IV 全套 **×0.36**、
    抗性提升 II **×0.6**，均与原版一致；该因子在**玩家→目标**与**生物→玩家**两条路径**都**生效，两侧对称；
  - **生物手持武器的附魔**同样计入其攻击力，不再被忽略（取代了原先计入的「本次伤害事件值」，见上方生物攻击力条目）。
  对照原版实测（4 万次采样）：锋利 V +42.9%（原版 +42.9%）、暴击 +50.1%（原版 +50.0%）、保护 IV 全套 −64.0%
  （原版 −64.0%）、抗性提升 II −40.0%（原版 −40.0%）。

#### 立牌与技能

- **「经商立牌」重写**（2026-10-08 用户裁决）——主动更名「**网络购物**」：**远程打开卡牌商店**界面
  （购买卡牌、星光兑换、向其他在线玩家转账星币全在界面内完成）；主动本身不施加任何效果 ⇒ 不再进入「生效中」
  锁定态，触发后**立即进入 120 秒玩家级冷却**（佩戴时；未佩戴按通用常量；与其它立牌同款冷却链：
  受充能上限与「诡异骰子」减半影响）。**被动「传奇商人」整条替换**为五条：
  ① 每次**进入商店时获得 1 星币**；② **自身与团队成员**的商店中可购买的**战斗牌数量 +1**；
  ③ **自身与团队成员**进入商店后**每张牌有 10% 概率降至 1 星币**；④ 转账后使**当前商店内第一张未降价的卡牌降至 1 星币**；
  ⑤ **星光兑换额外获得 50% 收入**（截断后不足 1 枚时至少 +1）。⚠️ **原被动「每 60 秒 +1 星光」与
  「触发骰神赐福时获得首次骰点 ×2 星光」已移除**；其中 ①④⑤ 只对**佩戴者本人**生效，②③ 对自身与团队成员生效。

- **「调酒师立牌」主动「调制人生」的治疗改为按效果牌张数叠加**（2026-10-25 用户裁决；2026-10-26 订正结算口径）：此前无论选中的效果牌
  有几张都只结算「固定 2 点」（3 张效果牌同样只是 2 点），与同一技能里「攻击牌 +2 攻/张、防御牌 +2 防/张」
  按张数叠加的口径不一致，属**计算错误**。现改为**每张效果牌 2 点**（1 张 2 点、3 张 6 点）。治疗**逐张各结算
  一次** `heal(2)`（3 张 = 3 次治疗 = 6 点），**不是**合并成一次 `heal(6)` —— 治疗事件按张数各触发一次，因此「温暖」
  （多萝西立牌）会按次数叠层（3 张 = +3 层），「赵赐福溢出」「治疗失效事件」等下游也各结算三次。
  三语 tooltip / 帕秋莉手册 / 玩家更新日志同步订正（P0 两线）。

- **「多萝西立牌」主动给队友的攻击力改为独立状态效果【交际花】**（2026-10-25 用户裁决）：此前队友那 **1 点**攻击力是
  瞬态属性修饰符（无图标、不出现在效果栏，且**由施放者的主动窗口统一回收** —— 越晚进圈的队友吃到的时长越短），
  现在改为新效果 `dorothy_socialite`（BENEFICIAL，**固定 1200t = 1:00**，图标 = 多萝西立牌贴图）：
  加成的唯一事实源是效果自带的 `ATTACK_DAMAGE +1` 属性修饰符（Neo `ADD_VALUE` / Forge `ADDITION` + UUID
  `d4b20452-7270-5185-ab1e-46ce1b3325ab`），**从获得时开始计时、与主动窗口解耦**（窗口结束不回收）；
  重复获得只把时长刷回满、不叠层。同时**删掉 10 秒触发节流**（每个友方玩家每窗口本就只能结算一次，
  多萝西自身依旧是可叠加的 +1/人）—— 涉及 `ModAttachments` 删除 `DOROTHY_PARTNERS` 节流表与 `dorothyPartnerUuids`、
  `tryTriggerDorothyPartner` 收敛为 `(player, uuid)` 两参。被动「每 10 秒回 2 血」不受影响。
  三语 tooltip / 帕秋莉手册 / 玩家更新日志同步订正（P0 两线）。

- **「调酒师立牌」被动「改变生活」撤回「全效果牌」例外**（2026-10-26 用户裁决）：三张卡牌同类型时**照常**获得迅捷 II（1:00，含三张全为效果牌的情况），混搭时照常各 +3 星币。此前「三张全为效果牌既不给迅捷也不给星币」的额外规则从未被要求过，现予撤回（P0 两线）。

#### 卡牌

- **四张伤害效果牌（对怪激光 / 对怪板砖 / 轨道炮 / 定向爆破）整体重做**（2026-10-04 用户裁决）：
  ① **增伤能力移除** —— 不再提供「使用后 1:00 内远程 / 魔法伤害 +4 / +6 / +8 / +5」，也不再附着到其它
  远程 / 魔法伤害上（修饰器骨架与效果注册保留，但 `isActive` 恒 false，便于日后恢复）；
  ② **改目标选择器** —— 主手手持即进入选择会话（目标口径与活体书页一致：敌对生物 ∪ 中立生物（宠物除外）
  ∪ 未驯服的可驯服生物，**不含玩家**），确认后对选中目标直接造成 **法术伤害**，数值 = 固定基础值
  （4 / 6 / 8 / 5）+ 效果牌伤害加成（忍者立牌「效果牌伤害增益」+ 书签）；**定向爆破**额外对选中目标
  周围 6 格内的其他目标同时造成**同样的伤害**；
  ③ **新增 FX，且伤害延迟到 FX 命中时点才生效** —— 对怪激光 = 延迟 0.5 秒后在目标头顶生成
  **红色激光线（无限高）**并射中目标、激光持续 1 秒；对怪板砖 = 向目标头顶上方投掷一块**红砖**
  （原版砖物品图标，0.5 格 ≈ 成年僵尸头部边长，悬停片刻后竖直砸落）并在命中处产生碎裂粒子；
  轨道炮 = 延迟 0.5 秒后在目标头顶生成**金色信标光束（无限高）**并射中目标、光束持续 1 秒、
  命中时产生发光飞溅粒子；定向爆破 = 延迟 0.5 秒后在目标处爆开。

- **各效果牌锁定范围（初始射程）改为逐牌独立**（2026-10-08 用户裁决）：每张牌显式声明自己的初始锁定范围，不再统一取前置库固定缺省值（16 格）
  （此前除活体书页 32 格外都按 16 格缺省值）：对怪激光 **32 格**、对怪板砖 **16 格**、轨道炮 **24 格**、定向爆破 **24 格**、
  活体书页 **32 格**、符卡-祸 **32 格**；**所有对友方使用的功能类效果牌统一 16 格**（狂暴、加急加快、奢华大餐、你有我有、符卡-福）。
  声明值同时决定客户端准星射线 / 半径高亮与服务端确认距离，牌面锁定多远就看到多远；服务端确认改为**只按会话半径**校验
  （不再取「16 格固定缺省值与会话半径的较大者」）—— 现有动作声明的半径均 ≥ 16 格，故对现有动作**行为等价**；它消除的是「将来该缺省值可配置、或新增声明小于 16 格的牌时服务端比客户端宽」的隐患，并让客户端 UX 与服务端确认同源。

#### 筹码与资源

- **「电击手套」筹码重做**（2026-10-05 用户裁决）：取消原「**本效果牌周期内**远程/魔法伤害一律扩散」的口径，改为
  **使用伤害效果牌时消耗 4 层充能，让这张牌本次造成的远程/魔法伤害同时命中目标 3 格范围内的其他目标** ——
  扩散严格绑定在**该次使用**上：期间其它来源的远程/魔法伤害（原版箭矢、其它模组的法术等）不再吃到扩散。
  对「**定向爆破**」：扩散**只从它命中的主目标计算一次**，与爆破自身的 6 格波及各自独立结算，**两者不再互相触发**（杜绝递归伤害）。
  **同一次用量内同一目标只会吃到一次扩散**：与爆破自身 6 格波及重叠的那一圈目标不再重复结算（扩散先落地，爆破只补 3 格以外的一圈），不再依赖原版无敌帧规则「碰巧」抵消。
- **「安全气囊」筹码追加能力**（2026-10-08 用户裁决）：无效化那次致命伤后，**对造成该伤害的施加者反击一次** ——
  与既有反击源（肉弹战车立牌「嘲讽」/ 枪匠立牌「破绽」）走同一条伤害链路（`DiceCombatEvents.injectCounterDamage`）：
  手持近战武器最高基础伤害（空手 1.0）+ 骰战攻击力加成链 + 已装备攻击牌掷骰，随后七咒减益，并可受「全力攻击」×1.5 修正。
  自伤与无归属来源（例如 `/kill` 的 `generic_kill`）一律不反击；无效化本身、6 层充能消耗、1:00 冷却等其余规则完全不变（两发布线同构）。
  **同批再追加一条能力（2026-10-15 用户裁决）：受到伤害时充能 +1（冷却 15 秒）** —— 挂点在伤害事件（任意来源，含环境伤害与自伤），冷却记在**独立附件**上，与保命冷却**各自计时、互不干扰**（保命冷却中照样攒充能；被自身无效化的那一击同样照常 +1）。
- **7 枚既有筹码的行为 / 数值调整**（2026-10-15 用户裁决；本批**两条 P0 线均已落地**（`neoforge-1.21.1` 与 `forge-1.20.1`），`neoforge-26.1.2` / `fabric-1.20.1` 待后续批次移植）：
  - **银行卡-用不完** —— 未加入任何队伍时，赐福结束后的发放范围由「全服在线玩家」收紧为**自身 32 格内**的玩家（自身恒在列）；已加入队伍时仍为同队在线玩家、不限半径。
  - **大碗炖肉** —— 未加入任何队伍时的目标集合明确为**自身 16 格内所有玩家**（判据改走队伍判定的统一入口，不再使用「未组队 ⇒ 全服在线玩家」的全服兜底）；已加入队伍时仍为同队在线玩家、按 16 格过滤。
  - **魔法箭袋** —— 返还的效果牌由「**第一张**使用的那张」改为「**本次使用的那张**」（每次使用都覆盖；冷却中不记录）；30 秒触发冷却不变。
  - **鹰眼瞄具** —— 对带标记目标的加成由「加攻击力」改为**额外攻击伤害**（标记层数 × 2，按独立伤害结算，与「手电筒-爆闪」同款）；加成数值与「攻击时对目标施加 1 层标记」均不变。
  - **跃迁引擎** —— 维度传送门 / Waystone 的共享冷却 **5:00 → 3:00**；末影珍珠与末影骰子瞬移仍无冷却。
  - **永动机** —— 触发骰神赐福时的补足档 **6 → 8**（不足 8 补至 8）；新增「**装备期间原版近战攻击冷却 -50%**」（以攻击速度 ×2 实现）；**同批修复一条副作用**：骰战按原版蓄力系数缩放攻击力，而攻速 ×2 会让**同一真实点击节奏**下的蓄力系数变大 ⇒ 连点时骰战攻击力被顺带抬高；现骰战取值时**排除本筹码的攻速贡献**，只挥得更快、不抬骰战攻击力（挥击速度本身照旧翻倍；装备与否，同一蓄力节奏的骰战攻击力系数完全一致）。
  - **书签** —— 伤害类效果牌伤害加成 **+1 → +2**。
  - （**深渊试剂** / **感测装置** / **安全气囊** 的对应调整已并入本版各自的条目。）

- **筹码「深渊试剂」名称统一**（2026-11-02，各线）：物品显示名、tooltip、图鉴与手册条目里的引用一律为「深渊试剂」（英 / 日：Abyss Reagent / 深淵試薬），不再沿用旧的组合写法。

#### 平台与兼容性

- **前置库 `starengine_lib` 升级到 `2.0.0-SNAPSHOT.3`**：本次新增的「生物四分类」与「攻防换算公式」下沉到前置库的
  `combat` 包（`TargetCategory` 四分类、`TargetBattleStats` 初始攻防查表、`CombatFormula` 纯函数公式、
  `DiceBattleResolver` 对骰与伤害合成），各线（1.21.1 / 1.20.1 / 26.1.2）共用同一份实现，避免各线公式各自漂移。
  库侧改动落在独立的 `next` 分支（发布线主分支当前为 `1.0.5`），本模组各线的 `starengine_lib_version` 同步升到
  `2.0.0-SNAPSHOT.3`。库仍按原有方式 **JarJar 内嵌**进产物，整合包里**不应**再单独放库 jar。这是
  **主版本跃迁**（`1.0.4` → `2.0.0`），符合库自身「改变既有语义必须升主版本」的约定 —— 本次把「护甲 20 点上限」
  从公式中移除，属于既有语义变更。`2.0.0-SNAPSHOT.2` 补齐本批其余内容并对数值再校准：**`VanillaMitigation`**
  （原版两条魔法减伤通道 —— 抗性提升效果与保护附魔 —— 的纯算术，在骰战结算后乘算）、重新校准的防御曲线
  （玩家基数 `2 → 4`、护甲系数 `0.5 → 0.30`、韧性系数 `1.4 → 0.85`；生物护甲系数 `0.5 → 0.40`、
  韧性系数 `1.125 → 1.0`、敌对初始防御 `2 → 0`、敌对初始攻击 `5 → 4`、中立初始攻击 `4 → 3`）以及伤害下限重载
  `DiceBattleResolver.resolve(攻击, 防御, 相对下限比例)`（`RELATIVE_FLOOR_RATIO = 0.15` ⇒ 下限为「攻击力 × 15%」
  而非固定 1 点）。**快照线内破坏性变更**：公开常量 `CombatFormula.ARMOR_DIVISOR` 已**删除** —— 原先两侧共用的
  统一除数改为两侧各自的系数。
  `2.0.0-SNAPSHOT.3` 在本轮反向同步中并入发布线 `1.0.5` 的改动（即上方「敌对目标」条目）：库侧
  `combat/HostileTargets` 新增私有谓词 `isAngerableTamedMount`（会被激怒且未驯服 ⇒ 计入敌对目标），
  **纯新增判定分支、不改既有语义**。

<!-- 内容与平衡性调整在此登记 -->

- **同步主线 `1.3.7` 批次的玩家可见改动**（2026-10-04 合并 `multi-main`）：医疗箱「重登 / 切维度」刷血封堵、
  立牌稀有度对齐、Modern UI 提示框边框兼容层、26.1.2 经济存储缺口结案、fabric 线追平等 —— 逐条见下方
  `## 1.3.7` / `## 1.3.6` 段。⚠️ 其中「神秘遗物」联动**仅在 `fabric-1.20.1` 与 `neoforge-26.1.2` 移除**
  （该两线不存在对应模组）；`neoforge-1.21.1` / `forge-1.20.1` 仍保留该联动。

- **村民交易价格整体上调**（2026-10-29 用户裁决，P0 两线）：筹码商人与卡牌交易员改用「等级下限 + 品质偏移」的新阶梯，两条线的下限分别设定 —— **筹码**按等级 L1→L5 为 **20 / 24-28 / 36 / 44-48 / 64** 绿宝石（原 2-3 / 3-6 / 6-9 / 9-14 / 14-20），**卡牌**为 **5-6 / 6-9 / 9-12 / 12-16 / 16-20**（原同为 2-3 / 3-6 / 6-9 / 9-14 / 14-20）；同一等级内稀有取下限、史诗取中点、传奇取上限。卡牌另由 MIN_EMERALD_PRICE = 5 兜底，筹码下限即 20；上限 64 取自原版绿宝石堆叠上限（MerchantOffer 对成交数量有硬 clamp）。⚠️ 老存档里已生成的村民沿用存档内缓存的报价，升级或重新认领工作方块后才刷新。

- **绿宝石骰子改为 1:1 折算星币，0.8 折扣移除**（2026-10-29 用户裁决，P0 两线）：佩戴绿宝石骰子时，村民报价里的绿宝石改为用**等量**星币支付（9 绿宝石 → 9 星币、1 → 1、64 → 64），此前按 floor(0.8 × 数量) 折算（9 → 7）。「1 绿宝石 → 1 星币」的兑换条目在佩戴时仍然隐藏。声望折扣与「英雄之息」仍是原版结算、仍会压低成交价，未加硬性成交下限。

- **「奇怪的问号」追加使用冷却**（2026-10-29，P0 两线）：在动画时间之外再追加 **10 秒**，合计 **238 tick**；冷却只在真正开始抽取事件时施加并消耗，被拒绝（动画窗内 / 事件池为空）时既不施加也不消耗。

### 已修复BUG

- **1.20.1 Fabric 新立牌提示框空白**：fabric 线的提示框处理只匹配 25 张立牌，其余各线匹配 32 张，因此后加的 alana / ame / deepseek / dorothy / jill / kangel / lingling 七张立牌此前只显示物品名，没有主动技能、被动技能与任何数值。现已全部补齐（含 KAngel 的粉丝计数与 Ame 的爱意层数计数），七张立牌的提示框均已恢复完整显示。

- **补齐 5 枚筹码的合成配方**：手电筒-爆闪、财运签、深渊试剂、无线输电杆、感测装置在 P0 两线均已有合成表（流派材料沿用既有充能 / 治愈 / 标记 / 星光口径）。

- **法伤加成改为并入同一次伤害结算，不再补一次独立真伤**（2026-10-27 用户裁决「必须改回单次结算」；P0 两线）：此前法伤加成是在伤害结算的 Pre 阶段**再补一次** `true_damage` 伤害，于是一次命中会走两遍「受击」—— 吸收钳制、筹码固定点数减伤（气囊 / 磨刀石 / 侦探 / 超天酱）、弱印记乘算、按次触发的受击被动、跳字与音效各算两次，第三方模组也会把它捕获成两次判定。现在加成并进**同一个伤害实例**、且落在**护甲之前**（1.21.1 挂 `LivingIncomingDamageEvent`、1.20.1 挂 `LivingHurtEvent`，均最高优先级），只结算一次，并与本体走完全相同的管线（护甲 / 抗性 / 保护 / 吸收 / 受击倍率 / 减伤）。**数值口径**：走 `astral_dice:card_spell` 的法伤（P0 全部法伤牌与技能）与改造前逐字相同（该源与旧的 `true_damage` 都不吃护甲），带保护 IV + 抗性 II / 抗性 IV 时仍是 0.216 / 0.072；但加成现在跟随**本次命中的本体源**——若本体源本身要吃护甲（近战 / 箭矢 / 部分第三方模组的法术类型），加成改为按同一护甲减免结算，相对旧实现偏低（护甲 20 / 韧性 8 约 ×0.30），这是「与本体同管道」的预期结果；连击时加成还可能随本体一起被无敌帧吞掉（旧加成源 `bypasses_cooldown`，必落地）；变的只是「不再重复结算」的那些环节。同批删掉随之失效的重入闸门，并新增双线移植基线 `docs/features/neo-to-forge-porting-mapping.md（已删除 2026-11-05）`。
- **法伤加成改为「绕过护甲、其余管道共享」+ AOE 命中也算攻击行为**（2026-10-27 用户裁决，P0 两线）：折叠为单次结算后，若本次命中的本体源本身要吃护甲（近战 / 箭矢 / 部分第三方模组的法术类型），加成也会跟着被削 —— 现改为在护甲之前做预补偿（求解使「护甲后总量 = 本体护甲后值 + 加成」的等价金额），加成因此**等效绕过护甲**，而抗性 / 保护 / 吸收 / 受击倍率仍只作用一次，数值与旧的独立真伤段一致；本体源本身绕过护甲时（本模组全部法伤牌与技能）直接相加、零开销。同批按裁决把「白泽赐福 / 降神倒计时启动」与「秘密侦探隐匿解除」提到 AOE 闸门之前 —— **AOE 波及的每个目标都算一次攻击行为**（反击链自算伤害仍整段早退），骰战结算仍只对主目标发生；连击时保持与本体同命（不加独立冷却穿透）。

- **怪力乱神立牌 +5 限定为骰战；所有反击出口按 1 刻去重**（2026-10-27 用户裁决，P0 两线）：立牌的「攻击被「强化拒止」吸附的目标 +5」此前对**任何**伤害生效（法伤、技能、远程、环境都吃），现收窄为**只在骰战结算里加** —— 删掉两线 `event/LinglingSignEvents.java` 里那条独立的 +5 伤害处理器，唯一落点收敛到骰战终值（`combat/DiceCombatEvents.java`），三语 tooltip 与手册同步改成「骰战攻击…」。同批修掉反击的重复结算：熊猫人嘲讽、匠人破绽闪避、鼠鼠护盾、安全气囊四条反击出口本来共用同一个出口，但那里只挡了「反击伤害自我递归」，同一次挥击若派发多段伤害事件（本模组的额外加伤、第三方多段攻击）就会反击多次 —— 现在按「攻击者 + 受害者」1 刻窗口去重（`combat/DeathTriggerGuard.java` 新增 `claimPair`），四条出口共享同一把锁，一次挥击只结算一次正确伤害。

- **1.20.1 的近战骰战不再无视鼠鼠护盾与黄心**（P1，forge-1.20.1）：1.20.1 的骰战在 `LivingDamageEvent` 阶段整段覆盖伤害值，而鼠鼠护盾（只挡「不超过剩余黄心」的单次伤害）挂在更早的 `LivingHurtEvent` 上 ⇒ 护盾等于没有、黄心被白扣、红心照样吃满。现在把「护盾钳制 + 黄心按最终值只扣一次」收进唯一出口 `settleDiceDamage`：受击前在 `LivingHurtEvent`（HIGHEST）先记下护盾与黄心余额，等骰战算出最终值后再一并结算，玩家攻击与「生物近战打玩家」两条路径都必须走它。同时补齐 1.20.1 生物近战路径**完全缺失**的「弱印记 ×1.10」，并把狂暴反噬改为不再响应 AOE 与法伤加成段（此前一次攻击可能反复反噬）。1.21.1 侧的护盾与弱印记本来就在正确阶段，只同步了反噬去重。  ⚠️ 2026-10-28 补修（批次 F：幻影吸收余额显式化）：此前「护盾与黄心余额」是沿事件链的隐式时间轴推算的 —— 窗口内一旦发生嵌套伤害（额外加伤、立牌溅射、狂暴反噬），那段伤害会被当成「已计入黄心」而整段丢弃；反过来，窗口内低优先级分支改写金额（筹码固定点数减伤 / 立牌 +5 / 弱印记）会让实际扣减量与真实余额对不上，气囊把伤害归零时黄心反而白涨。现在把黄心余额**显式登记**（弱键 + 游戏刻，跨 tick 自动失效），嵌套伤害一律按真实余额结算，并抽出 `phantomOf` / `withPhantomPeeled` / `compensateAbsorption` 三处统一口径；筹码减伤四条分支（气囊 / 磨刀石 / 侦探 / 超天酱）改为 try/finally 在分支结束后统一对账，立牌 +5 与弱印记同步对齐。

- **事件牌惩罚伤害改走正常伤害管线**（P0 两线）：「取长补短」的 −8 点此前用 `setHealth` 直接扣血，绕过护甲、抗性、保护、护盾、减伤与保命判定，甚至能把玩家扣到 0 血却不死；「世界崩塌」4 点与「问题投递」2 点则用无来源伤害，击杀不计归属、还会被 10 tick 受击无敌帧整段吞掉。三处现在统一走一个出口：伤害类型 `unreducible_damage`（不吃护甲 / 保护 / 抗性、穿透受击无敌帧，但在创造与重生无敌下仍然免疫），并带上触发者作为击杀归属。**副作用须知**：惩罚伤害从此真的能打死人（以前「0 血不死」的异常表现随之消失），且怪物会因此对触发者产生仇恨 **同日补充（P2-5）**：这两类惩罚伤害此前还会被算成「被敌对目标打了」——骰战反噬在 `unreducible_damage` 上重跑一次、事件牌惩罚在 PvP 里也算一次命中 ⇒ 同一次受击的立牌受击被动 / 缓冲盾 / 吸血鬼汲取会触发两遍。现已把 `unreducible_damage` 与 `card_cost` 从 `isHostileAttack` 的认定里排除（两线逐字对称）。。

- **骰子伤害类型现在穿透受击无敌帧**（P0 两线）：`astral_dice:dice_damage` 补进 `bypasses_cooldown` 标签 —— 此前「反击注入」与「绯红骰子掷 1 自伤」在刚刚受过伤的 10 tick 内会被无敌帧直接吞掉（与王之力当年改走 `card_cost` 是同一个原因）。

- **吸血鬼立牌的汲取回血量在两线统一为「实际掉血量的一半」**（P0 两线）：1.21.1 此前按「扣黄心之前的伤害值」算回血、1.20.1 按「扣完黄心后真正掉的血量」算，目标带黄心时两线回血不同；现统一到后者（最小回血 1 点不变）。  ⚠️ 2026-10-27 实机补修：回血基数进一步收紧为**骰战结算后的落地值**（`applied` / `landing`）—— 被护盾 / 黄心整段吃掉的攻击现在只回 1 点，此前按结算前的金额算会白送回血。


- **用远程 / 魔法伤害击杀「隐匿调查」目标会让「调查阶段」事件触发两次**（2026-10-27 用户报告）：伤害效果牌与法伤加成是**在伤害结算的 Pre 阶段额外补一次伤害**（`true_damage`，绕过无敌帧），当这笔补足的伤害正好打死目标时，平台会在**第一次** `LivingEntity#die()` 里就派发击杀事件（此时 `dead` 标记还没置位），外层那次伤害随后又让实体 `die()` 一次 ⇒ 同一只目标派发两次 `LivingDeathEvent`，「调查阶段」两次升阶（应为 +1 实际 +2）、事件卡与提示也各播两遍；近战不经过这条嵌套路径，所以此前只在远程 / 魔法击杀时出现。现在击杀钩子在**首次触发时即清空该目标的「隐匿调查」来源**（与「效果被移除时清空来源」同一语义），并对已取消的事件早退，保证一次死亡只结算一次。（P0 两线：neoforge-1.21.1 + forge-1.20.1）
- **智能手表筹码一次击杀发两张卡**（与「隐匿调查」同源，2026-10-27 用户报告）：法伤加成走独立真伤段时一次死亡会派发两次击杀事件，所有「击杀奖励」都跟着双发。现在击杀奖励统一按「实体 UUID + 频道」去重（同一游戏刻只认第一次派发），一次击杀只发一张卡；同一批把「怪力乱神」立牌的「被追踪目标 +5」也排除在真伤段之外，（⚠️ 2026-10-27 复核订正：那道闸门本就排除了嵌套的加成段，所以「一次命中 +10」并不成立 —— 折叠前后都是 +5 一次）。（P0 两线）

- **1.20.1 上「怪力乱神」立牌的「被吸附目标受到佩戴者伤害 +5」从未真正生效**：1.20.1 的骰战结算在最终伤害事件里**覆盖式**写入自算数值，原先挂在更早阶段（护甲之前）的那笔 +5 每次都被整段丢弃 —— 而该被动的前置正是「佩戴骰子 + 立牌」，骰战必然生效，所以这条被动在 1.20.1 等于不存在。现在改挂到最终伤害阶段（排在骰战之后），实测「被追踪目标」比「未被追踪目标」多掉的血量中位数为 5 点。（forge-1.20.1）

- **近战骰战的七处口径缺陷一次修齐（以 1.20.1 侧为主）**（2026-10-27，P0 两线）：1.20.1 的玩家受击走的是 `Player#actuallyHurt`（覆写、不调 super），**没有**非玩家路径那次「事件后再扣一次黄心」的步骤，于是骰战写回的伤害会让玩家的黄心白涨（8 点黄心被 20 点伤害打中后剩下 12 点）；同时，没有骰子但攻击「骰神赐福」合法目标时，虚弱印记的 +10% 会被乘两次（×1.21）；七咒的伤害倍率在生物近战路径上整段丢失；带额外加伤的骰战会让「每次受击」类被动触发两次；「怪力乱神」立牌的 +5 与筹码减伤、安全气囊挤在同一优先级里先后不定（气囊把伤害归零后仍会 +5）；「目标有标记 ⇒ +1」在生物近战路径缺失；修女被动「单次受击超过 10 点清空加成」读的是护甲之前的值，骰战下几乎永不触发。以上逐项修正后，两线都编译通过，尚未实机复验。  ⚠️ **实机走查后补修两处**（2026-10-27 22:1x）：① 修女被动「单次受击 >10 清空加成」的清理原先只写在**玩家攻击**路径，生物→玩家走另一条骰战分支（`resolveMobMeleeAttack`）直接结算 ⇒ 怪物打出 10 点以上伤害时加成不清（实机 22 点仍不清）；现移到两条路径共用的结算出口（新增 `applyAlanaBigHit`），按**落地红心量**判定。② 吸血鬼立牌的汲取回血基数改用结算后的落地值（见上一条）。  ⚠️ 2026-10-28 复核补修（N1 / N2 / N6）：修女被动改判为**落地量**（`landing = finalDmg - min(finalDmg, 吸收)`，即扣掉护甲与吸收之后真正掉的血量）；生物近战「目标有标记 ⇒ +1」的乘序上移到 `finalDmg *= victimFactor` **之前** —— 这一处**会改变数值**：生物打玩家时这 1 点会随同一伤害实例的倍率一起放大（例如末影骰子的雨中 / 水下 ×1.4）；同一 tick 对账「只纠上偏」增加「幻影量原封未动」前置校验 ⇒ 同一 tick 内的合法吸收增益不再被夹回。另删掉 `PaparaSignItem` 上已空注册的 `@EventBusSubscriber` 与未用 import，并订正两处 javadoc 与注释。

#### 界面与交互

- **攻击力条现在显示全部攻击力加成**（2026-10-25）：攻击修饰器链上有 23（1.21.1）/ 24（1.20.1）处**逐批复制粘贴**的客户端守卫，使客户端求值直接返回 ⇒ HUD 只反映 33 / 34 块修饰器里的 10 块——电流剑这类筹码在服务端明明生效，数字却始终不动。现改为客户端在**显式显示口径标记**（`DiceCombatContext.displaySnapshot`，只在客户端为显示而求值时置位；真实战斗在服务端构建上下文，恒为 false）下跑完整条链，「非显示用途不得在客户端求值」的规则保持不变。按裁决仍排除两项：**手持武器本身**（主手 + 副手，含附魔加伤，按属性修饰器逐项重算）与**骰战随机点数**（攻击卡修饰器在显示口径下不掷卡）。依赖真实目标的条件加成（秘密侦探「目标带标记 +3」、调查阶段对敌对 / Boss）只能显示「无目标」时的值。（P0 两线：neoforge-1.21.1 + forge-1.20.1）

- **修复「选卡界面」的卡框不可交互、死亡掉牌与会话残留**（2026-10-17 审查 P1/P2/P3）：
  ① 虚拟卡槽坐标是隐藏的 `-10000`，而屏幕的按下判定与松手落点只按原版槽位坐标命中 ⇒ **卡框永远点不到**，
  「拖动放入 / 拖动落空还原 / 双击取回 / 从卡框拖回物品栏」全部是死代码；现改为「物品栏槽位优先、卡框回落自绘命中区」，
  四条交互全部可达；② 死亡时玩家实体被直接替换、旧菜单不会被关闭 ⇒ 卡槽内卡牌丢失、未结算会话残留
  （重生后再次打开恒被拒「已有会话」）；现在死亡瞬间主动关闭界面，卡牌**掉落在死亡点**并清掉会话，
  掉线兜底不受影响；③ 1.20.1 的打开流程原先恒报告成功，现于打开后回读当前菜单判定，失败即回滚并记录
  `reject:reason=open_failed`（与 1.21.1 对齐）。

- **修复「选卡界面」拖回物品栏会与已占用格换位、打开异常会留下永久会话**（2026-10-17 第三轮小修）：
  ① 把卡从卡框拖回**已被其它物品占用**的物品栏格时，原版点击会落到交换分支、让两件物品**换位**；现在发包前
  先预判目标格，只在「空槽」或「同种且未满叠」时才发放置包，其余（不同物品 / 同种已满叠 / 不可放置）
  **不发包**、卡牌**原路还原**不丢失；② 打开界面的调用加了异常兜底：构造菜单或编码附加数据抛异常时
  清理会话并记录 `reject:reason=open_failed`，该玩家不会再被永久判成「已有会话」；③ 同步修正两处注释事实错误
  （`isAlive()` 的真实判据、1.20.1 的死亡事件只派发一次）与设计文档中的观众模式说明。

- **修复「卡牌交易员」与「筹码商人」的工作方块显示混同**（2026-10-23 用户报障）：两个职业原先都使用原版**共享**的「可认领工作方块」标签，于是按该标签枚举工作方块的第三方界面（如 Just Enough Professions 一类的职业查看模组）把两个职业的工作方块列成同一份 —— 面板上两张卡片右侧的方块图标完全相同。现在两个职业各用**专用标签**（`astral_dice:card_trader_job_site` / `astral_dice:chip_trader_job_site`），只收自己的方块；原版共享标签**仍然保留**，未就业村民照旧能发现并认领工作站，转职路径不变。（P0 两线：neoforge-1.21.1 + forge-1.20.1）

- **佩戴护法立牌时，商店货架上的「名刀·嘎呜切」换成减费版卡面**（2026-10-25）：护法立牌的被动把名刀的战斗费用从 4 点降到 3 点，而 64×64 卡面素材右下角画着费用点 ⇒ 原来货架一直显示 4 点。现在佩戴该立牌时改为绘制减费素材 `attack_card_meito_discount.png`；纯客户端只读（只读 Curios 双端同步缓存），素材缺失时自动回退原卡面。

#### 伤害与结算

- **修复超天酱立牌的两处 PvP 误判：「粉丝」标记与佩戴者指示器共用同一个状态**（2026-10-17）：此前佩戴者的「粉丝数」指示器与打在目标身上的「粉丝」标记是**同一个状态**，
  于是 ① 两个超天酱立牌佩戴者互殴时，攻击者身上的指示器会被当成「她是粉丝」⇒ 她打对方时**误减 1 点伤害**；
  ② 被对方标记成粉丝的超天酱佩戴者，自己的粉丝数一旦变化，指示器刷新（先移除再施加）就会把别人给她的标记**清掉**。
  现将两者拆成两个状态：**「粉丝」只表示目标标记**（是否粉丝与 −1 减伤的唯一判据），
  另立**「粉丝数」指示器**只显示佩戴者自己的粉丝数（等级 = 粉丝数，图标为原「粉丝」图标；金色描边版归目标标记 `kangel_fan`，见下方图标归属对调条）；
  卸下立牌只清自己的指示器，不再动别人给的目标标记。粉丝计数规则、跨死亡保留、卸下清零、一心同体与该被动的 −1 数值全部不变。
  判据：两名超天酱立牌佩戴者互殴时双方伤害都不再 −1；被标记的超天酱在粉丝数变化后标记仍在。

- **对调超天酱立牌两张效果图标的归属**（2026-10-17）：金色描边版改给**目标标记** `kangel_fan`（打在粉丝身上），
  **佩戴者自己的「粉丝数」指示器** `kangel_fan_indicator` 用回 `images/粉丝.png` 原版（逐字节复制）。
  效果 id、注册、语言键与全部行为不变，只换图标视觉归属 —— 此前指示器带金色描边、目标标记用原图，
  与「我是被标了粉丝 / 这是我的粉丝数」的直觉相反。两张图仍由 `tools/gen_kangel_fan_indicator_texture.py`
  确定性产出（`--check` 幂等），两 P0 线同名 PNG 逐字节一致。

- **修复「地雷女立牌」主动「感情过量摄入」自然到期时被结算多次的缺陷**（2026-10-17）：该效果到期本应只扣 **4** 层「爱」、
  「爱」上限 **+1**，实际却在连续 3 个游戏刻里各结算了一次（「爱」8 → 4 → 0、上限 20 → 21 → 22 → 23，多扣 8 层、多加 2 点上限）。
  原因：结算时会同时刷新「爱」的层数显示，而该刷新需要移除并重新施加「爱」效果 —— 此时玩家身上的效果表正被逐条清理，
  这一改动会打断当拍的清理且被游戏静默跳过，于是已到期的「感情过量摄入」留到下一拍再次到期，直到层数归 0、显示不再变化才停下。
  现改为**先登记、在同一游戏刻的服务端收尾阶段统一结算**，并按「这一次到期」去重 —— 无论到期事件因何被重复触发，
  一次自然到期都**只结算一次**；奶 / 命令清除 / 卸下立牌仍**不结算**，其余数值（每层攻防与最大生命、回血与移速、
  跨死亡保留、30 秒受击加层）全部不变。判据：主动施放后等待到期，读数恰为「爱 −4、上限 +1」各一次。
- **修复四张伤害效果牌的伤害偶尔少 1 点**（2026-10-08）：对怪激光 / 对怪板砖 / 轨道炮 / 定向爆破的伤害是**固定点数**
  （4 / 6 / 8 / 5），但它们此前会被「受击无敌帧」按差额削掉 —— 目标若在命中前 9 tick 内刚被**更小**的伤害打过
  （例如在太阳下每秒烧 1 点），这一击就只按「本次伤害 − 上一次更小的伤害」结算，于是板砖变成 5、激光变成 3。
  现改为与「真伤 / 技能伤害」等同口径：这四张牌**不再受受击无敌帧影响**，始终按其固定点数结算；
  活体书页与符卡-祸的法术伤害同样改为足额结算。同一发牌里「电击手套 3 格扩散」与「定向爆破 6 格波及」
  的重叠目标仍只结算一次（该保护早已改为显式登记，与本次无关）。
- **修复 Fabric 1.20.1 上四张伤害效果牌的 FX 时长减半**（2026-10-07，仅 Fabric 线）：本线的事件订阅清单里
  `DamageCardFxScheduler` 被**连续登记了两次**，而该线的事件总线（`LoaderBus#add`）不去重、同一事件每个服务端 tick
  只派发一次 ⇒ 该调度器**每 tick 执行两遍**，四张牌的 FX 时长与伤害落地时点一起减半（延迟 0.5 秒 → 0.25 秒、
  光束持续 1 秒 → 0.5 秒；伤害数值本身不变）。现删除重复的那一行，
  订阅清单 51 条类名全部唯一（另各线为注解式注册，从无此重复行）。
  判据：该事件总线对本类的监听器数为 1（修复前为 2），且四张牌的 FX 时长在冷启动后回到标称值。
- **伤害跳字的显示效果重做**（2026-09-26 用户需求）：跳字**不再跟随目标跳动**——位置在本次伤害结算的
  一刻由服务端固定并下发；仍保留向斜上方移出并淡出的效果，并在其上增加 **±30° 的随机扩散偏移**，
  多条跳字同时出现时不再完全重叠。

- **生物属性表缺少 `attack_damage` 时，其近战命中玩家会让服务端整段崩溃**（2026-11-02，各线，已修复）：读取攻击力前未判该属性是否存在，命中瞬间抛异常（日志表现为 `Ticking entity`）；现在先判存在性，缺失按 0 处理。

#### 平台与兼容性

- **修复 Forge 1.20.1 因前置库依赖缺少版本区间而完全无法启动**：1.20.1 的 `mods.toml` 里
  `starengine_lib` 依赖此前跟随「库前置只判存在」的裁决**省略了 `versionRange`**，但两侧加载器语义并不相同 ——
  Forge 侧 FML 取的是 `IModInfo.UNBOUNDED`，反编译确认它由 `MavenVersionAdapter.createFromVersionSpec("")`
  构造（静态初始化即 `ldc ""`）⇒ 生成的 `VersionRange` 的 **restriction 数为 0**，而 Maven 的
  `VersionRange#containsVersion()` 对**没有任何 restriction 的区间恒返回 false** ⇒ 这条 `mandatory=true`
  的依赖**永不可满足**，启动在 FML 依赖排序阶段直接硬失败：
  `Missing or unsupported mandatory dependencies: Mod ID: 'starengine_lib' … Expected range: ''`
  （NeoForge 两线省略该键走的是另一套默认，同批产物实测可正常启动 ⇒ 原口径**只对 NeoForge 成立**）。
  现已让 1.20.1 显式写 `versionRange="*"`：实测 Maven 把 `"*"` 解析为「单条、无上下界的 restriction」，
  `containsVersion()` 对任意版本均返回 true，语义恰为「只判存在」，且是常量、不随库版本漂移。
  判据：产物 `META-INF/mods.toml` 的库依赖带 `versionRange="*"`，且 1.20.1 客户端冷启动日志中不再出现
  `Missing or unsupported mandatory dependencies` / `Expected range`，模组正常加载。

- **修复 1.20.1 上「玉」(Jade) 的护甲行不显示防御力**：1.20.1 的 Jade 兼容 Mixin 把重定向处理器写成了
  `static`，而该线的 Mixin 是 **0.8.5**（由 Mixin Booster 提供）—— 0.8.5 在 `Injector#checkTargetForNode`
  末尾调用 `checkTargetModifiers(target, true)`，**要求处理器的 `static` 修饰符与被注入方法严格一致**；
  而被注入的 `EntityArmorProvider#appendTooltip` 是**实例方法**，于是类加载时抛
  `InvalidInjectionException: 'static' modifier of handler method does not match target`，整条 Mixin 被摘掉
  （该配置是 `required:false` ⇒ 只留一条 WARN，游戏照常启动、该功能静默失效）。现改为**非 static**，
  形参不变（Redirect 期望的形参由**被重定向调用自身**的字节码推导，与处理器是否 static 无关）。
  ⚠️ **neo 两线写 `static` 不受影响、写法保持不变**：它们用的是 Mixin **0.8.7**，同一处已改为
  `checkTargetModifiers(target, false)`，只拦「非 static 处理器打 static 方法」。判据：1.20.1 冷启动日志中
  `Mixin apply for mod` 计数为 0 且无 `InvalidInjectionException`。
- **补齐 Fabric 版「隐匿」状态效果的 HUD 图标**（2026-10-04）：该效果在 Fabric 版**已注册但缺贴图**
  （`textures/mob_effect/concealment.png` 未随移植带入）⇒ 玩家身上的「隐匿」图标显示为缺失贴图。
  现按另各线的同一份贴图**逐字节补齐**（sha1 `d099ddc7e9da`，224 字节）。守门 `scripts/verify/verify_effect_icons.py`
  由此 FAIL → PASS（各线 211 个效果图标 100% 覆盖）。

- **修复 26.1.2 线上「目标选择器」HUD 提示文字完全不可见**（2026-10-07，仅 26.1.2 线）：选中目标后，
  准星下方那条居中提示（目标名 · 距离 · 标签）在本线**一个字都不显示**，而且日志里没有任何报错。根因是
  26.1.2 的原版文本入口换成了 `GuiGraphicsExtractor#text(...)`，其方法体第一步就是
  `if (ARGB.alpha(color) != 0)` —— **alpha 为 0 时直接跳过、不提交任何文本、也不报错**；而该覆盖层用的
  三个高亮色（友方绿 `0x55FF55` / 敌对红 `0xFF5555` / 中立黄 `0xFFFF55`）都是**无 alpha 的 6 位 RGB**，
  alpha 恒为 `0x00`。1.20.1 与 1.21.1 有 `Font#adjustColor`（`(color & 0xFC000000) == 0 ⇒ color | 0xFF000000`
  这条「alpha 为 0 视为不透明」的旧口径），本版本已把它移除 ⇒ **另各线没有这个缺陷**。现改为显式 ARGB
  （`0xFF55FF55` / `0xFFFF5555` / `0xFFFFFF55`），RGB 视觉完全不变；另各线**故意不随改**（属「MC 版本 API
  语义差异」类平台差异，已登记到 `docs/compat-26.1.2-neoforge.md` §6.4）。同属该功能的框体描边
  （`TargetSelectionHighlighter`）只取 RGB 分量，行为不受影响。
  判据：选择会话激活且准星指向生物时，HUD 截图中该位置能检出符合上述色值的文字像素（修复前同场景为 0 像素）。
- **对齐 Forge 1.20.1 的 `AP_EVENT_FIRE` 机器行键名**（2026-10-13，仅 1.20.1 线）：该线事件派发日志的末字段写成了 `targets=`，与 1.21.1 蓝本 / NeoForge 线及测试契约的 `targetsFinal=` 不一致 ⇒ 1.20.1 的事件用例取不到该行判据。现改为 `targetsFinal=`，两线机器行逐字一致（玩家可见行为不变）。

- **Fabric 1.20.1 缺 6 张立牌的配方书解锁条目，且 misaki 立牌配方材料有误**（2026-11-02，已修复）：alana / ame / dorothy / jill / kangel / lingling 六张立牌此前在该线没有 `advancements/recipes/misc/*_sign.json`，配方只能在 JEI 与手册里查到、配方书里不出现；misaki 立牌的配方材料由 `golden_star_plate` 更正为 `star_plate`，与另各线一致。

#### 文案与手册

- **修复四张伤害效果牌 tooltip 的数值染色 + 「远程和魔法伤害提升」恒显示 0**（2026-10-04）：
  ① 伤害数值此前经 `Component.translatable(key, 值)` 传入 ⇒ 数值成为**继承父样式的兄弟组件**，
  行内 `§e` 覆盖不到它、数字显示为灰色；现改走 `tt(...)`（与活体书页同款写法）；
  ② 四张牌的增伤能力移除后，「远程和魔法伤害提升」汇总恒为 0 ⇒ 无加成时整行不再显示。
- **三张伤害效果牌 tooltip 的时长改用时间色；日文 tooltip 的数值不再重置行底色**（2026-10-06，各线同批）：
  ① **定向爆破** 的「延迟 0.5 秒后……」此前把时长画成**数值色（黄 §e）** ——
  tooltip 配色规则中黄色专用于数值、**时长用蓝 §9** —— 现三语一律改为蓝色
  （对怪激光 / 轨道炮 的同一处文案已随 2026-10-15 的说明精简整段撤下，见下方「三张伤害效果牌的说明精简」条）；
  ② **日文**侧 **绯红骰子（高点数）/ 黑曜石骰子（爆炸）/ 诡异骰子（低点数）** 的 tooltip 与
  **「以毒攻毒」** 效果描述，数值末尾写的是**回落码 §r**（会重置为白色）：日文语序把动词放在数值之后
  ⇒ 该段文字此前在本行底色（三张骰子为金 / 红，效果描述为灰）上显示为**白色**；现改为**该行自身颜色**，
  数值之后的文字保持本行配色 —— ② 只有 `ja_jp` 需要改动。

- **「对怪板砖」表现重做**：不再投掷拖着拖尾的**大号砖块**并走抛物线，改为向目标**头顶**投掷一块**红砖**
  （原版砖**物品**图标，边长 0.5 格 ≈ 成年僵尸头部大小），悬停约 3 tick 后**竖直自由落体**砸下、
  接触头顶时结算（伤害数值不变）；卡片手册与物品提示的说明同步更新（中 / 英）。

- **修复伤害效果牌命中时声音叠放**：命中瞬间不再同时播放两声通用命中音；活体书页、火牌等其它来源不受影响。
- **移除了暴露内部机制的说明文字**（2026-10-10）：攻击/防御牌提示框中的括号说明、手册中同类说明、以及「已售出」的悬停提示全部删除；按钮提示只保留按钮名称（如「转账」「星光兑换」）。
- **三张伤害效果牌的说明精简为「使用方式 + 法术伤害点数」**（2026-10-15 用户裁决，三语同批）：对怪激光 / 对怪板砖 /
  轨道炮的物品提示不再写延迟秒数、激光线颜色、光束持续时间与投掷物外观，只保留「瞄准敌对目标使用，对其造成 X 点法术伤害」；
  这些细节仍完整收录在本模组的图鉴条目里（图鉴定位为详细介绍）。定向爆破的提示含「6 格范围」信息，保持原样。
- **「深渊试剂」的说明去掉括注**（2026-10-15，三语同批）：物品提示与图鉴条目删去「（卸下时 -2）」「（黄心）」与
  「有效治疗量不足 1 时至少获得 2 点」等补充说明，只保留主干 —— 装备时治愈层数 +2、触发治愈回血时获得「有效治疗量 ×2」的
  伤害吸收（机制与数值完全不变，只是不再逐条列明）。
- **图鉴新增「战斗系统改动」条目**（2026-10-15）：第一章（基本介绍）新增一页，面向玩家汇总本次开发线的战斗改动 ——
  骰战伤害链（暴击只作用于基础段；武器附魔、骰点与卡牌都不吃暴击；受击方保护与抗性按比例减免）、攻击速度不再影响骰战攻击力、
  额外加伤通道、四大体系（星光 / 治愈 / 标记 / 充能）、闪避与反击口径，以及伤害跳字配色（红 = 攻击力与额外加伤，
  绿 = 法术与技能伤害）。中 / 英 / 日三语同步。
- **立牌英文 / 日文名改为官方 wiki 角色人名，不再中文职称机翻**（2026-10-26，P0 两线）：立牌 id 本就取自 Astral Party 角色名，英文名却曾是职称机翻（Secret Detective Sign / Cult Leader Sign / Bartender Sign / Sister Sign），日文名也混进中文职称（超天酱 / 地雷女 / 怪力乱神 / シスター / バーテンダー）⇒ 现统一为官方译名（`Bonnie Sign` / `Jill Sign` / … 与 `ボニーのスタンド` / `ジルのスタンド` / …；英文每线 58 处、日文每线 23 处，含 tooltip / 手册 / 提示文案里的散文指代）。中文侧（「秘密侦探立牌」等职称式）不变。命名权威表 `tools/sign_display_names.json`、拉取脚本 `tools/sign_names_from_wiki.py`、门禁 `tools/verify_sign_display_names.py`（规则见 `docs/agent/AGENTS-full.md`〈立牌 / 物品英日命名规则〉）。
- **立牌手册条目不再重复配方清单**（2026-10-26，P0 两线 × 三语）：7 个立牌（lingling / nardis / kangel / ame / sherry / hanna / megas）的手册正文此前重复写着「配方：…（xx 档）」，而每个条目本来就有独立的配方页 ⇒ 现已全部清掉（P0 三语 lang 里 `guide.entry.*` 的配方字样计数 = 0）。其中 nardis / sherry / hanna 三个条目的正文**只有这一句配方**，故整页撤下（条目页数 −1、对应 lang 键一并删除，P0 每线 1,062 → 1,059 键）；其余四个条目保留技能与效果描述，只摘除配方句。


- **tooltip 改为「只写做什么、不写怎么算」（保留黑箱）**（2026-10-26 用户裁决）：tooltip 只交代可执行的事实，不再解释结算次序、叠层口径、计时器与图标、层数上限与算术合计；单条不超过 4 行。首个清理对象 = 调酒师立牌主动「调制人生」的效果牌一行，由「每张使目标立即恢复 2 点生命（按张数叠加、每张各自结算为一次治疗…；三张均为效果牌时不给计时器与图标）」精简为 **「效果牌：目标恢复 2 点生命」**（中英日同步）。

- **手册不再重复写配方清单**（2026-10-26 用户裁决，P0 两线 × 三语）：立牌手册条目正文里的「配方：…」句已删（手册本身已有独立的配方页），本轮共 7 张立牌受此调整影响，技能与效果描述一字未动。
- **修复筹码 / 骰子 / 立牌提示框的槽位标题显示为原始键名**（2026-10-26，P0 两线 × 三语）：Curios 以 `curios.modifiers.<槽位>` 作为属性段标题键，本模组的三个自定义槽位一直没有对应翻译 ⇒ 装备带属性加成的筹码时，提示框里会原样显示 `curios.modifiers.chip`。现补齐 `curios.modifiers.chip` / `.dice` / `.stand` 三语（佩戴筹码时： / 佩戴骰子时： / 佩戴立牌时：），P0 每线键数 1,059 → 1,062。
- **修复多萝西立牌「主动技能」提示框中文文案被回退为旧文本**（2026-10-26，P0 两线）：撤回调酒师例外那批改动误改了同文件内的 `tooltip.astral_dice.sign.dorothy_active`，把「获得状态效果【交际花】：攻击力 +1（从获得时开始计算，与主动计时无关；重复获得只刷新时长）」换回了旧版描述 ⇒ 现恢复为正式文本，1.21.1 与 1.20.1 两条线的值逐字相同。
- **修复调酒师立牌「主动技能」提示框换行被写成字面 `\n`**（2026-10-26）：tooltip 精简改动把换行符二次转义，游戏内会显示成文本 `\n`；1.20.1 的中 / 英 / 日与 1.21.1 的英 / 日受影响（已上架的 1.5.0-rc.3 产物即此状态，见发布说明），现三语两线全部修正。

- **筹码手册条目改为说明「获取途径」**（2026-10-28，P0 两线 × 三语）：筹码条目原有的合成配方页指向默认不加载的配方（`enable_chip_recipes` 默认关闭），手册里因此对 **62 枚筹码**显示配方缺失。这些页改为「获取途径」说明（在筹码商店与筹码商人交易获得；服务器开启 `enable_chip_recipes` 后也可在工作台合成），另有 5 个原本没有配方页的筹码条目补上同一说明。  同批（2026-10-28）把守门 `scripts/verify/verify_chip_acquisition.py` 的 **stale_page**（手册仍展示 crafting 页）与 **no_note**（手册未说明获取途径）由告警升为**致命项**，`no_page` 保持告警（本次裁决后属预期）；该守门同时接进 CI，步骤名 `Check chip acquisition gate (P0)`，只覆盖 P0 两线并做双版本对等性校验。

#### 输入与界面

- **筹码商店界面两处交互修正（2026-10-13）**：确认 / 刷新按钮的按下样式（push 贴图）现在只在**点击按下后**短暂显示，不再因鼠标指向（悬停）而切换；鼠标指向筹码图标时，图标上会叠加一层**灰色半透明高亮**（与卡牌商店、玩家转账界面的悬停指示一致）。
- **修复事件效果卡淡出后文字残留**：事件卡在缩小淡出结束后，卡名与计时文字仍会在原地残留约半秒才消失；现文字与卡面同步淡出，卡片消失时文字一同消失。

#### 物品、筹码与交易

- **修复筹码商店方块显示为紫黑缺失贴图**：此前方块模型（Blockbench 导出件）含原版不允许的 30° 旋转角，整个模型加载失败；现改为合法的 22.5°，方块在世界中与物品栏均正常显示（卡牌商店不受影响）。
- **修复筹码商店方块放置后屏幕背对玩家**：该模型的屏幕面做在方块南侧、与卡牌商店模型相反，导致四向放置时屏幕一律朝后；现修正朝向映射，任意朝向放置时屏幕均正对放置它的玩家。
- **修复卡牌商店方块放置后不随玩家朝向**：此前无论玩家面向哪里，放下的卡牌商店都朝北；现在放置时会面向放置它的玩家。
- **修复敲碎卡牌商店方块时碎裂粒子显示错误**：此前敲碎的粒子是紫黑色的缺失贴图；现在正确使用方块自身的贴图。
- **筹码商店补进斧类采掘标签**：筹码商店与卡牌商店同为木质方块，但只有卡牌商店在 `mineable/axe` 里，用斧头挖筹码商店并不比徒手快；现已补入（1.21.1 与 1.20.1 各按自己的标签目录），与卡牌商店一致。（P0 两线）
- **修复星光兑换的「基础值下限」缺陷：银行卡与星币锤提供的星光现均可兑换**（2026-10-24 用户裁决；P0 两线：neoforge-1.21.1 + forge-1.20.1）：此前银行卡-余额少 / 余额多把 +4 / +7 当作**装备期间常驻的基础值（下限）**，可兑换量被算成「当前星光 − 基础值」⇒ 星光最多只能被扣到下限、银行卡自带的 4 / 7 点**永远换不成星币**，卸下时的账本扣除还得绕开 `set()` 的下限抬升。现在改为**普通装备发放**：银行卡-余额少 / 余额多 / 用不完与星币锤装备时分别一次性发放 **4 / 7 / 3 / 5** 层星光（仍走装备会话闸门、按实际抬升量记账，卸下按账本严格扣除）；**全部普通星光都可兑换**，兑换按当前星光算出星币数后**按偶数扣除**（`星币数 × 2`，奇数余 1 点保留），**兑换成功后**再按当前佩戴的这四件物品数值之和补充星光（普通加算、**不写装备账本**、不申领闸门，上限 32）。判据：单独佩戴银行卡-余额多（星光 7）兑换全部 ⇒ 得 3 星币、星光 **7 → 8**；四件全戴（19）兑换后 **19 → 20**；星光不足 2 点时既不兑换也不补充。

- **全体事件期间大侦探的技能选择界面卡死**（2026-10-29 用户报障，P0 两线）：大侦探主动技能的「事件选择界面」与全体事件计时器彻底解绑 —— 事件动画或其它事件进行中也能照常打开选择界面，确认后立即生效，倒计时不再被事件闸门锁死；同批把事件闸门收窄为只拦物品使用，主动技能不再登记闸门。ESC 现在等于**取消技能**：关闭界面、不触发事件、不进入冷却（新增 C2S 取消包，服务端校验会话 token 后移除会话），此前按 ESC 没有任何反应。

- **事件动画播放期间的选择器统一拦截**（2026-10-29，P0 两线）：动画窗（38 tick）内，带目标选择器 / 选择界面的主动技能与效果牌一律被拒绝并提示「事件动画播放中，请稍后再试」（直达型立牌技能不受影响）；动画一开始还会**强制关闭**已打开的目标选择界面与事件选择界面（不触发、不结算；新增 S2C 关闭包让客户端立刻退出并放开鼠标），避免动画结束后弹窗、鼠标被残留状态抓住。

- **NeoForge 26.1.2 创造栏缺 2 张蛟龙立牌专属战斗牌**（2026-11-02，已修复）：`attack_card_bite`（撕咬）与 `attack_card_dragon_roar`（龙之咆哮）此前只能由蛟龙立牌技能发放、无法在创造栏取到；现已补齐条目。

### 平台差异与已知问题

- **NeoForge 26.1.2 上 Waystone（传送石碑）联动改为经 Balm 事件通道注册，已实机验证生效**（2026-11-02 修正本批先前的错误结论）：跃迁引擎与 Waystone 传送共用的跨维度传送标记现在在该平台正常安装，用传送石碑传送会照常按「Waystone 传送」结算 —— 同维度传送照常给跃迁引擎充能与迅捷，跨维度传送照常走 Waystone 路径，与 NeoForge 1.21.1 / Forge 1.20.1 / Fabric 1.20.1 各线一致（1.21.1 与本线实机均打 INFO `[Astral Dice] Waystone teleport integration enabled for 跃迁引擎.`）。
  为什么不能走 NeoForge 事件总线（实现差异记录，不是缺陷）：Waystones 26.1.2 的传送事件是 Balm 的 bound custom event（`net.blay09.mods.waystones.api.event.WaystoneTeleportEvent$Before/$Prepare/$After/$Complete`、`WaystoneTeleportEntityEvent$Post`，由 `Balmstrap.createBoundCustomEvent` 生成），其抽象父类链以 `java.lang.Object` 为直接父；NeoForge `bus-8.0.5` 的 `EventBus.validateAbstractChain(EventBus.java:301)` 对这种形状直接抛 `IllegalArgumentException: Abstract event class ... has a non-abstract superclass class java.lang.Object.` ⇒ 这些事件在 `NeoForge.EVENT_BUS` 上没有任何可用的注册路径。
  正确通道是这些事件类自带的 `public static final BidirectionalEventMapper<Consumer<X>> EVENT` 字段：`BidirectionalEventMapper` 实现 `net.blay09.mods.balm.platform.event.EventMapper`，其 `register(TCallback)` 才是 Balm 的注册入口。
  本版实现：`neoforge-26.1.2/src/main/java/com/merlinkitsune/astral_dice/event/WaystoneWarpCompat.java` 的 `registerWaystoneTeleportEvent`（`:161`）先经 `findBalmEventMapper`（`:180`，反射读静态 `EVENT` 字段并判定接口名）取到映射器，命中即调 `EventMapper.register(...)`（`:205` / `:223`），未命中才回退 `NeoForge.EVENT_BUS.addListener(...)`（`:169-172`）；`isPlatformUnregistrable`（`:127`）只在平台确实不可注册时把该失败降为 DEBUG。候选类链 `TELEPORT_PRE_EVENT_CANDIDATES`（`:49`）按 `$Pre` → `$Before` → `$Prepare` 探测；1.21.1 的 `$Pre` 没有该 `EVENT` 字段，仍走 `NeoForge.EVENT_BUS`（`WaystoneWarpCompat.java:92-94`），两代共用一份实现。
  实测证据：`run/26.1.2/prodgame/logs/latest.log:525`（NeoForge 26.1.2.109，构建 2,879,891 B / sha256 `0a069d24…a80fcd`）为 `[0211月2026 05:42:39.922] [modloading-worker-0/INFO] [com.merlinkitsune.astral_dice.event.WaystoneWarpCompat/]: [Astral Dice] Waystone teleport integration enabled for 跃迁引擎.`；本轮日志无 `Failed to register Waystone`、无 `not registrable`。

### 工程

- **26.1.2 实机验收用的是缩减排模组集**（仅工程记录，玩家无感）：本轮受测集 = **106 个模组**（含 `waystones-neoforge-26.1.2-26.1.2.16`、`rhino`、`better-advanced-tooltips`），**排除 `mru` 与 `sounds`**，原因是测试台的 NeoForge 为 **26.1.2.109**，而 `mru` 的 `neoforge.mods.toml` 要求 **≥ 26.1.2.114**，两者无法同台；`sounds` 与 `mru` 同源，一并排除。`astral_dice` 本体不受影响，但该平台上与这两件模组的共存性仍属未验证（见 `docs/porting/MAPPING-1.5.0.md` §6）。
  本轮用例 `RELEASE150-26.1.2` = **PASS**（25 条机器断言 + 2 条视觉断言），构建 2,879,891 B / sha256 `0a069d24…a80fcd`；Waystone 联动在该轮日志第 525 行为 INFO（见上一条）。

### 许可与授权

> 2026-10-23 用户裁决：Java 源代码许可协议由 MIT 改为 **GPL-3.0**，**1.3.7 及以前的版本仍保持 MIT**。

- **源代码改为 GPL-3.0-only**：从 **1.5.0** 起，Java 源码、Gradle 脚本、`tools/` 与 `scripts/` 下的工具、以及 `docs/` 下的文档按 [GNU 通用公共许可证第 3 版](LICENSE)（仅第 3 版）发布；每个已发布 jar 的源码就是本仓库对应 tag 上的那棵树。
- **1.3.7 及以前的版本仍为 MIT**：截至并包含 **1.3.7** 的全部发布（各线都算，含 `1.3.7-hotfix` 刷新版与 `1.3.7-alpha` / `1.3.7-beta` 预发布）继续按 MIT 许可，该授权不可撤回，MIT 原文见对应发布 tag（如 `1.3.7`）的 `LICENSE`。
- **游戏内资产仍为 CC BY-NC-SA 4.0**：贴图、模型、动画、粒子、GUI 贴图、字体、音效与手册正文不受 GPL 影响，沿用上一批的 CC BY-NC-SA 4.0 声明；配方 / 战利品 / 标签 / 世界生成 JSON 与 `lang/*.json` 随代码改为 GPL-3.0-only。
- 各线 `mod_license` 元数据同步改为 `GPL-3.0-only (code) / CC BY-NC-SA 4.0 (assets)`（含 `fabric.mod.json` 的 `license` 字段）。
- **不再单独提供 MIT 原文文件**：同日二次裁决要求删除 `LICENSE-MIT`，工作树里不再保留独立 MIT 文本；1.3.7 及以前的 MIT 授权不受影响，原文见对应发布 tag 的 `LICENSE`。
- **前置库 StarEngine 同步改为 GPL-3.0-only**：独立项目 [StarEngine](https://github.com/merlin-kitsune/StarEngine) 的源码同样改为 GPL-3.0（仅第 3 版），其 `1.0.0`–`1.0.12` 全部发布与已分发的 `1.1.0-pre.x` 构建仍为 MIT。

### 由 1.3.5-alpha.1 未发布开发线并入

> 2026-09-29 用户裁决：本线为**开发线** ⇒ 版本号起用 **`-alpha.x` 预发布后缀**（现为 `1.3.5-alpha.1`），
> 所依赖的前置库同步为 `1.0.5-alpha.2`（库基线退回 1.0.5；含 FTB Teams / OPAC 反射修复）。

#### 内容与平衡性调整（1.3.5-alpha.1）

- **效果牌冷却重做：与「效果本身时长」彻底分离，出牌即开始冷却**：此前只有**出牌数打满上限**才进入冷却，
  未打满的一轮要等**所有已出效果牌的效果全部结束**之后才补上一轮冷却 —— 冷却被效果时长拖着走，节奏不可控。
  现改为**只要出牌就开始冷却，且同一轮内每次出牌都会把冷却重置为 45 秒**（原 30 秒），
  即「最后一次出牌之后 45 秒」本轮结束、出牌数归零；出牌数打满不再单独判定，同样由该次出牌重置冷却。
  **效果时长不再锁住出牌**：冷却归零后即便效果仍在生效，也能立即开新一轮（原「效果待定」机制取消）。
  配套：拥有「充能」时效果牌冷却的封顶由 **20 秒改为 30 秒**。

- **治愈计时器与骰神赐福解绑，改为每 1:00 自动结算**：此前治愈层只在骰神赐福期间结算 —— 赐福一结束就既不衰减也不回血。
  现改为**完全独立的 1:00 计时器**：触发赐福时仍结算一次，此后每 1:00 自动结算一轮，与赐福无关 ——
  **先扣掉一半治愈层（向下取整）→ 由医疗箱补充其固定额度 → 结算后治愈层 > 0 则按「治愈层 ×2」回血并开始下一轮计时；归 0 则移除「治愈」效果**。
  「治愈」图标与赐福解绑：**只要治愈层 > 0 就显示**，指示器时长恒为**剩余的 1:00 倒计时**。
  医疗箱筹码说明精简为「**治愈层数 +1 / +3**」。

- **枪匠「弱点识破」与怪力侦探「推理时间」的衰减改为各自独立的 1 分钟计时器**：此前这两条被动都挂在「骰神赐福结束」上
  —— 每结束一次赐福扣 1 层，衰减节奏被赐福绑死。现改为**各自独立 1 分钟计时**：效果时长由「无限」改为 **1 分钟**，
  自然到期即**扣 1 层并重新计时**。⚠️ 界面上随之变化：这两个效果**不再是「无倒计时」的常驻图标，改为显示剩余时间**。

- **枪匠立牌主动 / 被动重写 + 神秘遗物联动两条「诅咒修正」**：主动「弱点反击」改为「指定一个目标，向其施加「破绽 (2:00)」：
  目标战斗骰点被锁定为 0，**只能对没有「破绽」的目标施加**」；被动改为「被施加「破绽」的目标攻击时会**闪避本次攻击并对其发起反击**」，
  每次触发闪避、反击、主动攻击带「破绽」的目标获得 1 层「弱点识破」（最多 4 层，每层攻击/防御 +1、骰点最低值 +1）。
  **新增联动**：佩戴七咒之戒并拥有「弱点识破」时 —— 修正第三诅咒：**移除护甲降低效果**；修正第六诅咒：**死亡时不再掉落灵魂水晶**。
  ⚠️ 本线联动的是**神秘遗物**（`enigmaticlegacy`，1.20.1 版），其护甲诅咒修饰器是**固定 UUID**（与另各线不同）；
  **不引用第三方内部类**（灵魂水晶计数走反射），未安装该模组时整段静默跳过。

- **合成配方调整 + 星币 / 星盘新增击杀掉落**：① **黄金星盘现为两条配方并存** ——「星盘×1 + 下界之星×1」（无序）与「星盘×3 + 星币×6」（有序）；
  ② **星币新增玩家击杀掉落**（每次 1 枚）：僵尸 / 僵尸猪灵 **1%**、末影人 / 猪灵 **3%**、猪灵蛮兵 **20%**（间接击杀如箭矢同样计入）；
  ③ **星盘扩展为分档击杀掉落**：凋灵 **5 个**、监守者 **3-5 个**、远古守卫者 **1-3 个**、恶魂 **1 个**、
  凋灵骷髅 / 守卫者 **5%**、其余怪物仍 **0.3%**（原先凋灵 / 监守者只掉 1 个，数量已按本次口径调整）。

- **立牌 / 筹码合成配方材料调整（16 件）**：立牌 5 件 —— 上班族立牌 凋灵骷髅头×2 → **黑色染色玻璃×2**、
  忍者立牌 回响碎片 → **紫水晶碎片**、骇客立牌 幽匿块×2 → **青色混凝土×2**、秘密侦探立牌 信标 → **末地水晶**、
  机械师立牌 信标×2 → **金锭×2**；筹码 11 件 —— 魔法箭袋 回响碎片 → **光灵箭**、高级外设 回响碎片 → **红石比较器**、
  永动机 下界之星 → **下界合金锭**、原初核心 回响碎片×2 → **下界合金锭×2** 且 龙首 → **龙息**、魔法秘典 回响碎片 → **末影之眼**、
  拳击手套-初级 海绵×3 → **白色羊毛×3**、速度轮滑-初级 蓝冰×2 → **冰×2**、肾上腺素-一般 下界之星 → **末影珍珠** 且 凋零玫瑰×2 → **灵魂沙×2**、
  会员推荐信 墨囊 → **书**、诅咒之剑 爆裂紫颂果×2 → **灵魂营火×2**、贯穿之铳 回响碎片×2 → **紫水晶碎片×2**。

- **教主立牌 tooltip 精简**：「降神」的 tooltip 与手册同源条目中**同批**删去两处多余注释
  ——「（不计入攻击力）」与「（近战或远程，须命中）」，只保留机制陈述本身。

#### BUG修复（1.3.5）

- **队友判定完全失效：同一队伍内仍能对己方玩家造成伤害、电磁炮仍会命中友方**：本模组原先的队友判定一律是**原版计分板队伍**，
  而整合包里的队伍并不一定走计分板（FTB Teams / Open Parties and Claims 各有独立数据），这类玩家的计分板队伍恒为 `null`
  ⇒ 队友判定**完全失效**。现新增统一入口 `combat/PartyRelations`（原版计分板 ∪ FTB Teams ∪ OPAC，含 OPAC 的**盟友队伍**），
  并把全模组约 30 处敌对判定与 5 处队友判定全部改为经它中转。
  ⚠️ **FTB Teams / OPAC 两个后端走反射接入**（`Class.forName` 惰性解析 + 模组存在性守卫，第三方缺席或改版时静默退回原版计分板，绝不崩溃）。
  2026-10-01 对这两个后端的**反射契约逐条核验并修正**：此前 FTB 分支取的 4 个访问器（`isManagerLoaded` / `getManager` /
  `isClientManagerLoaded` / `getClientManager`）声明在**嵌套接口** `FTBTeamsAPI$API` 上、外层类上没有，客户端入口
  `ClientTeamManager#getTeamForPlayer(Player)` 也**不存在**（真实为 `getKnownPlayer(UUID)`）⇒ 解析在第一处就抛异常，
  **整个 FTB 后端恒为未启用**（且只打一条 debug 日志，长期无人察觉）。现改为：访问器从嵌套接口解析、客户端走
  `getKnownPlayer(UUID)`、**同队改比 party 团队 id**（`Team#getId()` 对玩家队伍等于该玩家自己的 UUID，同一 party 的两名成员
  各不相同，必须用 `teamId`）、`hasTeam` 改判 **party / server team**（FTB 给每个玩家都建个人队伍，用「存在 Team 对象」
  会恒为真并堵死「未组队 ⇒ 友方作用于全服」的兜底）。**四态实测**（未装 / 装 FTB Teams / 再加 OPAC / 专用服务端）
  依次得到 `back_ftb=off→on→on→on`、`back_opac=off→off→on→on`，可直接由新增机器行 **`AP_FAB_PARTY`** 断言。
  同时修掉一处**绕过统一入口**的裸 `getTeam()`（大碗炖菜对宠物的治疗曾把 FTB / OPAC 队友的主人漏判为非友方）。
  ⇒ **装上 FTB Teams 或 OPAC 的整合包现在能真正生效**；本线三个整合包均未安装这两者，故**实际生效的仍是原版计分板口径**
  （与修复前一致，但不再有「无队伍 ⇒ 全服皆友方」的兜底扩散）。

- **第三方近战武器无法触发骰神赐福，现改为「黑名单」识别**：原判据是**白名单** —— 只有原版 `SwordItem` / `AxeItem` / `MaceItem` / `TridentItem`
  四种才被认作近战武器，而绝大多数模组的近战武器**不继承**这些原版类 ⇒ 拿着它们攻击时骰神赐福整类不触发。
  现反转为**黑名单**：只排除「空手 / 盾牌 / 工具（镐 / 锹 / 锄，**斧子保留**）/ 远程武器（弓 / 弩）/ 方块」，其余一律视为可触发的近战武器。
  判据只用品原版**物品标签**（`pickaxes` / `shovels` / `hoes`）与接口（`ProjectileWeaponItem` / `BlockItem`），不再引用 `SwordItem` / `DiggerItem` 类名。

- **生物反复喝奶自清效果导致服务端卡顿，现允许生物清除自身效果**：本模组有一条命名空间守卫会拦下本模组效果的一切外部移除
  （牛奶 / `/effect clear` 等）。而会靠「喝奶自清」处理异常状态的生物（如诡厄巫法的术士、原版女巫）移除被拦下
  ⇒ 效果永远清不掉 ⇒ AI **反复尝试喝奶**、服务端卡顿。现增加例外：**目标不是玩家时一律放行**；玩家侧口径不变。

- **「标记」不再防清理，玩家可以用牛奶清除**：标记的强度由**层数**承载，且它是施加给**目标**的减益，玩家有正当理由想清掉它
  ⇒ 现单独放行「标记」的外部移除（牛奶 / `/effect clear` 均可）。⚠️ 已知轻微残留：标记伴随的发光仍与标记同寿命，
  若批量清除时发光先被处理，发光会留到自然到期（≤60 秒）。

- **忍者立牌主动技能几乎无法释放，现改为「本轮出牌数上限未达 9 张即可释放」**：上一条冷却改版让**每次出牌都会启动冷却**，
  而忍者主动原有的第一条前置「效果牌冷却进行中 → 拒绝」在新口径下**几乎恒为真** ⇒ 主动技能形同锁死。
  现删除该闸门，**只要当前出牌轮的可出牌数上限还没到封顶 9 张就可以释放，直接 +1 次出牌机会**；另两条前置不变。
  随之下线提示文案 `msg.astral_dice.komachi_active_cooldown`（三语一并移除）。

#### 严重缺陷修复

- **正式环境启动崩溃（100% 进不去游戏）已修**：本模组依赖的前置库 `starengine_lib` 在初始化稀有度等级时
  **按字符串名反射原版字段**（`Rarity.color` / `Rarity.$VALUES`）。而 Fabric 的**开发环境与正式环境用的是两套映射** ——
  开发环境里字段确实叫 `color` / `$VALUES`，正式环境里被重命名为 `field_8908` / `field_8905`
  ⇒ 正式环境**启动期直接崩溃**（`NoSuchFieldException: color` → 入口点失败），玩家进不去游戏。
  已改为**按字段类型查找**（不依赖名字），开发与正式两套映射下都成立。
  ⚠️ 该缺陷**只在正式环境出现**：开发环境与既有全部自动化测试都跑在开发映射下，因此**全绿却不可用**。

- **进入世界 / 悬停界面时崩溃（与 Architectury 冲突）已修**：本模组给提示框（tooltip）边框染色的 mixin
  原先**直接改写原版 `TooltipRenderUtil` 里的三个颜色常量**，而 **Architectury API 改的正是同一批常量**。
  Mixin 对「改写常量」的注入是**排他**的 —— 同一处只能有一个生效；由于本模组先应用，Architectury 的注入
  被判为重复而跳过，其自身的前置断言随即失败并抛出致命错误 ⇒ **游戏崩溃**。
  现象很隐蔽：目标类只在**第一次渲染提示框**时才被加载，所以**能进主菜单、进世界或悬停界面时才崩**；
  而开发环境的模组列表里没有 Architectury，因此**开发侧一直测不出来**。
  已改为**包裹绘制调用**（而不是改写常量）—— 与「改写常量」的注入不再冲突，两者可**同时生效**。
  同时新增「**类预加载**」能力：可把这类「要等玩家交互才加载」的类提前到启动阶段加载，
  让此类缺陷在**启动期**就暴露（失败即抛出，不静默）。

- **未安装 Patchouli 时手册配方的解析报错已修**：手册配方产出的物品来自 Patchouli，而本整合包并未安装它
  ⇒ 启动日志留下一条「未知物品」的解析错误。现为该配方加上「**仅在安装 Patchouli 时加载**」的条件。
  ⚠️ 该配方只在**装了 Patchouli** 时才加载 ⇒ 未安装 Patchouli 时**拿不到《星之骰戏》手册**
  （这是预期行为，不是缺陷）；需要手册请安装 Patchouli。

- **饰品栏（Accessories）的槽位图标不显示已修**：安装 Accessories 时，饰品栏的槽位图标显示为**紫黑格 / 空白**。
  根因是图标的位置放错了：**Accessories 的槽位图标不是「按路径直接取图片」，而是从原版方块贴图集里取** ——
  只有放在 `assets/<模组>/textures/gui/slot/` 下的图才会被收录，而 Trinkets 是「按路径直接取图片」。
  本模组的图标原先只满足 Trinkets 的取法，于是**文件明明存在、Accessories 却找不到** ⇒ 显示不出来。
  现把图标放进两个通道都能取到的位置，并把槽位定义里的图标名同步改成图集里的名字
  ⇒ **Trinkets 与 Accessories 两种情况下图标都能正常显示**。
  ⚠️ 这类缺陷不报错、日志里也不一定有痕迹，只表现为画面上一格紫黑格，因此**同时加了静态检查与进游戏后的自检**
  （会检查「图标文件是否存在」**以及**「是否被贴图集收录」——本缺陷恰恰是「文件在、位置错」，只查前者查不出来）。

- **「手册每次进游戏都补发一本」已修**：玩家**每次重开游戏**都会在背包里多出一本《恋的规则书》，
  且**此前修过一次仍复发**（本次是**另一个原因**）。真正的根因与发放时机无关：
  本模组的**玩家持久化数据（附件）注册得太晚** —— 晚于「游戏读取玩家存档」这一步。
  存档里这些数据（含「是否已领过手册」的标记、治疗点数、立牌锁定与冷却、白泽赐福、教主降神、怪力侦探层数等
  **共 33 项**）在读取时因为「查不到这个数据项」而被**直接丢弃**（游戏认为它们从未存在过）。
  于是「已领过手册」的标记每次都读成「没领过」⇒ 每次登录补发一本；
  其余 32 项则是**每次重开游戏都丢失一次的战斗状态**。
  现把数据项注册提前到**模组加载的最开始**，确保它**早于玩家存档读取**。
  ⚠️ 这个缺陷**曾经修过一次**（2026-09-15，当时是死亡后重复发放），但**两次的原因完全不同**，
  所以「之前修过的老问题又出现了」不一定代表上次没修干净 —— 本次是靠**新增的诊断读数**（记录写入后立刻回读）
  才把方向从「发放逻辑写错了」纠正为「存进去的值根本读不出来」。
  ⚠️ 这类缺陷**不会崩溃、不会报错**，且单机测试世界的玩家数据少、更不容易被发现。

- **「王之力」的 8 点代价现在必定生效**：此前使用王之力时，**你自己应该受到的 8 点伤害经常完全不扣**（层数照加、血条不动）。
  根因是这份自伤走的伤害通道**没有登记「无视受击无敌帧」** ⇒ 只要你刚被怪打过（或连着用两张王之力），
  这 8 点就会被游戏当作「无敌帧内的更低伤害」**整段丢弃**（创造模式下更是整体免疫）。
  现改用独立的「**卡牌代价**」伤害通道并登记无视无敌帧 ⇒ 无敌帧内照常结算。
  ⚠️ 有意**不**让它无视护甲：这是一份「代价」而不是「真伤」，仍照旧受护甲、抗性与保护附魔减免 —— 与旧口径一致。

- **扫地机立牌的攻/防加成改为死亡后保留**：此前**死亡会让这两项加成被清零**（与护法立牌「死亡掉层」对齐的旧口径）。
  现在死亡不再抹掉它们 —— 与调查员 / 忍者 / 蛟龙 / 怪力侦探那几张立牌的累计值同一口径：
  **死亡重生后仍保留**，只有**主动卸下**立牌才会重置。

- **常驻状态效果现在统一显示为 ∞（无限）**：此前「魔法秘典出牌」计数带一个 8 分 20 秒的倒计时，
  而其余大部分常驻效果（充能、赋能以外的青之诅咒、狐光、真龙形态、厄运、推理时间、弱点识破、人偶制作/完成、
  隐匿调查等）虽然实际上永不到期，界面里却显示成**一个巨大的倒计时**（约三年半）。
  现全部统一为游戏原版的**真·无限时长** ⇒ 界面显示 **∞**。
  ⚠️ 这是**显示口径**的统一，不改变任何效果的强度或持续时间（它们本来就不该到期）。
  ⚠️ 连带修一处会让常驻效果「一施加就消失」的计时校正缺陷（它把「无限」误判成「已到期」）。

- **状态效果现在会显示「注释」**：本模组每个状态效果都写了说明文字（数值、时长、触发条件），
  但此前**游戏里完全没有通道把它显示出来** —— 悬停效果图标只能看到名字与剩余时长。
  现已在物品栏的效果面板里把说明追加到悬停提示中（仅在**确实写了说明**的效果上追加，其它模组与原版效果不受影响）。

#### 前置要求调整

- **饰品栏改为「二选一」：只装 Trinkets 或只装 Accessories 都能玩，两个都没装才拒绝启动**：
  此前 **Trinkets 是硬前置**（写在 `fabric.mod.json` 的 `depends` 里），于是只装 Accessories 的玩家会**直接无法启动**
  （加载器报 `HARD_DEP_NO_CANDIDATE … {depends trinkets @ [>=3.7.2]}`）。现直接把 Trinkets 从 `depends` 移入
  `recommends`，两个饰品栏模组都只作**推荐**，改由本模组在**启动最早期**自行判定：
  两者至少存在一个就正常放行；**两个都不存在时给出完整中文说明**（装哪一个、去哪装、两者有何区别、同时装也可以）。
  ⚠️ 为什么必须这么做：Fabric 的依赖声明是「**与**」语义，**没有「任选其一」的写法**
  ⇒ 「二选一」只能在运行时判定，声明式写法表达不了。
  ⚠️ 同时确立配套纪律：任何触碰饰品栏模组 API 的调用点都必须先过「该模组是否已安装」判定 ——
  否则缺失时玩家看到的是一个类加载失败堆栈，而不是一句人话。

#### 工程（不计入游戏内容）

- **新增「正式环境冒烟」验证**：此前所有验证都在开发映射下进行，测不到上面那类缺陷。现补一条在
  **真实整合包环境**启动一次的验证（判据：崩溃报告 / 入口点失败 / 到达主菜单）。同时把
  「**反射原版成员一律按类型/修饰符找，禁止按名字**」与「**发版前跑一次正式环境冒烟**」
  写进 `AGENTS.md` 的本线规则边界。

- **新增「固定玩家名」测试开关（`-PdevUsername=<名字>`）**：客户端测试默认每次都给一个**随机**玩家名，
  而离线模式下的玩家身份是由名字推算的 ⇒ **每次运行都是全新玩家、玩家数据互不相通** ——
  任何**跨会话**缺陷（重复发放、冷却残留、记忆标记读不出来）在开发环境里**根本不可能复现**，
  这正是上面「手册重复发放」长期隐藏的**结构性原因**。指定玩家名后，反复运行 = **同一玩家反复登录**，
  这类缺陷才第一次变得可测（本次两个缺陷的定位都依赖它）。

- **新增三条诊断读数（进入日志，便于玩家报障与自动断言）**：附件键注册数量（须早于玩家数据读取）、
  手册发放判定（含**写入后立刻回读**，用于区分「发放逻辑错」与「值读不出」）、以及饰品槽位图标自检
  （同时检查**文件是否存在**与**是否被贴图集收录**）。

- **资源守门新增第 8 项：槽位图标必须位于贴图集目录**（已做正 / 反向各一次验证，
  反向即「故意放回错误位置时该项必须报错」—— 一个对任何输入都通过的检查等于没有检查）。

## 1.3.7-hotfix

> 承接 1.3.7 的**补丁发布**（各线同批）。按发布规范，`-hotfix` 打到**同一个 `1.3.7` tag** 并**刷新该 Release**
> （不新建 tag/Release）；26.1.2 与 fabric 分别取 `-beta.2` / `-alpha.2`（独立预发布线，不占用正式线裸版本号）。

### 玩家可见变更

- **主动技能键不再参与「目标选择器」**（2026-10-05 用户裁决，各线）：持有「目标选择」类效果牌、选择会话
  进行中时，按主动技能键（默认 `J`）**照常触发立牌主动技能**，不再被当作「取消选择」（撤销 2026-10-03
  「按键收口」的 J 口径）。选择器的取消 / 收官改由 **右键**（只能对目标释放的牌 = 收起）、**下蹲 + 右键**、
  **ESC 菜单**与**超时**承担；「手持即选择」类会话仍以**移出主手**收官。
  ⚠️ 若正为「需要指定目标」的立牌技能选目标，此时再按主动技能键**静默无效** —— 由服务端
  `BaseSignItem#performSkill` 第 2 步拦下（防重复进入），属**刻意保留**语义。
- **修正「有黄心（吸收心）时 ActionBar 与物品名提示重叠」**（2026-10-05 用户实报；**仅两条 NeoForge 线**）：
  actionbar 位置原硬编码 `guiHeight - 68`（只等价于 `max(左,右状态条高) ≤ 59`）；一旦左侧被堆高
  （黄心 ≥ 3 行、或「护甲 + 黄心」等组合）或右侧变高，原版物品名**上抬**而本模组文本不动 ⇒ 压盖。
  现改为**复刻原版 `Gui#renderOverlayMessage` 规则**（`yShift = max(leftHeight, rightHeight) + (68 - 59)`、
  `y = guiHeight - max(yShift, 68)`）⇒ 随状态条一起上抬，与物品名恒保 9 px 间距。
  ⚠️ **`forge-1.20.1` / `fabric-1.20.1` 行为不变**：原版 1.20.1 无此机制（物品名与 actionbar 均为固定位置）
  ⇒ 属**平台差异**，已就地登记。

- **游戏大师立牌的三处提示括注清理**（2026-10-05 用户裁决，各线 × 三语）：状态指示器说明
  `effect.astral_dice.ren_shield.description` 删去**自相矛盾**的「（不显示图标）」（该效果在状态栏本就带图标）；
  立牌 tooltip `tooltip.astral_dice.sign.ren_active` 删去「（10 点吸收）」与「（不会影响红心）」两处括注；
  手册条目 `astral_dice.guide.entry.ren_sign.1` 删去句末「（不会影响红心）」（保留「5 黄心 = 10 点吸收」的换算说明）。
  只改文案，效果数值与玩法不变。

- **修正英文版「骇客立牌」tooltip 少写的「×2」**（2026-10-05，各线）：该立牌主动技能的实际效果是
  「消耗一张随机战斗牌，按**该牌费用 ×2** 提高攻击力（最低 +2），持续 2:00」（代码 `ACTIVE_BONUS_MULTIPLIER = 2`）
  —— 中文与日文版都写对了，英文版却一直写成「等于该牌费用的攻击力」，**少算了一倍**。现按中文原文补上「×2」。
  只改文案，效果数值与玩法不变。
### 工程
- **扩散伤害的递归防护加固（各线）**：`DiceCombatEvents` 的内部波及窗口由**布尔** `aoeProcessing`
  升级为**深度计数** `aoeDepth` + `beginAoe()/endAoe()`（闸门 `if (isInternalAoe() || counterDepth > 0) return;`
  不变）。根因：实测存在**嵌套**窗口（活体书页命中开窗 → 该伤害是 `astral_dice:card_spell`、命中法伤白名单
  ⇒ 进法伤链 → `onHit` 再开定向爆破/电击手套的窗），布尔下内层 `endAoe()` 会**提前清零外层守卫**；
  与既有 `counterDepth` 同构。同时给流星筹码（`ShootingStarManager`）的扩散补上窗口包裹。
  新增守门 `tools/verify_aoe_spread_invariants.py`（A1 窗口早退 / A2 旧布尔退役 / A3 开窗配对 /
  A4 扩散伤害不得用会重入法伤链或骰战的类型 / A5 `beginAoe()` 必须紧邻 `try`；五条反证均已实测有效）。


- **前置库 `starengine_lib` `1.0.11` → `1.0.12`**（四平台同号）：`client/ActionBarManager` 在
  `neoforge-1.21.1` / `neoforge-26.1.2` 改为读 `Gui.leftHeight` / `Gui.rightHeight`（NeoForge 已 patch 为
  `public`）；`forge-1.20.1` / `fabric-1.20.1` 保持固定 `guiHeight - 68`。消费方各线
  `starengine_lib_version` / `_version_range` 与 CI 的库 `ref` 同批同步（`4c65323`）。
- 各线 `client/KeyBindingSetup`：主动技能键分支删除 `TargetSelectionClient.isActive()` 判定与
  `logPrompt("j","cancel")` 调用，改为**无条件**转发；`TargetSelectionClient` / `TargetSelectCancelPayload` /
  `BaseSignItem` 的相关 javadoc 与注释同步改写。
- lang：`msg.astral_dice.target_select.prompt.hold.{no_target,no_target_self,rejected,valid}` ×
  **各线 × 三语**去掉「按 J 收起」措辞，统一为 fabric 线口径（各线三语自此全一致）。
- **移除** DEBUG 行 `key=j action=cancel`（该路径不再存在）。

- **守门 `tools/verify_firearm_detection.py` 判据同步**（发布前核查发现；**非源码问题**）：该守门把近战
  「显式纳入清单」的两口饕餮之锅写成**各线同构**硬判据，而 2026-10-04 的联动裁决已把
  `enigmaticlegacy:eldritch_pan` 从 `fabric-1.20.1` 与 `neoforge-26.1.2` 移除（该平台不存在此模组）
  ⇒ 该守门自 10-04 起**恒 FAIL**（判据滞后于裁决，源码本身一直正确）。现改为**平台期望矩阵**
  `PAN_EXPECT`：**缺期望项 = FAIL**、**非期望项出现 = note**（冗余无害项，未装该模组时恒 false）。
  已补负控反证：删 `forge-1.20.1` 项 ⇒ FAIL；给 `fabric-1.20.1` 加回 ⇒ note。

## 1.3.7

### 内容与平衡性调整

- **「可对他人使用」的治疗 / 功能效果牌改为可指定「非敌对生物」**（2026-10-03 用户裁决）：
  **狂暴**、**奢华大餐**、**加急加快**三张牌的目标选择器此前只能指定玩家，现可指定 **16 格内的
  非敌对生物** —— 玩家、已驯服的宠物（狼 / 猫 / 鹦鹉）、被动家畜、村民，以及**未驯服的狼 / 铁傀儡 /
  北极熊 / 蜜蜂等中立生物**。
  ⚠️ **只有原版敌对生物不可选**（僵尸 / 骷髅 / 掠夺者 / 末影人 / 猪灵 …）。⚠️ 仍可按下鼠标右键
  对自身使用。⚠️ 目标为生物时会**正常吃到效果**：主目标不再只从玩家列表里取，修复了「对生物使用
  整张牌空放」。
- **奢华大餐对亡灵生物改为造成伤害**（2026-10-03 用户裁决）：治疗类效果牌「奢华大餐」现在与
  **原版治疗药水**一致 —— 受治疗目标若是**亡灵生物**（僵尸 / 骷髅 / 凋灵 / 幻翼 等），改为对其造成
  **等量魔法伤害**而非治疗。⚠️ **与阵营无关**：已驯服的亡灵宠物、队伍里的亡灵玩家同样受伤。

- **近战武器判定改回「黑名单」**（2026-10-03 用户裁决）：骰神赐福（骰战）的「近战武器攻击」判定
  一度改为「按武器 / 工具物品标签的白名单」，但那个口径会把**不把自己的武器加进原版标签的第三方
  模组**（自带武器体系的那类）整类漏掉。现按用户裁决**回退为黑名单**：只排除
  **空手 / 盾牌 / 远程专用物品（弓 / 弩 / 弹弓）/ 方块 / 枪械类武器本体 / 非武器工具
  （剪刀 / 钓竿 / 打火石 / 刷子）**，其余一律计入 ——
  **包括全部挖掘工具（镐 / 锹 / 锄 / 斧）与各模组的武器**。⚠️ **同时具备近战与远程的武器不排除**（例：三叉戟）。
- **两口「饕餮之锅」改为可触发骰神赐福**（2026-10-03 用户裁决）：两个联动模组各有一口按武器使用的
  「锅」—— 前者**不在任何物品标签里**，后者**同时是可放置的方块**（会被「方块不算近战」那条排除）
  ⇒ 两者均已**点名纳入**，持其近战攻击照常触发骰神赐福。⚠️ 判定按**注册名**匹配，未安装对应模组的
  版本不受影响。
- **效果牌的可选中生物扩大到「未驯服的可驯服生物」**（2026-10-03 用户裁决）：活体书页与伤害效果牌
  （含符卡-祸）此前只能指定**敌对目标**（敌对生物 ∪ 中立生物，宠物除外）。现改用**效果牌专用口径**，
  在原有集合之上增加「**未驯服**的可驯服生物」——狼 / 猫 / 鹦鹉，以及无主的马 / 驴 / 骡 / 骆驼 / 羊驼。
  ⚠️ **已驯服的宠物与已被认领的坐骑仍不可选**；**村民 / 流浪商人一律排除**；⚠️ **立牌选择器
  （枪匠 / 大侦探 / 占星师…）与法伤判定等口径完全不变**。
- **枪械类武器本体不得用于近战砸击**（2026-10-03 用户裁决）：持有现代枪械 / 射击对战类、
  蒸汽朋克军火与转轮机枪类、近代战场模拟类武器，以及某大型联动模组**内置子模组**中的枪械时，
  一律不计为近战武器攻击。⚠️ 该联动模组**本体**的物品不整段排除（其本体既含枪械、也含整套近战
  武器），只有其中的枪械本体被点名。

- **事件效果改为「队伍 + 64 格」广播**（2026-10-03 用户裁决）：大侦探立牌主动抽到的随机事件效果、
  以及「隐匿调查」阶段事件（隐匿 + 调查增益），此前只作用于触发者（真相揭露阶段才额外覆盖队友，
  且必须先满足「附近有 boss」才有 32 格范围）。现统一为：触发者**已加入队伍** ⇒ 作用于**全体队友**
  ∪ 触发者 **64 格内**的其他玩家（其他队伍或无队伍的；队友不按距离重复判定）；触发者**无任何队伍**
  ⇒ 作用于**所有无队伍玩家** ∪ 触发者 **64 格内所有玩家**（范围内不再筛选无队伍）。事件触发的立牌
  被动（大侦探 +3 星币 / 调查员活体书页）同步按该目标集合发放。⚠️ 大侦探的**负面**结果（中毒 /
  凋灵 / 黑暗 / 虚弱 / 瞬间伤害等）同样按上述范围广播。
- **未装备充能筹码时隐藏充能状态图标**（2026-10-03 用户裁决）：玩家身上有充能状态、但饰品栏
  **没有**任何充能类筹码（飞行引擎 / 能量回收器 / 电流剑 / 高级外设 / 永动机 / 电流核心 / 电击手套 /
  安全气囊 / 电磁炮 / 原初核心，共 10 枚）时，HUD 不再显示「充能」图标；装备回任一充能筹码后立即恢复。
- **探天卫星改口径：「击杀返还随机效果牌」→「效果牌的目标选择距离 +50%」**（2026-10-03 用户裁决）：
  探天卫星筹码**不再**在「轨道炮生效期间以远程 / 魔法击杀敌方目标」时返还随机效果牌；改为**佩戴即生效的常驻
  加成** —— 手持任意**效果牌**时，其目标选择器的锁定范围 **+50%**（16 格 → 24 格）。⚠️ 只作用于**效果牌**，
  **立牌主动技能的选择器不受影响**；⚠️ 与调查员立牌主动的「书页射程」**相加**，合计上限 **64 格**。
- **调查员立牌主动追加「书页射程」**（2026-10-03 用户裁决）：调查员立牌（rin）的主动技能「活体书页」在原有
  的「获得 1～2 张活体书页」之外，**追加**一个 **2:00** 的状态「书页射程」—— 持有期间**活体书页的使用射程
  +50%**（32 格 → 48 格；若同时佩戴探天卫星筹码则 32 格 → **64 格**）。⚠️ 状态**可见**（HUD 图标 + 悬停说明），
  自然到期即消失；重复施放只**刷新时长**、不叠加倍率。⚠️ 主动技能原有的冷却节奏与「生效中」锁定口径**不变**
  （不进入锁定态 ⇒ 仍按原冷却重复施放以刷新状态）。
- **「撕咬」「龙之咆哮」的专属提示移到最下一行**（2026-10-04 用户裁决）：两张蛟龙立牌专属战斗牌的
  tooltip 此前把「专属战斗牌：仅限获得者使用」内联在**描述行末**（以 ` | ` 拼接），现改为与
  「命运的指引」「活体书页」等专属**效果牌**同款显示 —— 提示单独占**最下一行**，颜色为**深紫色**（`§5`）。
- **「星币锤」tooltip 精简**（2026-10-04 用户裁决）：移除两处括号注释 —— 星币袋拆分规则
  「（零散星币不足时自动拆开 1 个星币袋、每袋按 9 枚计、只扣走所需枚数、其余留在物品栏；无法安全拆袋时不消耗）」
  与加成上限「（加成上限 100）」，并在末尾追加「，最大提升100点伤害」。
- **立牌 / 卡牌 tooltip 文案与格式统一**（2026-10-04 用户裁决）：
  - **调查员立牌**：主动技能追加一行「若玩家物品栏中没有「活体书页」，则额外获得一张」；
    被动技能删除「（距离不超过 32 格或同队的佩戴者）」括注 —— 该被动已按**最新事件规则**改为
    **只要受到事件影响即可获得**活体书页，不再区分距离与队伍。
  - **护法立牌**：移除 tooltip 最下方「死亡时丢失所有「剑气」层数」一行。
  - 顺手统一两处格式：**复仇之戟**筹码的「当前攻击力 / 防御力」行不再使用值内前导换行
    （空行改由代码插入，视觉不变、与其它筹码一致）；**机械师立牌（轨道轰炸）** tooltip 去掉末尾句号
    （本模组 tooltip 单条结尾不带句号）。
- **两处 tooltip 空行按用户裁决去掉**（2026-10-04）：
  - **骇客立牌**：「攻击力 / 防御力」计数器**紧贴**被动技能描述 —— 该立牌不再走带前置空行的
    计数器通道（其余全部立牌**保持原样**）。
  - **全部卡牌**（攻击牌 / 防御牌 / 效果牌 / 专属战斗牌等共 26 个分支）：去掉 tooltip **顶部**的
   空行，物品名之后**直接**接费用行或描述行。
⚠️ 立牌 / 筹码 / 材料 / 骰子仍保留顶部空行。

- **Fabric 1.20.1 线补齐此前落后于发布线的三项玩家可见行为**（2026-10-04）：该线是**独立预发布**的移植线
  （产物带 `-alpha.N`，**不并入正式版 Release**），本次把三处已在本仓其它线生效的裁决同步过来：
  - **非武器工具不再算「近战武器攻击」**：拿着**剪刀 / 钓竿 / 打火石 / 刷子**打人时，不再触发骰神赐福
    （骰战）——与其它版本一致。
  - **白泽赐福 / 降神的倒计时改由「任意命中的攻击」启表**：**远程攻击（弓 / 弩 / 投掷物）命中**同样能启动
    2 分钟倒计时（此前该线只认近战）。
  - **客户端装了「现代化 UI」并开启「现代提示框」时，稀有度边框色不再失效**：此前本模组写下的档位色
    不会被绘制（边框退回其自带配色）；现由兼容层按档位写入其描边槽、该次渲染结束**立即还原**玩家配置。
    配置项 **`modernui_tooltip_frame_compat`**（默认开启）可关闭；未装现代化 UI 时该层完全空转。

### BUG修复

- **1.20.1 Forge 端的「对怪板砖」配方永远做不出来 —— 通用标签命名空间写错(`c:` 应为 `forge:`)**(2026-10-04 用户实报):
  Forge 1.20.1 的**通用标签命名空间是 `forge:`**(`c:` 是 NeoForge 1.21+ 与 Fabric 的社区标签体系),
  而该配方此前照搬了 NeoForge 侧的 `c:bricks` ⇒ **1.20.1 上不存在任何 `c:` 标签的提供者**,
  配方材料永远无法满足,**「对怪板砖」彻底无法合成**(其 `has_bricks` 解锁条件同样失效)。
  现改为 `forge:bricks`。⚠️ Forge 47.x 自带的砖标签是 `forge:ingots/brick` 与 `forge:ingots/nether_brick`
  **两条、没有汇总标签**,故本模组在 `data/forge/tags/items/bricks.json` **自建汇总标签**指向上述两条 ——
  语义与 NeoForge 的 `c:bricks`(= `c:bricks/normal` ∪ `c:bricks/nether`)**完全等价**(普通砖或下界砖皆可)。
  ⚠️ **只改 Forge 端**:NeoForge 两条线继续用其自带的 `c:bricks`,Fabric 线继续用其自建的 `c:bricks`。
- **常驻状态效果在 Forge 端仍显示超长倒计时(不是 ∞)—— 新增「历史常驻时长残留归一」**(2026-10-04 用户实报「充能效果指示器计时显示仍为超长数值」):
  1.3.4 起本模组的常驻效果(充能 / 人偶制作 / 人偶完成 / 狐光 / 真龙形态 / 厄运 / 精准打击 / 青之诅咒,
  以及美工刀、手电筒与 6 枚伤害筹码的「就位」指示器)一律改用原版**真·无限时长**
  (`INFINITE_DURATION` = `-1`,界面显示 **∞**),但那次只改了**施加点** —— **更早版本写进玩家存档的实例
  仍是 `Integer.MAX_VALUE` 的递减产物**(实测存档 `astral_dice:charge Duration=2147482289`
  ⇒ 物品栏效果面板显示 `29826:08:34` 而不是 `∞`)。这类残留**不会被任何既有路径修正**:
  计时守卫(`EffectTimerGuard`)把超长值一律当作「永续」直接跳过(**不登记** ⇒ 永远不会被校正),
  而各效果的施加点又只在玩家「重新获得 / 消耗 / 切换装备」时才走到。
  现新增**每秒一次**的归一:把**本模组**效果里时长 ≥ `Integer.MAX_VALUE / 2` 的实例改写为 `-1`
  (只改时长,层数 / 环境粒子 / 可见性 / 图标位原样保留 ⇒ 不改任何效果语义)。
  ⚠️ 判据刻意用**「超长阈值」而不是效果清单**:本模组合法的倒计时最大 24000 tick(`RenShieldManager` 的护盾 / 抗性刷新窗口;其余 ≤ 3600),与阈值相差约 4.6 个数量级
  ⇒ 不会误伤任何设计上的倒计时;双态效果(白泽赐福 / 降神 的「已启动」态 2400 tick)同样不受影响。
  ⚠️ 本批只落地**各线**(1.21.1 / 1.20.1 / 26.1.2),Fabric 线待后续批次同步。
- **装了 Modern UI（`现代化 UI`）并启用「现代提示框」后，本模组的稀有度边框色被整体丢弃 —— 新增客户端兼容层**（2026-10-04 用户实报「彩色边框不生效」）：
  Modern UI **不用 Mixin 改原版绘制**，而是订阅 `RenderTooltipEvent.Pre` —— 高优先级处理器自己画完整个提示框、
  低优先级处理器再把原版渲染取消 ⇒ 本模组写进 `RenderTooltipEvent.Color` 的边框色**永不派发**
  （`client/RarityTooltipFrame` 整体空转）。现新增兼容层 `client/ModernUITooltipCompat`：
  在**更高**的优先级上按档位改写 Modern UI 自己的四个描边色槽，该次渲染结束**立即还原**，
  并**临时让开它的「自适应取色」**（那条路径的颜色取自**物品名逐字色**、还要过一步 HSV 压缩：
  明度被夹到 0.85 ⇒ 我们的档位色会被**压暗**、与物品名和原生路径都不同色；而奇特档只有一个名字色、
  拿不到色环 ⇒ **做不出流动彩虹**）—— **不改动 Modern UI 的任何持久配置**。彩虹档借此得到**整圈流动彩虹**
  （原生路径是两色渐变）。⚠️ **只在本模组档位**的物品上介入，原版 / 其它模组物品一行都不碰；
  **稀有档沿用既有口径（不干预）**。开关：配置项 `modernui_tooltip_frame_compat`（默认开），
  另有系统属性 `-Dastral_dice.modernUITooltipCompat=false` 可整体停用。⚠️ **各线均已适配**（1.21.1 / 1.20.1 / fabric 走原生边框色事件；**26.1.2** 的平台只暴露贴图钩子、没有颜色事件，改走对接 Modern UI 自身描边槽的兼容层 ⇒ 该线**装了 Modern UI 时**同样按档位显示边框色）。
- **枪弹判定由「关键词猜测」改为「逐条取证」—— 修复两处军火伤害被误判为远程 / 魔法伤害**
  （2026-10-03 用户实报「枪弹判定在部分模组中仍然失效」）：用于屏蔽军火伤害的判定此前只认
  伤害标识 / 弹丸类名里的 `bullet` / `gun` / `cannon` 等关键词，实测有两处漏判 —— ① 某军火模组的
  **左轮全家族**：其弹丸继承原版箭矢基类（因此落进了远程 / 魔法伤害的判定范围），而伤害标识里
  **没有任何关键词**；② 另一军火模组的**霰弹**：弹丸同样落在判据范围内，伤害标识也不含关键词。
  二者此前都会被**当成远程 / 魔法伤害**吃满加成。现改为按**逐条取自实物的证据表**判定：
  先比精确伤害类型、再比军火弹丸包名，最后才是关键词兜底（只服务未纳入分析表的模组）。
- **军火判定补入「激光武器」与「爆炸类伤害」**（2026-10-03 用户要求）：上一条的证据表原本只覆盖
  枪弹 / 炮弹通道，现补入某战场模拟模组的 **3 个激光武器伤害类型**与 **5 个爆炸类伤害类型**
  （弹丸爆炸 / 自定义爆炸 / 载具爆炸 / 地雷 / 跳雷）—— 它们的弹丸与爆炸装置同样落在远程 / 魔法
  伤害的判定范围内，不排除就会被当成远程 / 魔法伤害吃加成。

- **活体书页（`effect_card_living_page`）NBT 完全统一**（2026-10-03 用户实报「调查员主动技能 /
  队友事件获得的活体书页无法堆叠」）：此前 6 条产生路径各自构造物品，其中**「魔法箭袋」返还**漏绑
  专属牌的「获得者」组件 ⇒ 同一玩家手里会同时存在「有 owner / 无 owner」两种形态，而堆叠判定是
  逐组件比较 ⇒ 同物品**不可堆叠**。现新增两个**唯一入口** —— 活体书页统一走
  `LivingPageItem#createFor`，复制 / 返还类统一走 `BaseEffectCardItem#createCopyFor`（内建专属牌
  绑定），两条发放路径与三条复制路径全部改走入口，杜绝漏绑。
- **ActionBar 文本不再与物品名称提示重叠 + 淡出时长压缩**（2026-10-03 用户实报）：动作栏文本基线
  原为 `guiHeight-58`，而原版 hotbar 物品名提示固定在 `guiHeight-59`（且随护甲/血量行上移）——
  两者**仅差 1px**，同时出现时同一行互相压盖。现改为 `guiHeight-68`（与原版 actionbar 同高），
  二者至少相隔 9px；淡出时长同时由 1 秒压缩为 **0.5 秒**。
- **ActionBar 两项移出配置文件**（配套上一条）：`actionbar_duration_ticks` / `actionbar_fade_ticks`
  不再写入配置文件 —— **所有玩家强制使用新的固定值**（旧配置里的 `[actionbar]` 段会被自动清除），
  避免「只改默认值对已安装玩家无效」。
- **配置文件版本号现在会真正更新**（2026-10-03 用户实报「配置文件变动的版本号不会更新」）：此前
  检测到旧版本只做 `.bak` 备份、**不回写文件里的 `config_version`**，而框架对「已存在且校验通过」
  的键原样保留 ⇒ 版本号永远停在旧值、且**每次启动重复备份**一份内容相同的 `.bak`。现备份后把
  版本号显式写回，使「一个版本号 = 一次迁移」成立。
- **「不给死亡玩家撕下灵魂水晶」的联动修正此前实际无效 —— 死亡点会永久留一枚无法拾取的水晶**
  （2026-10-03 用户实报）：该修正本应在「佩戴该联动模组的诅咒饰品 + 身上有「弱点识破」层数」的玩家
  死亡时，把被撕下的灵魂水晶一并收回（并已按设计还原最大生命值）。但回收用的是**原版掉落物类型**筛选，
  而该模组的水晶载体是它**自己的实体**（基类不是原版掉落物）⇒ 筛选永远命中不到、回收**静默失效**；
  又因为最大生命值已还原，水晶自带的「回收灵魂」逻辑认定**无可回收之物** ⇒ **连水晶主人也捡不起来**，
  死亡点从此永远留着一枚死物。现改为按该模组的载体实体精确检索，并把回收提前到**死亡当刻起每 tick**
  （不再依赖玩家重生），同时以「主人 + 持有物 + 新建时间」三重限定，既不误伤该玩家早先留下的合法水晶，
  也不触碰该模组另一分支掉出的存储水晶。
- **效果牌会话「吞按键 / 抢按键」—— 选择会话的输入收口**（2026-10-03 用户实报「效果牌会锁死主动技能释放按键」）：
  手持选择器类效果牌（主手一持就自动开启目标选择器）时，模组此前**关掉 / 接管了远超需要的输入** ——
  ① 主动技能键 J 被直接转发给立牌主动技能，而「先开会话、确认后才施效」的技能路径会把手里的
  **效果牌选择器顶掉**，使该键的归属变得不可预期；② 鼠标**中键 / 侧键**被随左键一起取消
  （连「选取方块」都不可用）；③ 卡牌栏键 H 被吞掉，而这类会话**本来就不因开界面而取消**
  （看背包 / 按 ESC 都不退出选择），两者自相矛盾。现按用户裁决把这类会话的输入**收口为「释放键 + 收起键」**：
  **左键 = 释放（确认目标）**；**右键 = 对自身使用 / 收起** —— 只能对目标释放的主动技能（占星师 /
  秘密侦探 / 枪匠 / 商人 / 教主等立牌动作，以及「你有我有」/「活体书页」/「符卡-祸」）**右键改为
  直接取消选择**（旧行为只弹一句「该技能无法对自己使用」并保留会话）；**下蹲 + 右键 = 收起**；
  **主动技能键 J = 收起**（不再穿透成立牌主动技能）。其余输入**一律放行**：**鼠标中键 / 侧键**、
  **卡牌栏键 H**（手持效果牌时也能打开卡牌栏）。⚠️ **收起不是禁用**：收起后服务端会记住「这张牌仍在
  主手」⇒ 选择器**不会**在下一 tick 自动弹回来；把牌移出主手再握回来即可重新开局，而 J 也会随之
  恢复为「施放立牌主动技能」。

- **医疗箱筹码在「重新登录 / 切换维度」时不再重复结算治愈**（2026-10-04 用户裁决）：该筹码此前除「装备时」与「死亡重生后」，还把**每次重新登录**与**每次切换维度**也算成一次「完整触发」（加点 → 按当前层数 ×2 回血 → 重置 1:00 计时器）⇒ 反复重登 / 反复过门即可**无限刷血**（层数已满 32 时一次回血 64 点）。现按裁决**撤掉这两个时点**，装备触发点收敛为**两处**：「**真的把筹码装上去时**」与「**死亡重生后**」。⚠️ 与筹码是否仍在饰品栏无关 —— 戴着筹码重登 / 过门同样不会再触发。
- **游戏内手册中「人偶师立牌 / 怪力侦探立牌」的稀有度档位写法与物品实际档位不符**（2026-10-04 用户裁决）：两枚立牌的物品稀有度**一直是「奇特」**，但手册正文写的是「稀有档」与「史诗档」。现按**以物品为准**的口径，把两处手册文案统一改为「**奇特档**」（中 / 英 / 日三语同步）。⚠️ 只改手册文字，物品稀有度与掉落、配方一律不变。

## 1.3.6

> 各线同一批次（三条生产线 `1.3.6`、迁移线 `1.3.6-beta.1`、移植线 `1.3.6-alpha.1`）。

### 内容与平衡性调整

- **「千咒刻印」附魔更名为「青之诅咒」，并从 JEI 与创造栏中隐藏**（中文「青之诅咒」/ 英文 `Blue Curse` / 日文「青の呪い」）：
  该附魔是内部标记（唯一用途是让千咒卷轴把它计入 1 点诅咒），但原版会为**每一个**附魔自动生成「附魔书」条目放进创造栏的
  「材料」页与「搜索」页，JEI 又按创造栏索引物品，于是它一直以附魔书的形式露在外面。现从这两处条目中摘除
  （`event/HiddenCurseEnchantment`），并抹掉筹码物品提示里自动追加的那一行附魔名；
  1.20.1 侧另外把 `isDiscoverable` / `isAllowedOnBooks` / `canApplyAtEnchantingTable` 一并关掉（单是 `isAllowedOnBooks`
  就会让原版 1.20.1 生成附魔书条目时把它过滤掉 ⇒ 那两条线上的代码摘除属**防御性冗余**；1.21 侧的原版生成**不检查**该开关，必须由代码摘除），
  1.21 侧则由数据标签天然阻断（该附魔不在 `#minecraft:in_enchanting_table` 内，其 `supported_items` 也不含书）。
  隐藏只影响「看得见 / 拿得到」，**不影响功能**——诅咒计数的两个判据（1.21 的 `#minecraft:curse` 标签、
  1.20.1 的 `isCurse()`）都原样保留。

- **青之诅咒的盔甲韧性削弱由 -100% 改为 -50%**：`BlueCurseEffect` 的盔甲韧性修饰值由 `-1.0` 调整为 `-0.5`
  （护甲值 -20% 不变）；效果说明、物品提示与手册文本同步更新。

- **诅咒之剑的累计攻击力加成上限由 16 提升到 32**（2026-10-02 用户裁定）：该上限取自前置库常量
  `GameplayConstants#CURSED_SWORD_BONUS_MAX`（`public static int`，不是配置文件项），故本次**前置库同批升版** ——
  三条生产线 `1.0.6` → `1.0.7`、移植线 `1.0.6-alpha.1` → `1.0.6-alpha.2`，消费方各线的引脚与运行期区间下界同步收紧
  （`[1.0.6,2.0)` → `[1.0.7,2.0)`；fabric 线 `>=1.0.6-alpha.1 <2.0` → `>=1.0.6-alpha.2 <2.0`）。
  该字段的名称 / 类型 / 可见性均未变 ⇒ 属 1.x 兼容契约允许的非破坏性修正，消费方无需改代码；
  筹码提示用的是 `%s` 占位符、随常量自动跟随，**本模组手册里原本写死的 `+16` 已同步为 `+32`**（各线 × 三语）。
  ℹ️ **定性**：该上限是**玩家可感的平衡数值**（不只是「修 bug」），按库 1.x 兼容契约的「**不改变契约的行为修正**」
  按补丁位发布 —— 字段的契约语义（「诅咒之剑累计加成的上限」）与类型 / 名称 / 可见性 / 签名均未变、消费方零改代码；
  **沿用库 `1.0.3` 的「玩法口径特例」先例**（2026-09-24 用户裁决），库侧两份 CHANGELOG 已有显式定性记录。

- **看板娘立牌（mimi）被动的随机筹码改为「一次主动技能至多产出 1 个」**（2026-10-01 用户实报平衡问题）：该被动是「主动每次返还累计 25 张战斗牌获得 1 个随机筹码」，而主动技能会先回收物品栏**全部**卡牌、再返还「回收数 +1」张随机卡牌 ⇒ **玩家身上卡牌越多，一次主动返还的战斗牌就越多**，旧实现按张逐次结算 ⇒ **一次连发多个筹码**（返还 100 张就发 25/50/75/100 共 **4 个**），过于超模。**修法**：改为**整批一次性结算** —— 累计值 = 旧计数 + 本次返还的战斗牌张数；不足 25 张只累加、**不发**；达到/超过阈值则**只发 1 个**，并把累计值**减去一个阈值**（**余数保留**，不像旧实现那样在**每次发放时归零**、把余数丢掉）。同时**删除**了旧的逐张入口 `onBattleCardReturned(Player)`，避免调用方绕过这条限制。⚠️ **总量曲线的变化（如实披露）**：余量变化 = `−25 + 本次返还张数` ⇒ 若某次返还 **≥ 25 张**则余量**不降反增**（连续 5 次各返还 100 张：旧实现 **20** 个 / 新实现 **5** 个，即**大仓场景产出大幅降低**）；反之若长期**小幅**返还，新实现因保留余数而**高于**旧实现（初始累计 100、之后每次返还 1 张连续 6 次：旧 1 个 / 新 4 个）。**「一次主动至多 1 个」在所有情况下恒成立。**阈值 25 张、「每张战斗牌 +1 星币」的被动与三档概率（蓝 60% / 紫 35% / 金 5%）**均不变**。

### BUG修复

- **修复：未佩戴骰子时，立牌与筹码的加成仍然生效（等于「不戴骰子白吃全部增益」）**（2026-10-01 用户实报）：此前卸下骰子既不刷新筹码栏、也不把已装筹码退回，
  于是「不戴骰子照样吃筹码与立牌的加成」—— 这是缺陷，**不是平衡性调整**。现修复三处：
  ① **未佩戴骰子时，立牌与筹码的一切功能一律不生效** —— 持续被动、主动技能、目标选择器效果、战斗数值修饰器、玩家级 tick 状态机，
  以及每件物品自己的 `isEquipped` 判定处都统一加了闸门；但**已经累计的数值不清零**（保留在附件 / 物品数据上）。
  ② **换装到可用筹码栏更少的骰子时当场强制收缩**：超出新上限的筹码会被取出并退回物品栏（按刚装上的那件骰子算档位，不再等下一次对账）。
  ③ **重生 / 离开后重新进入时仍未佩戴骰子** ⇒ 强制恢复「无筹码栏」初始状态并把筹码退回物品栏。
  实现口径：筹码栏尺寸仍走「自有 `chip_slots` 绝对修饰符 + `update()`」（这是 1.21.1 / 1.20.1 / 26.1.2 三版 Curios 唯一都成立的写法 ——
  15.0.0 已把 `grow/shrink/getSizeShift` 从接口移除）；「是否佩戴骰子」的总闸门 = `CurioSlotUtil#hasDiceEquipped`。
  ⚠️ **验证状态**：三条生产线的 Curios 接入已编译通过，**实机进世界验证尚未做**；Fabric 线经既有 `compat/curios` 适配层同源生效，
  其底层为 Trinkets / Accessories，**需单独实机验证**。

- **史诗物品的提示框边框会显示「上一个悬停物品」的颜色（实测表现为金色 ＝ 传奇档的档位色），现改为史诗也显式写入档位色**（2026-10-01 用户实报 + 截图）：整合包里同时出现两类同一根因的现象 —— ① 本模组的**史诗**物品（「游戏大师立牌」，物品名已是正确的淡紫）边框却是**金色**；② 与本模组无关的物品（`oritech:adamant_block`）边框同样是**纯金 `#FFC24B`**。**根因取证**（三条独立证据）：全整合包 **491 个 jar 递归展开（含 JarJar 内嵌）**扫描色值 `0xFFC24B`，命中的类**只有本模组内嵌的 `Rarity.class`** ⇒ 该颜色只可能来自本模组；而本模组此前对**稀有/史诗**采取「不干预边框」，**凡是没有自己写色的 tooltip 都会被第三方缓存的上一次颜色覆盖** ⇒ 本模组「不写色」的档位一律成为残留的受害者。**修法**：史诗档由「随原版不干预」改为**显式写入档位单色**（＝ 原版 EPIC 配色 `#FF55FF`）—— 只要我们自己写色，该 tooltip 就必然使用本模组的颜色，不再受任何第三方缓存影响。⚠️ **稀有档本次仍保持「随原版不干预」**（用户明确只要求改史诗）；按同一机理它同样可能被残留污染，若要一并改为显式写色（原版 RARE 配色 `#55FFFF`）请另行裁决。⚠️ **26.1.2 线不接**：该线边框是九宫格贴图、平台没有颜色事件（`ClientHooks#onRenderTooltipTexture` 给的是贴图 ID）⇒ 保持原版贴图，属已登记的平台差异。

- **装了并启用 Tooltip Overhaul 时的史诗帧同步改为原版 EPIC 色**：`assets/astral_dice/tooltipoverhaul/custom_frames.json` 的史诗帧由「那家 EPIC 调色板的三段渐变」改为**纯色 `#FF55FF`**（各线同字节），与本模组自绘路径保持一致。⚠️ 该文件**只在装了 Tooltip Overhaul 的环境**被消费（未装/已停用该模组时是惰性数据）；当前整合包「狐の航空学 Voxy Edition」里的 TO 处于 `.disabled` 状态，真正在接管边框的是 **Iceberg**（见下）。

- **「边框残留上一个物品的颜色」的源头（Iceberg）已在本次一并消除 —— 新增针对性缓解措施，并按 Iceberg 的两代实现自适应**（2026-10-01 追加）：报障那一刻真正接管边框的**不是** Tooltip Overhaul（当时该包里的 TO 是 `.jar.disabled`；⚠️ 该状态随时可能被玩家改回来 —— 当天 15:02 的日志里 TO 就又加载了；本缓解对 TO 开/关**都无害**），而是整合包里的 **Iceberg**（`[冰山] Iceberg-1.21.1-neoforge-1.3.2`，由「进度牌匾」带入）。它有一个全进程唯一的静态颜色缓存 `Tooltips.currentColors`：**在 1.3.2 这一代**，该字段只在**绘制过程中**被写（传入色 ≠ 原版默认色 ⇒ 把该色**缓存**；传入色 ＝ 原版默认色 ⇒ **改用缓存色绘制并取消原版绘制**），**没有任何逐 tooltip 复位** ⇒ **任何保持原版边框色的提示框（本模组的稀有档、其它模组的物品、原版物品）都会沿用上一次的自定义颜色**（用户截图里的 `oritech:adamant_block` 金框即此类）。**缓解措施**：新增客户端类 `client/IcebergTooltipCacheGuard`（各线各一份），在**每次 tooltip 渲染的最开头**把 `Tooltips.currentColors` 反射写回 **Iceberg 自己的** `DEFAULT_COLORS`，并在**它已自行管理该 tooltip 颜色时跳过**（新一代 Iceberg —— 26.1.2 测试包里的 1.4.1.1 —— 已经自己在每个 tooltip 开头写这个缓存，且它的 `DEFAULT_COLORS` 是**纯白**；硬复位会把 LegendaryTooltips 这类模组经 `ColorExt` 设好的颜色抹掉 ⇒ 必须跳过）⇒ 既修掉残留，又**不改变任何第三方模组的既有行为**。复位点：三条 NeoForge / Forge 线用 `RenderTooltipEvent.Pre`（它在 `GuiGraphics#renderTooltipInternal` 的**第一条语句**触发，早于颜色事件与真正的绘制），Fabric 线没有该事件的派发源 ⇒ 在 `ClientTooltipBridgeMixin` 的 `renderTooltipInternal` 开头**先复位、再派发颜色**。安全边界：不硬依赖 Iceberg（目标类按字符串名探测，未安装时静默）、**只写这一个字段**（Iceberg 的其它标志只读不写）、任何失败都**永久停用**该缓解并只打一条日志（**绝不抛出** —— 提示框渲染在渲染线程上）；可用 `-Dastral_dice.icebergTooltipGuard=false` 关闭。⚠️ 因此**本模组的稀有档仍然保持「随原版不干预」**，不再需要靠「自己写色」自保。

- **看板娘立牌（mimi）被动「每累计 25 张战斗牌送 1 个随机筹码」的筹码池改为运行时派生：此前 20 个后加的筹码一个都拿不到**（2026-10-01 用户实报）：该池原本是三张**手写清单**（蓝 13 / 紫 16 / 金 12，共 41 个），而实际注册的筹码有 **61** 个 ⇒ **缺 20 个**（稀有 6 / 史诗 8 / 传奇 6；按流派 = 充能类 10 / 无流派 7 / 星光（飞星）2 / 治愈 1），其中就包括玩家点名的**充能类**（能量回收器 / 电流剑 / 跃迁引擎 / 电流核心 / 先进外设 / 电流手套 / 安全气囊 / 永动机 / 磁轨炮 / 原初核心）与**飞星**（紫色飞星 / 金色飞星）。**修法**：不再维护手写表，改为**运行时遍历物品注册表派生** —— 取所有「继承 `BaseChipItem` 的物品」，按本模组档位分三桶（蓝 = 稀有 60% / 紫 = 史诗 35% / 金 = 传奇 5%）⇒ **以后新增筹码自动进池，不需要再改这段代码**（旧表已删除，各线同步）。口径与旧清单保持一致：`blank_chip`（空白筹码，不是 `BaseChipItem`）不进池、**进阶筹码照旧进池**、巅峰 / 奇特按既有「不进池」裁决排除（当前无此类筹码；将来若出现会打一条日志，**不静默丢弃**）；三档概率与「累计 25 张」阈值都不变。首次建池时会打一条可断言的读数 `AP_MIMI_CHIP_POOL: blue=… purple=… gold=… total=…`，便于冒烟核验。

- **医疗箱筹码现在会在「装备时」与「重生 / 重登 / 切换维度后」立即触发一次治愈**（2026-10-01 用户实报：「装备后未能立即触发治愈，且重生后也不触发」）：两个医疗箱筹码（紧急 / 完备）此前**只有**「触发骰神赐福时」与「每 1:00 结算时」两条加点路径 —— 1.2.0-rc1 那次平衡调整删掉了它们的装备入口（当时的行为是「装备立即回血」），此后再没有任何装备侧入口，于是**把筹码装进筹码栏不会发生任何事**；重生同理：Curios 在重生 / 重登 / 切维度后会重放装备回调，而筹码根本没实现该回调，重放也就空转。**修法**：补回装备入口，并让这四个时点统一走「**完整触发**」—— 先加点（紧急 +1 / 完备 +3），再按当前治愈层数 ×2 回血，并起/重置 1:00 计时器，与「触发骰神赐福」完全同口径。**防刷（用户裁决）**：装备触发给的层数**按件记账**（`medkit_equip_grant_amounts`，**按实际抬升量** —— 层数已到上限 32 时装备一点没涨 ⇒ 记 0，绝不按名义值回撤），**卸下时按账本回撤并释放闸门**；另用「装备会话闸门」把「Curios 的重放」与「生命周期事件里的显式触发」**二选一**，避免同一时点被触发两次。⚠️ 赐福触发与 1:00 结算给的层数是战局表现奖励，**不随卸下回撤**；已结算过的回血不追回。⚠️ fabric 线的「切换维度」派发源是本次才补上的（`ServerPlayerDimensionTravelBridgeMixin` 的 `@At("RETURN")`）。⚠️ **已知残余（如实披露）**：登录与切维度这两条路径每次都会**先释放闸门再触发**，⇒ **每次重登 / 每次过门都会再完整触发一次**（未满层时 +1/+3；**层数已满 32 时仍会按 32×2 回血**）。这是「这两个时点也要触发」这条裁决的**数学推论**，不是实现缺陷 —— 已登记为 `KNOWN-ISSUES` **KI-G2**，是否节流（加冷却 / 只在死亡后触发 / 撤掉这两个时点）待裁决。

- **筹码「状态图标」补齐 + 伤害增加型筹码的指示器一律改为无限时长**（2026-10-01 用户裁定）：
  ① **补上 5 枚此前完全没有 HUD 图标的筹码** —— 磨刀石、肾上腺素（一般 / 高效，各一个图标）、诅咒之剑、电流剑、电磁炮；
  ② **伤害增加型筹码的状态一律以「可生效即常驻」为口径，时长一律无限**（不再走短倒计时）：
  手电筒-强光与复仇之戟由 5 秒倒计时改为无限（美工刀-初级/锋利此前已是无限）；
  ③ 六枚新指示器的显示判据与各自的攻击修饰器**同源**，未佩戴骰子时随总闸门一起熄灭（数值仍保留）：
  磨刀石＝低血（≤50%）时攻击 +4 / 受伤 -2 生效中；肾上腺素＝低血时攻防 +3（一般）/ +8（高效）生效中；
  诅咒之剑＝已累计攻击力加成 > 0；电流剑＝充能 ≥ 4（每 4 点 +1）；**电磁炮＝充能 ≥ 6（攻击力 +5 生效，即「就位」）**。
  实现：新增标记效果类 `effect/ChipReadyEffect`、`ModEffects` 六项注册、`PlayerTickEvents#updateChipBonusIndicators` 每 tick 维护
  （全部走 `refreshIndicatorInfinite`）；图标 = `images/<筹码名>.png` 的逐字节副本，与既有状态图标同规格。
  ④ **顺带修掉一处与图标直接相关的隐患**：这些指示器的每 tick 维护此前被 `if (!diceGated)` 短路，
  于是**卸下骰子后图标再没有人负责移除**、会残留成「功能已关、图标还在」；现改为三处维护**不受该短路、每 tick 都跑**，
  把闸门下沉进各自条件（筹码侧经 `isEquipped` 自带闸门，美工刀的 `hasCutter/hasBlade` 显式补上）
  ⇒ 不戴骰子时图标正常移除，累计数值仍保留。
  随本次改动，原先唯一使用「有限时长指示器」的 `refreshIndicator` 已无调用方，一并删除；
  ⑤ **追加修复（独立二次验证抓出的既有泄漏）**：**「肾上腺素」是全 `item/chip` 目录里唯一漏掉
  「是否佩戴骰子」闸门的筹码** —— 它没有 `isEquipped`，判据与防御折算都直接查 Curios，
  于是**未佩戴骰子时高效肾上腺素的 20% 闪避仍会在事件总线上判定并生效**，与 1.3.6
  「未佩戴骰子时一切功能一律不生效」的口径直接冲突；本次新增的两枚肾上腺素图标也因此**卸下骰子后不会熄灭**、
  且图标判据与 `DiceCombatModifiers` 里带闸门的同名判据**不同源**（会出现「图标亮着但其实没加成」）。
  修法 = 在该类的查饰品入口补上闸门（与其它筹码 `isEquipped` 首行同一口径），一处修复同时消掉上述三个症状。
  并新增守门 `scripts/verify/verify_effect_icons.py`（每个 `MOB_EFFECT` 注册必须有同名 `mob_effect/*.png`，
  现各线 100%% 覆盖）——「注册了效果却漏放图标」这类紫黑方块缺陷从此有机器判据。

- **电磁炮的雷击触发收紧为「仅该玩家本人的近战武器攻击（骰战）」**（2026-10-01 用户裁定）：
  此前只要伤害的**直接制造者**是玩家就登记雷击，于是三类攻击都误触发 ——
  ① 任意非近战攻击（远程、法术、技能等，只要其直接实体被记为玩家）；
  ② **荆棘附魔与其它反伤**（`damageSources().thorns(owner)` 的归属者与直接制造者**都是被攻击的玩家本人**，与玩家挥击在旧判据下同形）；
  ③ **宠物攻击**（狼与「车万女仆」的 `EntityMaid` 走的都是 `mob_attack`，伤害来源实体本是宠物本身，但旧判据未校验归属者）。
  现新增唯一入口 `DiceCombatEvents#isPlayerMeleeAttack(player, source)`，三条缺一不可：归属者与直接制造者都是该玩家本人、
  伤害类型为**玩家攻击类型**（1.21.1 / 26.1.2 走 `DamageTypeTags.IS_PLAYER_ATTACK`；1.20.1 既没有该常量、原版数据包本版
  也没有 `is_player_attack` 这个 tag 文件 ⇒ 按 `DamageTypes.PLAYER_ATTACK` 判定）、主手持有近战武器
  （复用 `#isMeleeWeaponAttack`，**与骰战结算同门槛**）。文案同步：物品提示与手册的「攻击敌对目标时」改为「**近战**攻击敌对目标时」。
  ⚠️ **已知边界（如实登记）**：若第三方模组用 `damageSources().playerAttack(owner)` 替宠物出刀，该伤害在伤害源层面与本尊攻击
  完全同形、无法区分（**本轮对整合包实装的 `[车万女仆] touhoulittlemaid-1.5.3` 做了字节码扫描：`playerAttack` 命中 0 个类、`EntityMaid` 走 `mob_attack` ⇒ 当前整合包内不存在走该形态的宠物攻击**）—— 项目内既有的「技能类伤害」正是为避开该形态才另立 `astral_dice:skill_damage`（见 `SherryThrowManager` 注释）。

- **枪匠立牌（moses）三处逻辑修复 + 「伤害增加 / 减伤」结算口径统一**（2026-10-02 用户裁定）：
  ① **「弱点识破」改为每次攻击都给层数**：原先带「每段破绽只 +1 层」限制（附件 `moses_broken_attack_rewarded` /
  `moses_dodge_counter_rewarded`），于是对同一目标连续攻击只有第一下给层数。现改为**每次攻击、每次被带「破绽」的
  目标攻击都 +1 层**，直至上限 4 层；**满层后继续攻击仍会刷新 1 分钟计时器**（由 `WeaknessRevealEffect#addStacks`
  的同层刷新完成 —— 原版 `MobEffectInstance#update` 在「等级相同且新时长更长」时刷新 duration）。两个标记附件自本版起
  不再被读写（保留定义仅为存档兼容）。
  ② **王之力自伤改为「真扣 8 点」**：`astral_dice:card_cost` 原先只登记 `bypasses_cooldown` ⇒ 经护甲 / 保护附魔 /
  抗性提升削减，实战中这份代价常被抹平。现改为登记 `bypasses_armor` + `bypasses_enchantments` + `bypasses_resistance`
  ⇒ 三大常规减伤全部跳过；并纳入新增的「不可削减」识别（见 ③）⇒ 本模组的固定点数减伤也不再作用于它。
  **保命机制照常**（安全气囊、不死图腾、末影骰子、磨刀石「不可被一次击倒」）；仍**不**登记 `bypasses_invulnerability`
  （创造模式 / 重生无敌期仍然免疫）。
  ③ **「伤害增加」改为独立真伤段**：狂暴的「受到任意伤害 +1/层」原先在 `LivingDamageEvent`（LOW 阶段）**并入本次伤害**
  ⇒ 会被护甲 / 保护 / 抗性削减，并被磨刀石等固定减伤吃掉 —— 两项互相抵消。现改为**落地后另打一段
  `astral_dice:unreducible_damage`**（新类型：`bypasses_armor` + `bypasses_enchantments` + `bypasses_resistance` +
  `bypasses_cooldown`），与 `DamageEffectCardHandler` 的法伤加成同范式（ThreadLocal 重入闸门
  `BERSERK_BACKLASH_APPLYING` + 独立 `hurt`）。
  ⚠️ **时点**：该段在本次伤害**落地之前**结算（沿用既有法伤真伤段的 Pre 嵌套范式）⇒ 它**会**影响本段伤害的
  致命判定（安全气囊读到的 `getHealth()` 已被该段扣过）。这与「独立结算、不受减伤」不矛盾，但**不是**
  「不影响致命判定」—— 原措辞已作废。
  ④ **「减伤」口径核对（2026-10-02 全量排查）**：磨刀石 `-2` 与怪力侦探立牌 `-N` 本就在**最终伤害阶段**
  （`LivingDamageEvent` 的 `LOWEST`、护甲与吸收之后）按**玩家实际会扣的红心伤害**扣除（1.21.1 / 26.1.2 另有把
  「省下的部分」回填以保持黄心消耗量不变）⇒ 与「从实际受到的伤害中扣除对应数值」一致，**本次未改其结算阶段**；
  全仓固定点数减伤仅此两处（黑曜石骰子爆炸减伤与命运指引为**比例**减伤，不属本口径，未动）。
  实现口径：新增 `ModDamageTypes#UNREDUCIBLE_DAMAGE` 与 `ChipDamageHandler` 的「不可削减」判定；
  `WhetstoneChipItem#modifyIncomingDamage` 增加 `flatReductionEnabled` 参数（**保命部分不受影响**）。

- **诅咒之剑筹码的攻击力加成改为「死亡不清」，只保留「真正卸下筹码才清除」**（2026-10-01 用户裁定）：该加成记在玩家附件上，
  死亡时筹码随掉落离身、Curios 随即回调 `onChipUnequip` 把它清零，而这条回调**早于**玩家克隆时的附件复制，
  于是「加了 `copyOnDeath` 也救不回来」——一次死亡就白攒。现改按与「调查员 `rin_pages` / 忍者 `komachi_damage_bonus` /
  蛟龙 `mamushi_awakening`」**同一套两层机制**保留：附件层标 `copyOnDeath`（1.20.1 侧进克隆白名单），
  再由 `DeathPreservedBonuses` 新增槽位在死亡时暂存、重生（或克隆）后回写。
  加成是否**生效**仍由「是否佩戴该筹码」判定，未佩戴不会凭空吃加成。

## 1.3.5-hotfix

> 承接 1.3.5 的**补丁发布**（三条生产线共用同一份修复）。按发布规范，`-hotfix` 打到**同一个 `1.3.5` tag**
> 并**刷新该 Release**（不新建 tag）。所依赖的前置库同步为 `1.0.6`（移植线 `1.0.6-alpha.1`）。

### BUG修复

- **队友判定修复此前只落在移植线上，本次把同样的缺陷在 1.21.1 / 1.20.1 / 26.1.2 三条生产线上补齐**（2026-10-01 自查发现）：
  1.3.5 已经修好「队伍不走计分板」时的队友识别，但**三条生产线**上接入队伍模组的那段反射代码**从头到尾没有生效过** ——
  它取的四个管理器访问器声明在**嵌套接口**上（外层类没有，`Class#getMethod` 不会跨过去），客户端入口也**根本不存在**；
  而解析失败被同一个 `catch` 静默吞掉 ⇒ 该后端**恒为未启用且毫无声响**，永远退回「原版计分板」口径 ——
  后果与 1.3.5 描述的一致：**同一队伍内仍能互相造成伤害、电磁炮仍命中友方、友方效果仍扩散到全服**。
  现按第三方**发布产物的真实签名**逐条改正：访问器改从嵌套接口解析；客户端改走 `getKnownPlayer(UUID)`
  （其访问器**没有 `get` 前缀**）；「同队」改比**队伍 id**（而非每人各不相同的个人队伍 id）。
- **`hasTeam` 的判据由「存在队伍对象」改为「party / 队伍组织」**：该类模组**给每个玩家都建了个人队伍**
  ⇒ 旧判据恒为真，把「未组队 ⇒ 友方作用于全服」的兜底彻底堵死。现按 party / server team 判定。
- **新增队伍后端接入状态的启动日志**（三条生产线 `AP_PARTY:`、移植线 `AP_FAB_PARTY:`）：逐个后端给出
  `back_ftb=on|off` / `back_opac=on|off` 与失败原因 ⇒「装了却没生效」不再只能靠猜。
- **前置库同步更新至 `1.0.6`（移植线 `1.0.6-alpha.1`）**：库里「友方目标收集」依赖的是**同一套**写错的
  第三方接口，已在库侧一并修好 —— 兑现 1.3.5 里「该缺陷属库侧，应在库的下一次发版一并修」的说明。

> ⚠️ **实机验证（并撤回 1.3.5 的保留说明）**：1.3.5 里写过「第三方队伍模组属装上即生效、**尚未实机验证**」。
> 本次在测试环境**真的装上了队伍类模组**并跑了一次实机冒烟，启动日志显示两条后端**都成功接入**
> （`back_ftb=on back_opac=on`、无运行时停用）⇒ 该保留说明自本次撤回。
> ⚠️ 仍未做「两名玩家组队后互相攻击是否真的免伤」的**行为级**验证（单进程覆盖不到），
> 故本次证据是**后端接入层**的，不是玩法层的。

## 1.3.5

### 内容与平衡性调整

- **枪匠「弱点识破」与怪力侦探「推理时间」的衰减改为独立的 1 分钟计时器**（2026-09-30 用户裁决）：此前这两条被动都挂在「骰神赐福结束」上 —— 每结束一次赐福扣 1 层，衰减节奏被赐福的起止完全绑死。现改为**各自独立的 1 分钟计时器**：层数的效果时长由「无限」改为 **1 分钟**，效果自然到期即**扣 1 层并重新计时**（层数归零则效果消失、不再保留）。枪匠的「弱点识破」层数真值就在效果本身（每层攻击/防御 +1、骰点最低数 +1，最多 4 层）；怪力侦探的「推理时间」层数真值在玩家数据里（**死亡不清**），两者衰减行为保持一致。⚠️ 界面上随之变化：这两个效果不再是「无倒计时」的常驻图标，改为显示剩余时间。获得新层数会**重置**该计时。

- **立牌 / 筹码合成配方材料调整（2026-09-30 用户指定）**：16 件配方换料（各线一致）。立牌 5 件 ——上班族立牌 凋灵骷髅头×2 → **黑色染色玻璃×2**、忍者立牌 回响碎片 → **紫水晶碎片**、骇客立牌 幽匿块×2 → **青色混凝土×2**、秘密侦探立牌 信标 → **末地水晶**、机械师立牌 信标×2 → **金锭×2**；筹码 11 件 ——魔法箭袋 回响碎片 → **光灵箭**、高级外设 回响碎片 → **红石比较器**、永动机 下界之星 → **下界合金锭**、原初核心 回响碎片×2 → **下界合金锭×2** 且 龙首 → **龙息**、魔法秘典 回响碎片 → **末影之眼**、拳击手套-初级 海绵×3 → **白色羊毛×3**、速度轮滑-初级 蓝冰×2 → **冰×2**、肾上腺素-一般 下界之星 → **末影珍珠** 且 凋零玫瑰×2 → **灵魂沙×2**、会员推荐信 墨囊 → **书**、诅咒之剑 爆裂紫颂果×2 → **灵魂营火×2**、贯穿之铳 回响碎片×2 → **紫水晶碎片×2**。配方网格与材料多重集均保持全局唯一（唯一性守门全绿）；手册中机械师立牌的配方描述已同步（信标×2 → 金锭×2）。

- **效果牌冷却重做：与「效果本身时长」彻底分离，出牌即开始冷却（2026-09-30 用户裁决）**：此前只有**出牌数打满上限**才进入冷却，未打满的一轮要等**所有已出效果牌的效果全部结束**之后才补上一轮冷却 —— 冷却被效果时长拖着走，节奏不可控。现改为：**只要出牌就开始冷却，且同一轮内每次出牌都会把冷却重置为 45 秒**（原 30 秒），即「最后一次出牌之后 45 秒」本轮结束、出牌数归零；出牌数打满不再单独判定，同样由该次出牌重置冷却。**效果牌的「效果时长」不再锁住出牌**：冷却归零后即便效果仍在生效，也能立即开新一轮（原「效果待定」机制取消，手册对应条目已移除）。配套：拥有「充能」时效果牌冷却的封顶由 **20 秒改为 30 秒**。⚠️ 未打满时的其余规则不变 —— 冷却期间仍可用掉本轮剩余出牌数，出牌数上限的算法与来源（大背包 / 忍术飞镖 / 活体书页 / 符卡-福 / 立牌主动 +1 等）均未改动。⚠️ 连带影响：冷却现在每次出牌都会启动，**忍者立牌主动技能（判据为「效果牌冷却中则拒绝」）的可用窗口会明显变窄**，这是本次口径变化的直接结果。

- **治愈计时器与骰神赐福解绑，改为每 1:00 结算（2026-09-30 用户裁决）**：此前治愈计时器（30 秒）只在骰神赐福期间运转 —— 赐福一结束，治愈层就既不衰减也不回血，点数只能干等下一次赐福。现改为**完全独立的 1:00 计时器**：触发骰神赐福时仍然结算一次（医疗箱加点 → 治愈层 ×2 回血 → 启动计时器），此后**每 1:00 自动结算一轮**、与赐福无关：**先扣掉一半治愈层（向下取整）→ 再由医疗箱补充其固定额度 → 结算后治愈层 > 0 则按 治愈层 ×2 回血并开始下一轮计时；归 0 则移除「治愈」效果**。**顺序举例（用户给定）**：4 层治愈 + 医疗箱-完备治疗（3 层）⇒ 减半 2 → +3 = **5 层** ⇒ 回血 **10 点** ⇒ 开始这一轮 1:00 计时。医疗箱筹码的定位不变（获得/刷新时的固定加成），只是现在**每次结算（扣除一半）之后**都会补充。医疗箱筹码的物品说明精简为「**治愈层数 +1 / +3**」（不再描述触发时机）。「治愈」图标与骰神赐福解绑：**只要治愈层 > 0 就显示**（层数 > 0 而计时器未在跑时会**立即起一轮完整计时** —— 只要有治愈层，计时器就一定在流动），指示器时长恒为**剩余的 1:00 倒计时**（**不使用「无限时长」**；无限时长只留给美工刀这类「自身条件型」指示器），结算后仍有层数（或医疗箱补上）就继续下一轮，归 0 即消失。

- **教主立牌 tooltip 精简（2026-09-30 用户指定）**：「降神」的 tooltip 与手册同源条目中**同批**删去两处多余注释 —— 「（不计入攻击力）」与「（近战或远程，须命中）」，只保留机制陈述本身。

- **枪匠立牌主动/被动重写 + 神秘遗物（+）联动两条「诅咒修正」（2026-09-30 用户裁决）**：主动「弱点反击」改为「指定一个目标，向其施加「破绽 (2:00)」：目标战斗骰点被锁定为 0，**只能对没有「破绽」的目标施加**」；被动改为「被施加「破绽」的目标攻击时会**闪避本次攻击并对其发起反击**」，每次触发闪避、反击、主动攻击带「破绽」的目标获得 1 层「弱点识破」（最多 4 层），每层使攻击力/防御力 +1、骰点最低值 +1，每分钟减少 1 层。**新增联动（物品说明备注区）**：佩戴七咒之戒并拥有「弱点识破」时 —— 修正第三诅咒：**移除护甲降低效果**；修正第六诅咒：**死亡时不再掉落灵魂水晶**（不再减少最大生命值）。⚠️ 两条线分别适配：1.21.1 联动神秘遗物+（`enigmaticlegacyplus`，护甲诅咒修饰器 id 即七咒之戒的物品注册 id），1.20.1 联动神秘遗物（`enigmaticlegacy`，护甲诅咒修饰器是固定 UUID，两版实现不同）；两条线都**不引用第三方内部类**（灵魂水晶计数走反射），未安装对应模组时整段静默跳过。

- **修复神秘遗物（+）联动整条链的静默失效（2026-09-30 自查发现）**：两条线的第三方是**两个不同的模组** —— 1.21.1 / 26.1.2 = 神秘遗物+（`enigmaticlegacyplus`）、1.20.1 = 神秘遗物 2.30.1（`enigmaticlegacy`），而**物品 id 的 path 完全相同、只有命名空间不同**。1.20.1 侧此前照抄了 `enigmaticlegacyplus:` 前缀，导致「七咒之戒」识别恒为失败 ⇒ **骰点七咒减益 −40%、启示之证 −20%、倒转之启免疫、命运指引卡的第一诅咒修正全部不生效**（静默、无任何报错），三处 tooltip 备注区的联动描述也因门控 modId 写错而恒不显示。现已按线取正确命名空间。同批修正另一处同源错误：**「恩惠之典」的完整免疫**在 1.21.1 侧写成了 `enigmaticaddons:the_bless`，而该物品实际属 `enigmaticlegacyplus` 自身 ⇒ 这条免疫同样从未生效。⚠️ 1.20.1 版**没有「恩惠之典」**（该物品属移植版），故这条免疫分支在 1.20.1 上仍不生效（代码内已注释说明）。

- **合成配方调整 + 星币 / 星盘新增击杀掉落（2026-09-30 用户指定）**：① **黄金星盘现为两条配方并存** —— 当日先删去「星盘 + 下界之星×2」的无序配方，随后按用户口径新增 **「星盘×1 + 下界之星×1」无序**（数量不同，与已删的 ×2 版**并非同一配方**）：当前为「星盘×1 + 下界之星×1」与「星盘×3 + 星币×6」（有序）两条；② 星币新增获取途径 —— **玩家击杀**下列生物时按概率掉落（每次掉 1 枚）：**僵尸 / 僵尸猪灵 1%**、**末影人 / 猪灵 3%**、**猪灵蛮兵 20%**。⚠️ 仅当击杀者是玩家时判定（箭矢 / 投掷物等间接击杀同样计入）；③ **星盘**扩展为分档击杀掉落：**凋灵 100% 掉 5 个**、**监守者 100% 掉 3-5 个**、**远古守卫者 100% 掉 1-3 个**、**恶魂 100% 掉 1 个**、**凋灵骷髅 / 守卫者 5% 掉 1 个**（原先凋灵 / 监守者均为「必掉 1 个」，数量已按本次口径调整），其余怪物仍为 0.3%。⚠️ 星币与星盘两条通道**独立判定**、互不影响。⚠️ 概率与档位一律写在 `event/LootInjectionHandler`，改这里即可。

### BUG修复
- **效果牌冷却改版后忍者立牌主动技能几乎无法释放，现改为「本轮出牌数上限未达 9 张即可释放」**（2026-09-30 用户报告）：上一条冷却改版让**每次出牌都会启动冷却**，而忍者立牌主动「忍术连击」原有三条释放前置的第一条是「效果牌冷却进行中 → 拒绝」—— 该闸门在旧口径下是合理的（只有打满上限才进冷却，冷却中即说明本轮已无空间），但在新口径下**几乎恒为真**，主动技能形同锁死。现删除该闸门：**只要当前出牌轮的可出牌数上限还没到封顶 9 张，就可以释放，直接 +1 次出牌机会**；另两条前置不变（已达 9 张封顶 → 拒绝；本轮已授予过这次 +1 → 拒绝）。随之下线提示文案 `msg.astral_dice.komachi_active_cooldown`（各线三语一并移除）。


- **1.20.1 打开物品栏必然崩溃：效果 tooltip 的 Mixin 注入参数写错**（2026-09-30 自查发现）：1.20.1 那条「状态效果注释」通道用 Mixin 改写原版 `EffectRenderingInventoryScreen#renderEffects`，两处 `@Redirect` 都写了 `require = 2`，而 **Mixin 的 `require` 是「最少匹配数」、不是「容忍失败的次数」** ——该方法内 `MobEffectUtil.formatDuration` 与 `List.of` **各只有 1 处**，注入点永远凑不满 2 ⇒ 该类首次加载（打开物品栏）即抛 `InjectionError`，**物品栏打不开、客户端直接崩**。现改为 `require = 1`（本方法内这两条调用各仅 1 处），并在类头 javadoc 写明「勿把 `require` 当成容忍数」，防止再次改回。⚠️ 该缺陷同时挡住了 1.20.1 的数据生成（datagen 会加载客户端类并应用该 Mixin）—— 修复后数据生成随即恢复正常。

- **队友判定完全失效：同一 FTB 队伍内仍能对己方玩家造成伤害，电磁炮仍会命中友方**（2026-09-30 用户报告）：本模组原先的队友判定一律是**原版计分板队伍**（`player.getTeam()`）—— 而整合包里的队伍**不一定**走计分板：FTB Teams 与 Open Parties and Claims（OPAC）各有独立的一套队伍数据，这类玩家的计分板队伍恒为 `null` ⇒ 队友判定**完全失效**。现新增统一入口 `combat/PartyRelations`（原版计分板 ∪ **FTB Teams** ∪ **OPAC**，含 OPAC 的**盟友队伍**），并把全模组**约 30 处**带「视谁为敌」上下文的敌对判定与 5 处队友判定全部改为经它中转（含电磁炮雷击的目标筛选、导弹/飞星/风扇等波及选目标、以及「被敌方攻击才生效」的筹码与立牌）。

  ⚠️ 顺带修掉一个**同源缺陷**：库的「友方目标收集」依赖的 FTB 反射**签名写错**（查的是 `getTeamForPlayer(Player)`，而 FTB Teams 的真实服务器端签名是 `getTeamForPlayer(ServerPlayer)` / `getTeamForPlayerID(UUID)`），两次查找失败都被静默吞掉、恒返回空 ⇒ FTB 玩家被当成「未加入任何队伍」，从而落进「无队伍 ⇒ 全服玩家皆友方」的兜底 —— 大碗炖肉 / 银行卡「用不完」/ 奢华大餐 / 怪力侦探「挚友守护」/ 人偶师「挚友祝福」等**友方效果实际扩散到了全服**（OPAC 分支查的类名 `dev.darkhax.opac.*` 同样不存在，真实为 `xaero.pac.*`）。本次一并改走 `PartyRelations`（按各队伍系统的启用开关判定，口径与库一致）。该缺陷属**库侧**，应在其下一次发版中一并修，本次先在模组侧顶住。

  ⚠️ **实机验证范围（如实说明）**：三个整合包**都未安装 OPAC** ⇒ OPAC 分支属「接口已备、装上即生效」，**未经实机验证**（其 API 已按 `thexaero/open-parties-and-claims` 分支 `1.21` / `1.20` 的源码核对）；各线安装情况本身也不同（1.21.1 有 FTB Teams + Library；**1.20.1 完全没有 FTB**；26.1.2 只有 Library、**没有 Teams**）⇒ 两个第三方后端均走**反射 + 模组存在性守卫**（`Class.forName` 惰性解析），任一解析或调用失败即**永久退回原版计分板口径**，不会因第三方模组改版而崩溃。FTB 分支按其真实源码接入（`TeamManager#arePlayersInSameTeam(UUID,UUID)` 服务端 / `ClientTeamManager#getTeamForPlayer(Player)` 客户端）。

- **1.20.1 的匠魂 / 灾变等第三方近战武器无法触发骰神赐福，现改为「黑名单」识别**（2026-09-30 用户报告）：原判据是**白名单** —— 只有原版 `SwordItem` / `AxeItem` / `MaceItem` / `TridentItem` 四种才被认作近战武器，而绝大多数模组的近战武器**不继承**这些原版类（匠魂 / 灾变尤其明显）⇒ 拿着它们攻击时骰神赐福整类不触发。现反转为**黑名单**：只排除「空手 / 盾牌 / 工具类（镐 / 锹 / 锄，**斧子保留** —— 斧是近战武器）/ 远程武器（弓 / 弩）/ 方块」，其余一律视为可触发的近战武器。判据只用品原版**物品标签**（`pickaxes` / `shovels` / `hoes`）与接口（`ProjectileWeaponItem` / `BlockItem`），**不再引用 `SwordItem` / `DiggerItem` 之类的类名** —— 26.1.2 已把这三类整体重构掉；各线方法体逐字节一致（已用 sources jar 实证标签各线俱在）。

- **诡厄巫法的术士等生物反复喝奶自清效果导致服务端卡顿，现允许生物清除自身效果**（2026-09-30 用户报告）：本模组有一条命名空间守卫，会拦下 `astral_dice:*` 效果的一切外部移除（牛奶 / `/effect clear` 等）。而诡厄巫法的术士等 AI 会靠「喝奶自清效果」处理身上的异常状态 —— 移除被拦下 ⇒ 效果永远清不掉 ⇒ AI **反复尝试喝奶**，服务端随之卡顿（原版女巫及其它模组的同类单位同理）。现增加例外：**目标不是玩家时一律放行**（本模组施加给生物的多为减益 —— 标记 / 虚弱印记 / 破绽 / 厄运 / 隐匿调查，允许其自清无害）；玩家侧口径不变。

- **「标记」不再防清理，玩家可以用牛奶清除**（2026-09-30 用户裁决）：标记此前与其余本模组效果一样受命名空间守卫保护，玩家无法自行清除。标记的强度由**层数**承载，且它是施加给**目标**的减益，玩家有正当理由想清掉它 ⇒ 现单独放行 `MARKED` 的外部移除（牛奶 / `/effect clear` 均可）。⚠️ 已知的轻微观感残留：标记伴随的发光仍与标记「同寿命」（标记还在时不可被单独清除），若一次批量清除中发光先于标记被处理，发光会留到自然到期（≤60 秒）。

- **手册两处「原始键名」显示缺陷**（2026-10-01；一处由 fabric 线会话报告、一处由本地全量审计补出）：手册的「特殊效果」条目第 6 页与「教主立牌」条目第 3 页，引用的是**已被删除的语言键** —— 前者的「效果待定」说明随该机制取消（本版效果牌冷却改版）一并删除，后者的「防刷口径」说明随「手册无效注释全面清理」一并删除，但**手册页没有跟着删** ⇒ 游戏内这两页直接显示原始键名 `astral_dice.guide.entry.*`。现已按两次清理的既定意图删去这两个已无内容可展示的页。⚠️ 本类缺陷**此前任何一种守门都查不出**（`check_lang_sync` 只比三语之间的键集，不负责「手册引用 ⊆ lang」）⇒ 同批新增守门 **`tools/audit_patchouli_keys.py`**（遍历各线手册 JSON 的全部翻译键引用、核对同线三语 lang，覆盖 `item.astral_dice.*` 这类物品名键；当前 **1161 处引用 / 悬空 0**）。


## 1.3.4

### BUG修复

- **「王之力」的 8 点自伤代价在战斗中经常完全不生效**（2026-09-30 用户报告）：该自伤走的是骰子伤害类型 `astral_dice:dice_damage`，而它**不在** `minecraft:tags/damage_type/bypasses_cooldown` 内 ⇒ 受原版受击无敌帧约束。原版 `LivingEntity#hurt` 的判定是「`invulnerableTime > 10` 且本次伤害 `<= lastHurt` ⇒ **直接 `return false`**」—— 刚被怪物打过（或连续使用王之力）时，这 8 点被整段吞掉：层数照加、血条不动，代价形同虚设（创造模式的 `abilities.invulnerable` 同样整体免疫）。现新增独立的 `astral_dice:card_cost`（**卡牌代价**）伤害类型并登记进 `bypasses_cooldown`，「王之力」改用它 ⇒ 无敌帧内照常结算，**每次使用必定扣血**。该类型**刻意不**登记 `bypasses_armor`：与旧口径一致，仍受护甲 / 抗性 / 保护减免（代价不是真伤，不穿透防御）。

- **扫地机立牌的攻/防加成在死亡时会掉一部分**（2026-09-30 用户报告）：死亡清理里有一段「主动把 `jasmine_atk_bonus` / `jasmine_def_bonus` 清零」的代码（2026-09-15 为对齐护法立牌「死亡掉层」而加），而这两个值写在立牌自身的物品数据组件上 ⇒ 死亡掉落 / 保留时被连带抹掉。现按用户裁决**改为死亡保留**（与忍者 `komachi_damage_bonus`、调查员 `rin_pages`、蛟龙 `mamushi_awakening` 同口径）：加成挂在立牌物品上、由物品自身携带，死亡掉落与重生拾回都完整保留；**唯一**的清零路径是真正卸下立牌（`JasmineSignItem#clearSignData`）。上班族立牌的同类清零保持不变。

- **魔法秘典的出牌计数效果带着 8:20 倒计时，而它本来没有时长概念**（2026-09-30 用户报告）：该效果（`magic_tome_count`，等级 = 当前已使用的效果牌张数）每 tick 由筹码续期、计数归零时移除，本身没有倒计时语义，但施加时写的是固定 `10000` tick ⇒ HUD 与物品栏面板上始终显示一个巨大的剩余时间。现改用原版「真·无限时长」（`MobEffectInstance.INFINITE_DURATION`），显示为 **∞**。

- **全模组「常驻」效果统一改为原版无限时长（∞ 符号）**（2026-09-30 用户报告）：此前只有「精准打击」用原版无限时长，其余 8 个常驻效果（**充能 / 人偶制作 / 人偶完成 / 狐光 / 真龙形态 / 厄运 / 推理时间 / 弱点识破**）以及青之诅咒、隐匿调查两处施加点写的是 `Integer.MAX_VALUE` ⇒ 显示为一个几十万小时的倒计时而不是 ∞。现全部改为 `MobEffectInstance.INFINITE_DURATION`。⚠️ 计时守卫（`EffectTimerGuard`）必须同步放行该值：它按「时长 ≥ 阈值」判定永续，旧实现只认 `Integer.MAX_VALUE` 一档，**若不同步改，`-1` 会被当成「已到期仍残留」而把效果立刻清掉**（本次最隐蔽的一处连带）。判据：上述十类效果在物品栏效果面板上显示 ∞。

- **状态效果的「注释」（描述文本）在游戏里一直看不到**（2026-09-30 用户报告）：语言文件里早已写好 21 条 `effect.astral_dice.<id>.description`（狂暴 / 隐匿 / 赋能 / 推理时间 / 白泽赐福 等），但**没有任何渲染通道** —— 此前只有狂暴、岿然不动、以毒攻毒这**三张效果牌物品**的 tooltip 读过描述键（`event/ModTooltipHandler`），玩家把鼠标悬停在**状态效果本身**上时只能看到「效果名 + 剩余时长」。现按平台各接一条通道：NeoForge 两线用官方事件 `GatherEffectScreenTooltipsEvent`，1.20.1（Forge 无此事件）用 Mixin 改写原版 `EffectRenderingInventoryScreen#renderEffects` 内构造的工具提示列表。各线口径一致：**只在对应语言键确实存在时**追加一行灰色描述，未写描述的效果不加空行。

## 1.3.3

### 内容与平衡性调整

- **风水师「完美帮手」改为把「养精蓄锐」直接拉满**（2026-09-28 用户需求）：对装备「大当家立牌」的玩家施加「白泽赐福」时，不再只 **+1 层**，而是把该玩家的「养精蓄锐」**直接补满到上限 5 层**（新增 `FenSignItem#fillRecharge` 作为「全满」写入入口，与原有「+1 层」共用同一份计数）。tooltip 与手册条目同步。
- **教主「降神」的狐光追加改为「追击」额外伤害**（2026-09-28 用户需求）：获得「降神」的玩家攻击敌对目标时触发「追击」，本次攻击**额外造成**（降神施加者自身攻击力快照 + 当前「狐光」层数）的伤害。⚠️ **这份加伤不再计入攻击力**：改走独立伤害类型（`astral_dice:extra_damage`）在命中落地后单独结算，因此**不再受目标防御力抵扣、也不参与全力攻击等既有倍率**（此前是加进攻击力；顺带消除了「打开卡牌栏看攻击力」误消耗狐光的隐患）。**消耗规则不变**：仍只在攻击**新目标**时消耗 1 层「狐光」，同一目标的后续攻击照常触发追击且不再消耗；攻击新目标时若「狐光」已为 0，则本击不追加（沿用 2026-09-25 口径）。
- **秘密侦探「调查阶段」：原「隐身」整体替换为新效果「隐匿」**（2026-09-28 用户需求）：持有期间**生物无法把该玩家设为索敌目标**（判据只看该效果，不再要求原版隐身）；玩家一旦对**怪物**造成有效伤害（近战 / 远程 / 法术，任意攻击方式均算）⇒ **立即解除隐匿**，并在**骰战中追加目标身上「标记」层数的伤害**（同样走独立伤害类型、不计入攻击力），**持续到调查阶段增益结束**。四个阶段的时长**统一为 1:00**（原 I / II / III 分别为 0:15 / 0:20 / 0:30）。新效果图标沿用原版隐身图标；手册与 tooltip 条目同步。
- **枪匠「破绽」文案去重**（2026-09-28 用户需求）：主动与被动中重复出现的「会被枪匠闪避；闪避后自动触发反击并获得弱点识破层数加成」统一改写为**「会被自身闪避并触发反击」**（机制未变）。
- **命运的指引：激活期间战斗骰点恒为 6**（2026-09-28 用户需求）：新增「玩家战斗骰点始终为 6」这一能力（与上班族立牌的「下次必 6」同口径：**未装备骰子时仍恒为 0**）。tooltip 的能力清单同步改版：编号 `1./2./3./4.` 统一改为短横杠 `-`，并在第 2 条之后插入该新条目。
- **岿然不动文案精简**（2026-09-28 用户需求）：效果说明前半由「每层护甲 +8（对应骰战防御力 +4）」直接改为**「防御力 +4」**（本次只改文案，底层属性修饰器未变）。
- **蓄力牌文案去掉多余括注**（2026-09-28 用户需求）：删除「（须在赐福前放入卡牌栏）」。
- **史莱姆立牌：移除主动技能的范围治疗**（2026-09-28 用户需求）：删除「以其为中心，对周围 16 格内的玩家 / 宠物 / 可骑乘生物施加瞬间治疗」这一整段（**描述与代码一并删除**）。范围部分只剩「对范围内敌对生物施加缓慢 (1:00)」；主体效果（目标 +3 治愈 + 瞬间治疗）不变。
- **大碗炖肉：移除友方生物治疗并把治愈点提到 2**（2026-09-28 用户需求）：赐福结束时**不再治疗友方生物**；治愈点由 **1 改为 2**，作用对象明确写为**「使自身和 16 格范围内所有友方玩家」**。

- **风水师「白泽赐福」/ 教主「降神」的倒计时启动条件扩为「任意攻击命中」**（2026-09-28 用户需求）：这两个效果的 2:00 倒计时此前要求「近战武器攻击」才启动（见 1.3.2），现在**近战或远程**（箭 / 投掷物 / 法术等由玩家造成的伤害）**只要有效命中目标**即可启动 —— 必须是**有效命中**（伤害真正落地），且目标仍须是骰神赐福的合法目标。计时仍**只启动一次、全程不重置**（后续命中不续时）。

### BUG修复

- **修复动作栏（ActionBar）的文案染色与文本丢失（2026-09-29 玩家报告）**：
  ① **文本丢失** —— 秘密侦探立牌「隐匿行动」与占星师立牌「虚弱印记」两条成功提示所引用的语言键
  （`msg.astral_dice.bonnie_undercover_applied` / `msg.astral_dice.haiqing_weak_mark_applied`）**三个版本全部缺失**，
  确认目标后动作栏显示的是一串裸键而不是句子；已按同类消息的措辞补齐中英日三语。
  ② **染色断层** —— 11 条动作栏文案内部自带 `§e…§7` 色码，而发送端统一用 `withStyle(YELLOW)` 着色，
  于是 `§e` 在黄底上是空操作、收尾的 `§7` 反而把后半句重置成灰色，出现「**前半黄、后半灰**」的断层
  （人偶师 / 风水师 / 怪力侦探 / 教主 / 蛟龙 / 鼠鼠救我 等）。按既有口径（**文案不带任何 `§` 码，
  整条由外层颜色统一控制**）清除全部内嵌色码。
  ③ **配色不统一** —— 按既有裁决「拒绝 / 阻止类必须为红色」，把 11 条此前仍是黄色的拒绝类提示
  （忍者立牌三条「未释放」、绿洲女王临时牌上限 / 空位不足、经商立牌无可兑换星光、怪力侦探地面受阻 / 无目标、
  人偶师末影珍珠被禁、教主降神生效中、蛟龙强制冷却）改为**红色**；「电流核心」由 **AQUA 青色**拆分为
  拒绝时红（充能不足）/ 成功时黄（冷却立即完成）；各线的「蛟龙强制冷却」配色此前互不相同
  （1.21.1 与 26.1.2 为青、1.20.1 为白），现统一为红。
  ④ **两条并行通道合并** —— 安全气囊触发、钱包存取反馈、卡牌栏「需要佩戴骰子」、客户端「本轮出牌数已用完」
  四处走的是原版覆盖层（**白色**、绘制在 `guiHeight-68`、原版计时），而其余约 60 处走模组自己的动作栏
  （带样式、`guiHeight-58`、时长可配置）⇒ 同一条 UI 由两套系统渲染，颜色与位置都不一致；
  现已统一到模组动作栏通道并着色（安全气囊 / 钱包为黄，「需要佩戴骰子」/「出牌数已用完」为红）。

- **四个「受击类」效果此前可被环境伤害与自伤触发，现收紧为「只有敌对目标的攻击才算」**（2026-09-29 玩家反馈 ⇒ 全量反查后一并修复）：
  四者的原判据是「玩家受到**任何**伤害」，于是摔落 / 仙人掌 / 着火 / 溺水 / 饥饿等**环境伤害**，以及本模组「符卡-祸」
  每 2:00 对持有者的自身真伤（伤害源**无实体**、不构成任何人的攻击）与玩家自伤，全都能触发它们 ——
  玩家完全不接触敌人即可白拿收益（星币不设上限，等于可刷）：
  ① **缓冲盾牌**（治愈流派筹码）：受击的 +2 治愈 / +3 星币；
  ② **鼠鼠护盾**的「反击」：被任意生物攻击都会消耗 1 层反击 —— 队友玩家、已驯服的宠物、未激怒的中立生物的攻击同样消耗，
  且反击会打在友军身上；
  ③ **史莱姆立牌**「细胞分裂」：受击的 +1 层治愈与主动技能 −10 秒冷却；
  ④ **吸血鬼立牌**「汲取」（受伤一侧）：按本次伤害一半回血。
  现四者统一收紧为**只有敌对目标的攻击**才触发，判据三条缺一不可：存在**实际攻击者**（排除环境伤害与无来源真伤）、
  攻击者不是自己、攻击者对该玩家构成**敌对目标**（敌对生物、中立生物（宠物除外）、被激怒的可驯服动物，
  以及「非同队伍且曾主动攻击过你的玩家」）。②③④ 三者的说明文案与手册条目一并同步
  （②「被攻击时消耗该层」；③ 由「受到伤害时」改为「被敌对目标攻击时」；④ 由「受伤时」改为「被敌对目标攻击时」）。
  ⚠️ **人偶师立牌「魔女漂浮」不在此列**：其文案本就写明「**任何**对你的近战攻击都会被闪避」，经确认属**特性**、维持不变。

### 工程

- **修正本机整合包部署目标（2026-09-29）**：1.20.1 与 26.1.2 两线的 `pushToGame` 指向的整合包目录在本机**已不存在**（`1.20.1 模组测试` / `26.1.2 模组测试` —— 整合包目录已被重命名为带平台后缀的名字），两个任务因此一直在打印 `pushToGame: pack dir not found, skipped`、**静默不部署** —— 整合包里的 jar 停在上次路径仍存在的时刻。现改为与磁盘实况一致的 `1.20.1-Forge 模组测试` / `26.1.2-NeoForge 模组测试`。**纯构建脚本改动**：不 bump 版本号、不改变产物、对玩家不可见。教训已记入 `AGENTS.md`：`packModsDir` **禁止按命名规则推测** —— 换机或整合包改名后必须 `ls D:/.minecraft/versions/` 核对磁盘上真实存在的目录名，并在构建日志里确认出现 `pushToGame: pushed … -> <目标>` 一行（**每一条线都要各看一遍**），只看 `BUILD SUCCESSFUL` 会漏掉静默跳过。

## 1.3.2+fabric_1.20.1

> **Fabric 1.20.1 移植线首版**（2026-09-29）。内容与三条生产线（NeoForge 1.21.1 / Forge 1.20.1 / NeoForge 26.1.2）
> 的同期版本**功能对等**，仅加载器不同（版本号以 `+fabric_1.20.1` 后缀区分）。
> ⚠️ 本线为**移植/测试线**：在 GitHub 上以 **pre-release** 发布，不进入 Latest。

### 内容与平衡性调整

#### 物品、筹码与交易

- **（平台差异）赏金奖励池联动不再提供**：Bountiful 没有支持 1.20.1 的 Fabric 版本，故本线不发布赏金法令与奖励池数据，
  手册中的对应联动条目也已移除。
- **（平台差异）与 Iron 的法术与魔法书的联动不再提供**：该模组没有支持 1.20.1 的 Fabric 版本，故「命运的指引」的
  对应说明不再显示；远程 / 魔法伤害的识别范围仍覆盖原版与其余受支持的法术模组。

#### 状态、存档与同步

- **（平台差异）饰品栏改用 Trinkets**：饰品的装备方式、槽位图标与界面位置与 Forge 版不同；数据包槽位定义随平台调整。
- **（平台差异）玩家存档数据格式不同**：本线的持久化数据由 Fabric API 的附件机制承载，**与 Forge / NeoForge 版本的
  存档数据不通用**（跨加载器迁移存档不受支持）。

### 已修复BUG

- **一批在移植过程中未接通的机制已全部接通**：首次开启战利品箱的赠礼、末影珍珠落地的免疫窗口、跃迁引擎经维度门的充能、
  临时牌不可被丢出、白泽赐福的治疗溢出累计、命运的指引进食饱和度翻倍，以及全部物品的模型与合成配方。
- **两个「指定药水」的合成配方恢复精确匹配**：肾上腺素·低（需要再生药水）与心意相连徽章（需要治疗药水）此前只能识别
  「任意药水」（水药水、粗制药水等也能用），现已按配方原意精确匹配，与三条生产线的口径一致。
- **修复「对怪板砖」配方无法合成**：该配方要求材料属于 `#c:bricks` 标签，而 1.20.1 上没有任何模组会提供它，
  条件永远不成立（游戏里不报错，只是永远合不出来）。现由本模组自行提供该标签，砖与下界砖都可用。

### 安装要求

- Fabric Loader 0.19.x + Fabric API（1.20.1 线，0.92.12）
- Trinkets 3.7.2 —— 饰品栏，必需
- Puzzles Lib 8.1.33 + Forge Config API Port 8.0.3 —— 事件桥，必需
- 可选：Accessories 1.0.0-beta.48（安装后优先使用它；与 Trinkets 并存时两条通道同时可用）
## 1.3.2-hotfix

> **仅 1.20.1 线**的定点热修（`1.3.2-hotfix+forge_1.20.1`）；1.21.1 与 26.1.2 两线的版本号与产物**保持不变**。
> 该热修随 tag `1.3.2` 一并发布（CI 刷新同一个 Release），不影响已发布的 1.3.2 其余内容。

### BUG修复

- **修复 1.20.1 整合包内「已正确安装 Mixin Booster 仍报缺少 mixinbooster、游戏拒绝启动」的问题**（2026-09-29 玩家反馈 ⇒ 实机定位）：
  根因不在玩家 —— 整合包里若含 **Sinytra Connector**（Better MC/BMC4 等常见），Connector 自带的 Mixin 运行时会接管运行时，
  **Mixin Booster 会主动让位**（实机日志：`[mixin-booster/]: Disabling Mixin Booster in favor of Connector`，该判定写在 Booster 自己的
  `MixinTransformationService` 里）⇒ `mixinbooster` 这个 mod 条目**根本不会注册**。而 1.20.1 侧此前把它声明为 FML **强制依赖**，
  于是 FML 在依赖排序阶段直接以「Missing or unsupported mandatory dependencies: `mixinbooster` … Actual version '[MISSING]'」硬拒启动，
  **玩家装了前置也进不去游戏**。
  现改为「**Mixin 运行时二选一**」：`mixinbooster` 降为**非强制依赖**（仍保留版本下限 `[0.1.3,)`，装了旧版依旧报错），
  由新增的运行时门控在通用初始化阶段判定 —— **有 Mixin Booster 时照旧用它；有 Sinytra Connector 时改用 Connector 提供的 Mixin；
  两者都没有才拒绝启动**并上屏说明（保留「绝不静默失效」的承诺：缺运行时会让 18 处 Mixin 悄悄不生效，那比拒绝启动更糟）。
  ⚠️ 由此口径变化：**1.20.1 不再需要「必须安装 Mixin Booster」** —— 整合包自带 Sinytra Connector 的玩家无需额外安装任何前置。

## 1.3.2

### 新增内容

#### 战利品与世界

- **新增「初次冒险赠礼」：玩家在本存档开启的第一个战利品箱子必定包含 1 个骰子**（2026-09-27 用户需求）：
  玩家进入一个新世界、开启自己的**第一个战利品箱子**时，箱子中**必定**出现 **1 个骰子（`astral_dice:dice`）** ——
  优先放进**随机空槽**；若整箱已被战利品塞满（整合包装了很多模组时很常见），则**强行顶掉一个随机槽位**，
  保证骰子一定到手。**同一玩家在同一存档只享受一次**：判定标记存在玩家存档数据里，所以**换存档会重新计数**，
  而**死亡重生或跨维度不会重复发放**。只对「战利品箱子」生效（战利品表位于 `chests/` 下的箱子、陷阱箱、木桶、
  潜影盒、漏斗与运输矿车；丛林神庙发射器除外），玩家自己摆放的箱子不会触发。

- **自定义音效**：新增 `skill_use`（主动技能生效，含进入目标选择器）、`glass_dice_broken`（佩戴玻璃骰子死亡）、`megas_blast`（轨道轰炸命中，在命中位置播放）；效果牌使用音统一为 `effect_card_use`（狂暴 / 王之力 / 岿然不动 除外）；活体书页与符卡-祸 的命中音替换为新素材，按 8 点伤害分档并在被击中位置播放。

- **机械师立牌（传奇）**：主动「轨道轰炸」—— 指定一个敌对目标，随后**按「快捷栏 → 副手 → 背包」的顺序取用卡牌**（**取至基础总伤害达单轮上限即停，多余卡牌保留**），对指定目标及其周围 12 格范围进行轨道轰炸。每取用 2 张卡牌增加 1 次轰炸次数（上限 10 次）；单次轰炸命中范围内随机 1 个怪物并造成 2 点基础伤害，另加等于所取用战斗牌费用总和的额外伤害。被动「物资补充」：物品栏手牌数不足 6 张时，每 1:00 自动获得 1 张随机卡牌。单次释放取用 6 张及以上卡牌时触发「精准打击」，使被命中目标受到的轨道轰炸伤害每层 +1，**永久持续直到其死亡**（该加伤**独立于**单次 80 / 单轮 800 上限）。


### 内容与平衡性调整

#### 卡牌

- **战斗牌 / 效果牌品阶重排**（2026-09-28 用户裁决）：**攻击-中 / 大 / 特大**与**防御-中 / 大 / 特大**统一为**蓝色（稀有）**（原为 白 / 蓝 / 紫，防御侧同为 白 / 蓝 / 紫）；**狂暴**、**以毒攻毒**、**你有我有**由**紫（史诗）下调为蓝（稀有）**；**王之力**由**金（传奇）下调为紫（史诗）**。赏金奖励池 `astral_rews` 中这 10 条目的数据层 `rarity` 字段已同步（`RARE` / `EPIC`），`scripts/verify/verify_bountiful_pools.py` 各线 **ALL OK**（集合、跨线 md5、价值平衡式全部通过）。⚠️ 其 `unitWorth`（赏金收益）**本轮未改**：按 AGENTS 的「同品质价值带」约定，这 9 张下调档位的卡现值已越带（属**约定层面偏差、非守门失败**，守门不校验档位↔价值），是否按新档位重映射待裁决。

#### 筹码与资源

- **空白筹码的战利品获取概率略微提高**（2026-09-27 用户需求）：空白筹码在**埋藏的宝藏**中仍为 **100% 必出**；
  其余战利品箱子（战利品表位于 `chests/` 下者）新增 **3%** 概率掉落 —— 此前除埋藏宝藏外**没有任何箱子**
  会出空白筹码。

- **战利品箱新增「玻璃骰子」掉落**（2026-09-27 用户需求）：玻璃骰子（`astral_dice:glass_dice`，T1 黄金档）
  现在会从战利品箱子中开出 —— 普通箱子 **2%**，**末地城**宝箱 **5%**，每次 1 个。此前战利品箱
  **完全不出任何骰子**（骰子只能靠合成与赏金奖励池获得）。与「初次冒险赠礼」互不影响：首箱仍 100% 额外给
  1 个基础骰子，玻璃骰子按自身概率独立判定，两者可能同时出现在同一个箱子里。

- **机械师立牌「轨道轰炸」**：战斗牌费用加成为 **1 费 = 1 点伤害**（原 1 费 = 2 点）；目标选择器半径 **32** 格（原 16 格）；**单次轰炸伤害上限 80 点、单轮（一次释放）总输出上限 800 点**。

- **机械师立牌「轨道轰炸」改为「按伤害上限取牌」**（2026-09-28 用户需求）：释放主动技能时不再**无脑烧光全部手牌**，而是按 **快捷栏 → 副手 → 背包** 的顺序逐张取用，**基础总伤害一旦达到单轮 800 点上限就立即停止取牌，多余卡牌原样留在物品栏**（此前会为打满伤害而白白烧掉）；若把全部卡牌取完仍达不到上限（例如清一色 0 费牌），则按原口径**全部用掉**。轰炸次数与伤害都只按**实际取用**的卡牌计算，「精准打击」的触发门槛（实际取用 ≥ 6 张）同样如此。tooltip 与手册条目同步改写为更简短的玩家口径（「消耗物品栏中的卡牌……达到上限后不再消耗卡牌」）。

- **「精准打击」改为真·无限时长，且加伤独立计算**（2026-09-28 用户需求）：时长由 `Integer.MAX_VALUE` 改为原版的无限时长（`INFINITE_DURATION`），在目标死亡前**永久有效**；其**每层 +1 的加伤不再占用**单次 80 / 单轮 800 的额度 —— 两条上限**只约束基础部分**（额度也只按基础部分记账），精准打击的加伤**另算**。副作用（有意）：基础额度用尽后，剩余轰炸仍会以纯「精准打击」加伤造成伤害（层数只有个位数，量级很小）。该效果的整句说明文字（`effect.astral_dice.precision_strike.description`）已一并移除，避免与 tooltip 重复。

- **手电筒-强光：星光改为「击杀」触发**（2026-09-28 用户需求）：获得星光的条件由「攻击单个敌对目标（同一目标仅一次）」改为「**击杀**不少于 **20 血**的敌对目标」，每次 +1 星光；判据与「诅咒之剑」一致（比对目标的**最大生命值**）。「击杀」天然一次性 ⇒ 随之取消了旧的 UUID 去重记录与「已记录目标满 256 个后不再发放」的隐性截断。**每 4 层星光 +1 点攻击伤害的加伤机制不变**。

- **星币锤（星光流派筹码）**：启动门槛改为**持有至少 32 枚星币**（原为「超过 20 枚」），每次进入骰神赐福消耗 **18** 枚星币（原为 6 枚），攻击伤害加成**上限 100**（仍按持有星币总数的 30% 计算，超出部分不再累加）。

- **绿洲女王立牌（稀有）「女王特权」的空槽门槛回调为 3**：释放主动技能所需的主物品栏空格由 2 改回 **3** —— 与「每次固定发放 2 张战斗牌 + 1 张效果牌」对齐、空格不足时**拒绝释放**且不消耗冷却、不施加效果；提示文案同步改为「需要 3 个空格」。

- **风水师「白泽赐福」与教主「降神」的计时器不再绑定骰神赐福**（2026-09-27 用户需求）：两个效果此前都是「持续到受术者的下一次骰神赐福结束」，时长会跟着骰神赐福的节奏漂移，骰神赐福一结算就可能当场失效。现在两者统一改为**固定 2:00**，且**计时在被施加者首次进行合格近战攻击后才开始** —— 效果本身**立即生效**（施加当下就已经起作用），但那 2:00 的倒计时**要等第一次近战命中才开始走**。合格攻击的判定 = **近战武器攻击**（剑 / 斧 / 重锤 / 三叉戟），且目标须为玩家、敌对生物或 Boss —— 与骰神赐福用的是同一道闸门，所以远程击杀不会启动计时。计时**只启动一次、全程不重置**（后续命中不会续时）。倒计时归零时移除效果，并**按原有口径连带移除**它给的一切（白泽赐福移除转化来的攻击力；降神移除施加者的攻击力 / 防御力加成）。效果与计时是两份独立状态，「已生效但尚未开始计时」这一中间态按设计表现为**看起来是无限时长的图标**。

- **「敌对目标」的口径新增一类：可驯服但尚未驯服、且会被激怒的生物**（2026-09-27 用户需求）：此前的判定是「敌对生物 ∪ 中立生物（宠物除外）」，只按 `TamableAnimal` 排除**已驯服**的宠物 —— 但**未驯服的**羊驼 / 行商羊驼这类生物，虽然**可被驯服**却是靠「被打后被激怒」反击的中立生物，**既没被驯服、也没被激怒、目标选择器就选不中它们**，与「只要会激怒就该算敌对」的直觉不符。现按**能力口径**补上一类：**只要该生物会被激怒**（`getTarget() != null || getLastHurtByMob() != null`）**且并非已驯服**，就纳入敌对目标。⚠️ 实测影响面：新增命中 **羊驼 / 行商羊驼**（原版同时满足「可驯服」与「会被激怒」的非宠物生物就是这两种）。该口径由**前置模组 StarEngine Lib**（`1.0.5`）统一实现（「敌对目标」的唯一入口位于其中），所有依赖它的效果（骰神赐福、法伤加成、目标选择器可选中判定、电磁炮落雷选目标等）一并生效。

- **美工刀 / 手电筒-强光的 HUD 图标改为「跟随骰神赐福显示」**（2026-09-27 用户需求）：这三枚筹码的加成**本来就只在骰神赐福期间才会结算**，但它们的 HUD 状态图标此前并不跟随 —— **美工刀-初级 / 美工刀-锋利**在佩戴且生命 ≥ 60% 时会**一直**显示图标（哪怕当前没有任何可能生效的加成），**手电筒-强光**则**根本没有图标**。现在统一为「非赐福状态即隐藏」：
  - **美工刀-初级（`cutter_ready`）/ 美工刀-锋利（`cutter_blade_ready`）**：显示条件 = 佩戴对应筹码 **且** 生命 ≥ 60%（或处于汲取 `papara_bite`）**且** 当前处于骰神赐福状态；不在赐福状态即隐藏。
  - **手电筒-强光（`flashlight_ready`，本次新增图标）**：显示条件 = 佩戴筹码 **且** 处于骰神赐福状态 **且** 星光达到 4 点（每 4 点星光 +1 点额外伤害，星光不足 4 时**无加伤、不显示**）。
  - 图标本身复用各筹码自己的贴图，不新增美术资源。


### 已修复BUG

- **美工刀的「基础 +2 / +4」此前被错算成「攻击伤害」，现已改回「攻击力」**：2026-09-25 把「星光 / 星币 / 治愈点」三项加伤搬到独立的额外加伤通道时，美工刀的**基础 +2 / +4** 被**连带**搬了过去 —— 于是这 2 / 4 点不再计入攻击力，导致依赖「攻击力快照」的技能（教主立牌降神的狐光攻击基数）少算了这部分。现在严格区分：**基础 +2 / +4 = 攻击力**（攻击力修饰器），**只有「当前治愈点数」= 攻击伤害**（额外加伤通道）—— 两者是**不同的伤害类型**，会分别影响不同的技能表现，因此必须分开结算（佩戴两枚美工刀时，攻击力与治愈点数各自叠加）。筹码 tooltip、手册条目与三语文案已同步。

- **机械师立牌的「精准打击」现在有可见的效果特效**：此前该效果被施加到怪物身上时未开启**粒子显示**，导致效果在世界上**完全不可见** —— 玩家无法判断这次轨道轰炸有没有触发精准打击、目标身上已经叠了几层，观感上等同于「效果不存在 / 打完就消失了」。现在命中目标会持续飘出该效果的粒子，层数越高越容易辨认。效果的持续时间与「永久保留直到目标死亡」的设定未受影响（效果本身一直正常保留，只是此前没有任何视觉指示）。

- **绿洲女王立牌卸下时现在会一并清理「女王特权」与临时牌**：此前卸下立牌只清掉被动折算的护甲，**「女王特权」效果（HUD 倒计时）与全部临时牌都还留在身上**，最长可持续到效果的 3:00 自然到期为止 —— 与其它立牌「卸下即清理」的约定不一致。现在卸下立牌的瞬间即**移除「女王特权」效果**并**清空全部临时牌**（物品栏、副手、已装配到骰子里的、以及打开的卡牌栏与光标上的），与主动技能自然到期、被外力移除、玩家死亡时的清理口径完全一致。

- **战利品箱里本模组物品的出现概率此前被算了两遍，现已回到标称值**：所有原版战利品箱都会同时滚「原版主表」与附加的本模组「星盘表」，而星币 / 空白筹码 / 星盘 / 玻璃骰子这四条池此前**在主表与附加表上各注入了一次**，于是实际概率被整体抬高（星币 5% → 9.75%、空白筹码 3% → 5.91%、玻璃骰子 2% → 3.96%，均约为标称值的两倍；星盘 5.95% → 6.89%）。现在附加表不再被重复注入 ⇒ 各池回到标称概率：**星币 5%、空白筹码 3%、玻璃骰子 2%、星盘 5.95%**（星盘 = 附加表的 5% + 主表的 1%）；**末地城**为星币 9%、星盘 9.75%、玻璃骰子 5%（星盘 = 附加表 5% + 主表 5%），**埋藏宝藏**的空白筹码仍是 100% 必出）。


### 安装要求

- ✅ **前置模组 StarEngine Lib 仍随本模组内嵌 —— 玩家无需单独安装**：产物内自带一份 `starengine_lib`
  （内嵌于 `META-INF/jarjar/`），由加载器在启动时自动载入。
- ⚠️ **本版本起内嵌库由 `1.0.4` 升到 `1.0.5`**：兼容区间随之变为 **`[1.0.5,2.0)`**（与 `mods.toml`
  里声明的前置区间同源）。本版「敌对目标」判定放宽的实现在该库中，**库与模组必须成对更新**。
- ⚠️ **请不要再单独放置 `starengine_lib-*.jar`**：加载器按 modId 去重时**优先采用 `mods` 目录里那一份、
  丢弃内嵌副本** ⇒ 若那份是更旧的版本（`1.0.4` 及更早），会盖掉本模组自带的新库（表现为前置版本不匹配，
  或「敌对目标」仍是旧判定）。**自 1.3.1 起无需再单独安装该库**，1.3.0 及更早才需要。
- 库的源码仓库：<https://github.com/merlin-kitsune/starengine_lib>。

## 1.3.1

### 新增内容

#### 音效

- **新增 8 条自定义音效**（2026-09-24 用户提供素材）：星币钱包**存钱**、取出**星币**、取出**星币袋**、
  **活体书页**命中目标（本次伤害**小于 8**）、活体书页命中目标（本次伤害**不小于 8**）、使用
  **狂暴 / 王之力 / 岿然不动**、对**其他人或目标**使用效果牌、对**自身**使用效果牌。
  素材统一收录为单声道 Ogg Vorbis（`assets/astral_dice/sounds/`：8 个 ogg ＋ 同名 `sounds.json` 声明 ＋
  `SoundEvent` 注册，事件 id 与音频文件名同名）。**存钱 / 取钱**属界面私有反馈，**只发给操作者本人**；
  其余为世界内动作，**附近玩家都能听到**。活体书页那条按**本次命中的完整伤害**（与伤害跳字同值）分档。
  ⚠️ 2026-09-25 用户裁决：**取星币袋**那条偏吵，音量**降低 40%** —— 音量写在原版 `sounds.json` 条目的
  `volume` 字段上（`coin_bag_withdraw` = `0.6`；缺省 1.0、必须 > 0），该字段由原版
  `AbstractSoundInstance#getVolume()` 直接乘进播放增益（`SoundEngine#play` 读的就是它）。

### 内容与平衡性调整

#### 文案与显示

- **临时牌新增 tooltip 提示行**（2026-09-24 用户裁决「临时牌缺少 tooltip 提示」）：战斗牌与效果牌**两个根类**的
  tooltip 都会在最前面多出一行黄字提示 —— 文案「临时牌：不可丢弃或转移，放入其它容器即销毁，女王特权结束后消失」
  （新增 lang 键 `tooltip.astral_dice.temporary_card`，各线 × 中英日，键数 811 → **812**）。
  ⚠️ 提示行**不显示剩余时间**：客户端只同步自己的效果实例（他人身上的效果不同步），显示时间会在看别人容器里的牌时出错。

- **卡牌费用行改用新符号与本地化标题**（2026-09-24 用户裁决）：战斗牌 tooltip 顶部的费用行原先是硬编码的
  `Cost: ⨀⨀⨀`（「Cost」未做本地化，符号是数学运算符 `⨀` U+2A00，部分字体下字形可疑）。现改为
  **本地化标题 +「◆」重复**（每 1 点费用一个 ◆）：中文「费用：◆◆◆」、英文「Cost: ◆◆◆」、
  日文「コスト：◆◆◆」，新增 lang 键 `tooltip.astral_dice.card_cost`（各线 × 中英日）；
  标题与符号仍**整行黄色**，位置不变。

- **五条立牌主动技能 tooltip 改用统一起手式**（2026-09-25 用户裁决「描述过于冗长复杂」）：
  占星师 / 秘密侦探 / 枪匠三条原先都以「激活后进入目标选择模式（30 秒内可选择 16 格内的……），确认后向其施加 X」
  开头，现统一压缩为「**指定一个敌对目标，向其施加 X**」（与教主立牌「指定一个玩家，对其施加「降神」」同形）；
  史莱姆立牌 / 人偶师立牌两条原为「选择任意玩家（或按下鼠标右键对自身使用）：……」，同一口径压成
  「**指定友方玩家或自身，向其施加 / 授予 X**」，并删去右键提示（进入选择模式后 actionbar 本就会提示
  「或按下 鼠标右键 对自身使用」，游戏内不丢信息）。五条的后续效果描述均原样保留；秘密侦探后续的
  「取消或超时不消耗冷却」因所指的选择会话已从文案中移除而删除，枪匠原句的「取消、超时或……」同属
  失去指代，一并精简为「目标已带「破绽」则不消耗冷却」；人偶师正文的「获得 1 张随机卡牌与鼠鼠护盾」
  与开头「向其授予 鼠鼠护盾」重复，去重为「获得 1 张随机卡牌」。
  帕秋莉手册的五条「主动技能」条目**同步同口径**（删去「选择会话持续 30 秒，取消或超时不会进入冷却」），
  并清掉枪匠手册里残留的 Markdown 加粗 `**普通敌对目标**`（lang 值是纯文本，星号会原样显示给玩家）。
  改动覆盖各线 × 中/英/日（10 个键 × 9 个语言文件 = 90 行），键数与占位符/换行/染色码结构均未变。

#### 伤害与结算

- **黑曜石骰子的减伤效果从「火焰伤害 -70%」改为「爆炸伤害 -50%」**（2026-09-25 用户裁决）：此前佩戴黑曜石骰子
  受到的火焰伤害（原版 `is_fire` 标签）减少 70%，现改为受到的**爆炸伤害**（原版 `is_explosion` 标签，TNT / 苦力怕 /
  末影水晶 / 火球爆炸等）减少 **50%**，判定在 `ObsidianDiceItem.isExplosionDamage`（各线同步）；tooltip 与手册文案一并
  由「火焰」改为「爆炸」（键 `tooltip.astral_dice.obsidian_dice_fire` → `obsidian_dice_explosion`，各线三语）。

- **磨刀石「保留 1 血」增加 1:00 冷却，并明确保命优先级「安全气囊 &gt; 磨刀石」**（2026-09-24 用户裁决）：
  磨刀石那条「生命值大于 1 点时，单次所受伤害至多使生命值降至 1 点」此前**没有冷却**，而它的生效条件
  （这一击会打死你）与安全气囊的「致命伤害」完全重叠 —— 结果是戴着磨刀石几乎不会被单次伤害打死，
  气囊（要花 6 层充能 + 1:00 冷却）的资源优势被抹平。现改为**一次保命耗一次冷却（1:00）**：
  只有 cap **实际削减了伤害**时才写入冷却，冷却中该保护不生效（低血量减伤 -2 与攻击力 +4 不受影响）；
  判定与写入都在服务端，新增玩家附件 `whetstone_guard_cooldown_end`（不 `.sync()`）。
  同时把保命优先级写成**显式契约**：**安全气囊 &gt; 磨刀石** —— 致命一击先交给气囊（消耗充能、完全免伤），
  仅在气囊**不可用**（未佩戴 / 冷却中 / 充能不足）时才由磨刀石兜底；气囊接管后本次结算直接返回，
  磨刀石连它的 -2 减伤都不参与。两者同时佩戴时气囊恒为第一顺位。
  文案同步：气囊 tooltip 与手册的「优先于不死图腾与末影骰子」清单补上「磨刀石」，
  磨刀石 tooltip 与手册标注冷却（各线 × 中英日）。

- **「星光 / 星币 / 治愈点」三项加伤改为独立结算的「额外加伤」（新伤害类型 `astral_dice:extra_damage`）**：手电筒（每 4 星光 +1）、
  星币锤（持有星币的 30%）、美工刀（**仅治愈点数**）此前是并进「攻击力」一起算的 —— 于是会被「攻击力快照」类效果
  （教主立牌降神的狐光攻击基数）连带放大。现改为**命中落地后单独结算一段伤害**，不再计入攻击力。
  ⚠️ 该类型与真伤 / 技能类伤害同待遇：**无视护甲值与盔甲韧性、并穿透受击无敌帧**（标称点数原样打出）。
  ⚠️ **美工刀例外（2026-09-28 修正）**：美工刀**只有「治愈点数」那一段**属于本次搬迁；其**基础 +2 / +4 已改回「攻击力」** ——
  两段伤害类型不同、必须严格区分（基础值会被按「攻击力快照」结算的技能读到），此前把基础 +2 / +4 一并并入额外加伤属**过度搬迁**。


- **「敌对目标」的判定口径重写为「敌对生物 ∪ 中立生物（宠物除外）」**（2026-09-24 用户裁决）：此前中立生物**必须已被激怒**（`NeutralMob#isAngry()`）才算敌对目标 —— 于是一头没被激怒的狼、一只没被激怒的铁傀儡 / 北极熊 / 蜜蜂在你眼里都「不算敌对」，只有先挨它们一下才会变成敌对。现改为**中立生物一律计入，仅排除已驯服的宠物**（`TamableAnimal`，即狼 / 猫 / 鹦鹉）。⚠️ 实测影响面：原版同时具备「中立生物」与「可驯服」两种身份的只有**狼**，所以这条实际等价于「**未驯服的狼现在算敌对目标，驯服后不算**」。该口径由**前置库** `starengine_lib` `1.0.3` 统一实现（「敌对目标」的唯一入口 `combat/HostileTargets`），所有依赖它的效果（骰神赐福、法伤加成、目标选择器可选中判定、电磁炮落雷选目标等）一并生效。
- **贯穿之铳移除「已使用伤害效果牌」前提**（2026-09-24 用户裁决「使其与忍术飞镖判定保持一致」）：原先它还要求「身上带着伤害类效果牌生效」（对怪激光 / 对怪板砖 / 轨道炮 / 定向爆破四个效果之一，或本次命中就是活体书页的法伤），使**先打出去的普通箭矢 / 投掷物 / 联动模组法术**拿不到加成。现改为：**只要佩戴贯穿之铳并对目标造成远程 / 魔法伤害即生效**。⚠️ 与忍术飞镖现已**完全同形** —— **不再做任何目标范围判定**（2026-09-24 用户裁决「目标判定也应当与忍术飞镖一致（包括中立目标）」）：旧实现额外要求「目标必须是敌对目标」，而该判据比法伤链的 `isBlessingTarget` 闸门**更窄**，使**非同队但从未攻击过你的玩家**与**非 `NeutralMob` 的中立生物（山羊 / 羊驼 / 狐狸等）**只吃忍术飞镖、不吃贯穿之铳。目标侧现统一由该闸门把关。tooltip 与手册条目已同步删去「敌对」限定。

- **四张伤害效果牌与电击手套的文案改为「远程和魔法伤害」开头**（2026-09-24 用户裁决）：原先写「**对敌对目标**造成的远程和魔法伤害 +N」，而实现上它们只要求「本效果在身」、**不做任何目标判定** —— 文案比实现窄。现统一改为以「远程和魔法伤害 …」开头（定向爆破与电击手套的波及描述亦由「其他敌对目标」改为「其他目标」），tooltip 与手册条目同步。
- **星币锤每次进入骰神赐福消耗 3 → 6 星币**（2026-09-24 用户裁决）。
- **标靶筹码不再把标记施加到「本次正在攻击的那个目标」**（2026-09-24 用户裁决）：改为在**本次攻击目标之外**选最近的敌对目标 —— 否则标记永远落在自己正在打的那只身上，失去「另立靶子」的意义。tooltip 与手册同步说明。
- **魔法箭袋：判定改为「必须先用过伤害效果牌」+ 文案按玩家原文重写**（2026-09-24 用户裁决第二版）：① 追踪**只统计伤害效果牌**（对怪激光 / 对怪板砖 / 轨道炮 / 定向爆破 / 活体书页，判定 `BaseEffectCardItem.isDamageEffectCard`），非伤害类效果牌不再参与；② **取消**首版「活体书页命中即必定触发」的例外 —— 活体书页本身虽计入该集合，但仍须「先使用过一张伤害效果牌」；③ 触发要求「对**已有标记**的目标造成远程 / 法术伤害」；④ 文案重写为「使用伤害效果牌，并对已有标记的目标造成远程或法术伤害后，返还第一张使用的效果牌并对目标施加 1 层标记。每 30 秒只触发一次」（tooltip 与手册同步）。
- **智能手表：物品栏卡牌补充阈值 10 → 6 张**（2026-09-24 用户裁决）。

#### 立牌与状态

- **临时牌新增「自毁机制」：被第三方容器（AE2 存储 / 机械动力物品舱口等）收走后再也不能"留着以后用"**（2026-09-24 用户实报「无法阻止临时牌被放入 mod 容器，导致临时牌永不消失」）：
  先说结论 —— 这类插入在**通用层面拦不住**：已实测 NeoForge 自己的 `ItemStackHandler#insertItem` **只**问
  `isItemValid`（缺省恒真）、**不**问物品的栈级钩子 `ItemStack#canFitInsideContainerItems`（只有
  `ComponentItemHandler` 会问），而 AE2 的存储总线直接写自己的存储实现、机械动力的仓库 / 舱口走
  `IItemHandler#insertItem` ⇒ 既有两道槽位守卫与栈级钩子对它们全都无效。故改为**拦不住就自毁**：
  - 新增数据组件 `temporary_card_expires`（long，绝对 `gameTime`，**仅持久化、不上网**）：发牌时写「现在 + 3:00」，
    让临时牌**自带**一个不依赖玩家的到期刻 —— 这是唯一能对"够不着的场景"做出判定的信息；
  - 新增自毁巡查（每 20 tick，`TemporaryCardUtil#purgeOutOfPlace`）：① **当前打开的任意容器菜单**里，
    非「玩家物品栏 / 副手 / 手中 / 本模组卡牌栏」槽位上的临时牌**立即销毁**，合法槽位上的牌按到期刻收口；
    ② 玩家附近 16 格内的**地面掉落物**直接 `discard`；
  - **三个对齐点**（`realignExpiry`：以效果实例剩余时长为唯一真值重写到期刻）：发放、**再次释放**
    （需求「再次释放把有效期重置为 3:00」对**已存在**的牌同样成立）、**玩家登录**（抵消"效果时长离线冻结、
    而绝对时刻照走"的墙钟漂移）。
  ⚠️ **明确够不着的地方**：第三方存储**内部**（AE2 网络里的存储元件、没打开的仓库）不会被主动清空 ——
  我们既扫不到也不该去扫。后果是它可能占着对方一个格子，但**任何一次取出**（落到物品栏 / 外部槽位 / 地面）
  都会在下一次巡查被销毁 ⇒ 「永不消失」不再成立。旧存档里没有到期刻的牌按「不设限」处理（不凭空定一个过去时刻，
  否则重登即被清），仍受死亡 / 效果结束 / 非法位置三条既有收口。

- **游戏大师立牌「鼠鼠护盾」：单次超过黄心的伤害不再穿透到红心**（2026-09-24 用户裁决）：护盾仍是 **5 黄心（10 点吸收）**、黄心打空即消失，
  但此前一发超过黄心的伤害只被吃掉「能吃的部分」，**超出的部分照常扣红心**（5 黄心挡不住一发 200 伤害里的 190）。
  现改为：**只要还有黄心，这一击就被完整吸收** —— 超出的部分被丢弃，只消耗掉剩余黄心；黄心打空后护盾照旧消失。
  顺带保证**保命类筹码**（安全气囊 / 磨刀石 / 怪力侦探减伤）不在这类「被护盾完整吃掉」的一击上白扣充能。

- **怪力侦探 / 人偶师立牌配方调整**（2026-09-25 用户裁决）：怪力侦探立牌的骰子由**钻石骰子**改为**紫晶骰子**
  （网格 `PBP/AEA/IDI` 不变）；人偶师立牌的两个**线**位改为**黄金星盘**、骰子由**黄金骰子**改为**紫晶骰子**
  （网格 `SQS/LEL/TDT` → `GQG/LEL/TDT`）。两条原分属「钻石骰子 + 黄金星盘」与「黄金骰子（无星盘）」档，
  改后**不再有同档伙伴**（本仓首两条以紫晶骰子为材料的配方）；两条立牌的**品质后来又有调整** —— 怪力侦探与人偶师
  都改成了**奇特**（见上「奇特」条目；游戏大师曾被误改成奇特、已改回史诗）。
  帕秋莉手册里两条的配方说明已同步更新。

#### 筹码与资源

- **赏金奖励池开放「传奇」档，并排除「巅峰」与「奇特」**（2026-09-25 用户裁决「加入传奇物品，排除巅峰和奇特」）：
  `astral_objs` 增 3 枚传奇骰子（`netherite_dice` / `crimson_dice` / `ender_dice`，价值 24000）、
  `astral_rews` 增 3 枚传奇骰子（12000）＋ 7 张传奇立牌 ＋ 18 枚传奇筹码（各 10000）⇒ 池规模 **`objs` 13→16、`rews` 95→123**；
  「不进池档」由原来三档（传奇 + 巅峰 + 奇特）收窄为**两档（巅峰 + 奇特）**——这两档没有数据层 rarity 对应值，入池即失效。
  传奇档价值带为本次新定（骰子 24000/12000、筹码与立牌 10000），价值平衡式随之变为
  `传奇骰子(objs) 24000 ≥ 传奇骰子(rews) 24000 × 0.9 = 21600` ✓。
  ⚠️ **顺带修掉一处各线不一致**：26.1.2 的 `astral_rews.json` 此前既残留两张**专属牌**（按用户裁决「专属牌严禁经立牌以外的
  任何途径获得」不得入池），又缺 4 条另两线已有的非专属条目 ⇒ 本批一并收敛，**三份池文件与悬赏令现各线逐字节相同**。
  专属牌（`is_exclusive.json`，当前 6 项）仍一律不进任何池。


- **稀有度系统改为「自有 5 档 + 原版普通」**（2026-09-25 用户裁决）：不再沿用原版 `COMMON`/`UNCOMMON`/`RARE`/`EPIC` 那套"借用"，
  改为把 **5 个自有等级扩展进原版 `Rarity`**：**稀有（水蓝）/ 史诗（粉紫）/ 传奇（金）/ 巅峰（亮红）/ 奇特（彩虹）**；普通仍用原版 `COMMON`。
  ⚠️ **2026-09-25 二次修正**：**稀有 / 史诗改用原版 RARE / EPIC 的配色** —— 水蓝 `#55FFFF`（= `ChatFormatting.AQUA`）
  与粉紫 `#FF55FF`（= `ChatFormatting.LIGHT_PURPLE`），替换首版偏淡的自选色 `#8FD3FF` / `#E3A6FF`。
  **玩家可见变化**：① 传奇档由原来的"黄"（借用 `UNCOMMON`）变为**金**；② 新增最高档**巅峰（亮红）**，
  **下界之星骰子**成为首个（当前唯一）巅峰物品；③ **附魔不再让档位升一档**（自有档不在原版那条 switch 里）；
  ④ **稀有 / 史诗的颜色改为原版 RARE / EPIC 那两个色**（更饱和的水蓝 `#55FFFF` 与粉紫 `#FF55FF`）。
  机制：等级、常量名、序列化名与**颜色码的唯一权威**落在前置库 `starengine_lib`（`item/Rarity` + 三平台 `item/AstralRarities`），
  本模组只声明 `META-INF/enumextensions.json`（NeoForge 两线，`mods.toml` 的 `enumExtensions=` 键）并在 `ModItems` 里调用
  `AstralRarities.rare()/epic()/legendary()/pinnacle()`；Forge 1.20.1 走 `Rarity.create` + `IExtensibleEnum`（库侧静态初始化登记）。
  tooltip 名称行的颜色由**原版链路**自动套用（本模组无染色代码，改色只改库里的那一个常量）。
  ⇒ 前置库版本随之 **1.0.3 → 1.0.4**（兼容区间收紧为 `[1.0.4,2.0)`；库仍内嵌，玩家无需单独安装）。

- **新增第 5 档「奇特」（彩虹流动的提示框边框）**（2026-09-25 用户裁决「试验能否创建彩虹色边框；若可行，该档定为奇特」）：
  本档**没有单一颜色** —— 它的提示框那圈**边框**会沿色环流动（周期 3 秒）。实现面：原版 tooltip 的边框颜色**与稀有度无关**
  （`TooltipRenderUtil` 硬编码边框色），而 `Rarity#getStyleModifier()` 只管物品名那一行 ⇒ 边框按档位上色必须自己加客户端钩子：
  1.21.1 与 1.20.1 用 `client/RarityTooltipFrame` 挂 `RenderTooltipEvent.Color#setBorderStart/setBorderEnd`；因为 tooltip
  **每帧重绘**（`AbstractContainerScreen#renderTooltip` 每帧调用）⇒ 该事件每帧都发 ⇒ 按当前时间算色即得**流动彩虹、零 Mixin**。
  物品名那一行用**亮红**（与巅峰同色 `#FF4D4D`，见库 `item/Rarity`；2026-09-25 用户裁决「奇特文字改亮红、边框不动」）。
  **本档现有 8 件物品**（2026-09-25 用户裁决「将所有专属牌，以及怪力侦探和人偶师改为奇特」）：6 张**专属牌**
  （`is_exclusive.json` 全表）+ **怪力侦探**（`sherry_sign`）+ **人偶师**（`hanna_sign`）。
  ⚠️ **2026-09-25 修正**：上一批把「人偶师」误认成 `ren_sign`（那其实是**游戏大师**）⇒ 游戏大师被误改奇特、人偶师漏改；
  本批纠正 —— **游戏大师改回史诗**（按 EPIC/1800 加回赏金池）、**人偶师改奇特**（按「奇特不入池」从各线 `astral_rews` 移除，
  守门 `$EXCLUDED_TIERS` 含 `BIZARRE`，池里留着会 fail-loud）。想手工验证任意物品：`/give @s <物品>[minecraft:rarity="astral_dice:bizarre"]`。

- **提示框边框策略修订：同色约定作废，稀有/史诗退回原版，传奇/巅峰/奇特自定义（改回两色渐变，放弃 Mixin 自绘顺时针）**（2026-09-25 用户二次 + 三次裁决）：
  用户以原版稀有物品实测定调 —— **原版边框与文字本就不同色**（截图「神秘蠕虫」：文字水蓝、边框紫蓝）⇒ 早前「文字与边框
  严格同色」的约定**作废**。新策略：**稀有 / 史诗完全不干预边框**（原版紫蓝渐变保留、只染物品名，观感与原版 RARE/EPIC 一致）；
  **传奇 / 巅峰**边框 = 档位色单色（金 `#FFC24B` / 亮红 `#FF4D4D`，与物品名同色）；**奇特 = 两色流动渐变** ——
  `RenderTooltipEvent.Color` 只给「顶/底」两色（原版画成「上横线 = start、下横线 = end、左右竖线竖直渐变」），
  奇特把 `rainbowBorderStart/End` 写进起/止色 ⇒ 颜色随时间沿色环流动。
  实现面：`client/RarityTooltipFrame`（1.21.1 / 1.20.1，`@EventBusSubscriber(Dist.CLIENT)` + `RenderTooltipEvent.Color`）——
  用 `AstralRarities.tierOf` 反查档位，稀有/史诗/原版/其它模组 **return 不动**，传奇/巅峰 = `frameColor(now)` 单色，
  奇特 = `rainbowBorderStart/End` 两色。**26.1.2 不接**（该线边框是九宫格贴图、无颜色事件 ⇒ 保持原版贴图）。
  ⚠️ 三次裁决前曾走过一轮「Mixin 自绘顺时针彩虹」（`TooltipBorderMixin` + `RarityBorderRenderer`），因各线都有 lambda 包裹 /
  签名陷阱（生产字节码只有 6 参 `renderTooltipBackground`）且实机「动态渐变无效」，**已整条删除**。
  缺陷二保留（**根因在第三方模组，不在本模组**）：整合包 `狐の航空学 Voxy Edition` 装的 **Tooltip Overhaul 2.0.4 自己画整个提示框**，
  完全不调 `TooltipRenderUtil` ⇒ 本模组的事件被忽略；而它对**非原版稀有度**一律用兜底调色板
  （`Palette.CUSTOM_RARITY` 默认 = 金 `0xFFE8B84A`）⇒ **自有档位全部拿到金色边框**，看起来就像「染色把边框全变成金色」。
  对策 = 按该模组**官方的资源包扩展点**内置一份 `assets/astral_dice/tooltipoverhaul/custom_frames.json`
  （按 `Rarity#name()` 匹配、`gradientType:"custom"` + 显式三色覆盖兜底调色板）：**稀有 / 史诗 = 照抄 TO 画原版档的确切调色板**
  （RARE = 蓝 `#4D9BE8` / `#2B66B5` / `#123A6B`、EPIC = 紫 `#B14BE0` / `#7A28A8` / `#431463`，反汇编 TO jar 的 `TooltipsConfig` 默认值取得；
  ⚠️ 上批「删条目 = 退回原版」是错的 —— TO 用 `==` 比原版枚举，自有枚举永远掉金兜底 ⇒ 删条目反而让稀有/史诗变金框），
  **传奇 / 巅峰 = 档位色**（与文字同色），奇特 = **静态三段彩虹渐变**（`#FF2626` / `#26FF26` / `#2626FF`，取自库 `hsvToRgb` 的相位 0 / 1/3 / 2/3）——
  ⚠️ 该模组**没有逐帧动画能力**（特效与调色板全查过，无 rainbow），故流动渐变只在没有它的环境里成立。
  文件在各线同字节；未装该模组的线/包不受影响（惰性数据）。
  顺带取得的**实测事实**（写进 AGENTS）：扩展档位**确实进了**原版 `Rarity.CODEC` 与 `BY_ID` ⇒ 数据组件能携带自有档位并跨网络同步到客户端
  （用例 `RARITY-SYNC-1.21.1` 实证）；⚠️ 原版档位序列化名**不带命名空间**（`rare`），自有档位**带**（`astral_dice:rare`）。

- **飞星（紫色 / 金色）的落体参数、粒子发光与目标档位调整**（2026-09-24 / 09-25 用户裁决：「高度提升 3 倍，下落速度加快到 6 倍，双飞星间隔加快到 2 倍；飞星应当只对敌对目标生效」、「飞星筹码的粒子效果没有发光效果，但是活体书页有，应当补齐发光」、「描述中『且不对其发动攻击』实际上是无效的，索性连带描述和代码一并删除」）：
  - **高度提升 3 倍**：落体行程 = 旧口径 × **3.6**（历史提速 1.2 × 本次抬高 3.0）⇒ 以 1.95 格高的僵尸计，起点自其头顶再上抬 **7.29 格**（原 2.43 格）；
  - **下落速度加快到 6 倍**：行程 ×3 且**时长减半**（`FALL_TICKS` 20 → **10 tick**，即 0.5 秒落地）⇒ 每 tick 下落距离恰为原口径的 6 倍（0.1215 → 0.729 格 / tick）；
  - **双飞星间隔加快到 2 倍**：`VOLLEY_GAP_TICKS` 20 → **10 tick**（0.5 秒）⇒ 两枚同装时紫色 `t=0→10` 命中、金色 `t=20→30` 命中；
  - **只对敌对目标生效**：目标判定回到 2026-09-24「中立生物一律计入」那次重写**之前**的判据 —— 中立生物须**已被激怒**（`NeutralMob#isAngry()`）才算敌对，于是**未激怒的狼 / 铁傀儡 / 北极熊 / 蜜蜂不再触发飞星**；敌对生物（含**平静时**的末影人 / 僵尸猪灵 —— 它们同时实现 `Enemy` 与 `NeutralMob`，故判据先看 `Enemy`）与消费方额外声明者（试验假人）照常计入。
    ⚠️ 这是对全局唯一入口 `HostileTargets#isHostile` 的**有意收窄**（不是漏用入口）：重写后的宽口径是为**主动技能**的释放目标判定（秘密侦探 / 枪匠）定的，而飞星是**被动自动触发**（路过即落星），不该凭空砸到平静的中立生物。判据集中在 `ShootingStarManager#isStarTarget`。
  - **拖尾粒子改为自发光**：原先用的是原版 `DustParticleOptions`（可染色，但**没有覆写光照** ⇒ 走世界光照、渲染类型还是不透明混合），暗处只是「发暗的硬边色点」；而「活体书页」的 `END_ROD` 之所以发光，是因为`SimpleAnimatedParticle#getLightColor` 恒返回全亮 `15728880`。原版粒子类里**没有被「可染色 + 全亮」覆盖的那一个**（可染色的 dust / spell 都走世界光照；全亮的 `END_ROD` / `FLASH` / `SCULK_CHARGE` / `GUST` 都不接受颜色参数），故新增本模组粒子 **`astral_dice:glowing_dust`**：选项 `GlowingDustOptions`（继承原版 `DustParticleOptions`，编解码器改写成解出的实例指向自有 `ParticleType`）、客户端 `GlowingDustParticle`（**光照恒为全亮** + **半透明混合**，其余摩擦 / 尺寸 / 寿命 / 配色随机全部继承原版）、贴图清单 `assets/astral_dice/particles/glowing_dust.json`（取原版 dust 的 `generic_0..generic_7`）。⇒ 紫 / 金分色与拖尾形状不变，且与 `END_ROD` 同档自发光。
  - **删除「不对其发动攻击」条件与对应描述**（2026-09-25 用户裁决「实际上是无效的」）：该条件读的是`target.getLastHurtByMob()`，而原版这是**单一槽位** —— 任意实体（别的怪、环境伤害）造成伤害都会覆盖它，且 `LivingEntity#tick` 会在超过 100 tick 后自动清空，因此「玩家正在打的目标被第三方打到」就会误判为「没攻击过」，实战中形同无效。现已删除 `ShootingStarManager#attackedByPlayerRecently` 与 `ATTACK_GRACE_TICKS`，tooltip 与手册文案同步去掉该短语（各线 × 中英日，4 键 × 9 个语言文件）。飞星现在只要**路过**判定窗口内最近的合格敌对目标就触发。

### 已修复BUG

#### 伤害与结算
- **磨刀石在 1.21.1 / 26.1.2 上按「吸收（黄心）之前」的伤害计算，导致带黄心时被过度削减**（2026-09-24 用户实报
  「1.21.1 不符合预期、1.20.1 正确」）：1.20.1 的 `LivingDamageEvent` 天然派发于**吸收之后**，磨刀石看到的就是
  「扣完黄心还要掉多少红心」；而 1.21.1 / 26.1.2 的 `LivingDamageEvent.Pre` 派发于**吸收之前**，磨刀石拿到的是
  **含黄心**的原始伤害 ⇒ 拿它跟 `getHealth()` 比，会把「黄心本来能吃掉的那部分」也算成致命，于是**连黄心都少吃**。
  典型症状：血量 5、黄心 10、挨 8 点 —— 本该「黄心吃 8、红心一点不掉」，实际被削成 4（黄心只掉 4）。
  现改为：先换算成「吸收后净掉血」再交给磨刀石，然后把**它省下的那部分**从事件伤害里扣回去
  （`newDamage = damage − 吸收后净掉血 + 修正后净掉血`）⇒ **黄心消耗量保持原样**，只有红心扣血被磨刀石改动，
  与 1.20.1 逐点一致（两线的 `modifyIncomingDamage` 本就是同一个函数 ⇒ 入参口径统一即完全等价）。
  气囊的致命判定本来就用「吸收之后」，不受影响；虚空伤害照旧不受保命影响。


- **试验假人（`dummmmmmy` 训练人偶）现被永远视为敌对目标**（2026-09-24 用户报告「试验假人未被声明为可命中目标」）：此前它既不是 `Enemy`、也不会被激怒，故「需要敌对目标」的效果一律把它排除 —— 最直接的后果是**活体书页选不中、也打不到它**。现改由**前置库**（`starengine_lib` `1.0.3`）新增的「额外敌对判定」注入入口解决：本模组启动时把「假人算敌对」的判定注入库的 `combat/HostileTargets`（「敌对目标」的唯一入口）⇒ 假人在**所有**此类判定中均算敌对：骰神赐福触发、法伤修饰符链、以及目标选择器的可选中判定（客户端射线 / 半径高亮 / 服务端确认）。

- **枪匠立牌被动不再额外限制「普通敌对生物」**（2026-09-24 用户裁决「释放目标判定应包含中立」）：1.21.1 / 1.20.1 两线的被动仍写着 `target instanceof Enemy`，而 26.1.2 线早已去掉 —— 于是**中立生物**（狼 / 铁傀儡 / 北极熊 / 蜜蜂、山羊 / 羊驼等）身上带「破绽」时**拿不到「弱点识破」**，而同处的骰神赐福照常触发。现两线照 26.1.2 回填，触发条件与骰神赐福完全一致（近战武器 + `isBlessingTarget`）。
  ⚠️ 其**释放**目标判定本就走 `SelectorTargets` 的 `ENEMY` 口径（= 敌对生物 ∪ 中立生物(宠物除外) ∪ 试验假人），**已含中立**；本次一并订正类注释里「仅 vanilla Enemy」这句自 2026-09-22 口径下沉起即已过时的说明。
- **四处「波及 / 增益」的目标判定收窄问题一并修正**（2026-09-24 用户裁决「修复审计发现的全部问题」）：定向爆破与电击手套的范围波及、大当家立牌的溅射、以及骰战「调查阶段增益」，原先都走较窄的 `HostileTargets` —— 于是打「非同队但从未攻击过你的玩家」「Boss」「会反击但原版未标中立」的怪时，主目标吃加成、波及却打不到同类目标。现统一改用**法伤链同一闸门** `isBlessingTarget`。 ⚠️ **同批修复**：电击手套与定向爆破的**波及选目标此前未排除施法者自己** —— 该闸门把「无队伍玩家」视为敌对（相对他人成立、对**本人**并不成立）⇒ 近距离攻击时会被自己的波及伤害打到；现已显式排除（`e != ctx.attacker`）。
- **伤害钩子优先级显式化**：全部「受伤改数值」处理器此前多数未声明 `EventPriority`（同档内执行顺序不确定）。现统一显式标注（放大 HIGH / 主链 NORMAL / 后置放大 LOW / 保命 LOWEST），本次不改行为，顺序不再依赖注册顺序。
- **速度轮滑（初级 / 中级 / 高级）tooltip 的 `%` 不再掉色**：原实现用 `Component.translatable` 直出含 `%%` 的文案，而原版会把 `%%` 拆成**独立的无样式片段**，落在高亮区里的 `%` 会掉成行底色。现改用项目约定的 `tt(...)`（即 R4 审计项），三级一并修正。
- 清理 27 个文件中**未使用的** `import ... Enemy` / `import ... Monster`（纯卫生，无行为变化）。
- **为「技能类伤害」建立独立伤害类型，并修正怪力侦探立牌误走法伤链**（2026-09-24 用户裁决「为技能类伤害创建单独的伤害标签，避免与法伤混用」）：新增 `astral_dice:skill_damage`（登记进 `bypasses_armor` ⇒ 仍无视护甲值 / 盔甲韧性；**不**进法伤白名单），并把「怪力投掷」的落地结算由 `astral_dice:card_spell` 改为它。此前那 2（+5）点固定伤害是**按法伤结算**的 —— 会被忍术飞镖（+标记层数）、贯穿之铳（+目标防御）、紫晶骰子（+骰点）、标记喷罐（再叠标记）、魔法箭袋、对怪激光 / 板砖 / 轨道炮 / 定向爆破与立牌加成一路放大，并可能触发电击手套的范围波及。现只结算自身点数；同时新增该类型的三语死亡消息键。该类型另登记进 `bypasses_cooldown`（与真伤一致）⇒ **穿透受击无敌帧**，技能伤害不会被目标的短暂无敌吞掉（2026-09-24 用户裁决「技能伤害增加真伤修饰器，使其始终造成真伤」）。

#### 立牌与状态

- **怪力侦探立牌（sherry）「侦探出击」把「每攻击一个**新**目标」做成了「每攻击一下」**（2026-09-25 用户实报）：计层钩子只判「命中 ≥ 20 血的敌对目标」而**不记目标身份** ⇒ 对同一只怪连打 4 下就把「推理时间」打满，与被动原文「每攻击一个**新**目标获得 1 层（每个目标只能获得 1 层）」不符。现新增玩家级「**已推理目标**」记录（附件 `sherry_reasoning_targets`，目标 UUID 逗号串，沿用 `flashlight_granted_targets` 的字符串集口径）：首次命中即登记，**已登记的目标不再计层**；上限 **256**、超出**按最旧淘汰**（与手电筒筹码的「满则停发」不同 —— 记录键按目标**实体实例**计，长局里很容易到 256，若也停发会让玩家静默失去整个被动；而层数本身有上限、且每次赐福结束 −1 ⇒ 重复发放不成刷取）；记录**随卸下立牌清空**（与层数同寿命；刻意**不**跨死亡，与手电筒同款）。
- **「推理时间」上限由 5 层下调为 4 层**（2026-09-25 用户裁决）：常量 `SherrySignItem.MAX_REASONING = 4`（tooltip 的层数计数器、主动「怪力投掷」的满层额外伤害判定都读它，自动跟随）；tooltip 与手册的「最大 5 层」「达到 5 层」同步改为 4 层（各线 × 中英日）。

- **「骰神赐福结束 → 立牌减 1 层」被逐拍重放，一次结束就把层数扣光**（2026-09-25 用户实报「怪力侦探的骰神赐福结束变成全扣（直接归0）」）：
  怪力侦探「推理时间」与枪匠「弱点识破」都在 `MobEffectEvent.Expired` 回调里**直接减层** —— 而原版
  `LivingEntity#tickEffects` 是**先发 `Expired`、后 `iterator.remove()`**；处理器此刻若新增/移除任何效果，
  就会结构性修改正在被 for-each 遍历的 `activeEffects` ⇒ `iterator.remove()` 抛 `ConcurrentModificationException`，
  而原版把它 `catch (ConcurrentModificationException) {}` **静默吞掉** ⇒ **赐福本拍不被移除**、其 duration 已为 0
  ⇒ 下一拍 `tick()` 直接返回 false ⇒ `Expired` **再发一次** ⇒ 减层被逐拍重放，直到「不再改 map」为止。
  这两条减层的镜像实现都必然命中该陷阱（原版 `MobEffectInstance#update` 只接受更高的 amplifier ⇒
  降层必须先 `removeEffect` 再 `addEffect`）。**两轮逐 tick 采样实测**：一次赐福结束时的减层次数**恰等于当时层数**
  （4 层 ⇒ 连续 4 拍各扣 1、直接归 0；3 层 ⇒ 连扣 3 拍）。
  现把这两条减层**登记到下一 tick 的服务端 tick 末尾**统一执行（新增 `DiceCombatEvents#BLESSING_END_PENDING`
  + `onBlessingEndPending`，范式同 `MarkManager#PENDING_DECAY` 的标记减层）⇒ 一次赐福结束**只扣 1 层**
  （复跑用例 `SHERRY-BLESS-1.21.1`：3 层 ⇒ 2 层，且此后不再变化）。
  ⚠️ 同批一并消除该风暴的**连带放大**：赐福结束时段的其他副作用（「用不完」银行卡发星币、骇客立牌刷新被动并发牌、
  大碗炖肉治疗、蛟龙/星币锤清锁存）此前也按风暴拍数**重复执行**，现已回到一拍一次。

- **临时牌「不可丢弃」此前只在服务端成立 —— 客户端按 Q 会把牌"吃掉"（地上什么都不掉）**（2026-09-24 用户实报「战斗牌能被按Q丢弃且不会有掉落物」）：
  服务端 `ServerPlayer#drop(boolean)` 的**第一件事**就是问物品能不能被丢（`ItemStack#onDroppedByPlayer`，为假直接 return）⇒
  临时战斗牌（`CardItem` 覆写）在服务端**根本不会被丢**；但**客户端**的 `LocalPlayer#drop(boolean)`（1.21.1 / 1.20.1 / 26.1.2
  **字节码同形**）是「先 `Inventory#removeFromSelected` 本地删除、再发包」，且**从不问这件事** —— 客户端也从不产生掉落物实体
  （实体只在服务端 `CommonHooks#onPlayerTossEvent` 的 `addFreshEntity` 里存在）。于是客户端格子被清空、服务端静默拒绝，
  而服务端槽位没变 ⇒ `broadcastChanges` **不会**补发槽位包 ⇒ 客户端长期显示「牌没了、地上也没有东西」，
  直到某次全量同步（重登 / 重开容器界面）才回来。现新增客户端 mixin `mixin/client/LocalPlayerDropGuardMixin`：
  在 `LocalPlayer#drop(Z)Z` 的 HEAD 按**同一判据**（`TemporaryCardUtil#isTemporary`）直接拒绝并返回 `false` ⇒
  不移除、不发包、无任何副作用（只拦临时牌，不在客户端替第三方模组调用它们的 `onDroppedByPlayer`）。
- **临时效果牌此前没有覆写「不可丢弃」**：效果牌根类 `BaseEffectCardItem` 只覆写了光效与容器拦截 ⇒ 服务端会走完丢弃流程，
  之后才被 `ItemTossEvent` 兜住（取消实体 + 尽力退还进物品栏）：牌不会落地，却会**跳到物品栏的另一个格子**，
  且退还失败（物品栏满）时会被**直接销毁**（该处理器明写「绝不落地 ⇒ 放不下即销毁」）。现与战斗牌根类 `CardItem` **对称**地补上
  `onDroppedByPlayer` 覆写，两个根类走同一份判据（与「覆写体只允许委托共用判据」的既有约定一致）。
- **容器界面里对着临时牌按 Q 会先把牌摘出来（物品栏满时直接销毁）**（2026-09-24 用户实报「装备到骰子内的临时战斗牌也会直接消失」）：
  GUI 里的 Q = `ClickType.THROW`，原版顺序是**先从槽里摘出**（`slot.safeTake`）、再 `player.drop` ⇒ 牌先离开原位，
  之后才遇上被取消的 `ItemTossEvent` 与"尽力退还"（满包 ⇒ 销毁）；即使退还成功，卡牌栏里那张也会被**静默卸下**
  （菜单关闭时 `saveToDice()` 随即把它从骰子里抹掉）。现新增 mixin `mixin/container/ContainerClickGuardMixin`
  （挂 `AbstractContainerMenu#clicked` 的 HEAD —— 它是**所有**容器界面点击的唯一入口）：`THROW` 命中临时牌、
  或把光标上的临时牌拖出 GUI（`PICKUP` + 伪槽位 `-999`）⇒ 直接取消，什么都不会被摘出、不产生掉落物。
- **另有两条路径能让临时牌跨过清理（含死亡）**：`purgeAll` 会清空主物品栏、副手与骰子已装配的牌，
  但**当前打开的卡牌栏菜单内容**与**鼠标光标上那一张**不在扫描范围内 —— 前者在菜单关闭时还会被 `saveToDice()`
  **写回骰子**（死亡掉落的处理发生在清牌之后，而容器内容根本不在掉落清单里），后者在容器关闭时会被退回物品栏
  ⇒ 死亡时若卡牌栏开着、或光标上提着临时牌，这些牌能**跨死亡存活**。现 `purgeAll` 增补一段：打开的卡牌栏菜单
  由它自己的 `purgeTemporaryCards()` 清空，光标上的临时牌栈直接清掉（只动临时牌，其它物品不受影响）。

- **怪力侦探主动「怪力投掷」不再把多个目标叠在同一格**（2026-09-24 用户实报「聚集的怪隔几秒又被弹开」）：
  旧实现把范围内的全部敌对目标沿**一条线 ±0.9 格**铺开 —— 目标数 ≥ 4 时相邻落点间距不足 0.6 格、实体严重重叠；
  而原版 `LivingEntity#aiStep` 末尾**无条件**执行 `pushEntities()`（`noAi` 只关 AI 决策、**不阻止推挤**），
  对包围盒内每个可推实体各调一次 `doPush` ⇒ 叠在一起的怪被互相弹开（线性排布下两端受力同向叠加、弹得最明显），
  AI 再把它们赶回玩家身边 ⇒ 周期性复现。现改为**中心优先、按到中心距离升序**的网格落点：间距 ≥ 1.1 格
  （按目标中最大的碰撞箱宽度放大 ⇒ 铁傀儡 / 蜘蛛这类宽体怪也不会重叠），每个候选格点**独立求可落地面**
  （地形受限就跳到下一个候选）⇒ 落地即**互不重叠**，推挤自然消失。

- **教主立牌「降神」的额外加伤现在会「维持当前目标」**：旧实现对**已攻击过的目标**直接返回 0 ⇒ 加伤只对每个目标的**第一击**生效
  （实测同一靶第二击 `208 → 8`）。现改为：攻击**新目标**时消耗 1 层狐光并给出加成，**同一目标的后续攻击照常吃这份加成**（不再消耗）；
  层数已为 0 时攻击新目标则不追加伤害。
- **「狐光」效果现在可被清除**：① **卸下教主立牌即清空层数与图标**（旧设计刻意不清，本次按用户裁决改为清）；
  ② 层数归 0 时图标必定移除（移除改为「清到真的没有实例」的循环）；③ 图标层数按原版**显示上限**饱和 —— 原版只在
  `amplifier ∈ [1,9]` 时画罗马数字（即层数 2..10 才有数字），故层数 ≥ 11 现在固定显示 **X**（=「10 层及以上」），
  真实层数见立牌说明的「狐光：x / 20」。


- **蛟龙立牌（真龙形态）与人偶师立牌（人偶完成）：进入锁存状态后两个计数器即失效，不再继续累计** ——
  此前「觉醒」与「人偶制作」在状态成立之后仍照常计数：人偶师侧会在**归零后重新爬满 7 层、反复触发一次转换**，
  「人偶制作」图标也会再次出现；蛟龙侧则把「觉醒：8 / 8」永久挂在物品说明里。现改为**状态成立即计数失效** ——
  蛟龙进入真龙形态后不再累计觉醒（值恒为 8），物品说明亦不再显示「觉醒」计数器行、只留「真龙形态」标注；
  人偶师进入「人偶完成」后「人偶制作」不再接受任何层数写入。

#### 文案与手册

- **友情徽章 / 大碗炖肉**：删去括号内的注释（「按『治疗者 + 目标』成对去重…」「仅自己与同队玩家已驯服的宠物 / 坐骑…」）—— 属实现细节，玩家不需要知道。
- **普通瞄具 / 鹰眼瞄具**：① 首版按用户裁决「瞄具类攻击受**骰神赐福门控**，不按骰神赐福模式攻击（近战类）则不应该触发」把门控**补进代码**（`DiceCombatModifiers` 的攻击修饰器要求 `DICE_BLESSING` 生效；普通瞄具的固定 +2 仍无条件）；② 同日后又一裁决：**删除 tooltip 与手册中的「骰神赐福期间」字样（仅文本，代码门控保留）** ⇒ 文案不再体现该门控（玩家侧说明同步精简）。
- **探天卫星**：「本轮出牌数 +1（每 1:00 仅一次）」的括号改为逗号，统一句式。
- **复仇之戟**：删去「每类只触发一次」与「不叠加」的说明（tooltip 与手册同步）。

#### 输入与界面

- **手持效果牌时不再吞掉立牌主动技能键（J）**（2026-09-24 用户报告「玩家手持活体书页时，无法触发主动技能」）：
  选择器类效果牌（**活体书页**、加急加快、奢华大餐、你有我有、狂暴、符卡-福/祸…）**握在主手即自动开启目标选择器**；
  而目标选择会话激活期间，主动技能键被当作「取消选择」，服务端也在 `performSkill` 第 2 步直接返回
  ⇒ **只要握着这类牌就触发不了立牌主动技能**（客户端还会给出「已取消目标选择」的误导提示）。
  现把「**按键开启的会话**」与「**手持即选择会话**」分流：只有前者把 J 当取消；手持类会话不再拦截该键，
  立牌主动技能照常触发，且**手持的牌保持瞄准状态**（该类会话的取消手势仍是 下蹲+右键 / 移出主手）。
- ⚠️ 同批修正一处连带缺陷：`performSkill` 第 6 步「是否延后冷却」的判据也一并改用「按键开启的会话」——
  否则握着效果牌放出的技能会被误判成「本次主动开了选择会话 ⇒ 冷却待确认后再起」，导致
  **技能不进冷却 / 不进锁定，电流核心也不充能**。

#### 筹码与资源

- **银行卡（以及 ATM机 / 银行卡-用不完 / 星币锤）「装备加星光、卸除不加回」⇒ 反复装卸刷星光**（2026-09-25 用户实报「银行卡刷星光」）：上一批修好「从来不发」之后，**卸下时只释放了发放闸门、没有把星光扣回** ⇒ 反复「装备 → 卸下」可无限累积星光。银行卡更严重：卸下后基础值（下限）随之消失，原本**不可兑换**的那 4/7 点立刻变成可兑换 ⇒ 变成一条稳定的星币产线。现按用户裁决落实 **「卸除即扣除」全筹码底线**（`StarLightManager`）：
  - **发放**：统一走 `grantStarlightOnEquip`（一次性 +N）/ `grantStarlightFloorOnEquip`（银行卡等下限型）——申领装备会话闸门后，把**实际抬升量**写进新增附件 `starlight_equip_grant_amounts`（Int，每位 4 bit 打包；不 `.sync()`）；
  - **卸除**：统一走 `revokeStarlightOnUnequip` —— 按账本把本次装备**实际**获得的星光扣回，并释放闸门；四枚筹码的 `onChipUnequip` 全部改接（银行卡为新增）。
  - ⚠️ **必须按账本扣、不能按名义值扣**：星光已到上限（32）时装备**一点没涨**，照名义值扣就是白扣玩家自己攒的星光。
  - ⚠️ **扣回不走 `set()`**：卸下回调执行时槽位状态未必已更新，`set()` 的基础值下限会被**尚未移除**的银行卡重新抬回去 ⇒ 扣不动（这正是银行卡「卸下不掉星光」的根因），故直接写 `ModAttachments#setStarlight`。

- **「装备时获得星光」的四枚筹码从未发放过星光（Curios 回调参数语义写反）**（2026-09-24 用户实报「所有银行卡都无法提供星光点数」）：Curios 的官方签名是 `onEquip(slotContext, prevStack, stack)` —— 第 2 参是**槽位原内容**（往空槽装备时即 `ItemStack.EMPTY`）、**第 3 参才是刚装上的那件**（由 `ItemizedCurioCapability#onEquip` 以 `this.getStack()` 传入，恒非空）。这四枚筹码的旧代码把空槽守卫 `if (!prevStack.isEmpty()) return;` 写在了第 3 参上 ⇒ **恒为真、恒 return**，整段发放逻辑从来没有执行过：
  - 银行卡-余额少 / 余额多：装备时应把星光抬到基础值 **4 / 7**（即 `StarLightManager#getBasePoints` 的「基础星光不可兑换」口径），实际一直是 0；
  - 银行卡-用不完：装备时 +3 星光，从未发放；
  - ATM 机：装备时 +1 星光，从未发放；
  - 星币锤：装备时 +5 星光，从未发放。
  现按官方签名改正参数；其中「一次性发放」的三枚（用不完 / ATM / 星币锤）改由**玩家级「装备会话」闸门**判定（新增玩家附件 `starlight_equip_grant_flags`，位掩码）。**为什么必须加闸门**：Curios 只持久化 `stacks`、**不持久化 `previousStacks`**，于是**登录 / 重生 / 切维度**后首个 tick 会把「槽里有物品、上值为空」判成一次装备变化并**重放 `onEquip`**，而重放时 `prevStack` 恰好就是空栈 ⇒ **空槽守卫根本挡不住这条路径**（照原样只改成正确参数的话，每次登录都会白送一次星光）。闸门在装备时置位、卸下（`onChipUnequip`）时释放 ⇒ 装卸循环仍按设计每次装备发一次，但不吃登录重放。银行卡-余额少 / 余额多那两枚是**幂等的基础值下限**（`set` 只在低于基础值时抬升），故不加守卫，重复触发无副作用。
- **同款签名问题另波及两处，一并修正**：① 诅咒之剑筹码把「千咒刻印」写到了第 2 参上 —— 空槽装备时那正是 `ItemStack.EMPTY` **全局单例**，组件写进去后立刻被丢弃，装备时从未刻印成功（全靠 `curioTick` 每 tick 兜底才看似正常）⇒ 改用第 3 参；② 大当家立牌的「装备时重置『1 分钟未触发赐福』计时起点」同样从未生效 ⇒ 改用同一闸门判定（并避开登录重放把玩家刚攒的进度抹掉）。

### 安装要求


- ✅ **本版本起，前置模组 StarEngine Lib 已内嵌进本模组 —— 玩家无需再单独安装**：产物内自带一份
  `starengine_lib`（内嵌于 `META-INF/jarjar/`），由加载器在启动时自动载入。
- ⚠️ **请不要再单独放置 `starengine_lib-*.jar`**：加载器按 modId 去重时**优先采用 `mods` 目录里那一份、
  丢弃内嵌副本** ⇒ 如果那份是**更旧**的版本，就会盖掉本模组自带的新库（表现为前置版本不匹配）。
- **内嵌版本 = `1.0.4`**：该库仍是**必需**前置（自 1.3.0 起本模组大量共享实现位于其中），只是改为随本
  模组一起分发。⚠️ **库前置不再声明版本区间**（2026-09-25 裁决）：`mods.toml` 去掉 `versionRange`、
  `gradle.properties` 去掉 `starengine_lib_version_range` ⇒ 加载器只校验库**是否存在**，版本要求由
  `starengine_lib_version` 一个量表达。旧区间（如 `[1.0.3,2.0)`）原先用于在加载期拦下过旧的库 jar，
  该拦截已一并取消 —— 因此**务必不要**再往 `mods` 里放独立库 jar（见上一条）。
- 库的源码仓库：<https://github.com/merlin-kitsune/starengine_lib>。

## 1.3.0

### 新内容

#### 立牌与技能
- **目标选择器的操作方式改为「点选式」：左键确认、右键提示不可自用、右键+潜行取消**:选中目标后 —— **鼠标左键 = 确认**（准星没对准合法目标时只提示「没有可用的目标」、不会提交）；**鼠标右键 = 对自身使用**：默认所有技能都不能对自己使用，因此只弹一行「该技能无法对自己使用」的提示，**不会**提交选择、选择会话仍然保留，可继续瞄准别的目标（**例外：游戏大师立牌（ren）的主动允许对自身使用 —— 右键即对自身施放，指引行会多给出这一选项**）；**鼠标右键 + 潜行 = 取消**；**Esc** 照常打开暂停菜单，菜单一打开就取消选择；**J**（主动技能键）依旧可随时取消。与此同时，**回车确认键**与「选择期间把键盘按键吞掉」的旧行为已移除 —— 现在选择期间移动、F3、物品栏、聊天与其它模组的按键都照常工作，只有鼠标左右键与滚轮会被接管（⚠️ **效果牌「手持即选择」的会话不接管滚轮**，滚轮照常切槽 —— 见本版本「已修复BUG / 立牌与技能」）；命令聊天窗口仍可正常使用（自动化测试也依赖这条通道）。
- **目标选择框重新绘制:改为贴合生物实际可见外形的半透明棱柱**:此前边框只按碰撞箱画，僵尸张开的手臂、蜘蛛的八条腿、马的头颈都会露在框外；现在改为**碰撞箱 ∪ 逐帧实测的模型外形**，并在外侧再留出「线宽的一半」的余量 ⇒ 边框的左右、前后与顶面**只可能比生物略大、绝不内缩**（模型动画摆动、幼年体缩放都会跟着变）；**底面单独向上抬升 0.02 格**，避免边框下沿与地面贴平造成闪烁（此前下沿会插进地面方块顶面）。颜色与线宽沿用：友方绿 / 敌对红 / 中立黄，准星命中的目标线最粗（1/16 格）、准星命中但不可选稍细（1/24 格）、半径内其它可选目标最细（**1/128 格** —— 2026-09-19 再收细一半，加大它与「已指向」的区分度）；**准星只要落进目标的外框范围即视为已指向该目标**：判定与描边用的是**同一个盒**（碰撞箱 ∪ 逐帧实测模型外形，再外扩半线宽），因此僵尸张开的手臂、蜘蛛的腿、马的头颈这类「看得见但在碰撞箱之外」的部位也点得中，不再要求准星准确压在碰撞箱上；仍**只在本地渲染** —— 多人游戏里其它玩家看不到你的选择框。

- **新增史诗立牌「游戏大师」（ren）**：被动「鼠鼠救我」——佩戴者超过 5:00 没有鼠鼠护盾时，自动获得 1 张随机卡牌与鼠鼠护盾（作用对象就是佩戴者本人）；主动「熊孩子特权」——用目标选择器选择任意玩家（鼠标右键可直接对自身使用），使目标玩家获得 1 张随机卡牌与鼠鼠护盾（**目标选择器里显示的技能名为「鼠鼠护盾」；立牌 tooltip 与手册里的主动名仍是「熊孩子特权」**）。鼠鼠护盾 = 5 黄心（10 点吸收）+ 抗性提升 + 1 层反击：黄心被打空后护盾立即清空（连同抗性提升与未使用的反击层），护盾本身没有时限（效果栏上的倒计时只是刷新窗口）；带盾玩家被攻击时消耗 1 层反击，对攻击者注入一次反击伤害（与枪匠破绽、肉弹战车嘲讽同一套反击公式）。**效果栏只显示「鼠鼠护盾」与「反击」两个图标** —— 护盾附带的抗性提升隐藏图标（只作为数值生效），反击层数新增自己的图标。配方为基础骰子档（纸×4 + 星币×3），并已进入创造栏、`astral_dice:signs` 汇总标签、饰品槽标签、赏金奖励池与手册。
- **新增鼠鼠护盾的第三人称可见外观**：带护盾的玩家会被一层**完整的淡蓝色半透明能量球**笼罩（球心在身体中心、半径 1.2 格，把玩家整个包在里面），**其他玩家也能看到**（可见性由专门的护盾状态同步包广播 —— 原版不同步 mob effect 给本人与乘客以外的玩家，详见「已修复BUG」）；球面纹路持续流动，外面还叠了一层辉光外壳与一条自下而上的能量带，观感是流动的能量而不是静止的玻璃罩；第一人称下不绘制自己那一层，避免外壳铺满屏幕。

- **新增传奇立牌「风水师」（zhao）**：被动「**福祸相倚**」—— 骰战掷出的**最终骰点**结果为 **1** 时获得 1 张符卡-祸、为 **6** 时获得 1 张符卡-福（两张牌在发放那一刻就绑定获得者，他人无法使用；一次结算只判定一次，同一击命中多个目标也只发一张）；被动「**完美帮手**」—— 对**装备大当家立牌**的玩家施加「白泽赐福」时，该玩家额外获得 **1 层养精蓄锐**（沿用大当家既有的养精蓄锐层数，不新增任何效果）。主动「**白泽赐福**」—— 目标选择器类技能，可选择 **16 格内**的玩家或**对自身使用**：目标获得「白泽赐福」，效果期间目标的一切治疗在回满血之后**溢出的部分等量转化为攻击力**（回满血那一刻不产生溢出，加成也不会留在身上）；效果持续到**下一次骰神赐福结束**后消失 —— 施加时目标身上**没有**骰神赐福 ⇒ 该次骰神赐福一结束就消失；施加时目标身上**已有**骰神赐福 ⇒ **跳过当前这一次**，等**下一次**骰神赐福结束才消失。施法者同时获得 **1 张符卡-福**，并把自身持有的**全部符卡-祸**转化为等量符卡-福。配方为钻石骰子 + 黄金星盘（传奇档），并已进入创造栏、立牌汇总标签、饰品槽标签与手册（含手册条目）。
- **大当家立牌新增被动「心意相连」**：大当家立牌**使用主动技能时**，同队中**装备风水师立牌**的玩家各获得 **1 张符卡-福**（符卡-福绑定获得者）；**未组队时不生效**，自己也不会收到这张牌。
- **新增传奇立牌「教主」（teru）**：主动「**降神**」—— 目标选择器类技能，**只能选择其它玩家**（不能选生物与自身）：锁定该玩家 **50%** 的攻击力与防御力加给自己（施法瞬间锁定，目标后续成长不再计入），并在其身上留下「降神」；目标**每攻击一个新目标**（本次降神期间还没打过的新目标）消耗 **1** 层狐光，按「狐光攻击基数 + 消耗后剩余层数」追加一次攻击力；效果持续到**该目标自己的下一次骰神赐福结束**（施加时目标已在骰神赐福 ⇒ 跳过当前这一次），**降神生效期间无法再次施放**（按键只提示，不进入冷却）。被动「**狐光**」—— 层数资源（上限 **20** 层，**跨死亡保留**）：自身（以及降神目标）**合成 / 获得 / 装备攻击牌**时 **+1** 层/张，施放降神瞬间立即 **+3** 层；狐光攻击基数 = 施法前自身攻击力 + 目标攻击力的 50%（施法瞬间锁定）。**防刷口径**：拾取地面上的攻击牌**不计层**（丢弃后捡起拿不到任何层数）；反复把同一张战斗牌插入骰子卡牌栏再卸除也**不计层**（按「历史同时装备张数」去重，只有真的多持有/多合成卡牌才继续涨层）。施法者的死亡与登出**不影响**目标身上的降神，其加成只在降神结束时移除；目标死亡或登出时立即移除。配方为钻石骰子 + 黄金星盘（传奇档），并已进入创造栏、立牌汇总标签、饰品槽标签与手册。
- **新增稀有立牌「绿洲女王」（nardis）**：被动「**威压**」—— 骰子**已装配**的每张**攻击牌**使攻击力 **+2**、每张**防御牌**使防御力 **+2**（读时现算，卸下立牌或卸下卡牌立即失效；临时牌同样计入）。主动「**女王特权**」—— 立即获得 **2 张随机战斗牌与 1 张随机效果牌**（**不会给出专属牌**），并获得 **3:00** 的「女王特权」效果（HUD 显示以立牌图标为图标的计时器）；**临时牌只能装备与使用**：带附魔光效以作区分，**无法丢弃**、**无法放进箱子/末影箱/潜影盒等任何其它容器**（只允许待在物品栏、手中与骰子卡牌栏）；计时结束（或效果被移除、玩家死亡、离线期间到期后重登）时**立即清除全部临时牌，包括已装配到骰子里的那些**。**效果生效期间可以再次释放**（只受冷却限制，冷却自释放当刻起算）：新获得的临时牌会**叠加**在现有临时牌上（**不清空旧牌**），并把有效期**重置为 3:00**；**临时牌最多持有 9 张**（已装配到骰子里的也算），达到上限后无法继续释放。**物品栏空格不足 2 个时无法释放**（不会消耗冷却，并给出「物品栏空间不足」提示）。效果只由 **3:00 到期**、效果被移除或玩家死亡结束 —— **牌被用光不会提前结束效果**。给牌走本模组统一发牌漏斗，因此「获得卡牌」类联动（维生素药丸治愈点、教主立牌的狐光计层）照常触发。配方为黄金骰子（无星盘，稀有档），并已进入创造栏、立牌汇总标签、饰品槽标签、手册与**赏金奖励池**。
- **新增传奇立牌「蛟龙」（mamushi）**：被动「**湖沼之王**」—— 每当佩戴者**使其他角色获得卡牌**时，按**受益人数**获得「**觉醒**」层数（每名其他角色 +1 层，**单次最多 3 层**；给自己发牌不计），觉醒达到 **8 层**即进入「**真龙形态**」：**攻击力 +5**、主动技能**取消范围限制**（同维度全体），并把**手中、背包里与骰子卡牌栏里的「撕咬」全部转换为「龙之咆哮」**（此后主动技能发放的也是「龙之咆哮」）；**觉醒与真龙形态死亡不重置，只有卸下立牌才归零**（效果栏以立牌图标显示真龙形态）。主动「**连锁反应**」—— 自身立刻获得 **1 张「撕咬」**，并使 **12 格内的所有友方队友**各获得 **1 张随机卡牌**（**目标当前没有任何卡牌时额外再给 1 张**；**未组队时对象改为该维度内所有其他玩家**，同样只受范围与人数上限约束；**总人数最多 32 人**，按**距离由近到远**发放；真龙形态下取消 12 格限制 ⇒ 同维度全体）。**触发被动的不只是本主动 —— 使用「你有我有」以及今后任何给牌功能的卡牌同样计层。** 主动为**强制冷却 1:00，无法被充能、电流核心或任何其它方式缩短**。配方为**钻石骰子 + 黄金星盘**（传奇档，材料 = 海晶灯×4、金块、空白立牌、黄金星盘×2、钻石骰子），并已进入创造栏、立牌汇总标签、饰品槽标签与手册（含配方页）。
- **新增史诗立牌「怪力侦探」（sherry）**：被动「**侦探出击**」—— 每攻击一个**最大生命值不少于 20** 的**敌对目标**获得 **1 层「推理时间」**（上限 **5** 层）；每层「推理时间」使攻击力 **+1**、受到的伤害 **−1**；**每次骰神赐福效果结束后扣除 1 层**。被动「**挚友守护**」—— 同队伍内若有玩家装备**人偶师立牌**，则该玩家受到的伤害 **−1**。主动「**怪力投掷**」—— 把 **12 格内所有敌对目标**扔向面前，随后对被投掷目标造成 **2 点伤害**并施加 **1 层「标记」**；玩家的「推理时间」达到 **5 层**时，对被投掷目标额外造成 **5 点伤害**。**「推理时间」跨死亡保留，只有卸下立牌才归零**（效果栏以立牌图标显示并按层数计数）。配方为**钻石骰子 + 黄金星盘**（史诗档），并已进入创造栏、立牌汇总标签、饰品槽标签、**赏金奖励池**与手册（含配方页）。
- **新增稀有立牌「人偶师」（hanna）**：被动「**幻想千金**」—— **战斗骰点等于 6** 时获得 **1 星币**；**经过友方玩家**时获得 **1 星币**和 **1 层「人偶制作」**（**自身处于「魔女漂浮」状态时**，该玩家改为获得 **3 星币**）；**该能力每 1:00 仅触发 1 次**；「人偶制作」达到 **7 层**时**转换为「人偶完成」**（层数归零），此后路过友方玩家使该玩家**额外**获得 **迅捷 II (1:00)** 和 **3 星币**。被动「**挚友祝福**」—— **路过装备「怪力侦探」立牌的玩家**时，使该玩家获得 **力量 II (1:00)** + **抗性提升 (1:00)** 和 **1 层「推理时间」**；**该能力每 1:00 仅触发 1 次**。主动「**漂浮魔法**」—— 使自身获得 **魔女漂浮 (1:00)**：在此期间**移动速度 +20%**、**掉落伤害 -100%**、**任何对你的近战攻击都会被闪避**，且**无法使用末影珍珠进行转移**。配方为**黄金骰子（无星盘）**（稀有档），并已进入创造栏、立牌汇总标签、饰品槽标签、**赏金奖励池**与手册（含配方页）。

- **修复鼠鼠护盾的第三人称外观在他人视角下完全不渲染**（2026-09-23 用户实测）：渲染条件原先取 `entity.hasEffect(REN_SHIELD)`，而**原版从不同步 mob effect 给「本人 + 自己乘客」以外的玩家** —— 构造 `ClientboundUpdateMobEffectPacket` 的位置全 jar 只有 4 处（`ServerPlayer` 的效果增改 ×2、`PlayerList.sendActiveEffects`、`LivingEntity.sendEffectToPassengers`），全部只发本人或乘客；`ServerEntity` 内也不含任何效果同步代码。原版为「他人可见」单独开的两条通道（发光轮廓 `setSharedFlag(6)`、效果粒子 `DATA_EFFECT_PARTICLES`）都走 `SynchedEntityData`，**只同步外观、不同步效果实例**。⇒ 他人客户端上该判定恒为 false，护盾球只有在持有者自己（第三人称）能看见。现改为由**专门的护盾状态同步包**驱动：服务端在护盾授予/清空/被外部移除时，把「当前全服护盾持有者」的**全量列表**广播给所有玩家，玩家登录时再单独补发一份全量（`entityId` 只在单个服务端会话内唯一 ⇒ 全量替换同时承担跨服务器撞号的清理）。

#### 物品、筹码与交易
- 修复**效果牌 tooltip 的冷却行不会随时间刷新**（用户报告「手持效果牌时冷却倒计时不能实时刷新」，且这是**全局**问题）：该行原先恒显示**本次冷却的总时长**（充能减免后的静态值）⇒ tooltip 虽每帧重建，数值却永不变化。现改为**冷却进行中显示实时剩余秒数**（随 tick 递减），空闲时仍显示总时长。
- **新增专属效果牌「符卡-福」**（风水师立牌专属）：把牌拿在**主手**上即自动打开目标选择器（**没有倒计时**，牌离开主手即关闭、未确认不消耗），可选择 **16 格内**的**任意玩家（不限队伍）**，也可**对自身使用**；确认后目标恢复 **2** 点生命值，并让**当前出牌轮的出牌数 +1**（**每张各 +1**，与忍者立牌主动的一次性 +1 可以叠加，仍受「单轮最多 9 张」的全局上限约束 —— 贴着上限使用时这一次刚好抵消自己的消耗，不进入冷却）。该牌是**专属牌**：发放时即绑定获得者，**只有获得者本人可以使用**，他人拿在手上既开不了选择器也不消耗。
- **新增稀有专属效果牌「符卡-祸」**（风水师立牌专属）：把牌拿在**主手**上即自动打开目标选择器，**只能对敌对目标使用**（敌对生物、已被激怒的中立生物，**以及非同队伍的玩家**；**队友玩家、被动生物与自己都不可选**），确认后目标受到 **1** 点伤害。持有代价「**厄运**」：效果栏上的**厄运层数就等于你当前持有的符卡-祸张数**（张数归 0 时，厄运与周期伤害一并消失），并**每 2:00** 按**结算那一刻**的持有张数受到等量伤害 —— 这 2 分钟的计时器只在你**首次持有**时起算一次，此后**只由结算推进**：持有张数在 1 张、5 张之间来回变化**都不会**让它重新起算，所以进出几张既不会拖长也不会缩短周期。该牌可以自由丢弃，也可以放进潜影盒、收纳袋等任意容器（**放进容器后**不再计入厄运与周期伤害）。该牌同样是**专属牌**：只有获得者本人可以使用。
- **新增专属战斗牌「撕咬」**（蛟龙立牌专属）：费用 **2**、耐久 **1**、攻击力 **+3**。装备后**触发骰神赐福**时获得 **1 层「觉醒」**，并使攻击力 **+当前觉醒层数（最多 4 点）**，持续到本次骰神赐福结束（层数在赐福期间变化会**实时**反映；同时装备多张时每张各触发一次）；在 **7 层**时装备并触发赐福会**立即进入真龙形态**。与专属效果牌同口径：**只有获得者本人可以使用**，没有配方，也不进任何随机池与赏金池。
- **新增专属战斗牌「龙之咆哮」**（蛟龙立牌专属）：费用 **3**、耐久 **5**、攻击力 **+3**；命中目标时使其中**缓慢 III（1:00）**，并**减少 4 点防御力（1:00）**（重复命中只刷新时间，不叠加）。只能由处于**真龙形态**的蛟龙立牌玩家获得：进入真龙形态时，手中、背包里与**已装备在骰子里**的「撕咬」会**立即转换为「龙之咆哮」**（骰子卡牌栏内转换后**费用放不下的会被丢弃**）；同样是**专属牌**，只有获得者本人可以使用。

- **新增「飞星」系列筹码「紫色飞星」（史诗）与「金色飞星」（传奇）**：**路过敌对目标且不对其发动攻击**时，使其受到 **1 点**（金色飞星为 **2 点**）伤害，并使自身获得 **1 层「星光」**；金色飞星在目标为**精英怪物或 Boss** 时额外造成**自身当前「星光」层数**的伤害。**每 10 秒触发一次**，两枚筹码**共享同一个计时器**。伤害为真伤（无视护甲值与盔甲韧性），击杀归属玩家。粒子从目标**头顶上方**下落，**落到目标头顶即视为命中**并结算伤害；下落速度比原先**快 1.2 倍**（行程同步 ×1.2，而**总下落时间仍是 1 秒**，所以起点比原先更高）；两枚同时装备时**先落紫色粒子**，命中后**间隔 1 秒**再落金色。计时器**不创建任何效果**，剩余时间只在物品说明里显示。配方为**星光流派**（紫色：紫水晶碎片×3 ＋ 星币尘×2 ＋ 空白筹码 ＋ 星盘×3；金色：荧石粉×3 ＋ 星币尘×2 ＋ 空白筹码 ＋ 黄金星盘×3），并已进入创造栏、筹码汇总标签、饰品槽标签、**赏金奖励池**（紫色飞星；金色飞星为传奇不入池）与手册（含配方页）。
- **新增「星币钱包」**：星币与星币袋现在可以**存入钱包**（余额记在玩家数据上，**不受死亡掉落影响**）。物品栏**左上角**出现**星币钱包按钮**，点一下就把物品栏 36 格与副手里**全部**星币与星币袋按面额折算存入（**1 星币 = 1、1 星币袋 = 9**）；旁边另有两个**取出**按钮（星币 / 星币袋）—— **左键取 1 枚**、**Shift + 左键取尽可能多**（同时受钱包余额与物品栏剩余空间约束，取不出时不扣余额）。**新获得的星币默认直接进钱包**（物品发放与地面拾取两条路径都算；经商立牌用星光兑换的星币同样直接进钱包），而**从物品栏消耗星币的机制一律不变**（星币锤等仍只认物品栏与副手里的实物星币/星币袋）。界面由**一条余额条 + 三个按钮**组成：余额条是一块 **96×24 的深色圆角面板**，**右端右对齐显示当前钱包余额**（数值由服务端每 1 秒对账一次、**只在真的变了**才同步到客户端，因此无论是点按钮、捡星币、经商立牌兑换还是第三方模组改账本，余额条都会在一秒内跟上）；三个按钮各配**独立的悬停高亮贴图**（钱包按钮亮起暖金光晕、两个取出按钮整体转蓝框），两个取出按钮还带**原版物品栏槽位风格的边框**；界面原画（余额条与三张按钮贴图）由玩家提供，两版**逐字节一致**。控件位置与尺寸经过逐像素对齐，并**区分生存与创造两种界面**（创造模式只在「物品栏」标签页显示）。余额账本实现在前置库 `starengine_lib`（新增 `economy` 包与对外 API，供外部模组联动），调试命令 `/starcoin add|set|remove|get|rank`。新增 7 项配置：`enable_star_coin_wallet`（默认 `true`）、`deposit_star_coin_on_obtain`（默认 `true`，**仅在钱包启用时生效**），以及钱包按钮与两个取出按钮各自的 x/y 偏移。同时新增**不兼容列表**：检测到与本钱包功能完全重叠的第三方货币模组就识别为不兼容并**拒绝启动**（游戏停在加载错误界面）并提示玩家移除 —— 同时安装会让同一枚星币被两套系统各自记账。**2026-09-22 补充前提：只有在「星币钱包」处于启用状态（`enable_star_coin_wallet = true`，即默认值）时才拒绝**；把它设为 `false` 时本模组不再维护玩家级货币账本，与这类模组不再冲突，因此**完全放行**（启动时不做任何检查、不报错）。错误界面上的提示也据此改写成「两条出路，任选其一」——① 关掉 `[star_coin_wallet] enable_star_coin_wallet` 以共存；② 继续用钱包则移除该模组。⚠️ 因为判定要读配置，检查的执行时机从 **mod 构造阶段**移到 **common setup**（配置在构造阶段之后才加载，构造阶段读不到）；异常上屏的链路不变，玩家看到的仍是同一段文案。 **2026-09-22 修复**：① **切到创造模式后钱包栏不再整条消失** —— 原先把「只在『物品栏』标签页显示」的判据套在了**所有**控件上，而创造栏每次打开都会回到默认的「建筑方块」标签页，于是整条钱包栏被判定隐藏；现在**余额条与钱包按钮在创造栏的任何标签页都显示**，只有两个取出按钮仍限定在「物品栏」标签页（它们的位置压在原版物品格子上，挪到别的标签页会挡住格子）。② 同时修掉一处**控件可见性自锁**：旧实现在隐藏时把控件直接标记为不可见，导致**即使切回「物品栏」标签页也不会再出现、必须关掉界面重开**——这也正是「只有重新打开创造物品栏才会显示」的原因。③ **余额条同 tick 跟上**：点按钮存入/取出、拾取星币等**本模组自己**造成的余额变化改为**立即**推送到客户端，不再等下一次每秒对账（每秒对账保留为兜底，覆盖第三方模组与 `/starcoin` 命令造成的改动）。
#### 文案与手册
- **目标选择器的居中提示恢复并补全**：屏幕中央的那一行重新给出目标的**名称与距离**，并按敌我着色（友方绿 / 敌对红 / 中立黄）；本轮再追加**目标类型标签** —— 敌对生物 / 队友 / 宠物 / 中立 / 玩家（同队玩家、或自己拥有的宠物判为队友 / 宠物；敌对生物判为敌对生物；其余判为中立；非同队玩家判为玩家）。准星没有有效目标时中央**不显示**任何内容（与之前一致）。
- **目标选择期间的 actionbar 按键指引改为四态，并在末尾显示剩余时间**：未选中目标时用**白色**提示「请对准 <主动技能名称> 释放目标，按下 下蹲+右键 退出选择」；若该技能允许对自身使用，则改为「请对准 <主动技能名称> 释放目标，或按下 鼠标右键 对自身使用，按下 下蹲+右键 退出选择」。准星对准**正确**目标时转为**绿色**：「按下 鼠标左键 对其释放技能，下蹲+右键 退出选择」；对准**错误**目标（类型或距离不符）时转为**红色**：「只能选择 <有效目标>，下蹲+右键 退出选择」。上述四条末尾都用**黄色**追加「（剩余 N 秒）」，N 为本次选择会话的剩余秒数。技能名按动作显示为各自的名称（隐匿行动 / 虚弱印记 / 弱点反击），未登记的动作则直接显示其内部名。
- **立牌改名：看板 → 看板娘**：看板立牌（`mimi`）的玩家可见名称改为「**看板娘立牌**」—— 物品名（tooltip 标题行）、主动技能提示（actionbar）与手册「星光」页里的旧名一并统一；英文名按**日语罗马音的二次元写法**统一为 **Kanban Musume Sign**（此前英文三处写法各异：Board Sign / Noticeboard sign / Bulletin Board signs；本模组今后新增译名一律优先此风格，不再直译）。**仅改显示文案**：立牌 id、物品注册名 `mimi_sign`、类名、附件键、物品标签与配方全部不变，已存在的物品与存档不受影响。
- **全面清理立牌与筹码的 tooltip 与手册文案中的无效注释**:按「这句话玩家需不需要知道」逐条复核了**全部 143 个 tooltip**（筹码 69 + 立牌 74）与其对应的手册条目，删除四类无效内容 —— ① **全局设定**（同一规则已在别处 tooltip 说明过，如 `（汲取生效期间视为满血）`、`（护甲值向下取整）`）；② **实现细节 / 装备生命周期**（`（卸下筹码时清除）`、`（移除立牌后重置）`、记录上限、防刷机制、按键时序）；③ **自造术语**（`重置被动计数器` ⇒ 改为「本次攻击/防御点数取最大值」）；④ **自证式括注**（`（目标的骰点与防御牌加成仍然生效）` 这类读者无法据此决策的澄清）。**保留**影响收益预期或安全边界的说明（`优先于不死图腾与末影骰子`、`无视无敌的致死伤害同样有效`、`每类只触发一次、不叠加`、`卸下立牌不会清除已有的护盾`）与**排除项**（`（含专属牌）`/`（不含专属牌）`、`（需安装农夫乐事）`）。涉及筹码：紫色/金色飞星配方说明外的 `railgun`（删伤害公式括注与独立真伤行）、`warp_engine`（「不受该冷却限制」⇒「无冷却」）、`energy_recycler`、`whetstone`、`electric_sword`、`friendship_badge`、`revenge_halberd`、`candy`、`cursed_sword`、`cursed_sword_blue_curse`、`eight_sided_dice`、`electric_glove`、`hand_fan_big`、`magic_quiver`、`magic_tome`、`primordial_core`、`current_core`、`flashlight`、`cutter`、`cutter_blade`；立牌：`teru_passive`（删防刷机制整行）、`padman_active`、`padman_passive`、`pandaman_active`、`pandaman_passive`、`bonnie_active`、`bonnie_passive`、`nardis_active`、`rin_active`、`rin_passive`、`haiqing_active`、`komachi_active`、`parunan_active`。手册同步删除 `teru_sign.3` 整条（防刷机制）。
- **金色飞星配方改为「紫 → 金」进阶配方**:不再复用紫色飞星的基础图案，改为走通用升级模板（红石粉/钻石/上一等级 = 紫色飞星/黄金星盘）—— 与本模组其它进阶筹码一致。
- **删除调试命令重复别名 `resetcardcolddown`**:保留拼写正确的 `resetcardcooldown`（两者此前指向同一实现，属重复登记）。

#### 命令与调试

- **`/astralparty` 新增子命令 `finishsigncooldown [目标]`（立即结束主动技能冷却）**：把玩家级冷却附件 `sign_active_cooldown_end` 写成**当前时刻**，等价于「这一瞬间冷却正好走完」（与电流核心筹码的「立即完成冷却」同款写法），用于排障时立刻重试立牌主动技能。**只结束冷却计时**：不碰锁定（生效中）态 `sign_active_lock_*`、不碰冷却基准 `sign_active_max_cooldown`、也不碰蛟龙立牌（mamushi）的强制冷却硬闸门 —— 因此「技能仍在生效中」与「强制冷却窗口内」两种情况都不受影响（前者此时本来就没有正在跑的冷却：冷却要等生效中窗口结束才开始）。权限门槛（OP 权限级 2）、目标参数（可选 `@a`/玩家名，默认作用于执行者）与其它子命令完全一致，**不带任何数值参数**；执行后可用 `/astralparty dump` 的 `SIGN` 组核对 `sign_active_cooldown_end` 与 `sign_active_lock_*`。

### 内容与平衡性调整
- **忍术飞镖的加成条件放宽为「只要对目标造成远程/魔法伤害」**：原先还要求「已使用伤害类效果牌」（身上带着对怪激光 / 对怪板砖 / 轨道炮 / 定向爆破四个效果之一，或本次命中就是活体书页的法伤）—— 这使得先打出去的**普通箭矢 / 投掷物 / 联动模组法术**都拿不到「目标标记层数」的加成。现改为：**只要佩戴忍术飞镖、并对目标造成远程/魔法伤害，即按目标标记层数加成**（该修饰器本就只在法伤链内求值，「进入判定」本身已等价于「本次是法伤」）。tooltip 与手册条目已同步删去该前提。⚠️ 贯穿之铳（`PIERCING_GUN`）有相同的条件结构 —— 其加成前提与**目标判定**均已按同一裁决对齐（见上方「贯穿之铳」条目）。

#### 伤害与结算
- 修复**活体书页的命中跳字被覆盖、看不到法伤加成**（2026-09-24 用户实测「活体书页不吃标记伤害加成」）：加成本身**一直生效**（掉血数值正确），但客户端跳字是**每个实体一个槽位**（`Map<entityId, 数值>`，后到的包直接覆盖）—— 法伤修饰器链在 `hurt` 内先发出**含加成的完整伤害**，而活体书页在 `hurt` 之后又补发了一次**基础值**，把正确数字覆盖掉了。现把这次补发**移到 `hurt` 之前**：无加成时它就是最终值，有加成时被链内那次覆盖 ⇒ 两种情况都显示正确。⚠️ 仅修复显示，伤害数值未变。
- **活体书页改为「敌对目标选择器 + 高速飞行打击」,不再是被动的法伤增益牌**:使用方式改为**仅能对敌对目标使用**(敌对生物 ∪ 已被激怒的中立生物;不含玩家、不可对自己使用)——把牌拿在**主手**上即自动打开目标选择器(无倒计时;移出手持即关闭、未确认不消耗卡牌),**锁定范围 32 格且含垂直高度差**(目标在你正上方或正下方的坑里同样可选,不再只按水平距离算)。确认目标后,书页**以箭矢 4/5 的速度(2.4 格/tick,飞行时长由目标距离决定)高速飞向目标**,途中逐 tick 跟踪修正航线、**必定命中,且可穿透方块**(全程不做方块碰撞判定);飞行轨迹是一条**连续的发光粒子带** —— 粒子沿每 tick 的位移线段补点投放(不再只在每 tick 的采样点放一次,消除肉眼可见的分段/断点),此前的**深绿色光晕粒子已移除**;命中造成 **2 + 调查员(rin)已用页数** 点伤害,并施加 **1 层标记**。该伤害**登记为法伤**(新增伤害类型 `astral_dice:card_spell`,登记于 `minecraft:bypasses_armor` ⇒ 基础值**无视护甲值与盔甲韧性**,保护附魔与抗性提升仍会减免),因此受全部法伤加成影响 —— 忍术飞镖 / 贯穿之铳 / 紫晶骰子 / 标记喷罐 / 魔法箭袋 / 忍者立牌的「效果牌伤害增益」/ 书签**全部照常生效**。原有的「效果期间自身所有远程与魔法伤害 +2+已用页数」被动行为已**移除**;书页命中本身不进入骰战结算(与定向爆破、电击手套的范围伤害同一口径)。命中伤害数字改用**法伤绿**(与法伤加成跳字同色),不再跳普通伤害红;该牌改为**纯即时伤害**、**不再给玩家任何效果** —— 出牌后曾有的 1:00「活体书页」效果已整段移除(效果栏不再出现任何图标、也不冒药水粒子,忍术飞镖/贯穿之铳对书页命中的加成改按本次伤害类型判定,照旧生效);本轮冷却期间手持该牌**按下左键**会照自己和其它效果牌一样给出「本轮出牌数已用完!剩余冷却 N 秒」提示,不再毫无反馈。
- **伤害跳字的显示口径调整**：① **法伤跳字（草绿色）改为显示该次命中的完整伤害** = 原始伤害 + 法伤加成（四舍五入取整）—— 例：箭矢本身打出 6 点、法伤加成 4 点，现在跳 **10**（旧写法只跳加成的 4，与实际掉血不符）；② **攻击伤害与法伤跳字一律去掉「+」号**，直接显示数值。
- **活体书页的飞行特效不再遮挡第一人称视野**：发射起点从「眼睛位置」改为**沿瞄准方向前移 1 格**（目标更近时最多只前移到与目标距离的一半）；同时**凡落在任意玩家眼睛 1.25 格内的粒子一律不再生成**（拖尾、命中爆发与闪光一并适用）⇒ 第一人称下书页从镜头前方约 1 格处开始飞，白光不再糊在屏幕上。代价是**贴脸目标**（眼睛 1.25 格内）时看不到命中特效，伤害与标记结算照常。
- **新增公共配置项 `allow_firearm_damage`（默认 `false`）—— 枪弹/炮弹类伤害是否计入法伤改为可配置**：法伤模块对军火类弹丸（枪械 / 火炮 / 军火类模组等）的屏蔽此前是**写死的**：只要伤害类型标识或弹丸类名里出现 `bullet`/`gun`/`firearm`/`cannon`/`shell`/`missile`，该次伤害一律不计入法伤、也吃不到任何法伤加成。现在这一屏蔽改由公共配置 `allow_firearm_damage` 控制，**默认仍按原样屏蔽**（默认行为与之前完全一致，不需要做任何设置）；把它设为 `true` 后，这类军火弹丸**不再被关键词直接排除**，而是和箭矢/法术一样走正常的作用域白名单判定（例如继承原版箭矢类的弹丸会因此计入法伤、可享受法伤加成）。⚠️ 配置在**启动时读取**，改完需要重启游戏才生效。

#### 立牌与技能
- **充能流派固定效果改口径：有充能时立牌主动冷却至多 160 秒、效果牌冷却至多 20 秒**（原为「冷却 -20%」的按比例减免）：改为把**基础值**封顶 —— 立牌主动基础 180 秒 ⇒ 160 秒、效果牌基础 30 秒 ⇒ 20 秒；封顶之后再叠加其它减免（诡异骰子 -50% ⇒ 有充能时 160÷2 = 80 秒；枪匠「精密技巧」的 120 秒基础值低于上限 ⇒ 有充能时不受影响）。**已经在跑的倒计时不受影响** —— 只有新开始的冷却按新数值计算。旧的按比例减免常量与其入口已删除（共享前置库 `starengine_lib` 侧一并删除并升版）。

- **活体书页的「连续出牌」改为命中门槛**:出牌数 +1 不再在**使用**时无条件累加,改为**仅当命中前目标已有 3 层及以上标记**时补记 1 点本周期出牌数 —— 从 0 层起需要**第 4 次命中**才会首次触发(本次命中施加的那 1 层不计入门槛)。累加值仍严格受全局规则约束:**单轮出牌数封顶 9 张**。

- **史莱姆立牌的主动技能「治愈粘液」改为目标选择器技能**：按下主动键后进入目标选择，可指向任意玩家（**鼠标右键 = 对自身使用**）；确认后 —— ① 目标获得 **3 层治愈 + 瞬间治疗**（原为「自身」，现在跟着被指向的目标走）；② 以**目标为中心**，周围 16 格内的玩家/宠物/可骑乘生物获得瞬间治疗；③ 同一范围内敌对生物获得缓慢 (1:00)（原为这两项以**自己**为中心）；取消或 30 秒超时**不消耗冷却、也不发风扇筹码的牌**。被动「细胞分裂」（受到伤害 +1 层治愈、主动冷却 -10 秒）不变。

#### 物品、筹码与交易
- **四张「可对他人使用」的效果牌改为「手持即选目标」**：**加急加快**、**奢华大餐**、**你有我有**、**狂暴**。把卡牌拿在**主手**上就会自动打开目标选择器（**不需要按任何键**），**卡牌离开主手（换到副手/背包、丢弃或切换物品）立即关闭**，且此模式**没有倒计时**（不像立牌，立牌的选择会话仍有 30 秒窗口）。**确认之后才真正生效并消耗卡牌 —— 关掉选择器不消耗**；操作与立牌同一套：左键确认 / 鼠标右键对自身使用 / 下蹲右键或 J 取消，**取消后这张牌只要还在主手上就不会再次自动打开**（抑制闩，需先把它移出手持再重新拿起才会重新开启）。选择范围由原来的「准星 5 格内」统一为该牌的选择器半径（默认 16 格）；**狂暴改为只能对玩家或自己使用**（不再能对其他生物使用）；你有我有仍然不能对自己使用（按下鼠标右键只会提示「该技能无法对自己使用」，选择器保留）。旧方案里的「下蹲右键对其他玩家使用」路径已移除。卡牌 tooltip 相应改为**两行式**：第一行是精简用法「左键 对准其他玩家使用，右键 对自身使用」（你有我有不能对自己使用，只写左键那半句），第二行只写这张牌本身的效果，不再混写释放手势与消耗规则。
- **赏金奖励池不再提供「活体书页」与「命运的指引」，也不提供新出的「符卡-福」与「符卡-祸」**：这四张牌都是**专属效果牌**，而**专属效果牌不会进入任何赏金池** —— 专属牌只允许由对应的立牌发放（「符卡-福」「符卡-祸」只能从风水师立牌获得：骰点 1 / 6 的被动与主动「白泽赐福」），随机卡牌池与赏金奖励池一律不提供。两条发布线的赏金奖励池已把**原先就在池内**的那两张整条移除（新出的两张本就不在池内）—— 赏金奖励池不再刷出、也不再能兑换它们；其余非专属奖励与其它卡牌不受影响。
- **创造栏与手册中，专属符卡「符卡-福」「符卡-祸」移动到「命运的指引」之后**：两处顺序同步调整（创造栏中两卡紧跟「命运的指引」，手册条目的排序号紧随其后），原先排在它们后面的伤害效果牌（对怪激光 / 对怪板砖 / 轨道炮 / 定向爆破 / 活体书页）顺次后移。

#### 文案与手册
- **活体书页的说明文案精简为一句,并修正伤害数值未染色;手册条目同步重写**:卡牌 tooltip 现在只有一句 ——「瞄准敌对目标使用，对目标造成 §e<实时伤害>§7 点法术伤害，并施加一层“标记”。命中已有 §e3§7 层及以上标记的目标时，本出牌周期出牌数 §e+1§7」。原先单列的第一行用法「对敌对目标使用 活体书页」已并入这一句;飞向目标 / 必定命中 / 可穿透方块这些描述从 tooltip 撤下(完整口径仍写在手册条目里)。伤害数值随调查员已用页数**实时更新**,并修好了此前**未染色**(显示为灰色)的问题。手册条目按新的使用方式(手持即选、仅敌对目标、无倒计时)与门槛规则重写。目标选择器里该牌显示的技能名为「活体书页」。另新增该伤害类型的死亡提示文案(「被飞来的书页撕碎」/「被某人的活体书页撕碎」)。
- **26.1.2 的语言文件与 1.21.1 / 1.20.1 完全对齐，删掉 3 处只写在 26.1.2 上的实现细节注释**：这三处都不是玩家创建内容时给出的主动 / 被动原文，而属实现层说明 —— 能量回收筹码的「（单 tick 位移过大视为传送，不累计）」（手册条目与物品说明各一处），以及枪匠立牌被动多出的首行「装备时，主动技能冷却时间减为 120 秒」（该被动照旧生效，只是不再写进物品说明）。起因是 26.1.2 的语言文件此前按「缺键就补」的方式同步，**已有键的取值从不回改**，于是这三处一直留在该线上。现在各线（1.20.1 / 1.21.1 / 26.1.2）× 三语（中 / 英 / 日）共 **805 键逐键一致**，剩下的差异只有两处**平台性**差异：① 26.1.2 的按键分类键名是 `key.category.astral_dice.main`（由 26.1.2 的 `KeyMapping.Category` 决定的翻译键格式），1.20.1 / 1.21.1 为 `key.categories.astral_dice`；② 1.20.1 的**复仇长戟**清单不含 1.21 才加入的原版效果（蓄风 / 盘丝 / 渗浆 / 寄生 / 袭击之兆 / 试炼之兆）。同时修正 26.1.2 语言文件里 `msg.astral_dice.komachi_active_cooldown` 一行的缩进（8 空格 → 2 空格，与其余各行一致）。

### 已修复BUG

#### 伤害与结算
- 修复**活体书页首张命中伤害偏高（3 而不是 2）**：此前「调查员已用页数」在**使用卡牌时**就 +1，于是第一张书页命中时把这一页也算进了伤害（2 + 1 = 3），而 tooltip 显示的却是 2（不含本次）⇒ 显示与实际不一致。现改为严格按「**先造成伤害 → 再施加标记 → 最后累计页数**」结算：本次使用带来的那一页只让**后续**命中 +1 —— 第一张固定 **2**，其后 3 / 4 / …（佩戴调查员立牌时），tooltip 显示与实际命中数值一致。随之明确：**未命中的书页不再计入页数**（目标在飞行途中死亡 / 失效 / 换维度 / 超龄）。

#### 立牌与技能
- 修复**被激怒的中立生物无法被目标选择器选中**（2026-09-18 游戏内实测报告）：本模组的全局口径是「敌对目标 = 敌对生物 ∪ 已被激怒的中立生物」（唯一入口 `HostileTargets`），但目标选择器的可选中判定只认原版的「敌对生物」标记 ⇒ **被激怒的铁傀儡 / 狼 / 北极熊 / 蜜蜂**会被判成「对准错误目标」而无法确认（与主线版本口径不符）。现改为可选中判定统一走同一入口 —— 枪匠「弱点反击」的 `ENEMY` = 敌对生物 ∪ 已被激怒的中立生物；秘密侦探「隐匿行动」与占星师「虚弱印记」的 `ENEMY_OR_RIVAL` = 上述集合并上「非队友玩家」。客户端准星判定、客户端半径内其它目标的高亮、服务端确认三处判据完全一致（服务端仍是权威校验）。**不改变**任何技能的作用范围与效果，只是把「可被选中」的集合补齐。**注意**：被激怒的中立生物仍按中立配色显示（黄框 / 「中立」标签），与既有「标签与框色同源」的口径一致；杀伤类效果本身的敌对集合本就包含它们，二者现在一致。
- 修复**目标选择器立牌的专属提示被通用提示覆盖**：确认目标后，服务端先发出立牌自己的专属提示，紧接着又发出通用提示「已对 X 施加效果」，而屏幕下方的 actionbar 只有一格、后发者覆盖先发者 ⇒ 玩家**只看得到通用提示**（秘密侦探、占星师、游戏大师三条专属文案等于白写）。现在通用提示改为在施法**之前**发出，专属提示正常显示（游戏大师显示「熊孩子特权：已对 X 施加 1 张卡牌与鼠鼠护盾」）。
- 修复**多人服务器上离线后部分立牌的主动技能会提前解除「生效中」状态**：锁定的截止时刻按**绝对时间**计算，而技能效果的剩余时长在**离线期间不走** ⇒ 离线时长超过剩余锁定时间后重登，锁定会被判定为已结束、主动技能可提前使用（**经商立牌**的村庄英雄增益最长 15 分钟，最明显；护法、扫地机、吸血鬼、大当家、骇客、大侦探等同机制但时长短得多）。现在**锁定计时在离线期间一并暂停**（与效果同步：效果的剩余时长不走，锁定的剩余时间也不走），**忍者的宽限窗口**同样适用。另修复**骇客立牌**在跨离线重登后的三处判定：隐身仍在却会被生物重新索敌、攻击破隐的加成与效果会提前失效、本机视角的隐身渲染抑制会提前失效。
- 修复**手持效果牌时 ESC 菜单（暂停菜单）里所有按键都点不动**：效果牌是「手持即选择」，而打开界面时**只有立牌主动的会话会被取消**，效果牌会话被刻意保留（好让你按 ESC 只是临时盖住提示、关掉界面继续选）—— 但旧实现会在会话存活时**取消每一次鼠标按下**，导致原版暂停菜单收不到任何点击（背包、卡牌栏、聊天栏同样受影响）。现改为**界面打开时鼠标一律交回界面**：菜单按钮可正常点击、也不会顺手确认目标；关掉界面后选择会话照常继续（原有的「移出手持即关闭」与「立牌主动按 ESC 即取消」口径不变）。
- 修复**手持效果牌时滚轮被锁死、无法切换物品栏槽位**：效果牌是「手持即选择」（把牌拿在主手上就自动打开目标选择器），而旧实现把**所有**选择会话的滚轮一律拦截 ⇒ 玩家拿着加急加快 / 奢华大餐 / 你有我有 / 狂暴 / 活体书页时滚轮完全没用，牌像被焊在手上（既切不了槽也换不了物品）。现改为**只对立牌主动（按键开局）的会话拦截滚轮**；效果牌的会话**放行滚轮** —— 滚一下即可换槽，牌离开主手即退出选择（与既有的「移出手持即关闭」口径一致，取消后仍不会自动重开，需先移出手持再重新拿起）。
- **修复三种立牌因合成表重合而合不出来**：立牌的合成结果由「形状 + 材料」唯一决定，而**风水师 / 教主**、**绿洲女王 / 上班族**、**蛟龙 / 大当家**三对立牌此前共用**同一张**合成表 —— 同一个摆放游戏只会给出其中**一种**结果，于是每一对里总有**一种立牌永远合不出来**（在配方查看器里点它，合成台给的仍是另一种）。现在三对各自改用独立材料：**教主**改用**荧石**、**绿洲女王**改用**仙人掌**、**蛟龙**使用**海晶灯**（风水师 / 上班族 / 大当家的配方保持不变）⇒ 这六种立牌全部可正常合成，配方查看器显示与实际产出也一致。
- 修复**把鼠标指向「教主立牌」时游戏直接崩溃**（2026-09-21 实机报告）：该立牌的两条技能说明里的百分号（**50%**）写法不合法，游戏在绘制物品提示时解析失败、**当场崩溃** —— 创造模式物品栏、自己的背包、配方查看器等**任何会显示该提示的地方**都会触发（风水师立牌及本模组其它立牌、筹码、卡牌、效果牌的同类文案经逐条核对**均无此问题**）。现已修正该立牌的全部相关文案（中英同步），并给物品提示的绘制加上兜底：**今后即使文案再写错，也只会把该字符原样显示出来，不会再崩溃**。
- 修复**四个立牌的被动说明里重复了技能名**（大当家、风水师、怪力侦探、人偶师）：被动标题由界面单独给出，而正文首行又写了一遍技能名 ⇒ 同一名称连续出现两次。现删去正文里重复的名称前缀（大当家的条件句改为「拥有该效果时」，语义不变）。
- 调整**三条合成配方**（2026-09-23）：① **以毒攻毒**效果牌的无序配方由「谜之炖菜 + 红色蘑菇 + 兔子脚 + 星盘」精简为「**红色蘑菇 + 星盘**」（移除谜之炖菜与兔子脚）；② **教主立牌**的填充材料由**荧石粉**改为**荧石**；③ **蛟龙立牌**的填充材料由**海晶碎片**改为**海晶灯**。后两条只替换填充材料，配方形状、档位与产出不变（合成台与配方查看器显示同步）。
- 调整**怪力侦探立牌**主动「怪力投掷」的四项口径：① **落地伤害改用法术伤害** —— 原按「玩家近战」结算，会意外进入骰战（吃骰伤）并触发与近战伤害相关的筹码；现走本模组的法伤类型 `astral_dice:card_spell`，并显示**法伤颜色**的伤害数字。② **不再把墙后的目标拉出来** —— 候选目标须**视线可达**，被方块遮挡的一律不投掷。③ **落点改为「准星优先 + 自动回退」** —— 准星射线在 **1–6 格**内命中**地面或水面**时用该处；瞄准**更远处或天空**时自动改丢到**面前 6 格**；若落点被**掩体或高方块**挡住（自眼睛到落点的路径被挡、或该处地面之上不足 3 格净空），则**向内逐格靠近**重试；只有当**面前 1–6 格全部不可落**（被方块堵死）时才在动作栏提示，且**本次主动零消耗**（不进冷却、不充能、tooltip 文案同步为「将 12 格内所有敌对目标扔向面前 **1-6 格**的位置」（不再写「准星指向的地面」）。④ **落地后再冻结目标 AI 2 秒** —— 落点就在玩家面前，恢复 AI 会立刻反手攻击甚至击杀玩家；解冻时同时清掉其索敌目标。
- 收紧**飞星筹码**与**人偶师立牌**「路过」判定的范围口径：原判据只把一次三维膨胀的盒（`getBoundingBox().inflate(半径)`）当作命中，其竖直容差达「脚底 −3 … +4.8 格」、**比水平还宽** ⇒ 站在 4 格高的台子上仍会命中地面的怪/玩家（实机取证：+4 格被接受、+6 格被拒绝）。现改为「**水平圆柱**（水平距离 ≤ 3 格）+ **同高度窗口**（脚底高差 ≤ 2 格）」两级判据，「取最近」也改用水平距离与门限同口径 ⇒ 上下台阶（含跳跃约 1.25 格）照常触发，**跨 2 格以上的高台/坑洞不再触发**。

#### 物品、筹码与交易
- 修复**装备骰子时筹码栏偶尔不增加**（表现为装备后要等约 1 秒才出现，甚至当场看不到）：此前「装备骰子 → 立即获得对应数量的筹码栏」这一步实际从未生效，筹码栏只能靠每秒一次的兜底检查补上 —— 装备的瞬间（或刚打开饰品槽界面时）看到的仍是 0 格，过一秒再看才出现，因此像是「偶发不增加」；若在这一秒内退出游戏，这次应得的筹码栏位还会被当作 0 存进存档。现在装备骰子会**立即**按骰子品阶与星级给出筹码栏位，并在**进入世界 / 数据包重载 / 死亡复活**后各对账一次；筹码栏位数改为由本模组直接声明（不再用累加方式改写），因此**旧存档的残留数值、饰品槽被管理员重置、同步丢失**等情况都会在 1 秒内恢复到应有的格数，不会再出现「该有 2 格却一直是 0 格」或「格数越用越多」。换骰子时**不会**因为读数瞬时为空而把栏内已放的筹码弹出（栏内还有筹码时保持占用它的格数，直到你自己取走）。
- 修复**卡牌（含符卡）的多行说明中间出现方块乱码**：原版只在「放不下、需要折行」时才拆行，放得下时整段按**单行**绘制 ⇒ 说明里用作分行的换行符被渲染成**方块占位符**（是否出现还取决于屏幕宽度与鼠标位置，看着像随机）。现改为逐行拆分后添加，多行说明在任何位置都不再出现方块。

### 安装要求

- ✅ **本版本把前置模组 StarEngine Lib 内嵌进了本模组 —— 玩家无需再单独安装**：产物内自带一份 `starengine_lib`（内嵌于 `META-INF/jarjar/`），由加载器在启动时自动载入，你只要把本模组 jar 放进 `mods` 目录即可。
- ⚠️ **请不要再单独放置 `starengine_lib-*.jar`**：加载器按 modId 去重时**优先采用 `mods` 目录里那一份、丢弃内嵌副本** ⇒ 如果那份是**更旧**的版本，就会盖掉本模组自带的新库（表现为 `NoSuchMethodError` / `NoClassDefFoundError`）。此前手动装过库的，请把它删掉。
- **内嵌版本 = `1.0.3`，兼容区间 `[1.0.3,2.0)`**（与 `mods.toml` 里声明的前置区间同源）：该库仍是**必需**前置（自 1.3.0 起本模组大量共享实现位于其中），只是改为随本模组一起分发。
- 库的源码仓库：<https://github.com/merlin-kitsune/starengine_lib>。

## 2.0.0-SNAPSHOT.5

### 内容与平衡性调整

#### 立牌与技能
- **占星师 / 秘密侦探 / 枪匠的目标选择改为「前置门控」:按下主动键只开启选择会话,其余反馈全部推迟到确认目标之后**:此前按下主动键会**立即**走完原流程的剩余步骤 —— 发放手持风扇-大/小的效果牌、触发立牌主动响应事件(占星师与秘密侦探显示默认提示「<立牌名>:主动技能已启动!」,枪匠显示「请选择敌对目标向其施加『破绽』」),而随后取消选择或 **30 秒**内未确认并不会收回这些反馈(等于什么都没发生却白拿一张效果牌、还看到「已启动」)。现改为:按下主动键**只**开启目标选择会话(会话时长仍取自 `GameplayConstants.SKILL_WAIT_SECONDS`,不写死数字),发牌、主动响应提示、玩家级冷却/锁定与电流核心充能、技能效果**全部**推迟到**确认合法目标之后** —— 确认时由该次释放的动作写入冷却与充能,再由恢复点发牌并抛出主动响应事件;取消 / 超时(窗口时长不变) / 会话被新会话替换 / 登出 / 死亡一律清除待执行记录,该次主动等同「未使用」:不发牌、不提示、不进冷却、不消耗电流核心充能。枪匠的「请选择敌对目标向其施加『破绽』」提示改在**会话开始**(按下主动键)时发送,不再挂在确认之后的主动响应事件上(否则会在「破绽」已施加之后再要求玩家选择目标)。三个立牌之外的立牌、效果牌流程逐字不变(双版本一致)。

### 已修复BUG

#### 立牌与技能
- 修复**1.21.1 版加载模组时直接崩溃、根本进不去游戏**（2026-09-17 实机定位）：枪匠立牌（`MosesSignItem`）在「目标选择前置门控」改造后**不再注册任何事件订阅方法**，但类上残留了加载器的自动订阅标注 —— 1.21.1 的 NeoForge 对「标注为订阅者却没有任何订阅方法的类」会在**模组构造阶段**直接抛异常（`class … has no @SubscribeEvent methods, but register was called anyway`），继而 `Failed to register automatic subscribers` → `Failed to wait for future Mod Construction`，整个模组被拒绝加载（表现为启动即停在 `Mod Construction` 失败，与玩法无关）。现删除该残留标注，并在原处加注释说明本类**不得**再标注订阅者以免回归；1.20.1 侧同源的空标注一并清理（Forge 对该情形不抛异常，故此前从未暴露，但同属死标注）。修复后 1.21.1 实机冷启动正常进入世界。

## 1.2.1-hotfix


## 1.2.1

### 新内容

- **新增 `/astralparty` 管理员调试命令(4 个子命令 + 2 个别名,仅 OP 权限级 2)**:`cleareffect` 清除**全部 33 个**本模组效果;`clearcardeffect` 只清**效果牌施加的效果**(= `EffectCardPeriod` 的「效果待定」注册表 `EFFECT_PENDING_SOURCES`,共 9 个,即出牌锁第 ③ 条的来源);`resetcardlock` 重置出牌锁的**出牌数**(含全部「每轮一次」标记)与**出牌冷却**,其别名 `resetcardcolddown`(原话拼写)与 `resetcardcooldown`(拼写正确版)与主字面量**共用同一实现**;`dump` 是**只读**子命令:一条命令把关键状态倾倒成 `APDUMP|<组>|<键>=<值>` 行(组固定为 `HEAD`/`LOCKRAW`/`LOCKDERIVED`/`SIGN`/`EFFECTS`/`PENDING`),同时走玩家 chat 与 `latest.log` 两条通道(后者保证自动化能读到),行内不含颜色码(§ 会破坏正则)、数值十进制、tick 用 long、布尔 `true/false`,多玩家按选择器顺序逐段输出且段内行序固定(不依赖任何 `HashMap` 迭代序);输出**原始值优先于派生值**,`LOCKDERIVED` 组与 `is_sign_active_locked` 是**判定入口字段**(行尾标 `assert=forbidden`)、**禁止作为断言落点**;其目的正是替换「纯读探针」代码,让 原生 shell 侧直接对日志做正则断言。`dump` **不改变任何状态**(只经 getter 与 `is*` 判定,不输出原版或其它模组的状态)。四个子命令均 `requires(src -> src.hasPermission(2))`,**只在服务端**注册与执行,**随 jar 发布**、不设 dev/测试专用开关。能力边界严格限定为「重置 / 清除本模组自身状态」:不给予任何资源(物品/卡牌/筹码/星币/星光/治愈/最大生命),不提供「把任意数值设成任意值」的通用写入(没有 `seteffect`/`setcooldown`/`setplaycount` 之类入口),默认只作用于执行者、给了玩家选择器才作用于该玩家(绝不隐式作用于全体),不触碰原版或其它模组的玩家状态(如光谱箭施加的发光)。目标参数可选(`@a`/玩家名),执行者不是玩家且未给参数、或选择器解析不出玩家时返回可读失败文案而不抛异常。实现要点:效果移除统一经内部通道 `ModEffectRemoval`(外部清除拦截器会取消全部 `astral_dice:` 效果的移除,直接 `removeEffect` 会让命令完全无效;走内部通道同时自动遗忘计时器守卫的 `effect_timer_ends` 记录——否则守卫会把效果原样施加回来——并自动清 `undercover_source`),并在移除后清理与所清效果**同生共死**的耦合状态(`fate_active_until`、`weak_mark_source`、`sign_ready_type`/`sign_ready_expire`);`healing_points`/`healing_timer_end`、`investigation_stage`、`cursed_sword_*`、`empower_decay_at` 等资源与进度计数器,以及立牌锁定态 `sign_active_lock_*` 一律**不动**(锁定态由玩家级 tick 自动迁移为冷却)。新增只读入口且两版本同步:`ModEffects.ALL`(由 `DeferredRegister#getEntries` 的活视图派生,新增效果自动纳入)、`EffectCardPeriod.effectPendingEffects()`(由效果待定注册表去重派生)与 `EffectCardPeriod.effectPendingSources()`/`effectPendingSourceIds()`(同一注册表的逐条只读视图 + 稳定来源标识,供 `dump` 输出每个来源自己的 `isActive`);反馈文案走新增的 8 个 lang key(中英 × 双版本)。

### 内容与平衡性调整

#### 伤害与结算
- **电磁炮**:雷击伤害改为 **5 + 本次攻击(骰战最终)伤害 × 50%**(下限 5 点;此前为"本次攻击伤害的 50%、下限 5 点"),由 `STRIKE_DAMAGE_BASE`/`STRIKE_DAMAGE_RATIO`/`STRIKE_DAMAGE_MIN` 三个常量共同表达,实际数值经原版 `LightningBolt#setDamage` 覆写(两版本同源)。雷击的**伤害类型同时改为真伤**(`astral_dice:true_damage`,登记于 `minecraft:bypasses_armor` → **无视护甲值与盔甲韧性**;保护附魔与抗性提升仍会减免):原版 `minecraft:lightning_bolt` 不在该标签内(实机核对),故新增 `EntityThunderHitMixin` **只对电磁炮自己降下的闪电**替换伤害源(标记集合 `RailgunBolts`,在 `RailgunChipItem#strike` 中登记),雷击的**命中范围同时收窄为「仅敌对生物与已被激怒的中立生物(如被攻击后的末影人)」**——自己、友方宠物、中立动物、盔甲架等一律整段取消(既不受伤也不被点燃;原版闪电对这些实体是照打不误的)。原版闪电的其余行为(点火、闪电苦力怕、僵尸猪灵/女巫转化、`onEntityStruckByLightning` 事件)一律不变;并补齐该伤害类型的死亡消息文案(中英 × 双版本)。**命中范围的实施位置(2026-09-14 补充,独立验证发现并修复)**:白名单已从 `Entity#thunderHit` **上移到 `LightningBolt#tick` 的目标筛选**(新增 `mixin/LightningBoltStrikeScopeMixin`,`@ModifyArg` 把原谓词 `Entity::isAlive` 与白名单相与,定点依据已用 `javap -c` 从两版本合并 jar 核对),因为海龟/村民/猪/蘑菇牛**覆写了 `thunderHit` 且不调用 `super`** —— 旧实现只在 `Entity#thunderHit` 里 `cancel`,对这些覆写类完全无效(海龟仍被 `Float.MAX_VALUE` 秒杀、村民仍转女巫、猪仍转僵尸猪灵、蘑菇牛仍换肤),且 `onEntityStruckByLightning` 事件与 `CHANNELED_LIGHTNING`("Very Very Frightening")成就也不受实体白名单约束(成就吃的是同一份实体列表)。上移后非敌对目标**在进入循环之前就被剔除**:不受伤、不转化、不触发事件、不进成就;方块着火/避雷针等世界行为按原版保留。同时**排除雷击施放者自己拥有的宠物**(`OwnableEntity#getOwnerUUID()` == `bolt.getCause().getUUID()`)——被激怒的已驯服宠物(如自己养的狼)不再挨自己的雷击。**命中范围的敌对判定已对齐全局双参口径(2026-09-15)**:判定改用带上下文的 `HostileTargets.isHostile(viewer, target)`,其中 `viewer` = 落雷来源玩家(`bolt.getCause()`,由 `RailgunChipItem#strike` 写入),故**你视为敌对的玩家**(非同队伍、且曾主动攻击过施放者)同样会被电磁炮落雷命中,与其它范围/波及效果的口径完全一致(此前单参判定下玩家一律不计入);无闪电实例的退化重载拿不到来源玩家,玩家仍不计入敌对。
- **伤害效果牌(法伤)改走真伤**:远程/魔法命中的效果牌加成不再并进本次伤害事件(并进去会连同武器伤害一起吃护甲值/盔甲韧性/保护附魔的减免),改由 `ModDamageTypes.trueDamage(level, player)` 单独结算——**只有效果牌那部分穿甲**,基础武器伤害照旧。定向爆破与电击手套的范围波及伤害同步改真伤。
- **统一「敌对目标」判定口径**:新增唯一入口 `combat/HostileTargets.isHostile(Entity)`,口径 = **敌对生物(`net.minecraft.world.entity.monster.Enemy`)∪ 已被激怒的中立生物(`NeutralMob#isAngry()`,即 `getRemainingPersistentAngerTime() > 0`)**;双版本各 **24 处**玩法判据点(贯穿之铳门、定向爆破/电击手套/大当家溅射/标靶/手持风扇小大的范围筛选、调查阶段增益、嘲讽反击、诅咒之剑/电流剑/智能手表/探天卫星/手电筒/肾上腺素/电磁炮的触发与击杀计数、史莱姆「治愈粘液」的缓慢、骇客的解除隐身与被动类型、秘密侦探「关键线索」)全部改调该入口。此前只有电磁炮雷击一处做了 anger 判定,**被激怒的狼/铁傀儡/北极熊/蜜蜂**(全原版 `NeutralMob` 直接实现者仅 6 个,其中只有这 4 个不是 `Enemy`)在其余各处一律被漏掉;末影人/僵尸猪灵/猪灵等"敌对类中立生物"本身就是 `Enemy`,一直计入,且**平静(未激怒)时同样算敌对目标**(本次裁决维持现状)。顺带修正 **5 处用全限定名 `net.minecraft.world.entity.monster.Enemy` 绕过统一入口**的历史写法(定向爆破 AOE、标靶最近敌对目标、大当家溅射、骇客解除隐身、秘密侦探关键线索);**战利品注入池**(`LootInjectionHandler` 的 `instanceof Monster`,怪物类 0.3% 掉星盘)属掉落池口径、与"敌对目标"无关,刻意不改。
- **标记层数上限由 16 层提高到 32 层**:标记(`marked`)的可叠加上限现为**固定常量** `GameplayConstants.MAX_MARKER = 32`(原为配置项 `max_marker`,该配置项已删除,见下一条);施加标记的唯一入口 `MarkManager.apply` 仍按 `MAX_MARKER - 1` 钳制效果等级,故层数上限 **32 层**(层数数字由原版标签 `enchantment.level.N` 提供,**仅在 2~10 层(amplifier 1..9)时**显示在物品栏效果面板的标签与悬浮提示上,11 层及以上不再显示数字;原版 HUD 只画图标、不显示层数)(双版本一致)。
- **真伤结算不再被无敌帧削减或吞掉**:新增数据包标签 `data/minecraft/tags/damage_type/bypasses_cooldown.json`,把 `astral_dice:true_damage` 登记进去(**原版 1.21.1 与 1.20.1 的 client-extra 资源 jar 里都没有这个标签文件,故本模组的文件即其定义**;已逐条核对两版本 jar 的 `data/minecraft/tags/damage_type/` 目录),`LivingEntity#hurt` 里 `invulnerableTime > 10` 的早退分支因而不再对真伤生效(两版本同一处判据:1.21.1 `LivingEntity.java:1190` / 1.20.1 `:1131`)。受益者:效果牌法伤加成、定向爆破与电击手套的范围波及、大当家溅射 —— 它们都以嵌套 `hurt(true_damage)` 结算,恰好落在原版刚写好的 20 tick 无敌帧内,`加成 ≤ lastHurt` 时被整段丢弃(实测:箭 1 点 + 激光 +4 只落地 3 点)。**副作用如实写明**:电磁炮雷击走的是**同一个** `astral_dice:true_damage` 类型,因此也一并穿透无敌帧;`astral_dice:dice_damage`(反击注入与绯红骰/王之力自伤)**未**纳入该标签,行为不变。
- **敌对玩家规则(全局,2026-09-15 用户裁决)**:非同队伍、且**主动攻击过你**的玩家一律视为敌对目标(记录见新增的 `combat/PlayerHostilityTracker`,服务端内存静态表),故**大当家溅射与电磁炮落雷(2026-09-15 对齐,`viewer` = 落雷来源玩家 `bolt.getCause()`,见「电磁炮」条)现在也会对这类玩家造成同样效果**;`HostileTargets` 新增带上下文的 `isHostile(Entity viewer, Entity target)` 重载(原有单参重载语义不变,玩家不计入),大当家溅射、调查阶段增益、贯穿之铳门等调用点改用两参重载。**记录排除**本模组内部的范围/波及结算(`DiceCombatEvents.isInternalAoe()`)与反击注入(`isInCounterChain()`),也不记录自伤与任一侧非玩家目标的情形;玩家**死亡**(LOWEST,晚于保命方的"取消死亡")、死亡重生克隆与**退出服务器**时清除该立场(作为攻击方与作为受害方的记录一并清除,不持久化、服务器重启即清空)。

#### 立牌与技能
- **大当家立牌·溅射改为被动单次效果**:触发骰神赐福时若养精蓄锐已满 5 层,则**消耗 2 层**(替代常规的 -1 层,且这 2 层在溅射**真正生效时**才扣除),并在**本次攻击伤害定稿后立即**对**目标及其 6 格范围内(含目标本身)**的敌对目标造成本次攻击伤害 **88%**(**下限 5 点**)的伤害;伤害类型改为**真伤**(`astral_dice:true_damage` → **无视护甲值与盔甲韧性**,保护附魔与抗性提升仍会减免),命中时附带爆炸粒子与音效(**仅视觉表现**)、**不破坏方块**、**无友伤**(只命中敌对目标)。同时**修复溅射对主目标不生效**的缺陷:原版 `LivingEntity#hurt` 先用「骰战结算前的武器伤害」写好 `lastHurt`/无敌帧、再触发本模组的伤害事件,溅射因此落入"无敌帧内不更低的伤害被丢弃"分支而整段消失(实机:主靶只掉近战 3 点、5 点溅射凭空消失);现只对主目标临时清零无敌帧再结算,实测主靶恢复为「近战 + 溅射」全额。旧实现(主动消耗 2 层 → 下次赐福期间每次攻击持续扩散,6 格、其他敌对目标)已移除,主动技能不再消耗层数。
- **出牌轮收尾口径(2026-09-15 用户裁决)**:本轮**所有效果计时器结束后**同样进入一轮 30 秒冷却 —— 判据为出牌数未达上限且 `EffectCardPeriod.getRemainingBlockTicks(player) <= 0`(剩余被锁时长由已注册的"效果待定"源自动推导,不硬编码效果列表),时长与"打满上限"复用同一 `ChargeManager.cooldownTicks` 口径;但**不作废剩余出牌数**:该分支不把计数补齐到当轮上限,`isBurstFull` 因而保持为假,冷却期间仍可继续出牌,冷却到期后计数归零。"打满上限即进入冷却"的不变量不变;另规定一轮冷却**已在跑**时不得被冷却期间的补牌重启或延长(否则补得越晚冷却越长、持续出牌时周期永不结束)。同时**死亡路径不再调用 `EffectCardPeriod.clearRoundBonuses`**(相关附件键都不是 `copyOnDeath`,新实体上本就是默认值),该入口的调用点收敛为 `registerPlay` 的周期边界、`tick` 的周期结束与忍者宽限强重置 `forceResetRound` **三处** —— 2026-09-15 起三者共用同一套清理项:除一次性出牌数加成 / 可口糖果 / 探天卫星 / 活体书页本周期累计外,**电击手套本周期已武装的法伤扩散(附件 `electric_glove_aoe`)也统一在 `clearRoundBonuses` 里解除**(`ElectricGloveChipItem.disarmAoe`,下个周期可重新武装;此前该调用只写在 `tick` 情形 1,于是忍者宽限期满走的 `forceResetRound` 不解除武装,两条"轮次完全重置"路径的清理口径不等价)。
- **立牌主动技能改为「三态」:可用 → 锁定(生效中)→ 冷却 → 可用**:此前主动技能只有「可用 / 冷却」两态,凡施加带时长效果的主动一按下即起冷却,效果还在跑时冷却已经走完,可以立即再次触发。现细化为三态——主动触发成功后,若本次**确实施加了带时长效果/自身计时器**,则进入**锁定(生效中)**态:必须等**该技能施加的全部计时器跑完**(触发时刻算定的全部到期刻取 max,作为门控硬上界)才允许进入主动技能冷却,锁定期内**按键无效**并提示「%s:主动技能生效中!」(新键 `msg.astral_dice.sign_active_in_effect`);锁定结束**必起冷却、无空档**。判定入口为 `BaseSignItem.isSignActiveLocked`(硬上界未到 **且** 本立牌门控效果实例仍在),结束迁移为 `endLockAndStartCooldown`。不施加带时长效果的主动与三类待命技能(占星师/秘密侦探/枪匠)行为与改动前逐字一致(仍为"触发/释放即起冷却")。
- **需上锁的 7 个立牌 / 不上锁的 9 个立牌**:**上锁 7 个** —— 经商 `parunan`、扫地机 `jasmine`、护法 `misaki`、大侦探 `fanny`(**仅实际施加带时长效果的分支**,只发物品的分支不起锁、直接进冷却)、吸血鬼 `papara`、骇客 `nancy_lu`、大当家 `fen`;这些立牌的主动会施加自身侧带时长效果(或写入自身侧到期刻),触发后进入锁定态。**不上锁 9 个**及原因:看板 `mimi` / 调查员 `rin` / 上班族 `padman` **纯发牌**(不产生任何计时器);史莱姆 `lulu` / 肉弹战车 `pandaman` **仅目标侧效果**(敌对目标身上的缓慢/嘲讽,不代表施加者身上的主动仍在生效中);占星师 `haiqing` / 秘密侦探 `bonnie` / 枪匠 `moses` **仅 30 秒待命窗口**——判定**不算**本技能的计时器(待命期是"等待选目标的窗口"而非技能效果时长,且超时未命中不消耗冷却的现行设计必须保持,故不进入锁定态);忍者 `komachi` **无任何计时器**,改由下一条专用规则接管。
- **锁定期间使用的减免改为累计入池(不再改当前冷却)**:锁定态的主动**不写** `sign_active_cooldown_end`,故「命运的指引」「加急加快」(扫地机被动)与史莱姆 −10 秒这三类按比例/绝对量减免在此期间无处可改。现改为:锁定期间使用这些减免时**累计入池**(附件 `sign_active_reduction_pool`),等锁定结束、**真正进入冷却时一次性抵扣** —— **实际冷却 = 起冷却时的实际基准 − 累计池**(`effective = max(0, 基准 − 池)`),抵扣后池归零并把 `sign_active_max_cooldown` 改写为 `effective`;基准仍在**锁定开始时**就写进 `sign_active_max_cooldown`,故各减免方读取的键不变、算式不变(最小 diff)。非锁定态的减免行为与改动前逐字一致(仍直接改冷却结束时刻)。
- **忍者立牌专用:锁定跟随出牌周期 + 1:00 宽限保险**:忍者主动「忍术连击」本身不施加任何计时器(只把当前出牌轮出牌数 +1),故触发后**不立即进入冷却**,而是让**锁定跟随效果牌周期** —— **冷却从"该轮出牌状态完全重置那一刻"开始**(`EffectCardPeriod.onRoundFullyReset` → `BaseSignItem.onEffectCardRoundReset`,重置点仅 `tick` 情形 1 与 `registerPlay` 的周期边界两处)。另设**宽限期 1:00**(自触发主动起算):期内**自始至终未出任何效果牌** ⇒ **强制重置出牌状态并让主动技能进入冷却**(`EffectCardPeriod.forceResetRound` + 起冷却);一旦出过效果牌 ⇒ 宽限保险失效、改为遵循出牌周期自然重置(出牌佐证写附件 `sign_active_lock_played`,在 `registerPlay` 置真且**跨周期边界保持**——不能读 `effect_card_play_count`/`effect_card_bonus_plays`,两者都会被周期边界归零)。
- **电流核心筹码:锁定态严格禁用**:主动技能处于锁定(生效中)时,电流核心的「耗充能立即完成冷却」**不可触发、不消耗充能**,并抛与三态化**同一条**提示「%s:主动技能生效中!」——按键在 `BaseSignItem.performSkill` 的锁定分支即被拦下(该分支判定在冷却分支之前),`CurrentCoreChipItem.tryFinishCooldown` 另加同判据作纵深防御;该筹码**仅在真实冷却态**可耗充能立即完成冷却,完成后仍需再次按键释放技能(既有行为不变)。

#### 物品、筹码与交易
- **安全气囊:保命范围重定为「无视无敌」的致死伤害(虚空伤害例外)**:`ChipDamageHandler` 的伤害阶段不再按 `DamageTypeTags.BYPASSES_INVULNERABILITY` 排除伤害源(原口径为「无视无敌的致死伤害不参与」),因此 `/kill`(generic_kill)与其它模组的真伤等**无视无敌的致死伤害同样会被安全气囊无效化**;**但虚空伤害(`DamageTypes.FELL_OUT_OF_WORLD`)例外** —— 虚空击杀优先级最高,气囊与磨刀石的不可击杀保护一律不阻止(刻意只按伤害类型排除 `out_of_world`:同一个 `bypasses_invulnerability` 标签还含 `generic_kill`,一律查标签会把 `/kill` 也变成不可救)。致命判定统一按**吸收(黄心)之后**:1.21.1 的 `LivingDamageEvent.Pre` 派发于吸收之前(反编译源码 `LivingEntity.java:1789` 早于 `:1790-1792`),故按 `damage - getAbsorptionAmount()`(下限 0)换算后与生命值比较;1.20.1 的 `LivingDamageEvent` 在吸收之后派发(`:1669-1670` 早于 `:1680`),天然达标、不做换算。保留**死亡事件兜底**(`EventPriority.HIGHEST`,早于末影骰子的死亡处理):若致死绕过了伤害管线(如外部直接把血量清零),气囊同样取消死亡并把血量抬到 1。其余口径不变 —— 仍按最终伤害判定、仍消耗 6 层充能并进入 1:00 冷却,充能不足或冷却中不生效;tooltip 与帕秋莉手册保持「无视无敌的致死伤害同样有效(如指令 /kill)」的通用写法(未逐字写明虚空例外,本批不改文案)。

#### 状态、存档与同步
- **配置项精简:5 项回归固定常量**(公共配置现只剩 7 项):删除 `max_starlight`、`max_marker`、`effect_card_cooldown_seconds`、`max_effect_stacks`、`hand_fan_big_range` 五项,全部改用 `GameplayConstants` 的 **`static final` 常量**(依次 32 / 32 / 30 秒 / 3 层 / 16 格);消费方(`StarLightManager`/`MarkManager`/`EffectCardPeriod`/`BerserkCardItem`/`EffectCardItem`/`UnwaveringCardItem`/`FanBigChipItem`/`ModTooltipHandler`)本就只读这些常量,故**数值与行为完全不变**。公共配置只剩 `config_version`、`give_guide_book_on_first_join`、`[event_system]` 三项队伍开关、`[actionbar]` 两项时长。已存在的配置文件里这 5 个旧键由加载器剔除(文件版本低于 `CONFIG_VERSION` 时启动会先备份为 `.bak`);**配置版本号按用户裁决不递增**——规则是「只有修改了配置项才 +1」,当前版本保持 2(双版本一致)。

#### 文案与手册
- **高级外设**:文案由「触发骰神赐福时:充能 -1」统一为「**消耗 1 层充能**」(tooltip 与帕秋莉手册同改)。实现本就经 `ChargeManager.consume` 扣层,佩戴「原初核心」时的赋能返还一直生效;本次消除"看起来不入赋能"的歧义,并把该依赖写入代码注释。
- **全量精简立牌与筹码的描述文本(用户裁决「全面清扫」)**:覆盖 16 个立牌与全部筹码的 tooltip、帕秋莉手册正文(222 个语言键)与 `AGENTS.md` 的「立牌技能一览」「筹码一览」(76 行);**只删解释性用语,一切数值、时长、条件、作用范围、效果名与配方材料原样保留**。删除典型——立牌侧「（含目标本身）」「（无视护甲值与盔甲韧性；单次效果；无友伤、不破坏方块）」「（永久，直到目标死亡/消失）」「（隐身 + 调查阶段效果）」「（含自己在内、）」「（Pandaman，稀有）」「（溅射已移至被动，见下条。）」;筹码/手册侧「（装备期间生效，卸下移除）」「，无条件触发」「，不再判定生命值」「（防止传送刷充能）」「（含垂直）」「（已达标不再增加）」「（达到阈值后不再发放）」「（不会被单次伤害击倒）」「（排除野生坐骑与他人宠物）」「（治愈点为玩家级资源）」「（不拆袋、不扣币、不加成）」「:截断后不足 1 枚时按 1 枚计」「,不清零」「,以保证"仅一次"严格成立」等(中英成对删除)。**保留**「（下限 5 点）」「（每周期一次）」「（如 /kill、虚空伤害）」「（需安装农夫乐事）」「（含护甲值；目标的骰点与防御牌加成仍然生效）」「（各自上限 %s 点）」等条件/参数/举例。另按现行实现校正**秘密侦探 / 占星师**手册正文与 tooltip 的触发口径,并修正英文 `tooltip.astral_dice.sign.jasmine_active` 的 `For(§92:00§7):` 括号未闭合笔误(双版本、中英一致)。另按用户 2026-09-15 裁定全文统一物品名「标记喷罐」:`AGENTS.md` 原「『标记喷灌』为正确写法」的注记作废并改写为「唯一正确写法」,三处代码注释(`SpellDamageRegistry`/`ModRecipeProvider`/`MarkerSprayerChipItem`)中的「喷灌」一并更正(zh 显示名与 lang 本就是「喷罐」,英文名 `Marker Sprayer` 不受影响)。

### 已修复BUG

#### 伤害与结算
- 修复**末影骰子「雨中/水下受伤 +40%」在骰战路径上被整段丢弃**:原实现直接在 `LivingDamageEvent.Pre`(1.21.1)/`LivingHurtEvent`(1.20.1) 里改数值,而骰战以 `setNewDamage`/`setAmount` **覆盖式**写入自算的最终伤害,于是被赐福玩家被近战命中时这 +40% 凭空消失。现改为 `DiceCombatModifiers` 的**受击侧伤害修饰器**注册表(实时谓词、不落地状态:脱下末影骰或离开雨/水立即失效),由 `EnderDiceHandler` 的 HIGH 监听器作为**唯一应用点**求值一次并登记本次伤害实例的倍率,骰战路径只**搬运**同一倍率、不二次消费 —— **一次伤害事件恰好应用一次 ×1.4**。两版本按各自减免阶段生效(1.21.1 护甲后、1.20.1 护甲前)这一**既有差异保持不变**。**已修掉 1.20.1 的重复消费(×1.96)**:该版七咒 ratio 的捕获点在 `LivingHurtEvent@LOWEST`,**晚于**受击侧修饰器的应用点(HIGH),捕获到的 ratio 已含本次 ×1.4 并经骰战内置因子再应用一次,若骰战路径再搬运一次倍率就是 ×1.96,故 `dice_curse_ratio > 1` 时不再搬运;1.21.1 的捕获点在 `LivingIncomingDamageEvent`(早于应用点),ratio 不含该倍率,无需该规则。
- 修复**电击手套 3 格 AOE 波及伤害的基准跨版本不一致(1.20.1 偏大)**:两侧都在 `SpellDamageRegistry` 的 `onHit` 里以「本次伤害事件的值」为 AOE 基准,但**事件时机不同** —— 1.21.1 的 `DamageEffectCardHandler` 挂 `LivingDamageEvent.Pre`(**护甲 + 附魔减免之后**),1.20.1 却挂 `LivingHurtEvent`(**护甲前**,`LivingEntity.java:1665`),于是 1.20.1 用**护甲前原始值**做范围波及,带甲目标周围被多打一截。现按 `AGENTS.md` 既定的「伤害事件映射」(`LivingDamageEvent.Pre` ↔ 1.20.1 `LivingDamageEvent`,即护甲之后)把 1.20.1 的法伤主链路改挂 `LivingDamageEvent`,`combat/SpellDamageContext.event` 的类型同步(读取处 `ctx.event.getAmount()` 语义随之变为护甲后值,与 1.21.1 的 `getNewDamage()` 对齐);`AGENTS.md` 同步写明**禁止**再把该链路挂回 `LivingHurtEvent`。残余(平台固有、已记入 `AGENTS.md`):目标带**吸收(黄心)**时两侧基准仍有差(1.20.1 在吸收之后派发、1.21.1 在吸收之前),普通目标无吸收故实际影响可忽略。
- 修复**1.20.1 的伤害数字几乎看不见(存活时长只有 1.21.1 的三分之一)**:伤害数字的存活 tick 由客户端**每 tick 推进一次**,而 1.20.1 侧同一个客户端 tick 内被推进了**三次** —— `client/ClientTickHandler` 未判相位(Forge 的 `TickEvent.ClientTickEvent` 每 tick 派发 START + END 两次)各推进一次,`client/KeyBindingSetup` 的 END 回调又推进一次;同一个 `DURATION = 40` 因此只存活约 **13 tick(0.67 秒)**,且透明度在同一窗口内线性衰减到 0,玩家侧表现为存活窗口只有约 0.67 秒(这是一处**独立**缺陷:即便绘制正常也会明显偏短;1.20.1「完全看不到跳字」的**直接原因**是下一条的投影缺陷)。1.21.1 的对应入口是 `ClientTickEvent.Post`(每 tick 恰好一次 ⇒ 2 秒),**故只有 1.20.1 有此问题**。现把推进收敛为**唯一调用点**(`ClientTickHandler`,只认 `TickEvent.Phase.END`)并删除 `KeyBindingSetup` 里的重复调用。**实机取证(1.20.1,玩家持剑 + 佩戴骰子近战攻击存活僵尸)**:服务端 `send id=… type=minecraft:zombie` → 客户端 `add … hasEntity=true` → 覆盖层 `draw … x=432 y=169 alpha=242`(绘制路径确实执行,几何剔除 `reason=behind_camera` 亦按预期工作)→ 条目存活 **1963~1970 ms / 40 次 tick 调用**(= 每客户端 tick 恰好一次),与 1.21.1 的 40 tick(2 秒)一致。
- 修复**1.20.1 的伤害数字完全不显示(正前方目标被当成「在相机背后」整段丢弃)**:跳字的屏幕位置由客户端**手算世界→屏幕投影**,而 1.20.1 侧**照搬了 1.21.1 的视矩阵公式** `new Matrix4f().rotation(camera.rotation().conjugate())` —— 两版本原版的**视图旋转并不等价**:1.21.1 的 `GameRenderer#renderLevel` 用的正是该式(`neoforge` 源 1272–1273 行),而 1.20.1 用的是 `mulPose(Axis.XP.rotationDegrees(camera.getXRot()))` + `mulPose(Axis.YP.rotationDegrees(camera.getYRot() + 180F))`(`forge` 源 1127–1128 行),与前者相差**绕 Y 的 180°**与**pitch 符号**(1.20.1 的 `camera.rotation()` = `rotationYXZ(-yRot, xRot, 0)`,其逆不等于该式)。照搬的后果:正前方目标算出的 `w` **为负**,被 `w <= 0` 的「相机背后」分支整段剔除 ⇒ 跳字**永远**不绘制(1.21.1 因公式与自身原版一致,不受影响)。现按 1.20.1 原版同构构造视矩阵;1.21.1 侧写法**保持不变**并加注释,防止后人「同步」改错。**生产环境实机取证(用户整合包:自动在正前方 3 格生成僵尸靶 + 主手钻石剑真实近战,共 5 轮)**:服务端 `send` 5 → 客户端 `recv` 5 → `add` 5 → 存活 **40 tick(2 秒,与 1.21.1 一致)** → 覆层 `skip reason=behind_camera w=-3.0` **1064 次 / `draw` 0 次**(正前方 3 格的目标恒为 `w=-3.0`),与上述推导逐字吻合。**修复后实机复验(dev 1.20.1,同一套自动触发器:正前方 3 格生成僵尸靶 + 主手钻石剑真实近战 ×5 轮)**:`send` 5 / `recv` 5 / `add` 5,覆层 **`draw` 1042 次、`behind_camera` 0 次**(修复前为 `draw` 0 次 / `behind_camera` 1064 次),绘制坐标 `x=240`(正好 `guiW/2`,即目标位于正前方)、`y` 由 159 上浮至 144、透明度 248→121、存活 **40 tick(2 秒)**,与 1.21.1 完全一致。残余(平台固有):视矩阵不含 `ComputeCameraAngles` 的 roll(该值只存在于事件对象里、相机不保存,正常为 0),FOV 取 `options.fov()` 原值而非原版 `getFov(…, true)` 计算出的有效值(冲刺激活时略有偏差,量级很小)。
- 修复**骰神赐福的 HUD 图标缺失(只能在物品栏看到)**:赐福此前用 `MobEffectInstance` 的**五参构造** `(效果, 时长, 等级, ambient, visible)` 施加,而该构造在字节码层面等价于 `showIcon = visible`(两版本合并 jar 的 `javap -c` 均为 `iload 5; iload 5` → 六参 `(…ZZZ)V` 构造)——传 `visible=false`(本意只是关掉药水粒子)会把 **HUD 图标一并隐藏**;而物品栏的效果面板**不读 `showIcon`**,于是赐福只在物品栏可见,玩家在 HUD 上得不到「赐福还剩多久」的任何提示。现改用**六参构造** `(…, false, false, true)`,与本模组其它状态效果(充能/赋能/弱点识破/治愈/调查阶段,均为「关粒子、留图标」)口径一致;赐福图标连同剩余时间在 HUD 效果栏正常显示。两个施加点(攻击者自身、以及被攻击方也佩戴骰子时给对方施加的那次)同步修复,两版本一致。**实机确认**:1.20.1 dev 客户端触发赐福后,HUD 右上角效果栏出现骰神赐福图标(白底红点骰子,与 `textures/mob_effect/dice_blessing.png` 一致);两版本发货 jar 的该调用前均为 `iconst_0, iconst_0, iconst_0, iconst_1` ⇒ `showIcon=true`。

#### 立牌与技能
- 修复 **效果牌出牌状态机永久锁死（外部汇报的严重 BUG）**:出牌数达到当轮上限后,若**上限在周期中途下降**——卸下大背包/忍术飞镖(固定 +1)、卸下可口糖果/探天卫星筹码、命运的指引效果到期等都会让上限**实时变小**——`EffectCardPeriod` 的"已打满"判定(`isBurstFull`)就会永久成立,而 `tick` 因"没有冷却在跑"直接 `return`、永不清理出牌数,于是**效果牌永久不可用**,界面停在「本轮出牌数已用完!剩余冷却 0 秒」,且摘掉任何筹码/立牌都无法恢复(出牌数是玩家附件,与物品无关;外部汇报的"无法清除"正是这一条)。修复补齐了状态机不变量:① `tick` 发现"计数已达上限却无冷却"时,按既定口径「打满上限即进入冷却」**补上这一轮冷却**,使其在一轮冷却后正常清零;② `registerPlay` 的周期边界同样识别该状态(无论调用方如何都不会留下死状态);③ `getMaxAllowed` 增加防御性下界(附件异常为负时不得让上限退化为 0/负数,否则 `count >= max` 恒成立)。同时 **长按右键不再连续出牌**:客户端 `MultiPlayerGameMode#useItem` 在 `startPrediction` 里**无论** `Item#use` 返回什么都会把 `ServerboundUseItemPacket` 发出去(连物品冷却命中的分支也照样发包),所以在 `Item#use` 里返回 fail 拦不住服务端;改为在 `Minecraft#startUseItem` 的 HEAD 取消(`client/EffectCardUseGuard` + `mixin/client/AstralUseItemGuardMixin`)——同一次按住只出第一张,**必须松开再按**才算新的出牌意图,且只对手持效果牌时生效,不影响放置方块/进食/弓箭等其它右键行为。另:活体书页的"本周期出牌数累计 +1"补上封顶(只推到封顶 9 即可),避免无界累加。
- 修复 **忍者立牌主动「忍术连击」残留旧出牌银行与主动来源**:完全重写为**一次性**效果——只调用 `EffectCardPeriod.grantBonusPlay(player)` 把**当前出牌轮**的可出牌数 +1(附件 `effect_card_bonus_plays`,0/1,随出牌轮归零清除),不累积、不跨轮、不产生常驻状态;旧附件 `komachi_extra_plays`、旧常量 `GameplayConstants.KOMACHI_EXTRA_PLAYS_CAP`、以及 `EffectCardPeriod` 里为主动注册的 `ExtraPlaySource` **全部删除**(出牌轮清理收敛为唯一入口 `EffectCardPeriod.clearRoundBonuses`,禁止各处各列一遍)。释放前置改为三条:① **效果牌冷却进行中**不释放(新规则);② 出牌上限已达封顶 9 张不释放;③ 本轮已授予过 +1 不释放——三者均**不消耗**主动技能冷却,并各自给出 ActionBar 提示;立牌装卸**不再回收**已授予的 +1(避免「上限在周期中途下降」的不变量违例)。**本批补充三态化口径(见「内容与平衡性调整」第 4 条)**:忍者触发后**不立即进入冷却**,锁定**跟随出牌周期**(冷却从"该轮出牌状态完全重置那一刻"开始)、并有 **1:00 宽限**保险(期内自始至终未出任何效果牌 ⇒ 强制重置出牌状态并起冷却;一旦出过牌 ⇒ 保险失效),故本条的"释放成功"不再等于"立即起冷却"。探针新增 `komachicooldown` 用例覆盖①(双版本)。同时**清除忍者残留的计数效果器** `komachi_count`(效果注册、`textures/mob_effect/komachi_count.png`、中英语言键、以及死亡与卸下立牌处的移除调用一并删除):被动计数只保存在附件 `komachi_use_count`,不再用任何效果承载或显示 —— HUD 不会再出现「忍者立牌出牌」效果图标(效果总数 34 → 33);魔法秘典的 `magic_tome_count` 不受影响。两处被动计数改为在 tooltip 中显示:忍者立牌 tooltip 新增「已出效果牌:N/3」计数器(`tooltip.astral_dice.sign.komachi_effect_count`,读附件 `komachi_use_count`),魔法秘典筹码 tooltip 新增**同文案**计数器(`tooltip.astral_dice.chip.magic_tome_count`,读附件 `magic_tome_use_count`)——两者是**两套代码、各读自己的附件**,数据互不影响(中英 × 双版本)。tooltip 由**客户端**渲染,故这两个附件同时补上同步(1.21.1 走 `.sync(ByteBufCodecs.INT)`;1.20.1 走 `.sync()` 并登记进 `SYNCED_KEYS`,23 → 25 键)——此前二者均未同步,客户端读到的永远是默认值 `0`,tooltip 会**恒显示 0/3**(本轮独立验证发现并修复)。
- 修复**立牌主动技能冷却的减免基准不统一(枪匠被过度减免、加急加快会"免费立即完成")**:新增玩家级记录 `sign_active_max_cooldown`,在**4 个起冷却点**(`BaseSignItem` 与 `DiceCombatEvents` 的占星师/秘密侦探/枪匠释放路径)写入本次实际使用的最大冷却 tick(与 `sign_active_cooldown_end` **同步写入**;三态化后**锁定开始时先写基准**、真正进入冷却时再按 `max(0, 基准 − 减免池)` 抵扣改写,见「内容与平衡性调整」第 3 条),减免方一律读它 —— 「命运的指引」与扫地机被动「加急加快」不再按 180 秒基准减免,电流核心「立即完成冷却」的充能定价分母也改读实际基准(记录缺失时回退旧行为)。**数值对照(枪匠 `ACTIVE_COOLDOWN_SECONDS = 120`;诡异骰子减半;任意充能 −20%)** —— ① 枪匠单独(实际最大 120 秒):加急加快后剩余 **30 秒 → 60 秒**,命运指引后 **30 秒 → 60 秒**;② 枪匠 + 诡异骰子(实际最大 60 秒):加急加快 **0 秒(免费立即完成)→ 30 秒**,命运指引 **15 秒 → 30 秒**;③ 枪匠 + 诡异 + 充能(实际最大 48 秒):加急加快 **0 秒(免费立即完成)→ 24 秒**,命运指引 **12 秒 → 24 秒**。另修两处哨兵值缺陷:史莱姆「细胞分裂」的主动冷却 −10 秒不再把结束时刻写成「无冷却」哨兵值 `0`(改为夹底到当前时刻);命运指引与加急加快在冷却**已过期**时不再视为"冷却中"而写入新值(判据由 `cdEnd > 0` 改为 `cdEnd > now`)。**本批叠加三态化**:这三类减免在**锁定(生效中)**期间一律改为累计入 `sign_active_reduction_pool`、不改当前冷却(见「内容与平衡性调整」第 3 条),非锁定态的算式与判据逐字不变。
- 修复**立牌"待命"残留计时器导致主动技能永不冷却(可无限连按)**:冷却门槛此前只看原始计时器数值(`sign_ready_expire <= 0`),而"超时清除"写在各立牌自己的 `onCurioTick` 里 —— 立牌离身后(死亡掉落走 Curios `handleDrops`、不回调 `onUnequip`)该 tick 不再运行,残留的正计时器让门槛**永远成立**,于是该玩家**任何立牌**的主动技能都不再进入冷却。现改为**状态与计时器分离**:冷却门槛只看状态(`sign_ready_type <= 0`),待命超时由新增的 `BaseSignItem.tickSignReadyTimeout(player)` 在**玩家级 tick**(`event/PlayerTickEvents`,与立牌是否还在饰品槽无关)里把状态与计时器归零、并移除对应的"待命"提示效果;占星师/秘密侦探/枪匠三处 `onCurioTick` 里的重复超时清除随之删除(`isSkillWaiting` 的语义不变,仍要求"待命且未过期")。

#### 物品、筹码与交易
- **电磁炮在无可命中目标时白扣充能**:旧实现"攻击立即扣 6 层充能并进入 1:00 冷却,1 秒后才判断目标",被攻击目标在这 1 秒内死亡且周围 3 格无其它敌对目标时,充能与冷却被白白消耗;现改为**充能与冷却都推迟到雷击真正落下的那一刻结算**,取不到任何可命中的敌对目标(或充能已被其它筹码花掉)时**整次触发作废**——不消耗充能、不进入冷却、不生成雷击。同时加固雷击调度器:到期条目先整体摘出队列再逐条处理(避免处理期间新增条目引发的 `ConcurrentModificationException`),单条雷击失败只记 WARN 并跳过,不再中断服务端 tick 循环。
- 修复 **1.20.1 的星盘战利品修饰符全部失效**(宝箱与生物掉落里的星盘注入形同不存在):Forge 1.20.1-47.4.10 的 `net.minecraftforge.common.loot` **没有**内置 `add_table`(全 jar 不含该注册名,也没有 `GlobalLootModifierSerializers`/`AddTableLootModifier` 类),而 13 个 `data/astral_dice/loot_modifiers/*.json` 全部沿用了 1.21.1 的 `"type": "forge:add_table"`,于是被 `LootModifierManager` 逐条判为解码失败(日志 `Could not decode GlobalLootModifier ... Unknown registry key ... forge:add_table`),`getAllLootMods()` 为空。现按 Forge 的 `LootModifier` 基类补一个等价实现并注册为 `astral_dice:add_table`(自带命名空间,不与其它模组冲突),13 个 json 的 `type` 同步改写;子表**刻意用 `getRandomItemsRaw`** 生成(附加表自身不再跑一遍全局修饰符,避免被下游修饰符改两次,与 NeoForge 内置实现的取舍一致)。校验:实机 `getAllLootMods().size() = 13`,且 `minecraft:chests/simple_dungeon` 连滚 400 次产出星盘约 20 枚(单次 5%;修复前为 0),日志不再出现解码失败(1.21.1 侧未改动)。
- 修复**星光兑换可以白嫖**:`ResourceConversion.starlightToStarCoins` 现在只允许兑换**超过基础值**的部分(银行卡等提供的下限不可兑换出去),并按**实际扣除量**发币(取扣除前后的余额差值)—— 此前 `spend` 的扣除会被 `set()` 的下限抬回,出现"净扣 0 仍按请求量发币",佩银行卡时经商「套现」每 3 分钟白拿星币的路径由此关闭。无实际扣除时返回 0,经商主动随之**整个作废**(返回 fail:不进入主动技能冷却、不发随机增益、也不触发技能响应事件)并给出 ActionBar 提示。

#### 状态、存档与同步
- 修复 **1.20.1 缺少 Forge 版本门槛**(低于 Forge 47.4.10 的环境也能加载本模组,随后抛 mixin 错误):`mods.toml` 的加载器门槛此前写作 `loader_version_range=[47,)`,只卡到 **47.0.0**;现改为**由 `gradle.properties` 的 `forge_version` 自动派生两个区间**——`loaderVersion` 用 **javafml 主系列区间** `[<major>,<major+1>)`(当前 `[47,48)`),`modId="forge"` 强制依赖用**精确区间** `[<forge_version>,<major+1>)`(当前 `[47.4.10,48)`)。**为什么精确区间不能写进 `loaderVersion`(2026-09-14 实机验证)**:javafml 语言提供者的版本号就是 Forge 主系列号(47),与完整版本号不同构;把 `[47.4.10,48)` 写进 `loaderVersion` 会被 FML 判为 `Missing language javafml version [47.4.10,48) wanted by astral_dice-1.2.1+forge_1.20.1.jar, found 47` 并**直接拒绝加载本模组**(Forge 自身的 `mods.toml` 也只写 `loaderVersion="[24,]"`)。精确下限改放依赖后:低于 47.4.10 的环境仍在 FML 依赖排序阶段被拒(`Missing or unsupported mandatory dependencies: forge`),合规环境正常加载。校验:构建产物 `META-INF/mods.toml` 两处分别为 `loaderVersion="[47,48)"` 与 forge 依赖 `versionRange="[47.4.10,48)"`;离线侧用 FML 依赖排序所用的同一实现 `org.apache.maven.artifact.versioning.VersionRange` 实测——旧区间 `[47,)` 接受 47.0.0/47.3.0/47.4.9(BUG 复现),新区间三者全部拒绝,47.4.10/47.4.23/47.5.0/47.9.9 通过、48.0.0 拒绝;**并实机启动 1.20.1 客户端确认模组正常加载**(上一版写法实机直接加载失败,仅靠离线单测无法发现)。forge 子项目不再保留可与之冲突的 `loader_version_range` 属性。
- 修复 **1.20.1 的 reobf 生产包启动即 FATAL(Mixin 注解选择器映射缺失),并把 Mixin Booster 明确为硬前置**:1.20.1 生产运行的是 **reobf(SRG 名)jar**,而 mixin 的 `@Inject(method = "…")` / `@Shadow` 是**注解里的字符串选择器**(Mojmap 名),reobf **改不动注解字符串** ⇒ 必须由 **refmap** 在运行时翻译,三件套缺一不可:① 注解处理器(`annotationProcessor` org.spongepowered:mixin 0.8.5 + gson/guava/asm);② `mixin { add sourceSets.main, 'astral_dice.refmap.json' }`;③ `astral_dice.mixins.json` 里的 `"refmap": "astral_dice.refmap.json"`(**缺该字段 Mixin 根本不加载 refmap**)。1.2.0 曾以「Mixin Booster 会自动处理 Mojmap→SRG 重映射」为前提移除了 refmap 与注解处理器,但 Booster 只提供 `MixinModlauncherRemapper` 重映射**字节码引用**、**不翻译注解选择器**,于是生产客户端启动即 `InvalidInjectionException … could not find any targets matching 'startUseItem()V' … No refMap loaded` **FATAL**(dev 永远看不出:dev 类是 Mojmap 名,选择器直接命中、refmap 不参与)⇒ 生产自此必崩。现已恢复三件套;同时把 **Mixin Booster 从「可选依赖」改为硬前置**(`mods.toml` 的 `modId="mixinbooster"` + `mandatory=true` + `versionRange="[0.1.3,)"` + `ordering="AFTER"` + `side="BOTH"`):Forge 1.20.1 的 FML **没有 Mixin 集成**,缺 Booster 时本模组**不报任何错、全部 Mixin 静默失效**,故必须在 FML **依赖排序阶段**拒绝启动,拒绝文案为 FML 原生的 `Missing or unsupported mandatory dependencies:`(Mod ID / Requested by / Expected range / Actual version)。**已排除加载顺序**:ModLauncher 先加载 booster、Mixin 子系统以 booster 为 Source,本模组的配置随后才注册;22 条 mixin 错误全部属于本模组,其它带 refmap 的模组无一报错。**构建后回归判据**:jar 内存在 `astral_dice.refmap.json`、`mixins.json` 声明了它、且配置里每个 mixin 类在 refmap 中都有条目(1.20.1 现 11/11);防回归用例 `scripts/test/mt_loadergate（旧脚本名）(读数 `AP_LG_MB`/`AP_LG_MB_RANGE`)。
- 修复 **tooltip 数值恒为客户端默认值 0 的三处附件同步缺陷**(与上一条同源,由独立验证逐条比对 `ModTooltipHandler` 取值点及其读取链发现):① `rin_pages`(调查员立牌「活体书页伤害增加：+N」);② `pandaman_max_health_bonus`(肉弹战车立牌「获得生命值: +N」);③ `nancy_lu_passive_type`(骇客立牌 tooltip 最下方「攻击力/防御力加成」行——它经 `NancyLuSignItem.getAttackBonus/getDefenseBonus` **间接**读取,不是 `ModTooltipHandler` 里的直接调用,故极易漏检)。三者此前均**未同步**,而这些数值全部由客户端渲染 → 恒显示 `0`(骇客被动 +3 同样恒为 0)。现按同一口径补齐:1.21.1 各加 `.sync(ByteBufCodecs.INT)`;1.20.1 各加 `.sync()` 并登记 `SYNCED_KEYS`(25 → 28)。修正后双版本 tooltip 涉及的全部附件(含间接读取链)均为已同步键,无遗漏。
- 修复**调查员/忍者立牌「效果牌伤害加成」的「死亡保留」从未真正生效**:1.2.0 起更新日志与两版本代码注释均称 `rin_pages`/`komachi_damage_bonus` 死亡保留,但全仓库没有任何附件标记「随死亡复制」(`copyOnDeath`)——NeoForge 附件的默认语义是**死亡不复制**(仅在维度切换与从末地返回时复制),1.20.1 的 `AstralData.onPlayerClone` 也在死亡分支直接 `return`,于是玩家一死,已累计的活体书页数与忍者伤害增益即归零(表现为 live 数值与法伤加成凭空掉回初始值,与文档及玩家可见更新日志不符)。现按记录的本意补齐:1.21.1 给 `rin_pages`/`komachi_damage_bonus` 加 `.copyOnDeath()`;1.20.1 在 `AstralData.onPlayerClone` 的死亡分支**只复制这两个键**,其余键维持「死亡不复制」(两侧保留集合必须一致)。注意死亡清理(`LivingDeathEvent`,在**旧实体**上执行)刻意不清除这两个键——保留逻辑正是从旧数据中取值,改动该清理时必须保留这一约定(双版本一致)。**但仅靠克隆复制不够(独立验证发现的 high 缺陷)**:默认 gamerule(`keepInventory=false`)下死亡会把立牌从饰品槽丢出,Curios 的 tick 轮询随即回调 `onUnequip` → 立牌 `clearSignData` 把这两个键清零,且**早于**克隆复制——于是「死亡保留」只在 `keepInventory=true`(测试世界)或死亡时未佩戴立牌时才成立,真实生存世界仍会归零。现补第二层机制:新增 `component/DeathPreservedBonuses`,在死亡清理时暂存、克隆(`priority=LOWEST`,必须在复制之后)与重生时回写(与 `ChargeManager` 充能死亡保留同一模式),双版本同步。同时明确一条口径(2026-09-15 裁决):**这两项加成只在佩戴对应立牌时生效**——判定入口统一为 `SpellDamageRegistry#effectCardDamageBonus`(忍者)与 `#livingPageBonusPages`(调查员),伤害结算与 tooltip 显示一律走它们,死亡掉落立牌后累计值虽保留但不再加成,直至重新装备。
- 修复 **1.20.1 客户端附件缓存跨会话残留、tooltip 显示上一局的旧值**:客户端缓存 `ClientAstralData` 是**静态字段**(不随客户端玩家实体重建),而全量同步快照只下发「服务端存在原值」的键——上一世界/上一会话的残留值会一直生效到该键被再次写入。实测路径:世界 A 用过 5 张活体书页 → 换到新世界(服务端 `rin_pages` 已是 0)时客户端 tooltip 仍显示 +5(与上一条「未同步恒为 0」是两类不同的错误:值本身是对的,但显示的是旧世界的值)。现双管齐下:① `ModNetwork.syncSnapshot` 改为对**全部 28 个 synced 键**下发,服务端缺失的键下发**显式默认值**(新增 `AttachedDataKey#defaultRawTag()`),覆盖登录/重生/切维度三种入口(重生时新玩家数据为空,正是此前漏发的情形);② 新增客户端会话清理 `client/ClientSessionEvents`,断线(`ClientPlayerNetworkEvent.LoggingOut`)时清空缓存,兜住「此后不再写该键」的离线残留。仅 1.20.1 需要(1.21.1 用原生附件、客户端数据随加入世界重建)。
- 修复**末影骰子保命时把不该清的效果也清掉了(两版本统一为只清有害效果)**:1.21.1 此前调 `removeEffectsCuredBy(EffectCures.PROTECTED_BY_TOTEM)`,而 `EffectCures.DEFAULT_CURES` 默认为**全部效果** —— 实际会把增益一并清掉;1.20.1 的 `removeAllEffects()` 同理。现改为遍历当前效果、只移除类别为 `MobEffectCategory.HARMFUL` 的那部分(两版本同步),`setHealth(1.0F)` 在前、清效果在后的既有顺序保持不变。移除统一经 `ModEffectRemoval` 的内部通道,故 `astral_dice:` 命名空间的效果同样会被清除;而**本模组自身效果仍由 `MobEffectEvent.Remove` 守卫保留** —— 该守卫(HIGH)会拦下一切非内部、非强制、非死亡态的外部清除(牛奶/蜂蜜/`/effect clear` 等)。**2026-09-15 补充:移除白名单在 HARMFUL 之外额外显式追加 `GLOWING`**(保持"只清 HARMFUL + 额外的 GLOWING"这一显式白名单,绝不退化为 `removeAllEffects()`) —— 标记 `marked` 由 `MarkManager.apply` 与 `GLOWING` **一同施加、同一寿命**,而 `GLOWING` 属 NEUTRAL、不在 HARMFUL 之列,只清 HARMFUL 会残留发光轮廓,与守卫处「标记仍存在时发光不得被单独清除」的同寿命口径不一致。为免误伤本模组之外的来源(原版光灵箭 `spectral_arrow`、`/effect`、其它模组),该追加**只在玩家确实带着本模组标记时生效**(收集阶段先于任何移除,故标记未清时判定成立):有标记时该效果实例即"标记随身的那份",随标记一同消失。
- 修复**死亡清理的优先级与清单**:`PlayerLifecycleHandler` 的死亡清理由默认优先级降为 `@SubscribeEvent(priority = EventPriority.LOWEST)` —— 保命方(末影骰子、安全气囊)在 NORMAL/HIGHEST 取消死亡后,不再被按死亡清理(此前同优先级顺序反转时,被救回的玩家仍会走玻璃骰子销毁与计数清空)。同时删除清单里 **23 项"把本来就回默认的附件写 0/false/空串"的无效项**(逐项列表见 `docs/scan2/P4-state-machines-pools.md（已删除 2026-11-05）`;外加 `EffectCardPeriod.clearRoundBonuses` —— 它同样只是写 4 个附件默认值),只保留带附件之外真实副作用的调用(静态暂存表、物品数据组件、移除 MobEffect、阻止效果被重新施加)。并**补齐**写在立牌物品组件上的累计值在死亡时的归零:与护法剑气同款,新增扫地机(`jasmine_atk_bonus`/`jasmine_def_bonus`)与上班族(`padman_atk_bonus`/`padman_def_bonus`/`padman_last_refresh`)的清除 —— 死亡掉落走 Curios `handleDrops`、不回调 `onUnequip`,此前没有任何路径会归零它们。
- 修复**饰品装卸清理的 Curios 参数绑定错误**:`ICurioItem.onUnequip` 的官方签名是 `onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack)` —— 第 2 参 `newStack` 是**将要占用槽位的栈**(玩家真正卸下时为 `EMPTY`),第 3 参 `stack` 才是**被卸下的那件饰品**(已用 `javap` 从两加载器缓存 jar 逐条核对:`ICurioItem.onUnequip` 的三参桥接把 `aload_3` 交给 `ICurio.onUnequip`,`ItemizedCurioCapability.onUnequip(ctx, X)` 转调 `ICurioItem.onUnequip(ctx, X, getStack())`,`CurioStacksHandler.loseStacks` 传 `ItemStack.EMPTY`)。旧实现把第 2 参当成被卸下的物品,后果是①**换装(A→B)时被误判为"仍在槽位"而整段跳过清理**;②真正卸下时 `clearSignData` 的组件归零写到了错误的栈上(部分路径下即 `ItemStack.EMPTY` 这个全局单例)。现改为只按 Curios 传入的两个参数判定(`CurioSlotUtil.isIntentionalUnequip`:第 3 参为空 ⇒ 无可清理对象;第 2 参为空、或与被卸下者不是同一物品 ⇒ 真实移除 ⇒ 清理;同一物品 ⇒ 槽位内组件变更引起的回调 ⇒ 不清理),并把清理对象固定为**被卸下的那个栈**(第 3 参),立牌 `clearSignData`、筹码 `onChipUnequip`、骰子 `tryRemoveChipBonus` 三处同步。已知残留缺口(与改动前一致):玩家主动销毁饰品的路径(`CPacketDestroy`)第 2/3 参为同一栈,按"不清理"处理。
- 修复**《恋的规则书》在玩家死亡后重登会再发一本**:发放守卫是附件 `guide_book_given`,而它**不在「随死亡复制」集合内**(1.21.1 未标 `.copyOnDeath()`;1.20.1 的 `AstralData#onPlayerClone` 死亡分支只复制 `rin_pages`/`komachi_damage_bonus`),于是玩家死亡后新实体上该键回默认 `false`,而发放挂在 `PlayerLoggedInEvent` ⇒ **再次登录必再发一本**(测试世界 `keepInventory=true` 时书仍在背包,重复尤为明显),与「仅在玩家第一次进入世界发放一次、此后任何情况下都不再自动发放」的口径不符。现按用户裁决把该键纳入死亡保留:1.21.1 给 `GUIDE_BOOK_GIVEN` 加 `.copyOnDeath()`;1.20.1 把 `ModAttachments.GUIDE_BOOK_GIVEN` 加入 `AstralData#onPlayerClone` 的死亡白名单(两侧保留集合仍严格一一对应,现为 `rin_pages`/`komachi_damage_bonus`/`guide_book_given` **三个**)。发放时机(`PlayerLoggedInEvent`)、配置开关(`give_guide_book_on_first_join`,类初始化读一次、改配置须重启生效)与「发放前只查守卫、**不查背包**」的语义均未改动。新增双版本回归用例 `GUIDE-BOOK-FIRST-JOIN-ONLY`(探针命令 `/astralprobe guidebook <tag>` 读 `given`/`count`;该用例需**跑两次**——全流程 = 首次进入世界,单独 `--phase launch` = 死亡后再次登录——两次都必须 `given=1:count=1`,修补前第二次会读到 `given=0` 随后补发第二本)。注意手册物品本身是 `patchouli:guide_book`,`astral_dice:astral_guide` 只是写在数据组件里的书籍 id。

#### 文案与手册
- 修复**英文描述两处缺失信息(与中文、实机不一致)**:① `tooltip.astral_dice.sign.haiqing_active` 英文写作 "the first target you hit",漏掉中文与实现都具备的「符合骰神赐福触发条件」——`DiceCombatEvents` 的 `isBlessingTarget` 外层判定要求命中目标满足该条件;② 手册 `astral_dice.guide.entry.fanny_sign.1` 中文列有「获得滋养 (2:00)（需安装农夫乐事）」,英文只写 "gain Nourishment (2:00)",漏掉安装前提(同条 tooltip 英文早已写 "(Farmer's Delight only)";手册补齐后与 tooltip 口径一致)。

## 1.2.0

### 新内容

- 新增充能流派基础设施:图标取自 `images/充能.png`(效果纹理 `mob_effect/charge.png`);最大层数写入 `GameplayConstants.CHARGE_MAX_STACKS = 20`;拥有至少 1 层充能时使立牌主动/效果牌冷却时间 -20%(经 `ChargeManager`,接入立牌冷却入口与效果牌冷却;**不提供任何防御力/护甲加成**);充能层数死亡不丢失(死亡前 `ChargeManager.preserveOnDeath`、重生恢复);获得/消耗来源统一调用 `ChargeManager.addStacks/consumeOne/removeAll`(双版本一致)。5 个充能筹码(跃迁引擎/能量回收器/电流剑/高级外设/永动机)的 tooltip 统一追加「当前充能」计数器(显示 `当前层数 / CHARGE_MAX_STACKS`,经 `ModTooltipHandler.addChargeCounter` → lang `tooltip.astral_dice.chip.charge`)(双版本一致)。
- 立牌主动技能 ActionBar 提示重构:新建独立响应事件 `SignActiveTriggeredEvent`,各立牌在立牌类中注册自身提示——忍者(出牌数+1 及剩余出牌数)、看板(新卡牌数与星币数)、骇客(完全隐身时长)已注册专属提示;占星师/秘密侦探提示文本更新为「主动技能已激活，请选择敌对目标向其施加…」;未注册的立牌(大当家/扫地机/史莱姆/护法/上班族/吸血鬼/经商/调查员)显示默认提示「<立牌名>：主动技能已启动！」。
- 新增目标选择器(Target Selection)框架并完成立牌主动技能迁移:新增通用目标选择框架(服务端权威的 `TargetSelectionManager`,配套 `TargetSelectionAction` / `TargetSelectionRegistry` / `TargetType`),需要指定目标的立牌主动技能不再通过「攻击动作」指定目标——激活后进入目标选择模式,准星对准 **16 格**内的合法目标并确认后生效;取消、或 **30 秒**内未确认,均视为未命中,不消耗主动冷却、也不计入「电流核心」充能。三个立牌全部迁移至该路径:占星师(虚弱印记)、秘密侦探(隐匿调查)、枪匠(破绽)。半径与等待期固定为常量(`GameplayConstants.TARGET_SELECT_RADIUS = 16`、`GameplayConstants.SKILL_WAIT_SECONDS = 30`);确认生效后统一经 `WeirdDiceHandler.signCooldownTicks` 开始玩家级冷却(含诡异骰子 -50%% 与充能递减),并经 `CurrentCoreChipItem.onActiveSkillUsed` 计入电流核心充能(双版本一致)。
- 卡牌界面:骰神赐福期间的锁定红色提醒由界面顶部移至界面下方(选择区域以外)。
- 卡牌选择界面:卡牌背包背景贴图按骰子星级(0-3)自动切换(`card_inventory_0~3.png`),`CardInventoryMenu` 暴露 `getStarLevel()`(1.20.1 同步,双版本一致)。
- 新增骰子「下界之星骰子」:全新 T4 奇异品阶(`astral_dice:dice_t4`),可由任意 T3 骰子(下界合金/绯红/末影,经 `dice_t3` 标签)升级——配方为外圈 4 颗下界之星十字环绕(`" N " / "NDN" / " N "`,N=下界之星,D=T3 骰子);筹码栏 = 4+s(0★4/1★5/2★6/3★7,比 T3 多 1 格);卡牌槽与费用点数始终按最高档 3★ 配置(卡牌栏 12 格/攻防费用上限各 6,经 `DiceCurioItem.configStarLevel`,菜单持久化时保留实际星级);骰子每提升 1 星级攻击力 +2、防御力 +2(折算护甲 +4,经 `NetherStarDiceItem` 瞬态属性修饰器实时刷新);物品自带附魔光效(`isFoil` 恒真)(1.20.1 已同步,双版本一致)。
- 新增骰子「末影骰子」:与下界合金骰子同阶(`astral_dice:dice_t3`),可由下界合金骰子升级(ZYZ/YDY/ZYZ,Z=末影珍珠,Y=末影之眼,D=下界合金骰子);受到致命伤害时触发一次不死图腾效果(复活至 1 生命、清除全部效果、生命恢复 II 0:45、伤害吸收 II 0:05、火焰抗性 0:40,与原版图腾一致;图腾粒子/音效/手持高亮动画使用末影骰子图标),随后进入 5:00 冷却(经 `EnderDiceHandler` 在 `LivingDeathEvent` 取消死亡并附加到玩家);不死图腾触发后会尝试瞬移到 16 格内安全地面(排除空气/水面/船上,玩家在水中不触发传送),并播放末影粒子与传送音效;主手/副手原版不死图腾触发保命时,若佩戴末影骰子也会执行同款瞬移(不进入末影骰子冷却);但装备期间雨中/水下(`isInWaterRainOrBubble`)受到的伤害 +40%(在 `LivingDamageEvent.Pre` 最终减免后放大)(1.20.1 已同步,双版本一致)。
- 新增骰子「紫晶骰子」:与钻石骰子同阶(`astral_dice:dice_t2`),可由钻石骰子升级(AAA/ADA/AAA,A=紫水晶块,D=钻石骰子);远程/魔法攻击命中时也触发战斗骰(1-6)并追加骰点伤害(经 `SpellDamageRegistry` 法伤修饰器统一结算:作用域沿用白名单——箭矢/投掷物/原版与联动模组魔法,与法伤效果牌同一链路),但不触发骰神赐福、不消耗卡牌耐久(1.20.1 已同步,双版本一致)。
- 新增骰子「绯红骰子」:与下界合金骰子同阶(`astral_dice:dice_t3`),可由下界合金骰子升级(YJY/JDJ/YJY,Y=下界疣块,J=绯红菌,D=下界合金骰子);战斗骰高点数(4-6)出现概率提升 50%(权重法:4/5/6 权重 ×3.0,P(高点数) 50%→75%(相对提升 50%,与文案一致),对攻击骰与玩家防御骰均生效;攻击方掷骰/玩家防御骰/反击伤害掷骰统一经 `rollCombatDie` 分发至 `CrimsonDiceHandler.rollD6`),但掷出 1 点时立即受到 6 点伤害(骰子伤害类型,与王之力自伤同一来源)(1.20.1 已同步,双版本一致)。
- 新增骰子「诡异骰子」:与钻石骰子同阶(`astral_dice:dice_t2`),可由钻石骰子升级(CJC/JDJ/CJC,C=缠怨藤,J=诡异菌,D=钻石骰子);立牌主动技能冷却时间 -50%(所有开始冷却入口统一经 `WeirdDiceHandler.signCooldownTicks` 取值),但战斗骰低点数(1-3)出现概率提升 50%(权重法:1/2/3 权重 ×3.0,P(低点数) 50%→75%(相对提升 50%,与文案一致),对攻击骰与玩家防御骰均生效)(1.20.1 已同步,双版本一致)。
- 新增骰子「下界岩骰子」:与黄金骰子同阶(`astral_dice:dice_t1`),可由黄金骰子升级(NNN/NTN/NNN,N=下界砖,T=黄金骰子);佩戴后在下界采集矿物(石英矿/下界金矿/远古残骸)时有 30% 概率额外掉落 1 枚星币、5% 概率额外掉落 1 个星盘(同一次采矿最多一种,先判星盘),且猪灵对佩戴者保持中立(经 `PiglinAiMixin` 视同身穿金甲)(1.20.1 已同步,双版本一致)。
- 新增骰子「黑曜石骰子」:与钻石骰子同阶(`astral_dice:dice_t2`),可由钻石骰子升级(OOO/ODO/OOO,O=黑曜石,D=钻石骰子);佩戴后获得 3 点基础防御力(按 1 防御力 = 2 护甲折算为 +6 护甲属性修饰器),且受到的火焰伤害(原版 `is_fire` 标签)减少 70%;因加入 `dice_t2` 标签,可作为母体合成更高阶的下界合金骰子(1.20.1 已同步,双版本一致)。
- 新增骰子「绿宝石骰子」:与钻石骰子同阶(`astral_dice:dice_t2`),佩戴后与村民交易时用星币代替绿宝石支付,并享受 20% 折扣(向下取整,至少 1 枚);配方 = GPG/PDP/GPG(G=绿宝石块,P=星盘,D=钻石骰子)(双版本)。
- 新增骰子「玻璃骰子」:与黄金骰子同阶(`astral_dice:dice_t1`),战斗牌点数始终取最大值(仅随机骰牌:中/大/特大/名刀/防御牌;固定牌暗影突袭/蓄力/全力攻击副作用保留),但死亡会丢失该骰子及其已装备的全部卡牌;配方 = GGG/GTG/GGG(G=玻璃,T=黄金骰子)(双版本)。
- 新增枪匠立牌(Moses,史诗):弱点识破——任意来源的闪避/反击(每名目标至多一次)以及攻击带「破绽」目标都会获得 1 层(最多 4 层),每层攻击/防御 +1、骰点最低数 +1,骰神赐福结束减 1 层;主动「弱点反击」——等待 30 秒,攻击普通敌对目标施加「破绽」2:00,未触发不进入冷却,主动冷却经被动「精密技巧」减为 120 秒;破绽目标骰点只能为 0,会被枪匠闪避,闪避后自动反击(反击含弱点识破攻击加成);tooltip 将「弱点识破/精密技巧」两条被动合并展示,把「破绽」效果说明并入主动描述,并将弱点识破计数器置于 tooltip 最下方;配方为 GPG/TCT/PZP(G=弩、P=星盘、Z=钻石骰子、C=空白立牌、T=红石块),图标取自 images/枪匠立牌.png(1.20.1 已同步,双版本一致)。
- 新增立牌「肉弹战车立牌」(Pandaman,稀有):被动「有好有坏」——使用「汉堡」获得 2 点最大生命上限(不超过 100,卸下清除);使用「汉堡」或「巧克力蛋糕」后,使 8 格内所有友方玩家获得 2 点治疗与 1 点治愈;装备时反击若生命未满,增加缺失生命值等值的伤害。主动「大吃特吃」——获得一张随机治疗类效果牌(汉堡/巧克力蛋糕/奢华大餐),并对 16 格内所有敌对目标施加「嘲讽」1:00;被嘲讽目标攻击施加者时触发反击(沿用反击伤害公式,不消耗反击层数)。新增嘲讽效果:目标只能攻击对其施加嘲讽的玩家。配方 = WHW/HCH/BDB(W=白色混凝土,H=黑色混凝土,C=空白立牌,B=星币,D=骰子);tooltip 底部显示「获得生命值」与治愈点计数器;图标取自 images/肉弹战车立牌.png(双版本一致)。
- 新增首次加入赠送规则书选项:配置新增 `give_guide_book_on_first_join`(默认 `true`),并同步 GameplayConstants 常量;开启时玩家第一次加入世界会获得《恋的规则书》(帕秋莉手册),每个玩家每个世界只发一次(双版本一致)。
- 新增充能筹码「跃迁引擎」(`warp_engine_chip`,稀有):触发指定传送后充能 +2 并获得迅捷 0:10(计入末影珍珠、末影骰子不死图腾后的安全瞬移、维度传送门、Waystone;传送门与 Waystone 共享 5:00 冷却,末影珍珠与末影骰子瞬移不受该冷却限制);配方 = `XXX/WCW/BBB`(X=末影珍珠、W=导电线材、C=空白筹码、B=星币)(双版本一致)。
- 新增充能筹码「能量回收器」(`energy_recycler_chip`,稀有):累计**三维位移(含垂直)**每 150 米充能 +1(单 tick 位移 > 10 视为传送/切维度,不累计;卸下清除进度);**当前充能不少于 5 点时移动速度 +5%**(条件属性,随充能升降实时生效,低于门槛或卸下立即移除);配方 = `SHS/LCL/BBB`(S=燧石、H=活塞、L=导电线材、C=空白筹码、B=星币)(双版本一致)。
- 新增充能筹码「电流剑」(`electric_sword_chip`,稀有):每拥有 4 层充能攻击力 +1(向下取整);累计击杀 10 个敌对目标充能 +2(计数卸下清除);配方 = `HDH/LCL/BBB`(H=红石粉、D=钻石剑、L=导电线材、C=空白筹码、B=星币)(双版本一致)。
- 新增充能筹码「高级外设」(`advanced_peripherals_chip`,史诗):充能层数 ≥ 4 时攻击力 +4;每次触发骰神赐福移除 1 层充能;配方 = `TET/LCL/PPP`(T=红石火把、E=回响碎片、L=导电线材、C=空白筹码、P=星盘)(双版本一致)。
- 新增充能筹码「永动机」(`perpetual_motion_chip`,传奇):触发骰神赐福时若当前充能不足 6 点则补充至 6 点(补足式,已达标不再增加;传奇品质筹码,不进入 Bountiful 奖励池);配方 = `BNB/LCL/GGG`(B=金块、N=下界之星、L=导电线材、C=空白筹码、G=黄金星盘)(双版本一致)。
- 新增治愈类筹码「大碗炖肉」（`big_bowl_stew_chip`,传奇）:骰神赐福效果结束后,对 16 格范围内所有友方目标生效——玩家 +1 点治愈并恢复 2 点生命值;驯服/可骑乘友方生物(宠物、马、猪、炽足兽、骆驼)仅恢复 2 点生命值(治愈点为玩家级资源);图标取自 images/大碗炖肉.png(双版本一致)。
- 新增无流派筹码「会员推荐信」（`member_recommendation_chip`,稀有）:每次触发骰神赐福时获得一张随机卡牌(卡池为普通随机池,不含专属牌);图标取自 images/会员推荐信.png(双版本一致)。
- 新增无流派筹码「书签」(`bookmark_chip`,稀有):使伤害效果牌伤害加成 +1(无上限、无计数,与忍者立牌「效果牌伤害增益」经同一汇总出口 `SpellDamageRegistry.effectCardDamageBonus` 计入激光/板砖/轨道炮/定向爆破/活体书页的法伤,tooltip 同步显示加成后数值);图标取自 images/书签.png(双版本一致)。
- 新增无流派筹码「小猪存钱罐」（`piggy_bank_chip`,稀有）:每使用 2 张效果牌获得 3 星币(计数与魔法秘典/忍者立牌独立,卸下清除);图标取自 images/小猪存钱罐.png(双版本一致)。
- 新增无流派筹码「智能手表」（`smart_watch_chip`,史诗）:物品栏中卡牌数量不足 10 张时,每击杀 1 个敌对目标获得一张随机卡牌(无冷却、无计数,达到阈值后不再发放);图标取自 images/智能手表.png(双版本一致)。
- 新增充能筹码「电流核心」(`current_core_chip`,史诗):①使用主动技能时充能 +1(需指定目标的立牌在其等待释放成功时计入,等待超时未释放不计);②主动技能冷却中按下主动技能键时,按剩余冷却时长占 180 秒的比例消耗充能(每 1/6 一档,最低 1 点、最高 6 点,向上取整)并**立即使主动技能冷却完成**——完成后不直接释放技能,需再次按键使用;充能不足则不生效并提示。tooltip 追加「当前充能」计数器;图标取自 images/电流核心.png。配方 = `UEU/WCW/PPP`(U=红石比较器、E=避雷针、W=导电线材、C=空白筹码、P=星盘)(双版本一致)。
- 新增 4 种合成材料(均已加入 `astral_dice:materials` 物品标签与图鉴「合成材料」分类,双版本一致):「再生试剂」(`regeneration_reagent`)与「星币尘」(`star_coin_dust`)使用动态贴图(再生试剂 2 帧、星币尘 7 帧),「导电线材」(`conductive_wire`)为 10 帧动态贴图(源图末帧为首帧循环标记,已裁剪),三者均生成对应 `.png.mcmeta` 动画文件;「标记涂料」(`mark_paint`)为静态贴图。图标分别取自 images/再生试剂.png、images/导电线材.png、images/星币尘.png、images/标记涂料.png。均配合成配方(双版本一致):再生试剂 = 红石粉+粘液球+金西瓜片+蜂蜜瓶(无序);导电线材 = DLD/DLD/RRR(D=钻石,L=线,R=红石粉);星币尘 = 星币+下界石英+荧石粉(无序);标记涂料 = 空/Y/空、IRI、CGC(Y=岩浆膏,I=铁锭,R=红石粉,C=铜锭,G=金锭)。
- 新增充能筹码「电击手套」(`electric_glove_chip`,史诗):使用效果牌时充能 +1;当充能不少于 4 点时,使用伤害类效果牌会消耗 4 层充能,使该次伤害在本周期内同时命中目标 3 格内的其他敌对目标(每周期最多一次);计入的伤害牌白名单为活体书页/对怪激光/对怪板砖/轨道炮/定向爆破;图标取自 images/电击手套.png(双版本一致)。
- 新增充能筹码「安全气囊」(`airbag_chip`,史诗):受到致命伤害时消耗 6 点充能使该次伤害无效,随后进入 1:00 冷却;充能不足或冷却中不生效(经 `ChipDamageHandler` 在最终伤害阶段以最低优先级拦截,确保按**最终伤害**判定,扣除充能后播放音效并提示);**保命优先级高于不死图腾与末影骰子**——只要充能足够且不在冷却中,必定先由安全气囊接管,原版不死图腾与末影骰子的伪图腾均不会被消耗;与两者一致,无视无敌(bypasses_invulnerability)的致死伤害不参与;图标取自 images/安全气囊.png(双版本一致)。
- 新增充能筹码「电磁炮」(`railgun_chip`,传奇):充能不少于 6 点时攻击力 +5(被动加成,冷却中仍然生效);攻击敌对目标时消耗 6 层充能,并在 **1 秒后**对目标 3 格内的敌对目标降下雷击(雷击伤害 = 本次攻击(骰战最终)伤害的 50%,**下限 5 点**(常量 `STRIKE_DAMAGE_MIN`),经 `LightningBolt#setDamage` 覆写原版默认 5.0F,仍会点燃并生成闪电苦力怕;该雷击为独立的原版伤害源——不计入本次攻击的伤害,也不会触发骰神赐福),随后雷击进入 **1:00** 冷却(冷却中攻击既不消耗充能也不再触发雷击;1 秒延迟经独立的服务端 tick 边界队列实现——原版 `MinecraftServer#tell(TickTask)` 会被 `managedBlock` 当 tick 排空、延迟会塌缩为 0);配方 = `RCR/WBW/GGG`(R=红石块、C=末地水晶、W=导电线材、B=空白筹码、G=黄金星盘);传奇品质筹码,不进入 Bountiful 奖励池;图标取自 images/电磁炮.png(双版本一致)。
- 新增充能筹码「原初核心」(`primordial_core_chip`,传奇):每消耗 1 层充能获得 1 层「赋能」;每层赋能攻击力/防御力 +1(防御力折算为真实护甲);赋能每 0:30 递减 1 层,层数为 1 时直接归 0;卸下筹码时清除全部赋能层数;传奇品质筹码,不进入 Bountiful 奖励池;图标取自 images/原初核心.png(双版本一致)。
- 新增无流派筹码「磨刀石」(`whetstone_chip`,史诗):生命值为 50% 或更低时攻击力 +4、受到伤害 -2;生命值高于 1 点时单次伤害不会超过剩余生命值(即不会因该次伤害被击杀);图标取自 images/磨刀石.png(双版本一致)。
- 新增效果「赋能」(`empower`,效果纹理 `mob_effect/empower.png`,图标取自 images/赋能.png):叠加式增益,每层攻击力/防御力 +1(由筹码「原初核心」承载,消耗充能转化为赋能层数),每 0:30 递减 1 层、层数为 1 时直接归 0(经 `EmpowerManager`),提供 `addStacks/getStacks/consumeOne/removeAll`(双版本一致)。

### 内容与平衡性调整

- 效果牌出牌系统调整:保留出牌窗口(基础出牌数 1 + 固定/临时 +1 来源 + 忍者立牌主动的本轮 +1),单轮出牌上限恢复为**固定常量 9 张**(`GameplayConstants.MAX_EFFECT_CARD_PLAYS = 9`,`getMaxAllowed` 取 `min(1 + 加成, 9)`;固定常量、**不写入配置文件**,原 `max_effect_card_plays` 配置项不再提供),加成来源可叠加但不得超过该上限;效果牌轮次按新定义判定(周期结束 = 所有效果牌进度走完 **且** 出牌冷却走完)。
- 看板立牌被动重做:合成或主动返还卡牌时每获得一张战斗牌 +1 星币(奖励/复制不再触发);主动每返还累计 25 张战斗牌获得一个随机筹码(原为每累计 25 星币)。
- 扫地机立牌被动追加:使用「加急加快」效果牌后,主动技能冷却立即减少最大冷却的 50%。
- 调查员立牌主动:获得一张活体书页,若使用前物品栏中没有活体书页则共获得两张。
- 秘密侦探立牌:调查阶段隐身期间(隐身 + 调查阶段效果)不会被生物索敌。
- 骇客立牌主动:消耗的战斗牌仅从主物品栏选取(不再从末影箱/背包类容器);攻击力加成最低 +2,主物品栏无战斗牌可消耗时同样获得保底 +2。
- 岿然不动:防御力 +2 → 护甲 +8(对应骰战防御力 +4),迁移为效果属性修饰器,真实护甲与骰战均生效且不重复计算;并**按口径实现叠层**(2026-09-13):每层护甲 +8、最多 3 层,重复使用叠 1 层并把时长刷新为 max(旧时长, 3:00),第 4 次使用不再提升;护甲修饰器随层数线性放大(1.21.1 用 `MobEffect#addAttributeModifier` 曲线重载,1.20.1 覆写 `getAttributeModifierValue`;两者与 vanilla 默认 `amount × (amplifier + 1)` 逐位等价,属显式化),抗性提升仍固定 II。
- 全力攻击:耐久 2 → 5。
- 诅咒之剑配方:中轴材料由「谜之炖菜」标签改为「哭泣黑曜石」;删除废弃的 `suspicious_stews` 物品标签。
- 青之诅咒描述:盔甲韧性「归 0」→「-100%%」(数值本身不变)。
- 治愈体系:治愈点上限改为固定 32(原 max(10, 最大生命值÷2));医疗箱-紧急/完备移除「装备时立即恢复 2/6 点生命」(赐福加点保留)。
- 维生素药丸:触发范围由「合成或奖励途径」扩为「合成或获得卡牌时」;探天卫星补充轨道炮改经统一发牌路径。
- 探天卫星第三项能力:使用「轨道炮」后本轮出牌数 +1 由「每轮最多一次」改为「每 1:00 仅一次」。
- 命名统一:活体书页相关 Java 标识符/效果注册 id 统一为 `LIVING_PAGE`/`living_page`(物品 id `effect_card_living_page` 不变)。
- 防御力折算规范:效果牌/立牌/筹码提供的防御力一律折算为**真实护甲**(1 防御力 = 2 护甲值,经 ARMOR 属性修饰器),不再参与骰战防御修饰器——骰战防御修饰器仅保留战斗防御牌(区间变动)。受影响来源:扫地机(2 护甲/点,护甲上限 40)、上班族(-4~+8 护甲)、吸血鬼(半血 +6 护甲)、复仇之戟(+12 护甲)、骇客(被动防御 +6 护甲)、大当家(养精蓄锐 +4 护甲);抗性提升不再折算骰战防御点(原版减伤仍生效)。
- 怪物防御-护甲折算与玩家同步:怪物防御公式由「护甲÷4」改为与玩家一致「护甲÷2」(1 防御力 = 2 护甲值);贯穿之铳的目标防御计算同步。
- 贯穿之铳配方:下界合金碎片 → 下界合金锭(双版本)。
- 新增筹码「肾上腺素-一般」(史诗)恢复,「肾上腺素-高效」(传奇)配方回滚为升级链:一般=生命值为 50% 或更低时攻击/防御 +3;高效=+8 且触发时被敌方攻击有 20%% 概率闪避单次攻击。配方:一般=ZXZ/DCD/PPP(Z=再生药水,X=下界之星,D=凋零玫瑰,C=空白筹码,P=星盘);高效=RZR/ZOZ/PPP(R=红石粉,Z=钻石,O=肾上腺素-一般,P=黄金星盘)(双版本)。
- 标靶筹码:触发骰神赐福后,对**距离最近的敌对目标**施加 1 层标记(移除原「标靶范围内随机」逻辑与 `target_chip_range` 范围配置,不再限定作用距离)。
- 夹心饼干-美味:最大生命值 +12 → +8;移除「生命值低于一半时每 1:00 获得 1 层「反击」」;新增:最大生命值超过 20 点时,超出部分每 4 点生命值 +1 攻击力。
- 创造物品栏骰子顺序调整:下界之星骰子移到下界合金骰子正后方;玻璃骰子、下界岩骰子移到下界合金骰子之后(1.20.1 已同步,双版本一致)。
- 立牌显示顺序调整:创造栏与帕秋莉手册按稀有度低→高排列(蓝稀有 → 紫史诗 → 金传奇,同稀有度保持原内部顺序)(双版本一致)。
- 文本/手册整理:合并本地修改至双版本——Moses 手册被动页合并、移除 integration 第 4 页(千咒刻印)、Pandaman tooltip 嘲讽改为蓝色;同时移除肉弹战车立牌 tooltip 两个计数器之间的多余空行;枪匠立牌 tooltip 被动技能标题删除“弱点识破”,仅保留“精密技巧”;再统一 8 处材料/筹码文案(再生试剂/导电线材/星币尘 手册描述、大碗炖肉/书签 手册描述、星币尘/再生试剂/导电线材 tooltip)——措辞与效果及流派体系对齐(「研磨而成的粉末」→「制成的合金材料」、「导引电流」→「储存和传递能量」、移除「(无上限、无计数)」),并让材料 tooltip 措辞一律以手册正文为准对齐(再生试剂「再生之力」→「重生之力」),英文与 1.20.1 同步。其后又据全量文案审计(立牌/筹码/卡牌三类的 tooltip 与手册条目)统一术语与书写格式:充能/治愈/星光/标记量词一律「层」(充能类:电流剑/高级外设/原初核心/电流核心/电击手套/安全气囊/电磁炮;治愈类:医疗箱/糖果/友谊徽章/缓冲盾牌/大碗炖肉/维生素药丸/史莱姆立牌/肉弹战车;星光类:ATM/银行卡/手电筒/星币锤/八面骰/望远镜);「血量」→「生命值」、「最大生命上限」→「最大生命值」、「随机手牌」→「随机卡牌」、「伤害效果牌」→「伤害类效果牌」;引号统一为「」、冒号与逗号统一全角、修复 `%%` 后多余空格与状态效果描述缺空格、复仇之戟多行列表缩进对齐;所有自带染色的 tooltip/effect 描述行尾统一为 `§r`(原为 `§7`,避免颜色残留到下一行);删除无任何代码引用的死键 `tooltip.astral_dice.sign.lulu_healing`;并保留以下专有名词的原始写法:卡牌名「攻击(特大)/(大)/(中)」「防御(特大)/(大)/(中)」「攻击-特大」(大侦探立牌手册与随机事件文案同步)、筹码名「美工刀-锋利/美工刀/医疗箱-完备治疗/医疗箱-紧急治疗/夹心饼干-美味/可口/一般/肾上腺素-高效/一般/摩托头盔-一般」(英文同步 Cutter Blade Chip / Cutter Chip / Medkit - Complete / Medkit - Emergency / Sandwich - Gourmet / Delicious / Basic / Adrenaline - High-Grade / Common / Moto Helmet - Basic)、材料「标记喷罐」(《吉星派对》原始专有名词,早期误写为「标记喷灌」)、吸血鬼立牌「同时视为满血和半血状态」(《吉星派对》原始标注,保留原名而不改写为生命值 60%%/50%% 门槛描述)(双版本中英一致)。
- 文本/手册裁定续:按「手册一律以中文为准」统一手册旧句式,并在手册补充效果牌单轮出牌数上限 9 张的提示、补全「狂暴」的使用方式(须在骰神赐福前预先放入卡牌栏等)、将「友情徽章」说明改写为「同一治疗者与目标配对 1 秒内去重」的正确版本(双版本中英一致)。
- 修复骰子 tooltip 显示攻击牌时加成误标为「骰子」及染色问题:攻击牌(中/大/特大/名刀)统一显示为「攻击」,范围不再带「+」前缀,与防御牌/独立牌 tooltip 格式一致。
- 骰子卡牌栏平衡:卡牌栏总格数改为仅由星级决定(与骰子品阶无关)——0★=4(攻防各2)、1★=6(各3)、2★=8(各4)、3★=12(各6);实际可用格严格按星级,无隐藏可用格(双版本)。
- 骰子升级配方改用阶层标签作为升级母体:新增 `astral_dice:dice_t0`(基础骰子)/`dice_t1`(黄金骰子)/`dice_t2`(钻石骰子)/`dice_t3`(下界合金骰子)四个物品标签;黄金/钻石/下界合金骰子的升级配方输入由具体物品改为对应标签(双版本)。
- 移除反击流派/效果:删除 `counterattack` 效果、层数与持续反噬目标周期;保留具体触发源(枪匠破绽闪避、肉弹战车嘲讽目标攻击)的**单次反击伤害注入**,触发时经 `DiceCombatEvents.injectCounterDamage` 即时计算一次并结算;同步移除手册“反击流派”页与效果条目(双版本一致)。
- 效果等级角标改为阿拉伯数字并扩展上限:原版显示罗马数字(II~X)且仅到等级 10,现改为阿拉伯数字角标(如「治愈 3」「治愈 32」)并支持到等级 100(新增 `EffectRenderingInventoryScreenMixin`;1.20.1 经 Mixin Booster 运行时重映射,`getEffect()` 无 Holder 包装)(双版本)。
- 配置文件精简重写:公共配置版本重置为 1;移除 client 配置文件;移除效果牌伤害加成上限、活体书页伤害上限、立牌主动冷却、立牌等待期、所有立牌数值、骰神赐福时长、诅咒之剑上限配置项——这些数值固定为 GameplayConstants 常量(数值保持不变);需要选择目标的立牌(占星师、秘密侦探、枪匠)其选择半径与等待期固定为常量(16 格 / 30 秒)。另随事件系统失效链路清理,移除已无作用的事件作用范围与女仆开关配置项(`event_range`/`event_apply_maid`),公共配置版本 1 → 2。
- 移除法伤模块伤害加成上限:活体书页“每次使用叠加伤害”与忍者立牌“效果牌伤害增益”均改为无上限(卸下/移除立牌仍会重置),删除不再使用的 `MAX_DAMAGE_EFFECT_BONUS` 及固定常量 `LIVING_PAGE_BONUS_CAP`/`KOMACHI_DAMAGE_BONUS_MAX`;手册与 tooltip 同步移除“上限 20/10”文案(双版本一致)。
- 友方/队伍发放规则:玩家已加入队伍时,向友方玩家发放的奖励/加成仍只影响同队/队友(EventTargetCollector 统一收集 MC/FTB/OPAC);若玩家未加入任何队伍,则改为作用于全服在线玩家。已统一接入事件随机增益、银行卡-用不完星币、调查员立牌活体书页与真相揭露效果;手册/tooltip 同步说明“无队伍时全体玩家”(双版本一致)。
- 敌对目标血量门槛统一：秘密侦探立牌「关键线索」与诅咒之剑筹码的击杀判定由「超过 20 血」改为「不少于 20 血」——恰好 20 血(10 心)的敌对目标现在同样计入(工具提示/手册文案同步改为「不少于 20 血」)(双版本一致)。
- 筹码品质规范：新增筹码品质一律按**图标边框颜色**判定（蓝=稀有/紫=史诗/金=传奇，已写入 AGENTS.md 强制规范）；据此校正 4 个筹码品质——会员推荐信/小猪存钱罐（史诗 → 稀有）、智能手表（稀有 → 史诗）、大碗炖肉（史诗 → 传奇）（双版本一致）。
- 充能类筹码展示顺序调整：「永动机」移至「电磁炮」紧邻之前（创造物品栏与帕秋莉手册「充能类筹码」章节同步重排，两处顺序保持一致；调整后顺序为跃迁引擎→能量回收器→电流剑→高级外设→电流核心→电击手套→安全气囊→永动机→电磁炮→原初核心）（双版本一致）。
- 筹码配方统一规范（全部 59 个筹码）：①**第三行一律按品质取物**——稀有=星币、史诗=星盘、传奇=黄金星盘；②**第二行中位一律为空白筹码**；③**流派类筹码第二行两侧按流派替换**——治愈=再生试剂、星光=星币尘、标记=标记涂料、充能=导电线材；④**进阶筹码保持原有「通用升级」配方不变**（蓝→紫 = `LGL/GTG/PPP`、紫→金 = `RDR/DTD/GGG`；L=青金石、G=金锭、R=红石、D=钻石、T=上一等级筹码，P/G 为对应品质的星盘/黄金星盘），不并入上述统一；⑤为 10 个此前无配方的筹码补齐基底配方（大碗炖肉/会员推荐信/书签/小猪存钱罐/智能手表/电击手套/安全气囊/电磁炮/原初核心/磨刀石），新补配方一律左右对称且不含星币/星盘/黄金星盘/空白筹码/空白立牌；星币锤第一行中位为 1.21 独有的重锤，1.20.1 以铁砧替代（双版本一致）。
- 无流派筹码展示顺序调整：「会员推荐信/书签/小猪存钱罐/智能手表/磨刀石」五项统一移至「肾上腺素-高效」之后（五项之间原有相对顺序不变，其余条目位置保持不变；创造物品栏与帕秋莉手册「无流派筹码」章节同步重排，两处顺序保持一致）（双版本一致）。
- 原初核心筹码配方调整：第一行中位材料由「下界之星」改为「龙首」（配方变为 `XHX/WBW/GGG`；X=回响碎片、H=龙首、W=导电线材、B=空白筹码、G=黄金星盘）（双版本一致）。
- 磨刀石筹码配方调整：第一行两侧材料由「铁锭」改为「下界合金锭」（配方变为 `XLX/GBG/PPP`；X=下界合金锭、L=砂轮、G=燧石、B=空白筹码、P=星盘）（双版本一致）。
- 充能/赋能不能再产生原版药水粒子：两个效果的效果实例一律以 `visible=false` 构造（`MobEffectInstance` 第 5 参），持续存在的资源类效果不再有粒子糊住视野；**图标/层数/倒计时显示不受影响**——显示闸门是 `showIcon`，粒子闸门才是 `visible`（已核实两版本原版源码：1.20.1 的 `PotionUtils.getColor` 会跳过不可见效果、无可见效果时返回 0，`LivingEntity` 据此不生成粒子；1.21.1 由 `LivingEntity#updateSynchronizedMobEffectParticles` 逐效果经 `EffectParticleModificationEvent` 判定，事件默认取 `MobEffectInstance#isVisible()`）（双版本一致）。
- 效果更名:「嘬一口」→「汲取」——吸血鬼立牌主动施加的状态效果,仅改显示名:效果注册 id 仍为 `papara_bite`,纹理与内部标识不变,主动技能名「嘬你一口」保持不变;英文名同步由 "Vampire Bite" 改为 "Drain",立牌 tooltip 中的效果名引用一并更新(双版本中英一致)。
- 事件优先级整理:末影骰子的雨中/水下伤害放大提升为 `HIGH`、狂暴与虚弱印记的伤害加成由 `LOWEST` 调整为 `LOW`,使三者均先于 `ChipDamageHandler`(安全气囊/磨刀石,`LOWEST`)执行;安全气囊因此恒按最终伤害判定致命性,保命优先级稳定高于不死图腾与末影骰子(双版本一致)。
- 平衡性调整:「赋能」层数上限改为 **10 层**(原为 20 层、与充能上限对齐,现与充能上限解耦):赋能由「原初核心」筹码按实际消耗的充能层数累积,达到 10 层后不再增加;每层仍提供攻击力 +1 与防御力 +1,每 0:30 递减 1 层、层数为 1 时直接归 0(双版本一致)。
- 平衡性调整:手电筒-强光「同一目标仅 +1 层星光」由文案落地为代码(原描述写有该约束但从未实现,可对同一目标反复刷取星光):现记录已发放星光的敌对目标 UUID(附件 `flashlight_granted_targets`,逗号分隔、上限 256 个、记录满后不再发放),再次攻击同一目标不再发放;卸下筹码或玩家死亡时清空记录(双版本一致)。
- 效果牌冷却的起算点修正为「出牌数打满之后」:`EffectCardPeriod.registerPlay` 此前在每次出牌后都启动 30 秒冷却,现改为**仅在本次出牌使出牌数达到上限**(`getMaxAllowed`)时才启动(未打满不开始倒计时);周期定义仍为「所有效果牌进度走完 **且** 出牌冷却走完」,可口糖果「每轮一次」标记随周期归零清除(双版本一致)。
- 出牌数上限的优先级明确化:任何增加出牌数的手段(忍者立牌主动的本轮 +1、大背包/忍术飞镖固定来源、活体书页/命运指引/可口糖果/探天卫星临时来源)都只能把 `getMaxAllowed` 推到 `GameplayConstants.MAX_EFFECT_CARD_PLAYS`(9),**该封顶优先于一切加成、永远不能被绕过**(双版本一致)。
- 命运的指引:主动技能冷却的减少量由「剩余冷却减半」改为**「当前最大冷却 ÷ 2」**(例:180 秒冷却一次减少 90 秒,数值随冷却减免实时取值),与文案「减少主动技能最大冷却倒计时一半的时间」完全一致(双版本一致)。
- 战斗机制与口径调整:① **骇客立牌**主动的解除隐身与战斗牌加成立即由「近战左键命中」扩为**任何攻击行为**(近战/远程/投掷物/魔法)命中敌对生物或玩家;② **扫地机立牌**(300 米)与**能量回收器筹码**(150 米)的移动距离改为按**三维位移(含垂直)**累计;③ **嘲讽**只对敌对生物生效,代码层加守卫确保永不施加给玩家;④ **八面骰**在星光已满时**保留**累计点数不再清零(双版本一致)。

### 已修复BUG

- 修复绿宝石骰子交易时客户端「交易列表」始终显示绿宝石:村民报价的换币替换此前只走取值覆写,而报价数据包的网络编码被投递到 Netty 事件循环后才执行(`Connection.sendPacket` 的 `eventLoop().execute(...)` 分支),那时线程局部的交换上下文已经关闭,客户端收到的永远是未替换的绿宝石费用(服务端实际扣款仍是星币,表现为「显示与实际不一致」)。现改为在数据层替换发往客户端的报价副本(1.21.1 经报价复制构造注入,1.20.1 在发送前重建报价),村民本体报价不受影响;并在成交后立即重发一次报价,使客户端的职业经验条与职业等级即时刷新(原版只在开界面/补货/升级时重发)。(双版本一致)。
- 修复「赋能」效果没有倒计时、层数变化看不出来:效果实例时长此前为 `Integer.MAX_VALUE`(无限),而物品栏效果面板与其悬停提示显示的时长直接取自该值(`MobEffectUtil.formatDuration`),于是面板永远显示一个天文数字、不倒数;现改为「递减间隔 + 20 tick 余量」(`EmpowerEffect.DURATION_TICKS = 620`,`DECAY_INTERVAL_TICKS = 600` 与之同源),面板显示 0:31 → 0:01 的真实倒计时,归零前由 `EmpowerManager.tick` 减 1 层并重新起算。留 20 tick 余量是必需的:递减必须**先于**效果自然到期发生,否则实例先到期会让层数直接归零(表现为「层数凭空消失」而非减 1 层)。(双版本一致)。
- 修复 1.2.0 新增充能筹码遗漏 `curios:chip` 饰品槽标签:安全气囊/电击手套/电磁炮/原初核心/磨刀石 5 个筹码此前只补进了 `astral_dice:chips` 汇总标签,遗漏 `curios:chip` 装备槽标签——1.21.1 筹码槽启用 `curios:tag` 校验会直接拒绝装备(5 个筹码效果完全失效),1.20.1 无校验仍可装备,造成双版本行为不一致;现已补全(双版本一致)。
- 补全枪匠立牌 3 个新增效果的名称键:`weakness_reveal`(弱点识破)/`moses_broken`(破绽)/`moses_ready`(待命：破绽)此前缺少 `effect.astral_dice.*` 语言键,玩家状态栏会显示原始翻译键(同类 `haiqing_ready`/`bonnie_ready` 均有键);现已补入双版本中英文(双版本一致)。
- 修复 `PiglinAiMixin` 注入签名:1.21.1 原版 `PiglinAi.isWearingGold` 参数为 `LivingEntity`,此前按 `Player` 编写导致整合包运行时 Mixin 应用失败(Invalid descriptor);现改为 `LivingEntity` 并在内部仅对玩家执行下界岩骰子判定。
- 修复新增骰子 tooltip 缺失:黑曜石/下界岩/诡异/绯红/紫晶/末影/下界之星骰子此前未进入骰子 tooltip 分发入口,导致这些骰子缺少专属说明;现已统一纳入骰子 tooltip 处理(1.20.1 已同步,双版本一致)。
- 修复 tooltip 染色在 `%%`/占位符转译后断裂的问题:含 `%%` 或 `%s` 的 tooltip 必须先把译文经 `translationString` 展开、再放入 `Component.literal`——原版 `TranslatableContents.decomposeTemplate` 会按格式占位符把译文拆成多个片段,其中 `%%` 变成独立的无样式片段(`FormattedText.of("%")`),落在高亮区内的 `%` 会掉成行底色。本轮补齐星币锤筹码工具提示(该行此前仍走 `Component.translatable`:实测「30%」的 `%` 渲染为灰 `(168,168,168)`、`30` 为黄 `(252,252,84)`),改为 `tt()` 后数值区整段保持黄色(1.20.1 已同步,双版本一致)。
- 修复所有骰子 tooltip 中「骰神赐福 + 时间」染色中断:通用 `dice_desc` 行不再把时间放进会被翻译/占位符拆断的彩色区间,改为拆成「前缀/赐福效果+时间/中间说明/按键/后缀」独立染色组件,确保「骰神赐福 (1:00)」整体保持蓝色——时长写法由「60秒」统一为 `M:SS`(常量经 Java 侧格式化为 `1:00`),与「时间值染蓝」规则的时间写法一致(1.20.1 已同步,双版本一致)。
- 修复 tooltip 行内「回落码」用错、导致数值之后的文字掉色(下界之星/末影/黑曜石/绯红/下界岩/绿宝石/诡异骰子、战斗牌升星提示、立牌冷却行等 14 个语言键共 110 处):tooltip 每一行都经 `Tooltip.splitTooltip -> Font.split(component, 170)` 渲染,其 defaultStyle 传的是 `Style.EMPTY`(`Font.java:328` → `StringSplitter.java:259` → `StringDecomposer.java:114`),因此 `§r` 复位为「无颜色 = 白」、`§7` 复位为灰,两者都不等于该行主色——上一轮把 `§7` 改成 `§r` 只是把「灰溢出」换成了「白溢出」;现统一按「回落码 = 本行底色码」修正:金底 `§6`、浅紫底 `§d`、青底 `§b`、蓝底 `§9`、红底 `§c`、绿底 `§a`、暗绿底 `§2`、黄底 `§e`、灰底 `§7`(用 `\n` 连接的多行值同样处理),末影骰子的「不死图腾冷却」「安全瞬移」两行即由此修正(1.20.1 已同步,双版本一致)。
- 删除紫晶骰子 tooltip 中易歧义的「不会触发骰神赐福」条目,仅保留“远程/魔法攻击也触发战斗骰并追加骰点伤害”(1.20.1 已同步,双版本一致)。
- 修复部分战斗牌 tooltip 的耐久度数字未染黄:中/大/特大/暗影突袭/名刀/蓄力/防御中/防御大/防御特大仍走 `Component.translatable`,使 `%s` 处的耐久度变成无样式片段;已统一改为 `tt()` 先展开再以单字面量渲染,剩余次数数字保持黄色(1.20.1 已同步,双版本一致)。
- 绿宝石骰子补充 `curios:dice` 饰品槽标签(此前遗漏,导致无法装备进骰子栏),并同步补入 `astral_dice:dices` 汇总标签(双版本)。
- 死亡清理调整:不死图腾等取消死亡时不再执行任何清理;护法立牌死亡丢失全部「剑气」层数(tooltip 追加死亡提示);吸血鬼立牌死亡清除主动技能效果;秘密侦探死亡保留调查阶段进度(仅卸牌时清除);忍者/调查员立牌的效果牌伤害加成死亡保留;移除死亡清理中无读取者的 DamageEffectBonus 残留调用。
- 忍者立牌主动「忍术连击」重做为**仅当前出牌周期有效**的出牌数 +1:取消可累积、跨周期保留的「出牌数银行」,同一附件 `komachi_extra_plays` 改作本周期标记(0/1)并并入 `EffectCardPeriod` 的临时出牌数来源,周期归零时清除(不再跨周期累积);**冷却中无法触发**(由 `BaseSignItem.performSkill` 统一拦截);**出牌数已达封顶 9 张**或**本周期已生效**时不释放,且不进入主动技能冷却,分别提示「出牌数已达上限(%d 张)」与「本轮出牌数 +1 已生效」;常量 `KOMACHI_EXTRA_PLAYS_CAP` 由「银行容量 9」改为「每周期至多生效 1 次」(双版本一致)。
- 1.20.1 配方修复:「恋的规则书」(patchouli:guide_book) 配方此前放错目录(recipe 单数)未加载,已移至 recipes;诅咒之剑配方生成文件误用 1.21 result.id 格式导致解析失败,已改回 1.20.1 item 格式(双版本生成源同步修正)。
- 修复部分筹码 tooltip 中换行符被渲染成方块占位符的问题(夹心饼干-美味/肾上腺素-高效/卫星/复仇之戟/诅咒之剑神秘遗物联动等多行 tooltip):改为按 lang 值内 `\n` 逐行拆分添加,不再整段组件内嵌真实换行符。
- 补全物品汇总标签:此前新增的筹码/立牌遗漏进 `astral_dice:chips` / `astral_dice:signs` 汇总标签——筹码 12 个(肾上腺素-一般/高效、跃迁引擎/能量回收器/电流剑/高级外设/永动机/电流核心、大碗炖肉/会员推荐信/书签/小猪存钱罐/智能手表)、立牌 2 个(枪匠/肉弹战车);现已补全,两版本汇总标签含全部筹码(55)与立牌(17)(双版本一致)。
- 修复 `tooltip.astral_dice.chip.smart_watch` 中英染色码数量不一致(英文漏染「1」),现中英染色结构对齐(双版本一致)。
- 修复 1.20.1「调查阶段」事件无法触发:秘密侦探立牌被动 3(击杀「隐匿调查」目标触发调查阶段)此前只在 1.21.1 实现,1.20.1 缺少全局击杀钩子 `onUndercoverInvestigationKill`(类上亦无事件订阅),使 `triggerByKill` 成为死代码——1.20.1 击杀隐匿调查目标不会推进调查阶段;现补齐全局击杀触发,并补上目标效果移除时清空 `undercover_source` 来源的兜底清理(仅 1.20.1,与 1.21.1 对齐)。
- 修复「充能」在**部分消耗**时从未真正扣减(只扣了返回值、效果层数不变):`ChargeEffect.consume`/`consumeOne` 在「消耗后仍有剩余层数」时直接 `addEffect` 一个更低层数的实例,而原版 `MobEffectInstance#update` **只接受更高的 amplifier**,降级实例只会被塞进 `hiddenEffect`,可见层数永不下降——于是电磁炮(需 6 层,而玩家充能通常多于 6 层)、电流核心(消耗充能立即完成主动冷却)、高级外设(每次赐福消耗 1 层)的消耗全部失效;恰好消耗到 0 层的路径走「移除」分支,故此前测试未暴露。现改为**先移除旧实例、再写入新层数**(与已修正的 `EmpowerEffect.consumeOne` 同法),`consume` 返回值与实际扣减一致(双版本一致)。
- 修复效果图标未使用其「载体物品」图标(约定:效果纹理 = 对应物品图标,如 `misaki_burst`=`misaki_sign`、`cutter_ready`=`cutter_chip`):① 枪匠立牌(moses)的 `moses_ready`(待命)/`moses_broken`(破绽)/`weakness_reveal`(弱点识破)原为感叹号、灰十字、黄菱形占位图;② 占星师主动施加的 `weak_mark`(虚弱印记)与秘密侦探主动施加的 `undercover_investigation`(隐匿调查)原为通用「标记」图。现五张 `textures/mob_effect/*.png` 依次改为 `moses_sign`/`moses_sign`/`moses_sign`、`haiqing_sign`、`bonnie_sign` 的图像(与对应物品纹理逐字节相同);诅咒之剑筹码的青之诅咒 `blue_curse` **不使用筹码图标**、保留其专用图标(`images/青之诅咒.png`);`pandaman_taunt` 核对后本就等于 `pandaman_sign`,未改动(双版本一致)。
- 修复枪匠立牌被动「弱点识破」层数在骰神赐福结束后**不减少**:`WeaknessRevealEffect.consumeOne` 直接 `addEffect` 更低层数的实例,而原版 `MobEffectInstance#update` 只接受更高的 amplifier(降级只进 `hiddenEffect`),层数永不下降;现改为先移除旧实例、再写入新层数(双版本一致)。
- 修复「标记」每 60 秒不是减 1 层而是**整层消失**(并残留「发光但无标记」):原版 `LivingEntity.tickEffects` 在 `iterator.remove()` **之前**发出 `MobEffectEvent.Expired`,此刻旧的高层实例仍在 `activeEffects`,在事件里 `addEffect` 低层实例会被 `update` 忽略并随后随旧实例一起被移除,而伴随的发光已被刷新到 1200 tick;现改为把「减 1 层」登记到**下一 tick 的服务器 tick 末尾**补写(那时旧实例已移除,`addEffect` 正常生效),发光同步刷新。未采用「取消该次移除 + `forceAddEffect` 原地替换」的写法:1.21.1 的 `Expired` 实现 `ICancellableEvent` 可取消,但 1.20.1 Forge 的同一事件明确 not Cancelable,两版本写法必须通用(双版本一致)。
- 修复「治愈」效果面板等级不随治愈点下降:治愈点被 30 秒计时器减半或被消耗后,`HealingManager.updateEffect` 仍以更低的 amplifier 调 `addEffect`,被原版忽略,面板等级停在旧值;现层级下降时先移除旧实例再写入(双版本一致)。
- 修复 1.20.1 多层「标记」到期一次性全部消失:1.20.1 缺少标记到期递减实现,层数到点后整体清除;现补齐——到期时层数 -1 并重置计时,层数归零时移除伴随的发光效果,与 1.21.1 行为一致(仅 1.20.1)。
- 修复磨刀石手册条目字面百分号未转义(中英 `50%` → `50%%`):1.1.3 曾修复同类问题,本次新增条目再次漏转义,会在手册中显示 `Format error`;现已修正并通过语言一致性校验(双版本一致)。
- 修正立牌/筹码文案与实际规则不符或缺失关键说明的问题:**吸血鬼立牌**主动「嘬一口」的「被视为满血和半血」改为「同时视为处于『生命值 60% 或更高』与『生命值 50% 或更低』两种状态(仅作用于美工刀与本立牌被动的门槛判定)」,被动门槛由「低于最大生命值一半」改为「生命值 50% 或更低」(源码判定为 `>= 0.6×最大生命值` / `<= 最大生命值÷2`,原中文写法漏掉边界点);**磨刀石**「所受伤害不会超过剩余生命值」明确为「单次所受伤害至多使生命值降至 1 点(不会被单次伤害击倒)」;**大碗炖肉**区分「友方玩家恢复 2 点生命值并获得 1 点治愈」与「友方生物仅恢复 2 点生命值」;**秘密侦探/占星师/枪匠**主动改为「进入目标选择模式:30 秒内在 16 格范围内选择目标并确认后生效;取消或超时视为未命中,不消耗冷却」(枪匠限定「普通敌对目标」、占星师标注「须满足骰神赐福触发条件」);**占星师/秘密侦探**手册条目改为描述目标选择器,不再写「下次攻击的第一个目标」;**电流核心** tooltip 补「完成后需再次按键才释放技能;充能不足则不生效」;**看板**主动由歧义的 `N+1` 改为「回收背包内全部卡牌(含专属牌)……(回收张数 +1)……(不含专属牌)」;诅咒之剑手册由「最大有上限」改为具体「最多累计 +16」(`CURSED_SWORD_BONUS_MAX`),攻击/防御牌与名刀手册补「掷 2 次取最大值」;中文 tooltip 补齐英文与手册已有的限定词与前置条件(电击手套/定向爆破/对怪激光/对怪板砖/轨道炮补「对敌对目标造成」,蓄力/暗影突袭补「固定/骰神赐福期间」)(双版本中英一致)。
- 补齐 15 个物品缺失的帕秋莉手册配方页:11 个筹码(`airbag_chip`/`big_bowl_stew_chip`/`bookmark_chip`/`current_core_chip`/`electric_glove_chip`/`member_recommendation_chip`/`piggy_bank_chip`/`primordial_core_chip`/`railgun_chip`/`smart_watch_chip`/`whetstone_chip`)与 4 个材料(`regeneration_reagent`/`conductive_wire`/`star_coin_dust`/`mark_paint`)此前只有说明页、没有 `patchouli:crafting` 页,玩家在手册里查不到获取配方(配方本身一直存在且可合成);现每个条目补一页 `patchouli:crafting`,手册含配方页的条目由 104 → 119,缺口归零(双版本一致)。同时把 1.2.0 新增的 11 个筹码(6 充能/1 治愈/4 泛用)全部补入《恋的规则书》图鉴,并新增「充能类筹码」章节(`chips_charge`,父级「筹码」,排序在标记类与泛用之间,`chips_other` 顺延),补全后 55 个筹码均有手册条目(双版本一致)。
- 帕秋莉手册「流派」介绍章节此前停留在三流派旧版（只讲星光/治愈/标记，泛用筹码一笔带过），现重写为四流派：新增独立「充能」页（玩家级层数资源、上限 20，由移动/传送/击杀/触发骰神赐福积累，**只要拥有充能，立牌主动与效果牌冷却即 -20%**，层数还能换算为攻击力与移动速度，或由电流核心消耗以立即结束立牌主动冷却）；首句由「三类资源决定流派方向」改为「四大流派围绕各自的资源与机制展开」，泛用筹码与队友组合技各自独立成页（页面 6 → 7，中英与双版本一致）。
- 修复星币锤筹码「整袋过扣」:零散星币不足时原先会扣掉**一整袋**(按 9 枚计)且不找零(1 枚零散 + 若干袋时净亏 7 枚价值),与「消耗 3 星币」不符。现改为**先做可扣除性与可存放性预检**——可扣除星币(零散 + 星币袋折算)不足、或拆出的星币无处安放时整次消耗放弃(不拆袋、不扣币、不加成);预检通过后**拆开 1 个星币袋**(优先拆单袋槽位,拆空后该槽位直接容纳拆出的星币),只扣走本次所需枚数、其余留在物品栏,**绝不因物品栏已满而让星币掉落到地上**(双版本一致)。
- 修复大碗炖肉筹码「友方生物」判定过宽:原先对 16 格内**任意**猪/炽足兽/骆驼/马(含野生个体与他人宠物)回血,与「友方生物」不符。现改为:已驯服的宠物/坐骑必须**主人为自己或同队玩家**(排除野生坐骑与他人宠物),无归属的被动生物(猪、炽足兽)仍视为友方;主人离线时按非友方处理(双版本一致)。
- 修复筹码 tooltip/手册与实现不一致(逐条校正文案,不改变数值;双版本一致):① 摩托头盔三档的**防御力口径**修正——文案保持「防御力 +2/+4/+6」不变,代码层改为按 1 防御力 = 2 护甲值折算为真实护甲 `Attributes.ARMOR`(+4/+8/+12,常量 `MotoHelmetChipItem.ARMOR_PER_DEFENSE = 2`),即**用代码换算对齐文案**,而不是把文案改成护甲值;② 拳击手套中文 tooltip 缺「骰神赐福」限定(英文与手册已有);③ ATM 机「+40%%」补注**向下取整且下限为 1**(截断后不足 1 枚时按 1 枚计,`ResourceConversion.starlightToStarCoins`);④ 普通/鹰眼瞄具的标记施加补注「骰神赐福期间」;⑤ 美工刀补注「处于汲取状态时视为满血」与「不低于 60%%」边界;⑥ 友情徽章补注「同一治疗者 1 秒内仅触发一次」;⑦ 魔法秘典/魔法箭袋/八面骰/电流剑/能量回收器/跃迁引擎/原初核心/安全气囊分别补注卸下清除计数或追踪、共享 5:00 冷却、赋能上限 10 层与卸下清空、无视无敌的致死伤害不参与;⑧ 手持风扇手册补注「需指定目标的立牌在按下进入待命时即触发」;⑨ 物品名「标记喷罐」——早期误判为《吉星派对》原始专有名词「标记喷灌」并保留原名,现按最新裁定更正为「标记喷罐」。
- 修复 1.20.1 复仇之戟描述中的不可达条目:该描述列出 17 个触发效果,其中 蓄风/盘丝/渗浆/寄生/袭击之兆/试炼之兆 为 1.21 新增、1.20.1 原版不存在(该版本永不可达),现按版本把 1.20.1 的 tooltip 与手册文案删减为 6 个攻击类 + 5 个防御类;1.21.1 保持完整列表。**这是两子项目 lang 允许差异的唯一登记项**(已写入 AGENTS.md「语言文件同步规范」)。
- 修复效果牌「复制计数」范围与文案不一致:忍者立牌、魔法秘典与魔法箭袋的计数说明曾写作「仅伤害类效果牌」,而 `BaseEffectCardItem` 对**全部效果牌**(治疗/伤害/互动/专属牌)统一登记计数——现按实现为准,文案与手册统一为「复制计数范围为全部效果牌」,不再恢复已删除的 `countsForCopy()` 类型过滤(双版本一致)。
- 修复效果牌伤害/治疗结算中三处与描述不符:① **定向爆破**的范围追加伤害原为固定 5 点、未计入「效果牌伤害加成」(忍者立牌效果牌伤害增益/书签),现与主目标一致按 `5 + effectCardDamageBonus(attacker)` 结算,目标身上显示的伤害数字同步使用加成后的数值;② **奢华大餐**原先治疗 6 格内**所有**玩家,缺少友方/队伍过滤,现统一经 `EventTargetCollector.collectTeamPlayers`(已加入队伍时仅同队,未加入任何队伍时为全服在线玩家);③ **活体书页**的基础伤害按设计确认为 **2**(法伤 = 2 + 调查员已用页数),修正此前文档中的错误数值(双版本一致)。
- 修复立牌描述与实际效果不符的五处:① **占星师**被动「命运的指引」的获得者修正为**击杀者**(可能是占星师自己;非玩家击杀不发牌),3 星币仍归占星师;② **枪匠**的「破绽」在持续 2:00 内**始终有效**——该期限内目标的每一次攻击都会被闪避并触发一次反击(附件 `moses_dodge_counter_rewarded` / `moses_broken_attack_rewarded` 只用于限制「每段破绽的弱点识破层数 +1」,不再被当作闪避门槛;重新施加破绽时两个标记一并重置),释放条件同时改为与骰神赐福完全一致(近战武器 + 赐福目标判定,不再额外要求「普通敌对生物」);③ **吸血鬼**主动期间,**所有以血量条件决定是否生效的效果一律视为条件通过**——美工刀(生命值 ≥ 60%)、肾上腺素与磨刀石(生命值 ≤ 50%)、可口糖果(满血触发出牌数 +1)、磨刀石(生命值 > 1 时的不可击杀保护)均已接入;④ **上班族**被动「骰点为 6 时无视目标防御力」的**实现**修正:此前会把目标的**防御骰**一并抹掉,现按本模组「目标防御力」口径(与贯穿之铳同一公式 `2 + 护甲÷2 + 1.4×韧性`,其中的护甲已包含由防御力折算而来的部分)**只抹掉防御力整项**,保留目标的**防御骰**与**防御牌**加成(PvP),中英文案同步校正;⑤ **调查员**立牌描述中的占位符 `%s` 丢失导致显示异常,`sign.rin_passive` 已恢复为 `§e%s§7`(双版本一致)。
- 修复**手电筒-强光**「同一目标仅 +1 层」未严格成立:原实现按固定容量做记录满后不再发放淘汰,同一目标在记录被挤出后可以再次获得星光,与描述不符;现改为**严格的每目标一次**——已发放目标的 UUID 记于附件 `flashlight_granted_targets`(上限 256 个),记录满后不再发放、**不做淘汰**,卸下筹码或玩家死亡时清空(双版本一致)。
- 补充**王之力**与**狂暴**的效果描述:两张牌重复使用时**叠层并刷新时长**,时长取 `max(旧时长, 3:00)`,层数上限取配置 `max_effect_stacks`(默认 3);攻击力/受到伤害加成按层数结算(双版本一致)。
- 修复效果牌文案与冷却显示:`tooltip.astral_dice.card.effect_cooldown` 改为显示**实际冷却**(经 `ChargeManager.cooldownTicks` 计入充能 -20% 减免,如 30 秒 → 24 秒),不再直接显示配置基准值;并统一效果牌操作方式文案——可对他人使用的牌(奢华大餐/加急加快/狂暴)一律写「右键-自身使用,下蹲右键-对其他玩家使用」,仅能对他人使用的「你有我有」写「仅能对其他玩家使用(下蹲右键-对其他玩家使用)」;**蓄力**补注「须在赐福前放入卡牌栏」;**攻/防牌**手册的耐久消耗时点由「每轮赐福开始时」改为实际时点(攻击牌在触发赐福的那次攻击、防御牌在 PVP 骰战中被命中防御时);**奢华大餐**中文由「各恢复自身最大生命值」更正为「各恢复**使用者**最大生命值」(与代码 `user.getMaxHealth()*0.3` 及英文一致)(双版本中英一致)。
- 修复立牌文案三处:① **秘密侦探**主动与待命提示统一为「首次命中**符合骰神赐福触发条件**的目标」(与占星师/枪匠同口径);② **经商**主动补注「星光不足时不生效且不进入冷却」;③ **大侦探**主动的中文补上英文与手册已有的「需安装农夫乐事」(双版本中英一致)。另修正**护法立牌**英文 tooltip 的误译(`Dice Blessing damage +4` → `Attack +4`)。
- 修复文档/注释与实现的偏差并清理死代码:① 补齐「**护甲值只进代码、文案只写防御力**」的口径(此前只清了摩托头盔手册):**黑曜石骰子** tooltip「基础防御力 +3(护甲 +6)」→「基础防御力 +3」、**下界之星骰子** tooltip「攻击力 +2、防御力 +2(护甲 +4)」→「…防御力 +2」,连同同源的手册条目「黑曜石骰子」(3 点基础防御力(+6 护甲))与「下界之星骰子」(每提升 1 星级…(+4 护甲))一并清掉护甲括注;② 物品名「标记喷灌」更正为「标记喷罐」——早期「保留原名」的判断作废,现按最新裁定全量更正;③ 同步陈旧注释——狂暴(2:00→3:00)、岿然不动(1:00→3:00)、以毒攻毒(生命恢复 15 秒→30 秒)、魔法箭袋(「功能效果牌」→「全部效果牌均参与复制计数」)、`EffectCardPeriod`/`BaseEffectCardItem`(打满上限才进入冷却)、`ModItems` 筹码注释(拳击手套 +2/+4/+8、速度轮滑 +5%/+15%/+25%、摩托头盔防御力 +2/+4/+6)、`InvestigationEventUtil` 与 `AstralEventSystem` 的事件触发注释;④ **忍者立牌/魔法秘典**的「最后一张效果牌」记录改为**读回附件**取值(此前只写不读);⑤ 删除**骇客立牌无敌**死代码(`INVULNERABLE_TICKS` 与 `nancy_lu_invulnerable_until` 从无授予点),1.21.1 侧同时删除完全无调用的 `damage_effect_bonus` 死键(1.20.1 因该键在同步协议内而保留);⑥ **养精蓄锐**改为死亡清零(双版本一致);⑦ **下界之星骰子** tooltip 删除青色「可装备筹码数量 §e+1§b(T4:0★4/1★5/2★6/3★7)」**整行**——该行只是重复 T4 骰子自身的筹码数,无需额外说明(lang 键 `nether_star_dice_chip` 与其发出点一并删除,四份 lang 键集仍完全一致)。
- 补全骰子铁砧升星白名单并修正 T4 tooltip:升星白名单由 6 种扩为**全部 13 种骰子**(此前黑曜石/下界岩/诡异/紫晶/绯红/末影/下界之星有升星提示却无法升星);**下界之星骰子**(T4)不再显示「星级费用行」(其卡牌栏与费用上限恒为最高档、不随星级变化,原显示会自相矛盾);**活体书页**补齐专属绑定——发放时绑定获得者,首次使用时对未绑定副本兜底绑定(指令/创造栏取出的副本不再人人可用)(双版本一致)。
- 修复磨刀石筹码受伤上限钳制的负值缺陷:汲取(`papara_bite`)期间「不可击杀」保护会无条件激活,此时上限取自「剩余生命值 - 1」;当生命值 ≤ 1(如被压到 0.5 点)时该值为负,`reduced = cap` 会把受到的伤害改写为负值(等效于受伤回血/异常)。现改为 `Math.max(0, 生命值 - 1)`,下限为 0(双版本一致)。
- 骇客立牌三项修复:① **清除过时「免疫任何攻击伤害」残留**——死亡清理中的 `player.setInvulnerable(false)` 会强制解除任何来源(其他模组/指令)授予的无敌,已删除;② **被动「网络防火墙」免疫末影珍珠摔落伤害改为在伤害判定最前置处取消**(1.21.1 `LivingIncomingDamageEvent`、1.20.1 `LivingAttackEvent` + `setCanceled(true)`,取代原先只把伤害改成 0 的做法):旧实现下 `LivingEntity.hurt` 仍会走完流程,`ServerPlayer.indicateDamage` 照常发送 `ClientboundHurtAnimationPacket`(红屏/屏幕震动)并播放受伤音效,现在 `hurt` 直接返回 false,无任何受伤反馈;③ **主动「远程侵入」改为真正的完全隐身**:隐身效果实例 `visible=false`(不再冒药水粒子),并由客户端订阅 `RenderPlayerEvent.Pre`/`RenderHandEvent` 抑制自身盔甲/手持/Curios 装饰渲染(原版隐身只隐藏本体,渲染层不检查 `isInvisible()`);`nancy_lu_hidden_until` 增加客户端同步以驱动该抑制(双版本一致;旁观者视角的隐藏不在本批范围内)。
- 消除「层数递减类」效果在客户端 HUD 的「即将到期」闪烁:原版 `Gui#renderEffects` 对剩余时长 ≤ 200 tick(10 秒)的效果按 `MobEffectInstance#endsWithin(200)` 计算图标 alpha 脉冲(背景不受影响;物品栏效果面板本身无此逻辑),而治愈/标记/赋能这类**以层数递减为机制**的效果在每周期末段必然落入该窗口,表现为「层数还在却一直闪」。现新增客户端 mixin `mixin/client/GuiMixin`(注入 `Gui#renderEffects` 内的 `endsWithin` 调用),对治愈/标记/弱点识破/赋能四类效果直接返回 false——**层数 > 0 期间图标恒定不闪烁,归零时正常消失**;其余效果(原版与其他模组)一律委托原逻辑,零影响。效果的实例时长/层数上限/递减间隔/面板倒计时语义均未改动(双版本一致)。
- 修复闪避只把伤害归零、无法阻止攻击命中后附加效果的问题(如空手尸壳命中后施加的饥饿):枪匠「破绽」闪避与肾上腺素-高效的 20%% 闪避原先写在伤害阶段(`LivingDamageEvent.Pre`/`LivingDamageEvent`)只把伤害改成 0,`LivingEntity.hurt` 仍返回 true,攻击方 `Mob#doHurtTarget` 的命中后附加效果照常施加;现改为在**伤害判定最前置处取消**(1.21.1 `LivingIncomingDamageEvent`、1.20.1 `LivingAttackEvent` + `setCanceled(true)`),使 `hurt` 直接返回 false——附加效果不再施加,且不再产生受伤反馈(无 `hurtTime`、无受击动画包、无受伤音效)。闪避概率(20%%)、触发条件(生命值 ≤50%% 或汲取期间、佩戴对应筹码)、枪匠判定与全部文案均未改动;原先由伤害阶段派发的受击联动(史莱姆立牌 `onHurt`、缓冲盾牌)在取消路径上**显式补发一次**,保持「被闪避的那一击仍算受击」的既有语义;1.20.1 侧另补 `isImmuneToDamage` 复刻 `hurt` 的创造无敌/无敌/濒死短路,保证双版本判定对等(双版本一致)。
- 修复枪匠「破绽」反击的异常递归(双方均带破绽时会互相反击、无上界递归至栈溢出):原实现用单个静态布尔 `counterProcessing` 作重入守卫,但破绽闪避入口(`onMosesBrokenDodge`)与肾上腺素闪避入口从不读取该守卫,且 `injectCounterDamage` 只守卫「注入」而把伤害计算(`computeCounterDamage`,其中绯红骰掷出 1 会自伤)留在守卫之外;嵌套时内层 `finally` 还会提前清零守卫(而它是 static 全局,残留会让全服跳过骰战结算)。现改为**结构化拒绝再入**:守卫改为深度计数 `counterDepth` + `isInCounterChain()`,`injectCounterDamage` 自身在链内直接返回(计算与注入整体入链),并让破绽闪避/嘲讽反击/肾上腺素闪避/骰战结算四个可达入口一律先判定;反击链内的伤害不再参与破绽/闪避/反击判定(反击不可被闪避、也不再反噬)。深度计数 + `try/finally` 保证嵌套时只减不置零、异常与提前 `return` 都会复位,守卫不会卡死(双版本一致)。
- 活体书页出牌数口径改为**累计式**:此前活体书页只以「效果存在即 +1」的开关式提供出牌数,导致全局出牌数上限最多只能到 7(再加忍者立牌主动自身 +1 也只到 8),封顶 9 因此无法被触发、忍者主动「已达封顶则不释放」的分支成为死代码。现改为**每次使用在本周期内累计 +1**(附件 `living_page_cycle_bonus`,随周期归零清除、已同步到客户端以驱动 HUD 上限显示);命运的指引仍为覆盖式 +1(不累计)、可口糖果与探天卫星仍为触发式(每周期一次 / 每 1:00 一次)、大背包与忍术飞镖仍为固定 +1、忍者主动仍为每周期一次。封顶 9 依旧对全部来源与全部立牌**一律生效(这是全局限制,不是忍者专属上限)**:「手牌足够多就能连续出牌、最终由封顶 9 拦住」由此成立;活体书页的叠层(法伤 = 2 + 调查员已用页数,无上限)与本周期出牌数加成是两个互不相干的计数(双版本一致)。
### 工程
- 测试环境集成 JEI 便于配方查验(forge-1.20.1 15.56.0.205 / neoforge-1.21.1 19.39.0.372);1.20.1 dev 的整合包模组改为 curse maven modImplementation 依赖,修复 dev 环境无法加载生产 mixin 模组的问题。
- 1.20.1 引入 Mixin Booster 并改为强依赖(`mixinbooster` 0.1.3):运行时以 Sponge Mixin 接管 mixin 执行并自动处理 Mojmap→SRG 重映射,移除 MDG LegacyForge 的 `mixin` 扩展/refmap/注解处理器(村民交易 mixin 不再需要构建期 refmap)。
- 将 1.21.1 的新增骰子(黑曜石/下界岩/诡异/绯红/紫晶/末影/下界之星)、创造栏排序、tooltip 染色与末影骰子瞬移等改动同步移植到 forge-1.20.1;1.20.1 的下界岩猪灵中立 `PiglinAiMixin` 沿用 Mixin Booster / Sponge Mixin 规范(与 neoforge/fabric 一致),未使用 Forge 原生或其他第三方 Mixin API(1.20.1 同步)。
- 测试环境集成 ModernFix:1.21.1 从整合包复制 `modernfix-neoforge-5.27.24+mc1.21.1.jar` 到 `run/1.21.1/mods`(`install_test_mods`（旧安装脚本）);1.20.1 经 build.gradle `modImplementation "maven.modrinth:modernfix:OvpPdk44"` 注入 dev run classpath。两版 launch 验证改为识别 ModernFix 的 `Total time to load game and open world was` 加载完成日志(基础等待 30s,未出现则每 15s 再检测)。
- 构建默认自动推送整合包:双版本 `gradlew build` 现在会同时推送 run/mods、根目录 build/libs 与各自整合包 mods 目录(原需 `-PdeployToPack`,现默认触发;该参数保留兼容;pack 根不存在仍自动跳过)。⚠️ **整合包推送改白名单(2026-09-12,同日由黑名单改为白名单):`pushToGame` 由当前 git 分支对 `packPushBranches = ['multi-1.20.1-1.21.1']`(仅发布线)判定** —— 只有发布线放行,其余分支(含 DSH/WorkBuddy 自动创建的 `wt/*` worktree 分支)仅打印一行日志后跳过、不算失败;传 `-PdeployToPack` / `-PpackPush` 可强制恢复(手动出包用)。理由:整合包是需要「成对匹配」的环境 —— 前置库 jar 与本模组 jar 必须版本互配(本模组在编译期锁定库版本,`mods.toml` 又声明了库版本区间),而开发分支上两者各自演进,自动推送会把不匹配的组合灌进测试包,表现为启动期 `NoClassDefFoundError` 或「缺失必需前置」。分支在**执行期**读 `.git/HEAD` 判定(不在配置期求值,故对 configuration-cache 友好、切分支立即生效),并兼容两种形态:普通仓库 `.git` 是目录,worktree 下 `.git` 是**文件**(内容 `gitdir: <path>`)。无法确定分支时(detached HEAD、无 `.git`,如 CI)同样跳过,取安全侧。强制推送时该任务还会读整合包内的 `starengine_lib-*.jar` 与 `starengine_lib_version` 比对,不一致或缺失则告警(仅告警,不阻断构建)。
- 帕秋莉手册补全:此前新增的 11 个筹码(6 充能/1 治愈/4 泛用)全部补入《恋的规则书》图鉴,并新增「充能类筹码」章节(`chips_charge`,父级「筹码」,排序在标记类与泛用之间,`chips_other` 顺延);补全后 55 个筹码均有手册条目(双版本一致)。
- 修复 CI 分支过滤器指向已废弃分支名:`.github/workflows/build.yml` 仍监听带斜杠的旧名 `multi-1.20.1/1.21.1`,导致往当前工作分支 `multi-1.20.1-1.21.1` 推送不触发 CI(lang 同步检查与双版本构建守门失效);现改为无斜杠的新分支名。
- 事件优先级整理:末影骰子的雨中/水下伤害放大提升为 `HIGH`、狂暴与虚弱印记的伤害加成由 `LOWEST` 调整为 `LOW`,使三者均先于 `ChipDamageHandler`(安全气囊/磨刀石,`LOWEST`)执行;安全气囊因此恒按最终伤害判定致命性,保命优先级稳定高于不死图腾与末影骰子(双版本一致)。
- 新增 tooltip 统一染色规则(权威副本为 `ModTooltipHandler` 类头 javadoc,可读版见 `docs/tooltip-color-rules.md`):① 所有**非时间**数值连同其前后符号统一染黄 `§e`(如 `§e+50%%§7`、`§e×2§7`);② 时间数值统一染蓝 `§9`,覆盖 `M:SS` 与 `N 秒`/`Ns` 两种写法(含 `0:00` 与 `0 秒`);③ 形如「<效果名> (<效果时间>)」的条目整段染蓝(如 `§9黑暗(3秒)§7`、`§9Burst(2:00)§7`);优先级上规则 3 > 规则 2 > 规则 1,负面数值保留红 `§c`、重置码 `§r`、按键提示 `§f` 与行内语义色(攻击牌品阶色等)按既有约定保留;并新增只读审计脚本 `scripts/audit/tooltip_color_audit.py`(位置感知,检查 R1 数值未黄 / R2 时间未蓝 / R3 效果条目未整段同色 / R1b 符号外置),双版本语言文件与硬编码 tooltip 全量按规则处理完毕后审计 0 违规（双版本一致）。
- 新增前置库模组 **StarEngine Lib**（`starengine_lib`，独立仓库，现托管于 <https://github.com/merlin-kitsune/starengine_lib>），将 1.20.1 与 1.21.1 可共同引用的 **34 个共享单元**（18 个效果类、`AstralEventType`/`EventContext`/`EventEffect`/`EventTargetCollector` 事件框架、`TargetSelectionAction`/`TargetSelectionRegistry`/`TargetType` 目标选择框架、`SignActiveTriggeredEvent`、`AmethystDiceHandler`、`BossEntityUtil`、`ClientDamageNumbers`、`GameplayConstants` 等）下沉至该库，为后续 Astral Dice Extra（星之骰戏：扩展）模组复用铺路；库**不注册任何注册表条目**（物品/效果/附件/数据组件/能力全部留在本模组），因此搬迁不改变任何 `ResourceLocation` 归属，不破坏存档与数据包（双版本一致）。
- 库工程形态：独立 Gradle 单仓，`common/src/main/java` 为共享**源码目录**（非 Gradle 子项目），由 `neoforge-1.21.1`（Java 21 · Mojmap · ModDevGradle 2.0.141）与 `forge-1.20.1`（Java 17 · reobf SRG · ModDevGradle Legacy 2.0.144）各编译一次；`common` 源码禁用 Java 21 独有语法，由 Java 17 侧编译同一份源码强制保证（双版本一致）。
- 加载器差异以 shim 收敛：`platform/LoaderEvent`（abstract，两侧分别 extends NeoForge / Forge 的 `Event`）与 `platform/LoaderTags`（`c:bosses` tag，两侧取自各自的 `Tags` 类）各平台一份，共享的 `SignActiveTriggeredEvent` / `BossEntityUtil` 只引用 shim，消除原先的加载器命名空间分歧（双版本一致）。
- 配置解耦，且配置**不**进库：共享的 `GameplayConstants` 不再直接读取加载器专有的配置（`ModConfigSpec` / `ForgeConfigSpec` 不通用，无法下沉）。库内只提供平台无关的值快照 `GameplayConfigValues`（record）与 `GameplayConstants.applyConfig(...)`；**配置项定义、TOML 读写与配置 GUI 全部留在本模组** `config/ModCommonConfig`（neoforge 用 `ModConfigSpec`、forge 用 `ForgeConfigSpec`），`AstralDiceMod` 在 `FMLCommonSetupEvent` 里把 `ModCommonConfig.snapshot()` 推给 `applyConfig(...)`。**配置文件仍为 `config/astral_dice-common.toml`（TOML，扁平 snake_case）**，`CONFIG_VERSION` 旧配置自动备份逻辑保持不变。可配置项收敛为 6 项（赠送规则书 / 三个事件作用队伍开关 / actionbar 两个时长），其余玩法数值（星光上限、标记上限、效果牌公共冷却、功能效果牌叠层上限、手持风扇-大范围，以及事件作用范围与女仆开关）一律回归 `GameplayConstants` 常量；库版本随之升至 `1.0.0-SNAPSHOT.3`，两侧消费方 `gradle.properties` / `mods.toml` 同步（双版本一致）。
- **`starengine_lib` 的 Java 包名由 `com.merlinkitsune.starengine` 改为 `com.merlinkitsune.starenginelib`，Maven `groupId` 随之迁移。** 本模组对库的全部引用均已改写 —— 共 **151 个 Java 文件、312 处**（另含两侧 `gradle.properties` 各 1 处坐标）：`import` 语句、行内使用的全限定名（如 `com.merlinkitsune.starengine.event.SignActiveTriggeredEvent`）与 javadoc `{@link}` 目标，覆盖两个平台目录（`forge-1.20.1` 93 个文件，`neoforge-1.21.1` 58 个）。两侧 `gradle.properties` 已换用新坐标（`starengine_lib_group=com.merlinkitsune.starenginelib`）并锁定 `starengine_lib_version=1.0.0-SNAPSHOT.2`。**mod id `starengine_lib`、显示名 `StarEngine Lib` 与全部 `StarEngine*` 类名保持不变**，故 `mods.toml` 的前置 id、整合包文件名与所有语言键均不受影响，迁移的只是类名。替换按字面量、字节级执行（`starengine(?![A-Za-z0-9_])`，大小写敏感，保留原行尾），故 `starengine_lib` / `starenginelib` / `StarEngine` 均不可能被命中，diff 无行尾噪音 —— 151 个文件，每处改动恰一行。因此旧库 jar 与本构建**在同一 `modId` 上二进制不兼容**，这正是必须抬高区间下界的原因（见下一条）。
- **`starengine_lib` 的版本区间下界必须写 `1.0.0-SNAPSHOT`，不能写 `1.0`；现已进一步收紧到 `1.0.0-SNAPSHOT.3`。** 按 Maven `ComparableVersion` 语义 `1.0.0-SNAPSHOT.1 < 1.0`（预发布限定符排在正式版本之前），因此原先的 `versionRange="[1.0,2.0)"` 匹配不到任何 `1.0.0-SNAPSHOT.x`，游戏会以「缺失/不满足必需前置」直接拒绝启动。已用 `maven-artifact` 3.8.5 实测（两侧加载器均经 `MavenVersionAdapter.createFromVersionSpec` → `VersionRange.createFromVersionSpec` 解析依赖区间）：`[1.0,2.0)` 拒绝 `1.0.0-SNAPSHOT.1`，而 `[1.0.0-SNAPSHOT,2.0)` 连同 `1.0.0` / `1.1.0` 一并接受。包名重构后又收紧一档：`[1.0.0-SNAPSHOT,2.0)` 同时匹配**改名前**的 `.1` jar（同为 `starengine_lib` 但包名是旧的），一份残留在 `mavenLocal` 的旧 jar 会被静默解析、运行期再以 `NoClassDefFoundError` 崩溃；`[1.0.0-SNAPSHOT.2,2.0)` 拒绝 `.1`，同时仍接受 `.2` / `.3` / `.10` / `1.0.0` / `1.1.0`，且 `.10` 按数值而非字典序比较。两侧 `mods.toml` 现均声明 `versionRange="[1.0.0-SNAPSHOT.3,2.0)"`，两侧 `gradle.properties` 均锁定 `starengine_lib_version=1.0.0-SNAPSHOT.3`。再收紧一档的原因同前：`.2` 库 jar 与本模组 `modId` 相同、版本号只差 patch 段，却带已删除的 `StarEngineConfigs` 等类，会被宽松区间静默放行后在编译期报「找不到符号」。
- 消费方接入前置库：两侧 `build.gradle` 增加 `mavenLocal()` 与库依赖（neoforge 用 `implementation` —— NeoForge 编译与生产同为 Mojmap、无需重映射，`net.neoforged.moddev` 亦不提供 `modImplementation`；forge 1.20.1 用 `modImplementation`，由 MDG legacyforge 把生产 SRG jar 重映射为 dev Mojmap 命名），两侧 `mods.toml` 声明 `starengine_lib` 为必需前置（`type="required"` / `mandatory=true`，`versionRange="[1.0.0-SNAPSHOT.3,2.0)"`、`ordering="AFTER"`）。
- 库的 `gradlew build` 默认把自身 jar 推送到两个整合包 mods 目录（forge 推 reobf SRG jar、neoforge 推普通 jar），与本模组既有的「build 即部署」约定一致 —— 否则整合包会因缺失必需前置直接拒绝启动。⚠️ **自 2026-09-12 起，库侧在开发分支上也一并停推** —— 库侧黑名单为其 `main`，与本模组侧的白名单(非发布线一律不自动推送)成对，故 2.0.0/前置库这条线**不**自动推整合包，把整合包冻结在最后一个匹配的版本组合上，而不是被单侧覆盖。`-PpackPush` / `-PdeployToPack` 仍可强制手动推送；使用时应把库 jar 与本模组 jar 成对推送。
- **CI 改为先构建前置库再构建本模组**：库仅在 `mavenLocal` 发布，全新 `ubuntu-latest` 检出无法解析 `com.merlinkitsune.starenginelib:starengine_lib-*`，`./gradlew build` 会断在依赖解析。`.github/workflows/build.yml` 现在先 checkout `merlin-kitsune/starengine_lib@main` 到 `.ci/starengine_lib`（已加入 `.gitignore`），在其目录内执行 `./gradlew publishToMavenLocal`，再构建本模组；两仓库版本号必须严格对齐，工作流中 `ref` 固定为 `main`。库侧同样补齐了与本模组一致的 CI/Release 流水线（双 JDK 构建、产物上传、`main` 正式版推送自动打 tag、tag 推送自动发 GitHub Release，附件为两个平台 jar）。
- 打 tag 规则增加预发布/快照守卫：两仓库 `build.yml` 的自动打 tag 步骤在版本号含 `-` 时直接退出。此前 `mod_version=2.0.0-SNAPSHOT.5` 会在 push `main` 时被截成 `2.0.0` 并自动打成正式 tag。本模组版本号升至 `2.0.0-SNAPSHOT.5`，库版本号改为 `1.0.0-SNAPSHOT.3`（双版本一致）。
- 新增两条回归用例与配套探针命令:定向爆破 AOE 口径守卫(`DIRECTIONAL-BLAST-AOE`,断言「自身 5 点 + 效果牌伤害加成」不被其它伤害牌污染)与绿宝石骰子交易(`EMERALD-DICE-TRADE`,断言客户端载荷为星币且成交后重发报价);探针新增 `blastbonus`/`emeraldtrade`/`tradeclose` 三条命令(改探针后必须冷启动)。
- 1.20.1 引入 Mixin Booster 并改为强依赖(`mixinbooster` 0.1.3):运行时以 Sponge Mixin 接管 mixin 执行并自动处理 Mojmap→SRG 重映射,不再需要 refmap 与注解处理器(村民交易 mixin 不再需要构建期 refmap);同时**补齐 Mixin 配置发现**——已核实 Forge 1.20.1 的 FML 47.4.10 对 Mixin 零集成(fmlloader/fmlcore 全文无 mixin 处理),mods.toml 的 `[[mixins]] config=` 在 1.20.1 被完全忽略,故开发环境经 `mixin { config 'astral_dice.mixins.json' }` 注入 ModLauncher 的 `--mixin.config`,生产 jar 由所有 `Jar` 任务写入 `MixinConfigs` 清单属性(已核验产物 `META-INF/MANIFEST.MF` 含 `MixinConfigs: astral_dice.mixins.json`);两条通道缺一,物品栏效果角标、村民交易、猪灵 AI 等 Mixin 会全部静默失效。
  > ⚠️ **本条的两处判断已被 1.2.1 更正**:① 「Booster 自动处理 Mojmap→SRG 重映射、**不再需要 refmap**」**不成立**——Booster 只重映射**字节码引用**、**不翻译注解里的方法选择器**,生产 reobf jar 因此启动即 FATAL(`No refMap loaded`);② 此处的「强依赖」当时并未落成硬门槛,缺 Booster 时本模组**不报任何错、全部 Mixin 静默失效**。1.2.1 已恢复 refmap 与注解处理器,并把 Booster 明确为 1.20.1 硬前置(`mandatory=true` + `versionRange="[0.1.3,)"`),详见 1.2.1 的「状态、存档与同步」。
- 新增 tooltip 统一染色规则(非时间数值连同其前后符号染黄 `§e`;时间数值染蓝 `§9`,覆盖 `M:SS` 与 `N 秒`/`Ns` 两种写法;形如「<效果名> (<效果时间>)」的条目整段染蓝;**规则 0:行内回落码必须等于本行底色码,`§r`/`§7` 都不是「恢复本行底色」**;**规则 4:值内含 `%%` 的文案必须走 `tt()`**;负面数值保留红 `§c`、按键提示 `§f` 与行内语义色保留;优先级 例外 > 规则 3 > 规则 2 > 规则 1),双版本语言文件与硬编码 tooltip 已全量按规则处理完毕;规则 0/4 已并入审计脚本(审计脚本与用法见 `scripts/test/TESTING-SPEC.md` §9)。
- 补全 Bountiful「赏金板」联动数据(1.2.0 新增物品此前整体遗漏同步):`astral_objs` 需求池新增 7 条(玻璃/下界岩/绿宝石/黑曜石/诡异/紫晶骰子、袋装星币),`astral_rews` 奖励池新增 24 条(上述 7 条 + 枪匠/肉弹战车立牌 + 以毒攻毒效果牌 + 13 个新增筹码),补全后 objs 13 条 / rews 92 条;入池判定按规则闭集化(**传奇品质的骰子、筹码、立牌一律不进池**,货币与卡牌例外),价值按骰子阶层与物品品质落在既有价值带内(校验脚本见 `scripts/test/TESTING-SPEC.md` §9)(双版本一致)。；**同时修复悬赏令无名**:Bountiful 用 lang 键 `bountiful.decree.<id>.name` 取悬赏令名(本体自带 16 个悬赏令都如此),而我们 4 个 lang 文件里**一个 `bountiful.decree.*` 键都没有**,于是我们的悬赏令(`astral`)取不到名、落到兜底 `bountiful.decree.invalid`(Invalid Decree);已补 `bountiful.decree.astral.name`(zh「星愿悬赏」/ en "Astral Bounties"),键集仍四方一致。该悬赏令**不绑定职业（全局）**——decree JSON 刻意不写 `linkedProfessions`,与 Bountiful 8.0.0 内置的唯一全局悬赏令 `inventor.json` 同形(内置 12 个中 11 个绑职业、仅该条不绑);即「任何赏金板都可能提供它」,请勿把缺字段当成遗漏去补。
- 清理失效内容与测试残留(全部为静态不可达内容,行为无变化,双版本一致):① 事件系统失效链路——事件类型注册表与触发入口(`AstralEvents`/`AstralEventType`/`EventContext`/`EventEffect`/`AstralEventSystem.trigger`)、护甲惩罚处理器与附件 `armor_penalty_end` 及其空转 tick 调用(**在用的「事件后置钩子」原样保留**:大侦探 +3 星币 / 调查员活体书页);② 未被任何代码引用的女仆目标收集链路(`EventTargetCollector.collectTargets`/`collectMaids`/`isMaidOwnedBy`);③ 3 个无引用语言键(`event.astral_dice.random_buff`/`reduce_armor`、`msg.astral_dice.event_triggered`);④ 测试/调试残留——GameTest 类 `SignSkillTests` 与其结构 NBT、`gameTestServer` 运行配置与 GameTest 命名空间系统属性、孤儿二进制 `lib/junit-platform-console-standalone-6.1.2.jar`(全 build 文件零引用);⑤ 仓库描述文件校正——README 的版本号/立牌数/卡牌栏与流派描述更新为 1.2.0 实际值,`neoforge.mods.toml` 去除重复的 curios 依赖声明。
- 清理筹码相关死代码与陈旧描述(行为无变化,双版本一致):① `AdvancedPeripheralsChipItem.BLESSING_CONSUME` 原为声明后零引用的死常量,现接入 `ChargeManager.consume(player, BLESSING_CONSUME)` 使其成为唯一来源;② 缓冲盾牌的注释写「每分钟一次」(实际常量 300 tick = 15 秒),`DiceCombatEvents` 与 `ModItems` 两处注释更正为「每 15 秒一次」;③ `BaseChipItem` javadoc 引用的 `CurioSlotUtil#onChipUnequip` 并不存在,更正为「子类覆写 `onChipUnequip` 自行清理」;④ AGENTS.md 筹码表数值校正(拳击手套 +1/+3/+5 → +2/+4/+8、速度轮滑 +5%/+10%/+20% → +5%/+15%/+25%、摩托头盔护甲 +2/+4/+8 → +2/+4/+6),删除已不存在的 `countsForCopy()` 过滤描述,并补充「攻击/防御修饰器仅在骰神赐福骰战生效」的通用说明。
- 工程:AGENTS.md 补充与校正全局约定——①「防御力」文案口径(面向玩家一律写防御力并保持设计数值,护甲值只在代码层按 1 防御力 = 2 护甲值换算);② 百分比计算的「下限为 1」策略(按比例算出的产出/伤害截断后不足 1 时一律按 1 计);③ 需指定目标的三个立牌(占星师/秘密侦探/枪匠)的释放触发条件与骰神赐福完全一致;④「破绽」在 2:00 内始终有效,奖励标记不得拦截闪避/反击;⑤ 复制计数范围为全部效果牌;⑥ 出牌数固定封顶 9 且优先级最高、出牌数打满后才进入冷却;⑦ 立牌技能表按最新实现校正(看板/占星师/枪匠/吸血鬼/调查员/上班族),并补充 1.20.1 复仇之戟文案差异为唯一登记项的说明。
- 工程:AGENTS.md 补充本批口径——①「攻击时」一律指触发骰神赐福的规则,效果伤害写「使用远程/魔法伤害」;② 可对他人使用的效果牌操作文案统一句式;③ 移动距离类来源(扫地机 300 米/能量回收器 150 米)按三维位移统计;④ 效果牌冷却 tooltip 必须显示实际值(含充能减免);⑤ 嘲讽只对敌对生物生效;⑥ 死亡清理定案(养精蓄锐清零、骇客无敌死代码删除、其余冷却类维持现状);⑦ `damage_effect_bonus` 死键的「1.21.1 删除、1.20.1 保留」已登记为允许的实现差异;⑧ 物品名以「标记喷罐」为正确写法(「标记喷灌」为错别字)。
- 测试列表精简:移除 BUG1–BUG5(骰神赐福 HUD / 赋能递减 / 效果角标 Mixin / Oculus 雷击渲染 / 电磁炮延迟与冷却)的全部判定内容——删除 10 个用例文件与运行态判定残留 `cases/.mt_run_state.json`、`cases/.mt_active_run`;TESTING-SPEC 移除 §8 中这五项的用例行与判定说明、把 §7 以 `BUG5-RAILGUN-DELAY-CD` 为模板的示例改写为现存用例(`KOMACHI-EXTRA-PLAY`)、删除已失效的「最近一次全量结果」结论句;并清理 KubeJS 探针中仅服务这五项的 13 条命令(`status`/`setup`/`railtest`/`cdguard`/`charge`/`empower`/`empowerclear`/`blessingclear`/`decayinterval`/`decaydue`/`boltvis`/`watch`/`hud`)及其级联辅助机件(探针双版本各 −465 行)——`attack`(近战命中)因被新用例 `NANCY-LU-CLOAK` 复用而保留。历史报告 `scripts/test/reports/2026*` 保留作证据存档,不再复跑(双版本一致)。
- 新增「版本互通门槛(Version Gate)」长期规则(见 AGENTS.md):客户端与服务端只有 `mod_version` 的**二号位(major.minor)相同**时才允许互联——`1.2.x` ↔ `1.2.y` 放行,`1.1.x` ↔ `1.2.0` 拒绝;判据**自动从工程版本号派生、禁止硬编码**,升级二号位(1.2→1.3)无需改任何代码。判据链:`gradle.properties` 的 `mod_version` →(构建期 `generateModMetadata` 展开模板 `src/main/templates/astral_dice_version.properties`)→ 资源 `astral_dice_version.properties`(随 jar 发布)→(运行期 `network/VersionGate.majorMinor()`)→ 互通号(`1.2.0+neoforge_1.21.1`/`1.2.0+forge_1.20.1` → `1.2`;`1.1.3` → `1.1`)。实现按各平台原生机制:①`neoforge-1.21.1` 把互通号作为载荷注册器的网络版本号(`RegisterPayloadHandlersEvent#registrar(String)`;NeoForge 在**配置阶段**逐通道用 `String.equals` 比较,不等即下发 `ModdedNetworkSetupFailedPayload` 并断开连接);②`forge-1.20.1` 把互通号作为 `SimpleChannel` 的通道协议版本号(`clientAcceptedVersions`/`serverAcceptedVersions` 均为 `VersionGate::accepts`;FML **登录握手**交换通道版本后两端各自校验,不匹配即断开),并以 `IExtensionPoint.DisplayTest`(`ModLoadingContext#registerDisplayTest`)用同一判据取代 Forge 默认的 `MATCH_VERSION`——后者要求**完整版本号**完全相同,比本规则更严,会把 `1.2.0` ↔ `1.2.1` 这类同二号位组合误标为不兼容。拒绝时的用户可见表现:1.20.1 显示 Forge「模组不匹配」屏幕(模组名 + 「你拥有 / 服务端拥有」两端完整版本号 + 「安装与服务端相同版本的这些模组」提示);1.21.1 显示 NeoForge「连接已丢失」模组版本不匹配屏幕(通道名 + 失配原因,原因中含两端互通号)。单机/开发环境不受影响(内嵌服务端与客户端同一构建,互通号必然相同)(双版本一致)。
- **新增 NeoForge 21.1.x 上游 BUG 的可选补丁(不会导致启动失败)**:NeoForge 21.1.235 的 `LivingEntity#hurt` 在「伤害事件被取消」的分支直接 `return false` 而**不把 `DamageContainer` 出栈**,每次取消都在 `damageContainers` 上永久残留一层(本模组三处取消点都命中该路径:骇客「网络防火墙」末影珍珠免疫、枪匠破绽闪避、肾上腺素-高效闪避);上游修复(把 `pop` 补进取消分支)至今**未 backport 到任何 21.x**。新增独立 mixin 配置 `astral_dice.neoforge_fixes.mixins.json`(**`required: false` + `injectors.defaultRequire: 0` + 注入器 `require = 0`**),注入 `hurt` 的 HEAD/RETURN **把栈深恢复为进入时的深度**而非盲目 `pop`——将来上游 backport 后本补丁自动退化为 0 次 `pop`,**不会重复弹栈、不会 `EmptyStackException`、不会 `MixinApplyError` 导致启动失败**(三种未来情形均按运行时 Mixin 与 FML 源码逐条核验);补丁首次生效会在 `logs/latest.log` 打印一行 `[astral_dice/neoforge_fixes] …` 存活日志,便于日后确认它是否仍在工作(配置为 `required: false` 的代价是:上游将来重构时补丁会**静默失效**,该日志缺席即是失效信号)。语义由纯 Java 测试覆盖(`tools/run_mixin_stack_sanitizer_test.py`,10/10)。⚠️ **已修复(2026-09-13 游戏内实测)**:该补丁最初的辅助类 `NeoForgeFixesLog`/`DamageStackSanitizer` 被放在 mixin 配置声明的包 `...mixin.fixes` 内,而 Mixin 会**拒绝正常加载声明包下的非 mixin 类**(`IllegalClassLoadError: ... is in a defined mixin package`),导致**第一次真实 `hurt` 就崩服务端/客户端**(实测:`Player#attack` → `Zombie#hurt` → `LivingEntity#hurt` → 注入的 `recordDamageContainerDepth` 触发类加载即崩,`crash-reports/crash-*-server.txt`);已把两个辅助类迁到普通包 `com.merlinkitsune.astral_dice.fixes`,mixin 包内只保留真正的 `@Mixin`(`LivingEntityDamageContainerMixin`),纯 Java 测试仍 10/10。**仅 1.21.1 侧**:1.20.1 无 `DamageContainer` 伤害管线(平台差异)。

## 1.1.3

### 新内容

- 骰神赐福期间,骰子卡牌界面禁止插入/移除卡牌(服务端权威 clicked/quickMoveStack 拦截 + 客户端同步拦截),界面顶部显示红色提醒文字(双版本)。
- 效果牌复制/返还覆盖全部效果牌(忍者立牌/魔法秘典/魔法箭袋不再有排除项;含治疗/伤害/专属牌,专属牌复制后绑定获得者)(双版本)。
- 帕秋莉手册:1.21.1 原有;1.20.1 新增移植(109 个页面 + 175×2 条 guide key,新增 Patchouli 1.20.1-85-forge 依赖,整合包补装 Patchouli;4 处联动文案按 1.20.1 改写为「神秘遗物」)。
- 手册分类图标:基本介绍=头号玩家立牌、材料=星币、卡牌=攻击-特大(双版本)。

### 已修复BUG

- **1.20.1 手册移植补全**:此前仅复制了手册页面(assets)而缺失书籍定义(book.json)、合成配方、创造栏书籍物品与书籍模型,导致手册物品丢失、全部页面文本(含联动文本)不可用;已补全(配方按 1.20.1 NBT 格式适配)并重新发布。
- 效果移除拦截误伤本模组主动移除:新增内部移除通道(ModEffectRemoval),「待命」/计数/治愈等效果不再永久残留(双版本)。
- 以毒攻毒移除效果时遍历实时视图导致 ConcurrentModificationException(服务端 tick 崩溃风险):改为快照迭代(双版本)。
- 效果牌复制/返还映射缺失导致错发「王之力」:统一为 BaseEffectCardItem.cardByTypeId 单一映射,补齐以毒攻毒/活体书页等全部效果牌(双版本)。
- 随机卡牌池不一致:ALL 补齐以毒攻毒、BATTLE 按定义含防御牌(双版本)。
- 帕鲁南(经商)立牌手持右键可绕过冷却/等待并意外触发主动:右键行为统一为仅装备或替换装备,主动技能统一由快捷键/立牌栏触发(双版本)。
- FTB Teams UUID 成员分支永不入队:与 OPAC 分支对齐修复(双版本)。
- 顺劈/定向爆破等 AOE 波及目标二次进入骰战结算:改为跳过(1.21.1 标志位 / 1.20.1 dice_damage 源判定)(双版本)。
- 骇客立牌卸载误清公共无敌/隐身,且 onCurioTick 隐身到期判断恒真(默认附件 0)每 tick 误删其他来源隐身:仅清除自身授予的状态(双版本)。
- 标记携带的发光与标记同寿命(牛奶/effect clear 不再单独清除),且不再显示 HUD 效果标识器(双版本)。
- 帕秋莉手册条目 `Format error`:guide 文本字面 `%` 未转义(18 条目中英 36 条)改为 `%%`;4 个同隐患 tooltip key 同步修复(1.21.1;1.20.1 手册为移植的已转义文案,4 个 tooltip key 同步修复)。
- 客户端伤害数字因错误总线订阅永不消失 + 网络线程竞态(1.21.1;1.20.1 无此问题)。
- 技能改名:大当家立牌主动「运攻」→「运功」、骇客立牌主动「远程骇入」→「远程侵入」(双版本)。

### 工程

- 版本号:1.21.1 = `1.1.3-rc1+neoforge_1.21.1`,1.20.1 = `1.1.3-pre1+forge_1.20.1`;重新编译并发布至各自整合包(自动清理旧版本产物)。
- ModEventHandlers 订阅拆分到各自功能实现处(DiceCombatEvents/ModTooltipHandler/LootInjectionHandler/AnvilUpgradeHandler/PlayerLifecycleHandler/ModEffectEvents/PlayerTickEvents + 各立牌/筹码/卡牌/管理器类)。
- 移除蓄力卡"赐福进行中放入"的延迟转换代码(charge_defer 附件及分支)——卡牌栏锁定后不再可能发生;赐福结束一律返还「全力攻击」(双版本)。
- 移除写而未读的 PlayerResourceRegistry(PlayerResource/ResourceType 及治愈/星光注册实现)(双版本)。
- 全量代码审计与清理(1.21.1 为主,1.20.1 同步移植):消除每 tick 重复施加效果同步包(美工刀/复仇之戟/治愈)、每 tick 附魔资源键分配、菜单打开时每 tick 全量重算(20 tick 节流)、法伤修饰器 isActive 双次求值;跳数字发送/效果牌类型映射等重复实现收敛为单一入口;删除 8 个未用数据组件、isChipItem 手写链、骰子冗余构造参数、空覆写、未用方法/导入与死分支。
- 仓库结构迁移为 multiloader 单仓(1.21.1-main → neoforge-1.21.1/、1.20.1-forge → forge-1.20.1/;跨 MC 大版本不设 common 共享层)。
- 原仓库 git 排除内容(AGENTS.md、docs/、temp/、scripts/、run/、旧发布脚本（已删除） 等)迁入;tools/check_lang_sync.py 移至根 tools/。
- CI(build.yml) 双 JDK(17/21) 构建两子项目并对两者执行 lang 同步检查。

## 1.1.2-rc1

### 新内容

- **复仇之戟**:tooltip 新增当前攻击力/防御力加成显示;触发任意加成时显示"复仇之戟"状态效果(图标为物品本体图标),加成消失时自动移除。
- 新增**计时器守卫**:本模组所有有时长效果严格按 20 tick/秒 流动,不受任何加快/减慢效果时间的 buff(如神秘遗物+ 的烈焰之核)影响。
- 卡牌栏选择器改为 **3 列** 显示,同屏可见更多卡牌。
- 同步本地中文文本修改(看板立牌 tooltip 措辞、命运的指引描述)。
- 移除 CurseForge / Modrinth 独立更新日志文件及其关联。

### 内容与平衡性调整

- 岿然不动、狂暴持续时间调整为 **3:00**。

### 已修复BUG

- 修复骰神赐福进行中放入蓄力会立即转换为全力攻击的问题:赐福进行中放入的蓄力本次赐福不生效、不转换,改为下次触发骰神赐福时生效并在其结束时转换。
- 修复标记效果消失后发光效果残留的问题:发光改为与标记同寿命(不再使用无限时长),多层标记同步刷新,标记结束时发光随之消失。

### 工程

- 版本号更新为 `1.1.2-rc1`。
## 1.1.1-rc1

### 新内容

- 看板立牌（mimi）技能重做：被动改为“合成、奖励、返还卡牌时，每获得一张战斗牌 +1 星币；装备时筹码栏位 +1；每累计 25 个星币获得 1 个随机筹码（蓝色 60% / 紫色 35% / 金色 5%）”；主动改为“回收物品栏中全部卡牌（含专属牌），返还 N+1 张随机卡牌（不含专属牌）”。
- 新增通用谜之炖菜配方；诅咒之剑配方改用 `astral_dice:suspicious_stews` 标签。

### 界面与显示

- 新增骇客立牌“远程骇入”效果图标与描述；立牌主动技能 ActionBar 改用本地化名称；命运指引备注颜色修正。

### 已修复BUG

- 修复治愈图标在计时结束且未再次触发时未移除的问题。

### 工程

- 版本号更新为 `1.1.1-rc1`。

## 1.1.0-rc1

### 新内容

- 新增效果牌：以毒攻毒（移除最多 3 个原版负面效果，并获得生命恢复）。
- 新增效果：青之诅咒（护甲值 -20%，盔甲韧性归 0）。
- 新增筹码：维生素药丸、诅咒之剑、复仇之戟、贯穿之铳、可口糖果、友情徽章、探天卫星。
- 新增立牌：骇客立牌（nancy_lu）。
- 新增手持风扇-小 / 手持风扇-大筹码。

### 内容与平衡性调整

- 手持风扇-小配方调整为羽毛上排；手持风扇-大改为通用蓝→紫升级配方（以手持风扇-小为原料）。
- 狂暴配方简化为 1 火药 + 1 星币。
- 诅咒之剑：骰神赐福期间每轮最多触发一次击杀攻击力加成；上限默认 16、最大 32。
- 占星师立牌、忍者立牌品质提升为史诗，配方由黄金骰子改为钻石骰子。
- 完全隐身期间生物无法将玩家设为索敌目标。
- 创造栏筹码按星光、治愈、标记、无流派分类摆放；美工刀归入治愈类。

### 界面与显示

- 治愈类筹码与史莱姆立牌 tooltip 显示当前治愈点。
- 修复 tooltip 中按键名、`%` 号、计数器符号无法正确染色的问题。
- 修复诅咒之剑 tooltip 中青之诅咒描述多余空行。
- 立牌/材料 tooltip 分类从 `card` 移至 `sign`/`material`。

### 已修复BUG

- 修复大侦探立牌被动无法触发（主动技能与击杀“隐匿调查”目标）。
- 修复维生素药丸 tooltip 缺失；拾取卡牌不再触发维生素药丸效果。
- 友情徽章配方改为必须使用瞬间治疗药水。
- 修复 tooltip 颜色代码导致部分文本变白的问题。

## 1.0.3-rc1

### 内容与平衡性调整

- 防御牌耐久消耗恢复为仅 PvP 生效：玩家攻击带骰子的玩家时，双方触发骰神赐福，并消耗被攻击方防御牌耐久（每次赐福仅一次）；怪物攻击不再消耗防御牌耐久。
- 新增防御力/护甲值换算：1 防御力 = 2 护甲值。
- 效果牌、立牌、事件、筹码提供的防御力，无论是否触发骰神赐福，均按 1:2 折算为护甲值；只有战斗防御牌直接作为防御点加入骰神赐福。
- 重写“岿然不动”：使用后防御力 +2，并获得 抗性提升 II，持续 1:00。

### 工程

- 版本号更新为 `1.0.3-rc1`。

## 1.0.2-rc1

### 内容与平衡性调整

- 调整骰子筹码栏位数量（按 0★~3★）：普通 0/1/2/3，黄金 1/2/3/4，钻石 2/3/4/5，下界合金 3/4/5/6。
- 调整骰子攻击/防御卡牌栏数量（每侧）：普通 3，黄金 4，钻石 5，下界合金 6。
- 主动触发“骰神赐福”时不再消耗防御牌耐久。
- 玩家若攻击带有骰子的玩家，则自动触发双方拥有骰子玩家的骰神赐福，并消耗被攻击方的防御牌耐久度（每次骰神赐福仅消耗一次）。
- 秘密侦探立牌击杀奖励只返还攻击牌，攻击玩家不返还卡牌。
- 所有效果牌、立牌、事件、筹码提供的防御力加成，默认只作为护甲值加成；触发骰神赐福后作为防御点加入。
- 防御卡仅在骰神赐福期间作为防御点生效。

### 界面与显示

- 所有立牌 Tooltip 增加主动/被动技能名称，并将主动技能按键提示移至最上方。
- 主动技能按键提示整体改为白色，按键符本身为黄色。
- 大当家立牌主动技能图标改为使用大当家立牌图标。
- 统一 Tooltip 时间与数值格式：时间蓝色、数值黄色、不足 1:00 使用秒、药水时间使用括号。

### 已修复BUG

- 移除立牌主动技能触发成功后的通用“技能已激活”ActionBar，避免覆盖各立牌自身的特殊提示。
- 修复溅射/范围伤害未在被影响目标身上显示伤害数字的问题（大当家立牌扩散、定向爆破 AOE）。
- 本 Mod 创建的自定义效果无法被牛奶、蜂蜜瓶或 `/effect clear` 清除，仅玩家死亡可清除。
- 修复玩家死亡时部分效果状态未正确重置的问题，统一清理立牌等待、扩散、出牌、魔法箭袋、命运指引、调查阶段等状态。

## 1.0.1-rc1

### 内容与平衡性调整

- 重新设计治愈体系：为治愈增加独立计时器，默认每 30 秒触发一次治愈效果（仅在骰神赐福期间）。
- 触发骰神赐福时按治愈点×2 回血，计时结束治愈点减半。
- 美工刀触发阈值改为最大生命值 60% 以上即可触发，避免大部分时候都触发不了。
- 护法立牌：主动技能攻击力加成提高至 +4，持续时间提高至 2:00。
- 吸血鬼立牌：主动效果调整第二项为：不论玩家当前血量为多少，都同时视为满血和半血以下状态。
- 秘密侦探立牌：被动技能返还卡牌只对击杀不少于 20 血的敌对目标生效。
- 巧克力蛋糕/汉堡改为恢复最大生命值 20%/40%；奢华大餐改为恢复自身最大生命值 30%，并治疗同队/无队伍玩家。
- 治愈盾牌触发间隔改为 15 秒。
- 调整战斗牌耐久值：中/大/特大=10，暗影突袭=10，名刀=5，蓄力=1，全力攻击=2。
- 蓄力在赐福结束后返还全力攻击，并增加兜底检测与 ActionBar 提示。

### 已修复BUG

- 修复骰神赐福的触发目标判定和武器判定问题：仅近战武器触发，且友好/被动/未激怒中立生物不再触发。
- 修复骰子/筹码/立牌下蹲右键装备不生效。
- 修复战斗牌耐久条显示异常、Tooltip 丢失问题，恢复剩余次数显示。
- 修复大当家立牌触发伤害扩散时意外递归导致游戏崩溃。
- 治愈效果不再产生药水粒子。

### 质量更新

- 为部分行为增加 ActionBar 提示，同时受到事件影响的玩家也会有 ActionBar 提示。
- 大侦探随机事件提示会显示具体事件名称。
- 微调骰子卡牌选择界面的卡牌显示。
- 替换卡牌选择界面背景贴图。
- 修复 GitHub Actions 中 `gradlew` 无执行权限问题，并增加构建产物上传。
- 更新 README 模组介绍。
- 版本号更新为 `1.0.1-rc1`。

## 1.0-rc1

### 卡牌选择界面重写

- 使用了新卡牌容器贴图。
- 右侧显示攻击/防御 `<下限>-<上限>` 范围，并实时随卡牌增删更新。
- 下方新增卡牌选择器：攻击左列、防御右列，按物品栏顺序排列，支持滚动。
- 支持点击下方存放区域/右键将手持卡牌放回物品栏。
- 暗影突袭、名刀、蓄力、全力攻击图标缩放并向右下对齐。

### 耐久度机制

- 战斗牌改用 MC 原生耐久数据（damage/maxDamage），可被 Durability Tooltip 模组识别。
- 移除战斗牌自定义“剩余次数”Tooltip 文本。
- 防御牌现在会在受到伤害时正确消耗耐久。

### 配方调整

- 忍者立牌：铁锭 → 回响碎片。
- 占星师立牌：青金石块 → 海晶砂砾。
- 魔法秘典：中间书与笔 → 回响碎片。
- 魔法箭袋：中间光灵箭 → 回响碎片。
- 忍术飞镖：磁石 → 红石块。

### 效果牌提示

- 出牌数用完后显示 ActionBar 提示，冷却按所有效果牌中最长剩余时间计算。

### 工程配置

- 版本号更新为 `1.0-rc1`。

## 1.0-SNAPSHOT.23

### 物品 ID 与 Tag

- 效果牌统一为 `effect_card_*`。
- 筹码统一为 `*_chip`。
- 活体书页改为 `effect_card_living_page`。
- 新增物品 Tag：`dices`、`combat_cards`、`effect_cards`、`is_exclusive`、`signs`、`chips`、`materials`。

### 配方

- 基础骰子改为红石 + 石英块。
- 黄金/钻石/下界合金骰子统一为 `dice_upgrade` 有序升级；移除下界合金骰子锻造配方。
- 调整大量卡牌、效果牌、立牌、筹码配方。
- 筹码通用升级模板：
  - 蓝→紫：`LGL/GTG/PPP`
  - 紫→金：`RDR/DTD/GGG`
- 定向爆破改为有序对称配方。

### 战利品

- 星盘可从所有原版宝箱开出。
- 黄金星盘可从 `minecraft:chests/trial_chambers/reward_ominous` 开出。

### 创造栏

- 材料移至最前端。
- 调整效果牌与活体书页顺序。

### 数值与 Tooltip

- 拳击手套攻击：+2/+4/+8。
- 速度轮滑移速：+5%/+15%/+25%。
- 摩托头盔防御：+2/+4/+6；高级额外盔甲韧性 +2。
- 夹心饼干生命：+4/+8/+12。
- 缓冲盾牌冷却改为 30 秒。
- 手电筒：每 4 点星光 +1 攻击力。
- 效果牌 Tooltip 新增出牌数与当前周期伤害加成提示。
