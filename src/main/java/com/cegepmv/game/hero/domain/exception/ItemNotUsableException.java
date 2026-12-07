package com.cegepmv.game.hero.domain.exception;

public class ItemNotUsableException extends HeroException {

    public ItemNotUsableException() {
        super("ITEM_NOT_USABLE", "Cet objet ne peut pas être utilisé.");
    }
}
