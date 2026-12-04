package com.cegepmv.game.player.infrastructure;

import com.cegepmv.game.player.domain.PasswordHasher;
import de.mkammerer.argon2.Argon2Factory;

public class Argon2idPasswordHasher implements PasswordHasher {
    private static final int ITERATIONS = 2;
    private static final int MEMORY_KIB = 19 * 1024;
    private static final int PARALLELISM = 1;

    @Override
    public String hash(char[] password) {
        return Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id)
                .hash(ITERATIONS, MEMORY_KIB, PARALLELISM, password);
    }

    @Override
    public boolean matches(char[] password, String encodedHash) {
        return encodedHash != null && encodedHash.startsWith("$argon2id$")
                && Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id).verify(encodedHash, password);
    }
}
