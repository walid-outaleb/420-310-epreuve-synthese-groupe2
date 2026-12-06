package com.cegepmv.game.lobby.domain;

public record HeroId(String value) {

    public HeroId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Hero id is required");
        }
    }
}
