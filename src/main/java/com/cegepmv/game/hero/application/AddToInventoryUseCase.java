package com.cegepmv.game.hero.application;

import com.cegepmv.game.hero.domain.EquipmentGateway;
import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroRepository;

public class AddToInventoryUseCase {

    private final OwnedHeroes ownedHeroes;
    private final HeroRepository heroRepository;
    private final EquipmentGateway equipmentGateway;
    private final HeroOutputMapper outputMapper;

    public AddToInventoryUseCase(
            OwnedHeroes ownedHeroes,
            HeroRepository heroRepository,
            EquipmentGateway equipmentGateway,
            HeroOutputMapper outputMapper) {
        this.ownedHeroes = ownedHeroes;
        this.heroRepository = heroRepository;
        this.equipmentGateway = equipmentGateway;
        this.outputMapper = outputMapper;
    }

    public HeroOutput execute(AddToInventoryCommand command) {
        Hero hero = ownedHeroes.fetch(command.heroId(), command.requesterId());
        hero.addToInventory(equipmentGateway.fetchItem(command.equipmentId()));
        heroRepository.save(hero);
        return outputMapper.toOutput(hero);
    }
}
