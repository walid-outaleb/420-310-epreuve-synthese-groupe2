package com.cegepmv.game.hero.application;

public record UseItemCommand(String heroId, String requesterId, String equipmentId) {}
