package ru.proga.managers;

import ru.proga.commands.AbstractCommand;
import ru.proga.commands.Add;
import ru.proga.commands.Command;
import ru.proga.commands.Show;
import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.utility.Route;

import java.util.*;

/**
 * Менеджер команд приложения.
 * Управляет регистрацией, выполнением и историей команд.
 * Также отслеживает рекурсивные вызовы скриптов для предотвращения бесконечных циклов.
 */
public class CommandManager {
    private final Map<String, AbstractCommand> commands = new HashMap<>();

    private final List<String> commandHistory = new ArrayList<>();

    private final Stack<String> scriptStack = new Stack<>();
    private PrintManager printer;

    public CommandManager(PrintManager printer) {
        this.printer = printer;
    }

    /**
     * Регистрирует новую команду в системе.
     * @param command объект команды
     */
    public void register(AbstractCommand command) {
        commands.put(command.getName(), command);
    }
    /**
     * Выполняет команду с указанным именем и аргументом.
     * Добавляет команду в историю и выполняет ее.
     * @param name имя команды
     * @param argument аргумент команды
     * @return true если команда выполнена успешно, иначе false
     */
    public boolean execute(String name, String argument) {
        Command command = commands.get(name);
        if (command == null) {
            printer.println("Команда " + name + " не найдена");
            return false;
        }

        commandHistory.add(name);

        if (commandHistory.size() > 15) {
            commandHistory.remove(0);
        }

        return command.execute(argument);
    }

    public Map<String, AbstractCommand> getCommands() {
        return commands;
    }

    public Response executeRequest(Request request) {
        if (request == null || request.getCommandName() == null || request.getCommandName().isBlank()) {
            return new Response("Ошибка: пустой запрос или имя команды.", null);
        }

        String commandName = request.getCommandName().trim().toLowerCase();
        AbstractCommand command = commands.get(commandName);
        if (command == null) {
            return new Response("Команда " + commandName + " не найдена.", null);
        }

        if ("add".equals(commandName) && command instanceof Add addCommand) {
            Route route = request.getObject();
            addCommand.setPendingRoute(route);
        }

        String argument = request.getArgument() == null ? "" : request.getArgument();
        boolean success = execute(commandName, argument);
        if (!success) {
            return new Response("Команда " + commandName + " завершилась с ошибкой.", null);
        }

        if ("show".equals(commandName) && command instanceof Show showCommand) {
            return new Response(showCommand.getLastResult(), null);
        }
        if ("add".equals(commandName)) {
            return new Response("Команда add выполнена. Маршрут добавлен.", null);
        }
        return new Response("Команда " + commandName + " выполнена.", null);
    }

    public List<String> getCommandHistory() {
        return commandHistory;
    }

    public void addToScriptStack(String scriptName) {
        scriptStack.push(scriptName);
    }

    public void removeFromScriptStack() {
        scriptStack.pop();
    }

    public boolean isScriptInStack(String scriptName) {
        return scriptStack.contains(scriptName);
    }

}
