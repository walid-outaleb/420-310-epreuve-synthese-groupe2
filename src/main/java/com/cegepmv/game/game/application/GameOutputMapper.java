package com.cegepmv.game.game.application;

import com.cegepmv.game.game.application.GameOutput.ParticipantOutput;
import com.cegepmv.game.game.domain.Game;
import com.cegepmv.game.game.domain.HeroGateway;
import com.cegepmv.game.game.domain.HeroGateway.HeroSnapshot;
import com.cegepmv.game.game.domain.Participant;

public class GameOutputMapper {

    private final HeroGateway heroGateway;

    public GameOutputMapper(HeroGateway heroGateway) {
        this.heroGateway = heroGateway;
    }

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
        HeroSnapshot hero = heroGateway.fetchHero(participant.heroId());
        return new ParticipantOutput(
                participant.heroId(),
                participant.name(),
                participant.playerId(),
                hero.level(),
                hero.currentHitPoints(),
                hero.maxHitPoints());
    }
}
