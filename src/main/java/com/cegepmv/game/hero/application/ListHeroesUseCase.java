package com.cegepmv.game.hero.application;

import com.cegepmv.game.hero.domain.HeroRepository;
import java.util.List;
import java.util.UUID;

public class ListHeroesUseCase {

    private final HeroRepository heroRepository;
    private final HeroOutputMapper outputMapper;

    public ListHeroesUseCase(HeroRepository heroRepository, HeroOutputMapper outputMapper) {
        this.heroRepository = heroRepository;
        this.outputMapper = outputMapper;
    }

    public List<HeroSummaryOutput> execute(String playerId) {
        return heroRepository.findByPlayerId(UUID.fromString(playerId)).stream()
                .map(outputMapper::toSummary)
                .toList();
    }
}
