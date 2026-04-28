package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.PrintManager;

/**
 * Абстрактный класс для всех команд приложения.
 * Предоставляет базовую реализацию интерфейса Command.
 */
public abstract class AbstractCommand implements Command{
    private static final long serialVersionUID = 1L;
    final String name;
    final String description;
    protected PrintManager printer;

    AbstractCommand(String name, String description, PrintManager printer) {
        this.name = name;
        this.description = description;
        this.printer = printer;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void setPrinter(PrintManager printer) {
        this.printer = printer;
    }

    public abstract boolean execute(String argument);

    @Override
    public Response execute(Request request) {
        String argument = request != null && request.getArgument() != null ? request.getArgument() : "";
        boolean success = execute(argument);
        if (success) {
            return new Response("Команда " + name + " выполнена.");
        }
        return new Response("Команда " + name + " завершилась с ошибкой.");
    }
}
