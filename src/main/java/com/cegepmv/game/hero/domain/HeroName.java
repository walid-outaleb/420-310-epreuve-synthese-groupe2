package com.cegepmv.game.hero.domain;

import java.text.Normalizer;

public record HeroName(String value) {
    public HeroName {
        if (value == null) {
            throw new IllegalArgumentException("Le nom du héros est requis.");
        }
        value = Normalizer.normalize(value, Normalizer.Form.NFC);
        int length = value.codePointCount(0, value.length());
        if (length < 2 || length > 30 || !value.matches("[\\p{L} ]+")
                || value.startsWith(" ") || value.endsWith(" ")) {
            throw new IllegalArgumentException("Le nom doit contenir 2 à 30 lettres ou espaces, sans espace aux extrémités.");
        }
    }
}
