package com.atm.cli.command;

import com.atm.cli.Command;
import com.atm.domain.Customer;
import com.atm.service.ATMService;

import java.math.BigDecimal;

public class TransferCommand implements Command {

    private final ATMService atmService;

    public TransferCommand(ATMService atmService) {
        this.atmService = atmService;
    }

    @Override
    public String name() {
        return "transfer";
    }

    @Override
    public void execute(String[] arguments) {

        if (arguments.length != 2) {
            throw new IllegalArgumentException(
                    "Usage: transfer [target] [amount]"
            );
        }

        String target = arguments[0];

        BigDecimal amount =
                new BigDecimal(arguments[1]);

        BigDecimal balance =
                atmService.transfer(target, amount);

        System.out.println(
                "Transferred $" + amount
                        + " to " + target
        );

        System.out.println(
                "Your balance is $" + balance
        );
    }
}