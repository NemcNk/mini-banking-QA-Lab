package com.minibank.application.auth;

/**
 * The answer to a successful sign-in (REQ-001 AC-1).
 *
 * @param accessToken the token for the following requests
 * @param expiresIn   how many seconds the token stays valid
 * @param pinSet      whether the customer has already created a PIN
 */
public record LoginResult(String accessToken, long expiresIn, boolean pinSet) {

    /**
     * Hides the token, so that it cannot reach a log by accident.
     *
     * @return a text without the token
     */
    @Override
    public String toString() {
        return "LoginResult[expiresIn=" + expiresIn + ", pinSet=" + pinSet + "]";
    }
}
