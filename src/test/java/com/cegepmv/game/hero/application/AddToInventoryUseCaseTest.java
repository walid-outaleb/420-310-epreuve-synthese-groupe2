package com.cegepmv.game.hero.application;

import static com.cegepmv.game.hero.domain.HeroBuilder.aHero;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cegepmv.game.equipment.infrastructure.InMemoryEquipmentRepository;
import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.hero.domain.exception.EquipmentNotFoundException;
import com.cegepmv.game.hero.domain.exception.ForbiddenHeroException;
import com.cegepmv.game.hero.domain.exception.HeroNotFoundException;
import com.cegepmv.game.hero.domain.exception.InventoryFullException;
import com.cegepmv.game.hero.infrastructure.CatalogEquipmentGateway;
import com.cegepmv.game.hero.infrastructure.InMemoryHeroRepository;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AddToInventoryUseCaseTest {

    private HeroRepository heroRepository;
    private AddToInventoryUseCase addToInventoryUseCase;
    private Hero hero;

    @BeforeEach
    void createUseCase() {
        heroRepository = new InMemoryHeroRepository();
        addToInventoryUseCase =
                new AddToInventoryUseCase(
                        new OwnedHeroes(heroRepository),
                        heroRepository,
                        new CatalogEquipmentGateway(new InMemoryEquipmentRepository()),
                        new HeroOutputMapper());
        hero = aHero().build();
        heroRepository.save(hero);
    }

    @Test
    void givenCatalogItem_whenAdding_thenItAppearsAtTheEndOfTheInventory() {
        HeroOutput output = addToInventoryUseCase.execute(command("healing-potion"));

        assertEquals(3, output.inventory().size());
        assertEquals("healing-potion", output.inventory().get(2).id());
    }

    @Test
    void givenSameItemTwice_whenAdding_thenDuplicatesAreAllowed() {
        addToInventoryUseCase.execute(command("dagger"));

        HeroOutput output = addToInventoryUseCase.execute(command("dagger"));

        assertEquals(4, output.inventory().size());
    }

    @Test
    void givenAddedItem_whenReadingTheStoredHero_thenItIsPersisted() {
        addToInventoryUseCase.execute(command("axe"));

        assertEquals(3, heroRepository.findById(hero.id()).orElseThrow().inventory().size());
    }

    @Test
    void givenTenItems_whenAddingAnother_thenThrowsInventoryFull() {
        for (int count = 2; count < 10; count++) {
            addToInventoryUseCase.execute(command("healing-potion"));
        }

        assertThrows(InventoryFullException.class, () -> addToInventoryUseCase.execute(command("healing-potion")));
        assertEquals(10, heroRepository.findById(hero.id()).orElseThrow().inventory().size());
    }

    @Test
    void givenUnknownEquipment_whenAdding_thenThrowsEquipmentNotFound() {
        assertThrows(EquipmentNotFoundException.class, () -> addToInventoryUseCase.execute(command("fists")));
    }

    @Test
    void givenHeroOfAnotherPlayer_whenAdding_thenThrowsForbidden() {
        assertThrows(
                ForbiddenHeroException.class,
                () ->
                        addToInventoryUseCase.execute(
                                new AddToInventoryCommand(hero.id().toString(), UUID.randomUUID().toString(), "axe")));
    }

    @Test
    void givenUnknownHero_whenAdding_thenThrowsHeroNotFound() {
        assertThrows(
                HeroNotFoundException.class,
                () ->
                        addToInventoryUseCase.execute(
                                new AddToInventoryCommand(
                                        UUID.randomUUID().toString(), hero.playerId().toString(), "axe")));
    }

    private AddToInventoryCommand command(String equipmentId) {
        return new AddToInventoryCommand(hero.id().toString(), hero.playerId().toString(), equipmentId);
    }
}
