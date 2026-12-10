# 现行开发规范 V1.1

V1.1 为交接整理版，成员姓名与分支已补齐，玩法和接口沿用此前规范。

## 1 游戏规则

| 项目 | 约定 |
|---|---|
| 模式 | 单机真人 HUMAN 对电脑 COMPUTER；三局两胜 |
| 生命 | 每小局初始和上限均为 3；最低 0 |
| 先手 | 第 1、3 小局真人，第 2 小局电脑 |
| 装填 | 总量在 2～8 等概率选择，实弹数在 1～总量减 1 等概率选择，其余空弹，再洗牌 |
| 消耗 | 每次移除队首一发，不能在每次射击时重新随机类型 |
| 伤害 | 实弹 1，增伤实弹 2，空弹 0 |
| 行动权 | 仅向自己射出空弹时保留；其余射击切换；使用道具后保留 |
| 弹药耗尽 | 小局未结束才重新装填，保留已确定的行动方，不补生命/道具 |
| 小局结束 | 生命归零后立即结算；不再切换或装填 |
| 新小局 | 点击下一小局；重置生命、道具、增伤、已知信息与小局赢家，编号加一并装填 |
| 整场 | 两胜即结束，按唯一比赛编号保存一次；整场结束可重开并使用新编号 |
| 非法操作 | 返回失败，无弹药/道具消耗，无回合或比分变化 |

每小局双方各有每种道具一个，重装不补充。剩余实弹/空弹数、双方生命、道具与增伤是公开信息。

| ItemType | 效果与限制 |
|---|---|
| MAGNIFIER | 看下一发，仅使用者知晓；对应弹药移除/射出或重装后信息失效 |
| MEDICINE | 回 1 血；满血不允许且不扣道具 |
| EJECTOR | 移除队首并公开类型，不造成伤害，不切换行动方，不消耗增伤 |
| BOOSTER | 下一次射击的实弹伤害为 2；不可叠加，下一次即使空弹也消耗；重装保留、小局结束清除 |

## 2 包结构与负责人

根包 com.team.buckshot；JDK 17；Maven 标准 src/main/java、src/main/resources、src/test/java；UTF-8。

| 包 | 内容 | 负责人 |
|---|---|---|
| api | GameApi、AiStrategy、RecordRepository；GameAction、ActionResult、GameView、ItemContext、MatchRecord；枚举 | 周羿建立，全组引用 |
| core | GameController、GameState、Player、GameConfig | 周羿 |
| mechanics | AmmoMagazine、ItemService | 陈楚瑜 |
| ui | GameFrame、MenuPanel、BattlePanel、ResultPanel；规则与战绩可用对话框 | 朱俊豪 |
| ai | ProbabilityAi | 李锐 |
| persistence | FileRecordRepository | 李锐 |
| 根包 | GameApplication，启动和组装 | 周羿 |

GameController 统一执行规则；GameState、Player 不交给界面或电脑。AmmoMagazine 保存真实队列，核心持有并调用；界面仅依赖 GameApi 和公共数据。电脑不持有真实队列或可变状态。

## 3 固定枚举

| 类型 | 值 |
|---|---|
| PlayerId | HUMAN, COMPUTER |
| BulletType | LIVE, BLANK |
| Target | SELF, OPPONENT |
| GamePhase | READY, PLAYING, ROUND_OVER, MATCH_OVER |
| ItemType | MAGNIFIER, MEDICINE, EJECTOR, BOOSTER |
| GameAction.Kind（嵌套） | SHOOT, USE_ITEM |

SELF/OPPONENT 相对执行动作的人。电脑的 OPPONENT 就是真人。

## 4 核心接口

每个 public 接口独立同名文件，位于 api 包，使用 java.util.List 与 java.io.IOException。

```java
public interface GameApi {
    ActionResult startMatch();
    GameView getView();
    ActionResult submit(GameAction action);
    ActionResult stepComputer();
    ActionResult nextRound();
    List<MatchRecord> loadHistory() throws IOException;
    default boolean hasPendingSave() { return false; }
    default ActionResult retrySave() { return new ActionResult(true, "没有待保存的战绩。"); }
}
```

- startMatch：仅 READY/MATCH_OVER 允许，创建新比赛并进入第一小局。
- getView：仅返回真人视角，不修改状态，不自行触发电脑。
- submit：只提交真人动作；非真人回合/阶段不允许时失败。
- stepComputer：电脑回合执行一次动作，不循环执行整回合。
- nextRound：仅 ROUND_OVER 允许；MATCH_OVER 不允许。
- loadHistory：读取失败抛 IOException，由界面提示。
- M3 新增 hasPendingSave 和 retrySave 供 Swing 显示状态和重试。原有 GameApi 实现可沿用默认方法，既有方法签名和含义沿用 V1.1。

核心内部统一通过 `private ActionResult execute(PlayerId actor, GameAction action)` 处理双方动作。

```java
public interface AiStrategy {
    GameAction decide(GameView view);
}
public interface RecordRepository {
    List<MatchRecord> load() throws IOException;
    void saveIfAbsent(MatchRecord record) throws IOException;
}
```

上述两个接口也分别位于独立文件。电脑接收核心生成的电脑视角，只返回合法行动，不修改状态、不返回 null；非法输出由核心后备为向对手射击。已知实弹优先射对手，已知空弹可射自己，未知时按剩余实弹比例决策，再逐步加入道具。

## 5 弹药与道具类

下列类、构造方法及跨包实例方法为 public；此处列签名，不代表已经实现的方法体。

```java
AmmoMagazine(Random random)
void loadRandom()
BulletType peekNext()
BulletType removeNext()
int getLiveCount()
int getBlankCount()
boolean isEmpty()
```

Random 非空；peekNext 不消耗，removeNext 消耗且更新数量；空弹仓查看/取出抛 IllegalStateException，核心应预先检查。不返回整个队列，不自行处理伤害或回合。

```java
public Map<ItemType, Integer> createInitialInventory();
public ActionResult validateUse(ItemType type, ItemContext context);
```

上述为 ItemService 的方法契约。初始 Map 每次独立新建，四种各 1。validateUse 检查数量、满血、增伤叠加和必要弹药条件；不修改状态。核心统一扣道具和执行效果。

## 6 公共数据类

private final 字段、构造方法与 getter，不提供 setter；集合防御性复制且返回不可修改内容。普通 getter 为 getXxx，boolean 为 isXxx；Optional 自身不得为 null。

GameAction 私有构造方法；public static 工厂 `shoot(Target)`、`useItem(ItemType)`；kind 为 Kind，target 为 Optional<Target>，item 为 Optional<ItemType>。射击的 item 为空，道具的 target 为空；实现 getKind/getTarget/getItem 和按三字段的 equals/hashCode。

```java
GameAction.shoot(Target.SELF);
GameAction.shoot(Target.OPPONENT);
GameAction.useItem(ItemType.MAGNIFIER);
```

ActionResult 构造方法 `(boolean success, String message)`；isSuccess/getMessage；message 不为 null。预期业务失败用 false 返回，null 等编程错误可抛 IllegalArgumentException。结果提示与日志不得泄露电脑放大镜结果。

| GameView 字段 | 类型/含义 |
|---|---|
| observer | PlayerId，当前观察者 |
| phase / currentPlayer | GamePhase / PlayerId；非 PLAYING 忽略行动方 |
| roundNumber / maxHp | int；READY 编号 0，开局后 1～3，上限 3 |
| humanHp / computerHp | int |
| humanWins / computerWins | int |
| humanItems / computerItems | Map<ItemType,Integer>，包含每种道具数量 |
| humanBoosted / computerBoosted | boolean |
| liveRemaining / blankRemaining | int |
| knownNextBullet | Optional<BulletType>，仅观察者合法获知的信息 |
| legalActions | List<GameAction>；非本人回合或非 PLAYING 为空 |
| roundWinner / matchWinner | Optional<PlayerId>，未产生为空 |
| publicLog | List<String>，仅公开事件 |

ItemContext：int hp/maxHp/itemCount/ammoRemaining，boolean damageBoostActive。
MatchRecord：String matchId，Instant finishedAt，PlayerId winner，int humanWins/computerWins。
界面只能得到真人快照；核心内部给电脑生成电脑快照。GameView 不含 GameState、Player 或 AmmoMagazine 引用。

## 7 结算顺序

射击：校验阶段/行动方/请求 → 移除一发 → 清双方对应已知信息 → 计算伤害并消耗操作方增伤 → 更新生命 → 判断小局/整场。小局结束则更新比分和阶段并停止；未结束才决定行动方，再在空弹仓时重装。

道具：校验阶段/行动方 → validateUse → 扣一个道具并执行效果 → 查看结果仅写使用者；退弹公开类型并清旧信息 → 空弹仓重装，保留行动方和待用增伤。

状态：READY 经 startMatch 进入 PLAYING；非整场结束的击败进入 ROUND_OVER；nextRound 进入 PLAYING；达到两胜进入 MATCH_OVER；重开创建新比赛。

## 8 工程约定

生命、伤害、装填范围、道具数量和获胜要求统一放入 GameConfig。一个 public 顶层类型对应同名文件；成员默认 private；类名 UpperCamelCase，方法/变量 lowerCamelCase，常量 UPPER_SNAKE_CASE。

Swing 事件线程串行处理 UI 和对局动作。操作后重新 getView 刷新；仅 PLAYING 且电脑回合启动一次 stepComputer，后续动作由后续定时器触发。按钮按 legalActions 禁用，核心仍再次校验。
资源 classpath 读取；战绩用运行目录 data/matches.tsv。列顺序为 matchId、finishedAt、winner、humanWins、computerWins，用制表符分隔，首行为列名；时间 Instant ISO 8601 UTC，赢家为枚举名。
无文件 load 返回空列表；格式/读写错误抛 IOException；先写临时文件再替换正式文件，按 matchId 去重。保存失败不回滚胜负，重试沿用同一编号。

Git、任务和验收分别见 GIT_WORKFLOW.md、../TASKS.md、ACCEPTANCE.md。公共接口需要修改时同步说明受影响模块，禁止各人自行改名或改变参数含义。
