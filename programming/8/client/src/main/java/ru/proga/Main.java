package ru.proga;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.ClientCommandManager;
import ru.proga.managers.ClientCredentials;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.NetworkManager;
import ru.proga.managers.PrintManager;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        PrintManager printer = new PrintManager();
        Scanner scanner = new Scanner(System.in);
        ConsoleManager consoleManager = new ConsoleManager(scanner, printer);
        consoleManager.setScriptMode(false);

        ClientCredentials credentials = new ClientCredentials("", "");
        ClientCommandManager clientCommandManager = new ClientCommandManager(credentials, consoleManager, printer);

        String host = (args.length > 0) ? args[0] : "localhost";
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : 5432;

        try (NetworkManager networkManager = new NetworkManager()) {
            try {
                networkManager.connect(host, port);
                printer.println("Подключение к серверу " + host + ":" + port + " установлено.");
            } catch (IOException e) {
                printer.println("Сервер недоступен при запуске (" + host + ":" + port + ").");
                printer.println("Запустите сервер и выполните login или register.");
            }

            runStartupSession(networkManager, scanner, printer, credentials, clientCommandManager);

            clientCommandManager.setUpdateProbeSender(networkManager::sendAndReceive);
            printer.println("Команды коллекции.");

            while (true) {
                printer.print("> ");
                if (!scanner.hasNextLine()) {
                    break;
                }

                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    continue;
                }

                String[] tokens = input.split(" ", 2);
                String commandName = tokens[0].toLowerCase();
                String argument = (tokens.length > 1) ? tokens[1].trim() : null;

                if ("exit".equals(commandName)) {
                    printer.println("Завершение работы клиента.");
                    break;
                }

                List<Request> requests = clientCommandManager.buildRequests(commandName, argument);
                for (Request request : requests) {
                    try {
                        Response response = networkManager.sendAndReceive(request);
                        if (response.getMessage() != null && !response.getMessage().isBlank()) {
                            printer.println(response.getMessage());
                        }
                        if (Boolean.TRUE.equals(response.getSuccess())) {
                            String cmd = request.getCommandName();
                            if (cmd != null) {
                                cmd = cmd.trim().toLowerCase();
                            }
                            if ("register".equals(cmd) || "login".equals(cmd)) {
                                credentials.setLogin(request.getLogin());
                                credentials.setPassword(request.getPassword());
                            }
                        }
                    } catch (IOException e) {
                        printer.println("Ошибка подключения: " + e.getMessage());
                        break;
                    } catch (ClassNotFoundException e) {
                        printer.println("Ошибка ответа сервера: " + e.getMessage());
                        break;
                    }
                }
            }
        } catch (IOException e) {
            printer.println("Ошибка сети: " + e.getMessage());
        } catch (ru.proga.exceptions.ExitProgramException e) {
            printer.println("Выход.");
        }
        scanner.close();
    }

    /**
     * Стартовая авторизация: пользователь вводит {@code login} или {@code register} с аргументами.
     */
    private static void runStartupSession(
            NetworkManager networkManager,
            Scanner scanner,
            PrintManager printer,
            ClientCredentials credentials,
            ClientCommandManager clientCommandManager
    ) {
        clientCommandManager.printAuthCommandsHelp();
        while (!credentials.isAuthenticated()) {
            printer.print("> ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                continue;
            }

            String[] tokens = input.split(" ", 2);
            String commandName = tokens[0].toLowerCase();
            String argument = (tokens.length > 1) ? tokens[1].trim() : null;

            if (!"register".equals(commandName) && !"login".equals(commandName)) {
                printer.println("Доступны только команды register и login.");
                continue;
            }

            List<Request> requests = clientCommandManager.buildRequests(commandName, argument);
            for (Request request : requests) {
                try {
                    Response response = networkManager.sendAndReceive(request);
                    if (response.getMessage() != null && !response.getMessage().isBlank()) {
                        printer.println(response.getMessage());
                    }
                    if (Boolean.TRUE.equals(response.getSuccess())) {
                        credentials.setLogin(request.getLogin());
                        credentials.setPassword(request.getPassword());
                    }
                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                } catch (IOException e) {
                    printer.println("Ошибка подключения: " + e.getMessage());
                    break;
                } catch (ClassNotFoundException e) {
                    printer.println("Ошибка ответа сервера: " + e.getMessage());
                    break;
                }
            }
        }
    }
}
