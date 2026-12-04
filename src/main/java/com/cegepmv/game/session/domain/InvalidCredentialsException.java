package com.cegepmv.game.session.domain;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Courriel ou mot de passe incorrect.");
    }
}
