package com.cegepmv.game.lobby.application;

import java.util.List;

public record StartedLobbyOutput(String lobbyId, List<StartedMemberOutput> members) {

    public record StartedMemberOutput(String playerId, String heroId) {}
}
