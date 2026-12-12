package com.team.buckshot.graphical;

import com.team.buckshot.api.ItemType;
import com.team.buckshot.api.MatchRecord;
import com.team.buckshot.api.PlayerId;
import com.team.buckshot.ui.MatchResultPanel;
import demonroulette.engine.ActionResult;
import demonroulette.engine.GameApi;
import demonroulette.engine.Shell;
import demonroulette.engine.Target;
import demonroulette.engine.ViewState;
import java.time.Instant;
import java.util.EnumMap;
import java.util.UUID;

/** 只观察图形版已接受的玩家操作，不改变对局规则和电脑决策。 */
final class RecordedGame implements GameApi {
    private final GameApi delegate;
    private final EnumMap<ItemType, Integer> items = new EnumMap<>(ItemType.class);
    private int live, blank, damage;
    private MatchRecord result;

    RecordedGame(GameApi delegate) {
        this.delegate = delegate;
    }

    @Override public void startMatch() {
        delegate.startMatch();
        live = blank = damage = 0;
        items.clear();
        result = null;
    }

    @Override public ViewState view() { return delegate.view(); }
    @Override public ActionResult nextRound() { return delegate.nextRound(); }
    @Override public ActionResult aiStep() { return delegate.aiStep(); }
    @Override public boolean isItemUsable(demonroulette.engine.ItemType item) {
        return delegate.isItemUsable(item);
    }

    @Override public ActionResult fire(Target target) {
        int before = view().ai().hp();
        ActionResult action = delegate.fire(target);
        if (action.taken() && action.actorHuman()) {
            if (action.fired() == Shell.LIVE) live++;
            if (action.fired() == Shell.BLANK) blank++;
            damage += Math.max(0, before - Math.max(0, view().ai().hp()));
        }
        return action;
    }

    @Override public ActionResult useItem(demonroulette.engine.ItemType item) {
        ActionResult action = delegate.useItem(item);
        if (action.taken()) {
            ItemType key = switch (item) {
                case MAGNIFIER -> ItemType.MAGNIFIER;
                case PILL -> ItemType.MEDICINE;
                case EJECTOR -> ItemType.EJECTOR;
                case ENHANCER -> ItemType.BOOSTER;
            };
            items.merge(key, 1, Integer::sum);
        }
        return action;
    }

    MatchResultPanel.Details details() {
        return new MatchResultPanel.Details(live, blank, damage, items);
    }

    // 同一场的回调和保存重试必须共用同一个编号。
    MatchRecord result() {
        ViewState end = view();
        if (!end.matchOver()) throw new IllegalStateException("比赛尚未结束");
        if (result == null) {
            result = new MatchRecord(UUID.randomUUID().toString(), Instant.now(),
                    end.matchWinnerHuman() ? PlayerId.HUMAN : PlayerId.COMPUTER,
                    end.humanScore(), end.aiScore());
        }
        return result;
    }
}
