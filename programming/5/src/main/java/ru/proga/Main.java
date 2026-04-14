package ru.proga;

import ru.proga.commands.*;
import ru.proga.exceptions.ExitProgramException;
import ru.proga.managers.*;
import ru.proga.utility.Route;

import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.TreeSet;

/**
 * Главный класс приложения.
 * Инициализирует все необходимые менеджеры и запускает основной цикл обработки команд.
 */
public class Main {
    public static void main(String[] args) throws IOException {
        String fileName = (args.length > 0) ? args[0] : "data.xml";

        Scanner scanner = new Scanner(System.in);

        PrintManager printer = new PrintManager();
        FileManager fileManager = new FileManager(fileName, printer);
        CollectionManager collectionManager = new CollectionManager();
        ConsoleManager consoleManager = new ConsoleManager(scanner, printer);
        CommandManager commandManager = new CommandManager(printer);


        printer.println("Загрузка данных из файла " + fileName);
        TreeSet<Route> loadedCollection = fileManager.read(fileName);
        collectionManager.setCollection(loadedCollection);

        registerCommand(commandManager, printer, collectionManager, fileManager, consoleManager, scanner);


        printer.println("Программа запущена. Введите 'help' для справки.");

        while (true) {
            System.out.print("> ");
            try {
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    continue;
                }
                
                String[] tokens = input.split(" ", 2);
                String commandName = tokens[0];
                String commandArgument = (tokens.length > 1) ? tokens[1] : ""; // Если аргумента нет, передаем пустую строку

                commandManager.execute(commandName, commandArgument);

            } catch (ExitProgramException e) {
                printer.println("До свидания!");
                break;

            } catch (NoSuchElementException e) {
                printer.println("\nПринудительное завершение программы (Ctrl+D).");
                break;

            } catch (Exception e) {
                printer.println("Критическая ошибка: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static void registerCommand(CommandManager commandManager, PrintManager printer, CollectionManager collectionManager, FileManager fileManager, ConsoleManager consoleManager, Scanner scanner) {
        commandManager.register(new Help(commandManager, printer));
        commandManager.register(new Show(collectionManager, printer));
        commandManager.register(new Add(collectionManager, fileManager, consoleManager, printer));
        commandManager.register(new Update(collectionManager, consoleManager, printer));
        commandManager.register(new RemoveID(collectionManager, printer));
        commandManager.register(new Clear(collectionManager, printer));
        commandManager.register(new Save(collectionManager, fileManager, printer));
        commandManager.register(new Exit(printer));
        commandManager.register(new RemoveGreater(collectionManager, consoleManager, printer));
        commandManager.register(new History(commandManager, printer));
        commandManager.register(new GroupCountingByCoordinates(collectionManager, printer));
        commandManager.register(new AddIfMin(collectionManager, consoleManager, printer));
        commandManager.register(new FilterLessThanDistance(collectionManager, consoleManager, printer));
        commandManager.register(new Info(collectionManager, printer));
        commandManager.register(new ExecuteScript(commandManager, consoleManager, scanner, printer));
        commandManager.register(new PrintFieldAscendingDistance(collectionManager, printer));
    }
}
