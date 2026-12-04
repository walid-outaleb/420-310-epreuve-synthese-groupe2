package com.cegepmv.game.hero.domain;

import java.util.Objects;
import java.util.UUID;

public record Hero(UUID id, UUID playerId, HeroName name, Species species,
                   HeroClass heroClass, AbilityScores abilityScores, InitialHeroStatistics statistics) {
    public Hero {
        Objects.requireNonNull(id);
        Objects.requireNonNull(playerId);
        Objects.requireNonNull(name);
        Objects.requireNonNull(species);
        Objects.requireNonNull(heroClass);
        Objects.requireNonNull(abilityScores);
        Objects.requireNonNull(statistics);
    }

    public static Hero create(UUID playerId, String name, Species species, HeroClass heroClass,
                              InitialAbilityScores initialScores) {
        HeroName heroName = new HeroName(name);
        AbilityScores scores = species.applyTo(initialScores);
        return new Hero(UUID.randomUUID(), playerId, heroName, species, heroClass,
                scores, heroClass.initialStatistics(scores));
    }
}
