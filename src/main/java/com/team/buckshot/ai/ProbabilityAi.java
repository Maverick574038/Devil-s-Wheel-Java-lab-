package com.team.buckshot.ai;

import com.team.buckshot.api.AiStrategy;
import com.team.buckshot.api.BulletType;
import com.team.buckshot.api.GameAction;
import com.team.buckshot.api.GameView;
import com.team.buckshot.api.ItemType;
import com.team.buckshot.api.Target;

/** 根据电脑玩家可见的信息选择一次合法动作。真实弹序由弹仓保管。 */
public final class ProbabilityAi implements AiStrategy {
    @Override
    public GameAction decide(GameView view) {
        // 先处理治疗和侦查。每次调用只返回一个动作，下一步由界面定时器触发。
        var legalActions = view.getLegalActions();
        if (legalActions.contains(GameAction.useItem(ItemType.MEDICINE))) {
            return GameAction.useItem(ItemType.MEDICINE);
        }
        if (view.getKnownNextBullet().isEmpty() && view.getLiveRemaining() > 0
                && view.getBlankRemaining() > 0 && legalActions.contains(GameAction.useItem(ItemType.MAGNIFIER))) {
            return GameAction.useItem(ItemType.MAGNIFIER);
        }

        // 优先使用放大镜结果。未知时以剩余弹药的比例判断，数量相等时选择射击对手。
        boolean likelyBlank = view.getKnownNextBullet()
                .map(bullet -> bullet == BulletType.BLANK)
                .orElseGet(() -> view.getBlankRemaining() > view.getLiveRemaining());
        // 已经有增伤且下一发可能为空弹时，可以退弹以保留待用的增伤。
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
