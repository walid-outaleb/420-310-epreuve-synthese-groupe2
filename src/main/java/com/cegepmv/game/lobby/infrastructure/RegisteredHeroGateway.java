package com.cegepmv.game.lobby.infrastructure;

import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.lobby.domain.HeroGateway;
import com.cegepmv.game.lobby.domain.HeroId;
import com.cegepmv.game.lobby.domain.HeroReference;
import com.cegepmv.game.lobby.domain.PlayerId;
import com.cegepmv.game.lobby.domain.exception.HeroNotFoundException;
import java.util.UUID;

public class RegisteredHeroGateway implements HeroGateway {

    private final HeroRepository heroes;

    public RegisteredHeroGateway(HeroRepository heroes) {
        this.heroes = heroes;
    }

    @Override
    public HeroReference fetchHero(HeroId heroId) {
        UUID id;
        try {
            id = UUID.fromString(heroId.value());
        } catch (IllegalArgumentException exception) {
            throw new HeroNotFoundException();
        }
        return heroes.findById(id)
                .map(hero -> new HeroReference(
                        heroId, new PlayerId(hero.playerId().toString()), hero.name().value()))
                .orElseThrow(HeroNotFoundException::new);
    }
}
