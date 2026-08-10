package com.atm.service;

import com.atm.domain.Customer;
import com.atm.domain.Debt;
import com.atm.exception.CustomerNotFoundException;
import com.atm.exception.InsufficientBalanceException;
import com.atm.exception.InvalidAmountException;
import com.atm.exception.InvalidTransferException;
import com.atm.repository.CustomerRepository;
import com.atm.repository.DebtRepository;
import com.atm.repository.InMemoryCustomerRepository;
import com.atm.repository.InMemoryDebtRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ATMServiceImplTest {

    private ATMService atmService;
    private CustomerRepository customerRepository;
    private DebtRepository debtRepository;

    @BeforeEach
    void setUp() {
         customerRepository =
                new InMemoryCustomerRepository();

         debtRepository =
                new InMemoryDebtRepository();

        atmService = new ATMServiceImpl(
                customerRepository,
                debtRepository
        );
    }

    @Test
    void shouldCreateCustomerWhenLoggingInForFirstTime() {

        Customer customer = atmService.login("Alice");

        assertNotNull(customer);
        assertEquals("Alice", customer.getName());
        assertEquals(
                0,
                customer.getAccount()
                        .getBalance()
                        .compareTo(java.math.BigDecimal.ZERO)
        );
    }
    @Test
    void shouldDepositMoneyIntoAccount() {

        atmService.login("Alice");

        BigDecimal balance =
                atmService.deposit(new BigDecimal("100"));

        assertEquals(
                0,
                balance.compareTo(new BigDecimal("100"))
        );
    }
    @Test
    void shouldRepayOutstandingDebtBeforeAddingToBalance() {

        Customer bob = new Customer("Bob");
        Customer alice = new Customer("Alice");

        customerRepository.save(bob);
        customerRepository.save(alice);

        Debt debt =
                new Debt(
                        bob,
                        alice,
                        new BigDecimal("70")
                );

        debtRepository.save(debt);

        atmService.login("Bob");

        BigDecimal balance =
                atmService.deposit(new BigDecimal("30"));

        assertEquals(
                0,
                balance.compareTo(BigDecimal.ZERO)
        );

        assertEquals(
                0,
                debt.getAmount()
                        .compareTo(new BigDecimal("40"))
        );

        assertEquals(
                0,
                alice.getAccount()
                        .getBalance()
                        .compareTo(new BigDecimal("30"))
        );
    }
    @Test
    void shouldReturnExistingCustomerWhenLoggingInAgain() {

        Customer firstLogin = atmService.login("Alice");

        atmService.logout();

        Customer secondLogin = atmService.login("Alice");

        assertSame(firstLogin, secondLogin);
    }

    @Test
    void shouldNotAllowLoginWhenAlreadyLoggedIn() {

        atmService.login("Alice");

        assertThrows(
                RuntimeException.class,
                () -> atmService.login("Bob")
        );
    }

    @Test
    void shouldLogoutCurrentCustomer() {

        atmService.login("Alice");

        atmService.logout();

        assertNull(atmService.getCurrentCustomer());
    }
    @Test
    void shouldWithdrawMoneyFromAccount() {

        atmService.login("Alice");

        atmService.deposit(new BigDecimal("100"));

        BigDecimal balance =
                atmService.withdraw(new BigDecimal("40"));

        assertEquals(
                0,
                balance.compareTo(new BigDecimal("60"))
        );
    }
    @Test
    void shouldRejectWithdrawalWhenBalanceIsInsufficient() {

        atmService.login("Alice");

        atmService.deposit(new BigDecimal("30"));

        assertThrows(
                InsufficientBalanceException.class,
                () -> atmService.withdraw(
                        new BigDecimal("50")
                )
        );

        assertEquals(
                0,
                atmService.getCurrentCustomer()
                        .getAccount()
                        .getBalance()
                        .compareTo(new BigDecimal("30"))
        );
    }
    @Test
    void shouldRejectZeroWithdrawal() {

        atmService.login("Alice");

        assertThrows(
                InvalidAmountException.class,
                () -> atmService.withdraw(BigDecimal.ZERO)
        );
    }
    @Test
    void shouldRejectNegativeWithdrawal() {

        atmService.login("Alice");

        assertThrows(
                InvalidAmountException.class,
                () -> atmService.withdraw(
                        new BigDecimal("-10")
                )
        );
    }
    @Test
    void shouldRejectWithdrawalWhenNoCustomerIsLoggedIn() {

        assertThrows(
                IllegalStateException.class,
                () -> atmService.withdraw(
                        new BigDecimal("10")
                )
        );
    }
    @Test
    void shouldTransferMoneyWhenBalanceIsSufficient() {

        atmService.login("Bob");

        atmService.deposit(new BigDecimal("100"));

        atmService.logout();

        atmService.login("Alice");

        atmService.logout();

        atmService.login("Bob");

        BigDecimal balance =
                atmService.transfer(
                        "Alice",
                        new BigDecimal("40")
                );

        assertEquals(
                0,
                balance.compareTo(new BigDecimal("60"))
        );

        Customer alice =
                customerRepository
                        .findByName("Alice")
                        .orElseThrow();

        assertEquals(
                0,
                alice.getAccount()
                        .getBalance()
                        .compareTo(new BigDecimal("40"))
        );
    }
    @Test
    void shouldCreateDebtWhenTransferExceedsBalance() {

        atmService.login("Bob");

        atmService.deposit(new BigDecimal("30"));

        atmService.logout();

        atmService.login("Alice");

        atmService.logout();

        atmService.login("Bob");

        BigDecimal balance =
                atmService.transfer(
                        "Alice",
                        new BigDecimal("100")
                );

        assertEquals(
                0,
                balance.compareTo(BigDecimal.ZERO)
        );

        Customer alice =
                customerRepository
                        .findByName("Alice")
                        .orElseThrow();

        assertEquals(
                0,
                alice.getAccount()
                        .getBalance()
                        .compareTo(new BigDecimal("30"))
        );

        Debt debt =
                debtRepository
                        .findByDebtorAndCreditor(
                                customerRepository
                                        .findByName("Bob")
                                        .orElseThrow(),
                                alice
                        )
                        .orElseThrow();

        assertEquals(
                0,
                debt.getAmount()
                        .compareTo(new BigDecimal("70"))
        );
    }
    @Test
    void shouldIncreaseExistingDebtInsteadOfCreatingNewDebt() {

        Customer bob = new Customer("Bob");
        Customer alice = new Customer("Alice");

        customerRepository.save(bob);
        customerRepository.save(alice);

        Debt existingDebt =
                new Debt(
                        bob,
                        alice,
                        new BigDecimal("70")
                );

        debtRepository.save(existingDebt);

        atmService.login("Bob");

        atmService.transfer(
                "Alice",
                new BigDecimal("20")
        );

        Debt updatedDebt =
                debtRepository
                        .findByDebtorAndCreditor(
                                bob,
                                alice
                        )
                        .orElseThrow();

        assertEquals(
                0,
                updatedDebt.getAmount()
                        .compareTo(new BigDecimal("90"))
        );
    }
    @Test
    void shouldRejectTransferToUnknownCustomer() {

        atmService.login("Bob");

        atmService.deposit(new BigDecimal("100"));

        assertThrows(
                CustomerNotFoundException.class,
                () -> atmService.transfer(
                        "Alice",
                        new BigDecimal("50")
                )
        );

        assertEquals(
                0,
                atmService.getCurrentCustomer()
                        .getAccount()
                        .getBalance()
                        .compareTo(new BigDecimal("100"))
        );
    }
    @Test
    void shouldRejectTransferToSelf() {

        atmService.login("Alice");

        atmService.deposit(new BigDecimal("100"));

        assertThrows(
                InvalidTransferException.class,
                () -> atmService.transfer(
                        "Alice",
                        new BigDecimal("50")
                )
        );

        assertEquals(
                0,
                atmService.getCurrentCustomer()
                        .getAccount()
                        .getBalance()
                        .compareTo(new BigDecimal("100"))
        );
    }

}