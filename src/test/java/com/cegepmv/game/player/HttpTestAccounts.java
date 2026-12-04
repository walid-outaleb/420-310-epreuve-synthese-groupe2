package com.cegepmv.game.player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

public final class HttpTestAccounts {
    public static final String PASSWORD = "example-password";

    private HttpTestAccounts() {}

    public record Account(String id, URI location, String token, String pseudonym, String email) {
        public String authorization() {
            return "Bearer " + token;
        }
    }

    public static Account register(HttpClient client, URI playersUri) throws Exception {
        String suffix = UUID.randomUUID().toString().replace("-", "");
        String pseudonym = "p_" + suffix.substring(0, 16);
        String email = suffix + "@example.test";
        String account = Json.createObjectBuilder().add("pseudonym", pseudonym).add("email", email)
                .add("password", PASSWORD).build().toString();
        HttpResponse<String> created = post(client, playersUri, account);
        assertEquals(201, created.statusCode());
        String id = json(created.body()).getString("id");
        String token = login(client, playersUri, email);
        return new Account(id, URI.create(created.headers().firstValue("Location").orElseThrow()), token, pseudonym, email);
    }

    public static String login(HttpClient client, URI playersUri, String email) throws Exception {
        String body = Json.createObjectBuilder().add("email", email).add("password", PASSWORD).build().toString();
        HttpResponse<String> response = post(client, playersUri.resolve("/sessions"), body);
        assertEquals(201, response.statusCode());
        return json(response.body()).getString("token");
    }

    public static HttpResponse<String> post(HttpClient client, URI uri, String body) throws Exception {
        return client.send(HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    public static JsonObject json(String body) {
        try (var reader = Json.createReader(new StringReader(body))) {
            return reader.readObject();
        }
    }
}
