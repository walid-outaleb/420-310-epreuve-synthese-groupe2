package com.cegepmv.game.equipment.domain;

import java.util.Objects;

public record Potion(EquipmentId id, String name, DiceRoll healing) implements Equipment {

    public Potion {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(healing);
    }

    @Override
    public EquipmentType type() {
        return EquipmentType.POTION;
    }
}
