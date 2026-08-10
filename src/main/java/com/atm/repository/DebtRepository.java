package com.atm.repository;

import com.atm.domain.Customer;
import com.atm.domain.Debt;

import java.util.List;
import java.util.Optional;

public interface DebtRepository {
    Debt save(Debt debt);

    Optional<Debt> findByDebtorAndCreditor(Customer debtor, Customer creditor);

    List<Debt> findByDebtor(Customer debtor);

    List<Debt> findByCreditor(Customer creditor);

    void delete(Debt debt);

}
