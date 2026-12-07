package com.cegepmv.game.hero.domain;

public record AbilityScores(
        int strength, int dexterity, int constitution, int intelligence, int wisdom, int charisma) {

    private static final int MAXIMUM = 20;

    public AbilityScores {
        strength = capped(strength);
        dexterity = capped(dexterity);
        constitution = capped(constitution);
        intelligence = capped(intelligence);
        wisdom = capped(wisdom);
        charisma = capped(charisma);
    }

    public static int modifier(int score) {
        return Math.floorDiv(score - 10, 2);
    }

    private static int capped(int score) {
        return Math.min(score, MAXIMUM);
    }
}
