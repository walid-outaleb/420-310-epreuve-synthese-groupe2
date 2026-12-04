package com.cegepmv.game.session.application;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.player.FakePasswordHasher;
import com.cegepmv.game.player.application.PlayerUseCases;
import com.cegepmv.game.player.domain.Player;
import com.cegepmv.game.player.infrastructure.InMemoryPlayerRepository;
import com.cegepmv.game.session.domain.InvalidCredentialsException;
import com.cegepmv.game.session.infrastructure.InMemorySessionRepository;
import org.junit.jupiter.api.Test;

class CreateSessionUseCaseTest {
    private final FakePasswordHasher passwords = new FakePasswordHasher();
    private final InMemoryPlayerRepository players = new InMemoryPlayerRepository();
    private final InMemorySessionRepository sessions = new InMemorySessionRepository();
    private final Player account = new PlayerUseCases(players, passwords)
            .create("Ada_1", "Ada@example.test", "example-password".toCharArray());
    private final CreateSessionUseCase create = new CreateSessionUseCase(players, passwords, sessions);

    @Test
    void connectsByEmailCaseInsensitivelyAndStoresSession() {
        char[] password = "example-password".toCharArray();
        SessionCredentials credentials = create.execute("ADA@EXAMPLE.TEST", password);
        assertEquals(account.id(), credentials.playerId());
        assertTrue(credentials.token().matches("[A-Za-z0-9_-]{43}"));
        assertEquals(account.id(), sessions.findPlayerId(credentials.token()).orElseThrow());
        assertFalse(credentials.toString().contains(credentials.token()));
        assertArrayEquals(new char[password.length], password);
        assertEquals(1, passwords.verificationCalls());
    }

    @Test
    void separateLoginsReturnDistinctTokens() {
        SessionCredentials first = create.execute("ada@example.test", "example-password".toCharArray());
        SessionCredentials second = create.execute("ada@example.test", "example-password".toCharArray());
        assertNotEquals(first.token(), second.token());
        assertEquals(first.playerId(), sessions.findPlayerId(first.token()).orElseThrow());
        assertEquals(second.playerId(), sessions.findPlayerId(second.token()).orElseThrow());
    }

    @Test
    void unknownEmailAndIncorrectPasswordHaveSameErrorAndBothVerifyHash() {
        char[] wrong = "incorrect-password".toCharArray();
        var invalid = assertThrows(InvalidCredentialsException.class, () -> create.execute("ada@example.test", wrong));
        var unknown = assertThrows(InvalidCredentialsException.class,
                () -> create.execute("unknown@example.test", "example-password".toCharArray()));
        assertEquals(invalid.getMessage(), unknown.getMessage());
        assertEquals(2, passwords.verificationCalls());
        assertArrayEquals(new char[wrong.length], wrong);
    }

    @Test
    void pseudonymIsNotAValidLoginAndMalformedEmailDoesNotDiscloseAccountExistence() {
        assertThrows(InvalidCredentialsException.class, () -> create.execute("Ada_1", "example-password".toCharArray()));
        assertEquals(1, passwords.verificationCalls());
    }

    @Test
    void missingFieldsAreInvalidRequest() {
        char[] password = "example-password".toCharArray();
        assertThrows(IllegalArgumentException.class, () -> create.execute(null, password));
        assertArrayEquals(new char[password.length], password);
        assertThrows(IllegalArgumentException.class, () -> create.execute("ada@example.test", null));
    }
}
