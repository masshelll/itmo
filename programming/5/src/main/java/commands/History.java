package commands;

import managers.CommandManager;

import java.util.List;

public class History extends AbstractCommand{
    private final CommandManager commandManager;
    public History(CommandManager commandManager) {
        super("history", "Вывести последние 15 команд (без аргументов)");
        this.commandManager = commandManager;
    }

    @Override
    public boolean execute(String argument) {
        List<String> history = commandManager.getCommandHistory();

        if (history.isEmpty()) {
            System.out.println("История команд пуста. Вы еще ничего не вводили.");
            return true;
        }

        System.out.println("Последние использованные команды:");

        for (int i = 0; i < history.size(); i++) {
            System.out.println((i + 1) + ". " + history.get(i));
        }

        return true;
    }
}
