package com.cegepmv.game.equipment.application;

import com.cegepmv.game.equipment.domain.Armor;
import com.cegepmv.game.equipment.domain.Equipment;
import com.cegepmv.game.equipment.domain.Potion;
import com.cegepmv.game.equipment.domain.Weapon;

public class EquipmentOutputMapper {

    public EquipmentOutput toOutput(Equipment equipment) {
        return switch (equipment) {
            case Weapon weapon ->
                    new EquipmentOutput(
                            weapon.id().value(),
                            weapon.name(),
                            weapon.type().name(),
                            weapon.damage().notation(),
                            weapon.ability().name(),
                            null,
                            null,
                            null);
            case Armor armor ->
                    new EquipmentOutput(
                            armor.id().value(),
                            armor.name(),
                            armor.type().name(),
                            null,
                            armor.ability().map(Enum::name).orElse(null),
                            armor.category().name(),
                            armor.baseArmorClass(),
                            null);
            case Potion potion ->
                    new EquipmentOutput(
                            potion.id().value(),
                            potion.name(),
                            potion.type().name(),
                            null,
                            null,
                            null,
                            null,
                            potion.healing().notation());
        };
    }
}
