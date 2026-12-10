# 恶魔轮盘 · 图形界面与交互展示模块

> Java 课程分组项目 · 组员二（陈楚瑜）负责部分
> 交付内容：完整图形界面、界面资源、操作说明

本包是一个**可以单独运行**的完整游戏：Swing 界面 + 一套按课程规则实现的参考引擎。
之所以带引擎，是因为界面必须能独立跑起来才能验证和演示；联调时把参考引擎换成组长的
`GameController` 即可，界面代码一行都不用改（见「五、与核心引擎对接」）。

## 一、我负责的模块

| 任务 | 落点 |
| --- | --- |
| 主菜单、规则页、对战页、结算页 | `ui/MainMenuPanel`、`ui/RulesPanel`、`ui/BattlePanel`、`ui/ResultPanel` |
| 页面切换与整体窗口 | `ui/MainFrame`（CardLayout + Esc 处理） |
| 按钮事件、状态刷新、操作提示 | `ui/BattlePanel` 的刷新与提示逻辑 |
| 不可用按钮控制 | `refresh()` 统一按 `GameApi.isItemUsable()` 与回合状态置灰 |
| 界面资源 | `ui/UiAssets`（Java2D 现场绘制并缓存，不依赖外部图片） |
| 自绘组件 | `ui/component/*`：玩家状态卡、弹药看板、对局记录、道具按钮、圆角按钮 |

## 二、运行方式

环境：**JDK 17 或更高**（本包在 JDK 21 上编译验证），无需第三方依赖。

```bat
:: 方式一：直接运行现成 JAR
run.bat
:: 或
java -jar demon-roulette.jar

:: 方式二：自己编译再运行
build.bat
run.bat
```

macOS / Linux：

```bash
javac -encoding UTF-8 -d build/classes $(find src/main/java -name "*.java")
java -cp build/classes demonroulette.Main
```

截图见 [`screenshots/`](screenshots)：主菜单、规则页、玩家回合、电脑回合、小局结算、胜利、失败。

## 三、目录结构

```text
demon-roulette/
├── src/main/java/demonroulette/
│   ├── Main.java                  程序入口
│   ├── engine/                    参考引擎（联调时可整体替换）
│   │   ├── GameApi.java           界面依赖的唯一接口
│   │   ├── ViewState.java         状态快照（界面只读）
│   │   ├── ActionResult.java      一次操作的结果
│   │   ├── LogLine / LogKind      对局记录
│   │   ├── Player / GameConfig    玩家状态、可调数值
│   │   └── ReferenceGameController.java  规则 + 占位电脑策略
│   └── ui/
│       ├── MainFrame.java         主窗口与页面切换
│       ├── MainMenuPanel.java     主菜单
│       ├── RulesPanel.java        规则说明
│       ├── BattlePanel.java       对战页（本模块核心）
│       ├── ResultPanel.java       结算页
│       ├── BattleStats.java       结算统计
│       ├── UiTheme.java           配色/字体/绘制工具
│       ├── UiAssets.java          界面资源（全部代码绘制）
│       └── component/             自绘组件：PlayerCard、AmmoBoard、LogView、ItemButton、RoundButton
├── src/test/java/demonroulette/   自检与界面截图工具
├── screenshots/                   界面截图
├── demon-roulette.jar             可直接运行
├── build.bat / build.ps1 / run.bat
├── test-engine.log / test-ui.log  自检输出
└── README.md
```

## 四、操作说明

### 4.1 页面

1. **主菜单**：开始游戏 / 规则说明 / 退出游戏。
2. **规则说明**：六条规则（目标、装填、开枪、道具、胜负、操作），可滚动，右下角返回。
3. **对战页**
   - 顶部：对手状态卡（头像、生命值心形、道具、状态标记），右上角返回主菜单。
   - 中部：剩余弹药看板（实弹/空弹数量、枪、当前行动方、小局与比分）＋对局记录。
   - 底部：玩家状态卡 + 操作区（两个开枪按钮、四个道具按钮、操作提示）。
4. **结算页**：胜负、最终比分、开枪次数、使用道具、造成/受到伤害，可「再来一局」或回主菜单。

### 4.2 操作

| 操作 | 鼠标 | 键盘 |
| --- | --- | --- |
| 对自己开枪 | 点击「对自己开枪」 | `A` |
| 对对手开枪 | 点击「对对手开枪」 | `D` |
| 使用道具 | 点击对应道具按钮 | `1` `2` `3` `4` |
| 返回主菜单 | 点击右上角「返回主菜单」 | `Esc`（对局中会二次确认） |
| 继续下一局 | 小局结束后点击「继续下一局」 | — |

道具按钮悬停会显示效果说明；鼠标指针在可点击元素上会变成手型。

### 4.3 什么情况下按钮会置灰

界面不自己判断规则，统一问引擎，因此不会出现"按钮能点但被拒绝"的情况：

- 不是玩家回合（电脑行动中）：两个开枪按钮和全部道具按钮置灰；
- 道具数量为 0：该道具按钮置灰；
- 生命值已满：回复药置灰；
- 已经知道当前弹药：放大镜置灰（避免浪费）；
- 伤害增强已叠满：伤害增强器置灰；
- 小局结束：开枪与道具全部置灰，只保留「继续下一局」；
- 结算/动画过程中：全部操作置灰，防止连点。

### 4.4 提示文案

操作区下方常驻一行提示，随状态变化：

```text
你的回合：A 对自己开枪 · D 对对手开枪 · 1-4 使用道具 · 也可以直接点按钮
对手正在行动…
本小局结束 — 点击“继续下一局”开始新的一局
```

## 五、与核心引擎对接（重点）

### 5.1 界面依赖的契约

界面只依赖 4 个类型，全部在 `engine` 包里，且都是对外只读的：

```java
public interface GameApi {
    void startMatch();                 // 开一场三局两胜
    ViewState view();                  // 当前状态快照
    ActionResult fire(Target target);  // 当前行动方开枪
    ActionResult useItem(ItemType item);
    boolean isItemUsable(ItemType item); // 按钮置灰的唯一依据
    ActionResult aiStep();             // 电脑走一步
    ActionResult nextRound();          // 进入下一小局
}
```

`ViewState` 是快照（生命值、道具、剩余弹药、回合、比分、是否结束），界面不持有引擎对象；
`ActionResult` 告诉界面本次操作产生了哪些记录、是否结束回合/小局/整场。

### 5.2 替换步骤（组长联调时）

1. 让组长的 `GameController` 实现 `GameApi`（或写一个几十行的适配器把组长的方法转成这 7 个方法）。
2. 把 `MainFrame` 里的 `new ReferenceGameController()` 换成组长的实现。
3. 删除 `engine` 包中除 `GameApi / ViewState / PlayerView / ActionResult / LogLine / LogKind / Shell / ItemType / Target` 之外的文件。
4. 界面无需改动。道具、弹药、电脑、战绩的规则都在引擎侧，界面只做展示。

数据流：

```text
玩家点击 → BattlePanel → GameApi.fire/useItem → ActionResult
        → 追加对局记录、刷新看板/状态卡、按钮置灰
        → 若切换到电脑回合，Timer 分步调用 aiStep()，逐步刷新
        → 小局结束：看板显示结果横幅 + “继续下一局”
        → 整场结束：回调 MainFrame 打开结算页
```

### 5.3 参考引擎实现了什么

- 装填：每次 6 发，实弹 2~3 发随机，打乱顺序，公开数量；
- 开枪：实弹 1 点伤害；**空弹打自己保留行动权**，其余射击切换行动方；
- 装填触发：弹药耗尽自动重装，行动方不变；
- 道具：放大镜（记下当前弹药，弹药离膛后失效）、回复药（+1，不超上限）、退弹器（弹出当前弹药，不结束回合）、伤害增强器（下一次射击 +1，最多 +2）；
- 胜负：生命值归零输掉小局，三局两胜，每小局重置生命/道具/已知信息；
- 电脑：只读公开信息与自己用放大镜看到的信息，按"能看就看 → 血量低先吃药 → 已知实弹打对手 / 已知空弹打自己 → 否则按实弹比例选目标"决策。
- 数值集中在 `GameConfig`（生命上限 5、每局 6 发、开局 3 件道具、回复 1、增强上限 +2、先胜 2 局）。

> 电脑策略只是占位：组员三的正式策略实现后替换 `ReferenceGameController.aiStep()` 即可。

## 六、界面资源

`UiAssets` 用 Java2D 把资源画出来并缓存，工程里没有一张外部图片：

| 资源 | 生成方式 |
| --- | --- |
| 背景 | 深色渐变 + 血光 + 暗角 + 划痕/噪点（固定随机种子，保证每次一样） |
| 弹壳（实弹/空弹） | 黄铜底火 + 弹壳渐变 + 高光 + 收口压痕 |
| 心形生命值 | 贝塞尔心形，满/空两种状态 |
| 四种道具图标 | 放大镜、胶囊、弹壳+上箭头、火焰 |
| 枪 | 枪托、机匣、枪管、护木、扳机护圈、枪口与高光 |
| 页面装饰 | 文字发光、圆角卡片、徽标胶囊 |

好处：打包成 JAR、换电脑、发群里都不会出现"图片找不到"；也符合"公开资源采用自行制作素材"的要求。
如果后面想换成美术图，改 `UiAssets` 里对应方法（或加 PNG 加载）即可，其他界面代码不用动。

## 七、验证记录

### 7.1 自动自检（可复现）

```bat
:: 规则自检：200 场随机对局 + 道具/伤害/生命值断言
java -cp "build/classes;build/test-classes" demonroulette.engine.EngineSmokeTest
:: 界面流程自检：30 场完整对局，检查刷新、继续、结算回调
java -Djava.awt.headless=true -cp "build/classes;build/test-classes" demonroulette.ui.BattleFlowTest
```

本机结果：

```text
引擎自检通过，共执行 86805 项断言。
界面流程自检通过：30 场完整对局，结算回调全部触发。
```

### 7.2 界面检查

`PreviewTool` 在无显示器环境把每个界面离屏渲染成 PNG（即 `screenshots/` 七张图），
用于检查布局、文字截断、按钮置灰、结果横幅。已确认：无文字重叠、无缺字方框、五条记录可读。

### 7.3 手工验收清单（对照验收重点）

- [x] 从主菜单 → 规则 → 返回 → 开始游戏，流程完整；
- [x] 空弹打自己保留行动权，可以连续行动；
- [x] 弹药耗尽自动装填，行动方不变，记录里能看到新数量；
- [x] 四种道具使用条件正确，数量用完即置灰，放大镜信息随弹药离膛失效；
- [x] 生命值心形与数字同步，归零后进入小局结算；
- [x] 三局两胜，比分在看板与结算页一致；
- [x] 结算页「再来一局」重开、状态完全重置；「返回主菜单」可回到菜单；
- [x] 对局中按 Esc 有二次确认，确认后电脑计时器停止，不会在后台继续推进。

## 八、已知边界与后续可加的东西

- **战绩保存**（对局次数、胜负）属于组员三，本包未做；`BattleStats` 已经把需要的数据算好，接上即可。
- **音效/动画**：界面已用 Timer 做分步刷新，加音效只需在 `apply(ActionResult)` 里按 `LogKind` 播放。
- **电脑策略**：占位版本，等待组员三替换。
- **难度选择**：可在 `GameConfig` 上再加档位，界面加一个下拉即可。

## 九、课堂展示 30 秒版

> 我负责图形界面。整个程序用 Swing 的 CardLayout 管四张页面：主菜单、规则、对战、结算。
> 对战页上方是对手状态，中间是弹药看板和枪，下方是我的状态和操作区；所有状态都从引擎的
> `ViewState` 快照刷新，按钮能不能点由 `isItemUsable` 决定，所以不会出现"点了没反应"。
> 弹药、心形、道具图标这些资源都是用 Java2D 画的，打包成 JAR 也不会丢图。
> 联调时组长的引擎只要实现 `GameApi` 这七个方法，界面不用改。
