package com.cegepmv.game.lobby.domain.exception;

public class InvalidHeroSelectionException extends LobbyException {

    public InvalidHeroSelectionException() {
        super("INVALID_REQUEST", "Le champ heroId est requis.");
    }
}
