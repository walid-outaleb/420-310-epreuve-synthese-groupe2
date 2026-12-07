package com.cegepmv.game.hero.application;

public class GetHeroUseCase {

    private final OwnedHeroes ownedHeroes;
    private final HeroOutputMapper outputMapper;

    public GetHeroUseCase(OwnedHeroes ownedHeroes, HeroOutputMapper outputMapper) {
        this.ownedHeroes = ownedHeroes;
        this.outputMapper = outputMapper;
    }

    public HeroOutput execute(GetHeroQuery query) {
        return outputMapper.toOutput(ownedHeroes.fetch(query.heroId(), query.requesterId()));
    }
}
