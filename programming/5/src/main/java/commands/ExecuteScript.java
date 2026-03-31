package commands;

import managers.CommandManager;
import managers.ConsoleManager;
import managers.PrintManager;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class ExecuteScript extends AbstractCommand{
    private final CommandManager commandManager;
    private final ConsoleManager consoleManager;
    private final Scanner mainScanner;

    public ExecuteScript(CommandManager commandManager, ConsoleManager consoleManager, Scanner mainScanner, PrintManager printer) {
        super("execute_script", "Считать и исполнить скрипт из указанного файла", printer);
        this.commandManager = commandManager;
        this.consoleManager = consoleManager;
        this.mainScanner = mainScanner;
    }

    @Override
    public boolean execute(String argument) {
        if (argument == null || argument.trim().isEmpty()) {
            printer.println
("Ошибка: Вы не указали имя файла скрипта.");
            return false;
        }

        String fileName = argument.trim();

        if (commandManager.isScriptInStack(fileName)) {
            printer.println
("Ошибка: Рекурсивный вызов скрипта! Файл '" + fileName + "' уже выполняется.");
            return false;
        }

        File scriptFile = new File(fileName);

        //add script in stack before start 
        commandManager.addToScriptStack(fileName);

        try (Scanner scriptScanner = new Scanner(scriptFile)) {
            consoleManager.setScanner(scriptScanner);
            consoleManager.setScriptMode(true);
            // 4. Запускаем "внутренний Main цикл"
            while (scriptScanner.hasNextLine()) {
                String line = scriptScanner.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] tokens = line.split(" ", 2);
                String commandName = tokens[0];
                String commandArg = (tokens.length > 1) ? tokens[1] : "";

                if (commandName.equalsIgnoreCase("exit")) {
                    printer.println
("Команда 'exit' в скрипте. Завершаю скрипт.");
                    break;
                }

                boolean commandResult = commandManager.execute(commandName, commandArg);

                if (!commandResult) {
                    printer.println
("Ошибка при выполнении команды в скрипте. Прерывание выполнения " + fileName);
                    return false;
                }
            }

        } catch (FileNotFoundException e) {
            printer.println
("Ошибка: Файл скрипта не найден");
            return false;
        } finally {
            consoleManager.setScanner(mainScanner);
            consoleManager.setScriptMode(false);
            commandManager.removeFromScriptStack();
        }

        printer.println
("Скрипт " + fileName + " успешно выполнен.");
        return true;
    }
}
