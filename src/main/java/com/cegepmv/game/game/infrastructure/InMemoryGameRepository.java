package com.cegepmv.game.game.infrastructure;

import com.cegepmv.game.game.domain.Game;
import com.cegepmv.game.game.domain.GameId;
import com.cegepmv.game.game.domain.GameRepository;
import com.cegepmv.game.game.domain.exception.GameNotFoundException;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryGameRepository implements GameRepository {

    private final Map<String, Game> games = new ConcurrentHashMap<>();

    @Override
    public void save(Game game) {
        games.put(game.id().value(), game);
    }

    @Override
    public Optional<Game> findInProgressByHeroId(String heroId) {
        return games.values().stream().filter(game -> game.isInProgress() && game.involves(heroId)).findFirst();
    }

    @Override
    public Game fetchById(GameId id) {
        Game game = games.get(id.value());
        if (game == null) {
            throw new GameNotFoundException();
        }
        return game;
    }
}
