package com.cegepmv.game.equipment.domain;

import java.util.Objects;
import java.util.Optional;

public record Armor(
        EquipmentId id, String name, ArmorCategory category, int baseArmorClass, Optional<Ability> ability)
        implements Equipment {

    public Armor {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(category);
        Objects.requireNonNull(ability);
    }

    @Override
    public EquipmentType type() {
        return EquipmentType.ARMOR;
    }
}
