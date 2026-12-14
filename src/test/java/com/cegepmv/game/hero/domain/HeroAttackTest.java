package com.cegepmv.game.hero.domain;

import static com.cegepmv.game.hero.domain.HeroBuilder.aHero;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HeroAttackTest {

    private static final WeaponProfile LONGSWORD = new WeaponProfile(1, 8, AttackAbility.STRENGTH);
    private static final WeaponProfile BOW = new WeaponProfile(1, 8, AttackAbility.DEXTERITY);

    @Test
    void givenRollOf14AndStrengthModifierOf3_whenAttackingArmorClass14_thenHitsFor8() {
        Hero thorin = aHero().build();

        AttackResult result = thorin.attack(LONGSWORD, 14, new ScriptedDice(14, 5));

        assertEquals(14, result.roll());
        assertEquals(19, result.attackTotal());
        assertEquals(AttackOutcome.HIT, result.outcome());
        assertEquals(8, result.damage());
    }

    @Test
    void givenTotalEqualToArmorClass_whenAttacking_thenHits() {
        AttackResult result = aHero().build().attack(LONGSWORD, 14, new ScriptedDice(9, 1));

        assertEquals(14, result.attackTotal());
        assertEquals(AttackOutcome.HIT, result.outcome());
    }

    @Test
    void givenTotalBelowArmorClass_whenAttacking_thenMissesWithoutDamage() {
        AttackResult result = aHero().build().attack(LONGSWORD, 14, new ScriptedDice(8));

        assertEquals(AttackOutcome.MISS, result.outcome());
        assertEquals(0, result.damage());
    }

    @Test
    void givenNaturalOne_whenAttackingAnArmorClassOfOne_thenStillMisses() {
        ScriptedDice dice = new ScriptedDice(1);

        AttackResult result = aHero().build().attack(LONGSWORD, 1, dice);

        assertEquals(AttackOutcome.CRITICAL_MISS, result.outcome());
        assertEquals(0, result.damage());
        assertEquals(1, dice.requestCount());
    }

    @Test
    void givenNaturalTwenty_whenAttackingAHugeArmorClass_thenHitsAndDoublesTheDamageDice() {
        ScriptedDice dice = new ScriptedDice(20, 11);

        AttackResult result = aHero().build().attack(LONGSWORD, 99, dice);

        assertEquals(AttackOutcome.CRITICAL_HIT, result.outcome());
        assertEquals(14, result.damage());
        assertEquals(2, dice.requestedCount(1));
        assertEquals(8, dice.requestedSides(1));
    }

    @Test
    void givenNormalHit_whenAttacking_thenDamageDiceCountIsNotDoubled() {
        ScriptedDice dice = new ScriptedDice(15, 4);

        aHero().build().attack(LONGSWORD, 10, dice);

        assertEquals(1, dice.requestedCount(1));
    }

    @Test
    void givenDexterityWeapon_whenAttacking_thenUsesTheDexterityModifier() {
        Hero ranger = aHero().ofClass(HeroClass.RANGER).ofSpecies(Species.ELF).named("Eldrin").build();

        AttackResult result = ranger.attack(BOW, 1, new ScriptedDice(10, 3));

        assertEquals(10 + 2 + 2, result.attackTotal());
        assertEquals(3 + 2, result.damage());
    }

    @Test
    void givenFists_whenAttacking_thenRollsOneDieFourPlusStrengthModifier() {
        ScriptedDice dice = new ScriptedDice(15, 2);

        AttackResult result = aHero().build().attack(WeaponProfile.FISTS, 10, dice);

        assertEquals(4, dice.requestedSides(1));
        assertEquals(2 + 3, result.damage());
    }

    @Test
    void givenNegativeModifier_whenHitting_thenDamageNeverGoesBelowZero() {
        Hero weak =
                aHero().ofSpecies(Species.HUMAN).withScores(new InitialAbilityScores(3, 10, 10, 10, 10, 10)).build();

        AttackResult result = weak.attack(WeaponProfile.FISTS, 1, new ScriptedDice(15, 1));

        assertEquals(AttackOutcome.HIT, result.outcome());
        assertEquals(0, result.damage());
    }

    @Test
    void givenChainMail_whenComputingArmorClass_thenIsSixteenWhateverTheDexterity() {
        assertEquals(16, aHero().build().armorClass(new ArmorProfile(16, false)));
    }

    @Test
    void givenLeatherArmor_whenComputingArmorClass_thenAddsTheDexterityModifier() {
        assertEquals(12, aHero().build().armorClass(new ArmorProfile(11, true)));
    }

    @Test
    void givenNoArmor_whenComputingArmorClass_thenIsTenPlusDexterityModifier() {
        assertEquals(11, aHero().build().armorClass(ArmorProfile.NONE));
    }

    @Test
    void givenRoomInTheInventory_whenReceivingAnItem_thenItIsAddedAndAccepted() {
        Hero hero = aHero().build();

        assertTrue(hero.receiveItem(new ItemRef("healing-potion", "Potion de soin", ItemKind.POTION)));
        assertEquals(3, hero.inventory().size());
    }

    @Test
    void givenFullInventory_whenReceivingAnItem_thenItIsRefusedAndInventoryUnchanged() {
        Hero hero = aHero().build();
        ItemRef potion = new ItemRef("healing-potion", "Potion de soin", ItemKind.POTION);
        for (int count = 2; count < Inventory.MAXIMUM_ITEMS; count++) {
            hero.addToInventory(potion);
        }

        assertFalse(hero.receiveItem(potion));
        assertEquals(Inventory.MAXIMUM_ITEMS, hero.inventory().size());
    }

    @Test
    void givenWoundedHero_whenRecoveringAllHitPoints_thenIsFull() {
        Hero hero = aHero().build();
        hero.takeDamage(100);

        hero.recoverAllHitPoints();

        assertEquals(new HitPoints(15, 15), hero.hitPoints());
    }
}
