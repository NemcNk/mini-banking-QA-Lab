package com.minibank.application.pin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.minibank.application.support.DirectUnitOfWork;
import com.minibank.application.support.FakeSecretHasher;
import com.minibank.application.support.InMemoryCustomerRepository;
import com.minibank.application.support.InMemoryPinCredentialRepository;
import com.minibank.application.support.MutableClock;
import com.minibank.domain.auth.AuthPolicy;
import com.minibank.domain.customer.Customer;
import com.minibank.domain.customer.PhoneNumber;
import com.minibank.domain.error.DomainException;
import com.minibank.domain.error.ErrorCode;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** REQ-004, REQ-005, REQ-006: creation and verification of the PIN and the lock after three wrong entries. */
class PinServiceTest {

    /** The identifier of the test customer. */
    private final UUID customerId = UUID.randomUUID();

    /** The clock the tests move. */
    private MutableClock clock;

    /** PIN credentials. */
    private InMemoryPinCredentialRepository pins;

    /** The service under test. */
    private PinService service;

    /** Creates a service with a customer who has no PIN. */
    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-12-30T10:00:00Z"));
        InMemoryCustomerRepository customers = new InMemoryCustomerRepository();
        customers.add(new Customer(customerId, PhoneNumber.of("+77010000001"), "hash:x", 0, null));
        pins = new InMemoryPinCredentialRepository();
        service = new PinService(customers, pins, new FakeSecretHasher(), new DirectUnitOfWork(), clock,
                AuthPolicy.standard());
    }

    /**
     * Checks that a call fails with the given error code.
     *
     * @param call the call that must fail
     * @param code the expected code
     */
    private static void assertError(ThrowingCallable call, ErrorCode code) {
        assertThatThrownBy(call).isInstanceOfSatisfying(DomainException.class,
                e -> assertThat(e.code()).isEqualTo(code));
    }

    /**
     * Checks that a call fails with PIN_INVALID and the given number of remaining entries.
     *
     * @param pin          the PIN to enter
     * @param attemptsLeft the expected number of remaining entries
     */
    private void assertWrong(String pin, int attemptsLeft) {
        assertThatThrownBy(() -> service.verify(customerId, pin)).isInstanceOfSatisfying(DomainException.class, e -> {
            assertThat(e.code()).isEqualTo(ErrorCode.PIN_INVALID);
            assertThat(e.details().get("attemptsLeft")).isEqualTo(attemptsLeft);
        });
    }

    /** REQ-004 AC-1: a PIN of four digits is accepted and stored as a hash. */
    @Test
    void aPinOfFourDigitsIsCreatedAsAHash() {
        service.create(customerId, "1234");

        assertThat(pins.exists(customerId)).isTrue();
        assertThat(pins.get(customerId).pinHash()).isNotEqualTo("1234");
    }

    /** REQ-004 AC-2: a PIN that is not four digits is a validation error with the field name. */
    @Test
    void aMalformedPinIsAValidationError() {
        for (String bad : new String[] {"123", "12345", "12a4", "", " 123", null}) {
            assertThatThrownBy(() -> service.create(customerId, bad)).isInstanceOfSatisfying(DomainException.class, e -> {
                assertThat(e.code()).isEqualTo(ErrorCode.VALIDATION_ERROR);
                assertThat(e.details().get("field")).isEqualTo("pin");
            });
        }
        assertThat(pins.exists(customerId)).isFalse();
    }

    /** REQ-004 AC-3: a second creation is refused and the PIN does not change. */
    @Test
    void aSecondCreationIsRefusedAndKeepsTheFirstPin() {
        service.create(customerId, "1234");
        String firstHash = pins.get(customerId).pinHash();

        assertError(() -> service.create(customerId, "9999"), ErrorCode.PIN_ALREADY_SET);

        assertThat(pins.get(customerId).pinHash()).isEqualTo(firstHash);
    }

    /** REQ-005 AC-1: the correct PIN is accepted. */
    @Test
    void theCorrectPinIsAccepted() {
        service.create(customerId, "1234");

        service.verify(customerId, "1234");
    }

    /** REQ-005 AC-3: without a PIN the answer is PIN_NOT_SET. */
    @Test
    void withoutAPinTheAnswerIsPinNotSet() {
        assertError(() -> service.verify(customerId, "1234"), ErrorCode.PIN_NOT_SET);
    }

    /** REQ-006 AC-1: the first and the second wrong entries show 2 and 1 attempts left. */
    @Test
    void wrongEntriesShowTheAttemptsLeft() {
        service.create(customerId, "1234");

        assertWrong("0000", 2);
        assertWrong("0000", 1);
    }

    /** REQ-006 AC-1, AC-2: the third wrong entry locks; afterwards even the correct PIN is refused. */
    @Test
    void theThirdWrongEntryLocksAndTheCorrectPinIsRefused() {
        service.create(customerId, "1234");
        assertWrong("0000", 2);
        assertWrong("0000", 1);

        assertError(() -> service.verify(customerId, "0000"), ErrorCode.PIN_LOCKED);
        assertError(() -> service.verify(customerId, "1234"), ErrorCode.PIN_LOCKED);
    }

    /** REQ-006 AC-3: a correct entry before the limit resets the counter. */
    @Test
    void aCorrectEntryResetsTheCounter() {
        service.create(customerId, "1234");
        assertWrong("0000", 2);
        assertWrong("0000", 1);
        service.verify(customerId, "1234");

        assertWrong("0000", 2);
    }

    /** REQ-006 AC-4: after 15 minutes the PIN can be entered again; before that it cannot. */
    @Test
    void afterFifteenMinutesThePinWorksAgain() {
        service.create(customerId, "1234");
        assertWrong("0000", 2);
        assertWrong("0000", 1);
        assertError(() -> service.verify(customerId, "0000"), ErrorCode.PIN_LOCKED);

        clock.advance(Duration.ofMinutes(14));
        assertError(() -> service.verify(customerId, "1234"), ErrorCode.PIN_LOCKED);

        clock.advance(Duration.ofMinutes(1));
        service.verify(customerId, "1234");
    }

    /** REQ-006 AC-4: after the lock ends, counting starts again. */
    @Test
    void afterTheLockEndsCountingStartsAgain() {
        service.create(customerId, "1234");
        assertWrong("0000", 2);
        assertWrong("0000", 1);
        assertError(() -> service.verify(customerId, "0000"), ErrorCode.PIN_LOCKED);
        clock.advance(Duration.ofMinutes(16));

        assertWrong("0000", 2);
    }

    /** The count of a wrong entry is saved, although the answer to the caller is an error. */
    @Test
    void theStateOfTheLockIsSavedEvenThoughTheAnswerIsAnError() {
        service.create(customerId, "1234");
        assertWrong("0000", 2);

        assertThat(pins.get(customerId).wrongCount()).isEqualTo(1);
    }
}
