package com.cegepmv.game.player.domain;

public interface PasswordHasher {
    String hash(char[] password);
    boolean matches(char[] password, String encodedHash);
}
