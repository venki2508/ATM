package com.atm.cli;

public class CommandParser {

    public ParsedCommand parse(String input) {

        String[] tokens =
                input.trim().split("\\s+");

        if (tokens.length == 0 ||
                tokens[0].isBlank()) {
            throw new IllegalArgumentException(
                    "Command cannot be empty"
            );
        }

        String commandName =
                tokens[0].toLowerCase();

        String[] arguments =
                new String[tokens.length - 1];

        System.arraycopy(
                tokens,
                1,
                arguments,
                0,
                arguments.length
        );

        return new ParsedCommand(
                commandName,
                arguments
        );
    }

    public record ParsedCommand(
            String commandName,
            String[] arguments
    ) {
    }
}