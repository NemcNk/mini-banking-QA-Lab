package com.minibank.application.port;

import com.minibank.domain.auth.PinCredential;
import java.util.Optional;
import java.util.UUID;

/**
 * Storage of the PIN credentials of customers.
 */
public interface PinCredentialRepository {

    /**
     * Tells whether a customer has a PIN.
     *
     * @param customerId the customer
     * @return {@code true} if a PIN is set
     */
    boolean exists(UUID customerId);

    /**
     * Finds the PIN credential of a customer and locks it until the end of the surrounding unit of work.
     *
     * @param customerId the customer
     * @return the credential, or empty if no PIN is set
     */
    Optional<PinCredential> findForUpdate(UUID customerId);

    /**
     * Stores a new PIN credential.
     *
     * @param credential the credential to store
     */
    void insert(PinCredential credential);

    /**
     * Saves the lock state of an existing PIN credential: the wrong entries counter and the lock.
     *
     * @param credential the credential with the new state
     */
    void updateState(PinCredential credential);
}
