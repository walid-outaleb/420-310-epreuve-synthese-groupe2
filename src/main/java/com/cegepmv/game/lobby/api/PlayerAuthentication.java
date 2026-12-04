package com.cegepmv.game.lobby.api;

import jakarta.ws.rs.core.SecurityContext;

public interface PlayerAuthentication {

    String authenticate(SecurityContext securityContext);
}
