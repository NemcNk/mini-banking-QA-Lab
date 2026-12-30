package com.minibank.application.support;

import com.minibank.application.port.SecretHasher;

/**
 * A hasher for tests: fast and readable. It is not a real hash, it only needs to behave like one in the use cases:
 * the hash is not the secret and a secret matches only its own hash.
 */
public class FakeSecretHasher implements SecretHasher {

    /** How many times {@link #spendTime(String)} was called. */
    private int spentTimeCalls;

    /** {@inheritDoc} Puts a prefix before the secret. */
    @Override
    public String hash(String secret) {
        return "hash:" + secret;
    }

    /** {@inheritDoc} Compares with the prefixed secret. */
    @Override
    public boolean matches(String secret, String hash) {
        return hash(secret).equals(hash);
    }

    /** {@inheritDoc} Only counts the call. */
    @Override
    public void spendTime(String secret) {
        spentTimeCalls++;
    }

    /**
     * Tells how many times {@link #spendTime(String)} was called.
     *
     * @return the number of calls
     */
    public int spentTimeCalls() {
        return spentTimeCalls;
    }
}
