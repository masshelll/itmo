package ru.proga.managers;

import ru.proga.commands.ClientCommand;
import ru.proga.commands.DelegatingClientCommand;
import ru.proga.commands.ExecuteScript;
import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.utility.Route;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientCommandManager {
    private final Map<String, ClientCommand> commands = new HashMap<>();
    private final PrintManager printer;
    private final ClientCredentials credentials;
    private UpdateProbeSender updateProbeSender;

    public ClientCommandManager(ClientCredentials credentials, ConsoleManager consoleManager, PrintManager printer) {
        this.credentials = credentials;
        this.printer = printer;
        registerDefaults(consoleManager, printer);
    }

    /**
     * Если задан, перед интерактивным вводом полей для {@code update} отправляется пробный запрос на сервер
     * (существование id и право владельца).
     */
    public void setUpdateProbeSender(UpdateProbeSender updateProbeSender) {
        this.updateProbeSender = updateProbeSender;
    }

    public List<Request> buildRequests(String commandName, String argument) {
        if ("save".equals(commandName)) {
            printer.println("Команда save недоступна клиенту. Сохранение выполняется на сервере.");
            return List.of();
        }

        ClientCommand command = commands.get(commandName);
        if (command == null) {
            printer.println("Неизвестная команда: " + commandName);
            return List.of();
        }

        if ("execute_script".equals(commandName)) {
            ExecuteScript executeScript = (ExecuteScript) command;
            return executeScript.buildRequestsFromScript(argument);
        }

        if ("update".equals(commandName) && updateProbeSender != null) {
            if (argument == null || argument.isBlank()) {
                printer.println("Ошибка: укажите id. Пример: update 5");
                return List.of();
            }
            try {
                long id = Long.parseLong(argument.trim());
                Request probe = new Request("update", String.valueOf(id), null);
                credentials.applyTo(probe);
                Response probeResponse = updateProbeSender.sendProbe(probe);
                if (probeResponse.getSuccess() == null) {
                    if (probeResponse.getMessage() != null && !probeResponse.getMessage().isBlank()) {
                        printer.println(probeResponse.getMessage());
                    }
                    return List.of();
                }
                if (!Boolean.TRUE.equals(probeResponse.getSuccess())) {
                    if (probeResponse.getMessage() != null && !probeResponse.getMessage().isBlank()) {
                        printer.println(probeResponse.getMessage());
                    } else {
                        printer.println("Ошибка: обновление для этого id недоступно.");
                    }
                    return List.of();
                }
            } catch (NumberFormatException e) {
                printer.println("Ошибка: id должен быть числом.");
                return List.of();
            } catch (IOException e) {
                printer.println("Ошибка подключения к серверу: " + e.getMessage());
                return List.of();
            } catch (ClassNotFoundException e) {
                printer.println("Ошибка обработки ответа сервера: " + e.getMessage());
                return List.of();
            }
        }

        Request request = command.execute(argument);
        if (request == null) {
            return List.of();
        }

        if (!"register".equals(commandName) && !"login".equals(commandName)) {
            credentials.applyTo(request);
        }

        List<Request> requests = new ArrayList<>();
        requests.add(request);
        return requests;
    }

    private void registerDefaults(ConsoleManager consoleManager, PrintManager printer) {
        commands.put("register", new DelegatingClientCommand(
                "register",
                "Зарегистрировать пользователя: register <логин> <пароль>",
                null,
                printer,
                ClientCommandManager::buildRegisterRequest
        ));
        commands.put("login", new DelegatingClientCommand(
                "login",
                "Проверить логин и пароль: login <логин> <пароль>",
                null,
                printer,
                ClientCommandManager::buildLoginRequest
        ));

        putNoArg("help", "Показать справку по командам", printer);
        putNoArg("info", "Информация о коллекции", printer);
        putNoArg("show", "Показать элементы коллекции", printer);
        putNoArg("clear", "Очистить коллекцию", printer);
        putNoArg("history", "Показать историю команд", printer);
        putNoArg("group_counting_by_coordinates", "Сгруппировать элементы по coordinates", printer);
        putNoArg("print_field_ascending_distance", "Вывести distance по возрастанию", printer);

        commands.put("add", new DelegatingClientCommand(
                "add",
                "Добавить новый элемент в коллекцию",
                consoleManager,
                printer,
                (arg, cm, pr) -> new Request("add", null, cm.askRoute())
        ));
        commands.put("add_if_min", new DelegatingClientCommand(
                "add_if_min",
                "Добавить элемент, если он минимальный",
                consoleManager,
                printer,
                (arg, cm, pr) -> new Request("add_if_min", null, cm.askRoute())
        ));
        commands.put("remove_greater", new DelegatingClientCommand(
                "remove_greater",
                "Удалить элементы, превышающие заданный",
                consoleManager,
                printer,
                (arg, cm, pr) -> {
                    pr.println("Введите характеристики маршрута для сравнения:");
                    return new Request("remove_greater", null, cm.askRoute());
                }
        ));
        commands.put("update", new DelegatingClientCommand(
                "update",
                "Обновить элемент коллекции по id",
                consoleManager,
                printer,
                ClientCommandManager::buildUpdateRequest
        ));

        commands.put("remove_by_id", new DelegatingClientCommand(
                "remove_by_id",
                "Удалить элемент по id",
                null,
                printer,
                ClientCommandManager::buildRemoveByIdRequest
        ));
        commands.put("filter_less_than_distance", new DelegatingClientCommand(
                "filter_less_than_distance",
                "Элементы с distance меньше заданного",
                null,
                printer,
                ClientCommandManager::buildFilterLessThanDistanceRequest
        ));

        commands.put("execute_script", new ExecuteScript(consoleManager, printer, this));
    }

    private void putNoArg(String name, String description, PrintManager printer) {
        commands.put(name, new DelegatingClientCommand(
                name,
                description,
                null,
                printer,
                (arg, cm, pr) -> new Request(name, null, null)
        ));
    }

    private static Request buildRegisterRequest(String argument, ConsoleManager consoleManager, PrintManager printer) {
        if (argument == null || argument.isBlank()) {
            printer.println("Ошибка: укажите логин и пароль. Пример: register anna secret123");
            return null;
        }
        String[] parts = argument.trim().split("\\s+", 2);
        if (parts.length < 2) {
            printer.println("Ошибка: нужны логин и пароль через пробел.");
            return null;
        }
        Request request = new Request("register", null, null);
        request.setLogin(parts[0]);
        request.setPassword(parts[1]);
        return request;
    }

    private static Request buildLoginRequest(String argument, ConsoleManager consoleManager, PrintManager printer) {
        if (argument == null || argument.isBlank()) {
            printer.println("Ошибка: укажите логин и пароль.");
            return null;
        }
        String[] parts = argument.trim().split("\\s+", 2);
        if (parts.length < 2) {
            printer.println("Ошибка: нужны логин и пароль через пробел.");
            return null;
        }
        Request request = new Request("login", null, null);
        request.setLogin(parts[0]);
        request.setPassword(parts[1]);
        return request;
    }

    private static Request buildUpdateRequest(String argument, ConsoleManager consoleManager, PrintManager printer) {
        if (argument == null || argument.trim().isEmpty()) {
            printer.println("Ошибка: укажите id. Пример: update 5");
            return null;
        }
        try {
            long id = Long.parseLong(argument.trim());
            Route route = consoleManager.askRoute();
            return new Request("update", String.valueOf(id), route);
        } catch (NumberFormatException e) {
            printer.println("Ошибка: id должен быть числом.");
            return null;
        }
    }

    private static Request buildRemoveByIdRequest(String argument, ConsoleManager consoleManager, PrintManager printer) {
        if (argument == null || argument.trim().isEmpty()) {
            printer.println("Ошибка: Вы не указали ID. Пример: remove_by_id 5");
            return null;
        }
        try {
            long id = Long.parseLong(argument.trim());
            return new Request("remove_by_id", String.valueOf(id), null);
        } catch (NumberFormatException e) {
            printer.println("Ошибка: ID должен быть числом.");
            return null;
        }
    }

    private static Request buildFilterLessThanDistanceRequest(String argument, ConsoleManager consoleManager, PrintManager printer) {
        if (argument == null || argument.trim().isEmpty()) {
            printer.println("Ошибка: Вы не указали дистанцию. Пример: filter_less_than_distance 100");
            return null;
        }
        try {
            long limitDistance = Long.parseLong(argument.trim());
            return new Request("filter_less_than_distance", String.valueOf(limitDistance), null);
        } catch (NumberFormatException e) {
            printer.println("Ошибка: Дистанция должна быть целым числом");
            return null;
        }
    }
}
