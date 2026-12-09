package com.team.buckshot.ai;

import com.team.buckshot.api.AiStrategy;
import com.team.buckshot.api.BulletType;
import com.team.buckshot.api.GameAction;
import com.team.buckshot.api.GameView;
import com.team.buckshot.api.Target;

/** Basic shooting strategy for the item-free integration milestone. */
public final class ProbabilityAi implements AiStrategy {
    @Override
    public GameAction decide(GameView view) {
        boolean likelyBlank = view.getKnownNextBullet()
                .map(bullet -> bullet == BulletType.BLANK)
                .orElseGet(() -> view.getBlankRemaining() > view.getLiveRemaining());
        GameAction preferred = GameAction.shoot(likelyBlank ? Target.SELF : Target.OPPONENT);

        var legalActions = view.getLegalActions();
        if (legalActions.contains(preferred)) {
            return preferred;
        }
        return legalActions.stream().findFirst()
                .orElseThrow(() -> new IllegalArgumentException("电脑当前没有合法动作。"));
    }
}
