package com.cegepmv.game.config;

import com.cegepmv.game.lobby.LobbyInstaller;
import com.cegepmv.game.hero.HeroInstaller;
import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.hero.infrastructure.InMemoryHeroRepository;
import com.cegepmv.game.player.PlayerInstaller;
import com.cegepmv.game.player.domain.PlayerRepository;
import com.cegepmv.game.player.infrastructure.InMemoryPlayerRepository;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;

public final class ApplicationContext {

    private ApplicationContext() {}

    public static ResourceConfig createResourceConfig() {
        ResourceConfig resourceConfig =
                new ResourceConfig().property(ServerProperties.BV_SEND_ERROR_IN_RESPONSE, true);

        new LobbyInstaller().install(resourceConfig);
        PlayerRepository players = new InMemoryPlayerRepository();
        HeroRepository heroes = new InMemoryHeroRepository();
        new PlayerInstaller(players).install(resourceConfig);
        new HeroInstaller(id -> players.findById(id).isPresent(), heroes).install(resourceConfig);

        return resourceConfig;
    }
}
