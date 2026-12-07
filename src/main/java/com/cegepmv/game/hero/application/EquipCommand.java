package com.cegepmv.game.hero.application;

public record EquipCommand(String heroId, String requesterId, EquipmentSlot slot, String equipmentId) {}
