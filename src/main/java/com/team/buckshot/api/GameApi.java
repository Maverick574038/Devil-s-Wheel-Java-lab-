package com.team.buckshot.api;

import java.io.IOException;
import java.util.List;

/** Entry point for the human-facing game client. */
public interface GameApi {
    ActionResult startMatch();

    /** Returns the human player's current view. */
    GameView getView();

    ActionResult submit(GameAction action);

    /** Executes one action when it is the computer's turn. */
    ActionResult stepComputer();

    ActionResult nextRound();

    List<MatchRecord> loadHistory() throws IOException;

    /** Reports whether a completed match remains to be saved. */
    default boolean hasPendingSave() {
        return false;
    }

    /** Retries completed match records using their original IDs. */
    default ActionResult retrySave() {
        return new ActionResult(true, "没有待保存的战绩。");
    }
}
