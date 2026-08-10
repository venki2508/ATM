package com.atm.cli.command;

import com.atm.cli.Command;
import com.atm.service.ATMService;

import java.math.BigDecimal;

public class WithdrawCommand implements Command {

    private final ATMService atmService;

    public WithdrawCommand(ATMService atmService) {
        this.atmService = atmService;
    }

    @Override
    public String name() {
        return "withdraw";
    }

    @Override
    public void execute(String[] arguments) {

        if (arguments.length != 1) {
            throw new IllegalArgumentException(
                    "Usage: withdraw [amount]"
            );
        }

        BigDecimal amount =
                new BigDecimal(arguments[0]);

        BigDecimal balance =
                atmService.withdraw(amount);

        System.out.println(
                "Your balance is $" + balance
        );
    }
}