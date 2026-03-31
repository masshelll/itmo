package commands;

import managers.CollectionManager;
import managers.ConsoleManager;
import managers.PrintManager;
import utility.Address;
import utility.Coordinates;
import utility.Location;
import utility.Route;

public class RemoveGreater extends AbstractCommand {
    private final CollectionManager collectionManager;
    private final ConsoleManager consoleManager;

    public RemoveGreater(CollectionManager collectionManager, ConsoleManager consoleManager, PrintManager printer) {
        super("remove_greater", "Удалить из коллекции все элементы, превышающие заданный", printer);
        this.collectionManager = collectionManager;
        this.consoleManager = consoleManager;
    }

    @Override
    public boolean execute(String argument) {
        if (collectionManager.getCollection().isEmpty()) {
            printer.println
                    ("Коллекция пуста, удалять нечего.");
            return true;
        }
        printer.println
                ("Для выполнения команды нужно создать элемент для сравнения.");
        printer.println
                ("Пожалуйста, введите характеристики этого элемента:");
        try {
            String name = consoleManager.askName();
            Coordinates coordinates = consoleManager.askCoordinates();
            long distance = consoleManager.askDistance();
            Location from = consoleManager.askLocation();
            Address to = consoleManager.askAddress();
            //object for comparison
            Route referenceRoute = new Route(0, name, coordinates, java.time.LocalDateTime.now(), from, to, distance
            );

            int removedCount = collectionManager.removeGreater(referenceRoute);

            if (removedCount > 0) {
                printer.println
                        ("Успешно удалено элементов: " + removedCount);
            } else {
                printer.println
                        ("Ни один элемент не был удален (не нашлось элементов больше заданного).");
            }
            return true;

        } catch (Exception e) {
            printer.println
                    ("Произошла ошибка при создании элемента для сравнения: " + e.getMessage());
            return false;
        }
    }
}
