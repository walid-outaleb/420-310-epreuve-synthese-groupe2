package com.cegepmv.game.player.domain;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException() {
        super("Ce courriel est déjà utilisé.");
    }
}
