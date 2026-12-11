package com.team.buckshot.api;

/** 界面和控制器共享的比赛阶段。 */
public enum GamePhase {
    /** 主菜单等待开赛。 */
    READY,
    /** 小局进行中，只有当前行动方可以操作。 */
    PLAYING,
    /** 当前小局已结算，等待进入下一小局。 */
    ROUND_OVER,
    /** 整场已结算，可以开始新的比赛。 */
    MATCH_OVER
}
