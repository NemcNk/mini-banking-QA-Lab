package com.minibank.domain.customer;

import static org.assertj.core.api.Assertions.assertThat;

import com.minibank.domain.auth.AuthPolicy;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** REQ-002: the state of the sign-in lock. */
class CustomerTest {

    /** The moment of the tests. */
    private static final Instant NOW = Instant.parse("2026-12-30T10:00:00Z");

    /** The standard rules: 5 attempts, 30 minutes. */
    private final AuthPolicy policy = AuthPolicy.standard();

    /** A customer with a clean state. */
    private Customer fresh() {
        return new Customer(UUID.randomUUID(), PhoneNumber.of("+77010000001"), "hash", 0, null);
    }

    /** The first four failures only count. */
    @Test
    void fourFailuresOnlyCount() {
        Customer customer = fresh();
        for (int i = 0; i < 4; i++) {
            customer = customer.afterFailedLogin(NOW, policy);
        }

        assertThat(customer.failedLoginCount()).isEqualTo(4);
        assertThat(customer.isLoginLocked(NOW)).isFalse();
    }

    /** The fifth failure sets a lock of 30 minutes. */
    @Test
    void theFifthFailureLocksForThirtyMinutes() {
        Customer customer = fresh();
        for (int i = 0; i < 5; i++) {
            customer = customer.afterFailedLogin(NOW, policy);
        }

        assertThat(customer.isLoginLocked(NOW)).isTrue();
        assertThat(customer.loginLockedUntil()).isEqualTo(NOW.plus(Duration.ofMinutes(30)));
        assertThat(customer.isLoginLocked(NOW.plus(Duration.ofMinutes(30)))).isFalse();
    }

    /** A successful sign-in clears the counter and the lock. */
    @Test
    void aSuccessfulSignInClearsTheState() {
        Customer customer = fresh().afterFailedLogin(NOW, policy).afterSuccessfulLogin();

        assertThat(customer.failedLoginCount()).isEqualTo(0);
        assertThat(customer.loginLockedUntil()).isNull();
    }

    /** After a lock ends the counter starts from zero again. */
    @Test
    void countingStartsAgainAfterTheLockEnds() {
        Customer locked = fresh();
        for (int i = 0; i < 5; i++) {
            locked = locked.afterFailedLogin(NOW, policy);
        }

        Customer later = locked.afterFailedLogin(NOW.plus(Duration.ofMinutes(31)), policy);

        assertThat(later.failedLoginCount()).isEqualTo(1);
        assertThat(later.isLoginLocked(NOW.plus(Duration.ofMinutes(31)))).isFalse();
    }
}
