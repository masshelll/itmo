package ru.proga.commands;
import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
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

    @Override
    public Response execute(Request request) {
        StringBuilder serverCommandsBuilder = new StringBuilder();
        for (AbstractCommand command : commandManager.getCommands().values()) {
            if (command.excludeFromHelp()) {
                continue;
            }
            serverCommandsBuilder.append(System.lineSeparator())
                    .append(command.getName())
                    .append(" : ")
                    .append(command.getDescription());
        }

        String serverCommands = serverCommandsBuilder.toString().trim();
        String msg = "Список команд сервера: \n" + serverCommands +
                "\nСписок команд клиента: \n" +
                "exit : завершить работу\n" +
                "execute_script : выполнить скрипт";
        return new Response(msg);
    }
}
