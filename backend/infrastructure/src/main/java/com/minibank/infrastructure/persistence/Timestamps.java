package com.minibank.infrastructure.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Conversion of moments between the Java type {@link Instant} and the database type {@code timestamptz}.
 * The PostgreSQL driver works with {@link OffsetDateTime}, not with {@link Instant}.
 */
final class Timestamps {

    /** Prevents instantiation of this utility class. */
    private Timestamps() {
    }

    /**
     * Converts a moment for a query parameter.
     *
     * @param instant the moment, may be {@code null}
     * @return the value for the driver, or {@code null}
     */
    static OffsetDateTime toDb(Instant instant) {
        return instant == null ? null : OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
    }

    /**
     * Reads a moment from a row.
     *
     * @param rs     the row
     * @param column the column name
     * @return the moment, or {@code null} if the column is empty
     * @throws SQLException if the column cannot be read
     */
    static Instant fromDb(ResultSet rs, String column) throws SQLException {
        OffsetDateTime value = rs.getObject(column, OffsetDateTime.class);
        return value == null ? null : value.toInstant();
    }
}
