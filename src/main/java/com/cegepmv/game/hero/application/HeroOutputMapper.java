package com.cegepmv.game.hero.application;

import com.cegepmv.game.hero.application.HeroOutput.AbilityOutput;
import com.cegepmv.game.hero.application.HeroOutput.HitPointsOutput;
import com.cegepmv.game.hero.application.HeroOutput.ItemOutput;
import com.cegepmv.game.hero.domain.AbilityScores;
import com.cegepmv.game.hero.domain.Hero;
import com.cegepmv.game.hero.domain.ItemRef;
import java.util.List;

public class HeroOutputMapper {

    public HeroOutput toOutput(Hero hero) {
        return new HeroOutput(
                hero.id().toString(),
                hero.playerId().toString(),
                hero.name().value(),
                hero.species().name(),
                hero.heroClass().name(),
                hero.level(),
                hero.experience(),
                abilities(hero.abilities()),
                new HitPointsOutput(hero.hitPoints().current(), hero.hitPoints().max()),
                hero.weapon().map(this::toOutput).orElse(null),
                hero.armor().map(this::toOutput).orElse(null),
                hero.inventory().stream().map(this::toOutput).toList());
    }

    public HeroSummaryOutput toSummary(Hero hero) {
        return new HeroSummaryOutput(
                hero.id().toString(),
                hero.name().value(),
                hero.species().name(),
                hero.heroClass().name(),
                hero.level());
    }

    private List<AbilityOutput> abilities(AbilityScores scores) {
        return List.of(
                ability("strength", scores.strength()),
                ability("dexterity", scores.dexterity()),
                ability("constitution", scores.constitution()),
                ability("intelligence", scores.intelligence()),
                ability("wisdom", scores.wisdom()),
                ability("charisma", scores.charisma()));
    }

    private AbilityOutput ability(String name, int score) {
        return new AbilityOutput(name, score, AbilityScores.modifier(score));
    }

    private ItemOutput toOutput(ItemRef item) {
        return new ItemOutput(item.id(), item.name());
    }
}
