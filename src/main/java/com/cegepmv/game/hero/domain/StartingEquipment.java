package com.cegepmv.game.hero.domain;

import java.util.Objects;

public record StartingEquipment(Weapon weapon, Armor armor) {
    public StartingEquipment {
        Objects.requireNonNull(weapon, "L'arme est requise.");
        Objects.requireNonNull(armor, "L'armure est requise (NONE si aucune).");
    }

    public enum Weapon {
        LONGSWORD, BOW, STAFF, MACE
    }

    public enum Armor {
        CHAIN_MAIL, LEATHER, NONE
    }
}
