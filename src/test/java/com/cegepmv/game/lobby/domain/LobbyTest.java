package com.cegepmv.game.lobby.domain;

import static com.cegepmv.game.lobby.domain.LobbyBuilder.aLobby;
import static com.cegepmv.game.lobby.domain.LobbyBuilder.memberNumber;
import static com.cegepmv.game.lobby.domain.LobbyBuilder.memberWithHero;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.lobby.domain.exception.AlreadyMemberException;
import com.cegepmv.game.lobby.domain.exception.GameAlreadyStartedException;
import com.cegepmv.game.lobby.domain.exception.LobbyFullException;
import com.cegepmv.game.lobby.domain.exception.NotEnoughPlayersException;
import com.cegepmv.game.lobby.domain.exception.NotHostException;
import com.cegepmv.game.lobby.domain.exception.PlayerNotInLobbyException;
import com.cegepmv.game.lobby.domain.exception.PlayersNotReadyException;
import java.util.List;
import org.junit.jupiter.api.Test;

class LobbyTest {

    @Test
    void givenOpenLobbyWithSeat_whenPlayerJoins_thenHeIsAddedAfterTheHost() {
        Lobby lobby = aLobby().withMemberCount(1).build();

        lobby.join(memberNumber(2));

        assertEquals(List.of(memberNumber(1), memberNumber(2)), lobby.members());
        assertEquals(2, lobby.availableSeats());
    }

    @Test
    void givenFullLobby_whenFifthPlayerJoins_thenThrowsLobbyFull() {
        Lobby lobby = aLobby().withMemberCount(4).build();

        assertThrows(LobbyFullException.class, () -> lobby.join(memberNumber(5)));
    }

    @Test
    void givenMemberOfLobby_whenJoiningAgain_thenThrowsAlreadyMember() {
        Lobby lobby = aLobby().withMemberCount(2).build();

        assertThrows(AlreadyMemberException.class, () -> lobby.join(memberNumber(2)));
    }

    @Test
    void givenStartedLobby_whenPlayerJoins_thenThrowsGameAlreadyStarted() {
        Lobby lobby = aLobby().withState(LobbyState.STARTED).withMemberCount(2).build();

        assertThrows(GameAlreadyStartedException.class, () -> lobby.join(memberNumber(3)));
    }

    @Test
    void givenMember_whenLeaving_thenSeatIsFreedAndHeIsRemoved() {
        Lobby lobby = aLobby().withMemberCount(3).build();

        lobby.leave(memberNumber(3).playerId());

        assertEquals(List.of(memberNumber(1), memberNumber(2)), lobby.members());
        assertEquals(2, lobby.availableSeats());
    }

    @Test
    void givenHostLeaves_whenOtherMembersRemain_thenEarliestJoinedBecomesHost() {
        Lobby lobby = aLobby().withMemberCount(3).build();

        lobby.leave(memberNumber(1).playerId());

        assertEquals(memberNumber(2).playerId(), lobby.hostId());
    }

    @Test
    void givenLastMember_whenLeaving_thenLobbyIsClosed() {
        Lobby lobby = aLobby().withMemberCount(1).build();

        lobby.leave(memberNumber(1).playerId());

        assertEquals(LobbyState.CLOSED, lobby.state());
    }

    @Test
    void givenNonMember_whenLeaving_thenThrowsPlayerNotInLobby() {
        Lobby lobby = aLobby().withMemberCount(2).build();

        assertThrows(PlayerNotInLobbyException.class, () -> lobby.leave(memberNumber(9).playerId()));
    }

    @Test
    void givenStartedLobby_whenMemberLeaves_thenThrowsGameAlreadyStarted() {
        Lobby lobby = aLobby().withState(LobbyState.STARTED).withMemberCount(2).build();

        assertThrows(GameAlreadyStartedException.class, () -> lobby.leave(memberNumber(2).playerId()));
    }

    @Test
    void givenMember_whenSelectingHero_thenOnlyHisSeatShowsTheHero() {
        Lobby lobby = aLobby().withMemberCount(2).build();
        SelectedHero hero = new SelectedHero(new HeroId("h-1"), "Thorin");

        lobby.selectHero(memberNumber(2).playerId(), hero);

        assertEquals(hero, lobby.members().get(1).hero());
        assertFalse(lobby.members().get(0).hasSelectedHero());
    }

    @Test
    void givenMemberWithHero_whenSelectingAnotherHero_thenNewSelectionReplacesPrevious() {
        Lobby lobby = aLobby().withMembers(List.of(memberWithHero(1, "h-1"))).build();
        SelectedHero other = new SelectedHero(new HeroId("h-2"), "Eldrin");

        lobby.selectHero(memberNumber(1).playerId(), other);

        assertEquals(other, lobby.members().getFirst().hero());
    }

    @Test
    void givenNonMember_whenSelectingHero_thenThrowsPlayerNotInLobby() {
        Lobby lobby = aLobby().withMemberCount(2).build();

        assertThrows(
                PlayerNotInLobbyException.class,
                () -> lobby.selectHero(memberNumber(9).playerId(), new SelectedHero(new HeroId("h-1"), "Thorin")));
    }

    @Test
    void givenStartedLobby_whenSelectingHero_thenThrowsGameAlreadyStarted() {
        Lobby lobby = aLobby().withState(LobbyState.STARTED).withMemberCount(2).build();

        assertThrows(
                GameAlreadyStartedException.class,
                () -> lobby.selectHero(memberNumber(1).playerId(), new SelectedHero(new HeroId("h-1"), "Thorin")));
    }

    @Test
    void givenEveryMemberHasHero_whenAskingIfReady_thenTrue() {
        Lobby lobby = aLobby().withMembers(List.of(memberWithHero(1, "h-1"), memberWithHero(2, "h-2"))).build();

        assertTrue(lobby.everyMemberHasSelectedHero());
    }

    @Test
    void givenOneMemberWithoutHero_whenAskingIfReady_thenFalse() {
        Lobby lobby = aLobby().withMembers(List.of(memberWithHero(1, "h-1"), memberNumber(2))).build();

        assertFalse(lobby.everyMemberHasSelectedHero());
    }

    @Test
    void givenHostAndEveryoneReady_whenStarting_thenLobbyIsStarted() {
        Lobby lobby = aLobby().withMembers(List.of(memberWithHero(1, "h-1"), memberWithHero(2, "h-2"))).build();

        lobby.start(memberNumber(1).playerId());

        assertEquals(LobbyState.STARTED, lobby.state());
    }

    @Test
    void givenNonHost_whenStarting_thenThrowsNotHost() {
        Lobby lobby = aLobby().withMembers(List.of(memberWithHero(1, "h-1"), memberWithHero(2, "h-2"))).build();

        assertThrows(NotHostException.class, () -> lobby.start(memberNumber(2).playerId()));
    }

    @Test
    void givenHostAlone_whenStarting_thenThrowsNotEnoughPlayersAndLobbyStaysOpen() {
        Lobby lobby = aLobby().withMembers(List.of(memberWithHero(1, "h-1"))).build();

        assertThrows(NotEnoughPlayersException.class, () -> lobby.start(memberNumber(1).playerId()));
        assertEquals(LobbyState.OPEN, lobby.state());
        assertTrue(lobby.acceptsPlayers());
    }

    @Test
    void givenMemberWithoutHero_whenStarting_thenThrowsPlayersNotReady() {
        Lobby lobby = aLobby().withMembers(List.of(memberWithHero(1, "h-1"), memberNumber(2))).build();

        assertThrows(PlayersNotReadyException.class, () -> lobby.start(memberNumber(1).playerId()));
        assertEquals(LobbyState.OPEN, lobby.state());
    }

    @Test
    void givenStartedLobby_whenStartingAgain_thenThrowsGameAlreadyStarted() {
        Lobby lobby =
                aLobby().withState(LobbyState.STARTED)
                        .withMembers(List.of(memberWithHero(1, "h-1"), memberWithHero(2, "h-2")))
                        .build();

        assertThrows(GameAlreadyStartedException.class, () -> lobby.start(memberNumber(1).playerId()));
    }

    @Test
    void givenFourReadyMembers_whenStarting_thenLobbyIsStarted() {
        Lobby lobby =
                aLobby().withMembers(
                                List.of(
                                        memberWithHero(1, "h-1"),
                                        memberWithHero(2, "h-2"),
                                        memberWithHero(3, "h-3"),
                                        memberWithHero(4, "h-4")))
                        .build();

        lobby.start(memberNumber(1).playerId());

        assertEquals(LobbyState.STARTED, lobby.state());
    }
}
