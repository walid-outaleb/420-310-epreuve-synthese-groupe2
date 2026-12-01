package com.cegepmv.game.player;

import com.cegepmv.game.player.domain.PasswordHasher;
import java.util.concurrent.atomic.AtomicInteger;

public class FakePasswordHasher implements PasswordHasher {
    private final AtomicInteger calls = new AtomicInteger();

    @Override
    public String hash(char[] password) {
        return "fake-hash-" + calls.incrementAndGet();
    }

    @Override
    public boolean matches(char[] password, String encodedHash) {
        throw new UnsupportedOperationException("Le faux hacheur ne vérifie pas encore les mots de passe.");
    }

    public int calls() {
        return calls.get();
    }
}
