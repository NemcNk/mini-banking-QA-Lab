package com.minibank.domain.error;

/**
 * The error codes of the system (SRS Appendix B). The code is the part of an error that clients and tests rely on;
 * the HTTP status of each code is decided by the REST layer, not here.
 */
public enum ErrorCode {

    /** A field of the request is invalid; the field name is in the details. */
    VALIDATION_ERROR,

    /** There is no valid access token. */
    UNAUTHORIZED,

    /** The phone number or the password is wrong. */
    INVALID_CREDENTIALS,

    /** The access token has expired. */
    TOKEN_EXPIRED,

    /** The resource is unknown or belongs to another customer. */
    NOT_FOUND,

    /** The recipient of a transfer is unknown. */
    RECIPIENT_NOT_FOUND,

    /** The account is locked after failed sign-ins. */
    ACCOUNT_LOCKED,

    /** The PIN is locked after wrong entries. */
    PIN_LOCKED,

    /** The PIN is wrong; the number of remaining entries is in the details. */
    PIN_INVALID,

    /** The customer has no PIN yet. */
    PIN_NOT_SET,

    /** The PIN is already set and cannot be created again. */
    PIN_ALREADY_SET,

    /** The funds are not sufficient. */
    INSUFFICIENT_FUNDS,

    /** A limit is exceeded; the kind of the limit is in the details. */
    LIMIT_EXCEEDED,

    /** The source and the destination are the same account. */
    SELF_TRANSFER,

    /** The recipient is on the block list. */
    RECIPIENT_BLOCKED,

    /** There are too many requests. */
    RATE_LIMITED,

    /** The idempotency key was used for a different request. */
    IDEMPOTENCY_KEY_REUSED,

    /** A request with the same idempotency key is being processed. */
    REQUEST_IN_PROGRESS,

    /** The transfer is already confirmed. */
    TRANSFER_ALREADY_CONFIRMED,

    /** The state of the transfer does not allow the operation. */
    TRANSFER_STATE_INVALID,

    /** An unexpected error. */
    INTERNAL_ERROR
}
