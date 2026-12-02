package com.team.buckshot.api;

import java.util.Objects;
import java.util.Optional;

public final class GameAction {
    public enum Kind {
        SHOOT, USE_ITEM
    }

    private final Kind kind;
    private final Optional<Target> target;
    private final Optional<ItemType> item;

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
