package com.cegepmv.game.hero.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cegepmv.game.equipment.infrastructure.InMemoryEquipmentRepository;
import com.cegepmv.game.hero.application.HeroOutput.ItemOutput;
import com.cegepmv.game.hero.domain.HeroClass;
import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.hero.domain.Species;
import com.cegepmv.game.hero.domain.exception.DuplicateHeroNameException;
import com.cegepmv.game.hero.domain.exception.InvalidAbilityScoreException;
import com.cegepmv.game.hero.domain.exception.InvalidHeroNameException;
import com.cegepmv.game.hero.infrastructure.CatalogEquipmentGateway;
import com.cegepmv.game.hero.infrastructure.InMemoryHeroRepository;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CreateHeroUseCaseTest {

    private static final String PLAYER_ID = UUID.randomUUID().toString();

    private HeroRepository heroRepository;
    private CreateHeroUseCase createHeroUseCase;

    @BeforeEach
    void createUseCase() {
        heroRepository = new InMemoryHeroRepository();
        createHeroUseCase =
                new CreateHeroUseCase(
                        heroRepository,
                        new CatalogEquipmentGateway(new InMemoryEquipmentRepository()),
                        new HeroOutputMapper());
    }

    @Test
    void givenThorinTheDwarfWarrior_whenCreating_thenSheetMatchesTheClientExample() {
        HeroOutput hero = createHeroUseCase.execute(thorin());

        assertEquals("Thorin", hero.name());
        assertEquals("DWARF", hero.species());
        assertEquals("WARRIOR", hero.heroClass());
        assertEquals(1, hero.level());
        assertEquals(0, hero.experience());
        assertEquals(new HeroOutput.HitPointsOutput(15, 15), hero.hitPoints());
        assertEquals(16, hero.abilities().get(0).score());
        assertEquals(3, hero.abilities().get(0).modifier());
        assertEquals(-1, hero.abilities().get(3).modifier());
    }

    @Test
    void givenWarrior_whenCreating_thenStartingEquipmentIsEquippedAndInInventory() {
        HeroOutput hero = createHeroUseCase.execute(thorin());

        assertEquals(new ItemOutput("longsword", "Épée longue"), hero.weapon());
        assertEquals(new ItemOutput("chain-mail", "Armure de mailles"), hero.armor());
        assertEquals(
                List.of(new ItemOutput("longsword", "Épée longue"), new ItemOutput("chain-mail", "Armure de mailles")),
                hero.inventory());
    }

    @Test
    void givenRanger_whenCreating_thenStartsWithBowAndLeatherArmor() {
        HeroOutput hero =
                createHeroUseCase.execute(
                        new CreateHeroCommand(PLAYER_ID, "Eldrin", Species.ELF, HeroClass.RANGER, 10, 10, 10, 10, 10, 10));

        assertEquals("bow", hero.weapon().id());
        assertEquals("leather-armor", hero.armor().id());
    }

    @Test
    void givenCreatedHero_whenFetchingTheRepository_thenItBelongsToThePlayer() {
        HeroOutput hero = createHeroUseCase.execute(thorin());

        assertEquals(
                PLAYER_ID,
                heroRepository.findById(UUID.fromString(hero.id())).orElseThrow().playerId().toString());
    }

    @Test
    void givenNameAlreadyUsedWithAnotherCase_whenCreating_thenThrowsNameTaken() {
        createHeroUseCase.execute(thorin());

        assertThrows(
                DuplicateHeroNameException.class,
                () ->
                        createHeroUseCase.execute(
                                new CreateHeroCommand(
                                        UUID.randomUUID().toString(),
                                        "thorin",
                                        Species.HUMAN,
                                        HeroClass.WARRIOR,
                                        10,
                                        10,
                                        10,
                                        10,
                                        10,
                                        10)));
    }

    @Test
    void givenInvalidName_whenCreating_thenThrowsInvalidNameAndNoHeroIsCreated() {
        assertThrows(
                InvalidHeroNameException.class,
                () ->
                        createHeroUseCase.execute(
                                new CreateHeroCommand(PLAYER_ID, "Mage123", Species.HUMAN, HeroClass.WARRIOR, 10, 10, 10, 10, 10, 10)));
        assertEquals(0, heroRepository.findByPlayerId(UUID.fromString(PLAYER_ID)).size());
    }

    @Test
    void givenScoreOutOfRange_whenCreating_thenThrowsInvalidAbilityScore() {
        assertThrows(
                InvalidAbilityScoreException.class,
                () ->
                        createHeroUseCase.execute(
                                new CreateHeroCommand(PLAYER_ID, "Thorin", Species.DWARF, HeroClass.WARRIOR, 19, 10, 10, 10, 10, 10)));
    }

    private static CreateHeroCommand thorin() {
        return new CreateHeroCommand(PLAYER_ID, "Thorin", Species.DWARF, HeroClass.WARRIOR, 15, 12, 14, 8, 10, 10);
    }
}
