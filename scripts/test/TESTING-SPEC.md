# AutoJS 测试用例

## 离线检查

在仓库根运行以下命令。它们不启动 Minecraft。

```bash
python -B scripts/test/lib/mt_case.py validate --require-judgment
python -B scripts/test/lib/mt_case.py audit
python -B scripts/test/mt_gen_case.py --version 1.21.1 --new lingling_sign --dry-run
```

用例位于 `scripts/test/cases/`。`case_id` 唯一，`version` 取 `1.20.1`、`1.21.1` 或 `26.1.2`，`channel` 必须显式为 `autojs`。先验证端点，再分别验证服务端和客户端。模板只给出步骤骨架，填写能区分成功与失败的功能断言后再执行。

- `steps` 按顺序执行。`mcp_status` 只验证通道。`eval_js` 指定 `side`、`code` 和 `expect`，或用 `save_as` 保存结果供 `asserts` 的 `state` 引用。等待状态变化用 `await_state`，布尔条件需在超时前返回 true，勿另写 `expect`。轮询条件应针对被测功能。
- 视觉检查保存截图，报告写明分辨率、GUI 比例和观察结果。固定等待、只有截图或没有崩溃都不足以证明功能正确。
- 服务端核对对象、装备、实际数值和冷却。死亡、跨维度或重载后重新取对象。受生物行为影响的场景须通过 AutoJS 关停干扰生物 AI 并核对状态，记录控制组。缺失证据时标为未验证。
- 失败保留现场、用例、日志和首个异常。用户中断不计通过率。报告只聚合本次证据，环境异常和产品失败分别记录。

## 实机

需用户授权并取得工作树锁。参见 [Windows](win/README.md) 或 [Linux](linux/README.md)。首选单版本、单用例，`--phase cases` 需要已有本轮就绪的世界。测试会改动角色或世界，只在隔离副本中执行。新增用例须核对当前注册表和调用点，禁止依赖已停用的探针指令。

## 附录 A：工具链与发布工程变更记录（自 CHANGELOG 移出）

- `2.0.0-pre.6` 的立牌、卡牌、筹码和全体事件设计表已与该版机制同步。`3fb93ac1f` 补齐了 `card_skills.xlsx`、`chip_skills.xlsx` 和 `global_events.xlsx`。
