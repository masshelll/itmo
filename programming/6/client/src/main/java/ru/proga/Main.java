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
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : 15151;

        printer.println("Клиент запущен. Введите команду (exit для выхода).");

        try (NetworkManager networkManager = new NetworkManager()) {
            networkManager.connect(host, port);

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
                    Response response = networkManager.sendAndReceive(request);
                    printer.println(response.getMessage());
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            printer.println("Ошибка подключения к серверу: " + e.getMessage());
        }

        scanner.close();
    }
}