package com.cegepmv.game.equipment.api;

import com.cegepmv.game.equipment.application.EquipmentOutput;
import com.cegepmv.game.equipment.application.GetEquipmentQuery;
import com.cegepmv.game.equipment.application.GetEquipmentUseCase;
import com.cegepmv.game.equipment.application.ListEquipmentUseCase;
import com.cegepmv.game.session.api.AccessViolation;
import com.cegepmv.game.session.api.PlayerAccess;
import jakarta.json.Json;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

@Path("/equipment")
@Produces(MediaType.APPLICATION_JSON)
public class EquipmentResource {

    private final ListEquipmentUseCase listEquipmentUseCase;
    private final GetEquipmentUseCase getEquipmentUseCase;

    public EquipmentResource(
            ListEquipmentUseCase listEquipmentUseCase, GetEquipmentUseCase getEquipmentUseCase) {
        this.listEquipmentUseCase = listEquipmentUseCase;
        this.getEquipmentUseCase = getEquipmentUseCase;
    }

    @GET
    public Response listEquipment(@Context SecurityContext securityContext) {
        try {
            PlayerAccess.requireAuthenticated(securityContext);

            var catalog = Json.createArrayBuilder();
            listEquipmentUseCase.execute().forEach(item -> catalog.add(EquipmentResponse.from(item)));

            return Response.ok(catalog.build()).build();
        } catch (AccessViolation exception) {
            return exception.response();
        }
    }

    @GET
    @Path("/{equipmentId}")
    public Response getEquipment(
            @PathParam("equipmentId") String equipmentId, @Context SecurityContext securityContext) {
        try {
            PlayerAccess.requireAuthenticated(securityContext);

            EquipmentOutput equipment = getEquipmentUseCase.execute(new GetEquipmentQuery(equipmentId));

            return Response.ok(EquipmentResponse.from(equipment)).build();
        } catch (AccessViolation exception) {
            return exception.response();
        }
    }
}
