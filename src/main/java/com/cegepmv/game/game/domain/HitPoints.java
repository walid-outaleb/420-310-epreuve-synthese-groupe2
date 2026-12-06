package com.cegepmv.game.game.domain;

public record HitPoints(int current, int max) {

    public HitPoints {
        if (max < 1 || current < 0 || current > max) {
            throw new IllegalArgumentException("Invalid hit points");
        }
    }

    public static HitPoints full(int max) {
        return new HitPoints(max, max);
    }
}
