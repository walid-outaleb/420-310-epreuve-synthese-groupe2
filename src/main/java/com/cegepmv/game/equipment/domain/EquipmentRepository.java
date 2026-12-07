package com.cegepmv.game.equipment.domain;

import java.util.List;

public interface EquipmentRepository {

    List<Equipment> findAll();

    Equipment fetchById(EquipmentId id);
}
