package com.cegepmv.game.hero.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AbilityScoresTest {
    @Test
    void appliesEachSpeciesAdjustments() {
        InitialAbilityScores initial = new InitialAbilityScores(10, 11, 12, 13, 14, 15);
        assertEquals(new AbilityScores(11, 12, 13, 14, 15, 16), Species.HUMAN.applyTo(initial));
        assertEquals(new AbilityScores(10, 13, 12, 14, 14, 15), Species.ELF.applyTo(initial));
        assertEquals(new AbilityScores(11, 11, 14, 13, 14, 15), Species.DWARF.applyTo(initial));
        assertEquals(new AbilityScores(12, 11, 13, 12, 14, 15), Species.ORC.applyTo(initial));
    }

    @Test
    void acceptsInitialBounds() {
        assertEquals(new InitialAbilityScores(3, 3, 3, 3, 3, 3), initial(3, 3, 3, 3, 3, 3));
        assertEquals(new InitialAbilityScores(18, 18, 18, 18, 18, 18), initial(18, 18, 18, 18, 18, 18));
    }

    @Test
    void rejectsValuesBelowThreeAndAboveEighteenForEveryAbility() {
        String[] names = {"Force", "Dextérité", "Constitution", "Intelligence", "Sagesse", "Charisme"};
        for (int index = 0; index < names.length; index++) {
            for (int invalid : new int[]{2, 19}) {
                int[] scores = {10, 10, 10, 10, 10, 10};
                scores[index] = invalid;
                IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                        () -> initial(scores));
                assertTrue(error.getMessage().contains(names[index]));
            }
        }
    }

    @Test
    void speciesAdjustmentsAtUpperBoundNeverExceedTwenty() {
        InitialAbilityScores maximum = initial(18, 18, 18, 18, 18, 18);
        assertEquals(new AbilityScores(19, 19, 19, 19, 19, 19), Species.HUMAN.applyTo(maximum));
        assertEquals(new AbilityScores(18, 20, 18, 19, 18, 18), Species.ELF.applyTo(maximum));
        assertEquals(new AbilityScores(19, 18, 20, 18, 18, 18), Species.DWARF.applyTo(maximum));
        assertEquals(new AbilityScores(20, 18, 19, 17, 18, 18), Species.ORC.applyTo(maximum));
    }

    @Test
    void rejectsAnyFinalAbilityAboveTwenty() {
        for (int index = 0; index < 6; index++) {
            int[] scores = {20, 20, 20, 20, 20, 20};
            scores[index] = 21;
            assertThrows(IllegalArgumentException.class,
                    () -> new AbilityScores(scores[0], scores[1], scores[2],
                            scores[3], scores[4], scores[5]));
        }
    }

    @Test
    void orcPenaltyIsAppliedEvenAtInitialMinimum() {
        assertEquals(new AbilityScores(5, 3, 4, 2, 3, 3),
                Species.ORC.applyTo(initial(3, 3, 3, 3, 3, 3)));
    }

    @Test
    void modifiersRoundDownIncludingNegativeOddDifferences() {
        int[] expected = {-4, -4, -3, -3, -2, -2, -1, -1, 0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 5};
        for (int value = 2; value <= 20; value++) {
            assertEquals(expected[value - 2], AbilityScores.modifier(value), "valeur " + value);
        }
    }

    private InitialAbilityScores initial(int... scores) {
        return new InitialAbilityScores(scores[0], scores[1], scores[2],
                scores[3], scores[4], scores[5]);
    }
}
