package com.cegepmv.game.hero.application;

import com.cegepmv.game.hero.domain.HeroClass;
import com.cegepmv.game.hero.domain.InitialAbilityScores;
import com.cegepmv.game.hero.domain.Species;
import java.util.UUID;

public record CreateHeroCommand(UUID playerId, String name, Species species,
                                HeroClass heroClass, InitialAbilityScores abilityScores) {}
