# Jade 商店倒计时

三线入口均为 `compat/jade/AstralDiceJadePlugin`。仅在 Jade 已加载、玩家有效且剩余时间大于零时显示。按玩家与当前游戏刻计算，不能在方块上共享一份倒计时。

| 方块 | 提示 | 对应状态 |
| --- | --- | --- |
| 卡牌商店 | 补货倒计时 | `ModAttachments.getShopTransferCooldownEnd` |
| 筹码商店 | 可进入倒计时 | `ChipShopState.cooldownUntil` |
| 抽奖盒 | 可进入倒计时 | `ModAttachments.getEventDrawerCooldownUntil` |

两条 NeoForge 由服务端数据提供者读取玩家状态，客户端仅显示存在的数据。Forge 按该线客户端同步状态处理。以 `M:SS` 显示，计时结束、无数据、非目标方块均不加行。检查两名玩家看向同一方块，以及冷却结束和跨维度后的显示。
