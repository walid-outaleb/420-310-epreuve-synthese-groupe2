package com.cegepmv.game.hero.domain;

public class DuplicateHeroNameException extends RuntimeException {
    public DuplicateHeroNameException() {
        super("Ce nom de héros est déjà utilisé.");
    }
}
