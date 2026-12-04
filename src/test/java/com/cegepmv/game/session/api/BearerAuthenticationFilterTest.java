package com.cegepmv.game.session.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.cegepmv.game.session.infrastructure.InMemorySessionRepository;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.UriInfo;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class BearerAuthenticationFilterTest {
    private final InMemorySessionRepository sessions = new InMemorySessionRepository();
    private final BearerAuthenticationFilter filter = new BearerAuthenticationFilter(sessions);
    private final UUID player = UUID.randomUUID();
    private final String token = sessions.create(player);

    @Test
    void onlyRegistrationAndLoginPostsArePublic() {
        for (String path : new String[]{"players", "players/", "sessions", "sessions/"}) {
            Request request = new Request("POST", path, Map.of());
            filter.filter(request.context());
            assertNull(request.denied);
        }
        for (String path : new String[]{"players", "sessions", "lobbies", "unknown", "players/" + player + "/heroes"}) {
            Request request = new Request("GET", path, Map.of());
            filter.filter(request.context());
            assertDenied(request);
        }
        Request createHero = new Request("POST", "players/" + player + "/heroes", Map.of());
        filter.filter(createHero.context());
        assertDenied(createHero);
    }

    @Test
    void rejectsMissingMalformedAndUnknownTokensAndLegacyHeader() {
        for (Map<String, String> headers : java.util.List.of(Map.<String, String>of(), Map.of("Player", player.toString()),
                Map.of(HttpHeaders.AUTHORIZATION, "Bearer invalid"),
                Map.of(HttpHeaders.AUTHORIZATION, "Basic " + token),
                Map.of(HttpHeaders.AUTHORIZATION, "Bearer " + "A".repeat(43)),
                Map.of(HttpHeaders.AUTHORIZATION, "Bearer " + token + ", Bearer " + token))) {
            Request request = new Request("GET", "lobbies", headers);
            filter.filter(request.context());
            assertDenied(request);
        }
    }

    @Test
    void validTokenSetsAuthenticatedPlayerAndIgnoresLegacyHeader() {
        Request request = new Request("GET", "lobbies", Map.of(HttpHeaders.AUTHORIZATION, "bearer " + token,
                "Player", UUID.randomUUID().toString()));
        filter.filter(request.context());
        assertNull(request.denied);
        assertNotNull(request.security);
        assertEquals(player.toString(), request.security.getUserPrincipal().getName());
        assertEquals("Bearer", request.security.getAuthenticationScheme());
        assertEquals(player, PlayerAccess.requireAuthenticated(request.security));
    }

    private void assertDenied(Request request) {
        assertNotNull(request.denied);
        try (Response response = request.denied) {
            assertEquals(401, response.getStatus());
            assertEquals("NOT_AUTHENTICATED", ((Map<?, ?>) response.getEntity()).get("error"));
            assertEquals("Bearer", response.getHeaderString(HttpHeaders.WWW_AUTHENTICATE));
        }
        assertNull(request.security);
    }

    private static final class Request {
        private final String method;
        private final String path;
        private final Map<String, String> headers;
        private Response denied;
        private SecurityContext security;

        private Request(String method, String path, Map<String, String> headers) {
            this.method = method;
            this.path = path;
            this.headers = headers;
        }

        private ContainerRequestContext context() {
            UriInfo uri = (UriInfo) Proxy.newProxyInstance(UriInfo.class.getClassLoader(), new Class<?>[]{UriInfo.class},
                    (proxy, method, args) -> {
                        if (method.getName().equals("getPath")) return path;
                        throw new UnsupportedOperationException(method.getName());
                    });
            return (ContainerRequestContext) Proxy.newProxyInstance(ContainerRequestContext.class.getClassLoader(),
                    new Class<?>[]{ContainerRequestContext.class}, (proxy, invoked, args) -> switch (invoked.getName()) {
                        case "getMethod" -> method;
                        case "getUriInfo" -> uri;
                        case "getHeaderString" -> headers.get(args[0]);
                        case "getSecurityContext" -> security;
                        case "setSecurityContext" -> { security = (SecurityContext) args[0]; yield null; }
                        case "abortWith" -> { denied = (Response) args[0]; yield null; }
                        default -> throw new UnsupportedOperationException(invoked.getName());
                    });
        }
    }
}
