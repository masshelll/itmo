package commands;

import managers.CollectionManager;
import managers.ConsoleManager;
import managers.FileManager;
import managers.PrintManager;
import utility.Address;
import utility.Coordinates;
import utility.Location;
import utility.Route;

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
            printer.println
("Маршрут добавлен");
            return true;
        } catch (Exception e) {
            printer.println
("Произошла ошибка при создании: " + e.getMessage());
            return false;
        }
    }
}
