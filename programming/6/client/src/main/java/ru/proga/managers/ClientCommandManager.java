package ru.proga.managers;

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
import ru.proga.commands.PrintFieldAscendingDistance;
import ru.proga.commands.RemoveGreater;
import ru.proga.commands.RemoveID;
import ru.proga.commands.Show;
import ru.proga.commands.Update;
import ru.proga.common.network.Request;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientCommandManager {
    private final Map<String, ClientCommand> commands = new HashMap<>();
    private final PrintManager printer;

    public ClientCommandManager(ConsoleManager consoleManager, PrintManager printer) {
        this.printer = printer;
        registerDefaults(consoleManager, printer);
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

        Request request = command.execute(argument);
        if (request == null) {
            return List.of();
        }

        List<Request> requests = new ArrayList<>();
        requests.add(request);
        return requests;
    }

    private void registerDefaults(ConsoleManager consoleManager, PrintManager printer) {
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
        commands.put("execute_script", new ExecuteScript(consoleManager, printer, this));
    }
}
