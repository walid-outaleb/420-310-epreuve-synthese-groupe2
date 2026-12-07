package com.cegepmv.game.hero.domain.exception;

public class InventoryFullException extends HeroException {

    public InventoryFullException() {
        super("INVENTORY_FULL", "L'inventaire contient déjà 10 objets.");
    }
}
