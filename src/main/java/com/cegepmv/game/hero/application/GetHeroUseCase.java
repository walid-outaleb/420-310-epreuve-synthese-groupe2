package com.cegepmv.game.hero.application;

import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroRepository;
import java.util.UUID;

public class GetHeroUseCase {
    private final PlayerGateway players;
    private final HeroRepository heroes;

    public GetHeroUseCase(PlayerGateway players, HeroRepository heroes) {
        this.players = players;
        this.heroes = heroes;
    }

    public Hero execute(UUID playerId, UUID heroId) {
        if (!players.exists(playerId)) {
            throw new PlayerNotFoundException();
        }
        return heroes.findById(heroId)
                .filter(hero -> hero.playerId().equals(playerId))
                .orElseThrow(HeroNotFoundException::new);
    }
}
