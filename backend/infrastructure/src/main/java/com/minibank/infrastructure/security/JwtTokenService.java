package com.minibank.infrastructure.security;

import com.minibank.application.port.TokenService;
import com.minibank.domain.error.DomainException;
import com.minibank.domain.error.ErrorCode;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * Access tokens as signed JWT (JSON Web Token) with the HS256 algorithm. The customer, the issue time and the
 * expiry time are inside the token and protected by the signature, so the backend keeps no token state and a
 * restart does not invalidate tokens (REQ-003 AC-4).
 */
public class JwtTokenService implements TokenService {

    /** The signing key. */
    private final byte[] secret;

    /** The source of the current time. */
    private final Clock clock;

    /** How long a token is valid. */
    private final Duration lifetime;

    /**
     * Creates the service.
     *
     * @param secret   the signing secret, at least 32 bytes long
     * @param clock    the source of the current time
     * @param lifetime how long a token is valid
     * @throws IllegalArgumentException if the secret is shorter than 32 bytes
     */
    public JwtTokenService(String secret, Clock clock, Duration lifetime) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        if (this.secret.length < 32) {
            throw new IllegalArgumentException("The JWT secret must be at least 32 bytes long");
        }
        this.clock = clock;
        this.lifetime = lifetime;
    }

    /** {@inheritDoc} Signs a JWT with the subject, the issue time, the expiry time and a random identifier. */
    @Override
    public IssuedToken issue(UUID customerId) {
        Instant now = clock.instant();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(customerId.toString())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plus(lifetime)))
                .jwtID(UUID.randomUUID().toString())
                .build();
        try {
            SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
            jwt.sign(new MACSigner(secret));
            return new IssuedToken(jwt.serialize(), lifetime.toSeconds());
        } catch (JOSEException e) {
            throw new IllegalStateException("The token cannot be signed", e);
        }
    }

    /**
     * {@inheritDoc} The signature is checked first, so a tampered token is always UNAUTHORIZED, also when it
     * claims to be expired; TOKEN_EXPIRED is answered only for a genuine token that is out of date.
     */
    @Override
    public UUID authenticate(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            if (!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm()) || !jwt.verify(new MACVerifier(secret))) {
                throw unauthorized();
            }
            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            Date expiry = claims.getExpirationTime();
            if (expiry == null || claims.getSubject() == null) {
                throw unauthorized();
            }
            if (!clock.instant().isBefore(expiry.toInstant())) {
                throw new DomainException(ErrorCode.TOKEN_EXPIRED, "The access token has expired");
            }
            return UUID.fromString(claims.getSubject());
        } catch (ParseException | JOSEException | IllegalArgumentException e) {
            throw unauthorized();
        }
    }

    /**
     * Makes the error for a token that is missing, malformed or not genuine.
     *
     * @return the error with the code UNAUTHORIZED
     */
    private static DomainException unauthorized() {
        return new DomainException(ErrorCode.UNAUTHORIZED, "A valid access token is required");
    }
}
