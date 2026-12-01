package com.cegepmv.game.player;

import com.cegepmv.game.player.api.PlayerResource;
import com.cegepmv.game.player.application.PlayerUseCases;
import com.cegepmv.game.player.domain.PlayerRepository;
import org.glassfish.jersey.server.ResourceConfig;

public class PlayerInstaller {
    private final PlayerRepository players;

    public PlayerInstaller(PlayerRepository players) {
        this.players = players;
    }

    public void install(ResourceConfig resourceConfig) {
        resourceConfig.register(new PlayerResource(new PlayerUseCases(players)));
    }
}
