package com.cegepmv.game.hero.domain;

import java.util.Objects;
import java.util.Set;

import com.cegepmv.game.hero.domain.StartingEquipment.Armor;
import com.cegepmv.game.hero.domain.StartingEquipment.Weapon;

public enum HeroClass {
    WARRIOR(12, 0, Weapon.LONGSWORD, Armor.CHAIN_MAIL),
    RANGER(10, 0, Weapon.BOW, Armor.LEATHER),
    MAGE(6, 10, Weapon.STAFF, Armor.NONE),
    CLERIC(10, 8, Weapon.MACE, Armor.CHAIN_MAIL);

    private final int baseHealth;
    private final int maxMagic;
    private final StartingEquipment startingEquipment;
    private final EquipmentRestrictions equipmentRestrictions;

    HeroClass(int baseHealth, int maxMagic, Weapon weapon, Armor armor) {
        this.baseHealth = baseHealth;
        this.maxMagic = maxMagic;
        this.startingEquipment = new StartingEquipment(weapon, armor);
        this.equipmentRestrictions = new EquipmentRestrictions(Set.of(weapon), Set.of(armor));
    }

    public int baseHealth() {
        return baseHealth;
    }

    public int maxMagic() {
        return maxMagic;
    }

    public StartingEquipment startingEquipment() {
        return startingEquipment;
    }

    public EquipmentRestrictions equipmentRestrictions() {
        return equipmentRestrictions;
    }

    public InitialHeroStatistics initialStatistics(AbilityScores scores) {
        Objects.requireNonNull(scores, "Les caractéristiques du héros sont requises.");
        int maxHealth = Math.max(1, baseHealth + AbilityScores.modifier(scores.constitution()));
        equipmentRestrictions.validate(startingEquipment);
        return new InitialHeroStatistics(maxHealth, maxMagic, startingEquipment);
    }
}
