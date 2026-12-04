package com.cegepmv.game.hero;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.config.ApplicationContext;
import com.cegepmv.game.player.FakePasswordHasher;
import com.cegepmv.game.player.HttpTestAccounts;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
import java.util.HashMap;
import java.util.Map;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class HeroHttpTest {
    private static final HttpClient CLIENT = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5)).build();
    private static HttpServer server;
    private static URI playersUri;
    private static final Map<URI, HttpTestAccounts.Account> ACCOUNTS = new HashMap<>();
    private static final String HERO = """
            {"name":"Ada","species":"DWARF","heroClass":"WARRIOR",
             "abilityScores":{"strength":10,"dexterity":10,"constitution":16,"intelligence":10,"wisdom":10,"charisma":10}}
            """;

    @BeforeAll
    static void startServer() {
        server = GrizzlyHttpServerFactory.createHttpServer(URI.create("http://127.0.0.1:0/"),
                ApplicationContext.createResourceConfig(new FakePasswordHasher()));
        playersUri = URI.create("http://127.0.0.1:" + server.getListener("grizzly").getPort() + "/players");
    }

    @AfterAll
    static void stopServer() {
        if (server != null) server.shutdownNow();
    }

    @Test
    void createsHeroAndRejectsDuplicateAcrossSeparateRequests() throws Exception {
        URI owner = createPlayer();
        URI other = createPlayer();
        HttpResponse<String> created = createHero(owner, HERO);
        assertEquals(201, created.statusCode());
        JsonObject body = json(created.body());
        assertEquals(owner.getPath().substring("/players/".length()), body.getString("playerId"));
        assertEquals(16, body.getInt("health"));
        assertEquals(18, body.getJsonObject("abilityScores").getInt("constitution"));
        assertTrue(created.headers().firstValue("Location").orElseThrow().endsWith("/heroes/" + body.getString("id")));
        HttpResponse<String> duplicate = createHero(other, HERO);
        assertEquals(409, duplicate.statusCode());
        assertEquals("HERO_NAME_TAKEN", json(duplicate.body()).getString("error"));
    }

    @Test
    void unknownPlayerAndInvalidRequestsReturnStructuredErrors() throws Exception {
        URI owner = createPlayer();
        HttpResponse<String> unknown = createHero(playersUri.resolve("/players/" + UUID.randomUUID()), HERO, owner);
        assertEquals(404, unknown.statusCode());
        assertEquals("PLAYER_NOT_FOUND", json(unknown.body()).getString("error"));
        HttpResponse<String> invalid = createHero(owner, HERO.replace("\"strength\":10", "\"strength\":2"));
        assertEquals(400, invalid.statusCode());
        assertEquals("INVALID_REQUEST", json(invalid.body()).getString("error"));
        assertEquals(201, createHero(owner, HERO.replace("Ada", "Lina")).statusCode());
    }

    @Test
    void listsEmptyAndPopulatedHeroesAndReadsLocationRepeatedly() throws Exception {
        URI owner = createPlayer();
        URI other = createPlayer();
        URI collection = URI.create(owner + "/heroes");
        HttpResponse<String> empty = get(collection, owner);
        assertEquals(200, empty.statusCode());
        assertTrue(array(empty.body()).isEmpty());
        HttpResponse<String> created = createHero(owner, HERO.replace("Ada", "Mira"));
        assertEquals(201, created.statusCode());
        assertEquals(201, createHero(other, HERO.replace("Ada", "Nora")).statusCode());
        URI location = URI.create(created.headers().firstValue("Location").orElseThrow());
        HttpResponse<String> listed = get(collection, owner);
        assertEquals(200, listed.statusCode());
        assertEquals(1, array(listed.body()).size());
        assertEquals(json(created.body()), array(listed.body()).getJsonObject(0));
        for (int i = 0; i < 2; i++) {
            HttpResponse<String> loaded = get(location, owner);
            assertEquals(200, loaded.statusCode());
            assertEquals(json(created.body()), json(loaded.body()));
        }
    }

    @Test
    void queryErrorsIncludeUnknownPlayerUnknownHeroAndWrongOwner() throws Exception {
        URI owner = createPlayer();
        URI other = createPlayer();
        URI unknown = playersUri.resolve("/players/" + UUID.randomUUID());
        HttpResponse<String> unknownPlayer = get(URI.create(unknown + "/heroes"), owner);
        assertEquals(404, unknownPlayer.statusCode());
        assertEquals("PLAYER_NOT_FOUND", json(unknownPlayer.body()).getString("error"));
        HttpResponse<String> unknownHero = get(URI.create(owner + "/heroes/" + UUID.randomUUID()), owner);
        assertEquals(404, unknownHero.statusCode());
        assertEquals("HERO_NOT_FOUND", json(unknownHero.body()).getString("error"));
        HttpResponse<String> created = createHero(owner, HERO.replace("Ada", "Orla"));
        assertEquals(201, created.statusCode());
        String heroId = json(created.body()).getString("id");
        HttpResponse<String> wrongOwner = get(URI.create(other + "/heroes/" + heroId), other);
        assertEquals(404, wrongOwner.statusCode());
        assertEquals("HERO_NOT_FOUND", json(wrongOwner.body()).getString("error"));
        HttpResponse<String> badId = get(URI.create(owner + "/heroes/bad-id"), owner);
        assertEquals(400, badId.statusCode());
        assertEquals("INVALID_REQUEST", json(badId.body()).getString("error"));
    }

    private HttpResponse<String> get(URI uri, URI requester) throws Exception {
        return CLIENT.send(HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5))
                        .header("Authorization", ACCOUNTS.get(requester).authorization()).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private JsonArray array(String body) {
        try (var reader = Json.createReader(new StringReader(body))) {
            return reader.readArray();
        }
    }

    private URI createPlayer() throws Exception {
        HttpTestAccounts.Account account = HttpTestAccounts.register(CLIENT, playersUri);
        ACCOUNTS.put(account.location(), account);
        return account.location();
    }

    private HttpResponse<String> createHero(URI owner, String body) throws Exception {
        return createHero(owner, body, owner);
    }

    private HttpResponse<String> createHero(URI owner, String body, URI requester) throws Exception {
        return CLIENT.send(HttpRequest.newBuilder(URI.create(owner + "/heroes")).timeout(Duration.ofSeconds(5))
                .header("Authorization", ACCOUNTS.get(requester).authorization())
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private JsonObject json(String body) {
        try (var reader = Json.createReader(new StringReader(body))) {
            return reader.readObject();
        }
    }
}
