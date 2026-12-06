package com.cegepmv.game.game.domain;

import java.util.Objects;
import java.util.UUID;

public record GameId(String value) {

    public GameId {
        Objects.requireNonNull(value);
    }

    public static GameId generate() {
        return new GameId(UUID.randomUUID().toString());
    }
}
