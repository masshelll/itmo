package ru.proga.commands;

import ru.proga.managers.CollectionManager;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.PrintManager;
import ru.proga.utility.Address;
import ru.proga.utility.Coordinates;
import ru.proga.utility.Location;
import ru.proga.utility.Route;

/**
 * Команда удаления элементов больше заданного.
 * Удаляет из коллекции все маршруты, которые больше указанного эталонного маршрута.
 */
public class RemoveGreater extends AbstractCommand {
    private final CollectionManager collectionManager;
    private final ConsoleManager consoleManager;

    public RemoveGreater(CollectionManager collectionManager, ConsoleManager consoleManager, PrintManager printer) {
        super("remove_greater", "Удалить из коллекции все элементы, превышающие заданный", printer);
        this.collectionManager = collectionManager;
        this.consoleManager = consoleManager;
    }

    /**
     * Удаляет из коллекции все элементы больше заданного.
     * @param argument аргумент команды
     * @return true
     */
    @Override
    public boolean execute(String argument) {
        if (collectionManager.getCollection().isEmpty()) {
            printer.println("Коллекция пуста, удалять нечего.");
            return true;
        }
        printer.println("Для выполнения команды нужно создать элемент для сравнения.");
        printer.println("Введите характеристики этого элемента:");
        try {
            String name = consoleManager.askName();
            Coordinates coordinates = consoleManager.askCoordinates();
            long distance = consoleManager.askDistance();
            Location from = consoleManager.askLocation();
            Address to = consoleManager.askAddress();
            Route referenceRoute = new Route(0, name, coordinates, java.time.LocalDateTime.now(), from, to, distance
            );

            int removedCount = collectionManager.removeGreater(referenceRoute);

            if (removedCount > 0) {
                printer.println("Успешно удалено элементов: " + removedCount);
            } else {
                printer.println("Ни один элемент не был удален (не нашлось элементов больше заданного).");
            }
            return true;

        } catch (Exception e) {
            printer.println("Произошла ошибка при создании элемента для сравнения: " + e.getMessage());
            return false;
        }
    }
}
