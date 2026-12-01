package com.cegepmv.game.player.domain;

import java.util.Objects;
import java.util.UUID;

public record Player(UUID id, Pseudonym pseudonym, EmailAddress email, String passwordHash) {
    public Player {
        Objects.requireNonNull(id);
        Objects.requireNonNull(pseudonym);
        Objects.requireNonNull(email);
        Objects.requireNonNull(passwordHash);
        if (passwordHash.isBlank()) {
            throw new IllegalArgumentException("Le mot de passe haché est requis.");
        }
    }

    public static Player create(Pseudonym pseudonym, EmailAddress email, String passwordHash) {
        return new Player(UUID.randomUUID(), pseudonym, email, passwordHash);
    }

    @Override
    public String toString() {
        return "Player[id=" + id + "]";
    }
}
