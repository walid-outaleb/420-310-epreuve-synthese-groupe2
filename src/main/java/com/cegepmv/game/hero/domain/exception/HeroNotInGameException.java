package com.cegepmv.game.hero.domain.exception;

public class HeroNotInGameException extends HeroException {

    public HeroNotInGameException() {
        super("HERO_NOT_IN_GAME", "Le héros n'est dans aucune partie en cours.");
    }
}
