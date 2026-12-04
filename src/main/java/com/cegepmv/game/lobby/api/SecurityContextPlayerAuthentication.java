package com.cegepmv.game.lobby.api;

import com.cegepmv.game.session.api.AccessViolation;
import com.cegepmv.game.session.api.PlayerAccess;
import jakarta.ws.rs.core.SecurityContext;

public class SecurityContextPlayerAuthentication implements PlayerAuthentication {
    @Override
    public String authenticate(SecurityContext securityContext) {
        try {
            return PlayerAccess.requireAuthenticated(securityContext).toString();
        } catch (AccessViolation exception) {
            throw new NotAuthenticatedException();
        }
    }
}
