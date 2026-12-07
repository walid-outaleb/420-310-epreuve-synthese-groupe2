package com.cegepmv.game.hero.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HeroClassTest {

    @Test
    void givenWarriorWithSixteenConstitution_whenComputingHitPoints_thenIsFifteen() {
        assertEquals(15, HeroClass.WARRIOR.maxHitPointsAtLevelOne(new AbilityScores(10, 10, 16, 10, 10, 10)));
    }

    @Test
    void givenVeryLowConstitution_whenComputingHitPoints_thenIsNeverBelowOne() {
        assertEquals(1, HeroClass.RANGER.maxHitPointsAtLevelOne(new AbilityScores(10, 10, -20, 10, 10, 10)));
    }

    @Test
    void givenWarrior_whenAskingStartingEquipment_thenIsLongswordAndChainMail() {
        assertEquals("longsword", HeroClass.WARRIOR.startingWeaponId());
        assertEquals("chain-mail", HeroClass.WARRIOR.startingArmorId());
    }

    @Test
    void givenRanger_whenAskingStartingEquipment_thenIsBowAndLeatherArmor() {
        assertEquals("bow", HeroClass.RANGER.startingWeaponId());
        assertEquals("leather-armor", HeroClass.RANGER.startingArmorId());
    }
}
