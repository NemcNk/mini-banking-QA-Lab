package com.minibank.application.port;

import com.minibank.domain.customer.Customer;
import com.minibank.domain.customer.PhoneNumber;
import java.util.Optional;
import java.util.UUID;

/**
 * Storage of customers as far as sign-in is concerned. The methods that end with {@code ForUpdate} lock the row
 * until the end of the surrounding unit of work, so that concurrent attempts for one customer are evaluated one
 * after another (REQ-006 AC-5).
 */
public interface CustomerRepository {

    /**
     * Finds a customer by the phone number and locks the customer.
     *
     * @param phone the phone number
     * @return the customer, or empty if the phone number is unknown
     */
    Optional<Customer> findByPhoneForUpdate(PhoneNumber phone);

    /**
     * Finds a customer by the identifier and locks the customer.
     *
     * @param id the identifier of the customer
     * @return the customer, or empty if the identifier is unknown
     */
    Optional<Customer> findByIdForUpdate(UUID id);

    /**
     * Saves the sign-in state of a customer: the failed attempts counter and the lock.
     *
     * @param customer the customer with the new state
     */
    void saveLoginState(Customer customer);
}
