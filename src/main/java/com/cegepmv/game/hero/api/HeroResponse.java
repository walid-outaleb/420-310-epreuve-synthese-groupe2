package com.cegepmv.game.hero.api;

import com.cegepmv.game.hero.application.HeroOutput;
import com.cegepmv.game.hero.application.HeroOutput.AbilityOutput;
import com.cegepmv.game.hero.application.HeroOutput.ItemOutput;
import jakarta.json.bind.annotation.JsonbTypeSerializer;
import jakarta.json.bind.serializer.JsonbSerializer;
import jakarta.json.bind.serializer.SerializationContext;
import jakarta.json.stream.JsonGenerator;

@JsonbTypeSerializer(HeroResponse.Serializer.class)
public final class HeroResponse {

    private final HeroOutput output;

    private HeroResponse(HeroOutput output) {
        this.output = output;
    }

    public static HeroResponse from(HeroOutput output) {
        return new HeroResponse(output);
    }

    public static final class Serializer implements JsonbSerializer<HeroResponse> {

        @Override
        public void serialize(HeroResponse response, JsonGenerator generator, SerializationContext context) {
            HeroOutput hero = response.output;
            generator.writeStartObject();
            generator.write("id", hero.id());
            generator.write("playerId", hero.playerId());
            generator.write("name", hero.name());
            generator.write("species", hero.species());
            generator.write("heroClass", hero.heroClass());
            generator.write("level", hero.level());
            generator.write("experience", hero.experience());
            generator.writeStartObject("abilities");
            for (AbilityOutput ability : hero.abilities()) {
                generator.writeStartObject(ability.name());
                generator.write("score", ability.score());
                generator.write("modifier", ability.modifier());
                generator.writeEnd();
            }
            generator.writeEnd();
            generator.writeStartObject("hitPoints");
            generator.write("current", hero.hitPoints().current());
            generator.write("max", hero.hitPoints().max());
            generator.writeEnd();
            writeItem(generator, "weapon", hero.weapon());
            writeItem(generator, "armor", hero.armor());
            generator.writeStartArray("inventory");
            for (ItemOutput item : hero.inventory()) {
                generator.writeStartObject();
                generator.write("id", item.id());
                generator.write("name", item.name());
                generator.writeEnd();
            }
            generator.writeEnd();
            generator.writeEnd();
        }

        private static void writeItem(JsonGenerator generator, String field, ItemOutput item) {
            if (item == null) {
                generator.writeNull(field);
                return;
            }
            generator.writeStartObject(field);
            generator.write("id", item.id());
            generator.write("name", item.name());
            generator.writeEnd();
        }
    }
}
