package com.cegepmv.game.equipment.api;

import com.cegepmv.game.equipment.application.EquipmentOutput;
import jakarta.json.Json;
import jakarta.json.JsonObject;

public final class EquipmentResponse {

    private EquipmentResponse() {}

    public static JsonObject from(EquipmentOutput equipment) {
        var response = Json.createObjectBuilder()
                .add("id", equipment.id())
                .add("name", equipment.name())
                .add("type", equipment.type());
        switch (equipment.type()) {
            case "WEAPON" -> response.add("damageDie", equipment.damageDie()).add("ability", equipment.ability());
            case "ARMOR" -> {
                response.add("category", equipment.category()).add("baseArmorClass", equipment.baseArmorClass());
                if (equipment.ability() == null) {
                    response.addNull("ability");
                } else {
                    response.add("ability", equipment.ability());
                }
            }
            case "POTION" -> response.add("healing", equipment.healing());
            default -> throw new IllegalArgumentException("Type d'équipement inconnu.");
        }
        return response.build();
    }
}
