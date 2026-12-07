package com.cegepmv.game.game.domain;

import java.util.Optional;

public interface GameRepository {

    void save(Game game);

    Game fetchById(GameId id);

    Optional<Game> findInProgressByHeroId(String heroId);
}
