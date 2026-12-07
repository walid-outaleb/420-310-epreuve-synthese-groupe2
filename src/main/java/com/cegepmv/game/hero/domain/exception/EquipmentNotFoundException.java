package com.cegepmv.game.hero.domain.exception;

public class EquipmentNotFoundException extends HeroException {

    public EquipmentNotFoundException() {
        super("EQUIPMENT_NOT_FOUND", "L'équipement n'existe pas dans le catalogue.");
    }
}
