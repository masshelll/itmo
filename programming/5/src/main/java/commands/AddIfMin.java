package commands;

import managers.CollectionManager;
import managers.ConsoleManager;
import managers.PrintManager;
import utility.Address;
import utility.Coordinates;
import utility.Location;
import utility.Route;

public class AddIfMin extends AbstractCommand{
    private final CollectionManager collectionManager;
    private final ConsoleManager consoleManager;
    public AddIfMin(CollectionManager collectionManager, ConsoleManager consoleManager, PrintManager printer) {
        super("add_if_min", "Добавить новый элемент в коллекцию, если его значение меньше, чем у наименьшего элемента этой коллекции", printer);
        this.collectionManager = collectionManager;
        this.consoleManager = consoleManager;
    }

    @Override
    public boolean execute(String argument) {
        String name = consoleManager.askName();
        Coordinates coordinates = consoleManager.askCoordinates();
        long distance = consoleManager.askDistance();
        Location from = consoleManager.askLocation();
        Address to = consoleManager.askAddress();

        Route route = new Route(0, name, coordinates, java.time.LocalDateTime.now(), from, to, distance);
        if (collectionManager.getCollection().isEmpty()) {
            collectionManager.addToCollection(route);
            printer.println
("Коллекция была пуста. Элемент добавлен.");
            return true;
        }

        //the first element is min(TreeSet)
        Route minRoute = collectionManager.getCollection().first();

        if (route.compareTo(minRoute) < 0) {
            collectionManager.addToCollection(route);
            printer.println
("Элемент оказался самым маленьким и был добавлен.");
        } else {
            printer.println
("Элемент не добавлен: он больше или равен минимальному.");
        }

        return true;
    }
}
