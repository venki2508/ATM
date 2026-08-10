package com.atm.cli;

import java.util.Scanner;

public class CommandLineInterface {

    private final CommandParser commandParser;
    private final CommandRegistry commandRegistry;

    public CommandLineInterface(
           CommandParser commandParser,
            CommandRegistry commandRegistry) {

        this.commandParser = commandParser;
        this.commandRegistry = commandRegistry;
    }

    public void start() {
        System.out.println("ATM application started.");
        System.out.println("Enter a command:");
        try (Scanner scanner = new Scanner(System.in)) {

            while (scanner.hasNextLine()) {

                String input = scanner.nextLine().trim();

                if (input.isBlank()) {
                    continue;
                }

                execute(input);
            }
        }
    }

    private void execute(String input) {

        try {

            CommandParser.ParsedCommand parsedCommand =
                    commandParser.parse(input);

            Command command =
                    commandRegistry.get(
                            parsedCommand.commandName()
                    );

            if (command == null) {
                System.out.println(
                        "Unknown command: "
                                + parsedCommand.commandName()
                );
                return;
            }

            command.execute(parsedCommand.arguments());

        } catch (RuntimeException e) {

            System.out.println(
                    "Error: " + e.getMessage()
            );
        }
    }
}