package com.cegepmv.game.hero;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cegepmv.game.config.ApplicationContext;
import com.cegepmv.game.player.FakePasswordHasher;
import com.cegepmv.game.player.HttpTestAccounts;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class HeroHttpTest {

    private static final HttpClient CLIENT =
            HttpClient.newBuilder()
                    .version(HttpClient.Version.HTTP_1_1)
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();
    private static final AtomicInteger SEQUENCE = new AtomicInteger();
    private static HttpServer server;
    private static URI baseUri;

    @BeforeAll
    static void startServer() throws Exception {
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
    void givenValidRequest_whenCreatingAHero_thenReturnsCreatedWithTheSheet() throws Exception {
        HttpTestAccounts.Account account = newAccount();
        String name = uniqueName("Thorin");

        HttpResponse<String> response = post(account, heroBody(name, "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10));

        assertEquals(201, response.statusCode());
        JsonObject hero = HttpTestAccounts.json(response.body());
        assertEquals("/heroes/" + hero.getString("id"), URI.create(response.headers().firstValue("Location").orElseThrow()).getPath());
        assertEquals(account.id(), hero.getString("playerId"));
        assertEquals(name, hero.getString("name"));
        assertEquals(1, hero.getInt("level"));
        assertEquals(0, hero.getInt("experience"));
        assertEquals(16, hero.getJsonObject("abilities").getJsonObject("strength").getInt("score"));
        assertEquals(3, hero.getJsonObject("abilities").getJsonObject("strength").getInt("modifier"));
        assertEquals(15, hero.getJsonObject("hitPoints").getInt("current"));
        assertEquals(15, hero.getJsonObject("hitPoints").getInt("max"));
        assertEquals("longsword", hero.getJsonObject("weapon").getString("id"));
        assertEquals("chain-mail", hero.getJsonObject("armor").getString("id"));
        assertEquals(2, hero.getJsonArray("inventory").size());
    }

    @Test
    void givenSameNameWithAnotherCase_whenCreatingAHero_thenReturnsNameTaken() throws Exception {
        String name = uniqueName("Eldrin");
        post(newAccount(), heroBody(name, "ELF", "RANGER", 10, 14, 10, 12, 10, 10));

        HttpResponse<String> response =
                post(newAccount(), heroBody(name.toLowerCase(), "HUMAN", "WARRIOR", 10, 10, 10, 10, 10, 10));

        assertError(409, "HERO_NAME_TAKEN", response);
    }

    @Test
    void givenInvalidName_whenCreatingAHero_thenReturnsInvalidHeroName() throws Exception {
        HttpResponse<String> response =
                post(newAccount(), heroBody("Mage123", "HUMAN", "WARRIOR", 10, 10, 10, 10, 10, 10));

        assertError(422, "INVALID_HERO_NAME", response);
    }

    @Test
    void givenScoreAboveEighteen_whenCreatingAHero_thenReturnsInvalidAbilityScore() throws Exception {
        HttpResponse<String> response =
                post(newAccount(), heroBody(uniqueName("Brann"), "DWARF", "WARRIOR", 19, 10, 10, 10, 10, 10));

        assertError(422, "INVALID_ABILITY_SCORE", response);
    }

    @Test
    void givenMissingFields_whenCreatingAHero_thenReturnsInvalidRequest() throws Exception {
        assertError(400, "INVALID_REQUEST", post(newAccount(), "{\"name\":\"Brann\"}"));
    }

    @Test
    void givenUnknownClass_whenCreatingAHero_thenReturnsInvalidRequest() throws Exception {
        HttpResponse<String> response =
                post(newAccount(), heroBody(uniqueName("Brann"), "DWARF", "WIZARD", 10, 10, 10, 10, 10, 10));

        assertError(400, "INVALID_REQUEST", response);
    }

    @Test
    void givenMalformedJson_whenCreatingAHero_thenReturnsInvalidRequest() throws Exception {
        assertError(400, "INVALID_REQUEST", post(newAccount(), "{pas du json"));
    }

    @Test
    void givenNoToken_whenCreatingAHero_thenReturnsUnauthorized() throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder(baseUri.resolve("/heroes"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 10, 10, 10, 10, 10, 10)))
                        .build();

        assertEquals(401, CLIENT.send(request, HttpResponse.BodyHandlers.ofString()).statusCode());
    }

    @Test
    void givenPlayerWithTwoHeroes_whenListing_thenShowsOnlyHisOwn() throws Exception {
        HttpTestAccounts.Account account = newAccount();
        String first = uniqueName("Alpha");
        String second = uniqueName("Gamma");
        post(account, heroBody(first, "HUMAN", "WARRIOR", 10, 10, 10, 10, 10, 10));
        post(newAccount(), heroBody(uniqueName("Intrus"), "HUMAN", "WARRIOR", 10, 10, 10, 10, 10, 10));
        post(account, heroBody(second, "ELF", "RANGER", 10, 10, 10, 10, 10, 10));

        HttpResponse<String> response = get(account, "/heroes");

        assertEquals(200, response.statusCode());
        JsonArray heroes = Json.createReader(new StringReader(response.body())).readArray();
        assertEquals(2, heroes.size());
        assertEquals(first, heroes.getJsonObject(0).getString("name"));
        assertEquals("RANGER", heroes.getJsonObject(1).getString("heroClass"));
        assertEquals(JsonValue.ValueType.NUMBER, heroes.getJsonObject(0).get("level").getValueType());
    }

    @Test
    void givenPlayerWithoutHeroes_whenListing_thenReturnsAnEmptyArray() throws Exception {
        HttpResponse<String> response = get(newAccount(), "/heroes");

        assertEquals(200, response.statusCode());
        assertEquals("[]", response.body());
    }

    @Test
    void givenOwnHero_whenGettingTheSheet_thenReturnsIt() throws Exception {
        HttpTestAccounts.Account account = newAccount();
        String heroId = createdId(post(account, heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));

        HttpResponse<String> response = get(account, "/heroes/" + heroId);

        assertEquals(200, response.statusCode());
        assertEquals(heroId, HttpTestAccounts.json(response.body()).getString("id"));
    }

    @Test
    void givenHeroOfAnotherPlayer_whenGettingTheSheet_thenReturnsForbidden() throws Exception {
        String heroId = createdId(post(newAccount(), heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));

        assertError(403, "FORBIDDEN", get(newAccount(), "/heroes/" + heroId));
    }

    @Test
    void givenUnknownHero_whenGettingTheSheet_thenReturnsHeroNotFound() throws Exception {
        HttpResponse<String> response = get(newAccount(), "/heroes/00000000-0000-0000-0000-000000000000");

        assertError(404, "HERO_NOT_FOUND", response);
    }

    @Test
    void givenMalformedHeroId_whenGettingTheSheet_thenReturnsHeroNotFound() throws Exception {
        assertError(404, "HERO_NOT_FOUND", get(newAccount(), "/heroes/invalide"));
    }

    @Test
    void givenNoToken_whenGettingTheSheet_thenReturnsUnauthorized() throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder(baseUri.resolve("/heroes/00000000-0000-0000-0000-000000000000")).GET().build();

        assertEquals(401, CLIENT.send(request, HttpResponse.BodyHandlers.ofString()).statusCode());
    }

    @Test
    void givenCatalogItem_whenAddingToTheInventory_thenReturnsCreatedWithTheUpdatedSheet() throws Exception {
        HttpTestAccounts.Account account = newAccount();
        String heroId = createdId(post(account, heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));

        HttpResponse<String> response = postInventory(account, heroId, "{\"equipmentId\":\"healing-potion\"}");

        assertEquals(201, response.statusCode());
        JsonArray inventory = HttpTestAccounts.json(response.body()).getJsonArray("inventory");
        assertEquals(3, inventory.size());
        assertEquals("healing-potion", inventory.getJsonObject(2).getString("id"));
    }

    @Test
    void givenUnknownEquipment_whenAddingToTheInventory_thenReturnsEquipmentNotFound() throws Exception {
        HttpTestAccounts.Account account = newAccount();
        String heroId = createdId(post(account, heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));

        assertError(404, "EQUIPMENT_NOT_FOUND", postInventory(account, heroId, "{\"equipmentId\":\"fists\"}"));
    }

    @Test
    void givenFullInventory_whenAddingToTheInventory_thenReturnsInventoryFull() throws Exception {
        HttpTestAccounts.Account account = newAccount();
        String heroId = createdId(post(account, heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));
        for (int count = 2; count < 10; count++) {
            postInventory(account, heroId, "{\"equipmentId\":\"healing-potion\"}");
        }

        assertError(409, "INVENTORY_FULL", postInventory(account, heroId, "{\"equipmentId\":\"healing-potion\"}"));
    }

    @Test
    void givenMissingEquipmentId_whenAddingToTheInventory_thenReturnsInvalidRequest() throws Exception {
        HttpTestAccounts.Account account = newAccount();
        String heroId = createdId(post(account, heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));

        assertError(400, "INVALID_REQUEST", postInventory(account, heroId, "{}"));
    }

    @Test
    void givenHeroOfAnotherPlayer_whenAddingToTheInventory_thenReturnsForbidden() throws Exception {
        String heroId = createdId(post(newAccount(), heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));

        assertError(403, "FORBIDDEN", postInventory(newAccount(), heroId, "{\"equipmentId\":\"axe\"}"));
    }

    @Test
    void givenUnknownHero_whenAddingToTheInventory_thenReturnsHeroNotFound() throws Exception {
        HttpResponse<String> response =
                postInventory(newAccount(), "00000000-0000-0000-0000-000000000000", "{\"equipmentId\":\"axe\"}");

        assertError(404, "HERO_NOT_FOUND", response);
    }

    @Test
    void givenAxeInInventory_whenEquippingIt_thenReturnsOkWithTheNewWeapon() throws Exception {
        HttpTestAccounts.Account account = newAccount();
        String heroId = createdId(post(account, heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));
        postInventory(account, heroId, "{\"equipmentId\":\"axe\"}");

        HttpResponse<String> response = send(account, "PUT", "/heroes/" + heroId + "/weapon", "{\"equipmentId\":\"axe\"}");

        assertEquals(200, response.statusCode());
        assertEquals("axe", HttpTestAccounts.json(response.body()).getJsonObject("weapon").getString("id"));
    }

    @Test
    void givenItemNotInInventory_whenEquippingIt_thenReturnsItemNotInInventory() throws Exception {
        HttpTestAccounts.Account account = newAccount();
        String heroId = createdId(post(account, heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));

        HttpResponse<String> response = send(account, "PUT", "/heroes/" + heroId + "/weapon", "{\"equipmentId\":\"axe\"}");

        assertError(409, "ITEM_NOT_IN_INVENTORY", response);
    }

    @Test
    void givenBowForAWarrior_whenEquippingIt_thenReturnsEquipmentNotAllowed() throws Exception {
        HttpTestAccounts.Account account = newAccount();
        String heroId = createdId(post(account, heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));
        postInventory(account, heroId, "{\"equipmentId\":\"bow\"}");

        HttpResponse<String> response = send(account, "PUT", "/heroes/" + heroId + "/weapon", "{\"equipmentId\":\"bow\"}");

        assertError(422, "EQUIPMENT_NOT_ALLOWED", response);
    }

    @Test
    void givenEquippedWeapon_whenUnequippingIt_thenReturnsOkWithANullWeapon() throws Exception {
        HttpTestAccounts.Account account = newAccount();
        String heroId = createdId(post(account, heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));

        HttpResponse<String> first = send(account, "DELETE", "/heroes/" + heroId + "/weapon", null);
        HttpResponse<String> second = send(account, "DELETE", "/heroes/" + heroId + "/weapon", null);

        assertEquals(200, first.statusCode());
        assertTrue(first.body().contains("\"weapon\":null"));
        assertEquals(200, second.statusCode());
        assertEquals(2, HttpTestAccounts.json(second.body()).getJsonArray("inventory").size());
    }

    @Test
    void givenEquippedArmor_whenUnequippingIt_thenReturnsOkWithANullArmor() throws Exception {
        HttpTestAccounts.Account account = newAccount();
        String heroId = createdId(post(account, heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));

        HttpResponse<String> response = send(account, "DELETE", "/heroes/" + heroId + "/armor", null);

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"armor\":null"));
    }

    @Test
    void givenHeroOfAnotherPlayer_whenUnequipping_thenReturnsForbidden() throws Exception {
        String heroId = createdId(post(newAccount(), heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));

        assertError(403, "FORBIDDEN", send(newAccount(), "DELETE", "/heroes/" + heroId + "/weapon", null));
    }

    @Test
    void givenPotionInInventory_whenUsingIt_thenReturnsTheHealingAndConsumesIt() throws Exception {
        HttpTestAccounts.Account account = newAccount();
        String heroId = createdId(post(account, heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));
        postInventory(account, heroId, "{\"equipmentId\":\"healing-potion\"}");

        HttpResponse<String> response = send(account, "POST", "/heroes/" + heroId + "/item-uses", "{\"equipmentId\":\"healing-potion\"}");

        assertEquals(200, response.statusCode());
        JsonObject result = HttpTestAccounts.json(response.body());
        assertEquals("healing-potion", result.getString("equipmentId"));
        assertEquals(0, result.getInt("healed"));
        assertEquals(15, result.getJsonObject("hitPoints").getInt("current"));
        assertEquals(15, result.getJsonObject("hitPoints").getInt("max"));
        assertEquals(2, HttpTestAccounts.json(get(account, "/heroes/" + heroId).body()).getJsonArray("inventory").size());
    }

    @Test
    void givenNoPotion_whenUsingIt_thenReturnsItemNotInInventory() throws Exception {
        HttpTestAccounts.Account account = newAccount();
        String heroId = createdId(post(account, heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));

        HttpResponse<String> response = send(account, "POST", "/heroes/" + heroId + "/item-uses", "{\"equipmentId\":\"healing-potion\"}");

        assertError(409, "ITEM_NOT_IN_INVENTORY", response);
    }

    @Test
    void givenWeapon_whenUsingIt_thenReturnsItemNotUsable() throws Exception {
        HttpTestAccounts.Account account = newAccount();
        String heroId = createdId(post(account, heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));

        HttpResponse<String> response = send(account, "POST", "/heroes/" + heroId + "/item-uses", "{\"equipmentId\":\"longsword\"}");

        assertError(422, "ITEM_NOT_USABLE", response);
    }

    @Test
    void givenUnknownEquipment_whenUsingIt_thenReturnsEquipmentNotFound() throws Exception {
        HttpTestAccounts.Account account = newAccount();
        String heroId = createdId(post(account, heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));

        assertError(404, "EQUIPMENT_NOT_FOUND", send(account, "POST", "/heroes/" + heroId + "/item-uses", "{\"equipmentId\":\"fists\"}"));
    }

    @Test
    void givenHeroOfAnotherPlayer_whenUsingAnItem_thenReturnsForbidden() throws Exception {
        String heroId = createdId(post(newAccount(), heroBody(uniqueName("Thorin"), "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10)));

        assertError(403, "FORBIDDEN", send(newAccount(), "POST", "/heroes/" + heroId + "/item-uses", "{\"equipmentId\":\"healing-potion\"}"));
    }

    private static HttpResponse<String> send(HttpTestAccounts.Account account, String method, String path, String body)
            throws Exception {
        HttpRequest.Builder builder =
                HttpRequest.newBuilder(baseUri.resolve(path)).header("Authorization", account.authorization());
        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        return CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> postInventory(HttpTestAccounts.Account account, String heroId, String body)
            throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder(baseUri.resolve("/heroes/" + heroId + "/inventory"))
                        .header("Authorization", account.authorization())
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpTestAccounts.Account newAccount() throws Exception {
        return HttpTestAccounts.register(CLIENT, baseUri.resolve("/players"));
    }

    private static String uniqueName(String prefix) {
        StringBuilder suffix = new StringBuilder();
        for (char digit : Integer.toString(SEQUENCE.incrementAndGet()).toCharArray()) {
            suffix.append((char) ('a' + (digit - '0')));
        }
        return prefix + " " + suffix;
    }

    private static String heroBody(
            String name, String species, String heroClass, int str, int dex, int con, int intel, int wis, int cha) {
        return "{\"name\":\"" + name + "\",\"species\":\"" + species + "\",\"heroClass\":\"" + heroClass + "\","
                + "\"abilities\":{\"strength\":" + str + ",\"dexterity\":" + dex + ",\"constitution\":" + con
                + ",\"intelligence\":" + intel + ",\"wisdom\":" + wis + ",\"charisma\":" + cha + "}}";
    }

    private static HttpResponse<String> post(HttpTestAccounts.Account account, String body) throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder(baseUri.resolve("/heroes"))
                        .header("Authorization", account.authorization())
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> get(HttpTestAccounts.Account account, String path) throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder(baseUri.resolve(path))
                        .header("Authorization", account.authorization())
                        .GET()
                        .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static String createdId(HttpResponse<String> response) {
        return HttpTestAccounts.json(response.body()).getString("id");
    }

    private static void assertError(int status, String code, HttpResponse<String> response) {
        assertEquals(status, response.statusCode());
        assertTrue(response.body().contains("\"error\":\"" + code + "\""));
    }
}
