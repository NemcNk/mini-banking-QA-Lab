package com.minibank.domain.transfer;

import java.util.EnumSet;
import java.util.Set;

/**
 * States of a transfer and the only allowed transitions (SRS REQ-018, Appendix C).
 */
public enum TransferStatus {
    /** The transfer is accepted and stored; the next step is to wait for the PIN. */
    CREATED,

    /** The transfer waits for the PIN of the customer. No money has moved. */
    AWAITING_PIN,

    /** The PIN is correct and the transfer is being processed; the result is not final yet. */
    PENDING,

    /** The money has moved and the ledger entries are written. Final state. */
    COMPLETED,

    /** The transfer was rejected during processing, for example for insufficient funds. Final state. */
    FAILED,

    /** The transfer was stopped before processing, for example after the PIN was locked. Final state. */
    CANCELED;

    /**
     * Returns the states this state may move to.
     *
     * @return the allowed next states; empty for a final state
     */
    public Set<TransferStatus> allowedNext() {
        return switch (this) {
            case CREATED -> EnumSet.of(AWAITING_PIN);
            case AWAITING_PIN -> EnumSet.of(PENDING, CANCELED);
            case PENDING -> EnumSet.of(COMPLETED, FAILED);
            case COMPLETED, FAILED, CANCELED -> EnumSet.noneOf(TransferStatus.class);
        };
    }

    /**
     * Checks whether the transfer may move from this state to the given one.
     *
     * @param next the state to move to
     * @return {@code true} if the transition is allowed
     */
    public boolean canTransitionTo(TransferStatus next) {
        return allowedNext().contains(next);
    }

    /**
     * Tells whether this state is final, that is, no transition leads out of it.
     *
     * @return {@code true} for COMPLETED, FAILED and CANCELED
     */
    public boolean isFinal() {
        return allowedNext().isEmpty();
    }
}
