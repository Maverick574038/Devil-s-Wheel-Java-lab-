package com.team.buckshot.api;

import java.time.Instant;
import java.util.Objects;

public final class MatchRecord {
    private final String matchId;
    private final Instant finishedAt;
    private final PlayerId winner;
    private final int humanWins;
    private final int computerWins;

    public MatchRecord(String matchId, Instant finishedAt, PlayerId winner, int humanWins, int computerWins) {
        this.matchId = Objects.requireNonNull(matchId, "matchId");
        this.finishedAt = Objects.requireNonNull(finishedAt, "finishedAt");
        this.winner = Objects.requireNonNull(winner, "winner");
        this.humanWins = humanWins;
        this.computerWins = computerWins;
    }

    public String getMatchId() {
        return matchId;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public PlayerId getWinner() {
        return winner;
    }

    public int getHumanWins() {
        return humanWins;
    }

    public int getComputerWins() {
        return computerWins;
    }
}
