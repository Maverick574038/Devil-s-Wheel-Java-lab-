# 弹药与道具模块说明及验证记录

本次在 M4 `acadf59` 的基础上完善 `com.team.buckshot.mechanics`，分支为 `feature/items`。保留现有公共接口和四种道具的结算规则。

## 弹药如何生成和消耗

[AmmoMagazine](../src/main/java/com/team/buckshot/mechanics/AmmoMagazine.java) 实现 `PeekableMagazine`。每次 `loadRandom()` 从 2 到 8 等概率选出总数，再从 1 到总数减 1 等概率选出实弹数，其余为空弹。整批只洗牌一次。新批次替换旧批次，读取位置归零。

- `peekNext()` 只查看队首。`removeNext()` 返回同一发并向后移动一位，取出实弹时将实弹计数减一。空仓调用这两个方法均抛出 `IllegalStateException`。
- 剩余空弹数等于批次长度减去已消耗数，再减去剩余实弹数。查看、消耗和计数均无需遍历弹序。
- 例如起初三实两空，取出一发空弹后剩三实一空。只依据公开数量判断时，下一发为实弹的概率从 3/5 变为 3/4。
- 界面与电脑通过各自的 `GameView` 获取剩余数量及本人已知的信息，不能从弹仓取得完整序列。

## 库存与效果

[ItemService](../src/main/java/com/team/buckshot/mechanics/ItemService.java) 每次创建独立的库存表。每人每小局四种道具各一件。校验先检查库存，再判断下表中的条件。查询合法动作时可复用不可变的校验结果，不消耗库存。

| 道具 | 有库存时的使用条件 | 成功后的效果 |
|---|---|---|
| 放大镜 MAGNIFIER | 弹仓非空 | 仅使用者看到队首，数量不变。该发被消耗或移除后信息失效 |
| 回复药 MEDICINE | 当前生命低于上限 | 回复 1 点，最多恢复至生命上限 |
| 退弹器 EJECTOR | 弹仓非空 | 公开并移除队首，不造成伤害，保留增伤。移除最后一发时重装 |
| 伤害增强器 BOOSTER | 当前没有待用增伤 | 下一次射击若为实弹造成 2 点伤害，若为空弹则造成 0 点，两种情况都会清除增伤 |

[GameController](../src/main/java/com/team/buckshot/core/GameController.java) 校验阶段和行动方，调用 `validateUse`，成功后统一扣除道具并结算。使用道具保留行动权，重装不补道具，新小局重置库存。校验失败时不会扣库存、写入操作日志或改变回合。

## 验证记录

2026-12-12 在 Windows 11、BellSoft OpenJDK 17.0.19、Maven 3.9.11 下运行。项目根目录执行以下命令可复测。

```sh
mvn -Dtest=AmmoMagazineTest,ItemServiceTest,ItemFlowTest test
mvn test
```

| 测试类 | 通过数 | 检查内容 |
|---|---:|---|
| [AmmoMagazineTest](../src/test/java/com/team/buckshot/mechanics/AmmoMagazineTest.java) | 4 | 固定种子连续装填 1,024 批，覆盖全部 28 种数量组合。逐发核对计数、空仓异常、带余弹重装及读取期间不再取随机数 |
| [ItemServiceTest](../src/test/java/com/team/buckshot/mechanics/ItemServiceTest.java) | 4 | 独立库存、零及负库存、空仓限制、满血、增伤不可叠加 |
| [ItemFlowTest](../src/test/java/com/team/buckshot/mechanics/ItemFlowTest.java) | 3 | 使用真实弹仓和 M4 控制器验证四件道具联用、无效操作、末发退弹重装、空弹清除增伤 |
| 原有核心、存档与 Swing 流程测试 | 18 | 包含电脑视角隔离、跨小局重置、比赛结算和重新创建控制器后读回战绩 |

全套共 29 项通过，失败、错误、跳过均为 0。固定种子用于 JDK 17 测试复现，正式运行仍由应用传入随机数生成器。

### 课堂演示可复现的例子

运行 `ItemFlowTest.allFourItemsWorkTogetherAndRejectionChangesNothing`。种子 360 的首批依次为空、实、实、空、实。满血用药被拒绝后，使用放大镜、增伤和退弹器，剩三实一空。随后对手生命从 3 降到 1，电脑行动后真人生命从 3 降到 2，使用回复药恢复至 3。此时真人四件道具均已用完，电脑库存仍各有一件。
