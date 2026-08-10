package com.atm.repository;

import com.atm.domain.Customer;

import java.util.Optional;

public interface CustomerRepository {

    Optional<Customer> findByName(String name);
    Customer save(Customer customer);
}
