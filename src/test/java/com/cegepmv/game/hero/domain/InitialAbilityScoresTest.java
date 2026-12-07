package com.cegepmv.game.hero.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cegepmv.game.hero.domain.exception.InvalidAbilityScoreException;
import org.junit.jupiter.api.Test;

class InitialAbilityScoresTest {

    @Test
    void givenBoundaryValues_whenCreating_thenAreAccepted() {
        InitialAbilityScores scores = new InitialAbilityScores(3, 18, 3, 18, 3, 18);

        assertEquals(18, scores.dexterity());
    }

    @Test
    void givenScoreBelowThree_whenCreating_thenThrowsInvalidAbilityScore() {
        assertThrows(InvalidAbilityScoreException.class, () -> new InitialAbilityScores(2, 10, 10, 10, 10, 10));
    }

    @Test
    void givenScoreAboveEighteen_whenCreating_thenThrowsInvalidAbilityScore() {
        assertThrows(InvalidAbilityScoreException.class, () -> new InitialAbilityScores(10, 10, 10, 10, 10, 19));
    }
}
