package com.cegepmv.game.hero.application;

import static com.cegepmv.game.hero.domain.HeroBuilder.aHero;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.hero.domain.exception.ForbiddenHeroException;
import com.cegepmv.game.hero.domain.exception.HeroNotFoundException;
import com.cegepmv.game.hero.infrastructure.InMemoryHeroRepository;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GetHeroUseCaseTest {

    private HeroRepository heroRepository;
    private GetHeroUseCase getHeroUseCase;

    @BeforeEach
    void createUseCase() {
        heroRepository = new InMemoryHeroRepository();
        getHeroUseCase = new GetHeroUseCase(new OwnedHeroes(heroRepository), new HeroOutputMapper());
    }

    @Test
    void givenOwnHero_whenGettingTheSheet_thenShowsAbilitiesHitPointsEquipmentAndInventory() {
        Hero hero = aHero().build();
        heroRepository.save(hero);

        HeroOutput sheet = getHeroUseCase.execute(new GetHeroQuery(hero.id().toString(), hero.playerId().toString()));

        assertEquals("Thorin", sheet.name());
        assertEquals(6, sheet.abilities().size());
        assertEquals(15, sheet.hitPoints().max());
        assertEquals("longsword", sheet.weapon().id());
        assertEquals(2, sheet.inventory().size());
    }

    @Test
    void givenHeroOfAnotherPlayer_whenGettingTheSheet_thenThrowsForbidden() {
        Hero hero = aHero().build();
        heroRepository.save(hero);

        assertThrows(
                ForbiddenHeroException.class,
                () -> getHeroUseCase.execute(new GetHeroQuery(hero.id().toString(), UUID.randomUUID().toString())));
    }

    @Test
    void givenUnknownHero_whenGettingTheSheet_thenThrowsHeroNotFound() {
        assertThrows(
                HeroNotFoundException.class,
                () ->
                        getHeroUseCase.execute(
                                new GetHeroQuery(UUID.randomUUID().toString(), UUID.randomUUID().toString())));
    }

    @Test
    void givenMalformedHeroId_whenGettingTheSheet_thenThrowsHeroNotFound() {
        assertThrows(
                HeroNotFoundException.class,
                () -> getHeroUseCase.execute(new GetHeroQuery("invalide", UUID.randomUUID().toString())));
    }
}
