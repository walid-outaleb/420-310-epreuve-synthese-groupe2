package com.cegepmv.game.hero.application;

import com.cegepmv.game.hero.domain.EquipmentGateway;
import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroName;
import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.hero.domain.InitialAbilityScores;
import java.util.UUID;

public class CreateHeroUseCase {

    private final HeroRepository heroRepository;
    private final EquipmentGateway equipmentGateway;
    private final HeroOutputMapper outputMapper;

    public CreateHeroUseCase(
            HeroRepository heroRepository, EquipmentGateway equipmentGateway, HeroOutputMapper outputMapper) {
        this.heroRepository = heroRepository;
        this.equipmentGateway = equipmentGateway;
        this.outputMapper = outputMapper;
    }

    public HeroOutput execute(CreateHeroCommand command) {
        HeroName name = new HeroName(command.name());
        InitialAbilityScores scores =
                new InitialAbilityScores(
                        command.strength(),
                        command.dexterity(),
                        command.constitution(),
                        command.intelligence(),
                        command.wisdom(),
                        command.charisma());
        Hero hero =
                Hero.create(
                        UUID.fromString(command.playerId()),
                        name,
                        command.species(),
                        command.heroClass(),
                        scores,
                        equipmentGateway.fetchItem(command.heroClass().startingWeaponId()),
                        equipmentGateway.fetchItem(command.heroClass().startingArmorId()));
        heroRepository.save(hero);
        return outputMapper.toOutput(hero);
    }
}
