package com.cegepmv.game.lobby.application;

import com.cegepmv.game.lobby.domain.HeroGateway;
import com.cegepmv.game.lobby.domain.HeroId;
import com.cegepmv.game.lobby.domain.HeroReference;
import com.cegepmv.game.lobby.domain.PlayerId;
import com.cegepmv.game.lobby.domain.exception.HeroNotFoundException;
import java.util.HashMap;
import java.util.Map;

class FakeHeroGateway implements HeroGateway {

    private final Map<String, HeroReference> heroes = new HashMap<>();

    FakeHeroGateway withHero(String heroId, String ownerId, String name) {
        heroes.put(heroId, new HeroReference(new HeroId(heroId), new PlayerId(ownerId), name));
        return this;
    }

    @Override
    public HeroReference fetchHero(HeroId heroId) {
        HeroReference hero = heroes.get(heroId.value());
        if (hero == null) {
            throw new HeroNotFoundException();
        }
        return hero;
    }
}
