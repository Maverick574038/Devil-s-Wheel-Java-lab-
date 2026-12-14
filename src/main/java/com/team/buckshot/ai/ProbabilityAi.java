package com.team.buckshot.ai;

import com.team.buckshot.api.AiStrategy;
import com.team.buckshot.api.BulletType;
import com.team.buckshot.api.GameAction;
import com.team.buckshot.api.GameView;
import com.team.buckshot.api.ItemType;
import com.team.buckshot.api.PlayerId;
import com.team.buckshot.api.Target;

/** 根据电脑玩家可见的信息选择一次合法动作。真实弹序由弹仓保管。 */
public final class ProbabilityAi implements AiStrategy {
    private static final GameAction SELF = GameAction.shoot(Target.SELF);
    private static final GameAction OPPONENT = GameAction.shoot(Target.OPPONENT);
    private static final GameAction MEDICINE = GameAction.useItem(ItemType.MEDICINE);
    private static final GameAction MAGNIFIER = GameAction.useItem(ItemType.MAGNIFIER);
    private static final GameAction EJECTOR = GameAction.useItem(ItemType.EJECTOR);
    private static final GameAction BOOSTER = GameAction.useItem(ItemType.BOOSTER);

    @Override
    public GameAction decide(GameView view) {
        if (view.getObserver() != PlayerId.COMPUTER) {
            throw new IllegalArgumentException("电脑策略只接受电脑视角的快照。");
        }
        var legalActions = view.getLegalActions();
        if (legalActions.isEmpty()) {
            throw new IllegalArgumentException("电脑当前没有合法动作。");
        }

        if (view.getComputerHp() < view.getMaxHp() && legalActions.contains(MEDICINE)) {
            return MEDICINE;
        }
        var known = view.getKnownNextBullet();
        boolean mixed = view.getLiveRemaining() > 0 && view.getBlankRemaining() > 0;
        if (known.isEmpty() && mixed && legalActions.contains(MAGNIFIER)) {
            return MAGNIFIER;
        }

        // 优先使用放大镜结果。未知时以剩余弹药的比例判断，数量相等时选择射击对手。
        boolean likelyBlank = known
                .map(bullet -> bullet == BulletType.BLANK)
                .orElseGet(() -> view.getBlankRemaining() > view.getLiveRemaining());
        // 无法再查看且两种类型都有时，用退弹器避免猜错。已知空弹时仅为保留增伤而退弹。
        boolean uncertain = known.isEmpty() && mixed;
        if (likelyBlank && (uncertain || view.isComputerBoosted()) && legalActions.contains(EJECTOR)) {
            return EJECTOR;
        }
        if (!likelyBlank && !view.isComputerBoosted() && view.getHumanHp() > 1
                && legalActions.contains(BOOSTER)) {
            return BOOSTER;
        }
        GameAction preferred = likelyBlank ? SELF : OPPONENT;
        return legalActions.contains(preferred) ? preferred : legalActions.get(0);
    }
}
