package com.cegepmv.game.equipment.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.equipment.domain.Ability;
import com.cegepmv.game.equipment.domain.Armor;
import com.cegepmv.game.equipment.domain.ArmorCategory;
import com.cegepmv.game.equipment.domain.Equipment;
import com.cegepmv.game.equipment.domain.EquipmentId;
import com.cegepmv.game.equipment.domain.EquipmentRepository;
import com.cegepmv.game.equipment.domain.EquipmentType;
import com.cegepmv.game.equipment.domain.Potion;
import com.cegepmv.game.equipment.domain.Weapon;
import com.cegepmv.game.equipment.domain.exception.EquipmentNotFoundException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InMemoryEquipmentRepositoryTest {

    private EquipmentRepository equipmentRepository;

    @BeforeEach
    void createRepository() {
        equipmentRepository = new InMemoryEquipmentRepository();
    }

    @Test
    void givenCatalog_whenListingEverything_thenContainsSixWeaponsTwoArmorsAndOnePotion() {
        List<Equipment> catalog = equipmentRepository.findAll();

        assertEquals(9, catalog.size());
        assertEquals(6L, catalog.stream().filter(equipment -> equipment.type() == EquipmentType.WEAPON).count());
        assertEquals(2L, catalog.stream().filter(equipment -> equipment.type() == EquipmentType.ARMOR).count());
        assertEquals(1L, catalog.stream().filter(equipment -> equipment.type() == EquipmentType.POTION).count());
    }

    @Test
    void givenCatalog_whenListingEverything_thenIdsAreTheOnesOfTheClient() {
        List<String> ids = equipmentRepository.findAll().stream().map(equipment -> equipment.id().value()).toList();

        assertEquals(
                List.of(
                        "longsword",
                        "axe",
                        "mace",
                        "dagger",
                        "bow",
                        "staff",
                        "leather-armor",
                        "chain-mail",
                        "healing-potion"),
                ids);
    }

    @Test
    void givenDagger_whenFetchingIt_thenIsOneDFourOnDexterity() {
        Weapon dagger = (Weapon) equipmentRepository.fetchById(new EquipmentId("dagger"));

        assertEquals("Dague", dagger.name());
        assertEquals("1d4", dagger.damage().notation());
        assertEquals(Ability.DEXTERITY, dagger.ability());
    }

    @Test
    void givenAxe_whenFetchingIt_thenIsOneDTenOnStrength() {
        Weapon axe = (Weapon) equipmentRepository.fetchById(new EquipmentId("axe"));

        assertEquals("1d10", axe.damage().notation());
        assertEquals(Ability.STRENGTH, axe.ability());
    }

    @Test
    void givenLeatherArmor_whenFetchingIt_thenIsLightElevenWithDexterity() {
        Armor leather = (Armor) equipmentRepository.fetchById(new EquipmentId("leather-armor"));

        assertEquals(ArmorCategory.LIGHT, leather.category());
        assertEquals(11, leather.baseArmorClass());
        assertEquals(Ability.DEXTERITY, leather.ability().orElseThrow());
    }

    @Test
    void givenChainMail_whenFetchingIt_thenIsHeavySixteenWithNoAbility() {
        Armor chainMail = (Armor) equipmentRepository.fetchById(new EquipmentId("chain-mail"));

        assertEquals(ArmorCategory.HEAVY, chainMail.category());
        assertEquals(16, chainMail.baseArmorClass());
        assertTrue(chainMail.ability().isEmpty());
    }

    @Test
    void givenHealingPotion_whenFetchingIt_thenHealsTwoDFourPlusTwo() {
        Potion potion = (Potion) equipmentRepository.fetchById(new EquipmentId("healing-potion"));

        assertEquals("2d4 + 2", potion.healing().notation());
    }

    @Test
    void givenUnknownId_whenFetching_thenThrowsEquipmentNotFound() {
        assertThrows(EquipmentNotFoundException.class, () -> equipmentRepository.fetchById(new EquipmentId("fists")));
    }
}
