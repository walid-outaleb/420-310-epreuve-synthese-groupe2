package com.cegepmv.game.hero;

import com.cegepmv.game.hero.api.HeroResource;
import com.cegepmv.game.hero.application.CreateHeroUseCase;
import com.cegepmv.game.hero.application.PlayerGateway;
import com.cegepmv.game.hero.infrastructure.InMemoryHeroRepository;
import org.glassfish.jersey.server.ResourceConfig;

public class HeroInstaller {
    private final PlayerGateway players;

    public HeroInstaller(PlayerGateway players) {
        this.players = players;
    }

    public void install(ResourceConfig resourceConfig) {
        resourceConfig.register(new HeroResource(new CreateHeroUseCase(players, new InMemoryHeroRepository())));
    }
}
