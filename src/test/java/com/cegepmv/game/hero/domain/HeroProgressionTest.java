package com.cegepmv.game.hero.domain;

import static com.cegepmv.game.hero.domain.HeroBuilder.aHero;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class HeroProgressionTest {

    @Test
    void givenNewHero_whenFirstElimination_thenReachesLevelTwo() {
        Hero hero = aHero().build();

        assertEquals(300, hero.awardEliminationExperience());
        assertEquals(300, hero.experience());
        assertEquals(2, hero.level());
        assertEquals(new HitPoints(24, 24), hero.hitPoints());
    }

    @Test
    void givenWoundedHero_whenLevelingUp_thenGainsCurrentAndMaximumHitPoints() {
        Hero hero = aHero().build();
        hero.takeDamage(7);

        hero.awardEliminationExperience();

        assertEquals(new HitPoints(17, 24), hero.hitPoints());
    }

    @Test
    void givenSuccessiveEliminations_whenCrossingThresholds_thenGainsLevelsUpToFive() {
        Hero hero = aHero().build();
        award(hero, 2);
        assertProgress(hero, 600, 2, 24);
        award(hero, 1);
        assertProgress(hero, 900, 3, 33);
        award(hero, 5);
        assertProgress(hero, 2400, 3, 33);
        award(hero, 1);
        assertProgress(hero, 2700, 4, 42);
        award(hero, 12);
        assertProgress(hero, 6300, 4, 42);
        award(hero, 1);
        assertProgress(hero, 6600, 5, 51);
        award(hero, 3);
        assertProgress(hero, 7500, 5, 51);
    }

    @Test
    void givenRangerWithLowConstitution_whenLevelingUp_thenGainsOneHitPoint() {
        Hero hero = aHero().ofClass(HeroClass.RANGER).ofSpecies(Species.ELF)
                .withScores(new InitialAbilityScores(10, 10, 3, 10, 10, 10)).build();
        assertEquals(new HitPoints(6, 6), hero.hitPoints());

        hero.awardEliminationExperience();

        assertEquals(new HitPoints(7, 7), hero.hitPoints());
        assertEquals(2, hero.level());
    }

    private void award(Hero hero, int times) {
        for (int i = 0; i < times; i++) {
            hero.awardEliminationExperience();
        }
    }

    private void assertProgress(Hero hero, int experience, int level, int hitPoints) {
        assertEquals(experience, hero.experience());
        assertEquals(level, hero.level());
        assertEquals(new HitPoints(hitPoints, hitPoints), hero.hitPoints());
    }
}
