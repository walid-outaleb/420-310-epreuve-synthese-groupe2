package com.cegepmv.game.hero.domain.exception;

public class InvalidRequestException extends HeroException {

    public InvalidRequestException(String message) {
        super("INVALID_REQUEST", message);
    }
}
