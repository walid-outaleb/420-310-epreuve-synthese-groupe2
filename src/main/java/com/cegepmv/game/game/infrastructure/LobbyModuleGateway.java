package com.cegepmv.game.game.infrastructure;

import com.cegepmv.game.game.domain.LobbyGateway;
import com.cegepmv.game.lobby.application.StartLobbyCommand;
import com.cegepmv.game.lobby.application.StartLobbyUseCase;
import com.cegepmv.game.lobby.application.StartedLobbyOutput;

public class LobbyModuleGateway implements LobbyGateway {

    private final StartLobbyUseCase startLobbyUseCase;

    public LobbyModuleGateway(StartLobbyUseCase startLobbyUseCase) {
        this.startLobbyUseCase = startLobbyUseCase;
    }

    @Override
    public StartedLobby startLobby(String lobbyId, String requesterId) {
        StartedLobbyOutput output = startLobbyUseCase.execute(new StartLobbyCommand(lobbyId, requesterId));
        return new StartedLobby(
                output.lobbyId(),
                output.members().stream()
                        .map(member -> new LobbyParticipant(member.playerId(), member.heroId()))
                        .toList());
    }
}
