package com.minibank.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.minibank.application.port.TokenService.IssuedToken;
import com.minibank.application.support.MutableClock;
import com.minibank.domain.error.DomainException;
import com.minibank.domain.error.ErrorCode;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** REQ-003: access tokens are valid for 15 minutes, and a tampered or malformed token is refused. */
class JwtTokenServiceTest {

    /** A signing secret of 32 bytes or more. */
    private static final String SECRET = "unit-test-secret-0123456789abcdef-0123";

    /** The clock the tests move. */
    private MutableClock clock;

    /** The service under test. */
    private JwtTokenService service;

    /** Creates a service with a lifetime of 15 minutes. */
    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-12-30T10:00:00Z"));
        service = new JwtTokenService(SECRET, clock, Duration.ofMinutes(15));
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

    /** REQ-003 AC-3: a token is accepted and tells whose it is; its lifetime is 900 seconds. */
    @Test
    void aTokenTellsWhoseItIs() {
        UUID customer = UUID.randomUUID();

        IssuedToken token = service.issue(customer);

        assertThat(token.expiresInSeconds()).isEqualTo(900L);
        assertThat(service.authenticate(token.value())).isEqualTo(customer);
    }

    /** REQ-003 AC-2: the token is valid until the last second of its lifetime and expired after it. */
    @Test
    void aTokenExpiresAfterFifteenMinutes() {
        IssuedToken token = service.issue(UUID.randomUUID());

        clock.advance(Duration.ofMinutes(14).plusSeconds(59));
        assertThat(service.authenticate(token.value())).isNotNull();

        clock.advance(Duration.ofSeconds(1));
        assertError(() -> service.authenticate(token.value()), ErrorCode.TOKEN_EXPIRED);
    }

    /** REQ-003 AC-1: a changed payload is refused as UNAUTHORIZED. */
    @Test
    void aTamperedTokenIsRefused() {
        String token = service.issue(UUID.randomUUID()).value();
        String[] parts = token.split("\\.");
        String other = service.issue(UUID.randomUUID()).value().split("\\.")[1];
        String forged = parts[0] + "." + other + "." + parts[2];

        assertError(() -> service.authenticate(forged), ErrorCode.UNAUTHORIZED);
    }

    /** REQ-003 AC-1: a token signed with another secret is refused. */
    @Test
    void aTokenOfAnotherSecretIsRefused() {
        JwtTokenService other = new JwtTokenService("another-secret-0123456789abcdef-012345", clock, Duration.ofMinutes(15));
        String token = other.issue(UUID.randomUUID()).value();

        assertError(() -> service.authenticate(token), ErrorCode.UNAUTHORIZED);
    }

    /** REQ-003 AC-1: text that is not a token, and a token without a signature, are refused. */
    @Test
    void malformedTokensAreRefused() {
        assertError(() -> service.authenticate("garbage"), ErrorCode.UNAUTHORIZED);
        assertError(() -> service.authenticate(""), ErrorCode.UNAUTHORIZED);
        assertError(() -> service.authenticate("eyJhbGciOiJub25lIn0.eyJzdWIiOiJ4In0."), ErrorCode.UNAUTHORIZED);
    }

    /** The signing secret must be long enough. */
    @Test
    void aShortSecretIsRefused() {
        assertThatThrownBy(() -> new JwtTokenService("short", clock, Duration.ofMinutes(15)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    /** A token is not the same twice, even for the same customer. */
    @Test
    void everyTokenIsUnique() {
        UUID customer = UUID.randomUUID();

        assertThat(service.issue(customer).value()).isNotEqualTo(service.issue(customer).value());
    }
}
