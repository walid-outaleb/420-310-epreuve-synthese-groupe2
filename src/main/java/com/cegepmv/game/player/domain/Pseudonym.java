package com.cegepmv.game.player.domain;

import java.text.Normalizer;
import java.util.Locale;

public record Pseudonym(String value) {
    public Pseudonym {
        if (value == null) {
            throw new IllegalArgumentException("Le pseudonyme est requis.");
        }
        value = Normalizer.normalize(value, Normalizer.Form.NFC);
        int length = value.codePointCount(0, value.length());
        if (length < 3 || length > 20 || !value.matches("[\\p{L}\\p{Nd}_]+")) {
            throw new IllegalArgumentException("Le pseudonyme doit contenir 3 à 20 lettres, chiffres ou caractères _.");
        }
    }

    public String normalized() {
        return value.toLowerCase(Locale.ROOT);
    }
}
