package com.cegepmv.game.hero.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HeroRepository {

    void save(Hero hero);

    Optional<Hero> findById(UUID id);

    List<Hero> findByPlayerId(UUID playerId);
}
