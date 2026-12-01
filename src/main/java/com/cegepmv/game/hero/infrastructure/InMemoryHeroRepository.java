package com.cegepmv.game.hero.infrastructure;

import com.cegepmv.game.hero.domain.DuplicateHeroNameException;
import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroName;
import com.cegepmv.game.hero.domain.HeroRepository;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class InMemoryHeroRepository implements HeroRepository {
    private final Map<UUID, Hero> heroes = new HashMap<>();
    private final Set<HeroName> names = new HashSet<>();

    @Override
    public synchronized void save(Hero hero) {
        if (heroes.containsKey(hero.id())) {
            throw new IllegalStateException("Identifiant de héros déjà utilisé.");
        }
        if (!names.add(hero.name())) {
            throw new DuplicateHeroNameException();
        }
        heroes.put(hero.id(), hero);
    }

    @Override
    public synchronized Optional<Hero> findById(UUID id) {
        return Optional.ofNullable(heroes.get(id));
    }
}
