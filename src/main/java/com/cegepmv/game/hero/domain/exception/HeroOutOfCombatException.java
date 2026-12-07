package com.cegepmv.game.hero.domain.exception;

public class HeroOutOfCombatException extends HeroException {

    public HeroOutOfCombatException() {
        super("HERO_OUT_OF_COMBAT", "Le héros est hors de combat.");
    }
}
