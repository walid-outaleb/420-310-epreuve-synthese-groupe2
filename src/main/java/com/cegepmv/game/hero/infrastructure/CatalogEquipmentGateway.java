package com.cegepmv.game.hero.infrastructure;

import com.cegepmv.game.equipment.domain.Equipment;
import com.cegepmv.game.equipment.domain.EquipmentId;
import com.cegepmv.game.equipment.domain.EquipmentRepository;
import com.cegepmv.game.equipment.domain.Potion;
import com.cegepmv.game.hero.domain.EquipmentGateway;
import com.cegepmv.game.hero.domain.HealingRoll;
import com.cegepmv.game.hero.domain.ItemKind;
import com.cegepmv.game.hero.domain.ItemRef;
import com.cegepmv.game.hero.domain.exception.EquipmentNotFoundException;

public class CatalogEquipmentGateway implements EquipmentGateway {

    private final EquipmentRepository catalog;

    public CatalogEquipmentGateway(EquipmentRepository catalog) {
        this.catalog = catalog;
    }

    @Override
    public ItemRef fetchItem(String equipmentId) {
        Equipment equipment;
        try {
            equipment = catalog.fetchById(new EquipmentId(equipmentId));
        } catch (com.cegepmv.game.equipment.domain.exception.EquipmentNotFoundException exception) {
            throw new EquipmentNotFoundException();
        }
        return new ItemRef(equipment.id().value(), equipment.name(), ItemKind.valueOf(equipment.type().name()));
    }

    @Override
    public HealingRoll healingOf(String equipmentId) {
        try {
            if (catalog.fetchById(new EquipmentId(equipmentId)) instanceof Potion potion) {
                return new HealingRoll(potion.healing().count(), potion.healing().sides(), potion.healing().bonus());
            }
        } catch (com.cegepmv.game.equipment.domain.exception.EquipmentNotFoundException exception) {
            throw new EquipmentNotFoundException();
        }
        return null;
    }
}
