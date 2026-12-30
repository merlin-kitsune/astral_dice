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

### 2.0.0-rc.1

- 构建覆盖 Forge 1.20.1、NeoForge 1.21.1 和 NeoForge 26.1.2。客户端显示与公共玩法配置分开验证，覆盖默认值、备份、迁移与重复启动。研究、进度、配置、小史莱姆与队伍检查各有独立 Gradle 任务。
- 以固定的 StarEngine 提交编译、测试并发布到本机 Maven，再编译本体。Forge 取 `reobfJar`，两条 NeoForge 线取 `jar`。本体工作流直接调用 `check`、专项检查与生产打包任务，避开子项目 `build` 关联的投放任务。
- 附属联合打包区分 KubeJS 三线与 TLMDice 双线，检查版本和本地目录。RC 验收沿用两个附属的原版文件，联合打包不进入本体发布工作流。
- 更新随从装备、治疗、立牌和手册检查。以实际卸装接口和异常清理测试覆盖注册扩展。动作栏审计分别检查两条避让路径，多行提示检查覆盖直接取词、动态键、效果说明与分行辅助方法。
- `tools/release_check.py` 复核三线版本、库提交、依赖范围、入口类、生产附件、玩家说明与上传计划。工作流将构建与发布分开授权，GitHub 补传前核验已有附件，CurseForge 上传回执不明或重复时中止本批。详见[候选版记录](../../release/2.0.0-rc.1/VALIDATION.md)。
