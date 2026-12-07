package com.cegepmv.game.hero.domain;

import java.util.UUID;

public class HeroBuilder {

    public static final ItemRef LONGSWORD = new ItemRef("longsword", "Épée longue", ItemKind.WEAPON);
    public static final ItemRef CHAIN_MAIL = new ItemRef("chain-mail", "Armure de mailles", ItemKind.ARMOR);
    public static final ItemRef BOW = new ItemRef("bow", "Arc", ItemKind.WEAPON);
    public static final ItemRef LEATHER_ARMOR = new ItemRef("leather-armor", "Armure de cuir", ItemKind.ARMOR);

    private UUID playerId = UUID.randomUUID();
    private String name = "Thorin";
    private Species species = Species.DWARF;
    private HeroClass heroClass = HeroClass.WARRIOR;
    private InitialAbilityScores scores = new InitialAbilityScores(15, 12, 14, 8, 10, 10);

    public static HeroBuilder aHero() {
        return new HeroBuilder();
    }

    public HeroBuilder ownedBy(UUID playerId) {
        this.playerId = playerId;
        return this;
    }

    public HeroBuilder named(String name) {
        this.name = name;
        return this;
    }

    public HeroBuilder ofSpecies(Species species) {
        this.species = species;
        return this;
    }

    public HeroBuilder ofClass(HeroClass heroClass) {
        this.heroClass = heroClass;
        return this;
    }

    public HeroBuilder withScores(InitialAbilityScores scores) {
        this.scores = scores;
        return this;
    }

    public Hero build() {
        ItemRef weapon = heroClass == HeroClass.WARRIOR ? LONGSWORD : BOW;
        ItemRef armor = heroClass == HeroClass.WARRIOR ? CHAIN_MAIL : LEATHER_ARMOR;
        return Hero.create(playerId, new HeroName(name), species, heroClass, scores, weapon, armor);
    }
}
