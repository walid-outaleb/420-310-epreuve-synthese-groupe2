package com.cegepmv.game.hero.domain.exception;

public class TargetNotFoundException extends HeroException {

    public TargetNotFoundException() {
        super("TARGET_NOT_FOUND", "La cible n'existe pas.");
    }
}
