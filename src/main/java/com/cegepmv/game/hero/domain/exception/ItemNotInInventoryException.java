package com.cegepmv.game.hero.domain.exception;

public class ItemNotInInventoryException extends HeroException {

    public ItemNotInInventoryException() {
        super("ITEM_NOT_IN_INVENTORY", "Cet objet n'est pas dans l'inventaire du héros.");
    }
}
