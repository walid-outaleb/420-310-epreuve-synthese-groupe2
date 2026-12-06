package com.cegepmv.game.lobby.domain;

import java.util.Objects;

public record Member(PlayerId playerId, Pseudonym pseudonym, SelectedHero hero) {

    public Member {
        Objects.requireNonNull(playerId);
        Objects.requireNonNull(pseudonym);
    }

    public Member(PlayerId playerId, Pseudonym pseudonym) {
        this(playerId, pseudonym, null);
    }

    public Member selecting(SelectedHero hero) {
        return new Member(playerId, pseudonym, Objects.requireNonNull(hero));
    }

    public boolean hasSelectedHero() {
        return hero != null;
    }

    public boolean hasSelected(HeroId heroId) {
        return hero != null && hero.id().equals(heroId);
    }
}
