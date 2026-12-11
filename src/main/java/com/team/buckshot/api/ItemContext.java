package com.team.buckshot.api;

/** 校验某个道具的一次使用所需的只读参数。itemCount 是当前所选道具的数量。 */
public final class ItemContext {
    private final int hp;
    private final int maxHp;
    private final int itemCount;
    private final int ammoRemaining;
    private final boolean damageBoostActive;

    public ItemContext(int hp, int maxHp, int itemCount, int ammoRemaining, boolean damageBoostActive) {
        this.hp = hp;
        this.maxHp = maxHp;
        this.itemCount = itemCount;
        this.ammoRemaining = ammoRemaining;
        this.damageBoostActive = damageBoostActive;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getItemCount() {
        return itemCount;
    }

    public int getAmmoRemaining() {
        return ammoRemaining;
    }

    public boolean isDamageBoostActive() {
        return damageBoostActive;
    }
}
