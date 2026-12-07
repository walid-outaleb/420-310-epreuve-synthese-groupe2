package com.cegepmv.game.hero.application;

import static com.cegepmv.game.hero.domain.HeroBuilder.aHero;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.hero.infrastructure.InMemoryHeroRepository;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ListHeroesUseCaseTest {

    private HeroRepository heroRepository;
    private ListHeroesUseCase listHeroesUseCase;

    @BeforeEach
    void createUseCase() {
        heroRepository = new InMemoryHeroRepository();
        listHeroesUseCase = new ListHeroesUseCase(heroRepository, new HeroOutputMapper());
    }

    @Test
    void givenPlayerWithTwoHeroes_whenListing_thenShowsOnlyHisOwnOldestFirst() {
        UUID owner = UUID.randomUUID();
        heroRepository.save(aHero().named("Thorin").ownedBy(owner).build());
        heroRepository.save(aHero().named("Intrus").build());
        heroRepository.save(aHero().named("Jean Pierre").ownedBy(owner).build());

        List<HeroSummaryOutput> heroes = listHeroesUseCase.execute(owner.toString());

        assertEquals(List.of("Thorin", "Jean Pierre"), heroes.stream().map(HeroSummaryOutput::name).toList());
    }

    @Test
    void givenHero_whenListing_thenShowsNameSpeciesClassAndLevel() {
        UUID owner = UUID.randomUUID();
        heroRepository.save(aHero().named("Thorin").ownedBy(owner).build());

        HeroSummaryOutput summary = listHeroesUseCase.execute(owner.toString()).getFirst();

        assertEquals("DWARF", summary.species());
        assertEquals("WARRIOR", summary.heroClass());
        assertEquals(1, summary.level());
    }

    @Test
    void givenPlayerWithoutHeroes_whenListing_thenReturnsAnEmptyList() {
        assertEquals(List.of(), listHeroesUseCase.execute(UUID.randomUUID().toString()));
    }
}
