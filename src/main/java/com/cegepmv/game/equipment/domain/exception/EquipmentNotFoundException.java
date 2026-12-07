package com.cegepmv.game.equipment.domain.exception;

public class EquipmentNotFoundException extends RuntimeException {

    public static final String CODE = "EQUIPMENT_NOT_FOUND";

    public EquipmentNotFoundException() {
        super("L'équipement n'existe pas dans le catalogue.");
    }

    public String code() {
        return CODE;
    }
}
