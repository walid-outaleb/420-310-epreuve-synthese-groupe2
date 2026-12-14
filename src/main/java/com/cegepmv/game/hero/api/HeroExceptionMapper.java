package com.cegepmv.game.hero.api;

import com.cegepmv.game.hero.domain.exception.DuplicateHeroNameException;
import com.cegepmv.game.hero.domain.exception.EquipmentNotFoundException;
import com.cegepmv.game.hero.domain.exception.ForbiddenHeroException;
import com.cegepmv.game.hero.domain.exception.HeroException;
import com.cegepmv.game.hero.domain.exception.HeroNotFoundException;
import com.cegepmv.game.hero.domain.exception.HeroOutOfCombatException;
import com.cegepmv.game.hero.domain.exception.HeroNotInGameException;
import com.cegepmv.game.hero.domain.exception.InvalidRequestException;
import com.cegepmv.game.hero.domain.exception.InventoryFullException;
import com.cegepmv.game.hero.domain.exception.ItemNotInInventoryException;
import com.cegepmv.game.hero.domain.exception.TargetNotFoundException;
import com.cegepmv.game.hero.domain.exception.TargetNotInSameGameException;
import com.cegepmv.game.hero.domain.exception.TargetOutOfCombatException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

@Provider
public class HeroExceptionMapper implements ExceptionMapper<HeroException> {

    private static final int UNPROCESSABLE_CONTENT = 422;
    private static final Map<Class<? extends HeroException>, Integer> STATUS_BY_EXCEPTION =
            Map.ofEntries(
                    Map.entry(InvalidRequestException.class, 400),
                    Map.entry(ForbiddenHeroException.class, 403),
                    Map.entry(HeroNotFoundException.class, 404),
                    Map.entry(EquipmentNotFoundException.class, 404),
                    Map.entry(DuplicateHeroNameException.class, 409),
                    Map.entry(InventoryFullException.class, 409),
                    Map.entry(ItemNotInInventoryException.class, 409),
                    Map.entry(HeroOutOfCombatException.class, 409),
                    Map.entry(TargetNotFoundException.class, 404),
                    Map.entry(HeroNotInGameException.class, 409),
                    Map.entry(TargetNotInSameGameException.class, 409),
                    Map.entry(TargetOutOfCombatException.class, 409));

    @Override
    public Response toResponse(HeroException exception) {
        return Response.status(STATUS_BY_EXCEPTION.getOrDefault(exception.getClass(), UNPROCESSABLE_CONTENT))
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("error", exception.code(), "description", exception.getMessage()))
                .build();
    }
}
