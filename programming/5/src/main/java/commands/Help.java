package commands;
import managers.CommandManager;
public class Help extends AbstractCommand{
    private final CommandManager commandManager;

    public Help(CommandManager commandManager) {
        super("help", "Вывести справку по доступным командам");
        this.commandManager = commandManager;
    }

    @Override
    public boolean execute(String argument) {
        System.out.println("Доступные команды:");
        for (Command command : commandManager.getCommands().values()) {
            AbstractCommand abstractCommand = (AbstractCommand) command;
            System.out.printf("%-35s : %s%n", abstractCommand.getName(), abstractCommand.getDescription());
        }
        return true;
    }
}
