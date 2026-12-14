package com.team.buckshot.ai;

import com.team.buckshot.api.BulletType;
import com.team.buckshot.api.GameAction;
import com.team.buckshot.api.GamePhase;
import com.team.buckshot.api.GameView;
import com.team.buckshot.api.ItemType;
import com.team.buckshot.api.PlayerId;
import com.team.buckshot.api.Target;
import org.junit.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

/** 只构造电脑能看到的快照，验证决策无需接触真实状态。 */
public class ProbabilityAiTest {
    private static final GameAction SELF = GameAction.shoot(Target.SELF);
    private static final GameAction OTHER = GameAction.shoot(Target.OPPONENT);
    private final ProbabilityAi ai = new ProbabilityAi();

    @Test
    public void knownInformationOverridesCounts() {
        assertEquals(SELF, ai.decide(view(3, 1, BulletType.BLANK, false, SELF, OTHER)));
        assertEquals(OTHER, ai.decide(view(1, 3, BulletType.LIVE, false, SELF, OTHER)));
    }

    @Test
    public void usesCountsAndBreaksTiesConsistently() {
        assertEquals(SELF, ai.decide(view(1, 3, null, false, SELF, OTHER)));
        assertEquals(OTHER, ai.decide(view(3, 1, null, false, SELF, OTHER)));
        assertEquals(OTHER, ai.decide(view(1, 1, null, false, SELF, OTHER)));
    }

    @Test
    public void prioritizesRecoveryThenInformation() {
        var heal = GameAction.useItem(ItemType.MEDICINE);
        var inspect = GameAction.useItem(ItemType.MAGNIFIER);
        assertEquals(heal, ai.decide(view(1, 2, null, false, SELF, OTHER, inspect, heal)));
        assertEquals(inspect, ai.decide(view(1, 2, null, false, SELF, OTHER, inspect)));
        assertEquals(OTHER, ai.decide(view(2, 0, null, false, SELF, OTHER, inspect)));
    }

    @Test
    public void considersExistingBoostAndLegalItems() {
        var boost = GameAction.useItem(ItemType.BOOSTER);
        var eject = GameAction.useItem(ItemType.EJECTOR);
        assertEquals(boost, ai.decide(view(1, 2, BulletType.LIVE, false, SELF, OTHER, boost)));
        assertEquals(eject, ai.decide(view(2, 1, BulletType.BLANK, true, SELF, OTHER, eject)));
        assertEquals(SELF, ai.decide(view(2, 1, BulletType.BLANK, false, SELF, OTHER, eject)));
    }

    @Test
    public void ejectsOnlyWhenBlankMajorityIsUncertainWithoutBoost() {
        var eject = GameAction.useItem(ItemType.EJECTOR);
        var inspect = GameAction.useItem(ItemType.MAGNIFIER);
        assertEquals(inspect, ai.decide(view(1, 2, null, false, SELF, OTHER, eject, inspect)));
        assertEquals(eject, ai.decide(view(1, 2, null, false, SELF, OTHER, eject)));
        assertEquals(SELF, ai.decide(view(0, 2, null, false, SELF, OTHER, eject)));
        assertEquals(SELF, ai.decide(view(1, 2, BulletType.BLANK, false, SELF, OTHER, eject)));
        assertEquals(OTHER, ai.decide(view(1, 1, null, false, SELF, OTHER, eject)));
    }

    @Test
    public void restrictsDecisionsToOfferedActions() {
        assertEquals(OTHER, ai.decide(view(1, 2, null, false, OTHER)));
        assertThrows(IllegalArgumentException.class, () -> ai.decide(view(1, 2, null, false)));
    }

    private static GameView view(int live, int blank, BulletType known, boolean boosted, GameAction... actions) {
        var inventory = new EnumMap<ItemType, Integer>(ItemType.class);
        for (var action : actions) {
            action.getItem().ifPresent(item -> inventory.put(item, 1));
        }
        return new GameView(PlayerId.COMPUTER, GamePhase.PLAYING, PlayerId.COMPUTER,
                1, 3, 3, 2, 0, 0, Map.of(), inventory, false, boosted, live, blank,
                Optional.ofNullable(known), List.of(actions), Optional.empty(), Optional.empty(), List.of());
    }
}
