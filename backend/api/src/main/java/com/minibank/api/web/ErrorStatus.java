package com.minibank.api.web;

import com.minibank.domain.error.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

/**
 * The HTTP status of every error code, as in the catalog of the SRS (Appendix B).
 */
final class ErrorStatus {

    /** HTTP 422; the numeric form avoids the constant that was renamed between Spring versions. */
    private static final HttpStatusCode UNPROCESSABLE = HttpStatusCode.valueOf(422);

    /** Prevents instantiation of this utility class. */
    private ErrorStatus() {
    }

    /**
     * Returns the HTTP status of an error code.
     *
     * @param code the code from the error catalog
     * @return the HTTP status
     */
    static HttpStatusCode of(ErrorCode code) {
        return switch (code) {
            case VALIDATION_ERROR -> HttpStatus.BAD_REQUEST;
            case UNAUTHORIZED, INVALID_CREDENTIALS, TOKEN_EXPIRED -> HttpStatus.UNAUTHORIZED;
            case NOT_FOUND, RECIPIENT_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case ACCOUNT_LOCKED, PIN_LOCKED -> HttpStatus.LOCKED;
            case PIN_INVALID, INSUFFICIENT_FUNDS, LIMIT_EXCEEDED, SELF_TRANSFER, RECIPIENT_BLOCKED,
                 IDEMPOTENCY_KEY_REUSED -> UNPROCESSABLE;
            case PIN_NOT_SET, PIN_ALREADY_SET, REQUEST_IN_PROGRESS, TRANSFER_ALREADY_CONFIRMED,
                 TRANSFER_STATE_INVALID -> HttpStatus.CONFLICT;
            case RATE_LIMITED -> HttpStatus.TOO_MANY_REQUESTS;
            case INTERNAL_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}
