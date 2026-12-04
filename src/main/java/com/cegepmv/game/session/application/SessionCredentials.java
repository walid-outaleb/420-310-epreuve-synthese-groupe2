package com.cegepmv.game.session.application;

import java.util.UUID;

public record SessionCredentials(UUID playerId, String token) {
    @Override
    public String toString() {
        return "SessionCredentials[playerId=" + playerId + "]";
    }
}
