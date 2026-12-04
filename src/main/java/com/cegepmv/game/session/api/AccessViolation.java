package com.cegepmv.game.session.api;

import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Map;

public class AccessViolation extends RuntimeException {
    private final int status;
    private final String code;

    private AccessViolation(int status, String code, String description) {
        super(description);
        this.status = status;
        this.code = code;
    }

    public static AccessViolation notAuthenticated() {
        return new AccessViolation(401, "NOT_AUTHENTICATED", "Le joueur n'est pas authentifié.");
    }

    public static AccessViolation forbidden() {
        return new AccessViolation(403, "FORBIDDEN", "Le joueur ne peut agir que pour son propre compte.");
    }

    public Response response() {
        Response.ResponseBuilder response = Response.status(status).type(MediaType.APPLICATION_JSON)
                .entity(Map.of("error", code, "description", getMessage()));
        if (status == 401) {
            response.header(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        }
        return response.build();
    }
}
