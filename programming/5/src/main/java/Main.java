import commands.*;
import exceptions.ExitProgramException;
import managers.*;
import utility.Route;

import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.TreeSet;

public class Main {
    public static void main(String[] args) throws IOException {
        String fileName = (args.length > 0) ? args[0] : "data.xml";

        Scanner scanner = new Scanner(System.in);

        PrintManager printer = new PrintManager();
        FileManager fileManager = new FileManager(fileName, printer);
        CollectionManager collectionManager = new CollectionManager();
        ConsoleManager consoleManager = new ConsoleManager(scanner, printer);
        CommandManager commandManager = new CommandManager();


        printer.println("Загрузка данных из файла " + fileName);
        TreeSet<Route> loadedCollection = fileManager.read(fileName);
        collectionManager.setCollection(loadedCollection);

        commandManager.register("help", new Help(commandManager, printer));
        commandManager.register("show", new Show(collectionManager, printer));
        commandManager.register("add", new Add(collectionManager, fileManager, consoleManager, printer));
        commandManager.register("update", new Update(collectionManager, consoleManager, printer));
        commandManager.register("remove_by_id", new RemoveID(collectionManager, printer));
        commandManager.register("clear", new Clear(collectionManager, printer));
        commandManager.register("save", new Save(collectionManager, fileManager, printer));
        commandManager.register("exit", new Exit(printer));
        commandManager.register("remove_greater", new RemoveGreater(collectionManager, consoleManager, printer));
        commandManager.register("history", new History(commandManager, printer));
        commandManager.register("group_counting_by_coordinates", new GroupCountingByCoordinates(collectionManager, printer));
        commandManager.register("add_if_min", new AddIfMin(collectionManager, consoleManager, printer));
        commandManager.register("filter_less_than_distance", new FilterLessThanDistance(collectionManager, consoleManager, printer));
        commandManager.register("info", new Info(collectionManager, printer));
        commandManager.register("execute_script", new ExecuteScript(commandManager, consoleManager, scanner, printer));
        commandManager.register("print_field_ascending_distance", new PrintFieldAscendingDistance(collectionManager, printer));


        printer.println("Программа запущена. Введите 'help' для справки.");

        while (true) {
            System.out.print("> ");
            try {
                //отрезаем лишние пробелы по краям
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    continue;
                }

                //разбить на 2 части (имя, описание)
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
}
