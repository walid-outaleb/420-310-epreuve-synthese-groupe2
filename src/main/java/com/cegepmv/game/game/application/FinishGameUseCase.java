package com.cegepmv.game.game.application;

import com.cegepmv.game.game.domain.Game;
import com.cegepmv.game.game.domain.GameId;
import com.cegepmv.game.game.domain.GameRepository;
import com.cegepmv.game.game.domain.LobbyGateway;

public class FinishGameUseCase {

    private final GameRepository gameRepository;
    private final LobbyGateway lobbyGateway;

    public FinishGameUseCase(GameRepository gameRepository, LobbyGateway lobbyGateway) {
        this.gameRepository = gameRepository;
        this.lobbyGateway = lobbyGateway;
    }

    public void execute(FinishGameCommand command) {
        Game game = gameRepository.fetchById(new GameId(command.gameId()));
        gameRepository.save(game.finish(command.winnerHeroId()));
        lobbyGateway.closeLobby(game.lobbyId());
    }
}
