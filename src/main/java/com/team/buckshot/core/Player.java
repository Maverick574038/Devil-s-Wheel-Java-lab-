package com.team.buckshot.core;

final class Player {
    private int hp;
    private int wins;

    int getHp() {
        return hp;
    }

    int getWins() {
        return wins;
    }

    void resetForRound() {
        hp = GameConfig.MAX_HP;
    }

    void resetWins() {
        wins = 0;
    }

    void takeDamage(int damage) {
        hp = Math.max(0, hp - damage);
    }

    void addWin() {
        wins++;
    }
}
