package com.cegepmv.game.lobby.domain;

import java.util.Objects;

public record SelectedHero(HeroId id, String name) {

    public SelectedHero {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
    }
}
