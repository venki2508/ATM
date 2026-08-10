package com.atm.repository;

import com.atm.domain.Customer;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryCustomerRepository implements CustomerRepository {

    private final Map<String, Customer> customers=new HashMap<>();

    @Override
    public Optional<Customer> findByName(String name){
        if(name==null||name.isBlank()){
            return Optional.empty();
        }
        return  Optional.ofNullable(customers.get(normalizeName(name)));

    }

    @Override
    public Customer save(Customer customer){
        customers.put(normalizeName(customer.getName()),customer);
        return customer;
    }

    private String normalizeName(String name){
        return name.trim().toLowerCase();
    }
}
