package com.cegepmv.game.game.application;

import com.cegepmv.game.game.domain.Game;
import com.cegepmv.game.game.domain.GameFactory;
import com.cegepmv.game.game.domain.GameRepository;
import com.cegepmv.game.game.domain.HeroGateway;
import com.cegepmv.game.game.domain.HeroGateway.HeroSnapshot;
import com.cegepmv.game.game.domain.HitPoints;
import com.cegepmv.game.game.domain.LobbyGateway;
import com.cegepmv.game.game.domain.LobbyGateway.LobbyParticipant;
import com.cegepmv.game.game.domain.LobbyGateway.StartedLobby;
import com.cegepmv.game.game.domain.Participant;
import java.util.List;

public class StartGameUseCase {

    private final LobbyGateway lobbyGateway;
    private final HeroGateway heroGateway;
    private final GameFactory gameFactory;
    private final GameRepository gameRepository;
    private final GameOutputMapper outputMapper;

    public StartGameUseCase(
            LobbyGateway lobbyGateway,
            HeroGateway heroGateway,
            GameFactory gameFactory,
            GameRepository gameRepository,
            GameOutputMapper outputMapper) {
        this.lobbyGateway = lobbyGateway;
        this.heroGateway = heroGateway;
        this.gameFactory = gameFactory;
        this.gameRepository = gameRepository;
        this.outputMapper = outputMapper;
    }

    public GameOutput execute(StartGameCommand command) {
        StartedLobby lobby = lobbyGateway.startLobby(command.lobbyId(), command.requesterId());
        List<Participant> participants = lobby.participants().stream().map(this::toParticipant).toList();
        Game game = gameFactory.start(lobby.lobbyId(), participants);
        gameRepository.save(game);
        return outputMapper.toOutput(game);
    }

    private Participant toParticipant(LobbyParticipant lobbyParticipant) {
        HeroSnapshot hero = heroGateway.fetchHero(lobbyParticipant.heroId());
        return new Participant(
                lobbyParticipant.heroId(),
                hero.name(),
                lobbyParticipant.playerId(),
                hero.level(),
                HitPoints.full(hero.maxHitPoints()));
    }
}
