package com.cegepmv.game.player.api;

import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import java.io.StringReader;

record CreatePlayerRequest(String pseudonym, String email, char[] password) {
    static CreatePlayerRequest parse(String body) {
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("Le corps JSON est requis.");
        }
        JsonObject request;
        try (var reader = Json.createReader(new StringReader(body))) {
            request = reader.readObject();
        } catch (JsonException exception) {
            throw new IllegalArgumentException("Le corps doit être un objet JSON valide.");
        }
        return new CreatePlayerRequest(requiredString(request, "pseudonym"), requiredString(request, "email"),
                requiredString(request, "password").toCharArray());
    }

    private static String requiredString(JsonObject object, String field) {
        if (!(object.get(field) instanceof JsonString value)) {
            throw new IllegalArgumentException(field + " doit être une chaîne de caractères.");
        }
        return value.getString();
    }
}
