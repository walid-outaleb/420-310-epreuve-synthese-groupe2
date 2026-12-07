package com.cegepmv.game.equipment.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class DiceRollTest {

    @Test
    void givenDiceWithoutBonus_whenWritingNotation_thenShowsOnlyTheDice() {
        assertEquals("1d8", DiceRoll.of(1, 8).notation());
    }

    @Test
    void givenDiceWithBonus_whenWritingNotation_thenShowsTheBonus() {
        assertEquals("2d4 + 2", DiceRoll.of(2, 4, 2).notation());
    }

    @Test
    void givenHealingDice_whenAskingForRange_thenIsFourToTen() {
        DiceRoll healing = DiceRoll.of(2, 4, 2);

        assertEquals(4, healing.minimum());
        assertEquals(10, healing.maximum());
    }

    @Test
    void givenNoDice_whenCreating_thenIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> DiceRoll.of(0, 6));
    }

    @Test
    void givenDieWithOneSide_whenCreating_thenIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> DiceRoll.of(1, 1));
    }
}
