package com.team.buckshot.graphical;

import com.team.buckshot.api.Target;
import com.team.buckshot.visual.UiModel.ItemType;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

public class CoreBridgeTest {
    @Test public void privateInformationAndRestart() {
        var game = new RecordedGame(new CoreBridge(new Random(42)));
        game.startMatch();
        assertEquals(3, game.view().human().hp());
        for (var item : ItemType.values()) assertEquals(1, (int) game.view().human().items().get(item));
        assertFalse(game.isItemUsable(ItemType.PILL));
        assertTrue(game.useItem(ItemType.MAGNIFIER).taken());
        assertNotNull(game.view().human().knownShell());
        assertNull(game.view().ai().knownShell());
        assertTrue(game.useItem(ItemType.EJECTOR).taken());
        assertNull(game.view().human().knownShell());
        assertTrue(game.useItem(ItemType.ENHANCER).taken());
        assertEquals(1, game.view().human().shotBonus());
        game.startMatch();
        assertEquals(0, game.view().human().shotBonus());
        assertTrue(game.details().itemsUsed().isEmpty());
    }

    @Test public void alternatingStarterAndStableResult() {
        for (int seed = 0; seed < 30; seed++) {
            var game = new RecordedGame(new CoreBridge(new Random(seed)));
            game.startMatch();
            for (int step = 0; step < 500 && !game.view().matchOver(); step++) {
                var v = game.view();
                if (v.roundOver()) {
                    assertTrue(game.nextRound().taken());
                    assertEquals(game.view().roundNo() % 2 == 1, game.view().humanTurn());
                } else if (v.humanTurn()) assertTrue(game.fire(Target.OPPONENT).taken());
                else assertTrue(game.aiStep().taken());
            }
            assertTrue(game.view().matchOver());
            assertSame(game.result(), game.result());
            assertEquals(game.view().humanScore(), game.result().getHumanWins());
            assertEquals(game.view().aiScore(), game.result().getComputerWins());
        }
    }
}
