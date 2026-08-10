package com.atm.repository;

import com.atm.domain.Customer;
import com.atm.domain.Debt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryDebtRepositoryTest {

    private DebtRepository repository;

    private Customer alice;
    private Customer bob;
    private Customer charlie;

    @BeforeEach
    void setUp() {
        repository = new InMemoryDebtRepository();

        alice = new Customer("Alice");
        bob = new Customer("Bob");
        charlie = new Customer("Charlie");
    }

    @Test
    void shouldSaveAndFindDebtBetweenCustomers() {

        Debt debt = new Debt(
                bob,
                alice,
                new BigDecimal("70")
        );

        repository.save(debt);

        var result =
                repository.findByDebtorAndCreditor(bob, alice);

        assertTrue(result.isPresent());
        assertSame(debt, result.get());
    }

    @Test
    void shouldFindAllDebtsForDebtor() {

        Debt aliceDebt =
                new Debt(bob, alice, new BigDecimal("70"));

        Debt charlieDebt =
                new Debt(bob, charlie, new BigDecimal("50"));

        repository.save(aliceDebt);
        repository.save(charlieDebt);

        List<Debt> debts =
                repository.findByDebtor(bob);

        assertEquals(2, debts.size());
    }

    @Test
    void shouldFindAllDebtsForCreditor() {

        Debt bobDebt =
                new Debt(bob, alice, new BigDecimal("70"));

        Debt charlieDebt =
                new Debt(charlie, alice, new BigDecimal("50"));

        repository.save(bobDebt);
        repository.save(charlieDebt);

        List<Debt> debts =
                repository.findByCreditor(alice);

        assertEquals(2, debts.size());
    }

    @Test
    void shouldDeleteDebt() {

        Debt debt =
                new Debt(bob, alice, new BigDecimal("70"));

        repository.save(debt);

        repository.delete(debt);

        assertTrue(
                repository.findByDebtorAndCreditor(bob, alice)
                        .isEmpty()
        );
    }
    @Test
    void shouldNotStoreDuplicateDebtForSameDebtorAndCreditor() {

        Debt first =
                new Debt(
                        bob,
                        alice,
                        new BigDecimal("70")
                );

        Debt second =
                new Debt(
                        bob,
                        alice,
                        new BigDecimal("20")
                );

        repository.save(first);
        repository.save(second);

        assertEquals(
                1,
                repository.findByDebtor(bob).size()
        );
    }
}