package com.cegepmv.game.equipment.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.cegepmv.game.equipment.infrastructure.InMemoryEquipmentRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ListEquipmentUseCaseTest {

    private ListEquipmentUseCase listEquipmentUseCase;

    @BeforeEach
    void createUseCase() {
        listEquipmentUseCase =
                new ListEquipmentUseCase(new InMemoryEquipmentRepository(), new EquipmentOutputMapper());
    }

    @Test
    void givenCatalog_whenListing_thenReturnsTheNineEquipments() {
        assertEquals(9, listEquipmentUseCase.execute().size());
    }

    @Test
    void givenWeapon_whenListing_thenShowsDamageDieAndAbilityOnly() {
        EquipmentOutput longsword = listEquipmentUseCase.execute().getFirst();

        assertEquals(
                List.of("longsword", "Épée longue", "WEAPON", "1d8", "STRENGTH"),
                List.of(
                        longsword.id(),
                        longsword.name(),
                        longsword.type(),
                        longsword.damageDie(),
                        longsword.ability()));
        assertNull(longsword.category());
        assertNull(longsword.healing());
    }

    @Test
    void givenArmorWithoutAbility_whenListing_thenAbilityIsNull() {
        EquipmentOutput chainMail =
                listEquipmentUseCase.execute().stream()
                        .filter(equipment -> equipment.id().equals("chain-mail"))
                        .findFirst()
                        .orElseThrow();

        assertEquals("HEAVY", chainMail.category());
        assertEquals(16, chainMail.baseArmorClass().intValue());
        assertNull(chainMail.ability());
    }

    @Test
    void givenPotion_whenListing_thenShowsHealing() {
        EquipmentOutput potion = listEquipmentUseCase.execute().getLast();

        assertEquals("POTION", potion.type());
        assertEquals("2d4 + 2", potion.healing());
    }
}
