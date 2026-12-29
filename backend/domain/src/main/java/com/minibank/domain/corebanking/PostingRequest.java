package com.minibank.domain.corebanking;

import com.minibank.domain.money.Money;
import java.util.Objects;
import java.util.UUID;

/**
 * A posting to the core banking system. The transfer id is the external reference, so the same transfer
 * is always recognised as the same posting.
 *
 * @param transferId  identifier of the transfer being posted
 * @param fromAccount number of the account that is debited
 * @param toAccount   number of the account that is credited
 * @param amount      the amount to move, passed on without rounding
 */
public record PostingRequest(UUID transferId, String fromAccount, String toAccount, Money amount) {

    /**
     * Creates a posting request and checks that no field is missing.
     *
     * @throws NullPointerException if any field is {@code null}
     */
    public PostingRequest {
        Objects.requireNonNull(transferId, "transferId");
        Objects.requireNonNull(fromAccount, "fromAccount");
        Objects.requireNonNull(toAccount, "toAccount");
        Objects.requireNonNull(amount, "amount");
    }
}
