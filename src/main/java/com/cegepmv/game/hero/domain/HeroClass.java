package com.cegepmv.game.hero.domain;

public enum HeroClass {
    WARRIOR(12, "longsword", "chain-mail"),
    RANGER(10, "bow", "leather-armor");

    private final int baseHitPoints;
    private final String startingWeaponId;
    private final String startingArmorId;

    HeroClass(int baseHitPoints, String startingWeaponId, String startingArmorId) {
        this.baseHitPoints = baseHitPoints;
        this.startingWeaponId = startingWeaponId;
        this.startingArmorId = startingArmorId;
    }

    public int baseHitPoints() {
        return baseHitPoints;
    }

    public String startingWeaponId() {
        return startingWeaponId;
    }

    public String startingArmorId() {
        return startingArmorId;
    }

    public int maxHitPointsAtLevelOne(AbilityScores abilities) {
        return Math.max(1, baseHitPoints + AbilityScores.modifier(abilities.constitution()));
    }
}
