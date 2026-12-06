package com.cegepmv.game.lobby.application;

import com.cegepmv.game.lobby.domain.Lobby;
import com.cegepmv.game.lobby.domain.LobbyId;
import com.cegepmv.game.lobby.domain.LobbyRepository;
import com.cegepmv.game.lobby.domain.PlayerId;

public class LeaveLobbyUseCase {

    private final LobbyRepository lobbyRepository;

    public LeaveLobbyUseCase(LobbyRepository lobbyRepository) {
        this.lobbyRepository = lobbyRepository;
    }

    public void execute(LeaveLobbyCommand command) {
        Lobby lobby = lobbyRepository.fetchById(new LobbyId(command.lobbyId()));
        lobby.leave(new PlayerId(command.playerId()));
        lobbyRepository.save(lobby);
    }
}
