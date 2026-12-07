package com.cegepmv.game.hero.domain;

import java.util.ArrayList;
import java.util.List;

public final class Inventory {

    public static final int MAXIMUM_ITEMS = 10;

    private final List<ItemRef> items;

    public Inventory(List<ItemRef> items) {
        this.items = new ArrayList<>(items);
    }

    public List<ItemRef> items() {
        return List.copyOf(items);
    }

    public boolean contains(String itemId) {
        return items.stream().anyMatch(item -> item.id().equals(itemId));
    }
}
