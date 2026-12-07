package com.cegepmv.game.hero.application;

public record AddToInventoryCommand(String heroId, String requesterId, String equipmentId) {}
