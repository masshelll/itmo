package ru.proga.managers;

import ru.proga.commands.AbstractCommand;
import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.utility.Coordinates;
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
    private CollectionManager collectionManager;
    private FileManager fileManager;

    public CommandManager(PrintManager printer) {
        this.printer = printer;
    }

    public CommandManager(PrintManager printer, CollectionManager collectionManager, FileManager fileManager) {
        this.printer = printer;
        this.collectionManager = collectionManager;
        this.fileManager = fileManager;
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
        AbstractCommand command = commands.get(name);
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
            return new Response("Ошибка: пустой запрос или имя команды.");
        }

        String commandName = request.getCommandName().trim().toLowerCase();
        commandHistory.add(commandName);
        if (commandHistory.size() > 15) {
            commandHistory.remove(0);
        }

        return switch (commandName) {
            case "help" -> buildHelpResponse();
            case "info" -> buildInfoResponse();
            case "history" -> buildHistoryResponse();
            case "show", "add" -> executeRegisteredCommand(commandName, request);
            case "clear" -> {
                collectionManager.clearCollection();
                yield new Response("Коллекция очищена.");
            }
            case "remove_by_id" -> removeById(request.getArgument());
            case "filter_less_than_distance" -> filterLessThanDistance(request.getArgument());
            case "group_counting_by_coordinates" -> groupCountingByCoordinates();
            case "print_field_ascending_distance" -> printFieldAscendingDistance();
            case "remove_greater" -> removeGreater(request.getObject());
            case "add_if_min" -> addIfMin(request.getObject());
            case "update" -> update(request.getArgument(), request.getObject());
            case "save" -> new Response("Команда save недоступна клиенту. Сохранение выполняет сервер.");
            case "execute_script" -> new Response("Команда execute_script доступна только в локальном клиенте.");
            case "exit" -> new Response("Завершение клиента выполняется на стороне клиента.");
            default -> new Response("Команда " + commandName + " не найдена.");
        };
    }

    private Response executeRegisteredCommand(String commandName, Request request) {
        AbstractCommand command = commands.get(commandName);
        if (command == null) {
            return new Response("Команда " + commandName + " не зарегистрирована на сервере.");
        }
        return command.execute(request);
    }

    private Response buildHelpResponse() {
        String message = """
                Доступные команды:
                help
                info
                show
                add
                update <id>
                remove_by_id <id>
                clear
                history
                remove_greater
                add_if_min
                group_counting_by_coordinates
                filter_less_than_distance <distance>
                print_field_ascending_distance
                """;
        return new Response(message.trim());
    }

    private Response buildInfoResponse() {
        String message = "Тип коллекции: " + collectionManager.getCollection().getClass().getName()
                + System.lineSeparator() + "Дата инициализации: " + collectionManager.getInitializationDate()
                + System.lineSeparator() + "Количество элементов в коллекции: " + collectionManager.getCollection().size();
        return new Response(message);
    }

    private Response buildHistoryResponse() {
        if (commandHistory.isEmpty()) {
            return new Response("История команд пуста.");
        }

        StringBuilder result = new StringBuilder("Последние использованные команды:");
        for (int i = 0; i < commandHistory.size(); i++) {
            result.append(System.lineSeparator()).append(i + 1).append(". ").append(commandHistory.get(i));
        }
        return new Response(result.toString());
    }

    private Response removeById(String argument) {
        if (argument == null || argument.isBlank()) {
            return new Response("Ошибка: укажите id. Пример: remove_by_id 5");
        }
        try {
            long id = Long.parseLong(argument.trim());
            boolean removed = collectionManager.removeById(id);
            return removed ? new Response("Маршрут с id=" + id + " удален.")
                    : new Response("Маршрут с id=" + id + " не найден.");
        } catch (NumberFormatException e) {
            return new Response("Ошибка: id должен быть числом.");
        }
    }

    private Response filterLessThanDistance(String argument) {
        if (argument == null || argument.isBlank()) {
            return new Response("Ошибка: укажите distance. Пример: filter_less_than_distance 10");
        }
        try {
            long distance = Long.parseLong(argument.trim());
            List<Route> matched = collectionManager.filterLessThanDistance(distance);
            if (matched.isEmpty()) {
                return new Response("Маршрутов с distance меньше " + distance + " не найдено.");
            }
            StringBuilder result = new StringBuilder("Найденные маршруты:");
            for (Route route : matched) {
                result.append(System.lineSeparator()).append(route);
            }
            return new Response(result.toString());
        } catch (NumberFormatException e) {
            return new Response("Ошибка: distance должен быть числом.");
        }
    }

    private Response groupCountingByCoordinates() {
        Map<Coordinates, Long> grouped = collectionManager.groupCountingByCoordinates();
        if (grouped.isEmpty()) {
            return new Response("Коллекция пуста. Группировать нечего.");
        }
        StringBuilder result = new StringBuilder("Группировка по coordinates:");
        for (Map.Entry<Coordinates, Long> entry : grouped.entrySet()) {
            result.append(System.lineSeparator())
                    .append(entry.getKey())
                    .append(" -> ")
                    .append(entry.getValue());
        }
        return new Response(result.toString());
    }

    private Response printFieldAscendingDistance() {
        if (collectionManager.getCollection().isEmpty()) {
            return new Response("Коллекция пуста. Выводить нечего.");
        }
        StringBuilder result = new StringBuilder("Значения поля distance в порядке возрастания:");
        collectionManager.getCollection().stream()
                .map(Route::getDistance)
                .sorted()
                .forEach(value -> result.append(System.lineSeparator()).append(value));
        return new Response(result.toString());
    }

    private Response removeGreater(Route referenceRoute) {
        if (referenceRoute == null) {
            return new Response("Ошибка: для remove_greater нужно передать объект Route.");
        }
        if (!referenceRoute.validate()) {
            return new Response("Ошибка: переданный Route не прошел валидацию.");
        }
        int removed = collectionManager.removeGreater(referenceRoute);
        return new Response("Удалено маршрутов: " + removed + ".");
    }

    private Response addIfMin(Route route) {
        if (route == null) {
            return new Response("Ошибка: для add_if_min нужно передать объект Route.");
        }
        route.setCreationDate(LocalDateTime.now());
        if (!route.validate()) {
            return new Response("Ошибка: переданный Route не прошел валидацию.");
        }
        if (collectionManager.getCollection().isEmpty() || route.compareTo(collectionManager.getCollection().first()) < 0) {
            collectionManager.addToCollection(route);
            return new Response("Маршрут добавлен как минимальный.");
        }
        return new Response("Маршрут не добавлен: он не меньше минимального элемента коллекции.");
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
