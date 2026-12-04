package com.cegepmv.game.session.domain;

import java.util.Optional;
import java.util.UUID;

public interface SessionRepository {
    String create(UUID playerId);
    Optional<UUID> findPlayerId(String token);
}
