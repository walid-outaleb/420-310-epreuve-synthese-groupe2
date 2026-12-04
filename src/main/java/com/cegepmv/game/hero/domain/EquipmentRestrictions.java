package com.cegepmv.game.hero.domain;

import java.util.Objects;
import java.util.Set;

import com.cegepmv.game.hero.domain.StartingEquipment.Armor;
import com.cegepmv.game.hero.domain.StartingEquipment.Weapon;

public record EquipmentRestrictions(Set<Weapon> allowedWeapons, Set<Armor> allowedArmors) {
    public EquipmentRestrictions {
        allowedWeapons = Set.copyOf(allowedWeapons);
        allowedArmors = Set.copyOf(allowedArmors);
    }

    public void validate(StartingEquipment equipment) {
        Objects.requireNonNull(equipment, "L'équipement est requis.");
        if (!allowedWeapons.contains(equipment.weapon())) {
            throw new IllegalArgumentException("Cette arme n'est pas autorisée pour cette classe.");
        }
        if (!allowedArmors.contains(equipment.armor())) {
            throw new IllegalArgumentException("Cette armure n'est pas autorisée pour cette classe.");
        }
    }
}
