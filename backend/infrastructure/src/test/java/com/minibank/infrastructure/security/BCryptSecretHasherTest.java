package com.minibank.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** REQ-072: passwords and PINs are stored only as salted hashes. */
class BCryptSecretHasherTest {

    /** The lowest cost of BCrypt: fast enough for tests. */
    private final BCryptSecretHasher hasher = new BCryptSecretHasher(4);

    /** REQ-072 AC-1: the hash is not the secret and matches only the same secret. */
    @Test
    void theHashIsNotTheSecretAndMatchesOnlyIt() {
        String hash = hasher.hash("1234");

        assertThat(hash).isNotEqualTo("1234");
        assertThat(hasher.matches("1234", hash)).isTrue();
        assertThat(hasher.matches("1235", hash)).isFalse();
    }

    /** REQ-072 AC-3: the same secret gives different hashes, because of the random salt. */
    @Test
    void theSameSecretGivesDifferentHashes() {
        assertThat(hasher.hash("1234")).isNotEqualTo(hasher.hash("1234"));
    }

    /** Spending the time of a check works and does not fail. */
    @Test
    void spendingTimeDoesNotFail() {
        hasher.spendTime("anything");
    }
}
