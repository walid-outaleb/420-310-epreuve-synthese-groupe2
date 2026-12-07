package com.cegepmv.game.equipment.domain;

import java.util.Objects;

public record EquipmentId(String value) {

    public EquipmentId {
        Objects.requireNonNull(value);
    }
}
