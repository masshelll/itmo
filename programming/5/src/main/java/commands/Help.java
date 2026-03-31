package commands;
import managers.CommandManager;
import managers.PrintManager;

public class Help extends AbstractCommand{
    private final CommandManager commandManager;

    public Help(CommandManager commandManager, PrintManager printer) {
        super("help", "Вывести справку по доступным командам", printer);
        this.commandManager = commandManager;
    }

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
