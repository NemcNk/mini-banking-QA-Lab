package com.minibank.infrastructure.persistence;

import com.minibank.application.port.AccountRepository;
import com.minibank.domain.account.Account;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Accounts in PostgreSQL. The balance is the materialized balance of the account (ADR-004).
 */
public class JdbcAccountRepository implements AccountRepository {

    /** The database client. */
    private final JdbcClient jdbc;

    /**
     * Creates the repository.
     *
     * @param jdbc the database client
     */
    public JdbcAccountRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** {@inheritDoc} Reads only accounts of the type CUSTOMER of this owner. */
    @Override
    public List<Account> findCustomerAccounts(UUID customerId) {
        return jdbc.sql("SELECT id, customer_id, account_number, currency, balance_minor FROM accounts "
                        + "WHERE customer_id = :id AND account_type = 'CUSTOMER' ORDER BY created_at, id")
                .param("id", customerId)
                .query((rs, rowNum) -> new Account(
                        rs.getObject("id", UUID.class),
                        rs.getObject("customer_id", UUID.class),
                        rs.getString("account_number"),
                        rs.getString("currency").trim(),
                        rs.getLong("balance_minor")))
                .list();
    }
}
