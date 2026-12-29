package com.minibank.domain.transfer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** REQ-018: a transfer changes state only along the transitions of SRS Appendix C. */
class TransferStatusTest {

    /** The normal path CREATED, AWAITING_PIN, PENDING, COMPLETED is allowed. */
    @Test
    void happyPathIsAllowed() {
        assertThat(TransferStatus.CREATED.canTransitionTo(TransferStatus.AWAITING_PIN)).isTrue();
        assertThat(TransferStatus.AWAITING_PIN.canTransitionTo(TransferStatus.PENDING)).isTrue();
        assertThat(TransferStatus.PENDING.canTransitionTo(TransferStatus.COMPLETED)).isTrue();
    }

    /** A transfer waiting for the PIN can be canceled; a pending one cannot. */
    @Test
    void pinCanBeCanceledButPendingCannot() {
        assertThat(TransferStatus.AWAITING_PIN.canTransitionTo(TransferStatus.CANCELED)).isTrue();
        assertThat(TransferStatus.PENDING.canTransitionTo(TransferStatus.CANCELED)).isFalse();
    }

    /** The PIN step cannot be skipped. */
    @Test
    void cannotSkipThePinStep() {
        assertThat(TransferStatus.CREATED.canTransitionTo(TransferStatus.PENDING)).isFalse();
        assertThat(TransferStatus.AWAITING_PIN.canTransitionTo(TransferStatus.COMPLETED)).isFalse();
    }

    /** A final state has no transitions. */
    @ParameterizedTest
    @EnumSource(value = TransferStatus.class, names = {"COMPLETED", "FAILED", "CANCELED"})
    void finalStatesHaveNoTransitions(TransferStatus status) {
        assertThat(status.isFinal()).isTrue();
        for (TransferStatus next : TransferStatus.values()) {
            assertThat(status.canTransitionTo(next)).isFalse();
        }
    }
}
