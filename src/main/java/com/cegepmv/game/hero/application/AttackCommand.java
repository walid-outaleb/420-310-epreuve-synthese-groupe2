package com.cegepmv.game.hero.application;

public record AttackCommand(String heroId, String requesterId, String targetHeroId) {}
