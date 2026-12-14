package com.cegepmv.game.hero.domain.exception;

public class TargetNotInSameGameException extends HeroException {

    public TargetNotInSameGameException() {
        super("TARGET_NOT_IN_SAME_GAME", "La cible n'est pas dans la même partie.");
    }
}
