package com.cegepmv.game.game.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cegepmv.game.game.application.GameOutput.ParticipantOutput;
import com.cegepmv.game.game.domain.GameFactory;
import com.cegepmv.game.game.domain.GameId;
import com.cegepmv.game.game.domain.GameRepository;
import com.cegepmv.game.game.domain.HeroGateway;
import com.cegepmv.game.game.domain.HeroGateway.HeroSnapshot;
import com.cegepmv.game.game.domain.LobbyGateway;
import com.cegepmv.game.game.domain.LobbyGateway.LobbyParticipant;
import com.cegepmv.game.game.domain.LobbyGateway.StartedLobby;
import com.cegepmv.game.game.infrastructure.InMemoryGameRepository;
import com.cegepmv.game.lobby.domain.exception.NotHostException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StartGameUseCaseTest {

    private GameRepository gameRepository;
    private StartGameUseCase startGameUseCase;

    @BeforeEach
    void createUseCase() {
        gameRepository = new InMemoryGameRepository();
        LobbyGateway lobbyGateway =
                new LobbyGateway() {
                    @Override
                    public StartedLobby startLobby(String lobbyId, String requesterId) {
                        if (!requesterId.equals("p-1")) {
                            throw new NotHostException();
                        }
                        return new StartedLobby(
                                lobbyId,
                                List.of(new LobbyParticipant("p-1", "h-1"), new LobbyParticipant("p-2", "h-2")));
                    }

                    @Override
                    public void closeLobby(String lobbyId) {}
                };
        HeroGateway heroGateway =
                heroId ->
                        heroId.equals("h-1")
                                ? new HeroSnapshot("Thorin", 2, 24, 24)
                                : new HeroSnapshot("Eldrin", 1, 10, 10);
        startGameUseCase =
                new StartGameUseCase(
                        lobbyGateway,
                        heroGateway,
                        new GameFactory(),
                        gameRepository,
                        new GameOutputMapper(heroGateway));
    }

    @Test
    void givenReadyLobby_whenHostStartsGame_thenGameGroupsTheSelectedHeroesWithFullHitPoints() {
        GameOutput output = startGameUseCase.execute(new StartGameCommand("l-12", "p-1"));

        assertEquals("l-12", output.lobbyId());
        assertEquals("FREE_FOR_ALL", output.mode());
        assertEquals("IN_PROGRESS", output.state());
        assertEquals(null, output.winnerHeroId());
        assertEquals(
                List.of(
                        new ParticipantOutput("h-1", "Thorin", "p-1", 2, 24, 24),
                        new ParticipantOutput("h-2", "Eldrin", "p-2", 1, 10, 10)),
                output.heroes());
    }

    @Test
    void givenStartedGame_whenFetchingItFromRepository_thenItIsSaved() {
        GameOutput output = startGameUseCase.execute(new StartGameCommand("l-12", "p-1"));

        assertEquals("l-12", gameRepository.fetchById(new GameId(output.id())).lobbyId());
    }

    @Test
    void givenLobbyRefusesToStart_whenStartingGame_thenNoGameIsCreated() {
        assertThrows(
                NotHostException.class, () -> startGameUseCase.execute(new StartGameCommand("l-12", "p-2")));
    }
}
