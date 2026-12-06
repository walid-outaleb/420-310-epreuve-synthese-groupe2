package com.cegepmv.game.config;

import com.cegepmv.game.lobby.LobbyInstaller;
import com.cegepmv.game.lobby.infrastructure.RegisteredHeroGateway;
import com.cegepmv.game.lobby.infrastructure.RegisteredPlayerGateway;
import com.cegepmv.game.hero.HeroInstaller;
import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.hero.infrastructure.InMemoryHeroRepository;
import com.cegepmv.game.player.PlayerInstaller;
import com.cegepmv.game.player.domain.PlayerRepository;
import com.cegepmv.game.player.domain.PasswordHasher;
import com.cegepmv.game.player.infrastructure.InMemoryPlayerRepository;
import com.cegepmv.game.session.SessionInstaller;
import com.cegepmv.game.session.infrastructure.InMemorySessionRepository;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;

public final class ApplicationContext {

    private ApplicationContext() {}

    public static ResourceConfig createResourceConfig(PasswordHasher passwords) {
        ResourceConfig resourceConfig =
                new ResourceConfig().property(ServerProperties.BV_SEND_ERROR_IN_RESPONSE, true);

        PlayerRepository players = new InMemoryPlayerRepository();
        HeroRepository heroes = new InMemoryHeroRepository();
        new LobbyInstaller(new RegisteredPlayerGateway(players), new RegisteredHeroGateway(heroes)).install(resourceConfig);
        new PlayerInstaller(players, passwords).install(resourceConfig);
        new HeroInstaller(id -> players.findById(id).isPresent(), heroes).install(resourceConfig);
        new SessionInstaller(players, passwords, new InMemorySessionRepository()).install(resourceConfig);

        return resourceConfig;
    }
}
