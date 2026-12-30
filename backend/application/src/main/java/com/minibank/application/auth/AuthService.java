package com.minibank.application.auth;

import com.minibank.application.port.CustomerRepository;
import com.minibank.application.port.PinCredentialRepository;
import com.minibank.application.port.SecretHasher;
import com.minibank.application.port.TokenService;
import com.minibank.application.port.UnitOfWork;
import com.minibank.domain.auth.AuthPolicy;
import com.minibank.domain.customer.Customer;
import com.minibank.domain.customer.PhoneNumber;
import com.minibank.domain.error.DomainException;
import com.minibank.domain.error.ErrorCode;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Map;

/**
 * Sign-in with a phone number and a password (REQ-001) and the lock after failed attempts (REQ-002).
 */
public class AuthService {

    /** The password hashing algorithm cannot take more than 72 bytes. */
    private static final int MAX_PASSWORD_BYTES = 72;

    /** What happened inside the transaction; the answer is made after the transaction is committed. */
    private enum Outcome {
        /** The password is correct and the sign-in is allowed. */
        SUCCESS,
        /** No customer has this phone number. */
        UNKNOWN_PHONE,
        /** The password is wrong. */
        WRONG_PASSWORD,
        /** The sign-in is locked. */
        LOCKED
    }

    /**
     * The result of the attempt together with the data needed to answer.
     *
     * @param outcome     what happened
     * @param customer    the customer, if one was found
     * @param lockedUntil the end of the lock, if the sign-in is locked
     */
    private record Attempt(Outcome outcome, Customer customer, Instant lockedUntil) { }

    /** Customers. */
    private final CustomerRepository customers;

    /** PIN credentials, to tell whether a PIN is set. */
    private final PinCredentialRepository pins;

    /** Hashing of passwords. */
    private final SecretHasher hasher;

    /** Issuing of access tokens. */
    private final TokenService tokens;

    /** Transaction boundary. */
    private final UnitOfWork unitOfWork;

    /** The source of the current time. */
    private final Clock clock;

    /** The sign-in rules. */
    private final AuthPolicy policy;

    /**
     * Creates the service.
     *
     * @param customers  customers
     * @param pins       PIN credentials
     * @param hasher     hashing of passwords
     * @param tokens     issuing of access tokens
     * @param unitOfWork transaction boundary
     * @param clock      the source of the current time
     * @param policy     the sign-in rules
     */
    public AuthService(CustomerRepository customers, PinCredentialRepository pins, SecretHasher hasher,
                       TokenService tokens, UnitOfWork unitOfWork, Clock clock, AuthPolicy policy) {
        this.customers = customers;
        this.pins = pins;
        this.hasher = hasher;
        this.tokens = tokens;
        this.unitOfWork = unitOfWork;
        this.clock = clock;
        this.policy = policy;
    }

    /**
     * Signs a customer in.
     *
     * <p>A locked account is refused before the password is looked at, also when the password is correct. The
     * attempt that reaches the limit is answered as a wrong password; the lock refuses the attempts after it.
     * A wrong password and an unknown phone number give the same answer (REQ-001 AC-2).
     *
     * @param phone    the phone number as typed
     * @param password the password as typed
     * @return the token, its lifetime and whether a PIN is set
     * @throws DomainException VALIDATION_ERROR for a malformed input, INVALID_CREDENTIALS for a wrong password or an
     *                         unknown phone number, ACCOUNT_LOCKED while the lock lasts
     */
    public LoginResult login(String phone, String password) {
        PhoneNumber number = PhoneNumber.of(phone);
        requireValidPassword(password);

        Attempt attempt = unitOfWork.inTransaction(() -> evaluate(number, password));

        return switch (attempt.outcome()) {
            case SUCCESS -> {
                TokenService.IssuedToken token = tokens.issue(attempt.customer().id());
                boolean pinSet = pins.exists(attempt.customer().id());
                yield new LoginResult(token.value(), token.expiresInSeconds(), pinSet);
            }
            case LOCKED -> throw DomainException.withDetail(ErrorCode.ACCOUNT_LOCKED,
                    "Sign-in is locked after failed attempts", "lockedUntil", attempt.lockedUntil().toString());
            case UNKNOWN_PHONE, WRONG_PASSWORD -> throw new DomainException(ErrorCode.INVALID_CREDENTIALS,
                    "The phone number or the password is wrong", Map.of());
        };
    }

    /**
     * Checks the attempt and saves the new state of the customer, all under the lock of the customer row.
     *
     * @param number   the phone number
     * @param password the password as typed
     * @return what happened
     */
    private Attempt evaluate(PhoneNumber number, String password) {
        Instant now = clock.instant();
        Customer customer = customers.findByPhoneForUpdate(number).orElse(null);
        if (customer == null) {
            hasher.spendTime(password);
            return new Attempt(Outcome.UNKNOWN_PHONE, null, null);
        }
        if (customer.isLoginLocked(now)) {
            return new Attempt(Outcome.LOCKED, customer, customer.loginLockedUntil());
        }
        if (hasher.matches(password, customer.passwordHash())) {
            Customer signedIn = customer.afterSuccessfulLogin();
            customers.saveLoginState(signedIn);
            return new Attempt(Outcome.SUCCESS, signedIn, null);
        }
        Customer failed = customer.afterFailedLogin(now, policy);
        customers.saveLoginState(failed);
        return new Attempt(Outcome.WRONG_PASSWORD, failed, null);
    }

    /**
     * Checks that the password is present and that the hashing algorithm can take it.
     *
     * @param password the password as typed
     * @throws DomainException VALIDATION_ERROR with {@code details.field = password}
     */
    private static void requireValidPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw DomainException.validation("password", "The password is required");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw DomainException.validation("password", "The password is too long");
        }
    }
}
