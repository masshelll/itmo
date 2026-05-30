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
     * (существование id).
     */
    public void setUpdateProbeSender(UpdateProbeSender updateProbeSender) {
        this.updateProbeSender = updateProbeSender;
    }

    public void printAuthCommandsHelp() {
        printer.println("Вход или регистрация. Доступные команды:");
        printCommandHelp("register");
        printCommandHelp("login");
    }

    private void printCommandHelp(String name) {
        ClientCommand command = commands.get(name);
        if (command != null) {
            printer.println("  " + command.getName() + " — " + command.getDescription());
        }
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
                Request probe = new Request("update", argument.trim(), null);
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
                "Зарегистрировать пользователя",
                consoleManager,
                printer,
                (arg, cm, pr) -> buildAuthRequest("register", arg, cm, pr)
        ));
        commands.put("login", new DelegatingClientCommand(
                "login",
                "Войти в систему",
                consoleManager,
                printer,
                (arg, cm, pr) -> buildAuthRequest("login", arg, cm, pr)
        ));
        putNoArg("help", "Показать справку по командам", printer);
        putNoArg("info", "Информация о коллекции", printer);
        putNoArg("show", "Показать элементы коллекции", printer);
        putNoArg("clear", "Очистить коллекцию", printer);
        putNoArg("history", "Показать историю команд", printer);
        putNoArg("group_counting_by_coordinates", "Сгруппировать элементы по coordinates", printer);
        putNoArg("print_field_ascending_distance", "Вывести distance по возрастанию", printer);
        putArgPassthrough("remove_by_id", "Удалить элемент по id", printer);
        putArgPassthrough("filter_less_than_distance", "Элементы с distance меньше заданного", printer);

        commands.put("check_id", new DelegatingClientCommand(
                "check_id",
                "Показать свой числовой id (совпадает с owner_id ваших маршрутов)",
                null,
                printer,
                (arg, cm, pr) -> new Request("check_id", null, null)
        ));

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

    private void putArgPassthrough(String name, String description, PrintManager printer) {
        commands.put(name, new DelegatingClientCommand(
                name,
                description,
                null,
                printer,
                (arg, cm, pr) -> new Request(name, arg == null ? null : arg.trim(), null)
        ));
    }

    private static Request buildAuthRequest(
            String commandName,
            String argument,
            ConsoleManager consoleManager,
            PrintManager printer
    ) {
        String login;
        String password;
        if (argument != null && !argument.isBlank()) {
            String[] parts = argument.trim().split("\\s+", 2);
            if (parts.length >= 2) {
                login = parts[0];
                password = parts[1];
            } else if (consoleManager != null && consoleManager.isScriptMode()) {
                printer.println("Ошибка: в скрипте укажите логин и пароль в одной строке.");
                return null;
            } else if (consoleManager != null) {
                login = consoleManager.askLogin();
                password = consoleManager.askPassword();
            } else {
                printer.println("Ошибка: нужны логин и пароль.");
                return null;
            }
        } else if (consoleManager != null) {
            login = consoleManager.askLogin();
            password = consoleManager.askPassword();
        } else {
            printer.println("Ошибка: укажите логин и пароль.");
            return null;
        }
        Request request = new Request(commandName, null, null);
        request.setLogin(login);
        request.setPassword(password);
        return request;
    }

    private static Request buildUpdateRequest(String argument, ConsoleManager consoleManager, PrintManager printer) {
        if (argument == null || argument.trim().isEmpty()) {
            printer.println("Ошибка: укажите id. Пример: update 5");
            return null;
        }
        Route route = consoleManager.askRoute();
        return new Request("update", argument.trim(), route);
    }
}
