package com.cegepmv.game.hero.domain;

import java.util.Objects;

public record InitialHeroStatistics(int maxHealth, int maxMagic, StartingEquipment equipment) {
    public InitialHeroStatistics {
        if (maxHealth < 1 || maxMagic < 0) {
            throw new IllegalArgumentException("Les ressources initiales doivent être valides.");
        }
        Objects.requireNonNull(equipment, "L'équipement initial est requis.");
    }

    public int health() {
        return maxHealth;
    }

    public int magic() {
        return maxMagic;
    }

    public int level() {
        return 1;
    }

    public int experience() {
        return 0;
    }
}
