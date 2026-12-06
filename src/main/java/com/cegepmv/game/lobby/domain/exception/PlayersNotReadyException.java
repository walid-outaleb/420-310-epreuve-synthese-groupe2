package com.cegepmv.game.lobby.domain.exception;

public class PlayersNotReadyException extends LobbyException {

    public PlayersNotReadyException() {
        super("PLAYERS_NOT_READY", "Chaque membre du lobby doit avoir sélectionné un héros.");
    }
}
