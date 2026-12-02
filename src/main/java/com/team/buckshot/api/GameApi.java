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
}
