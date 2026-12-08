package com.cegepmv.game.lobby.application;

import com.cegepmv.game.lobby.domain.Lobby;
import com.cegepmv.game.lobby.domain.LobbyId;
import com.cegepmv.game.lobby.domain.LobbyRepository;

public class CloseLobbyUseCase {

    private final LobbyRepository lobbyRepository;

    public CloseLobbyUseCase(LobbyRepository lobbyRepository) {
        this.lobbyRepository = lobbyRepository;
    }

    public void execute(String lobbyId) {
        Lobby lobby = lobbyRepository.fetchById(new LobbyId(lobbyId));
        lobby.close();
        lobbyRepository.save(lobby);
    }
}
