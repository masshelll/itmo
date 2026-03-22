package commands;

import managers.CollectionManager;
import managers.ConsoleManager;
import utility.Address;
import utility.Coordinates;
import utility.Location;
import utility.Route;

public class FilterLessThanDistance extends AbstractCommand{
    CollectionManager collectionManager;
    ConsoleManager consoleManager;

    public FilterLessThanDistance(CollectionManager collectionManager, ConsoleManager consoleManager) {
        super("filter_less_than_distance", "Вывести элементы, значение поля distance которых меньше заданного");
        this.collectionManager = collectionManager;
        this.consoleManager = consoleManager;
    }

    @Override
    public boolean execute(String argument) {
        if (argument == null || argument.trim().isEmpty()) {
            System.out.println("Ошибка: Вы не указали дистанцию. Пример: filter_less_than_distance 100");
            return false;
        }

        try {
            long limitDistance = Long.parseLong(argument);
            System.out.println("Маршруты с дистанцией меньше " + limitDistance + ":");

            collectionManager.getCollection().stream().filter(route -> route.getDistance() < limitDistance).forEach(System.out::println);
            return true;

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Дистанция должна быть целым числом");
            return false;
        }
    }
}
