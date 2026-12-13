package com.team.buckshot.visual;

import com.team.buckshot.visual.UiModel.GameApi;
import com.team.buckshot.visual.UiModel.ItemType;
import com.team.buckshot.api.Target;

/** 仅测试时使用面板自带的单步接口，避免等待每次动画。 */
public final class BattleSteps {
    public static void complete(BattlePanel panel, GameApi game) {
        panel.setAutoPilot(false);
        for (int n = 0; n < 600; n++) {
            var state = game.view();
            if (state.matchOver()) return;
            if (state.roundOver()) panel.continueRound();
            else if (!state.humanTurn() || panel.isBusy()) panel.stepAiOnce();
            else if (game.isItemUsable(ItemType.MAGNIFIER)) panel.playerUseItem(ItemType.MAGNIFIER);
            else panel.playerFire(Target.OPPONENT);
        }
        throw new AssertionError("比赛未能结束");
    }
}
