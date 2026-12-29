package com.minibank.domain.money;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/** REQ-009: money is an integer of minor units with a currency; no rounding. */
class MoneyTest {

    /** Addition and subtraction give exact results. */
    @Test
    void addsAndSubtractsExactly() {
        Money a = Money.of(10, "KZT");
        Money b = Money.of(20, "KZT");

        assertThat(a.plus(b)).isEqualTo(Money.of(30, "KZT"));
        assertThat(b.minus(a)).isEqualTo(Money.of(10, "KZT"));
    }

    /** A currency code that is not three capital letters is rejected. */
    @Test
    void rejectsCurrencyThatIsNotThreeCapitalLetters() {
        assertThatThrownBy(() -> Money.of(1, "usd")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Money.of(1, "US")).isInstanceOf(IllegalArgumentException.class);
    }

    /** Amounts of different currencies cannot be added. */
    @Test
    void refusesToMixCurrencies() {
        assertThatThrownBy(() -> Money.of(1, "KZT").plus(Money.of(1, "EUR")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    /** An overflow raises an error instead of wrapping around. */
    @Test
    void overflowIsAnErrorNotAWrapAround() {
        assertThatThrownBy(() -> Money.of(Long.MAX_VALUE, "KZT").plus(Money.of(1, "KZT")))
                .isInstanceOf(ArithmeticException.class);
    }

    /** Zero and negative amounts are not positive. */
    @Test
    void zeroAndNegativeAreNotPositive() {
        assertThat(Money.of(0, "KZT").isPositive()).isFalse();
        assertThat(Money.of(-5, "KZT").isPositive()).isFalse();
        assertThat(Money.of(1, "KZT").isPositive()).isTrue();
    }
}
