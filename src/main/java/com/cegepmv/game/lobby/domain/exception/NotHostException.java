package com.cegepmv.game.lobby.domain.exception;

public class NotHostException extends LobbyException {

    public NotHostException() {
        super("NOT_HOST", "Seul l'hôte du lobby peut lancer la partie.");
    }
}
