package com.cegepmv.game.game.api;

import com.cegepmv.game.game.application.GameOutput;
import com.cegepmv.game.game.application.StartGameCommand;
import com.cegepmv.game.game.application.StartGameUseCase;
import com.cegepmv.game.session.api.AccessViolation;
import com.cegepmv.game.session.api.PlayerAccess;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;

@Path("/lobbies/{lobbyId}/game")
@Produces(MediaType.APPLICATION_JSON)
public class LobbyGameResource {

    private final StartGameUseCase startGameUseCase;

    public LobbyGameResource(StartGameUseCase startGameUseCase) {
        this.startGameUseCase = startGameUseCase;
    }

    @POST
    public Response startGame(
            @PathParam("lobbyId") String lobbyId,
            @Context SecurityContext securityContext,
            @Context UriInfo uriInfo) {
        try {
            String requesterId = PlayerAccess.requireAuthenticated(securityContext).toString();

            GameOutput game = startGameUseCase.execute(new StartGameCommand(lobbyId, requesterId));

            URI location = uriInfo.getBaseUriBuilder().path("games").path(game.id()).build();
            return Response.created(location).entity(GameResponse.from(game)).build();
        } catch (AccessViolation exception) {
            return exception.response();
        }
    }
}
