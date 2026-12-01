package com.cegepmv.game.hero;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.config.ApplicationContext;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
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
    private static final String HERO = """
            {"name":"Ada","species":"DWARF","heroClass":"WARRIOR",
             "abilityScores":{"strength":10,"dexterity":10,"constitution":16,"intelligence":10,"wisdom":10,"charisma":10}}
            """;

    @BeforeAll
    static void startServer() {
        server = GrizzlyHttpServerFactory.createHttpServer(URI.create("http://127.0.0.1:0/"),
                ApplicationContext.createResourceConfig());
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
        HttpResponse<String> unknown = createHero(playersUri.resolve("/players/" + UUID.randomUUID()), HERO);
        assertEquals(404, unknown.statusCode());
        assertEquals("PLAYER_NOT_FOUND", json(unknown.body()).getString("error"));
        HttpResponse<String> invalid = createHero(owner, HERO.replace("\"strength\":10", "\"strength\":2"));
        assertEquals(400, invalid.statusCode());
        assertEquals("INVALID_REQUEST", json(invalid.body()).getString("error"));
        assertEquals(201, createHero(owner, HERO.replace("Ada", "Lina")).statusCode());
    }

    private URI createPlayer() throws Exception {
        HttpResponse<String> response = CLIENT.send(HttpRequest.newBuilder(playersUri).timeout(Duration.ofSeconds(5))
                .POST(HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(201, response.statusCode());
        return URI.create(response.headers().firstValue("Location").orElseThrow());
    }

    private HttpResponse<String> createHero(URI owner, String body) throws Exception {
        return CLIENT.send(HttpRequest.newBuilder(URI.create(owner + "/heroes")).timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private JsonObject json(String body) {
        try (var reader = Json.createReader(new StringReader(body))) {
            return reader.readObject();
        }
    }
}
