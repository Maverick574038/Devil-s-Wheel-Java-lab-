# 恶魔轮盘 Java 课程项目

整合版使用 Java 17 和 Swing。程序入口为 `com.team.buckshot.GameApplication`，主菜单提供开始游戏、规则说明、历史战绩和退出游戏。

默认启动整合图形版，使用主项目的规则、AI 和存档。旧界面可通过 `java -jar target/buckshot.jar --classic` 启动。已有旧版 target 目录时请先重新构建。

## 构建与运行

使用 JDK 17 或更高版本。请在项目根目录运行，以便每次启动读取同一份战绩。

- Windows 下双击 `run.bat`，首次启动会调用 PowerShell 构建。修改源码后先运行 `build.bat`，成功后再运行 `run.bat`。
- 已安装 Maven 时，执行下列命令即可运行测试、打包并启动游戏。

```sh
mvn clean package
java -jar target/buckshot.jar
```

macOS 或 Linux 仅安装 JDK 时，可以在终端直接编译运行。

```sh
mkdir -p target/classes
find src/main/java -name '*.java' -exec javac --release 17 -encoding UTF-8 -d target/classes {} +
java -cp target/classes:src/main/resources com.team.buckshot.GameApplication
```

## 游戏操作

点击「开始游戏」后选择「对自己开枪」或「对对手开枪」。电脑会自动行动。每小局结束后点击「继续下一局」，先赢两局的一方获胜。结算后可以重开或返回主菜单。

每小局双方各有放大镜、药品、退弹器和增伤道具各一个。对局界面会显示当前可用的道具、双方的道具数量和增伤状态。放大镜结果仅显示给使用者。

完成整场比赛后，战绩保存在运行目录的 `data/matches.tsv`。主菜单可查看已保存的战绩。保存失败时，请在结算页重试。离开结算页时确认放弃会丢失未保存的战绩。

战绩只接受 2∶0、2∶1、1∶2 和 0∶2，胜者须与比分一致。读取到异常记录时，界面会显示错误，原文件会保留。修复文件后，可以在退出前重试保存。

## 测试与验收

2026-12-14 在 Windows 本地图形整合版执行 `mvn -o "-Dai.matches=10000" test`，53 项通过，失败、错误、跳过均为 0。退弹器在同一组 10,000 场模拟中的使用次数由 0 增至 9,248。详见[电脑决策复验记录](docs/AI_RECORDS.md#退弹器复验)。

运行 `mvn test` 可单独执行全部测试。新增 CoreBridgeTest 两项测试，覆盖道具、重新开赛、轮换先手和战绩编号。图形桌面可另行运行以下检查（macOS 或 Linux，使用临时战绩目录）。

```sh
mkdir -p target/gui-tests
javac --release 17 -encoding UTF-8 -cp target/buckshot.jar -d target/gui-tests src/graphical/test/*.java
java -cp target/buckshot.jar:target/gui-tests com.team.buckshot.graphical.GraphicalSmoke
```

以下为旧版验收记录。2026 年 12 月 12 日在 macOS 上使用 Temurin 21，按 Java 17 目标编译并通过 JUnit 4.13 运行了 37 项测试。Swing 流程在无窗口模式下运行，Windows 脚本和桌面窗口仍需实机验证。

| 测试范围 | 通过数 |
| --- | ---: |
| 对局规则、道具效果与失败重试 | 14 |
| [弹仓、库存和道具联调](docs/ITEMS.md) | 11 |
| 电脑策略与合法动作 | 5 |
| 战绩读写、比分、去重和并发 | 5 |
| 菜单、整场对局和战绩回读 | 2 |


组员使用同一提交，在有图形桌面的机器上按以下顺序验收：

1. 在干净检出的项目目录运行 `mvn clean package`，确认规则、存档和 Swing 对局流程测试通过。
2. 运行 `java -jar target/buckshot.jar`，从「规则说明」返回主菜单。从主菜单开赛，使用至少一个道具，打到整场结算并核对比分。
3. 退出程序，从同一目录重新启动。点「历史战绩」，核对刚结束的比赛与比分。工作目录决定读取哪个 `data/matches.tsv`。
4. 将操作系统、JDK 版本、提交编号和验收结果记到项目记录中。遇到界面问题时附上截图和操作步骤。

审核代码可以从 `GameApplication` 开始。图形版使用 `visual` 包中的美化面板，`RecordedGame` 汇总玩家统计，`CoreBridge` 将操作交给 `GameController` 并转换只读快照。整场结束后 `GraphicalGame` 用后台线程保存控制器生成的战绩。独立版源码保留在 standalone-ui，修改正式界面请编辑 src/main/java 下的 visual 和 graphical 包。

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

## M1 核心与接入

- `GameController` 实现 `GameApi`，负责校验动作、处理伤害、决定行动方和结算。内部的 `Player` 保存生命和胜局数，`GameState` 管理比赛阶段、先手和公开日志。
- `new GameController(magazine, aiStrategy)` 接收弹仓和电脑策略。弹仓可实现 `core.Magazine` 的五个方法，也可以在组装时用适配器转接现有 `AmmoMagazine`；这五个方法与原弹仓契约的同名方法一致。
- `AiStrategy` 接收电脑视角的只读快照。界面通过 `GameApi` 读取真人视角，合法动作只在该观察者的行动回合提供。
- `GameControllerTest` 用固定弹序完成 2:0 和 2:1 的比赛，并验证重新装填、非法操作和电脑单步。M3 由 `GameApplication` 注入支持查看队首的弹仓和文件战绩库。

## Maverick的开发顺序

| 阶段 | 工作 | 验收条件 |
| --- | --- | --- |
| M0 | 建立 Maven 工程，固定公共接口、数据类和规则常量 | Java 17 目标编译通过，公共接口可被队友模块引用 |
| M1 | 实现 `Player`、`GameState` 与 `GameController`，先接入弹药和基础电脑 | 固定弹序下验证伤害、行动权、重装和两胜结算 |
| M2 | 用 `GameApplication` 组装模块，接入 Swing 界面 | 从主菜单进入并完成一场无道具比赛 |
| M3 | 实现四种道具效果，接入战绩文件 | 验证道具边界、放大镜信息隔离、战绩去重及保存失败提示 |
| M4 | 组织全组走完整流程 | 在干净环境构建、启动、完成对局并重新读取战绩 |

分工和规则见 [开发规范 V1.1](docs/DEVELOPMENT_SPEC.md) 与 [Git 协作](docs/GIT_WORKFLOW.md)。

## 独立界面演示包

仓库保留了此前上传的 `demon-roulette.jar` 和独立演示包测试日志。该演示包使用自己的参考引擎，入口为 `demonroulette.Main`，需要 JDK 21 或更高版本。上面的 Maven 构建和 `com.team.buckshot.GameApplication` 启动命令适用于当前整合版。

独立演示包的界面说明见[随包上传的 README](https://github.com/Maverick574038/Devil-s-Wheel-Java-lab-/blob/7b00c181d62ee2fbd1aac2624a816f87e17f15fa/README.md)。
