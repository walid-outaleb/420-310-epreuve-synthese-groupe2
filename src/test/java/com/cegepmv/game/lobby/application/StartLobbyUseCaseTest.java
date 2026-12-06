package com.cegepmv.game.lobby.application;

import static com.cegepmv.game.lobby.domain.LobbyBuilder.aLobby;
import static com.cegepmv.game.lobby.domain.LobbyBuilder.memberNumber;
import static com.cegepmv.game.lobby.domain.LobbyBuilder.memberWithHero;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cegepmv.game.lobby.application.StartedLobbyOutput.StartedMemberOutput;
import com.cegepmv.game.lobby.domain.Lobby;
import com.cegepmv.game.lobby.domain.LobbyRepository;
import com.cegepmv.game.lobby.domain.LobbyState;
import com.cegepmv.game.lobby.domain.exception.GameAlreadyStartedException;
import com.cegepmv.game.lobby.domain.exception.LobbyNotFoundException;
import com.cegepmv.game.lobby.domain.exception.NotEnoughPlayersException;
import com.cegepmv.game.lobby.domain.exception.NotHostException;
import com.cegepmv.game.lobby.domain.exception.PlayersNotReadyException;
import com.cegepmv.game.lobby.infrastructure.InMemoryLobbyRepository;
import com.cegepmv.game.lobby.infrastructure.LobbyPersistenceMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StartLobbyUseCaseTest {

    private LobbyRepository lobbyRepository;
    private StartLobbyUseCase startLobbyUseCase;

    @BeforeEach
    void createUseCase() {
        lobbyRepository = new InMemoryLobbyRepository(new LobbyPersistenceMapper());
        startLobbyUseCase = new StartLobbyUseCase(lobbyRepository);
    }

    @Test
    void givenReadyLobby_whenHostStarts_thenReturnsOneHeroPerPlayerAndSavesStartedLobby() {
        Lobby lobby = aLobby().withMembers(List.of(memberWithHero(1, "h-1"), memberWithHero(2, "h-2"))).build();
        lobbyRepository.save(lobby);

        StartedLobbyOutput output = startLobbyUseCase.execute(new StartLobbyCommand(lobby.id().value(), "p-1"));

        assertEquals(
                List.of(new StartedMemberOutput("p-1", "h-1"), new StartedMemberOutput("p-2", "h-2")),
                output.members());
        assertEquals(LobbyState.STARTED, lobbyRepository.fetchById(lobby.id()).state());
    }

    @Test
    void givenStartedLobby_whenListingOpenLobbies_thenItIsNoLongerListed() {
        Lobby lobby = aLobby().withMembers(List.of(memberWithHero(1, "h-1"), memberWithHero(2, "h-2"))).build();
        lobbyRepository.save(lobby);

        startLobbyUseCase.execute(new StartLobbyCommand(lobby.id().value(), "p-1"));

        assertEquals(List.of(), lobbyRepository.findAllAcceptingPlayers());
    }

    @Test
    void givenNonHost_whenStarting_thenThrowsNotHost() {
        Lobby lobby = aLobby().withMembers(List.of(memberWithHero(1, "h-1"), memberWithHero(2, "h-2"))).build();
        lobbyRepository.save(lobby);

        assertThrows(
                NotHostException.class,
                () -> startLobbyUseCase.execute(new StartLobbyCommand(lobby.id().value(), "p-2")));
    }

    @Test
    void givenUnknownLobby_whenStarting_thenThrowsLobbyNotFound() {
        Lobby lobby = aLobby().build();

        assertThrows(
                LobbyNotFoundException.class,
                () -> startLobbyUseCase.execute(new StartLobbyCommand(lobby.id().value(), "p-1")));
    }

    @Test
    void givenHostAlone_whenStarting_thenThrowsNotEnoughPlayersAndLobbyStaysOpen() {
        Lobby lobby = aLobby().withMembers(List.of(memberWithHero(1, "h-1"))).build();
        lobbyRepository.save(lobby);

        assertThrows(
                NotEnoughPlayersException.class,
                () -> startLobbyUseCase.execute(new StartLobbyCommand(lobby.id().value(), "p-1")));
        assertEquals(LobbyState.OPEN, lobbyRepository.fetchById(lobby.id()).state());
    }

    @Test
    void givenMemberWithoutHero_whenStarting_thenThrowsPlayersNotReady() {
        Lobby lobby = aLobby().withMembers(List.of(memberWithHero(1, "h-1"), memberNumber(2))).build();
        lobbyRepository.save(lobby);

        assertThrows(
                PlayersNotReadyException.class,
                () -> startLobbyUseCase.execute(new StartLobbyCommand(lobby.id().value(), "p-1")));
    }

    @Test
    void givenStartedLobby_whenStartingAgain_thenThrowsGameAlreadyStarted() {
        Lobby lobby = aLobby().withMembers(List.of(memberWithHero(1, "h-1"), memberWithHero(2, "h-2"))).build();
        lobbyRepository.save(lobby);
        startLobbyUseCase.execute(new StartLobbyCommand(lobby.id().value(), "p-1"));

        assertThrows(
                GameAlreadyStartedException.class,
                () -> startLobbyUseCase.execute(new StartLobbyCommand(lobby.id().value(), "p-1")));
    }
}
