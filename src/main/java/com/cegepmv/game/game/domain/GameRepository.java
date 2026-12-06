package com.cegepmv.game.game.domain;

public interface GameRepository {

    void save(Game game);

    Game fetchById(GameId id);
}
