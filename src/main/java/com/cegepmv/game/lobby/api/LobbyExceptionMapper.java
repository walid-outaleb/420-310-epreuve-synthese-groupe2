package com.cegepmv.game.lobby.api;

import com.cegepmv.game.lobby.domain.exception.AlreadyInLobbyException;
import com.cegepmv.game.lobby.domain.exception.AlreadyMemberException;
import com.cegepmv.game.lobby.domain.exception.ForbiddenSelectionException;
import com.cegepmv.game.lobby.domain.exception.GameAlreadyStartedException;
import com.cegepmv.game.lobby.domain.exception.HeroInGameException;
import com.cegepmv.game.lobby.domain.exception.HeroNotFoundException;
import com.cegepmv.game.lobby.domain.exception.InvalidHeroSelectionException;
import com.cegepmv.game.lobby.domain.exception.LobbyException;
import com.cegepmv.game.lobby.domain.exception.LobbyFullException;
import com.cegepmv.game.lobby.domain.exception.LobbyNotFoundException;
import com.cegepmv.game.lobby.domain.exception.NotEnoughPlayersException;
import com.cegepmv.game.lobby.domain.exception.NotHostException;
import com.cegepmv.game.lobby.domain.exception.PlayerNotInLobbyException;
import com.cegepmv.game.lobby.domain.exception.PlayersNotReadyException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

@Provider
public class LobbyExceptionMapper implements ExceptionMapper<LobbyException> {

    private static final int UNPROCESSABLE_CONTENT = 422;
    private static final Map<Class<? extends LobbyException>, Integer> STATUS_BY_EXCEPTION =
            Map.ofEntries(
                    Map.entry(InvalidHeroSelectionException.class, 400),
                    Map.entry(ForbiddenSelectionException.class, 403),
                    Map.entry(NotHostException.class, 403),
                    Map.entry(AlreadyInLobbyException.class, 409),
                    Map.entry(AlreadyMemberException.class, 409),
                    Map.entry(LobbyFullException.class, 409),
                    Map.entry(GameAlreadyStartedException.class, 409),
                    Map.entry(HeroInGameException.class, 409),
                    Map.entry(NotEnoughPlayersException.class, 409),
                    Map.entry(PlayersNotReadyException.class, 409),
                    Map.entry(LobbyNotFoundException.class, 404),
                    Map.entry(PlayerNotInLobbyException.class, 404),
                    Map.entry(HeroNotFoundException.class, 404));

    @Override
    public Response toResponse(LobbyException exception) {
        return Response.status(STATUS_BY_EXCEPTION.getOrDefault(exception.getClass(), UNPROCESSABLE_CONTENT))
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(exception.code(), exception.getMessage()))
                .build();
    }
}
