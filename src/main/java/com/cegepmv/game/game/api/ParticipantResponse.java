package com.cegepmv.game.game.api;

import com.cegepmv.game.game.application.GameOutput.ParticipantOutput;

public final class ParticipantResponse {

    public final String id;
    public final String name;
    public final String playerId;
    public final int level;
    public final HitPointsResponse hitPoints;

    public ParticipantResponse(ParticipantOutput output) {
        this.id = output.id();
        this.name = output.name();
        this.playerId = output.playerId();
        this.level = output.level();
        this.hitPoints = new HitPointsResponse(output.currentHitPoints(), output.maxHitPoints());
    }
}
