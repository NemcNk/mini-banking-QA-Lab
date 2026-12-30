package com.minibank.domain.account;

import java.util.UUID;

/**
 * An account of a customer with its balance (REQ-008). The balance is an integer of minor units (REQ-009); for
 * the tenge the minor unit is the tiyn.
 *
 * @param id            identifier of the account
 * @param customerId    the owner
 * @param accountNumber the full account number; shown to clients only in the masked form
 * @param currency      the currency code of three capital letters
 * @param balanceMinor  the balance in minor units
 */
public record Account(UUID id, UUID customerId, String accountNumber, String currency, long balanceMinor) {

    /** How many trailing characters of the number stay visible. */
    private static final int VISIBLE = 4;

    /**
     * Returns the number with everything hidden except the last four characters (REQ-008 AC-2).
     *
     * @return the masked number, for example {@code ************0001}
     */
    public String maskedNumber() {
        int hidden = Math.max(0, accountNumber.length() - VISIBLE);
        return "*".repeat(hidden) + accountNumber.substring(hidden);
    }
}
