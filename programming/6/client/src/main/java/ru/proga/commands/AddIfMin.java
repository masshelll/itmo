package ru.proga.commands;

import ru.proga.managers.CollectionManager;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Address;
import ru.proga.utility.Coordinates;
import ru.proga.utility.Location;
import ru.proga.utility.Route;

/**
 * Команда добавления элемента если он минимальный.
 * Добавляет новый маршрут в коллекцию, если его значение меньше минимального элемента.
 */
public class AddIfMin extends AbstractCommand{
    private final CollectionManager collectionManager;
    private final ConsoleManager consoleManager;
    public AddIfMin(CollectionManager collectionManager, ConsoleManager consoleManager, PrintManager printer) {
        super("add_if_min", "Добавить новый элемент в коллекцию, если его значение меньше, чем у наименьшего элемента этой коллекции", printer);
        this.collectionManager = collectionManager;
        this.consoleManager = consoleManager;
    }

    /**
     * Команда для добавления элемента в коллекцию, если он меньше минимального.
     * Сравнивает новый объект с текущим минимумом коллекции по правилам Comparable.
     *
     * @param argument Аргумент команды
     * @return true, если выполнение команды завершено успешно.
     */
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
            printer.println("Коллекция была пуста. Элемент добавлен.");
            return true;
        }

        //the first element is min(TreeSet)
        Route minRoute = collectionManager.getCollection().first();

        if (route.compareTo(minRoute) < 0) {
            collectionManager.addToCollection(route);
            printer.println("Элемент оказался самым маленьким и был добавлен.");
        } else {
            printer.println("Элемент не добавлен: он больше или равен минимальному.");
        }

        return true;
    }
}
