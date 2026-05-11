package ru.proga.managers;

import ru.proga.commands.AbstractCommand;
import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.persistence.UserRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Менеджер команд приложения.
 * Управляет регистрацией, выполнением и историей команд.
 * Также отслеживает рекурсивные вызовы скриптов для предотвращения бесконечных циклов.
 */
public class CommandManager {
    private static final int HISTORY_SIZE = 15;

    private final CommandRegistry commandRegistry = new CommandRegistry();
    private final CommandHistory commandHistory = new CommandHistory(HISTORY_SIZE);
    private final ScriptExecutionTracker scriptExecutionTracker = new ScriptExecutionTracker();
    private final RouteMetadataPreparer routeMetadataPreparer;
    private final UserRepository userRepository;

    public CommandManager(PrintManager printer) {
        this.routeMetadataPreparer = null;
        this.userRepository = null;
    }

    public CommandManager(PrintManager printer, CollectionManager collectionManager, UserRepository userRepository) {
        this.routeMetadataPreparer = new RouteMetadataPreparer(collectionManager);
        this.userRepository = userRepository;
    }

    /**
     * Регистрирует новую команду в системе.
     * @param command объект команды
     */
    public void register(AbstractCommand command) {
        commandRegistry.register(command);
    }

    public Map<String, AbstractCommand> getCommands() {
        return commandRegistry.getAll();
    }

    public Response executeRequest(Request request) {
        if (request == null || request.getCommandName() == null || request.getCommandName().isBlank()) {
            return new Response("Ошибка: пустой запрос или имя команды.");
        }

        String commandName = request.getCommandName().trim().toLowerCase();
        AbstractCommand command = commandRegistry.getByName(commandName);
        if (command == null) {
            return new Response("Команда " + commandName + " не найдена.");
        }

        if (!"register".equals(commandName) && !"login".equals(commandName)) {
            Response authError = authenticateRequest(request);
            if (authError != null) {
                return authError;
            }
        }

        if (("add".equals(commandName) || "add_if_min".equals(commandName))
                && request.getObject() != null
                && routeMetadataPreparer != null) {
            routeMetadataPreparer.prepareForCreate(request.getObject());
        }

        commandHistory.add(commandName);
        return command.execute(request);
    }

    private Response authenticateRequest(Request request) {
        if (userRepository == null) {
            return new Response("Ошибка: сервер не настроен для аутентификации.");
        }
        if (request.getLogin() == null || request.getLogin().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()) {
            return new Response("Ошибка: в каждом запросе нужны логин и пароль (поля login и password).");
        }
        try {
            Optional<Integer> userId = userRepository.authenticate(request.getLogin().trim(), request.getPassword());
            if (userId.isEmpty()) {
                return new Response("Ошибка: неверный логин или пароль. Команды недоступны.");
            }
            request.setAuthenticatedUserId(userId.get());
        } catch (SQLException e) {
            return new Response("Ошибка БД при аутентификации: " + e.getMessage());
        }
        return null;
    }

    public List<String> getCommandHistory() {
        return commandHistory.getSnapshot();
    }

    public void addToScriptStack(String scriptName) {
        scriptExecutionTracker.push(scriptName);
    }

    public void removeFromScriptStack() {
        scriptExecutionTracker.pop();
    }

    public boolean isScriptInStack(String scriptName) {
        return scriptExecutionTracker.contains(scriptName);
    }

}
