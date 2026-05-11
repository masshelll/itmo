package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.PrintManager;

/**
 * Команда клиента, делегирующая сборку запроса переданной функции.
 */
public class DelegatingClientCommand extends ClientCommand {
    private final ClientRequestBuilder builder;

    public DelegatingClientCommand(
            String name,
            String description,
            ConsoleManager consoleManager,
            PrintManager printer,
            ClientRequestBuilder builder
    ) {
        super(name, description, consoleManager, printer);
        this.builder = builder;
    }

    @Override
    public Request execute(String argument) {
        return builder.build(argument, consoleManager, printer);
    }
}
