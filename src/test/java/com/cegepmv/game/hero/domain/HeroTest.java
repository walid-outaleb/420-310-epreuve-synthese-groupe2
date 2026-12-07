package com.cegepmv.game.hero.domain;

import static com.cegepmv.game.hero.domain.HeroBuilder.BOW;
import static com.cegepmv.game.hero.domain.HeroBuilder.CHAIN_MAIL;
import static com.cegepmv.game.hero.domain.HeroBuilder.LEATHER_ARMOR;
import static com.cegepmv.game.hero.domain.HeroBuilder.LONGSWORD;
import static com.cegepmv.game.hero.domain.HeroBuilder.aHero;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class HeroTest {

    @Test
    void givenNewHero_whenReadingProgress_thenIsLevelOneWithoutExperience() {
        Hero hero = aHero().build();

        assertEquals(1, hero.level());
        assertEquals(0, hero.experience());
    }

    @Test
    void givenDwarfWarriorThorin_whenCreated_thenHasFifteenHitPointsAtFull() {
        Hero hero = aHero().build();

        assertEquals(new HitPoints(15, 15), hero.hitPoints());
        assertEquals(15, hero.maxHitPoints());
    }

    @Test
    void givenSpecies_whenCreated_thenScoresIncludeTheSpeciesBonus() {
        Hero hero = aHero().build();

        assertEquals(new AbilityScores(16, 12, 16, 8, 10, 10), hero.abilities());
    }

    @Test
    void givenWarrior_whenCreated_thenLongswordAndChainMailAreEquippedAndInInventory() {
        Hero hero = aHero().ofClass(HeroClass.WARRIOR).build();

        assertEquals(LONGSWORD, hero.weapon().orElseThrow());
        assertEquals(CHAIN_MAIL, hero.armor().orElseThrow());
        assertEquals(List.of(LONGSWORD, CHAIN_MAIL), hero.inventory());
    }

    @Test
    void givenRanger_whenCreated_thenBowAndLeatherArmorAreEquippedAndInInventory() {
        Hero hero = aHero().ofClass(HeroClass.RANGER).build();

        assertEquals(BOW, hero.weapon().orElseThrow());
        assertEquals(LEATHER_ARMOR, hero.armor().orElseThrow());
        assertEquals(List.of(BOW, LEATHER_ARMOR), hero.inventory());
    }

    @Test
    void givenHeroOfAPlayer_whenAskingOwnership_thenOnlyHisOwnerMatches() {
        UUID owner = UUID.randomUUID();
        Hero hero = aHero().ownedBy(owner).build();

        assertTrue(hero.belongsTo(owner));
        assertFalse(hero.belongsTo(UUID.randomUUID()));
    }

    @Test
    void givenTwoHeroes_whenComparing_thenIdentityIsTheId() {
        Hero hero = aHero().build();

        assertEquals(hero, hero);
        assertFalse(hero.equals(aHero().build()));
    }
}
