package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.CommandManager;
import ru.proga.managers.PrintManager;

import java.util.List;

/**
 * Команда вывода истории команд.
 * Показывает последние 15 выполненных команд.
 */
public class History extends AbstractCommand{
    private final CommandManager commandManager;
    public History(CommandManager commandManager, PrintManager printer) {
        super("history", "Вывести последние 15 команд (без аргументов)", printer);
        this.commandManager = commandManager;
    }

    @Override
    public Response execute(Request request) {
        List<String> history = commandManager.getCommandHistory();
        if (history.isEmpty()) {
            return new Response("История команд пуста.");
        }

        StringBuilder builder = new StringBuilder("Последние использованные команды:");
        for (int i = 0; i < history.size(); i++) {
            builder.append(System.lineSeparator()).append(i + 1).append(". ").append(history.get(i));
        }
        return new Response(builder.toString());
    }
}
