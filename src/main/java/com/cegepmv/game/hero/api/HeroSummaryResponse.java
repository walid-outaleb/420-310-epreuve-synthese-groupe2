package com.cegepmv.game.hero.api;

import com.cegepmv.game.hero.application.HeroSummaryOutput;

public final class HeroSummaryResponse {

    public final String id;
    public final String name;
    public final String species;
    public final String heroClass;
    public final int level;

    private HeroSummaryResponse(HeroSummaryOutput output) {
        this.id = output.id();
        this.name = output.name();
        this.species = output.species();
        this.heroClass = output.heroClass();
        this.level = output.level();
    }

    public static HeroSummaryResponse from(HeroSummaryOutput output) {
        return new HeroSummaryResponse(output);
    }
}
