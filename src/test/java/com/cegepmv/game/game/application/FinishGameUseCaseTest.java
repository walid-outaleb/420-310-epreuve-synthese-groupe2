package com.cegepmv.game.game.application;

import static com.cegepmv.game.game.domain.GameBuilder.aGame;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cegepmv.game.game.domain.Game;
import com.cegepmv.game.game.domain.GameId;
import com.cegepmv.game.game.domain.GameRepository;
import com.cegepmv.game.game.domain.GameState;
import com.cegepmv.game.game.domain.LobbyGateway;
import com.cegepmv.game.game.domain.exception.GameNotFoundException;
import com.cegepmv.game.game.infrastructure.InMemoryGameRepository;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FinishGameUseCaseTest {

    private GameRepository gameRepository;
    private List<String> closedLobbies;
    private FinishGameUseCase finishGameUseCase;

    @BeforeEach
    void createUseCase() {
        gameRepository = new InMemoryGameRepository();
        closedLobbies = new ArrayList<>();
        LobbyGateway lobbyGateway =
                new LobbyGateway() {
                    @Override
                    public StartedLobby startLobby(String lobbyId, String requesterId) {
                        throw new UnsupportedOperationException();
                    }

                    @Override
                    public void closeLobby(String lobbyId) {
                        closedLobbies.add(lobbyId);
                    }
                };
        finishGameUseCase = new FinishGameUseCase(gameRepository, lobbyGateway);
    }

    @Test
    void givenGameInProgress_whenFinishing_thenItIsSavedFinishedWithTheWinner() {
        Game game = aGame().build();
        gameRepository.save(game);

        finishGameUseCase.execute(new FinishGameCommand(game.id().value(), "h-1"));

        Game saved = gameRepository.fetchById(game.id());
        assertEquals(GameState.FINISHED, saved.state());
        assertEquals("h-1", saved.winnerHeroId());
    }

    @Test
    void givenGameInProgress_whenFinishing_thenItsLobbyIsClosed() {
        Game game = aGame().build();
        gameRepository.save(game);

        finishGameUseCase.execute(new FinishGameCommand(game.id().value(), "h-1"));

        assertEquals(List.of("l-1"), closedLobbies);
    }

    @Test
    void givenUnknownGame_whenFinishing_thenThrowsGameNotFound() {
        assertThrows(
                GameNotFoundException.class,
                () -> finishGameUseCase.execute(new FinishGameCommand(GameId.generate().value(), "h-1")));
    }
}
