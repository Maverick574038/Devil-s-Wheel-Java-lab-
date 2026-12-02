package com.team.buckshot.api;

/** Chooses one action using the computer player's view. */
@FunctionalInterface
public interface AiStrategy {
    GameAction decide(GameView view);
}
