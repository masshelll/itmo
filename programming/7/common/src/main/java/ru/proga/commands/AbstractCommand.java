package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.PrintManager;

/**
 * Абстрактный класс для всех команд приложения.
 * Предоставляет базовую реализацию интерфейса Command.
 */
public abstract class AbstractCommand implements Command{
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

    /**
     * Если {@code true}, команда не включается в вывод справки {@code help}.
     */
    public boolean excludeFromHelp() {
        return false;
    }

    public void setPrinter(PrintManager printer) {
        this.printer = printer;
    }
}
