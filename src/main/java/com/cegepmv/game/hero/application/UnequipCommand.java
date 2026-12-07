package com.cegepmv.game.hero.application;

public record UnequipCommand(String heroId, String requesterId, EquipmentSlot slot) {}
