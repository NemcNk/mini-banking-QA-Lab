package com.minibank.application.port;

import com.minibank.domain.account.Account;
import java.util.List;
import java.util.UUID;

/**
 * Storage of the accounts of customers.
 */
public interface AccountRepository {

    /**
     * Returns the customer accounts of a customer. Technical accounts are never returned (REQ-033 AC-2).
     *
     * @param customerId the owner
     * @return the accounts, oldest first; empty if the customer has none
     */
    List<Account> findCustomerAccounts(UUID customerId);
}
