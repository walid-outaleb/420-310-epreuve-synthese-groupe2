package com.cegepmv.game.session.api;

import com.cegepmv.game.session.application.CreateSessionUseCase;
import com.cegepmv.game.session.application.SessionCredentials;
import com.cegepmv.game.session.domain.InvalidCredentialsException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Map;

@Path("/sessions")
@Produces(MediaType.APPLICATION_JSON)
public class SessionResource {
    private final CreateSessionUseCase createSession;

    public SessionResource(CreateSessionUseCase createSession) {
        this.createSession = createSession;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response create(String body) {
        try {
            SessionRequest request = SessionRequest.parse(body);
            SessionCredentials session = createSession.execute(request.email(), request.password());
            return Response.status(201).header(HttpHeaders.CACHE_CONTROL, "no-store")
                    .entity(Map.of("playerId", session.playerId().toString(), "token", session.token())).build();
        } catch (InvalidCredentialsException exception) {
            return Response.status(401).entity(Map.of("error", "INVALID_CREDENTIALS", "description", exception.getMessage())).build();
        } catch (IllegalArgumentException exception) {
            return Response.status(400).entity(Map.of("error", "INVALID_REQUEST", "description", exception.getMessage())).build();
        }
    }
}
