package com.atm.cli;

public interface Command {

    String name();

    void execute(String[] arguments);
}