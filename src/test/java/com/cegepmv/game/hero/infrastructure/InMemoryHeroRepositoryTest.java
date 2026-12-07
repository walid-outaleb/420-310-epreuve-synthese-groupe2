package com.cegepmv.game.hero.infrastructure;

import static com.cegepmv.game.hero.domain.HeroBuilder.aHero;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.hero.domain.exception.DuplicateHeroNameException;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InMemoryHeroRepositoryTest {

    private HeroRepository heroRepository;

    @BeforeEach
    void createRepository() {
        heroRepository = new InMemoryHeroRepository();
    }

    @Test
    void givenSavedHero_whenFindingById_thenReturnsIt() {
        Hero hero = aHero().build();
        heroRepository.save(hero);

        assertEquals(hero, heroRepository.findById(hero.id()).orElseThrow());
    }

    @Test
    void givenUnknownId_whenFindingById_thenIsEmpty() {
        assertTrue(heroRepository.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void givenSameNameWithDifferentCase_whenSaving_thenThrowsDuplicateName() {
        heroRepository.save(aHero().named("Thorin").build());

        assertThrows(DuplicateHeroNameException.class, () -> heroRepository.save(aHero().named("thorin").build()));
    }

    @Test
    void givenSameNameForAnotherPlayer_whenSaving_thenThrowsDuplicateName() {
        heroRepository.save(aHero().named("Thorin").build());

        assertThrows(
                DuplicateHeroNameException.class,
                () -> heroRepository.save(aHero().named("Thorin").ownedBy(UUID.randomUUID()).build()));
    }

    @Test
    void givenSavedHeroSavedAgain_whenSaving_thenItIsAnUpdateNotADuplicate() {
        Hero hero = aHero().build();
        heroRepository.save(hero);

        heroRepository.save(hero);

        assertEquals(1, heroRepository.findByPlayerId(hero.playerId()).size());
    }

    @Test
    void givenHeroesOfTwoPlayers_whenFindingByPlayer_thenReturnsOnlyHisOwnOldestFirst() {
        UUID owner = UUID.randomUUID();
        Hero first = aHero().named("Alpha").ownedBy(owner).build();
        Hero other = aHero().named("Beta").build();
        Hero second = aHero().named("Gamma").ownedBy(owner).build();
        heroRepository.save(first);
        heroRepository.save(other);
        heroRepository.save(second);

        assertEquals(List.of(first, second), heroRepository.findByPlayerId(owner));
    }
}
