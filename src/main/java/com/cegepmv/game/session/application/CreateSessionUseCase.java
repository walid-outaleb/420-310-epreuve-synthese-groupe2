package com.cegepmv.game.session.application;

import com.cegepmv.game.player.domain.EmailAddress;
import com.cegepmv.game.player.domain.PasswordHasher;
import com.cegepmv.game.player.domain.Player;
import com.cegepmv.game.player.domain.PlayerRepository;
import com.cegepmv.game.session.domain.InvalidCredentialsException;
import com.cegepmv.game.session.domain.SessionRepository;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

public class CreateSessionUseCase {
    private final PlayerRepository players;
    private final PasswordHasher passwords;
    private final SessionRepository sessions;
    private final String dummyHash;

    public CreateSessionUseCase(PlayerRepository players, PasswordHasher passwords, SessionRepository sessions) {
        this.players = players;
        this.passwords = passwords;
        this.sessions = sessions;
        char[] dummyPassword = UUID.randomUUID().toString().toCharArray();
        try {
            this.dummyHash = passwords.hash(dummyPassword);
        } finally {
            Arrays.fill(dummyPassword, '\0');
        }
    }

    public SessionCredentials execute(String email, char[] password) {
        if (password == null) {
            throw new IllegalArgumentException("Le mot de passe est requis.");
        }
        try {
            if (email == null) {
                throw new IllegalArgumentException("Le courriel est requis.");
            }
            Optional<Player> player = findPlayer(email);
            boolean verified = passwords.matches(password, player.map(Player::passwordHash).orElse(dummyHash));
            if (player.isEmpty() || !verified) {
                throw new InvalidCredentialsException();
            }
            UUID playerId = player.orElseThrow().id();
            return new SessionCredentials(playerId, sessions.create(playerId));
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private Optional<Player> findPlayer(String email) {
        try {
            return players.findByEmail(new EmailAddress(email));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }
}
