package com.cegepmv.game.session.api;

import jakarta.ws.rs.core.SecurityContext;
import java.util.UUID;

public final class PlayerAccess {
    private PlayerAccess() {}

    public static UUID requireAuthenticated(SecurityContext securityContext) {
        if (securityContext != null && "Bearer".equalsIgnoreCase(securityContext.getAuthenticationScheme())
                && securityContext.getUserPrincipal() != null) {
            try {
                return UUID.fromString(securityContext.getUserPrincipal().getName());
            } catch (IllegalArgumentException exception) {
                throw AccessViolation.notAuthenticated();
            }
        }
        throw AccessViolation.notAuthenticated();
    }

    public static void requireOwner(UUID requester, UUID owner) {
        if (!requester.equals(owner)) {
            throw AccessViolation.forbidden();
        }
    }
}
