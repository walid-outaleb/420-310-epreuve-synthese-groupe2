package com.cegepmv.game.hero.application;

import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroRepository;
import java.util.List;
import java.util.UUID;

public class ListPlayerHeroesUseCase {
    private final PlayerGateway players;
    private final HeroRepository heroes;

    public ListPlayerHeroesUseCase(PlayerGateway players, HeroRepository heroes) {
        this.players = players;
        this.heroes = heroes;
    }

    public List<Hero> execute(UUID playerId) {
        if (!players.exists(playerId)) {
            throw new PlayerNotFoundException();
        }
        return heroes.findByPlayerId(playerId);
    }
}
