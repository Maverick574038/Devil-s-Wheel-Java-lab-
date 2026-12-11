package com.team.buckshot.core;

import com.team.buckshot.api.ActionResult;
import com.team.buckshot.api.AiStrategy;
import com.team.buckshot.api.BulletType;
import com.team.buckshot.api.GameAction;
import com.team.buckshot.api.GameApi;
import com.team.buckshot.api.GamePhase;
import com.team.buckshot.api.GameView;
import com.team.buckshot.api.ItemContext;
import com.team.buckshot.api.ItemType;
import com.team.buckshot.api.MatchRecord;
import com.team.buckshot.api.PlayerId;
import com.team.buckshot.api.RecordRepository;
import com.team.buckshot.api.Target;
import com.team.buckshot.mechanics.ItemService;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * 统一执行真人和电脑的动作，跟踪回合并结算比赛。
 * 两种玩家的可见信息由这里组装成快照。Swing 按钮和定时器在同一线程上逐步调用。
 */
public final class GameController implements GameApi {
    private static final GameAction SHOOT_OPPONENT = GameAction.shoot(Target.OPPONENT);
    private static final List<GameAction> SHOOTING_ACTIONS = List.of(
            GameAction.shoot(Target.SELF), SHOOT_OPPONENT);

    private final GameState state = new GameState();
    private final Magazine magazine;
    private final AiStrategy aiStrategy;
    private final Supplier<BulletType> peekNext;
    private final ItemService items = new ItemService();
    private final RecordRepository records;
    // 写入失败后保留原战绩对象，重开比赛时仍可重试。
    private final Deque<MatchRecord> pendingRecords = new ArrayDeque<>();

    /** M1 的构造方式。基础弹仓可用于无道具的对局和规则测试。 */
    public GameController(Magazine magazine, AiStrategy aiStrategy) {
        this(magazine, aiStrategy, null, null);
    }

    /** 完整对局由支持查看队首的弹仓、电脑策略和战绩库组成。 */
    public GameController(PeekableMagazine magazine, AiStrategy aiStrategy, RecordRepository records) {
        this(magazine, aiStrategy, magazine::peekNext, Objects.requireNonNull(records, "records"));
    }

    private GameController(Magazine magazine, AiStrategy aiStrategy,
                           Supplier<BulletType> peekNext, RecordRepository records) {
        this.magazine = Objects.requireNonNull(magazine, "magazine");
        this.aiStrategy = Objects.requireNonNull(aiStrategy, "aiStrategy");
        this.peekNext = peekNext;
        this.records = records;
    }

    @Override
    public ActionResult startMatch() {
        GamePhase phase = state.getPhase();
        if (phase != GamePhase.READY && phase != GamePhase.MATCH_OVER) {
            return new ActionResult(false, "当前比赛尚未结束。");
        }

        magazine.loadRandom();
        state.startMatch(initialInventory());
        return announceRound();
    }

    @Override
    public GameView getView() {
        return snapshot(PlayerId.HUMAN);
    }

    @Override
    public ActionResult submit(GameAction action) {
        return execute(PlayerId.HUMAN, action);
    }

    @Override
    public ActionResult stepComputer() {
        if (!canAct(PlayerId.COMPUTER)) {
            return new ActionResult(false, "当前不能执行电脑动作。");
        }

        // 策略只能接收电脑快照。空动作或非法动作统一退回到射击对手。
        GameView view = snapshot(PlayerId.COMPUTER);
        GameAction action = aiStrategy.decide(view);
        if (action == null || !view.getLegalActions().contains(action)) {
            action = SHOOT_OPPONENT;
        }
        return execute(PlayerId.COMPUTER, action);
    }

    @Override
    public ActionResult nextRound() {
        if (state.getPhase() != GamePhase.ROUND_OVER) {
            return new ActionResult(false, "当前不能开始下一小局。");
        }

        magazine.loadRandom();
        state.startNextRound(initialInventory());
        return announceRound();
    }

    @Override
    public List<MatchRecord> loadHistory() throws IOException {
        return records == null ? List.of() : records.load();
    }

    @Override
    public boolean hasPendingSave() {
        return !pendingRecords.isEmpty();
    }

    @Override
    public ActionResult retrySave() {
        if (!hasPendingSave()) {
            return GameApi.super.retrySave();
        }
        try {
            while (!pendingRecords.isEmpty()) {
                // 只有确认保存成功才从队列移除。异常发生后下次从该条记录继续。
                records.saveIfAbsent(pendingRecords.getFirst());
                pendingRecords.removeFirst();
            }
            return new ActionResult(true, "战绩已保存。");
        } catch (IOException failure) {
            return new ActionResult(false, "战绩保存失败。请检查战绩文件后重试。");
        }
    }

    private Map<ItemType, Integer> initialInventory() {
        return peekNext == null ? Map.of() : items.createInitialInventory();
    }

    // 真人和电脑共用入口，先检查行动权，再把请求交给对应的规则。
    private ActionResult execute(PlayerId actor, GameAction action) {
        if (!canAct(actor)) {
            return new ActionResult(false, "当前不能执行该动作。");
        }
        if (action == null || (peekNext == null && action.getKind() != GameAction.Kind.SHOOT)) {
            return new ActionResult(false, peekNext == null ? "当前仅可选择射击目标。" : "请选择一个动作。");
        }
        return switch (action.getKind()) {
            case SHOOT -> shoot(actor, action.getTarget().orElseThrow());
            case USE_ITEM -> useItem(actor, action.getItem().orElseThrow());
        };
    }

    private ActionResult shoot(PlayerId actor, Target target) {
        PlayerId opponent = otherPlayer(actor);
        PlayerId victimId = target == Target.SELF ? actor : opponent;
        Player victim = state.player(victimId);
        BulletType bullet = consumeBullet();
        Player shooter = state.player(actor);
        int liveDamage = shooter.isBoosted() ? GameConfig.BOOSTED_LIVE_DAMAGE : GameConfig.LIVE_DAMAGE;
        // 增伤作用于一次射击，即使打出空弹也会消耗。
        shooter.setBoosted(false);
        int damage = bullet == BulletType.LIVE ? liveDamage : GameConfig.BLANK_DAMAGE;
        victim.takeDamage(damage);

        String targetLabel = target == Target.SELF ? "自己" : label(victimId);
        String shot = label(actor) + "向" + targetLabel + "射击，打出" + bulletLabel(bullet)
                + (damage == GameConfig.BOOSTED_LIVE_DAMAGE ? "，造成 " + damage + " 点伤害。" : "。");
        state.addLog(shot);

        // 先判定小局胜负。致胜时直接结算，避免切换行动方或重新装填。
        if (victim.getHp() == 0) {
            return finishRound(otherPlayer(victimId), shot);
        }

        // 只有向自己射出空弹时才保留行动权。
        if (target != Target.SELF || bullet != BulletType.BLANK) {
            state.passTurnTo(opponent);
        }
        reloadIfEmpty();
        return new ActionResult(true, shot);
    }

    private ActionResult useItem(PlayerId actor, ItemType type) {
        Player player = state.player(actor);
        ActionResult validation = items.validateUse(type, itemContext(player, type));
        if (!validation.isSuccess()) {
            return validation;
        }

        // 先校验，再扣除库存和执行效果。道具动作会保留行动权。
        player.useItem(type);
        String effect = switch (type) {
            case MAGNIFIER -> {
                // 结果只写入当前玩家的私有状态，公开消息只说明已使用道具。
                player.learnNextBullet(peekNext.get());
                yield "使用了放大镜。";
            }
            case MEDICINE -> {
                player.heal();
                yield "使用药品恢复了生命。";
            }
            case EJECTOR -> "使用退弹器移除了 1 发" + bulletLabel(consumeBullet()) + "。";
            case BOOSTER -> {
                player.setBoosted(true);
                yield "使用了增伤道具。";
            }
        };
        String message = label(actor) + effect;
        state.addLog(message);
        reloadIfEmpty();
        return new ActionResult(true, message);
    }

    // 正常射击和退弹共用这一入口，移除队首时统一清除双方对它的已知信息。
    private BulletType consumeBullet() {
        BulletType bullet = magazine.removeNext();
        state.clearKnownBullets();
        return bullet;
    }

    private void reloadIfEmpty() {
        if (magazine.isEmpty()) {
            magazine.loadRandom();
            logLoadedMagazine();
        }
    }

    private ActionResult finishRound(PlayerId winner, String shot) {
        state.finishRound(winner);
        String message = label(winner) + "赢得第 " + state.getRoundNumber() + " 小局。";
        state.addLog(message);
        if (state.getPhase() == GamePhase.MATCH_OVER) {
            String matchResult = label(winner) + "赢得整场比赛。";
            state.addLog(matchResult);
            message += matchResult;
            // 比赛结果已经确定。写入失败时保留胜负和赛后重试入口。
            if (records != null) {
                pendingRecords.addLast(new MatchRecord(state.getMatchId(), Instant.now(), winner,
                        state.player(PlayerId.HUMAN).getWins(), state.player(PlayerId.COMPUTER).getWins()));
                ActionResult save = retrySave();
                if (!save.isSuccess()) {
                    message += save.getMessage();
                }
            }
        }
        return new ActionResult(true, shot + message);
    }

    private ActionResult announceRound() {
        String message = "第 " + state.getRoundNumber() + " 小局开始，"
                + label(state.getCurrentPlayer()) + "先手。";
        state.addLog(message);
        logLoadedMagazine();
        return new ActionResult(true, message);
    }

    private void logLoadedMagazine() {
        state.addLog("弹仓已装填，实弹 " + magazine.getLiveCount() + " 发，空弹 "
                + magazine.getBlankCount() + " 发。");
    }

    // 生命、弹药数量和道具库存公开，放大镜结果只取当前观察者的那一份。
    private GameView snapshot(PlayerId observer) {
        Player human = state.player(PlayerId.HUMAN);
        Player computer = state.player(PlayerId.COMPUTER);
        return new GameView(observer, state.getPhase(), state.getCurrentPlayer(),
                state.getRoundNumber(), GameConfig.MAX_HP, human.getHp(), computer.getHp(),
                human.getWins(), computer.getWins(), human.getItems(), computer.getItems(),
                human.isBoosted(), computer.isBoosted(), magazine.getLiveCount(), magazine.getBlankCount(),
                state.player(observer).getKnownNextBullet(), legalActions(observer),
                state.getRoundWinner(), state.getMatchWinner(), state.getPublicLog());
    }

    private List<GameAction> legalActions(PlayerId observer) {
        if (!canAct(observer)) {
            return List.of();
        }
        Player player = state.player(observer);
        var actions = new ArrayList<>(SHOOTING_ACTIONS);
        for (ItemType type : ItemType.values()) {
            if (items.validateUse(type, itemContext(player, type)).isSuccess()) {
                actions.add(GameAction.useItem(type));
            }
        }
        return actions;
    }

    private ItemContext itemContext(Player player, ItemType type) {
        int ammoRemaining = magazine.getLiveCount() + magazine.getBlankCount();
        return new ItemContext(player.getHp(), GameConfig.MAX_HP, player.getItemCount(type),
                ammoRemaining, player.isBoosted());
    }

    private boolean canAct(PlayerId player) {
        return state.getPhase() == GamePhase.PLAYING && state.getCurrentPlayer() == player;
    }

    private static PlayerId otherPlayer(PlayerId player) {
        return player == PlayerId.HUMAN ? PlayerId.COMPUTER : PlayerId.HUMAN;
    }

    private static String bulletLabel(BulletType bullet) {
        return bullet == BulletType.LIVE ? "实弹" : "空弹";
    }

    private static String label(PlayerId player) {
        return player == PlayerId.HUMAN ? "真人" : "电脑";
    }
}
