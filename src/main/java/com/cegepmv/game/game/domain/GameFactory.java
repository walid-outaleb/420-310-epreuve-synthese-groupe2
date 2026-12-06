package com.cegepmv.game.game.domain;

import java.util.List;

public class GameFactory {

    public Game start(String lobbyId, List<Participant> participants) {
        return new Game(GameId.generate(), lobbyId, GameMode.FREE_FOR_ALL, GameState.IN_PROGRESS, null, participants);
    }
}
