package com.cegepmv.game.game.domain.exception;

public class GameNotFoundException extends GameException {

    public GameNotFoundException() {
        super("GAME_NOT_FOUND", "La partie n'existe pas.");
    }
}
