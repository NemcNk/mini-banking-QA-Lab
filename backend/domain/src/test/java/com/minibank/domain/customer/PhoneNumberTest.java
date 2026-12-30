package com.minibank.domain.customer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.minibank.domain.error.DomainException;
import com.minibank.domain.error.ErrorCode;
import org.junit.jupiter.api.Test;

/** REQ-011: a phone number is in the international format. */
class PhoneNumberTest {

    /** Valid numbers are accepted. */
    @Test
    void validNumbersAreAccepted() {
        assertThat(PhoneNumber.of("+77010000001").value()).isEqualTo("+77010000001");
        assertThat(PhoneNumber.of("+12345678").value()).isEqualTo("+12345678");
    }

    /** Numbers in a wrong format are a validation error that names the field. */
    @Test
    void invalidNumbersAreRejectedWithTheFieldName() {
        for (String bad : new String[] {null, "", "77010000001", "+0701000000", "+7701", "+77010000001234567", "+7701abc0001", " +77010000001"}) {
            assertThatThrownBy(() -> PhoneNumber.of(bad)).isInstanceOfSatisfying(DomainException.class, e -> {
                assertThat(e.code()).isEqualTo(ErrorCode.VALIDATION_ERROR);
                assertThat(e.details().get("field")).isEqualTo("phone");
            });
        }
    }
}
