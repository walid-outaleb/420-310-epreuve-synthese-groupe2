package com.cegepmv.game.lobby.domain.exception;

public class NotEnoughPlayersException extends LobbyException {

    public NotEnoughPlayersException() {
        super("NOT_ENOUGH_PLAYERS", "Il manque des joueurs : une partie se lance à partir de deux joueurs.");
    }
}
