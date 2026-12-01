package com.cegepmv.game.player.api;

import com.cegepmv.game.player.application.PlayerUseCases;
import com.cegepmv.game.player.domain.DuplicateEmailException;
import com.cegepmv.game.player.domain.DuplicatePseudonymException;
import com.cegepmv.game.player.domain.PasswordTooShortException;
import com.cegepmv.game.player.domain.Player;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.util.Map;
import java.util.UUID;

@Path("/players")
@Produces(MediaType.APPLICATION_JSON)
public class PlayerResource {
    private final PlayerUseCases players;

    public PlayerResource(PlayerUseCases players) {
        this.players = players;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response create(String body, @Context UriInfo uriInfo) {
        try {
            CreatePlayerRequest request = CreatePlayerRequest.parse(body);
            Player player = players.create(request.pseudonym(), request.email(), request.password());
            return Response.created(uriInfo.getAbsolutePathBuilder().path(player.id().toString()).build())
                    .entity(PlayerResponse.from(player)).build();
        } catch (DuplicatePseudonymException exception) {
            return error(409, "PSEUDONYM_TAKEN", exception.getMessage());
        } catch (DuplicateEmailException exception) {
            return error(409, "EMAIL_TAKEN", exception.getMessage());
        } catch (PasswordTooShortException exception) {
            return error(422, "PASSWORD_TOO_SHORT", exception.getMessage());
        } catch (IllegalArgumentException exception) {
            return error(400, "INVALID_REQUEST", exception.getMessage());
        }
    }

    @GET
    @Path("/{id}")
    public Response get(@PathParam("id") String rawId) {
        UUID id;
        try {
            id = UUID.fromString(rawId);
            if (!id.toString().equalsIgnoreCase(rawId)) {
                return error(400, "INVALID_REQUEST", "Identifiant de joueur invalide.");
            }
        } catch (IllegalArgumentException exception) {
            return error(400, "INVALID_REQUEST", "Identifiant de joueur invalide.");
        }
        return players.find(id)
                .map(playerId -> Response.ok(Map.of("id", playerId.toString())).build())
                .orElseGet(() -> error(404, "PLAYER_NOT_FOUND", "Joueur introuvable."));
    }

    private static Response error(int status, String code, String description) {
        return Response.status(status).type(MediaType.APPLICATION_JSON)
                .entity(Map.of("error", code, "description", description)).build();
    }
}
