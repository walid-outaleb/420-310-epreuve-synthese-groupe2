package com.cegepmv.game.player;

import com.cegepmv.game.player.domain.PasswordHasher;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

public class FakePasswordHasher implements PasswordHasher {
    private final AtomicInteger calls = new AtomicInteger();
    private final AtomicInteger verificationCalls = new AtomicInteger();
    private final ConcurrentMap<String, Integer> values = new ConcurrentHashMap<>();

    @Override
    public String hash(char[] password) {
        String hash = "fake-hash-" + calls.incrementAndGet();
        values.put(hash, Arrays.hashCode(password));
        return hash;
    }

    @Override
    public boolean matches(char[] password, String encodedHash) {
        verificationCalls.incrementAndGet();
        return Integer.valueOf(Arrays.hashCode(password)).equals(values.get(encodedHash));
    }

    public int calls() {
        return calls.get();
    }

    public int verificationCalls() {
        return verificationCalls.get();
    }
}
