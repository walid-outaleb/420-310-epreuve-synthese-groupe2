package com.cegepmv.game.game;

import com.cegepmv.game.game.api.GameExceptionMapper;
import com.cegepmv.game.game.api.GameResource;
import com.cegepmv.game.game.api.LobbyGameResource;
import com.cegepmv.game.game.application.GameOutputMapper;
import com.cegepmv.game.game.application.GetGameUseCase;
import com.cegepmv.game.game.application.StartGameUseCase;
import com.cegepmv.game.game.domain.GameFactory;
import com.cegepmv.game.game.domain.GameRepository;
import com.cegepmv.game.game.domain.HeroGateway;
import com.cegepmv.game.game.domain.LobbyGateway;
import com.cegepmv.game.game.infrastructure.InMemoryGameRepository;
import org.glassfish.jersey.server.ResourceConfig;

public class GameInstaller {

    private final LobbyGateway lobbyGateway;
    private final HeroGateway heroGateway;
    private final GameRepository gameRepository;

    public GameInstaller(LobbyGateway lobbyGateway, HeroGateway heroGateway) {
        this.lobbyGateway = lobbyGateway;
        this.heroGateway = heroGateway;
        this.gameRepository = new InMemoryGameRepository();
    }

    public void install(ResourceConfig resourceConfig) {
        GameOutputMapper outputMapper = new GameOutputMapper();
        StartGameUseCase startGameUseCase =
                new StartGameUseCase(lobbyGateway, heroGateway, new GameFactory(), gameRepository, outputMapper);
        GetGameUseCase getGameUseCase = new GetGameUseCase(gameRepository, outputMapper);

        resourceConfig.register(new LobbyGameResource(startGameUseCase));
        resourceConfig.register(new GameResource(getGameUseCase));
        resourceConfig.register(new GameExceptionMapper());
    }
}
