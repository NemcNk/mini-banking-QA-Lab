package com.minibank.api.web;

import com.minibank.application.account.AccountService;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The endpoints of accounts (REQ-008).
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    /** One account in the response. The full number is never shown (REQ-008 AC-2).
     *
     * @param id           the identifier of the account
     * @param maskedNumber the number with only the last four characters visible
     * @param currency     the currency code
     * @param balanceMinor the balance in minor units
     */
    public record AccountResponse(UUID id, String maskedNumber, String currency, long balanceMinor) {
    }

    /** The accounts use case. */
    private final AccountService accountService;

    /**
     * Creates the controller.
     *
     * @param accountService the accounts use case
     */
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * Returns the accounts of the signed-in customer with their balances.
     *
     * @param customerId the customer from the token
     * @return the accounts; an empty list if there are none
     */
    @GetMapping
    public List<AccountResponse> list(@RequestAttribute(AuthInterceptor.CUSTOMER_ID) UUID customerId) {
        return accountService.listAccounts(customerId).stream()
                .map(a -> new AccountResponse(a.id(), a.maskedNumber(), a.currency(), a.balanceMinor()))
                .toList();
    }
}
