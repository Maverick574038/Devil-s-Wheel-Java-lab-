package com.team.buckshot.mechanics;

import com.team.buckshot.api.ActionResult;
import com.team.buckshot.api.ItemContext;
import com.team.buckshot.api.ItemType;
import com.team.buckshot.core.GameConfig;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/** 提供每小局的初始道具数量，并按当前状态判断使用条件。 */
public final class ItemService {
    // 每次刷新合法动作都会逐项校验。ActionResult 不可变，可复用同一组校验结果。
    private static final ActionResult ALLOWED = new ActionResult(true, "");
    private static final ActionResult NO_STOCK = new ActionResult(false, "该道具已用完。");
    private static final ActionResult NO_AMMO = new ActionResult(false, "弹仓为空。");
    private static final ActionResult FULL_HP = new ActionResult(false, "生命已满。");
    private static final ActionResult ALREADY_BOOSTED = new ActionResult(false, "增伤已经生效。");

    public Map<ItemType, Integer> createInitialInventory() {
        var inventory = new EnumMap<ItemType, Integer>(ItemType.class);
        for (ItemType type : ItemType.values()) {
            inventory.put(type, GameConfig.INITIAL_ITEMS_PER_TYPE);
        }
        return inventory;
    }

    /** 只负责校验。道具扣除、治疗和退弹等效果由控制器执行。 */
    public ActionResult validateUse(ItemType type, ItemContext context) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(context, "context");
        if (context.getItemCount() <= 0) {
            return NO_STOCK;
        }
        return switch (type) {
            case MAGNIFIER, EJECTOR -> context.getAmmoRemaining() > 0 ? ALLOWED : NO_AMMO;
            case MEDICINE -> context.getHp() < context.getMaxHp() ? ALLOWED : FULL_HP;
            case BOOSTER -> context.isDamageBoostActive() ? ALREADY_BOOSTED : ALLOWED;
        };
    }
}
