package com.cegepmv.game.hero.domain;

import com.cegepmv.game.hero.domain.exception.InvalidHeroNameException;
import java.text.Normalizer;
import java.util.Locale;

public record HeroName(String value) {

    private static final int MINIMUM_LENGTH = 2;
    private static final int MAXIMUM_LENGTH = 30;

    public HeroName {
        if (value == null) {
            throw new InvalidHeroNameException();
        }
        value = Normalizer.normalize(value, Normalizer.Form.NFC);
        int length = value.codePointCount(0, value.length());
        boolean validLength = length >= MINIMUM_LENGTH && length <= MAXIMUM_LENGTH;
        boolean validCharacters = value.matches("[\\p{L} ]+");
        boolean validEdges = !value.startsWith(" ") && !value.endsWith(" ");
        if (!validLength || !validCharacters || !validEdges) {
            throw new InvalidHeroNameException();
        }
    }

    public String canonical() {
        return value.toLowerCase(Locale.ROOT);
    }
}
