package com.cegepmv.game.hero.application;

import java.util.List;

public record HeroOutput(
        String id,
        String playerId,
        String name,
        String species,
        String heroClass,
        int level,
        int experience,
        List<AbilityOutput> abilities,
        HitPointsOutput hitPoints,
        ItemOutput weapon,
        ItemOutput armor,
        List<ItemOutput> inventory) {

    public record AbilityOutput(String name, int score, int modifier) {}

    public record HitPointsOutput(int current, int max) {}

    public record ItemOutput(String id, String name) {}
}
