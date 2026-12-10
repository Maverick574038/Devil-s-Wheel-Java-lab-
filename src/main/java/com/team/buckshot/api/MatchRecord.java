package com.team.buckshot.api;

import java.time.Instant;
import java.util.Objects;

/** 整场结算时生成的不可变战绩。编号用于去重，时间以 UTC 时间点保存。 */
public final class MatchRecord {
    private final String matchId;
    private final Instant finishedAt;
    private final PlayerId winner;
    // 战绩列按真人、电脑的顺序保存双方最终胜局数。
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
