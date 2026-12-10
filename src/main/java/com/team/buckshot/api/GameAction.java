package com.team.buckshot.api;

import java.util.Objects;
import java.util.Optional;

/** 真人或电脑提交的一次请求。射击带目标，使用道具带道具类型。 */
public final class GameAction {
    public enum Kind {
        SHOOT, USE_ITEM
    }

    private final Kind kind;
    private final Optional<Target> target;
    private final Optional<ItemType> item;

    // 由两个工厂方法建立合法的字段组合，调用者只传该动作所需的参数。
    private GameAction(Kind kind, Optional<Target> target, Optional<ItemType> item) {
        this.kind = kind;
        this.target = target;
        this.item = item;
    }

    public static GameAction shoot(Target target) {
        return new GameAction(Kind.SHOOT, Optional.of(target), Optional.empty());
    }

    public static GameAction useItem(ItemType item) {
        return new GameAction(Kind.USE_ITEM, Optional.empty(), Optional.of(item));
    }

    public Kind getKind() {
        return kind;
    }

    public Optional<Target> getTarget() {
        return target;
    }

    public Optional<ItemType> getItem() {
        return item;
    }

    // 按内容比较。同一个目标的射击，即使由两个不同对象表示，也能通过合法动作检查。
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof GameAction action)) {
            return false;
        }
        return kind == action.kind && target.equals(action.target) && item.equals(action.item);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kind, target, item);
    }
}
