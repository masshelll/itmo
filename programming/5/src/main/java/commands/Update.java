package commands;

import managers.CollectionManager;
import managers.ConsoleManager;
import utility.Address;
import utility.Coordinates;
import utility.Location;
import utility.Route;

import java.time.LocalDateTime;

public class Update extends AbstractCommand{
    private final CollectionManager collectionManager;
    private final ConsoleManager consoleManager;
    public Update(CollectionManager collectionManager, ConsoleManager consoleManager) {
        super("update", "Обновить значение элемента коллекции, id которого равен заданному");
        this.collectionManager = collectionManager;
        this.consoleManager = consoleManager;
    }

    @Override
    public boolean execute(String argument) {
        if (argument.isEmpty()) {
            System.out.println("Ошибка: Вы не ввели ID");
            return false;
        }

        try {
            long id = Long.parseLong(argument);

            if (collectionManager.getById(id) == null) {
                System.out.println("Ошибка: Маршрут с ID " + id + " не найден!");
                return false;
            }

            System.out.println("Маршрут найден. Введите новые данные:");

            String name = consoleManager.askName();
            Coordinates coordinates = consoleManager.askCoordinates();
            long distance = consoleManager.askDistance();
            Location from = consoleManager.askLocation();
            Address to = consoleManager.askAddress();

            Route newRoute = new Route(
                    0,
                    name,
                    coordinates,
                    LocalDateTime.now(),
                    from,
                    to,
                    distance
            );

            collectionManager.update(id, newRoute);
            System.out.println("Маршрут успешно обновлен!");
            return true;

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: ID должен быть числом");
            return false;
        }
    }
}
