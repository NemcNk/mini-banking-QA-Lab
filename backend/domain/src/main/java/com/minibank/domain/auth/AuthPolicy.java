package com.minibank.domain.auth;

import java.time.Duration;

/**
 * The parameters of the sign-in and the PIN rules (SRS parameters P-01, P-02, P-03).
 * They are values, not constants, so that tests can use short durations and the environment can change them.
 *
 * @param loginMaxFailedAttempts failed sign-in attempts in a row that lock the account (P-01)
 * @param loginLockDuration      how long the sign-in stays locked (P-01)
 * @param pinMaxWrongEntries     wrong PIN entries in a row that lock the PIN (P-03)
 * @param pinLockDuration        how long the PIN stays locked (P-03)
 * @param tokenLifetime          how long an access token is valid (P-02)
 */
public record AuthPolicy(
        int loginMaxFailedAttempts,
        Duration loginLockDuration,
        int pinMaxWrongEntries,
        Duration pinLockDuration,
        Duration tokenLifetime) {

    /**
     * Creates a policy and checks that its values make sense.
     *
     * @throws IllegalArgumentException if a limit is less than one or a duration is not positive
     */
    public AuthPolicy {
        if (loginMaxFailedAttempts < 1 || pinMaxWrongEntries < 1) {
            throw new IllegalArgumentException("The attempt limits must be at least 1");
        }
        if (loginLockDuration.isNegative() || loginLockDuration.isZero()
                || pinLockDuration.isNegative() || pinLockDuration.isZero()
                || tokenLifetime.isNegative() || tokenLifetime.isZero()) {
            throw new IllegalArgumentException("The durations must be positive");
        }
    }

    /**
     * Returns the values of the SRS: 5 attempts and 30 minutes, 3 entries and 15 minutes, a token of 15 minutes.
     *
     * @return the standard policy
     */
    public static AuthPolicy standard() {
        return new AuthPolicy(5, Duration.ofMinutes(30), 3, Duration.ofMinutes(15), Duration.ofMinutes(15));
    }
}
