package com.team.buckshot.mechanics;

import com.team.buckshot.core.GameConfig;
import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;

import static com.team.buckshot.api.BulletType.BLANK;
import static com.team.buckshot.api.BulletType.LIVE;
import static org.junit.Assert.*;

public class AmmoMagazineTest {
    @Test
    public void emptyMagazineRejectsPeekAndRemoval() {
        assertThrows(NullPointerException.class, () -> new AmmoMagazine(null));
        var magazine = new AmmoMagazine(new Random(0));
        assertEmpty(magazine);
        magazine.loadRandom();
        int size = magazine.getLiveCount() + magazine.getBlankCount();
        for (int i = 0; i < size; i++) {
            magazine.removeNext();
        }
        assertEmpty(magazine);
    }

    @Test
    public void onlyLoadingUsesRandomness() {
        // JDK 17 种子 360 的首批为三实两空。装填结束后禁止再抽随机数。
        var random = new Random(360) {
            boolean loaded;

            @Override
            protected int next(int bits) {
                assertFalse("查看或消耗时不应重新抽取", loaded);
                return super.next(bits);
            }
        };
        var magazine = new AmmoMagazine(random);
        magazine.loadRandom();
        random.loaded = true;
        assertCounts(magazine, 3, 2);
        assertEquals(BLANK, magazine.peekNext());
        assertEquals(BLANK, magazine.peekNext());
        assertCounts(magazine, 3, 2);
        assertEquals(BLANK, magazine.removeNext());
        assertCounts(magazine, 3, 1);
        for (var expected : List.of(LIVE, LIVE, BLANK, LIVE)) {
            assertEquals(expected, magazine.peekNext());
            assertEquals(expected, magazine.removeNext());
        }
        assertEmpty(magazine);
    }

    @Test
    public void loadingReplacesAnUnfinishedBatchAndResetsTheCursor() {
        var magazine = new AmmoMagazine(new Random(15));
        magazine.loadRandom();
        assertEquals(BLANK, magazine.removeNext());
        assertCounts(magazine, 1, 0);
        magazine.loadRandom();
        assertCounts(magazine, 4, 1);
        assertEquals(LIVE, magazine.removeNext());
        assertCounts(magazine, 3, 1);
    }

    @Test
    public void checksEveryAllowedCompositionAndEachRemoval() {
        var magazine = new AmmoMagazine(new Random(417));
        var seen = new HashSet<List<Integer>>();
        for (int batch = 0; batch < 1024; batch++) {
            magazine.loadRandom();
            int live = magazine.getLiveCount();
            int blank = magazine.getBlankCount();
            assertTrue(live > 0 && blank > 0);
            assertTrue(live + blank >= GameConfig.MIN_AMMO && live + blank <= GameConfig.MAX_AMMO);
            seen.add(List.of(live, blank));
            while (live + blank > 0) {
                assertFalse(magazine.isEmpty());
                var head = magazine.peekNext();
                assertCounts(magazine, live, blank);
                assertEquals(head, magazine.removeNext());
                if (head == LIVE) {
                    live--;
                } else {
                    blank--;
                }
                assertTrue(live >= 0 && blank >= 0);
                assertCounts(magazine, live, blank);
            }
            assertTrue(magazine.isEmpty());
        }
        for (int total = GameConfig.MIN_AMMO; total <= GameConfig.MAX_AMMO; total++) {
            for (int live = 1; live < total; live++) {
                assertTrue("缺少组合 " + live + "/" + (total - live), seen.contains(List.of(live, total - live)));
            }
        }
    }

    private static void assertEmpty(AmmoMagazine magazine) {
        assertTrue(magazine.isEmpty());
        assertThrows(IllegalStateException.class, magazine::peekNext);
        assertThrows(IllegalStateException.class, magazine::removeNext);
        assertCounts(magazine, 0, 0);
    }

    private static void assertCounts(AmmoMagazine magazine, int live, int blank) {
        assertEquals(live, magazine.getLiveCount());
        assertEquals(blank, magazine.getBlankCount());
    }
}
