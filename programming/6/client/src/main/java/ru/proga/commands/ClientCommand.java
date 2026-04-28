package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.PrintManager;

import java.util.Scanner;

public abstract class ClientCommand {
    private final String name;
    private final String description;
    protected final ConsoleManager consoleManager;
    protected final PrintManager printer;

    protected ClientCommand(String name, String description, ConsoleManager consoleManager, PrintManager printer) {
        this.name = name;
        this.description = description;
        this.consoleManager = consoleManager;
        this.printer = printer;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public abstract Request execute(String argument);
}
