package com.cegepmv.game.hero.domain.exception;

public abstract class HeroException extends RuntimeException {

    private final String code;

    protected HeroException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
