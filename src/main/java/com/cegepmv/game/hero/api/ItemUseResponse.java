package com.cegepmv.game.hero.api;

import com.cegepmv.game.hero.application.ItemUseOutput;

public final class ItemUseResponse {

    public final String equipmentId;
    public final int healed;
    public final HitPointsResponse hitPoints;

    private ItemUseResponse(ItemUseOutput output) {
        this.equipmentId = output.equipmentId();
        this.healed = output.healed();
        this.hitPoints = new HitPointsResponse(output.hitPoints().current(), output.hitPoints().max());
    }

    public static ItemUseResponse from(ItemUseOutput output) {
        return new ItemUseResponse(output);
    }

    public static final class HitPointsResponse {

        public final int current;
        public final int max;

        private HitPointsResponse(int current, int max) {
            this.current = current;
            this.max = max;
        }
    }
}
