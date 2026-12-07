package com.cegepmv.game.hero.application;

import static com.cegepmv.game.hero.domain.HeroBuilder.aHero;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cegepmv.game.equipment.infrastructure.InMemoryEquipmentRepository;
import com.cegepmv.game.hero.domain.FixedDice;
import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.hero.domain.exception.EquipmentNotFoundException;
import com.cegepmv.game.hero.domain.exception.ForbiddenHeroException;
import com.cegepmv.game.hero.domain.exception.HeroOutOfCombatException;
import com.cegepmv.game.hero.domain.exception.ItemNotInInventoryException;
import com.cegepmv.game.hero.domain.exception.ItemNotUsableException;
import com.cegepmv.game.hero.infrastructure.CatalogEquipmentGateway;
import com.cegepmv.game.hero.infrastructure.InMemoryHeroRepository;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UseItemUseCaseTest {

    private HeroRepository heroRepository;
    private AddToInventoryUseCase addToInventory;
    private UseItemUseCase useItem;
    private Hero hero;

    @BeforeEach
    void createUseCases() {
        heroRepository = new InMemoryHeroRepository();
        OwnedHeroes ownedHeroes = new OwnedHeroes(heroRepository);
        CatalogEquipmentGateway gateway = new CatalogEquipmentGateway(new InMemoryEquipmentRepository());
        addToInventory = new AddToInventoryUseCase(ownedHeroes, heroRepository, gateway, new HeroOutputMapper());
        useItem = new UseItemUseCase(ownedHeroes, heroRepository, gateway, new FixedDice(5));
        hero = aHero().build();
        heroRepository.save(hero);
    }

    @Test
    void givenWoundedHero_whenDrinkingAPotion_thenHealsTheRollPlusTwo() {
        hero.takeDamage(10);
        addPotion();

        ItemUseOutput output = useItem.execute(command("healing-potion"));

        assertEquals("healing-potion", output.equipmentId());
        assertEquals(7, output.healed());
        assertEquals(12, output.hitPoints().current());
        assertEquals(15, output.hitPoints().max());
    }

    @Test
    void givenSlightlyWoundedHero_whenDrinkingAPotion_thenHealingIsCappedAtTheMaximum() {
        hero.takeDamage(3);
        addPotion();

        ItemUseOutput output = useItem.execute(command("healing-potion"));

        assertEquals(3, output.healed());
        assertEquals(15, output.hitPoints().current());
    }

    @Test
    void givenHealthyHero_whenDrinkingAPotion_thenHealsNothingButConsumesIt() {
        addPotion();

        ItemUseOutput output = useItem.execute(command("healing-potion"));

        assertEquals(0, output.healed());
        assertEquals(2, heroRepository.findById(hero.id()).orElseThrow().inventory().size());
    }

    @Test
    void givenTwoPotions_whenDrinkingOne_thenOnlyOneIsConsumed() {
        addPotion();
        addPotion();

        useItem.execute(command("healing-potion"));

        assertEquals(3, heroRepository.findById(hero.id()).orElseThrow().inventory().size());
    }

    @Test
    void givenHeroAtZeroHitPoints_whenDrinkingAPotion_thenThrowsOutOfCombat() {
        hero.takeDamage(100);
        addPotion();

        assertThrows(HeroOutOfCombatException.class, () -> useItem.execute(command("healing-potion")));
        assertEquals(3, heroRepository.findById(hero.id()).orElseThrow().inventory().size());
    }

    @Test
    void givenNoPotionInInventory_whenDrinking_thenThrowsItemNotInInventory() {
        assertThrows(ItemNotInInventoryException.class, () -> useItem.execute(command("healing-potion")));
    }

    @Test
    void givenWeaponInInventory_whenUsingIt_thenThrowsItemNotUsable() {
        assertThrows(ItemNotUsableException.class, () -> useItem.execute(command("longsword")));
    }

    @Test
    void givenUnknownEquipment_whenUsingIt_thenThrowsEquipmentNotFound() {
        assertThrows(EquipmentNotFoundException.class, () -> useItem.execute(command("fists")));
    }

    @Test
    void givenHeroOfAnotherPlayer_whenUsingAnItem_thenThrowsForbidden() {
        assertThrows(
                ForbiddenHeroException.class,
                () ->
                        useItem.execute(
                                new UseItemCommand(hero.id().toString(), UUID.randomUUID().toString(), "healing-potion")));
    }

    private void addPotion() {
        addToInventory.execute(
                new AddToInventoryCommand(hero.id().toString(), hero.playerId().toString(), "healing-potion"));
    }

    private UseItemCommand command(String equipmentId) {
        return new UseItemCommand(hero.id().toString(), hero.playerId().toString(), equipmentId);
    }
}
