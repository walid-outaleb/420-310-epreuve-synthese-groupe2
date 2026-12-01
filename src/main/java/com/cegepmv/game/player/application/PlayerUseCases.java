package com.cegepmv.game.player.application;

import com.cegepmv.game.player.domain.Player;
import com.cegepmv.game.player.domain.PlayerRepository;
import com.cegepmv.game.player.domain.EmailAddress;
import com.cegepmv.game.player.domain.PasswordHasher;
import com.cegepmv.game.player.domain.PasswordTooShortException;
import com.cegepmv.game.player.domain.Pseudonym;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

public class PlayerUseCases {
    private final PlayerRepository players;
    private final PasswordHasher passwords;

    public PlayerUseCases(PlayerRepository players, PasswordHasher passwords) {
        this.players = players;
        this.passwords = passwords;
    }

    public Player create(String pseudonym, String email, char[] password) {
        if (password == null) {
            throw new IllegalArgumentException("Le mot de passe est requis.");
        }
        try {
            Pseudonym validatedPseudonym = new Pseudonym(pseudonym);
            EmailAddress validatedEmail = new EmailAddress(email);
            if (Character.codePointCount(password, 0, password.length) < 8) {
                throw new PasswordTooShortException();
            }
            Player player = Player.create(validatedPseudonym, validatedEmail, passwords.hash(password));
            players.save(player);
            return player;
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    public Optional<UUID> find(UUID id) {
        return players.findById(id).map(Player::id);
    }
}
