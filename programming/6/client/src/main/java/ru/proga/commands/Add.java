package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Route;
public class Add extends ClientCommand {
    public Add(ConsoleManager consoleManager, PrintManager printer) {
        super("add", "Добавить новый элемент в коллекцию", consoleManager, printer);
    }

    @Override
    public Request execute(String argument) {
        Route route = consoleManager.askRoute();
        return new Request(getName(), null, route);
    }
}
