package com.cegepmv.game.game.infrastructure;

import com.cegepmv.game.game.domain.HeroGateway;
import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroRepository;
import java.util.UUID;

public class HeroModuleGateway implements HeroGateway {

    private final HeroRepository heroes;

    public HeroModuleGateway(HeroRepository heroes) {
        this.heroes = heroes;
    }

    @Override
    public HeroSnapshot fetchHero(String heroId) {
        Hero hero = heroes.findById(UUID.fromString(heroId)).orElseThrow();
        return new HeroSnapshot(
                hero.name().value(), hero.level(), hero.hitPoints().current(), hero.maxHitPoints());
    }
}
