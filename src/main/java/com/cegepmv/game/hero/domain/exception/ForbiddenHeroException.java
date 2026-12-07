package com.cegepmv.game.hero.domain.exception;

public class ForbiddenHeroException extends HeroException {

    public ForbiddenHeroException() {
        super("FORBIDDEN", "Ce héros appartient à un autre joueur.");
    }
}
