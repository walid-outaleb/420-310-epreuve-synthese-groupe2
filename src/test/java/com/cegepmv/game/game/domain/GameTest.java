package com.cegepmv.game.game.domain;

import static com.cegepmv.game.game.domain.GameBuilder.aGame;
import static com.cegepmv.game.game.domain.GameBuilder.participantNumber;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class GameTest {

    @Test
    void givenTwoHeroes_whenStartingGame_thenGameIsInProgressFreeForAllWithoutWinner() {
        Game game = new GameFactory().start("l-1", List.of(participantNumber(1), participantNumber(2)));

        assertEquals(GameState.IN_PROGRESS, game.state());
        assertEquals(GameMode.FREE_FOR_ALL, game.mode());
        assertEquals(null, game.winnerHeroId());
        assertEquals("l-1", game.lobbyId());
        assertEquals(2, game.participants().size());
    }

    @Test
    void givenFourHeroes_whenStartingGame_thenGameIsCreated() {
        Game game = aGame().withParticipantCount(4).build();

        assertEquals(4, game.participants().size());
    }

    @Test
    void givenOneHero_whenStartingGame_thenIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameFactory().start("l-1", List.of(participantNumber(1))));
    }

    @Test
    void givenFiveHeroes_whenStartingGame_thenIsRejected() {
        List<Participant> five =
                List.of(
                        participantNumber(1),
                        participantNumber(2),
                        participantNumber(3),
                        participantNumber(4),
                        participantNumber(5));

        assertThrows(IllegalArgumentException.class, () -> new GameFactory().start("l-1", five));
    }

    @Test
    void givenPlayerOfTheGame_whenAskingIfHeTakesPart_thenTrue() {
        assertTrue(aGame().build().hasParticipantPlayedBy("p-2"));
    }

    @Test
    void givenOutsider_whenAskingIfHeTakesPart_thenFalse() {
        assertFalse(aGame().build().hasParticipantPlayedBy("p-9"));
    }

    @Test
    void givenGameInProgress_whenFinishing_thenIsFinishedWithTheWinner() {
        Game finished = aGame().build().finish("h-2");

        assertEquals(GameState.FINISHED, finished.state());
        assertEquals("h-2", finished.winnerHeroId());
        assertFalse(finished.isInProgress());
    }

    @Test
    void givenWinnerOutsideTheGame_whenFinishing_thenIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> aGame().build().finish("h-9"));
    }

    @Test
    void givenHeroOfTheGame_whenAskingIfInvolved_thenTrue() {
        assertTrue(aGame().build().involves("h-1"));
        assertFalse(aGame().build().involves("h-9"));
    }
}
