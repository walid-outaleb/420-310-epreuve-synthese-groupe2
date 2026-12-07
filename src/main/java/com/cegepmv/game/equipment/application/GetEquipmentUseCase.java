package com.cegepmv.game.equipment.application;

import com.cegepmv.game.equipment.domain.EquipmentId;
import com.cegepmv.game.equipment.domain.EquipmentRepository;

public class GetEquipmentUseCase {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentOutputMapper outputMapper;

    public GetEquipmentUseCase(EquipmentRepository equipmentRepository, EquipmentOutputMapper outputMapper) {
        this.equipmentRepository = equipmentRepository;
        this.outputMapper = outputMapper;
    }

    public EquipmentOutput execute(GetEquipmentQuery query) {
        return outputMapper.toOutput(equipmentRepository.fetchById(new EquipmentId(query.equipmentId())));
    }
}
