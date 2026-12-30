package com.minibank.infrastructure.persistence;

import com.minibank.application.port.PinCredentialRepository;
import com.minibank.domain.auth.PinCredential;
import java.sql.Types;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * PIN credentials in PostgreSQL.
 */
public class JdbcPinCredentialRepository implements PinCredentialRepository {

    /** The database client. */
    private final JdbcClient jdbc;

    /**
     * Creates the repository.
     *
     * @param jdbc the database client
     */
    public JdbcPinCredentialRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** {@inheritDoc} Counts the rows of the customer. */
    @Override
    public boolean exists(UUID customerId) {
        Integer count = jdbc.sql("SELECT count(*) FROM pin_credentials WHERE customer_id = :id")
                .param("id", customerId)
                .query(Integer.class)
                .single();
        return count != null && count > 0;
    }

    /** {@inheritDoc} Uses a row lock. */
    @Override
    public Optional<PinCredential> findForUpdate(UUID customerId) {
        return jdbc.sql("SELECT customer_id, pin_hash, failed_attempts, locked_until "
                        + "FROM pin_credentials WHERE customer_id = :id FOR UPDATE")
                .param("id", customerId)
                .query((rs, rowNum) -> new PinCredential(
                        rs.getObject("customer_id", UUID.class),
                        rs.getString("pin_hash"),
                        rs.getInt("failed_attempts"),
                        Timestamps.fromDb(rs, "locked_until")))
                .optional();
    }

    /** {@inheritDoc} Inserts the row. */
    @Override
    public void insert(PinCredential credential) {
        jdbc.sql("INSERT INTO pin_credentials (customer_id, pin_hash, failed_attempts, locked_until) "
                        + "VALUES (:id, :hash, :count, :until)")
                .param("id", credential.customerId())
                .param("hash", credential.pinHash())
                .param("count", credential.wrongCount())
                .param("until", Timestamps.toDb(credential.lockedUntil()), Types.TIMESTAMP_WITH_TIMEZONE)
                .update();
    }

    /** {@inheritDoc} Updates the counter and the lock. */
    @Override
    public void updateState(PinCredential credential) {
        jdbc.sql("UPDATE pin_credentials SET failed_attempts = :count, locked_until = :until, updated_at = now() "
                        + "WHERE customer_id = :id")
                .param("count", credential.wrongCount())
                .param("until", Timestamps.toDb(credential.lockedUntil()), Types.TIMESTAMP_WITH_TIMEZONE)
                .param("id", credential.customerId())
                .update();
    }
}
