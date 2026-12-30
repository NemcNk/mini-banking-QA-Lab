package com.minibank.domain.error;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * A business error: something the caller did wrong or a rule of the bank that stops the operation.
 * It carries an {@link ErrorCode} from the catalog and optional details, for example the name of an invalid field.
 * The REST layer turns it into an error response (REQ-071).
 */
public class DomainException extends RuntimeException {

    /** Version of the serialized form. */
    private static final long serialVersionUID = 1L;

    /** The code from the error catalog. */
    private final ErrorCode code;

    /** Extra information for the client; never contains secrets. */
    private final transient Map<String, Object> details;

    /**
     * Creates a business error.
     *
     * @param code    the code from the error catalog
     * @param message a short explanation for the client
     * @param details extra information for the client, may be empty
     */
    public DomainException(ErrorCode code, String message, Map<String, Object> details) {
        super(message);
        this.code = Objects.requireNonNull(code, "code");
        this.details = Map.copyOf(Objects.requireNonNull(details, "details"));
    }

    /**
     * Creates a business error without details.
     *
     * @param code    the code from the error catalog
     * @param message a short explanation for the client
     */
    public DomainException(ErrorCode code, String message) {
        this(code, message, Map.of());
    }

    /**
     * Creates a validation error that names the invalid field (REQ-071 AC-4).
     *
     * @param field   the name of the invalid field
     * @param message why the value is invalid
     * @return the error with the code VALIDATION_ERROR and {@code details.field}
     */
    public static DomainException validation(String field, String message) {
        return new DomainException(ErrorCode.VALIDATION_ERROR, message, Map.of("field", field));
    }

    /**
     * Creates an error with one detail entry.
     *
     * @param code    the code from the error catalog
     * @param message a short explanation for the client
     * @param key     the name of the detail
     * @param value   the value of the detail
     * @return the error
     */
    public static DomainException withDetail(ErrorCode code, String message, String key, Object value) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(key, value);
        return new DomainException(code, message, map);
    }

    /**
     * Returns the code from the error catalog.
     *
     * @return the code
     */
    public ErrorCode code() {
        return code;
    }

    /**
     * Returns the extra information for the client.
     *
     * @return an unmodifiable map, empty if there are no details
     */
    public Map<String, Object> details() {
        return details;
    }
}
