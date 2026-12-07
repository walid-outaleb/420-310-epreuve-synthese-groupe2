package com.cegepmv.game.equipment.domain;

import java.util.Objects;

public record Weapon(EquipmentId id, String name, DiceRoll damage, Ability ability) implements Equipment {

    public Weapon {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(damage);
        Objects.requireNonNull(ability);
    }

    @Override
    public EquipmentType type() {
        return EquipmentType.WEAPON;
    }
}
