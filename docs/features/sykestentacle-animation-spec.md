# sykestentacle 模型与动画调用规则

## 1. 动画调用规则（本文件核心）

| 动画名 | 用途 | 时长 | 循环标记 | 调用时机 |
|---|---|---|---|---|
| `animation.tentacleidle` | 触手**待机**动画 | 4.11 s | `loop: true` | 空闲态常驻循环 |
| `animation.tentacleattack` | 触手**攻击**动画 | 2.46 s | `loop: true` | 进入攻击动作时播放一次，播完显式切回待机 |

- 动画 ID 带 `animation.` 前缀，取用时要写全（Bedrock / GeckoLib 均按同名索引）。
- 两条动画都标了 `loop: true`：`tentacleidle` 正是靠它自循环；`tentacleattack` **语义上按一次性攻击使用**，播放器必须在 2.46 s 结束点显式切回 `animation.tentacleidle`，不能依赖 loop 标记（否则会一直重复挥击）。
- `animation.tentacleidle` 驱动 21 根骨骼、`animation.tentacleattack` 驱动全部 22 根（含 2026-10-29 新增的空父骨 `bone`）；切换时不需要按骨骼挑 blend 名单，直接整体过渡即可。
- 除 `animation.tentacleattack` 的 `bone2` 有位移（`position.y` 0 → −3 → 0）外，其余通道位置恒 0、缩放恒 1，所以**过渡只需要处理旋转混合**。

## 2. 动画内容

| 动画 | rotation 关键帧总数 | 驱动骨骼 | 峰值动作 | 首尾接缝 |
|---|---|---|---|---|
| `animation.tentacleidle` | 1319 | 21/22（不含空父骨 `bone`；XIPAN 吸盘与 bone13 近静止） | Z 轴摆动沿链递增，bone10/11 峰值 ≈43° | 0.00°（无缝循环） |
| `animation.tentacleattack` | 617 | 22/22 | `bone2` 绕 X 连续旋转 −438.4°（≈1.22 圈，t=0.79 s） | 362.0°（≡ −2°，视觉同向） |

### 2.1 `animation.tentacleidle`（待机，4.11 s）

一条**从根部传到末端的行波**：链上各段在三轴小幅摆动，Z 分量最大；幅度沿链递增、峰值时刻沿链依次延后。

| 骨骼 | rotation kf | 最大摆角 X / Y / Z (°) |
|---|---|---|
| bone2 | 100 | 0.41 / 0.21 / 1.19 |
| bone3 | 100 | 0.90 / 0.35 / 2.69 |
| bone4 | 100 | 1.61 / 0.20 / 4.68 |
| bone5 | 100 | 2.93 / 2.02 / 7.48 |
| bone6 | 100 | 5.35 / 5.93 / 11.20 |
| bone7 | 100 | 8.27 / 6.72 / 17.40 |
| bone8 | 100 | 13.90 / 5.27 / 31.66 |
| bone9 | 100 | 16.18 / 3.62 / 35.28 |
| bone10 | 100 | 21.93 / 10.13 / 43.28 |
| bone11 | 100 | 22.05 / 22.80 / 42.16 |
| bone12 | 100 | 23.82 / 40.43 / 36.87 |
| bone13 | 65 | ≤0.01（近静止） |
| XIPAN1 / XIPAN_origin2 / 3 / 4 | 15 / 28 / 42 / 59 | ≤0.001 / ≤0.002 / ≤0.002 / ≤0.005（吸盘几乎不形变） |
| root / bone14 / bone16 / bone17 / bone18 | 2 | 0（完全静止） |

### 2.2 `animation.tentacleattack`（攻击，2.46 s）

| 时间段 | 内容 |
|---|---|
| 0.00 – 0.21 s | 起手：`bone2` X 0 → −62.7°，`position.y` 开始下压 |
| 0.21 – 0.79 s | 主挥：`bone2` X 冲到 −438.4°、Z 到 −143.4°，`position.y` 压到 −3；链上各段在 0.54 s 附近到 30–35° 峰值后反向甩回 |
| 0.79 – 1.00 s | 回收：`bone2` 回到 −370.0°，位移在 1.01 s 归 0 |
| 1.00 – 2.08 s | 余波：远端 bone8–bone12 依次在 1.21–1.50 s 到达峰值（鞭梢延迟 0.7–1.0 s）后收敛 |
| 2.08 – 2.46 s | 静止保持 0.38 s，结束时 `bone2` 停在 −362.0°（≡ −2°） |

| 骨骼 | attack kf | 峰值 \|X\| @时刻 | 最后一次变化 |
|---|---|---|---|
| bone2 | 38 | 438.4 @0.79 s | 1.46 s |
| bone3 | 43 | 33.4 @0.54 s | 1.58 s |
| bone4 | 46 | 35.0 @0.54 s | 1.83 s |
| bone5 | 50 | 33.2 @0.54 s | 2.04 s |
| bone6 | 51 | 31.7 @0.71 s | 2.04 s |
| bone7 | 55 | 23.9 @0.75 s | 2.21 s |
| bone8 | 57 | 22.3 @1.21 s | 2.25 s |
| bone9 | 60 | 21.3 @1.29 s | 2.46 s |
| bone10 | 60 | 21.7 @1.38 s | 2.42 s |
| bone11 | 60 | 22.1 @1.46 s | 2.46 s |
| bone12 | 60 | 26.6 @1.50 s | 2.46 s |
| bone13 / XIPAN1 / XIPAN_origin2–4 / bone14 / 16 / 17 / 18 / root | 2–8 | ≈0（不参与） | — |

## 3. 模型结构摘要

| 项 | 值 |
|---|---|
| 骨骼 | 22（1 root + 1 空父骨 `bone` + 12 段主链 bone2…bone13〔`bone2` 挂在 `bone` 下〕 + 4 组 XIPAN 吸盘 + 4 个静态子骨骼 bone14/16/17/18） |
| 立方体 | 97（底盘 1 + 主链 12×4 + 吸盘 4×8 + 静态子骨骼 4×4），全部 6 面，共 582 面 |
| 贴图 | `textures/texture.png` 512×512，UV 空间 256×256（2 px/单位） |
| 尺寸 | 通高 ≈47.3 单位 ≈2.96 格；底盘 39.2×0.1×36 单位 ≈2.45×2.25 格 |
| 可见边界 | 宽 5 / 高 4.5 格，offset y=1.75 |
| 工程格式 | Blockbench 4.10 / `model_format: bedrock` / `bedrock_animation_mode: entity` |

## 实体接入

使用本线匹配的 StarEngine 与 GeckoLib，核对动画名称、服务端攻击触发和客户端切回待机。不要按渲染帧数结算伤害。


| 项 | 值 |
|---|---|
| 实体 id | `astral_dice:sykestentacle`（`/summon astral_dice:sykestentacle`，无刷怪蛋、无自然生成） |
| 基类 | `LivingEntity implements GeoEntity`，`MobCategory.MISC`，`sized(2.6F, 3.0F)`，`clientTrackingRange(10)` |
| 属性 | `MAX_HEALTH = 20`、`KNOCKBACK_RESISTANCE = 1.0`（`EntityAttributeCreationEvent` 里提交） |
| 待机控制器 | id `idle`，过渡 5 tick，`RawAnimation.begin().thenLoop("animation.tentacleidle")` —— 常驻循环 |
| 攻击控制器 | id `action`，基础状态 `PlayState.STOP`，`triggerableAnim("attack", RawAnimation.begin().thenPlay("animation.tentacleattack"))` |
| 触发点 | `hurt(DamageSource, float)` 里 `super.hurt(...)` 返回 `true` 时 `triggerAnim("action", "attack")`（即**受伤成功**触发一次，播完回落到 `idle`） |

控制器常量在实体类里是 `CONTROLLER_IDLE = "idle"` / `CONTROLLER_ACTION = "action"` / `ANIM_IDLE = "animation.tentacleidle"` / `ANIM_ATTACK = "animation.tentacleattack"`，与第 1 节的调用规则一一对应；动画 ID 保留 `animation.` 前缀（anim json 里的键名就是这个全名）。

### 6.2 资源落点（各线同一套）

| 资源 | 路径 |
|---|---|
| 几何 | `assets/astral_dice/geo/sykestentacle.geo.json` ← `models/sykestentacle/models/main.geo.json` |
| 动画 | `assets/astral_dice/animations/sykestentacle.animation.json` ← `models/sykestentacle/animations/default.animation.json` |
| 贴图 | `assets/astral_dice/textures/entity/sykestentacle.png` ← `models/sykestentacle/textures/texture.png` |
