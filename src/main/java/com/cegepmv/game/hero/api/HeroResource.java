package com.cegepmv.game.hero.api;

import com.cegepmv.game.hero.application.CreateHeroUseCase;
import com.cegepmv.game.hero.application.GetHeroUseCase;
import com.cegepmv.game.hero.application.HeroNotFoundException;
import com.cegepmv.game.hero.application.ListPlayerHeroesUseCase;
import com.cegepmv.game.hero.application.PlayerNotFoundException;
import com.cegepmv.game.hero.application.PlayerGateway;
import com.cegepmv.game.session.api.AccessViolation;
import com.cegepmv.game.session.api.PlayerAccess;
import com.cegepmv.game.hero.domain.DuplicateHeroNameException;
import com.cegepmv.game.hero.domain.Hero;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.UriInfo;
import java.util.Map;
import java.util.UUID;

@Path("/players/{playerId}/heroes")
@Produces(MediaType.APPLICATION_JSON)
public class HeroResource {
    private final CreateHeroUseCase createHero;
    private final ListPlayerHeroesUseCase listHeroes;
    private final GetHeroUseCase getHero;
    private final PlayerGateway players;

    public HeroResource(CreateHeroUseCase createHero, ListPlayerHeroesUseCase listHeroes, GetHeroUseCase getHero,
                        PlayerGateway players) {
        this.createHero = createHero;
        this.listHeroes = listHeroes;
        this.getHero = getHero;
        this.players = players;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response create(@PathParam("playerId") String rawPlayerId, String body, @Context UriInfo uriInfo,
                           @Context SecurityContext securityContext) {
        try {
            UUID playerId = parseId(rawPlayerId, "joueur");
            authorize(securityContext, playerId);
            Hero hero = createHero.execute(CreateHeroRequest.parse(playerId, body));
            return Response.created(uriInfo.getAbsolutePathBuilder().path(hero.id().toString()).build())
                    .entity(HeroResponse.from(hero)).build();
        } catch (AccessViolation exception) {
            return exception.response();
        } catch (PlayerNotFoundException exception) {
            return error(404, "PLAYER_NOT_FOUND", exception.getMessage());
        } catch (DuplicateHeroNameException exception) {
            return error(409, "HERO_NAME_TAKEN", exception.getMessage());
        } catch (IllegalArgumentException exception) {
            return error(400, "INVALID_REQUEST", exception.getMessage());
        }
    }

    @GET
    public Response list(@PathParam("playerId") String rawPlayerId, @Context SecurityContext securityContext) {
        try {
            UUID playerId = parseId(rawPlayerId, "joueur");
            authorize(securityContext, playerId);
            return Response.ok(listHeroes.execute(playerId).stream().map(HeroResponse::from).toList()).build();
        } catch (AccessViolation exception) {
            return exception.response();
        } catch (PlayerNotFoundException exception) {
            return error(404, "PLAYER_NOT_FOUND", exception.getMessage());
        } catch (IllegalArgumentException exception) {
            return error(400, "INVALID_REQUEST", exception.getMessage());
        }
    }

    @GET
    @Path("/{heroId}")
    public Response get(@PathParam("playerId") String rawPlayerId, @PathParam("heroId") String rawHeroId,
                        @Context SecurityContext securityContext) {
        try {
            UUID playerId = parseId(rawPlayerId, "joueur");
            UUID heroId = parseId(rawHeroId, "héros");
            authorize(securityContext, playerId);
            return Response.ok(HeroResponse.from(getHero.execute(playerId, heroId))).build();
        } catch (AccessViolation exception) {
            return exception.response();
        } catch (PlayerNotFoundException exception) {
            return error(404, "PLAYER_NOT_FOUND", exception.getMessage());
        } catch (HeroNotFoundException exception) {
            return error(404, "HERO_NOT_FOUND", exception.getMessage());
        } catch (IllegalArgumentException exception) {
            return error(400, "INVALID_REQUEST", exception.getMessage());
        }
    }

    private void authorize(SecurityContext securityContext, UUID playerId) {
        UUID requester = PlayerAccess.requireAuthenticated(securityContext);
        if (!players.exists(playerId)) {
            throw new PlayerNotFoundException();
        }
        PlayerAccess.requireOwner(requester, playerId);
    }

    private static UUID parseId(String value, String entity) {
        String message = "Identifiant de " + entity + " invalide.";
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        try {
            UUID id = UUID.fromString(value);
            if (id.toString().equalsIgnoreCase(value)) {
                return id;
            }
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(message);
        }
        throw new IllegalArgumentException(message);
    }

    private static Response error(int status, String code, String description) {
        return Response.status(status).type(MediaType.APPLICATION_JSON)
                .entity(Map.of("error", code, "description", description)).build();
    }
}
