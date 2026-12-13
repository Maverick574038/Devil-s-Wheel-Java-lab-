package com.team.buckshot.graphical;

import com.team.buckshot.ai.ProbabilityAi;
import com.team.buckshot.api.GameAction;
import com.team.buckshot.api.GamePhase;
import com.team.buckshot.api.GameView;
import com.team.buckshot.api.MatchRecord;
import com.team.buckshot.api.PlayerId;
import com.team.buckshot.api.RecordRepository;
import com.team.buckshot.api.Target;
import com.team.buckshot.core.GameController;
import com.team.buckshot.mechanics.AmmoMagazine;
import com.team.buckshot.visual.UiModel.*;
import java.util.*;

/** 复用主项目控制器。只转换视图、操作结果和名称，不在界面中再实现游戏规则。 */
final class CoreBridge implements GameApi {
    private final Random random;
    private GameController core;
    private GameAction computerAction;
    private MatchRecord finished;

    CoreBridge(Random random) { this.random = random; }

    @Override public void startMatch() {
        // 中途返回菜单后再次开赛也要清空旧对局。战绩交给结算页后台保存。
        finished = null;
        var ai = new ProbabilityAi();
        core = new GameController(new AmmoMagazine(random), snapshot -> {
            computerAction = ai.decide(snapshot);
            return computerAction;
        }, new RecordRepository() {
            public List<MatchRecord> load() { return finished == null ? List.of() : List.of(finished); }
            public void saveIfAbsent(MatchRecord result) { finished = result; }
        });
        core.startMatch();
    }

    MatchRecord result() { return Objects.requireNonNull(finished, "尚未结算"); }

    static com.team.buckshot.api.ItemType key(ItemType item) {
        return switch (item) {
            case MAGNIFIER -> com.team.buckshot.api.ItemType.MAGNIFIER;
            case PILL -> com.team.buckshot.api.ItemType.MEDICINE;
            case EJECTOR -> com.team.buckshot.api.ItemType.EJECTOR;
            case ENHANCER -> com.team.buckshot.api.ItemType.BOOSTER;
        };
    }

    private PlayerView player(GameView v, boolean human) {
        var inventory = human ? v.getHumanItems() : v.getComputerItems();
        var counts = new EnumMap<ItemType,Integer>(ItemType.class);
        for (ItemType item : ItemType.values()) counts.put(item, inventory.getOrDefault(key(item), 0));
        Shell known = human ? v.getKnownNextBullet().map(b -> Shell.valueOf(b.name())).orElse(null) : null;
        boolean boosted = human ? v.isHumanBoosted() : v.isComputerBoosted();
        return new PlayerView(human ? "玩家" : "电脑", human,
                human ? v.getHumanHp() : v.getComputerHp(), v.getMaxHp(), Map.copyOf(counts), known, boosted ? 1 : 0);
    }

    @Override public ViewState view() {
        var v = core.getView();
        boolean end = v.getPhase() == GamePhase.MATCH_OVER;
        return new ViewState(player(v, true), player(v, false), v.getLiveRemaining(), v.getBlankRemaining(),
                v.getCurrentPlayer() == PlayerId.HUMAN, v.getRoundNumber(), v.getHumanWins(), v.getComputerWins(),
                end || v.getPhase() == GamePhase.ROUND_OVER, end, v.getMatchWinner().orElse(null) == PlayerId.HUMAN);
    }

    @Override public boolean isItemUsable(ItemType item) {
        return core.getView().getLegalActions().contains(GameAction.useItem(key(item)));
    }
    @Override public ActionResult useItem(ItemType item) { return submit(GameAction.useItem(key(item))); }
    @Override public ActionResult fire(Target target) { return submit(GameAction.shoot(target)); }
    private ActionResult submit(GameAction action) {
        var before = core.getView();
        return translate(before, core.submit(action), action);
    }
    @Override public ActionResult aiStep() {
        var before = core.getView();
        computerAction = null;
        var outcome = core.stepComputer();
        return translate(before, outcome, computerAction);
    }
    @Override public ActionResult nextRound() {
        var before = core.getView();
        return translate(before, core.nextRound(), null);
    }

    private ActionResult translate(GameView before, com.team.buckshot.api.ActionResult outcome, GameAction action) {
        var after = core.getView();
        boolean human = before.getCurrentPlayer() == PlayerId.HUMAN;
        Target target = action == null ? null : action.getTarget().orElse(null);
        // 生命变化在自动重新装填后依然有效，避免按弹仓数量猜测此次结果。
        int damage = Math.max(0, before.getHumanHp() - after.getHumanHp())
                   + Math.max(0, before.getComputerHp() - after.getComputerHp());
        Shell fired = target == null || !outcome.isSuccess() ? null : damage > 0 ? Shell.LIVE : Shell.BLANK;
        var lines = new ArrayList<LogLine>();
        var log = after.getPublicLog();
        for (int i = before.getPublicLog().size(); i < log.size(); i++) {
            LogKind kind = action == null ? LogKind.SYSTEM : target == null ? LogKind.ITEM
                    : damage > 0 ? LogKind.DAMAGE : LogKind.INFO;
            lines.add(new LogLine(kind, log.get(i)));
        }
        if (!outcome.isSuccess()) lines.add(LogLine.info(outcome.getMessage()));
        return new ActionResult(lines, outcome.isSuccess(), after.getRoundWinner().isPresent(),
                after.getPhase() == GamePhase.MATCH_OVER, after.getRoundWinner().orElse(null) == PlayerId.HUMAN,
                human, fired, target, damage);
    }
}
