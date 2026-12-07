package com.cegepmv.game.equipment.application;

import com.cegepmv.game.equipment.domain.EquipmentRepository;
import java.util.List;

public class ListEquipmentUseCase {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentOutputMapper outputMapper;

    public ListEquipmentUseCase(EquipmentRepository equipmentRepository, EquipmentOutputMapper outputMapper) {
        this.equipmentRepository = equipmentRepository;
        this.outputMapper = outputMapper;
    }

    public List<EquipmentOutput> execute() {
        return equipmentRepository.findAll().stream().map(outputMapper::toOutput).toList();
    }
}
