package com.team.buckshot.api;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 某个观察者视角下的只读对局快照。真人和电脑共享公开信息，各自只收到自己的放大镜结果。
 * 构造时复制库存、动作和日志集合，后续对局更新不会改变旧快照。
 */
public final class GameView {
    private final PlayerId observer;
    private final GamePhase phase;
    private final PlayerId currentPlayer;
    private final int roundNumber;
    private final int maxHp;
    private final int humanHp;
    private final int computerHp;
    private final int humanWins;
    private final int computerWins;
    private final Map<ItemType, Integer> humanItems;
    private final Map<ItemType, Integer> computerItems;
    private final boolean humanBoosted;
    private final boolean computerBoosted;
    private final int liveRemaining;
    private final int blankRemaining;
    private final Optional<BulletType> knownNextBullet;
    private final List<GameAction> legalActions;
    private final Optional<PlayerId> roundWinner;
    private final Optional<PlayerId> matchWinner;
    private final List<String> publicLog;

    public GameView(
            PlayerId observer,
            GamePhase phase,
            PlayerId currentPlayer,
            int roundNumber,
            int maxHp,
            int humanHp,
            int computerHp,
            int humanWins,
            int computerWins,
            Map<ItemType, Integer> humanItems,
            Map<ItemType, Integer> computerItems,
            boolean humanBoosted,
            boolean computerBoosted,
            int liveRemaining,
            int blankRemaining,
            Optional<BulletType> knownNextBullet,
            List<GameAction> legalActions,
            Optional<PlayerId> roundWinner,
            Optional<PlayerId> matchWinner,
            List<String> publicLog) {
        this.observer = Objects.requireNonNull(observer, "observer");
        this.phase = Objects.requireNonNull(phase, "phase");
        this.currentPlayer = Objects.requireNonNull(currentPlayer, "currentPlayer");
        this.roundNumber = roundNumber;
        this.maxHp = maxHp;
        this.humanHp = humanHp;
        this.computerHp = computerHp;
        this.humanWins = humanWins;
        this.computerWins = computerWins;
        this.humanItems = copyInventory(humanItems);
        this.computerItems = copyInventory(computerItems);
        this.humanBoosted = humanBoosted;
        this.computerBoosted = computerBoosted;
        this.liveRemaining = liveRemaining;
        this.blankRemaining = blankRemaining;
        this.knownNextBullet = Objects.requireNonNull(knownNextBullet, "knownNextBullet");
        // 当前回合以外返回空动作表，界面可依据它统一禁用按钮。
        List<GameAction> actionSnapshot = List.copyOf(legalActions);
        this.legalActions = phase == GamePhase.PLAYING && observer == currentPlayer
                ? actionSnapshot
                : List.of();
        this.roundWinner = Objects.requireNonNull(roundWinner, "roundWinner");
        this.matchWinner = Objects.requireNonNull(matchWinner, "matchWinner");
        this.publicLog = List.copyOf(publicLog);
    }

    public PlayerId getObserver() {
        return observer;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public PlayerId getCurrentPlayer() {
        return currentPlayer;
    }

    /** 以 1 起算的小局编号。尚未开赛时为 0。 */
    public int getRoundNumber() {
        return roundNumber;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getHumanHp() {
        return humanHp;
    }

    public int getComputerHp() {
        return computerHp;
    }

    public int getHumanWins() {
        return humanWins;
    }

    public int getComputerWins() {
        return computerWins;
    }

    public Map<ItemType, Integer> getHumanItems() {
        return humanItems;
    }

    public Map<ItemType, Integer> getComputerItems() {
        return computerItems;
    }

    public boolean isHumanBoosted() {
        return humanBoosted;
    }

    public boolean isComputerBoosted() {
        return computerBoosted;
    }

    public int getLiveRemaining() {
        return liveRemaining;
    }

    public int getBlankRemaining() {
        return blankRemaining;
    }

    /** 观察者本人的放大镜结果。该发弹药移除后，下一份快照返回空值。 */
    public Optional<BulletType> getKnownNextBullet() {
        return knownNextBullet;
    }

    public List<GameAction> getLegalActions() {
        return legalActions;
    }

    public Optional<PlayerId> getRoundWinner() {
        return roundWinner;
    }

    public Optional<PlayerId> getMatchWinner() {
        return matchWinner;
    }

    public List<String> getPublicLog() {
        return publicLog;
    }

    // 为每种道具都提供一个数量，界面可直接按枚举取值。
    private static Map<ItemType, Integer> copyInventory(Map<ItemType, Integer> inventory) {
        var copy = new EnumMap<ItemType, Integer>(ItemType.class);
        for (ItemType type : ItemType.values()) {
            copy.put(type, inventory.getOrDefault(type, 0));
        }
        return Map.copyOf(copy);
    }
}
