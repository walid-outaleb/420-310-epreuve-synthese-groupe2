package com.cegepmv.game.hero.domain;

import java.util.List;
import java.util.Optional;

public interface GameGateway {

    Optional<ActiveGame> findActiveGameOf(String heroId);

    void finish(String gameId, String winnerHeroId);

    record ActiveGame(String gameId, List<String> heroIds) {}
}
