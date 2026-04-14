package ru.proga.commands;

import ru.proga.managers.CollectionManager;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.FileManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Address;
import ru.proga.utility.Coordinates;
import ru.proga.utility.Location;
import ru.proga.utility.Route;

/**
 * Команда добавления нового элемента в коллекцию.
 * Запрашивает у пользователя данные для создания нового маршрута и добавляет его в коллекцию.
 */
public class Add extends AbstractCommand{
    private final CollectionManager collectionManager;
    private final FileManager fileManager;
    private final ConsoleManager consoleManager;

    public Add(CollectionManager collectionManager, FileManager fileManager, ConsoleManager consoleManager, PrintManager printer) {
        super("add", "Добавить новый элемент в коллекцию", printer);
        this.collectionManager = collectionManager;
        this.fileManager = fileManager;
        this.consoleManager = consoleManager;
    }

    /**
     * Добавляет новый маршрут в коллекцию.
     * @param argument
     * @return true если маршрут успешно добавлен, иначе false
     */
    @Override
    public boolean execute(String argument) {
        try {
            String name = consoleManager.askName();
            Coordinates coordinates = consoleManager.askCoordinates();
            long distance = consoleManager.askDistance();
            Location from = consoleManager.askLocation();
            Address to = consoleManager.askAddress();

            Route route = new Route(0, name, coordinates, java.time.LocalDateTime.now(), from, to, distance);
            collectionManager.addToCollection(route);
            printer.println("Маршрут добавлен");
            return true;
        } catch (Exception e) {
            printer.println("Произошла ошибка при создании: " + e.getMessage());
            return false;
        }
    }
}
