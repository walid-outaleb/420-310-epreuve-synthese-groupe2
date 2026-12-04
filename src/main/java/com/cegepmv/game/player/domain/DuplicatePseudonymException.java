package com.cegepmv.game.player.domain;

public class DuplicatePseudonymException extends RuntimeException {
    public DuplicatePseudonymException() {
        super("Ce pseudonyme est déjà utilisé.");
    }
}
