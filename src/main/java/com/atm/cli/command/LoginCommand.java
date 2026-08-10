package com.atm.cli.command;

import com.atm.cli.Command;
import com.atm.domain.Customer;
import com.atm.domain.Debt;
import com.atm.service.ATMService;

import java.util.List;

public class LoginCommand implements Command {

    private final ATMService atmService;

    public LoginCommand(ATMService atmService) {
        this.atmService = atmService;
    }

    @Override
    public String name() {
        return "login";
    }

    @Override
    public void execute(String[] arguments) {

        if (arguments.length != 1) {
            throw new IllegalArgumentException(
                    "Usage: login [name]"
            );
        }

        Customer customer =
                atmService.login(arguments[0]);

        System.out.println(
                "Hello, " + customer.getName() + "!"
        );

        System.out.println(
                "Your balance is $"
                        + customer.getAccount().getBalance()
        );
        List<Debt> debtsOwed =
                atmService.getDebtsOwedByCurrentCustomer();

        for (Debt debt : debtsOwed) {
            System.out.println(
                    "Owed $" + debt.getAmount()
                            + " to " + debt.getCreditor().getName()
            );
        }

        List<Debt> debtsDue =
                atmService.getDebtsOwedToCurrentCustomer();

        for (Debt debt : debtsDue) {
            System.out.println(
                    "Owed $" + debt.getAmount()
                            + " from " + debt.getDebtor().getName()
            );
        }
    }
}