# Windows 实机测试台

用 Git Bash 在开发工作树根执行。仅经用户授权启动实机。按根 AGENTS.md 取得互斥锁，核对 25585、25565、25575 和进程归属。一次只运行一条线。自动化通道是独立 AutoJS，端点为 `http://127.0.0.1:25585/mcp`。

## 准备

- 隔离超平坦世界，启用死亡立即重生及 Superflat World No Slimes。测试期间关停干扰生物 AI，涉及 AI 的场景另设对照。玩家死后重新取对象。
- 窗口 1920 × 1080，GUI 2，游戏音量 20%。Forge 使用 Embeddium 与 Oculus，NeoForge 使用 Sodium 与 Iris。默认光影为 `ComplementaryReimagined_r5.10.zip`。兼容性对照单列例外。
- 区分开发客户端与生产 JAR，核对双方版本和来源。生产包只从对应工作树的 `build/libs` 取，保留 SHA-256。测试前置不带入发布包。

## 操作

从下列步骤中选择获准的操作。示例使用 1.21.1，其他版本为 1.20.1 和 26.1.2。切换版本时也要换用匹配的用例。

```bash
bash scripts/test/win/mt.sh --version 1.21.1 --phase preflight
bash scripts/test/win/mt.sh --version 1.21.1 --phase env
bash scripts/test/win/launch.sh --version 1.21.1 --quickplay testworld --wait-world 60
bash scripts/test/win/mt.sh --version 1.21.1 --phase cases --case scripts/test/cases/AUTOJS-SMOKE-1.21.1.json
bash scripts/test/win/mt.sh --version 1.21.1 --phase report
bash scripts/test/win/stop.sh --version 1.21.1
```

启动就绪默认限时 90 秒。加载错误或超时先保留日志，只收停本次进程。依次核对健康检查、状态和两侧只读求值，进入世界后再做业务验证。按[用例规范](../TESTING-SPEC.md)保存本次原始证据到 `run/.mt-tmp/` 下独立目录，复核端口退出、还原临时前置并清理自己的锁。
