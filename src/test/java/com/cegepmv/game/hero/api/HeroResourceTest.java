package com.cegepmv.game.hero.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.config.ApplicationContext;
import com.cegepmv.game.player.FakePasswordHasher;
import com.cegepmv.game.session.api.PlayerSecurityContext;
import com.cegepmv.game.player.api.PlayerResource;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;
import org.glassfish.jersey.server.ResourceConfig;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Proxy;
import java.io.StringReader;
import java.util.List;
import java.util.Map;
import java.util.UUID;

class HeroResourceTest {
    private static final String VALID = """
            {"name":"Lina","species":"ELF","heroClass":"MAGE",
             "abilityScores":{"strength":10,"dexterity":18,"constitution":10,"intelligence":10,"wisdom":10,"charisma":10}}
            """;
    private final ResourceConfig config = ApplicationContext.createResourceConfig(new FakePasswordHasher());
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

    @Test
    void listsAnEmptyArrayForPlayerWithoutHeroes() throws Exception {
        String owner = createPlayer();
        try (Response response = heroes.list(owner, security(owner)); var jsonb = JsonbBuilder.create()) {
            assertEquals(200, response.getStatus());
            assertEquals(List.of(), response.getEntity());
            assertEquals("[]", jsonb.toJson(response.getEntity()));
        }
    }

    @Test
    void listsOnlyTheOwnersHeroesAndReturnsTheCreatedRepresentation() throws Exception {
        String owner = createPlayer();
        String other = createPlayer();
        try (Response first = create(owner, VALID);
             Response second = create(owner, VALID.replace("Lina", "Ada"));
             Response third = create(other, VALID.replace("Lina", "Mira"));
             Response listed = heroes.list(owner, security(owner));
             var jsonb = JsonbBuilder.create()) {
            assertEquals(201, first.getStatus());
            assertEquals(201, second.getStatus());
            assertEquals(201, third.getStatus());
            assertEquals(200, listed.getStatus());
            List<?> entries = (List<?>) listed.getEntity();
            assertEquals(2, entries.size());
            assertEquals(jsonObject(jsonb.toJson(first.getEntity())), jsonObject(jsonb.toJson(entries.get(0))));
            assertEquals(jsonObject(jsonb.toJson(second.getEntity())), jsonObject(jsonb.toJson(entries.get(1))));
        }
    }

    @Test
    void readsCompleteIdenticalHeroRepeatedlyFromItsLocation() throws Exception {
        String owner = createPlayer();
        try (Response created = create(owner, VALID); var jsonb = JsonbBuilder.create()) {
            String heroId = ((HeroResponse) created.getEntity()).id;
            try (Response first = heroes.get(owner, heroId, security(owner)); Response second = heroes.get(owner, heroId, security(owner))) {
                assertEquals(200, first.getStatus());
                assertEquals(200, second.getStatus());
                JsonObject original = jsonObject(jsonb.toJson(created.getEntity()));
                assertEquals(original, jsonObject(jsonb.toJson(first.getEntity())));
                assertEquals(original, jsonObject(jsonb.toJson(second.getEntity())));
            }
        }
    }

    @Test
    void queryErrorsAreStructuredAndIdsAreStrictlyValidated() {
        String owner = createPlayer();
        String unknown = UUID.randomUUID().toString();
        try (Response listUnknown = heroes.list(unknown, security(owner));
             Response getUnknownPlayer = heroes.get(unknown, UUID.randomUUID().toString(), security(owner));
             Response getUnknownHero = heroes.get(owner, UUID.randomUUID().toString(), security(owner));
             Response invalidPlayer = heroes.list("not-a-uuid", security(owner));
             Response invalidHero = heroes.get(owner, "1-1-1-1-1", security(owner))) {
            assertError(404, "PLAYER_NOT_FOUND", listUnknown);
            assertError(404, "PLAYER_NOT_FOUND", getUnknownPlayer);
            assertError(404, "HERO_NOT_FOUND", getUnknownHero);
            assertError(400, "INVALID_REQUEST", invalidPlayer);
            assertError(400, "INVALID_REQUEST", invalidHero);
        }
    }

    @Test
    void hidesHeroWhenTheOwnerIdentifierDoesNotMatch() {
        String owner = createPlayer();
        String other = createPlayer();
        try (Response created = create(owner, VALID)) {
            String heroId = ((HeroResponse) created.getEntity()).id;
            try (Response wrongOwner = heroes.get(other, heroId, security(other))) {
                assertError(404, "HERO_NOT_FOUND", wrongOwner);
            }
        }
    }

    @Test
    void authenticatedPlayerCannotActForAnotherAccount() {
        String owner = createPlayer();
        String other = createPlayer();
        try (Response denied = heroes.create(owner, VALID, uriInfo("/players/" + owner + "/heroes"), security(other));
             Response deniedList = heroes.list(owner, security(other));
             Response created = create(owner, VALID)) {
            assertError(403, "FORBIDDEN", denied);
            assertError(403, "FORBIDDEN", deniedList);
            assertEquals(201, created.getStatus());
            try (Response deniedDetail = heroes.get(owner, ((HeroResponse) created.getEntity()).id, security(other))) {
                assertError(403, "FORBIDDEN", deniedDetail);
            }
        }
    }

    @Test
    void unauthenticatedPlayerCannotCreateOrReadHeroes() {
        String owner = createPlayer();
        try (Response create = heroes.create(owner, VALID, uriInfo("/players/" + owner + "/heroes"), null);
             Response list = heroes.list(owner, null);
             Response get = heroes.get(owner, UUID.randomUUID().toString(), null)) {
            assertError(401, "NOT_AUTHENTICATED", create);
            assertError(401, "NOT_AUTHENTICATED", list);
            assertError(401, "NOT_AUTHENTICATED", get);
        }
    }

    private JsonObject jsonObject(String json) {
        try (var reader = Json.createReader(new StringReader(json))) {
            return reader.readObject();
        }
    }

    private String createPlayer() {
        String suffix = UUID.randomUUID().toString().replace("-", "");
        String body = """
                {"pseudonym":"p_%s","email":"%s@example.test","password":"example-password"}
                """.formatted(suffix.substring(0, 16), suffix);
        try (Response response = players.create(body, uriInfo("/players"))) {
            assertEquals(201, response.getStatus());
            return response.getLocation().getPath().substring("/players/".length());
        }
    }

    private Response create(String playerId, String body) {
        PlayerSecurityContext context;
        try {
            context = security(playerId);
        } catch (IllegalArgumentException exception) {
            context = new PlayerSecurityContext(UUID.randomUUID(), false);
        }
        return heroes.create(playerId, body, uriInfo("/players/" + playerId + "/heroes"), context);
    }

    private PlayerSecurityContext security(String playerId) {
        return new PlayerSecurityContext(UUID.fromString(playerId), false);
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
