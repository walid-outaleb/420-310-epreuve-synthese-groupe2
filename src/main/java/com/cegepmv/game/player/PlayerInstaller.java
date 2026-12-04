package com.cegepmv.game.player;

import com.cegepmv.game.player.api.PlayerResource;
import com.cegepmv.game.player.application.PlayerUseCases;
import com.cegepmv.game.player.domain.PlayerRepository;
import com.cegepmv.game.player.domain.PasswordHasher;
import org.glassfish.jersey.server.ResourceConfig;

public class PlayerInstaller {
    private final PlayerRepository players;
    private final PasswordHasher passwords;

    public PlayerInstaller(PlayerRepository players, PasswordHasher passwords) {
        this.players = players;
        this.passwords = passwords;
    }

    public void install(ResourceConfig resourceConfig) {
        resourceConfig.register(new PlayerResource(new PlayerUseCases(players, passwords)));
    }
}
