package com.minibank.domain.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** REQ-006: the state of the PIN lock. */
class PinCredentialTest {

    /** The moment of the tests. */
    private static final Instant NOW = Instant.parse("2026-12-30T10:00:00Z");

    /** The standard rules: 3 entries, 15 minutes. */
    private final AuthPolicy policy = AuthPolicy.standard();

    /** A credential with a clean state. */
    private PinCredential fresh() {
        return PinCredential.create(UUID.randomUUID(), "hash");
    }

    /** The attempts left go 3, 2, 1 and the third wrong entry locks. */
    @Test
    void attemptsLeftCountDownAndTheThirdEntryLocks() {
        PinCredential credential = fresh();
        assertThat(credential.attemptsLeft(NOW, policy)).isEqualTo(3);

        credential = credential.afterWrongEntry(NOW, policy);
        assertThat(credential.attemptsLeft(NOW, policy)).isEqualTo(2);

        credential = credential.afterWrongEntry(NOW, policy);
        assertThat(credential.attemptsLeft(NOW, policy)).isEqualTo(1);
        assertThat(credential.isLocked(NOW)).isFalse();

        credential = credential.afterWrongEntry(NOW, policy);
        assertThat(credential.isLocked(NOW)).isTrue();
        assertThat(credential.lockedUntil()).isEqualTo(NOW.plus(Duration.ofMinutes(15)));
    }

    /** The lock ends after exactly 15 minutes. */
    @Test
    void theLockEndsAfterFifteenMinutes() {
        PinCredential credential = fresh();
        for (int i = 0; i < 3; i++) {
            credential = credential.afterWrongEntry(NOW, policy);
        }

        assertThat(credential.isLocked(NOW.plus(Duration.ofMinutes(15)).minusSeconds(1))).isTrue();
        assertThat(credential.isLocked(NOW.plus(Duration.ofMinutes(15)))).isFalse();
    }

    /** A correct entry clears the counter. */
    @Test
    void aCorrectEntryClearsTheCounter() {
        PinCredential credential = fresh().afterWrongEntry(NOW, policy).afterCorrectEntry();

        assertThat(credential.wrongCount()).isEqualTo(0);
        assertThat(credential.attemptsLeft(NOW, policy)).isEqualTo(3);
    }

    /** After a lock ends the counter starts from zero again. */
    @Test
    void countingStartsAgainAfterTheLockEnds() {
        PinCredential credential = fresh();
        for (int i = 0; i < 3; i++) {
            credential = credential.afterWrongEntry(NOW, policy);
        }
        Instant later = NOW.plus(Duration.ofMinutes(16));

        assertThat(credential.attemptsLeft(later, policy)).isEqualTo(3);
        assertThat(credential.afterWrongEntry(later, policy).wrongCount()).isEqualTo(1);
    }
}
