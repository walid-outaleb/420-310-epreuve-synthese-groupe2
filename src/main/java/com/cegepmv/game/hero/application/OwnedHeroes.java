package com.cegepmv.game.hero.application;

import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.hero.domain.exception.ForbiddenHeroException;
import com.cegepmv.game.hero.domain.exception.HeroNotFoundException;
import java.util.UUID;

public class OwnedHeroes {

    private final HeroRepository heroRepository;

    public OwnedHeroes(HeroRepository heroRepository) {
        this.heroRepository = heroRepository;
    }

    public Hero fetch(String heroId, String requesterId) {
        Hero hero = heroRepository.findById(parse(heroId)).orElseThrow(HeroNotFoundException::new);
        if (!hero.belongsTo(UUID.fromString(requesterId))) {
            throw new ForbiddenHeroException();
        }
        return hero;
    }

    private static UUID parse(String heroId) {
        try {
            return UUID.fromString(heroId);
        } catch (IllegalArgumentException exception) {
            throw new HeroNotFoundException();
        }
    }
}
