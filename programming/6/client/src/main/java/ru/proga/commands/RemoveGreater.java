package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Route;
public class RemoveGreater extends ClientCommand {
    public RemoveGreater(ConsoleManager consoleManager, PrintManager printer) {
        super("remove_greater", "Удалить из коллекции все элементы, превышающие заданный", consoleManager, printer);
    }

    @Override
    public Request execute(String argument) {
        printer.println("Введите характеристики маршрута для сравнения:");
        Route referenceRoute = consoleManager.askRoute();
        return new Request(getName(), null, referenceRoute);
    }
}
