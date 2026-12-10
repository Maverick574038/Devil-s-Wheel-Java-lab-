package com.team.buckshot.api;

import java.io.IOException;
import java.util.List;

/** Swing 按钮、电脑定时器和战绩界面使用的对局接口。 */
public interface GameApi {
    /** 在主菜单首次开赛，或整场结算之后重开。 */
    ActionResult startMatch();

    /** 返回真人玩家的当前只读视图。 */
    GameView getView();

    /** 提交真人的一次动作，由核心校验行动方和道具限制。 */
    ActionResult submit(GameAction action);

    /** 电脑回合中执行一次电脑动作。 */
    ActionResult stepComputer();

    /** 小局结束且尚未决出整场赢家时，推进到下一小局。 */
    ActionResult nextRound();

    /** 读取已成功保存的战绩。文件读取失败时由界面处理异常。 */
    List<MatchRecord> loadHistory() throws IOException;

    /** 是否存在已结算、但仍需保存的比赛。 */
    default boolean hasPendingSave() {
        return false;
    }

    /** 使用结算时分配的原编号重试保存，便于去重。 */
    default ActionResult retrySave() {
        return new ActionResult(true, "没有待保存的战绩。");
    }
}
