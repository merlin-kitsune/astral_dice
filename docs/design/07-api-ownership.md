# StarEngine 与星之骰戏的 API 边界

附属直接编译依赖与游戏版本匹配的 StarEngine 公开 API。开发线使用开发线的库，发行线使用发行线的库。版本从对应平台的 `gradle.properties`、Gradle 依赖与模组元数据读取。升级库后逐线重新编译，不能以反射或旧签名掩盖缺失的依赖。

| 所需能力 | 接入口 | 核对事项 |
| --- | --- | --- |
| 骰子、立牌、筹码 | `com.merlinkitsune.starengine.api.astral.AstralDiceApi` | 使用命名空间和唯一 ID，核对注册时机、开放参数和内容冻结状态 |
| 商店抽取 | `chipShopRollSettings`、`setChipShopRollSettings` | 检查默认权重、许可过滤和同一玩家已装备的筹码 |
| 伤害 | `damageCategory`、`registerDamageHook` | [来源与实际命中](../features/damage-rule-registry.md) 分开使用 |
| 玩家型实体与物品交付 | `registerPlayerLike`、`registerPlayerLikeWallet` | [玩家型实体](../features/player-like-entities-api.md) 分别声明支持项与钱包 |
| 队伍与随从 | `com.merlinkitsune.starengine.api.party.PartyApi` | [内置队伍](../features/party-system.md) 由服务端确定成员和关系 |

`common/src/main/java/com/merlinkitsune/astral_dice/apiimpl/` 内的 `AstralDiceServiceImpl` 和 `PlayerLikeTargetsAdapter` 属于主模组实现。附属不要导入这些实现类，也不依赖主模组内部附件、网络包、控件或旧兼容入口。KubeJS 附属按同一公开 API 编译。

修改公共签名后检查服务实现、加载器适配、实际消费方和附属构建。脚本层只公开需要的能力，服务端复核身份、权限和数量。可选联动还需核对缺少依赖时的类加载。
