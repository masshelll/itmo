package ru.proga.commands;

import ru.proga.managers.CollectionManager;
import ru.proga.managers.ConsoleManager;
import ru.proga.managers.PrintManager;

public class FilterLessThanDistance extends AbstractCommand{
    CollectionManager collectionManager;
    ConsoleManager consoleManager;

    public FilterLessThanDistance(CollectionManager collectionManager, ConsoleManager consoleManager, PrintManager printer) {
        super("filter_less_than_distance", "Вывести элементы, значение поля distance которых меньше заданного", printer);
        this.collectionManager = collectionManager;
        this.consoleManager = consoleManager;
    }

    @Override
    public boolean execute(String argument) {
        if (argument == null || argument.trim().isEmpty()) {
            printer.println("Ошибка: Вы не указали дистанцию. Пример: filter_less_than_distance 100");
            return false;
        }

        try {
            long limitDistance = Long.parseLong(argument);
            printer.println("Маршруты с дистанцией меньше " + limitDistance + ":");

            collectionManager.getCollection().stream().filter(route -> route.getDistance() < limitDistance).forEach(System.out::println);
            return true;

        } catch (NumberFormatException e) {
            printer.println("Ошибка: Дистанция должна быть целым числом");
            return false;
        }
    }
}
