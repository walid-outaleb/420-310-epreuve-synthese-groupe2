package com.cegepmv.game.hero.api;

import com.cegepmv.game.hero.application.AttackOutput;
import jakarta.json.bind.annotation.JsonbTypeSerializer;
import jakarta.json.bind.serializer.JsonbSerializer;
import jakarta.json.bind.serializer.SerializationContext;
import jakarta.json.stream.JsonGenerator;

@JsonbTypeSerializer(AttackResponse.Serializer.class)
public final class AttackResponse {

    private final AttackOutput output;

    private AttackResponse(AttackOutput output) {
        this.output = output;
    }

    public static AttackResponse from(AttackOutput output) {
        return new AttackResponse(output);
    }

    public static final class Serializer implements JsonbSerializer<AttackResponse> {

        @Override
        public void serialize(AttackResponse response, JsonGenerator generator, SerializationContext context) {
            AttackOutput attack = response.output;
            generator.writeStartObject();
            generator.write("attackerId", attack.attackerId());
            generator.write("targetId", attack.targetId());
            generator.write("roll", attack.roll());
            generator.write("attackTotal", attack.attackTotal());
            generator.write("targetArmorClass", attack.targetArmorClass());
            generator.write("outcome", attack.outcome());
            generator.write("damage", attack.damage());
            generator.writeStartObject("targetHitPoints");
            generator.write("current", attack.targetHitPoints().current());
            generator.write("max", attack.targetHitPoints().max());
            generator.writeEnd();
            generator.write("targetDefeated", attack.targetDefeated());
            generator.write("experienceGained", attack.experienceGained());
            if (attack.itemGained() == null) {
                generator.writeNull("itemGained");
            } else {
                generator.writeStartObject("itemGained");
                generator.write("id", attack.itemGained().id());
                generator.write("name", attack.itemGained().name());
                generator.writeEnd();
            }
            generator.write("gameState", attack.gameState());
            generator.writeEnd();
        }
    }
}
