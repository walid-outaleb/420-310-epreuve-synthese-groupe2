package com.cegepmv.game.equipment.domain;

public record DiceRoll(int count, int sides, int bonus) {

    public DiceRoll {
        if (count < 1 || sides < 2 || bonus < 0) {
            throw new IllegalArgumentException("Invalid dice roll");
        }
    }

    public static DiceRoll of(int count, int sides) {
        return new DiceRoll(count, sides, 0);
    }

    public static DiceRoll of(int count, int sides, int bonus) {
        return new DiceRoll(count, sides, bonus);
    }

    public int minimum() {
        return count + bonus;
    }

    public int maximum() {
        return count * sides + bonus;
    }

    public String notation() {
        String dice = count + "d" + sides;
        return bonus == 0 ? dice : dice + " + " + bonus;
    }
}
