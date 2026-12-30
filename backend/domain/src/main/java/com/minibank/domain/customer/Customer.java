package com.minibank.domain.customer;

import com.minibank.domain.auth.AuthPolicy;
import java.time.Instant;
import java.util.UUID;

/**
 * A customer of the bank as far as signing in is concerned: the identity, the password hash and the state of
 * the sign-in lock (REQ-001, REQ-002). The object is immutable: every change returns a new object.
 *
 * @param id               identifier of the customer
 * @param phone            the phone number used to sign in
 * @param passwordHash     the salted hash of the password (REQ-072); never the password itself
 * @param failedLoginCount consecutive failed sign-in attempts
 * @param loginLockedUntil the time the sign-in lock ends, or {@code null} if there is no lock
 */
public record Customer(UUID id, PhoneNumber phone, String passwordHash, int failedLoginCount, Instant loginLockedUntil) {

    /**
     * Tells whether signing in is locked at the given moment.
     *
     * @param now the current time
     * @return {@code true} while the lock lasts
     */
    public boolean isLoginLocked(Instant now) {
        return loginLockedUntil != null && now.isBefore(loginLockedUntil);
    }

    /**
     * Records a failed sign-in attempt. The attempt that reaches the limit sets the lock; it is the attempts after
     * it that are refused (REQ-002 AC-1). When an earlier lock has already ended, counting starts again from zero.
     *
     * @param now    the current time
     * @param policy the sign-in rules
     * @return the customer with the new counter and, if the limit is reached, the lock
     */
    public Customer afterFailedLogin(Instant now, AuthPolicy policy) {
        int base = lockEnded(now) ? 0 : failedLoginCount;
        int count = base + 1;
        if (count >= policy.loginMaxFailedAttempts()) {
            return new Customer(id, phone, passwordHash, count, now.plus(policy.loginLockDuration()));
        }
        return new Customer(id, phone, passwordHash, count, null);
    }

    /**
     * Records a successful sign-in: the counter and the lock are cleared (REQ-002 AC-2).
     *
     * @return the customer with a clean sign-in state
     */
    public Customer afterSuccessfulLogin() {
        return new Customer(id, phone, passwordHash, 0, null);
    }

    /**
     * Tells whether a lock existed and has already ended.
     *
     * @param now the current time
     * @return {@code true} if the old lock is over and its counter must be forgotten
     */
    private boolean lockEnded(Instant now) {
        return loginLockedUntil != null && !now.isBefore(loginLockedUntil);
    }
}
