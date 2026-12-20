# 中文更新日志

> 本文件仅收录中文更新日志；英文版见 [`CHANGELOG.md`](CHANGELOG.md)。
> 两个文件按版本号一一对应：同一版本号在两边各出现一次，每次改动必须同时更新中英两份，禁止只改一侧。
> 约定：对当前版本已记录条目的后续改动，直接合并进原条目，仅保留改动后的最终版本，不追加“再次修改”条目。

## 2.0.0-pre.1

- 骰子合成升阶后重置为 0 星，已装卡牌退回背包。同阶变种保留星级与装牌。铁砧升星默认每次消耗 10 级经验。
- 整合包可通过 StarEngine 调整研究许可、战斗、商店、部分物品参数与公共事件，发放资源并监听结算结果。

- 主线迁入三平台版本。请先安装与游戏版本、加载器匹配的 StarEngine 2.0.0-pre.1。

- 友情徽章按行为触发，不限队伍。治疗他人、赠送治愈层数或向他人转账，双方各得 2 层治愈。对同一目标的治疗每秒最多触发一次，转账单独结算。
- 人偶师路过赠币、大肥鱼派单预付和带薪干饭赠币均计作转账。佩戴 ATM 机的发起者和收款方各得 1 层星光和 2 星币，可同时触发友情徽章。人偶完成的额外赠币合并计一次，自领和外包掷骰不计。
- 修复新世界开始后 15 秒内史莱姆立牌首次受击被误判为冷却中的问题。

## 27.1-SNAPSHOT.38

- 治愈上限调整为 30 层，结算后每层恢复 2 点生命。
- 佩戴友情徽章时，对友方目标进行治疗或转账后，双方各获得 2 层治愈。单独赠送治愈层数也能触发，拾取小史莱姆属于自疗，不触发。

## 27.1-SNAPSHOT.37

- 小克的申请复议仅对自己和队友生效，不限距离和维度。装备迷幻海鲜汤的玩家跳过复议，不占用触发间隔，也不结算复议的 Token。保留重掷后取 4～6 点的规则。

## 27.1-SNAPSHOT.36

- 破坏性变更。玩家和注册生物统一使用实体级立牌击杀、受击、治愈和效果移除接口。客户端与服务端都需要 StarEngine `[27.1-SNAPSHOT.9,27.2-alpha)`。附属须同步更新版本并重新编译。

## 27.1-SNAPSHOT.35

- 附属开发改用 StarEngine `27.1-SNAPSHOT.8` 的骰子视图与实战伤害分类。移除旧骰子副本、枪弹法伤开关、待命字段和过时重载。这是破坏性变更。三线客户端和服务端均须使用 StarEngine `[27.1-SNAPSHOT.8,27.2-alpha)`，并移除 `GameplayConfigValues` 末尾的布尔参数。

## 27.1-SNAPSHOT.34

- 秘密侦探重做：对敌对目标施加的效果改名为「调查目标」（图标不变），原「调查阶段」事件与状态效果改名为「隐匿调查」（保留 4 阶，最终阶仍为「真相揭露」），最低与默认进度改为 `1`（范围 `1..4`）；同步更新三线四语文本与《米米的设计稿》四语条目。
- 「隐匿」改为 `I / II / III` 三级（`1:00`）：刚获得时不被敌对生物索敌，对任意其他目标发动有效攻击后恢复索敌，但效果本身与增益保留至到期；I/II 级攻击力 `+2`，III 级攻击力 `+3`；II 级对带「标记」目标攻击追加 `1×` 标记层数伤害，III 级追加 `2×` 标记层数伤害（覆盖近战、远程、法术等独立攻击；已移除对首领的额外加伤）。
- 隐匿调查四阶效果重做：I 阶仅赋予施加者与触发者「隐匿 `(1:00)`」；II 阶叠加双方周围 `6` 格敌对目标 `1` 层标记与「隐匿 II `(1:00)`」；III 阶叠加双方周围 `12` 格敌对目标 `2` 层标记与「隐匿 II `(1:00)`」；真相揭露扩展至施加者与触发者全队在线非旁观成员，附近 `16` 格敌对目标施加 `3` 层标记并赋予「隐匿 III `(1:00)`」。
- 触发与归属规则调整：击杀「调查目标」不再限同队，支持任意玩家或女仆（主人在线时视为触发者，不在线时仅由在线施加者单独触发）击杀，先触发当前阶段再推进施加者个人进度；大侦探与奇怪的问号仍限队内有秘密侦探、不推进进度且将队内全部秘密侦探视为施加者；自我击杀严格去重仅触发一次，互为敌对时仍按队伍规则互上标记；摘牌与退队重置规则保留（最低阶段 `1`）。
- 原版首领效果兼容：三线新增白名单 `BossMarkEffectMixin`（仅作用于凋灵 `WitherBoss` 与末影龙 `EnderDragon` 的 `addEffect`，仅放行 `astral_dice:marked` 与 `astral_dice:abyss_mark` 并通过 `super.addEffect` 完整走原版及加载器事件链路，其余原版与第三方模组效果仍保持免疫）；同步修正三线 `MarkManager.apply` 返回实际层数 `getLevel(target)`。
- 隐匿调查在弹卡时记录阶段及受众，38 刻后成功结算才推进施加者个人进度。连续击杀依次结算，摘牌、换队或下线令施加者的待结算进度失效。调查员每次独立事件获得 1 张活体书页，同刻触发互不吞牌。
- 附属迁移请使用注册事件与 `AstralEventDispatcher.trigger`。已移除旧的字符串事件、独立发奖及带标记层数的击杀入口，详见[事件接口迁移](docs/specs/event-system-rewrite.md)。

## 27.1-SNAPSHOT.33

- 治愈平衡性调整：周期结算与女仆治愈由每层恢复 `2` 点生命改为每层恢复 `1` 点生命（上限保持 `20` 层），同步更新《米米的设计稿》四语说明与结算示例（“按照层数恢复生命值”）。
- 标记层数上限由 `32` 层下调为 `20` 层（`AstralGameplayConstants.MAX_MARKER`），并在《米米的设计稿》四语条目中补全「拥有标记时，目标受到的所有伤害 +1」效果说明；同步修复三线伤害结算，使基础标记 `+1` 对所有伤害类型（本模组、原版及其他模组，排除衍生 `extra_damage` 子命中防重复结算）均生效。
- 修复「渊蚀印记」玩家增伤归属：仅对施加该印记的魔渊幼体立牌佩戴者生效（核对 `AbyssMarkManager.getOwner(target)` 与攻击者 UUID），排除衍生 `extra_damage` 与 `unreducible_damage` 防止单次攻击或狂暴反噬重复结算。
- 重写「调查阶段」各阶级效果描述（三线四语 `tooltip.astral_dice.sign.investigation_desc` 及《米米的设计稿》四语「调查阶段」「隐匿调查与阶段奖励」条目），按阶段 I、II、III 与真相揭露逐阶列出效果。

## 27.1-SNAPSHOT.32

- 调整龙娘立牌合成配方：第一行第二格由龙首/龙息改为标记涂料（同步更新三线数据生成与《米米的设计稿》四语配方图标）。
- 修复《米米的设计稿》图集中仙人掌方块图标（`mc/cactus`）三个面之间存在透明缝隙的问题，重绘为无缝 `84×90` 等距方块贴图并同步坐标。
- 奇怪的问号现在在队内存在秘密侦探时（含秘密侦探本人与其队友）会将「调查阶段」纳入抽取池，队伍成员均可随机抽到。
- 分离「调查阶段」的个人与队伍进度（个人默认与重置值改为 `0`，范围 `0..4`）：队伍存档持久化各秘密侦探登记进度，多秘密侦探同队时共享队内最高阶段；成员退队、被踢、解散或摘牌时其个人进度重置为 `0`（离线移除则在下次登录时重置）；队内最后一个秘密侦探摘牌或退队时，整个队伍的调查阶段重置为 `0` 并清除队友的调查阶段增益。

## 27.1-SNAPSHOT.31

- 新增模组本体繁体中文（`zh_tw`）支持，并将语言与格式检查矩阵扩至四语（`zh_cn` / `zh_tw` / `en_us` / `ja_jp`）。
- 《米米的设计稿》接入四语运行时支持：按当前客户端语言加载对应 `content_*.json`、`ui_strings.json` 与 Fusion Pixel 12px 子集字体（含 SIL OFL 1.1 许可证），重构索引、搜索、解锁与特殊图标判断为语言无关结构，并为长标题/摘要与标签增加自动字号适配与换行。
- 《恋的规则书》完成繁体中文、英语与日语三语重编译：原中文手册目录自 `en_us/` 归位至 `zh_cn/`，新增 `zh_tw/`、`en_us/`、`ja_jp/` 共 99 张图文页贴图及对应 Patchouli 条目（同步统一第 23 页星愿铁砧图标尺寸至 `75px`）。
- 替换「破绽」「完全隐身」「温暖」「虚弱印记」4 个状态效果新图标，合并骇客与死士的完全隐身效果为 `ModEffects.HIRO_STEALTH`（仅时长不同）。
- 修订大肥鱼立牌主被动技能描述与手册文案（统一使用「自身」/「目标」并保留完整用词）。

## 27.1-SNAPSHOT.30

- 点击《恋的规则书》第 24 页的书本图标可直接打开物品栏中的《米米的设计稿》。未携带时，点击图标可在 JEI 中查看合成配方。
- 修复《米米的设计稿》中“当前按键”与书页字体不一致的问题。提示和实际绑定的键名沿用书内点阵字体、字号及缩放规则。

## 27.1-SNAPSHOT.29

- 《恋的规则书》第 24 页引导玩家在《米米的设计稿》中查阅立牌、卡牌和筹码。

## 27.1-SNAPSHOT.28

- 新增《米米的设计稿》，安装帕秋莉手册后可用书和星盘无序合成。支持按章节、关键词或页码查找，提供状态速查、书签与配方跳转。书页按屏幕像素整数倍显示，紧凑版小字采用 16 像素点阵，补齐「施」等缺失字形。
- 《恋的规则书》按实际键名宽度选择按键框，缩短单键前后的留白，保留组合键与未绑定提示。

## 27.1-SNAPSHOT.27

- 《恋的规则书》的研究示例使用与未解锁筹码相同的动态乱码，缩短第三章充能委托简介以避免文字挤压。

## 27.1-SNAPSHOT.26

- 《恋的规则书》中的卡牌栏与立牌主动技能提示跟随玩家改键，支持组合键、鼠标按键和未绑定提示。

## 27.1-SNAPSHOT.25

- 《恋的规则书》新增 24 页图文入门指南，可通过目录、章节标签和页内链接跳转。像素字随书页等比缩放。

## 27.1-SNAPSHOT.24

- 教主立牌降为史诗。合成改用 2 个普通星盘，保留钻石骰子、金锭、指南针与荧石。

## 27.1-SNAPSHOT.23

- 游戏大师和枪匠升为传奇，合成均需钻石骰子和 2 个黄金星盘。鼠鼠护盾提供 6 点伤害吸收（3 颗黄心）。
- 忍者每使用 3 张效果牌仍可复制最后一张并叠加伤害，移除缩短主动技能冷却的效果。肉弹战车的群体治疗改为 1 点。垃圾桶击杀敌对目标时缩短剩余冷却 10%，仍每分钟最多触发 1 次。
- 活体书页的基础射程改为 16 格。调查员 LV5 将基础射程提升至 24 格，替换原有的基础伤害加成。
- 磨刀石移除致死保护，保留低生命值时的攻击力和减伤。摩托头盔-高级提供 6 点防御力，拳击手套-高级提供 6 点攻击力。额外电池缩短 30% 主动技能冷却，永动机在骰神赐福开始时将充能补至至少 6 层。
- 除普通骰子外，本模组所有骰子在各星级均增加 1 个筹码栏位。满星下界之星骰子提供 8 格。

## 27.1-SNAPSHOT.22

- 充能不再缩短立牌主动技能的冷却。持有至少 1 层充能时，效果牌的公共冷却仍从 45 秒缩短至 30 秒。额外电池和电流核心的效果保持不变。

## 27.1-SNAPSHOT.21

- 创造栏按吉星派对英文图鉴排列立牌，金鲤放在常规角色末尾，随后是联动角色和四位 AI 娘。
- 创造栏和 JEI 筹码商店页按星光、治愈、标记、充能、无流派、高阶分组，各组按稀有、史诗、传奇排列。同品质保留原顺序，商店抽取规则不变。
- 修复了 Forge 1.20.1 在生成或加载含幽匿尖啸体或幽匿感测体的区块时可能发生的崩溃。

## 27.1-SNAPSHOT.20

- 调整 13 张立牌的合成配方。所有立牌均在中央使用空白立牌，中下格只需 1 枚指定等级的骰子。游戏大师与吸血鬼改用黄金骰子和 2 个星盘。
- 机械师改用 2 个下界合金锭，怪力侦探保留 2 个铁砧并以蓝色染料替换铁块。龙娘可用龙首或龙息合成。同步调整风水师、教主、小克、魔渊幼体、骇客、少主、小猎手和垃圾桶的材料。

## 27.1-SNAPSHOT.19

- 在原版进度界面加入星之骰戏分页，包含 26 项成长目标与 71 项挑战，涵盖骰战、商店、立牌、筹码、队伍联动及潜能激发。
- 筹码、骰子与立牌收藏各有 4 档里程碑。首次取得新种类后永久计入收藏，消耗或移出物品不会丢失记录。进度由服务端按实际结算结果判定，随玩家存档保存。

## 27.1-SNAPSHOT.18

- 完美树枝更名为完美的树枝。
- 重绘紫色飞星和金色飞星的下落与命中特效。紫色飞星拖出双螺旋，命中时展开紫色光环。金色飞星拖出金色光束，命中时星芒向外迸射。客户端根据起落位置绘制动画，移除沿途逐段发送的粒子包。

## 27.1-SNAPSHOT.17

- 新增优雅之羽、佐茶蛋糕、小蛇玩偶和小鲤鱼玩偶 4 枚泛用筹码，以及惊涛御守、迷幻海鲜汤、古老法杖、剑盾挂坠、精品剑盾和甜点旗帜 6 枚高阶筹码。高阶筹码需要研究院解锁。
- 精品剑盾在开启反击时一次结算额外层数，剑盾挂坠在受击结算后增加反击层数。迷幻海鲜汤按原骰点分为 1 和 6，保留枪匠的锁零。惊涛御守逐张结算自伤，跳过受击无敌帧并保留减伤。

## 27.1-SNAPSHOT.16

- 重做枪匠。破绽仅在与施加者战斗时锁零。施加者攻击或反击命中后获得 1 层反击并移除破绽。进攻骰为 0 时必定闪避。
- 精密技巧取代弱点识破。闪避成功或反击后获得 1 层，每层攻击力 +2、战斗骰点最低值 +1。每分钟减少 1 层，获得时重新计时。默认上限 4 层，LV5 上限 5 层并保留闪避率 +10%。
- 闪避反击不再随受击损耗耐久。成功兑换 1 层反击时消耗 1 张并释放装配费用。同步更新立牌表与卡牌表。
- 反击被对方闪避时，枪匠仍获得 1 层精密技巧。

## 27.1-SNAPSHOT.15

- 肉弹战车使用汉堡、巧克力蛋糕、甜甜圈或奢华大餐后获得 1 层反击。嘲讽只限制攻击目标。汉堡和巧克力蛋糕仍为附近友方恢复 2 点生命值，移除额外的治愈层数。汉堡增加最大生命值的效果保留。
- 同步立牌与卡牌表，补齐闪避反击、甜甜圈、鼓舞和突击挑战。奢华大餐的提示现按实际加成显示立牌 LV4。

## 27.1-SNAPSHOT.14

- 感测装置由史诗降为稀有，物品图标更换为蓝色边框。标记流派和技能效果保持不变。

## 27.1-SNAPSHOT.13

- 破绽和嘲讽直接开启 10 秒反击。其他来源共用反击层数，不设玩法上限。反击期间不重复扣层或刷新计时。主动打出破绽只锁零并开启反击。
- 反击统一使用独立伤害类型，按内置队伍判断敌我。敌对玩家和女仆可触发，友方无法触发。StarEngine 27.1-SNAPSHOT.4 提供 COUNTER 分类。
- 28 张会发放收益或留下外部效果的立牌重新装备时，从重装起按原始冷却计时。只有卸牌者本人受影响。已发出的鼠鼠护盾、反击层数和其他友方收益保留，卸牌时按施放者解除敌方控制。

## 27.1-SNAPSHOT.12

- 提示框按实际效果区分颜色。减伤、缩短冷却和降价等增益显示为绿色，降低自身护甲、增加承伤等代价显示为红色。上班族立牌的攻击力和防御力修正分别按实际数值显示。
- 骰子、立牌和筹码只显示本模组的说明，隐藏 Curios 自动添加的栏位、佩戴标题和属性数值。摩托头盔仍显示防御力 +2、+4 或 +8。
- 修复 NeoForge 26.1.2 上 Curios 15 未应用摩托头盔、速度轮滑、夹心饼干、永动机和黑曜石骰子属性的问题。换骰缩槽时，退回背包的筹码不再残留属性。暂时摘骰会暂停保留槽内的筹码属性，重新佩戴后恢复。永动机加快攻击速度，近战伤害仍按原蓄力计算。

## 27.1-SNAPSHOT.11

- 龙娘发动主动技能时，自身位置响起龙吟。龙息落下时，目标位置播放吐息音效。

## 27.1-SNAPSHOT.10

- 物品提示框中带负号的数值改为红色，覆盖百分比、立牌升级和装备属性。带正号的数值保留绿色。

## 27.1-SNAPSHOT.9

- 活体书页会在飞行中翻动，命中时红印散开，纸屑向外飘落。靠近镜头时隐藏特效。书页的飞行时间、伤害与标记结算保持不变。

## 27.1-SNAPSHOT.8

- 物品提示中带正负号的数值统一显示为绿色，覆盖立牌属性和升级页。修正诅咒之剑的数值颜色，未安装联动模组时不再多留一行。

## 27.1-SNAPSHOT.7

- 重做激光、板砖、轨道炮、定向爆破、轨道轰炸和石中剑-传说的攻击特效，樱花裂空斩按原音效的五个重音连续挥斩，收刀时花瓣飘散。保留护法的状态图标，隐藏会遮挡刀光的增益粒子。

## 27.1-SNAPSHOT.6

- 移除派对社区终端下方的物品栏标题。

## 27.1-SNAPSHOT.5

- 派对社区终端的最小化按钮改为直接关闭窗口，已插入的谜之闪存保留在终端中。

## 27.1-SNAPSHOT.4

- 派对社区终端将顶部的流派按钮改为研究档案列表，展示筹码许可、委托人和解锁进度。点击已解锁的行可重看对话，高阶录音未听完时可从高阶一栏续听。

## 27.1-SNAPSHOT.3

- 三线的 StarEngine 最低版本提高到 27.1-SNAPSHOT.3。支持此后的 27.1 版本，继续排除 27.2 及其预发布版和快照。

## 27.1-SNAPSHOT.2

- 开发构建、测试与发布流程统一为 Forge 1.20.1、NeoForge 1.21.1 和 NeoForge 26.1.2，配套 StarEngine 27.1-SNAPSHOT.2。两条 NeoForge 线保留 FFAPI 兼容。

## 27.1-SNAPSHOT.1

- 三条开发线同步切换至 27.1-SNAPSHOT.1。需要安装 StarEngine 27.1-SNAPSHOT.1 或更新的 27.1 版本，不接受 27.2 系列及其快照。

## 26.4-SNAPSHOT.198

- 新增派对社区终端。默认首次进入存档时每人获得 1 台，也可用铁锭、玻璃板、红石粉、星盘和铜锭合成。开局发放可在通用配置中关闭。
- 谜之闪存仅从战利品箱取得。普通箱默认有 8% 概率产出 1 枚普通闪存，稀有箱默认有 15% 概率产出 1 枚闪存，其中霓虹占 10%。可调整两档概率和额外的稀有箱表。
- 插盘后可接取 5 类共 16 项委托。完成该盘全部委托并结题后开放对应筹码的获取、装备和使用权限。高阶许可在听完或跳过阿尔的录音后生效。个人进度随存档保留，拔盘后仍可推进，已解锁对话可重看。

## 26.4-SNAPSHOT.197

- 史莱姆潜能每次结算仍最多放置 2 只小史莱姆，取消个人放置总数上限，新放置的小史莱姆不再替换原有的。每只自放置起独立计时，10:00 后融化，卸载区块不会暂停计时。

## 26.4-SNAPSHOT.196

- 史莱姆立牌开放潜能激发。每消耗 2 层治愈，在 6 格内的随机地面放置 1 只小史莱姆，每人最多 2 只。任意玩家或女仆拾取后获得 2 层治愈并恢复 4 点生命值。小史莱姆会轻轻起伏，偶尔眨眼。

## 26.4-SNAPSHOT.195

- 新增星光、治愈、标记、充能和高阶五项个人筹码权限，高阶沿用 exclusive_chips 标签中的 6 枚筹码。管理员可用 /astralparty research 查询、授予或撤销权限。
- 未解锁筹码不进入商店，名称和说明显示为乱码，无法拾取或装备。保留物品栏中的旧筹码，撤销权限时自动卸下对应筹码。商店仅补齐失效货位，其他商品保留原位。

## 26.4-SNAPSHOT.194

- 玩家与随从只按星之骰戏内置队伍判定同队和敌对。队长仍可从 FTB Teams、OPAC 和原版队伍批量邀请，每名玩家确认后才入队。保留原版 PvP 和友伤保护。
- 调查阶段、魔女复制和死士复活赠牌统一读取内置队伍名单。需要 StarEngine 26.4-SNAPSHOT.28 或更高版本。

## 26.4-SNAPSHOT.193

- 重做大肥鱼和小克，加入龙娘、哈基米。四张奇特立牌均接入主动、被动、联动、Token 强化与 LV1–LV6 升级。
- 为服务外包和星影按实际扣血或伤害吸收结算，按出牌前的龙鳞计算延迟伤害。生成式龙息使用龙牙骨印法阵。
- 同步三语说明、配方、状态图标和立牌表格。

## 26.4-SNAPSHOT.192

- 新增 AI 娘的 Token 钱包。佩戴者每人提供 30 点团队容量，星光奖励同步入账，离队按个人贡献取回至多 30。物品栏可查看冻结额、设置个人强化和兑换星币。

## 26.4-SNAPSHOT.191

- 队伍管理、简略目视板和确认框换用新队伍界面，采用深色格纹、三星图标和绿粉标签。物品栏入口与各页操作位置保持不变。

## 26.4-SNAPSHOT.190

- 接入 StarEngine 26.4-SNAPSHOT.27 的随从关系。登记后的女仆随主人加入或离开队伍，继承同队和固定敌对关系。未组队时主人和自己的女仆互为友方，不新增队伍或队员。
- 目标选择器、嘲讽、封禁和范围伤害按施法者与随从主人的关系判定。主人不在附近时仍可识别队伍，随从的持骰要求、技能和个人状态保持独立。

## 26.4-SNAPSHOT.189

- 物品栏新增并排的队伍和简略目视板入口。队伍窗口采用终端的深蓝标题栏、立体边框和白色列表。目视板可分页查看本队成员或本服所有队伍。
- 创建时自动生成队名。队长可以随机更换队名和调整队色，也可以在独立的导入页批量邀请 FTB Teams、OPAC 或原版计分板队员。原版名单仅包括在线玩家，每名受邀者须自行确认。
- 队伍服务和存档编解码由 StarEngine 26.4-SNAPSHOT.26 提供。附属可通过 PartyApi 查询关系、发出操作和订阅变化。旧存档保留队名，队伍界面需要服务端和客户端使用配套版本。

## 26.4-SNAPSHOT.188

- 更新前置库至 StarEngine 26.4-SNAPSHOT.25。NeoForge 1.21.1 的内置 GeckoLib 4.9.6 修复了动画中常量旋转表达式的角度转换。

## 26.4-SNAPSHOT.187

- 新增独立队伍。点击物品栏的队伍标签即可创建、改名、选色、邀请、转让队长或管理成员。队长可以批量邀请自己在 FTB Teams 和 OPAC 的正式队员，由受邀人确认加入。
- 立牌联动、友方奖励、转账排序与敌对选择统一使用服务端队伍。非队友默认为中立，主动交战的双方暂时敌对，直到其中一人死亡或下线。队长可指定玩家或队伍建立双向的全队固定敌对。
- 依赖 StarEngine 26.4-SNAPSHOT.24。队伍配置和迁移说明见[独立队伍](docs/features/party-system.md)。

## 26.4-SNAPSHOT.186

- 更换小克的封禁图标，并为受限状态预置新图标。

## 26.4-SNAPSHOT.185

- 新增龙娘的龙牙骨印与龙息特效预览。瞄准 24 格内的生物或地面，输入 `/astralbreath` 预览半径 4 格的效果，或输入 `/astralbreath lv5` 预览 6 格效果。开启光影时也能看清龙头轮廓和紫色吐息。仅自己可见，不造成伤害。

## 26.4-SNAPSHOT.184

- 大侦探立牌可在 LV6 激发潜能。每次施放可点击候选右侧的按钮，将两个候选事件一起刷新 1 次。刷新后按钮消失，原有 15 秒倒计时继续。
- 教主通过降神获得的攻击力和防御力分别向上取整。调酒师使用攻击牌、防御牌、效果牌各 1 张调制时，自身额外获得 2 星币。
- 地雷女施放时若已有至少 4 层爱且上限低于 12 层，效果自然结束时上限提高 2 层，最多提高到 12 层。其余情况仍提高 1 层，最高 32 层。
- 人偶师掷出 6 点与路过友方的奖励各自每分钟可触发 1 次。

## 26.4-SNAPSHOT.183

- 游戏大师的鼠鼠护盾独立拥有 10 点生命值（5 颗黄心）。受到伤害时优先消耗护盾，其他伤害吸收无法为护盾续命。破盾一击仍会被完整挡下，保留其余吸收。

## 26.4-SNAPSHOT.182

- 修女、占星师和绿洲女王立牌升为史诗品质，配方底排两角改用星盘。修女立牌的中下格改用钻石骰子。
- 修女的铁处女持续时间调整为 20 秒，LV5 起为 30 秒。肉弹战车每次反击由缺失生命值提供的额外伤害最多为 10 点。
- 大肥鱼和小克立牌的合成配方改用紫晶骰子。

## 26.4-SNAPSHOT.181

- 护法立牌的樱花裂空斩成功命中时，在目标位置播放刀刃音效。

## 26.4-SNAPSHOT.180

### 小克立牌

- 封禁改用敌对目标选择器。选择 16 格内的 1 个敌对目标，对该目标及其周围 4 格内的其他敌对目标施加封禁。Boss 仍然免疫。移除地面选区和白球预览。

## 26.4-SNAPSHOT.179

### 小克立牌

- 新增奇特品质的小克立牌。封禁可选择 5×5 方形区域，白色半透明球提示瞄准位置。普通敌对生物暂停 AI 和移动，敌对玩家与注册生物仍可原地攻击。Boss 免疫。封禁持续 30 秒，LV5 起为 45 秒，期间被击杀的目标额外掉落 2–4 星币。
- 人造圣女在骰神赐福期间为 16 格内的其他非敌对玩家提供抗性提升 II。特殊关照让同队的大肥鱼无视距离持续获得该效果，并在大口干饭期间触发小克的范围光环。
- 大肥鱼的摸鱼状态改用原版热带鱼图标。
- 修复 NeoForge 26.1.2 启动时因注册苦力怕同步字段而崩溃的问题。封禁期间的引信进度改用临时数据附件同步。
- 修复 NeoForge 26.1.2 开启 Iris 光影时小克的白色选区预览不可见的问题。

## 26.4-SNAPSHOT.178

### 摩托车手立牌

- 无可阻挡命中敌对或中立目标时，会沿摩托车的行驶方向将其向前上方撞飞。击退抗性会减弱这一效果。

## 26.4-SNAPSHOT.177

### 大肥鱼立牌

- 大口干饭随机消耗 1–6 星币，获得攻击力 +5、防御力 +5，持续 2:00。实际消耗 6 星币时额外获得 2 张随机战斗牌。
- 新增联动技能「谁是最强女仆」。发动主动技能时，若有队友装备扫地机立牌和骰子，自身在本次技能期间获得移动速度 +15%。
- 大肥鱼立牌现在可用 2 条热带鱼、3 个黄金星盘、2 个青金石块、1 个空白立牌和 1 个末影骰子合成。

## 26.4-SNAPSHOT.176

### 立牌调整

- 大当家、骇客、绿洲女王、怪力乱神、金鲤、修女和大肥鱼的 LV4 奖励改为攻击力 +3、防御力 +4 和水下呼吸 II。原 LV4 的最大生命值 +4 和火焰保护 I 移除。LV5 恢复各自的技能强化。
- 大当家立牌合成配方底部两角各改用 1 个星盘，中下格保留黄金骰子。

## 26.4-SNAPSHOT.175

### 立牌调整

- 大当家、骇客、绿洲女王、怪力乱神、金鲤、修女和大肥鱼的 LV5 奖励统一改为攻击力 +3、防御力 +4 和水下呼吸 II，原 LV5 技能强化移除。水下呼吸与装备上的同名附魔取较高等级。
- 大当家立牌改为史诗品质。合成配方中下格改用黄金骰子，其他材料不变。

## 26.4-SNAPSHOT.174

### 新增内容

- 新增史诗摩托车手立牌。无可阻挡可在陆地召车并立即骑乘，从起步开始计时。基础时长为 10 秒，发动时已装备战斗牌的每点费用增加 1 秒。LV5 将基础时长提升至 12 秒，撞击伤害额外加 2。
- 撞击敌对或中立目标造成攻击力 ×1.2 的伤害。分开后可再次撞击。蓄势待发使每个不同的敌对目标各缩短下车后的主动技能冷却时间 10%，最多缩短 100%。

## 26.4-SNAPSHOT.173

### 玩法调整

- 摩托车可以驶上 1 格高的台阶、楼梯和连续方块坡，遇到 2 格高墙时停下。车身与骑手会随坡面一同倾斜。

## 26.4-SNAPSHOT.172

### 模组兼容

- 摩托车适配 Yes Steve Model 2.6.5。使用标准人形骨架的模型会随车身起伏并保持骑姿，制服模式继续使用摩托车手制服。

## 26.4-SNAPSHOT.171

### 玩法调整

- 新增可通过命令召唤的摩托车，供骑乘测试使用。默认显示玩家原皮，召唤时添加 `{Uniform:1b}` 可使用摩托车手制服。车轮旋转与骑姿起伏随实际行驶距离变化。

## 26.4-SNAPSHOT.170

### 玩法调整

- 全体事件「取长补短」改为恢复 6 点生命值和造成 6 点伤害。
- 「手牌抹杀」销毁玩家骰子上已装备的所有卡牌，并随机销毁物品栏里 1 张卡牌。
- 「拥挤通道」随机选中 1 名受影响玩家，所有受影响玩家传送到该玩家的位置。
- 「战斗爽」为每位受影响玩家发放 1 张攻击-特大。
- 骰神赐福期间可以装卸卡牌。新装的攻击牌从下次赐福开始参与伤害和耐久结算。新装的防御牌立即提供防御点数，按原规则扣除耐久。

## 26.4-SNAPSHOT.169

### 玩法调整

- 重做护法立牌主动。选择 16 格内的敌对目标并造成 3 点伤害，随后获得攻击力 +4，持续 2:00。施放前剑气不足 3 层时获得 1 层，已有 3 层时消耗 2 层兑换 1 张名刀·嘎呜切。
- 护法 LV5 使主动伤害提升至 5 点，兑换名刀只需消耗 1 层剑气。
- 青之诅咒改为防御力 -4。

## 26.4-SNAPSHOT.168

### 玩法调整

- 新增筹码兑换券。持有兑换券时，购买筹码自动消耗 1 张，星币花费为 0，后续筹码价格不变。主动刷新仍消耗 1 次刷新机会。
- 看板娘累计返还 50 张战斗牌可获得 1 张筹码兑换券。LV5 将所需张数降至 40。
- 新增稀有筹码「循环往复」。从筹码商店购买后绑定玩家，首次装备增加 3 次刷新。计时满 5:00 后获得 1 张筹码兑换券，筹码消失且无法再次获得。

## 26.4-SNAPSHOT.167

### 玩法调整

- 新增全体事件「金钱炸弹」。触发者获得倒计时为 3:00 的炸弹，可通过星币转账传递。爆炸对持有者和 4 格内的生物造成 8 点伤害。
- 新增全体事件「筹码大甩卖」。受影响玩家各获得一次筹码商店刷新，下一次成功购买筹码时减免 5 星币，最低仍为 5 星币。

## 26.4-SNAPSHOT.166

### 玩法调整

- 卡牌商店可向同服其他在线玩家转账。队友排在前面，名字显示为黄色，其他玩家显示为白色。

## 26.4-SNAPSHOT.165

### 玩法调整

- 12 项全服事件统一称为「全体事件」。
- 调查阶段移出公共事件池。队伍内有秘密侦探时，大侦探可抽到该候选。弹卡、阶段效果与立牌联动仅对队伍成员结算。

## 26.4-SNAPSHOT.164

### 玩法调整

- 12 项普通事件改称全体事件。结算范围覆盖同服在线的非旁观玩家，包括其他维度的玩家。
- LV5 大侦探受其他玩家触发的全体事件影响时也获得星币。魔女复制全体事件发给友方的卡牌。

## 26.4-SNAPSHOT.163

### 玩法调整

- 新增死士立牌。正义审判连续攻击三次，从头开始可以在重生后返回死亡位置。不正确使怪物只锁定施加者，并与魔女立牌联动。
- 突击挑战、骇客立牌和死士立牌的传送可触发跃迁引擎，无冷却。

## 26.4-SNAPSHOT.162

### 玩法调整

- 新增魔女立牌。主动从三张商店卡牌中选一张赠予友方，并按牌种提供增益。被动复制符合条件的发牌，并与怪力侦探、人偶师联动。

## 26.4-SNAPSHOT.161

### 玩法调整

- 对调现有立牌的 LV3 和 LV4 奖励。基础属性组合移至 LV3，原 LV3 的伤害、掉落和附魔等奖励移至 LV4。

## 26.4-SNAPSHOT.160

### 玩法调整

- 新增卡牌三选一界面。从玩家可购买的卡牌商店池抽取三张不同的牌，确认后领取其中一张。

## 26.4-SNAPSHOT.159

### 玩法调整

- 新增四张通用牌。甜甜圈恢复生命值，鼓舞为友方提供 2 点攻击力，突击挑战传送到目标身边的安全位置，闪避反击提高骰战闪避率并在成功闪避时提供 1 层反击。
- 攻击-特大和防御-特大的品质调整为史诗。

## 26.4-SNAPSHOT.158

### 玩法调整

- 赏金板保留普通和黄金级骰子、通用卡牌及材料。提高空白立牌权重，空白筹码和奇怪的问号小概率作为奖励出现。
- 在 Bountiful 重载末尾为各悬赏令合入原版、本模组及参与的附属池，排除锦致装饰等其他模组的池和覆盖文件。

## 26.4-SNAPSHOT.157

### 玩法调整

- 筹码商店的品质权重、流派加成、类别加成和位置衰减可通过公开 API 调整，沿用既有默认值。已装备的筹码从抽取池及已保存货架中排除。
- 更新前置库依赖至 StarEngine 26.4-SNAPSHOT.23。

## 26.4-SNAPSHOT.156

### 玩法调整

- 移除卡牌商人、筹码商人的职业、工作站点、交易和专用资源。旧存档里的这两类村民在加载时转为无业村民。

## 26.4-SNAPSHOT.155

### 界面调整

- 筹码商店右上角靠边框右对齐显示已装备的流派图标，同一流派只显示一次。

## 26.4-SNAPSHOT.154

### 玩法调整

- 治愈、星光、标记和充能筹码最多同时装备两种流派，泛用筹码不占流派名额。
- 筹码商店每页最多出现两种流派。装备两种流派后，商店只出售这两种流派和泛用筹码。

## 26.4-SNAPSHOT.153

### 玩法调整

- 重排全部立牌的升级奖励。原 LV6 的属性、掉落、附魔或伤害加成移到 LV3，原 LV3 的技能升级移到 LV5，原 LV5 的两项筹码商店刷新奖励移到 LV6。
- 已按旧规则获得的立牌升级刷新次数保留。同一件旧 LV5 立牌升到 LV6 时，只解锁骰子升级带来的额外刷新。

## 26.4-SNAPSHOT.152

### 玩法调整

- 修订枪匠、骇客、扫地机、护法、忍者、大侦探、风水师、教主、怪力侦探、超天酱、机械师、怪力乱神、金鲤和魔渊幼体的 LV3 技能奖励。
- 立牌技能说明、升级页和立牌表格同步显示修订后的数值及触发条件。

### BUG修复

- 修复未佩戴骰子时立牌技能和佩戴型升级奖励仍生效的问题。卸骰会停用持续加成，选牌、后续结算与队伍奖励也须校验骰子。
- 装备骰子、施放立牌技能和卸下骰子发生在同一游戏刻时，卸骰也会撤回立牌的持续效果。
- 卸载区块期间已结束的白泽赐福与降神，会在受术生物重新加载时清除残留状态。
- 修复两条 NeoForge 线上盾牌完全格挡后，伤害结算仍可能扣血的问题。
- 统一立牌、卡牌、筹码和骰子的说明文案。属性加成使用百分比表示，有名称的状态连同时长一起显示为蓝色。补齐三线的触发条件和数值，修复状态说明中百分号的染色，并更新表格里的卡牌和筹码获取说明。

## 26.4-SNAPSHOT.151

### 玩法调整

- 新增骰战闪避率，初始为 0%。防守骰点较高或为 6 时按闪避率判定。对方被锁定为 0 点时必定闪避。两种肾上腺素筹码在满足生效条件时各提供 20% 闪避率。
- 枪匠施加的「破绽」使双方首次交锋中的目标骰点归零，并开启反击状态。弱点识破由闪避和反击获得，每分钟衰减一层。
- 立牌的主动与被动说明会随物品等级显示升级后的技能数值及新增效果。

## 26.4-SNAPSHOT.150

### 玩法调整

- 立牌升至 LV5 时获得 2 次筹码商店刷新机会。佩戴 LV5 或 LV6 立牌时，骰子升星或升阶额外获得 1 次刷新。8 张返还型立牌的 LV1 返还提高至 10 星币。
- 垃圾桶立牌的 LV6 专属奖励为攻击力 +3、最大生命值 +4 和火焰保护 I。Shift 升级页的 LV6 奖励恢复为一行。

## 26.4-SNAPSHOT.149

### 玩法调整

- 对齐立牌属性图标与数值。Shift 升级页单独显示当前等级或已潜能激发状态，LV5 写明额外获得 2 次筹码商店刷新机会，LV6 将骰子升级奖励与立牌专属奖励分行显示。

## 26.4-SNAPSHOT.148

### 玩法调整

- 立牌的 Shift 升级页显示当前等级与逐级 PVE 奖励，已达成的等级以亮色标出。支持潜能的立牌在底部显示潜能效果，已激发的立牌显示粉色标题。

## 26.4-SNAPSHOT.147

### 玩法调整

- 立牌提示首行用图标显示四项升级加成，随后显示主动技能状态与当前按键。按住 Shift 查看等级奖励与升级材料。

## 26.4-SNAPSHOT.146

### 玩法调整

- 星愿铁砧仅为已实现潜能的 LV6 立牌提供激发配方。其余立牌达到 LV6 后显示满级提示。当前无立牌支持潜能时，魔力晶核及其 JEI 说明会显示这一状态。

## 26.4-SNAPSHOT.145

### 玩法调整

- 攻击-大和防御-大的基础取值范围改为 2～6，攻击-特大和防御-特大改为 3～10，名刀·嘎呜切改为 4～20。

## 26.4-SNAPSHOT.144

### 玩法调整

- 补齐 36 张立牌的 LV6 专属奖励。按立牌分别增加防御力、星币掉落率和抢夺 II，攻击力、最大生命值和火焰保护 I，或远程、枪弹与效果牌伤害。垃圾桶同时获得攻血与伤害两组奖励。佩戴任意 LV6 立牌时，每次完成骰子升级仍额外获得 1 次筹码商店刷新机会。
- 佩戴对应的 LV6 立牌即可使抢夺 II 和火焰保护 I 全局生效，无需佩戴骰子。

## 26.4-SNAPSHOT.143

### 玩法调整

- 枪匠立牌的 LV3 奖励改为将「弱点识破」上限从 4 层提升至 5 层，移除枪弹命中时概率施加「破绽」的效果。

## 26.4-SNAPSHOT.142

### 玩法调整

- 佩戴钻石级或更高级骰子击杀精英怪物时，黄金星盘掉率降至 3%。

### 修复

- 修复 NeoForge 26.1.2 的 12 个骰子升阶配方加载失败，恢复工作台升阶和 LV6 立牌的额外刷新奖励。

## 26.4-SNAPSHOT.141

### 玩法调整

- 三条开发线的末地城与末地船宝箱均可开出黄金星盘。猪灵堡垒、下界要塞、通往末地的要塞、沉船、埋藏宝藏、沙漠神殿、丛林神庙、海底废墟以及第三方结构宝箱也可获得。
- 佩戴钻石级或更高等级的骰子击杀精英怪物时有 10% 概率掉落 1 个黄金星盘，击杀首领必掉 1 个。远古守卫者按精英怪物结算。
- JEI 已补充获取途径。概率和数据包接入方式见[黄金星盘掉落](docs/golden-star-plate-loot.md)。

## 26.4-SNAPSHOT.140

### 玩法调整

- 移除黄金星盘的合成配方。Forge 1.20.1 可在末地城宝箱获得，两条 NeoForge 线仍从不祥宝库获得。
- 移除筹码合成及相应配置与配方解锁，包括复制空白筹码的配方。
- 移除旧手册章节，恋的规则书物品保留，打开时显示重制提示。
- 重排 JEI 筹码商店页。页面宽度为默认合成页的 116 像素，上方显示交易物品，下方显示简化价格。

## 26.4-SNAPSHOT.139

### 玩法调整

- 任意立牌升到 LV5 时，获得 2 次筹码商店刷新机会。
- 装备 LV6 立牌时，每次完成骰子升星或升阶合成，额外获得 1 次筹码商店刷新机会。

## 26.4-SNAPSHOT.138

### 玩法调整

- 佩戴下界之星级骰子击杀凋灵或末影龙也可获得魔力晶核。JEI 已列出适用的两个等级。

## 26.4-SNAPSHOT.137

### 玩法调整

- 新增魔力晶核。佩戴下界合金级标签内的骰子击杀凋灵可获得 1 个，击杀末影龙可获得 3 个。JEI 显示获取方式和用途。
- 在星愿铁砧消耗 1 个魔力晶核可为 LV6 立牌激发潜能。激发状态保存在立牌本体，玩家按立牌种类获得潜能解锁记录。

## 26.4-SNAPSHOT.136

### 玩法调整

- 36 张立牌升到 LV4 后获得各自的属性加成。立牌和骰子同时装备时生效，并与较低等级的奖励叠加。
- 立牌悬浮提示会显示该立牌的 LV4 属性奖励。

## 26.4-SNAPSHOT.135

### 玩法调整

- 36 张立牌在 LV3 解锁各自的技能强化。星愿铁砧和立牌悬浮提示均显示强化内容。
- 精简立牌悬浮提示和手册里的伤害表述与通用冷却说明。

## 26.4-SNAPSHOT.134

### 玩法调整

- 任意立牌成功升到 LV5 时，为升级者增加 3 次筹码商店刷新机会。奖励直接累加到存档余额，可超过普通发放的 5 次上限。商店显示实际余额，每次刷新扣 1 次。
- 刷新余额达到 5 次后，投入空白筹码会提示购买冷却已清除。

## 26.4-SNAPSHOT.133

### 玩法调整

- 实装立牌前两级奖励。LV1 有 18 张立牌提供攻击力 +2，10 张提供防御力 +2，8 张在升级成功后返还 6 枚星币。所有立牌升到 LV2 时获得最大生命值 +2。
- 玩家同时装备立牌与骰子时享受已解锁的属性奖励。星愿铁砧按现有星币发放规则返还奖励。立牌悬浮提示显示两级奖励。

## 26.4-SNAPSHOT.132

### 玩法调整

- 治愈上限改为 20，星光上限改为 30。星币锤以钱包 30 星币为门槛、每次赐福扣 12 星币，额外伤害最高 60。诅咒之剑与美味夹心饼干的攻击力上限分别为 20 和 10。
- 效果牌的实际命中触发魔法箭袋、标记喷罐、忍术飞镖、贯穿之铳和电击手套。魔法箭袋按命中来源返还该卡。电击手套和电磁炮使用粒子、音效与技能伤害表现雷击，范围为 3 格。
- 紫色飞星、金色飞星和石中剑-传说改为技能伤害。石中剑按状态种数加总层数计伤，最低 4 点。电流核心按当前装备立牌最大冷却分六档支付，主动生效时禁止跳过冷却。
- 能量回收器每移动 200 米增加充能，高级速度轮滑的移速加成为 20%。筹码悬浮提示与手册说明同步。
- 游戏范围按空间直线距离和所列半径判定，每格等于一米。魔渊区域以触须为中心，半径 2.5 格。

## 26.4-SNAPSHOT.131

### 玩法调整

- 枪匠的「弱点识破」每 2 分钟减少 1 层。每次触发加层都会重置倒计时，满 4 层时也会刷新。

## 26.4-SNAPSHOT.130

### 玩法调整

- 枪匠主动施加永久「破绽」。带破绽的目标攻击枪匠佩戴者时，佩戴者闪避并反击一次，消耗目标的破绽。闪避、反击和成功施加破绽各获得一层「弱点识破」，每分钟减少一层。
- 更换星愿铁砧的 SIGN / DICE 按钮图标，并对齐点击区域。

## 26.4-SNAPSHOT.129

### 玩法调整

- 立牌使用各自的主动技能基础冷却。经商、扫地机、枪匠、怪力侦探和多萝西为 2:00，其余立牌为 3:00。金鲤和蛟龙施放成功后立即开始冷却。
- 扫地机、护法、吸血鬼、大当家、骇客、风水师、教主、人偶师、地雷女、怪力乱神、调酒师、修女和大肥鱼在主动效果结束后开始冷却。风水师、教主和调酒师跟踪所选目标的效果。调酒师未施加「调制」时立即开始冷却。

## 26.4-SNAPSHOT.128

### 玩法调整

- 扫地机每步行 500 米交替增加攻击力与防御力，各最多 10 点。能量过载保留移速及护甲调整，移除随机药水效果。
- 看板娘每返还 50 张注册战斗牌兑换一个随机筹码。防御牌、「全力攻击」和注册的专属战斗牌均在返还与统计范围内。
- 大侦探只在自己触发事件时获得星币。占星师的虚弱印记奖励要求另一名玩家完成击杀。
- 吸血鬼的主动持续 2:00，击杀最大生命至少 20 的目标时恢复最后一击伤害的一半，受到敌对攻击时每 5 秒最多结算一次受伤回复。磨刀石与肾上腺素忽略生命阈值。
- 秘密侦探攻击被标记的目标时追加 3 点伤害。骇客传送到敌对目标附近、完全隐身 30 秒，攻击解除并获得 2:00 的 6 点攻击力。骰神赐福结束时根据 6 格内的敌对生物和完全隐身重新判定攻防与战斗牌奖励。
- 风水师、教主可选择女仆等注册生物。白泽赐福和降神在目标第一次有效攻击后开始计时。
- 人偶师漂浮持续 30 秒；超天酱在攻击与受击两侧建立粉丝关系；地雷女拥有 4 点防御力，主动提供 10% 移速。怪力乱神由一半充能提供攻击力和移速，持续 2:00；调酒师提供迅捷 I。
- 魔渊幼体的首次施印提高攻击力并刷新 2:00 时限，渊蚀印记由首次施印者持有。监守者伤害减半，幽匿保护覆盖感测体和尖啸体。垃圾桶攻击力加成上限为 10。忍者和机械师文案分别使用「魔法伤害」和「技能伤害」。

## 26.4-SNAPSHOT.127

### 玩法调整

- NeoForge 26.1.2 的经商立牌可远程打开卡牌商店，由商店结算「传奇商人」。大侦探立牌在「事件选择」界面从两个全体事件中选择一个。

### BUG修复

- NeoForge 26.1.2 的史莱姆受击间隔为 15 秒，机械师主动基础冷却为 3 分钟，教主只通过获得和装备攻击牌累积狐光。
- 修复立牌锁定结束结算、骇客重登后的隐身时钟，以及临时战斗牌扣耐久时丢失所有者的问题。
- 补齐怪力乱神对吸附目标的骰战加成、吸血鬼按扣除吸收后的伤害回血、修女重击清层、敌对受击判定、立牌星币入钱包和战斗属性 API 接线。
- 调查阶段触发后，大侦探的星币和调查员的活体书页按常规事件范围发放，覆盖触发者的队伍与周边玩家。三线补齐秘密侦探的隐匿提示和手册说明。

## 26.4-SNAPSHOT.126

### 玩法调整

- 立牌等级随物品保存。可在星愿铁砧通过 CHIP 绑定已装备立牌，或手动放入立牌，将其从 0 级逐次升至 6 级。
- 六次升级固定消耗 3、6、9、12、15、18 级经验和 15、20、25、30、40、50 枚实物星币，另需依次提供 1、3、6 个星盘、2、5 个黄金星盘、1 个下界之星。
- 立牌提示显示等级和下一阶消耗，6 级达到潜能激发所需等级。Java API 通过 StarEngine 26.4-SNAPSHOT.21 公开同一份进度和消耗。

## 26.4-SNAPSHOT.125

### 玩法调整

- 星愿铁砧新增 CHIP 和 DICE 按钮，可绑定已装备的立牌或骰子。绑定骰子后从物品栏取用升星材料并显示预览，双击结果可直接为饰品栏内的骰子升星。再次点击已选按钮可撤销并退回材料。
- 手动放入骰子时仍可拖出结果，也可双击把结果收回物品栏。立牌可放入铁砧，升级规则将在后续加入。

## 26.4-SNAPSHOT.124

### 玩法调整

- 将主线 1.6.4 的数值与反馈改动移植到 Forge 1.20.1 和 NeoForge 两线。深渊试剂在周期结算实际回血时提供等量吸收，最多补到 20 点。
- 安全气囊与磨刀石触发保命时播放不死图腾音效，分别显示白色和褐色粒子。末影骰子、安全气囊与磨刀石通过带屏障的图标显示保命冷却。
- 复用主线的无边框筹码和效果牌状态图标。

### BUG修复

- 卡牌商店、筹码商店和抽奖盒的冷却跨死亡保留。卡牌商店同时保留当前货架、转账限制和商店大酬宾，大酬宾显示促销倒计时。
- 立牌主动技能的冷却跨死亡保留。因死亡中断的技能结算冷却或保留原锁定截止刻。诡异骰子在技能正常完成时给予治愈。
- 问题外卖在生效、第 5 秒和第 10 秒各造成 2 点伤害，第 15 秒结束。短暂离线或重登保护可延后伤害，延后的伤害仍间隔 5 秒，并受本轮 15 秒截止时间限制。覆盖效果会取消前一轮的待结算伤害。奇怪的问号将事件等待时间向上取整为整数秒。

## 26.4-SNAPSHOT.123

### 战斗

- 普通生物近战攻击未装备骰子的玩家时，双方骰点固定为 1。玩家装备骰子后，与普通生物进行符合判定的近战时双方正常掷骰。
- 玩家、女仆及其他注册参战生物使用合规近战武器相互交战时，各自按装备结算骰点。有骰正常掷骰，无骰固定为 1。
- Forge 的末影骰雨中或水下受伤倍率在护甲与魔法减免之后、伤害吸收之前结算一次。
- 第四诅咒对进攻骰点和攻击牌点数的削弱在 Forge 为 50%，在 NeoForge 为 40%。命运的指引只减半佩戴七咒之戒的受击者因第一诅咒多承受的伤害。
- 佩戴七咒之戒并拥有弱点识破时，枪匠临时免除第三诅咒的护甲和韧性惩罚。弱点识破消失或卸下立牌后，惩罚立即恢复。

## 26.4-SNAPSHOT.122

### 战斗

- 先计入立牌、筹码和效果牌的固定攻防，再计入装备与命中权重。固定防御在护甲达到上限时仍完整生效，Apothic 面板的基础防御显示装备项。
- 属性修饰、抗性与保护附魔分别计算。玩家、生物和反击使用同一套对骰防御结算。
- 战斗牌点数最后计入攻防，全力攻击将完整攻击力乘以 1.5 后向上取整。

## 26.4-SNAPSHOT.121

### 效果牌

- 狂暴、王之力和岿然不动每次成功使用升一级，III 级时阻止继续使用。狂暴每级追加 3 点骰战伤害并多承受 1 点伤害，持续 2:00。王之力每级追加 5 点骰战伤害，每次使用承受 4 点自伤，持续 3:00。岿然不动每级防御力 +6，持续 2:00。
- 三个状态图标沿用卡面主体并移除绿色边角框。

## 26.4-SNAPSHOT.120

### 战斗

- 状态效果的正向攻击加成并入骰战的现有额外伤害。力量按原版每级 +3 结算一次，虚弱仍降低基础攻击力。

## 26.4-SNAPSHOT.119

### 战斗

- 骰战按命中目标计算附魔和神化词缀、宝石的攻击力加成。原版暴击倍率只作用于基础攻击段。接入 Apothic Attributes 当次命中的暴击增幅。

## 26.4-SNAPSHOT.118

### 战斗

- 骰战和反击的减伤前伤害最低为 1 点，即使攻击力低于防御力。减伤仍可将伤害降至 0。

## 26.4-SNAPSHOT.117

### 筹码

- 移除安全气囊的反击。触发时，生命值不足 20 的玩家恢复至 20，最高恢复到生命上限。

## 26.4-SNAPSHOT.116

### 战斗

- 移除通用真伤类型。绯红骰子掷出 1 和符卡-祸的周期厄运统一使用自伤来源。自伤无视护甲，可被减伤抵消，遵守原版受击无敌帧。

## 26.4-SNAPSHOT.115

### 战斗

- 立牌技能的直接伤害归为技能伤害。伤害效果牌和直接造成伤害的筹码使用各自的本模组魔法伤害源。
- 原版与其他模组的法术伤害归入 `external_magic`。魔法增伤与相关命中效果只对本模组魔法生效。
- 移除枪械魔法增伤设置与停用的远程增伤代码。同步更新中、英、日文提示和死亡消息。

## 26.4-SNAPSHOT.114

### 战斗

- 本模组的魔法与技能伤害默认穿透护甲、盾牌、抗性、保护附魔和内置固定减伤，遵守原版受击无敌帧。
- 远程与枪弹的增伤直接加进同一次命中，合计值默认经过护甲、抗性和保护附魔。开启枪械联动后，已归类为枪弹的命中可获得增伤。

## 26.4-SNAPSHOT.113

### 战斗

- 每次命中只判定一次伤害分类和骰战资格，供结算、注册减免和伤害钩子共用。
- Forge 玩家扣血后会触发 `POST` 伤害钩子。嵌套命中各自报告实际扣血量。

## 26.4-SNAPSHOT.112

### 战斗

- 反击使用独立伤害类型。以当前攻击力、按主动攻击规则掷出的攻击牌点数和 1d6 对抗目标的防御力与防御骰。反击伤害在减伤前最低为 1。反击不会触发骰神赐福。

## 26.4-SNAPSHOT.111

### 战斗

- 魔法伤害与联动加成一同遵循原伤害源的护甲规则。本模组的伤害效果牌默认无视护甲。

## 26.4-SNAPSHOT.110

### 联动

- Apothic Attributes 面板新增反击基础伤害、近战闪避率、固定减伤和数据包通用减伤率。

## 26.4-SNAPSHOT.109

### 联动

- Forge 和 NeoForge 的 Apothic Attributes 面板新增基础攻击力、基础防御力、伤害效果牌通用的基础魔法伤害加成、立牌主动技能冷却时长、效果牌冷却时长和单轮效果牌上限。

## 26.4-SNAPSHOT.108

### 战斗

- 服务端数据包支持八类伤害注册，可分别调整来源的护甲穿透与无敌帧。
- 可按来源、类别及受击实体类型注册减伤和免伤。筹码与立牌的固定减伤和保命处理也可以按伤害源设置。

## 26.4-SNAPSHOT.107

### 战斗

- 玩家与注册生物在装备骰子并持有合格武器时发起骰战。普通生物攻击玩家或注册生物时必定进入骰战，未佩戴骰子的玩家或注册生物固定以 1 点防御骰结算。车万女仆即使未佩戴骰子也具有注册生物的骰战身份。
- 近战伤害统一按攻击力减防御力结算，下限为 0。骰战中，双方骰点分别计入攻击力和防御力。普通近战直接使用攻防属性。
- 数据包可通过 `astral_dice:melee` 伤害类型标签接入直接近战伤害。

## 26.4-SNAPSHOT.106

### 骰战

- 玩家骰战初始攻击力和防御力均为 0。武器伤害和护甲加成仍计入对应数值。
- 斧、镐、锹、锄等普通工具退出骰战武器判定，饕餮之锅和森罗物语的炒锅仍可参与骰战。
- 前置 StarEngine 更新至 `26.4-SNAPSHOT.20`。

- 贯穿之铳读取玩家防御力时沿用 HUD 的取整方式，避免在整数边界少算 1 点。

### BUG修复

- 修复 NeoForge 1.21.1 和 26.1.2 安装 Forgified Fabric API 时，战利品箱、试炼宝库和生物战利品表丢失星之骰戏奖励池的问题。
- 修复 NeoForge 26.1.2 的箱子和生物重复发放星盘的问题。不祥宝库单次最多产出一枚金色星盘。

## 26.4-SNAPSHOT.105

### BUG修复

- 单槽箱的赠礼骰子按原版抛出高度和方向生成，世界成功接收掉落实体后才记录为已发放。

## 26.4-SNAPSHOT.104

### BUG修复

- 单槽埋藏宝箱已装有空白筹码时，首箱赠礼骰子掉落在玩家身边，筹码留在箱内。
- CurseForge 全量上传涵盖当前引用实际存在的线路。定向补传遇到缺失的目标线路时会明确报错。

## 26.4-SNAPSHOT.103

### BUG修复

- 战斗牌可放入类型和费用符合要求的空槽。每张牌保留自己的耐久，已装备的牌留在原槽。
- 卡牌界面和战斗 HUD 共用攻防计算。HUD 在装卸牌时同步更新并显示区间下限，固定值牌按标注值计算，名刀的显示下限为 1。
- 暗影突袭加入随机战斗牌池，秘密侦探和其他从该牌池发放的奖励均可抽到。
- 埋藏宝箱即使战利品超过空槽也会保留 1 枚空白筹码。常规和末地城战利品箱的空白筹码概率从 3% 提高到 6%。

### 正式版同步

- 合入 Astral Dice 1.6.0 正式版增量、发布说明及三线 CI 产物检查。详见 [1.6.0 玩家更新日志](release/1.6.0/PLAYER_CHANGELOG_ZH.md)。
- 自 1.6.0 起，`multi-main` 和 `multi-dev-next` 独立更新。开发快照继续需要 StarEngine `26.4-SNAPSHOT.19` 或以上版本，且低于 `27.0.0`。

## 26.4-SNAPSHOT.102

### BUG修复

- 恢复取出星愿铁砧产物时的音效，并将末影传送门音量降低 30%。
- 更新魔渊幼体立牌提示，反映当前的触须仇恨和渊蚀印记机制。
- 恢复 Forge 1.20.1 的战利品注入，并修正三条线路的空白筹码和星盘掉率。普通箱中空白筹码为 3%、星盘为 1%，末地城箱中空白筹码为 3%。
- 修复看板娘立牌主动技能的星币奖励。每张实际进入背包或副手的攻击牌或防御牌奖励 1 枚星币。开启自动入账时，超出钱包容量的部分按实物星币发放。动作栏统计钱包、背包或副手实际收到的星币。
- 恢复战斗 HUD 防御图标的原图比例，实体信息浮窗继续显示满盾、半盾和空盾。

### 安装要求

- 需要 StarEngine `26.4-SNAPSHOT.19` 或以上版本，且低于 `27.0.0`。

## 26.4-SNAPSHOT.101

### 本线

- 魔渊触须第二版（从主线 pre.5 移植）：三线 `SykeTentacleEntity` 移除攻击触手时的 1 点反伤；普通敌对生物保持对触手的仇恨；精英/Boss 攻击触手时先施加/叠加渊蚀印记，再把仇恨转给印记实际绑定者（该玩家在线、存活且同维度时）。owner 离线、死亡或跨维度时不改目标。
- 修复触须攻击动画不停止：三线 `sykestentacle.animation.json` 的 `animation.tentacleattack` 由 `loop: true` 改为 `false`，攻击动画只播放一次。
- 修复 NeoForge 1.21.1 星愿铁砧界面不显示物品 tooltip：`AstralAnvilScreen.render` 在 `super.render` 后补 `this.renderTooltip(guiGraphics, mouseX, mouseY)`，输入槽与背包槽恢复原版提示；26.1.2 不受影响。
- 修复快捷栏移出工具后攻击力读数短暂包含武器加成：三线 `DiceCombatModifiers.attackDamageExcludingHeldWeapon` 始终从 `AttributeInstance` 重算，并排除当前与上一 tick 的手持武器修饰器（`LAST_HELD_WEAPON_MODIFIERS`，`WeakHashMap`）。
- 修复 NeoForge 26.1.2 触须无法被敌对生物选为目标：构造器 `setInvulnerable(true)` 会使 `canBeSeenAsEnemy` 返回 false；新增 `canBeSeenAsEnemy()` 返回 `isAlive() && !isRemoved()`，保留伤害免疫并恢复可被选为目标。
- 版本号：三线 `mod_version` 统一 `26.4-SNAPSHOT.100+<loader>` → `26.4-SNAPSHOT.101+<loader>`；`starengine_version` 保持 `26.4-SNAPSHOT.18`。
- 本批验收通过三线构建，产物为 `astral_dice-26.4-SNAPSHOT.101+<loader>.jar`。未实机，未推送、打标签或发布。

## 26.4-SNAPSHOT.100

### 本线

- 修复 lingling_sign（怪力乱神）立牌配方：中心 R 原为 `minecraft:redstone_block`，现改为 `astral_dice:blank_sign`；形状 `PDP/DRD/PTP` 与其它材料不变。2026-11-22 用户裁决覆盖 `.99` 中的红石中心冻结例外，本配方此后按通用立牌规则执行。
- 三线 datagen 源（`ModRecipeProvider.java`）与生成的配方/进度 JSON 同步重生成：5 条配方 + 5 条进度共 10 个文件；所有 `lingling_sign.json` 的 `key.R` 为 `astral_dice:blank_sign`，进度条件为 `has_blank_sign`。
- 数据生成结果，`:neoforge-1.21.1:runData` BUILD SUCCESSFUL（16.8 s）、`:neoforge-26.1.2:runServerData` BUILD SUCCESSFUL（13.9 s）。`:forge-1.20.1:runData` 已写出 2 个变更文件（配方 + 进度），但 Gradle 进程在 HashCache 后未退出，420 s 时终止；生成 JSON 已逐条核对。
- 门禁/构建：`python scripts/verify/verify_crafting_recipe_uniqueness.py` -> `RECIPE_UNIQ: OK`，P0 shaped=115 / shapeless=6 / collisions=0；`./gradlew build --offline` BUILD SUCCESSFUL（11 s，44 actionable tasks，29 executed），产出三份 `astral_dice-26.4-SNAPSHOT.100+<loader>.jar`。
- 三线 `mod_version` 统一到 `26.4-SNAPSHOT.100+<loader>`；`starengine_version` 仍为 `26.4-SNAPSHOT.18`。诚实边界：未跑实机；未 push、未打 tag、未发布。

## 26.4-SNAPSHOT.99

### 本线

- 修复 souri_sign（金鲤）、al_sign（少主）、inkshadow_sign（小猎手）三条立牌配方：中心槽 C 原为 astral_dice:blank_chip，现改为 astral_dice:blank_sign；三线 datagen 源与生成的配方/进度 JSON 同步重生成，解锁条件改为 has_blank_sign。逐线审计 36 条立牌配方，未再发现其他 blank_chip；lingling_sign 保持既有的冻结红石中心配方。
- 三线 mod_version 统一到 26.4-SNAPSHOT.99+<loader>；starengine_version 仍为 26.4-SNAPSHOT.18。
- 数据生成结果，:neoforge-1.21.1:runData 退出码 0；:neoforge-26.1.2:runServerData BUILD SUCCESSFUL（16 s），写出 6 个文件。:forge-1.20.1:runData 已写出 6 个变更文件（HashCache ... written: 6），但 120 s 的 harness 上限截断了 Gradle 汇总，未取得最终 BUILD SUCCESSFUL 行；生成 JSON 已核对。
- 门禁/构建：python scripts/verify/verify_crafting_recipe_uniqueness.py -> RECIPE_UNIQ: OK，P0 shaped=115 / shapeless=6 / collisions=0；三线生成的所有 *_sign.json 均不含 astral_dice:blank_chip；./gradlew build --offline BUILD SUCCESSFUL（12 s，44 actionable tasks，30 executed），产出三份 astral_dice-26.4-SNAPSHOT.99+<loader>.jar。
- 诚实边界：未跑实机；本次只在 datagen JSON、配方唯一性门禁与构建层验证。未 push、未打 tag、未发布。

## 26.4-SNAPSHOT.98

### 本线

- 修复 NeoForge 26.1.2 的 `astral_dice:astral_anvil` 无序合成配方：`neoforge-26.1.2/src/main/resources/data/astral_dice/recipe/astral_anvil.json` 的 `ingredients` 仍是 1.21.1 的对象写法（`{"item":"..."}`），26.1.2 要求 ingredient 字符串，导致 `No key neoforge:ingredient_type` / `List is too short`，配方被丢弃。现改为 `"minecraft:anvil"`、`"astral_dice:star_coin_bag"`（两次）。
- 三线 `mod_version` 统一到 `26.4-SNAPSHOT.98+<loader>`；`starengine_version` 仍为 `26.4-SNAPSHOT.18`。
- 验证：`:neoforge-26.1.2:classes --offline` BUILD SUCCESSFUL（8 s，EXIT=0），构建产物 JSON 已是字符串数组。专用服务端（`:neoforge-26.1.2:runServer`）启动 `testworld`：`Loaded 1578 recipes`（旧 `mt_server_gen.log` 为 1577）；`RecipeManager.byKey(Identifier.parse("astral_dice:astral_anvil"))` 返回 present；`latest.log` 不再出现 `Couldn't parse data file 'astral_dice:astral_anvil'` / `No key neoforge:ingredient_type` / `List is too short`；`AstralDiceApi.isContentFrozen()` 为 true，服务已安装。检查后已收停服务端；未 push、未发布。
- 诚实边界：26.1.2 的 `ShapelessRecipe#getIngredients()` 在 AutoJS Rhino 桥下不可调用，因此 ingredients 列表以构建产物 JSON + 解析错误消失为准，未读取运行期 ingredient 列表。

## 26.4-SNAPSHOT.97

### 本线

- P2 归属批 C（用户 2026-11-19 裁决「constants拆分，下一批做」）。25 个星骰内容常量与 `cardCostForStar(int)` 从库 `com.merlinkitsune.starengine.component.GameplayConstants` 搬到 common 新类 `com.merlinkitsune.astral_dice.component.AstralGameplayConstants`，全部 `public static final`。库只保留通用 seam（actionbar、队伍开关、目标半径、枪械伤害、首次加入规则书）；`GameplayConfigValues` 仍为 7 字段。
- 179 个 Java 文件改写（143 个纯内容 + 36 个混用）：纯内容文件改 import 到新类；混用文件保留库 import，仅内容符号改走新类。615 insertions / 579 deletions。两个派生 tick 字段（`SIGN_ACTIVE_COOLDOWN_TICKS`、`DICE_BLESSING_DURATION_TICKS`）在新类里是常量表达式，三处 `applyConfig` 调用点未改。
- 三线依赖 StarEngine `26.4-SNAPSHOT.18`，版本范围为 `[${starengine_version},27.0.0)`。
- 验证：库 `.18` 已 clean 发布；三份库 jar 用 `javap` 确认无内容字段与 `cardCostForStar`。本仓三线 `clean assemble --offline` BUILD SUCCESSFUL（26 s，EXIT=0）；三份 `astral_dice-26.4-SNAPSHOT.97+<loader>.jar` 均含 `AstralGameplayConstants.class`（25 个 `public static final int` 字段）、未打包库侧 `GameplayConstants`，依赖区间为 `.18`。`work/verify_c.sh` 返回 0。
- 诚实边界：本批未跑实机。搬迁保值且已过编译；配置重载读的仍是未变的 7 字段 record，但实机配置推送与全部改写引用尚未在运行期复证。TLMDice 不引用这些类，未改。

## 26.4-SNAPSHOT.96

### 本线

- P2 归属批 A+B（用户 2026-11-19 裁决「先做AB」；Wallet 留库，GameplayConstants 拆分推迟）。18 个星骰 `MobEffect` 子类从 `starengine.effect` 搬入 `com.merlinkitsune.astral_dice.effect`；`Rarity` 从 `starengine.item` 搬入 common 的 `com.merlinkitsune.astral_dice.item`；三条线各自的 `AstralRarities` 平台接线路搬入同线 `com.merlinkitsune.astral_dice.item`。
- 45 个 Java 文件改到新包名，并清掉 95 条同包冗余 import（每线 18 条 effect import + `ChipReadyEffect` 1 条）。两份 NeoForge `META-INF/enumextensions.json` 各 5 条现指向 `com/merlinkitsune/astral_dice/item/AstralRarities`；若留下旧路径，`Rarity` 类加载时会启动失败。
- 三线依赖 StarEngine `26.4-SNAPSHOT.17`，版本范围为 `[${starengine_version},27.0.0)`。
- 验证：库 `.17` 已 clean 发布，三份 jar 均不含被搬走的类。本仓三线 `clean assemble --offline` BUILD SUCCESSFUL（26 s，EXIT=0）；三份 `astral_dice-26.4-SNAPSHOT.96+<loader>.jar` 均用 `work/verify_ab.sh` 检查 —— 新 effect/Rarity/AstralRarities 类存在、旧 `starengine` 路径不存在，三个 jar 全部 `AB_VERIFY_OK`；六条源码根上的旧 FQN 残留 grep 为空。
- 诚实边界：本批未跑实机。`Rarity` / `AstralRarities` 除包名外行为未改；NeoForge 枚举扩展目前只在 jar/资源层取证，仍需一次真实启动做最终确认。`GameplayConstants`（C 批）与 `StarCoinWalletState` 按裁决未动。

## 26.4-SNAPSHOT.95

### 本线

- P0 归属修正：只有本模组使用的平台抽象搬回本模组。`com.merlinkitsune.starengine.api.astral.platform.AstralDicePlatform`（207 行、29 个 default）迁到 `com.merlinkitsune.astral_dice.platform.AstralDicePlatform`；库内不再有任何 `api/astral/platform` 类型，也删掉了指向它的两条未使用 import。它本来就不是门面契约：附属应继续调用 `AstralDiceApi`，不要碰平台类型。
- NeoForge 26.1.2 移除本地的 `PartyRelations`、`EliteTargets`、`HoldToSelect` 和 `SelfTargetable`，改用 StarEngine 的实现。
- 三线依赖 StarEngine `26.4-SNAPSHOT.16`，版本范围为 `[${starengine_version},27.0.0)`。
- 验证：三线 `assemble --offline` BUILD SUCCESSFUL（37 s，EXIT=0）；逐 jar 检查，均不含 `astral_dice/combat/PartyRelations.class`、`event/EffectTimerGuard.class`、`combat/EliteTargets.class`、`target/HoldToSelect.class`、`target/SelfTargetable.class`（增量编译残留已排除）；三条改动源码根上的残留 FQN grep 为空；NeoForge jar 636 个 class 条目、Forge jar 660 个。
- 本批未进行实机测试。

## 26.4-SNAPSHOT.94

### 本线

- API 归属翻转（用户约定 2026-11-19：main 线跟随 main 库、dev-next 线跟随 next 库，禁止跨区；API 一律放 StarEngine，主模组只做实现）。对外契约整批离开主模组 jar：36 个接口/枚举从 `com.merlinkitsune.astral_dice.api.*` 搬到 `com.merlinkitsune.starengine.api.astral.{client,combat,data,event,choice,platform,playerlike}`；`AstralDiceApi` 改为库侧门面 + 新增 `AstralDiceService` SPI（保留 100 个方法；摘掉 `platform()` 与已弃用的、返回模组内部类型的 `registerDiceTier(String,Supplier,int,IntUnaryOperator)`）；主模组提供 `apiimpl.AstralDiceServiceImpl`，三线 `AstralDiceMod` 构造器在平台 install 之后立即装入门面。主模组 jar 里不再有任何 `api/` 包。
- 拆掉两处契约里的模组耦合：`CardChoiceType.matches(ItemStack)` 改为委托新门面方法 `matchesCardChoice(type, stack)`（由主模组用 `ModItems` 实现）；`AstralEvent` 的 javadoc 不再链接主模组的 `AstralEventSystem`。
- `AstralEvent` 在两条线用 `ResourceLocation`、26.1.2 用 `Identifier`，库侧因此把它放在 `common/src/main/java-rl` 供两条线编译，26.1.2 线另用一份仅两个字段类型不同的专用副本。
- 三线依赖 StarEngine `26.4-SNAPSHOT.15`，版本范围为 `[${starengine_version},27.0.0)`。
- 三线离线构建成功。逐包核对 StarEngine 依赖范围，库侧的 `api/astral` 均通过编译。26.1.2 使用 Identifier，另两线使用 ResourceLocation。
- 复查时顺带修掉一个真实的构建元数据缺陷：`generateBuildInfo` 没有声明对 `compileJava` 的依赖，`clean` 构建时会与 `jar` 并行、把 `classCount` 写成 0（增量构建因为读到上一轮旧 class 反而"正常"）。现已在 `neoforge-1.21.1/build.gradle` 与 `forge-1.20.1/build.gradle` 加 `dependsOn tasks.named("compileJava")`，两份产物的类数分别为 635 / 659，与 jar 实际 class 数一致。同时把 `gradle.properties` 里的本机 JDK 路径修正到实际存在的安装（Zulu 21 的 `bin/` 已丢失）。
- 诚实边界：对附属是源码级/二进制级破坏性改动（import 变、`AstralDiceApi.platform()` 消失）；门面未安装时任何调用抛 `IllegalStateException`，安装发生在 mod 构造期，附属不得更早调用。本批未跑实机。

## 26.4-SNAPSHOT.93

### 本线

- 对外 API 收口，不留别名：附属可见类型统一收到 `com.merlinkitsune.astral_dice.api.*`。三线同步搬迁 —— `event.api.*` → `api.event.*`（5 个类型）、`choice.CardChoiceType` → `api.choice.CardChoiceType`、`platform.AstralDicePlatform` → `api.platform.AstralDicePlatform`。库侧同样把 `target.TargetType` → `api.target.TargetType`、`combat.HostileTargets` → `api.combat.HostileTargets`；本体 231 个源文件改引用，库内调用点一并改完。附属与 KubeJS `Java.type` 字符串需同步改 import。
- 三线依赖 StarEngine `26.4-SNAPSHOT.14`，版本范围为 `[${starengine_version},27.0.0)`。
- 修掉一处真实不同源：`AstralDiceApi.diceTierIds()` 读库侧 `DiceTiers`，而 `diceTierViews()` 读本体 `DiceTierRegistry`，导致 id 列表可能漏掉已注册的可玩骰面、又混进仅库侧的弃用档位。现统一读 `DiceTierRegistry`，与视图同源。
- `AstralDiceApi` 类 javadoc 补上「附属须同时依赖 `astral_dice` 与 `starengine` 两个 jar」以及新包路径说明。
- 验证：三线 `assemble --offline`（JDK 21）BUILD SUCCESSFUL、无 `error:` 行；三个 `build/libs` 均产出 `astral_dice-26.4-SNAPSHOT.93+<loader>.jar`；`jar tf` 确认 `astral_dice/api/{event,choice,platform}/` 存在，且无残留 `astral_dice/event/api/`、`astral_dice/choice/CardChoiceType.class`、`astral_dice/platform/AstralDicePlatform.class`；包内 `neoforge.mods.toml` 的 starengine 依赖为 `versionRange="[26.4-SNAPSHOT.14,27.0.0)"`。
- 诚实边界：对附属是源码级/二进制级破坏性改动（类名变了，不提供过时桩）。受影响仅限被搬的类型 —— `combat.TargetCategory`、`api.playerlike.*` 与门面签名不变，只用 `AstralDiceApi` 的消费方重编即过。

## 26.4-SNAPSHOT.92

### 本线

- 修掉 B2 战斗门面的静默空转：`AstralDiceApi.registerSpellDamageModifier(...)` 转发到 `AstralDicePlatform.registerSpellDamageModifier`，而那个 default 方法是空实现，三线平台实现又都没覆写它。调用照样打 `AP_COMBAT_API: registered=spell_damage_modifier`，但 `SpellDamageRegistry.registerModifier` 根本没被调到，附属模组注册的加成被无声丢掉。三线现均补上覆写并转调 `CombatApiAdapters.registerSpellDamageModifier`，与 `registerSpellDamageMatcher` 既有形状一致。
- 由 LT-4 实机断言发现：经门面注册 +40 修饰器后 `SpellDamageRegistry.modifiers()` 仍是 10，任何法术伤害都没有加成；直接走内部注册的路径不受影响，所以 B2 批次从源码面看是正常的。
- 验证（实机，neoforge-1.21.1 开发端，超平坦存档 `testworld`，护甲 0、MAX_HEALTH 1000 的尸壳，伤害经 `/damage ... by @s` 注入）：基线 `player_attack` 10 → 990；经门面注册 +40 但没有 matcher → 仍 990；注册 `msgId == player` 的 matcher 后 → 950；换成不被匹配的 `mob_attack` → 990。`SpellDamageRegistry.modifiers()` 从 10 变成 11 —— 修前停在 10，正是这条读数暴露了缺陷。
- 真实法术对照，同一只尸壳、同一发法术（`irons_spellbooks:firebolt` 等级 1）：无修饰器 1000 → 992（8 点）；经门面注册 +40 后重新施放 1000 → 952（48 = 8 + 40）。该伤害已被内置 `fire_magic` matcher 命中，无需自定义 matcher。
- 诚实边界：`SpellDamageModifier.onHit` 无法在探针里取证 —— Rhino 的 `JavaAdapter` 不覆写接口 default 方法（直接调 `m.onHit(view, 1)` 返回 `undefined` 并走空实现）。`isActive` / `apply` 是抽象方法、覆写正常且已断言；`onHit` 需要 Java 侧实现者。

## 26.4-SNAPSHOT.91

### 本线

- 类型整理（API 覆盖计划的 B6 批，S2/S3）：新增 `api/data/DiceTierView`（id / 卡牌栏格数 / 星级→筹码格数，`chipSlotsAt(int)`），门面新增 `registerDiceTierView(...)`、`diceTierView(String)`、`diceTierViews()`。旧 `registerDiceTier`（5 参与 4 参）、`diceTier`、`diceTiers` 全部保留并标 `@Deprecated`，源码兼容，删除推迟到下个大版本。
- NeoForge 26.1.2 补齐 `item/chip/ChipEquip`，通过 `getCuriosInventory → getStacksHandler` 查找 `chip` 槽内的 `BaseChipItem`。
- 诚实边界：`DiceTierView` 只读，不带物品栈与持久化语义，也没有改名 / 注销能力；`diceTierViews()` 只覆盖「可玩骰子」（绑定物品的那张表），不含只注册 StarEngine 描述符的条目；旧方法标 `@Deprecated` 只是编译期提示，不改变运行期行为。
- 验证：三线 `assemble --offline` BUILD SUCCESSFUL；`javap` 核对三份产物同时含新方法（`registerDiceTierView` / `diceTierView` / `diceTierViews`）与旧签名（5 参 `registerDiceTier`、`diceTier`、`diceTiers`）；`ChipEquip` 在三线均存在同名类。

## 26.4-SNAPSHOT.90

### 本线

- 客户端面门面（API 覆盖计划的 B5 批）：`AstralDiceApi.openCardInventory(ServerPlayer)` 在服务端打开卡牌界面，走与按键路径相同的「是否佩戴骰子」检查，返回是否真的打开。新增 `api/client` 包：`AstralHudLayer`（`render(Object graphics, float partialTick)`）、`AstralHudLayers`（字符串 id、拒绝重复、`pathOf`、有序快照）、`AstralKeyBindings`（id + 默认 GLFW 键码，`translationKey()`）。
- 三线客户端启动时都消费这两个注册表：HUD 循环挂在既有的 GUI 层 / overlay 注册里，附属图层统一锚在准星之上；按键循环挂在既有的按键注册里，每个请求创建一个 `KeyMapping`。
- 服务端侧别策略（P0-10）：门面类 javadoc 标注哪些调用是服务端语义；新增私有 `requireServer` 守卫，客户端实体调用 `giveCardTo`、`giveItemTo`、`refreshDiceChipSlots`、`walletDeposit`、`walletWithdraw`、`walletTransfer`、`playerLikeWalletWithdraw`、`playerLikeWalletDeposit`、`openCardInventory` 时抛 `IllegalStateException`。
- 诚实边界：HUD 渲染签名用 `Object`，因为 1.20.1/1.21.1 是 `GuiGraphics`、26.1.2 是 `GuiGraphicsExtractor`，附属必须强转本线类型；HUD 与按键注册必须发生在 mod 构造期、早于客户端 setup，晚注册只记录不显示；1.20.1 的 overlay id 只接受 path（命名空间固定为本模组），所以三线统一按 path 注册；附属按键需要自带 `key.astral_dice.<path>` 的 lang；商店按既有裁决不出面。
- 验证：三线 `assemble --offline` BUILD SUCCESSFUL；`javap` 核对门面含 `openCardInventory`，三份产物均含三个 `api/client` 类。实机 dev 客户端：佩戴骰子时 `openCardInventory` 返回 `true` 并打开 `CardInventoryMenu`，清空骰子槽后返回 `false`；HUD 与按键注册表拒绝重复与空白 id；客户端调用 `walletDeposit` / `giveItemTo` 抛服务端专用 `IllegalStateException`。

## 26.4-SNAPSHOT.89

### 本线

- 经济与配置门面（API 覆盖计划的 B4 批）：`AstralDiceApi` 新增 `isStarCoin`、`starCoinValue`（1 星币 = 1、1 星币袋 = 9，其它一律 0）、`countCarriedStarCoins`（物品栏 36 格 + 副手，按**面额**折算而不是物品件数）、`depositCarriedStarCoins`（同范围，入账并移除物品，返回实际入账额）与 `giveItemToPlayer`（本模组的中央发放漏斗：钱包与「获得即入袋」同时开启时星币直接入钱包，否则进物品栏，满则掉地）。配置只读：`walletFeatureEnabled`、`autoDepositOnObtain`、`firearmDamageAllowed`、`actionBarDurationTicks`、`actionBarFadeTicks`。
- 三线的 `StarCoinCurrency` / `ResourceConversion` 签名本就一致，所以 B4 是 common 加各线转发：`AstralDicePlatform` 新增 8 个 default（`starCoinValue`、`depositCarriedStarCoins`、`giveItemToPlayer`、三个配置读取、两个 actionbar 时长），三线各一份 `@Override` 转发。`countCarriedStarCoins` 留在 common，因为它只需要 `starCoinValue` 加原版物品栏。
- 诚实边界：平台 default 在某线未接线时静默返回 `0` / `false`，新增加载器线必须实现，否则门面会无声降级；钱包与入袋调用是服务端语义（客户端调用返回 `0` / `false`）；`starCoinValue` 只认星币与星币袋，不覆盖其它货币物品；配置读取是只读的，不能在运行期改值；同一审计条目下的铁砧费用、战利品规则与 actionbar 显示助手（P2）不在本批范围内。
- 验证：三线 `assemble --offline` BUILD SUCCESSFUL；`javap` 核对三份产物均含 10 个 B4 门面方法与 8 个平台 default。

## 26.4-SNAPSHOT.88

### 本线

- 选择器 / 选卡 / 事件 / 效果门面（API 覆盖计划的 B3 批）：`AstralDiceApi` 新增 `startTargetSelection`、`isSelectingTarget`、`targetSelectionToken`、`confirmTargetSelection`、`cancelTargetSelection`；`startCardChoice`（槽位数重载与最小槽位重载，均返回会话 token，被拒绝时返回 `-1`）；`registerAstralEvent`、`astralEvent`、`triggerAstralEvent`（带/不带星级拥有者两个重载）；`registerCombatResolutionListener`；`effectLevel`、`effectRemainingTicks`、`applyAstralEffect`、`astralEffectIds`。效果 id 解析、事件查找与触发经六个新增 `AstralDicePlatform` default 方法落到三线实现，附属不必再遍历 `ModEffects.ALL` 或直接调用 `AstralEventDispatcher`。
- 新增只读 `api/combat/CombatResolutionView`（攻击方、目标、最终伤害、落地量、已结算额外加伤、骰子物品栈、星级）与 `CombatResolutionListener`；骰战两条路径 —— 玩家攻击与生物攻击 —— 都在额外加伤结算、攻击牌耐久步之后触发它，并带重入闸门，监听器不能自我嵌套触发。
- 诚实边界：结算视图是结算后的快照，不能回写伤害；`registerCombatResolutionListener` 只在骰战触发，不覆盖任意原版伤害；选择器 / 选卡 API 需要 `ServerPlayer`，且只暴露会话 token（界面仍在客户端）；`triggerAstralEvent` 走内部派发器，冷却与资格判断仍在内部。
- 验证：三线 `assemble --offline` BUILD SUCCESSFUL；`javap` 核对三份产物均含 16 个 B3 门面方法，且三线 `DiceCombatEvents` 都有玩家 / 生物两个结算触发点。

## 26.4-SNAPSHOT.87

### 本线

- 战斗注册口门面（API 覆盖计划的 B2 批）：新增 `api/combat` 下的 `DiceBattleView` / `SpellDamageView` 只读记录，以及 `AttackPowerModifier`、`DefensePowerModifier`、`ExtraDamageModifier`、`VictimDamageModifier`、`DiceCombatFactor`、`SpellDamageMatcher`、`SpellDamageModifier` 七个接口。门面新增 `registerAttackModifier`、`registerDefenseModifier`、`registerExtraDamageModifier`、`registerVictimDamageModifier`、`registerDiceCombatFactor`、`registerSpellDamageMatcher`、`registerSpellDamageModifier` 七个注册方法，各经 `AstralDicePlatform` 新 default 转发。附属模组从此可以调骰战的攻击力 / 防御力、额外加伤、任意来源的受击倍率、最终伤害、法伤作用域与法伤加成，不必碰内部类，也不必碰这些内部类挂着的加载器事件对象。
- 审计把 B2 定成「纯 common」是错的：`DiceCombatContext`、`SpellDamageContext`、`DiceCombatModifiers`、`SpellDamageRegistry`、`DiceCombatEvents` **每个加载器线各有一份**（各自挂着 `LivingDamageEvent.Pre` / `LivingIncomingDamageEvent`），`common` 只能出门面视图。因此三线各新增一份等价的 `combat/CombatApiAdapters`（门面视图 ↔ 本线内部上下文），平台实现转发到它。注册只允许在初始化阶段完成 —— 内部注册表是普通 `ArrayList`，战斗期会被遍历。
- 诚实边界：视图是**只读**的，附属不能回写内部上下文的「结果写入区」字段；`DiceCombatFactor` 与两个法术接口的 attacker 是 `Player`，类玩家宿主不在该通道（与内部现状一致）；「让一个生物**发起**远程 / 魔法攻击」的入口仍然没有（P0-5 只解决识别与加成）。
- 验证：三线 `assemble --offline` BUILD SUCCESSFUL；`javap` 核对三份产物含 7 个门面方法、7 个平台 default、`CombatApiAdapters` 与 9 个 `api/combat` 类。

## 26.4-SNAPSHOT.86

### 本线

- 卡牌栏门面（API 覆盖计划的 B1 批）：新增只读记录 `api/data/InstalledCard`、`api/data/DiceLoadout`，以及与加载器无关的服务 `item/card/DiceCardLoadout`，逐行复刻 `CardInventoryMenu#saveToDice` / `#loadFromDice` 的私有语义（攻/防各占一半槽位、各自独立计费、上限取 `cardCostForStar(configStarLevel(dice))`、持久化的是骰子**实际**星级）。门面新增 `diceLoadout`、`canEquipCard`、`equipCard`、`unequipAllCards`。装配依旧会**销毁**卡牌物品栈（卡牌栏真值在骰子组件里）—— 门面不代扣，由调用方扣减；卸下按原归还路径重建物品栈（玩家进包 → 满包掉地；类玩家宿主走 `giveItemTo` → 掉地），非玩家宿主的**临时牌标记无法还原**（标记 API 需要 `Player`）。
- `useCardOn(LivingEntity, ItemStack)` 暴露 `CardUseService.useCardFor`：玩家走原版 `ItemStack#use` 管线；非玩家实体仍落到默认 `useCardForEntity`（返回 `false` 并打 WARN）—— 类玩家宿主还**用不了效果牌**，这是上游缺口，调用方必须处理 `false`。NeoForge 26.1.2 已补齐 `CardUseService`。
- 新增 `diceChipSlots(ItemStack)`（背后是三线新增的公开 `DiceCurioItem#chipSlots`）暴露「由骰子推算的筹码格数」，以及 `hasDiceTier(ItemStack)` 判定「是否为骰阶注册表里的骰子」。骰子 tooltip 判据由硬编码自家 13 件骰子改为 `hasDiceTier`，附属注册的骰子从此也能拿到费用 / 星级 / 卡牌行。
- 验证：三线 `assemble --offline`；三份产物均含新门面方法与卡牌栏服务。

## 26.4-SNAPSHOT.85

### 本线

- `PlayerLikeTargets.giveItem` 的玩家分支改为真正交付（原先直接返回 `false`）：玩家走中央漏斗 `ResourceConversion.giveItem`（星币自动入钱包 → 进背包 → 就地掉地），使 玩家→玩家、玩家→女仆、女仆→玩家、女仆→女仆 四条路径共用同一交付契约。旧的提前返回使门面 `AstralDiceApi.giveItemTo(player, stack)` 对真玩家恒为 `false`，逼得 addon 自己重复写「进包 / 掉地」，且静默跳过星币入钱包。
- 新增 `AstralDiceApi.isCardItem(ItemStack)`：战斗牌（`CardItem`）与效果牌（`BaseEffectCardItem`）没有共同父类，addon 原先只能引内部物品类才能分辨「卡牌 / 普通物品」。
- 验证：三线 `assemble --offline` BUILD SUCCESSFUL；`AstralDiceApi` / `PlayerLikeTargets` 的编译产物含新成员。

## 26.4-SNAPSHOT.80

### 本线

- 修 `AstralDiceApi.giveCardTo` 的 `giver != null` 守卫：类玩家实体（女仆 / 召唤物等）本身无法充当 `ServerPlayer`，原守卫使「女仆发牌给玩家」恒返回 `false`。现在发牌者允许为 `null`，按「发牌者未知」处理 —— 卡牌照常交付，只是不结算依赖发牌者身份的被动（与 `VitaminPillChipItem.giveCard` 对 `null` 的既有约定一致）。缺陷由 TLMDice 纯门面重写的实机验收发现（女仆 → 玩家转移意图恒失败）。
- 验证：三线 `assemble --offline` exit 0；实机复验见提交说明。

## 26.4-SNAPSHOT.79

### 本线

- 补齐 `AstralDiceApi` 门面缺口（2026-11-18 裁决：本分支开始需要补齐门面）：新增类玩家注册与能力查询、骰子/立牌只读查询与立牌激活、骰子祝福判定、骰战参与者登记、类玩家钱包注册表、复合敌对探针六组公开面。附属模组此后不再需要 import 主模组内部实现类。
- 平台接缝 `AstralDicePlatform` 新增三个默认方法（`registerPlayerLike` / `activateSign` / `hasDiceBlessing`），三条加载器线各自覆写，用来吸收三处三线差异：`ModEffects.DICE_BLESSING` 的注册器类型、`BaseSignItem.activateFor` 在 forge-1.20.1 是静态方法、neoforge-26.1.2 的 `ResourceLocation` 已改名 `Identifier`。
- `DiceCombatEvents` 三线静态块改为向门面登记「试验假人也算敌对目标」探针；`PlayerLikeWallets.resolve` 在内部绑定未命中时回落到门面钱包表。
- 冻结语义不变：`freezeContent()` 仍只冻结骰阶 / 立牌 / 筹码四张表，新增注册表不受冻结。

- 验证：三线 `assemble --offline` exit 0（`BUILD SUCCESSFUL in 18s`，28 tasks：17 executed / 11 up-to-date；门面改动后先在同版本上编译通过，再统一升到 `.79` 复验）。本批未做实机检查。

## 26.4-SNAPSHOT.78

### 本线

- 将 StarEngine 依赖更新到 `1.2.0-pre.1`，同步 `1.6.0-pre.1` 的语言修正、校验、AutoJS 用例和文档。
- 采用发布线定稿的转账面板布局：玩家名列宽 42 -> 52px（x=24..76），粉色选中箭头 66 -> 78（右缘 91，距 x=93 的滚动条滑块留 2px），取代 `26.4-SNAPSHOT.77` 构建的 50/77。

- 验证：三线 `assemble` exit 0（带 `--offline`，`BUILD SUCCESSFUL in 11s`；28 tasks：18 executed / 5 from cache / 5 up-to-date；三枚 `.78` jar，neo `classCount` 643 / forge 668，无 `META-INF/jarjar/`）。首次在线构建在本机解析 `maven.neoforged.net` 失败，故本次验证走本地 Gradle 缓存与 `mavenLocal()`；本批未做实机检查。

## 26.4-SNAPSHOT.77

### 本线

- 卡牌商店转账面板的玩家名列宽由 42px 加到 50px（x=24..74），粉色选中箭头由 x=66 右移到 x=77。箭头右缘 x=90，与 x=93 的滚动条控件保留 3px 间隙；行悬停底色注释同步改为实际的 (2,+0)-(93,+18)。
- 验证：三线 `assemble` exit 0（`BUILD SUCCESSFUL in 28s`，28 tasks：23 executed / 5 up-to-date；三枚 `.77` jar）。本批未做实机视觉检查。

## 1.6.0-pre.1 (2026-11-16)

### 本次发布

- 1.6.0 首个预发布包含 `26.4-SNAPSHOT.1` 至 `.76` 的改动，覆盖 Forge 1.20.1、NeoForge 1.21.1 和 NeoForge 26.1.2。
- 三线统一使用 StarEngine 1.2.0-pre.1，包含内容注册表、钱包 API、四阶段伤害钩子、伤害分类、攻防属性钩子和内置 GeckoLib。
- `AstralDiceApi` 新增内容查询、钱包读写/转账、按分类过滤的伤害钩子，以及 `BASE`/`ADDITIVE`/`MULTIPLICATIVE`/`FINAL` 攻击/防御属性钩子。NeoForge 1.21.1 与 Forge 1.20.1 安装分类器与属性支持；其余三线只编译、不安装。
- 配套 KubeJS 附属 `0.0.2`（独立仓库）：服务端脚本可注册/查询内容、读写钱包、注册伤害钩子与属性钩子；带仓库根 `logo.png`，并把 `astral_dice` 声明为必需前置 `[1.6.0-pre.1,)`。脚本重载时清空钩子，客户端脚本拒绝调用。
- 把最新开发素材与文档带入 `multi-main`：`images/`、六个新增 `.bbmodel` 源文件、刷新后的 AGENTS/DSH 规则，以及 1.5.1 的发布修复（名刀减费 NPE、Forge 47.1.47 兼容、三线 CurseForge 上传）。
- 验证：三线发布构建与附属双线构建通过；NeoForge 1.21.1 与 Forge 1.20.1 的实机 KubeJS 探针（来自 `26.4-SNAPSHOT.76`）覆盖内容计数、冻结状态、伤害分类、钱包与伤害/属性钩子注册。本次发布除版本 pin 与附属元数据外未改动该代码路径。
- 立牌显示名对齐官方 wiki：Z3000 立牌为 `Z3000 Sign` / `ゼット3000のスタンド`（英文页名与 `CharPlayable.nameJapanese`），中文保留社区惯用「垃圾桶立牌」、不采用 wiki 职称「垃圾箱」；`mamushi_note` 两语文本改按 Souri 立牌物品名（`Amakawa Souri Sign` / `天川蒼鯉のスタンド`）指代。`tools/sign_display_names.json` 增至 37 条，`verify_sign_display_names` 通过。

- 转账面板布局：选中行粉色箭头右移（TP_SELECT_X 66 -> 78，距滚动条滑块左缘留 2px），玩家名列可显示宽度由 42px 加宽到 52px；三线同步。

## 26.4-SNAPSHOT.76

### 本线

- 新增公共战斗 API 包 `com.merlinkitsune.astral_dice.api.combat`：`DamageCategory`（`DICE_MELEE`、`RANGED`、`MAGIC`、`GUN`、`SKILL`、`OTHER`）、`DamageCategoryResolver`、`CombatStat`（`ATTACK`、`DEFENSE`）、`CombatStatStage`（`BASE`、`ADDITIVE`、`MULTIPLICATIVE`、`FINAL`）、`CombatStatContext`、`CombatStatHook`、`CombatStatHandle` 与 `CombatStatHooks`。钩子按优先级降序执行，异常被隔离并记录日志；展示态上下文跳过钩子；未安装支持前注册会被拒绝。
- `AstralDiceApi` 新增 `signs()`、`chips()`、`signIds()`、`chipIds()`、`diceTierIds()`、`isContentFrozen()`；钱包 `walletAvailable`/`walletBalance`/`walletHasBalance`/`walletDeposit`/`walletWithdraw`/`walletTransfer`（尽力转账，失败退款）；伤害分类 `installDamageCategoryResolver`/`damageCategory`/`isDamageCategorySupported`；按分类过滤的 `registerDamageHook`；以及 `installCombatStatSupport`/`isCombatStatSupported`/`registerCombatStatHook`。原有仅按阶段的 `registerDamageHook` 与 `freezeContent` 保留。
- NeoForge 1.21.1 与 Forge 1.20.1 在 common setup 安装 `SpellDamageRegistry::damageCategory` 与属性钩子支持；其余三线只编译、不安装。已接线的两线按 `SKILL` → `GUN` → `MAGIC` → `RANGED` → `DICE_MELEE` → `OTHER` 分类，复用现有枪械 / 法术证据表。GUN 归类不受 `GameplayConstants.ALLOW_FIREARM_DAMAGE` 影响，该配置只影响法术白名单。
- 两线 `DiceCombatEvents` 接入属性钩子：攻击 `BASE` 在基础攻击力之后、内置攻击修正之前；攻击 `ADDITIVE`/`MULTIPLICATIVE` 在内置循环之后；攻击 `FINAL` 在 `DiceBattleResolver.resolve` 之前；防御 `BASE` 在公式之后、累加 `defenseBaseDice`/`defenseCardSum` 之前；防御 `ADDITIVE`/`MULTIPLICATIVE`/`FINAL` 在 padman bypass 之后、结算之前。战斗上下文使用 `display=false`；HUD 与 tooltip 数值不包含脚本钩子。
- 新增独立 KubeJS 附属 `0.0.1`（独立仓库），两线共享反射绑定：内容注册 / 查询、钱包读写、按分类的伤害钩子、攻击 / 防御钩子、仓库根 `logo.png` 图标，元数据要求 `[26.4-SNAPSHOT.76,)`。附属仅限服务器脚本；`/reload` 会清空钩子。
- 验证：三线 `.76` `build` exit 0（`BUILD SUCCESSFUL in 8s`，44 tasks：32 executed / 12 up-to-date；三枚 `.76` jar），附属两线构建通过。NeoForge 1.21.1 实机（`scripts/test/win/logs/1.21.1-20261115-202859.log`）：`Astral Dice KubeJS 0.0.1 loaded (KubeJS 7, NeoForge 1.21.1)`；探针 `signs=36;chips=70;diceTiers=13;frozen=true;categorySupported=true;statSupported=true;magicCategory=magic;diceCategory=dice_melee;walletBalance=166`；行为探针 `cancelHealth=20->20`、`plainHealth=20->16`，攻击 `BASE` 钩子 `runs=1`，防御 `BASE` 钩子 `runs=1`。Forge 1.20.1 实机（`scripts/test/win/logs/1.20.1-20261115-203634.log`，测试期通过临时 Gradle init 脚本排除了无关的 Carpet 测试依赖）：`Astral Dice KubeJS 0.0.1 loaded (KubeJS 6, Forge 1.20.1)`；探针 `signs=36;chips=70;diceTiers=13;frozen=true;categorySupported=true;statSupported=true`；行为 `cancelSeen=magic/incoming/4/4;cancelHealth=20->20;plainHealth=20->16;statSeen=attack/base/0.20800000056624413;statTargetHealth=0;defenseSeen=defense/base/0;defenseTargetHealth=19`。

## 26.4-SNAPSHOT.75

### 本线

- 把主模组内置立牌 / 筹码接入 StarEngine 内容注册表。`BuiltinContent` 在三线 common setup 阶段注册 36 枚立牌与 70 枚筹码，早于服务器启动后的冻结；排除 `blank_sign` 与 `blank_chip`。立牌描述符的学派为 `generic`，冷却取 `GameplayConstants.SIGN_ACTIVE_COOLDOWN_TICKS`；筹码描述符的学派 / 分类来自商店数据，基础价格为 10，按品阶取权重 6/3/2（稀有 / 史诗 / 传说）。两张表为静态数据，需与物品 / 商店数据同步维护。
- 验证：三线 `.75` `build` exit 0（`BUILD SUCCESSFUL in 12s`，44 tasks：32 executed / 12 up-to-date；三枚 `.75` jar 在 `build/libs`）。NeoForge 1.21.1 实机（`scripts/test/win/logs/1.21.1-20261115-191546.log`）：`Signs.size()=36`、`Chips.size()=70`，两者在服务器启动后均已冻结；样例描述符 `parunan_sign/generic/3600` 与 `atm_chip/STARLIGHT/ECONOMY/10/6`；`blank_sign` / `blank_chip` 均解析为 null；70 枚筹码描述符全部非 null。冻结日志在 `:6421`，mod loaded 在 `:4795`。探针完成后已停止游戏。

## 26.4-SNAPSHOT.74

### 本线

- 内容注册表（`DiceTierRegistry`、`DiceTiers`、`Signs`、`Chips`）改为在服务器启动后冻结（NeoForge/Forge 为 `ServerStartedEvent`），不再在 common setup 阶段冻结。KubeJS 服务器脚本在 common setup 之后才加载，若提前冻结会让脚本侧的 `AstralDice.registerSign/registerChip` 直接被拒；冻结后的迟到注册仍抛 `IllegalStateException`。
- 在 `DamageBridge` 注释中写明 DEATH 阶段取消语义：取消只阻止平台继续处理死亡（掉落、死亡消息等），不会恢复已扣生命值，也不会让实体回到存活状态；需要目标存活时应在 POST 阶段补回生命值，或在 INCOMING/AFTER_ARMOR 阶段改写伤害使其不致死。
- 验证：三线 `.74` `build` exit 0（`BUILD SUCCESSFUL in 24s`，44 tasks：37 executed / 7 up-to-date；三枚 `.74` jar 在 `build/libs`）。NeoForge 1.21.1 实机（`scripts/test/win/logs/1.21.1-20261115-185541.log`）：KubeJS 预冻结脚本在 :5964 注册 `kubejs_prefreeze_sign`，:6422 输出冻结日志；探针返回 `sign=true;signCount=1;frozenSign=true;frozenChip=true;frozenTiers=true;frozenRegistry=true;lateSign=...IllegalStateException: content registry sign is frozen`。本批未做客户端视觉检查。

## 26.4-SNAPSHOT.73

### 本线

- 修复共享商店数据中 9 张卡牌的物品 ID 与注册名不一致（`monster_laser_card` → `effect_card_monster_laser`、`chocolate_cake` → `effect_card_chocolate_cake`、`you_have_i_have` → `effect_card_you_have_i_have`、`monster_brick_card` → `effect_card_monster_brick`、`hamburger` → `effect_card_hamburger`、`luxury_feast` → `effect_card_luxury_feast`、`express_delivery` → `effect_card_express_delivery`、`orbital_strike_card` → `effect_card_orbital_strike`、`directional_blast_card` → `effect_card_directional_blast`）。这 9 个 ID 都解析为 `minecraft:air`，导致卡牌交易校验器打印 9 条「命中被排除项：<空气>」，商店池里出现空条目。
- `CardShopCatalog.applyData` 现在会跳过无法解析或未注册的卡牌物品 ID 并输出错误日志，不再把空气 `PoolEntry` 放进池子；错误的数据包不会再让空卡上架。
- 验证：三线 `.73` `build` exit 0（`BUILD SUCCESSFUL in 14s`，44 tasks：32 executed / 12 up-to-date；三枚 `.73` jar 在 `build/libs`）。NeoForge 1.21.1 实机（`scripts/test/win/logs/1.21.1-20261115-184222.log`）：23 张商店卡牌全部解析到已注册物品，`CardShopCatalog.entries()` 为 23 条，`CardTradeFilter.validatePool` 异常 0；日志 `:6137`（商店池 23 张、异常 0）与 `:7731`（smoke_reload 23 张、异常 0）。三条 Curios `scroll/feet/spellbook is not a registered slot type!` 错误与本次改动无关。

## 26.4-SNAPSHOT.72

### 本线

- Forge 1.20.1补齐 StarEngine 的四个伤害阶段。Forge 仍无原生「扣血之后」事件，POST 改由 `LivingEntity#actuallyHurt` 的生命值差补齐：HEAD 记录进入时生命值，RETURN 仅在生命值真的下降时派发。
- Forge 注册 `bridge.LivingDamagePostBridgeMixin`。通过 ThreadLocal 栈保存伤害来源，使嵌套伤害正确配对。
- 三线构建成功，Forge 的 refmap 映射至 `m_6475_`。本批未做实机客户端测试。

## 26.4-SNAPSHOT.71

### 本线

- 把 StarEngine 伤害钩子链接入主伤害事件。NeoForge 1.21.1 / 26.1.2 派发四阶段（INCOMING、AFTER_ARMOR、POST、DEATH）；Forge 1.20.1 派发 INCOMING、AFTER_ARMOR、DEATH（该线没有原生 Post 事件）。
- 默认不注册任何钩子，因此未注册时事件接线不改变行为。
- 验证：三线 `build` exit 0（`BUILD SUCCESSFUL in 15s`，44 tasks：32 executed / 12 up-to-date；`.71` jar 在 `build/libs`）。本批未做实机客户端测试。

## 26.4-SNAPSHOT.70

### 本线

- 三线卡牌商店与筹码商店的池改为数据包驱动：`data/<namespace>/astral_dice/shop/*.json` 声明 23 张卡牌池与 70 枚筹码池（id、tier、school、category、weight、combat、星级门槛）；没有有效文件时继续使用内置池。
- 新增 `ShopData` 与 `AstralDiceDataStore` 的商店快照；三线各注册一个商店 reload listener；重载后 `ChipShopCatalog` / `CardShopCatalog` 直接切换 active pool/index，无需重启服务器。
- 验证：三线 `build` exit 0（`BUILD SUCCESSFUL in 15s`，44 tasks：32 executed / 12 up-to-date；`.70` jar 在 `build/libs`）。本批未做实机客户端测试。

## 26.4-SNAPSHOT.69

### 本线

- 三线星愿铁砧与战利品注入改为数据包驱动：`data/<namespace>/astral_dice/anvil/*.json` 控制星币成本、经验成本、最高星阶、材料标签与逐物品面额；`data/<namespace>/astral_dice/loot/*.json` 通过原版战利品表控制箱子与实体注入。
- 删除旧硬编码铁砧数值与 NeoForge 的 GLM / `onLivingDrops` / 四池通道。默认数据放在 `common/src/main/resources`；NeoForge / Forge 用延迟重载队列。
- 原生表覆盖 common / end_city / buried_treasure 箱子、星币与特殊星盘档位（凋灵、监守者、远古守卫者、恶魂、凋灵骷髅、守卫者、通用 Monster）。普通怪星盘统一 1%；凋灵 5；末影龙 100%。
- 验证：三线 `build` exit 0（`BUILD SUCCESSFUL in 14s`，44 tasks：32 executed / 12 up-to-date；`.69` jar 在 `build/libs`）。本批未做实机客户端测试。

## 26.4-SNAPSHOT.68

### 本线

- 三线星愿铁砧界面不再在玩家物品栏上方绘制灰色「物品栏」（`playerInventoryTitle`）。NeoForge 1.21.1 的界面不再调用 `super.renderLabels`；其余两线删除各自显式的物品栏标签绘制。
- 铁砧标题改为固定使用 `container.astral_dice.astral_anvil` 组件并带中文兜底，不再依赖菜单传入的标题，避免部分加载器传入空标题或原始 ID 时把界面标题显示成 `astral_dice:astral_anvil`。
- 验证：三线 `:build` exit 0（`BUILD SUCCESSFUL in 18s`，44 tasks：37 executed / 7 up-to-date；日志 `temp/build-68.log`）。NeoForge 1.21.1、Forge 1.20.1、NeoForge 26.1.2 三线实机打开星愿铁砧界面，标题均为「星愿铁砧」，物品栏上方均无灰色「物品栏」标签：`run/neoforge-1.21.1/screenshots/2026-11-15_14.26.40.png`、`run/forge-1.20.1/screenshots/2026-11-15_14.28.57.png`、`run/neoforge-26.1.2/screenshots/2026-11-15_14.29.25.png`。

## 26.4-SNAPSHOT.67

### 本线

- 星愿铁砧不再在 `experimental_star_upgrade` 开启时重置星级或归还卡牌；星愿铁砧与原版铁砧现在都固定只加 1 星，并保留输入骰子已装配的卡牌。
- 把重置移到骰子升阶合成（普通→黄金→钻石）：开启实验开关后，合成出的新骰子重置为 0★、清空已装配卡牌、已用攻/防费用归零，卡牌上限回到 0★ 基础值；母体骰子已装配的卡牌退回玩家。合成投入与卡牌费用不退（B 方案）。
- 三线新增 `DiceUpgradeCraftHandler`（仅服务端、仅实验开关开启时生效）。删除铁砧菜单/事件处理器中的重置分支与 `ANVIL_STAR_RESET_CARDS_RETURNED` 日志。
- JEI `astral_dice:astral_anvil` 页面不再显示「重置 X★ → 0★」；9 份语言文件已删除 `star_reset` 键，配置注释改为描述升阶合成重置，而不是铁砧重置。
- 验证：三线 `compileJava` exit 0（`BUILD SUCCESSFUL in 17s`，8 tasks；日志 `temp/compile-b-all-2.log`）。三线 `.67` `:build` exit 0（`BUILD SUCCESSFUL in 21s`，44 tasks；37 executed，7 up-to-date；日志 `temp/build-67.log`）；三枚 `.67` jar 均含 `DiceUpgradeCraftHandler`，并已部署到 `run/<line>/mods`。NeoForge 1.21.1 实机（`experimental_star_upgrade=true`，`scripts/test/win/logs/1.21.1-20261115-134430.log`）：工作台用带 medium 卡的 2★ `astral_dice:dice` + 4 金锭 + 4 星币合成 `golden_dice`，产物为 0★、`appliedStones` 为空、已用攻/防费用 0/0、上限 3/3。取走后退回 1 张 `astral_dice:attack_card_medium`（日志 `:9453`：`CRAFT_STAR_RESET_CARDS_RETURNED player=Dev source=astral_dice:dice star=2->0 cards=1`），金锭与星币均未返还。另一枚带卡 2★ 骰子在星愿铁砧升到 3★、medium 卡保留，消耗 25 星币（64→39），确认铁砧不再重置。点击箭头打开 JEI `astral_dice:astral_anvil` 页面，显示「星阶 0→1 · 15 星币 / 升级花费：5」，没有「重置」文案；截图 `temp/astral-anvil-evidence/neoforge-1.21.1/jei-67-no-reset.png`（sha256 `1f58b4ca2bb801358fd1539dc6873b79661d2d89bdb23d2172d89a0d9c639a92`）。其余两线本批仅构建、未实机。

## 26.4-SNAPSHOT.66

### 本线

- 修复星愿铁砧的 JEI 空槽入口：不放入任何物品时，左键点击箭头也会打开 `astral_dice:astral_anvil` 类别并列出全部 39 条升星配方（13 种骰子 × 0/1/2 星），不再要求输入槽或结果槽有物品；「查看配方」tooltip 同样在空槽时显示。实现上 `AstralAnvilJeiBridge` 允许空栈，插件收到空栈时把完整配方列表交给 `RecipesGui`。
- 验证：三线 `.66` `:build` exit 0（`BUILD SUCCESSFUL in 15s`，44 tasks；32 executed，12 up-to-date；日志 `temp/build-66.log`）。NeoForge 1.21.1 实机（`scripts/test/win/logs/1.21.1-20261115-132255.log`，加载 `astral_dice-26.4-SNAPSHOT.66+neoforge_1.21.1.jar`，`experimental_star_upgrade=false`）：清空背包、在 `(8,-60,5)` 放星愿铁砧、打开空界面后，左键点击箭头，`mc.screen` 从 `AstralAnvilScreen` 变为 JEI `RecipesGui`，类别内共 39 条配方，页码 `1/14`，全部为升星页（星阶 0→1 / 1→2 / 2→3，升级花费 10）；截图 `run/neoforge-1.21.1/screenshots/2026-11-15_13.23.52.png`。其余两线本批仅构建、未实机。

## 26.4-SNAPSHOT.65

### 本线

- 修复三线星愿铁砧 JEI 页面的整体布局：类别宽度由 180 px 改为 128 px，JEI 会把配方面板居中，不再在右侧留下大片空白。
- 点击铁砧箭头时，现在会把全部 39 条升星页（13 种骰子 × 0/1/2 星）交给 JEI，并把与输入骰子、当前星阶匹配的那条排到最前。此前只传这一条，所以界面恒为 `1/1`，也只显示普通骰子的费用。
- 每条页面现在读取自己的骰子与星阶：关闭 `experimental_star_upgrade` 时所有骰子都显示 10 级费用；开启时 `dice_t0`…`dice_t4` 分别显示 5/10/15/20/30，未分阶骰子显示 5；星币成本仍按星阶为 15/20/25。
- 把 JEI 的费用文案从「附魔花费」改为「升级花费」（英文 `Upgrade Cost`，日文「アップグレード費用」），9 份语言文件均已更新。
- 验证：三线 `.65` `:build` exit 0（`BUILD SUCCESSFUL in 15s`，44 tasks；32 executed，12 up-to-date；日志 `temp/build-65.log`）；三枚 `.65` jar 均含 `AstralAnvilJeiCategory.recipesStartingWith` 与改名后的 `Upgrade Cost` 文案。NeoForge 1.21.1 普通模式实机（`scripts/test/win/logs/1.21.1-20261115-123420.log`，`experimental_star_upgrade=false`）：`diamond_dice` + 64 星币时 `cost=10`；点击箭头打开 `astral_dice:astral_anvil`，面板居中、页码 `1/14`，39 条（13 种骰子 × 0/1/2 星）全部显示 `升级花费：10`；截图 `temp/astral-anvil-evidence/neoforge-1.21.1/jei-65-normal.png`。实验模式（`scripts/test/win/logs/1.21.1-20261115-123622.log`，开关开启）：`nether_star_dice`（t4）+ 64 星币时 `cost=30`；JEI 页首条为「重置 0★ → 0★」「升级花费：30」，39 条按经验 5/10/15/20/30 的分布为 3/9/15/9/3；截图 `.../jei-65-experimental.png`。其余两线本批已构建、未实机。

## 26.4-SNAPSHOT.64

### 本线

- 三线星愿铁砧界面新增 JEI 配方入口：左键点击材料槽与结果槽之间的金色箭头，现在会打开专属的 `astral_dice:astral_anvil` JEI 类别，列出 13 种骰子 × 0/1/2 星共 39 条升星规则，并以星愿铁砧为催化剂显示星币成本与经验成本。具体页面按输入骰子的物品与当前星阶精确匹配，因此显示的是星愿铁砧升星规则，而不是骰子的工作台合成配方。JEI 可用时悬停箭头显示「查看配方」；界面只依赖不引用 JEI 类型的 `AstralAnvilJeiBridge`，未安装 JEI 时模组仍可正常加载。NeoForge/Forge 通过 `@JeiPlugin` 发现 `AstralAnvilJeiPlugin`。9 份语言文件均已加入新类别与提示键。
- 新增 `DiceStarUpgrade.starLevel(ItemStack)`（非骰子返回 -1），让 JEI 类别与箭头在不重复组件读取逻辑的前提下匹配到精确的升星页。
- 让该 JEI 页随模式切换：`experimental_star_upgrade` 开启时，每条规则显示「重置 X★ → 0★」，并保持与游戏内铁砧一致的 15/20/25 星币与分级经验成本；关闭时仍显示「星阶 X→Y · N 星币」。9 份语言文件均已加入新的重置键。
- 从玩法中隐藏残留的 `astral_dice:vacuum_piece`「管道原型」：三线创造栏均已移除，NeoForge 1.21.1 的三份语言名称也已删除。物品注册与物品模型保留，因为 `GrapplingHookRenderer` 仍用 `vacuum_piece` 作为 Z3000 抓钩管道的内部模型载体；直接删除会破坏该渲染器。
- 验证：三线 `.64` `:build` exit 0（`BUILD SUCCESSFUL in 3s`，44 tasks；21 executed，23 up-to-date；日志 `temp/build-64.log`）。三枚 jar 均含 `AstralAnvilJeiCategory.class`，三份 `zh_cn.json` 均含 `重置 %s★ → 0★`。NeoForge 1.21.1 实机（`scripts/test/win/logs/1.21.1-20261115-114726.log`）：打开星愿铁砧界面，把 1 枚 `astral_dice:dice` 与 64 枚 `astral_dice:star_coin` 放入输入槽，左键点击箭头；JEI 打开 `astral_dice:astral_anvil`，页码 `1/1`：铁砧 + 骰子 + 15 星币 → 骰子，显示「重置 0★ → 0★」「附魔花费: 5」（测试实例 `experimental_star_upgrade=true`；该配方自身 `coinCost=15`、`xpCost=5`）。JEI 运行时物品清单共 1928 个物品栈，`vacuum_piece` 命中 0；创造栏也无「管道原型」条目。其余两线本批已构建、未实机。截图证据：`temp/astral-anvil-evidence/neoforge-1.21.1/jei-astral-anvil.png` 与 `...-crop.png`（未提交）。


## 26.4-SNAPSHOT.59

### 本线

- 修复三线星愿铁砧的物品栏图标。方块模型缺少 `minecraft:block/block` 父模型，物品状态没有继承标准 GUI 显示变换，图标会变成扁平、过大的一个面，而不是正常方块图标。现改为继承原版方块 GUI 变换（30°/225° 旋转、0.625 缩放），与铁砧物品图标一致；世界内模型、UV、贴图、配方与物品模型均未改动。
- 验证：三线 `:build` exit 0（BUILD SUCCESSFUL in 10s，44 tasks；32 executed，12 up-to-date）；三枚 `.59` jar 均含带父模型的方块模型；`check_changelog_parity.py` 输出 `CHANGELOG_PARITY: OK sections=81 entries=1080/1080`。本轮未实机：改动只是原版方块 GUI 显示变换，不涉及新渲染代码。

## 26.4-SNAPSHOT.58

### 本线

- 三线新增 **星愿铁砧**（`astral_dice:astral_anvil`）：继承原版铁砧的下落、落地/破坏音效与水平朝向，且没有耐久、不会损坏。界面为 176×166 的铁砧式布局，三个输入槽（一个骰子 + 两个材料）和一个结果槽；材料槽由 `astral_dice:astral_anvil_materials` 物品标签控制，初始只接受 `astral_dice:star_coin`。方块由 `minecraft:anvil` + 2×`astral_dice:star_coin_bag` 无序合成。星愿铁砧**不**加入 `minecraft:anvil` 方块标签，菜单也不会调用 `AnvilBlock.damage`，因此原版铁砧的损坏/移除逻辑不会作用到它。
- 原版铁砧的骰子升星仍然保留。新增公共配置项 `experimental_star_upgrade`（默认 `false`，配置版本 8），同时控制**两种铁砧**上的实验性行为：开启后，升星成功产出 0★ 骰子，已装备卡牌退回玩家物品栏（生存模式满栏时掉落，创造模式直接丢弃），经验消耗按输入骰子的 `astral_dice:dice_t0`…`dice_t4` 标签分级（5/10/15/20/30，未命中回退 5）。关闭时两种铁砧均保持现有 10 级上限、星阶 +1、卡牌保留和 15/20/25 星币材料成本不变。
- 补齐三线资源与接线：176×166 GUI 贴图、32×32 方块贴图、方块模型/blockstate/物品模型、无序配方、战利品表、三语名称与提示、镐/铁工具标签、创造栏条目、菜单类型、Screen 注册，以及 26.1.2 的 blockstate/item model datagen 注册。
- 验证：三线 `:build` exit 0；增量复跑 BUILD SUCCESSFUL in 2s。三枚 `.58` jar 均含星愿铁砧类、GUI/方块贴图、模型、配方、战利品表与材料标签。复核跟进：菜单的经验消耗 `DataSlot` 改为只在逻辑服务端写入，专用服务端与客户端配置不同时不会再被客户端本地值覆盖。三线实机（NeoForge 1.21.1、Forge 1.20.1、NeoForge 26.1.2）均通过：关闭开关时，带卡 2★ 骰升到 3★ 且卡牌保留、快捷移动不复制；星愿铁砧界面/下落方块/音效正常，原版铁砧方块不被移除。开启开关时，两种铁砧均产出 0★ 骰、卡牌退回玩家、t0..t4 经验 5/10/15/20/30；满栏时生存掉落归还卡牌、创造直接丢弃。每线均截图留证：方块模型、两种 GUI、取走后背包与 t4 经验。
- 三线修复星愿铁砧方块模型：原 UV 按 32×32 贴图像素空间编写，超出 Minecraft 模型 0–16 的 UV 范围，导致上部结构采样到图集里的相邻贴图、显示成透明彩色框架。现已把全部 UV 归一化到 0–16；方块贴图与模型形状未改。
- 修复星愿铁砧菜单在快捷移动（Shift 点击）下的卡牌复制：`quickMoveStack` 会先把结果槽搬空再回调 `onTake`，传入的栈因此为空，0★/空卡判定会把输入骰子的卡牌退回，而产物其实仍带着这些卡。现改为在清空输入前从输入栈重算预期产物；NeoForge 1.21.1、Forge 1.20.1、NeoForge 26.1.2 三线修复。另把 `cost.set(0)` 改为只在逻辑服务端执行（复核 P3-A）。
- 修复三线原版铁砧 `onAnvilRepair` 的同一空栈问题：修复事件的 `output` 是 `onTake` 传入的栈，快捷移动后该栈为空，原逻辑会同时跳过卡牌归还与筹码商店刷新。现在改用 `DiceStarUpgrade.resultFor(...)` 从左槽输入重算预期产物，再用它做 0★/星阶 +1 判定，随后照常归还卡牌并授予刷新；实验开关关闭时，快捷移动曾静默丢失的刷新也随之恢复。

## 26.4-SNAPSHOT.53

### 本线

- 三线的四个扁平筹码流派标签共收录 41 枚筹码，星光 11 枚、治愈 10 枚、标记 9 枚、充能 11 枚。按 `ChipShopCatalog.POOL` 排序，排除泛用筹码与 `blank_chip`。
- `tools/verify_chip_school_tags.py` 改为三线全部必需：缺文件、部分缺失、`item`/`items` 目录放错、多出 school 文件或常量、值顺序错或重复、GENERIC / `blank_chip` 泄漏、非 `chips.json` 成员，都会在对应线失败。
- 三线的标签检查均通过，结果为 `total=41 chips=71`，三个 `.53` 构建均含四份流派 JSON。当时标签尚无游戏内消费方，未进行实机验证。

## 26.4-SNAPSHOT.52

### 本线

- NeoForge 1.21.1、Forge 1.20.1、NeoForge 26.1.2 三线新增四个扁平筹码流派物品标签：`astral_dice:school_starlight`（11 枚）、`school_healing`（10 枚）、`school_mark`（9 枚）、`school_charge`（11 枚），共 41 枚。取值按 `ChipShopCatalog.POOL` 顺序过滤；泛用 29 枚不打标签，`blank_chip` 不入标签。
- 三线 `ModTags.Items` 暴露 `SCHOOL_STARLIGHT` / `SCHOOL_HEALING` / `SCHOOL_MARK` / `SCHOOL_CHARGE` 四个 `TagKey<Item>` 常量；目前只作为数据标签，没有消费方，留给未来的研究系统接入。
