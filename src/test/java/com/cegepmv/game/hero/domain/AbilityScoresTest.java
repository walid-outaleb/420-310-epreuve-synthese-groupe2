package com.cegepmv.game.hero.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AbilityScoresTest {

    @Test
    void givenScoreOfSixteen_whenComputingModifier_thenIsPlusThree() {
        assertEquals(3, AbilityScores.modifier(16));
    }

    @Test
    void givenScoreOfNine_whenComputingModifier_thenIsMinusOne() {
        assertEquals(-1, AbilityScores.modifier(9));
    }

    @Test
    void givenScoreOfThree_whenComputingModifier_thenRoundsDownToMinusFour() {
        assertEquals(-4, AbilityScores.modifier(3));
    }

    @Test
    void givenScoreOfTen_whenComputingModifier_thenIsZero() {
        assertEquals(0, AbilityScores.modifier(10));
    }

    @Test
    void givenScoreAboveTwenty_whenCreatingScores_thenIsCappedAtTwenty() {
        assertEquals(20, new AbilityScores(21, 10, 10, 10, 10, 10).strength());
    }
}
