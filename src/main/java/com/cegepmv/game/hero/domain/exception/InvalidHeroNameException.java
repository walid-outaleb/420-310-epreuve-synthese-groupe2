package com.cegepmv.game.hero.domain.exception;

public class InvalidHeroNameException extends HeroException {

    public InvalidHeroNameException() {
        super("INVALID_HERO_NAME", "Le nom doit contenir de 2 à 30 lettres ou espaces, sans espace au début ni à la fin.");
    }
}
