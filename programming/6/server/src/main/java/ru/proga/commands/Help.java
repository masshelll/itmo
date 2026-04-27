package ru.proga.commands;
import ru.proga.managers.CommandManager;
import ru.proga.managers.PrintManager;

/**
 * Команда вывода справки по доступным командам.
 * Показывает список всех зарегистрированных команд с их описаниями.
 */
public class Help extends AbstractCommand{
    private final CommandManager commandManager;

    public Help(CommandManager commandManager, PrintManager printer) {
        super("help", "Вывести справку по доступным командам", printer);
        this.commandManager = commandManager;
    }

    /**
     * Выводит справку по всем доступным командам.
     * @param argument аргумент команды
     * @return true
     */
    @Override
    public boolean execute(String argument) {
        printer.println("Доступные команды:");
        for (Command command : commandManager.getCommands().values()) {
            AbstractCommand abstractCommand = (AbstractCommand) command;
            System.out.printf("%-35s : %s%n", abstractCommand.getName(), abstractCommand.getDescription());
        }
        return true;
    }
}
