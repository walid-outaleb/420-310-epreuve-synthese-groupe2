package com.cegepmv.game.lobby;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.config.ApplicationContext;
import com.cegepmv.game.player.FakePasswordHasher;
import com.cegepmv.game.player.HttpTestAccounts;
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

class LobbyHttpTest {
    private static HttpServer server;
    private static URI lobbiesUri;
    private static final HttpClient CLIENT = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5)).build();
    private static final Map<String, HttpTestAccounts.Account> ACCOUNTS = new HashMap<>();

    @BeforeAll
    static void startServer() {
        server = GrizzlyHttpServerFactory.createHttpServer(
                URI.create("http://127.0.0.1:0/"), ApplicationContext.createResourceConfig(new FakePasswordHasher()));
        int port = server.getListener("grizzly").getPort();
        lobbiesUri = URI.create("http://127.0.0.1:" + port + "/lobbies");
    }

    @AfterAll
    static void stopServer() {
        if (server != null) {
            server.shutdownNow();
        }
    }

    @Test
    void givenPlayer_whenCreatingLobby_thenReturnsCreatedWithLocationAndLobbyRepresentation() throws Exception {
        String playerId = newPlayerId();

        HttpResponse<String> response = createLobby(playerId);

        assertEquals(201, response.statusCode());
        URI location = URI.create(response.headers().firstValue("Location").orElseThrow());
        assertTrue(location.getPath().startsWith("/lobbies/"));
        String lobbyId = location.getPath().substring("/lobbies/".length());
        assertTrue(response.body().contains("\"id\":\"" + lobbyId + "\""));
        assertTrue(response.body().contains("\"state\":\"OPEN\""));
        assertTrue(response.body().contains("\"hostId\":\"" + playerId + "\""));
        assertTrue(response.body().contains("\"pseudonym\":\"" + ACCOUNTS.get(playerId).pseudonym() + "\""));
        assertTrue(response.body().contains("\"availableSeats\":3"));
        assertTrue(response.body().contains("\"hero\":null"));
    }

    @Test
    void givenPlayerAlreadyInOpenLobby_whenCreatingLobby_thenReturnsConflict() throws Exception {
        String playerId = newPlayerId();
        createLobby(playerId);

        HttpResponse<String> response = createLobby(playerId);

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"ALREADY_IN_LOBBY\""));
        assertTrue(response.body().contains("\"description\""));
    }

    @Test
    void givenNoBearerToken_whenCreatingLobby_thenReturnsNotAuthenticated() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(lobbiesUri)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(401, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"NOT_AUTHENTICATED\""));
    }

    @Test
    void givenCreatedLobby_whenListingLobbies_thenItAppearsWithPlayerCount() throws Exception {
        String playerId = newPlayerId();
        String lobbyId = lobbyIdOf(createLobby(playerId));

        HttpResponse<String> response = get(lobbiesUri, playerId);

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"id\":\"" + lobbyId + "\""));
        assertTrue(response.body().contains("\"playerCount\":1"));
        assertTrue(response.body().contains("\"maxPlayers\":4"));
    }

    @Test
    void givenCreatedLobby_whenGettingIt_thenReturnsItsRepresentation() throws Exception {
        String playerId = newPlayerId();
        String lobbyId = lobbyIdOf(createLobby(playerId));

        HttpResponse<String> response = get(URI.create(lobbiesUri + "/" + lobbyId), newPlayerId());

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"id\":\"" + lobbyId + "\""));
        assertTrue(response.body().contains("\"hostId\":\"" + playerId + "\""));
        assertTrue(!response.body().contains("email"));
    }

    @Test
    void givenUnknownLobby_whenGettingIt_thenReturnsNotFound() throws Exception {
        HttpResponse<String> response =
                get(URI.create(lobbiesUri + "/" + UUID.randomUUID()), newPlayerId());

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"LOBBY_NOT_FOUND\""));
    }

    @Test
    void givenNoBearerToken_whenListingLobbies_thenReturnsNotAuthenticated() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(lobbiesUri).GET().build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(401, response.statusCode());
    }

    @Test
    void givenOpenLobby_whenAnotherPlayerJoins_thenReturnsCreatedWithLocationAndTwoPlayers() throws Exception {
        String lobbyId = lobbyIdOf(createLobby(newPlayerId()));
        String newcomerId = newPlayerId();

        HttpResponse<String> response = join(lobbyId, newcomerId);

        assertEquals(201, response.statusCode());
        assertEquals(
                "/lobbies/" + lobbyId + "/players/" + newcomerId,
                URI.create(response.headers().firstValue("Location").orElseThrow()).getPath());
        assertTrue(response.body().contains("\"availableSeats\":2"));
        assertTrue(response.body().contains("\"playerId\":\"" + newcomerId + "\""));
    }

    @Test
    void givenFullLobby_whenFifthPlayerJoins_thenReturnsLobbyFull() throws Exception {
        String lobbyId = lobbyIdOf(createLobby(newPlayerId()));
        join(lobbyId, newPlayerId());
        join(lobbyId, newPlayerId());
        join(lobbyId, newPlayerId());

        HttpResponse<String> response = join(lobbyId, newPlayerId());

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"LOBBY_FULL\""));
    }

    @Test
    void givenMember_whenJoiningSameLobbyAgain_thenReturnsAlreadyMember() throws Exception {
        String lobbyId = lobbyIdOf(createLobby(newPlayerId()));
        String playerId = newPlayerId();
        join(lobbyId, playerId);

        HttpResponse<String> response = join(lobbyId, playerId);

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"ALREADY_MEMBER\""));
    }

    @Test
    void givenMemberOfAnotherLobby_whenJoining_thenReturnsAlreadyInLobby() throws Exception {
        String playerId = newPlayerId();
        createLobby(playerId);
        String otherLobbyId = lobbyIdOf(createLobby(newPlayerId()));

        HttpResponse<String> response = join(otherLobbyId, playerId);

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"ALREADY_IN_LOBBY\""));
    }

    @Test
    void givenUnknownLobby_whenJoining_thenReturnsNotFound() throws Exception {
        HttpResponse<String> response = join(UUID.randomUUID().toString(), newPlayerId());

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"LOBBY_NOT_FOUND\""));
    }

    @Test
    void givenMember_whenLeaving_thenReturnsNoContentAndSeatIsFreed() throws Exception {
        String lobbyId = lobbyIdOf(createLobby(newPlayerId()));
        String playerId = newPlayerId();
        join(lobbyId, playerId);

        HttpResponse<String> response = leave(lobbyId, playerId);

        assertEquals(204, response.statusCode());
        assertTrue(get(URI.create(lobbiesUri + "/" + lobbyId), playerId).body().contains("\"availableSeats\":3"));
    }

    @Test
    void givenNonMember_whenLeaving_thenReturnsPlayerNotInLobby() throws Exception {
        String lobbyId = lobbyIdOf(createLobby(newPlayerId()));
        String strangerId = newPlayerId();

        HttpResponse<String> response = leave(lobbyId, strangerId);

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"PLAYER_NOT_IN_LOBBY\""));
    }

    @Test
    void givenLastMember_whenLeaving_thenLobbyDisappears() throws Exception {
        String hostId = newPlayerId();
        String lobbyId = lobbyIdOf(createLobby(hostId));

        leave(lobbyId, hostId);

        assertEquals(404, get(URI.create(lobbiesUri + "/" + lobbyId), hostId).statusCode());
        assertTrue(!get(lobbiesUri, hostId).body().contains(lobbyId));
    }

    @Test
    void givenHostLeaves_whenAnotherPlayerRemains_thenHeBecomesHost() throws Exception {
        String hostId = newPlayerId();
        String lobbyId = lobbyIdOf(createLobby(hostId));
        String otherId = newPlayerId();
        join(lobbyId, otherId);

        leave(lobbyId, hostId);

        assertTrue(get(URI.create(lobbiesUri + "/" + lobbyId), otherId).body().contains("\"hostId\":\"" + otherId + "\""));
    }

    @Test
    void givenMemberWithOwnHero_whenSelectingHero_thenReturnsOkAndLobbyShowsHeroName() throws Exception {
        String playerId = newPlayerId();
        String lobbyId = lobbyIdOf(createLobby(playerId));
        String heroId = createHero(playerId, "Thorin");

        HttpResponse<String> response = selectHero(lobbyId, playerId, playerId, heroBody(heroId));

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"hero\":{\"id\":\"" + heroId + "\",\"name\":\"Thorin "));
    }

    @Test
    void givenMemberWithoutHero_whenGettingLobby_thenHeroIsNull() throws Exception {
        String playerId = newPlayerId();
        String lobbyId = lobbyIdOf(createLobby(playerId));

        HttpResponse<String> response = get(URI.create(lobbiesUri + "/" + lobbyId), playerId);

        assertTrue(response.body().contains("\"hero\":null"));
    }

    @Test
    void givenHeroAlreadySelected_whenSelectingAnotherOne_thenItReplacesThePreviousOne() throws Exception {
        String playerId = newPlayerId();
        String lobbyId = lobbyIdOf(createLobby(playerId));
        selectHero(lobbyId, playerId, playerId, heroBody(createHero(playerId, "Thorin")));

        HttpResponse<String> response =
                selectHero(lobbyId, playerId, playerId, heroBody(createHero(playerId, "Eldrin")));

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"name\":\"Eldrin "));
        assertTrue(!response.body().contains("\"name\":\"Thorin "));
    }

    @Test
    void givenAnotherPlayerAsPathPlayer_whenSelectingHero_thenReturnsForbidden() throws Exception {
        String hostId = newPlayerId();
        String lobbyId = lobbyIdOf(createLobby(hostId));
        String otherId = newPlayerId();
        join(lobbyId, otherId);
        String heroId = createHero(otherId, "Brann");

        HttpResponse<String> response = selectHero(lobbyId, otherId, hostId, heroBody(heroId));

        assertEquals(403, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"FORBIDDEN\""));
    }

    @Test
    void givenHeroOfAnotherPlayer_whenSelectingHero_thenReturnsForbidden() throws Exception {
        String hostId = newPlayerId();
        String lobbyId = lobbyIdOf(createLobby(hostId));
        String otherHeroId = createHero(newPlayerId(), "Brann");

        HttpResponse<String> response = selectHero(lobbyId, hostId, hostId, heroBody(otherHeroId));

        assertEquals(403, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"FORBIDDEN\""));
    }

    @Test
    void givenMissingHeroId_whenSelectingHero_thenReturnsInvalidRequest() throws Exception {
        String playerId = newPlayerId();
        String lobbyId = lobbyIdOf(createLobby(playerId));

        HttpResponse<String> response = selectHero(lobbyId, playerId, playerId, "{}");

        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"INVALID_REQUEST\""));
    }

    @Test
    void givenUnknownLobby_whenSelectingHero_thenReturnsLobbyNotFound() throws Exception {
        String playerId = newPlayerId();
        String heroId = createHero(playerId, "Thorin");

        HttpResponse<String> response =
                selectHero(UUID.randomUUID().toString(), playerId, playerId, heroBody(heroId));

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"LOBBY_NOT_FOUND\""));
    }

    @Test
    void givenUnknownHero_whenSelectingHero_thenReturnsHeroNotFound() throws Exception {
        String playerId = newPlayerId();
        String lobbyId = lobbyIdOf(createLobby(playerId));

        HttpResponse<String> response =
                selectHero(lobbyId, playerId, playerId, heroBody(UUID.randomUUID().toString()));

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"HERO_NOT_FOUND\""));
    }

    @Test
    void givenPlayerNotInLobby_whenSelectingHero_thenReturnsPlayerNotInLobby() throws Exception {
        String lobbyId = lobbyIdOf(createLobby(newPlayerId()));
        String strangerId = newPlayerId();
        String heroId = createHero(strangerId, "Thorin");

        HttpResponse<String> response = selectHero(lobbyId, strangerId, strangerId, heroBody(heroId));

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"PLAYER_NOT_IN_LOBBY\""));
    }

    @Test
    void givenNoToken_whenSelectingHero_thenReturnsUnauthorized() throws Exception {
        String playerId = newPlayerId();
        String lobbyId = lobbyIdOf(createLobby(playerId));
        HttpRequest request = HttpRequest.newBuilder(playerHeroUri(lobbyId, playerId))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(heroBody(createHero(playerId, "Thorin"))))
                .build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(401, response.statusCode());
    }

    private static URI playerHeroUri(String lobbyId, String playerId) {
        return URI.create(lobbiesUri + "/" + lobbyId + "/players/" + playerId + "/hero");
    }

    private static String heroBody(String heroId) {
        return "{\"heroId\":\"" + heroId + "\"}";
    }

    private static HttpResponse<String> selectHero(String lobbyId, String playerId, String requesterId, String body)
            throws Exception {
        HttpRequest request = HttpRequest.newBuilder(playerHeroUri(lobbyId, playerId))
                .header("Authorization", ACCOUNTS.get(requesterId).authorization())
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static String createHero(String playerId, String name) throws Exception {
        String body = "{\"name\":\"" + name + " " + lettersOf(UUID.randomUUID().toString()) + "\","
                + "\"species\":\"DWARF\",\"heroClass\":\"WARRIOR\","
                + "\"abilityScores\":{\"strength\":10,\"dexterity\":10,\"constitution\":16,"
                + "\"intelligence\":10,\"wisdom\":10,\"charisma\":10}}";
        HttpRequest request = HttpRequest.newBuilder(lobbiesUri.resolve("/players/" + playerId + "/heroes"))
                .header("Authorization", ACCOUNTS.get(playerId).authorization())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(201, response.statusCode());
        return HttpTestAccounts.json(response.body()).getString("id");
    }

    private static String lettersOf(String text) {
        StringBuilder letters = new StringBuilder();
        for (char character : text.toCharArray()) {
            if (Character.isLetter(character)) {
                letters.append(character);
            } else if (Character.isDigit(character)) {
                letters.append((char) ('g' + (character - '0')));
            }
        }
        return letters.substring(0, 12);
    }

    private static HttpResponse<String> leave(String lobbyId, String playerId) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(lobbiesUri + "/" + lobbyId))
                .header("Authorization", ACCOUNTS.get(playerId).authorization())
                .DELETE()
                .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> join(String lobbyId, String playerId) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(lobbiesUri + "/" + lobbyId + "/players"))
                .header("Authorization", ACCOUNTS.get(playerId).authorization())
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static String lobbyIdOf(HttpResponse<String> createResponse) {
        String path = URI.create(createResponse.headers().firstValue("Location").orElseThrow()).getPath();
        return path.substring("/lobbies/".length());
    }

    private static HttpResponse<String> get(URI uri, String playerId) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(uri).header("Authorization", ACCOUNTS.get(playerId).authorization()).GET().build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static String newPlayerId() throws Exception {
        HttpTestAccounts.Account account = HttpTestAccounts.register(CLIENT, lobbiesUri.resolve("/players"));
        ACCOUNTS.put(account.id(), account);
        return account.id();
    }

    private static HttpResponse<String> createLobby(String playerId) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(lobbiesUri)
                .header("Authorization", ACCOUNTS.get(playerId).authorization())
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
