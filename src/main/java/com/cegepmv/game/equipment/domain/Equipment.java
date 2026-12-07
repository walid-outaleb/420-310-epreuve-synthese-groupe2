package com.cegepmv.game.equipment.domain;

public sealed interface Equipment permits Weapon, Armor, Potion {

    EquipmentId id();

    String name();

    EquipmentType type();
}
