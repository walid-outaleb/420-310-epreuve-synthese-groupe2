package com.cegepmv.game.hero.api;

import com.cegepmv.game.hero.application.AddToInventoryCommand;
import com.cegepmv.game.hero.application.AttackCommand;
import com.cegepmv.game.hero.application.AttackOutput;
import com.cegepmv.game.hero.application.AttackUseCase;
import com.cegepmv.game.hero.application.AddToInventoryUseCase;
import com.cegepmv.game.hero.application.CreateHeroUseCase;
import com.cegepmv.game.hero.application.EquipCommand;
import com.cegepmv.game.hero.application.EquipmentSlot;
import com.cegepmv.game.hero.application.EquipmentSlotsUseCase;
import com.cegepmv.game.hero.application.ItemUseOutput;
import com.cegepmv.game.hero.application.UnequipCommand;
import com.cegepmv.game.hero.application.UseItemCommand;
import com.cegepmv.game.hero.application.UseItemUseCase;
import com.cegepmv.game.hero.application.GetHeroQuery;
import com.cegepmv.game.hero.application.GetHeroUseCase;
import com.cegepmv.game.hero.application.HeroOutput;
import com.cegepmv.game.hero.application.ListHeroesUseCase;
import com.cegepmv.game.session.api.PlayerAccess;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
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
    private final EquipmentSlotsUseCase equipmentSlotsUseCase;
    private final UseItemUseCase useItemUseCase;
    private final AttackUseCase attackUseCase;

    public HeroResource(
            CreateHeroUseCase createHeroUseCase,
            ListHeroesUseCase listHeroesUseCase,
            GetHeroUseCase getHeroUseCase,
            AddToInventoryUseCase addToInventoryUseCase,
            EquipmentSlotsUseCase equipmentSlotsUseCase,
            UseItemUseCase useItemUseCase,
            AttackUseCase attackUseCase) {
        this.createHeroUseCase = createHeroUseCase;
        this.listHeroesUseCase = listHeroesUseCase;
        this.getHeroUseCase = getHeroUseCase;
        this.addToInventoryUseCase = addToInventoryUseCase;
        this.equipmentSlotsUseCase = equipmentSlotsUseCase;
        this.useItemUseCase = useItemUseCase;
        this.attackUseCase = attackUseCase;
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

    @PUT
    @Path("/{heroId}/weapon")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response equipWeapon(
            @PathParam("heroId") String heroId, String body, @Context SecurityContext securityContext) {
        String playerId = PlayerAccess.requireAuthenticated(securityContext).toString();

        HeroOutput hero =
                equipmentSlotsUseCase.equip(
                        new EquipCommand(heroId, playerId, EquipmentSlot.WEAPON, HeroRequests.equipmentId(body)));

        return Response.ok(HeroResponse.from(hero)).build();
    }

    @PUT
    @Path("/{heroId}/armor")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response equipArmor(
            @PathParam("heroId") String heroId, String body, @Context SecurityContext securityContext) {
        String playerId = PlayerAccess.requireAuthenticated(securityContext).toString();

        HeroOutput hero =
                equipmentSlotsUseCase.equip(
                        new EquipCommand(heroId, playerId, EquipmentSlot.ARMOR, HeroRequests.equipmentId(body)));

        return Response.ok(HeroResponse.from(hero)).build();
    }

    @DELETE
    @Path("/{heroId}/weapon")
    public Response unequipWeapon(@PathParam("heroId") String heroId, @Context SecurityContext securityContext) {
        String playerId = PlayerAccess.requireAuthenticated(securityContext).toString();

        HeroOutput hero = equipmentSlotsUseCase.unequip(new UnequipCommand(heroId, playerId, EquipmentSlot.WEAPON));

        return Response.ok(HeroResponse.from(hero)).build();
    }

    @DELETE
    @Path("/{heroId}/armor")
    public Response unequipArmor(@PathParam("heroId") String heroId, @Context SecurityContext securityContext) {
        String playerId = PlayerAccess.requireAuthenticated(securityContext).toString();

        HeroOutput hero = equipmentSlotsUseCase.unequip(new UnequipCommand(heroId, playerId, EquipmentSlot.ARMOR));

        return Response.ok(HeroResponse.from(hero)).build();
    }

    @POST
    @Path("/{heroId}/item-uses")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response useItem(
            @PathParam("heroId") String heroId, String body, @Context SecurityContext securityContext) {
        String playerId = PlayerAccess.requireAuthenticated(securityContext).toString();

        ItemUseOutput output =
                useItemUseCase.execute(new UseItemCommand(heroId, playerId, HeroRequests.equipmentId(body)));

        return Response.ok(ItemUseResponse.from(output)).build();
    }

    @POST
    @Path("/{heroId}/attacks")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response attack(
            @PathParam("heroId") String heroId, String body, @Context SecurityContext securityContext) {
        String playerId = PlayerAccess.requireAuthenticated(securityContext).toString();

        AttackOutput output =
                attackUseCase.execute(new AttackCommand(heroId, playerId, HeroRequests.targetHeroId(body)));

        return Response.ok(AttackResponse.from(output)).build();
    }

    @GET
    @Path("/{heroId}")
    public Response getHero(@PathParam("heroId") String heroId, @Context SecurityContext securityContext) {
        String playerId = PlayerAccess.requireAuthenticated(securityContext).toString();

        HeroOutput hero = getHeroUseCase.execute(new GetHeroQuery(heroId, playerId));

        return Response.ok(HeroResponse.from(hero)).build();
    }
}
