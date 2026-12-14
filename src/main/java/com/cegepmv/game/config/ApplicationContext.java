package com.cegepmv.game.config;

import com.cegepmv.game.equipment.EquipmentInstaller;
import com.cegepmv.game.game.GameInstaller;
import com.cegepmv.game.game.infrastructure.LobbyModuleGateway;
import com.cegepmv.game.game.infrastructure.HeroModuleGateway;
import com.cegepmv.game.lobby.LobbyInstaller;
import com.cegepmv.game.lobby.infrastructure.RegisteredHeroGateway;
import com.cegepmv.game.lobby.infrastructure.RegisteredPlayerGateway;
import com.cegepmv.game.hero.HeroInstaller;
import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.hero.infrastructure.CatalogEquipmentGateway;
import com.cegepmv.game.hero.infrastructure.GameModuleGateway;
import com.cegepmv.game.hero.infrastructure.InMemoryHeroRepository;
import com.cegepmv.game.hero.infrastructure.RandomDice;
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
        LobbyInstaller lobbyInstaller =
                new LobbyInstaller(new RegisteredPlayerGateway(players), new RegisteredHeroGateway(heroes));
        lobbyInstaller.install(resourceConfig);
        GameInstaller gameInstaller =
                new GameInstaller(
                        new LobbyModuleGateway(
                                lobbyInstaller.startLobbyUseCase(), lobbyInstaller.closeLobbyUseCase()),
                        new HeroModuleGateway(heroes));
        gameInstaller.install(resourceConfig);
        EquipmentInstaller equipmentInstaller = new EquipmentInstaller();
        equipmentInstaller.install(resourceConfig);
        new PlayerInstaller(players, passwords).install(resourceConfig);
        new HeroInstaller(
                        heroes,
                        new CatalogEquipmentGateway(equipmentInstaller.equipmentRepository()),
                        new GameModuleGateway(gameInstaller.findActiveGameUseCase(), gameInstaller.finishGameUseCase()),
                        new RandomDice())
                .install(resourceConfig);
        new SessionInstaller(players, passwords, new InMemorySessionRepository()).install(resourceConfig);

        return resourceConfig;
    }
}
