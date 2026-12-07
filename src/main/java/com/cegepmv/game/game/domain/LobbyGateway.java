package com.cegepmv.game.game.domain;

import java.util.List;

public interface LobbyGateway {

    StartedLobby startLobby(String lobbyId, String requesterId);

    void closeLobby(String lobbyId);

    record StartedLobby(String lobbyId, List<LobbyParticipant> participants) {}

    record LobbyParticipant(String playerId, String heroId) {}
}
