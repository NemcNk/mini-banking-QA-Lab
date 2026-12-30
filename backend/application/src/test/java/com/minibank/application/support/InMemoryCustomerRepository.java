package com.minibank.application.support;

import com.minibank.application.port.CustomerRepository;
import com.minibank.domain.customer.Customer;
import com.minibank.domain.customer.PhoneNumber;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Customers kept in memory, for fast tests of the use cases. The "lock" of the real repository is not needed here
 * because the tests run in one thread.
 */
public class InMemoryCustomerRepository implements CustomerRepository {

    /** Customers by identifier. */
    private final Map<UUID, Customer> byId = new HashMap<>();

    /**
     * Adds a customer.
     *
     * @param customer the customer to store
     */
    public void add(Customer customer) {
        byId.put(customer.id(), customer);
    }

    /**
     * Reads the stored state of a customer.
     *
     * @param id the identifier
     * @return the customer
     */
    public Customer get(UUID id) {
        return byId.get(id);
    }

    /** {@inheritDoc} Looks the customer up by the phone number. */
    @Override
    public Optional<Customer> findByPhoneForUpdate(PhoneNumber phone) {
        return byId.values().stream().filter(c -> c.phone().equals(phone)).findFirst();
    }

    /** {@inheritDoc} Looks the customer up by the identifier. */
    @Override
    public Optional<Customer> findByIdForUpdate(UUID id) {
        return Optional.ofNullable(byId.get(id));
    }

    /** {@inheritDoc} Replaces the stored customer. */
    @Override
    public void saveLoginState(Customer customer) {
        byId.put(customer.id(), customer);
    }
}
