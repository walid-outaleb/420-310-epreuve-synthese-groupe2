package com.cegepmv.game.hero.domain.exception;

public class InvalidAbilityScoreException extends HeroException {

    public InvalidAbilityScoreException() {
        super("INVALID_ABILITY_SCORE", "Chaque caractéristique doit être comprise entre 3 et 18.");
    }
}
