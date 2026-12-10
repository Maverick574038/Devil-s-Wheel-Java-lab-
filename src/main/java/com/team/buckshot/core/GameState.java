package com.team.buckshot.core;

import com.team.buckshot.api.GamePhase;
import com.team.buckshot.api.ItemType;
import com.team.buckshot.api.PlayerId;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** 对局内部的可变状态，维护回合、比分、阶段和公开日志。 */
final class GameState {
    private final Player human = new Player();
    private final Player computer = new Player();
    private final List<String> publicLog = new ArrayList<>();
    private GamePhase phase = GamePhase.READY;
    private PlayerId currentPlayer = PlayerId.HUMAN;
    private int roundNumber;
    private PlayerId roundWinner;
    private PlayerId matchWinner;
    private String matchId;

    void startMatch(Map<ItemType, Integer> inventory) {
        human.resetWins();
        computer.resetWins();
        publicLog.clear();
        roundNumber = 0;
        matchWinner = null;
        // 每场比赛分配一次编号，直到整场结算和后续保存重试。
        matchId = UUID.randomUUID().toString();
        startNextRound(inventory);
    }

    void startNextRound(Map<ItemType, Integer> inventory) {
        roundNumber++;
        roundWinner = null;
        human.resetForRound(inventory);
        computer.resetForRound(inventory);
        // 第 1、3 小局由真人先手，第 2 小局由电脑先手。
        currentPlayer = roundNumber % 2 == 1 ? PlayerId.HUMAN : PlayerId.COMPUTER;
        phase = GamePhase.PLAYING;
    }

    // 结算一小局后比较胜局数，决定等待下一局还是结束整场比赛。
    void finishRound(PlayerId winner) {
        roundWinner = winner;
        human.setBoosted(false);
        computer.setBoosted(false);
        Player winningPlayer = player(winner);
        winningPlayer.addWin();
        if (winningPlayer.getWins() == GameConfig.WINS_TO_MATCH) {
            matchWinner = winner;
            phase = GamePhase.MATCH_OVER;
        } else {
            phase = GamePhase.ROUND_OVER;
        }
    }

    void clearKnownBullets() {
        human.clearKnownBullet();
        computer.clearKnownBullet();
    }

    String getMatchId() {
        return matchId;
    }

    void passTurnTo(PlayerId player) {
        currentPlayer = player;
    }

    void addLog(String message) {
        publicLog.add(message);
    }

    Player player(PlayerId id) {
        return id == PlayerId.HUMAN ? human : computer;
    }

    GamePhase getPhase() {
        return phase;
    }

    PlayerId getCurrentPlayer() {
        return currentPlayer;
    }

    int getRoundNumber() {
        return roundNumber;
    }

    Optional<PlayerId> getRoundWinner() {
        return Optional.ofNullable(roundWinner);
    }

    Optional<PlayerId> getMatchWinner() {
        return Optional.ofNullable(matchWinner);
    }

    List<String> getPublicLog() {
        return publicLog;
    }
}
