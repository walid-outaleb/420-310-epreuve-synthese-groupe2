package com.cegepmv.game.game.api;

import com.cegepmv.game.game.application.GameOutput;
import jakarta.json.bind.annotation.JsonbNillable;
import java.util.List;

public final class GameResponse {

    public final String id;
    public final String lobbyId;
    public final String mode;
    public final String state;

    @JsonbNillable
    public final String winnerHeroId;

    public final List<ParticipantResponse> heroes;

    private GameResponse(GameOutput output) {
        this.id = output.id();
        this.lobbyId = output.lobbyId();
        this.mode = output.mode();
        this.state = output.state();
        this.winnerHeroId = output.winnerHeroId();
        this.heroes = output.heroes().stream().map(ParticipantResponse::new).toList();
    }

    public static GameResponse from(GameOutput output) {
        return new GameResponse(output);
    }
}
