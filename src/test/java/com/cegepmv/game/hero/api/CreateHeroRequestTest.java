package com.cegepmv.game.hero.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.cegepmv.game.hero.domain.HeroClass;
import com.cegepmv.game.hero.domain.InitialAbilityScores;
import com.cegepmv.game.hero.domain.Species;
import org.junit.jupiter.api.Test;
import java.util.UUID;

class CreateHeroRequestTest {
    private static final UUID PLAYER = UUID.randomUUID();
    private static final String VALID = """
            {"name":"Lina","species":"ELF","heroClass":"MAGE",
             "abilityScores":{"strength":3,"dexterity":18,"constitution":10,"intelligence":10,"wisdom":10,"charisma":10}}
            """;

    @Test
    void parsesAllRequiredFields() {
        var command = CreateHeroRequest.parse(PLAYER, VALID);
        assertEquals(PLAYER, command.playerId());
        assertEquals("Lina", command.name());
        assertEquals(Species.ELF, command.species());
        assertEquals(HeroClass.MAGE, command.heroClass());
        assertEquals(new InitialAbilityScores(3, 18, 10, 10, 10, 10), command.abilityScores());
    }

    @Test
    void rejectsMalformedOrNonObjectJson() {
        for (String body : new String[]{null, "", "{", "[]", "null", "{}"}) {
            assertThrows(IllegalArgumentException.class, () -> CreateHeroRequest.parse(PLAYER, body));
        }
    }

    @Test
    void rejectsUnknownSpeciesAndClass() {
        assertThrows(IllegalArgumentException.class, () -> CreateHeroRequest.parse(PLAYER, VALID.replace("ELF", "INVALID")));
        assertThrows(IllegalArgumentException.class, () -> CreateHeroRequest.parse(PLAYER, VALID.replace("MAGE", "INVALID")));
    }

    @Test
    void rejectsMissingWrongTypeAndOutOfRangeCharacteristics() {
        for (String body : new String[]{VALID.replace("\"strength\":3,", ""), VALID.replace("3,", "2,"),
                VALID.replace("18,", "19,"), VALID.replace("3,", "3.5,"), VALID.replace("3,", "\"3\","),
                VALID.replace("3,", "2147483648,"), VALID.replace("3,", "null,")}) {
            assertThrows(IllegalArgumentException.class, () -> CreateHeroRequest.parse(PLAYER, body));
        }
    }

    @Test
    void rejectsMissingOrWrongTypeName() {
        assertThrows(IllegalArgumentException.class, () -> CreateHeroRequest.parse(PLAYER, VALID.replace("\"name\":\"Lina\",", "")));
        assertThrows(IllegalArgumentException.class, () -> CreateHeroRequest.parse(PLAYER, VALID.replace("\"Lina\"", "42")));
    }
}
