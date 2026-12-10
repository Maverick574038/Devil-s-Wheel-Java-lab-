package com.team.buckshot.ai;

import com.team.buckshot.api.AiStrategy;
import com.team.buckshot.api.BulletType;
import com.team.buckshot.api.GameAction;
import com.team.buckshot.api.GameView;
import com.team.buckshot.api.ItemType;
import com.team.buckshot.api.Target;

/** Chooses from legal actions using the computer player's visible information. */
public final class ProbabilityAi implements AiStrategy {
    @Override
    public GameAction decide(GameView view) {
        var legalActions = view.getLegalActions();
        if (legalActions.contains(GameAction.useItem(ItemType.MEDICINE))) {
            return GameAction.useItem(ItemType.MEDICINE);
        }
        if (view.getKnownNextBullet().isEmpty() && view.getLiveRemaining() > 0
                && view.getBlankRemaining() > 0 && legalActions.contains(GameAction.useItem(ItemType.MAGNIFIER))) {
            return GameAction.useItem(ItemType.MAGNIFIER);
        }

        boolean likelyBlank = view.getKnownNextBullet()
                .map(bullet -> bullet == BulletType.BLANK)
                .orElseGet(() -> view.getBlankRemaining() > view.getLiveRemaining());
        if (likelyBlank && view.isComputerBoosted() && legalActions.contains(GameAction.useItem(ItemType.EJECTOR))) {
            return GameAction.useItem(ItemType.EJECTOR);
        }
        if (!likelyBlank && view.getHumanHp() > 1 && legalActions.contains(GameAction.useItem(ItemType.BOOSTER))) {
            return GameAction.useItem(ItemType.BOOSTER);
        }
        GameAction preferred = GameAction.shoot(likelyBlank ? Target.SELF : Target.OPPONENT);
        if (legalActions.contains(preferred)) {
            return preferred;
        }
        return legalActions.stream().findFirst()
                .orElseThrow(() -> new IllegalArgumentException("电脑当前没有合法动作。"));
    }
}
