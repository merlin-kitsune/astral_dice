# 接入玩家型实体

附属通过 StarEngine 的 `AstralDiceApi` 接入。有关真实库存、预览与提交的约定见[随从与派对社区终端 API](companion-and-research-api.md)。正式队员、玩家型实体和随从具有不同的判断条件。

1. 用 `registerPlayerLike` 为唯一 ID 注册 `com.merlinkitsune.starengine.api.astral.playerlike.PlayerLikeHandler`。`matches` 只匹配自己负责的实体。
2. 按实际支持实现 `giveCard`、`giveItem`，按实体覆写 `supports(LivingEntity, PlayerLikeCapability)` 判断 `SIGNS` 与 `CHIPS`。成功返回值对应已经交付的物品。不要再手动触发一遍发牌被动。
3. 如需星币结算，独立注册 `registerPlayerLikeWallet`。余额、存取和错误处理必须使用同一账户。主人不在线时不得发放无扣款奖励。
4. 需要继承主人关系时用 `PartyApi.registerCompanion` 提供主人 UUID。如需继承主人之间的个人遭遇关系，传入第三个参数 true。仅注册玩家型实体不会创建队伍或变更玩家权限。

## 目标判定

`isPlayerLike` 用于身份识别。技能须再查选取类型、友敌关系、距离、维度、存活和具体装备前提。仅限玩家的技能不扩大目标集合。客户端可预览，最终结果由服务端决定。

验收应分别覆盖本人与同主、不同主人、同队与敌对、换主、离队、离线、满背包交付失败以及装备权限变化。详情见 [API 边界](../design/07-api-ownership.md)、[队伍关系](party-system.md) 和[女仆接入](tlmdice-participant-support.md)。
