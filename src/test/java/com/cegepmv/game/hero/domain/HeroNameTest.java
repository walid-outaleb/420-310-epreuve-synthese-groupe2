package com.cegepmv.game.hero.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cegepmv.game.hero.domain.exception.InvalidHeroNameException;
import org.junit.jupiter.api.Test;

class HeroNameTest {

    @Test
    void givenNameWithSpace_whenCreating_thenIsAccepted() {
        assertEquals("Jean Pierre", new HeroName("Jean Pierre").value());
    }

    @Test
    void givenAccentedName_whenCreating_thenIsAccepted() {
        assertEquals("Éowyn", new HeroName("Éowyn").value());
    }

    @Test
    void givenNameOfTwoLetters_whenCreating_thenIsAccepted() {
        assertEquals("Al", new HeroName("Al").value());
    }

    @Test
    void givenNameOfThirtyLetters_whenCreating_thenIsAccepted() {
        assertEquals(30, new HeroName("a".repeat(30)).value().length());
    }

    @Test
    void givenNameWithDigits_whenCreating_thenThrowsInvalidName() {
        assertThrows(InvalidHeroNameException.class, () -> new HeroName("Mage123"));
    }

    @Test
    void givenNameWithPunctuation_whenCreating_thenThrowsInvalidName() {
        assertThrows(InvalidHeroNameException.class, () -> new HeroName("Thorin!"));
    }

    @Test
    void givenNameOfOneLetter_whenCreating_thenThrowsInvalidName() {
        assertThrows(InvalidHeroNameException.class, () -> new HeroName("A"));
    }

    @Test
    void givenNameOfThirtyOneLetters_whenCreating_thenThrowsInvalidName() {
        assertThrows(InvalidHeroNameException.class, () -> new HeroName("a".repeat(31)));
    }

    @Test
    void givenLeadingSpace_whenCreating_thenThrowsInvalidName() {
        assertThrows(InvalidHeroNameException.class, () -> new HeroName(" Thorin"));
    }

    @Test
    void givenTrailingSpace_whenCreating_thenThrowsInvalidName() {
        assertThrows(InvalidHeroNameException.class, () -> new HeroName("Thorin "));
    }

    @Test
    void givenNullName_whenCreating_thenThrowsInvalidName() {
        assertThrows(InvalidHeroNameException.class, () -> new HeroName(null));
    }

    @Test
    void givenTwoNamesDifferingByCase_whenComparingCanonicalForms_thenAreEqual() {
        assertEquals(new HeroName("Thorin").canonical(), new HeroName("thorin").canonical());
    }
}
