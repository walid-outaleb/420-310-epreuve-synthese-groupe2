package com.cegepmv.game.hero.application;

public class HeroNotFoundException extends RuntimeException {
    public HeroNotFoundException() {
        super("Le héros est introuvable pour ce joueur.");
    }
}
