package com.cegepmv.game.equipment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.config.ApplicationContext;
import com.cegepmv.game.player.FakePasswordHasher;
import com.cegepmv.game.player.HttpTestAccounts;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class EquipmentHttpTest {

    private static final HttpClient CLIENT =
            HttpClient.newBuilder()
                    .version(HttpClient.Version.HTTP_1_1)
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();
    private static HttpServer server;
    private static URI baseUri;
    private static HttpTestAccounts.Account account;

    @BeforeAll
    static void startServer() throws Exception {
        server =
                GrizzlyHttpServerFactory.createHttpServer(
                        URI.create("http://127.0.0.1:0/"),
                        ApplicationContext.createResourceConfig(new FakePasswordHasher()));
        baseUri = URI.create("http://127.0.0.1:" + server.getListener("grizzly").getPort());
        account = HttpTestAccounts.register(CLIENT, baseUri.resolve("/players"));
    }

    @AfterAll
    static void stopServer() {
        if (server != null) {
            server.shutdownNow();
        }
    }

    @Test
    void givenPlayer_whenListingCatalog_thenReturnsTheNineEquipments() throws Exception {
        HttpResponse<String> response = get("/equipment");

        assertEquals(200, response.statusCode());
        assertEquals(9, jsonArray(response.body()).size());
    }

    @Test
    void givenCatalog_whenReadingTheLongsword_thenShowsDamageDieAndAbility() throws Exception {
        JsonObject longsword = jsonArray(get("/equipment").body()).getJsonObject(0);

        assertEquals("longsword", longsword.getString("id"));
        assertEquals("Épée longue", longsword.getString("name"));
        assertEquals("WEAPON", longsword.getString("type"));
        assertEquals("1d8", longsword.getString("damageDie"));
        assertEquals("STRENGTH", longsword.getString("ability"));
    }

    @Test
    void givenCatalog_whenReadingLeatherArmor_thenShowsCategoryArmorClassAndAbility() throws Exception {
        JsonObject leather = jsonArray(get("/equipment").body()).getJsonObject(6);

        assertEquals("leather-armor", leather.getString("id"));
        assertEquals("LIGHT", leather.getString("category"));
        assertEquals(11, leather.getInt("baseArmorClass"));
        assertEquals("DEXTERITY", leather.getString("ability"));
    }

    @Test
    void givenCatalog_whenReadingThePotion_thenShowsHealing() throws Exception {
        JsonObject potion = jsonArray(get("/equipment").body()).getJsonObject(8);

        assertEquals("POTION", potion.getString("type"));
        assertEquals("2d4 + 2", potion.getString("healing"));
    }

    @Test
    void givenChainMail_whenGettingIt_thenAbilityIsNull() throws Exception {
        HttpResponse<String> response = get("/equipment/chain-mail");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"ability\":null"));
        JsonObject chainMail = jsonObject(response.body());
        assertEquals("HEAVY", chainMail.getString("category"));
        assertEquals(16, chainMail.getInt("baseArmorClass"));
        assertEquals(JsonValue.ValueType.NULL, chainMail.get("ability").getValueType());
    }

    @Test
    void givenUnknownEquipment_whenGettingIt_thenReturnsEquipmentNotFound() throws Exception {
        HttpResponse<String> response = get("/equipment/fists");

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"EQUIPMENT_NOT_FOUND\""));
    }

    @Test
    void givenNoToken_whenListingCatalog_thenReturnsUnauthorized() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(baseUri.resolve("/equipment")).GET().build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(401, response.statusCode());
    }

    @Test
    void givenNoToken_whenGettingAnEquipment_thenReturnsUnauthorized() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(baseUri.resolve("/equipment/axe")).GET().build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(401, response.statusCode());
    }

    private static HttpResponse<String> get(String path) throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder(baseUri.resolve(path))
                        .header("Authorization", account.authorization())
                        .GET()
                        .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static JsonObject jsonObject(String body) {
        return HttpTestAccounts.json(body);
    }

    private static JsonArray jsonArray(String body) {
        try (var reader = jakarta.json.Json.createReader(new StringReader(body))) {
            return reader.readArray();
        }
    }
}
