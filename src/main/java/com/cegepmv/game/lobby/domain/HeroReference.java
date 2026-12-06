package com.cegepmv.game.lobby.domain;

import java.util.Objects;

public record HeroReference(HeroId id, PlayerId ownerId, String name) {

    public HeroReference {
        Objects.requireNonNull(id);
        Objects.requireNonNull(ownerId);
        Objects.requireNonNull(name);
    }

    public boolean isOwnedBy(PlayerId playerId) {
        return ownerId.equals(playerId);
    }

    public SelectedHero asSelection() {
        return new SelectedHero(id, name);
    }
}
