package com.cegepmv.game.hero.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HeroClassRestrictionsTest {

    private static ItemRef weapon(String id) {
        return new ItemRef(id, id, ItemKind.WEAPON);
    }

    private static ItemRef armor(String id) {
        return new ItemRef(id, id, ItemKind.ARMOR);
    }

    @Test
    void givenWarrior_whenCheckingWeapons_thenAllowsFiveAndRefusesTheBow() {
        for (String id : new String[] {"longsword", "axe", "mace", "dagger", "staff"}) {
            assertTrue(HeroClass.WARRIOR.allowsWeapon(weapon(id)));
        }
        assertFalse(HeroClass.WARRIOR.allowsWeapon(weapon("bow")));
    }

    @Test
    void givenWarrior_whenCheckingArmors_thenAllowsLeatherAndChainMail() {
        assertTrue(HeroClass.WARRIOR.allowsArmor(armor("leather-armor")));
        assertTrue(HeroClass.WARRIOR.allowsArmor(armor("chain-mail")));
    }

    @Test
    void givenRanger_whenCheckingWeapons_thenAllowsBowDaggerLongswordOnly() {
        assertTrue(HeroClass.RANGER.allowsWeapon(weapon("bow")));
        assertTrue(HeroClass.RANGER.allowsWeapon(weapon("dagger")));
        assertTrue(HeroClass.RANGER.allowsWeapon(weapon("longsword")));
        assertFalse(HeroClass.RANGER.allowsWeapon(weapon("axe")));
        assertFalse(HeroClass.RANGER.allowsWeapon(weapon("mace")));
        assertFalse(HeroClass.RANGER.allowsWeapon(weapon("staff")));
    }

    @Test
    void givenRanger_whenCheckingArmors_thenAllowsLeatherOnly() {
        assertTrue(HeroClass.RANGER.allowsArmor(armor("leather-armor")));
        assertFalse(HeroClass.RANGER.allowsArmor(armor("chain-mail")));
    }

    @Test
    void givenAnArmorId_whenCheckingWeapons_thenIsRefusedWhateverItsId() {
        assertFalse(HeroClass.WARRIOR.allowsWeapon(armor("longsword")));
    }
}
