package com.cegepmv.game.player.infrastructure;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class Argon2idPasswordHasherTest {
    private final Argon2idPasswordHasher hasher = new Argon2idPasswordHasher();

    @Test
    void encodesArgon2idAndVerifiesCorrectPasswordOnly() {
        String encoded = hasher.hash("example-test-password".toCharArray());
        assertTrue(encoded.startsWith("$argon2id$"));
        assertFalse(encoded.contains("example-test-password"));
        assertTrue(hasher.matches("example-test-password".toCharArray(), encoded));
        assertFalse(hasher.matches("wrong-test-password".toCharArray(), encoded));
    }

    @Test
    void eachHashUsesADifferentSalt() {
        String first = hasher.hash("example-test-password".toCharArray());
        String second = hasher.hash("example-test-password".toCharArray());
        assertNotEquals(first, second);
        assertTrue(hasher.matches("example-test-password".toCharArray(), first));
        assertTrue(hasher.matches("example-test-password".toCharArray(), second));
    }
}
