package com.cegepmv.game.hero.domain;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class ScriptedDice implements Dice {

    private final Deque<Integer> results = new ArrayDeque<>();
    private final List<int[]> requests = new ArrayList<>();

    public ScriptedDice(int... totals) {
        for (int total : totals) {
            results.add(total);
        }
    }

    @Override
    public int roll(int count, int sides) {
        requests.add(new int[] {count, sides});
        return results.removeFirst();
    }

    public int requestedCount(int index) {
        return requests.get(index)[0];
    }

    public int requestedSides(int index) {
        return requests.get(index)[1];
    }

    public int requestCount() {
        return requests.size();
    }
}
