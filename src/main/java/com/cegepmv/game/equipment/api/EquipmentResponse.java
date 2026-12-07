package com.cegepmv.game.equipment.api;

import com.cegepmv.game.equipment.application.EquipmentOutput;
import jakarta.json.bind.annotation.JsonbTypeSerializer;
import jakarta.json.bind.serializer.JsonbSerializer;
import jakarta.json.bind.serializer.SerializationContext;
import jakarta.json.stream.JsonGenerator;

@JsonbTypeSerializer(EquipmentResponse.Serializer.class)
public final class EquipmentResponse {

    private final EquipmentOutput output;

    private EquipmentResponse(EquipmentOutput output) {
        this.output = output;
    }

    public static EquipmentResponse from(EquipmentOutput output) {
        return new EquipmentResponse(output);
    }

    public static final class Serializer implements JsonbSerializer<EquipmentResponse> {

        @Override
        public void serialize(EquipmentResponse response, JsonGenerator generator, SerializationContext context) {
            EquipmentOutput equipment = response.output;
            generator.writeStartObject();
            generator.write("id", equipment.id());
            generator.write("name", equipment.name());
            generator.write("type", equipment.type());
            switch (equipment.type()) {
                case "WEAPON" -> {
                    generator.write("damageDie", equipment.damageDie());
                    generator.write("ability", equipment.ability());
                }
                case "ARMOR" -> {
                    generator.write("category", equipment.category());
                    generator.write("baseArmorClass", equipment.baseArmorClass());
                    if (equipment.ability() == null) {
                        generator.writeNull("ability");
                    } else {
                        generator.write("ability", equipment.ability());
                    }
                }
                default -> generator.write("healing", equipment.healing());
            }
            generator.writeEnd();
        }
    }
}
