# 随从与派对社区终端 API

随从与研究接口自双方 2.0.0-pre.2 起提供。外部装备接口要求 Astral Dice 2.0.0-pre.9 和 StarEngine 2.0.0-pre.3。Forge 1.20.1、NeoForge 1.21.1 和 NeoForge 26.1.2 使用同一组 Java 接口。TLMDice 只接前两线。

附属编译时引用本平台的 StarEngine。运行时两模组都要有。只使用原有随从与研究接口的附属在依赖声明中要求两者至少为 pre.2，在公共初始化中检查 `AstralDiceApi.supportsCompanionsAndResearch()`。旧本体配新库会返回 false。旧库本身没有这个方法。涉及玩家、实体和世界的调用都放在服务端主线程，网络包必须以真实发送者校验操作权限。

| 需求 | 公开入口 | 示例 |
| --- | --- | --- |
| 装牌、技能、效果牌、战斗条件 | `AstralDiceApi.entityActions()` | [CompanionExample.java](../../tools/chip-research-tests/CompanionExample.java) |
| 独立层数、主人预算与兑换 | `AstralDiceApi.companionResources()` | 同上 |
| 全体事件受众、抽取、候选 | `AstralDiceApi.globalEvents()` | 同上 |
| 内置研究、许可、正常终端操作 | `AstralDiceApi.research()` | [AddonResearchExample.java](../../tools/chip-research-tests/AddonResearchExample.java) |
| 新研究、任务、奖励、附属许可 | `registerResearchProject` 和 `research().projects()` | 同上 |

两个示例只用于编译验收，不向实际游戏登记示例内容。`bash gradlew --offline -I tools/chip-research-tests/check.gradle checkChipResearch` 会在三线各自的测试进程里执行 `ResearchFacadeTest`，安装真实服务并验证附属项目注册、拒绝重复与注册冻结。不要在附属里自行安装或冻结宿主。门面在 `com.merlinkitsune.starengine.api.astral`，队伍入口在 `com.merlinkitsune.starengine.api.party`。

## 接入随从的物理装备栏

1. 加载器先声明最低依赖。在公共初始化中确认 `AstralDiceApi.supportsEquipmentSources()`，用 `AstralDiceApi.equipment()` 获取 `EquipmentAccess`。可用 `equipmentItems()` 逐个绑定已注册的装备，不覆盖其他附属的绑定。
2. 用 `registerSource("modid:inventory", source)` 注册一次，保存返回的注销句柄。`supports` 只做实体类型等直接判断。`size`、`stack`、`enabled` 只读自身物理槽位。避免回调聚合查询或类玩家能力查询。玩家始终走既有逻辑。
3. `loadout(holder)` 按 Curios、附属 ID、实际槽号合并。`entries()` 包括暂停项和原因。`sign()` 可在未戴骰时显示已佩戴立牌，技能要经 `activeSign()` 和 `entityActions()`。`dice()` 和 `chips()` 返回有效物品。原栈只供当次校验与传参。不要在附属缓存、复制回写或重复驱动物品被动。
4. 原生容器在服务端写入前调用 `previewChange`。`Edit` 使用真实地址、当前原栈和拟放入物，空位或取出用 `ItemStack.EMPTY`。交换或移动传入全部受影响格。`commitChange` 重新读取并核对物品引用及许可。回调必须同步完成整次写入，自行处理物品守恒、回滚和同步。失败或抛错前须完成回滚。接口不会代改背包，嵌套提交会被拒绝。
5. 使用容器自带的写入流程时，成功后再调用 `changed(holder)`。`observe` 只读观察合并结果，旧态含清理用的副本，新态借用当前栈。服务端每刻核对撤权、离线和重载。在同一原栈内修改计数或组件不保证独立通知。未戴骰时立牌与筹码保留，暂停效果。受限筹码仍占实物位置，停效期间不占流派名额。

已有装备在超限后留在原位。先取下超额装备，再尝试降阶或更换。只接入物品校验的容器无法从一次单格检查推断整次跨栏交换。集成者应提供原子交换入口或分步取下再放入。离线检查在归集生产包后执行 `python -B tools/verify_equipment.py`，另需实体验证界面同步、物品数量和实际属性。

## 终端内置研究

1. 用 `topics()` 枚举 `starlight`、`healing`、`mark`、`charge`、`advanced`。用 `topic(id)` 获取闪存、翻译键、任务、目标值、前置索引、细分条件与材料表。任务文案用目录返回的 `titleKey()`、`kindKey()`、`replyKey()`，无需生成自己的键。
2. 用 `state(player, id)` 读取当前进度、阅读标记、完成次序、记录播放位置、延期状态、细分计数和按材料表排列的库存数。先查目录再按有效 ID 取状态。任务、槽位均从零编号，前置为 -1 表示无前置。
3. `terminalAllowed` 只表示整合包策略允许走终端流程。查询某件物品当前的研究许可用 `eligibility(holder, stack)`。空物品返回 EMPTY，无需许可返回 UNRESTRICTED。需要许可时按本人或已登记的当前在线主人返回 ALLOWED、LOCKED、OWNER_UNAVAILABLE。通过这一关仍要检查槽位、重复件、两流派上限和装备条件。
4. 终端项目应由玩家接取。附属在自己的服务端交互中，用 `open(player, hand)` 取得短期会话。打开前须处于普通背包菜单，手中有一台真实终端。换手、换栈、切换菜单、断线或打开新会话可使原会话失效。用完调用 `close()`。不缓存实体或跨登录复用会话。
5. 通过 `session.perform(new ResearchAccess.Request(action, id, index))` 操作。省略 index 等价于 -1。按结果处理失败，先刷新状态再允许下一次点击。不要循环重试扣料或确认操作。

| 操作 | 条件与效果 |
| --- | --- |
| INSTALL / EJECT | INSTALL 传入 0 至 35 的背包槽号，必须是对应的单枚闪存。换盘时把旧盘放回该槽。EJECT 传当前已安装的主题 ID，索引为 -1，背包须有空位。 |
| SEEN / ACCEPT / READ | 标记已见、接取、读取已完成任务。READ 指定任务索引。 |
| SUBMIT | 内置项目首项直接核对账单并扣料（已取消合成前置），索引为 -1。附属项目传从 0 开始的任务索引。 |
| LOCK_TARGET | 旧版潜行锁定追击已替换为跨界追缉；枚举保留以维持二进制兼容，完成后返回 ALREADY_DONE，其余返回 NO_TARGET。 |
| REQUEST / CONFIRM | 完成后先请求，待玩家另行确认，再在同一会话提交确认。中间的其他操作会消耗待确认状态。 |
| RECORD / RECEIVE / SKIP | 进阶研究确认后闪存已消耗。RECORD 按当前行 0 至 2 推进，播完后领取或按原流程跳过。 |

### 内置研究契约（2.0.0-rc.1）

5 条内置研究线共 16 项任务，同一条线内的任务均无先后前置（`prerequisite = -1`），可按任意顺序完成。

| 主题 ID | 任务与目标（`goal` / `requirements`） | `details` 键 |
| --- | --- | --- |
| `starlight` | 0: 材料账单；1: 商路拓展（`goal=5`, `trades: 5`，任意币种含绿宝石骰子星币支付）；2: 寻宝勘探（`goal=2`, `chests: 3, ores: 128`，兼容第三方容器与精准采集） | `trades`, `chests`, `pendingChests`, `gold`, `diamond`, `redstone` |
| `healing` | 0: 材料账单；1: 四季试验田（`goal=4`, `plots: 16`）；2: 牧场新生（`goal=3`, `births: 1`） | `crop1`, `crop2`, `crop3`, `crop4`, `species` |
| `mark` | 0: 材料账单；1: 清剿敌怪（`goal=24`, `types: 3, elites: 3`）；2: 跨界追缉（`goal=8`, `dimensionElites: 2, minDimensions: 2, totalElites: 8`） | `types`, `elites`, `dimensionElites`, `totalElites`, `qualifiedDimensions` |
| `charge` | 0: 材料账单；1: 拦截者（`goal=10`, `{}`）；2: 能量突击（`goal=4`, `surge: 1`，不限击杀方式与充能层数） | `surge` |
| `advanced` | 0: 材料账单；1: 双派许可（`goal=2`）；2: 双派实战（`goal=1`, `actions: 7, schools: 2`，任意方式击杀 1 只首领）；3: 据点决胜（`goal=2`, `total: 6, elite: 1`，兼容原版/模组/数据包结构且不限战斗方式） | `actions`, `total`, `elite`, `actionSpent`, `siegeSpent` |

`crafted`、`signUsed`、`effectCardUsed`、`killed`、`absorbed`、`traded`、`block`、`newborn`、`openedLoot` 只补报附属独立完成且本体看不到的真实事件。不要重报本体已监听的行为，也不要自动把随从行为折成主人研究进度。`killed` 接受 `damage.getEntity() == player` 或 `victim.getKillCredit() == player` 的玩家归属击杀。标记研究还须校验本人直接击杀和伤害类型，能量突击须校验技能状态及目标是否被强化拒止吸附。管理策略和强制修改留在 `PackAccess`。

`openedLoot` 只接受当前菜单内、具有持久位置或实体标识的容器。多容器菜单逐个上报。附属上报时传有持久身份的实际方块实体或实体容器，也兼容底层为 `SlotItemHandler` 等外部槽位的自定义容器菜单（关闭时同时检查背包容器与菜单外部槽位）。远程菜单使用来源维度，关闭时必须仍然加载并且来源一致。原生箱子和 Lootr 视图由本体按实际打开的菜单与箱体核对。双箱传实际生成战利品的方块容器，不传没有位置的组合视图。关闭菜单时检查整个可见或已隐藏的库存，双箱两侧都要清空星骰物品。监听回调内不允许重入终端操作，需要继续操作时在下个服务端刻重新校验会话。

`research().observe` 监听研究记录，首次采样没有前值。库存变化和时钟不单独触发通知，显示实时值时重新读取状态。观察者返回的 Runnable 用于取消订阅。

## 注册附属项目

在公共初始化时等物品可用后调用 `AstralDiceApi.registerResearchProject(project)`，在内容冻结前完成。客户端和服务端安装一致的注册内容和翻译。目录按项目 ID 排序。项目不占内置五种许可位，不需要造一个新的本体闪存。

- `ResearchProjects.Project` 一次声明项目、任务和奖励。项目与许可使用附属自己的命名空间，不能使用 minecraft、astral_dice 或 starengine。项目内任务和奖励使用各自稳定的局部 ID。标题、说明使用翻译键。存档按 ID 关联，不能把旧 ID 改作其他项目。附属暂时移除时保留进度，缺席期间不授予其许可。
- 每项目 1 至 32 项任务，前置只能引用同项目中排列在当前任务之前的任务。正目标可选自动制作计数，或在真实玩法发生时调用 `advance(player, projectId, taskId, amount)`，返回实际增量。一次制作不能同时完成刚解锁的后续任务。纯交料任务使用零目标且必须有账单。每项最多 16 种材料，同种合并为一条。制作计数不替代交料。
- 每项目 1 至 16 项奖励。每项至少包含物品或附属许可，整包最多 36 个合法物品栈。按默认物品数据核料，奖励保留登记时的物品数据并防御性复制。主手终端占用一个背包格，大额账单与奖励建议控制在 35 格以内，需要全部 36 格时用副手持终端。满包或奖励含受限筹码时，处理空间与许可后再请求确认。
- 玩家清空闪存槽后，从终端的附属项目页或同一套服务端会话接取。按任务 ID 找到当次目录索引，对有材料的任务执行 SUBMIT。全部完成后依次 REQUEST、CONFIRM。领取时整包检查，物品和许可由宿主发放一次。用 `projects().permitted(holder, id)` 查询附属许可，随从沿用当前主人。
- `projects().state` 可取已有存档。项目的 `observe` 只通知变更，不发送首帧。用 `onClaim` 刷新 UI 或记录已提交的奖励，不要在回调里再次发奖。重新加载前注销监听。

示例项目 `fieldnotes:observations` 的流程是制作三张纸、完成两次附属调查、提交两根线，领取一本书和 `fieldnotes:journal` 许可。示例中每次调用 `surveyed` 必须对应一次已确认的实际调查。

## 随从身份和装备

用 `PartyApi.registerCompanion(type, ownerUuid, true)` 只登记类型和实时主人 UUID 解析器。第三个参数为 true 时额外继承两位主人之间的个人遭遇敌对关系。固定敌对关系随内置队伍解析。主人单人时同主友方仍成立。不要按是否佩骰切断关系，不写入正式成员，不增加队伍容量。主人离线或等待复活时，只沿用已声明的固定敌对伤害许可。攻击仍受服务端 PvP 和友伤保护约束。

通过 `registerPlayerLike`、`registerDiceCombatParticipant`、`registerPlayerLikeWallet` 分别登记类玩家、参战资格与星币处理器。钱包必须读写同一主人账户，离线或旧余额未安全迁移时由附属拒绝不安全的结算。公共 API 不负责创建 Curios 槽位。附属只在自己的实体上提供骰子、立牌和筹码槽。

`PlayerLikeHandler` 按实体返回 SIGNS 和 CHIPS 能力。`inventory(actor)` 只枚举一次可用的真实库存栈，默认仅主副手。不能暴露副本或只比较物品 ID。`ownsStack` 核对原引用，成功后用 `inventoryChanged` 标脏与同步。`giveCard` 和 `giveItem` 成功时完成交付，失败时不能留下半份物品。系统发牌时 giver 可为空。主人暂不可用时，保留原槽已确认的受限装备并暂停相应效果。不要离线重建或替换物品栈。

### 星币入账与核对

在服务端用 `StarEngineEconomy.tryGetBalance(player)` 读取主人的星币。`OptionalLong.of(0)` 是已确认的空账户，空值表示无法确认余额。旧的 `getBalance` 仍可能把读取失败显示为零。迁移或交付前先查余额，无法确认就保留原物和旧余额。正常存款与转账会在写入前检查收款容量及存储记录。

一次操作涉及多处写入时，接口不保证跨账户或跨存档的原子性。写入后按操作前余额和本次金额核对实际到账。只有核实全额到账才能清零旧余额。若写入中断且无法确认结果，保留对账记录并阻止重试，避免再次入账或补发实物。

## 一次动作的流程

从星骰 `2.0.0-pre.10` 和 StarEngine `2.0.0-pre.4` 起，`EntityActions` 还提供以下随从操作。

- 对经商立牌调用 `describe` 可查到玩家目标和 16 格范围。仅在主人指挥时传入当前在线、存活且同世界的主人及真实装备栈，使用 `previewOwnerShop` 和 `openOwnerShop`。普通 `activateSign` 不会替玩家弹窗。目标选择、事件选择、事件动画和其他容器会阻止开店。沿用主人普通商店的原有结算，成功开店后随从才进入冷却并通知一次 `SIGN` 提交。
- 调酒师和少主用 `previewSignMaterial` 筛选真实材料。它不检查目标、冷却或配方数量，确认时仍须传入整组真实引用。临时材料与他人绑定的专属材料不可用。
- `pendingGate` 只读返回小猎手起点维度、方块坐标和剩余刻数，不主动加载区块。过期和缺失记录返回空。取消仍调用 `cancelPendingSign`。

1. 用 `entityActions().combat(actor, target)` 读取参战、佩骰、主手白名单、赐福、目标资格和伤害许可。结算以真实伤害源及本体回调为准。不得在附属重算伤害或重复写回最终伤害。
2. 用 `describe(actor, stack)` 取得目标类型、自选限制和当前范围。空值表示该物品没有此执行入口。可用 `matches` 初筛，再将 Brain 或普通目标直接传给 `Target.at(entity)`。方块传被点击的位置和面，服务端复核距离、视线、世界边界、主人建造权限等。
3. 立牌需要佩骰、SIGNS 和装备槽内真实立牌。用 `previewSign` 后接 `activateSign`。目前有即时入口的立牌为 jasmine、misaki、alana、souri、lulu、rin、moses。fanny 使用全体事件候选流程。其余立牌的玩家主动机制没有自动移植到随从。已有的技能计时在卸骰和重载后继续。旧版无目标金鲤调用会依次预检视线命中点、实际站立面和脚下方块，最多提交一次。显式指定方块时只检查该目标。
4. 战斗牌用 `previewEquip` 和 `equip` 装入自身骰子。效果牌用 `cardCycle`、`previewCard` 和 `useCard`。保留具体卡牌的目标限制，临时牌要求骰子。READY 表示此刻满足已检查条件。APPLIED 或 SCHEDULED 才代表动作已提交。后者仍可能落空。不要再扣牌、补发牌或重放动作。
5. `observe` 只通知经该服务提交成功的动作。回调里的实体、目标属于本次调用。支持位的一次主人指令应只选一个动作并完成一次提交，主动决策、指令权限和职业配置由附属实现。

### 目标与实际结算

- 伤害目标的队伍身份、临时交战和固定敌对来自内置队伍。涉及玩家时，任一方主人离线或死亡就只允许已宣战的敌对关系。仍然检查服务器 PvP 和原版友伤保护。被拦截的反击不扣层。感测装置只减少被攻击方的防守骰点。
- 史莱姆可对自己、其他玩家或受支持的可治疗实体赠层。附属决定在何时选择友方。友情徽章按实际施治者和受益人结算，不借用主人装备。满血仍可接受治疗牌，受伤时取消的治疗不发徽章奖励。主动 AI 应在预览之前判断是否需要出牌。
- 命运的指引按当前效果提供额外出牌次数。甜点小旗在成功使用巧克力蛋糕后授予当轮奖励。给玩家发牌时，满包溢出的卡牌掉落在地，只有实际入包的部分触发给牌、收牌与复制。单纯物品搬运不应使用发牌入口。

## 层数、Token 与全体事件

- `layers`、`add`、`spend` 处理随从自己的治愈、星光、充能。以返回的实际变动为准。主人打开卡牌商店后，可向 `quote` 传入明确选中的随从。主人优先，再按所选顺序扣层。确认时向 `exchange` 传同一选择和原报价。余额、归属、菜单或周期变化应重取报价。原商店操作仍默认只用本人星光。
- 佩骰且有 AI 娘立牌能力的随从可经 `earnTokens` 为当前主人入账。沿用现有可用容量和冻结规则。主人没有戴 AI 娘立牌也不会因随从获得新容量。单人容量为零时不能入账。增强回调期间，收入可能等待预扣结算。canEarn 包含仍可排队的额度，earnTokens 仅返回当场入账数，同一份收入只上报一次。`tokens` 可查询本人可用贡献、冻结额、容量和预算。
- 支付默认关闭。仅凭主人明确授权通过 `setTokenBudget` 设置剩余预算。使用 `canEnhance` 和同步的 `enhance`，只预扣主人可用份额和预算，主动 2 点、被动 1 点。被动支付后需保留 2 点并遵守 1200 tick 间隔。回调返回 false 或异常会退款，回调自身不能先产生不可撤销效果再返回失败。禁止在回调里异步结算、切队或换装。普通出牌与技能接口不会自动追加 Token 增强。
- `globalEvents().audience` 提供已加载随从，宿主按 UUID 去重并复核主人。用 `canDraw` 和 `draw` 消耗真实事件物品，遵循全局间隔。大侦探立牌用 `canOffer`、`offer` 和 `choose`，揭示时开始独立冷却。两次抽取可相同，同一轮重复查询不会重抽。只能提交本轮令牌和候选索引，到期由宿主按有效性处理。和玩家选择一样，主人进入弹卡动画会取消该主人随从的未决选择，不返还冷却。
- `globalEvents().observe` 在全体事件结算后通知，触发者中途离开可为空。弹卡结束时重新解析在线玩家，开始结算后不会把当次选中的延迟伤害转给重生者。隐匿调查不进入公开池。实际职业 AI、Curios 桥和主人选择界面由附属接入，仍需用真实实体逐项实测。
