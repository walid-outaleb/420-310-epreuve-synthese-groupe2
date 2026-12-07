package com.cegepmv.game.hero.domain;

import java.util.Set;

public enum HeroClass {
    WARRIOR(
            12,
            "longsword",
            "chain-mail",
            Set.of("longsword", "axe", "mace", "dagger", "staff"),
            Set.of("leather-armor", "chain-mail")),
    RANGER(10, "bow", "leather-armor", Set.of("bow", "dagger", "longsword"), Set.of("leather-armor"));

    private final int baseHitPoints;
    private final String startingWeaponId;
    private final String startingArmorId;
    private final Set<String> allowedWeaponIds;
    private final Set<String> allowedArmorIds;

    HeroClass(
            int baseHitPoints,
            String startingWeaponId,
            String startingArmorId,
            Set<String> allowedWeaponIds,
            Set<String> allowedArmorIds) {
        this.baseHitPoints = baseHitPoints;
        this.startingWeaponId = startingWeaponId;
        this.startingArmorId = startingArmorId;
        this.allowedWeaponIds = allowedWeaponIds;
        this.allowedArmorIds = allowedArmorIds;
    }

    public boolean allowsWeapon(ItemRef item) {
        return item.kind() == ItemKind.WEAPON && allowedWeaponIds.contains(item.id());
    }

    public boolean allowsArmor(ItemRef item) {
        return item.kind() == ItemKind.ARMOR && allowedArmorIds.contains(item.id());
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

    public int hitPointsPerLevel(AbilityScores abilities) {
        return Math.max(1, baseHitPoints / 2 + AbilityScores.modifier(abilities.constitution()));
    }

    public int maxHitPointsAtLevelOne(AbilityScores abilities) {
        return Math.max(1, baseHitPoints + AbilityScores.modifier(abilities.constitution()));
    }
}
