package com.minibank.domain.customer;

import com.minibank.domain.error.DomainException;
import java.util.regex.Pattern;

/**
 * A phone number in the international format: a plus sign, then 8 to 15 digits, the first one not zero (REQ-011).
 * The only way to get an instance is {@link #of(String)}, so every instance is valid.
 *
 * @param value the normalized phone number, for example {@code +77010000001}
 */
public record PhoneNumber(String value) {

    /** The allowed form of a phone number. */
    private static final Pattern FORMAT = Pattern.compile("\\+[1-9][0-9]{7,14}");

    /**
     * Creates a phone number and checks its format.
     *
     * @param value the text to check
     * @return the phone number
     * @throws DomainException with the code VALIDATION_ERROR and {@code details.field = phone} if the text is
     *                         missing or is not a phone number
     */
    public static PhoneNumber of(String value) {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw DomainException.validation("phone", "The phone number must be in the international format, for example +77010000001");
        }
        return new PhoneNumber(value);
    }
}
