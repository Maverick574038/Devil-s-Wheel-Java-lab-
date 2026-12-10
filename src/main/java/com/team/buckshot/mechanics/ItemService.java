package com.team.buckshot.mechanics;

import com.team.buckshot.api.ActionResult;
import com.team.buckshot.api.ItemContext;
import com.team.buckshot.api.ItemType;
import com.team.buckshot.core.GameConfig;

import java.util.EnumMap;
import java.util.Map;

public final class ItemService {
    private static final ActionResult ALLOWED = new ActionResult(true, "");

    public Map<ItemType, Integer> createInitialInventory() {
        var inventory = new EnumMap<ItemType, Integer>(ItemType.class);
        for (ItemType type : ItemType.values()) {
            inventory.put(type, GameConfig.INITIAL_ITEMS_PER_TYPE);
        }
        return inventory;
    }

    public ActionResult validateUse(ItemType type, ItemContext context) {
        if (context.getItemCount() <= 0) {
            return new ActionResult(false, "该道具已用完。");
        }
        return switch (type) {
            case MAGNIFIER, EJECTOR -> context.getAmmoRemaining() > 0
                    ? ALLOWED : new ActionResult(false, "弹仓为空。");
            case MEDICINE -> context.getHp() < context.getMaxHp()
                    ? ALLOWED : new ActionResult(false, "生命已满。");
            case BOOSTER -> context.isDamageBoostActive()
                    ? new ActionResult(false, "增伤已经生效。") : ALLOWED;
        };
    }
}
