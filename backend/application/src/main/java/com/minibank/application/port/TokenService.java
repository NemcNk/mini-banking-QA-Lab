package com.minibank.application.port;

import com.minibank.domain.error.DomainException;
import java.util.UUID;

/**
 * Access tokens (REQ-003). A token proves who the caller is and is valid for a limited time. The state of a token
 * is inside the token, so a restart of the backend does not invalidate it (REQ-003 AC-4).
 */
public interface TokenService {

    /**
     * An issued token.
     *
     * @param value            the token text for the header {@code Authorization: Bearer}
     * @param expiresInSeconds how many seconds the token stays valid
     */
    record IssuedToken(String value, long expiresInSeconds) {
        /**
         * Hides the token, so that it cannot reach a log by accident.
         *
         * @return a text without the token
         */
        @Override
        public String toString() {
            return "IssuedToken[expiresInSeconds=" + expiresInSeconds + "]";
        }
    }

    /**
     * Issues a token for a customer.
     *
     * @param customerId the customer who signed in
     * @return the token with its lifetime
     */
    IssuedToken issue(UUID customerId);

    /**
     * Checks a token and tells whose it is.
     *
     * @param token the token text from the request
     * @return the identifier of the customer
     * @throws DomainException with the code UNAUTHORIZED for a malformed or tampered token and with the code
     *                         TOKEN_EXPIRED for an expired one
     */
    UUID authenticate(String token);
}
