package com.cegepmv.game.game.domain;

import java.util.Objects;

public record Participant(String heroId, String name, String playerId) {

    public Participant {
        Objects.requireNonNull(heroId);
        Objects.requireNonNull(name);
        Objects.requireNonNull(playerId);
    }

    public boolean isPlayedBy(String candidatePlayerId) {
        return playerId.equals(candidatePlayerId);
    }
}
