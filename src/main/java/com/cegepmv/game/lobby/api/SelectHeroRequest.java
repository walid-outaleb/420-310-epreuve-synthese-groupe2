package com.cegepmv.game.lobby.api;

import com.cegepmv.game.lobby.domain.exception.InvalidHeroSelectionException;
import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import java.io.StringReader;

final class SelectHeroRequest {

    private SelectHeroRequest() {}

    static String parseHeroId(String body) {
        if (body == null || body.isBlank()) {
            throw new InvalidHeroSelectionException();
        }
        JsonObject request;
        try (var reader = Json.createReader(new StringReader(body))) {
            request = reader.readObject();
        } catch (JsonException | ClassCastException exception) {
            throw new InvalidHeroSelectionException();
        }
        if (!(request.get("heroId") instanceof JsonString heroId) || heroId.getString().isBlank()) {
            throw new InvalidHeroSelectionException();
        }
        return heroId.getString();
    }
}
