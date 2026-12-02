# Devil-s-Wheel-Java-lab-
project for java course's final exam, aiming at mimicking the interesting game.

当前工程按团队开发规范 V1.1 建立。M0 已提供公共接口、只读数据类和游戏参数。此版本供组员基于统一接口开始开发。

## 构建

需要 JDK 17 或支持 Java 17 编译目标的更高版本，以及 Maven。在项目根目录执行：

```sh
mvn clean package
```

只有 JDK 时，可用以下命令检查所有主源码。若 `target/classes` 尚未创建，请先运行第一行。

```sh
mkdir -p target/classes
find src/main/java -name '*.java' -exec javac --release 17 -encoding UTF-8 -d target/classes {} +
```

M0 的 14 个 Java 源文件已按 Java 17 目标编译，项目可通过 Maven 打包。游戏启动入口在联调阶段接入。

## 公共接口

| 类型 | 调用关系 |
| --- | --- |
| `GameApi` | Swing 界面调用该接口开始比赛、提交真人动作、执行一次电脑动作、切换小局和读取战绩。 |
| `GameView` | 核心向界面和电脑提供各自视角的只读快照，构造参数按开发规范字段顺序排列。道具表缺项按零补齐。 |
| `GameAction` | 界面和电脑通过 `shoot(Target)`、`useItem(ItemType)` 创建动作。动作可按值比较，可直接检查 `legalActions.contains(...)`。 |
| `AiStrategy` | 核心传入电脑视角的 `GameView`，策略返回一个合法动作。 |
| `RecordRepository` | 核心通过该接口保存和读取战绩。 |
| `ItemContext` | 核心准备道具数量、生命和弹药等条件供道具服务校验。 |
| `GameConfig` | 核心与弹药道具模块共用生命、伤害、装填、道具和赛制参数。 |

## 周羿的开发顺序

| 阶段 | 工作 | 验收条件 |
| --- | --- | --- |
| M0 | 建立 Maven 工程，固定公共接口、数据类和规则常量 | Java 17 目标编译通过，公共接口可被队友模块引用 |
| M1 | 实现 `Player`、`GameState` 与 `GameController`，先接入弹药和基础电脑 | 固定弹序下验证伤害、行动权、重装和两胜结算 |
| M2 | 用 `GameApplication` 组装模块，接入队友的 Swing 界面 | 从主菜单进入并完成一场无道具比赛 |
| M3 | 实现四种道具效果，接入战绩文件 | 验证道具边界、放大镜信息隔离、战绩去重及保存失败提示 |
| M4 | 组织全组走完整流程 | 在干净环境构建、启动、完成对局并重新读取战绩 |

分工和规则见 [开发规范 V1.1](docs/DEVELOPMENT_SPEC.md) 与 [Git 协作](docs/GIT_WORKFLOW.md)。
