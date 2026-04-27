package ru.proga;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.NetworkManager;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Route;

import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        PrintManager printer = new PrintManager();
        Scanner scanner = new Scanner(System.in);
        ConsoleManager consoleManager = new ConsoleManager(scanner, printer);
        consoleManager.setScriptMode(false);

        String host = (args.length > 0) ? args[0] : "localhost";
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : 1234;

        printer.println("Клиент запущен. Доступные команды: show, add, exit.");

        while (true) {
            printer.print("> ");
            if (!scanner.hasNextLine()) {
                break;
            }

            String commandName = scanner.nextLine().trim().toLowerCase();
            if (commandName.isEmpty()) {
                continue;
            }
            if ("exit".equals(commandName)) {
                printer.println("Завершение работы клиента.");
                break;
            }

            Request request;
            if ("show".equals(commandName)) {
                request = new Request("show", null, null);
            } else if ("add".equals(commandName)) {
                Route route = consoleManager.askRoute();
                request = new Request("add", null, route);
            } else {
                printer.println("Неизвестная команда: " + commandName);
                continue;
            }

            try (NetworkManager networkManager = new NetworkManager(host, port)) {
                networkManager.connect();
                Response response = networkManager.sendAndReceive(request);
                printer.println(response.getMessage());
            } catch (IOException | ClassNotFoundException e) {
                printer.println("Ошибка отправки команды на сервер: " + e.getMessage());
            }
        }

        scanner.close();
    }
}