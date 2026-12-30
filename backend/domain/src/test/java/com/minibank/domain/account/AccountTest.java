package com.minibank.domain.account;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;

/** REQ-008 AC-2: only the last four characters of an account number are shown. */
class AccountTest {

    /** The number is masked except for the last four characters. */
    @Test
    void onlyTheLastFourCharactersAreVisible() {
        Account account = new Account(UUID.randomUUID(), UUID.randomUUID(), "4000000000000001", "KZT", 100L);

        assertThat(account.maskedNumber()).isEqualTo("************0001");
        assertThat(account.maskedNumber().contains("4000")).isFalse();
    }

    /** A number shorter than four characters does not make the masking fail. */
    @Test
    void aShortNumberDoesNotFail() {
        Account account = new Account(UUID.randomUUID(), UUID.randomUUID(), "123", "KZT", 0L);

        assertThat(account.maskedNumber()).isEqualTo("123");
    }
}
