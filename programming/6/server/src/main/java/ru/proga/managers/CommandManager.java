package ru.proga.managers;

import ru.proga.commands.AbstractCommand;
import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.utility.Route;

import java.time.LocalDateTime;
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
    private final PrintManager printer;
    private final CollectionManager collectionManager;

    public CommandManager(PrintManager printer) {
        this.printer = printer;
        this.collectionManager = null;
    }

    public CommandManager(PrintManager printer, CollectionManager collectionManager) {
        this.printer = printer;
        this.collectionManager = collectionManager;
    }

    /**
     * Регистрирует новую команду в системе.
     * @param command объект команды
     */
    public void register(AbstractCommand command) {
        commands.put(command.getName(), command);
    }
    public Map<String, AbstractCommand> getCommands() {
        return commands;
    }

    public Response executeRequest(Request request) {
        if (request == null || request.getCommandName() == null || request.getCommandName().isBlank()) {
            return new Response("Ошибка: пустой запрос или имя команды.");
        }

        String commandName = request.getCommandName().trim().toLowerCase();
        AbstractCommand command = commands.get(commandName);
        if (command == null) {
            return new Response("Команда " + commandName + " не найдена.");
        }

        if (("add".equals(commandName) || "add_if_min".equals(commandName)) && request.getObject() != null && collectionManager != null) {
            assignGeneratedFields(request.getObject());
        }

        commandHistory.add(commandName);
        if (commandHistory.size() > 15) {
            commandHistory.remove(0);
        }
        return command.execute(request);
    }

    private void assignGeneratedFields(Route route) {
        long newId = collectionManager.getCollection().stream()
                .mapToLong(Route::getId)
                .max()
                .orElse(0L) + 1L;
        route.setId(newId);
        route.setCreationDate(LocalDateTime.now());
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
