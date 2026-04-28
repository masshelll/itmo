package ru.proga.commands;

import ru.proga.common.network.Request;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.PrintManager;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;

public class ExecuteScript extends ClientCommand {
    public ExecuteScript(ConsoleManager consoleManager, PrintManager printer) {
        super("execute_script", "Считать скрипт и подготовить сетевые запросы", consoleManager, printer);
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
        try (Scanner scriptScanner = new Scanner(scriptFile)) {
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
                    continue;
                }

                if ("add".equals(commandName) || "add_if_min".equals(commandName) || "remove_greater".equals(commandName) || "update".equals(commandName)) {
                    printer.println("Команда " + commandName + " требует интерактивного ввода объекта Route и пропущена в скрипте.");
                    continue;
                }

                requests.add(new Request(commandName, commandArg, null));
            }
        }
        visited.remove(fileName);
    }
}
