package com.cegepmv.game.hero.api;

import com.cegepmv.game.hero.application.AddToInventoryCommand;
import com.cegepmv.game.hero.application.AddToInventoryUseCase;
import com.cegepmv.game.hero.application.CreateHeroUseCase;
import com.cegepmv.game.hero.application.GetHeroQuery;
import com.cegepmv.game.hero.application.GetHeroUseCase;
import com.cegepmv.game.hero.application.HeroOutput;
import com.cegepmv.game.hero.application.ListHeroesUseCase;
import com.cegepmv.game.session.api.PlayerAccess;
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
import java.net.URI;
import java.util.List;

@Path("/heroes")
@Produces(MediaType.APPLICATION_JSON)
public class HeroResource {

    private final CreateHeroUseCase createHeroUseCase;
    private final ListHeroesUseCase listHeroesUseCase;
    private final GetHeroUseCase getHeroUseCase;
    private final AddToInventoryUseCase addToInventoryUseCase;

    public HeroResource(
            CreateHeroUseCase createHeroUseCase,
            ListHeroesUseCase listHeroesUseCase,
            GetHeroUseCase getHeroUseCase,
            AddToInventoryUseCase addToInventoryUseCase) {
        this.createHeroUseCase = createHeroUseCase;
        this.listHeroesUseCase = listHeroesUseCase;
        this.getHeroUseCase = getHeroUseCase;
        this.addToInventoryUseCase = addToInventoryUseCase;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createHero(String body, @Context SecurityContext securityContext, @Context UriInfo uriInfo) {
        String playerId = PlayerAccess.requireAuthenticated(securityContext).toString();

        HeroOutput hero = createHeroUseCase.execute(HeroRequests.createHero(playerId, body));

        URI location = uriInfo.getAbsolutePathBuilder().path(hero.id()).build();
        return Response.created(location).entity(HeroResponse.from(hero)).build();
    }

    @GET
    public Response listHeroes(@Context SecurityContext securityContext) {
        String playerId = PlayerAccess.requireAuthenticated(securityContext).toString();

        List<HeroSummaryResponse> heroes =
                listHeroesUseCase.execute(playerId).stream().map(HeroSummaryResponse::from).toList();

        return Response.ok(heroes).build();
    }

    @POST
    @Path("/{heroId}/inventory")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addToInventory(
            @PathParam("heroId") String heroId, String body, @Context SecurityContext securityContext) {
        String playerId = PlayerAccess.requireAuthenticated(securityContext).toString();

        HeroOutput hero =
                addToInventoryUseCase.execute(
                        new AddToInventoryCommand(heroId, playerId, HeroRequests.equipmentId(body)));

        return Response.status(Response.Status.CREATED).entity(HeroResponse.from(hero)).build();
    }

    @GET
    @Path("/{heroId}")
    public Response getHero(@PathParam("heroId") String heroId, @Context SecurityContext securityContext) {
        String playerId = PlayerAccess.requireAuthenticated(securityContext).toString();

        HeroOutput hero = getHeroUseCase.execute(new GetHeroQuery(heroId, playerId));

        return Response.ok(HeroResponse.from(hero)).build();
    }
}
