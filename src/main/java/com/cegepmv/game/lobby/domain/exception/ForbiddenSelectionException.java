package com.cegepmv.game.lobby.domain.exception;

public class ForbiddenSelectionException extends LobbyException {

    public ForbiddenSelectionException(String message) {
        super("FORBIDDEN", message);
    }
}
