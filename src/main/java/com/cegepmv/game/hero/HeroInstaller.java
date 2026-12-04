package com.cegepmv.game.hero;

import com.cegepmv.game.hero.api.HeroResource;
import com.cegepmv.game.hero.application.CreateHeroUseCase;
import com.cegepmv.game.hero.application.GetHeroUseCase;
import com.cegepmv.game.hero.application.ListPlayerHeroesUseCase;
import com.cegepmv.game.hero.application.PlayerGateway;
import com.cegepmv.game.hero.domain.HeroRepository;
import org.glassfish.jersey.server.ResourceConfig;

public class HeroInstaller {
    private final PlayerGateway players;
    private final HeroRepository heroes;

    public HeroInstaller(PlayerGateway players, HeroRepository heroes) {
        this.players = players;
        this.heroes = heroes;
    }

    public void install(ResourceConfig resourceConfig) {
        resourceConfig.register(new HeroResource(new CreateHeroUseCase(players, heroes),
                new ListPlayerHeroesUseCase(players, heroes), new GetHeroUseCase(players, heroes), players));
    }
}
