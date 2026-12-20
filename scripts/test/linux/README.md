# Linux 测试台

三线版本参数为 1.20.1、1.21.1 和 26.1.2。使用原生 Bash 和对应 Java 工具链。执行前先读[根工作约定](../../../AGENTS.md)与[用例规范](../TESTING-SPEC.md)。仅在用户明确授权后启动。

## 与 Windows 台差异

本目录提供环境准备、最小启动路径和收停脚本。运行前检查锁、进程和端口，使用独立测试世界。世界状态、立即重生和干扰生物 AI 要单独核实。启动成功不代表用例通过。

~~~bash
bash scripts/test/linux/env.sh --help
bash scripts/test/linux/launch.sh --help
bash scripts/test/linux/stop.sh --help
~~~

按脚本实际选项指定版本和世界，启动就绪限时 90 秒。保留本轮 AutoJS 服务端、客户端、截图与日志证据。结束后收停本次进程，核实端口并还原临时前置。
