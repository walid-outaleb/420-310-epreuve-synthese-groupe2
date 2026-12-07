package com.cegepmv.game.hero.application;

import com.cegepmv.game.hero.application.HeroOutput.HitPointsOutput;
import com.cegepmv.game.hero.domain.Dice;
import com.cegepmv.game.hero.domain.EquipmentGateway;
import com.cegepmv.game.hero.domain.HealingRoll;
import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.hero.domain.ItemKind;
import com.cegepmv.game.hero.domain.ItemRef;

public class UseItemUseCase {

    private final OwnedHeroes ownedHeroes;
    private final HeroRepository heroRepository;
    private final EquipmentGateway equipmentGateway;
    private final Dice dice;

    public UseItemUseCase(
            OwnedHeroes ownedHeroes, HeroRepository heroRepository, EquipmentGateway equipmentGateway, Dice dice) {
        this.ownedHeroes = ownedHeroes;
        this.heroRepository = heroRepository;
        this.equipmentGateway = equipmentGateway;
        this.dice = dice;
    }

    public ItemUseOutput execute(UseItemCommand command) {
        Hero hero = ownedHeroes.fetch(command.heroId(), command.requesterId());
        ItemRef item = equipmentGateway.fetchItem(command.equipmentId());
        int healed = hero.drinkPotion(item, healingOf(item), dice);
        heroRepository.save(hero);
        return new ItemUseOutput(
                item.id(), healed, new HitPointsOutput(hero.hitPoints().current(), hero.hitPoints().max()));
    }

    private HealingRoll healingOf(ItemRef item) {
        return item.kind() == ItemKind.POTION ? equipmentGateway.healingOf(item.id()) : null;
    }
}
