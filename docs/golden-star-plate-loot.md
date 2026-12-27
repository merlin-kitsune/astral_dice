# 黄金星盘掉落

适用于 Forge 1.20.1、NeoForge 1.21.1 和 NeoForge 26.1.2。

## 结构

| 来源 | 每次生成的概率 |
| --- | --- |
| 末地城和末地船、猪灵堡垒藏宝室、埋藏宝藏 | 10% |
| 猪灵堡垒的桥、疣猪兽棚和其他宝箱 | 5% |
| 下界要塞、通往末地的要塞（走廊、十字路口、图书馆） | 5% |
| 沉船、沙漠神殿、丛林神庙、海底废墟 | 5% |
| 第三方结构宝箱 | 3% |
| 不祥宝库（两条 NeoForge 线） | 5% |

每次成功判定获得 1 个。原版海底神殿通过远古守卫者的击杀掉落获得。既有宝箱在首次生成战利品时适用新概率。

## 击杀

玩家需要在骰子饰品栏装备属于 `#astral_dice:dice_t2`、`#astral_dice:dice_t3` 或 `#astral_dice:dice_t4` 的骰子。由玩家造成最后一击时，精英怪物以 3% 概率掉落 1 个，首领必掉 1 个。精英包括末影人、卫道士、唤魔者、猪灵蛮兵、远古守卫者、女巫、劫掠兽、潜影贝、恶魂、凋灵骷髅、烈焰人和旋风人（在提供该生物的版本中）。首领包括末影龙、监守者和凋灵。首领与精英分类重叠时，按首领结算。

暮色森林的死灵书和骷髅德鲁伊不在默认精英名单中。当它们的最大生命值达到 30 或防御力达到 10 时，仍按精英结算。判定时不计入星骰按个体和世界时间追加的防御。以暮色森林 Forge 4.3.2508 为例，死灵书的默认最大生命值为 30，因此仍是精英。

## 数据包接入

- 新战利品表放在 `chests/` 下，或将表的类型设为 `minecraft:chest`，即可使用第三方结构的默认概率。结构沿用已有原版表时，按该原版表的概率结算。
- 如需为特定箱子加设规则，在 `data/<namespace>/astral_dice/loot/*.json` 中添加 `target_kind` 为 `chest_bonus` 的规则。用 `targets` 指定表 ID，用 `table` 指向 `chests/` 下的附加奖励表。较高的 `priority` 优先。原版默认规则的优先级为 100，第三方默认规则为 10。
- 可覆盖 `data/astral_dice/astral_dice/loot/golden_star_plate.json` 调整内置规则。概率取自各条规则所引用的战利品表。不祥宝库使用原有的 5% 奖励池。
- 首领会读取 `#c:bosses` 和 `#forge:bosses`。模组或数据包也可扩展 `#astral_dice:golden_star_plate_bosses` 和 `#astral_dice:golden_star_plate_elites`。Forge 1.20.1 使用 `tags/entity_types`，两条 NeoForge 线使用 `tags/entity_type`。在已有实体类型上制作的自定义首领可用 `/tag` 为该实例添加 `astral_dice_boss`。
