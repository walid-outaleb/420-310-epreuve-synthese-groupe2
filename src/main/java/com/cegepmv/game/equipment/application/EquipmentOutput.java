package com.cegepmv.game.equipment.application;

public record EquipmentOutput(
        String id,
        String name,
        String type,
        String damageDie,
        String ability,
        String category,
        Integer baseArmorClass,
        String healing) {}
