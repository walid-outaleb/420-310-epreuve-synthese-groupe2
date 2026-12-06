package com.cegepmv.game.lobby.application;

import com.cegepmv.game.lobby.application.StartedLobbyOutput.StartedMemberOutput;
import com.cegepmv.game.lobby.domain.Lobby;
import com.cegepmv.game.lobby.domain.LobbyId;
import com.cegepmv.game.lobby.domain.LobbyRepository;
import com.cegepmv.game.lobby.domain.PlayerId;

public class StartLobbyUseCase {

    private final LobbyRepository lobbyRepository;

    public StartLobbyUseCase(LobbyRepository lobbyRepository) {
        this.lobbyRepository = lobbyRepository;
    }

    public StartedLobbyOutput execute(StartLobbyCommand command) {
        Lobby lobby = lobbyRepository.fetchById(new LobbyId(command.lobbyId()));
        lobby.start(new PlayerId(command.requesterId()));
        lobbyRepository.save(lobby);
        return new StartedLobbyOutput(
                lobby.id().value(),
                lobby.members().stream()
                        .map(member -> new StartedMemberOutput(member.playerId().value(), member.hero().id().value()))
                        .toList());
    }
}
