package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.PrintManager;

/**
 * Сборка {@link Request} на клиенте (без серверной логики).
 */
@FunctionalInterface
public interface ClientRequestBuilder {
    Request build(String argument, ConsoleManager consoleManager, PrintManager printer);
}
