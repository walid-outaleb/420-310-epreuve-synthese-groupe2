package com.cegepmv.game.hero.api;

import com.cegepmv.game.hero.domain.AbilityScores;
import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.InitialHeroStatistics;
import java.util.Map;

public final class HeroResponse {
    public final String id;
    public final String playerId;
    public final String name;
    public final String species;
    public final String heroClass;
    public final Map<String, Integer> abilityScores;
    public final int level;
    public final int xp;
    public final int health;
    public final int maxHealth;
    public final int magic;
    public final int maxMagic;
    public final Map<String, String> equipment;

    private HeroResponse(Hero hero) {
        id = hero.id().toString();
        playerId = hero.playerId().toString();
        name = hero.name().value();
        species = hero.species().name();
        heroClass = hero.heroClass().name();
        AbilityScores scores = hero.abilityScores();
        abilityScores = Map.of("strength", scores.strength(), "dexterity", scores.dexterity(),
                "constitution", scores.constitution(), "intelligence", scores.intelligence(),
                "wisdom", scores.wisdom(), "charisma", scores.charisma());
        InitialHeroStatistics statistics = hero.statistics();
        level = statistics.level();
        xp = statistics.experience();
        health = statistics.health();
        maxHealth = statistics.maxHealth();
        magic = statistics.magic();
        maxMagic = statistics.maxMagic();
        equipment = Map.of("weapon", statistics.equipment().weapon().name(),
                "armor", statistics.equipment().armor().name());
    }

    public static HeroResponse from(Hero hero) {
        return new HeroResponse(hero);
    }
}
