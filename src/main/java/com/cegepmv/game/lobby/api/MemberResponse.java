package com.cegepmv.game.lobby.api;

import jakarta.json.bind.annotation.JsonbTypeSerializer;
import jakarta.json.bind.serializer.JsonbSerializer;
import jakarta.json.bind.serializer.SerializationContext;
import jakarta.json.stream.JsonGenerator;

@JsonbTypeSerializer(MemberResponse.Serializer.class)
public final class MemberResponse {

    public final String playerId;
    public final String pseudonym;
    public final MemberHeroResponse hero;

    public MemberResponse(String playerId, String pseudonym, MemberHeroResponse hero) {
        this.playerId = playerId;
        this.pseudonym = pseudonym;
        this.hero = hero;
    }

    public static final class Serializer implements JsonbSerializer<MemberResponse> {
        @Override
        public void serialize(MemberResponse member, JsonGenerator generator, SerializationContext context) {
            generator.writeStartObject();
            generator.write("playerId", member.playerId);
            generator.write("pseudonym", member.pseudonym);
            if (member.hero == null) {
                generator.writeNull("hero");
            } else {
                context.serialize("hero", member.hero, generator);
            }
            generator.writeEnd();
        }
    }
}
