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
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : 1515;

        try (NetworkManager networkManager = new NetworkManager()) {
            try {
                networkManager.connect(host, port);
            } catch (IOException e) {
                printer.println("Сервер недоступен при запуске. Можно продолжать: клиент переподключится при следующем запросе.");
            }

            try {
                runStartupSession(networkManager, scanner, printer, credentials);
            } catch (IOException | ClassNotFoundException e) {
                printer.println("Вход не завершён: сервер пока недоступен.");
            }

            clientCommandManager.setUpdateProbeSender(networkManager::sendAndReceive);
            printer.println("Команды коллекции (exit — выход).");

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
     * Стартовая авторизация без отдельной команды проверки логина.
     * Сначала пробуем login; при неуспехе предлагаем register с теми же данными.
     */
    private static void runStartupSession(
            NetworkManager networkManager,
            Scanner scanner,
            PrintManager printer,
            ClientCredentials credentials
    ) throws IOException, ClassNotFoundException {
        printer.println("Вход или регистрация.");
        while (true) {
            String login = askNonEmpty(scanner, printer, "Логин: ", "Логин не может быть пустым.");
            String password = askNonEmpty(scanner, printer, "Пароль: ", "Пароль не может быть пустым.");
            if (login == null || password == null) {
                return;
            }

            Request loginReq = new Request("login", null, null);
            loginReq.setLogin(login);
            loginReq.setPassword(password);
            Response loginResp = networkManager.sendAndReceive(loginReq);
            if (loginResp.getMessage() != null && !loginResp.getMessage().isBlank()) {
                printer.println(loginResp.getMessage());
            }
            if (Boolean.TRUE.equals(loginResp.getSuccess())) {
                credentials.setLogin(login);
                credentials.setPassword(password);
                return;
            }

            printer.print("Выполнить регистрацию с этим логином и паролем? (y/N): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String answer = scanner.nextLine().trim().toLowerCase();
            if (!"y".equals(answer) && !"yes".equals(answer) && !"д".equals(answer)) {
                continue;
            }

            Request registerReq = new Request("register", null, null);
            registerReq.setLogin(login);
            registerReq.setPassword(password);
            Response registerResp = networkManager.sendAndReceive(registerReq);
            if (registerResp.getMessage() != null && !registerResp.getMessage().isBlank()) {
                printer.println(registerResp.getMessage());
            }
            if (Boolean.TRUE.equals(registerResp.getSuccess())) {
                credentials.setLogin(login);
                credentials.setPassword(password);
                return;
            }
        }
    }

    private static String askNonEmpty(Scanner scanner, PrintManager printer, String prompt, String emptyError) {
        while (true) {
            printer.print(prompt);
            if (!scanner.hasNextLine()) {
                return null;
            }
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            printer.println(emptyError);
        }
    }
}
