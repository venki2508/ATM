package com.atm;

import com.atm.cli.Command;
import com.atm.cli.CommandLineInterface;
import com.atm.cli.CommandParser;
import com.atm.cli.CommandRegistry;
import com.atm.cli.command.DepositCommand;
import com.atm.cli.command.LoginCommand;
import com.atm.cli.command.LogoutCommand;
import com.atm.cli.command.TransferCommand;
import com.atm.cli.command.WithdrawCommand;
import com.atm.repository.CustomerRepository;
import com.atm.repository.DebtRepository;
import com.atm.repository.InMemoryCustomerRepository;
import com.atm.repository.InMemoryDebtRepository;
import com.atm.service.ATMService;
import com.atm.service.ATMServiceImpl;

public class Main {

    public static void main(String[] args) {

        CustomerRepository customerRepository =
                new InMemoryCustomerRepository();

        DebtRepository debtRepository =
                new InMemoryDebtRepository();

        ATMService atmService =
                new ATMServiceImpl(
                        customerRepository,
                        debtRepository
                );

        CommandRegistry commandRegistry =
                new CommandRegistry();

        registerCommands(commandRegistry, atmService);

        CommandParser commandParser =
                new CommandParser();

        CommandLineInterface cli =
                new CommandLineInterface(
                        commandParser,
                        commandRegistry
                );

        cli.start();
    }

    private static void registerCommands(
            CommandRegistry registry,
            ATMService atmService) {

        register(
                registry,
                new LoginCommand(atmService)
        );

        register(
                registry,
                new DepositCommand(atmService)
        );

        register(
                registry,
                new WithdrawCommand(atmService)
        );

        register(
                registry,
                new TransferCommand(atmService)
        );

        register(
                registry,
                new LogoutCommand(atmService)
        );
    }

    private static void register(
            CommandRegistry registry,
            Command command) {

        registry.register(command);
    }
}