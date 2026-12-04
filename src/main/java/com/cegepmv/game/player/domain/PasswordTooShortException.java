package com.cegepmv.game.player.domain;

public class PasswordTooShortException extends RuntimeException {
    public PasswordTooShortException() {
        super("Le mot de passe doit contenir au moins 8 caractères.");
    }
}
