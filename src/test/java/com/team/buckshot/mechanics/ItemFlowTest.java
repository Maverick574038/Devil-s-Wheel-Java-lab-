package com.team.buckshot.mechanics;

import com.team.buckshot.api.GameAction;
import com.team.buckshot.api.GameApi;
import com.team.buckshot.api.ItemType;
import com.team.buckshot.core.GameController;
import com.team.buckshot.persistence.FileRecordRepository;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.util.Random;

import static com.team.buckshot.api.BulletType.*;
import static com.team.buckshot.api.ItemType.*;
import static com.team.buckshot.api.PlayerId.HUMAN;
import static com.team.buckshot.api.Target.*;
import static org.junit.Assert.*;

/** 通过 M4 的公开接口检查真实弹仓、库存、合法动作和结算是否一致。 */
public class ItemFlowTest {
    @Rule
    public final TemporaryFolder temporary = new TemporaryFolder();

    @Test
    public void allFourItemsWorkTogetherAndRejectionChangesNothing() {
        GameApi game = start(360); // 空、实、实、空、实
        var initial = game.getView();
        assertFalse(initial.getLegalActions().contains(GameAction.useItem(MEDICINE)));
        assertFalse(game.submit(GameAction.useItem(MEDICINE)).isSuccess());
        assertEquals(initial.getPublicLog(), game.getView().getPublicLog());
        assertEquals(initial.getHumanItems(), game.getView().getHumanItems());

        use(game, MAGNIFIER);
        assertEquals(BLANK, game.getView().getKnownNextBullet().orElseThrow());
        assertEquals(2, game.getView().getBlankRemaining());
        use(game, BOOSTER);
        use(game, EJECTOR);
        var afterEject = game.getView();
        assertTrue(afterEject.getKnownNextBullet().isEmpty());
        assertTrue(afterEject.isHumanBoosted());
        assertEquals(3, afterEject.getLiveRemaining());
        assertEquals(1, afterEject.getBlankRemaining());
        assertFalse(game.submit(GameAction.useItem(EJECTOR)).isSuccess());
        assertEquals(afterEject.getPublicLog(), game.getView().getPublicLog());
        assertEquals(3, game.getView().getLiveRemaining());

        assertTrue(game.submit(GameAction.shoot(OPPONENT)).isSuccess());
        assertEquals(1, game.getView().getComputerHp());
        assertFalse(game.getView().isHumanBoosted());
        assertTrue(game.stepComputer().isSuccess());
        assertEquals(2, game.getView().getHumanHp());
        use(game, MEDICINE);
        assertEquals(3, game.getView().getHumanHp());
        assertEquals(1, game.getView().getLiveRemaining());
        assertEquals(1, game.getView().getBlankRemaining());
        for (var item : ItemType.values()) {
            assertEquals(0, game.getView().getHumanItems().get(item).intValue());
            assertEquals(1, game.getView().getComputerItems().get(item).intValue());
        }
    }

    @Test
    public void ejectingLastBulletClearsKnowledgeButPreservesBoostAndStock() {
        GameApi game = start(15); // 空、实，第二批四实一空
        assertTrue(game.submit(GameAction.shoot(SELF)).isSuccess());
        use(game, MAGNIFIER);
        assertEquals(LIVE, game.getView().getKnownNextBullet().orElseThrow());
        use(game, BOOSTER);
        use(game, EJECTOR);
        var view = game.getView();
        assertEquals(4, view.getLiveRemaining());
        assertEquals(1, view.getBlankRemaining());
        assertTrue(view.getKnownNextBullet().isEmpty());
        assertTrue(view.isHumanBoosted());
        assertEquals(3, view.getHumanHp());
        assertEquals(3, view.getComputerHp());
        assertEquals(0, view.getHumanItems().get(MAGNIFIER).intValue());
        assertEquals(0, view.getHumanItems().get(BOOSTER).intValue());
        assertTrue(game.submit(GameAction.shoot(OPPONENT)).isSuccess());
        assertEquals(1, game.getView().getComputerHp());
    }

    @Test
    public void boostedBlankSpendsBoostAndKeepsTurn() {
        GameApi game = start(15);
        use(game, BOOSTER);
        assertTrue(game.submit(GameAction.shoot(SELF)).isSuccess());
        assertFalse(game.getView().isHumanBoosted());
        assertEquals(HUMAN, game.getView().getCurrentPlayer());
        assertEquals(3, game.getView().getHumanHp());
        assertTrue(game.submit(GameAction.shoot(OPPONENT)).isSuccess());
        assertEquals(2, game.getView().getComputerHp());
    }

    private GameApi start(long seed) {
        var records = new FileRecordRepository(temporary.getRoot().toPath().resolve("matches.tsv"));
        var game = new GameController(new AmmoMagazine(new Random(seed)),
                view -> GameAction.shoot(OPPONENT), records);
        assertTrue(game.startMatch().isSuccess());
        return game;
    }

    private static void use(GameApi game, ItemType item) {
        var action = GameAction.useItem(item);
        assertTrue(item.name(), game.getView().getLegalActions().contains(action));
        var result = game.submit(action);
        assertTrue(result.getMessage(), result.isSuccess());
        var view = game.getView();
        assertEquals(HUMAN, view.getCurrentPlayer());
        assertEquals(0, view.getHumanItems().get(item).intValue());
        assertFalse(view.getLegalActions().contains(action));
    }
}
