package com.team.buckshot.core;

/** Shared rule values used by the core and mechanics modules. */
public final class GameConfig {
    public static final int MAX_HP = 3;
    public static final int LIVE_DAMAGE = 1;
    public static final int BOOSTED_LIVE_DAMAGE = 2;
    public static final int BLANK_DAMAGE = 0;
    public static final int MIN_AMMO = 2;
    public static final int MAX_AMMO = 8;
    public static final int INITIAL_ITEMS_PER_TYPE = 1;
    public static final int MEDICINE_HEAL = 1;
    public static final int WINS_TO_MATCH = 2;
    public static final int MAX_ROUNDS = 2 * WINS_TO_MATCH - 1;

    private GameConfig() {
    }
}
