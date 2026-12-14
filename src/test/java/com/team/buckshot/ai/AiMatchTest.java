package com.team.buckshot.ai;

import com.team.buckshot.api.*;
import com.team.buckshot.core.GameController;
import com.team.buckshot.mechanics.AmmoMagazine;
import org.junit.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Random;

import static org.junit.Assert.assertTrue;

public class AiMatchTest {
    @Test
    public void allItemsAreReachableInCompleteMatches() {
        var counts = new EnumMap<ItemType, Integer>(ItemType.class);
        var ai = new ProbabilityAi();
        RecordRepository records = new RecordRepository() {
            public List<MatchRecord> load() { return List.of(); }
            public void saveIfAbsent(MatchRecord record) { /* 仅验证决策，不写入玩家档案。 */ }
        };
        int matches = Integer.getInteger("ai.matches", 100);
        for (int seed = 0; seed < matches; seed++) {
            var game = new GameController(new AmmoMagazine(new Random(seed)), view -> {
                var action = ai.decide(view);
                action.getItem().ifPresent(item -> counts.merge(item, 1, Integer::sum));
                return action;
            }, records);
            assertTrue(game.startMatch().isSuccess());
            int steps = 0;
            while (true) {
                var view = game.getView();
                if (view.getPhase() == GamePhase.MATCH_OVER) {
                    break;
                }
                assertTrue("seed=" + seed, ++steps <= 500);
                ActionResult result;
                if (view.getPhase() == GamePhase.ROUND_OVER) {
                    result = game.nextRound();
                } else if (view.getCurrentPlayer() == PlayerId.COMPUTER) {
                    result = game.stepComputer();
                } else {
                    result = game.submit(GameAction.shoot(Target.OPPONENT));
                }
                assertTrue(result.getMessage(), result.isSuccess());
            }
        }
        System.out.println(matches + " matches: " + counts);
        for (var item : ItemType.values()) {
            assertTrue(item.name(), counts.getOrDefault(item, 0) > 0);
        }
    }
}
