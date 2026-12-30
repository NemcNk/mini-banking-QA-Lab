package com.minibank.domain.auth;

import com.minibank.domain.error.DomainException;
import java.util.regex.Pattern;

/**
 * A PIN as typed by a customer: exactly four digits (REQ-004). The class only checks the format; storing and
 * comparing PINs is done with hashes (REQ-072).
 *
 * @param value the four digits
 */
public record Pin(String value) {

    /** The allowed form of a PIN. */
    private static final Pattern FORMAT = Pattern.compile("[0-9]{4}");

    /**
     * Creates a PIN and checks its format.
     *
     * @param value the text to check
     * @return the PIN
     * @throws DomainException with the code VALIDATION_ERROR and {@code details.field = pin} if the text is missing
     *                         or is not exactly four digits
     */
    public static Pin of(String value) {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw DomainException.validation("pin", "The PIN must be exactly four digits");
        }
        return new Pin(value);
    }

    /**
     * Hides the PIN, so that it cannot reach a log by accident.
     *
     * @return a text without the digits
     */
    @Override
    public String toString() {
        return "Pin[****]";
    }
}
