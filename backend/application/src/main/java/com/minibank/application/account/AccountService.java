package com.minibank.application.account;

import com.minibank.application.port.AccountRepository;
import com.minibank.domain.account.Account;
import java.util.List;
import java.util.UUID;

/**
 * Reading of the accounts of a customer (REQ-008).
 */
public class AccountService {

    /** Accounts. */
    private final AccountRepository accounts;

    /**
     * Creates the service.
     *
     * @param accounts accounts
     */
    public AccountService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    /**
     * Returns the accounts of the signed-in customer with their balances. The balance includes completed transfers
     * only (REQ-008 AC-3), because the stored balance changes only when a transfer is completed (ADR-004).
     *
     * @param customerId the signed-in customer
     * @return the accounts of this customer only; empty if there are none (REQ-008 AC-4)
     */
    public List<Account> listAccounts(UUID customerId) {
        return accounts.findCustomerAccounts(customerId);
    }
}
