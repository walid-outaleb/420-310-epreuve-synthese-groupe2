package com.cegepmv.game.hero.domain;

public record HealingRoll(int count, int sides, int bonus) {

    public int roll(Dice dice) {
        return dice.roll(count, sides) + bonus;
    }
}
