package com.cegepmv.game.hero.application;

import static com.cegepmv.game.hero.domain.HeroBuilder.aHero;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cegepmv.game.equipment.infrastructure.InMemoryEquipmentRepository;
import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.HeroClass;
import com.cegepmv.game.hero.domain.HeroRepository;
import com.cegepmv.game.hero.domain.exception.EquipmentNotAllowedException;
import com.cegepmv.game.hero.domain.exception.EquipmentNotFoundException;
import com.cegepmv.game.hero.domain.exception.ForbiddenHeroException;
import com.cegepmv.game.hero.domain.exception.ItemNotInInventoryException;
import com.cegepmv.game.hero.infrastructure.CatalogEquipmentGateway;
import com.cegepmv.game.hero.infrastructure.InMemoryHeroRepository;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EquipmentSlotsUseCaseTest {

    private HeroRepository heroRepository;
    private AddToInventoryUseCase addToInventory;
    private EquipmentSlotsUseCase slots;
    private Hero warrior;

    @BeforeEach
    void createUseCases() {
        heroRepository = new InMemoryHeroRepository();
        OwnedHeroes ownedHeroes = new OwnedHeroes(heroRepository);
        CatalogEquipmentGateway gateway = new CatalogEquipmentGateway(new InMemoryEquipmentRepository());
        HeroOutputMapper mapper = new HeroOutputMapper();
        addToInventory = new AddToInventoryUseCase(ownedHeroes, heroRepository, gateway, mapper);
        slots = new EquipmentSlotsUseCase(ownedHeroes, heroRepository, gateway, mapper);
        warrior = aHero().build();
        heroRepository.save(warrior);
    }

    @Test
    void givenAxeInInventory_whenWarriorEquipsIt_thenItReplacesTheWeaponAndStaysInInventory() {
        addToInventory.execute(new AddToInventoryCommand(id(), owner(), "axe"));

        HeroOutput output = slots.equip(equip(EquipmentSlot.WEAPON, "axe"));

        assertEquals("axe", output.weapon().id());
        assertEquals(3, output.inventory().size());
    }

    @Test
    void givenLeatherArmorInInventory_whenWarriorEquipsIt_thenItReplacesTheArmor() {
        addToInventory.execute(new AddToInventoryCommand(id(), owner(), "leather-armor"));

        HeroOutput output = slots.equip(equip(EquipmentSlot.ARMOR, "leather-armor"));

        assertEquals("leather-armor", output.armor().id());
    }

    @Test
    void givenItemNotInInventory_whenEquipping_thenThrowsItemNotInInventory() {
        assertThrows(ItemNotInInventoryException.class, () -> slots.equip(equip(EquipmentSlot.WEAPON, "axe")));
    }

    @Test
    void givenBowInInventoryOfAWarrior_whenEquipping_thenThrowsEquipmentNotAllowed() {
        addToInventory.execute(new AddToInventoryCommand(id(), owner(), "bow"));

        assertThrows(EquipmentNotAllowedException.class, () -> slots.equip(equip(EquipmentSlot.WEAPON, "bow")));
    }

    @Test
    void givenArmorInInventory_whenEquippingItAsAWeapon_thenThrowsEquipmentNotAllowed() {
        assertThrows(EquipmentNotAllowedException.class, () -> slots.equip(equip(EquipmentSlot.WEAPON, "chain-mail")));
    }

    @Test
    void givenChainMailInInventoryOfARanger_whenEquipping_thenThrowsEquipmentNotAllowed() {
        Hero ranger = aHero().named("Eldrin").ofClass(HeroClass.RANGER).build();
        heroRepository.save(ranger);
        addToInventory.execute(new AddToInventoryCommand(ranger.id().toString(), ranger.playerId().toString(), "chain-mail"));

        assertThrows(
                EquipmentNotAllowedException.class,
                () ->
                        slots.equip(
                                new EquipCommand(
                                        ranger.id().toString(),
                                        ranger.playerId().toString(),
                                        EquipmentSlot.ARMOR,
                                        "chain-mail")));
    }

    @Test
    void givenUnknownEquipment_whenEquipping_thenThrowsEquipmentNotFound() {
        assertThrows(EquipmentNotFoundException.class, () -> slots.equip(equip(EquipmentSlot.WEAPON, "fists")));
    }

    @Test
    void givenHeroOfAnotherPlayer_whenEquipping_thenThrowsForbidden() {
        assertThrows(
                ForbiddenHeroException.class,
                () ->
                        slots.equip(
                                new EquipCommand(id(), UUID.randomUUID().toString(), EquipmentSlot.WEAPON, "longsword")));
    }

    @Test
    void givenEquippedWeapon_whenUnequipping_thenSlotIsEmptyAndInventoryKeepsIt() {
        HeroOutput output = slots.unequip(new UnequipCommand(id(), owner(), EquipmentSlot.WEAPON));

        assertNull(output.weapon());
        assertEquals(2, output.inventory().size());
    }

    @Test
    void givenEquippedArmor_whenUnequippingTwice_thenStaysEmpty() {
        slots.unequip(new UnequipCommand(id(), owner(), EquipmentSlot.ARMOR));

        HeroOutput output = slots.unequip(new UnequipCommand(id(), owner(), EquipmentSlot.ARMOR));

        assertNull(output.armor());
    }

    @Test
    void givenUnequippedWeapon_whenEquippingItAgain_thenItIsBack() {
        slots.unequip(new UnequipCommand(id(), owner(), EquipmentSlot.WEAPON));

        HeroOutput output = slots.equip(equip(EquipmentSlot.WEAPON, "longsword"));

        assertEquals("longsword", output.weapon().id());
    }

    @Test
    void givenHeroOfAnotherPlayer_whenUnequipping_thenThrowsForbidden() {
        assertThrows(
                ForbiddenHeroException.class,
                () -> slots.unequip(new UnequipCommand(id(), UUID.randomUUID().toString(), EquipmentSlot.WEAPON)));
    }

    private EquipCommand equip(EquipmentSlot slot, String equipmentId) {
        return new EquipCommand(id(), owner(), slot, equipmentId);
    }

    private String id() {
        return warrior.id().toString();
    }

    private String owner() {
        return warrior.playerId().toString();
    }
}
