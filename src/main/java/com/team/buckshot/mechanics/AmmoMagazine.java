package com.team.buckshot.mechanics;

import com.team.buckshot.api.BulletType;
import com.team.buckshot.core.GameConfig;
import com.team.buckshot.core.PeekableMagazine;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.Objects;
import java.util.Random;

/** Stores the shuffled sequence and exposes only its next entry and remaining counts. */
public final class AmmoMagazine implements PeekableMagazine {
    private final Random random;
    private final Deque<BulletType> bullets = new ArrayDeque<>();
    private int liveCount;

    public AmmoMagazine(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public void loadRandom() {
        int total = random.nextInt(GameConfig.MIN_AMMO, GameConfig.MAX_AMMO + 1);
        int live = random.nextInt(1, total);
        var batch = new ArrayList<BulletType>(total);
        batch.addAll(Collections.nCopies(live, BulletType.LIVE));
        batch.addAll(Collections.nCopies(total - live, BulletType.BLANK));
        Collections.shuffle(batch, random);

        bullets.clear();
        bullets.addAll(batch);
        liveCount = live;
    }

    @Override
    public BulletType peekNext() {
        BulletType next = bullets.peekFirst();
        if (next == null) {
            throw new IllegalStateException("弹仓为空。");
        }
        return next;
    }

    @Override
    public BulletType removeNext() {
        BulletType next = peekNext();
        bullets.removeFirst();
        if (next == BulletType.LIVE) {
            liveCount--;
        }
        return next;
    }

    @Override
    public int getLiveCount() {
        return liveCount;
    }

    @Override
    public int getBlankCount() {
        return bullets.size() - liveCount;
    }

    @Override
    public boolean isEmpty() {
        return bullets.isEmpty();
    }
}
