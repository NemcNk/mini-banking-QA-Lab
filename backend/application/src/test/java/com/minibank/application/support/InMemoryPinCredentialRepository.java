package com.minibank.application.support;

import com.minibank.application.port.PinCredentialRepository;
import com.minibank.domain.auth.PinCredential;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * PIN credentials kept in memory, for fast tests of the use cases.
 */
public class InMemoryPinCredentialRepository implements PinCredentialRepository {

    /** Credentials by customer. */
    private final Map<UUID, PinCredential> byCustomer = new HashMap<>();

    /**
     * Reads the stored credential.
     *
     * @param customerId the customer
     * @return the credential, or {@code null}
     */
    public PinCredential get(UUID customerId) {
        return byCustomer.get(customerId);
    }

    /** {@inheritDoc} Looks the credential up. */
    @Override
    public boolean exists(UUID customerId) {
        return byCustomer.containsKey(customerId);
    }

    /** {@inheritDoc} Looks the credential up. */
    @Override
    public Optional<PinCredential> findForUpdate(UUID customerId) {
        return Optional.ofNullable(byCustomer.get(customerId));
    }

    /** {@inheritDoc} Stores the credential. */
    @Override
    public void insert(PinCredential credential) {
        byCustomer.put(credential.customerId(), credential);
    }

    /** {@inheritDoc} Replaces the stored credential. */
    @Override
    public void updateState(PinCredential credential) {
        byCustomer.put(credential.customerId(), credential);
    }
}
