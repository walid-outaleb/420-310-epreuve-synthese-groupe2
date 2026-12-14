package com.cegepmv.game.hero.application;

import com.cegepmv.game.hero.domain.GameGateway;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class FakeGameGateway implements GameGateway {

    private final Map<String, ActiveGame> gamesByHero = new HashMap<>();
    private final List<String> finishedGames = new ArrayList<>();
    private final List<String> winners = new ArrayList<>();

    void startGame(String gameId, String... heroIds) {
        ActiveGame game = new ActiveGame(gameId, List.of(heroIds));
        for (String heroId : heroIds) {
            gamesByHero.put(heroId, game);
        }
    }

    List<String> finishedGames() {
        return finishedGames;
    }

    List<String> winners() {
        return winners;
    }

    @Override
    public Optional<ActiveGame> findActiveGameOf(String heroId) {
        return Optional.ofNullable(gamesByHero.get(heroId));
    }

    @Override
    public void finish(String gameId, String winnerHeroId) {
        finishedGames.add(gameId);
        winners.add(winnerHeroId);
        gamesByHero.values().removeIf(game -> game.gameId().equals(gameId));
    }
}
