package com.cegepmv.game.game.application;

import java.util.List;

public record GameOutput(
        String id,
        String lobbyId,
        String mode,
        String state,
        String winnerHeroId,
        List<ParticipantOutput> heroes) {

    public record ParticipantOutput(
            String id, String name, String playerId, int level, int currentHitPoints, int maxHitPoints) {}
}
