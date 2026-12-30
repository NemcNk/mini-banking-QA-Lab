package com.minibank.application.support;

import com.minibank.application.port.AccountRepository;
import com.minibank.domain.account.Account;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Accounts kept in memory, for fast tests of the use cases.
 */
public class InMemoryAccountRepository implements AccountRepository {

    /** All stored accounts. */
    private final List<Account> accounts = new ArrayList<>();

    /**
     * Adds an account.
     *
     * @param account the account to store
     */
    public void add(Account account) {
        accounts.add(account);
    }

    /** {@inheritDoc} Filters the stored accounts by the owner. */
    @Override
    public List<Account> findCustomerAccounts(UUID customerId) {
        return accounts.stream().filter(a -> a.customerId().equals(customerId)).toList();
    }
}
