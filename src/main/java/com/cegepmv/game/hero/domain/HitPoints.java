package com.cegepmv.game.hero.domain;

public record HitPoints(int current, int max) {

    public HitPoints {
        if (max < 1 || current < 0 || current > max) {
            throw new IllegalArgumentException("Invalid hit points");
        }
    }

    public boolean isDown() {
        return current == 0;
    }

    public HitPoints damagedBy(int amount) {
        return new HitPoints(Math.max(0, current - amount), max);
    }

    public HitPoints healedBy(int amount) {
        return new HitPoints(Math.min(max, current + amount), max);
    }

    public HitPoints increasedBy(int amount) {
        if (amount < 1) {
            throw new IllegalArgumentException("Increase must be positive");
        }
        return new HitPoints(Math.addExact(current, amount), Math.addExact(max, amount));
    }

    public static HitPoints full(int max) {
        return new HitPoints(max, max);
    }
}
