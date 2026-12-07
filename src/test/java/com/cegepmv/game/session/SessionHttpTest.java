package com.cegepmv.game.session;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.cegepmv.game.config.ApplicationContext;
import com.cegepmv.game.player.FakePasswordHasher;
import com.cegepmv.game.player.HttpTestAccounts;
import jakarta.json.Json;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.Set;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class SessionHttpTest {
    private static final HttpClient CLIENT = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5)).build();
    private static HttpServer server;
    private static URI playersUri;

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
    void registerLoginAndUseBearerAcrossModules() throws Exception {
        var account = HttpTestAccounts.register(CLIENT, playersUri);
        String token = HttpTestAccounts.login(CLIENT, playersUri, account.email().toUpperCase(Locale.ROOT));
        var profileResponse = get(account.location(), "Bearer " + token);
        assertEquals(200, profileResponse.statusCode());
        var profile = HttpTestAccounts.json(profileResponse.body());
        assertEquals(Set.of("id", "pseudonym", "email"), profile.keySet());
        assertEquals(account.id(), profile.getString("id"));
        assertEquals(account.pseudonym(), profile.getString("pseudonym"));
        assertEquals(account.email(), profile.getString("email"));
        HttpResponse<String> lobby = CLIENT.send(HttpRequest.newBuilder(playersUri.resolve("/lobbies"))
                .header("Authorization", "Bearer " + token).POST(HttpRequest.BodyPublishers.noBody()).build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(201, lobby.statusCode());
        var body = HttpTestAccounts.json(lobby.body());
        assertEquals(account.id(), body.getString("hostId"));
        assertEquals(account.pseudonym(), body.getJsonArray("players").getJsonObject(0).getString("pseudonym"));
        assertEquals(200, get(playersUri.resolve("/heroes"), "Bearer " + token).statusCode());
    }

    @Test
    void protectedRoutesRejectUnauthenticatedRequestsAndOtherOwners() throws Exception {
        var owner = HttpTestAccounts.register(CLIENT, playersUri);
        var other = HttpTestAccounts.register(CLIENT, playersUri);
        for (URI uri : new URI[]{owner.location(), playersUri.resolve("/heroes"), playersUri.resolve("/lobbies")}) {
            HttpResponse<String> missing = get(uri, null);
            assertEquals(401, missing.statusCode());
            assertEquals("NOT_AUTHENTICATED", HttpTestAccounts.json(missing.body()).getString("error"));
            assertEquals(401, get(uri, "Bearer invalid").statusCode());
        }
        assertEquals(403, get(owner.location(), other.authorization()).statusCode());
        String heroRequest = """
                {"name":"Session Alia","species":"HUMAN","heroClass":"WARRIOR",
                 "abilities":{"strength":10,"dexterity":10,"constitution":10,"intelligence":10,"wisdom":10,"charisma":10}}
                """;
        HttpResponse<String> created = CLIENT.send(HttpRequest.newBuilder(playersUri.resolve("/heroes"))
                .header("Authorization", owner.authorization()).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(heroRequest)).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(201, created.statusCode());
        URI heroLocation = URI.create(created.headers().firstValue("Location").orElseThrow());
        assertEquals(200, get(heroLocation, owner.authorization()).statusCode());
        assertEquals(403, get(heroLocation, other.authorization()).statusCode());
    }

    @Test
    void invalidCredentialsAndMissingFieldsAreHandled() throws Exception {
        var account = HttpTestAccounts.register(CLIENT, playersUri);
        URI sessions = playersUri.resolve("/sessions");
        String wrong = Json.createObjectBuilder().add("email", account.email()).add("password", "incorrect").build().toString();
        String unknown = Json.createObjectBuilder().add("email", "unknown@example.test").add("password", "incorrect").build().toString();
        HttpResponse<String> wrongResponse = HttpTestAccounts.post(CLIENT, sessions, wrong);
        HttpResponse<String> unknownResponse = HttpTestAccounts.post(CLIENT, sessions, unknown);
        assertEquals(401, wrongResponse.statusCode());
        assertEquals(401, unknownResponse.statusCode());
        assertEquals(HttpTestAccounts.json(wrongResponse.body()), HttpTestAccounts.json(unknownResponse.body()));
        assertEquals("INVALID_CREDENTIALS", HttpTestAccounts.json(wrongResponse.body()).getString("error"));
        assertEquals(400, HttpTestAccounts.post(CLIENT, sessions, "{}").statusCode());
    }

    private HttpResponse<String> get(URI uri, String authorization) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5)).GET();
        if (authorization != null) request.header("Authorization", authorization);
        return CLIENT.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
