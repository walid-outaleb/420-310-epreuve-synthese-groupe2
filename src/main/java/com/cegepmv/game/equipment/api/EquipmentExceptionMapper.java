package com.cegepmv.game.equipment.api;

import com.cegepmv.game.equipment.domain.exception.EquipmentNotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

@Provider
public class EquipmentExceptionMapper implements ExceptionMapper<EquipmentNotFoundException> {

    private static final int NOT_FOUND = 404;

    @Override
    public Response toResponse(EquipmentNotFoundException exception) {
        return Response.status(NOT_FOUND)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("error", exception.code(), "description", exception.getMessage()))
                .build();
    }
}
