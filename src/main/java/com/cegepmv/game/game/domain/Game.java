package com.cegepmv.game.game.domain;

import java.util.List;
import java.util.Objects;

public class Game {

    public static final int MINIMUM_PARTICIPANTS = 2;
    public static final int MAXIMUM_PARTICIPANTS = 4;

    private final GameId id;
    private final String lobbyId;
    private final GameMode mode;
    private final GameState state;
    private final String winnerHeroId;
    private final List<Participant> participants;

    public Game(
            GameId id,
            String lobbyId,
            GameMode mode,
            GameState state,
            String winnerHeroId,
            List<Participant> participants) {
        this.id = Objects.requireNonNull(id);
        this.lobbyId = Objects.requireNonNull(lobbyId);
        this.mode = Objects.requireNonNull(mode);
        this.state = Objects.requireNonNull(state);
        this.winnerHeroId = winnerHeroId;
        this.participants = List.copyOf(participants);
        if (participants.size() < MINIMUM_PARTICIPANTS || participants.size() > MAXIMUM_PARTICIPANTS) {
            throw new IllegalArgumentException("A game has between 2 and 4 heroes");
        }
    }

    public boolean hasParticipantPlayedBy(String playerId) {
        return participants.stream().anyMatch(participant -> participant.isPlayedBy(playerId));
    }

    public boolean involves(String heroId) {
        return participants.stream().anyMatch(participant -> participant.heroId().equals(heroId));
    }

    public boolean isInProgress() {
        return state == GameState.IN_PROGRESS;
    }

    public Game finish(String winnerHeroId) {
        if (!involves(winnerHeroId)) {
            throw new IllegalArgumentException("The winner must be a hero of the game");
        }
        return new Game(id, lobbyId, mode, GameState.FINISHED, winnerHeroId, participants);
    }

    public GameId id() {
        return id;
    }

    public String lobbyId() {
        return lobbyId;
    }

    public GameMode mode() {
        return mode;
    }

    public GameState state() {
        return state;
    }

    public String winnerHeroId() {
        return winnerHeroId;
    }

    public List<Participant> participants() {
        return participants;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Game game && id.equals(game.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
