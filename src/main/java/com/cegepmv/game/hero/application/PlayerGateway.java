package com.cegepmv.game.hero.application;

import java.util.UUID;

public interface PlayerGateway {
    boolean exists(UUID playerId);
}
