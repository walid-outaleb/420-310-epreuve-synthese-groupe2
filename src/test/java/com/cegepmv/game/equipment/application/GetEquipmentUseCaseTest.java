package com.cegepmv.game.equipment.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cegepmv.game.equipment.domain.exception.EquipmentNotFoundException;
import com.cegepmv.game.equipment.infrastructure.InMemoryEquipmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GetEquipmentUseCaseTest {

    private GetEquipmentUseCase getEquipmentUseCase;

    @BeforeEach
    void createUseCase() {
        getEquipmentUseCase = new GetEquipmentUseCase(new InMemoryEquipmentRepository(), new EquipmentOutputMapper());
    }

    @Test
    void givenKnownEquipment_whenGettingIt_thenShowsTheSameDetailAsTheCatalog() {
        EquipmentOutput chainMail = getEquipmentUseCase.execute(new GetEquipmentQuery("chain-mail"));

        assertEquals("Armure de mailles", chainMail.name());
        assertEquals("ARMOR", chainMail.type());
        assertEquals("HEAVY", chainMail.category());
        assertEquals(16, chainMail.baseArmorClass().intValue());
    }

    @Test
    void givenUnknownEquipment_whenGettingIt_thenThrowsEquipmentNotFound() {
        assertThrows(
                EquipmentNotFoundException.class, () -> getEquipmentUseCase.execute(new GetEquipmentQuery("fists")));
    }
}
