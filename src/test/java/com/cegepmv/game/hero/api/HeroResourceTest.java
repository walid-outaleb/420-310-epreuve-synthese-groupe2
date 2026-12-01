package com.cegepmv.game.hero.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.config.ApplicationContext;
import com.cegepmv.game.player.api.PlayerResource;
import jakarta.json.bind.JsonbBuilder;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;
import org.glassfish.jersey.server.ResourceConfig;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.UUID;

class HeroResourceTest {
    private static final String VALID = """
            {"name":"Lina","species":"ELF","heroClass":"MAGE",
             "abilityScores":{"strength":10,"dexterity":18,"constitution":10,"intelligence":10,"wisdom":10,"charisma":10}}
            """;
    private final ResourceConfig config = ApplicationContext.createResourceConfig();
    private final PlayerResource players = resource(PlayerResource.class);
    private final HeroResource heroes = resource(HeroResource.class);

    @Test
    void creationUsesSamePlayerStoreAndReturnsFullRepresentation() throws Exception {
        String owner = createPlayer();
        try (Response response = create(owner, VALID); var jsonb = JsonbBuilder.create()) {
            assertEquals(201, response.getStatus());
            HeroResponse body = (HeroResponse) response.getEntity();
            assertEquals(owner, body.playerId);
            assertEquals("Lina", body.name);
            assertEquals("ELF", body.species);
            assertEquals("MAGE", body.heroClass);
            assertEquals(20, body.abilityScores.get("dexterity"));
            assertEquals(6, body.health);
            assertEquals(6, body.maxHealth);
            assertEquals(10, body.magic);
            assertEquals(10, body.maxMagic);
            assertEquals(1, body.level);
            assertEquals(0, body.xp);
            assertEquals(Map.of("weapon", "STAFF", "armor", "NONE"), body.equipment);
            assertEquals("/players/" + owner + "/heroes/" + body.id, response.getLocation().getPath());
            assertTrue(jsonb.toJson(body).contains("\"heroClass\":\"MAGE\""));
        }
    }

    @Test
    void duplicateNameIsRejectedAcrossPlayersAndNewNameSucceeds() {
        String firstOwner = createPlayer();
        String secondOwner = createPlayer();
        try (Response first = create(firstOwner, VALID);
             Response duplicate = create(secondOwner, VALID);
             Response second = create(secondOwner, VALID.replace("Lina", "Ada"))) {
            assertEquals(201, first.getStatus());
            assertError(409, "HERO_NAME_TAKEN", duplicate);
            assertEquals(201, second.getStatus());
            assertNotEquals(((HeroResponse) first.getEntity()).id, ((HeroResponse) second.getEntity()).id);
        }
    }

    @Test
    void returnsStructuredErrorsAndAllowsRetryAfterInvalidRequest() {
        String owner = createPlayer();
        try (Response unknown = create(UUID.randomUUID().toString(), VALID);
             Response malformedId = create("bad-id", VALID);
             Response malformedJson = create(owner, "{");
             Response invalidName = create(owner, VALID.replace("Lina", "Lina1"));
             Response invalidScores = create(owner, VALID.replace("18", "19"));
             Response valid = create(owner, VALID)) {
            assertError(404, "PLAYER_NOT_FOUND", unknown);
            assertError(400, "INVALID_REQUEST", malformedId);
            assertError(400, "INVALID_REQUEST", malformedJson);
            assertError(400, "INVALID_REQUEST", invalidName);
            assertError(400, "INVALID_REQUEST", invalidScores);
            assertEquals(201, valid.getStatus());
        }
    }

    private String createPlayer() {
        try (Response response = players.create(null, uriInfo("/players"))) {
            assertEquals(201, response.getStatus());
            return response.getLocation().getPath().substring("/players/".length());
        }
    }

    private Response create(String playerId, String body) {
        return heroes.create(playerId, body, uriInfo("/players/" + playerId + "/heroes"));
    }

    private void assertError(int status, String code, Response response) {
        assertEquals(status, response.getStatus());
        Map<?, ?> body = (Map<?, ?>) response.getEntity();
        assertEquals(code, body.get("error"));
        assertTrue(body.get("description") instanceof String);
    }

    private <T> T resource(Class<T> type) {
        return config.getInstances().stream().filter(type::isInstance).map(type::cast).findFirst().orElseThrow();
    }

    private UriInfo uriInfo(String path) {
        return (UriInfo) Proxy.newProxyInstance(UriInfo.class.getClassLoader(), new Class<?>[]{UriInfo.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getAbsolutePathBuilder")) {
                        return UriBuilder.fromUri("http://localhost:8080" + path);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
    }
}
