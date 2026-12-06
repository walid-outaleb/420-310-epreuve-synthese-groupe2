package com.cegepmv.game.lobby.application;

public record MemberOutput(String playerId, String pseudonym, HeroOutput hero) {

    public MemberOutput(String playerId, String pseudonym) {
        this(playerId, pseudonym, null);
    }
}
