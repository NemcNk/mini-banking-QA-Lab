package com.minibank.application.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.minibank.application.support.InMemoryAccountRepository;
import com.minibank.domain.account.Account;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** REQ-007 and REQ-008: a customer sees only their own accounts. */
class AccountServiceTest {

    /** The signed-in customer. */
    private final UUID me = UUID.randomUUID();

    /** Another customer. */
    private final UUID other = UUID.randomUUID();

    /** The service under test. */
    private AccountService service;

    /** Creates a service with two accounts of one customer and one of another. */
    @BeforeEach
    void setUp() {
        InMemoryAccountRepository accounts = new InMemoryAccountRepository();
        accounts.add(new Account(UUID.randomUUID(), me, "4000000000000001", "KZT", 1_000_000L));
        accounts.add(new Account(UUID.randomUUID(), other, "4000000000000002", "KZT", 5L));
        service = new AccountService(accounts);
    }

    /** REQ-008 AC-1, REQ-007: only the accounts of the signed-in customer are returned. */
    @Test
    void onlyOwnAccountsAreReturned() {
        List<Account> result = service.listAccounts(me);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).customerId()).isEqualTo(me);
        assertThat(result.get(0).balanceMinor()).isEqualTo(1_000_000L);
    }

    /** REQ-008 AC-4: a customer without accounts gets an empty list. */
    @Test
    void aCustomerWithoutAccountsGetsAnEmptyList() {
        assertThat(service.listAccounts(UUID.randomUUID())).isEmpty();
    }
}
