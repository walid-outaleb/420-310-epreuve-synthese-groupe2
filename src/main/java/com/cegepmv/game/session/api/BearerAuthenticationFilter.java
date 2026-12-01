package com.cegepmv.game.session.api;

import com.cegepmv.game.session.domain.SessionRepository;
import jakarta.annotation.Priority;
import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.core.HttpHeaders;
import java.util.Optional;
import java.util.UUID;

@PreMatching
@Priority(Priorities.AUTHENTICATION)
public class BearerAuthenticationFilter implements ContainerRequestFilter {
    private final SessionRepository sessions;

    public BearerAuthenticationFilter(SessionRepository sessions) {
        this.sessions = sessions;
    }

    @Override
    public void filter(ContainerRequestContext request) {
        if (isPublic(request)) {
            return;
        }
        Optional<UUID> playerId = tokenFrom(request.getHeaderString(HttpHeaders.AUTHORIZATION))
                .flatMap(sessions::findPlayerId);
        if (playerId.isEmpty()) {
            request.abortWith(AccessViolation.notAuthenticated().response());
            return;
        }
        boolean secure = request.getSecurityContext() != null && request.getSecurityContext().isSecure();
        request.setSecurityContext(new PlayerSecurityContext(playerId.orElseThrow(), secure));
    }

    private boolean isPublic(ContainerRequestContext request) {
        if (!HttpMethod.POST.equals(request.getMethod())) {
            return false;
        }
        String path = request.getUriInfo().getPath(false);
        return path.equals("players") || path.equals("players/") || path.equals("sessions") || path.equals("sessions/");
    }

    private Optional<String> tokenFrom(String authorization) {
        if (authorization == null || authorization.length() != 50 || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return Optional.empty();
        }
        String token = authorization.substring(7);
        return token.matches("[A-Za-z0-9_-]{43}") ? Optional.of(token) : Optional.empty();
    }
}
