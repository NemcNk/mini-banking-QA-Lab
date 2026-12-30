package com.minibank.application.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.minibank.application.support.DirectUnitOfWork;
import com.minibank.application.support.FakeSecretHasher;
import com.minibank.application.support.FakeTokenService;
import com.minibank.application.support.InMemoryCustomerRepository;
import com.minibank.application.support.InMemoryPinCredentialRepository;
import com.minibank.application.support.MutableClock;
import com.minibank.domain.auth.AuthPolicy;
import com.minibank.domain.auth.PinCredential;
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

/** REQ-001 and REQ-002: sign-in and the lock after five failed attempts. */
class AuthServiceTest {

    /** The phone number of the test customer. */
    private static final String PHONE = "+77010000001";

    /** The password of the test customer. */
    private static final String PASSWORD = "Passw0rd!";

    /** The identifier of the test customer. */
    private final UUID customerId = UUID.randomUUID();

    /** The clock the tests move. */
    private MutableClock clock;

    /** Customers. */
    private InMemoryCustomerRepository customers;

    /** PIN credentials. */
    private InMemoryPinCredentialRepository pins;

    /** The hasher; counts the calls of spendTime. */
    private FakeSecretHasher hasher;

    /** The service under test. */
    private AuthService service;

    /** Creates a service with a customer who knows the password. */
    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-12-30T10:00:00Z"));
        customers = new InMemoryCustomerRepository();
        pins = new InMemoryPinCredentialRepository();
        hasher = new FakeSecretHasher();
        customers.add(new Customer(customerId, PhoneNumber.of(PHONE), hasher.hash(PASSWORD), 0, null));
        service = new AuthService(customers, pins, hasher, new FakeTokenService(), new DirectUnitOfWork(), clock,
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
     * Makes the given number of failed sign-in attempts.
     *
     * @param times how many wrong attempts to make
     */
    private void failTimes(int times) {
        for (int i = 0; i < times; i++) {
            assertError(() -> service.login(PHONE, "wrong"), ErrorCode.INVALID_CREDENTIALS);
        }
    }

    /** REQ-001 AC-1: a correct phone number and password give a token, its lifetime and pinSet. */
    @Test
    void correctCredentialsGiveATokenAndTheLifetime() {
        LoginResult result = service.login(PHONE, PASSWORD);

        assertThat(result.accessToken()).isNotBlank();
        assertThat(result.expiresIn()).isEqualTo(900L);
        assertThat(result.pinSet()).isFalse();
    }

    /** REQ-001 AC-1: pinSet is true for a customer who has a PIN. */
    @Test
    void pinSetIsTrueWhenThePinExists() {
        pins.insert(PinCredential.create(customerId, "hash:1234"));

        assertThat(service.login(PHONE, PASSWORD).pinSet()).isTrue();
    }

    /** REQ-001 AC-2: a wrong password and an unknown phone number give the same error. */
    @Test
    void wrongPasswordAndUnknownPhoneGiveTheSameError() {
        assertThatThrownBy(() -> service.login(PHONE, "wrong")).isInstanceOfSatisfying(DomainException.class,
                wrongPassword -> assertThatThrownBy(() -> service.login("+77019999999", PASSWORD))
                        .isInstanceOfSatisfying(DomainException.class, unknownPhone -> {
                            assertThat(unknownPhone.code()).isEqualTo(ErrorCode.INVALID_CREDENTIALS);
                            assertThat(unknownPhone.code()).isEqualTo(wrongPassword.code());
                            assertThat(unknownPhone.getMessage()).isEqualTo(wrongPassword.getMessage());
                            assertThat(unknownPhone.details()).isEqualTo(wrongPassword.details());
                        }));
    }

    /** REQ-001 AC-2: an unknown phone number costs the same time as a real check. */
    @Test
    void unknownPhoneSpendsTheTimeOfACheck() {
        assertError(() -> service.login("+77019999999", PASSWORD), ErrorCode.INVALID_CREDENTIALS);

        assertThat(hasher.spentTimeCalls()).isEqualTo(1);
    }

    /** REQ-001 AC-3: a malformed phone number or a missing password is a validation error with the field name. */
    @Test
    void malformedInputIsAValidationErrorWithTheFieldName() {
        assertThatThrownBy(() -> service.login("8701", PASSWORD)).isInstanceOfSatisfying(DomainException.class,
                e -> assertThat(e.details().get("field")).isEqualTo("phone"));
        assertThatThrownBy(() -> service.login(null, PASSWORD)).isInstanceOfSatisfying(DomainException.class,
                e -> assertThat(e.details().get("field")).isEqualTo("phone"));
        assertThatThrownBy(() -> service.login(PHONE, "")).isInstanceOfSatisfying(DomainException.class,
                e -> assertThat(e.details().get("field")).isEqualTo("password"));
        assertThatThrownBy(() -> service.login(PHONE, null)).isInstanceOfSatisfying(DomainException.class,
                e -> assertThat(e.details().get("field")).isEqualTo("password"));
        assertThatThrownBy(() -> service.login(PHONE, "x".repeat(73))).isInstanceOfSatisfying(DomainException.class,
                e -> assertThat(e.details().get("field")).isEqualTo("password"));
    }

    /** REQ-002 AC-1: the fifth failed attempt is answered as a wrong password, the next one is locked. */
    @Test
    void afterFiveFailuresTheNextAttemptIsLockedEvenWithTheCorrectPassword() {
        failTimes(5);

        assertError(() -> service.login(PHONE, PASSWORD), ErrorCode.ACCOUNT_LOCKED);
    }

    /** REQ-002 AC-1: four failures do not lock. */
    @Test
    void fourFailuresDoNotLock() {
        failTimes(4);

        assertThat(service.login(PHONE, PASSWORD).accessToken()).isNotBlank();
    }

    /** REQ-002 AC-2: a successful sign-in resets the counter. */
    @Test
    void successfulSignInResetsTheCounter() {
        failTimes(4);
        service.login(PHONE, PASSWORD);
        failTimes(4);

        assertThat(service.login(PHONE, PASSWORD).accessToken()).isNotBlank();
    }

    /** REQ-002 AC-3: after 30 minutes the correct password works again; before that it does not. */
    @Test
    void afterThirtyMinutesSignInWorksAgain() {
        failTimes(5);

        clock.advance(Duration.ofMinutes(29));
        assertError(() -> service.login(PHONE, PASSWORD), ErrorCode.ACCOUNT_LOCKED);

        clock.advance(Duration.ofMinutes(1));
        assertThat(service.login(PHONE, PASSWORD).accessToken()).isNotBlank();
    }

    /** REQ-002: after an old lock ends, counting starts again, so one wrong attempt does not lock at once. */
    @Test
    void countingStartsAgainAfterTheLockEnds() {
        failTimes(5);
        clock.advance(Duration.ofMinutes(31));

        failTimes(1);

        assertThat(service.login(PHONE, PASSWORD).accessToken()).isNotBlank();
    }

    /** REQ-002: the lock belongs to the account; a locked customer does not block another one. */
    @Test
    void theLockDoesNotAffectOtherCustomers() {
        customers.add(new Customer(UUID.randomUUID(), PhoneNumber.of("+77010000002"), hasher.hash(PASSWORD), 0, null));
        failTimes(5);

        assertThat(service.login("+77010000002", PASSWORD).accessToken()).isNotBlank();
    }

    /** REQ-072: the password is never stored; only the hash is in the stored customer. */
    @Test
    void thePasswordIsNotStored() {
        service.login(PHONE, PASSWORD);

        assertThat(customers.get(customerId).passwordHash()).isNotEqualTo(PASSWORD);
    }
}
