package com.cegepmv.game.hero.application;

public class PlayerNotFoundException extends RuntimeException {
    public PlayerNotFoundException() {
        super("Le joueur est introuvable.");
    }
}
