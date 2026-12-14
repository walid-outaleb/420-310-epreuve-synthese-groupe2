package com.cegepmv.game.hero.domain;

import com.cegepmv.game.hero.domain.exception.InventoryFullException;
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

    public void add(ItemRef item) {
        if (items.size() >= MAXIMUM_ITEMS) {
            throw new InventoryFullException();
        }
        items.add(item);
    }

    public void removeOne(String itemId) {
        items.stream().filter(item -> item.id().equals(itemId)).findFirst().ifPresent(items::remove);
    }

    public boolean isFull() {
        return items.size() >= MAXIMUM_ITEMS;
    }

    public boolean contains(String itemId) {
        return items.stream().anyMatch(item -> item.id().equals(itemId));
    }
}
