package com.cegepmv.game.hero.domain;

import com.cegepmv.game.hero.domain.exception.InvalidAbilityScoreException;

public record InitialAbilityScores(
        int strength, int dexterity, int constitution, int intelligence, int wisdom, int charisma) {

    private static final int MINIMUM = 3;
    private static final int MAXIMUM = 18;

    public InitialAbilityScores {
        validate(strength);
        validate(dexterity);
        validate(constitution);
        validate(intelligence);
        validate(wisdom);
        validate(charisma);
    }

    private static void validate(int score) {
        if (score < MINIMUM || score > MAXIMUM) {
            throw new InvalidAbilityScoreException();
        }
    }
}
