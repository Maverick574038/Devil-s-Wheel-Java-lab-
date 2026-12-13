package com.team.buckshot.graphical;

import com.team.buckshot.api.ItemType;
import com.team.buckshot.api.MatchRecord;
import com.team.buckshot.ui.MatchResultPanel;
import com.team.buckshot.visual.UiModel.ActionResult;
import com.team.buckshot.visual.UiModel.GameApi;
import com.team.buckshot.visual.UiModel.Shell;
import com.team.buckshot.api.Target;
import com.team.buckshot.visual.UiModel.ViewState;
import java.util.EnumMap;

/** 只观察图形版已接受的玩家操作，不改变对局规则和电脑决策。 */
final class RecordedGame implements GameApi {
    private final CoreBridge delegate;
    private final EnumMap<ItemType, Integer> items = new EnumMap<>(ItemType.class);
    private int live, blank, damage;

    RecordedGame(CoreBridge delegate) {
        this.delegate = delegate;
    }

    @Override public void startMatch() {
        delegate.startMatch();
        live = blank = damage = 0;
        items.clear();
    }

    @Override public ViewState view() { return delegate.view(); }
    @Override public ActionResult nextRound() { return delegate.nextRound(); }
    @Override public ActionResult aiStep() { return delegate.aiStep(); }
    @Override public boolean isItemUsable(com.team.buckshot.visual.UiModel.ItemType item) {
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

    @Override public ActionResult useItem(com.team.buckshot.visual.UiModel.ItemType item) {
        ActionResult action = delegate.useItem(item);
        if (action.taken()) {
            items.merge(CoreBridge.key(item), 1, Integer::sum);
        }
        return action;
    }

    MatchResultPanel.Details details() {
        return new MatchResultPanel.Details(live, blank, damage, items);
    }

    // 同一场的回调和保存重试必须共用同一个编号。
    MatchRecord result() {
        return delegate.result();
    }
}
