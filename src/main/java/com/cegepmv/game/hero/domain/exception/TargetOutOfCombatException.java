package com.cegepmv.game.hero.domain.exception;

public class TargetOutOfCombatException extends HeroException {

    public TargetOutOfCombatException() {
        super("TARGET_OUT_OF_COMBAT", "La cible est hors de combat.");
    }
}
