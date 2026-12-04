package com.cegepmv.game.hero.api;

import com.cegepmv.game.hero.application.CreateHeroCommand;
import com.cegepmv.game.hero.domain.HeroClass;
import com.cegepmv.game.hero.domain.InitialAbilityScores;
import com.cegepmv.game.hero.domain.Species;
import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import java.io.StringReader;
import java.util.UUID;

final class CreateHeroRequest {
    private CreateHeroRequest() {}

    static CreateHeroCommand parse(UUID playerId, String body) {
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("Le corps JSON est requis.");
        }
        JsonObject request;
        try (var reader = Json.createReader(new StringReader(body))) {
            request = reader.readObject();
        } catch (JsonException exception) {
            throw new IllegalArgumentException("Le corps doit être un objet JSON valide.");
        }
        if (!(request.get("abilityScores") instanceof JsonObject scores)) {
            throw new IllegalArgumentException("abilityScores doit être un objet contenant les six caractéristiques.");
        }
        return new CreateHeroCommand(playerId, requiredString(request, "name"),
                parseEnum(Species.class, requiredString(request, "species"), "species"),
                parseEnum(HeroClass.class, requiredString(request, "heroClass"), "heroClass"),
                new InitialAbilityScores(requiredInt(scores, "strength"), requiredInt(scores, "dexterity"),
                        requiredInt(scores, "constitution"), requiredInt(scores, "intelligence"),
                        requiredInt(scores, "wisdom"), requiredInt(scores, "charisma")));
    }

    private static String requiredString(JsonObject object, String field) {
        if (!(object.get(field) instanceof JsonString value) || value.getString().isBlank()) {
            throw new IllegalArgumentException(field + " doit être une chaîne non vide.");
        }
        return value.getString();
    }

    private static int requiredInt(JsonObject object, String field) {
        if (!(object.get(field) instanceof JsonNumber value) || !value.isIntegral()) {
            throw new IllegalArgumentException(field + " doit être un nombre entier.");
        }
        try {
            return value.intValueExact();
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException(field + " doit être comprise entre 3 et 18.");
        }
    }

    private static <T extends Enum<T>> T parseEnum(Class<T> type, String value, String field) {
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(field + " contient une valeur inconnue.");
        }
    }
}
