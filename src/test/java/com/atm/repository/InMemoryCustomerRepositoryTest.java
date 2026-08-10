package com.atm.repository;

import com.atm.domain.Customer;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryCustomerRepositoryTest {

    private final CustomerRepository repository =
            new InMemoryCustomerRepository();

    @Test
    void shouldSaveAndFindCustomer() {
        Customer customer = new Customer("Alice");

        repository.save(customer);

        Optional<Customer> result =
                repository.findByName("Alice");

        assertTrue(result.isPresent());
        assertEquals("Alice", result.get().getName());
    }

    @Test
    void shouldFindCustomerIgnoringCase() {
        Customer customer = new Customer("Alice");

        repository.save(customer);

        Optional<Customer> result =
                repository.findByName("alice");

        assertTrue(result.isPresent());
        assertSame(customer, result.get());
    }

    @Test
    void shouldReturnEmptyWhenCustomerDoesNotExist() {
        Optional<Customer> result =
                repository.findByName("Alice");

        assertTrue(result.isEmpty());
    }
}