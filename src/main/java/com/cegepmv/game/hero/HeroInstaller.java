package com.cegepmv.game.hero;

import com.cegepmv.game.hero.api.AccessViolationMapper;
import com.cegepmv.game.hero.api.HeroExceptionMapper;
import com.cegepmv.game.hero.api.HeroResource;
import com.cegepmv.game.hero.application.AddToInventoryUseCase;
import com.cegepmv.game.hero.application.AttackUseCase;
import com.cegepmv.game.hero.application.CreateHeroUseCase;
import com.cegepmv.game.hero.application.EquipmentSlotsUseCase;
import com.cegepmv.game.hero.application.GetHeroUseCase;
import com.cegepmv.game.hero.application.HeroOutputMapper;
import com.cegepmv.game.hero.application.ListHeroesUseCase;
import com.cegepmv.game.hero.application.OwnedHeroes;
import com.cegepmv.game.hero.application.UseItemUseCase;
import com.cegepmv.game.hero.domain.Dice;
import com.cegepmv.game.hero.domain.EquipmentGateway;
import com.cegepmv.game.hero.domain.GameGateway;
import com.cegepmv.game.hero.domain.HeroRepository;
import org.glassfish.jersey.server.ResourceConfig;

public class HeroInstaller {

    private final HeroRepository heroRepository;
    private final EquipmentGateway equipmentGateway;
    private final GameGateway gameGateway;
    private final Dice dice;

    public HeroInstaller(
            HeroRepository heroRepository, EquipmentGateway equipmentGateway, GameGateway gameGateway, Dice dice) {
        this.heroRepository = heroRepository;
        this.equipmentGateway = equipmentGateway;
        this.gameGateway = gameGateway;
        this.dice = dice;
    }

    public void install(ResourceConfig resourceConfig) {
        HeroOutputMapper outputMapper = new HeroOutputMapper();
        OwnedHeroes ownedHeroes = new OwnedHeroes(heroRepository);

        resourceConfig.register(
                new HeroResource(
                        new CreateHeroUseCase(heroRepository, equipmentGateway, outputMapper),
                        new ListHeroesUseCase(heroRepository, outputMapper),
                        new GetHeroUseCase(ownedHeroes, outputMapper),
                        new AddToInventoryUseCase(ownedHeroes, heroRepository, equipmentGateway, outputMapper),
                        new EquipmentSlotsUseCase(ownedHeroes, heroRepository, equipmentGateway, outputMapper),
                        new UseItemUseCase(ownedHeroes, heroRepository, equipmentGateway, dice),
                        new AttackUseCase(ownedHeroes, heroRepository, equipmentGateway, gameGateway, dice)));
        resourceConfig.register(new HeroExceptionMapper());
        resourceConfig.register(new AccessViolationMapper());
    }
}
