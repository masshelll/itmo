package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Route;

public class Update extends ClientCommand {
    public Update(ConsoleManager consoleManager, PrintManager printer) {
        super("update", "Обновить элемент коллекции по id", consoleManager, printer);
    }

    @Override
    public Request execute(String argument) {
        if (argument == null || argument.trim().isEmpty()) {
            printer.println("Ошибка: укажите id. Пример: update 5");
            return null;
        }
        try {
            long id = Long.parseLong(argument.trim());
            Route route = consoleManager.askRoute();
            return new Request(getName(), String.valueOf(id), route);
        } catch (NumberFormatException e) {
            printer.println("Ошибка: id должен быть числом.");
            return null;
        }
    }
}
