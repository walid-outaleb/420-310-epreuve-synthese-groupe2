package com.cegepmv.game.hero.domain.exception;

public class HeroNotFoundException extends HeroException {

    public HeroNotFoundException() {
        super("HERO_NOT_FOUND", "Le héros n'existe pas.");
    }
}
