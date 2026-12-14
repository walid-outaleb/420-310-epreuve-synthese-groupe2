package com.cegepmv.game.hero.domain;

public interface EquipmentGateway {

    ItemRef fetchItem(String equipmentId);

    HealingRoll healingOf(String equipmentId);

    WeaponProfile weaponProfileOf(String equipmentId);

    ArmorProfile armorProfileOf(String equipmentId);
}
