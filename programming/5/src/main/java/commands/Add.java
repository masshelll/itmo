package commands;

import managers.CollectionManager;
import managers.ConsoleManager;
import managers.FileManager;
import utility.Address;
import utility.Coordinates;
import utility.Location;
import utility.Route;

import javax.script.ScriptEngine;

public class Add extends AbstractCommand{
    private final CollectionManager collectionManager;
    private final FileManager fileManager;
    private final ConsoleManager consoleManager;

    public Add(CollectionManager collectionManager, FileManager fileManager, ConsoleManager consoleManager) {
        super("add", "Добавить новый элемент в коллекцию");
        this.collectionManager = collectionManager;
        this.fileManager = fileManager;
        this.consoleManager = consoleManager;
    }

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
            System.out.println("Маршрут добавлен");
            return true;
        } catch (Exception e) {
            System.out.println("Произошла ошибка при создании: " + e.getMessage());
            return false;
        }
    }
}
