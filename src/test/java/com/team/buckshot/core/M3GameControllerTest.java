package com.team.buckshot.core;

import com.team.buckshot.api.ActionResult;
import com.team.buckshot.api.AiStrategy;
import com.team.buckshot.api.BulletType;
import com.team.buckshot.api.GameAction;
import com.team.buckshot.api.GameApi;
import com.team.buckshot.api.GamePhase;
import com.team.buckshot.api.GameView;
import com.team.buckshot.api.ItemType;
import com.team.buckshot.api.MatchRecord;
import com.team.buckshot.api.RecordRepository;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import static com.team.buckshot.api.BulletType.BLANK;
import static com.team.buckshot.api.BulletType.LIVE;
import static com.team.buckshot.api.ItemType.BOOSTER;
import static com.team.buckshot.api.ItemType.EJECTOR;
import static com.team.buckshot.api.ItemType.MAGNIFIER;
import static com.team.buckshot.api.ItemType.MEDICINE;
import static com.team.buckshot.api.PlayerId.COMPUTER;
import static com.team.buckshot.api.PlayerId.HUMAN;
import static com.team.buckshot.api.Target.OPPONENT;
import static com.team.buckshot.api.Target.SELF;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/** M3 规则回归测试，覆盖道具、私人视图和战绩重试。 */
public class M3GameControllerTest {
    private static final GameAction SHOOT_OTHER = GameAction.shoot(OPPONENT);
    private static final GameAction SHOOT_SELF = GameAction.shoot(SELF);
    private static final List<BulletType> STARTER_WINS = List.of(LIVE, BLANK, LIVE, BLANK, LIVE);

    @Test
    public void medicineOnlyWorksWhenWoundedAndKeepsTheTurn() {
        GameApi game = game(List.of(BLANK, LIVE, BLANK));
        assertTrue(game.startMatch().isSuccess());
        var initial = game.getView();
        assertFalse(initial.getLegalActions().contains(GameAction.useItem(MEDICINE)));
        assertFalse(use(game, MEDICINE).isSuccess());
        assertEquals(1, game.getView().getHumanItems().get(MEDICINE).intValue());

        assertTrue(game.submit(SHOOT_OTHER).isSuccess());
        assertFalse(use(game, MAGNIFIER).isSuccess());
        assertTrue(game.stepComputer().isSuccess());
        assertEquals(2, game.getView().getHumanHp());

        assertTrue(use(game, MEDICINE).isSuccess());
        assertEquals(3, game.getView().getHumanHp());
        assertEquals(HUMAN, game.getView().getCurrentPlayer());
        assertEquals(1, game.getView().getBlankRemaining());
        assertEquals(1, game.getView().getComputerItems().get(MEDICINE).intValue());
        assertEquals(1, initial.getHumanItems().get(MEDICINE).intValue());
        assertFalse(use(game, MEDICINE).isSuccess());
    }

    @Test
    public void magnifierKnowledgeIsPrivateAndExpiresAfterRemoval() {
        var computerViews = new ArrayList<GameView>();
        // 记录每次传给电脑的快照，分别检查使用放大镜前、使用后和弹药移除后的视图。
        AiStrategy spy = view -> {
            computerViews.add(view);
            return computerViews.size() == 1 ? GameAction.useItem(MAGNIFIER) : SHOOT_SELF;
        };
        GameApi game = new GameController(new FixedMagazine(List.of(LIVE, BLANK, LIVE)), spy, new TestRecords());
        assertTrue(game.startMatch().isSuccess());
        assertEquals("真人使用了放大镜。", use(game, MAGNIFIER).getMessage());
        assertEquals(LIVE, game.getView().getKnownNextBullet().orElseThrow());
        assertTrue(game.submit(SHOOT_OTHER).isSuccess());
        assertTrue(game.getView().getKnownNextBullet().isEmpty());

        assertEquals("电脑使用了放大镜。", game.stepComputer().getMessage());
        assertEquals(COMPUTER, game.getView().getCurrentPlayer());
        assertEquals("电脑使用了放大镜。", game.getView().getPublicLog().get(4));
        assertTrue(computerViews.get(0).getKnownNextBullet().isEmpty());
        assertTrue(game.getView().getKnownNextBullet().isEmpty());

        assertTrue(game.stepComputer().isSuccess());
        assertEquals(BLANK, computerViews.get(1).getKnownNextBullet().orElseThrow());
        assertEquals(COMPUTER, game.getView().getCurrentPlayer());
        assertTrue(game.stepComputer().isSuccess());
        assertTrue(computerViews.get(2).getKnownNextBullet().isEmpty());
    }

    @Test
    public void ejectingLastBulletReloadsWithoutDamageTurnChangeOrConsumingBoost() {
        GameApi game = game(List.of(BLANK, LIVE), List.of(LIVE, BLANK));
        assertTrue(game.startMatch().isSuccess());
        assertTrue(game.submit(SHOOT_SELF).isSuccess());
        assertTrue(use(game, BOOSTER).isSuccess());
        assertFalse(use(game, BOOSTER).isSuccess());
        assertTrue(use(game, MAGNIFIER).isSuccess());
        assertEquals(LIVE, game.getView().getKnownNextBullet().orElseThrow());

        assertEquals("真人使用退弹器移除了 1 发实弹。", use(game, EJECTOR).getMessage());
        var reloaded = game.getView();
        assertEquals(1, reloaded.getLiveRemaining());
        assertEquals(1, reloaded.getBlankRemaining());
        assertEquals(3, reloaded.getHumanHp());
        assertEquals(3, reloaded.getComputerHp());
        assertEquals(HUMAN, reloaded.getCurrentPlayer());
        assertTrue(reloaded.isHumanBoosted());
        assertTrue(reloaded.getKnownNextBullet().isEmpty());
        assertEquals(0, reloaded.getHumanItems().get(EJECTOR).intValue());

        assertTrue(game.submit(SHOOT_OTHER).isSuccess());
        assertEquals(1, game.getView().getComputerHp());
        assertFalse(game.getView().isHumanBoosted());
    }

    @Test
    public void blankConsumesBoostAndNextRoundRestoresBothInventories() {
        GameApi game = game(List.of(BLANK, LIVE, BLANK, LIVE, BLANK, LIVE), STARTER_WINS);
        assertTrue(game.startMatch().isSuccess());
        assertTrue(use(game, BOOSTER).isSuccess());
        assertTrue(game.submit(SHOOT_SELF).isSuccess());
        assertFalse(game.getView().isHumanBoosted());
        assertEquals(3, game.getView().getHumanHp());

        assertTrue(game.submit(SHOOT_OTHER).isSuccess());
        assertEquals(2, game.getView().getComputerHp());
        assertEquals(GamePhase.ROUND_OVER, finishRound(game).getPhase());
        assertTrue(game.nextRound().isSuccess());
        var second = game.getView();
        assertEquals(COMPUTER, second.getCurrentPlayer());
        assertEquals(1, second.getHumanWins());
        assertEquals(3, second.getHumanHp());
        assertEquals(3, second.getComputerHp());
        for (ItemType type : ItemType.values()) {
            assertEquals(1, second.getHumanItems().get(type).intValue());
            assertEquals(1, second.getComputerItems().get(type).intValue());
        }
        assertTrue(second.getKnownNextBullet().isEmpty());
    }

    @Test
    public void failedSavePreservesResultAndRetriesWithTheSameRecord() throws IOException {
        var records = new TestRecords();
        // 模拟记录已写入但调用仍报错，重试必须使用同一个编号且不新增重复战绩。
        records.failAfterWrite = true;
        GameApi game = new GameController(new FixedMagazine(STARTER_WINS), view -> SHOOT_OTHER, records);
        assertTrue(game.startMatch().isSuccess());
        ActionResult finish = finishMatch(game);
        assertTrue(finish.isSuccess());
        assertTrue(finish.getMessage().contains("战绩保存失败"));
        assertEquals(HUMAN, game.getView().getMatchWinner().orElseThrow());
        assertTrue(game.hasPendingSave());
        MatchRecord firstAttempt = records.attempts.get(0);

        assertFalse(game.retrySave().isSuccess());
        records.failAfterWrite = false;
        assertTrue(game.retrySave().isSuccess());
        assertFalse(game.hasPendingSave());
        assertSame(firstAttempt, records.attempts.get(1));
        assertSame(firstAttempt, records.attempts.get(2));
        assertEquals(List.of(firstAttempt), game.loadHistory());
        assertEquals(2, firstAttempt.getHumanWins());
        assertEquals(1, firstAttempt.getComputerWins());

        assertTrue(game.startMatch().isSuccess());
        assertTrue(finishMatch(game).isSuccess());
        assertEquals(2, game.loadHistory().size());
        assertNotEquals(firstAttempt.getMatchId(), game.loadHistory().get(1).getMatchId());
    }

    @SafeVarargs
    private static GameApi game(List<BulletType>... batches) {
        return new GameController(new FixedMagazine(batches), view -> SHOOT_OTHER, new TestRecords());
    }

    private static ActionResult use(GameApi game, ItemType type) {
        return game.submit(GameAction.useItem(type));
    }

    private static GameView finishRound(GameApi game) {
        for (int step = 0; step < 20; step++) {
            var view = game.getView();
            if (view.getPhase() != GamePhase.PLAYING) {
                return view;
            }
            var result = view.getCurrentPlayer() == HUMAN ? game.submit(SHOOT_OTHER) : game.stepComputer();
            assertTrue(result.isSuccess());
        }
        throw new AssertionError("round did not settle");
    }

    private static ActionResult finishMatch(GameApi game) {
        for (int step = 0; step < 30; step++) {
            var view = game.getView();
            ActionResult result;
            if (view.getPhase() == GamePhase.ROUND_OVER) {
                result = game.nextRound();
            } else {
                result = view.getCurrentPlayer() == HUMAN ? game.submit(SHOOT_OTHER) : game.stepComputer();
            }
            assertTrue(result.isSuccess());
            if (game.getView().getPhase() == GamePhase.MATCH_OVER) {
                return result;
            }
        }
        throw new AssertionError("match did not settle");
    }

    private static final class FixedMagazine implements PeekableMagazine {
        private final List<List<BulletType>> batches;
        private final ArrayDeque<BulletType> bullets = new ArrayDeque<>();
        private int index;

        @SafeVarargs
        private FixedMagazine(List<BulletType>... batches) {
            this.batches = List.of(batches);
        }

        @Override
        public void loadRandom() {
            bullets.clear();
            bullets.addAll(batches.get(index++ % batches.size()));
        }

        @Override
        public BulletType peekNext() {
            return bullets.getFirst();
        }

        @Override
        public BulletType removeNext() {
            return bullets.removeFirst();
        }

        @Override
        public int getLiveCount() {
            return (int) bullets.stream().filter(LIVE::equals).count();
        }

        @Override
        public int getBlankCount() {
            return bullets.size() - getLiveCount();
        }

        @Override
        public boolean isEmpty() {
            return bullets.isEmpty();
        }
    }

    private static final class TestRecords implements RecordRepository {
        private final List<MatchRecord> entries = new ArrayList<>();
        private final List<MatchRecord> attempts = new ArrayList<>();
        private boolean failAfterWrite;

        @Override
        public List<MatchRecord> load() {
            return List.copyOf(entries);
        }

        @Override
        public void saveIfAbsent(MatchRecord record) throws IOException {
            attempts.add(record);
            if (entries.stream().noneMatch(saved -> saved.getMatchId().equals(record.getMatchId()))) {
                entries.add(record);
            }
            if (failAfterWrite) {
                throw new IOException("Simulated failure after the data file was replaced");
            }
        }
    }
}
