package ru.proga;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.ClientCommandManager;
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
        ClientCommandManager clientCommandManager = new ClientCommandManager(consoleManager, printer);

        String host = (args.length > 0) ? args[0] : "localhost";
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : 1515;

        printer.println("Клиент запущен. Введите команду (exit для выхода).");

        try (NetworkManager networkManager = new NetworkManager()) {
            try {
                networkManager.connect(host, port);
            } catch (IOException e) {
                printer.println("Сервер недоступен при запуске. Выполнено 3 попытки подключения.");
                printer.println("Клиент продолжит работу и попробует подключиться при следующей команде.");
            }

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

                if ("update".equals(commandName)) {
                    if (argument == null || argument.isBlank()) {
                        printer.println("Ошибка: укажите id. Пример: update 5");
                        continue;
                    }
                    try {
                        long id = Long.parseLong(argument);
                        Response checkResponse = networkManager.sendAndReceive(
                                new Request("update", String.valueOf(id), null)
                        );
                        if (!Boolean.TRUE.equals(checkResponse.getSuccess())) {
                            printer.println("Ошибка: такого ID нет!");
                            continue;
                        }
                    } catch (NumberFormatException e) {
                        printer.println("Ошибка: id должен быть числом.");
                        continue;
                    } catch (IOException e) {
                        printer.println("Ошибка подключения к серверу: " + e.getMessage());
                        continue;
                    } catch (ClassNotFoundException e) {
                        printer.println("Ошибка обработки ответа сервера: " + e.getMessage());
                        continue;
                    }
                }
                List<Request> requests = clientCommandManager.buildRequests(commandName, argument);
                for (Request request : requests) {
                    try {
                        Response response = networkManager.sendAndReceive(request);
                        if (response.getMessage() != null && !response.getMessage().isBlank()) {
                            printer.println(response.getMessage());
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