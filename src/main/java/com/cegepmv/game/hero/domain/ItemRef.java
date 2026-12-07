package com.cegepmv.game.hero.domain;

import java.util.Objects;

public record ItemRef(String id, String name, ItemKind kind) {

    public ItemRef {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(kind);
    }
}
