package commands;

import managers.CollectionManager;
import managers.ConsoleManager;
import utility.Address;
import utility.Coordinates;
import utility.Location;
import utility.Route;

public class RemoveGreater extends AbstractCommand{
    private final CollectionManager collectionManager;
    private final ConsoleManager consoleManager;
    public RemoveGreater(CollectionManager collectionManager, ConsoleManager consoleManager) {
        super("remove_greater", "Удалить из коллекции все элементы, превышающие заданный");
        this.collectionManager = collectionManager;
        this.consoleManager = consoleManager;
    }

    @Override
    public boolean execute(String argument) {
        if (collectionManager.getCollection().isEmpty()) {
            System.out.println("Коллекция пуста, удалять нечего.");
            return true;
        }
        System.out.println("Для выполнения команды нужно создать элемент для сравнения.");
        System.out.println("Пожалуйста, введите характеристики этого элемента:");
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
                System.out.println("Успешно удалено элементов: " + removedCount);
            } else {
                System.out.println("Ни один элемент не был удален (не нашлось элементов больше заданного).");
            }
            return true;

        } catch (Exception e) {
            System.out.println("Произошла ошибка при создании элемента для сравнения: " + e.getMessage());
            return false;
        }
    }
}
