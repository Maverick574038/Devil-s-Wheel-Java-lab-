package com.team.buckshot.mechanics;

import com.team.buckshot.api.BulletType;
import com.team.buckshot.core.GameConfig;
import com.team.buckshot.core.PeekableMagazine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** 每批只洗牌一次。列表中从 nextIndex 开始的部分就是尚未消耗的队列。 */
public final class AmmoMagazine implements PeekableMagazine {
    private final Random random;
    private List<BulletType> bullets = List.of();
    private int nextIndex;
    private int liveCount;

    public AmmoMagazine(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public void loadRandom() {
        int total = random.nextInt(GameConfig.MIN_AMMO, GameConfig.MAX_AMMO + 1);
        // 实弹数从 1 到总量减 1，因此每次装填都至少包含一发实弹和一发空弹。
        int live = random.nextInt(1, total);
        var batch = new ArrayList<BulletType>(total);
        batch.addAll(Collections.nCopies(live, BulletType.LIVE));
        batch.addAll(Collections.nCopies(total - live, BulletType.BLANK));
        Collections.shuffle(batch, random);

        // 新小局可能带着上一局的余弹进入。整批替换，无需再复制到另一个容器。
        bullets = batch;
        nextIndex = 0;
        liveCount = live;
    }

    @Override
    public BulletType peekNext() {
        if (isEmpty()) {
            throw new IllegalStateException("弹仓为空。");
        }
        return bullets.get(nextIndex);
    }

    @Override
    public BulletType removeNext() {
        BulletType next = peekNext();
        nextIndex++;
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
        // 空弹数可由总量减实弹数得到，移除弹药时只需维护一个计数。
        return bullets.size() - nextIndex - liveCount;
    }

    @Override
    public boolean isEmpty() {
        return nextIndex == bullets.size();
    }
}
