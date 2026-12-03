# 星之骰戏 1.6.3 玩家更新日志

本版汇总自 **1.6.2** 以来的安全气囊调整与 Fabric 反击修复。

## 平衡与体验调整

- **安全气囊** — 消耗 6 层充能抵消致命伤害，冷却 1 分钟。触发前生命值不足 20 点时恢复到 20 点，最大生命值低于 20 点时直接回满。触发前已有 20 点或更多时保留原值。气囊触发时不再对攻击者反击，也不会开启反击状态。

## 问题修复

### 反击

- **Fabric 1.20.1、1.21.1** — 反击规则与 Forge、NeoForge 一致。符合条件的近战命中消耗 1 层反击，开启 10 秒反击状态。期间再次反击无需扣层，同一游戏刻的重复反击只结算一次。
- **金鲤立牌与守卫者** — 金鲤只在反击状态开启时获得金鳞。守卫者的光束按远程伤害处理。

## 安装要求

- 五条线均需单独安装与 Minecraft 版本、加载器匹配的 **StarEngine 1.2.1 或以上版本**，且低于 2.0.0。[下载 StarEngine](https://www.curseforge.com/minecraft/mc-mods/starengine/files)
- **Forge 1.20.1** 需要 Forge 47.1.47 或以上、Curios 5.x，以及 Mixin Booster 0.1.3 或以上或者 Sinytra Connector。
- **NeoForge 1.21.1** 需要 Curios 9 或以上。**NeoForge 26.1.2** 需要 Curios 15 或以上。
- **Fabric 1.20.1、1.21.1** 需要 Fabric API。CurseForge 包将 Trinkets 列为必需依赖。
