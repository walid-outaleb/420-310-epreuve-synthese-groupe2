package com.cegepmv.game.hero.domain.exception;

public class EquipmentNotAllowedException extends HeroException {

    public EquipmentNotAllowedException() {
        super("EQUIPMENT_NOT_ALLOWED", "Cet équipement n'est pas permis pour la classe du héros.");
    }
}
