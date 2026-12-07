package com.cegepmv.game.player.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.player.FakePasswordHasher;
import com.cegepmv.game.hero.domain.HeroClass;
import com.cegepmv.game.equipment.infrastructure.InMemoryEquipmentRepository;
import com.cegepmv.game.hero.infrastructure.CatalogEquipmentGateway;
import com.cegepmv.game.hero.application.HeroOutputMapper;
import com.cegepmv.game.hero.domain.Species;
import com.cegepmv.game.hero.application.CreateHeroCommand;
import com.cegepmv.game.hero.application.CreateHeroUseCase;
import com.cegepmv.game.hero.infrastructure.InMemoryHeroRepository;
import com.cegepmv.game.player.application.PlayerUseCases;
import com.cegepmv.game.player.infrastructure.InMemoryPlayerRepository;
import com.cegepmv.game.session.api.PlayerSecurityContext;
import jakarta.json.Json;
import jakarta.json.bind.JsonbBuilder;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;
import java.io.StringReader;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PlayerResourceTest {
    private final FakePasswordHasher hasher = new FakePasswordHasher();
    private final InMemoryPlayerRepository repository = new InMemoryPlayerRepository();
    private final PlayerResource resource = new PlayerResource(new PlayerUseCases(repository, hasher));
    private static final String VALID = """
            {"pseudonym":"Ada_1","email":"ada@example.test","password":"example-password"}
            """;

    @Test
    void returnsLocationAndPublicAccountFieldsOnly() throws Exception {
        try (Response response = create(VALID); var jsonb = JsonbBuilder.create()) {
            assertEquals(201, response.getStatus());
            PlayerResponse body = (PlayerResponse) response.getEntity();
            assertEquals("Ada_1", body.pseudonym);
            assertEquals("ada@example.test", body.email);
            assertEquals("/players/" + body.id, response.getLocation().getPath());
            String json = jsonb.toJson(body);
            try (var reader = Json.createReader(new StringReader(json))) {
                assertEquals(Set.of("id", "pseudonym", "email"), reader.readObject().keySet());
            }
            assertFalse(json.contains("example-password"));
            assertFalse(json.contains("fake-hash"));
            try (Response loaded = resource.get(body.id, new PlayerSecurityContext(UUID.fromString(body.id), false))) {
                assertEquals(200, loaded.getStatus());
                try (var reader = Json.createReader(new StringReader(jsonb.toJson(loaded.getEntity())))) {
                    var profile = reader.readObject();
                    assertEquals(Set.of("id", "pseudonym", "email"), profile.keySet());
                    assertEquals(body.id, profile.getString("id"));
                    assertEquals("Ada_1", profile.getString("pseudonym"));
                    assertEquals("ada@example.test", profile.getString("email"));
                }
            }
        }
    }

    @Test
    void profileRequiresAuthenticationAndMatchingAccount() {
        try (Response first = create(VALID);
             Response second = create(VALID.replace("Ada_1", "Other").replace("ada@example.test", "other@example.test"))) {
            String firstId = ((PlayerResponse) first.getEntity()).id;
            UUID secondId = UUID.fromString(((PlayerResponse) second.getEntity()).id);
            try (Response noSession = resource.get(firstId, null);
                 Response forbidden = resource.get(firstId, new PlayerSecurityContext(secondId, false))) {
                assertError(401, "NOT_AUTHENTICATED", noSession);
                assertError(403, "FORBIDDEN", forbidden);
            }
        }
    }

    @Test
    void unknownProfileReturnsStructuredNotFound() {
        try (Response created = create(VALID)) {
            UUID owner = UUID.fromString(((PlayerResponse) created.getEntity()).id);
            try (Response missing = resource.get(UUID.randomUUID().toString(), new PlayerSecurityContext(owner, false))) {
                assertError(404, "PLAYER_NOT_FOUND", missing);
            }
        }
    }

    @Test
    void missingMalformedOrWrongTypeFieldsReturn400() {
        for (String body : new String[]{null, "", "{", "[]", "{}", VALID.replace("\"password\":\"example-password\"", "\"password\":null"),
                VALID.replace("\"Ada_1\"", "1"), VALID.replace("\"ada@example.test\",", "\"bad-email\","),
                VALID.replace("Ada_1", "ab")}) {
            try (Response response = create(body)) {
                assertError(400, "INVALID_REQUEST", response);
            }
        }
        assertEquals(0, hasher.calls());
    }

    @Test
    void shortPasswordReturns422() {
        try (Response response = create(VALID.replace("example-password", "1234567"))) {
            assertError(422, "PASSWORD_TOO_SHORT", response);
        }
        assertEquals(0, hasher.calls());
    }

    @Test
    void duplicatePseudonymAndEmailReturnDistinct409Codes() {
        try (Response first = create(VALID);
             Response duplicateName = create(VALID.replace("Ada_1", "ADA_1").replace("ada@example.test", "other@example.test"));
             Response duplicateEmail = create(VALID.replace("Ada_1", "Other").replace("ada@example.test", "ADA@EXAMPLE.TEST"))) {
            assertEquals(201, first.getStatus());
            assertError(409, "PSEUDONYM_TAKEN", duplicateName);
            assertError(409, "EMAIL_TAKEN", duplicateEmail);
        }
    }

    @Test
    void registeredAccountCanCreateAHeroUsingTheSharedPlayerRepository() {
        try (Response response = create(VALID)) {
            assertEquals(201, response.getStatus());
            UUID owner = UUID.fromString(((PlayerResponse) response.getEntity()).id);
            var heroes = new InMemoryHeroRepository();
            var createHero = new CreateHeroUseCase(heroes, new CatalogEquipmentGateway(new InMemoryEquipmentRepository()), new HeroOutputMapper());
            var hero = createHero.execute(new CreateHeroCommand(owner.toString(), "Ada", Species.HUMAN, HeroClass.WARRIOR,
                    10, 10, 10, 10, 10, 10));
            assertEquals(owner.toString(), hero.playerId());
            assertEquals(owner, heroes.findById(UUID.fromString(hero.id())).orElseThrow().playerId());
        }
    }

    private Response create(String body) {
        UriInfo info = (UriInfo) Proxy.newProxyInstance(UriInfo.class.getClassLoader(), new Class<?>[]{UriInfo.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getAbsolutePathBuilder")) {
                        return UriBuilder.fromUri("http://localhost:8080/players");
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
        return resource.create(body, info);
    }

    private void assertError(int status, String code, Response response) {
        assertEquals(status, response.getStatus());
        Map<?, ?> body = (Map<?, ?>) response.getEntity();
        assertEquals(code, body.get("error"));
        assertTrue(body.get("description") instanceof String);
        assertFalse(body.toString().contains("example-password"));
    }
}
