package com.cegepmv.game.session.api;

import jakarta.ws.rs.core.SecurityContext;
import java.security.Principal;
import java.util.Objects;
import java.util.UUID;

public record PlayerSecurityContext(UUID playerId, boolean isSecure) implements SecurityContext {
    public PlayerSecurityContext {
        Objects.requireNonNull(playerId);
    }

    @Override
    public Principal getUserPrincipal() {
        return playerId::toString;
    }

    @Override
    public boolean isUserInRole(String role) {
        return false;
    }

    @Override
    public String getAuthenticationScheme() {
        return "Bearer";
    }
}
