package com.cegepmv.game.hero.domain.exception;

public class DuplicateHeroNameException extends HeroException {

    public DuplicateHeroNameException() {
        super("HERO_NAME_TAKEN", "Ce nom de héros est déjà utilisé.");
    }
}
