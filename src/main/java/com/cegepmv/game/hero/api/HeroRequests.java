package com.cegepmv.game.hero.api;

import com.cegepmv.game.hero.application.CreateHeroCommand;
import com.cegepmv.game.hero.domain.HeroClass;
import com.cegepmv.game.hero.domain.Species;
import com.cegepmv.game.hero.domain.exception.InvalidRequestException;
import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import java.io.StringReader;

final class HeroRequests {

    private HeroRequests() {}

    static CreateHeroCommand createHero(String playerId, String body) {
        JsonObject request = readObject(body);
        if (!(request.get("abilities") instanceof JsonObject abilities)) {
            throw new InvalidRequestException("Le champ abilities est requis.");
        }
        return new CreateHeroCommand(
                playerId,
                requiredString(request, "name"),
                parseEnum(Species.class, requiredString(request, "species"), "species"),
                parseEnum(HeroClass.class, requiredString(request, "heroClass"), "heroClass"),
                requiredInt(abilities, "strength"),
                requiredInt(abilities, "dexterity"),
                requiredInt(abilities, "constitution"),
                requiredInt(abilities, "intelligence"),
                requiredInt(abilities, "wisdom"),
                requiredInt(abilities, "charisma"));
    }

    static String equipmentId(String body) {
        return requiredString(readObject(body), "equipmentId");
    }

    static String targetHeroId(String body) {
        return requiredString(readObject(body), "targetHeroId");
    }

    private static JsonObject readObject(String body) {
        if (body == null || body.isBlank()) {
            throw new InvalidRequestException("Le corps JSON est requis.");
        }
        try (var reader = Json.createReader(new StringReader(body))) {
            return reader.readObject();
        } catch (JsonException | ClassCastException exception) {
            throw new InvalidRequestException("Le corps doit être un objet JSON valide.");
        }
    }

    private static String requiredString(JsonObject object, String field) {
        if (!(object.get(field) instanceof JsonString value)) {
            throw new InvalidRequestException("Le champ " + field + " est requis.");
        }
        return value.getString();
    }

    private static int requiredInt(JsonObject object, String field) {
        if (!(object.get(field) instanceof JsonNumber value) || !value.isIntegral()) {
            throw new InvalidRequestException("Le champ " + field + " doit être un nombre entier.");
        }
        try {
            return value.intValueExact();
        } catch (ArithmeticException exception) {
            return Integer.MAX_VALUE;
        }
    }

    private static <T extends Enum<T>> T parseEnum(Class<T> type, String value, String field) {
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException exception) {
            throw new InvalidRequestException("Le champ " + field + " contient une valeur inconnue.");
        }
    }
}
