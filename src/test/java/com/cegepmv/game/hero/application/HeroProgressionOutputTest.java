package com.cegepmv.game.hero.application;

import static com.cegepmv.game.hero.domain.HeroBuilder.aHero;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.infrastructure.InMemoryHeroRepository;
import org.junit.jupiter.api.Test;

class HeroProgressionOutputTest {

    @Test
    void givenHeroWithNewExperience_whenReadingSheetAndSummary_thenShowsProgress() {
        var heroes = new InMemoryHeroRepository();
        Hero hero = aHero().build();
        heroes.save(hero);
        hero.awardEliminationExperience();
        heroes.save(hero);

        Hero persisted = heroes.findById(hero.id()).orElseThrow();
        var mapper = new HeroOutputMapper();
        var sheet = mapper.toOutput(persisted);
        assertEquals(2, sheet.level());
        assertEquals(300, sheet.experience());
        assertEquals(new HeroOutput.HitPointsOutput(24, 24), sheet.hitPoints());
        assertEquals(2, mapper.toSummary(persisted).level());
    }
}
