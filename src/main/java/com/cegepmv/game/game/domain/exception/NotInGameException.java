package com.cegepmv.game.game.domain.exception;

public class NotInGameException extends GameException {

    public NotInGameException() {
        super("FORBIDDEN", "Le joueur n'a aucun héros dans cette partie.");
    }
}
