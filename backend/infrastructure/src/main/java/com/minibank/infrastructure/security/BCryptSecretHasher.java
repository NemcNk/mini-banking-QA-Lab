package com.minibank.infrastructure.security;

import com.minibank.application.port.SecretHasher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Hashing of passwords and PINs with BCrypt, an algorithm designed for passwords: it is slow on purpose and adds
 * a random salt to every hash, so the same secret gives different hashes (REQ-072).
 */
public class BCryptSecretHasher implements SecretHasher {

    /** The BCrypt implementation. */
    private final BCryptPasswordEncoder encoder;

    /** A hash of a throw-away value, used to spend the time of a real check. */
    private final String dummyHash;

    /**
     * Creates the hasher.
     *
     * @param strength the BCrypt cost: each step doubles the time; 10 is the usual value
     */
    public BCryptSecretHasher(int strength) {
        this.encoder = new BCryptPasswordEncoder(strength);
        this.dummyHash = encoder.encode("dummy-value-for-timing");
    }

    /** {@inheritDoc} Uses BCrypt with a random salt. */
    @Override
    public String hash(String secret) {
        return encoder.encode(secret);
    }

    /** {@inheritDoc} Uses BCrypt. */
    @Override
    public boolean matches(String secret, String hash) {
        return encoder.matches(secret, hash);
    }

    /** {@inheritDoc} Does a real BCrypt check against a throw-away hash and ignores the result. */
    @Override
    public void spendTime(String secret) {
        encoder.matches(secret, dummyHash);
    }
}
