package com.minibank.domain.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.minibank.domain.error.DomainException;
import org.junit.jupiter.api.Test;

/** REQ-004: a PIN is exactly four digits. */
class PinTest {

    /** Four digits are accepted. */
    @Test
    void fourDigitsAreAccepted() {
        assertThat(Pin.of("0042").value()).isEqualTo("0042");
    }

    /** Anything else is rejected. */
    @Test
    void anythingElseIsRejected() {
        for (String bad : new String[] {null, "", "123", "12345", "12a4", "١٢٣٤", "12 4"}) {
            assertThatThrownBy(() -> Pin.of(bad)).isInstanceOf(DomainException.class);
        }
    }

    /** The PIN does not appear in its text form, so it cannot reach a log. */
    @Test
    void thePinIsHiddenInToString() {
        assertThat(Pin.of("1234").toString()).isEqualTo("Pin[****]");
    }
}
