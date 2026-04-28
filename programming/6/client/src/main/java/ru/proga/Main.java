package ru.proga;

import ru.proga.commands.Add;
import ru.proga.commands.AddIfMin;
import ru.proga.commands.Clear;
import ru.proga.commands.ClientCommand;
import ru.proga.commands.ExecuteScript;
import ru.proga.commands.FilterLessThanDistance;
import ru.proga.commands.GroupCountingByCoordinates;
import ru.proga.commands.Help;
import ru.proga.commands.History;
import ru.proga.commands.Info;
import ru.proga.commands.RemoveGreater;
import ru.proga.commands.RemoveID;
import ru.proga.commands.Show;
import ru.proga.commands.Update;
import ru.proga.commands.PrintFieldAscendingDistance;
import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.NetworkManager;
import ru.proga.managers.PrintManager;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        PrintManager printer = new PrintManager();
        Scanner scanner = new Scanner(System.in);
        ConsoleManager consoleManager = new ConsoleManager(scanner, printer);
        consoleManager.setScriptMode(false);

        String host = (args.length > 0) ? args[0] : "localhost";
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : 1234;
        Map<String, ClientCommand> commands = registerCommands(consoleManager, printer);

        printer.println("Клиент запущен. Введите команду (exit для выхода).");

        try (NetworkManager networkManager = new NetworkManager(host, port)) {
            networkManager.connect();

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

                if ("save".equals(commandName)) {
                    printer.println("Команда save недоступна клиенту. Сохранение выполняется на сервере.");
                    continue;
                }

                ClientCommand command = commands.get(commandName);
                if (command == null) {
                    printer.println("Неизвестная команда: " + commandName);
                    continue;
                }

                if ("execute_script".equals(commandName)) {
                    ExecuteScript executeScript = (ExecuteScript) command;
                    List<Request> requests = executeScript.buildRequestsFromScript(argument);
                    for (Request request : requests) {
                        Response response = networkManager.sendAndReceive(request);
                        printer.println(response.getMessage());
                    }
                    continue;
                }

                Request request = command.execute(argument);
                if (request == null) {
                    continue;
                }
                Response response = networkManager.sendAndReceive(request);
                printer.println(response.getMessage());
            }
        } catch (IOException | ClassNotFoundException e) {
            printer.println("Ошибка отправки команды на сервер: " + e.getMessage());
        }

        scanner.close();
    }

    private static Map<String, ClientCommand> registerCommands(ConsoleManager consoleManager, PrintManager printer) {
        Map<String, ClientCommand> commands = new HashMap<>();
        commands.put("help", new Help(printer));
        commands.put("info", new Info(printer));
        commands.put("show", new Show(printer));
        commands.put("add", new Add(consoleManager, printer));
        commands.put("update", new Update(consoleManager, printer));
        commands.put("remove_by_id", new RemoveID(printer));
        commands.put("clear", new Clear(printer));
        commands.put("history", new History(printer));
        commands.put("remove_greater", new RemoveGreater(consoleManager, printer));
        commands.put("add_if_min", new AddIfMin(consoleManager, printer));
        commands.put("group_counting_by_coordinates", new GroupCountingByCoordinates(printer));
        commands.put("filter_less_than_distance", new FilterLessThanDistance(printer));
        commands.put("print_field_ascending_distance", new PrintFieldAscendingDistance(printer));
        commands.put("execute_script", new ExecuteScript(consoleManager, printer));
        return commands;
    }
}