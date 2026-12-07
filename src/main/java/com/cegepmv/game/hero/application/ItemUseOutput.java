package com.cegepmv.game.hero.application;

import com.cegepmv.game.hero.application.HeroOutput.HitPointsOutput;

public record ItemUseOutput(String equipmentId, int healed, HitPointsOutput hitPoints) {}
