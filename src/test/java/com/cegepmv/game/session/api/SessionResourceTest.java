package com.cegepmv.game.session.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.cegepmv.game.config.ApplicationContext;
import com.cegepmv.game.lobby.api.LobbyResource;
import com.cegepmv.game.lobby.api.LobbyResponse;
import com.cegepmv.game.player.FakePasswordHasher;
import com.cegepmv.game.player.api.PlayerResource;
import com.cegepmv.game.player.api.PlayerResponse;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import org.glassfish.jersey.server.ResourceConfig;
import org.junit.jupiter.api.Test;

class SessionResourceTest {
    private final ResourceConfig config = ApplicationContext.createResourceConfig(new FakePasswordHasher());
    private final PlayerResource players = resource(PlayerResource.class);
    private final SessionResource sessions = resource(SessionResource.class);
    private static final String ACCOUNT = """
            {"pseudonym":"Walid_1","email":"walid@example.test","password":"example-password"}
            """;
    private static final String LOGIN = """
            {"email":"WALID@EXAMPLE.TEST","password":"example-password"}
            """;

    @Test
    void sharedAccountStoreSupportsLoginAndResponseHasOnlyPlayerIdAndToken() {
        String playerId = register();
        try (Response response = sessions.create(LOGIN)) {
            assertEquals(201, response.getStatus());
            assertEquals("no-store", response.getHeaderString(HttpHeaders.CACHE_CONTROL));
            Map<?, ?> body = (Map<?, ?>) response.getEntity();
            assertEquals(Set.of("playerId", "token"), body.keySet());
            assertEquals(playerId, body.get("playerId"));
            assertNotNull(body.get("token"));
            assertFalse(body.toString().contains("example-password"));
        }
    }

    @Test
    void incorrectPasswordAndUnknownEmailHaveIdenticalError() {
        register();
        try (Response wrong = sessions.create(LOGIN.replace("example-password", "incorrect"));
             Response unknown = sessions.create(LOGIN.replace("WALID@EXAMPLE.TEST", "unknown@example.test"))) {
            assertEquals(401, wrong.getStatus());
            assertEquals(401, unknown.getStatus());
            assertEquals(wrong.getEntity(), unknown.getEntity());
            assertEquals("INVALID_CREDENTIALS", ((Map<?, ?>) wrong.getEntity()).get("error"));
        }
    }

    @Test
    void invalidJsonAndMissingFieldsReturn400() {
        for (String body : new String[]{null, "", "{", "[]", "{}", "{\"email\":\"walid@example.test\"}",
                "{\"password\":\"example-password\"}", "{\"email\":\"walid@example.test\",\"password\":null}"}) {
            try (Response invalid = sessions.create(body)) {
                assertEquals(400, invalid.getStatus());
                assertEquals("INVALID_REQUEST", ((Map<?, ?>) invalid.getEntity()).get("error"));
            }
        }
    }

    @Test
    void authenticatedLobbyUsesRealPseudonymAndNotEmail() {
        String playerId = register();
        LobbyResource lobby = resource(LobbyResource.class);
        try (Response loggedIn = sessions.create(LOGIN)) {
            String token = (String) ((Map<?, ?>) loggedIn.getEntity()).get("token");
            SecurityContext security = authenticate(token);
            assertEquals(playerId, security.getUserPrincipal().getName());
            try (Response created = lobby.createLobby(security, uri("/lobbies"))) {
                assertEquals(201, created.getStatus());
                LobbyResponse representation = (LobbyResponse) created.getEntity();
                assertEquals(playerId, representation.hostId);
                assertEquals("Walid_1", representation.players.getFirst().pseudonym);
            }
        }
    }

    private SecurityContext authenticate(String token) {
        AtomicReference<SecurityContext> security = new AtomicReference<>();
        ContainerRequestContext request = (ContainerRequestContext) Proxy.newProxyInstance(
                ContainerRequestContext.class.getClassLoader(), new Class<?>[]{ContainerRequestContext.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getMethod" -> "GET";
                    case "getHeaderString" -> "Bearer " + token;
                    case "getSecurityContext" -> security.get();
                    case "setSecurityContext" -> { security.set((SecurityContext) args[0]); yield null; }
                    case "abortWith" -> throw new AssertionError("Le jeton de session devrait être accepté.");
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        resource(BearerAuthenticationFilter.class).filter(request);
        return security.get();
    }

    private String register() {
        try (Response response = players.create(ACCOUNT, uri("/players"))) {
            assertEquals(201, response.getStatus());
            return ((PlayerResponse) response.getEntity()).id;
        }
    }

    private <T> T resource(Class<T> type) {
        return config.getInstances().stream().filter(type::isInstance).map(type::cast).findFirst().orElseThrow();
    }

    private UriInfo uri(String path) {
        return (UriInfo) Proxy.newProxyInstance(UriInfo.class.getClassLoader(), new Class<?>[]{UriInfo.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getAbsolutePathBuilder")) return UriBuilder.fromUri("http://localhost:8080" + path);
                    throw new UnsupportedOperationException(method.getName());
                });
    }
}
