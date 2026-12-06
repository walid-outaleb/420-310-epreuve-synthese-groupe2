package com.cegepmv.game.lobby.domain.exception;

public class HeroInGameException extends LobbyException {

    public HeroInGameException() {
        super("HERO_IN_GAME", "Ce héros participe déjà à une partie en cours.");
    }
}
