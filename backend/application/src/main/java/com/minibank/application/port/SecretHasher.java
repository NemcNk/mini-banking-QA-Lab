package com.minibank.application.port;

/**
 * Hashing of secrets, that is, passwords and PINs. The algorithm must be designed for passwords and must add a
 * random salt, so that the same secret gives different hashes (REQ-072).
 */
public interface SecretHasher {

    /**
     * Makes the salted hash of a secret.
     *
     * @param secret the password or the PIN
     * @return the hash to store
     */
    String hash(String secret);

    /**
     * Checks a secret against a stored hash.
     *
     * @param secret the password or the PIN typed by the customer
     * @param hash   the stored hash
     * @return {@code true} if the secret matches
     */
    boolean matches(String secret, String hash);

    /**
     * Spends the same time as a real check. It is called when the phone number is unknown, so that the time of the
     * answer does not show whether the customer exists (REQ-001 AC-2).
     *
     * @param secret the password typed by the caller
     */
    void spendTime(String secret);
}
