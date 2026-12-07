package com.cegepmv.game.hero.api;

import com.cegepmv.game.session.api.AccessViolation;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class AccessViolationMapper implements ExceptionMapper<AccessViolation> {

    @Override
    public Response toResponse(AccessViolation exception) {
        return exception.response();
    }
}
