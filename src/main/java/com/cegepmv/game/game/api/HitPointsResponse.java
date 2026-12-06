package com.cegepmv.game.game.api;

public final class HitPointsResponse {

    public final int current;
    public final int max;

    public HitPointsResponse(int current, int max) {
        this.current = current;
        this.max = max;
    }
}
