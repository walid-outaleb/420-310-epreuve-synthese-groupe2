package com.cegepmv.game.equipment;

import com.cegepmv.game.equipment.api.EquipmentExceptionMapper;
import com.cegepmv.game.equipment.api.EquipmentResource;
import com.cegepmv.game.equipment.application.EquipmentOutputMapper;
import com.cegepmv.game.equipment.application.GetEquipmentUseCase;
import com.cegepmv.game.equipment.application.ListEquipmentUseCase;
import com.cegepmv.game.equipment.domain.EquipmentRepository;
import com.cegepmv.game.equipment.infrastructure.InMemoryEquipmentRepository;
import org.glassfish.jersey.server.ResourceConfig;

public class EquipmentInstaller {

    private final EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();

    public EquipmentRepository equipmentRepository() {
        return equipmentRepository;
    }

    public void install(ResourceConfig resourceConfig) {
        EquipmentOutputMapper outputMapper = new EquipmentOutputMapper();
        resourceConfig.register(
                new EquipmentResource(
                        new ListEquipmentUseCase(equipmentRepository, outputMapper),
                        new GetEquipmentUseCase(equipmentRepository, outputMapper)));
        resourceConfig.register(new EquipmentExceptionMapper());
    }
}
