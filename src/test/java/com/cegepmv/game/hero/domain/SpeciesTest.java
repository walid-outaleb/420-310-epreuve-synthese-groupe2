package com.cegepmv.game.hero.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SpeciesTest {

    private static final InitialAbilityScores TEN = new InitialAbilityScores(10, 10, 10, 10, 10, 10);

    @Test
    void givenDwarf_whenApplyingBonuses_thenAddsOneStrengthAndTwoConstitution() {
        AbilityScores scores = Species.DWARF.applyTo(new InitialAbilityScores(15, 12, 14, 8, 10, 10));

        assertEquals(16, scores.strength());
        assertEquals(16, scores.constitution());
        assertEquals(12, scores.dexterity());
    }

    @Test
    void givenHuman_whenApplyingBonuses_thenAddsOneToEverything() {
        assertEquals(new AbilityScores(11, 11, 11, 11, 11, 11), Species.HUMAN.applyTo(TEN));
    }

    @Test
    void givenElf_whenApplyingBonuses_thenAddsTwoDexterityAndOneIntelligence() {
        assertEquals(new AbilityScores(10, 12, 10, 11, 10, 10), Species.ELF.applyTo(TEN));
    }

    @Test
    void givenOrcWithLowIntelligence_whenApplyingPenalty_thenIntelligenceCanDropToTwo() {
        AbilityScores scores = Species.ORC.applyTo(new InitialAbilityScores(10, 10, 10, 3, 10, 10));

        assertEquals(2, scores.intelligence());
        assertEquals(12, scores.strength());
    }
}
