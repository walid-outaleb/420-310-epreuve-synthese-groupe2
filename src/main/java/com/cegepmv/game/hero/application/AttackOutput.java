package com.cegepmv.game.hero.application;

import com.cegepmv.game.hero.application.HeroOutput.HitPointsOutput;
import com.cegepmv.game.hero.application.HeroOutput.ItemOutput;

public record AttackOutput(
        String attackerId,
        String targetId,
        int roll,
        int attackTotal,
        int targetArmorClass,
        String outcome,
        int damage,
        HitPointsOutput targetHitPoints,
        boolean targetDefeated,
        int experienceGained,
        ItemOutput itemGained,
        String gameState) {}
