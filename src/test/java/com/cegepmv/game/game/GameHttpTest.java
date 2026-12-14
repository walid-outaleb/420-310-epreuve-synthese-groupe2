package com.cegepmv.game.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.config.ApplicationContext;
import com.cegepmv.game.player.FakePasswordHasher;
import com.cegepmv.game.player.HttpTestAccounts;
import jakarta.json.JsonObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class GameHttpTest {

    private static final HttpClient CLIENT =
            HttpClient.newBuilder()
                    .version(HttpClient.Version.HTTP_1_1)
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();
    private static final Map<String, HttpTestAccounts.Account> ACCOUNTS = new HashMap<>();
    private static HttpServer server;
    private static URI baseUri;

    @BeforeAll
    static void startServer() {
        server =
                GrizzlyHttpServerFactory.createHttpServer(
                        URI.create("http://127.0.0.1:0/"),
                        ApplicationContext.createResourceConfig(new FakePasswordHasher()));
        baseUri = URI.create("http://127.0.0.1:" + server.getListener("grizzly").getPort());
    }

    @AfterAll
    static void stopServer() {
        if (server != null) {
            server.shutdownNow();
        }
    }

    @Test
    void givenTwoReadyPlayers_whenHostStartsGame_thenReturnsCreatedWithLocationAndGame() throws Exception {
        String hostId = newPlayerId();
        String guestId = newPlayerId();
        String lobbyId = readyLobby(hostId, guestId);

        HttpResponse<String> response = startGame(lobbyId, hostId);

        assertEquals(201, response.statusCode());
        JsonObject game = HttpTestAccounts.json(response.body());
        assertEquals(
                "/games/" + game.getString("id"),
                URI.create(response.headers().firstValue("Location").orElseThrow()).getPath());
        assertEquals(lobbyId, game.getString("lobbyId"));
        assertEquals("FREE_FOR_ALL", game.getString("mode"));
        assertEquals("IN_PROGRESS", game.getString("state"));
        assertTrue(response.body().contains("\"winnerHeroId\":null"));
        assertEquals(2, game.getJsonArray("heroes").size());
        JsonObject firstHero = game.getJsonArray("heroes").getJsonObject(0);
        assertEquals(hostId, firstHero.getString("playerId"));
        assertEquals(1, firstHero.getInt("level"));
        assertEquals(
                firstHero.getJsonObject("hitPoints").getInt("max"),
                firstHero.getJsonObject("hitPoints").getInt("current"));
    }

    @Test
    void givenStartedGame_whenPlayerOfTheGameGetsIt_thenReturnsOkWithoutPrivateSheet() throws Exception {
        String hostId = newPlayerId();
        String guestId = newPlayerId();
        String gameId = gameIdOf(startGame(readyLobby(hostId, guestId), hostId));

        HttpResponse<String> response = getGame(gameId, guestId);

        assertEquals(200, response.statusCode());
        assertEquals(gameId, HttpTestAccounts.json(response.body()).getString("id"));
        assertFalse(response.body().contains("abilities"));
        assertFalse(response.body().contains("inventory"));
    }

    @Test
    void givenOutsider_whenGettingGame_thenReturnsForbidden() throws Exception {
        String hostId = newPlayerId();
        String gameId = gameIdOf(startGame(readyLobby(hostId, newPlayerId()), hostId));

        HttpResponse<String> response = getGame(gameId, newPlayerId());

        assertEquals(403, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"FORBIDDEN\""));
    }

    @Test
    void givenUnknownGame_whenGettingIt_thenReturnsGameNotFound() throws Exception {
        HttpResponse<String> response = getGame(UUID.randomUUID().toString(), newPlayerId());

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"GAME_NOT_FOUND\""));
    }

    @Test
    void givenNoToken_whenGettingGame_thenReturnsUnauthorized() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(baseUri.resolve("/games/" + UUID.randomUUID())).GET().build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(401, response.statusCode());
    }

    @Test
    void givenNoToken_whenStartingGame_thenReturnsUnauthorized() throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder(baseUri.resolve("/lobbies/" + UUID.randomUUID() + "/game"))
                        .POST(HttpRequest.BodyPublishers.noBody())
                        .build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(401, response.statusCode());
    }

    @Test
    void givenNonHost_whenStartingGame_thenReturnsNotHost() throws Exception {
        String hostId = newPlayerId();
        String guestId = newPlayerId();
        String lobbyId = readyLobby(hostId, guestId);

        HttpResponse<String> response = startGame(lobbyId, guestId);

        assertEquals(403, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"NOT_HOST\""));
    }

    @Test
    void givenUnknownLobby_whenStartingGame_thenReturnsLobbyNotFound() throws Exception {
        HttpResponse<String> response = startGame(UUID.randomUUID().toString(), newPlayerId());

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"LOBBY_NOT_FOUND\""));
    }

    @Test
    void givenHostAlone_whenStartingGame_thenReturnsNotEnoughPlayersAndLobbyStaysOpen() throws Exception {
        String hostId = newPlayerId();
        String lobbyId = lobbyIdOf(createLobby(hostId));
        selectHero(lobbyId, hostId, createHero(hostId, "Thorin"));

        HttpResponse<String> response = startGame(lobbyId, hostId);

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"NOT_ENOUGH_PLAYERS\""));
        assertEquals(201, join(lobbyId, newPlayerId()).statusCode());
    }

    @Test
    void givenMemberWithoutHero_whenStartingGame_thenReturnsPlayersNotReady() throws Exception {
        String hostId = newPlayerId();
        String guestId = newPlayerId();
        String lobbyId = lobbyIdOf(createLobby(hostId));
        selectHero(lobbyId, hostId, createHero(hostId, "Thorin"));
        join(lobbyId, guestId);

        HttpResponse<String> response = startGame(lobbyId, hostId);

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"PLAYERS_NOT_READY\""));
    }

    @Test
    void givenStartedGame_whenStartingAgain_thenReturnsGameAlreadyStarted() throws Exception {
        String hostId = newPlayerId();
        String lobbyId = readyLobby(hostId, newPlayerId());
        startGame(lobbyId, hostId);

        HttpResponse<String> response = startGame(lobbyId, hostId);

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"GAME_ALREADY_STARTED\""));
    }

    @Test
    void givenStartedGame_whenSomeoneJoinsLeavesOrChangesHero_thenReturnsGameAlreadyStarted() throws Exception {
        String hostId = newPlayerId();
        String guestId = newPlayerId();
        String lobbyId = readyLobby(hostId, guestId);
        startGame(lobbyId, hostId);

        HttpResponse<String> joining = join(lobbyId, newPlayerId());
        HttpResponse<String> leaving = leave(lobbyId, guestId);
        HttpResponse<String> changingHero = selectHero(lobbyId, guestId, createHero(guestId, "Brann"));

        assertEquals(409, joining.statusCode());
        assertTrue(joining.body().contains("\"error\":\"GAME_ALREADY_STARTED\""));
        assertEquals(409, leaving.statusCode());
        assertTrue(leaving.body().contains("\"error\":\"GAME_ALREADY_STARTED\""));
        assertEquals(409, changingHero.statusCode());
        assertTrue(changingHero.body().contains("\"error\":\"GAME_ALREADY_STARTED\""));
    }

    @Test
    void givenStartedGame_whenListingOpenLobbies_thenItIsNotListed() throws Exception {
        String hostId = newPlayerId();
        String lobbyId = readyLobby(hostId, newPlayerId());
        startGame(lobbyId, hostId);

        HttpResponse<String> response = get(baseUri.resolve("/lobbies"), hostId);

        assertFalse(response.body().contains(lobbyId));
    }

    @Test
    void givenHeroInGameInProgress_whenOwnerSelectsItInAnotherLobby_thenReturnsHeroInGame() throws Exception {
        String hostId = newPlayerId();
        String lobbyId = lobbyIdOf(createLobby(hostId));
        String heroId = createHero(hostId, "Thorin");
        selectHero(lobbyId, hostId, heroId);
        String guestId = newPlayerId();
        join(lobbyId, guestId);
        selectHero(lobbyId, guestId, createHero(guestId, "Eldrin"));
        startGame(lobbyId, hostId);
        String otherLobbyId = lobbyIdOf(createLobby(hostId));

        HttpResponse<String> response = selectHero(otherLobbyId, hostId, heroId);

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"HERO_IN_GAME\""));
    }

    @Test
    void givenReadyGame_whenAttacking_thenReturnsTheAttackReport() throws Exception {
        String hostId = newPlayerId();
        String guestId = newPlayerId();
        JsonObject game = HttpTestAccounts.json(startGame(readyLobby(hostId, guestId), hostId).body());
        String hostHero = game.getJsonArray("heroes").getJsonObject(0).getString("id");
        String guestHero = game.getJsonArray("heroes").getJsonObject(1).getString("id");

        HttpResponse<String> response = attack(hostId, hostHero, guestHero);

        assertEquals(200, response.statusCode());
        JsonObject attack = HttpTestAccounts.json(response.body());
        assertEquals(hostHero, attack.getString("attackerId"));
        assertEquals(guestHero, attack.getString("targetId"));
        assertTrue(attack.getInt("roll") >= 1 && attack.getInt("roll") <= 20);
        assertTrue(List.of("HIT", "MISS", "CRITICAL_HIT", "CRITICAL_MISS").contains(attack.getString("outcome")));
        assertEquals(16, attack.getInt("targetArmorClass"));
        assertTrue(response.body().contains("\"itemGained\":") && response.body().contains("\"targetHitPoints\":{"));
        if (!attack.getBoolean("targetDefeated")) {
            assertTrue(response.body().contains("\"itemGained\":null"));
            assertEquals(0, attack.getInt("experienceGained"));
            assertEquals("IN_PROGRESS", attack.getString("gameState"));
        }
    }

    @Test
    void givenReadyGame_whenOneHeroDefeatsTheOther_thenTheGameEndsAndTheHeroesAreFreedAndRestored() throws Exception {
        String hostId = newPlayerId();
        String guestId = newPlayerId();
        String lobbyId = readyLobby(hostId, guestId);
        JsonObject game = HttpTestAccounts.json(startGame(lobbyId, hostId).body());
        String gameId = game.getString("id");
        String hostHero = game.getJsonArray("heroes").getJsonObject(0).getString("id");
        String guestHero = game.getJsonArray("heroes").getJsonObject(1).getString("id");

        JsonObject last = null;
        for (int attempt = 0; attempt < 600; attempt++) {
            last = HttpTestAccounts.json(attack(hostId, hostHero, guestHero).body());
            if (last.getBoolean("targetDefeated")) {
                break;
            }
        }

        assertTrue(last.getBoolean("targetDefeated"));
        assertEquals(0, last.getJsonObject("targetHitPoints").getInt("current"));
        assertEquals(300, last.getInt("experienceGained"));
        assertEquals("healing-potion", last.getJsonObject("itemGained").getString("id"));
        assertEquals("FINISHED", last.getString("gameState"));

        JsonObject finished = HttpTestAccounts.json(getGame(gameId, guestId).body());
        assertEquals("FINISHED", finished.getString("state"));
        assertEquals(hostHero, finished.getString("winnerHeroId"));
        for (int index = 0; index < 2; index++) {
            JsonObject hero = finished.getJsonArray("heroes").getJsonObject(index);
            assertEquals(hero.getJsonObject("hitPoints").getInt("max"), hero.getJsonObject("hitPoints").getInt("current"));
        }
        assertEquals(2, finished.getJsonArray("heroes").getJsonObject(0).getInt("level"));

        JsonObject winnerSheet = HttpTestAccounts.json(get(baseUri.resolve("/heroes/" + hostHero), hostId).body());
        assertEquals(300, winnerSheet.getInt("experience"));
        assertEquals(3, winnerSheet.getJsonArray("inventory").size());

        assertEquals(409, attack(hostId, hostHero, guestHero).statusCode());
        String freshLobby = lobbyIdOf(createLobby(hostId));
        assertEquals(200, selectHero(freshLobby, hostId, hostHero).statusCode());
    }

    @Test
    void givenHeroAttackingHimself_whenAttacking_thenReturnsInvalidTarget() throws Exception {
        String hostId = newPlayerId();
        String guestId = newPlayerId();
        JsonObject game = HttpTestAccounts.json(startGame(readyLobby(hostId, guestId), hostId).body());
        String hostHero = game.getJsonArray("heroes").getJsonObject(0).getString("id");

        HttpResponse<String> response = attack(hostId, hostHero, hostHero);

        assertEquals(422, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"INVALID_TARGET\""));
    }

    @Test
    void givenUnknownTarget_whenAttacking_thenReturnsTargetNotFound() throws Exception {
        String hostId = newPlayerId();
        String guestId = newPlayerId();
        JsonObject game = HttpTestAccounts.json(startGame(readyLobby(hostId, guestId), hostId).body());
        String hostHero = game.getJsonArray("heroes").getJsonObject(0).getString("id");

        HttpResponse<String> response = attack(hostId, hostHero, UUID.randomUUID().toString());

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"TARGET_NOT_FOUND\""));
    }

    @Test
    void givenHeroOfAnotherPlayer_whenAttackingWithIt_thenReturnsForbidden() throws Exception {
        String hostId = newPlayerId();
        String guestId = newPlayerId();
        JsonObject game = HttpTestAccounts.json(startGame(readyLobby(hostId, guestId), hostId).body());
        String hostHero = game.getJsonArray("heroes").getJsonObject(0).getString("id");
        String guestHero = game.getJsonArray("heroes").getJsonObject(1).getString("id");

        HttpResponse<String> response = attack(guestId, hostHero, guestHero);

        assertEquals(403, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"FORBIDDEN\""));
    }

    @Test
    void givenHeroInNoGame_whenAttacking_thenReturnsHeroNotInGame() throws Exception {
        String playerId = newPlayerId();
        String otherId = newPlayerId();
        String loner = createHero(playerId, "Loner");
        String other = createHero(otherId, "Other");

        HttpResponse<String> response = attack(playerId, loner, other);

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"HERO_NOT_IN_GAME\""));
    }

    @Test
    void givenTargetInAnotherGame_whenAttacking_thenReturnsTargetNotInSameGame() throws Exception {
        String hostId = newPlayerId();
        String guestId = newPlayerId();
        JsonObject first = HttpTestAccounts.json(startGame(readyLobby(hostId, guestId), hostId).body());
        String otherHostId = newPlayerId();
        String otherGuestId = newPlayerId();
        JsonObject second = HttpTestAccounts.json(startGame(readyLobby(otherHostId, otherGuestId), otherHostId).body());
        String hostHero = first.getJsonArray("heroes").getJsonObject(0).getString("id");
        String strangerHero = second.getJsonArray("heroes").getJsonObject(0).getString("id");

        HttpResponse<String> response = attack(hostId, hostHero, strangerHero);

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"TARGET_NOT_IN_SAME_GAME\""));
    }

    @Test
    void givenMissingTarget_whenAttacking_thenReturnsInvalidRequest() throws Exception {
        String hostId = newPlayerId();
        String guestId = newPlayerId();
        JsonObject game = HttpTestAccounts.json(startGame(readyLobby(hostId, guestId), hostId).body());
        String hostHero = game.getJsonArray("heroes").getJsonObject(0).getString("id");
        HttpRequest request =
                HttpRequest.newBuilder(baseUri.resolve("/heroes/" + hostHero + "/attacks"))
                        .header("Authorization", ACCOUNTS.get(hostId).authorization())
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString("{}"))
                        .build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"INVALID_REQUEST\""));
    }

    private static HttpResponse<String> attack(String playerId, String heroId, String targetHeroId) throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder(baseUri.resolve("/heroes/" + heroId + "/attacks"))
                        .header("Authorization", ACCOUNTS.get(playerId).authorization())
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString("{\"targetHeroId\":\"" + targetHeroId + "\"}"))
                        .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static String readyLobby(String hostId, String guestId) throws Exception {
        String lobbyId = lobbyIdOf(createLobby(hostId));
        selectHero(lobbyId, hostId, createHero(hostId, "Thorin"));
        join(lobbyId, guestId);
        selectHero(lobbyId, guestId, createHero(guestId, "Eldrin"));
        return lobbyId;
    }

    private static HttpResponse<String> startGame(String lobbyId, String playerId) throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder(baseUri.resolve("/lobbies/" + lobbyId + "/game"))
                        .header("Authorization", ACCOUNTS.get(playerId).authorization())
                        .POST(HttpRequest.BodyPublishers.noBody())
                        .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> getGame(String gameId, String playerId) throws Exception {
        return get(baseUri.resolve("/games/" + gameId), playerId);
    }

    private static HttpResponse<String> get(URI uri, String playerId) throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder(uri)
                        .header("Authorization", ACCOUNTS.get(playerId).authorization())
                        .GET()
                        .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> createLobby(String playerId) throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder(baseUri.resolve("/lobbies"))
                        .header("Authorization", ACCOUNTS.get(playerId).authorization())
                        .POST(HttpRequest.BodyPublishers.noBody())
                        .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> join(String lobbyId, String playerId) throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder(baseUri.resolve("/lobbies/" + lobbyId + "/players"))
                        .header("Authorization", ACCOUNTS.get(playerId).authorization())
                        .POST(HttpRequest.BodyPublishers.noBody())
                        .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> leave(String lobbyId, String playerId) throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder(baseUri.resolve("/lobbies/" + lobbyId))
                        .header("Authorization", ACCOUNTS.get(playerId).authorization())
                        .DELETE()
                        .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> selectHero(String lobbyId, String playerId, String heroId) throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder(baseUri.resolve("/lobbies/" + lobbyId + "/players/" + playerId + "/hero"))
                        .header("Authorization", ACCOUNTS.get(playerId).authorization())
                        .header("Content-Type", "application/json")
                        .PUT(HttpRequest.BodyPublishers.ofString("{\"heroId\":\"" + heroId + "\"}"))
                        .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static String createHero(String playerId, String name) throws Exception {
        String body =
                "{\"name\":\"" + name + " " + lettersOf(UUID.randomUUID().toString()) + "\","
                        + "\"species\":\"DWARF\",\"heroClass\":\"WARRIOR\","
                        + "\"abilities\":{\"strength\":10,\"dexterity\":10,\"constitution\":16,"
                        + "\"intelligence\":10,\"wisdom\":10,\"charisma\":10}}";
        HttpRequest request =
                HttpRequest.newBuilder(baseUri.resolve("/heroes"))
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

    private static String lobbyIdOf(HttpResponse<String> createResponse) {
        String path = URI.create(createResponse.headers().firstValue("Location").orElseThrow()).getPath();
        return path.substring("/lobbies/".length());
    }

    private static String gameIdOf(HttpResponse<String> startResponse) {
        String path = URI.create(startResponse.headers().firstValue("Location").orElseThrow()).getPath();
        return path.substring("/games/".length());
    }

    private static String newPlayerId() throws Exception {
        HttpTestAccounts.Account account = HttpTestAccounts.register(CLIENT, baseUri.resolve("/players"));
        ACCOUNTS.put(account.id(), account);
        return account.id();
    }
}
