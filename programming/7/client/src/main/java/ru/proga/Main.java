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

        printer.println("Учётная запись для команд (show, add, …). Она не создаёт пользователя в базе.");
        printer.println("Если аккаунта ещё нет: нажмите Enter на пустом логине и пароле, затем введите register <логин> <пароль>.");
        printer.println("После успешного register или login эти поля обновятся сами.");
        printer.print("Логин (можно пусто): ");
        String sessionLogin = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        printer.print("Пароль (можно пусто): ");
        String sessionPassword = scanner.hasNextLine() ? scanner.nextLine() : "";

        ClientCredentials credentials = new ClientCredentials(sessionLogin, sessionPassword);
        ClientCommandManager clientCommandManager = new ClientCommandManager(credentials, consoleManager, printer);

        String host = (args.length > 0) ? args[0] : "localhost";
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : 1515;

        printer.println("Клиент запущен. Команды: register, login, show, … (exit — выход).");

        try (NetworkManager networkManager = new NetworkManager()) {
            try {
                networkManager.connect(host, port);
            } catch (IOException e) {
                printer.println("Сервер недоступен при запуске. Выполнено 3 попытки подключения.");
                printer.println("Клиент продолжит работу и попробует подключиться при следующей команде.");
            }

            clientCommandManager.setUpdateProbeSender(networkManager::sendAndReceive);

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
                        printer.println("Ошибка подключения к серверу: " + e.getMessage());
                        break;
                    } catch (ClassNotFoundException e) {
                        printer.println("Ошибка обработки ответа сервера: " + e.getMessage());
                        break;
                    }
                }
            }
        } catch (IOException e) {
            printer.println("Ошибка при закрытии сетевого соединения: " + e.getMessage());
        } catch (ru.proga.exceptions.ExitProgramException e) {
            printer.println("Работа программы завершена пользователем. До свидания");
        }
        scanner.close();
    }
}
