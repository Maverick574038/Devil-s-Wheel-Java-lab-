package com.team.buckshot.api;

/** 电脑策略接口。用当前电脑视角快照决定一个动作，动作由对局控制器执行。 */
@FunctionalInterface
public interface AiStrategy {
    GameAction decide(GameView view);
}
