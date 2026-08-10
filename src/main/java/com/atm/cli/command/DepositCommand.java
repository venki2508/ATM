package com.atm.cli.command;

import com.atm.cli.Command;
import com.atm.service.ATMService;

import java.math.BigDecimal;

public class DepositCommand implements Command {

    private final ATMService atmService;

    public DepositCommand(ATMService atmService) {
        this.atmService = atmService;
    }

    @Override
    public String name() {
        return "deposit";
    }

    @Override
    public void execute(String[] arguments) {

        if (arguments.length != 1) {
            throw new IllegalArgumentException(
                    "Usage: deposit [amount]"
            );
        }

        BigDecimal amount =
                new BigDecimal(arguments[0]);

        BigDecimal balance =
                atmService.deposit(amount);

        System.out.println(
                "Your balance is $" + balance
        );
    }
}