package com.team.buckshot.core;

import com.team.buckshot.api.BulletType;
import com.team.buckshot.api.ItemType;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

final class Player {
    private final Map<ItemType, Integer> items = new EnumMap<>(ItemType.class);
    private BulletType knownNextBullet;
    private boolean boosted;
    private int hp;
    private int wins;

    int getHp() {
        return hp;
    }

    int getWins() {
        return wins;
    }

    void resetForRound(Map<ItemType, Integer> inventory) {
        hp = GameConfig.MAX_HP;
        items.clear();
        items.putAll(inventory);
        boosted = false;
        clearKnownBullet();
    }

    Map<ItemType, Integer> getItems() {
        return items;
    }

    int getItemCount(ItemType type) {
        return items.getOrDefault(type, 0);
    }

    void useItem(ItemType type) {
        items.put(type, getItemCount(type) - 1);
    }

    Optional<BulletType> getKnownNextBullet() {
        return Optional.ofNullable(knownNextBullet);
    }

    void learnNextBullet(BulletType bullet) {
        knownNextBullet = bullet;
    }

    void clearKnownBullet() {
        knownNextBullet = null;
    }

    boolean isBoosted() {
        return boosted;
    }

    void setBoosted(boolean boosted) {
        this.boosted = boosted;
    }

    void heal() {
        hp = Math.min(GameConfig.MAX_HP, hp + GameConfig.MEDICINE_HEAL);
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
