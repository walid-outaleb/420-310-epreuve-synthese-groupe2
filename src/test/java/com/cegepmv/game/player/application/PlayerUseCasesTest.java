package com.cegepmv.game.player.application;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.player.FakePasswordHasher;
import com.cegepmv.game.player.domain.DuplicateEmailException;
import com.cegepmv.game.player.domain.DuplicatePseudonymException;
import com.cegepmv.game.player.domain.EmailAddress;
import com.cegepmv.game.player.domain.PasswordTooShortException;
import com.cegepmv.game.player.domain.Player;
import com.cegepmv.game.player.infrastructure.InMemoryPlayerRepository;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;

class PlayerUseCasesTest {
    private final FakePasswordHasher hasher = new FakePasswordHasher();
    private final InMemoryPlayerRepository repository = new InMemoryPlayerRepository();
    private final PlayerUseCases useCases = new PlayerUseCases(repository, hasher);

    @Test
    void createsPlayerWithHashedPasswordAndPersistsIt() {
        char[] password = "example-test-password".toCharArray();
        Player player = useCases.create("Walid_1", "Walid@example.test", password);
        assertEquals("Walid_1", player.pseudonym().value());
        assertEquals("Walid@example.test", player.email().value());
        assertEquals("fake-hash-1", player.passwordHash());
        assertEquals(1, hasher.calls());
        assertArrayEquals(new char[password.length], password);
        assertEquals(player, repository.findById(player.id()).orElseThrow());
        assertEquals(player, repository.findByEmail(new EmailAddress("walid@EXAMPLE.TEST")).orElseThrow());
        assertEquals(player.id(), useCases.find(player.id()).orElseThrow());
        assertFalse(player.toString().contains(player.passwordHash()));
    }

    @Test
    void createsDistinctIdentifiersForDistinctAccounts() {
        Player first = create("Ada", "ada@example.test");
        Player second = create("Lina", "lina@example.test");
        assertNotEquals(first.id(), second.id());
        assertTrue(useCases.find(UUID.randomUUID()).isEmpty());
    }

    @Test
    void refusesInvalidPseudonymBeforeHashing() {
        for (String pseudonym : new String[]{null, "", "ab", "a".repeat(21), "a b", "ab-", "abc!"}) {
            char[] password = "good-password".toCharArray();
            assertThrows(IllegalArgumentException.class, () -> useCases.create(pseudonym, "a@example.test", password));
            assertArrayEquals(new char[password.length], password);
        }
        assertEquals(0, hasher.calls());
    }

    @Test
    void acceptsPseudonymLengthLimitsAndUnicodeLetters() {
        assertEquals("Élo", create("E\u0301lo", "elo@example.test").pseudonym().value());
        assertEquals("a".repeat(20), create("a".repeat(20), "a@example.test").pseudonym().value());
    }

    @Test
    void refusesInvalidEmailBeforeHashing() {
        for (String email : new String[]{null, "", "no-at", "@example.test", "a@", "a@bad", "a b@example.test",
                "a..b@example.test", "a@-example.test", "a@example..test", "a@example.test ", "a@b@c.test"}) {
            assertThrows(IllegalArgumentException.class, () -> create("Ada", email));
        }
        assertEquals(0, hasher.calls());
    }

    @Test
    void passwordMustBePresentAndAtLeastEightCharacters() {
        assertThrows(IllegalArgumentException.class, () -> useCases.create("Ada", "ada@example.test", null));
        char[] shortPassword = "1234567".toCharArray();
        assertThrows(PasswordTooShortException.class, () -> useCases.create("Ada", "ada@example.test", shortPassword));
        assertArrayEquals(new char[shortPassword.length], shortPassword);
        assertEquals(0, hasher.calls());
        assertEquals("Ada", useCases.create("Ada", "ada@example.test", "12345678".toCharArray()).pseudonym().value());
    }

    @Test
    void rejectsCaseInsensitiveDuplicatePseudonymWithoutReservingEmail() {
        Player first = create("Ada", "ada@example.test");
        assertThrows(DuplicatePseudonymException.class, () -> create("ADA", "new@example.test"));
        assertEquals(first, repository.findById(first.id()).orElseThrow());
        assertTrue(repository.findByEmail(new EmailAddress("new@example.test")).isEmpty());
        assertEquals("Lina", create("Lina", "new@example.test").pseudonym().value());
    }

    @Test
    void rejectsCaseInsensitiveDuplicateEmailWithoutReservingPseudonym() {
        Player first = create("Ada", "Ada@example.test");
        assertThrows(DuplicateEmailException.class, () -> create("Lina", "ADA@EXAMPLE.TEST"));
        assertEquals(first, repository.findByEmail(new EmailAddress("ada@example.test")).orElseThrow());
        assertEquals("Lina", create("Lina", "lina@example.test").pseudonym().value());
    }

    @Test
    void concurrentAccountsCannotShareAnEmail() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> createAfter(start, "Ada"));
            var second = executor.submit(() -> createAfter(start, "Lina"));
            start.countDown();
            assertNotEquals(first.get(), second.get());
        }
    }

    private boolean createAfter(CountDownLatch start, String pseudonym) throws InterruptedException {
        start.await();
        try {
            create(pseudonym, "unique@example.test");
            return true;
        } catch (DuplicateEmailException exception) {
            return false;
        }
    }

    private Player create(String pseudonym, String email) {
        return useCases.create(pseudonym, email, "good-password".toCharArray());
    }
}
