package com.team.buckshot.core;

import com.team.buckshot.api.ActionResult;
import com.team.buckshot.api.AiStrategy;
import com.team.buckshot.api.BulletType;
import com.team.buckshot.api.GameAction;
import com.team.buckshot.api.GameApi;
import com.team.buckshot.api.GamePhase;
import com.team.buckshot.api.GameView;
import com.team.buckshot.api.MatchRecord;
import com.team.buckshot.api.PlayerId;
import com.team.buckshot.api.Target;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Owns match state and processes one action at a time. */
public final class GameController implements GameApi {
    private static final GameAction SHOOT_OPPONENT = GameAction.shoot(Target.OPPONENT);
    private static final List<GameAction> SHOOTING_ACTIONS = List.of(
            GameAction.shoot(Target.SELF), SHOOT_OPPONENT);

    private final GameState state = new GameState();
    private final Magazine magazine;
    private final AiStrategy aiStrategy;

    public GameController(Magazine magazine, AiStrategy aiStrategy) {
        this.magazine = Objects.requireNonNull(magazine, "magazine");
        this.aiStrategy = Objects.requireNonNull(aiStrategy, "aiStrategy");
    }

    @Override
    public ActionResult startMatch() {
        GamePhase phase = state.getPhase();
        if (phase != GamePhase.READY && phase != GamePhase.MATCH_OVER) {
            return new ActionResult(false, "当前比赛尚未结束。");
        }

        magazine.loadRandom();
        state.startMatch();
        return announceRound();
    }

    @Override
    public GameView getView() {
        return snapshot(PlayerId.HUMAN);
    }

    @Override
    public ActionResult submit(GameAction action) {
        return execute(PlayerId.HUMAN, action);
    }

    @Override
    public ActionResult stepComputer() {
        if (!canAct(PlayerId.COMPUTER)) {
            return new ActionResult(false, "当前不能执行电脑动作。");
        }

        GameView view = snapshot(PlayerId.COMPUTER);
        GameAction action = aiStrategy.decide(view);
        if (action == null || !view.getLegalActions().contains(action)) {
            action = SHOOT_OPPONENT;
        }
        return execute(PlayerId.COMPUTER, action);
    }

    @Override
    public ActionResult nextRound() {
        if (state.getPhase() != GamePhase.ROUND_OVER) {
            return new ActionResult(false, "当前不能开始下一小局。");
        }

        magazine.loadRandom();
        state.startNextRound();
        return announceRound();
    }

    @Override
    public List<MatchRecord> loadHistory() throws IOException {
        // History will be supplied by the record repository when persistence is integrated.
        return List.of();
    }

    private ActionResult execute(PlayerId actor, GameAction action) {
        if (!canAct(actor)) {
            return new ActionResult(false, "当前不能执行该动作。");
        }
        if (action == null || !SHOOTING_ACTIONS.contains(action)) {
            return new ActionResult(false, "当前仅可选择射击目标。");
        }

        Target target = action.getTarget().orElseThrow();
        PlayerId opponent = otherPlayer(actor);
        PlayerId victimId = target == Target.SELF ? actor : opponent;
        Player victim = state.player(victimId);
        BulletType bullet = magazine.removeNext();
        int damage = bullet == BulletType.LIVE ? GameConfig.LIVE_DAMAGE : GameConfig.BLANK_DAMAGE;
        victim.takeDamage(damage);

        String targetLabel = target == Target.SELF ? "自己" : label(victimId);
        String shot = label(actor) + "向" + targetLabel + "射击，"
                + (bullet == BulletType.LIVE ? "打出实弹。" : "打出空弹。");
        state.addLog(shot);

        if (victim.getHp() == 0) {
            return finishRound(otherPlayer(victimId), shot);
        }

        if (target != Target.SELF || bullet != BulletType.BLANK) {
            state.passTurnTo(opponent);
        }
        if (magazine.isEmpty()) {
            magazine.loadRandom();
            logLoadedMagazine();
        }
        return new ActionResult(true, shot);
    }

    private ActionResult finishRound(PlayerId winner, String shot) {
        state.finishRound(winner);
        String message = label(winner) + "赢得第 " + state.getRoundNumber() + " 小局。";
        state.addLog(message);
        if (state.getPhase() == GamePhase.MATCH_OVER) {
            String matchResult = label(winner) + "赢得整场比赛。";
            state.addLog(matchResult);
            message += matchResult;
        }
        return new ActionResult(true, shot + message);
    }

    private ActionResult announceRound() {
        String message = "第 " + state.getRoundNumber() + " 小局开始，"
                + label(state.getCurrentPlayer()) + "先手。";
        state.addLog(message);
        logLoadedMagazine();
        return new ActionResult(true, message);
    }

    private void logLoadedMagazine() {
        state.addLog("弹仓已装填，实弹 " + magazine.getLiveCount() + " 发，空弹 "
                + magazine.getBlankCount() + " 发。");
    }

    private GameView snapshot(PlayerId observer) {
        Player human = state.player(PlayerId.HUMAN);
        Player computer = state.player(PlayerId.COMPUTER);
        return new GameView(observer, state.getPhase(), state.getCurrentPlayer(),
                state.getRoundNumber(), GameConfig.MAX_HP, human.getHp(), computer.getHp(),
                human.getWins(), computer.getWins(), Map.of(), Map.of(), false, false,
                magazine.getLiveCount(), magazine.getBlankCount(), Optional.empty(), SHOOTING_ACTIONS,
                state.getRoundWinner(), state.getMatchWinner(), state.getPublicLog());
    }

    private boolean canAct(PlayerId player) {
        return state.getPhase() == GamePhase.PLAYING && state.getCurrentPlayer() == player;
    }

    private static PlayerId otherPlayer(PlayerId player) {
        return player == PlayerId.HUMAN ? PlayerId.COMPUTER : PlayerId.HUMAN;
    }

    private static String label(PlayerId player) {
        return player == PlayerId.HUMAN ? "真人" : "电脑";
    }
}
