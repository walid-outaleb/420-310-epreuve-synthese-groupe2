package com.cegepmv.game.lobby.domain.exception;

public class HeroNotFoundException extends LobbyException {

    public HeroNotFoundException() {
        super("HERO_NOT_FOUND", "Le héros n'existe pas.");
    }
}
