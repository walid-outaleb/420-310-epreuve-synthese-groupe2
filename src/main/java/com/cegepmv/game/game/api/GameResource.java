package com.cegepmv.game.game.api;

import com.cegepmv.game.game.application.GameOutput;
import com.cegepmv.game.game.application.GetGameQuery;
import com.cegepmv.game.game.application.GetGameUseCase;
import com.cegepmv.game.session.api.AccessViolation;
import com.cegepmv.game.session.api.PlayerAccess;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

@Path("/games")
@Produces(MediaType.APPLICATION_JSON)
public class GameResource {

    private final GetGameUseCase getGameUseCase;

    public GameResource(GetGameUseCase getGameUseCase) {
        this.getGameUseCase = getGameUseCase;
    }

    @GET
    @Path("/{gameId}")
    public Response getGame(@PathParam("gameId") String gameId, @Context SecurityContext securityContext) {
        try {
            String requesterId = PlayerAccess.requireAuthenticated(securityContext).toString();

            GameOutput game = getGameUseCase.execute(new GetGameQuery(gameId, requesterId));

            return Response.ok(GameResponse.from(game)).build();
        } catch (AccessViolation exception) {
            return exception.response();
        }
    }
}
