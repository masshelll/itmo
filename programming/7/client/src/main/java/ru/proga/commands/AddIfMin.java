package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Route;
public class AddIfMin extends ClientCommand {
    public AddIfMin(ConsoleManager consoleManager, PrintManager printer) {
        super("add_if_min", "Добавить новый элемент, если он минимальный", consoleManager, printer);
    }

    @Override
    public Request execute(String argument) {
        Route route = consoleManager.askRoute();
        return new Request(getName(), null, route);
    }
}
