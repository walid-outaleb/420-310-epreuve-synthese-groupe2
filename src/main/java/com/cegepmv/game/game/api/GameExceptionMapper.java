package com.cegepmv.game.game.api;

import com.cegepmv.game.game.domain.exception.GameException;
import com.cegepmv.game.game.domain.exception.GameNotFoundException;
import com.cegepmv.game.game.domain.exception.NotInGameException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

@Provider
public class GameExceptionMapper implements ExceptionMapper<GameException> {

    private static final int UNPROCESSABLE_CONTENT = 422;
    private static final Map<Class<? extends GameException>, Integer> STATUS_BY_EXCEPTION =
            Map.of(
                    NotInGameException.class, 403,
                    GameNotFoundException.class, 404);

    @Override
    public Response toResponse(GameException exception) {
        return Response.status(STATUS_BY_EXCEPTION.getOrDefault(exception.getClass(), UNPROCESSABLE_CONTENT))
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("error", exception.code(), "description", exception.getMessage()))
                .build();
    }
}
