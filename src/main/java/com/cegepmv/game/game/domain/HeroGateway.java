package com.cegepmv.game.game.domain;

public interface HeroGateway {

    HeroSnapshot fetchHero(String heroId);

    record HeroSnapshot(String name, int level, int currentHitPoints, int maxHitPoints) {}
}
