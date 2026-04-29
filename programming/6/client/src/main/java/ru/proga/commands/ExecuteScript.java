package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.ClientCommandManager;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.PrintManager;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;

public class ExecuteScript extends ClientCommand {
    private final ClientCommandManager clientCommandManager;
    private final ConsoleManager consoleManager;
    private final PrintManager printer;
    public ExecuteScript(ConsoleManager consoleManager, PrintManager printer, ClientCommandManager clientCommandManager) {
        super("execute_script", "Запустить скрипт", consoleManager, printer);
        this.clientCommandManager = clientCommandManager;
        this.consoleManager = consoleManager;
        this.printer = printer;
    }

    @Override
    public Request execute(String argument) {
        if (argument == null || argument.trim().isEmpty()) {
            printer.println("Ошибка: Вы не указали имя файла скрипта.");
            return null;
        }
        return new Request(getName(), argument.trim(), null);
    }

    public List<Request> buildRequestsFromScript(String fileName) {
        List<Request> requests = new ArrayList<>();
        try {
            readScriptRecursive(fileName, requests, new HashSet<>());
        } catch (FileNotFoundException e) {
            printer.println("Ошибка: файл скрипта не найден: " + fileName);
        }
        return requests;
    }

    private void readScriptRecursive(String fileName, List<Request> requests, HashSet<String> visited) throws FileNotFoundException {
        if (!visited.add(fileName)) {
            printer.println("Обнаружена рекурсия скриптов: " + fileName);
            return;
        }
        File scriptFile = new File(fileName);
        Scanner oldScanner = consoleManager.getScanner();
        try (Scanner scriptScanner = new Scanner(scriptFile)) {
            consoleManager.setScanner(scriptScanner);
            consoleManager.setScriptMode(true);
            while (scriptScanner.hasNextLine()) {
                String line = scriptScanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] tokens = line.split(" ", 2);
                String commandName = tokens[0].toLowerCase();
                String commandArg = (tokens.length > 1) ? tokens[1].trim() : null;

                if ("execute_script".equals(commandName) && commandArg != null && !commandArg.isEmpty()) {
                    readScriptRecursive(commandArg, requests, visited);
                    break;
                }
                try {
                    List<Request> generated = clientCommandManager.buildRequests(commandName, commandArg);
                    requests.addAll(generated);
                } catch (IllegalArgumentException e) {
                    printer.println("Выполнение скрипта прервано: " + e.getMessage());
                    break;
                } catch (ru.proga.exceptions.ExitProgramException e) {
                    printer.println("Скрипт неожиданно оборвался (конец файла).");
                    break;
                }
            }
        } finally {
            consoleManager.setScanner(oldScanner);
            consoleManager.setScriptMode(false);
            visited.remove(fileName);
        }
    }
}
