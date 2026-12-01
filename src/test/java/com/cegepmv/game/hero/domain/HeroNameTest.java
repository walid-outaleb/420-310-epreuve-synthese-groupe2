package com.cegepmv.game.hero.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class HeroNameTest {
    @Test
    void acceptsNamesAtBothLengthLimits() {
        assertEquals("Al", new HeroName("Al").value());
        assertEquals("A".repeat(30), new HeroName("A".repeat(30)).value());
    }

    @Test
    void acceptsLettersIncludingAccentsAndInteriorSpaces() {
        assertEquals("Élan du Nord", new HeroName("E\u0301lan du Nord").value());
        assertEquals("Jean  Luc", new HeroName("Jean  Luc").value());
    }

    @Test
    void rejectsInvalidNames() {
        for (String invalid : new String[]{null, "", "A", "A".repeat(31), " A", "A ", "Foo2", "Foo-Bar", "Foo\tBar", "Foo\nBar"}) {
            assertThrows(IllegalArgumentException.class, () -> new HeroName(invalid));
        }
    }
}
