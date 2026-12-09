package com.team.buckshot.core;

import com.team.buckshot.api.GamePhase;
import com.team.buckshot.api.PlayerId;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class GameState {
    private final Player human = new Player();
    private final Player computer = new Player();
    private final List<String> publicLog = new ArrayList<>();
    private GamePhase phase = GamePhase.READY;
    private PlayerId currentPlayer = PlayerId.HUMAN;
    private int roundNumber;
    private PlayerId roundWinner;
    private PlayerId matchWinner;

    void startMatch() {
        human.resetWins();
        computer.resetWins();
        publicLog.clear();
        roundNumber = 0;
        matchWinner = null;
        startNextRound();
    }

    void startNextRound() {
        roundNumber++;
        roundWinner = null;
        human.resetForRound();
        computer.resetForRound();
        currentPlayer = roundNumber % 2 == 1 ? PlayerId.HUMAN : PlayerId.COMPUTER;
        phase = GamePhase.PLAYING;
    }

    void finishRound(PlayerId winner) {
        roundWinner = winner;
        Player winningPlayer = player(winner);
        winningPlayer.addWin();
        if (winningPlayer.getWins() == GameConfig.WINS_TO_MATCH) {
            matchWinner = winner;
            phase = GamePhase.MATCH_OVER;
        } else {
            phase = GamePhase.ROUND_OVER;
        }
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
