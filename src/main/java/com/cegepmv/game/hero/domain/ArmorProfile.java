package com.cegepmv.game.hero.domain;

public record ArmorProfile(int baseArmorClass, boolean addsDexterity) {

    public static final ArmorProfile NONE = new ArmorProfile(10, true);
}
