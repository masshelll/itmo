package commands;

import managers.CommandManager;
import managers.PrintManager;

import java.util.List;

public class History extends AbstractCommand{
    private final CommandManager commandManager;
    public History(CommandManager commandManager, PrintManager printer) {
        super("history", "Вывести последние 15 команд (без аргументов)", printer);
        this.commandManager = commandManager;
    }

    @Override
    public boolean execute(String argument) {
        List<String> history = commandManager.getCommandHistory();

        if (history.isEmpty()) {
            printer.println
("История команд пуста. Вы еще ничего не вводили.");
            return true;
        }

        printer.println
("Последние использованные команды:");

        for (int i = 0; i < history.size(); i++) {
            printer.println
((i + 1) + ". " + history.get(i));
        }

        return true;
    }
}
