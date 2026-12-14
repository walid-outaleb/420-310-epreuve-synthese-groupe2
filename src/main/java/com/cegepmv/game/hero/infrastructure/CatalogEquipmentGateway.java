package com.cegepmv.game.hero.infrastructure;

import com.cegepmv.game.equipment.domain.Armor;
import com.cegepmv.game.equipment.domain.Equipment;
import com.cegepmv.game.equipment.domain.EquipmentId;
import com.cegepmv.game.equipment.domain.EquipmentRepository;
import com.cegepmv.game.equipment.domain.Potion;
import com.cegepmv.game.equipment.domain.Weapon;
import com.cegepmv.game.hero.domain.ArmorProfile;
import com.cegepmv.game.hero.domain.AttackAbility;
import com.cegepmv.game.hero.domain.EquipmentGateway;
import com.cegepmv.game.hero.domain.HealingRoll;
import com.cegepmv.game.hero.domain.ItemKind;
import com.cegepmv.game.hero.domain.ItemRef;
import com.cegepmv.game.hero.domain.WeaponProfile;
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
    public WeaponProfile weaponProfileOf(String equipmentId) {
        if (fetchFromCatalog(equipmentId) instanceof Weapon weapon) {
            return new WeaponProfile(
                    weapon.damage().count(),
                    weapon.damage().sides(),
                    AttackAbility.valueOf(weapon.ability().name()));
        }
        throw new EquipmentNotFoundException();
    }

    @Override
    public ArmorProfile armorProfileOf(String equipmentId) {
        if (fetchFromCatalog(equipmentId) instanceof Armor armor) {
            return new ArmorProfile(armor.baseArmorClass(), armor.ability().isPresent());
        }
        throw new EquipmentNotFoundException();
    }

    private Equipment fetchFromCatalog(String equipmentId) {
        try {
            return catalog.fetchById(new EquipmentId(equipmentId));
        } catch (com.cegepmv.game.equipment.domain.exception.EquipmentNotFoundException exception) {
            throw new EquipmentNotFoundException();
        }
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
