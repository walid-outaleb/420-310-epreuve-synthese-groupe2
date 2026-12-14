package com.cegepmv.game.hero.domain.exception;

public class InvalidTargetException extends HeroException {

    public InvalidTargetException() {
        super("INVALID_TARGET", "Un héros ne peut pas s'attaquer lui-même.");
    }
}
