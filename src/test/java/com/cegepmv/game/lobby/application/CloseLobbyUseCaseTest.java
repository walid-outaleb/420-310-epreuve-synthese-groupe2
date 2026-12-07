package com.cegepmv.game.lobby.application;

import static com.cegepmv.game.lobby.domain.LobbyBuilder.aLobby;
import static com.cegepmv.game.lobby.domain.LobbyBuilder.memberWithHero;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cegepmv.game.lobby.domain.HeroId;
import com.cegepmv.game.lobby.domain.Lobby;
import com.cegepmv.game.lobby.domain.LobbyRepository;
import com.cegepmv.game.lobby.domain.PlayerId;
import com.cegepmv.game.lobby.domain.exception.LobbyNotFoundException;
import com.cegepmv.game.lobby.infrastructure.InMemoryLobbyRepository;
import com.cegepmv.game.lobby.infrastructure.LobbyPersistenceMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CloseLobbyUseCaseTest {

    private LobbyRepository lobbyRepository;
    private CloseLobbyUseCase closeLobbyUseCase;

    @BeforeEach
    void createUseCase() {
        lobbyRepository = new InMemoryLobbyRepository(new LobbyPersistenceMapper());
        closeLobbyUseCase = new CloseLobbyUseCase(lobbyRepository);
    }

    @Test
    void givenStartedLobby_whenClosing_thenItsHeroesAreNoLongerInAGame() {
        Lobby lobby = aLobby().withMembers(List.of(memberWithHero(1, "h-1"), memberWithHero(2, "h-2"))).build();
        lobby.start(new PlayerId("p-1"));
        lobbyRepository.save(lobby);

        closeLobbyUseCase.execute(lobby.id().value());

        assertFalse(lobbyRepository.isHeroInGame(new HeroId("h-1")));
        assertFalse(lobbyRepository.isHeroInGame(new HeroId("h-2")));
    }

    @Test
    void givenClosedLobby_whenFetchingIt_thenIsNotFound() {
        Lobby lobby = aLobby().withMembers(List.of(memberWithHero(1, "h-1"), memberWithHero(2, "h-2"))).build();
        lobby.start(new PlayerId("p-1"));
        lobbyRepository.save(lobby);

        closeLobbyUseCase.execute(lobby.id().value());

        assertThrows(LobbyNotFoundException.class, () -> lobbyRepository.fetchById(lobby.id()));
    }

    @Test
    void givenUnknownLobby_whenClosing_thenThrowsLobbyNotFound() {
        assertThrows(LobbyNotFoundException.class, () -> closeLobbyUseCase.execute("l-404"));
    }
}
