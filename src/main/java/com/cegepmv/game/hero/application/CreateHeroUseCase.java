package com.cegepmv.game.hero.application;

import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroRepository;

public class CreateHeroUseCase {
    private final PlayerGateway players;
    private final HeroRepository heroes;

    public CreateHeroUseCase(PlayerGateway players, HeroRepository heroes) {
        this.players = players;
        this.heroes = heroes;
    }

    public Hero execute(CreateHeroCommand command) {
        if (!players.exists(command.playerId())) {
            throw new PlayerNotFoundException();
        }
        Hero hero = Hero.create(command.playerId(), command.name(), command.species(),
                command.heroClass(), command.abilityScores());
        heroes.save(hero);
        return hero;
    }
}
