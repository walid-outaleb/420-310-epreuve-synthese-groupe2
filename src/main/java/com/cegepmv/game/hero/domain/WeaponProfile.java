package com.cegepmv.game.hero.domain;

import java.util.Objects;

public record WeaponProfile(int diceCount, int diceSides, AttackAbility ability) {

    public static final WeaponProfile FISTS = new WeaponProfile(1, 4, AttackAbility.STRENGTH);

    public WeaponProfile {
        Objects.requireNonNull(ability);
        if (diceCount < 1 || diceSides < 2) {
            throw new IllegalArgumentException("Invalid damage die");
        }
    }
}
