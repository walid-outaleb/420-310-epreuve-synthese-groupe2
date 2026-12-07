package com.cegepmv.game.hero.application;

import com.cegepmv.game.hero.domain.HeroClass;
import com.cegepmv.game.hero.domain.Species;

public record CreateHeroCommand(
        String playerId,
        String name,
        Species species,
        HeroClass heroClass,
        int strength,
        int dexterity,
        int constitution,
        int intelligence,
        int wisdom,
        int charisma) {}
