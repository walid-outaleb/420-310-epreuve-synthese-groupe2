package com.cegepmv.game.game.domain;

import java.util.Objects;

public record Participant(String heroId, String name, String playerId, int level, HitPoints hitPoints) {

    public Participant {
        Objects.requireNonNull(heroId);
        Objects.requireNonNull(name);
        Objects.requireNonNull(playerId);
        Objects.requireNonNull(hitPoints);
    }

    public boolean isPlayedBy(String candidatePlayerId) {
        return playerId.equals(candidatePlayerId);
    }
}
