# 赏金板联动

安装 [Bountiful](https://www.curseforge.com/minecraft/mc-mods/bountiful) 后，Forge 1.20.1 和 NeoForge 1.21.1 的各悬赏令同时使用 Bountiful 自带的原版物品池、Astral Dice 池和已安装附属提供的池。NeoForge 26.1.2 同步内置数据。填充货币池使用 NeoForge 版 Bountiful 支持的格式。

## Astral Dice 物品

| 类别 | 内容 |
|---|---|
| 骰子 | 普通骰子、黄金骰子、玻璃骰子、下界岩骰子 |
| 卡牌 | 通用战斗牌与效果牌，作为奖励 |
| 材料 | 星币、星币袋、星盘、黄金星盘、再生试剂、导电线材、星币尘、标记涂料 |
| 空白材料 | 空白立牌可作为需求或奖励，基础权重 ×2。空白筹码只作为奖励，基础权重 ×0.15 |
| 抽事件物品 | 奇怪的问号只作为奖励，基础权重 ×0.10 |

Bountiful 会结合条目品质、数量、价值、玩家声望和其他池的权重决定最终抽取结果。专属牌、巅峰牌、可装备筹码与立牌、钻石级及以上骰子不进池。魔力晶核仍通过专属首领掉落获取。黄金星盘作为需求时价值为 18000，用来平衡两项最高价值的 Astral Dice 奖励。

## 重载和附属

Bountiful 完成首次加载或 `/reload` 后，联动在低优先级回调中使用原始模组资源重建池。各职业悬赏令保留本职业的原版主题，并自动合入原版通用池和 Astral Dice 池。同名第三方覆盖、配置池替换和锦致装饰专用池均排除。Bountiful 的其他配置仍由 Bountiful 自己管理。已生成的订单会随赏金板自然刷新。

附属把 Astral Dice 声明为必需依赖，在附属自己的 JAR 中，于 `data/bountiful/bounty_pools/<附属 mod id>/` 提供标准 Bountiful JSON。文件名以 `_objs.json` 或 `_rews.json` 结尾，分别表示需求和奖励。条目使用附属自身命名空间中的已注册物品。筹码、立牌和超出允许档位的骰子会被过滤。只有满足标准 `requires` 依赖条件的池才会启用。当前 TLMDice 和 KubeJS 附属本身没有注册物品。

运行 `python scripts/verify/verify_bountiful_pools.py --root <项目根目录>` 可校验三线数据。
