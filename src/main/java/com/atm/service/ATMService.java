package com.atm.service;

import com.atm.domain.Customer;
import com.atm.domain.Debt;

import java.math.BigDecimal;
import java.util.List;

public interface ATMService {

    Customer login(String name);

    void logout();

    BigDecimal deposit(BigDecimal amount);

    BigDecimal withdraw(BigDecimal amount);

    BigDecimal transfer(String targetCustomerName, BigDecimal amount);

    Customer getCurrentCustomer();
    List<Debt> getDebtsOwedByCurrentCustomer();

    List<Debt> getDebtsOwedToCurrentCustomer();

}
