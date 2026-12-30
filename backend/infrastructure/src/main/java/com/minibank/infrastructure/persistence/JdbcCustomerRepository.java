package com.minibank.infrastructure.persistence;

import com.minibank.application.port.CustomerRepository;
import com.minibank.domain.customer.Customer;
import com.minibank.domain.customer.PhoneNumber;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Customers in PostgreSQL. The reads that end with {@code ForUpdate} use {@code SELECT ... FOR UPDATE}, so the row
 * stays locked until the surrounding transaction ends and concurrent attempts of one customer wait for each other.
 */
public class JdbcCustomerRepository implements CustomerRepository {

    /** The columns read for a customer. */
    private static final String COLUMNS = "id, phone, password_hash, failed_login_count, login_locked_until";

    /** The database client. */
    private final JdbcClient jdbc;

    /**
     * Creates the repository.
     *
     * @param jdbc the database client
     */
    public JdbcCustomerRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** {@inheritDoc} Uses a row lock. */
    @Override
    public Optional<Customer> findByPhoneForUpdate(PhoneNumber phone) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM customers WHERE phone = :phone FOR UPDATE")
                .param("phone", phone.value())
                .query(JdbcCustomerRepository::map)
                .optional();
    }

    /** {@inheritDoc} Uses a row lock. */
    @Override
    public Optional<Customer> findByIdForUpdate(UUID id) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM customers WHERE id = :id FOR UPDATE")
                .param("id", id)
                .query(JdbcCustomerRepository::map)
                .optional();
    }

    /** {@inheritDoc} Updates the counter and the lock. */
    @Override
    public void saveLoginState(Customer customer) {
        jdbc.sql("UPDATE customers SET failed_login_count = :count, login_locked_until = :until WHERE id = :id")
                .param("count", customer.failedLoginCount())
                .param("until", Timestamps.toDb(customer.loginLockedUntil()), Types.TIMESTAMP_WITH_TIMEZONE)
                .param("id", customer.id())
                .update();
    }

    /**
     * Turns a row into a customer.
     *
     * @param rs     the row
     * @param rowNum the number of the row, not used
     * @return the customer
     * @throws SQLException if a column cannot be read
     */
    private static Customer map(ResultSet rs, int rowNum) throws SQLException {
        Instant lockedUntil = Timestamps.fromDb(rs, "login_locked_until");
        return new Customer(
                rs.getObject("id", UUID.class),
                new PhoneNumber(rs.getString("phone")),
                rs.getString("password_hash"),
                rs.getInt("failed_login_count"),
                lockedUntil);
    }
}
