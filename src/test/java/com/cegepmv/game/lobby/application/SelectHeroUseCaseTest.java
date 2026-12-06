package com.cegepmv.game.lobby.application;

import static com.cegepmv.game.lobby.domain.LobbyBuilder.aLobby;
import static com.cegepmv.game.lobby.domain.LobbyBuilder.memberWithHero;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cegepmv.game.lobby.domain.Lobby;
import com.cegepmv.game.lobby.domain.LobbyRepository;
import com.cegepmv.game.lobby.domain.LobbyState;
import com.cegepmv.game.lobby.domain.exception.ForbiddenSelectionException;
import com.cegepmv.game.lobby.domain.exception.GameAlreadyStartedException;
import com.cegepmv.game.lobby.domain.exception.HeroInGameException;
import com.cegepmv.game.lobby.domain.exception.HeroNotFoundException;
import com.cegepmv.game.lobby.domain.exception.InvalidHeroSelectionException;
import com.cegepmv.game.lobby.domain.exception.LobbyNotFoundException;
import com.cegepmv.game.lobby.domain.exception.PlayerNotInLobbyException;
import com.cegepmv.game.lobby.infrastructure.InMemoryLobbyRepository;
import com.cegepmv.game.lobby.infrastructure.LobbyPersistenceMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SelectHeroUseCaseTest {

    private LobbyRepository lobbyRepository;
    private SelectHeroUseCase selectHeroUseCase;

    @BeforeEach
    void createUseCase() {
        lobbyRepository = new InMemoryLobbyRepository(new LobbyPersistenceMapper());
        FakeHeroGateway heroGateway =
                new FakeHeroGateway()
                        .withHero("h-1", "p-1", "Thorin")
                        .withHero("h-2", "p-1", "Eldrin")
                        .withHero("h-3", "p-2", "Brann");
        selectHeroUseCase = new SelectHeroUseCase(lobbyRepository, heroGateway, new LobbyOutputMapper());
    }

    @Test
    void givenMemberWithOwnHero_whenSelecting_thenRepresentationShowsHeroNameOnHisSeat() {
        Lobby lobby = aLobby().withMemberCount(2).build();
        lobbyRepository.save(lobby);

        LobbyOutput output = selectHeroUseCase.execute(command(lobby, "p-1", "p-1", "h-1"));

        assertEquals(new HeroOutput("h-1", "Thorin"), output.players().get(0).hero());
        assertEquals(null, output.players().get(1).hero());
    }

    @Test
    void givenSelection_whenFetchingLobbyAgain_thenSelectionIsKept() {
        Lobby lobby = aLobby().withMemberCount(2).build();
        lobbyRepository.save(lobby);

        selectHeroUseCase.execute(command(lobby, "p-1", "p-1", "h-1"));

        assertEquals("h-1", lobbyRepository.fetchById(lobby.id()).members().get(0).hero().id().value());
    }

    @Test
    void givenPreviousSelection_whenSelectingAnotherHero_thenItReplacesThePreviousOne() {
        Lobby lobby = aLobby().withMemberCount(1).build();
        lobbyRepository.save(lobby);
        selectHeroUseCase.execute(command(lobby, "p-1", "p-1", "h-1"));

        LobbyOutput output = selectHeroUseCase.execute(command(lobby, "p-1", "p-1", "h-2"));

        assertEquals(new HeroOutput("h-2", "Eldrin"), output.players().getFirst().hero());
    }

    @Test
    void givenAnotherPlayerAsRequester_whenSelecting_thenThrowsForbidden() {
        Lobby lobby = aLobby().withMemberCount(2).build();
        lobbyRepository.save(lobby);

        assertThrows(
                ForbiddenSelectionException.class,
                () -> selectHeroUseCase.execute(command(lobby, "p-2", "p-1", "h-3")));
    }

    @Test
    void givenHeroOfAnotherPlayer_whenSelecting_thenThrowsForbidden() {
        Lobby lobby = aLobby().withMemberCount(2).build();
        lobbyRepository.save(lobby);

        assertThrows(
                ForbiddenSelectionException.class,
                () -> selectHeroUseCase.execute(command(lobby, "p-1", "p-1", "h-3")));
    }

    @Test
    void givenMissingHeroId_whenSelecting_thenThrowsInvalidRequest() {
        Lobby lobby = aLobby().withMemberCount(1).build();
        lobbyRepository.save(lobby);

        assertThrows(
                InvalidHeroSelectionException.class,
                () -> selectHeroUseCase.execute(command(lobby, "p-1", "p-1", null)));
    }

    @Test
    void givenUnknownLobby_whenSelecting_thenThrowsLobbyNotFound() {
        Lobby lobby = aLobby().withMemberCount(1).build();

        assertThrows(
                LobbyNotFoundException.class,
                () -> selectHeroUseCase.execute(command(lobby, "p-1", "p-1", "h-1")));
    }

    @Test
    void givenUnknownHero_whenSelecting_thenThrowsHeroNotFound() {
        Lobby lobby = aLobby().withMemberCount(1).build();
        lobbyRepository.save(lobby);

        assertThrows(
                HeroNotFoundException.class,
                () -> selectHeroUseCase.execute(command(lobby, "p-1", "p-1", "h-404")));
    }

    @Test
    void givenPlayerNotInLobby_whenSelecting_thenThrowsPlayerNotInLobby() {
        Lobby lobby = aLobby().withMemberCount(1).build();
        lobbyRepository.save(lobby);

        assertThrows(
                PlayerNotInLobbyException.class,
                () -> selectHeroUseCase.execute(command(lobby, "p-2", "p-2", "h-3")));
    }

    @Test
    void givenStartedLobby_whenSelecting_thenThrowsGameAlreadyStarted() {
        Lobby lobby = aLobby().withState(LobbyState.STARTED).withMemberCount(1).build();
        lobbyRepository.save(lobby);

        assertThrows(
                GameAlreadyStartedException.class,
                () -> selectHeroUseCase.execute(command(lobby, "p-1", "p-1", "h-1")));
    }

    @Test
    void givenHeroAlreadyInGameInProgress_whenSelecting_thenThrowsHeroInGameAndLobbyIsUnchanged() {
        Lobby runningGame =
                aLobby().withState(LobbyState.STARTED).withMembers(List.of(memberWithHero(1, "h-1"))).build();
        lobbyRepository.save(runningGame);
        Lobby openLobby = aLobby().withMemberCount(1).build();
        lobbyRepository.save(openLobby);

        assertThrows(
                HeroInGameException.class,
                () -> selectHeroUseCase.execute(command(openLobby, "p-1", "p-1", "h-1")));
        assertEquals(false, lobbyRepository.fetchById(openLobby.id()).members().getFirst().hasSelectedHero());
    }

    private static SelectHeroCommand command(Lobby lobby, String playerId, String requesterId, String heroId) {
        return new SelectHeroCommand(lobby.id().value(), playerId, requesterId, heroId);
    }
}
