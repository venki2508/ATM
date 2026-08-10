package com.atm.cli.command;

import com.atm.cli.Command;
import com.atm.service.ATMService;

public class LogoutCommand implements Command {

    private final ATMService atmService;

    public LogoutCommand(ATMService atmService) {
        this.atmService = atmService;
    }

    @Override
    public String name() {
        return "logout";
    }

    @Override
    public void execute(String[] arguments) {

        if (arguments.length != 0) {
            throw new IllegalArgumentException(
                    "Usage: logout"
            );
        }

        String customerName =
                atmService.getCurrentCustomer()
                        .getName();

        atmService.logout();

        System.out.println(
                "Goodbye, " + customerName + "!"
        );
    }
}