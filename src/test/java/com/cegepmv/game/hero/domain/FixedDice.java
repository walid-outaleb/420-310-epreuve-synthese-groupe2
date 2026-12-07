package com.cegepmv.game.hero.domain;

public class FixedDice implements Dice {

    private final int total;

    public FixedDice(int total) {
        this.total = total;
    }

    @Override
    public int roll(int count, int sides) {
        return total;
    }
}
