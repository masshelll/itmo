import commands.*;
import exceptions.ExitProgramException;
import managers.CollectionManager;
import managers.CommandManager;
import managers.FileManager;
import managers.ConsoleManager;
import utility.Address;
import utility.Coordinates;
import utility.Location;
import utility.Route;

import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.TreeSet;

public class Main {
    public static void main(String[] args) throws IOException {
        // 1. Проверяем аргумент командной строки (Имя файла)
        if (args.length == 0) {
            System.out.println("Внимание: Имя файла не передано в аргументах командной строки!");
            System.out.println("Для теста будет использован файл по умолчанию: data.xml");
            // В идеале тут нужно делать System.exit(0), но для теста оставим так
        }
        String fileName = (args.length > 0) ? args[0] : "data.xml";

        // 2. Инициализация менеджеров
        // Создаем один сканер на всю программу (чтобы не было конфликтов потока ввода)
        Scanner scanner = new Scanner(System.in);

        FileManager fileManager = new FileManager(fileName);
        CollectionManager collectionManager = new CollectionManager();
        ConsoleManager consoleManager = new ConsoleManager(scanner); // Передаем сканер внутрь
        CommandManager commandManager = new CommandManager();

        // 3. Загрузка коллекции из файла при запуске
        System.out.println("Загрузка данных из файла " + fileName);
        TreeSet<Route> loadedCollection = fileManager.read(fileName);

        collectionManager.setCollection(loadedCollection);
        System.out.println("Коллекция загружена. Количество элементов: " + collectionManager.getCollection().size());

        // 4. Регистрация команд
        // ВНИМАНИЕ: Проверь порядок аргументов в твоих конструкторах!
        commandManager.register("help", new Help(commandManager));
        commandManager.register("show", new Show(collectionManager));
        commandManager.register("add", new Add(collectionManager, fileManager, consoleManager));
        commandManager.register("update", new Update(collectionManager, consoleManager));
        commandManager.register("remove_by_id", new RemoveID(collectionManager));
        commandManager.register("clear", new Clear(collectionManager));
        commandManager.register("save", new Save(collectionManager, fileManager));
        commandManager.register("exit", new Exit());
        commandManager.register("remove_greater", new RemoveGreater(collectionManager, consoleManager));
        commandManager.register("history", new History(commandManager));
        commandManager.register("group_counting_by_coordinates", new GroupCountingByCoordinates(collectionManager));
        commandManager.register("add_if_min", new AddIfMin(collectionManager, consoleManager));
        commandManager.register("filter_less_than_distance", new FilterLessThanDistance(collectionManager, consoleManager));
        commandManager.register("info", new Info(collectionManager));
        commandManager.register("execute_script", new ExecuteScript(commandManager, consoleManager, scanner));
        commandManager.register("print_field_ascending_distance", new PrintFieldAscendingDistance(collectionManager));



        // 5. Главный цикл программы (Интерактивный режим)
        System.out.println("\n=== Программа запущена. Введите 'help' для справки. ===");

        while (true) {
            System.out.print("> ");
            try {
                // Читаем строку, отрезаем лишние пробелы по краям
                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    continue; // Если просто нажали Enter, ничего не делаем
                }

                // Разбиваем ввод на 2 части: "имя команды" и "всё остальное (аргумент)"
                // Например "update 5" -> ["update", "5"]
                String[] tokens = input.split(" ", 2);
                String commandName = tokens[0];
                String commandArgument = (tokens.length > 1) ? tokens[1] : ""; // Если аргумента нет, передаем пустую строку

                // Исполняем команду
                commandManager.execute(commandName, commandArgument);

            } catch (ExitProgramException e) {
                // Поймали наш сигнал выхода от команды Exit
                System.out.println("До свидания!");
                break; // Выходим из бесконечного цикла

            } catch (NoSuchElementException e) {
                // Сработает, если нажать Ctrl+D в консоли (закрытие потока ввода)
                System.out.println("\nПринудительное завершение программы (Ctrl+D).");
                break;

            } catch (Exception e) {
                System.out.println("Критическая ошибка: " + e.getMessage());
            }
        }

        scanner.close();
    }
}
