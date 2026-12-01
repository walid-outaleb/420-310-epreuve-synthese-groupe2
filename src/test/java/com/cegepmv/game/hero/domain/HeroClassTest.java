package com.cegepmv.game.hero.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;

import com.cegepmv.game.hero.domain.StartingEquipment.Armor;
import com.cegepmv.game.hero.domain.StartingEquipment.Weapon;

class HeroClassTest {
    @Test
    void warriorStartsWithTwelveHealthAndNoMagic() {
        assertStartingStatistics(HeroClass.WARRIOR, 12, 0, Weapon.LONGSWORD, Armor.CHAIN_MAIL);
    }

    @Test
    void rangerStartsWithTenHealthAndNoMagic() {
        assertStartingStatistics(HeroClass.RANGER, 10, 0, Weapon.BOW, Armor.LEATHER);
    }

    @Test
    void mageStartsWithSixHealthAndTenMagic() {
        assertStartingStatistics(HeroClass.MAGE, 6, 10, Weapon.STAFF, Armor.NONE);
    }

    @Test
    void clericStartsWithTenHealthAndEightMagic() {
        assertStartingStatistics(HeroClass.CLERIC, 10, 8, Weapon.MACE, Armor.CHAIN_MAIL);
    }

    @Test
    void appliesConstitutionModifierForEveryClass() {
        for (HeroClass heroClass : HeroClass.values()) {
            assertEquals(heroClass.baseHealth() - 4, heroClass.initialStatistics(scoresWithConstitution(3)).maxHealth());
            assertEquals(heroClass.baseHealth() - 1, heroClass.initialStatistics(scoresWithConstitution(9)).maxHealth());
            assertEquals(heroClass.baseHealth() + 5, heroClass.initialStatistics(scoresWithConstitution(20)).maxHealth());
        }
    }

    @Test
    void maximumHealthCannotFallBelowOne() {
        assertEquals(1, HeroClass.MAGE.initialStatistics(scoresWithConstitution(0)).maxHealth());
        assertEquals(1, HeroClass.MAGE.initialStatistics(scoresWithConstitution(-2)).maxHealth());
    }

    @Test
    void usesConstitutionAfterSpeciesAdjustment() {
        InitialAbilityScores initial = new InitialAbilityScores(10, 10, 16, 10, 10, 10);
        AbilityScores dwarf = Species.DWARF.applyTo(initial);
        assertEquals(16, HeroClass.WARRIOR.initialStatistics(dwarf).maxHealth());
    }

    @Test
    void everyClassAcceptsItsKnownStartingEquipment() {
        for (HeroClass heroClass : HeroClass.values()) {
            assertDoesNotThrow(() -> heroClass.equipmentRestrictions().validate(heroClass.startingEquipment()));
        }
    }

    @Test
    void rejectsWeaponsNotInTheConfirmedAllowlist() {
        for (HeroClass heroClass : HeroClass.values()) {
            for (Weapon weapon : Weapon.values()) {
                if (weapon != heroClass.startingEquipment().weapon()) {
                    StartingEquipment equipment = new StartingEquipment(weapon, heroClass.startingEquipment().armor());
                    assertThrows(IllegalArgumentException.class, () -> heroClass.equipmentRestrictions().validate(equipment));
                }
            }
        }
    }

    @Test
    void rejectsArmorsNotInTheConfirmedAllowlist() {
        for (HeroClass heroClass : HeroClass.values()) {
            for (Armor armor : Armor.values()) {
                if (armor != heroClass.startingEquipment().armor()) {
                    StartingEquipment equipment = new StartingEquipment(heroClass.startingEquipment().weapon(), armor);
                    assertThrows(IllegalArgumentException.class, () -> heroClass.equipmentRestrictions().validate(equipment));
                }
            }
        }
    }

    private void assertStartingStatistics(HeroClass heroClass, int health, int magic, Weapon weapon, Armor armor) {
        InitialHeroStatistics statistics = heroClass.initialStatistics(scoresWithConstitution(10));
        assertEquals(health, statistics.maxHealth());
        assertEquals(health, statistics.health());
        assertEquals(magic, statistics.maxMagic());
        assertEquals(magic, statistics.magic());
        assertEquals(1, statistics.level());
        assertEquals(0, statistics.experience());
        assertEquals(new StartingEquipment(weapon, armor), statistics.equipment());
    }

    private AbilityScores scoresWithConstitution(int constitution) {
        return new AbilityScores(10, 10, constitution, 10, 10, 10);
    }
}
