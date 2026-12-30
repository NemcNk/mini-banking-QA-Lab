package com.minibank.domain.auth;

import java.time.Instant;
import java.util.UUID;

/**
 * The PIN of a customer and the state of its lock (REQ-004, REQ-005, REQ-006). Immutable: every change returns
 * a new object.
 *
 * @param customerId  the owner of the PIN
 * @param pinHash     the salted hash of the PIN (REQ-072); never the PIN itself
 * @param wrongCount  consecutive wrong entries
 * @param lockedUntil the time the lock ends, or {@code null} if there is no lock
 */
public record PinCredential(UUID customerId, String pinHash, int wrongCount, Instant lockedUntil) {

    /**
     * Creates the credential of a new PIN: no wrong entries, no lock.
     *
     * @param customerId the owner of the PIN
     * @param pinHash    the salted hash of the PIN
     * @return the new credential
     */
    public static PinCredential create(UUID customerId, String pinHash) {
        return new PinCredential(customerId, pinHash, 0, null);
    }

    /**
     * Tells whether the PIN is locked at the given moment.
     *
     * @param now the current time
     * @return {@code true} while the lock lasts
     */
    public boolean isLocked(Instant now) {
        return lockedUntil != null && now.isBefore(lockedUntil);
    }

    /**
     * Records a wrong entry. The entry that reaches the limit sets the lock (REQ-006 AC-1). When an earlier lock
     * has already ended, counting starts again from zero (REQ-006 AC-4).
     *
     * @param now    the current time
     * @param policy the PIN rules
     * @return the credential with the new counter and, if the limit is reached, the lock
     */
    public PinCredential afterWrongEntry(Instant now, AuthPolicy policy) {
        int base = lockEnded(now) ? 0 : wrongCount;
        int count = base + 1;
        if (count >= policy.pinMaxWrongEntries()) {
            return new PinCredential(customerId, pinHash, count, now.plus(policy.pinLockDuration()));
        }
        return new PinCredential(customerId, pinHash, count, null);
    }

    /**
     * Records a correct entry: the counter is cleared (REQ-006 AC-3).
     *
     * @return the credential with a clean state
     */
    public PinCredential afterCorrectEntry() {
        return new PinCredential(customerId, pinHash, 0, null);
    }

    /**
     * Counts the entries that remain before the lock.
     *
     * @param now    the current time
     * @param policy the PIN rules
     * @return the number of wrong entries still allowed
     */
    public int attemptsLeft(Instant now, AuthPolicy policy) {
        int used = lockEnded(now) ? 0 : wrongCount;
        return Math.max(0, policy.pinMaxWrongEntries() - used);
    }

    /**
     * Tells whether a lock existed and has already ended.
     *
     * @param now the current time
     * @return {@code true} if the old lock is over and its counter must be forgotten
     */
    private boolean lockEnded(Instant now) {
        return lockedUntil != null && !now.isBefore(lockedUntil);
    }
}
