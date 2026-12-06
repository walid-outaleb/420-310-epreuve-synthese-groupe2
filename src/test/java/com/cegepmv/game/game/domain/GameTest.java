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
    void givenHitPoints_whenCreatingFull_thenCurrentEqualsMax() {
        assertEquals(new HitPoints(12, 12), HitPoints.full(12));
    }

    @Test
    void givenCurrentAboveMax_whenCreatingHitPoints_thenIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new HitPoints(13, 12));
    }
}
