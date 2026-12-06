package com.cegepmv.game.game.domain;

import java.util.ArrayList;
import java.util.List;

public class GameBuilder {

    private GameId id = GameId.generate();
    private List<Participant> participants = participantList(2);

    public static GameBuilder aGame() {
        return new GameBuilder();
    }

    public GameBuilder withParticipantCount(int count) {
        this.participants = participantList(count);
        return this;
    }

    public Game build() {
        return new Game(id, "l-1", GameMode.FREE_FOR_ALL, GameState.IN_PROGRESS, null, participants);
    }

    public static Participant participantNumber(int number) {
        return new Participant("h-" + number, "Hero" + number, "p-" + number, 1, HitPoints.full(10 + number));
    }

    private static List<Participant> participantList(int count) {
        List<Participant> participants = new ArrayList<>();
        for (int number = 1; number <= count; number++) {
            participants.add(participantNumber(number));
        }
        return participants;
    }
}
