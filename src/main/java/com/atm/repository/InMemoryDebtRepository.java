package com.atm.repository;

import com.atm.domain.Customer;
import com.atm.domain.Debt;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InMemoryDebtRepository implements DebtRepository {

    private final List<Debt> debts = new ArrayList<>();

    @Override
    public Debt save(Debt debt) {
        if (!debts.contains(debt)) {
            debts.add(debt);
        }

        return debt;
    }

    @Override
    public Optional<Debt> findByDebtorAndCreditor(
            Customer debtor,
            Customer creditor) {

        return debts.stream()
                .filter(debt ->
                        debt.getDebtor().equals(debtor)
                                && debt.getCreditor().equals(creditor))
                .findFirst();
    }

    @Override
    public List<Debt> findByDebtor(Customer debtor) {
        return debts.stream()
                .filter(debt -> debt.getDebtor().equals(debtor))
                .toList();
    }

    @Override
    public List<Debt> findByCreditor(Customer creditor) {
        return debts.stream()
                .filter(debt -> debt.getCreditor().equals(creditor))
                .toList();
    }

    @Override
    public void delete(Debt debt) {
        debts.remove(debt);
    }
}