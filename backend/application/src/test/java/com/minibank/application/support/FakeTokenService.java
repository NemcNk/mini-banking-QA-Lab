package com.minibank.application.support;

import com.minibank.application.port.TokenService;
import java.util.UUID;

/**
 * A token service for tests: the token is the text "token:" and the customer identifier.
 */
public class FakeTokenService implements TokenService {

    /** {@inheritDoc} Builds the readable token. */
    @Override
    public IssuedToken issue(UUID customerId) {
        return new IssuedToken("token:" + customerId, 900);
    }

    /** {@inheritDoc} Reads the customer from the readable token. */
    @Override
    public UUID authenticate(String token) {
        return UUID.fromString(token.substring("token:".length()));
    }
}
