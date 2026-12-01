package com.cegepmv.game.hero.api;

import com.cegepmv.game.hero.application.CreateHeroUseCase;
import com.cegepmv.game.hero.application.PlayerNotFoundException;
import com.cegepmv.game.hero.domain.DuplicateHeroNameException;
import com.cegepmv.game.hero.domain.Hero;
import jakarta.ws.rs.Consumes;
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

@Path("/players/{playerId}/heroes")
@Produces(MediaType.APPLICATION_JSON)
public class HeroResource {
    private final CreateHeroUseCase createHero;

    public HeroResource(CreateHeroUseCase createHero) {
        this.createHero = createHero;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response create(@PathParam("playerId") String rawPlayerId, String body, @Context UriInfo uriInfo) {
        try {
            UUID playerId = parsePlayerId(rawPlayerId);
            Hero hero = createHero.execute(CreateHeroRequest.parse(playerId, body));
            return Response.created(uriInfo.getAbsolutePathBuilder().path(hero.id().toString()).build())
                    .entity(HeroResponse.from(hero)).build();
        } catch (PlayerNotFoundException exception) {
            return error(404, "PLAYER_NOT_FOUND", exception.getMessage());
        } catch (DuplicateHeroNameException exception) {
            return error(409, "HERO_NAME_TAKEN", exception.getMessage());
        } catch (IllegalArgumentException exception) {
            return error(400, "INVALID_REQUEST", exception.getMessage());
        }
    }

    private static UUID parsePlayerId(String value) {
        try {
            UUID id = UUID.fromString(value);
            if (id.toString().equalsIgnoreCase(value)) {
                return id;
            }
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Identifiant de joueur invalide.");
        }
        throw new IllegalArgumentException("Identifiant de joueur invalide.");
    }

    private static Response error(int status, String code, String description) {
        return Response.status(status).type(MediaType.APPLICATION_JSON)
                .entity(Map.of("error", code, "description", description)).build();
    }
}
