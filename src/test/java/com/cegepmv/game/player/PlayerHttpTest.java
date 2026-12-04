package com.cegepmv.game.player;

import static org.junit.jupiter.api.Assertions.*;

import com.cegepmv.game.config.ApplicationContext;
import com.cegepmv.game.player.infrastructure.Argon2idPasswordHasher;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.Set;
import java.time.Duration;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class PlayerHttpTest {
    private static HttpServer server;
    private static URI playersUri;
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1).connectTimeout(Duration.ofSeconds(5)).build();

    @BeforeAll
    static void startServer() {
        server = GrizzlyHttpServerFactory.createHttpServer(
                URI.create("http://127.0.0.1:0/"), ApplicationContext.createResourceConfig(new Argon2idPasswordHasher()));
        playersUri = URI.create("http://127.0.0.1:" + server.getListener("grizzly").getPort() + "/players");
    }

    @AfterAll
    static void stopServer() {
        if (server != null) server.shutdownNow();
    }

    @Test
    void createdPlayersHaveUniqueLocationsAndCanBeRead() throws Exception {
        HttpResponse<String> first = createPlayer();
        HttpResponse<String> second = createPlayer();
        assertEquals(201, first.statusCode());
        assertEquals(201, second.statusCode());
        JsonObject firstBody = json(first.body());
        assertEquals(Set.of("id", "pseudonym", "email"), firstBody.keySet());
        URI firstLocation = URI.create(first.headers().firstValue("Location").orElseThrow());
        URI secondLocation = URI.create(second.headers().firstValue("Location").orElseThrow());
        assertNotEquals(firstLocation, secondLocation);
        assertTrue(firstLocation.getPath().startsWith("/players/"));
        String id = firstLocation.getPath().substring("/players/".length());
        UUID.fromString(id);
        assertEquals(id, firstBody.getString("id"));
        String firstToken = HttpTestAccounts.login(CLIENT, playersUri, firstBody.getString("email"));
        String secondToken = HttpTestAccounts.login(CLIENT, playersUri, json(second.body()).getString("email"));
        HttpResponse<String> loaded = get(firstLocation, firstToken);
        assertEquals(200, loaded.statusCode());
        assertEquals(firstBody, json(loaded.body()));
        assertEquals("no-store", loaded.headers().firstValue("Cache-Control").orElseThrow());
        assertEquals(200, get(secondLocation, secondToken).statusCode());
        assertEquals(200, get(firstLocation, firstToken).statusCode());
        HttpResponse<String> forbidden = get(secondLocation, firstToken);
        assertEquals(403, forbidden.statusCode());
        assertEquals("FORBIDDEN", json(forbidden.body()).getString("error"));
    }

    @Test
    void unknownPlayerReturnsNotFound() throws Exception {
        String token = HttpTestAccounts.register(CLIENT, playersUri).token();
        HttpResponse<String> response = get(playersUri.resolve("/players/" + UUID.randomUUID()), token);
        assertEquals(404, response.statusCode());
        assertEquals("PLAYER_NOT_FOUND", json(response.body()).getString("error"));
        assertFalse(response.body().isBlank());
        assertFalse(response.body().contains("Exception"));
    }

    @Test
    void malformedIdentifierReturnsBadRequest() throws Exception {
        String token = HttpTestAccounts.register(CLIENT, playersUri).token();
        HttpResponse<String> response = get(playersUri.resolve("/players/not-a-uuid"), token);
        assertEquals(400, response.statusCode());
        assertFalse(response.body().isBlank());
        assertFalse(response.body().contains("Exception"));
    }

    @Test
    void malformedCreationBodyIsRejected() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(playersUri).timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{invalid"))
                .build();
        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, response.statusCode());
        assertEquals("INVALID_REQUEST", json(response.body()).getString("error"));
    }

    private static HttpResponse<String> createPlayer() throws Exception {
        String suffix = UUID.randomUUID().toString().replace("-", "");
        return createPlayer("p_" + suffix.substring(0, 16), suffix + "@example.test", "example-password");
    }

    private static HttpResponse<String> createPlayer(String pseudonym, String email, String password) throws Exception {
        String body = Json.createObjectBuilder().add("pseudonym", pseudonym).add("email", email)
                .add("password", password).build().toString();
        HttpRequest request = HttpRequest.newBuilder(playersUri).timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void duplicatePseudonymAndEmailAreCaseInsensitive() throws Exception {
        assertEquals(201, createPlayer("Ada_1", "ada1@example.test", "example-password").statusCode());
        HttpResponse<String> duplicateName = createPlayer("ADA_1", "other1@example.test", "example-password");
        assertEquals(409, duplicateName.statusCode());
        assertEquals("PSEUDONYM_TAKEN", json(duplicateName.body()).getString("error"));
        HttpResponse<String> duplicateEmail = createPlayer("Other1", "ADA1@EXAMPLE.TEST", "example-password");
        assertEquals(409, duplicateEmail.statusCode());
        assertEquals("EMAIL_TAKEN", json(duplicateEmail.body()).getString("error"));
    }

    @Test
    void validatesPasswordAndAccountFields() throws Exception {
        HttpResponse<String> shortPassword = createPlayer("Test_1", "test1@example.test", "1234567");
        assertEquals(422, shortPassword.statusCode());
        assertEquals("PASSWORD_TOO_SHORT", json(shortPassword.body()).getString("error"));
        HttpResponse<String> invalidEmail = createPlayer("Test_1", "bad-email", "example-password");
        assertEquals(400, invalidEmail.statusCode());
        assertEquals("INVALID_REQUEST", json(invalidEmail.body()).getString("error"));
        assertEquals(201, createPlayer("Test_1", "test1@example.test", "example-password").statusCode());
    }

    private static JsonObject json(String body) {
        try (var reader = Json.createReader(new StringReader(body))) {
            return reader.readObject();
        }
    }

    private static HttpResponse<String> get(URI uri, String token) throws Exception {
        return CLIENT.send(HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5))
                .header("Authorization", "Bearer " + token).GET().build(), HttpResponse.BodyHandlers.ofString());
    }
}
