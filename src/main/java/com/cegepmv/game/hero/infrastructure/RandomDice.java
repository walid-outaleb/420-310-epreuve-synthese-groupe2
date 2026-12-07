package com.cegepmv.game.hero.infrastructure;

import com.cegepmv.game.hero.domain.Dice;
import java.util.concurrent.ThreadLocalRandom;

public class RandomDice implements Dice {

    @Override
    public int roll(int count, int sides) {
        int total = 0;
        for (int index = 0; index < count; index++) {
            total += ThreadLocalRandom.current().nextInt(1, sides + 1);
        }
        return total;
    }
}
