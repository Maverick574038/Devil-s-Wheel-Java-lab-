package com.team.buckshot.mechanics;

import com.team.buckshot.api.ItemContext;
import com.team.buckshot.api.ItemType;
import org.junit.Test;

import java.util.Map;

import static com.team.buckshot.api.ItemType.*;
import static org.junit.Assert.*;

public class ItemServiceTest {
    private final ItemService service = new ItemService();

    @Test
    public void inventoriesStartCompleteAndAreIndependent() {
        var first = service.createInitialInventory();
        var second = service.createInitialInventory();
        var expected = Map.of(MAGNIFIER, 1, EJECTOR, 1, MEDICINE, 1, BOOSTER, 1);
        assertEquals(expected, first);
        first.put(MAGNIFIER, 0);
        assertEquals(expected, second);
        assertEquals(expected, service.createInitialInventory());
    }

    @Test
    public void noStockBlocksEveryItemEvenIfOtherConditionsAreMet() {
        for (var type : ItemType.values()) {
            for (int count : new int[]{0, -1}) {
                var result = service.validateUse(type, new ItemContext(2, 3, count, 1, false));
                assertFalse(type.name(), result.isSuccess());
                assertEquals("该道具已用完。", result.getMessage());
            }
        }
    }

    @Test
    public void onlyMagnifierAndEjectorRequireAmmo() {
        var empty = new ItemContext(1, 3, 1, 0, false);
        var last = new ItemContext(1, 3, 1, 1, true);
        for (var type : new ItemType[]{MAGNIFIER, EJECTOR}) {
            assertFalse(service.validateUse(type, empty).isSuccess());
            assertTrue(service.validateUse(type, last).isSuccess());
        }
        assertTrue(service.validateUse(MEDICINE, empty).isSuccess());
        assertTrue(service.validateUse(BOOSTER, empty).isSuccess());
    }

    @Test
    public void medicineUsesProvidedLimitAndBoostCannotStackEvenWithStock() {
        var full = new ItemContext(5, 5, 2, 1, false);
        var boosted = new ItemContext(4, 5, 2, 1, true);
        assertFalse(service.validateUse(MEDICINE, full).isSuccess());
        assertTrue(service.validateUse(BOOSTER, full).isSuccess());
        assertFalse(service.validateUse(BOOSTER, boosted).isSuccess());
        assertTrue(service.validateUse(MEDICINE, boosted).isSuccess());
        assertEquals(2, boosted.getItemCount());
        assertEquals(4, boosted.getHp());
    }
}
