package com.minibank.application.pin;

import com.minibank.application.port.CustomerRepository;
import com.minibank.application.port.PinCredentialRepository;
import com.minibank.application.port.SecretHasher;
import com.minibank.application.port.UnitOfWork;
import com.minibank.domain.auth.AuthPolicy;
import com.minibank.domain.auth.Pin;
import com.minibank.domain.auth.PinCredential;
import com.minibank.domain.error.DomainException;
import com.minibank.domain.error.ErrorCode;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

/**
 * Creation and verification of the PIN (REQ-004, REQ-005) and the lock after wrong entries (REQ-006).
 * The same verification is used at sign-in and, later, at the confirmation of a transfer, so that the wrong
 * entries of both are counted together.
 */
public class PinService {

    /** What happened inside the transaction; the answer is made after the transaction is committed. */
    private enum Outcome {
        /** The PIN is correct. */
        CORRECT,
        /** The customer has no PIN. */
        NOT_SET,
        /** The PIN is locked. */
        LOCKED,
        /** The PIN is wrong and not yet locked. */
        WRONG
    }

    /**
     * The result of the check together with the data needed to answer.
     *
     * @param outcome      what happened
     * @param lockedUntil  the end of the lock, if the PIN is locked
     * @param attemptsLeft the wrong entries still allowed, for a wrong entry
     */
    private record Check(Outcome outcome, Instant lockedUntil, int attemptsLeft) { }

    /** Customers; their row is locked to serialize the attempts of one customer. */
    private final CustomerRepository customers;

    /** PIN credentials. */
    private final PinCredentialRepository pins;

    /** Hashing of PINs. */
    private final SecretHasher hasher;

    /** Transaction boundary. */
    private final UnitOfWork unitOfWork;

    /** The source of the current time. */
    private final Clock clock;

    /** The PIN rules. */
    private final AuthPolicy policy;

    /**
     * Creates the service.
     *
     * @param customers  customers
     * @param pins       PIN credentials
     * @param hasher     hashing of PINs
     * @param unitOfWork transaction boundary
     * @param clock      the source of the current time
     * @param policy     the PIN rules
     */
    public PinService(CustomerRepository customers, PinCredentialRepository pins, SecretHasher hasher,
                      UnitOfWork unitOfWork, Clock clock, AuthPolicy policy) {
        this.customers = customers;
        this.pins = pins;
        this.hasher = hasher;
        this.unitOfWork = unitOfWork;
        this.clock = clock;
        this.policy = policy;
    }

    /**
     * Creates the PIN of a customer who has none (REQ-004).
     *
     * @param customerId the signed-in customer
     * @param pin        the four digits as typed
     * @throws DomainException VALIDATION_ERROR for a PIN that is not four digits, PIN_ALREADY_SET if a PIN exists
     *                         (the existing PIN is not changed), NOT_FOUND if the customer does not exist
     */
    public void create(UUID customerId, String pin) {
        Pin valid = Pin.of(pin);
        String hash = hasher.hash(valid.value());
        unitOfWork.inTransaction(() -> {
            customers.findByIdForUpdate(customerId)
                    .orElseThrow(() -> new DomainException(ErrorCode.NOT_FOUND, "The customer is not found"));
            if (pins.exists(customerId)) {
                throw new DomainException(ErrorCode.PIN_ALREADY_SET, "The PIN is already set");
            }
            pins.insert(PinCredential.create(customerId, hash));
            return null;
        });
    }

    /**
     * Verifies the PIN of a customer (REQ-005, REQ-006). Concurrent entries of one customer are evaluated one after
     * another, so no more entries than the limit are evaluated before the lock (REQ-006 AC-5).
     *
     * @param customerId the signed-in customer
     * @param pin        the four digits as typed
     * @throws DomainException VALIDATION_ERROR for a PIN that is not four digits, PIN_NOT_SET if there is no PIN,
     *                         PIN_LOCKED while the lock lasts and for the entry that sets it, PIN_INVALID with
     *                         {@code details.attemptsLeft} for a wrong entry
     */
    public void verify(UUID customerId, String pin) {
        Pin valid = Pin.of(pin);
        Check check = unitOfWork.inTransaction(() -> evaluate(customerId, valid));

        switch (check.outcome()) {
            case CORRECT -> { }
            case NOT_SET -> throw new DomainException(ErrorCode.PIN_NOT_SET, "The PIN is not set");
            case LOCKED -> throw DomainException.withDetail(ErrorCode.PIN_LOCKED,
                    "The PIN is locked after wrong entries", "lockedUntil", check.lockedUntil().toString());
            case WRONG -> throw DomainException.withDetail(ErrorCode.PIN_INVALID,
                    "The PIN is wrong", "attemptsLeft", check.attemptsLeft());
        }
    }

    /**
     * Checks the entry and saves the new state, all under the lock of the customer.
     *
     * @param customerId the customer
     * @param pin        the PIN as typed
     * @return what happened
     */
    private Check evaluate(UUID customerId, Pin pin) {
        Instant now = clock.instant();
        customers.findByIdForUpdate(customerId)
                .orElseThrow(() -> new DomainException(ErrorCode.NOT_FOUND, "The customer is not found"));
        PinCredential credential = pins.findForUpdate(customerId).orElse(null);
        if (credential == null) {
            return new Check(Outcome.NOT_SET, null, 0);
        }
        if (credential.isLocked(now)) {
            return new Check(Outcome.LOCKED, credential.lockedUntil(), 0);
        }
        if (hasher.matches(pin.value(), credential.pinHash())) {
            pins.updateState(credential.afterCorrectEntry());
            return new Check(Outcome.CORRECT, null, policy.pinMaxWrongEntries());
        }
        PinCredential wrong = credential.afterWrongEntry(now, policy);
        pins.updateState(wrong);
        if (wrong.isLocked(now)) {
            return new Check(Outcome.LOCKED, wrong.lockedUntil(), 0);
        }
        return new Check(Outcome.WRONG, null, wrong.attemptsLeft(now, policy));
    }
}
