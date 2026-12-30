# 发布前检查与未决问题

适用于星之骰戏与 StarEngine `2.0.0-rc.1`。安装前请[核对平台和前置](README_ZH.md#安装与联动)，先备份世界与玩家数据。已完成的检查见[本轮记录](release/2.0.0-rc.1/VALIDATION.md)。

## 整合包兼容提醒

### NeoForge 1.21.1 启动时报告 Sable 注入失败

同装 Sable 2.0.6、Create 6.0.10、Create Aeronautics 1.3.3 和女仆法术扩展 1.9.2 等模组时，启动可能停在 `sable$contraptionInitialize`，显示 `AbstractContraptionEntityMixin` 注入命中 0/1。移除星之骰戏、StarEngine 和两个星骰附属后仍可复现。

若日志吻合，请保留原实例，在副本中核对这些模组的版本。测试组仅将女仆法术扩展改为 1.9.3-alpha.1 后可以进世界，女仆联动通过。该版本是测试版，机械动力、Flywheel、飞行器与渲染组件的其他组合有待单独核验。

### NeoForge 26.1.2 开光影时报告轮廓渲染错误

Iris 1.11.4 搭配 Complementary Reimagined r5.10 时，关闭星骰选择器，给原版猪添加发光效果也会出现五条 `Iris/FATAL`，涉及 `outline_no_cull` 与 `entity_outline/0` 至 `3`。分别在含 FFAPI 的环境和含 Modern UI、ImmediatelyFast 的环境做了对照，两次都能继续游戏。若遇到轮廓异常，可先关闭光影做对照，反馈时附上光影包名、模组版本与首条错误。仍需单独验证开发环境的采样器断言。

### 效果牌扣血与说明不符

本版已处理神化属性给效果牌直接伤害追加暴击的问题。标记、按目标防御力计算的伤害和电击手套的后续伤害仍会生效。若实际扣血仍超出预期，请记录牌名、目标、出牌前后的生命值、赐福与标记状态、立牌和筹码，并附上模组版本清单。当前对照只覆盖[验收范围中的测试版本](release/2.0.0-rc.1/VALIDATION.md#验收范围)。

## 正式版前的补测

- 用有代表性的旧服存档副本和两个独立客户端，核对 Curios 槽位与卸装、旧角色研究权限、商店货架、反击归属、调查排队、换队和 Token 的跨维、死亡及重登行为。另查异常关服后板砖表现实体是否残留。
- 复查在不同分辨率、界面比例下的书籍排版、动作栏遮挡和小猎手提示的显示位置。重点看选择器提示续期、物品名、吸收生命和连续操作时的重复提示。
- 1.21.1 的女仆槽位在同一刻连续注入多次装备变更时曾出现 `curios:sync_stack` 异常。分步装备与正常死亡恢复已通过。仍需区分玩家快速点击、多端同步和测试注入，避免把压力测试结果当成正常操作结论。
- 远端发布前，先确认 StarEngine 固定提交可获取，再核对两仓工作流与最终附件。按[发布核对表](release/2.0.0-rc.1/VALIDATION.md#发布顺序)分渠道验收。

[测试规范](scripts/test/TESTING-SPEC.md) · [报告模板](scripts/test/reports/_template.md) · [工程参考](docs/agent/PROJECT-REFERENCE.md)
