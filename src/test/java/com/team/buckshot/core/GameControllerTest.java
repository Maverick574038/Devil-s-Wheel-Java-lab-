package com.team.buckshot.core;

import com.team.buckshot.api.BulletType;
import com.team.buckshot.api.GameAction;
import com.team.buckshot.api.GameApi;
import com.team.buckshot.api.GamePhase;
import com.team.buckshot.api.GameView;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static com.team.buckshot.api.BulletType.BLANK;
import static com.team.buckshot.api.BulletType.LIVE;
import static com.team.buckshot.api.ItemType.MAGNIFIER;
import static com.team.buckshot.api.PlayerId.COMPUTER;
import static com.team.buckshot.api.PlayerId.HUMAN;
import static com.team.buckshot.api.Target.OPPONENT;
import static com.team.buckshot.api.Target.SELF;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/** M1 规则回归测试，使用固定弹序验证行动权、伤害、重装和比分。 */
public class GameControllerTest {
    private static final GameAction SHOOT_OTHER = GameAction.shoot(OPPONENT);
    private static final GameAction SHOOT_SELF = GameAction.shoot(SELF);
    private static final List<BulletType> STARTER_WINS = List.of(LIVE, BLANK, LIVE, BLANK, LIVE);

    @Test
    public void rejectsIllegalActionsWithoutConsumingAmmoOrProgressing() {
        var magazine = new FixedMagazine(List.of(List.of(BLANK, LIVE)));
        GameApi game = againstOpponentShooter(magazine);

        assertEquals(GamePhase.READY, game.getView().getPhase());
        assertEquals(0, game.getView().getRoundNumber());
        assertTrue(game.getView().getLegalActions().isEmpty());
        assertFalse(game.submit(SHOOT_OTHER).isSuccess());
        assertFalse(game.stepComputer().isSuccess());
        assertFalse(game.nextRound().isSuccess());
        assertEquals(0, magazine.loads);

        assertTrue(game.startMatch().isSuccess());
        GameView before = game.getView();
        assertFalse(game.startMatch().isSuccess());
        assertFalse(game.stepComputer().isSuccess());
        assertFalse(game.nextRound().isSuccess());
        assertFalse(game.submit(null).isSuccess());
        assertFalse(game.submit(GameAction.useItem(MAGNIFIER)).isSuccess());
        assertUnchanged(before, game.getView());
        assertEquals(1, magazine.loads);

        assertTrue(game.submit(SHOOT_OTHER).isSuccess());
        GameView computerTurn = game.getView();
        assertEquals(COMPUTER, computerTurn.getCurrentPlayer());
        assertTrue(computerTurn.getLegalActions().isEmpty());
        assertFalse(game.submit(SHOOT_OTHER).isSuccess());
        assertUnchanged(computerTurn, game.getView());
    }

    @Test
    public void selfBlankKeepsTurnWhileOpponentBlankPassesIt() {
        var magazine = new FixedMagazine(List.of(List.of(BLANK, BLANK, LIVE), List.of(BLANK, LIVE, LIVE)));
        GameApi game = againstOpponentShooter(magazine);
        assertTrue(game.startMatch().isSuccess());

        assertTrue(game.submit(SHOOT_SELF).isSuccess());
        GameView afterSelf = game.getView();
        assertEquals(HUMAN, afterSelf.getCurrentPlayer());
        assertEquals(3, afterSelf.getHumanHp());
        assertEquals(1, afterSelf.getBlankRemaining());

        assertTrue(game.submit(SHOOT_OTHER).isSuccess());
        GameView afterOpponent = game.getView();
        assertEquals(COMPUTER, afterOpponent.getCurrentPlayer());
        assertEquals(3, afterOpponent.getComputerHp());
        assertEquals(0, afterOpponent.getBlankRemaining());

        assertTrue(game.stepComputer().isSuccess());
        GameView afterReload = game.getView();
        assertEquals(HUMAN, afterReload.getCurrentPlayer());
        assertEquals(2, afterReload.getHumanHp());
        assertEquals(2, afterReload.getLiveRemaining());
        assertEquals(1, afterReload.getBlankRemaining());
        assertEquals(2, magazine.loads);
    }

    @Test
    public void liveSelfShotDamagesOnlyShooterAndPassesTurn() {
        GameApi game = againstOpponentShooter(new FixedMagazine(List.of(List.of(LIVE, BLANK))));
        assertTrue(game.startMatch().isSuccess());
        assertTrue(game.submit(SHOOT_SELF).isSuccess());

        GameView view = game.getView();
        assertEquals(2, view.getHumanHp());
        assertEquals(3, view.getComputerHp());
        assertEquals(COMPUTER, view.getCurrentPlayer());
    }

    @Test
    public void oneComputerStepKeepsItsTurnAfterLastSelfBlankAndReload() {
        var magazine = new FixedMagazine(List.of(List.of(LIVE, BLANK), List.of(LIVE, BLANK)));
        var calls = new AtomicInteger();
        var seen = new AtomicReference<GameView>();
        GameApi game = new GameController(magazine, view -> {
            calls.incrementAndGet();
            seen.set(view);
            return SHOOT_SELF;
        });

        assertTrue(game.startMatch().isSuccess());
        assertTrue(game.submit(SHOOT_OTHER).isSuccess());
        assertEquals(COMPUTER, game.getView().getCurrentPlayer());
        assertEquals(0, calls.get());
        assertTrue(game.stepComputer().isSuccess());

        assertEquals(1, calls.get());
        GameView aiView = seen.get();
        assertEquals(COMPUTER, aiView.getObserver());
        assertEquals(COMPUTER, aiView.getCurrentPlayer());
        assertTrue(aiView.getKnownNextBullet().isEmpty());
        assertEquals(List.of(SHOOT_SELF, SHOOT_OTHER), aiView.getLegalActions());
        assertEquals(1, aiView.getBlankRemaining());

        GameView after = game.getView();
        assertEquals(HUMAN, after.getObserver());
        assertEquals(COMPUTER, after.getCurrentPlayer());
        assertEquals(2, after.getComputerHp());
        assertEquals(1, after.getLiveRemaining());
        assertEquals(1, after.getBlankRemaining());
        assertEquals(2, magazine.loads);
        assertEquals(1, calls.get());
    }

    @Test
    public void lastLethalShotSettlesBeforeReloadAndTwoWinsEndMatch() throws Exception {
        var magazine = new FixedMagazine(List.of(
                STARTER_WINS,
                List.of(BLANK, LIVE, BLANK, LIVE, BLANK, LIVE),
                List.of(BLANK, LIVE)));
        GameApi game = againstOpponentShooter(magazine);
        assertTrue(game.startMatch().isSuccess());

        GameView first = playRoundAtOpponent(game);
        assertEquals(GamePhase.ROUND_OVER, first.getPhase());
        assertEquals(HUMAN, first.getRoundWinner().orElseThrow());
        assertTrue(first.getMatchWinner().isEmpty());
        assertEquals(1, first.getHumanWins());
        assertEquals(0, first.getComputerHp());
        assertEquals(0, first.getLiveRemaining() + first.getBlankRemaining());
        assertEquals(1, magazine.loads);
        assertFalse(game.submit(SHOOT_OTHER).isSuccess());
        assertFalse(game.startMatch().isSuccess());
        assertUnchanged(first, game.getView());

        assertTrue(game.nextRound().isSuccess());
        GameView second = game.getView();
        assertEquals(2, second.getRoundNumber());
        assertEquals(COMPUTER, second.getCurrentPlayer());
        assertEquals(3, second.getHumanHp());
        assertEquals(3, second.getComputerHp());
        assertEquals(1, second.getHumanWins());
        assertTrue(second.getRoundWinner().isEmpty());
        assertEquals(2, magazine.loads);

        GameView finished = playRoundAtOpponent(game);
        assertEquals(GamePhase.MATCH_OVER, finished.getPhase());
        assertEquals(HUMAN, finished.getRoundWinner().orElseThrow());
        assertEquals(HUMAN, finished.getMatchWinner().orElseThrow());
        assertEquals(2, finished.getHumanWins());
        assertEquals(0, finished.getComputerWins());
        assertEquals(2, magazine.loads);
        assertFalse(game.nextRound().isSuccess());
        assertFalse(game.stepComputer().isSuccess());
        assertUnchanged(finished, game.getView());

        assertTrue(game.startMatch().isSuccess());
        GameView restarted = game.getView();
        assertEquals(GamePhase.PLAYING, restarted.getPhase());
        assertEquals(1, restarted.getRoundNumber());
        assertEquals(HUMAN, restarted.getCurrentPlayer());
        assertEquals(0, restarted.getHumanWins());
        assertEquals(0, restarted.getComputerWins());
        assertEquals(3, restarted.getHumanHp());
        assertEquals(3, restarted.getComputerHp());
        assertTrue(restarted.getRoundWinner().isEmpty());
        assertTrue(restarted.getMatchWinner().isEmpty());
        assertEquals(2, restarted.getPublicLog().size());
        assertEquals(3, magazine.loads);
        assertTrue(game.loadHistory().isEmpty());
    }

    @Test
    public void tiedMatchStartsThirdRoundWithHumanAndEndsTwoToOne() {
        var magazine = new FixedMagazine(List.of(STARTER_WINS, STARTER_WINS, STARTER_WINS));
        GameApi game = againstOpponentShooter(magazine);

        assertTrue(game.startMatch().isSuccess());
        assertEquals(HUMAN, playRoundAtOpponent(game).getRoundWinner().orElseThrow());
        assertTrue(game.nextRound().isSuccess());
        assertEquals(COMPUTER, playRoundAtOpponent(game).getRoundWinner().orElseThrow());

        assertTrue(game.nextRound().isSuccess());
        GameView third = game.getView();
        assertEquals(HUMAN, third.getCurrentPlayer());
        assertEquals(3, third.getRoundNumber());
        assertEquals(1, third.getHumanWins());
        assertEquals(1, third.getComputerWins());

        GameView finished = playRoundAtOpponent(game);
        assertEquals(GamePhase.MATCH_OVER, finished.getPhase());
        assertEquals(HUMAN, finished.getMatchWinner().orElseThrow());
        assertEquals(2, finished.getHumanWins());
        assertEquals(1, finished.getComputerWins());
        assertEquals(3, magazine.loads);
    }

    @Test
    public void lethalSelfShotAwardsRoundToOpponent() {
        var magazine = new FixedMagazine(List.of(List.of(BLANK, LIVE, BLANK, LIVE, LIVE)));
        GameApi game = againstOpponentShooter(magazine);
        assertTrue(game.startMatch().isSuccess());
        for (int turn = 0; turn < 2; turn++) {
            assertTrue(game.submit(SHOOT_OTHER).isSuccess());
            assertTrue(game.stepComputer().isSuccess());
        }

        assertEquals(1, game.getView().getHumanHp());
        assertTrue(game.submit(SHOOT_SELF).isSuccess());
        GameView finished = game.getView();
        assertEquals(GamePhase.ROUND_OVER, finished.getPhase());
        assertEquals(0, finished.getHumanHp());
        assertEquals(3, finished.getComputerHp());
        assertEquals(COMPUTER, finished.getRoundWinner().orElseThrow());
        assertEquals(1, finished.getComputerWins());
        assertEquals(1, magazine.loads);
    }

    @Test
    public void invalidComputerChoicesUseOpponentShotFallback() {
        for (GameAction illegal : Arrays.asList(null, GameAction.useItem(MAGNIFIER))) {
            var magazine = new FixedMagazine(List.of(List.of(BLANK, LIVE, BLANK)));
            GameApi game = new GameController(magazine, view -> illegal);
            assertTrue(game.startMatch().isSuccess());
            assertTrue(game.submit(SHOOT_OTHER).isSuccess());
            assertTrue(game.stepComputer().isSuccess());

            GameView view = game.getView();
            assertEquals(2, view.getHumanHp());
            assertEquals(3, view.getComputerHp());
            assertEquals(HUMAN, view.getCurrentPlayer());
            assertEquals(1, view.getBlankRemaining());
        }
    }

    @Test
    public void previousSnapshotRemainsReadOnlyAfterActions() {
        GameApi game = againstOpponentShooter(new FixedMagazine(List.of(List.of(BLANK, LIVE))));
        assertTrue(game.startMatch().isSuccess());
        GameView initial = game.getView();
        assertThrows(UnsupportedOperationException.class, () -> initial.getLegalActions().clear());
        assertThrows(UnsupportedOperationException.class, () -> initial.getPublicLog().clear());

        assertTrue(game.submit(SHOOT_OTHER).isSuccess());
        assertEquals(1, initial.getBlankRemaining());
        assertEquals(2, initial.getPublicLog().size());
        assertEquals(HUMAN, initial.getCurrentPlayer());
        assertEquals(3, game.getView().getPublicLog().size());
        assertTrue(game.getView().getLegalActions().isEmpty());
    }

    private static GameApi againstOpponentShooter(FixedMagazine magazine) {
        return new GameController(magazine, view -> SHOOT_OTHER);
    }

    private static GameView playRoundAtOpponent(GameApi game) {
        GameView view = game.getView();
        for (int turn = 0; turn < GameConfig.MAX_AMMO && view.getPhase() == GamePhase.PLAYING; turn++) {
            if (view.getCurrentPlayer() == HUMAN) {
                assertTrue(game.submit(SHOOT_OTHER).isSuccess());
            } else {
                assertTrue(game.stepComputer().isSuccess());
            }
            view = game.getView();
        }
        assertFalse("The scripted round should reach a winner", view.getPhase() == GamePhase.PLAYING);
        return view;
    }

    private static void assertUnchanged(GameView before, GameView after) {
        assertEquals(before.getPhase(), after.getPhase());
        assertEquals(before.getCurrentPlayer(), after.getCurrentPlayer());
        assertEquals(before.getLiveRemaining(), after.getLiveRemaining());
        assertEquals(before.getBlankRemaining(), after.getBlankRemaining());
        assertEquals(before.getHumanHp(), after.getHumanHp());
        assertEquals(before.getComputerHp(), after.getComputerHp());
        assertEquals(before.getHumanWins(), after.getHumanWins());
        assertEquals(before.getComputerWins(), after.getComputerWins());
        assertEquals(before.getPublicLog(), after.getPublicLog());
    }

    // 每次装填取下一批预设弹药。若意外多装填一次，测试会因批次不足而失败。
    private static final class FixedMagazine implements Magazine {
        private final Deque<List<BulletType>> batches;
        private final Deque<BulletType> loaded = new ArrayDeque<>();
        private int loads;

        private FixedMagazine(List<List<BulletType>> batches) {
            this.batches = new ArrayDeque<>(batches);
        }

        @Override
        public void loadRandom() {
            List<BulletType> next = batches.removeFirst();
            loaded.clear();
            loaded.addAll(next);
            loads++;
        }

        @Override
        public BulletType removeNext() {
            return loaded.removeFirst();
        }

        @Override
        public int getLiveCount() {
            return (int) loaded.stream().filter(LIVE::equals).count();
        }

        @Override
        public int getBlankCount() {
            return loaded.size() - getLiveCount();
        }

        @Override
        public boolean isEmpty() {
            return loaded.isEmpty();
        }
    }
}
