package com.minibank.domain.money;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * An amount of money: an integer number of minor units and a currency code (REQ-009).
 * No floating point and no rounding anywhere.
 *
 * @param minorUnits the amount in the smallest parts of the currency (for tenge, tiyn)
 * @param currency   the currency code of three capital letters (ISO 4217), for example KZT
 */
public record Money(long minorUnits, String currency) {

    /** The allowed form of a currency code: three capital letters. */
    private static final Pattern CURRENCY = Pattern.compile("[A-Z]{3}");

    /**
     * Creates an amount and checks the currency code.
     *
     * @throws NullPointerException     if the currency is {@code null}
     * @throws IllegalArgumentException if the currency is not three capital letters
     */
    public Money {
        Objects.requireNonNull(currency, "currency");
        if (!CURRENCY.matcher(currency).matches()) {
            throw new IllegalArgumentException("Currency must be three capital letters: " + currency);
        }
    }

    /**
     * Creates an amount.
     *
     * @param minorUnits the amount in minor units
     * @param currency   the currency code of three capital letters
     * @return the amount
     */
    public static Money of(long minorUnits, String currency) {
        return new Money(minorUnits, currency);
    }

    /**
     * Tells whether the amount is greater than zero.
     *
     * @return {@code true} if the amount is positive
     */
    public boolean isPositive() {
        return minorUnits > 0;
    }

    /**
     * Adds another amount of the same currency.
     *
     * @param other the amount to add
     * @return the exact sum
     * @throws IllegalArgumentException if the currencies differ
     * @throws ArithmeticException      if the result does not fit into a 64-bit integer
     */
    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(Math.addExact(minorUnits, other.minorUnits), currency);
    }

    /**
     * Subtracts another amount of the same currency.
     *
     * @param other the amount to subtract
     * @return the exact difference
     * @throws IllegalArgumentException if the currencies differ
     * @throws ArithmeticException      if the result does not fit into a 64-bit integer
     */
    public Money minus(Money other) {
        requireSameCurrency(other);
        return new Money(Math.subtractExact(minorUnits, other.minorUnits), currency);
    }

    /**
     * Compares this amount with another one of the same currency.
     *
     * @param other the amount to compare with
     * @return {@code true} if this amount is greater
     * @throws IllegalArgumentException if the currencies differ
     */
    public boolean isGreaterThan(Money other) {
        requireSameCurrency(other);
        return minorUnits > other.minorUnits;
    }

    /**
     * Guards every operation that needs two amounts of one currency.
     *
     * @param other the other amount
     * @throws IllegalArgumentException if the currencies differ
     */
    private void requireSameCurrency(Money other) {
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException("Different currencies: " + currency + " and " + other.currency);
        }
    }
}
