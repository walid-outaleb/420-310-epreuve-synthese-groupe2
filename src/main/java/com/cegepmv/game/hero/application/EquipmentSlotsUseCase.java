package com.cegepmv.game.hero.application;

import com.cegepmv.game.hero.domain.EquipmentGateway;
import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.hero.domain.ItemRef;

public class EquipmentSlotsUseCase {

    private final OwnedHeroes ownedHeroes;
    private final HeroRepository heroRepository;
    private final EquipmentGateway equipmentGateway;
    private final HeroOutputMapper outputMapper;

    public EquipmentSlotsUseCase(
            OwnedHeroes ownedHeroes,
            HeroRepository heroRepository,
            EquipmentGateway equipmentGateway,
            HeroOutputMapper outputMapper) {
        this.ownedHeroes = ownedHeroes;
        this.heroRepository = heroRepository;
        this.equipmentGateway = equipmentGateway;
        this.outputMapper = outputMapper;
    }

    public HeroOutput equip(EquipCommand command) {
        Hero hero = ownedHeroes.fetch(command.heroId(), command.requesterId());
        ItemRef item = equipmentGateway.fetchItem(command.equipmentId());
        switch (command.slot()) {
            case WEAPON -> hero.equipWeapon(item);
            case ARMOR -> hero.equipArmor(item);
        }
        heroRepository.save(hero);
        return outputMapper.toOutput(hero);
    }

    public HeroOutput unequip(UnequipCommand command) {
        Hero hero = ownedHeroes.fetch(command.heroId(), command.requesterId());
        switch (command.slot()) {
            case WEAPON -> hero.unequipWeapon();
            case ARMOR -> hero.unequipArmor();
        }
        heroRepository.save(hero);
        return outputMapper.toOutput(hero);
    }
}
