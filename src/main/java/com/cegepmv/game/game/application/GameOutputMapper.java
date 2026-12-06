package com.cegepmv.game.game.application;

import com.cegepmv.game.game.application.GameOutput.ParticipantOutput;
import com.cegepmv.game.game.domain.Game;
import com.cegepmv.game.game.domain.Participant;

public class GameOutputMapper {

    public GameOutput toOutput(Game game) {
        return new GameOutput(
                game.id().value(),
                game.lobbyId(),
                game.mode().name(),
                game.state().name(),
                game.winnerHeroId(),
                game.participants().stream().map(this::toOutput).toList());
    }

    private ParticipantOutput toOutput(Participant participant) {
        return new ParticipantOutput(
                participant.heroId(),
                participant.name(),
                participant.playerId(),
                participant.level(),
                participant.hitPoints().current(),
                participant.hitPoints().max());
    }
}
