package com.cegepmv.game.hero.domain;

public record AttackResult(int roll, int attackTotal, AttackOutcome outcome, int damage) {}
